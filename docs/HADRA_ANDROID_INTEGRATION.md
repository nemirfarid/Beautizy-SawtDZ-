# Hadra-TTS Android integration — technical audit

Date: 2026-12-30  
Target: SawtDZ on Android, local synthesis, no PC/server/API account at runtime.

## Decision

Do **not** replace the current demo with a fake “AI generated” result. The app currently has a real backend client and a clearly labeled system-TTS preview. A true on-device Daridja engine needs a native inference runtime, the model and its matching text/phoneme frontend, voice selection, WAV output, and device testing.

## Best candidate to investigate

**Hadra-TTS-piper** — https://huggingface.co/touati-kamel/Hadra-TTS-piper

The project documentation in the current repo describes it as Piper/VITS ONNX, MIT, with three voice IDs:
- 0 — kahwa
- 1 — rawi
- 2 — loubna

Model format should be a Piper-compatible `.onnx` plus `.onnx.json` configuration. This is the most plausible path for a local Android CPU engine, rather than the PyTorch Hadra-Kokoro 82M checkpoint.

## Android route

1. Obtain and inspect the actual Hadra-Piper ONNX model and JSON config. Confirm tokenizer/phonemizer requirements, file sizes, sample rate, speaker IDs, and license notices.
2. Integrate a compatible Android ONNX inference runtime (candidate: sherpa-onnx Android AAR / Piper VITS support). Check that this exact exported model/config is accepted; “Piper ONNX” alone does not guarantee compatibility.
3. Package runtime binaries and download the voice model once on first use into app-private storage. Show download size/progress, checksum, retry, and offline-ready status. Do not bundle large weights into the initial APK.
4. Add a Daridja backend implementation behind the existing synthesis interface. Keep synthesis on a background dispatcher; map the 3 persona IDs to voice choices; convert returned PCM to WAV using the app's existing audio/export pipeline.
5. If model/runtime fails, display a truthful error and preserve the current system preview as a separate, explicitly non-Daridja option.
6. Validate on OPPO A18 / Android 15: cold load, first synthesis, repeat synthesis, 30–45 second ad script, memory peak, storage use, airplane-mode synthesis, French loanwords, Arabic-script and Latin-script Daridja, cancellation, WAV playback/export.

## Important blockers before implementation

- The model card's claimed MIT license must be preserved, and upstream training dataset/voice rights should be checked before commercial redistribution.
- No model files or native Android inference engine are currently included in this repository.
- The existing Python/FastAPI backend guide is not a phone-only solution.
- The 82M Hadra-Kokoro checkpoint uses a Python/PyTorch pipeline and is not a drop-in Android runtime.
- A successful Gradle build alone cannot prove Daridja inference works. This feature must be verified by generating and listening to a real WAV on a physical Android device.

## Related sources

- Hadra-TTS Kokoro model card (Daridja + French code-switching, Apache-2.0): https://huggingface.co/touati-kamel/Hadra-TTS-kokoro
- Hadra-TTS Piper model: https://huggingface.co/touati-kamel/Hadra-TTS-piper
- Sherpa-ONNX Piper TTS documentation: https://k2-fsa.github.io/sherpa/onnx/tts/piper.html
- Sherpa-ONNX Android demo: https://github.com/icommori/sherpa_tts_android_demo

## Status

Audit only. No on-device Daridja synthesis has been implemented or tested in this commit. Do not label this branch or any APK as working Daridja TTS until the model/runtime integration and physical-device audio test pass.
