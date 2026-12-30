#!/usr/bin/env python3
"""Convert the upstream Hadra Piper ONNX into Sherpa-ONNX VITS format.

Mirrors the official Sherpa Piper conversion recipe:
https://k2-fsa.github.io/sherpa/onnx/tts/piper.html
The upstream model and its config are fetched in CI; no weights are committed to Git.
"""
import json
from pathlib import Path
import onnx

MODEL = Path("app/src/main/assets/hadra/model.onnx")
CONFIG = Path("app/src/main/assets/hadra/model.onnx.json")
TOKENS = Path("app/src/main/assets/hadra/tokens.txt")


def main() -> None:
    if not MODEL.is_file() or not CONFIG.is_file():
        raise SystemExit("Expected Hadra model.onnx and model.onnx.json in app/src/main/assets/hadra")
    config = json.loads(CONFIG.read_text(encoding="utf-8"))
    id_map = config.get("phoneme_id_map")
    if not isinstance(id_map, dict) or not id_map:
        raise SystemExit("Piper config missing phoneme_id_map")
    with TOKENS.open("w", encoding="utf-8") as out:
        for symbol, ids in sorted(id_map.items(), key=lambda item: item[1][0]):
            if symbol == "\\n":
                continue
            out.write(f"{symbol} {ids[0]}\\n")

    model = onnx.load(str(MODEL))
    # Replace metadata rather than appending duplicates on repeated CI runs.
    del model.metadata_props[:]
    metadata = {
        "model_type": "vits",
        "comment": "piper",
        "language": config["language"]["name_english"],
        "voice": config["espeak"]["voice"],
        "has_espeak": 1,
        "n_speakers": config["num_speakers"],
        "sample_rate": config["audio"]["sample_rate"],
    }
    for key, value in metadata.items():
        entry = model.metadata_props.add()
        entry.key = key
        entry.value = str(value)
    onnx.save(model, str(MODEL))
    print(f"Prepared Hadra Piper model: {MODEL.stat().st_size} bytes")
    print(f"Metadata: {metadata}; token count: {len(id_map)}")


if __name__ == "__main__":
    main()
