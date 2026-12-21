#!/usr/bin/env python3
"""Mechanical Forge 1.20.1 -> NeoForge 1.21.1 rewrites (run once, then review the diff).

usage: port_mechanical.py <java source root>

* imports from tools/import_map.txt
* new ResourceLocation(a, b) -> fromNamespaceAndPath / withDefaultNamespace("minecraft", ..)
  new ResourceLocation("ns:path") -> parse, new ResourceLocation("path") -> withDefaultNamespace
  new ResourceLocation(expr) -> parse
* ForgeRegistries.X -> BuiltInRegistries.Y (+ getValue -> get)
* MinecraftForge.EVENT_BUS -> NeoForge.EVENT_BUS
* RegistryObject import -> DeferredHolder
Everything else is left to manual work.
"""
import os, re, sys

here = os.path.dirname(os.path.abspath(__file__))
IMPORTS = [l.split() for l in open(os.path.join(here, 'import_map.txt')) if l.strip()]
# longest first so that ...eventbus.api.Event does not eat ...eventbus.api.EventPriority
IMPORTS.sort(key=lambda p: -len(p[0]))

REG = {
    'ITEMS': 'ITEM', 'BLOCKS': 'BLOCK', 'ENTITY_TYPES': 'ENTITY_TYPE', 'MOB_EFFECTS': 'MOB_EFFECT',
    'SOUND_EVENTS': 'SOUND_EVENT', 'POTIONS': 'POTION', 'FLUIDS': 'FLUID', 'PARTICLE_TYPES': 'PARTICLE_TYPE',
    'BLOCK_ENTITY_TYPES': 'BLOCK_ENTITY_TYPE', 'MENU_TYPES': 'MENU', 'RECIPE_SERIALIZERS': 'RECIPE_SERIALIZER',
    'RECIPE_TYPES': 'RECIPE_TYPE', 'POI_TYPES': 'POINT_OF_INTEREST_TYPE', 'ATTRIBUTES': 'ATTRIBUTE',
    'BIOMES': None, 'ENCHANTMENTS': None, 'PAINTING_VARIANTS': None,
}


def split_args(s):
    """split top-level commas of an argument list (no outer parens)"""
    args, depth, cur, i, q = [], 0, '', 0, None
    while i < len(s):
        c = s[i]
        if q:
            cur += c
            if c == '\\':
                cur += s[i + 1]; i += 1
            elif c == q:
                q = None
        elif c in '"\'':
            q = c; cur += c
        elif c in '([{<' and not (c == '<' and False):
            depth += 1 if c != '<' else 0; cur += c
        elif c in ')]}':
            depth -= 1; cur += c
        elif c == ',' and depth == 0:
            args.append(cur.strip()); cur = ''
        else:
            cur += c
        i += 1
    if cur.strip():
        args.append(cur.strip())
    return args


def find_close(s, start):
    """index of the ')' matching the '(' at s[start]"""
    depth, i, q = 0, start, None
    while i < len(s):
        c = s[i]
        if q:
            if c == '\\':
                i += 1
            elif c == q:
                q = None
        elif c in '"\'':
            q = c
        elif c == '(':
            depth += 1
        elif c == ')':
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError('unbalanced')


LIT = re.compile(r'^"([^"\\]*)"$')


def rewrite_rl(src):
    out, pos = [], 0
    pat = re.compile(r'new\s+ResourceLocation\s*\(')
    while True:
        m = pat.search(src, pos)
        if not m:
            out.append(src[pos:]); break
        open_i = m.end() - 1
        close_i = find_close(src, open_i)
        args = split_args(src[open_i + 1:close_i])
        args = [rewrite_rl(a) for a in args]
        if len(args) == 2:
            if args[0] == '"minecraft"':
                rep = f'ResourceLocation.withDefaultNamespace({args[1]})'
            else:
                rep = f'ResourceLocation.fromNamespaceAndPath({args[0]}, {args[1]})'
        elif len(args) == 1:
            lm = LIT.match(args[0])
            if lm and ':' not in lm.group(1):
                rep = f'ResourceLocation.withDefaultNamespace({args[0]})'
            elif lm and lm.group(1).startswith('minecraft:'):
                rep = f'ResourceLocation.withDefaultNamespace("{lm.group(1)[len("minecraft:"):]}")'
            else:
                rep = f'ResourceLocation.parse({args[0]})'
        else:
            raise ValueError(f'odd ResourceLocation args: {args}')
        out.append(src[pos:m.start()]); out.append(rep)
        pos = close_i + 1
    return ''.join(out)


def rewrite(src):
    for a, b in IMPORTS:
        src = re.sub(r'(import\s+(?:static\s+)?)' + re.escape(a) + r'(?=[;.\s])', lambda m: m.group(1) + b, src)
    src = src.replace('import net.minecraftforge.registries.RegistryObject;', 'import net.neoforged.neoforge.registries.DeferredHolder;')
    src = rewrite_rl(src)
    src = src.replace('MinecraftForge.EVENT_BUS', 'NeoForge.EVENT_BUS')
    src = src.replace('ForgeEventFactory.', 'EventHooks.')
    src = src.replace('ForgeHooksClient.', 'ClientHooks.')
    src = src.replace('ForgeCapabilities.', 'Capabilities.')
    src = src.replace('ForgeConfigSpec', 'ModConfigSpec')
    src = src.replace('ForgeFlowingFluid', 'BaseFlowingFluid')
    src = src.replace('ForgeSpawnEggItem', 'DeferredSpawnEggItem')
    src = src.replace('IForgeShearable', 'IShearable')
    src = src.replace('IEntityAdditionalSpawnData', 'IEntityWithComplexSpawn')
    src = src.replace('ToolActions.', 'ItemAbilities.')
    src = src.replace('ForgeMod.', 'NeoForgeMod.')

    def reg(m):
        new = REG.get(m.group(1))
        return f'BuiltInRegistries.{new}' if new else m.group(0)
    src = re.sub(r'ForgeRegistries\.([A-Z_]+)\b(?!\s*,\s*JigsawPpMod)', reg, src)
    src = re.sub(r'(BuiltInRegistries\.[A-Z_]+)\.getValue\(', r'\1.get(', src)
    return src


root = sys.argv[1]
changed = 0
for dp, dn, fn in os.walk(root):
    for f in fn:
        if not f.endswith('.java'):
            continue
        p = os.path.join(dp, f)
        s = open(p, encoding='utf-8').read()
        n = rewrite(s)
        if n != s:
            open(p, 'w', encoding='utf-8').write(n)
            changed += 1
print('changed', changed)
