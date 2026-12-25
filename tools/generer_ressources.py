#!/usr/bin/env python3
"""Génère les modèles (Java), textures, textes et données. Tout est provisoire côté visuel :
remplace les PNG ou les formes ci-dessous quand de vrais modèles seront prêts.
Usage : python3 tools/generer_ressources.py"""
import json, random, zlib
from pathlib import Path
from PIL import Image

RACINE = Path(__file__).resolve().parent.parent
RES = RACINE / 'src/main/resources'
A = RES / 'assets/familiers_mythiques'
D = RES / 'data'
JAVA = RACINE / 'src/main/java/fr/familiersmythiques/client/Formes.java'
ID = 'familiers_mythiques'

def rgb(h): return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))
def nuance(c, f): return tuple(max(0, min(255, round(v * f))) for v in c)

# --- Formes : (nom, parent, pivot, rotation, [(x, y, z, l, h, p, couleur)]) ; y vers le bas, sol a 24, avant = -z
def pattes(noms, xs, zs, y, l, col, pied):
    r = []
    for n, x, z in noms_pos(noms, xs, zs):
        h = 24 - y
        r.append((n, None, (x, y, z), (0, 0, 0), [(-l/2, 0, -l/2, l, h - 2, l, col), (-l/2, h - 2, -l/2 - .5, l, 2, l + 1, pied)]))
    return r

def noms_pos(noms, xs, zs):
    return [(noms[0], xs, zs[0]), (noms[1], -xs, zs[0]), (noms[2], xs, zs[1]), (noms[3], -xs, zs[1])]

JAMBES = ['jambe_avant_gauche', 'jambe_avant_droite', 'jambe_arriere_gauche', 'jambe_arriere_droite']

def ailes(y, z, env, prof, col, bord):
    return [
        ('aile_gauche', None, (5, y, z), (0, 0, 0), [(0, -1, -1, env, 2, 3, bord), (0, 0, 2, env, 1, prof, col)]),
        ('bout_gauche', 'aile_gauche', (env, 0, 0), (0, 0, 0), [(0, -1, -1, env - 2, 1, 2, bord), (0, 0, 1, env - 2, 1, prof - 3, col)]),
        ('aile_droite', None, (-5, y, z), (0, 0, 0), [(-env, -1, -1, env, 2, 3, bord), (-env, 0, 2, env, 1, prof, col)]),
        ('bout_droit', 'aile_droite', (-env, 0, 0), (0, 0, 0), [(-(env - 2), -1, -1, env - 2, 1, 2, bord), (-(env - 2), 0, 1, env - 2, 1, prof - 3, col)]),
    ]

def dragon():
    c, v, n, d = rgb('B93A24'), rgb('E8A24A'), rgb('3A1D1A'), rgb('8C2A1C')
    return [
        ('corps', None, (0, 8, 0), (0, 0, 0), [(-5, -5, -9, 10, 10, 18, c), (-4, 5, -8, 8, 1, 16, v), (-1, -7, -6, 2, 2, 3, n), (-1, -7, 0, 2, 2, 3, n), (-1, -7, 5, 2, 2, 3, n)]),
        ('cou', None, (0, 6, -8), (-.5, 0, 0), [(-3, -3, -8, 6, 6, 9, c)]),
        ('tete', None, (0, 1, -14), (0, 0, 0), [(-4, -5, -6, 8, 7, 8, c), (-3, -2, -12, 6, 4, 6, d), (-4, -9, 0, 2, 5, 2, n), (2, -9, 0, 2, 5, 2, n)]),
        ('queue', None, (0, 6, 8), (-.15, 0, 0), [(-3, -3, 0, 6, 6, 10, c)]),
        ('queue2', 'queue', (0, 0, 10), (0, 0, 0), [(-2, -2, 0, 4, 4, 10, c), (-3, -1, 9, 6, 2, 4, n)]),
    ] + pattes(JAMBES, 4, (-6, 6), 11, 4, c, n) + ailes(4, -5, 14, 14, d, n)

