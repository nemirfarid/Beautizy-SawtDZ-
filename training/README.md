# SAWTDZ Native dataset preparation

This folder is the first data pipeline for a consent-based original Daridja voice. It does not contain voice recordings or pretrained weights.

## Input manifest
Create `manifest.csv` with columns:

```csv
audio,text,speaker_id,source,license,consent,split
clips/001.wav,"مرحبا، واش راكي؟",voice_f1,studio_recording,owned_with_written_consent,yes,
clips/002.wav,"اليوم نقدمو لكم BEAUTIZY.",voice_f1,studio_recording,owned_with_written_consent,yes,
```

- Paths are relative to the dataset root.
- `consent` must be `yes` and `license` must be recorded for every row.
- Leave `split` empty to assign train/validation automatically (90/10); or set it to `train` / `validation`.
- WAVs must be mono PCM, 16-bit, 16 kHz or 24 kHz, 1–15 seconds.
- Transcribe exactly what was spoken; avoid punctuation or spelling conventions that the model frontend cannot handle.
- Do not include scraped or unconsented voice recordings.

## Validate
From a Python environment with standard library only:

```bash
python prepare_dataset.py --manifest manifest.csv --root ./dataset --out ./prepared
```

Outputs `train.csv` and `validation.csv` with validated rows. This script does not train a model or upload audio.

## Important
Do not commit private voice recordings, consent forms, raw datasets, API keys, or trained weights to this public repository. Store them in access-controlled storage and publish only a model card and checksums as appropriate.
