"""Run against an offline check32.py-style Forge profile. See README.md."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import time
import zipfile

p = argparse.ArgumentParser(__doc__)
p.add_argument('profile', type=Path)
p.add_argument('gecko', type=Path)
p.add_argument('--artifact', type=Path, help='omit to test eager stock GeckoLib')
p.add_argument('--eager', action='store_true', help='expect eager loading when testing an opted-out artifact')
p.add_argument('--setting', help='write one key=value to config/lazyyyyy.mixins.properties')
a = p.parse_args()
profile = a.profile.resolve()
base = profile.parent
if hashlib.sha256(a.gecko.read_bytes()).hexdigest() != '6a7b96faf47ff6f925a0934795a3a61fca098fb82881f5be5b48bb6e18ab4019':
    p.error('expected published geckolib-forge-1.20.1-4.8.6.jar')
run = Path(tempfile.mkdtemp(prefix='geckoprobe-'))
print('Test directory:', run, flush=True)
mods = run / 'mods'
mods.mkdir()
shutil.copy(profile / 'offline.jar', run)
shutil.copy(a.gecko, mods)
if a.artifact:
    shutil.copy(a.artifact, mods)
    for pattern in ['kotlin-lang-forge-*.jar', 'preloading-tricks-*.jar']:
        shutil.copy(next((profile / 'mods').glob(pattern)), mods)
if a.setting:
    (run / 'config').mkdir()
    (run / 'config/lazyyyyy.mixins.properties').write_text(a.setting + '\n')
(run / 'options.txt').write_text('onboardAccessibility:false\n')
args = (profile / 'args').read_text().replace(profile.as_posix(), run.as_posix())
if args.splitlines()[args.splitlines().index('--gameDir') + 1] != run.as_posix():
    p.error('profile must use an absolute forward-slash gameDir')
args = args.replace('-Xlog:class+load=info:file=classes.log\n', '')
(run / 'args').write_text('-Dprobe.eager=' + str(not a.artifact or a.eager).lower() + '\n' + args)
classes = run / 'classes'
classes.mkdir()
sources = sorted((Path(__file__).resolve().parent / 'probe').glob('*.java'))
cp = args.splitlines()[args.splitlines().index('-cp') + 1].split(os.pathsep)
for glob in ['forge-*-47.4.32-client.jar', 'forge-*-47.4.32-universal.jar', 'javafmllanguage-*-47.4.32.jar', 'client-1.20.1-*-srg.jar']:
    cp.append(str(next((base / 'libraries').rglob(glob))))
cp.append(str(a.gecko.resolve()))
(run / 'javac.args').write_text('-cp\n"' + os.pathsep.join(cp).replace('\\', '/') + '"\n')
subprocess.run(['javac', '--release', '17', '-proc:none', '@javac.args', '-d', classes, *sources], cwd=run, check=True)
with zipfile.ZipFile(mods / 'geckoprobe.jar', 'w') as z:
    for path in classes.rglob('*.class'):
        z.write(path, path.relative_to(classes))
    z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\nMixinConfigs: geckoprobe.mixins.json\r\n\r\n')
    z.writestr('META-INF/mods.toml', 'modLoader="javafml"\nloaderVersion="[47,)"\nlicense="MIT"\n[[mods]]\nmodId="geckoprobe"\nversion="1"\ndisplayName="Gecko integration probe"\n')
    z.writestr('geckoprobe.mixins.json', json.dumps(dict(required=True, minVersion='0.8', package='probe.mixin', compatibilityLevel='JAVA_17', client=['LoaderMixin'])))
    z.writestr('pack.mcmeta', json.dumps({'pack': {'pack_format': 15, 'description': 'Gecko integration probe'}}))
    z.writestr('assets/geckoprobe/animations/probe.animation.json', json.dumps({'format_version': '1.8.0', 'animations': {'animation.geckoprobe.bake_counter': {'loop': True, 'animation_length': 1, 'bones': {}}}}))
with (run / 'console.log').open('w') as log:
    client = subprocess.Popen(['java', '@args'], cwd=run, stdout=log, stderr=subprocess.STDOUT)
    try:
        for _ in range(240):
            if (run / 'probe.result').exists() or client.poll() is not None:
                break
            time.sleep(1)
    finally:
        if client.poll() is None:
            client.terminate()
        client.wait()
for line in (run / 'console.log').read_text(errors='replace').splitlines():
    if 'GECKOPROBE' in line:
        print(line)
result = run / 'probe.result'
if not result.exists() or result.read_text() != 'PASS':
    raise SystemExit(result.read_text() if result.exists() else f'No result: inspect {run / "console.log"}')
print('PASS')
