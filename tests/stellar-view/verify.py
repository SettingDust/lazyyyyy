"""Run with Python 3 and JDK 21 on PATH. Checks four official Stellar View JARs."""
import argparse
from contextlib import nullcontext
import json
import re
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
from urllib.request import urlretrieve
from zipfile import ZipFile

RENDERER = 'net.povstalec.stellarview.client.render.space_objects.TexturedObjectRenderer'
VERSIONS = [
    ('Eoc7OhvS', '1.20.1', 'Fabric', 'method_1328'),
    ('TeocbE6L', '1.20.1', 'Forge', 'm_166779_'),
    ('KXBFkVRh', '1.21.1', 'Fabric', 'method_60827'),
    ('g6rSPP7e', '1.21.1', 'NeoForge', 'begin'),
]


LOCALS = {7: 'Lorg/joml/Matrix4f;', **dict.fromkeys(range(18, 22), 'Lorg/joml/Vector3f;')}


def javap(jar, *names):
    return subprocess.check_output(['javap', '-p', '-v', '-classpath', str(jar), *names],
                                   text=True, errors='replace')


def verify_mixin(root, jar, version, loader, begin):
    suffix = {'Fabric': 'fabric-' + version[2:], 'Forge': 'forgeMod', 'NeoForge': 'neoforgeMerged'}[loader]
    nested, = [n for n in root.namelist() if n.endswith((f'-{suffix}.jar', f'-{suffix}-dev.jar'))]
    jar.write_bytes(root.read(nested))
    entry = 'render.stellarview.StellarQuadMixin'
    with ZipFile(jar) as mod:
        configs = (json.loads(mod.read(n)) for n in mod.namelist() if n.endswith('.mixins.json'))
        config, = [c for c in configs if entry in c.get('client', [])]
    plugin = config['plugin']
    output = javap(jar, plugin, config['package'] + '.' + entry)
    plugin_output, mixin_output = output.split('\nClassfile ', 1)
    plugin_class = plugin_output.split('\n}\n')[1]
    body, annotations = mixin_output.split('\n}\n')

    annotations = ' '.join(annotations.split())
    plugin_class = ' '.join(plugin_class.split())
    dev = nested.endswith('-dev.jar')
    descriptor, selector, _ = targets(version, loader == 'Fabric' and not dev, 'begin' if dev else begin)
    assert 'org.spongepowered.asm.mixin.Pseudo' not in annotations, nested
    expected = 'V1_20_1' if version == '1.20.1' else 'V1_21'
    requires = 'settingdust.lazyyyyy.minecraft.RequiresMinecraft('
    condition = requires + f' value=[Lsettingdust/lazyyyyy/bootstrap/util/MinecraftVersion;.{expected}]'
    assert condition in plugin_class, (nested, plugin)
    assert requires not in annotations or condition in annotations, nested
    assert 'settingdust.lazyyyyy.minecraft.RequiresMod( value="stellarview"' in annotations, nested
    assert f'org.spongepowered.asm.mixin.Mixin( value=[class L{RENDERER.replace(".", "/")};]' in annotations, nested

    injection = 'org.spongepowered.asm.mixin.injection.'
    handler, = [part for part in body.split('\n\n') if injection + 'Inject(' in part]
    callback = 'Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;'
    assert 'descriptor: (' + callback + ''.join(LOCALS.values()) + ')V' in handler, nested
    inject = re.split(r'^\s*\)$', handler.split(injection + 'Inject(')[1], maxsplit=1, flags=re.M)[0]
    assert 'cancellable=true' in inject.split(), nested
    method, = re.findall(r'^\s*method=\["([^"]+)"\]$', inject, re.M)
    assert method in ('renderOnSphere', 'renderOnSphere' + descriptor), (nested, method)
    at, = re.findall(r'at=\[@' + re.escape(injection) + r'At\((.*?)\)\]', inject, re.S)
    assert set(at.split()) == {'value="INVOKE"', 'remap=true', f'target="{selector}"'}, (nested, at)
    params = re.findall(r'parameter (\d+):\s+\d+: #[^\n]+\s+com\.llamalad7\.mixinextras\.sugar\.Local\(([^)]*)\)', handler)
    assert [(int(i), set(fields.split())) for i, fields in params] == [
        (i, {f'index={slot}'} | ({'argsOnly=true'} if slot == 7 else set()))
        for i, slot in enumerate(LOCALS, 1)], (nested, params)


