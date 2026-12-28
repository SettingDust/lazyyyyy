"""Run the packaged Forge reader with both interface versions and both provider ABIs."""
import os
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile

from verify_mixin_config import JAVA, dependency


def verify(archive):
    sources = Path(__file__).resolve().with_name("reader")
    original = dependency("org.spongepowered", "mixin", "0.8.5")
    asm = [dependency("org.ow2.asm", name, "9.9.1") for name in ("asm", "asm-tree")]
    with TemporaryDirectory() as work, ZipFile(archive) as jar:
        boot = jar.extract("boot/forge-like/lazyyyyy-mixin-boot.jar", work)
        replacement = jar.extract("boot/forge/sponge-mixin.jar", work)

        def classpath(mixin):
            return os.pathsep.join(map(str, [work, mixin, boot, *asm]))

        javac = [Path(JAVA).with_name("javac"), "-proc:none", "-d", work, "-cp"]
        subprocess.run([*javac, classpath(original), sources / "LegacyProvider.java"], check=True)
        subprocess.run([*javac, classpath(replacement), sources / "ModernProvider.java",
                        sources / "VerifyClassNodeReader.java"], check=True)
        for version, mixin in (("0.8.5", original), ("0.8.7", replacement)):
            subprocess.run([JAVA, "-Xverify:all", "-cp", classpath(mixin), "VerifyClassNodeReader", version], check=True)


if __name__ == "__main__":
    verify(sys.argv[1])
