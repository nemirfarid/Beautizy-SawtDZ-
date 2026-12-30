"""
BEAUTIZY SAWT AI — Serveur TTS Daridja Algérienne (FastAPI séparé)
------------------------------------------------------------------
Ce serveur est conçu pour être gratuit et auto-hébergé (PC local ou Google Colab/Kaggle).
Il NE simule JAMAIS de faux audio : si les poids du modèle choisi ne sont pas encore
installés, l'endpoint /tts retourne honnêtement HTTP 501 avec des instructions claires.

Modèles et licences vérifiés (décembre 2026) :
  - hadra_tts_piper : touati-kamel/Hadra-TTS-piper -> MIT License (commercial OK avec notice)
  - kasbah_tts_v0   : Voice213/KasbahTTS-V0        -> MIT License (base Habibi-TTS ALG Apache 2.0)
  - el_harrachi_lite: algerian-nlp/EL-HARRACHI-Lite-> algerian-nlp-community-model-1.0 (NON COMMERCIAL)
  - hadra_tts_xtts  : touati-kamel/Hadra-TTS-xtts  -> Coqui CPML 1.0.0 (NON COMMERCIAL)

Lancement :
  export BEAUTIZY_MODEL=hadra_tts_piper
  uvicorn docs.beautizy_tts_server:app --host 0.0.0.0 --port 8000
"""

from __future__ import annotations

import base64
import io
import os
import subprocess
import tempfile
from pathlib import Path
from typing import Optional

from fastapi import FastAPI, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel, Field

MODEL_ID = os.getenv("BEAUTIZY_MODEL", "hadra_tts_piper")
PIPER_MODEL_PATH = os.getenv("PIPER_MODEL_PATH", "")  # Chemin local facultatif
PIPER_MODEL_REPO = os.getenv("PIPER_MODEL_REPO", "touati-kamel/Hadra-TTS-piper")
PIPER_MODEL_FILENAME = os.getenv("PIPER_MODEL_FILENAME", "")  # Facultatif si le dépôt contient un seul ONNX
PIPER_MODEL_CACHE = os.getenv("PIPER_MODEL_CACHE", "./models/hadra-piper")
KASBAH_CKPT_PATH = os.getenv("KASBAH_CKPT_PATH", "")  # Chemin optionnel checkpoint KasbahTTS-V0
KASBAH_REF_WAV = os.getenv("KASBAH_REF_WAV", "")      # Audio de référence autorisé (WAV)
KASBAH_REF_TEXT = os.getenv("KASBAH_REF_TEXT", "")    # Transcription exacte de l'audio de réf.

MODEL_LICENSES = {
    "hadra_tts_piper": "MIT License",
    "kasbah_tts_v0": "MIT License (base Habibi-TTS ALG: Apache 2.0)",
    "el_harrachi_lite": "algerian-nlp-community-model-1.0 (NON COMMERCIAL)",
    "hadra_tts_xtts": "Coqui CPML 1.0.0 (NON COMMERCIAL)",
}

app = FastAPI(title="BEAUTIZY SAWT AI — Daridja TTS Backend", version="1.0.0")


class SynthRequest(BaseModel):
    text: str = Field(..., min_length=1, max_length=2500)
    style: str = "femme_elegante"
    speed: float = Field(1.0, ge=0.6, le=1.6)
    pause_mode: str = "medium"
    pause_ms: int = Field(420, ge=100, le=1500)
    expressiveness: float = Field(0.55, ge=0.0, le=1.0)
    model_id: Optional[str] = None
    voice_id: Optional[str] = None
    reference_audio_base64: Optional[str] = None


def _resolve_piper_model() -> str:
    """Fetch the authentic Piper ONNX voice from HF once and cache it."""
    global PIPER_MODEL_PATH
    if PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file():
        return PIPER_MODEL_PATH
    from huggingface_hub import HfApi, hf_hub_download
    files = HfApi().list_repo_files(repo_id=PIPER_MODEL_REPO)
    onnx_files = [name for name in files if name.lower().endswith(".onnx")]
    chosen = PIPER_MODEL_FILENAME or (onnx_files[0] if len(onnx_files) == 1 else "")
    if not chosen or chosen not in onnx_files:
        raise RuntimeError(
            f"HF repo {PIPER_MODEL_REPO} has {len(onnx_files)} ONNX models. "
            "Set PIPER_MODEL_FILENAME to the exact model file listed in the repository."
        )
    PIPER_MODEL_PATH = hf_hub_download(
        repo_id=PIPER_MODEL_REPO, filename=chosen, cache_dir=PIPER_MODEL_CACHE
    )
    config_file = chosen + ".json"
    if config_file in files:
        hf_hub_download(repo_id=PIPER_MODEL_REPO, filename=config_file, cache_dir=PIPER_MODEL_CACHE)
    return PIPER_MODEL_PATH