def targets(version, fabric, begin):
    legacy = version == '1.20.1'
    vertex = 'com/mojang/blaze3d/vertex/'
    builder = 'net/minecraft/class_287' if fabric else vertex + 'BufferBuilder'
    tess = 'net/minecraft/class_289' if fabric else vertex + 'Tesselator'
    owner = builder if legacy else tess
    fmt = 'net/minecraft/class_293' if fabric else vertex + 'VertexFormat'
    mode = fmt + ('$class_5596' if fabric else '$Mode')
    result = 'V' if legacy else f'L{builder};'
    util = 'net/povstalec/stellarview/common/util/'
    resource, level, camera = (('class_2960', 'class_638', 'class_4184') if fabric else
                               ('resources/ResourceLocation', 'client/multiplayer/ClientLevel', 'client/Camera'))
    args = [util + 'Color$FloatRGBA'] * 2 + ['net/minecraft/' + resource, util + 'UV$Quad',
            'net/minecraft/' + level, 'net/minecraft/' + camera, owner, 'org/joml/Matrix4f', util + 'SphericalCoords']
    descriptor = '(' + ''.join(f'L{arg};' for arg in args) + 'JDFFFFZ)V'
    signature = f'(L{mode};L{fmt};){result}'
    return descriptor, f'L{owner};{begin}{signature}', f'{owner}.{begin}:{signature}'


def verify_upstream(jar, version, loader, begin):
    output = javap(jar, RENDERER)
    method, = [block for block in output.split('\n\n') if block.startswith('  public static void renderOnSphere(')]
    descriptor, _, target = targets(version, loader == 'Fabric', begin)
    offset, = re.findall(r'(\d+): invokevirtual\s+#\d+\s+// Method ' + re.escape(target) + r'$', method, re.M)
    assert method.splitlines()[1].strip() == 'descriptor: ' + descriptor, jar
    rows = re.findall(r'^\s*(\d+)\s+(\d+)\s+(\d+)\s+\S+\s+(Lorg/joml/\w+;)$', method, re.M)
    live = {int(slot): typ for start, length, slot, typ in rows
            if int(start) <= int(offset) < int(start) + int(length)}
    assert LOCALS.items() <= live.items(), live
    print(f'PASS {jar.name} renderOnSphere @{offset} {begin} matrix=7 corners=18..21')


if __name__ == '__main__':
    if not __debug__:
        raise SystemExit('Enable Python assertions')
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--artifact', type=Path, help='Compare the release JAR selectors with upstream calls')
    source = parser.add_mutually_exclusive_group()
    source.add_argument('--offline', action='store_true', help='Check only the release JAR')
    source.add_argument('--jars', type=Path, nargs=4, help='Local JARs in 1.20.1 Fabric, Forge, 1.21.1 Fabric, NeoForge order')
    args = parser.parse_args()
    if args.offline and not args.artifact:
        parser.error('--offline requires --artifact')
    archive = ZipFile(args.artifact) if args.artifact else nullcontext()
    with archive as root, TemporaryDirectory() as directory:
        for i, (release, version, loader, begin) in enumerate(VERSIONS):
            if root:
                verify_mixin(root, Path(directory) / 'mod.jar', version, loader, begin)
            if args.offline:
                print(f'PASS {version} {loader} StellarQuadMixin')
                continue
            if args.jars:
                jar = args.jars[i]
            else:
                jar = Path(directory) / f'Stellar.View-{version}-0.5.3-{loader}.jar'
                urlretrieve(f'https://cdn.modrinth.com/data/Iairjv0A/versions/{release}/{jar.name}', jar)
            verify_upstream(jar, version, loader, begin)
