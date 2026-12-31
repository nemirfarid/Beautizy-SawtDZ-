"""SawtDZ Piper backend; downloads the exact ONNX + matching JSON config."""
from __future__ import annotations
import json, os, shutil, subprocess, tempfile
from pathlib import Path
from typing import Optional
from fastapi import FastAPI, HTTPException
from fastapi.responses import Response
from pydantic import BaseModel, Field

MODEL_ID=os.getenv("BEAUTIZY_MODEL","hadra_tts_piper")
PIPER_MODEL_PATH=os.getenv("PIPER_MODEL_PATH","")
PIPER_MODEL_REPO=os.getenv("PIPER_MODEL_REPO","touati-kamel/Hadra-TTS-piper")
PIPER_MODEL_FILENAME=os.getenv("PIPER_MODEL_FILENAME","")
PIPER_MODEL_CACHE=os.getenv("PIPER_MODEL_CACHE","/content/hadra-model-cache")
PIPER_CONFIG_PATH=os.getenv("PIPER_CONFIG_PATH","")
app=FastAPI(title="SawtDZ Daridja Piper",version="1.2.0")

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
    if not chosen or chosen not in onnx:
        raise RuntimeError(f"Repo {PIPER_MODEL_REPO} has {len(onnx)} ONNX files; set PIPER_MODEL_FILENAME. Files: {onnx[:10]}")
    config_name=chosen+".json"
    if config_name not in files: raise RuntimeError("No matching config in repo: "+config_name)
    PIPER_MODEL_PATH=hf_hub_download(repo_id=PIPER_MODEL_REPO,filename=chosen,cache_dir=PIPER_MODEL_CACHE)
    PIPER_CONFIG_PATH=hf_hub_download(repo_id=PIPER_MODEL_REPO,filename=config_name,cache_dir=PIPER_MODEL_CACHE)
    return PIPER_MODEL_PATH,PIPER_CONFIG_PATH

def speaker_id(config,requested):
    try: count=int(json.loads(Path(config).read_text()).get("num_speakers",1))
    except Exception: return None
    if count<=1: return None
    aliases={"femme_dynamique":0,"kahwa":0,"homme_pro":1,"rawi":1,"femme_elegante":2,"femme_chaleureuse":2,"loubna":2}
    try: n=int(requested)
    except (ValueError,TypeError): n=aliases.get(requested,0)
    return str(n) if 0<=n<count else "0"

@app.get("/health")
def health():
    return {"status":"service_online","engine":MODEL_ID,"piper_cli_found":bool(shutil.which("piper")),"model_repo":PIPER_MODEL_REPO,"model_loaded":bool(PIPER_MODEL_PATH and Path(PIPER_MODEL_PATH).is_file()),"note":"Health does not prove TTS works; POST /tts to run inference."}

@app.post("/tts")
def synthesize(req:SynthRequest):
    try: model,config=resolve_model()
    except Exception as e: raise HTTPException(503,detail=f"Model/config resolution failed ({type(e).__name__}): {e}")
    exe=shutil.which("piper")
    if not exe: raise HTTPException(503,detail="Piper CLI is not installed. Install package piper-tts in this runtime.")
    with tempfile.NamedTemporaryFile(suffix=".wav",delete=False) as tmp: wav=tmp.name
    try:
        cmd=[exe,"--model",model,"--config",config,"--length_scale",str(round(1/max(.6,min(1.6,req.speed)),3)),"--noise_scale",str(round(.35+req.expressiveness*.55,3)),"--sentence_silence",str(round(req.pause_ms/1000,3)),"--output_file",wav]
        sp=speaker_id(config,req.voice_id or req.style)
        if sp is not None: cmd += ["--speaker",sp]
        p=subprocess.run(cmd,input=req.text.encode(),capture_output=True,timeout=180)
        if p.returncode:
            raise HTTPException(500,detail=f"Piper exit {p.returncode}; stderr={p.stderr.decode(errors='replace')[-1800:]}; stdout={p.stdout.decode(errors='replace')[-500:]}")
        audio=Path(wav).read_bytes()
        if len(audio)<44 or audio[:4]!=b"RIFF" or audio[8:12]!=b"WAVE": raise HTTPException(500,detail=f"Invalid WAV from Piper, size={len(audio)}")
        return Response(audio,media_type="audio/wav",headers={"X-SawtDZ-Engine":"Piper","X-SawtDZ-Model":PIPER_MODEL_REPO})
    except subprocess.TimeoutExpired: raise HTTPException(504,detail="Piper inference timeout (180s)")
    finally: Path(wav).unlink(missing_ok=True)

@app.get("/tts-test")
def tts_test(): return synthesize(SynthRequest(text="Salam, marhba bik fi SawtDZ."))