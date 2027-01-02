#!/usr/bin/env python3
"""Esculpe en 3D los platos, las bebidas y las frutas: models/item/*.json y textures/item/plato/*.png. También la olla.

    python3 -B tools/build_dishes.py [nombre ...]
    python3 -B tools/build_dishes.py --hoja salida.png     # solo una hoja para revisarlos

El dibujo plano de cada ítem se queda como color de las migas al comer.
"""
import sys
from math import atan2, cos, hypot, pi, sin

from voxel import Sculpt, chance, mix, preview, shade

C = 7.5
CLAY, CLAY_DARK = (164, 84, 52), (118, 56, 38)
PLATE, PLATE_RIM = (232, 228, 218), (196, 190, 178)
GLASS, GLASS_LIGHT = (176, 214, 226), (222, 242, 248)
LEAF, LEAF_LIGHT, LEAF_DARK = (62, 138, 56), (112, 184, 82), (36, 92, 42)
DOUGH, TOAST, BURNT = (238, 212, 142), (222, 166, 78), (150, 92, 44)
CHEESE, EGG_WHITE, YOLK = (250, 240, 200), (250, 248, 240), (250, 186, 46)


def speckled(base, spots, amount, seed=""):
    return lambda x, y, z, *_: spots if chance(seed, x, y, z, "mota") < amount else base


def rounded(base, low, high=None, top=10, bottom=0):
    """Más claro arriba y más oscuro abajo, como si le diera el sol."""
    def color(x, y, z):
        t = max(0.0, min(1.0, (y - bottom) / (top - bottom)))
        return mix(low, high or base, t)
    return color


