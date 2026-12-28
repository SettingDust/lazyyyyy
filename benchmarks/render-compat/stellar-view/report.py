"""Recalculate Stellar View render-thread times (microseconds) from the fixed-frame capture."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

from collections import defaultdict
from csv import DictReader
import gzip
from math import ceil
from pathlib import Path
import re
from statistics import median

base = Path(__file__).parent
with gzip.open(base / 'frames.csv.gz', 'rt') as f:
    rows = [r for r in DictReader(f) if r['mode'] != 'warm']
blocks = defaultdict(list)
for r in rows:
    assert r['objects_calls'] == r['sky_calls'] == '1'
    assert 0 < float(r['objects_ms']) <= float(r['sky_ms'])
    blocks[int(r['block'])].append(r)
modes = ('OFF', 'CULL', 'BODY', 'SOLO')
assert set(blocks) == set(range(32)) and len(rows) == 7680
log = (base / 'events.txt').read_text().splitlines()
assert log[-1] == 'FINISHED'
for i in range(32):
    b = blocks[i]
    assert len(b) == 240 and len({r['mode'] for r in b}) == 1
    assert any(line.startswith(f"done {i} {b[0]['mode']} n=240 ") for line in log)
for i in range(0, 32, 4):
    assert {blocks[j][0]['mode'] for j in range(i, i+4)} == set(modes)

def times(rs, field):
    return sorted(float(r[field])*1000 for r in rs)

for mode in modes:
    rs = [r for r in rows if r['mode'] == mode]
    for field in ('objects_ms', 'sky_ms'):
        t = times(rs, field)
        print(f'{mode:4} {field}: median {median(t):.2f} us, P95 {t[ceil(.95*len(t))-1]:.2f} us ({len(t)} frames)')
for field in ('objects_ms', 'sky_ms'):
    diffs = []
    for i in range(0,32,4):
        med = {b[0]['mode']: median(times(b, field)) for b in (blocks[j] for j in range(i,i+4))}
        diffs.append(100*(med['CULL']/med['OFF']-1))
    print(f'{field}: CULL vs OFF paired median {median(diffs):.2f}%, faster in {sum(d < 0 for d in diffs)}/8 rounds')
