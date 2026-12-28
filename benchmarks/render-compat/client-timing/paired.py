from pathlib import Path as P
import csv,statistics as st,math,collections as co,sys
f=P(sys.argv[1]);d=co.defaultdict(list)
import gzip
for r in csv.DictReader(gzip.open(f, 'rt') if f.suffix == '.gz' else f.open()):
 if r['mode']!='warm':d[int(r['block'])].append(r)
for b,x in d.items():print(b,x[0]['mode'],len(x),round(sum(float(r['frame_ms']) for r in x)/1000,2),round(max(float(r['frame_ms']) for r in x),1))
if len(d)!=24:quit()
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
