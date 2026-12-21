#!/usr/bin/env python3
"""One-shot conversion of the mod's recipe JSON from 1.20.1 (Forge) to 1.21.1 (NeoForge) format.

usage: convert_recipes.py <data/jigsaw_pp/recipe dir>     (rewrites *.json in place, leaves *.json.d alone)

* result {"item", "count", "nbt"} -> {"id", "count", "components"} (string results of cooking/stonecutting -> object)
* conditions -> neoforge:conditions, forge:mod_loaded/not/tag_empty -> neoforge:*
* forge:nbt ingredient -> neoforge:components (strict, like Forge's StrictNBTIngredient)
* forge:* tags -> c:* / minecraft:* (table TAGS)
Create / TConstruct / Thermal / Railways / EIE specific fields are handled in convert_compat (see PORTING.md).
"""
import json, os, sys

TAGS = {
    'forge:dusts/wood': 'c:dusts/wood',
    'forge:stone': 'c:stones',
    'forge:vegetables/tomato': 'c:foods/tomato',
    'forge:villagers': 'c:villagers',
}
NBT_COMPONENTS = {  # SNBT / JSON nbt -> components, only the shapes used by this mod
    '{Potion:"minecraft:harming"}': {'minecraft:potion_contents': {'potion': 'minecraft:harming'}},
    '{Potion:"minecraft:healing"}': {'minecraft:potion_contents': {'potion': 'minecraft:healing'}},
    '{Potion:"minecraft:poison"}': {'minecraft:potion_contents': {'potion': 'minecraft:poison'}},
}
COND = {'forge:mod_loaded': 'neoforge:mod_loaded', 'forge:not': 'neoforge:not', 'forge:tag_empty': 'neoforge:tag_empty',
        'forge:and': 'neoforge:and', 'forge:or': 'neoforge:or', 'forge:item_exists': 'neoforge:item_exists',
        'forge:true': 'neoforge:true', 'forge:false': 'neoforge:false'}


def conv_condition(c):
    c = dict(c)
    c['type'] = COND.get(c['type'], c['type'])
    if 'value' in c:
        c['value'] = conv_condition(c['value'])
    if 'values' in c:
        c['values'] = [conv_condition(v) for v in c['values']]
    if 'tag' in c and isinstance(c['tag'], str):
        c['tag'] = TAGS.get(c['tag'], c['tag'])
    return c


def nbt_to_components(nbt):
    if isinstance(nbt, str):
        if nbt not in NBT_COMPONENTS:
            raise SystemExit(f'unknown nbt {nbt}')
        return NBT_COMPONENTS[nbt]
    if isinstance(nbt, dict) and set(nbt) == {'amplifier'}:
        return {'jigsaw_pp:amplifier': nbt['amplifier']}  # PurgenGrenadeItem "amplifier" -> data component
    raise SystemExit(f'unknown nbt {nbt}')


def conv_ingredient(i):
    if isinstance(i, list):
        return [conv_ingredient(x) for x in i]
    if not isinstance(i, dict):
        return i
    i = dict(i)
    if i.get('type') == 'forge:nbt':
        return {'type': 'neoforge:components', 'items': i['item'], 'components': nbt_to_components(i['nbt']), 'strict': True}
    if 'tag' in i:
        i['tag'] = TAGS.get(i['tag'], i['tag'])
    return i


def conv_result(r, count=None):
    if isinstance(r, str):
        out = {'id': r}
        if count is not None:
            out['count'] = count
        return out
    r = dict(r)
    if 'item' in r:
        r['id'] = r.pop('item')
    if 'nbt' in r:
        r['components'] = nbt_to_components(r.pop('nbt'))
    # keep key order id, count, components
    return {k: r[k] for k in ('id', 'count', 'components') if k in r} | {k: v for k, v in r.items() if k not in ('id', 'count', 'components')}


def convert(d):
    t = d.get('type', '')
    out = {}
    for k, v in d.items():
        if k == 'conditions':
            out['neoforge:conditions'] = [conv_condition(c) for c in v]
        elif k == 'key':
            out[k] = {kk: conv_ingredient(vv) for kk, vv in v.items()}
        elif k in ('ingredients', 'ingredient'):
            out[k] = conv_ingredient(v)
        elif k == 'result' and t.startswith(('minecraft:', 'jigsaw_pp:')):
            out[k] = conv_result(v, d.get('count') if t == 'minecraft:stonecutting' else None)
        elif k == 'count' and t == 'minecraft:stonecutting':
            continue
        else:
            out[k] = v
    return out


root = sys.argv[1]
n = 0
for dp, dn, fn in os.walk(root):
    for f in fn:
        if not f.endswith('.json'):
            continue
        p = os.path.join(dp, f)
        d = json.load(open(p, encoding='utf-8'))
        c = convert(d)
        if c != d:
            json.dump(c, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
            open(p, 'a').write('\n')
            n += 1
print('converted', n)
