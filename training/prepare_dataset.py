#!/usr/bin/env python3
"""Validate a consent-based Daridja speech manifest and create train/validation CSVs.

Standard-library only. This prepares metadata; it does not train, upload, or synthesize.
"""
from __future__ import annotations

import argparse
import csv
import hashlib
import random
import re
import wave
from pathlib import Path

REQUIRED = {"audio", "text", "speaker_id", "source", "license", "consent", "split"}
TEXT_KEY = re.compile(r"\s+")


def inspect_wav(path: Path) -> tuple[int, int, int, float]:
    with wave.open(str(path), "rb") as wav:
        channels = wav.getnchannels()
        sample_width = wav.getsampwidth()
        sample_rate = wav.getframerate()
        frames = wav.getnframes()
        duration = frames / sample_rate if sample_rate else 0
    return channels, sample_width, sample_rate, duration


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--root", required=True, type=Path)
    parser.add_argument("--out", required=True, type=Path)
    parser.add_argument("--seed", type=int, default=42)
    args = parser.parse_args()

    errors: list[str] = []
    rows: list[dict[str, str]] = []
    seen_text: set[str] = set()

    with args.manifest.open("r", encoding="utf-8-sig", newline="") as file:
        reader = csv.DictReader(file)
        if not reader.fieldnames or not REQUIRED.issubset(set(reader.fieldnames)):
            missing = REQUIRED - set(reader.fieldnames or [])
            raise SystemExit(f"Manifest missing columns: {', '.join(sorted(missing))}")
        for line, raw in enumerate(reader, start=2):
            row = {key: (raw.get(key) or "").strip() for key in REQUIRED}
            audio = (args.root / row["audio"]).resolve()
            try:
                audio.relative_to(args.root.resolve())
            except ValueError:
                errors.append(f"line {line}: audio path escapes dataset root")
                continue
            if not audio.is_file():
                errors.append(f"line {line}: missing audio {row['audio']}")
                continue
            if not row["text"] or not row["speaker_id"]:
                errors.append(f"line {line}: empty transcript or speaker_id")
                continue
            if row["consent"].lower() != "yes" or not row["license"]:
                errors.append(f"line {line}: consent=yes and a licence/rights note are mandatory")
                continue
            if not row["source"]:
                errors.append(f"line {line}: source is required")
                continue
            try:
                channels, width, rate, duration = inspect_wav(audio)
            except (wave.Error, OSError) as exc:
                errors.append(f"line {line}: invalid WAV ({exc})")
                continue
            if channels != 1 or width != 2 or rate not in (16000, 24000):
                errors.append(f"line {line}: expected mono 16-bit PCM at 16kHz or 24kHz")
                continue
            if not 1.0 <= duration <= 15.0:
                errors.append(f"line {line}: duration {duration:.2f}s outside 1–15s")
                continue
            key = TEXT_KEY.sub(" ", row["text"]).strip().casefold()
            if key in seen_text:
                errors.append(f"line {line}: duplicate transcript")
                continue
            seen_text.add(key)
            row["audio"] = str(audio)
            rows.append(row)

    if errors:
        print("Dataset validation FAILED:")
        for error in errors:
            print(f" - {error}")
        return 1
    if len(rows) < 20:
        print(f"Warning: only {len(rows)} clips; this is a smoke-test dataset, not enough for meaningful TTS training.")

    explicit = [r for r in rows if r["split"] in ("train", "validation")]
    invalid_split = [r for r in rows if r["split"] not in ("", "train", "validation")]
    if invalid_split:
        raise SystemExit("split must be blank, train, or validation")
    assigned = [r for r in rows if not r["split"]]
    random.Random(args.seed).shuffle(assigned)
    val_count = max(1, round(len(assigned) * 0.1)) if len(assigned) > 1 else 0
    for index, row in enumerate(assigned):
        row["split"] = "validation" if index < val_count else "train"

    train = [r for r in rows if r["split"] == "train"]
    validation = [r for r in rows if r["split"] == "validation"]
    if not train:
        raise SystemExit("No training rows")
    args.out.mkdir(parents=True, exist_ok=True)
    for name, subset in (("train.csv", train), ("validation.csv", validation)):
        with (args.out / name).open("w", encoding="utf-8", newline="") as file:
            writer = csv.DictWriter(file, fieldnames=sorted(REQUIRED | {"audio"}))
            writer.writeheader()
            writer.writerows(subset)
    print(f"OK: {len(train)} train / {len(validation)} validation clips")
    print("No audio was copied, uploaded, or committed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
