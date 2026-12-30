"""BEAUTIZY SAWT AI — FastAPI TTS backend for real Algerian Daridja."""
from __future__ import annotations
import base64
import os
import subprocess
import tempfile
from pathlib import Path
from typing import Optional

from fastapi import FastAPI, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel, Field

MODEL_ID = os.getenv("BEAUTIZY_MODEL", "hadra_tts_piper")
PIPER_MODEL_PATH = os.getenv("PIPER_MODEL_PATH", "")
PIPER_MODEL_REPO = os.getenv("PIPER_MODEL_REPO", "touati-kamel/Hadra-TTS-piper")
PIPER_MODEL_FILENAME = os.getenv("PIPER_MODEL_FILENAME", "")
PIPER_MODEL_CACHE = os.getenv("PIPER_MODEL_CACHE", "./models/hadra-piper")
KASBAH_CKPT_PATH = os.getenv("KASBAH_CKPT_PATH", "")
KASBAH_REF_WAV = os.getenv("KASBAH_REF_WAV", "")
KASBAH_REF_TEXT = os.getenv("KASBAH_REF_TEXT", "")

MODEL_LICENSES = {
    "hadra_tts_piper": "MIT License (verify dataset/source rights before commercial production)",
    "kasbah_tts_v0": "MIT License (base Habibi-TTS ALG: Apache 2.0)",
    "el_harrachi_lite": "algerian-nlp-community-model-1.0 (NON COMMERCIAL)",
    "hadra_tts_xtts": "Coqui CPML 1.0.0 (NON COMMERCIAL)",
}
app = FastAPI(title="BEAUTIZY SAWT AI — Algerian Daridja TTS", version="1.1.0")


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
    """Download genuine ONNX weights from Hugging Face and cache them between requests."""
    global PIPER_MODEL_PATH
    if PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file():
        return PIPER_MODEL_PATH
    from huggingface_hub import HfApi, hf_hub_download
    files = HfApi().list_repo_files(repo_id=PIPER_MODEL_REPO)
    onnx_files = [name for name in files if name.lower().endswith(".onnx")]
    chosen = PIPER_MODEL_FILENAME or (onnx_files[0] if len(onnx_files) == 1 else "")
    if not chosen or chosen not in onnx_files:
        raise RuntimeError(
            f"Repo {PIPER_MODEL_REPO}: {len(onnx_files)} ONNX files found. "
            "Set PIPER_MODEL_FILENAME to the exact model filename."
        )
    PIPER_MODEL_PATH = hf_hub_download(
        repo_id=PIPER_MODEL_REPO, filename=chosen, cache_dir=PIPER_MODEL_CACHE
    )
    config_name = chosen + ".json"
    if config_name in files:
        hf_hub_download(repo_id=PIPER_MODEL_REPO, filename=config_name, cache_dir=PIPER_MODEL_CACHE)
    return PIPER_MODEL_PATH


def _engine_ready() -> bool:
    if MODEL_ID == "hadra_tts_piper":
        return bool(PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file())
    if MODEL_ID == "kasbah_tts_v0":
        return bool(KASBAH_CKPT_PATH and Path(KASBAH_CKPT_PATH).is_file())
    return False


@app.get("/health")
def health():
    return {
        "status": "ready" if _engine_ready() else "model_download_on_first_synthesis",
        "engine": MODEL_ID,
        "model_repo": PIPER_MODEL_REPO if MODEL_ID == "hadra_tts_piper" else None,
        "license": MODEL_LICENSES.get(MODEL_ID, "unknown"),
        "note": "The actual Daridja ONNX model downloads on first /tts call; no demo audio is returned.",
    }


@app.post("/tts")
def synthesize(req: SynthRequest):
    if MODEL_ID == "hadra_tts_piper":
        try:
            model_path = _resolve_piper_model()
        except Exception as exc:
            raise HTTPException(status_code=503, detail=f"Hadra Piper model unavailable: {exc}")
        length_scale = round(1.0 / max(0.6, min(1.6, req.speed)), 3)
        noise_scale = round(0.35 + req.expressiveness * 0.55, 3)
        sentence_silence = round(req.pause_ms / 1000.0, 3)
        with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
            wav_path = tmp.name
        speaker_map = {
            "femme_dynamique": "0", "kahwa": "0", "0": "0",
            "homme_pro": "1", "rawi": "1", "1": "1",
            "femme_elegante": "2", "femme_chaleureuse": "2", "loubna": "2", "2": "2",
        }
        requested_speaker = req.voice_id or req.style
        try:
            cmd = [
                "piper", "--model", model_path,
                "--length_scale", str(length_scale),
                "--noise_scale", str(noise_scale),
                "--sentence_silence", str(sentence_silence),
                "--output_file", wav_path,
            ]
            if requested_speaker in speaker_map:
                cmd.extend(["--speaker", speaker_map[requested_speaker]])
            proc = subprocess.run(
                cmd, input=req.text.encode("utf-8"), stdout=subprocess.PIPE,
                stderr=subprocess.PIPE, timeout=120,
            )
            if proc.returncode:
                raise HTTPException(
                    status_code=500,
                    detail=f"Piper synthesis error: {proc.stderr.decode('utf-8', errors='ignore')[:400]}",
                )
            audio = Path(wav_path).read_bytes()
            if len(audio) < 44:
                raise HTTPException(status_code=500, detail="Piper returned an empty/invalid WAV.")
            return Response(
                content=audio, media_type="audio/wav",
                headers={"X-Beautizy-Engine": f"Hadra-TTS-piper · {PIPER_MODEL_REPO} · speaker {requested_speaker} · MIT"},
            )
        finally:
            Path(wav_path).unlink(missing_ok=True)

    if MODEL_ID == "kasbah_tts_v0":
        raise HTTPException(
            status_code=501,
            detail="KasbahTTS is not wired into this lightweight Piper endpoint yet. Use Hadra-TTS-piper for real Daridja synthesis.",
        )
    raise HTTPException(
        status_code=501,
        detail=f"Engine '{MODEL_ID}' is not activated. Check its license and backend guide.",
    )
