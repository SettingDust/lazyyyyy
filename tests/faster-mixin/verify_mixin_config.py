"""Run with python tests/faster-mixin/verify_mixin_config.py <merged.jar> and a JDK."""
import json
import os
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile


CACHE = Path(os.getenv("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"
JAVA = Path(os.environ["JAVA_HOME"]) / "bin/java" if "JAVA_HOME" in os.environ else "java"


def dependency(group, name, version):
    folder = CACHE / group / name / version
    jar = next(folder.glob(f"*/{name}-{version}.jar"), None)
    if not jar:
        raise FileNotFoundError(f"Missing cached dependency in {folder}")
    return jar


def transform_libraries():
    return [
        dependency("net.lenni0451.classtransform", name, "1.15.1-SNAPSHOT")
        for name in ("core", "mixinstranslator")
    ] + [
        dependency("org.ow2.asm", name, "9.9.1")
        for name in ("asm", "asm-tree", "asm-commons", "asm-util", "asm-analysis")
    ]


def verify(path):
    with TemporaryDirectory() as tmp, ZipFile(path) as jar:
        boot = jar.extract("boot/forge-like/lazyyyyy-mixin-boot.jar", tmp)
        replacement = jar.extract("boot/forge/sponge-mixin.jar", tmp)
        with ZipFile(boot) as shared:
            config = json.loads(shared.read("lazyyyyy.faster_mixin.classtransform.json"))
            entries = [t for t in config["transformers"] if t.startswith("resource_provider.MixinConfig")]
            if entries != ["resource_provider.MixinConfigGate"]:
                raise AssertionError(f"Unexpected MixinConfig transformers: {entries}")
            gate = config["package"] + "." + entries[0]
            shared.getinfo(gate.replace(".", "/") + ".class")
            shared.getinfo(config["package"].replace(".", "/") + "/resource_provider/MixinConfigTransformer.class")

        libraries = transform_libraries()
        original = dependency("org.spongepowered", "mixin", "0.8.5")
        probe = Path(__file__).with_name("VerifyMixinConfig.java")
        for version, mixin in (("0.8.5", original), ("0.8.7", replacement)):
            cp = os.pathsep.join(map(str, [boot, mixin, *libraries]))
            subprocess.run([JAVA, "-cp", cp, probe, gate, version], check=True)


if __name__ == "__main__":
    verify(sys.argv[1])