def loup(c, clair, sombre, oeil, queues, extra=()):
    q = []
    for i in range(queues):
        a = (i - (queues - 1) / 2) * .38
        q.append((f'queue{"" if i == 0 else "_" + str(i)}', None, (0, 5, 9), (.45 - abs(a) * .2, a, 0),
                  [(-2, -2, 0, 4, 4, 11, c), (-1.5, -1.5, 11, 3, 3, 4, clair)]))
    return [
        ('corps', None, (0, 8, 0), (0, 0, 0), [(-5, -5, -10, 10, 10, 9, c), (-4, -4, -1, 8, 8, 11, c), (-6, -6, -9, 12, 7, 6, clair)]),
        ('tete', None, (0, 3, -10), (0, 0, 0), [(-4, -5, -6, 8, 8, 7, c), (-2, -1, -11, 4, 4, 5, clair), (-1, -1.5, -11.5, 2, 1, 1, sombre), (-4, -9, -2, 3, 5, 2, sombre), (1, -9, -2, 3, 5, 2, sombre)]),
        *extra] + q + pattes(JAMBES, 3.2, (-7, 7), 11, 3, c, clair)

def griffon():
    p, l, b, n = rgb('F0E6D2'), rgb('C98F3C'), rgb('F2B632'), rgb('6B4522')
    return [
        ('corps', None, (0, 8, 0), (0, 0, 0), [(-5, -5, -9, 10, 10, 9, p), (-4.5, -4, 0, 9, 9, 10, l)]),
        ('cou', None, (0, 6, -8), (-.6, 0, 0), [(-3.5, -4, -6, 7, 7, 8, p)]),
        ('tete', None, (0, 0, -11), (0, 0, 0), [(-4, -5, -5, 8, 8, 8, p), (-1.5, -1, -9, 3, 3, 4, b), (-1, 2, -9, 2, 2, 2, b), (-4, -8, 0, 2, 4, 2, n), (2, -8, 0, 2, 4, 2, n)]),
        ('queue', None, (0, 5, 9), (-.5, 0, 0), [(-1, -1, 0, 2, 2, 12, l), (-2, -2, 11, 4, 4, 4, n)]),
    ] + pattes(JAMBES, 3.5, (-6, 7), 11, 3.5 if False else 4, l, b) + ailes(4, -5, 14, 13, p, n)

def kelpie():
    c, a, n, m = rgb('2C6F6A'), rgb('5FD0B0'), rgb('173B3F'), rgb('3FA383')
    return [
        ('corps', None, (0, 7, 0), (0, 0, 0), [(-5, -5, -10, 10, 10, 20, c)]),
        ('cou', None, (0, 4, -8), (.45, 0, 0), [(-2.5, -11, -4, 5, 13, 7, c), (-1, -13, 2, 2, 14, 3, a)]),
        ('tete', None, (0, -6, -12), (.35, 0, 0), [(-3, -4, -5, 6, 6, 8, c), (-2.5, -3, -11, 5, 5, 6, m), (-3, -8, 1, 2, 4, 1, a), (1, -8, 1, 2, 4, 1, a)]),
        ('queue', None, (0, 4, 10), (-.6, 0, 0), [(-2, -2, 0, 4, 4, 10, m), (-5, -.5, 9, 10, 1, 8, a)]),
    ] + pattes(JAMBES, 3.2, (-7, 8), 11, 4, c, n)

def phenix():
    o, r, j, b = rgb('F27A1F'), rgb('C5281C'), rgb('FFD24A'), rgb('5A2A12')
    return [
        ('corps', None, (0, 10, 0), (-.25, 0, 0), [(-5, -5, -8, 10, 10, 16, o), (-4, 3, -7, 8, 3, 12, j)]),
        ('tete', None, (0, 3, -8), (0, 0, 0), [(-3.5, -8, -4, 7, 10, 7, o), (-1.5, -5, -8, 3, 3, 4, b), (-.5, -13, -3, 1, 6, 6, j)]),
        ('queue', None, (0, 9, 7), (-.2, 0, 0), [(-2, -1, 0, 4, 1, 16, r), (-1, -1.5, 15, 2, 2, 5, j)]),
        ('queue_1', None, (0, 9, 7), (-.1, .35, 0), [(-1.5, -1, 0, 3, 1, 14, j)]),
        ('queue_2', None, (0, 9, 7), (-.1, -.35, 0), [(-1.5, -1, 0, 3, 1, 14, j)]),
        ('jambe_arriere_gauche', None, (3, 15, 1), (0, 0, 0), [(-1, 0, -1, 2, 8, 2, b), (-1.5, 8, -4, 3, 1, 5, b)]),
        ('jambe_arriere_droite', None, (-3, 15, 1), (0, 0, 0), [(-1, 0, -1, 2, 8, 2, b), (-1.5, 8, -4, 3, 1, 5, b)]),
    ] + ailes(6, -5, 15, 13, r, o)

