"""Verify that only Forge redirects Mixin bytecode reads in a merged jar."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

import json
import sys
from io import BytesIO
from zipfile import ZipFile


REDIRECTS = {"ClassInfoTransformer", "MixinInfoTransformer"}
SHARED = "lazyyyyy.faster_mixin.classtransform.json"


def verify(path):
    with ZipFile(path) as jar:
        forge = json.loads(jar.read("lazyyyyy.forge.classtransform.json"))
        for name in REDIRECTS:
            assert forge["transformers"].count(name) == 1, name
            assert forge["package"].replace(".", "/") + f"/{name}.class" in jar.namelist(), name
        neo = json.loads(jar.read("lazyyyyy.neoforge.classtransform.json"))
        assert REDIRECTS.isdisjoint(neo["transformers"])
        for entry in ("boot/lazyyyyy-fabric-boot.jar", "boot/forge-like/lazyyyyy-mixin-boot.jar"):
            with ZipFile(BytesIO(jar.read(entry))) as boot:
                shared = json.loads(boot.read(SHARED))
                assert REDIRECTS.isdisjoint(shared["transformers"]), entry
                assert not any(p.endswith(("/ClassInfoTransformer.class", "/MixinInfoTransformer.class"))
                               for p in boot.namelist()), entry
                if entry.startswith("boot/forge-like/"):
                    assert "settingdust/lazyyyyy/bootstrap/faster_mixin/util/ClassNodeReader.class" in boot.namelist()
    print(f"PASS {path}: Forge-only bytecode redirects")


if __name__ == "__main__":
    if not sys.argv[1:]:
        sys.exit("Usage: python verify_reader.py <merged.jar> ...")
    for archive in sys.argv[1:]:
        verify(archive)
