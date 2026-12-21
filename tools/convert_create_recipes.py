#!/usr/bin/env python3
"""Create 1.20.1 recipe JSON -> Create 6.0.x for 1.21.1 (format checked against the JSON inside create-1.21.1-6.0.11-346.jar).

usage: convert_create_recipes.py <recipe/compat/create dir>   (*.json only; disabled *.json.d stay as they were)
results: item -> id (count/chance kept); fluid results {"fluid","amount"} -> {"id","amount"}
fluid ingredients: {"fluid","amount"} -> neoforge:single, {"fluidTag","amount"} -> neoforge:tag (forge:honey -> c:honey)
processingTime -> processing_time, heatRequirement -> heat_requirement, keepHeldItem -> keep_held_item
"""
import json, os, sys
FLUID_TAGS = {'forge:honey': 'c:honey'}
RENAME = {'processingTime': 'processing_time', 'heatRequirement': 'heat_requirement', 'keepHeldItem': 'keep_held_item'}

def ing(i):
    if isinstance(i, list):
        return [ing(x) for x in i]
    if 'fluid' in i and 'amount' in i and 'type' not in i:
        return {'type': 'neoforge:single', 'amount': i['amount'], 'fluid': i['fluid']}
    if 'fluidTag' in i:
        return {'type': 'neoforge:tag', 'amount': i['amount'], 'tag': FLUID_TAGS.get(i['fluidTag'], i['fluidTag'])}
    return i

def res(r):
    r = dict(r)
    if 'item' in r:
        r['id'] = r.pop('item')
    elif 'fluid' in r:
        r['id'] = r.pop('fluid')
    return {k: r[k] for k in sorted(r)}

for dp, dn, fn in os.walk(sys.argv[1]):
    for f in fn:
        if not f.endswith('.json'):
            continue
        p = os.path.join(dp, f)
        d = json.load(open(p))
        out = {}
        for k, v in d.items():
            k2 = RENAME.get(k, k)
            if k == 'ingredients':
                v = [ing(x) for x in v]
            elif k == 'results':
                v = [res(x) for x in v]
            out[k2] = v
        json.dump(out, open(p, 'w'), indent=2); open(p, 'a').write('\n')
        print('converted', p)
