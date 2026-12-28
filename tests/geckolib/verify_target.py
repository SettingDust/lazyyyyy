"""Offline GeckoLibCacheMixin bytecode check. Usage: python verify_target.py JAR [JAR ...]"""
import argparse
import re
import subprocess
from pathlib import Path

CACHE = 'software.bernie.geckolib.cache.GeckoLibCache'
EXEC = 'Ljava/util/concurrent/Executor;'
FUTURE = 'Ljava/util/concurrent/CompletableFuture;'
MANAGER = 'Lnet/minecraft/server/packs/resources/ResourceManager;'
SINK = 'Ljava/util/function/BiConsumer;'
MAP = 'Ljava/util/Map;'
LOAD = f'({EXEC}{MANAGER}{SINK}){FUTURE}'
PUBLISH = f'({MAP}{MAP}Ljava/lang/Void;)V'


def verify(jar):
    text = subprocess.check_output(['javap', '-p', '-v', '-classpath', str(jar), CACHE],
                                   text=True, errors='replace')
    methods = re.split(r'(?m)^  (?=\S)', text.split('\n{\n', 1)[-1])

    def method(name, descriptor):
        matches = [m for m in methods if m and 'static ' in m.splitlines()[0]
                   and f' {name}(' in m.splitlines()[0]
                   and m.splitlines()[1].strip() == 'descriptor: ' + descriptor]
        if len(matches) != 1:
            raise ValueError(name + descriptor)
        return matches[0]

    method('loadResources', f'({EXEC}{MANAGER}Ljava/lang/String;Ljava/util/function/Function;{SINK}){FUTURE}')
    method('loadAnimations', LOAD)
    reload = method('reload', f'(Lnet/minecraft/server/packs/resources/PreparableReloadListener$PreparationBarrier;{MANAGER}'
                    + 'Lnet/minecraft/util/profiling/ProfilerFiller;' * 2 + EXEC * 2 + ')' + FUTURE)
    publish = method('lambda$reload$0', PUBLISH)
    calls = re.findall(r'(\d+): invokestatic\s+#\d+\s+// Method loadAnimations:(\S+)', reload)
    if len(calls) != 1 or calls[0][1] != LOAD:
        raise ValueError('reload -> loadAnimations')
    pc = int(calls[0][0])
    locals_ = re.findall(r'(?m)^\s*(\d+)\s+(\d+)\s+(\d+)\s+\S+\s+Ljava/util/Map;', reload)
    maps = sorted(slot for start, length, slot in (map(int, row) for row in locals_)
                  if start <= pc < start + length)
    if len(maps) < 2:
        raise ValueError('reload Map locals')
    animations, models = maps[:2]
    if not re.search(rf'aload\s+{animations}\s+\d+: dup\s+\d+: invokestatic .*\n\s*\d+: pop\s+'
                     rf'\d+: invokedynamic .*:accept:\({MAP}\){SINK}\s+{pc}:', reload):
        raise ValueError('Map ordinal 0 -> animation sink')
    capture = re.search(rf'aload\s+{animations}\s+\d+: aload\s+{models}\s+\d+: invokedynamic '
                        rf'.*InvokeDynamic #(\d+):accept:\({MAP}{MAP}\)Ljava/util/function/Consumer;', reload)
    if not capture or '.thenAcceptAsync:' not in reload[capture.end():]:
        raise ValueError('reload publication capture')
    bootstrap = re.split(r'(?m)^  \d+: ', text.partition('BootstrapMethods:')[2])
    target = 'REF_invokeStatic ' + CACHE.replace('.', '/') + '.lambda$reload$0:' + PUBLISH
    if target not in bootstrap[int(capture[1]) + 1]:
        raise ValueError('publication bootstrap')
    if not re.search(r'0: aload_0\s+1: putstatic .*// Field ANIMATIONS:Ljava/util/Map;\s+'
                     r'4: aload_1\s+5: putstatic .*// Field MODELS:Ljava/util/Map;', publish):
        raise ValueError('lambda$reload$0 field order')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('jars', nargs='+', type=Path)
    failed = False
    for jar in parser.parse_args().jars:
        try:
            verify(jar)
            print('PASS', jar.name)
        except (ValueError, subprocess.CalledProcessError, OSError) as error:
            print('FAIL', jar.name, error)
            failed = True
    raise SystemExit(int(failed))
