# SAWTDZ Native — model and dataset selection notes

Reviewed on 2026-12-30. This is a due-diligence snapshot, not a legal opinion or a runtime test.

## Potential base checkpoints

### Hadra-TTS Kokoro 82M
- Card: https://huggingface.co/touati-kamel/Hadra-TTS-kokoro
- Model card describes an 82M StyleTTS2/Kokoro model for Algerian Daridja, 24 kHz, three personas, French code-switching.
- Listing currently states Apache-2.0 for the checkpoint.
- Strong candidate for a lightweight first mobile feasibility test, but the actual inference package, Android conversion, weight size, CPU speed, and voice/data provenance must be verified. Apache model weights alone do not grant rights to use source speakers' identities or underlying recordings.
- Do not distribute in SawtDZ until the full card, upstream code, data/voice permissions, and all bundled assets have been checked.

### EL-HARRACHI-Lite
- Card: https://huggingface.co/algerian-nlp/EL-HARRACHI-Lite
- Lightweight 82M multi-speaker Daridja / French-loan synthesis with three personas.
- Card reports Community Model License 1.0 and upstream terms; underlying audio retains third-party terms, with provenance/filtering details partly unrecorded.
- Useful benchmark, but not an automatic green light for commercial app use or training on the underlying audio.

### EL-HARRACHI (F5-TTS)
- Card: https://huggingface.co/algerian-nlp/EL-HARRACHI
- F5-TTS / Vocos, 24 kHz, about 399 hours of Algerian utterances; Community Model License 1.0 and upstream terms.
- More powerful but heavier, likely not the first offline Android target.

### KasbahTTS V0
- Card: https://huggingface.co/Voice213/KasbahTTS-V0
- F5-TTS / Habibi-TTS, MIT stated, zero-shot voice cloning.
- Requires an authorized voice reference and is likely heavier than the Kokoro 82M route; no Android CPU performance verified.

## Dataset rights reality

### Natiq Studio Algeria TTS dataset
- https://huggingface.co/datasets/Natiq-Studio/Algeria-TTS-dataset
- Card reports 456+ hours / 132k utterances with Daridja and French code-switching.
- Access is gated and the licence is proprietary-commercial: a written agreement must specify model training, evaluation, commercial deployment, and distribution. This is not free/open training data.

### Public online audio
A video, podcast, social post or radio recording being publicly accessible is not permission to extract and train on the speaker's voice. SawtDZ will not scrape voice data without explicit permission and compatible rights.

## Recommended path
1. Use Hadra-TTS Kokoro 82M as a **candidate benchmark only**, pending a full rights/frontend check.
2. Record our own consistent voice talent with written model-training and commercial synthetic-voice consent. This creates the most defensible unique brand identity.
3. Evaluate whether the checkpoint's training pipeline supports adapting a speaker/voice using our own dataset; if not, select a trainable compatible architecture rather than assume “fine-tune” is trivial.
4. Export and test Android CPU inference before making it the default app engine.
5. For a first prototype, record a small pilot dataset (50–100 clips) and generate a baseline; for meaningful voice adaptation, scale to hours of clean speech, then run a GPU experiment. The pilot clips validate recording/text quality, not model quality.

## Known unresolved technical items
- Exact compatible training recipe for the chosen Kokoro/Hadra checkpoint.
- Full model/data provenance and commercial redistribution rights.
- Model file sizes and RAM peak.
- Android ONNX export path and operator support.
- Real-device speed, voice quality, and long-text chunking.
- Daridja Latin/Arabic text normalization and French code-switch tokenization.
