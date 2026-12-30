# SAWTDZ NATIVE — Original Algerian Daridja voice engine

## Mission
Build an original, brand-owned Algerian Daridja TTS identity for SawtDZ, initially focused on premium BEAUTIZY ad narration. The target is natural Algerian speech with Daridja/French code-switching, clean pronunciation, expressive but controlled delivery, and a path to Android offline inference.

This is a project specification and data-preparation stage, not a claim that a trained voice model or Android runtime already exists.

## Product stages
1. **Dialect/data foundation:** curate text in authentic Algerian Daridja (Latin and Arabic scripts where useful), annotate pronunciation variants, French/Arabic code-switch boundaries, punctuation, and intended delivery.
2. **Voice dataset:** record a contracted or consenting Algerian voice talent reading the curated scripts in a quiet room. Obtain written consent specifically covering model training, synthetic voice generation, commercial use, and distribution. Keep source audio private and track consent/licence per recording.
3. **Baseline benchmark:** compare public Daridja-capable checkpoints (including EL-HARRACHI-Lite and KasbahTTS) only after checking the exact checkpoint, tokenizer/phoneme frontend, code, dataset and commercial-use terms. Do not use scraped videos, podcasts, celebrities, or private recordings without permission.
4. **Brand voice adaptation:** use the legally compatible checkpoint with the licensed dataset to fine-tune / adapt one distinct SawtDZ voice. A model is not “ours” merely because its label or app name changed; document base-model provenance and training contribution.
5. **Quality gates:** native Algerian listeners review blind samples for dialect authenticity, intelligibility, prosody, French transitions, and artifacts. Fix dataset/text normalization before scaling training.
6. **Export & mobile:** test a compatible ONNX export and CPU inference on Android. Verify model size, RAM, latency and quality on a real OPPO A18. Keep the engine behind a clean interface; never label Android system TTS as Daridja.
7. **Release:** publish model card, dataset statement, provenance, consent status, licence, known limits, checksums and sample audio before enabling commercial distribution.

## First target
- One premium feminine Algerian voice for BEAUTIZY ads.
- 24 kHz preferred if supported by the selected architecture; otherwise train/export at the model's native sample rate.
- 1–2 sentence preview, short advertising paragraphs, WAV export.
- Daridja plus natural French words and brand/product names.
- Emotion control starts with neutral / warm / energetic; avoid exaggerated synthetic “radio” delivery.

## Dataset requirements
- Begin with a clean, single-speaker set from one consenting voice talent for a consistent first voice.
- Aim for 5–10 hours of carefully recorded, well-transcribed speech for an initial adaptation experiment; 15–30+ hours may be needed for a more robust original model/voice, depending on architecture and starting checkpoint. These are planning ranges, not guarantees.
- Record in a quiet room with fixed microphone distance and gain. No music, reverb, compression, or background noise in the training master.
- Each audio clip should contain one utterance, typically 2–12 seconds, with exact transcript and stable speaker ID.
- Include everyday Daridja, short/long sentences, questions, numbers, dates, prices, salon/beauty vocabulary, and Daridja–French switching. Avoid over-representing ad slogans.
- Keep raw masters; use derived clean clips for training. Never mix multiple speakers into the first voice dataset unless the architecture and speaker labels explicitly support it.

## Legal / ethical data rules
- Public availability is not permission to train on a person's voice.
- Do not scrape YouTube, TikTok, Instagram, films, radio or podcasts for voice samples without explicit permission and compatible rights.
- Record source, rights holder, licence, consent scope, date, and restrictions for every dataset item.
- Commercial release requires checking both the base model and its training data licences, plus voice talent consent. Community or research licences may prohibit commercial use.
- Support deletion/withdrawal terms for the talent and keep an auditable source list.

## Current repository status
- Existing Android app has Daridja text tools, WAV history/export and backend interfaces.
- Existing system-TTS preview is explicitly non-Daridja and must remain labelled as a preview.
- No original SawtDZ Native model weights, training dataset, ONNX export, or on-device Daridja inference is included yet.
- Next technical milestone: validate one legally usable base checkpoint and its complete inference frontend; prepare a licensed dataset; run a small GPU fine-tuning/export experiment outside the phone; then integrate only after the model can generate real Daridja audio.

## Definition of done for first voice
- Model produces real Daridja audio from app-entered text without a remote inference API.
- 30 fixed test prompts pass human listening review; pronunciation issues are logged and fixed.
- WAV sample rate, duration and peak level are valid; no silent or fake output.
- Android build passes CI, model assets have checksums, and an actual device test confirms playback/export.
- Model card and licensing/consent records are complete.
