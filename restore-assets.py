#!/usr/bin/env python3
"""Restore binary assets (fonts, images, icons, Gradle wrapper jar).

Binary files are stored base64-encoded under assets-base64/ in this
repository; run this once after cloning, before building:

    python3 restore-assets.py
"""
import base64
import pathlib

root = pathlib.Path(__file__).resolve().parent
src = root / "assets-base64"
count = 0
for b64 in sorted(src.rglob("*.b64")):
    rel = b64.relative_to(src)
    out = root / str(rel)[: -len(".b64")]
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(base64.b64decode(b64.read_text()))
    print("restored", out.relative_to(root))
    count += 1
print(f"Done: {count} files restored.")
