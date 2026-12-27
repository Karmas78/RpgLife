#!/usr/bin/env python3
"""Genera las 10 escenas de la aldea de RPG Life en un estilo cálido de pixel art.

Cada nivel añade construcciones y detalles (campamento -> casas -> plaza ->
molino/biblioteca -> torre -> castillo). Se dibuja a 240x135 y se escala 2x
con vecino más cercano para conservar el aspecto pixelado.
"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(ROOT, "..", "app", "src", "main", "res", "drawable-nodpi")
W, H = 240, 135


def c(hex_str):
    hex_str = hex_str.lstrip("#")
    return tuple(int(hex_str[i:i + 2], 16) for i in (0, 2, 4))


# Paleta cálida de atardecer/mañana
SKY_BANDS = ["#4f9ed6", "#67b2dc", "#8bc8e2", "#b8d9e0", "#e7d9ba", "#f6d49a"]
FAR_MOUNTAIN = c("#829fc4")
FAR_MOUNTAIN_2 = c("#6f8eb7")
HILL_FAR = c("#78ad72")
HILL_MID = c("#5b9a5e")
GRASS = c("#4f9250")
GRASS_2 = c("#3f7d45")
GRASS_DARK = c("#316739")
PATH = c("#d7ae72")
PATH_2 = c("#bd8d55")
PATH_EDGE = c("#9a6f3d")
WATER = c("#5bb7d6")
WATER_2 = c("#83d3e8")
WATER_FOAM = c("#d9f6fb")
RIVERBANK = c("#8c7a55")
TRUNK = c("#6b4a2f")
TRUNK_DARK = c("#4d3421")
LEAF = c("#2f7d4f")
LEAF_2 = c("#4b9f5a")
LEAF_3 = c("#7cc76b")
WALL = c("#f0dfbd")
WALL_2 = c("#d8c29a")
TIMBER = c("#7a5237")
ROOF = c("#c8553d")
ROOF_2 = c("#e07a56")
ROOF_DARK = c("#9e3e31")
STONE = c("#b8b2a6")
STONE_2 = c("#8d887e")
STONE_DARK = c("#6d685f")
WOOD = c("#9a6a3f")
WOOD_DARK = c("#6b4528")
WINDOW = c("#ffe38a")
WINDOW_2 = c("#ffc966")
DOOR = c("#6b3f2a")
WHITE = c("#fff7e8")
OUTLINE = c("#2b2233")
FLOWER_1 = c("#f27a9b")
FLOWER_2 = c("#ffd166")
FLOWER_3 = c("#a78bfa")
GOLD = c("#f2c14e")
RED = c("#d94b4b")
BLUE = c("#4b7bd9")


def px(d, x, y, w, h, color):
    if w > 0 and h > 0:
        d.rectangle([x, y, x + w - 1, y + h - 1], fill=color)


def tree(d, x, y, size=1):
    """Árbol frondoso con tronco y copa en 3 tonos."""
    tw = 3 * size
    px(d, x, y, tw, 10 * size, TRUNK)
    px(d, x, y, 1, 10 * size, TRUNK_DARK)
    # copa en bloques
    px(d, x - 8 * size, y - 8 * size, 19 * size, 9 * size, LEAF)
    px(d, x - 10 * size, y - 5 * size, 23 * size, 7 * size, LEAF)
    px(d, x - 6 * size, y - 12 * size, 14 * size, 5 * size, LEAF_2)
    px(d, x - 4 * size, y - 10 * size, 8 * size, 4 * size, LEAF_3)
    px(d, x + 3 * size, y - 4 * size, 6 * size, 4 * size, LEAF_2)
    px(d, x - 8 * size, y - 2 * size, 4 * size, 3 * size, LEAF_2)


def bush(d, x, y, size=1):
    px(d, x, y, 10 * size, 5 * size, LEAF)
    px(d, x + 1 * size, y - 2 * size, 7 * size, 3 * size, LEAF_2)
    px(d, x + 2 * size, y - 2 * size, 3 * size, 1 * size, LEAF_3)


def flower(d, x, y, color=FLOWER_1):
    px(d, x, y + 2, 1, 2, LEAF_2)
    px(d, x - 1, y, 3, 1, color)
    px(d, x, y - 1, 1, 1, FLOWER_2 if color != FLOWER_2 else WHITE)


def grass_tuft(d, x, y):
    px(d, x, y, 1, 3, LEAF)
    px(d, x + 2, y + 1, 1, 2, LEAF_2)
    px(d, x - 2, y + 1, 1, 2, LEAF_2)


def cloud(d, x, y, width=24):
    px(d, x, y, width, 5, WHITE)
    px(d, x + 4, y - 3, width - 10, 4, WHITE)
    px(d, x + 8, y - 5, width - 18, 3, WHITE)
    px(d, x + 2, y + 4, width - 4, 2, c("#e8eef2"))


def chimney_smoke(d, x, y):
    for i, (dx, dy) in enumerate([(0, -4), (2, -9), (-1, -14), (3, -19)]):
        col = c("#f4ead9") if i % 2 == 0 else c("#e3d3bd")
        px(d, x + dx, y + dy, 3, 2, col)
        px(d, x + dx + 2, y + dy + 1, 1, 1, col)


def house(d, x, y, w=38, h=26, roof=ROOF, wall=WALL, door=True, chimney=True, smoke=False, window_count=2):
    """Casa de cuento: base de piedra, pared crema, entramado de madera, techo a dos aguas."""
    base_y = y
    top_y = y - h
    # pared
    px(d, x, top_y, w, h - 4, wall)
    px(d, x, y - 4, w, 4, STONE)
    px(d, x, y - 4, w, 1, STONE_2)
    # entramado de madera
    px(d, x, top_y, 2, h - 4, TIMBER)
    px(d, x + w - 2, top_y, 2, h - 4, TIMBER)
    px(d, x + w // 2 - 1, top_y + 1, 2, h - 5, TIMBER)
    px(d, x + 2, top_y + (h - 4) // 2, w - 4, 1, TIMBER)
    # techo escalonado
    for i in range(11):
        half = 4 + i
        yy = top_y - 11 + i
        px(d, x - half, yy, w + half * 2, 2, roof if i < 8 else ROOF_DARK)
        px(d, x - half + 2, yy, w + half * 2 - 4, 1, ROOF_2 if i % 3 == 0 else roof)
    # cumbrera y chimenea
    px(d, x + w // 2 - 6, top_y - 13, 12, 2, ROOF_DARK)
    if chimney:
        px(d, x + w - 12, top_y - 19, 5, 10, STONE_2)
        px(d, x + w - 13, top_y - 21, 7, 2, STONE_DARK)
        if smoke:
            chimney_smoke(d, x + w - 10, top_y - 22)
    # puerta
    if door:
        dw = 7
        dx = x + w // 2 - dw // 2
        px(d, dx, y - 13, dw, 13, DOOR)
        px(d, dx + dw - 2, y - 7, 1, 2, GOLD)
        px(d, dx - 1, y - 15, dw + 2, 2, TIMBER)
    # ventanas
    for i in range(window_count):
        wx = x + 6 + i * (w - 16) // max(1, window_count)
        if door and abs((wx + 4) - (x + w // 2)) < 8:
            wx += 9
        if wx + 6 > x + w - 3:
            continue
        px(d, wx, y - h + 8, 6, 7, WINDOW)
        px(d, wx, y - h + 8, 6, 1, TIMBER)
        px(d, wx + 2, y - h + 8, 1, 7, TIMBER)
        px(d, wx + 3, y - h + 13, 3, 2, WINDOW_2)


def tent(d, x, y, canvas=WALL, stripe=ROOF, size=1):
    w = 30 * size
    h = 19 * size
    # cuerpo triangular
    for i in range(h):
        half = int((i + 1) / h * (w // 2))
        px(d, x - half, y - h + i, half * 2, 1, canvas if i % 4 != 3 else WALL_2)
    # entrada
    for i in range(12 * size):
        half = int((i + 1) / (12 * size) * (5 * size))
        px(d, x - half, y - 12 * size + i, half * 2, 1, DOOR)
    # mástil y banderín
    px(d, x, y - h - 8, 1, 8, WOOD_DARK)
    px(d, x + 1, y - h - 8, 5, 3, stripe)
    # cuerda
    px(d, x - w // 2, y - 1, 3, 1, WOOD_DARK)
    px(d, x + w // 2 - 2, y - 1, 3, 1, WOOD_DARK)


def campfire(d, x, y):
    px(d, x - 5, y, 10, 2, WOOD_DARK)
    px(d, x - 7, y + 1, 2, 2, STONE_2)
    px(d, x + 5, y + 1, 2, 2, STONE_2)
    px(d, x - 2, y - 5, 4, 6, c("#e8722f"))
    px(d, x - 1, y - 7, 2, 5, c("#ffb347"))
    px(d, x, y - 4, 1, 3, GOLD)
    px(d, x - 1, y - 12, 1, 3, c("#d8cfc4"), 1) if False else None
    # chispas
    px(d, x - 3, y - 9, 1, 1, GOLD)
    px(d, x + 2, y - 11, 1, 1, GOLD)


def well(d, x, y):
    px(d, x - 7, y - 6, 14, 7, STONE)
    px(d, x - 6, y - 5, 12, 4, STONE_2)
    px(d, x - 5, y - 4, 10, 2, WATER)
    px(d, x - 8, y - 7, 16, 2, STONE_DARK)
    px(d, x - 5, y - 17, 2, 11, WOOD)
    px(d, x + 3, y - 17, 2, 11, WOOD)
    for i in range(5):
        px(d, x - 8 + i, y - 20 + i // 2, 16 - i * 2, 2, ROOF if i < 3 else ROOF_DARK)


def lamp(d, x, y):
    px(d, x, y - 12, 1, 12, WOOD_DARK)
    px(d, x - 2, y - 14, 5, 3, c("#3b3442"))
    px(d, x - 1, y - 13, 3, 2, WINDOW)


def fence(d, x, y, length=30):
    for i in range(0, length, 6):
        px(d, x + i, y - 4, 2, 5, WOOD)
        px(d, x + i, y - 4, 2, 1, WALL_2)
    px(d, x, y - 2, length, 1, WOOD)
    px(d, x, y, length, 1, WOOD_DARK)


def stall(d, x, y, awning=RED):
    px(d, x, y - 10, 22, 8, WOOD)
    px(d, x + 1, y - 9, 20, 2, WOOD_DARK)
    for i in range(0, 22, 4):
        px(d, x + i, y - 16, 4, 6, awning if (i // 4) % 2 == 0 else WALL)
    px(d, x, y - 16, 22, 1, WOOD_DARK)
    px(d, x + 3, y - 7, 4, 3, FLOWER_2)
    px(d, x + 10, y - 7, 4, 3, RED)
    px(d, x + 16, y - 7, 3, 3, LEAF_2)


def fountain(d, x, y):
    px(d, x - 12, y - 5, 24, 6, STONE)
    px(d, x - 10, y - 8, 20, 3, STONE_2)
    px(d, x - 8, y - 6, 16, 3, WATER)
    px(d, x - 2, y - 15, 4, 8, STONE_2)
    px(d, x - 5, y - 17, 10, 2, STONE)
    px(d, x - 1, y - 21, 2, 5, WATER_2)
    px(d, x - 6, y - 19, 2, 2, WATER_FOAM)
    px(d, x + 4, y - 19, 2, 2, WATER_FOAM)


def windmill(d, x, y):
    # torre trapezoidal
    px(d, x - 7, y - 32, 14, 32, WALL)
    px(d, x - 7, y - 32, 14, 2, ROOF)
    px(d, x - 5, y - 28, 4, 4, WINDOW)
    px(d, x + 1, y - 22, 4, 4, WINDOW_2)
    px(d, x - 3, y - 12, 6, 12, DOOR)
    px(d, x - 9, y - 35, 18, 3, ROOF_DARK)
    # aspas
    cx, cy = x, y - 34
    for angle in range(0, 360, 45):
        import math
        rad = math.radians(angle)
        for r in range(4, 18, 2):
            px(d, cx + int(math.cos(rad) * r), cy + int(math.sin(rad) * r), 2, 2, WALL_2 if r % 4 == 0 else WOOD)
    px(d, cx - 2, cy - 2, 2, 2, WOOD_DARK) if False else px(d, cx - 1, cy - 1, 3, 3, WOOD_DARK)


def tower(d, x, y, w=22, h=44, roof=ROOF, lib=False):
    px(d, x, y - h, w, h, STONE)
    px(d, x, y - h, w, 2, STONE_2)
    px(d, x + w - 3, y - h, 3, h, STONE_2)
    px(d, x, y - 5, w, 5, STONE_2)
    # almenas
    for i in range(0, w, 6):
        px(d, x + i, y - h - 4, 4, 4, STONE)
    # techo
    px(d, x - 3, y - h - 6, w + 6, 3, roof)
    px(d, x + w // 2 - 4, y - h - 12, 8, 6, roof)
    px(d, x + w // 2 - 2, y - h - 15, 4, 3, ROOF_DARK)
    # ventanas
    px(d, x + w // 2 - 3, y - h + 10, 6, 8, WINDOW)
    px(d, x + w // 2, y - h + 10, 1, 8, TIMBER)
    px(d, x + w // 2 - 2, y - h + 24, 4, 5, WINDOW_2)
    # puerta arqueada
    px(d, x + w // 2 - 5, y - 14, 10, 14, DOOR)
    px(d, x + w // 2 - 3, y - 17, 6, 4, DOOR)
    px(d, x + w // 2 - 1, y - 6, 2, 2, GOLD)
    if lib:
        # libros/estandarte
        px(d, x + 3, y - 22, 6, 8, BLUE)
        px(d, x + 4, y - 21, 4, 1, GOLD)
        px(d, x + 13, y - 22, 6, 8, RED)
        px(d, x + 14, y - 21, 4, 1, GOLD)


def town_hall(d, x, y, w=62, h=40):
    # edificio principal con tejado ancho y torre central
    px(d, x, y - h, w, h - 4, WALL)
    px(d, x, y - 4, w, 4, STONE)
    px(d, x, y - h, 2, h - 4, TIMBER)
    px(d, x + w - 2, y - h, 2, h - 4, TIMBER)
    # techo
    for i in range(12):
        half = 6 + i
        px(d, x - half, y - h - 10 + i, w + half * 2, 2, ROOF if i < 8 else ROOF_DARK)
    px(d, x + w // 2 - 10, y - h - 20, 20, 10, WALL_2)
    for i in range(8):
        px(d, x + w // 2 - 12 + i, y - h - 26 + i, 24 - i * 2, 2, ROOF_DARK if i < 4 else ROOF)
    px(d, x + w // 2 - 3, y - h - 31, 6, 5, GOLD)
    # puertas y ventanas
    px(d, x + w // 2 - 7, y - 16, 14, 16, DOOR)
    px(d, x + w // 2 - 5, y - 18, 10, 3, TIMBER)
    px(d, x + w // 2 - 1, y - 8, 2, 2, GOLD)
    for wx in (x + 8, x + w - 16):
        px(d, wx, y - h + 12, 8, 9, WINDOW)
        px(d, wx + 3, y - h + 12, 1, 9, TIMBER)
        px(d, wx, y - h + 12, 8, 1, TIMBER)
    for wx in (x + 4, x + w - 12):
        px(d, wx, y - 14, 6, 6, WINDOW_2)


def castle(d, x, y):
    # torreón central y torres laterales
    w, h = 56, 42
    px(d, x, y - h, w, h, STONE)
    px(d, x, y - h, w, 3, STONE_2)
    px(d, x + w - 4, y - h, 4, h, STONE_2)
    px(d, x, y - 6, w, 6, STONE_2)
    for i in range(0, w, 7):
        px(d, x + i, y - h - 5, 5, 5, STONE)
    # torres
    for tx in (x - 16, x + w - 6):
        px(d, tx, y - h - 16, 20, h + 16, STONE)
        px(d, tx + 16, y - h - 16, 4, h + 16, STONE_2)
        for i in range(0, 20, 6):
            px(d, tx + i, y - h - 22, 4, 6, STONE)
        for i in range(9):
            px(d, tx - 2 + i, y - h - 32 + i, 24 - i * 2, 2, ROOF if i < 5 else ROOF_DARK)
        px(d, tx + 7, y - h - 4, 6, 8, WINDOW)
        px(d, tx + 4, y - 16, 12, 16, DOOR)
        px(d, tx + 9, y - 8, 2, 3, GOLD)
        # banderín
        px(d, tx + 8, y - h - 46, 1, 12, WOOD_DARK)
        px(d, tx + 9, y - h - 46, 8, 5, RED if tx < x else BLUE)
    # torre central
    px(d, x + w // 2 - 7, y - h - 24, 14, 24, WALL_2)
    for i in range(8):
        px(d, x + w // 2 - 9 + i, y - h - 32 + i, 18 - i * 2, 2, ROOF if i < 5 else ROOF_DARK)
    px(d, x + w // 2 - 2, y - h - 38, 4, 6, GOLD)
    px(d, x + w // 2 - 6, y - h - 12, 12, 12, WINDOW)
    px(d, x + w // 2 - 1, y - h - 12, 2, 12, TIMBER)
    # puerta principal
    px(d, x + w // 2 - 8, y - 20, 16, 20, DOOR)
    px(d, x + w // 2 - 6, y - 22, 12, 3, TIMBER)
    px(d, x + w // 2 - 1, y - 10, 2, 3, GOLD)
    # banderas en muralla
    for bx in (x + 4, x + w - 12):
        px(d, bx, y - h - 8, 1, 10, WOOD_DARK)
        px(d, bx + 1, y - h - 8, 7, 4, GOLD)


def bridge(d, x, y):
    px(d, x, y, 32, 4, WOOD)
    px(d, x, y, 32, 1, WOOD_DARK)
    for i in range(0, 32, 5):
        px(d, x + i, y + 4, 2, 5, WOOD_DARK)
    px(d, x, y - 4, 2, 8, WOOD_DARK)
    px(d, x + 30, y - 4, 2, 8, WOOD_DARK)
    px(d, x, y - 4, 32, 1, WOOD)


def dock(d, x, y):
    px(d, x, y, 20, 3, WOOD)
    for i in range(0, 20, 5):
        px(d, x + i, y + 3, 2, 4, WOOD_DARK)


def flag_banner(d, x, y, color=RED):
    px(d, x, y - 18, 1, 18, WOOD_DARK)
    px(d, x + 1, y - 18, 10, 5, color)
    px(d, x + 1, y - 13, 6, 2, color)
    px(d, x + 2, y - 17, 2, 2, GOLD)


def draw_scene(level):
    im = Image.new("RGB", (W, H), SKY_BANDS[0])
    d = ImageDraw.Draw(im)

    # cielo en bandas (estilo pixel art)
    band_h = 78
    for i, col in enumerate(SKY_BANDS):
        y0 = i * band_h // len(SKY_BANDS)
        y1 = (i + 1) * band_h // len(SKY_BANDS)
        px(d, 0, y0, W, y1 - y0, c(col))

    # sol y nubes
    px(d, 202, 18, 14, 14, c("#ffe9a8"))
    px(d, 204, 16, 10, 18, c("#ffe9a8"))
    px(d, 200, 20, 18, 10, c("#ffe9a8"))
    px(d, 205, 20, 8, 8, c("#fff4cf"))
    cloud(d, 28, 20, 30)
    cloud(d, 92, 12, 24)
    cloud(d, 150, 26, 20)
    # pájaros
    for bx, by in [(70, 34), (78, 31), (175, 22)]:
        px(d, bx, by, 3, 1, OUTLINE)
        px(d, bx + 4, by, 2, 1, OUTLINE)

    # montañas lejanas
    d.polygon([(0, 78), (30, 50), (58, 72), (90, 42), (126, 74), (158, 48), (194, 74), (224, 54), (240, 66), (240, 84), (0, 84)], fill=FAR_MOUNTAIN)
    d.polygon([(0, 82), (46, 60), (86, 78), (122, 56), (166, 80), (204, 62), (240, 78), (240, 88), (0, 88)], fill=FAR_MOUNTAIN_2)
    # nieve en picos
    for mx, my in [(90, 42), (158, 48), (224, 54), (30, 50)]:
        px(d, mx - 3, my + 4, 6, 2, WHITE)
        px(d, mx - 1, my + 2, 2, 2, WHITE)

    # colinas
    d.polygon([(0, 86), (18, 74), (48, 80), (82, 72), (120, 82), (160, 74), (204, 82), (240, 76), (240, 100), (0, 100)], fill=HILL_FAR)
    d.polygon([(0, 90), (36, 80), (76, 88), (112, 80), (150, 90), (190, 82), (240, 90), (240, 108), (0, 108)], fill=HILL_MID)

    # suelo
    px(d, 0, 92, W, H - 92, GRASS)
    px(d, 0, 110, W, H - 110, GRASS_2)
    # manchas de hierba
    for gx, gy in [(10, 104), (46, 122), (80, 118), (132, 130), (168, 126), (200, 102), (226, 120), (58, 96), (146, 98)]:
        px(d, gx, gy, 12, 2, GRASS_DARK)
        px(d, gx + 13, gy, 6, 2, GRASS_DARK)

    # río a la derecha
    for i in range(44):
        yy = 86 + i
        left = 214 + (i * 14) // 44 + ((i // 8) % 2) * 2
        px(d, left, yy, W - left, 1, RIVERBANK)
        px(d, left + 3, yy, W - left - 3, 1, WATER)
    for i in range(3):
        px(d, 222 + i * 5, 100 + i * 7, 6, 1, WATER_2)
        px(d, 218 + i * 6, 112 + i * 5, 5, 1, WATER_2)
        px(d, 225 + i * 4, 121 + i * 3, 4, 1, WATER_FOAM)

    # camino principal y plaza
    d.polygon([(104, 135), (138, 135), (150, 108), (118, 104), (96, 108)], fill=PATH)
    d.polygon([(108, 135), (130, 135), (140, 108), (124, 106), (106, 108)], fill=PATH_2)
    px(d, 96, 104, 58, 8, PATH)
    px(d, 96, 104, 58, 1, PATH_EDGE)
    px(d, 96, 111, 58, 1, PATH_EDGE)
    # piedras del camino
    for i in range(6):
        px(d, 112 + i * 4, 114 + (i % 2) * 3, 3, 2, PATH_EDGE)
        px(d, 116 + i * 3, 126 + (i % 2) * 2, 2, 2, PATH_EDGE)

    # árboles de fondo
    tree(d, 10, 100, 1)
    tree(d, 232, 96, 1)
    tree(d, 190, 104, 1)
    if level >= 2:
        tree(d, 22, 112, 1)
        bush(d, 48, 104, 1)
    if level >= 4:
        tree(d, 214, 86, 1)
        bush(d, 30, 124, 1)
    if level >= 6:
        tree(d, 4, 120, 1)
        bush(d, 72, 102, 1)
        bush(d, 184, 128, 1)
    if level >= 8:
        tree(d, 228, 118, 1)
        bush(d, 58, 132, 1)

    # flores y hierba
    flower_positions = [(52, 122, FLOWER_1), (64, 126, FLOWER_2), (44, 130, FLOWER_3), (150, 128, FLOWER_1), (166, 132, FLOWER_2), (188, 120, FLOWER_3), (206, 130, FLOWER_1)]
    if level >= 3:
        flower_positions += [(34, 118, FLOWER_2)]
    if level >= 5:
        flower_positions += [(82, 128, FLOWER_3), (140, 122, FLOWER_2), (198, 112, FLOWER_1)]
    if level >= 8:
        flower_positions += [(16, 128, FLOWER_1), (174, 118, FLOWER_3), (224, 106, FLOWER_2)]
    for fx, fy, col in flower_positions:
        flower(d, fx, fy, col)
    for gx in range(10, W, 24):
        grass_tuft(d, gx + (level % 3) * 2, 128 + (gx % 4))

    # --- Construcciones por nivel ---
    if level <= 2:
        tent(d, 92, 108, size=1)
        campfire(d, 126, 115)
        px(d, 144, 100, 2, 12, WOOD_DARK)
        px(d, 140, 98, 10, 4, WOOD)
        px(d, 142, 102, 6, 1, PATH_EDGE)
        px(d, 100, 116, 8, 5, WOOD_DARK)
        px(d, 101, 115, 6, 1, WOOD)
        if level >= 2:
            tent(d, 154, 108, canvas=c("#dbe7c8"), stripe=BLUE, size=1)
            px(d, 168, 118, 12, 3, WOOD)
            px(d, 169, 121, 3, 2, WOOD_DARK)
            dock(d, 218, 108)

    if level >= 3:
        house(d, 30, 108, w=42, h=28, roof=ROOF, smoke=(level >= 5))
        fence(d, 46, 118, 28)
        flower(d, 44, 114, FLOWER_1)

    if level >= 4:
        house(d, 146, 108, w=40, h=30, roof=c("#8a5a3a"), wall=c("#e9d3ad"))
        well(d, 96, 114)
        lamp(d, 118, 112)
        # jardín delantero
        for i in range(3):
            px(d, 72 + i * 9, 122, 6, 3, c("#6b4a2f"))
            px(d, 73 + i * 9, 120, 4, 2, LEAF_2)
            px(d, 74 + i * 9, 119, 1, 1, FLOWER_2)

    if level >= 5:
        # posada/panadería central
        house(d, 88, 104, w=52, h=36, roof=ROOF, wall=WALL, smoke=True, window_count=3)
        # letrero y barril
        px(d, 82, 96, 8, 4, WOOD)
        px(d, 84, 97, 4, 2, GOLD)
        px(d, 148, 118, 7, 9, WOOD)
        px(d, 148, 120, 7, 1, WOOD_DARK)
        px(d, 148, 124, 7, 1, WOOD_DARK)
        stall(d, 164, 118, RED)

    if level >= 6:
        windmill(d, 24, 98)
        bridge(d, 208, 108)
        lamp(d, 136, 116)

    if level >= 7:
        tower(d, 190, 108, w=22, h=44, roof=c("#5b6db3"), lib=True)
        # escalera/puerta de la biblioteca
        px(d, 184, 109, 5, 2, STONE_2)
        stall(d, 160, 122, BLUE)

    if level >= 8:
        # ayuntamiento sustituye la posada central
        town_hall(d, 84, 104, w=64, h=42)
        fountain(d, 120, 122)
        flag_banner(d, 96, 102, RED)
        flag_banner(d, 148, 102, BLUE)

    if level >= 9:
        # torre vigía y muralla izquierda
        tower(d, 4, 102, w=20, h=40, roof=ROOF)
        px(d, 24, 96, 28, 6, STONE)
        for i in range(0, 28, 6):
            px(d, 24 + i, 92, 4, 4, STONE)
        flag_banner(d, 50, 96, GOLD)
        # casa extra
        house(d, 148, 108, w=32, h=24, roof=c("#7d5ba6"), wall=c("#efdcc2"), smoke=False, window_count=1)

    if level >= 10:
        # castillo en el centro (sustituye al ayuntamiento)
        px(d, 84, 104, 72, 34, HILL_MID)
        castle(d, 92, 104)
        # estandartes y confeti
        for i in range(6):
            px(d, 78 + i * 16, 60 + (i % 2) * 4, 3, 3, GOLD if i % 2 == 0 else RED)
        flag_banner(d, 70, 108, BLUE)
        flag_banner(d, 168, 108, RED)
        fountain(d, 204, 124)
        # más flores y farolillos
        lamp(d, 174, 120)
        lamp(d, 70, 122)

    return im


def main():
    os.makedirs(OUT, exist_ok=True)
    for level in range(1, 11):
        scene = draw_scene(level)
        big = scene.resize((W * 2, H * 2), Image.NEAREST)
        path = os.path.join(OUT, f"village_{level}.png")
        big.save(path)
    print("10 aldeas de estilo cálido generadas")


if __name__ == "__main__":
    main()
