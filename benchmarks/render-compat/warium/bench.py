"""Usage: python bench.py wariumce-1.0.4.jar (or its javap -p -c dump)."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

import re
import subprocess
import sys
from collections import Counter
from pathlib import Path

CLASS = 'com.wariumce.procedures.ProjectilesTracersProcedure'
ROOT = Path(__file__).resolve().parents[3]
path = Path(sys.argv[1])
if path.suffix.lower() == '.jar':
    dump = subprocess.check_output(['javap', '-p', '-c', '-classpath', str(path), CLASS], text=True)
else:
    dump = path.read_text(encoding='utf-8-sig')
body = dump.split('class ' + CLASS, 1)[1].split('private static void execute(net.neoforged.bus.api.Event, net.minecraft.world.level.LevelAccessor, double);', 1)[1].split('1699: return', 1)[0]
ops = {int(n): (op, args) for n, op, args in re.findall(r'^\s*(\d+): (\w+)([^\n]*)', body, re.M)}
assert 'entitiesForRendering' in ops[40][1] and 'getBlockState' in ops[1394][1] and ops[1696][0] == 'goto'
pcs = sorted(ops)
nextpc = dict(zip(pcs, pcs[1:]))
source = next((ROOT / 'src/forgelike').rglob('WariumTracers.java')).read_text()
keys = dict(re.findall(r'(\w+) = TagKey\.create\(Registries\.ENTITY_TYPE, id\.apply\("(\w+)"\)\)', source))
expr = re.search(r'return (type\.is\(red\).*?);', source, re.S).group(1)
order = [keys[re.fullmatch(r'type\.is\((\w+)\)', term.strip())[1]] for term in expr.split('||')]
assert set(order) == set(re.findall(r'// String wariumce:(\w+)', body))


def replay(tags, filtered, counts):
    if filtered:
        for key in order:
            counts['filter_is'] += 1
            if key in tags:
                break
        else:
            return []
    pc = 62  # Iterator.next in javap. Stop at loop back-edge.
    tag = None
    effects = []
    while pc != 1696:
        op, args = ops[pc]
        if 'String wariumce:' in args:
            tag = args.split('String wariumce:')[1].strip()
        if 'EntityType.is:' in args:
            counts['body_is'] += 1
        if 'TagKey.create:' in args:
            counts['key_create'] += 1
        if 'getBlockState:' in args:
            counts['block_reads'] += 1
        if 'CompoundTag.put' in args:
            effects.append(pc)
        if op == 'goto':
            pc = int(args.strip())
            continue
        if op.startswith('if'):
            # Dry block, tagged tracers are projectiles, Tracking=0.
            if pc in (226, 325):
                jump = False
            elif pc == 1405:
                jump = True
            elif pc in (92, 115, 138, 161, 1272):
                jump = (tag in tags) == (op == 'ifne')
            else:
                raise ValueError(f'unmodeled branch at {pc}')
            if jump:
                pc = int(args.strip())
                continue
        pc = nextpc[pc]
    return effects


# Same population and entity order on both paths. A 64-mask sweep covers overlaps.
all_masks = [set(k for i, k in enumerate(order) if mask >> i & 1) for mask in range(64)]
for name, entities in [('ordinary', [set()] * 1000), ('mixed', [set()] * 990 + [all_masks[i] for i in (1,2,4,8,16,32,3,17,33,63)]), ('all masks', all_masks), ('all eligible', all_masks[1:])]:
    traces = []
    for filtered in (False, True):
        counts = Counter()
        traces.append([replay(tags, filtered, counts) for tags in entities])
        print(name, 'filtered' if filtered else 'legacy', len(entities), 'entities:', ', '.join(f'{k}={counts[k]}' for k in ('block_reads','key_create','body_is','filter_is')))
    assert traces[0] == traces[1], 'different persistent-data write sites'
