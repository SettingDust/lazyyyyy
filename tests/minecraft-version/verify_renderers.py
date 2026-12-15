"""Python 3.11+: pass one or more universal release/dev JAR paths."""
import argparse
import json
import tomllib
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile


MAP = "renderer_providers"
EXPECTED = {
    "fabric-20.1": {MAP},
    "fabric-21.1": {MAP},
    "fabric-26.1": {MAP, "26", "26.1"},
    "fabric-26.2": {MAP, "26", "26.2"},
    "fabric-26.3": {MAP, "26", "26.2"},
    "fabric-26.4": {"26", "26.2", "26.4"},
    "forgeMod": {MAP},
    "neoforgeMerged": {MAP, "26", "26.1", "26.2", "26.4"},
}
MIXINS = {
    MAP: ["EntityRenderersMixin", "BlockEntityRenderersMixin"],
    "26.1": ["v26/async/LevelRendererMixin"],
    "26.2": ["v26/async/LevelExtractorMixin"],
    "26.4": ["v264/EntityRenderersMixin", "v264/BlockEntityRenderersMixin"],
}


def registrations(jar, target):
    if target.startswith("fabric-"):
        configs = json.loads(jar.read("fabric.mod.json"))["mixins"]
        return [c if isinstance(c, str) else c["config"] for c in configs]
    if target == "neoforgeMerged":
        metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
        return [c["config"] for c in metadata["mixins"]]
    manifest = jar.read("META-INF/MANIFEST.MF").decode().replace("\r\n ", "")
    return manifest.split("MixinConfigs: ")[1].splitlines()[0].split(",")


def check(jar, target):
    files = set(jar.namelist())
    configs = registrations(jar, target)
    applied = []
    for config in configs:
        data = json.loads(jar.read(config))
        for name in data.get("client", []) + data.get("mixins", []):
            applied.append((data["package"] + "." + name).replace(".", "/") + ".class")
    assert not set(applied) - files, (target, set(applied) - files)
    for tag in {"26", *MIXINS}:
        expected = tag in EXPECTED[target]
        config = f"lazyyyyy.minecraft.{tag}.mixins.json"
        assert (config in files) == expected and configs.count(config) == expected, (target, config)
        for name in MIXINS.get(tag, []):
            prefix, _, suffix = name.partition("/")
            path = (prefix + "/" if suffix else "") + "lazy_entity_renderers/" + (suffix or name)
            cls = f"settingdust/lazyyyyy/mixin/minecraft/{path}.class"
            assert (cls in files) == expected and applied.count(cls) == expected, (target, cls)
    service = "META-INF/services/settingdust.lazyyyyy.minecraft.lazy_entity_renderers."
    for api in ("EntityRendererMapFactory", "BlockEntityRendererMapFactory", "RendererEventSet", "LazyEntityRenderersConfig"):
        providers = jar.read(service + api).decode().splitlines()
        assert len(providers) == (2 if target == "neoforgeMerged" else 1), (target, api, providers)
        for provider in providers:
            assert provider.replace(".", "/") + ".class" in files, (target, provider)
    assert "META-INF/services/settingdust.lazyyyyy.minecraft.LazyEntityRenderersConfig" not in files, target


def verify(path):
    with ZipFile(path) as root:
        for target in EXPECTED:
            names = [p for p in root.namelist() if p.startswith("META-INF/jars/")
                     and p.endswith((f"-{target}.jar", f"-{target}-dev.jar"))]
            assert len(names) == 1, (target, names)
            with ZipFile(BytesIO(root.read(names[0]))) as jar:
                check(jar, target)
    print(f"PASS {path}: {len(EXPECTED)} renderer targets")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jars", type=Path, nargs="+")
    for archive in parser.parse_args().jars:
        verify(archive)
