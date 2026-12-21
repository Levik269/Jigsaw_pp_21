#!/usr/bin/env python3
"""Find mod methods that override nothing on 1.21.1 but whose name+arity existed in a 1.20.1 supertype.

usage: override_audit.py <classes dir> <1.21.1 merged jar> <1.20.1 mojmap-class jar> <1.20.1 client.txt>

Such methods (often without @Override) were called by the game in 1.20.1 and are silently dead now.
Javap is used for class structure; 1.20.1 member names come from the official mappings.
"""
import os, re, subprocess, sys
from functools import lru_cache

classes_dir, jar121, jar120, client_txt = sys.argv[1:5]

FORGE_120 = {  # Forge 1.20.1 extension methods (IForgeItem/Block/Entity/MobEffect...) that mod classes may override
    'initializeClient', 'getArmorTexture', 'onArmorTick', 'canApplyAtEnchantingTable', 'onEntitySwing',
    'getBlockPathType', 'getCloneItemStack', 'onDestroyedByPlayer', 'getEnchantPowerBonus', 'canHarvestBlock',
    'getFoodProperties', 'onAddedToWorld', 'onRemovedFromWorld', 'serializeNBT', 'deserializeNBT', 'getCapability',
    'invalidateCaps', 'onLoad', 'isBookEnchantable', 'getMaxDamage', 'damageItem', 'getBurnTime', 'onCaughtFire',
    'isFlammable', 'getFlammability', 'getFireSpreadSpeed', 'canSustainPlant', 'isShearable', 'onSheared',
    'shouldCauseReequipAnimation', 'getCreatorModId', 'onLeftClickEntity', 'getDefaultAttributeModifiers',
    'getCuratives', 'isCurativeItem', 'canElytraFly', 'getSweepHitBox', 'canPerformAction', 'onUseTick',
}


def javap(cp, names):
    out = subprocess.run(['javap', '-p', '-cp', cp] + names, capture_output=True, text=True).stdout
    res = {}
    cur = None
    for line in out.split('\n'):
        m = re.match(r'(?:Compiled from .*)', line)
        if m:
            continue
        m = re.match(r'^(?:public |protected |private |abstract |final |static |sealed |non-sealed |strictfp )*(class|interface|enum|record) ([\w.$]+)(?:<.*?>)?(?: extends ([\w.$]+)(?:<.*>)?)?(?: implements (.*))? ?\{', line)
        if m:
            cur = m.group(2)
            ext = m.group(3)
            impl = []
            if m.group(4):
                impl = [re.sub(r'<.*', '', x.strip()) for x in re.split(r',(?![^<]*>)', m.group(4))]
            if m.group(1) == 'interface' and ext:
                impl.append(ext); ext = None
            res[cur] = {'super': ext, 'ifaces': impl, 'methods': []}
            continue
        if cur and '(' in line and line.strip().endswith(';'):
            l = line.strip()
            if 'static' in l.split('(')[0].split():
                continue
            if 'private' in l.split('(')[0].split():
                continue
            mm = re.match(r'.*?([\w$]+)\((.*)\)', l)
            if mm:
                name = mm.group(1)
                args = [a for a in re.split(r',(?![^<]*>)', mm.group(2)) if a.strip()]
                args = [re.sub(r'<.*>', '', a).strip() for a in args]
                res[cur]['methods'].append((name, tuple(args)))
    return res


mod = {}
names = []
for dp, dn, fn in os.walk(classes_dir):
    for f in fn:
        if f.endswith('.class'):
            names.append(os.path.relpath(os.path.join(dp, f), classes_dir)[:-6].replace('/', '.'))
for i in range(0, len(names), 200):
    mod.update(javap(classes_dir, names[i:i + 200]))

cache121, cache120 = {}, {}


def info(cache, cp, name):
    if name not in cache:
        r = javap(cp, [name])
        cache[name] = r.get(name, {'super': None, 'ifaces': [], 'methods': []})
    return cache[name]


def ancestors(cache, cp, name, local):
    seen, todo, out = set(), [name], []
    while todo:
        n = todo.pop()
        if not n or n in seen or n == 'java.lang.Object':
            continue
        seen.add(n)
        d = local.get(n) or info(cache, cp, n)
        if n != name:
            out.append((n, d))
        todo.append(d['super'])
        todo.extend(d['ifaces'])
    return out


# 1.20.1 member names per class from client.txt: class -> {name: set(arity)}
moj = {}
cur = None
for line in open(client_txt):
    if line.startswith('#'):
        continue
    if not line.startswith(' '):
        cur = line.split(' -> ')[0]; moj[cur] = {}; continue
    l = re.sub(r'^\s*\d+:\d+:', '', line.strip())
    if '(' in l.split(' -> ')[0]:
        name = l.split('(')[0].split()[-1]
        args = l[l.index('(') + 1:l.index(')')]
        moj[cur].setdefault(name, set()).add(0 if not args else args.count(',') + 1)

cp121 = classes_dir + ':' + jar121
report = []
for cname, d in sorted(mod.items()):
    anc121 = ancestors(cache121, cp121, cname, mod)
    have = set()
    for _, ad in anc121:
        for m in ad['methods']:
            have.add((m[0], m[1]))
    # 1.20.1 ancestors: same class names, structure from the 1.20.1 jar (mod classes resolved through 1.21 structure)
    mc_anc = [n for n, _ in anc121 if not n.startswith('net.svisvi.')]
    anc120 = set()
    for n in mc_anc:
        for a, _ in ancestors(cache120, jar120, n, {}) + [(n, None)]:
            anc120.add(a)
    for name, args in d['methods']:
        if name in ('<init>',) or name == cname.split('.')[-1] or name.startswith('lambda$'):
            continue
        if (name, args) in have:
            continue
        hit = [a for a in anc120 if len(args) in moj.get(a, {}).get(name, set())]
        if hit or name in FORGE_120:
            report.append(f'{cname}.{name}({", ".join(args)})  <- 1.20.1: {", ".join(sorted(hit)[:3]) or "Forge extension"}')
print('\n'.join(report))
print(len(report), 'suspicious methods')
