"""Python 3.11+: pass one or more universal release/dev JAR paths."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

import argparse
import json
import subprocess
import sys
import tomllib
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile


MAP = "renderer_providers"
EXPECTED = {
    "fabric-20.1": {MAP},
    "fabric-21.1": {MAP},
    "fabric-26": {MAP, "26", "26.1", "26.2", "26.4"},
    "forgeMod": {MAP},
    "neoforgeMerged": {MAP, "26", "26.1", "26.2", "26.4"},
}
MIXINS = {
    MAP: ["EntityRenderersMixin", "BlockEntityRenderersMixin"],
    "26.1": ["v26/async/LevelRendererMixin"],
    "26.2": ["v26/async/LevelExtractorMixin"],
    "26.4": ["v264/EntityRenderersMixin", "v264/BlockEntityRenderersMixin"],
}
OPTIONAL_MIXINS = {
    "forgeMod": [
        ("GeckoLibCacheMixin", "geckolib", "software/bernie/geckolib/cache/GeckoLibCache"),
        ("WariumTracerMixin", "crusty_chunks", "net/mcreator/crustychunks/procedures/ProjectilesTracersProcedure"),
    ],
    "neoforgeMerged": [
        ("KubeHighlightMixin", "kubejs", "dev/latvian/mods/kubejs/client/highlight/HighlightRenderer"),
        ("WariumTracerMixin", "wariumce", "com/wariumce/procedures/ProjectilesTracersProcedure"),
    ],
}


def utf8_constant(text):
    value = text.encode("ascii")
    return b"\x01" + len(value).to_bytes(2, "big") + value


def registrations(jar, target):
    if target.startswith("fabric-"):
        configs = json.loads(jar.read("fabric.mod.json"))["mixins"]
        return [c if isinstance(c, str) else c["config"] for c in configs]
    if target == "neoforgeMerged":
        metadata = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
        return [c["config"] for c in metadata["mixins"]]
    manifest = jar.read("META-INF/MANIFEST.MF").decode().replace("\r\n ", "")
    return manifest.split("MixinConfigs: ")[1].splitlines()[0].split(",")


def check_modernfix(jar, target, configs):
    mixin = "settingdust/lazyyyyy/forgelike/minecraft/mixin/compat/modernfix/LivingEntityRendererMixin.class"
    if target.startswith("fabric-"):
        assert not any("modernfix" in c for c in configs), target
        assert mixin not in jar.namelist(), target
        return
    forge = target == "forgeMod"
    loader = "forge" if forge else "neoforge"
    config = f"lazyyyyy.{loader}.modernfix.mixins.json"
    assert [c for c in configs if "modernfix" in c] == [config], target
    plugin = json.loads(jar.read(config))["plugin"]
    assert plugin.endswith(".ModernFixPlugin20" if forge else ".ModernFixPluginNeoForge"), plugin
    assert plugin.replace(".", "/") + ".class" in jar.namelist(), plugin
    assert jar.namelist().count(mixin) == 1 and b"handleOffThreadLayerAdd" in jar.read(mixin), target
    index = "META-INF/jarjar/metadata.json"
    adapter, = [lib for lib in json.loads(jar.read(index))["jars"]
                if lib["identifier"]["artifact"] == f"mixinsquared-{loader}"]
    with ZipFile(BytesIO(jar.read(adapter["path"]))) as wrapper:
        core, = json.loads(wrapper.read(index))["jars"]
        with ZipFile(BytesIO(wrapper.read(core["path"]))) as api:
            assert "com/bawnorton/mixinsquared/TargetHandler.class" in api.namelist()
            assert "com/bawnorton/mixinsquared/api/MixinCanceller.class" in api.namelist()


def check(jar, target):
    files = set(jar.namelist())
    configs = registrations(jar, target)
    check_modernfix(jar, target, configs)
    if target == "fabric-26":
        metadata = json.loads(jar.read("fabric.mod.json"))
        assert metadata["depends"]["minecraft"] == [f">=26.{i} <26.{i+1}" for i in range(1, 5)]
        assert len(configs) == len(set(configs))
        assert len([n for n in files if n.endswith(".kotlin_module")]) == 1
        assert len(files) == len(jar.namelist())
    applied = []
    for config in configs:
        data = json.loads(jar.read(config))
        for name in data.get("client", []) + data.get("mixins", []):
            applied.append((data["package"] + "." + name).replace(".", "/") + ".class")
    assert not set(applied) - files, (target, set(applied) - files)
    shared = "settingdust/lazyyyyy/forgelike/minecraft/WariumTracers.class"
    assert (shared in files) == (target in OPTIONAL_MIXINS), target
    if target.startswith("fabric-"):
        assert not any(name.endswith("/WariumTracerMixin.class") for name in applied), target
    stellar = []
    if target != "fabric-26":
        version = "v20" if target in ("fabric-20.1", "forgeMod") else "v21"
        stellar.append(f"settingdust/lazyyyyy/mixin/minecraft/{version}/render/stellarview/StellarQuadMixin.class")
        stellar.extend(f"settingdust/lazyyyyy/minecraft/render/{name}.class" for name in ("SkyClip", "StellarVisibility"))
        assert "net/povstalec/stellarview/client/render/space_objects/TexturedObjectRenderer.class" not in files, target
    suffixes = ("/StellarQuadMixin.class", "/SkyClip.class", "/StellarVisibility.class")
    for entries, expected in ((jar.namelist(), stellar), (applied, stellar[:1])):
        actual = [name for name in entries if name.endswith(suffixes)]
        assert sorted(actual) == sorted(expected), (target, actual, expected)
    for mixin, mod_id, upstream in OPTIONAL_MIXINS.get(target, []):
        matches = [name for name in applied if name.endswith(f"/{mixin}.class")]
        assert len(matches) == 1, (target, mixin, matches)
        data = jar.read(matches[0])
        for text in ("Lsettingdust/lazyyyyy/minecraft/RequiresMod;", mod_id,
                     "Lsettingdust/lazyyyyy/minecraft/RequiresMinecraft;", f"L{upstream};"):
            assert utf8_constant(text) in data, (target, mixin, text)
        assert utf8_constant("Lorg/spongepowered/asm/mixin/Pseudo;") not in data, (target, mixin)
        assert utf8_constant(upstream.replace("/", ".")) not in data, (target, mixin)
        assert upstream + ".class" not in files, (target, upstream)
    reload_hook = "settingdust/lazyyyyy/mixin/minecraft/lazy_entity_renderers/ReloadableResourceManagerMixin.class"
    assert applied.count(reload_hook) == 1, (target, reload_hook)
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
        container = json.loads(root.read("fabric.mod.json"))
        assert container["id"] == "lazyyyyy_container"
        assert set(container["depends"]) == {"fabricloader"}
        assert not {"mixins", "entrypoints"}.intersection(container)
        assert root.read(container["icon"]).startswith(b"\x89PNG\r\n\x1a\n")
        nested = [entry["file"] for entry in container["jars"]]
        assert len(nested) == 3 and all(name in root.namelist() for name in nested), nested
        for target in EXPECTED:
            names = [p for p in root.namelist() if p.startswith("META-INF/jars/")
                     and p.endswith((f"-{target}.jar", f"-{target}-dev.jar"))]
            assert len(names) == 1, (target, names)
            if target.startswith("fabric-"):
                assert names[0] in nested, names
            with ZipFile(BytesIO(root.read(names[0]))) as jar:
                if target.startswith("fabric-"):
                    member = json.loads(jar.read("fabric.mod.json"))
                    for field in ("name", "description", "authors", "contact", "license", "icon"):
                        assert container[field] and container[field] == member[field], (target, field)
                else:
                    prefix = "neoforge." if target == "neoforgeMerged" else ""
                    metadata = tomllib.loads(jar.read(f"META-INF/{prefix}mods.toml").decode())
                    mod = metadata["mods"][0]
                    preloading, = [dep for dep in metadata["dependencies"][mod["modId"]]
                                   if dep["modId"] == "preloading_tricks"]
                    assert preloading["versionRange"] == "[4.0.0,)", (target, preloading)
                    if target == "forgeMod":
                        assert preloading["mandatory"] is True, target
                    else:
                        assert preloading["type"] == "required", target
                    assert mod["displayName"] == container["name"], target
                    assert mod["description"] == container["description"], target
                check(jar, target)
    stellar = Path(__file__).resolve().parents[1] / "stellar-view" / "verify.py"
    subprocess.run([sys.executable, "-B", str(stellar), "--artifact", str(path), "--offline"], check=True)
    print(f"PASS {path}: {len(EXPECTED)} renderer targets")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jars", type=Path, nargs="+")
    for archive in parser.parse_args().jars:
        verify(archive)
