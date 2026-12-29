#!/usr/bin/env python3
"""Check that the built mod matches the exact version and excludes GameTests."""
import argparse
import re
import tomllib
import zipfile
from pathlib import Path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version", help="Exact Git tag or Gradle mod_version")
    args = parser.parse_args()
    version = args.version
    if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._+\-]{0,127}", version):
        parser.error("invalid mod version")
    jar = Path("build/libs") / f"jigsawPP-{version}.jar"
    with zipfile.ZipFile(jar) as archive:
        metadata = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode())
        mods = [mod for mod in metadata["mods"] if mod.get("modId") == "jigsaw_pp"]
        if len(mods) != 1 or mods[0].get("version") != version:
            raise SystemExit(f"Mod metadata version does not match {version!r}: {mods!r}")
        names = archive.namelist()
        if not any(n.startswith("net/svisvi/jigsawpp/") and n.endswith(".class") for n in names):
            raise SystemExit("No mod classes in JAR")
        if any(n.startswith("net/svisvi/jigsawpp/gametest/") for n in names):
            raise SystemExit("GameTests must not be in the published JAR")
    print(f"Verified {jar}: {version}")


if __name__ == "__main__":
    main()
