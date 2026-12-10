import json,sys
d=json.load(open(sys.argv[1],encoding='utf-8'))
m=d.get('meta',{})
print('progress:',m.get('progress'),'rows:',len(d.get('data',[])))
for r in d.get('data',[]):
    print(' | '.join(f"{k}={v}" for k,v in r.items() if k not in ('__source__','__time__','__time___0','__date__','__line__','__topic__','__log_count__','__log_pattern__','__log_signature__')))
