#!/usr/bin/env python3
"""Merge Worldwide UI metadata with OpenBareMap's Android release catalogue."""

from __future__ import annotations

import argparse
import json
from pathlib import Path


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser()
    parser.add_argument("--worldwide", type=Path, required=True)
    parser.add_argument("--releases", type=Path, required=True)
    parser.add_argument("--regions", type=Path, required=True)
    parser.add_argument("--groups", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    worldwide = json.loads(args.worldwide.read_text())
    releases = json.loads(args.releases.read_text())

    if not isinstance(worldwide, list) or not worldwide:
        raise SystemExit("Worldwide catalogue must be a non-empty JSON array")
    if releases.get("format") != "openbaremap-app-bundle-catalog-v1":
        raise SystemExit("Unsupported OpenBareMap release catalogue")

    versions = releases["mapVersions"]
    release_regions = releases["regions"]
    metadata_by_id = {region["id"]: region for region in worldwide}
    existing_groups = {
        region["group"]["title"]: region["group"]
        for region in worldwide
        if region.get("group")
    }
    group_by_region: dict[str, dict] = {}
    for order, group in enumerate(json.loads(args.groups.read_text())):
        group_record = existing_groups.get(group["label"])
        if group_record is None:
            raise SystemExit(f"No Worldwide group metadata for {group['label']}")
        if group_record["order"] != order:
            raise SystemExit(f"Unexpected group order for {group['label']}")
        for region_id in group["regions"]:
            if region_id in group_by_region:
                raise SystemExit(f"Region belongs to two groups: {region_id}")
            group_by_region[region_id] = group_record

    android_regions: list[dict] = []
    for region_id in release_regions:
        android = release_regions.get(region_id, {}).get("android")
        if android is None:
            raise SystemExit(f"No Android bundle for {region_id}")

        metadata = metadata_by_id.get(region_id)
        if metadata is None:
            metadata = new_region_metadata(region_id, args.regions, group_by_region)
        region = dict(metadata)
        region.update(
            version=versions[region_id],
            url=android["url"],
            sha256=android["sha256"],
            bytes=android["bytes"],
        )
        if "/android/" not in region["url"] or not region["url"].endswith("-Android-Bundle.zip"):
            raise SystemExit(f"Unexpected Android URL for {region_id}")
        android_regions.append(region)

    android_regions.sort(key=lambda item: (item["group"]["order"], item["title"].casefold()))
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(android_regions, indent=2, sort_keys=True) + "\n")
    print(f"Wrote {len(android_regions)} Android map regions to {args.output}")


def new_region_metadata(region_id: str, regions: Path, group_by_region: dict[str, dict]) -> dict:
    profile_path = regions / region_id / "region.json"
    if not profile_path.is_file():
        raise SystemExit(f"No region definition for {region_id}")
    profile = json.loads(profile_path.read_text())
    if profile.get("id", region_id) != region_id:
        raise SystemExit(f"Wrong region definition for {region_id}")
    group = group_by_region.get(region_id)
    if group is None:
        raise SystemExit(f"No catalogue group for {region_id}")

    metadata = {
        "id": region_id,
        "title": profile["label"],
        "bounds": profile["bounds"],
        "group": group,
    }
    coverage_path = regions / region_id / "coverage.geojson"
    if coverage_path.is_file():
        polygons: list = []
        collection = json.loads(coverage_path.read_text())
        for feature in collection.get("features", []):
            geometry = feature.get("geometry") or {}
            if geometry.get("type") == "Polygon":
                polygons.append(geometry["coordinates"])
            elif geometry.get("type") == "MultiPolygon":
                polygons.extend(geometry["coordinates"])
            else:
                raise SystemExit(f"Unsupported coverage geometry for {region_id}")
        if polygons:
            metadata["coveragePolygons"] = polygons
    return metadata


if __name__ == "__main__":
    main()
