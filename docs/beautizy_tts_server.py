"""SawtDZ FastAPI TTS backend using Piper's Python API (no fragile CLI subprocess)."""
from __future__ import annotations
import json, os
from pathlib import Path
from typing import Optional
from fastapi import FastAPI, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel, Field
import traceback, tempfile, wave

MODEL_ID=os.getenv("BEAUTIZY_MODEL","hadra_tts_piper")
PIPER_MODEL_PATH=os.getenv("PIPER_MODEL_PATH","")
PIPER_MODEL_REPO=os.getenv("PIPER_MODEL_REPO","touati-kamel/Hadra-TTS-piper")
PIPER_MODEL_FILENAME=os.getenv("PIPER_MODEL_FILENAME","")
PIPER_MODEL_CACHE=os.getenv("PIPER_MODEL_CACHE","/content/hadra-model-cache")
PIPER_CONFIG_PATH=os.getenv("PIPER_CONFIG_PATH","")
app=FastAPI(title="SawtDZ Daridja Piper",version="1.3.0")

class SynthRequest(BaseModel):
    text:str=Field(...,min_length=1,max_length=2500)
    style:str="femme_elegante"
    speed:float=Field(1.0,ge=0.6,le=1.6)
    pause_mode:str="medium"
    pause_ms:int=Field(420,ge=100,le=1500)
    expressiveness:float=Field(0.55,ge=0.0,le=1.0)
    model_id:Optional[str]=None
    voice_id:Optional[str]=None
    reference_audio_base64:Optional[str]=None

def resolve_model():
    global PIPER_MODEL_PATH,PIPER_CONFIG_PATH
    if PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file():
        config=PIPER_CONFIG_PATH or PIPER_MODEL_PATH+".json"
        if not Path(config).is_file(): raise RuntimeError("Matching model config JSON missing: "+config)
        return PIPER_MODEL_PATH,config
    from huggingface_hub import HfApi,hf_hub_download
    files=HfApi().list_repo_files(repo_id=PIPER_MODEL_REPO)
    onnx=[x for x in files if x.lower().endswith(".onnx")]
    chosen=PIPER_MODEL_FILENAME or (onnx[0] if len(onnx)==1 else "")
    if not chosen or chosen not in onnx: raise RuntimeError(f"Repo {PIPER_MODEL_REPO} has {len(onnx)} ONNX files; set PIPER_MODEL_FILENAME. Files: {onnx[:10]}")
    config_name=chosen+".json"
    if config_name not in files: raise RuntimeError("No matching config in repo: "+config_name)
    PIPER_MODEL_PATH=hf_hub_download(repo_id=PIPER_MODEL_REPO,filename=chosen,cache_dir=PIPER_MODEL_CACHE)
    PIPER_CONFIG_PATH=hf_hub_download(repo_id=PIPER_MODEL_REPO,filename=config_name,cache_dir=PIPER_MODEL_CACHE)
    return PIPER_MODEL_PATH,PIPER_CONFIG_PATH

def speaker_id(config,requested):
    try:
        data=json.loads(Path(config).read_text()); count=int(data.get("num_speakers",1))
    except Exception: return None
    if count<=1:return None
    aliases={"femme_dynamique":0,"kahwa":0,"homme_pro":1,"rawi":1,"femme_elegante":2,"femme_chaleureuse":2,"loubna":2}
    try:n=int(requested)
    except (ValueError,TypeError):n=aliases.get(requested,0)
    return n if 0<=n<count else 0

@app.get("/health")
def health():
    return {"status":"service_online","engine":MODEL_ID,"piper_python_available":True,"model_repo":PIPER_MODEL_REPO,"model_loaded":bool(PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file()),"backend_version":app.version,"note":"Health checks service; POST /tts runs actual inference."}

@app.post("/tts")
def synthesize(req:SynthRequest):
    try:
        model,config=resolve_model()
        from piper import PiperVoice, SynthesisConfig
        voice=PiperVoice.load(model,config_path=config)
        sid=speaker_id(config,req.voice_id or req.style)
        length_scale=1/max(.6,min(1.6,req.speed))
        with tempfile.NamedTemporaryFile(suffix=".wav",delete=False) as tmp: wav_path=tmp.name
        try:
            # Build WAV ourselves from Piper audio chunks, avoiding Piper's lazy WAV-header bug.
            syn_config=SynthesisConfig(speaker_id=sid, length_scale=length_scale)
            chunks=list(voice.synthesize(req.text, syn_config))
            if not chunks:
                raise RuntimeError('Piper returned zero audio chunks. Model phonemizer may not support this text/language.')
            first=chunks[0]
            with wave.open(wav_path,'wb') as wav_file:
                wav_file.setnchannels(int(first.sample_channels))
                wav_file.setsampwidth(int(first.sample_width))
                wav_file.setframerate(int(first.sample_rate))
                for chunk in chunks:
                    wav_file.writeframes(chunk.audio_int16_bytes)
            audio=Path(wav_path).read_bytes()
            if len(audio)<44 or audio[:4]!=b"RIFF" or audio[8:12]!=b"WAVE": raise RuntimeError(f"Invalid WAV output, bytes={len(audio)}")
            return Response(audio,media_type="audio/wav",headers={"X-SawtDZ-Engine":"Piper-Python","X-SawtDZ-Model":PIPER_MODEL_REPO,"X-SawtDZ-Version":app.version})
        finally: Path(wav_path).unlink(missing_ok=True)
    except Exception as e:
        detail=f"Piper Python synthesis failed: {type(e).__name__}: {e}\n{traceback.format_exc()[-5000:]}"
        raise HTTPException(500,detail=detail)

@app.get("/tts-test")
def tts_test():return synthesize(SynthRequest(text="Salam, marhba bik fi SawtDZ."))
