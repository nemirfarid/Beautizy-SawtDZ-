#!/usr/bin/env python3
"""CPU smoke test for the converted Hadra Piper ONNX model in GitHub Actions."""
from pathlib import Path
import wave

import sherpa_onnx
from piper_phonemize import phonemize_espeak

MODEL = "app/src/main/assets/hadra/model.onnx"
TOKENS = "app/src/main/assets/hadra/tokens.txt"
TEST_TEXT = "صحا خويا، راك مليح اليوم؟ واش راك داير فيها؟"

config = sherpa_onnx.OfflineTtsConfig(
    model=sherpa_onnx.OfflineTtsModelConfig(
        vits=sherpa_onnx.OfflineTtsVitsModelConfig(
            model=MODEL,
            tokens=TOKENS,
            noise_scale=0.667,
            noise_scale_w=0.8,
            length_scale=1.0,
        ),
        num_threads=2,
        debug=True,
    )
)
assert config.validate(), "Invalid Sherpa OfflineTtsConfig"
tts = sherpa_onnx.OfflineTts(config)
try:
    lang = tts.lang or "ar"
    phonemes = phonemize_espeak(TEST_TEXT, lang)
    token_sentences = [[symbol for symbol in sentence] for sentence in phonemes]
    generation = sherpa_onnx.GenerationConfig()
    generation.sid = 0
    generation.speed = 1.0
    generation.tokens = token_sentences
    audio = tts.generate("", generation)
    assert len(audio.samples) > 0, "Sherpa generated no audio samples"
    assert audio.sample_rate == 22050, f"Unexpected sample rate: {audio.sample_rate}"
    output = Path("hadra-ci-smoke-test.wav")
    import soundfile as sf
    sf.write(output, audio.samples, samplerate=audio.sample_rate)
    with wave.open(str(output), "rb") as wav:
        assert wav.getnframes() > 1000 and wav.getnchannels() == 1
    print(f"Hadra Darja smoke test PASS: {output} ({output.stat().st_size} bytes)")
finally:
    tts = None
