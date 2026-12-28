"""Check a Forge Warium JAR, optionally with a Mixin-exported procedure class."""
import argparse
import re
import subprocess
from pathlib import Path

CLASS = 'net.mcreator.crustychunks.procedures.ProjectilesTracersProcedure'
DESC = '(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;D)V'
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('jar', type=Path)
parser.add_argument('--export', type=Path, help='transformed ProjectilesTracersProcedure.class')
args = parser.parse_args()


def execute(*source):
    text = subprocess.check_output(['javap', '-p', '-s', '-c', *source], encoding='utf-8', errors='replace')
    methods = [m for m in text.split('\n\n') if 'private static void execute(' in m and 'descriptor: ' + DESC in m]
    if len(methods) != 1:
        raise SystemExit(f'expected one execute{DESC}')
    return methods[0]


def entity_loop(method):
    sources = re.findall(r'ClientLevel\.(?:m_104735_|entitiesForRendering):\(\)Ljava/lang/Iterable;', method)
    if len(sources) != 1:
        raise SystemExit('expected one entitiesForRendering call')
    return method.split(sources[0], 1)[1].split('java/lang/Iterable.iterator:', 1)


body = execute('-classpath', args.jar, CLASS)
_, loop = entity_loop(body)
tags = re.findall(r'// String crusty_chunks:(\w+)', loop)
tracers = {'redtracersmall', 'greentracersmall', 'yellowtracersmall', 'sparktracer'}
if set(tags) != tracers | {'artillery', 'bullet'}:
    raise SystemExit(f'review changed Warium tags: {tags}')
# The four tracer tests can all fail and still fall through to the liquid check.
miss = re.search(r'// String crusty_chunks:sparktracer\s.*?\bifeq\s+(\d+)', loop, re.S)
if not miss:
    raise SystemExit('missing non-tracer branch')
splash = re.split(r'^\s*' + miss[1] + ':', loop, flags=re.M)[-1]
for token in ('LevelAccessor.m_8055_', '/LiquidBlock', 'String splashed', 'crusty_chunks:artillery',
              'crusty_chunks:bullet', 'SMALL_SPLASH_PUFF', 'entity.player.splash.high_speed'):
    if token not in splash:
        raise SystemExit(f'missing splash path: {token}')
    splash = splash.split(token, 1)[1]
print('PASS Warium entity loop, tracer tags and artillery/bullet splash path')

if args.export:
    injected, _ = entity_loop(execute(args.export))
    if injected.count('filterTracers') != 1:
        raise SystemExit('expected one tracer filter between entitiesForRendering and iterator')
    print('PASS Warium tracer injection')
