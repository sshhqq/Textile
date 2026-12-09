#!/usr/bin/env python3
"""Validate Textile terms.json: count, categories, ids, fields, features, images."""
import json
import sys
from collections import Counter
from pathlib import Path

SPECIAL = {
    "cotton", "flax", "silk", "wool", "polyester", "nylon", "spandex",
    "denim", "knitted", "woven", "dyeing", "printing", "yarn",
    "color_fastness", "moisture_regain",
}
CATEGORIES = {"fiber", "fabric", "craft", "testing"}
# The task lists 13 fields per term (id .. image).
FIELDS = [
    "id", "nameZh", "nameEn", "pinyin", "category", "tagline",
    "definition", "features", "uses", "confusion",
    "exampleEn", "exampleZh", "image",
]

def main() -> int:
    default = Path(__file__).resolve().parents[1] / "app/src/main/assets/terms.json"
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else default
    errors = []
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        print(f"FAIL: JSON cannot be parsed: {exc}")
        return 1
    if not isinstance(data, dict) or set(data) != {"version", "terms"}:
        errors.append("top level must be exactly {version, terms}")
    if data.get("version") != 1:
        errors.append("version must be 1")
    terms = data.get("terms")
    if not isinstance(terms, list):
        print("FAIL: terms must be a list")
        return 1
    if len(terms) != 100:
        errors.append(f"total must be 100, got {len(terms)}")
    counts = Counter(t.get("category") for t in terms if isinstance(t, dict))
    for cat in sorted(CATEGORIES):
        if counts.get(cat, 0) != 25:
            errors.append(f"category {cat} must have 25, got {counts.get(cat, 0)}")
    ids = [t.get("id") for t in terms if isinstance(t, dict)]
    if len(ids) != len(set(ids)):
        dup = [i for i, c in Counter(ids).items() if c > 1]
        errors.append(f"duplicate ids: {dup}")
    for t in terms:
        if not isinstance(t, dict):
            errors.append(f"term is not an object: {t!r}")
            continue
        tid = t.get("id", "<missing id>")
        if list(t.keys()) != FIELDS:
            errors.append(f"{tid}: fields must be exactly {FIELDS}, got {list(t.keys())}")
        for field in FIELDS:
            value = t.get(field)
            if field == "features":
                if not isinstance(value, list) or not 3 <= len(value) <= 4:
                    errors.append(f"{tid}: features must have 3-4 items")
                elif any(not isinstance(x, str) or not x.strip() for x in value):
                    errors.append(f"{tid}: features items must be non-empty strings")
            elif not isinstance(value, str) or not value.strip():
                errors.append(f"{tid}: {field} must be a non-empty string")
        if t.get("category") not in CATEGORIES:
            errors.append(f"{tid}: invalid category {t.get('category')!r}")
        expected_image = f"{tid}.webp" if tid in SPECIAL else f"cat_{t.get('category')}.webp"
        if t.get("image") != expected_image:
            errors.append(f"{tid}: image must be {expected_image}, got {t.get('image')!r}")
    if errors:
        print(f"FAIL: {len(errors)} error(s)")
        for e in errors:
            print(f" - {e}")
        return 1
    print(f"OK: {path}")
    print(f"total=100 categories={dict(sorted(counts.items()))} unique_ids={len(set(ids))}")
    print(f"fields_per_term={len(FIELDS)} features=3-4 image_rules=ok json=ok")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
