#!/usr/bin/env python3
"""Writes a gzipped structure NBT (air box with a stone floor) used as the GameTest template.
usage: make_test_structure.py <out.nbt> <sx> <sy> <sz>"""
import gzip, struct, sys

def tag_string(s):
    b = s.encode('utf-8'); return struct.pack('>H', len(b)) + b
def named(t, name, payload):
    return bytes([t]) + tag_string(name) + payload
def int_(v): return struct.pack('>i', v)
def list_(t, items): return bytes([t]) + struct.pack('>i', len(items)) + b''.join(items)
def compound(entries): return b''.join(entries) + b'\x00'

out, sx, sy, sz = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), int(sys.argv[4])
palette = [compound([named(8, 'Name', tag_string('minecraft:stone'))]),
           compound([named(8, 'Name', tag_string('minecraft:air'))])]
blocks = []
for x in range(sx):
    for y in range(sy):
        for z in range(sz):
            state = 0 if y == 0 else 1
            blocks.append(compound([named(9, 'pos', list_(3, [int_(x), int_(y), int_(z)])), named(3, 'state', int_(state))]))
root = compound([
    named(3, 'DataVersion', int_(3955)),
    named(9, 'size', list_(3, [int_(sx), int_(sy), int_(sz)])),
    named(9, 'palette', list_(10, palette)),
    named(9, 'blocks', list_(10, blocks)),
    named(9, 'entities', list_(10, [])),
])
open(out, 'wb').write(gzip.compress(named(10, '', root)))
