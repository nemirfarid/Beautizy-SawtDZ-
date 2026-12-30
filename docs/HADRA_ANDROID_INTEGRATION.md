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
