from pathlib import Path as P
import csv,statistics as st,math,collections as co,sys
f=P(sys.argv[1]);d=co.defaultdict(list)
import gzip
with gzip.open(f, 'rt') if f.suffix == '.gz' else f.open() as stream:
    for line, row in enumerate(csv.DictReader(stream), 2):
        if row.get('mode') == 'warm':
            continue
        try:
            block = int(row['block'])
            for field in ('frame_ms', 'w_ms', 'clear_ms', 'depth_ms'):
                if not math.isfinite(float(row[field])):
                    raise ValueError(f'non-finite {field}')
        except (KeyError, ValueError, TypeError) as error:
            sys.exit(f'{f}:{line}: invalid timing row ({error})')
        if d[block] and row.get('mode') != d[block][0].get('mode'):
            sys.exit(f'{f}:{line}: mixed modes in block {block}')
        d[block].append(row)

expected = set(range(24))
if d.keys() != expected:
    sys.exit(f'Expected blocks 0-23, missing {sorted(expected - d.keys())}, unexpected {sorted(d.keys() - expected)}')
for start in range(0, 24, 4):
    modes = [d[i][0].get('mode') for i in range(start, start + 4)]
    if set(modes) != set('OWKX'):
        sys.exit(f'Blocks {start}-{start + 3}: expected O, W, K, X once each, got {modes}')

for b,x in d.items():print(b,x[0]['mode'],len(x),round(sum(float(r['frame_ms']) for r in x)/1000,2),round(max(float(r['frame_ms']) for r in x),1))
for first in [0,4]:
 rows=[r for b,x in d.items() if b>=first for r in x];print('start',first,'frames',len(rows),'seconds',round(sum(float(r['frame_ms']) for r in rows)/1000,3))
 for k,on in [('w','WX'),('k','KX'),('clear','KX'),('depth','KX')]:
  def val(r):return 1000*(float(r[k+'_ms']) if k!='k' else float(r['depth_ms'])+float(r['clear_ms']))
  def med(rs):return st.median(val(r) for r in rs)
  p=[]
  for b in range(first,24,4):
   m={d[i][0]['mode']:med(d[i]) for i in range(b,b+4)};p.extend([m['O']-m[on[0]],m['K' if on=='WX' else 'W']-m['X']])
  print(k,'saved',round(st.median(p),3),'wins',sum(a>0 for a in p),'of',len(p))
  for flag in [False,True]:
   x=sorted(val(r) for r in rows if (r['mode'] in on)==flag);print('on',flag,len(x),'median p95 avg',*[round(v,3) for v in [st.median(x),x[math.ceil(.95*len(x))-1],st.mean(x)]])