def _engine_ready() -> bool:
    if MODEL_ID == "hadra_tts_piper":
        try:
            model_path = _resolve_piper_model()
        except Exception as exc:
            raise HTTPException(status_code=503, detail=f"Modèle Hadra Piper indisponible : {exc}")
        length_scale = round(1.0 / max(0.6, min(1.6, req.speed)), 3)
        noise_scale = round(0.35 + (req.expressiveness * 0.55), 3)
        sentence_silence = round(req.pause_ms / 1000.0, 3)
        with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
            wav_path = tmp.name
        try:
            cmd = [
                "piper", "--model", model_path,
                "--length_scale", str(length_scale),
                "--noise_scale", str(noise_scale),
                "--sentence_silence", str(sentence_silence),
                "--output_file", wav_path,
            ]
            speaker_map = {
                "femme_dynamique": "0", "kahwa": "0", "0": "0",
                "homme_pro": "1", "rawi": "1", "1": "1",
                "femme_elegante": "2", "femme_chaleureuse": "2", "loubna": "2", "2": "2",
            }
            requested_speaker = req.voice_id or req.style
            if requested_speaker in speaker_map:
                cmd.extend(["--speaker", speaker_map[requested_speaker]])
            proc = subprocess.run(
                cmd, input=req.text.encode("utf-8"), stdout=subprocess.PIPE,
                stderr=subprocess.PIPE, timeout=90,
            )
            if proc.returncode != 0:
                raise HTTPException(
                    status_code=500,
                    detail=f"Erreur Piper : {proc.stderr.decode('utf-8', errors='ignore')[:300]}",
                )
            audio_bytes = Path(wav_path).read_bytes()
            return Response(
                content=audio_bytes, media_type="audio/wav",
                headers={"X-Beautizy-Engine": f"Hadra-TTS-piper · {PIPER_MODEL_REPO} · speaker {requested_speaker} · MIT"},
            )
        finally:
            Path(wav_path).unlink(missing_ok=True)

    if MODEL_ID == "kasbah_tts_v0":
        return bool(KASBAH_CKPT_PATH) and Path(KASBAH_CKPT_PATH).exists()
    return False


@app.get("/health")
def health():
    return {
        "status": "ready" if _engine_ready() else "awaiting_model_weights",
        "engine": MODEL_ID,
        "license": MODEL_LICENSES.get(MODEL_ID, "unknown"),
        "commercial_notice": (
            "Usage commercial interdit sans licence écrite."
            if "NON COMMERCIAL" in MODEL_LICENSES.get(MODEL_ID, "")
            else "Vérifier la notice MIT/Apache et le consentement des voix de référence."
        ),
    }


@app.post("/tts")
def synthesize(req: SynthRequest):
    if MODEL_ID == "hadra_tts_piper":
        if not _engine_ready():
            raise HTTPException(
                status_code=501,
                detail=(
                    "Poids Hadra-TTS-piper absents. Téléchargez touati-kamel/Hadra-TTS-piper "
                    "puis définissez PIPER_MODEL_PATH=/chemin/modele.onnx."
                ),
            )
        length_scale = round(1.0 / max(0.6, min(1.6, req.speed)), 3)
        noise_scale = round(0.35 + (req.expressiveness * 0.55), 3)
        sentence_silence = round(req.pause_ms / 1000.0, 3)

        with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
            wav_path = tmp.name

        try:
            cmd = [
                "piper",
                "--model", model_path,
                "--length_scale", str(length_scale),
                "--noise_scale", str(noise_scale),
                "--sentence_silence", str(sentence_silence),
                "--output_file", wav_path,
            ]
            if req.voice_id:
                cmd.extend(["--speaker", req.voice_id])

            proc = subprocess.run(
                cmd,
                input=req.text.encode("utf-8"),
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                timeout=90,
            )
            if proc.returncode != 0:
                raise HTTPException(
                    status_code=500,
                    detail=f"Erreur Piper : {proc.stderr.decode('utf-8', errors='ignore')[:300]}",
                )
            audio_bytes = Path(wav_path).read_bytes()
            return Response(
                content=audio_bytes,
                media_type="audio/wav",
                headers={"X-Beautizy-Engine": f"Hadra-TTS-piper · {PIPER_MODEL_REPO} · voix {requested_speaker} (MIT)"},
            )
        finally:
            if Path(wav_path).exists():
                Path(wav_path).unlink(missing_ok=True)

    if MODEL_ID == "kasbah_tts_v0":
        if not _engine_ready():
            raise HTTPException(
                status_code=501,
                detail=(
                    "Checkpoint KasbahTTS-V0 absent. Téléchargez Voice213/KasbahTTS-V0 "
                    "puis définissez KASBAH_CKPT_PATH, KASBAH_REF_WAV et KASBAH_REF_TEXT."
                ),
            )
        # Gestion optionnelle d'un extrait de référence autorisé transmis par l'app
        temp_ref: Optional[str] = None
        ref_wav = KASBAH_REF_WAV
        if req.reference_audio_base64:
            raw = base64.b64decode(req.reference_audio_base64)
            with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tf:
                tf.write(raw)
                temp_ref = tf.name
                ref_wav = temp_ref

        if not ref_wav or not Path(ref_wav).exists():
            raise HTTPException(
                status_code=400,
                detail="KasbahTTS-V0 (F5-TTS) nécessite un WAV de référence autorisé.",
            )

        try:
            # Point d'intégration direct avec f5_tts.api.F5TTS
            raise HTTPException(
                status_code=501,
                detail=(
                    "Connectez votre instance GPU F5TTS(ckpt_file=KASBAH_CKPT_PATH) "
                    "dans beautizy_tts_server.py (voir docs/BACKEND_GUIDE.md)."
                ),
            )
        finally:
            if temp_ref and Path(temp_ref).exists():
                Path(temp_ref).unlink(missing_ok=True)

    raise HTTPException(
        status_code=501,
        detail=(
            f"Le modèle '{MODEL_ID}' ({MODEL_LICENSES.get(MODEL_ID, 'inconnu')}) "
            "n'est pas activé par défaut. Vérifiez sa licence avant toute utilisation commerciale."
        ),
    )