def basilic():
    c, v, s, j = rgb('5E8F2F'), rgb('C6CF6A'), rgb('2F4A1C'), rgb('E3C63A')
    return [
        ('corps', None, (0, 17, 0), (0, 0, 0), [(-6, -4, -9, 12, 10, 18, c), (-4, -5, -8, 8, 1, 16, s)]),
        ('cou', None, (0, 15, -8), (-.55, 0, 0), [(-4, -4, -9, 8, 8, 10, c), (-3, 4, -8, 6, 1, 8, v)]),
        ('tete', None, (0, 8, -15), (0, 0, 0), [(-5, -4, -8, 10, 7, 10, c), (-4, 2, -8, 8, 1, 6, v), (-4, -8, -2, 1, 5, 4, j), (0, -9, -3, 1, 6, 5, j), (3, -8, -2, 1, 5, 4, j), (-3, 3, -7, 1, 2, 1, (240, 240, 230)), (2, 3, -7, 1, 2, 1, (240, 240, 230))]),
        ('queue', None, (0, 18, 8), (0, 0, 0), [(-5, -4, 0, 10, 9, 12, c), (-3, -5, 1, 6, 1, 10, s)]),
        ('queue2', 'queue', (0, 1, 12), (0, 0, 0), [(-3.5, -3, 0, 7, 7, 12, c)]),
        ('queue3', 'queue2', (0, 1, 12), (0, 0, 0), [(-2, -2, 0, 4, 5, 11, s)]),
    ]

def tortue():
    c, e, f, p = rgb('4B6F5E'), rgb('2C3E48'), rgb('8FB7A0'), rgb('5F8C8A')
    return [
        ('corps', None, (0, 15, 0), (0, 0, 0), [(-9, -4, -10, 18, 7, 20, e), (-7, -8, -8, 14, 4, 16, p), (-4, -10, -5, 8, 2, 10, e), (-8, 3, -9, 16, 2, 18, f)]),
        ('tete', None, (0, 13, -10), (0, 0, 0), [(-3.5, -4, -8, 7, 7, 9, c), (-3, 1, -9, 6, 2, 2, f)]),
        ('queue', None, (0, 15, 9), (.35, 0, 0), [(-1.5, -1.5, 0, 3, 3, 9, c)]),
        ('queue2', 'queue', (0, 0, 9), (.5, 0, 0), [(-1, -1, 0, 2, 2, 7, c), (-1.5, -1.5, 6, 3, 3, 4, f)]),
    ] + pattes(JAMBES, 7, (-7, 7), 17, 5, c, f)

ESPECES = {
    'dragon': dragon(), 'fenrir': loup(rgb('5C6B7E'), rgb('A9C4DE'), rgb('2A313D'), rgb('7FE0FF'), 1),
    'griffon': griffon(), 'kelpie': kelpie(), 'phenix': phenix(),
    'kitsune': loup(rgb('F3EEE8'), rgb('F0B07A'), rgb('C84B31'), rgb('FF5A3C'), 5),
    'basilic': basilic(), 'tortue': tortue(),
}
YEUX = {'dragon': 'FFE14A', 'fenrir': '7FE0FF', 'griffon': '2B1A0C', 'kelpie': 'E8FFF4', 'phenix': 'FFF6C8',
        'kitsune': 'FF4A2E', 'basilic': 'FF3B3B', 'tortue': 'FFD86B'}
TAILLE = 128

def f(x): return f'{round(float(x), 3)}F'

