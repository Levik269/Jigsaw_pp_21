#!/usr/bin/env python3
"""Regenerate the checklist tables in PORTING.md.

usage: porting_checklist.py <port root> <reference root>

Items come from the 1.20.1 reference worktree, so nothing can drop out of the list.
Statuses live in tools/porting_status.json: {"<key>": "<status>"}; a key may also be
a prefix ending in '*' (e.g. "java:item/*") that applies to every item under it.
Only the text between <!-- BEGIN:name --> and <!-- END:name --> markers is rewritten.
"""
import json, os, re, subprocess, sys

port, ref = sys.argv[1], sys.argv[2]
# 'проверено в игре' only for what ran in a launched game (server, client or GameTest); the note says which run checked what
STATUSES = ('не начато', 'компилируется', 'проверено в игре', 'перенесено в датапак', 'удалено (см. причину)')
st_path = os.path.join(port, 'tools/porting_status.json')
status = json.load(open(st_path, encoding='utf-8')) if os.path.exists(st_path) else {}
notes_path = os.path.join(port, 'tools/porting_notes.json')
notes = json.load(open(notes_path, encoding='utf-8')) if os.path.exists(notes_path) else {}


def get(key):
    if key in status:
        return status[key]
    best = None
    for k, v in status.items():
        if k.endswith('*') and key.startswith(k[:-1]) and (best is None or len(k) > len(best[0])):
            best = (k, v)
    return best[1] if best else 'не начато'


def note(key):
    """Note for a key; like statuses, a key ending in '*' gives a note to every item under that prefix."""
    if key in notes:
        return notes[key]
    best = None
    for k, v in notes.items():
        if k.endswith('*') and key.startswith(k[:-1]) and (best is None or len(k) > len(best[0])):
            best = (k, v)
    return best[1] if best else ''


def table(header, rows):
    out = ['| ' + ' | '.join(header) + ' |', '|' + '---|' * len(header)]
    out += ['| ' + ' | '.join(r) + ' |' for r in rows]
    return '\n'.join(out)


blocks = {}
counts = {}

# Registry entries
ids = subprocess.run([sys.executable, os.path.join(port, 'tools/registry_ids.py'), ref],
                     capture_output=True, text=True, check=True).stdout.split('\n')
rows = []
for line in ids:
    if not line.strip():
        continue
    reg, rid = line.split(' ', 1)
    key = f'reg:{reg}:{rid}'
    s = get(key)
    counts[s] = counts.get(s, 0) + 1
    rows.append((reg, f'`{rid}`', s, note(key)))
blocks['registry'] = table(('Реестр', 'ID', 'Статус', 'Примечание'), rows)

# Java files
jroot = os.path.join(ref, 'src/main/java/net/svisvi/jigsawpp')
rows = []
for dp, dn, fn in os.walk(jroot):
    for f in fn:
        if f.endswith('.java'):
            rel = os.path.relpath(os.path.join(dp, f), jroot)
            rows.append(rel)
rows.sort()
trows = []
for rel in rows:
    key = f'java:{rel}'
    s = get(key)
    counts[s] = counts.get(s, 0) + 1
    trows.append((f'`{rel}`', s, note(key)))
blocks['java'] = f'Всего файлов в эталоне: {len(rows)}\n\n' + table(('Файл', 'Статус', 'Примечание'), trows)

# Mixins
mx = json.load(open(os.path.join(ref, 'src/main/resources/jigsaw_pp.mixins.json')))
trows = []
for side in ('mixins', 'client', 'server'):
    for m in mx.get(side, []):
        key = f'mixin:{m}'
        s = get(key)
        counts[s] = counts.get(s, 0) + 1
        trows.append((f'`{m}`', side, s, note(key)))
blocks['mixins'] = table(('Mixin', 'Сторона', 'Статус', 'Примечание'), trows)

# Access transformer
trows = []
for line in open(os.path.join(ref, 'src/main/resources/META-INF/accesstransformer.cfg'), encoding='utf-8'):
    line = line.strip()
    if not line or line.startswith('#'):
        continue
    entry = line.split('#')[0].strip()
    key = f'at:{entry}'
    s = get(key)
    counts[s] = counts.get(s, 0) + 1
    trows.append((f'`{entry}`', s, note(key)))
blocks['at'] = table(('Строка 1.20.1', 'Статус', 'Что стало'), trows)

# Resource folders
rroot = os.path.join(ref, 'src/main/resources')
trows = []
for dp, dn, fn in sorted(os.walk(rroot)):
    rel = os.path.relpath(dp, rroot)
    if rel.startswith('for_later'):
        continue
    files = [f for f in fn]
    if not files:
        continue
    key = f'res:{rel}'
    s = get(key)
    counts[s] = counts.get(s, 0) + 1
    trows.append((f'`{rel}`', str(len(files)), s, note(key)))
blocks['resources'] = table(('Папка 1.20.1', 'Файлов', 'Статус', 'Примечание'), trows)

blocks['summary'] = table(('Статус', 'Пунктов'), [(k, str(v)) for k, v in sorted(counts.items())])

p = os.path.join(port, 'PORTING.md')
doc = open(p, encoding='utf-8').read()
for name, body in blocks.items():
    pat = re.compile(rf'(<!-- BEGIN:{name} -->).*?(<!-- END:{name} -->)', re.S)
    if not pat.search(doc):
        sys.exit(f'marker {name} missing in PORTING.md')
    doc = pat.sub(lambda m: m.group(1) + '\n' + body + '\n' + m.group(2), doc)
open(p, 'w', encoding='utf-8').write(doc)
for k, v in sorted(counts.items()):
    print(f'{k}: {v}')
