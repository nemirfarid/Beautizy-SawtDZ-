# Hadra-TTS Android integration — technical audit

Date: 2026-12-30  
Target: SawtDZ on Android, local synthesis, no PC/server/API account at runtime.

## Current app architecture

The app already has a synthesis abstraction at `TtsBackendClient.synthesize(...)`, repository orchestration, WAV history/playback/export, and an explicit system-TTS demo path. A local neural engine must be added as a separate backend, not pretend that Android's system voice is Algerian Daridja.

## Candidate Daridja model

**Hadra-TTS-piper** — https://huggingface.co/touati-kamel/Hadra-TTS-piper

Repo notes list Piper/VITS ONNX and three speaker IDs: 0 kahwa, 1 rawi, 2 loubna, at 22.05 kHz. Model is stated as MIT. Before commercial redistribution, check upstream dataset/voice rights and preserve all license notices.

Model format is Piper's `.onnx` + `.onnx.json`. The JSON contains phonemizer and synthesis settings; it is not automatically equivalent to sherpa-onnx's VITS `tokens.txt` / lexicon configuration. That frontend compatibility is a key integration risk.

## Android inference candidate: sherpa-onnx

Sherpa-ONNX provides Android native/JNI TTS, Kotlin APIs, offline VITS/Piper support, and model generation to WAV. It is a credible on-device runtime; it is not itself the Daridja voice model.

References:
- Android/Kotlin API and Piper model support: https://github.com/k2-fsa/sherpa-onnx
- Android TTS source: https://github.com/k2-fsa/sherpa-onnx/tree/master/android/SherpaOnnxTtsEngine
- Piper/VITS model examples: https://k2-fsa.github.io/sherpa/onnx/tts/pretrained_models/vits.html
- Maven/JitPack setup and Kotlin/Java TTS sample: https://k2-fsa.github.io/sherpa/onnx/java-api/maven-tts.html

## Implementation sequence (phone-only user; build via GitHub Actions)

1. Inspect actual HF repository contents and download metadata for Hadra-Piper: confirm direct model/config URLs, size, hash, phonemizer, symbol inventory, sample rate, speaker mapping, and commercial voice/data rights.
2. Add a pinned sherpa-onnx Android dependency and validate the Gradle build on a separate feature branch.
3. Add a model manager that downloads model + config + required frontend assets to app-private storage with progress, resume/retry, SHA-256 validation, and storage check. Keep weights out of the initial APK.
4. Add an offline synthesis backend. Initialize native TTS off the UI thread, map persona to speaker IDs 0/1/2, synthesize the entered Daridja, save a real 22.05 kHz WAV, and pass it through the app's existing history/player/export path.
5. Preserve demo preview as explicitly non-Daridja; never silently fall back to it after neural failure.
6. Add unit/contract tests and CI build; test on OPPO A18 / Android 15 for first-run download, offline repeat generation, 30–45s ad script, Arabic and Latin script, French code-switching, memory, and WAV validity.

## Current blocker

The public listing identifies model format, voices, and license, but this audit has not verified the actual downloadable ONNX/config files or the exact Piper phonemizer frontend compatibility with sherpa-onnx. That is the required next technical check. Guessing at a Piper config, adding an unverified native dependency, or producing an APK that merely compiles would risk another non-working result.

## Status

Audit and integration plan only. No on-device Daridja synthesis has been implemented or tested in this commit. Do not label any APK as working Daridja TTS until model/runtime integration and physical-device audio test pass.


## Verified Kotlin API details (upstream source checked 2026-12-30)

The upstream Android Kotlin wrapper exposes `OfflineTts(config)`, `generate(text, sid, speed)`, `sampleRate()`, `numSpeakers()`, and `GeneratedAudio.save(filename)`. Its VITS config expects model path, tokens path, optional lexicon, and frontend data; the helper `getOfflineTtsConfig(...)` wires a VITS model to `tokens.txt`. This is enough to implement an Android backend once the model files and text frontend are verified.

Upstream Android sample currently uses a JitPack dependency and the Piper phonemize library for Piper models without a lexicon. The Sherpa project has also discussed a major frontend change in 2026: removing espeak-ng / piper-phonemize and adding lexicon assets. Therefore, pinning an arbitrary “latest” Sherpa version or assuming Hadra's Piper JSON will work is unsafe. The chosen runtime version, phonemizer, tokens, lexicon, and ONNX must be tested as one compatible set.

## Verified references added during follow-up

- Official Kotlin TTS wrapper source: https://github.com/k2-fsa/sherpa-onnx/blob/master/android/SherpaOnnxAar/sherpa_onnx/src/main/java/com/k2fsa/sherpa/onnx/Tts.kt
- Official Android Piper demo Gradle dependency/frontend: https://github.com/k2-fsa/sherpa-onnx/blob/master/android/SherpaOnnxTts/app/build.gradle
- Official Piper model conversion and required files: https://k2-fsa.github.io/sherpa/onnx/tts/piper.html
- Sherpa JitPack example and release coordinate: https://github.com/k2-fsa/sherpa-onnx/issues/3585
- 2026 frontend migration discussion: https://github.com/k2-fsa/sherpa-onnx/issues/3731

## Follow-up status (2026-12-30)

I verified the upstream Kotlin API and the official Android sample's dependency strategy directly from Sherpa's repository. I also confirmed a current compatibility risk in Sherpa's Piper frontend evolution. No app code or Gradle dependency has been changed yet because the Hadra model's actual binary/config/frontend files could not be inspected through the connected GitHub repository access; adding a speculative runtime/model pairing would not constitute a real working Daridja integration.