def bowl(name, broth, things, seeds=0.0, seed_color=None):
    """Cuenco de barro con caldo. ``things``: ``(x, z, radio, color)`` de lo que asoma."""
    s = Sculpt(name, flat=True)
    s.disc((C, C), lambda y: (3.4, 4.6, 5.6, 6.4, 6.9, 7.2)[y], 0, 5, lambda x, y, z: CLAY_DARK if y == 0 else CLAY)
    s.paint(lambda x, y, z: y == 3, lambda x, y, z, c: CLAY_DARK if (x + z) % 3 == 0 else c)
    s.cut(lambda x, y, z: y == 5 and hypot(x - C, z - C) < 6.3)
    s.paint(lambda x, y, z: y == 4 and hypot(x - C, z - C) < 6.3,
            lambda x, y, z, c: seed_color if seeds and chance(name, x, z) < seeds else mix(broth, shade(broth, 1.16), chance(x // 2, z // 2)))
    for x, z, r, color in things:
        s.disc((x, z), r, 5, 5, color)
    return s


def dish(name, rx, rz):
    s = Sculpt(name, flat=True)
    s.disc((C, C), (rx - 2, rz - 2), 0, 0, PLATE_RIM)
    s.disc((C, C), (rx, rz), 1, 1, lambda x, y, z: PLATE_RIM if hypot((x - C) / rx, (z - C) / rz) > 0.86 else PLATE)
    return s


def glass(name, drink, top, garnish):
    """Vaso alto con pitillo y una fruta en el borde."""
    s = Sculpt(name)

    def color(x, y, z):
        if y == 0:
            return GLASS
        if y >= 11:
            return GLASS_LIGHT
        if x == 5 and y > 2:
            return mix(drink, GLASS_LIGHT, 0.45)
        return mix(shade(drink, 0.86), top, y / 10)
    s.disc((C, C), lambda y: 2.9 + y * 0.09, 0, 12, color)
    s.cut(lambda x, y, z: y >= 11 and hypot(x - C, z - C) < 2.9)
    s.paint(lambda x, y, z: y == 10, mix(top, GLASS_LIGHT, 0.25))
    s.rod((8.5, 10, 8.5), (10, 15, 10), 0.8, lambda x, y, z: (240, 240, 240) if y % 3 == 0 else (226, 66, 96))
    garnish(s)
    return s


def bottle(name, body, label, art, cap, glass_color):
    s = Sculpt(name)
    s.disc((C, C), lambda y: 3.4 if y < 8 else (3.0, 2.3, 1.6, 1.3, 1.3, 1.3)[y - 8], 0, 13,
           lambda x, y, z: glass_color if y > 7 else mix(body, GLASS_LIGHT, 0.5) if x == 5 and z < 7 else shade(body, 0.9 + y * 0.02))
    s.paint(lambda x, y, z: 2 <= y <= 6, lambda x, y, z, c: label if y in (2, 6) else art(x, y, z))
    s.disc((C, C), 1.6, 13, 14, cap)
    return s


def fruit(name, color, radius, center=None, leaf=True, stem=(106, 76, 44)):
    s = Sculpt(name)
    r = radius if isinstance(radius, tuple) else (radius,) * 3
    center = center or (C, r[1] - 0.5, C)
    s.ball(center, r, color)
    top = round(center[1] + r[1])
    if stem:
        s.box((7, top - 1, 7), (8, top + 1, 8), stem)
    if leaf:
        s.rod((8, top + 1, 8), (12, top + 2, 10), lambda t: 1.3 - abs(t - 0.5), lambda x, y, z: LEAF_LIGHT if z % 2 else LEAF)
    return s


# --- Bebidas ---------------------------------------------------------------------------------------------------------

def mug(name, drink, foam, clay, band):
    s = Sculpt(name)
    s.disc((C, C), lambda y: 3.6 if y == 0 else 4.2, 0, 7, lambda x, y, z: band if y == 5 else shade(clay, 0.94 + y * 0.01))
    s.cut(lambda x, y, z: y == 7 and hypot(x - C, z - C) < 3.3)
    s.paint(lambda x, y, z: y == 6 and hypot(x - C, z - C) < 3.3, lambda x, y, z, c: foam if chance(name, x, z) < 0.25 else drink)
    s.fill(lambda x, y, z: z in (7, 8) and 1 <= x <= 4 and 1 <= y <= 5 and not (x > 1 and 2 <= y <= 4) and hypot(x - C, z - C) > 4.0, clay)
    return s


def tinto():
    return mug("tinto", (62, 34, 22), (112, 70, 44), (238, 234, 224), (196, 50, 44))


def cafe_campesino():
    return mug("cafe_campesino", (86, 50, 30), (150, 102, 66), (74, 112, 148), (232, 232, 226))


def aguapanela_caliente():
    s = mug("aguapanela_caliente", (190, 118, 46), (222, 160, 82), (166, 88, 54), (226, 190, 120))
    return s.disc((9.5, 6), 1.3, 7, 7, CHEESE)


def jugo_lulo():
    return glass("jugo_lulo", (148, 196, 62), (186, 222, 96),
                 lambda s: s.fill(lambda x, y, z: z in (4, 5) and hypot(x - 4, y - 12) < 2.6, lambda x, y, z: (246, 150, 42) if hypot(x - 4, y - 12) > 1.6 else (150, 196, 74)))


def jugo_mango():
    return glass("jugo_mango", (250, 150, 40), (255, 190, 70),
                 lambda s: s.fill(lambda x, y, z: z in (4, 5) and hypot(x - 4, y - 12) < 2.6, lambda x, y, z: (236, 96, 46) if hypot(x - 4, y - 12) > 1.7 else (255, 196, 76)))


def jugo_maracuya():
    s = glass("jugo_maracuya", (246, 176, 40), (255, 206, 84),
              lambda s: s.fill(lambda x, y, z: z in (4, 5) and hypot(x - 4, y - 12) < 2.6, lambda x, y, z: (112, 48, 130) if hypot(x - 4, y - 12) > 1.9 else (250, 200, 70)))
    return s.paint(lambda x, y, z: 2 <= y <= 9 and chance("pepas", x, y, z) < 0.1, (60, 44, 40))


def aguardiente():
    return bottle("aguardiente", (196, 230, 242), (52, 108, 184),
                  lambda x, y, z: (52, 108, 184) if y == 4 and x in (6, 7, 8, 9) else (244, 246, 248), (200, 44, 44), (206, 234, 244))


def chirrinchi():
    return bottle("chirrinchi", (200, 116, 34), (122, 76, 40), lambda x, y, z: (226, 196, 140) if (x + y) % 4 else (186, 140, 88),
                  (136, 92, 54), (150, 82, 30))


# --- Sopas y platos --------------------------------------------------------------------------------------------------

def ajiaco():
    return bowl("ajiaco", (236, 206, 112), [(4.5, 5, 1.6, (246, 196, 60)), (10, 5, 1.7, EGG_WHITE), (6, 10, 1.5, (224, 184, 92)),
                                            (10.5, 10, 1.4, (88, 140, 60)), (7.5, 7.5, 1.1, (104, 158, 70))], 0.12, (74, 120, 52))


def sancocho():
    return bowl("sancocho", (214, 150, 62), [(4.6, 6, 1.9, (246, 200, 76)), (10, 4.8, 1.6, (150, 82, 50)), (10.6, 9.8, 1.7, (240, 226, 178)),
                                             (6, 10.6, 1.4, (222, 110, 44)), (7.6, 7.6, 1.1, (94, 150, 62))], 0.1, (92, 146, 60))


def caldo_costilla():
    s = bowl("caldo_costilla", (206, 164, 92), [(5, 9.6, 1.7, (238, 208, 128)), (10.6, 10, 1.4, (238, 208, 128))], 0.16, (84, 140, 60))
    s.rod((4, 5, 5), (11, 6, 6), 1.2, (134, 70, 44))
    return s.rod((11, 6, 6), (13, 7, 6), 0.9, (244, 236, 216))


def bandeja_paisa():
    s = dish("bandeja_paisa", 8.0, 6.6)
    s.ball((4, 1.5, 5), (2.8, 2.6, 2.4), speckled((250, 248, 240), (222, 218, 204), 0.25))              # arroz
    s.ball((8.6, 1.5, 4.4), (2.3, 1.7, 2.2), speckled((128, 48, 34), (88, 30, 24), 0.35))                 # fríjoles
    s.disc((4.4, 9.4), (2.5, 2.2), 2, 2, EGG_WHITE).disc((4.4, 9.4), 1.1, 3, 3, YOLK)                     # huevo
    s.rod((8, 2, 11), (12, 3, 9), 1.1, lambda x, y, z: (236, 168, 56) if x % 2 else (214, 130, 40))       # tajadas
    s.ball((8.2, 2, 8), (2.0, 1.3, 1.5), speckled((122, 72, 44), (88, 50, 32), 0.4))                      # carne
    s.rod((11, 2, 4), (13, 4, 7), 1.0, lambda x, y, z: (196, 110, 54) if (x + z) % 2 else (236, 186, 122))  # chicharrón
    s.fill(lambda x, y, z: 2 <= y <= 3 and hypot(x - 11.6, z - 7.8) < 1.5, (126, 176, 78))                # aguacate
    return s.put(11, 4, 8, (132, 88, 50)).put(12, 4, 8, (132, 88, 50))


def tamal():
    s = Sculpt("tamal")
    s.box((2, 0, 4), (13, 5, 11), lambda x, y, z: LEAF_LIGHT if (x + z) % 5 == 0 else LEAF if (x // 2 + y) % 3 else LEAF_DARK)
    s.cut(lambda x, y, z: (x in (2, 13) and (y in (0, 5) or z in (4, 11))) or (y == 5 and z in (4, 11)))
    s.paint(lambda x, y, z: x in (7, 8) or z in (7, 8) and y >= 4 or z in (7, 8) and x in (2, 13), (226, 200, 142))
    return s.ball((C, 6, C), (1.9, 1.2, 1.4), (236, 212, 156)).rod((9, 6, 8), (11, 7, 10), 0.8, (226, 200, 142))


# --- Panes y fritos --------------------------------------------------------------------------------------------------

def arepa():
    s = Sculpt("arepa", flat=True)
    s.disc((C, C), lambda y: 6.2 if y in (0, 3) else 6.8, 0, 3, speckled(DOUGH, mix(DOUGH, TOAST, 0.5), 0.2))
    return s.paint(lambda x, y, z: y == 3 and hypot(x - C, z - C) < 5.6 and z % 4 == 1, lambda x, y, z, c: mix(c, BURNT, 0.75))


def arepa_huevo():
    s = Sculpt("arepa_huevo", flat=True)
    s.disc((C, C), lambda y: 6.2 if y in (0, 3) else 6.8, 0, 3, speckled((240, 184, 74), (212, 142, 50), 0.28))
    s.fill(lambda x, y, z: y == 4 and hypot((x - 7) / 3.6, (z - 7.6) / 3.1) < 1, EGG_WHITE)
    return s.ball((7.5, 4.4, 7.5), (1.7, 1.5, 1.7), YOLK)


def patacon():
    s = Sculpt("patacon", flat=True)
    edge = lambda x, z: 6.5 + 0.45 * sin(atan2(z - C, x - C) * 4 + 1)
    s.fill(lambda x, y, z: y <= 1 and hypot(x - C, z - C) < edge(x, z), speckled((240, 196, 84), (206, 146, 50), 0.3))
    s.fill(lambda x, y, z: y == 2 and 3.4 < hypot(x - C, z - C) < edge(x, z), speckled((226, 170, 62), (190, 124, 42), 0.35))
    return s.paint(lambda x, y, z: y == 1 and chance("sal", x, z) < 0.1, (252, 250, 240))


def pandebono():
    s = Sculpt("pandebono", flat=True)
    s.fill(lambda x, y, z: ((hypot(x - C, z - C) - 4.4) / 2.7) ** 2 + ((y - 2.2) / 2.8) ** 2 <= 1,
           rounded(TOAST, mix(TOAST, BURNT, 0.4), (250, 216, 130), 5))
    return s.paint(lambda x, y, z: chance("queso", x, y, z) < 0.12, CHEESE)


def bunuelo():
    s = Sculpt("bunuelo")
    for at in ((4, 3, 5), (11, 3, 5.5), (7.3, 3, 11), (7.5, 8, 7.2)):
        s.ball(at, 3.5, lambda x, y, z, top=at[1]: mix((186, 112, 42), (246, 194, 92), max(0, min(1, (y - top + 3) / 6))))
    return s.paint(lambda x, y, z: chance("costra", x, y, z) < 0.1, (168, 96, 36))


def half_moon(name, extra=None):
    s = Sculpt(name)
    crust = speckled((240, 184, 78), (214, 146, 52), 0.2)
    s.fill(lambda x, y, z: hypot((x - C) / 7.2, y / 7.6) <= 1 and abs(z - C) <= 2.9 * max(0.35, 1 - hypot((x - C) / 7.2, y / 7.6) ** 2), crust)
    s.paint(lambda x, y, z: hypot((x - C) / 7.2, y / 7.6) > 0.86, lambda x, y, z, c: (196, 128, 44) if (x + y) % 2 else (232, 172, 68))
    if extra:
        extra(s)
    return s


def empanada():
    return half_moon("empanada")


def empanada_aji():
    def sauce(s):
        s.paint(lambda x, y, z: z < 7 and y > 2 and abs(x - 9 + (y - 5) * 0.3) < 1.6 + chance("aji", x, y), (214, 48, 36))
        s.paint(lambda x, y, z: z < 7 and y > 2 and chance("cilantro", x, y) < 0.07, (76, 150, 58))
    return half_moon("empanada_aji", sauce)


def queso():
    s = Sculpt("queso")
    s.fill(lambda x, y, z: y <= 6 and 1 <= x <= 14 and abs(z - C) <= (x - 0.5) * 0.45, lambda x, y, z: (226, 206, 150) if y in (0, 6) and chance(x, z) < 0.2 else CHEESE)
    return s.cut(lambda x, y, z: any(hypot(x - a, y - b) < r and (z < C) == near and abs(z - C) > (x - 0.5) * 0.45 - 1.2
                                     for a, b, r, near in ((6, 3, 1.2, True), (11, 4, 1.5, True), (9, 2, 1.1, False), (12, 2, 1.2, False))))


def masa_maiz():
    return Sculpt("masa_maiz").ball((C, 3, C), (6.0, 4.2, 5.4), speckled((246, 226, 162), (228, 200, 126), 0.14))


def chocoramo():
    s = Sculpt("chocoramo")
    s.box((2, 0, 4), (13, 5, 11), speckled((84, 48, 32), (66, 36, 26), 0.25))
    s.cut(lambda x, y, z: x > 9 or x == 9 and (z + y) % 4 == 0)
    return s.paint(lambda x, y, z: x >= 8 and 1 <= y <= 4 and 5 <= z <= 10, speckled((244, 200, 98), (226, 172, 72), 0.3))


def bon_bon_bum():
    s = Sculpt("bon_bon_bum")
    s.rod((C, 0, C), (C, 8, C), 0.8, lambda x, y, z: (246, 246, 242))
    s.ball((C, 11, C), 3.9, lambda x, y, z: (238, 74, 96) if y > 12 else (206, 32, 58))
    s.paint(lambda x, y, z: y == 10, (156, 18, 44))
    return s.paint(lambda x, y, z: x in (5, 6) and y in (12, 13) and z < 7, (255, 206, 214))


# --- Frutas y cosechas -----------------------------------------------------------------------------------------------

def lulo():
    s = fruit("lulo", speckled((246, 146, 38), (224, 116, 28), 0.2), 5.2, leaf=False, stem=None)
    return s.fill(lambda x, y, z: y in (9, 10) and (abs(x - C) < 1 and abs(z - C) < 4 - (y - 9) * 2 or abs(z - C) < 1 and abs(x - C) < 4 - (y - 9) * 2), LEAF)


def mango():
    return fruit("mango", lambda x, y, z: mix((250, 176, 44), (222, 66, 46), max(0, min(1, (x - 5) / 6))), (5.0, 5.8, 4.6))


def mango_biche():
    return fruit("mango_biche", lambda x, y, z: mix((92, 170, 62), (182, 206, 86), max(0, min(1, (x - 7) / 6))), (5.6, 4.6, 4.4))


def maracuya():
    s = Sculpt("maracuya").ball((C, 5, C), 5.6, speckled((116, 48, 138), (92, 34, 112), 0.25))
    s.cut(lambda x, y, z: z < 5 or y > 8 and z < 7)
    s.paint(lambda x, y, z: z == 5 and hypot(x - C, y - 5) < 4.2, lambda x, y, z, c: (240, 232, 214) if hypot(x - C, y - 5) > 3.1
            else (54, 40, 40) if chance("pepa", x, y) < 0.35 else (250, 190, 52))
    return s


def maiz():
    s = Sculpt("maiz")
    s.rod((C, 2, C), (C, 13, C), lambda t: 2.9 - 1.5 * t * t, lambda x, y, z: (252, 214, 84) if (x + y + z) % 2 else (230, 176, 48))
    for dx, dz in ((-1, 0), (1, 0), (0, 1)):
        s.rod((C + dx * 1.5, 0, C + dz * 1.5), (C + dx * 5.4, 9, C + dz * 5.4), lambda t: 2.0 - 1.5 * t, lambda x, y, z: LEAF_LIGHT if y % 3 == 0 else LEAF)
    return s.box((7, 0, 7), (8, 1, 8), LEAF_DARK)


def mazorca_asada():
    s = Sculpt("mazorca_asada")
    s.rod((C, 4, C), (C, 14, C), lambda t: 2.9 - 1.2 * t * t, lambda x, y, z: (96, 56, 30) if chance("quemado", x, y, z) < 0.2 else (246, 198, 72) if (x + y + z) % 2 else (220, 156, 46))
    return s.rod((C, 0, C), (C, 4, C), 0.9, (176, 128, 78))


def platano():
    s = Sculpt("platano")
    points = [(2.5 + i * 1.1, 2 + 5.2 * (i / 9 - 0.45) ** 2 * 4, C) for i in range(10)]
    for i, (a, b) in enumerate(zip(points, points[1:])):
        s.rod(a, b, 2.2 if 0 < i < 8 else 1.5, lambda x, y, z: (170, 196, 66) if z < 7 else (142, 172, 52))
    return s.rod(points[-1], (13.5, 9, C), 0.9, (92, 72, 42)).rod(points[0], (1.5, 7, C), 0.8, (92, 72, 42))


def yuca():
    s = Sculpt("yuca")
    s.rod((2, 3, 5), (13, 4, 10), lambda t: 2.9 - 1.9 * abs(t - 0.35) ** 1.3 * 1.5, speckled((132, 84, 54), (100, 62, 42), 0.35))
    return s.paint(lambda x, y, z: x <= 2, (250, 244, 230)).paint(lambda x, y, z: x % 4 == 0 and x > 2, lambda x, y, z, c: shade(c, 0.8))


def chili_pepper():
    s = Sculpt("chili_pepper")
    points = [(4, 11, C), (5.5, 8.5, C), (7.5, 6, C), (10, 3.5, C), (13, 2, C)]
    for i, (a, b) in enumerate(zip(points, points[1:])):
        s.rod(a, b, 2.3 - i * 0.45, lambda x, y, z: (236, 64, 46) if z < 7 else (196, 30, 32))
    return s.rod((4, 12, C), (3, 15, C), 0.9, LEAF).ball((4.2, 12, C), (1.9, 1.0, 1.9), LEAF)


def coffee_cherry():
    s = Sculpt("coffee_cherry")
    for at in ((4, 3, 6), (11, 3, 7), (7.5, 4, 11)):
        s.ball(at, 2.9, lambda x, y, z, top=at[1]: (232, 66, 60) if y > top else (182, 30, 38))
        s.rod((at[0], at[1] + 3, at[2]), (C, 11, 8), 0.7, (104, 80, 46))
    return s.rod((C, 11, 8), (12, 13, 9), lambda t: 1.7 - abs(t - 0.5) * 1.6, lambda x, y, z: LEAF_LIGHT if x % 2 else LEAF)


def roasted_coffee_beans():
    s = Sculpt("roasted_coffee_beans", flat=True)
    for i, (x, y, z) in enumerate(((4, 1.3, 4), (10.5, 1.3, 4.5), (4.5, 1.3, 10.5), (11, 1.3, 11), (7.5, 3.6, 7.5))):
        s.ball((x, y, z), (3.0, 1.9, 2.3) if i % 2 else (2.3, 1.9, 3.0), (108, 64, 40))
        s.paint(lambda a, b, c, x=x, z=z, y=y, i=i: b >= y + 0.6 and (round(c - z) == 0 if i % 2 else round(a - x) == 0)
                and abs(a - x) < 3 and abs(c - z) < 3, (52, 28, 20))
    return s


# --- Olla de barro ---------------------------------------------------------------------------------------------------

def olla(name, lit):
    s = Sculpt(name, grain=0.1)
    profile = (4.6, 5.5, 6.1, 6.5, 6.5, 6.2, 5.5, 4.7, 5.2)
    s.disc((C, C), lambda y: profile[y], 0, 8, lambda x, y, z: shade(CLAY, 0.8 + y * 0.03))
    s.paint(lambda x, y, z: y == 5, lambda x, y, z, c: (226, 190, 130) if (x + z) % 4 < 2 else CLAY_DARK)
    for x0, x1 in ((0, 2), (13, 15)):  # asas
        s.fill(lambda x, y, z: x0 <= x <= x1 and 4 <= y <= 7 and z in (7, 8) and not (x == (x1 if x0 == 0 else x0) and y in (5, 6)), CLAY_DARK)
    s.disc((C, C), lambda y: (4.9, 3.6, 1.2, 1.7)[y - 9], 9, 12, lambda x, y, z: shade((182, 98, 62), 0.9 + (y - 9) * 0.05))
    if lit:
        s.paint(lambda x, y, z: y <= 1, lambda x, y, z, c: (255, 196, 76) if chance(x, y, z) < 0.3 else (238, 112, 34) if y == 0 or chance(z, x) < 0.5 else (96, 44, 32))
        s.paint(lambda x, y, z: y == 2, lambda x, y, z, c: mix(c, (70, 34, 26), 0.6))
    return s


ALL = (tinto, cafe_campesino, aguapanela_caliente, jugo_lulo, jugo_mango, jugo_maracuya, aguardiente, chirrinchi,
       bandeja_paisa, ajiaco, sancocho, caldo_costilla, tamal, arepa, arepa_huevo, patacon,
       pandebono, bunuelo, empanada, empanada_aji, queso, masa_maiz, chocoramo, bon_bon_bum,
       lulo, mango, mango_biche, maracuya, maiz, mazorca_asada, platano, yuca, chili_pepper, coffee_cherry, roasted_coffee_beans)

if __name__ == "__main__":
    if sys.argv[1:2] == ["--hoja"]:
        preview([make() for make in ALL] + [olla("olla_barro", False), olla("olla_barro_lit", True)], sys.argv[2])
    else:
        for make in ALL:
            if len(sys.argv) == 1 or make.__name__ in sys.argv[1:]:
                print(make.__name__, *make().save())
        for name in ("olla_barro", "olla_barro_lit"):
            if len(sys.argv) == 1 or name in sys.argv[1:]:
                print(name, *olla(name, name.endswith("lit")).save_block("gastronomia:block/olla_barro_side"))