def modeles():
    dossier = A / 'textures/entity'; dossier.mkdir(parents=True, exist_ok=True)
    sortie = ['package fr.familiersmythiques.client;', '', 'import fr.familiersmythiques.Espece;',
              'import net.minecraft.client.model.geom.PartPose;',
              'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
              'import net.minecraft.client.model.geom.builders.LayerDefinition;',
              'import net.minecraft.client.model.geom.builders.MeshDefinition;',
              'import net.minecraft.client.model.geom.builders.PartDefinition;', '',
              '/** Fichier généré par tools/generer_ressources.py : ne pas modifier à la main. */',
              'final class Formes {', '\tprivate Formes() {', '\t}', '',
              '\tstatic LayerDefinition creer(Espece espece) {', '\t\treturn switch (espece) {']
    sortie += [f'\t\t\tcase {n.upper()} -> {n}();' for n in ESPECES]
    sortie += ['\t\t};', '\t}']
    for nom, pieces in ESPECES.items():
        rnd = random.Random(zlib.crc32(nom.encode()))
        img = Image.new('RGBA', (TAILLE, TAILLE), (0, 0, 0, 0))
        boites = [(pi, bi, b) for pi, p in enumerate(pieces) for bi, b in enumerate(p[4])]
        import math
        dim = lambda b: tuple(math.ceil(v) for v in b[3:6])
        boites.sort(key=lambda t: -(dim(t[2])[1] + dim(t[2])[2]))
        x = y = rang = 0; uv = {}
        for pi, bi, b in boites:
            l, h, p = dim(b); w = 2 * (l + p); t = h + p
            if x + w > TAILLE: x, y, rang = 0, y + rang, 0
            assert y + t <= TAILLE, (nom, 'texture trop petite')
            uv[pi, bi] = (x, y); rang = max(rang, t)
            faces = [(x + p, y, l, p, 1.12), (x + p + l, y, l, p, .7), (x, y + p, p, h, .9), (x + p, y + p, l, h, 1),
                     (x + p + l, y + p, p, h, .9), (x + 2 * p + l, y + p, l, h, .85)]
            for fx, fy, fl, fh, lum in faces:
                for i in range(fl):
                    for j in range(fh):
                        g = 1 + rnd.uniform(-.09, .09) - (.12 if (i + 2 * j) % 5 == 0 else 0)
                        img.putpixel((fx + i, fy + j), nuance(b[6], lum * g) + (255,))
            if pieces[pi][0] == 'tete' and bi == 0:   # yeux sur la face avant, et sur les cotes
                o = rgb(YEUX[nom]) + (255,); yy = y + p + max(1, h // 3)
                for px in (x + p + 1, x + p + l - 2, x + p - 2, x + p + l + 1):
                    img.putpixel((px, yy), o); img.putpixel((px, yy + 1), nuance(o[:3], .35) + (255,))
            x += w
        img.save(dossier / f'{nom}.png')
        sortie += ['', f'\tprivate static LayerDefinition {nom}() {{', '\t\tMeshDefinition maillage = new MeshDefinition();',
                   '\t\tPartDefinition racine = maillage.getRoot();']
        parents = {p[1] for p in pieces if p[1]}
        for pi, (n, parent, piv, rot, bs) in enumerate(pieces):
            c = 'CubeListBuilder.create()' + ''.join(
                f'\n\t\t\t\t.texOffs({uv[pi, bi][0]}, {uv[pi, bi][1]}).addBox({", ".join(f(v) for v in b[:6])})' for bi, b in enumerate(bs))
            pose = f'PartPose.offsetAndRotation({", ".join(f(v) for v in (*piv, *rot))})'
            aff = f'PartDefinition {n} = ' if n in parents else ''
            sortie.append(f'\t\t{aff}{parent or "racine"}.addOrReplaceChild("{n}", {c},\n\t\t\t\t{pose});')
        sortie += [f'\t\treturn LayerDefinition.create(maillage, {TAILLE}, {TAILLE});', '\t}']
    JAVA.write_text('\n'.join(sortie + ['}', '']), encoding='utf-8')

# --- Oeufs et blocs --------------------------------------------------------------------------------
OEUFS = {'dragon': ('B93A24', 'FFB347'), 'fenrir': ('5C6B7E', 'CDE8FF'), 'griffon': ('E9D9B4', 'C98F3C'), 'kelpie': ('2C6F6A', '7FF0CC'),
         'phenix': ('F27A1F', 'FFE27A'), 'kitsune': ('F3EEE8', 'E0533A'), 'basilic': ('5E8F2F', 'E3C63A'), 'tortue': ('34505A', '9CCBB4')}

def ecrire(chemin, donnees):
    chemin.parent.mkdir(parents=True, exist_ok=True)
    chemin.write_text(json.dumps(donnees, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

def oeufs():
    t = A / 'textures/item'; t.mkdir(parents=True, exist_ok=True)
    for nom, (a, b) in OEUFS.items():
        a, b = rgb(a), rgb(b); rnd = random.Random(zlib.crc32(b'oeuf' + nom.encode()))
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        dedans = lambda x, y: ((x - 7.5) / (5.6 - max(0, 7 - y) * .28)) ** 2 + ((y - 8.3) / 7.2) ** 2 <= 1
        taches = [(rnd.randint(4, 11), rnd.randint(3, 13)) for _ in range(6)]
        for x in range(16):
            for y in range(16):
                if not dedans(x, y): continue
                bord = not all(dedans(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                c = b if any(abs(x - i) + abs(y - j) <= 1 for i, j in taches) else a
                img.putpixel((x, y), nuance(c, .45 if bord else 1.25 - (x + y) * .03) + (255,))
        img.save(t / f'oeuf_{nom}.png')
        ecrire(A / f'items/oeuf_{nom}.json', {'model': {'type': 'minecraft:model', 'model': f'{ID}:item/oeuf_{nom}'}})
        ecrire(A / f'models/item/oeuf_{nom}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{ID}:item/oeuf_{nom}'}})

def cube(de, a, tex): return {'from': de, 'to': a, 'faces': {c: {'texture': tex} for c in ('north', 'south', 'east', 'west', 'up', 'down')}}

def blocs():
    b = {
        'autel': ({'particle': 'minecraft:block/chiseled_stone_bricks', 'p': 'minecraft:block/polished_blackstone', 'c': 'minecraft:block/chiseled_stone_bricks', 'a': 'minecraft:block/amethyst_block', 'o': 'minecraft:block/gold_block'},
                  [cube([1, 0, 1], [15, 3, 15], '#p'), cube([4, 3, 4], [12, 11, 12], '#c'), cube([1, 11, 1], [15, 14, 15], '#p'), cube([5, 14, 5], [11, 14.5, 11], '#a'),
                   *[cube([x, 14, z], [x + 2, 16, z + 2], '#o') for x in (1, 13) for z in (1, 13)]]),
        'nid': ({'particle': 'minecraft:block/hay_block_side', 'f': 'minecraft:block/hay_block_side', 'l': 'minecraft:block/white_wool'},
                [cube([1, 0, 1], [15, 2, 15], '#f'), cube([3, 2, 3], [13, 3, 13], '#l'), cube([0, 0, 0], [16, 5, 3], '#f'), cube([0, 0, 13], [16, 5, 16], '#f'), cube([0, 0, 3], [3, 5, 13], '#f'), cube([13, 0, 3], [16, 5, 13], '#f')]),
        'mangeoire': ({'particle': 'minecraft:block/spruce_planks', 'b': 'minecraft:block/spruce_planks', 'f': 'minecraft:block/hay_block_top', 'm': 'minecraft:block/iron_block'},
                      [cube([1, 0, 1], [15, 2, 15], '#b'), cube([3, 2, 3], [13, 5, 13], '#f'), cube([1, 2, 1], [15, 8, 3], '#b'), cube([1, 2, 13], [15, 8, 15], '#b'), cube([1, 2, 3], [3, 8, 13], '#b'), cube([13, 2, 3], [15, 8, 13], '#b'), cube([.5, 5, .5], [15.5, 6, 1], '#m'), cube([.5, 5, 15], [15.5, 6, 15.5], '#m')]),
    }
    recettes = {
        'autel': ([' A ', 'GEG', 'SSS'], {'A': 'minecraft:amethyst_shard', 'G': 'minecraft:gold_ingot', 'E': 'minecraft:chiseled_stone_bricks', 'S': 'minecraft:stone_bricks'}),
        'nid': (['   ', 'HLH', 'HHH'], {'H': 'minecraft:hay_block', 'L': '#minecraft:wool'}),
        'mangeoire': (['P P', 'PBP', 'PPP'], {'P': '#minecraft:planks', 'B': 'minecraft:bowl'}),
    }
    for nom, (tex, elements) in b.items():
        ecrire(A / f'blockstates/{nom}.json', {'variants': {'': {'model': f'{ID}:block/{nom}'}}})
        ecrire(A / f'models/block/{nom}.json', {'parent': 'minecraft:block/block', 'textures': tex, 'elements': elements})
        ecrire(A / f'items/{nom}.json', {'model': {'type': 'minecraft:model', 'model': f'{ID}:block/{nom}'}})
        ecrire(D / ID / f'loot_table/blocks/{nom}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0, 'conditions': [{'condition': 'minecraft:survives_explosion'}], 'entries': [{'type': 'minecraft:item', 'name': f'{ID}:{nom}'}]}], 'random_sequence': f'{ID}:blocks/{nom}'})
        motif, cle = recettes[nom]
        ecrire(D / ID / f'recipe/{nom}.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'key': cle, 'pattern': [l for l in motif if l.strip()], 'result': {'id': f'{ID}:{nom}'}})
    ecrire(D / 'minecraft/tags/block/mineable/pickaxe.json', {'values': [f'{ID}:autel']})
    ecrire(D / 'minecraft/tags/block/mineable/axe.json', {'values': [f'{ID}:mangeoire']})
    ecrire(D / 'minecraft/tags/block/mineable/hoe.json', {'values': [f'{ID}:nid']})

NOURRITURE = {
    'dragon': 'beef cooked_beef porkchop cooked_porkchop blaze_powder', 'fenrir': 'beef mutton porkchop rabbit bone',
    'griffon': 'rabbit cooked_rabbit chicken cooked_chicken salmon', 'kelpie': 'kelp dried_kelp seagrass cod salmon',
    'phenix': 'wheat_seeds sweet_berries glow_berries blaze_powder', 'kitsune': 'sweet_berries rabbit chicken golden_carrot',
    'basilic': 'spider_eye rotten_flesh egg chicken', 'tortue': 'seagrass kelp cod melon_slice'}

# id : (nom, origine, actif, description active, passif, description passive, monture)
FR = {
 'dragon': ('Dragon', 'Légendes d\'Europe', 'Souffle ardent', 'Attaque : un cône de feu brûle les monstres devant toi.', 'Sang de braise', 'Tu ne crains plus le feu ni la lave.', 'Monture volante'),
 'fenrir': ('Fenrir', 'Mythologie nordique', 'Hurlement du Ragnarök', 'Boost : force et vitesse pour vous deux, monstres affaiblis.', 'Crocs du chasseur', 'Tes coups font 20 % de dégâts en plus.', 'Monture la plus rapide au sol'),
 'griffon': ('Griffon', 'Mythologie grecque', 'Bourrasque', 'Attaque : repousse les monstres et te propulse dans les airs.', 'Plumes légères', 'Tu ne subis plus de dégâts de chute.', 'Monture volante, la plus vive'),
 'kelpie': ('Kelpie', 'Folklore celtique', 'Raz-de-marée', 'Attaque : une vague blesse, repousse et ralentit.', 'Souffle des lochs', 'Tu respires sous l\'eau et nages plus vite.', 'Monture aquatique et terrestre'),
 'phenix': ('Phénix', 'Mythes grecs et égyptiens', 'Renaissance', 'Boost : vous soigne tous les deux et brûle les monstres proches.', 'Cendres vives', 'Sous la moitié de ta vie, tu guéris peu à peu.', 'Monture volante'),
 'kitsune': ('Kitsune', 'Folklore japonais', 'Illusion', 'Boost : invisible, les monstres perdent ta trace.', 'Pas de renard', 'Tu cours plus vite.', 'Monture rapide'),
 'basilic': ('Basilic', 'Bestiaires médiévaux', 'Regard pétrifiant', 'Attaque : immobilise et empoisonne les monstres devant toi.', 'Sang venimeux', 'Immunisé au poison, et qui te frappe est empoisonné.', 'Monture terrestre'),
 'tortue': ('Tortue noire', 'Mythologie chinoise', 'Carapace céleste', 'Boost : grosse protection temporaire pour vous deux.', 'Peau de pierre', 'Tu subis 20 % de dégâts en moins.', 'Monture aquatique, très résistante'),
}
EN = {
 'dragon': ('Dragon', 'European legends', 'Fiery Breath', 'Attack: a cone of fire burns monsters in front of you.', 'Ember Blood', 'Fire and lava no longer hurt you.', 'Flying mount'),
 'fenrir': ('Fenrir', 'Norse mythology', 'Ragnarok Howl', 'Boost: strength and speed for both of you, monsters weakened.', 'Hunter\'s Fangs', 'Your hits deal 20% more damage.', 'Fastest ground mount'),
 'griffon': ('Griffin', 'Greek mythology', 'Gust', 'Attack: pushes monsters back and launches you upward.', 'Light Feathers', 'You take no fall damage.', 'Flying mount, the swiftest'),
 'kelpie': ('Kelpie', 'Celtic folklore', 'Tidal Wave', 'Attack: a wave hurts, pushes and slows.', 'Breath of the Lochs', 'You breathe underwater and swim faster.', 'Water and land mount'),
 'phenix': ('Phoenix', 'Greek and Egyptian myths', 'Rebirth', 'Boost: heals you both and burns nearby monsters.', 'Live Ashes', 'Below half health, you slowly heal.', 'Flying mount'),
 'kitsune': ('Kitsune', 'Japanese folklore', 'Illusion', 'Boost: invisible, monsters lose track of you.', 'Fox Steps', 'You run faster.', 'Fast mount'),
 'basilic': ('Basilisk', 'Medieval bestiaries', 'Petrifying Gaze', 'Attack: freezes and poisons monsters in front of you.', 'Venomous Blood', 'Immune to poison, and attackers get poisoned.', 'Ground mount'),
 'tortue': ('Black Tortoise', 'Chinese mythology', 'Celestial Shell', 'Boost: strong temporary protection for both of you.', 'Stone Skin', 'You take 20% less damage.', 'Water mount, very sturdy'),
}
CHAMPS = ('nom', 'origine', 'actif', 'actif_desc', 'passif', 'passif_desc', 'monture')

COMMUN = {  # cle : (francais, anglais)
 'item.%s.oeuf.lie': ('Lié à ton âme : impossible à perdre', 'Soulbound: cannot be lost'),
 'item.%s.oeuf.usage': ('Clic droit : faire éclore, appeler ou ranger', 'Right-click: hatch, call or store'),
 'block.%s.autel': ('Autel des familiers', 'Familiar Altar'), 'block.%s.nid': ('Nid de familier', 'Familiar Nest'), 'block.%s.mangeoire': ('Mangeoire', 'Feeder'),
 'stade.%s.bebe': ('Bébé', 'Baby'), 'stade.%s.jeune': ('Jeune', 'Young'), 'stade.%s.adulte': ('Adulte', 'Adult'),
 'affection.%s.inconnu.nom': ('Inconnu', 'Stranger'), 'affection.%s.inconnu.bonus': ('Aucun bonus', 'No bonus'),
 'affection.%s.complice.nom': ('Complice', 'Companion'), 'affection.%s.complice.bonus': ('+20 %% de vie pour le familier', '+20%% familiar health'),
 'affection.%s.ami.nom': ('Ami', 'Friend'), 'affection.%s.ami.bonus': ('compétence rechargée 15 %% plus vite', 'ability recharges 15%% faster'),
 'affection.%s.loyal.nom': ('Loyal', 'Loyal'), 'affection.%s.loyal.bonus': ('+25 %% de dégâts, monture plus rapide', '+25%% damage, faster mount'),
 'affection.%s.ame_soeur.nom': ('Âme sœur', 'Soulmate'), 'affection.%s.ame_soeur.bonus': ('recharge -30 %%, +2 cœurs pour toi', 'recharge -30%%, +2 hearts for you'),
 'key.category.%s.principal': ('Familiers Mythiques', 'Mythic Familiars'),
 'key.%s.competence': ('Compétence du familier', 'Familiar ability'), 'key.%s.appeler': ('Appeler / ranger le familier', 'Call / store familiar'), 'key.%s.fiche': ('Fiche du familier', 'Familiar screen'),
 'ecran.%s.choix': ('Choisis ton familier', 'Choose your familiar'), 'ecran.%s.definitif': ('Ce choix est définitif.', 'This choice is permanent.'),
 'ecran.%s.confirmer': ('Choisir cet œuf', 'Choose this egg'), 'ecran.%s.plus_tard': ('Plus tard', 'Later'),
 'ecran.%s.actif': ('Compétence : %%s (%%s s)', 'Ability: %%s (%%s s)'), 'ecran.%s.passif': ('Passif : %%s', 'Passive: %%s'),
 'ecran.%s.fiche': ('Mon familier', 'My familiar'), 'ecran.%s.bouton': ('Familier', 'Familiar'),
 'ecran.%s.vie': ('Vie %%s / %%s', 'Health %%s / %%s'), 'ecran.%s.croissance': ('Croissance : %%s', 'Growth: %%s'), 'ecran.%s.affection': ('Affection : %%s', 'Affection: %%s'),
 'ecran.%s.prochain': ('Prochain palier : %%s', 'Next tier: %%s'), 'ecran.%s.palier_max': ('Lien maximal atteint', 'Maximum bond reached'),
 'ecran.%s.appeler': ('Appeler', 'Call'), 'ecran.%s.ranger': ('Ranger', 'Store'), 'ecran.%s.eclore': ('Faire éclore', 'Hatch'),
 'ecran.%s.rester': ('Rester ici', 'Stay here'), 'ecran.%s.suivre': ('Me suivre', 'Follow me'),
 'ecran.%s.combat_oui': ('Combat : oui', 'Fighting: on'), 'ecran.%s.combat_non': ('Combat : non', 'Fighting: off'),
 'ecran.%s.caresser': ('Caresser', 'Pet'), 'ecran.%s.competence': ('Compétence', 'Ability'), 'ecran.%s.nom': ('Nom', 'Name'),
 'ecran.%s.dans_oeuf': ('Dans son œuf', 'In its egg'), 'ecran.%s.repos': ('Se repose : %%s s', 'Resting: %%s s'),
 'ecran.%s.pret': ('Prêt', 'Ready'), 'ecran.%s.recharge': ('%%s s', '%%s s'), 'ecran.%s.monture_verrou': ('%%s (à l\'âge adulte)', '%%s (once adult)'),
 'message.%s.choisi': ('Ton œuf t\'attend : clic droit pour faire éclore %%s', 'Your egg awaits: right-click to hatch %%s'),
 'message.%s.eclosion': ('%%s sort de son œuf !', '%%s hatches!'), 'message.%s.range': ('%%s retourne dans son œuf', '%%s returns to its egg'),
 'message.%s.repos': ('%%s se repose encore %%s s', '%%s is resting for %%s more s'), 'message.%s.appele': ('%%s répond à ton appel', '%%s answers your call'),
 'message.%s.reste': ('%%s reste ici', '%%s stays here'), 'message.%s.suit': ('%%s te suit', '%%s follows you'),
 'message.%s.vaincu': ('%%s est vaincu et se repose %%s s dans son œuf', '%%s is defeated and rests %%s s in its egg'),
 'message.%s.absent': ('Ton familier n\'est pas à tes côtés', 'Your familiar is not by your side'), 'message.%s.nid': ('%%s se repose dans son nid', '%%s rests in its nest'),
 'message.%s.pleine_forme': ('%%s est en pleine forme', '%%s is in perfect shape'), 'message.%s.ranime': ('L\'autel ramène %%s', 'The altar brings %%s back'),
 'message.%s.rassasie': ('%%s n\'a plus faim (encore %%s s)', '%%s is full (%%s s left)'), 'message.%s.nourri': ('%%s se régale : +%%s de croissance', '%%s enjoys it: +%%s growth'),
 'message.%s.caresse': ('%%s adore ça', '%%s loves it'), 'message.%s.caresse_attente': ('%%s a eu assez de caresses (encore %%s s)', '%%s has had enough petting (%%s s left)'),
 'message.%s.grandit': ('%%s grandit : ses pouvoirs sont plus forts !', '%%s grows up: its powers are stronger!'), 'message.%s.monture': ('%%s est adulte : clic droit pour le chevaucher !', '%%s is an adult: right-click to ride!'),
 'message.%s.affection': ('%%s te considère désormais comme : %%s (%%s)', '%%s now sees you as: %%s (%%s)'), 'message.%s.recharge': ('Compétence prête dans %%s s', 'Ability ready in %%s s'),
 'message.%s.mangeoire': ('Mangeoire : %%s x %%s', 'Feeder: %%s x %%s'), 'message.%s.mangeoire_vide': ('La mangeoire est vide', 'The feeder is empty'),
 'message.%s.reinitialise': ('Le familier de %%s est réinitialisé', '%%s\'s familiar has been reset'),
}

def textes():
    for langue, especes, i in (('fr_fr', FR, 0), ('en_us', EN, 1)):
        t = {}
        for cle, v in COMMUN.items():
            t[cle % ID] = v[i].replace('%%', '%') if 'bonus' not in cle else v[i].replace('%%', '%%')
        for e, valeurs in especes.items():
            for champ, texte in zip(CHAMPS, valeurs): t[f'espece.{ID}.{e}.{champ}'] = texte.replace('%', '%%')
            t[f'entity.{ID}.{e}'] = valeurs[0]
            t[f'item.{ID}.oeuf_{e}'] = (f'Œuf : {valeurs[0]}', f'{valeurs[0]} Egg')[i]
        ecrire(A / f'lang/{langue}.json', t)
    for e, l in NOURRITURE.items():
        ecrire(D / ID / f'tags/item/nourriture/{e}.json', {'values': [f'minecraft:{x}' for x in l.split()]})

if __name__ == '__main__':
    modeles(); oeufs(); blocs(); textes()
    print('Ressources générées')
