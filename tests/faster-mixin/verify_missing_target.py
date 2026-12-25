"""Check Forge missing-target handling against the original embedded Mixin."""
import json
import os
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile

from verify_mixin_config import JAVA, dependency, transform_libraries


def verify(archive):
    sources = Path(__file__).resolve().with_name("missing")
    with TemporaryDirectory() as tmp, ZipFile(archive) as jar:
        work = Path(tmp)
        mixin = jar.extract("boot/forge/sponge-mixin.jar", work)
        config = json.loads(jar.read("lazyyyyy.forge.classtransform.json"))
        name = "FabricUtilTransformer"
        if config["transformers"].count(name) != 1:
            raise AssertionError(f"Expected one Forge {name}")
        libs = [*transform_libraries(), dependency("com.google.guava", "guava", "31.1-jre"),
                dependency("com.google.code.gson", "gson", "2.11.0")]
        cp = os.pathsep.join(map(str, [work, mixin, *libs]))
        subprocess.run([Path(JAVA).with_name("javac"), "-proc:none", "-encoding", "UTF-8", "-cp", cp,
                        "-d", work, *sorted(sources.glob("*.java"))], cwd=work, check=True)
        services = work / "META-INF/services"
        services.mkdir(parents=True)
        for spi in ("IMixinService", "IGlobalPropertyService"):
            (services / ("org.spongepowered.asm.service." + spi)).write_text("OfflineService\n", encoding="ascii")
        (work / "missing.json").write_text(json.dumps({
            "required": True, "compatibilityLevel": "JAVA_17", "package": "optional", "mixins": ["Missing"],
        }), encoding="ascii")

        probe = [JAVA, "-Xverify:all", "-cp", cp, "MissingTarget"]
        target = "@Mixin target sekelsta.horse_colors.entity.AbstractHorseGenetic was not found"
        stock = subprocess.run(probe, cwd=work, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        if stock.returncode == 0 or "FAILED during PREPARE" not in stock.stdout or (
                "InvalidMixinException: " + target) not in stock.stdout:
            raise AssertionError(stock.stdout)
        subprocess.run([JAVA, "-cp", cp + os.pathsep + str(Path(archive).resolve()), "MissingTarget",
                        config["package"] + "." + name], cwd=work, check=True)
        patched = subprocess.run(probe, cwd=work, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        if patched.returncode or not any("WARN" in line and target in line for line in patched.stdout.splitlines()):
            raise AssertionError(patched.stdout)
        print(f"PASS {archive}: missing required target failed PREPARE before patch, warned after patch")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        raise SystemExit("Usage: verify_missing_target.py <merged.jar> [...]")
    for path in sys.argv[1:]:
        verify(path)
