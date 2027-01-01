# Converts 26.2 generated JSON (advancements, loot tables, models, shaders) to the 26.3 format
import json,pathlib,re,sys
root=pathlib.Path(sys.argv[1])
def one(x): return x[0] if len(x)==1 else x
def typed(o,key):
    return {'type':o[key],**{k:v for k,v in o.items() if k!=key}}
n=a=0
for p in root.rglob('advancement/**/*.json'):
    d=json.loads(p.read_text()); changed=False
    for c in d.get('criteria',{}).values():
        if c.get('trigger')=='minecraft:recipe_unlocked' and 'recipe' in c.get('conditions',{}):
            c['conditions']['recipes']=c['conditions'].pop('recipe'); changed=True
    if changed: p.write_text(json.dumps(d,indent=2)); a+=1
for p in root.rglob('loot_table/**/*.json'):
    d=json.loads(p.read_text())
    for pool in d.get('pools',[]):
        if 'conditions' in pool:
            c=[typed(x,'condition') for x in pool.pop('conditions')]
            assert len(c)==1; pool['condition']=c[0]
        if isinstance(pool.get('rolls'),float): pool['rolls']=int(pool['rolls'])
        for e in pool['entries']:
            if 'functions' in e: e['modifier']=one([typed(x,'function') for x in e.pop('functions')])
    p.write_text(json.dumps(d,indent=2)); n+=1
# 26.3 silently ignores "shade": false on model elements
m=0
for p in root.rglob('models/**/*.json'):
    s=p.read_text(); s2=re.sub(r'"shade"\s*:\s*false','"shade_direction_override": "up"',s)
    if s2!=s: p.write_text(s2); m+=1
print(a,'advancements,',n,'loot tables,',m,'models')

# 26.3 shaders use #include and need explicit locations on every in/out
for p in root.rglob('shaders/core/powerable_area.?sh'):
    s=p.read_text()
    if '#include' in s: continue
    s=s.replace('#moj_import','#include')
    s=re.sub(r'(#version 330[^\n]*\n)',r'\1#extension GL_ARB_separate_shader_objects : require\n',s)
    count={'in':0,'out':0}
    def loc(m):
        n=count[m[1]]; count[m[1]]+=1
        return f'layout(location = {n}) {m[0]}'
    p.write_text(re.sub(r'(?m)^(in|out) \w+ \w+;',loc,s))
