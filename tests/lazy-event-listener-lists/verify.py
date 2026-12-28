"""Offline EventBus 6.2.33 checks. Run with Python 3.10+ and JAVA_HOME (JDK 17+)."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

import argparse
import json
from io import BytesIO
import os
from pathlib import Path
import subprocess
import tempfile
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
CACHE = Path(os.environ.get("GRADLE_USER_HOME", Path.home() / ".gradle")) / "caches/modules-2/files-2.1"


def artifact(group, name, version):
    filename = f"{name}-{version}.jar"
    jars = sorted((CACHE / group / name / version).glob(f"*/{filename}"))
    if len(jars) != 1:
        raise SystemExit(f"Expected one {filename} in {CACHE}, found {jars}")
    return str(jars[0])


def check_forge_variants(parent, path):
    with ZipFile(BytesIO(parent.read(path))) as jar:
        assert b"ForgeVariant: LexForge" in jar.read("META-INF/MANIFEST.MF"), path
        for nested in jar.namelist():
            if nested.endswith(".jar"):
                check_forge_variants(jar, nested)


def check_universal(bundle):
    release = bundle.parent.parent / (bundle.name.removesuffix("-forge.jar") + ".jar")
    dev = release.parent / "intermediates" / (release.stem + "-dev.jar")
    for archive in (release, dev):
        with ZipFile(archive) as jar:
            assert "META-INF/jarjar/forge-metadata.json" not in jar.namelist(), archive
            entries = json.loads(jar.read("META-INF/jarjar/metadata.json"))["jars"]
            variants = {"-forge-minecraft": b"LexForge", "-neoforge-merged": b"NeoForge"}
            assert len(entries) == len(variants), archive
            for suffix, variant in variants.items():
                entry, = (e for e in entries if e["identifier"]["artifact"].endswith(suffix))
                with ZipFile(BytesIO(jar.read(entry["path"]))) as mod:
                    assert b"ForgeVariant: " + variant in mod.read("META-INF/MANIFEST.MF"), archive
            for service in ("net.minecraftforge.forgespi.locating.IModLocator",
                            "net.neoforged.neoforgespi.locating.IModFileCandidateLocator"):
                assert "META-INF/services/" + service not in jar.namelist(), archive
            services = jar.read("META-INF/services/settingdust.preloading_tricks.api.PreloadingEntrypoint")
            assert sorted(services.decode().split()) == [
                "settingdust.lazyyyyy.forge.service.LazyyyyyForgeEntrypoint",
                "settingdust.lazyyyyy.neoforge.service.LazyyyyyNeoForgeEntrypoint",
            ], archive
            direct = [n for n in jar.namelist() if n.startswith("boot/") and n.count("/") == 1 and n.endswith(".jar")]
            assert direct == ["boot/lazyyyyy-fabric-boot.jar"], archive
            assert [n for n in jar.namelist() if n.endswith("/lazyyyyy-mixin-boot.jar")] == ["boot/forge-like/lazyyyyy-mixin-boot.jar"]
            assert "boot/neoforge/sponge-mixin.jar" not in jar.namelist(), archive


def packaged(java):
    bundle = max((ROOT / "build/libs/intermediates").glob("*-forge.jar"), key=lambda p: p.stat().st_mtime)
    check_universal(bundle)
    with ZipFile(bundle) as z:
        assert b"ClassTransformConfig:" not in z.read("META-INF/MANIFEST.MF")
        assert b"Automatic-Module-Name: lazyyyyy.bootstrap" in z.read("META-INF/MANIFEST.MF")
        prefix = "settingdust/lazyyyyy/bootstrap/"
        outer = [n for n in z.namelist() if n.startswith("settingdust/lazyyyyy/") and n.endswith(".class")]
        assert outer and all(n.startswith((prefix, "settingdust/lazyyyyy/forge/service/")) for n in outer), outer
        assert "lazyyyyy.listener_lists.classtransform.json" in z.namelist()
        assert "boot/forge/sponge-mixin.jar" in z.namelist()
        assert not any(n.startswith(prefix + "faster_mixin/") for n in outer)
        with ZipFile(BytesIO(z.read("boot/forge-like/lazyyyyy-mixin-boot.jar"))) as boot:
            assert prefix + "faster_mixin/FasterMixinEntrypoint.class" in boot.namelist()
        index = "META-INF/jarjar/metadata.json"
        mod, = json.loads(z.read(index))["jars"]
        assert mod["identifier"]["artifact"].endswith("-forge-minecraft")
        minecraft = mod["path"]
        mod_bytes = z.read(minecraft)
        with ZipFile(BytesIO(mod_bytes)) as inner:
            assert "lazyyyyy.forge.classtransform.json" not in inner.namelist()
            plugin = json.loads(inner.read("lazyyyyy.forge.mixins.json"))["plugin"]
            assert plugin == "settingdust.lazyyyyy.minecraft.LazyyyyyMixinPlugin"
            assert plugin.replace(".", "/") + ".class" in inner.namelist()
            assert not any(n.startswith(prefix) and n.endswith(".class") for n in inner.namelist())
            assert b"ForgeVariant: LexForge" in inner.read("META-INF/MANIFEST.MF")
            libraries = json.loads(inner.read(index))["jars"]
            assert {lib["identifier"]["artifact"] for lib in libraries} >= {"mixinextras-forge", "mixinsquared-forge"}
            for lib in libraries:
                check_forge_variants(inner, lib["path"])
        assert not any(n.endswith(("ListenerListService.class", "ListenerListEntrypoint.class",
                                   "ListenerListPatch.class")) for n in z.namelist())
    pt, = (CACHE / "settingdust.preloading_tricks/PreloadingTricks/4.0.0").glob("*/PreloadingTricks-4.0.0-platform-forge-modlauncher.jar")
    deps = [
        artifact("net.minecraftforge", "eventbus", "6.2.33"),
        artifact("net.minecraftforge", "fmlloader", "1.20.1-47.4.29"),
        artifact("net.minecraftforge", "forgespi", "7.0.1"),
        artifact("cpw.mods", "modlauncher", "10.0.9"),
        artifact("cpw.mods", "securejarhandler", "2.1.10"),
        artifact("net.jodah", "typetools", "0.6.3"),
        artifact("net.sf.jopt-simple", "jopt-simple", "5.0.4"),
        artifact("com.mojang", "logging", "1.1.1"),
        artifact("org.slf4j", "slf4j-api", "2.0.7"),
        artifact("com.google.guava", "guava", "31.1-jre"),
        artifact("com.google.code.gson", "gson", "2.10.1"),
        *(artifact("org.ow2.asm", n, "9.7.1") for n in ("asm", "asm-tree", "asm-commons", "asm-analysis", "asm-util")),
        *(artifact("org.apache.logging.log4j", n, "2.22.1") for n in ("log4j-api", "log4j-core")),
    ]

    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        (work / "log4j2.xml").write_text('<Configuration><Loggers><Root level="off"/></Loggers></Configuration>')
        with ZipFile(pt) as z:
            for name in z.namelist():
                if name.startswith("libs/boot/") and name.endswith(".jar"):
                    deps.append(z.extract(name, work))
        cp = os.pathsep.join([tmp, str(bundle), str(pt), *deps])
        subprocess.run([java / "javac", "-proc:none", "--release", "17", "-cp", cp,
                        "-d", tmp, HERE / "Packaged.java", HERE / "ListenerListTest.java"], check=True)
        with ZipFile(work / "test.jar", "w") as z:
            z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\nPremain-Class: Packaged\nCan-Retransform-Classes: true\n\n")
            z.write(work / "Packaged.class", "Packaged.class")
        config = work / "config/lazyyyyy/early.properties"
        mod_file = work / "forgeMod.jar"
        mod_file.write_bytes(mod_bytes)
        config.parent.mkdir(parents=True)
        for value in (None, "false", "default", "true"):
            if value:
                config.write_text(f"lazy_event_listener_lists={value}\n")
            subprocess.run([java / "java", "-ea", "-Xverify:all", "-javaagent:test.jar",
                            "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
                            "--add-opens=java.base/java.util.jar=ALL-UNNAMED", "-cp", cp,
                            "Packaged", "vanilla" if value == "false" else "capacity", mod_file],
                           cwd=work, check=True, timeout=90)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--vanilla-only", action="store_true", help="check the reference JVM only")
    args = parser.parse_args()
    java = Path(os.environ["JAVA_HOME"]) / "bin"
    jars = [
        artifact("net.minecraftforge", "eventbus", "6.2.33"),
        artifact("net.jodah", "typetools", "0.6.3"),
        artifact("org.ow2.asm", "asm", "9.7.1"),
        artifact("org.ow2.asm", "asm-tree", "9.7.1"),
        artifact("org.ow2.asm", "asm-commons", "9.7.1"),
        artifact("org.apache.logging.log4j", "log4j-api", "2.22.1"),
        artifact("org.apache.logging.log4j", "log4j-core", "2.22.1"),
    ]
    sources = [HERE / "ListenerListTest.java"]
    with tempfile.TemporaryDirectory(prefix="listener-lists-") as tmp:
        cp = os.pathsep.join([tmp, *jars])
        subprocess.run([java / "javac", "-proc:none", "--release", "17", "-cp", cp, "-d", tmp, *sources], check=True)
        jvm = [java / "java", "-ea", "-Xverify:all", "-cp"]
        subprocess.run([*jvm, cp, "ListenerListTest", "vanilla"], check=True, timeout=90)
    if not args.vanilla_only:
        packaged(java)


if __name__ == "__main__":
    main()
