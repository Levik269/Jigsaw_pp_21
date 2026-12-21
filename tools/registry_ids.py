#!/usr/bin/env python3
"""List every registry ID declared in Java code and data packs.

usage: registry_ids.py <repo root>   (prints "registry id" lines, sorted)
Java: matches  X.register("id", ...)  on DeferredRegister fields, file decides the registry.
"""
import re, sys, os, json
root = sys.argv[1]
java = os.path.join(root, 'src/main/java/net/svisvi/jigsawpp')
FILEREG = {
    'item/init/ModItems.java': 'item', 'block/init/ModBlocks.java': 'block',
    'entity/init/ModEntities.java': 'entity_type', 'init/ModSounds.java': 'sound_event',
    'effect/init/ModEffects.java': 'mob_effect', 'potion/ModPotions.java': 'potion',
    'particles/ModParticleTypes.java': 'particle_type', 'fluid/init/ModFluids.java': 'fluid',
    'fluid/init/ModFluidTypes.java': 'fluid_type', 'block/entity/init/ModBlockEntities.java': 'block_entity_type',
    'client/screen/ModMenuTypes.java': 'menu', 'init/ModPaintings.java': 'painting_variant',
    'enchantment/ModEnchantments.java': 'enchantment', 'init/ModTabs.java': 'creative_mode_tab',
    'poi_types/ModPoiTypes.java': 'point_of_interest_type', 'recipe/ModRecipes.java': 'recipe_serializer',
    'init/ModDataComponents.java': 'data_component_type', 'item/init/ModArmorMaterials.java': 'armor_material', 
}
out = set()
def strip_comments(s):
    s = re.sub(r'/\*.*?\*/', '', s, flags=re.S)
    return re.sub(r'//[^\n]*', '', s)
for rel, reg in FILEREG.items():
    p = os.path.join(java, rel)
    if not os.path.exists(p):
        continue
    src = strip_comments(open(p, encoding='utf-8').read())
    for m in re.finditer(r'(?:\.(?:register|registerMenuTypes|registerItem|registerBlock|registerSimpleItem|registerSimpleBlock|registerComponentType)|[^.\w]register(?:MenuTypes)?)\(\s*"([a-z0-9_./]+)"', src):
        out.add((reg, m.group(1)))
# block items: ModItems  X = block(ModBlocks.Y)  -> id of block Y
bp = os.path.join(java, 'block/init/ModBlocks.java')
ip = os.path.join(java, 'item/init/ModItems.java')
if os.path.exists(bp) and os.path.exists(ip):
    bsrc = strip_comments(open(bp, encoding='utf-8').read())
    field2id = dict(re.findall(r'\b([A-Z0-9_]+)\s*=\s*REGISTRY\.register(?:Block)?\(\s*"([a-z0-9_]+)"', bsrc))
    isrc = strip_comments(open(ip, encoding='utf-8').read())
    for f in re.findall(r'=\s*block\(\s*ModBlocks\.([A-Z0-9_]+)\s*\)', isrc):
        out.add(('item', field2id.get(f, '?' + f)))
# recipe types declared as RecipeType.register / Type INSTANCE ids
for dp, dn, fn in os.walk(java):
    for f in fn:
        if not f.endswith('.java'): continue
        src = strip_comments(open(os.path.join(dp, f), encoding='utf-8').read())
        for m in re.finditer(r'GameRules\.register\(\s*"([A-Za-z0-9_]+)"', src):
            out.add(('gamerule', m.group(1)))
        for m in re.finditer(r'GameRules\.Key<[^>]*>>?\s+\w+\s*=\s*register\(\s*"([A-Za-z0-9_]+)"', src):
            out.add(('gamerule', 'jigsaw_pp_' + m.group(1)))
        for m in re.finditer(r'static final String ID\s*=\s*"([a-z0-9_]+)"', src):
            out.add(('recipe_type_id', m.group(1)))
# datapack registries
data = os.path.join(root, 'src/main/resources/data/jigsaw_pp')
for sub, reg in [('enchantment', 'enchantment'), ('painting_variant', 'painting_variant')]:
    d = os.path.join(data, sub)
    if os.path.isdir(d):
        for f in os.listdir(d):
            if f.endswith('.json'):
                out.add((reg, f[:-5]))
for reg, i in sorted(out):
    print(reg, i)
