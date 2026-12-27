#!/usr/bin/env python3
"""Genera recursos extra de RPG Life: sonidos chiptune, capas de evolución y escenas de aldea."""
import math
import os
import struct
import wave
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(ROOT, "..", "app", "src", "main", "res")
OUT = os.path.join(RES, "drawable-nodpi")
RAW = os.path.join(RES, "raw")
os.makedirs(OUT, exist_ok=True)
os.makedirs(RAW, exist_ok=True)

# ---------------- Sonidos ----------------
SAMPLE_RATE = 22050


def square(notes, path, volume=0.22):
    """notes: list of (freq_hz, duration_s, silence_s) -> square wave WAV."""
    samples = []
    for freq, duration, pause in notes:
        n = int(SAMPLE_RATE * duration)
        for i in range(n):
            phase = (i * freq / SAMPLE_RATE) % 1.0
            value = volume if phase < 0.5 else -volume
            # envelope corto para evitar clics
            env = min(1.0, i / 120.0) * min(1.0, (n - i) / 200.0)
            samples.append(int(value * env * 32767))
        for _ in range(int(SAMPLE_RATE * pause)):
            samples.append(0)
    with wave.open(path, "w") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SAMPLE_RATE)
        w.writeframes(b"".join(struct.pack("<h", s) for s in samples))


def chord_sequence(notes, path):
    square(notes, path)


chord_sequence([(523.25, 0.12, 0.02), (659.25, 0.12, 0.02), (783.99, 0.12, 0.02), (1046.50, 0.28, 0.05)], os.path.join(RAW, "level_up.wav"))
chord_sequence([(659.25, 0.10, 0.02), (880.00, 0.18, 0.05)], os.path.join(RAW, "quest_complete.wav"))
chord_sequence([(783.99, 0.09, 0.01), (1046.50, 0.09, 0.01), (1318.51, 0.22, 0.05)], os.path.join(RAW, "achievement.wav"))

# ---------------- Capas de evolución (108x126) ----------------
W, H = 108, 126


def transparent():
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def rect(d, x, y, w, h, col):
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=col)


GOLD = (240, 192, 96, 255)
GOLD2 = (255, 225, 130, 255)
CYAN = (87, 216, 208, 255)
PURPLE = (139, 95, 214, 255)
WHITE = (244, 240, 230, 255)
INK = (20, 18, 31, 255)
RED = (231, 76, 60, 255)

# Aura: destellos y estrellas alrededor del cuerpo
im, d = transparent()
for x, y, col in [(18, 36, GOLD), (90, 30, CYAN), (14, 78, CYAN), (94, 72, GOLD), (24, 108, GOLD), (84, 110, CYAN), (48, 6, GOLD), (62, 8, CYAN)]:
    rect(d, x, y, 3, 3, col)
for x, y in [(26, 24), (80, 44), (30, 94), (78, 92)]:
    # pequeña estrella de 5 píxeles
    rect(d, x, y, 3, 9, GOLD2)
    rect(d, x - 3, y + 3, 9, 3, GOLD2)
im.save(os.path.join(OUT, "sprite_aura.png"))

# Corona: sobre la cabeza
im, d = transparent()
cx = 54
rect(d, cx - 18, 18, 36, 10, GOLD)
rect(d, cx - 18, 12, 6, 8, GOLD2)
rect(d, cx - 9, 8, 6, 12, GOLD2)
rect(d, cx - 3, 12, 6, 8, GOLD)
rect(d, cx + 3, 8, 6, 12, GOLD2)
rect(d, cx + 12, 12, 6, 8, GOLD2)
rect(d, cx - 18, 24, 36, 3, RED)
rect(d, cx - 4, 15, 4, 4, RED)
rect(d, cx - 16, 16, 2, 2, CYAN)
rect(d, cx + 14, 16, 2, 2, CYAN)
im.save(os.path.join(OUT, "sprite_crown.png"))

# Alas: a los costados, sin tapar el cuerpo
im, d = transparent()
# ala izquierda
for i, (x, y, w, h) in enumerate([(8, 50, 22, 8), (4, 58, 26, 8), (10, 66, 22, 8), (16, 74, 18, 8)]):
    rect(d, x, y, w, h, WHITE)
    rect(d, x, y, w, 2, GOLD2)
    rect(d, x, y + h - 2, w, 2, PURPLE)
# ala derecha
for i, (x, y, w, h) in enumerate([(78, 50, 22, 8), (78, 58, 26, 8), (76, 66, 22, 8), (74, 74, 18, 8)]):
    rect(d, x, y, w, h, WHITE)
    rect(d, x, y, w, 2, GOLD2)
    rect(d, x, y + h - 2, w, 2, PURPLE)
im.save(os.path.join(OUT, "sprite_wings.png"))

# ---------------- Aldea progresiva: 10 escenas 160x90 -> 320x180 ----------------
SW, SH = 160, 90
SKY = [(20, 16, 38), (27, 22, 48), (35, 29, 62), (46, 36, 78)]
GRASS = (28, 58, 46)
GRASS2 = (20, 43, 34)
PATH = (106, 82, 58)
PATH2 = (84, 64, 44)
WOOD = (90, 60, 42)
WOOD2 = (122, 86, 58)
ROOF = (160, 58, 58)
ROOF2 = (196, 86, 66)
STONE = (120, 118, 140)
STONE2 = (158, 156, 178)
WINDOW = (255, 224, 102)
WINDOW2 = (232, 138, 58)
WATER = (70, 165, 255)
TREE = (48, 112, 72)
TREE2 = (31, 78, 51)
TWILIGHT = (16, 14, 28)


def new_scene():
    im = Image.new("RGBA", (SW, SH), SKY[0])
    d = ImageDraw.Draw(im)
    for i, col in enumerate(SKY):
        d.rectangle([0, i * 14, SW, i * 14 + 13], fill=col)
    # estrellas
    for x, y in [(12, 8), (34, 15), (62, 6), (88, 12), (110, 7), (128, 16), (146, 9), (72, 20), (40, 26)]:
        d.point((x, y), fill=WHITE)
    # luna
    d.ellipse([126, 8, 140, 22], fill=WHITE)
    d.ellipse([122, 5, 134, 17], fill=SKY[1])
    # montañas
    d.polygon([(0, 58), (30, 36), (60, 56), (90, 30), (125, 56), (160, 40), (160, 90), (0, 90)], fill=(44, 38, 72))
    d.polygon([(0, 66), (40, 46), (80, 64), (120, 44), (160, 62), (160, 90), (0, 90)], fill=(56, 47, 86))
    # suelo
    d.rectangle([0, 68, SW, SH], fill=GRASS)
    d.rectangle([0, 82, SW, SH], fill=GRASS2)
    # camino central
    d.polygon([(64, 90), (96, 90), (88, 68), (72, 68)], fill=PATH)
    d.polygon([(70, 90), (80, 90), (80, 68), (74, 68)], fill=PATH2)
    # árboles base
    for tx, ty in [(8, 62), (150, 60), (24, 70), (138, 72)]:
        d.rectangle([tx, ty + 6, tx + 4, ty + 16], fill=WOOD)
        d.ellipse([tx - 6, ty - 6, tx + 10, ty + 10], fill=TREE)
        d.ellipse([tx - 2, ty - 10, tx + 6, ty + 2], fill=TREE2)
    return im, d


def campfire(d, x, y):
    d.rectangle([x - 6, y, x + 6, y + 4], fill=WOOD2)
    d.polygon([(x, y - 10), (x - 4, y), (x + 4, y)], fill=(232, 138, 58))
    d.polygon([(x, y - 6), (x - 2, y), (x + 2, y)], fill=WINDOW)


def tent(d, x, y, col=(112, 86, 140)):
    d.polygon([(x, y - 22), (x - 16, y), (x + 16, y)], fill=col)
    d.polygon([(x, y - 22), (x - 4, y), (x + 4, y)], fill=(66, 48, 96))
    d.line([(x - 16, y), (x, y - 22), (x + 16, y)], fill=INK)


def house(d, x, y, w=22, h=16, wall=WOOD, roof=ROOF, lit=True):
    d.rectangle([x, y - h, x + w, y], fill=wall)
    d.polygon([(x - 4, y - h), (x + w // 2, y - h - 12), (x + w + 4, y - h)], fill=roof)
    d.rectangle([x + w // 2 - 3, y - 8, x + w // 2 + 3, y], fill=INK)
    if lit:
        d.rectangle([x + 4, y - h + 4, x + 8, y - h + 8], fill=WINDOW)
        d.rectangle([x + w - 8, y - h + 4, x + w - 4, y - h + 8], fill=WINDOW2)


def tower(d, x, y, w=16, h=42):
    d.rectangle([x, y - h, x + w, y], fill=STONE)
    d.rectangle([x - 2, y - h - 6, x + 2, y - h], fill=STONE)
    d.rectangle([x + w - 2, y - h - 6, x + w + 2, y - h], fill=STONE)
    for i in range(4):
        d.rectangle([x + i * 4, y - h - 4, x + i * 4 + 2, y - h], fill=STONE2)
    d.polygon([(x - 4, y - h - 6), (x + w // 2, y - h - 22), (x + w + 4, y - h - 6)], fill=ROOF)
    d.rectangle([x + w // 2 - 3, y - h + 12, x + w // 2 + 3, y - h + 18], fill=WINDOW)


def well(d, x, y):
    d.rectangle([x - 7, y - 6, x + 7, y], fill=STONE2)
    d.rectangle([x - 5, y - 5, x + 5, y - 2], fill=WATER)
    d.rectangle([x - 6, y - 16, x - 4, y - 4], fill=WOOD)
    d.rectangle([x + 4, y - 16, x + 6, y - 4], fill=WOOD)
    d.polygon([(x - 8, y - 16), (x, y - 24), (x + 8, y - 16)], fill=ROOF2)


def tree(d, x, y, s=1):
    d.rectangle([x, y, x + 4 * s, y + 10 * s], fill=WOOD)
    d.ellipse([x - 6 * s, y - 8 * s, x + 10 * s, y + 6 * s], fill=TREE)
    d.ellipse([x - 2 * s, y - 12 * s, x + 6 * s, y - 2 * s], fill=TREE2)


def market(d, x, y):
    d.rectangle([x, y - 12, x + 20, y], fill=WOOD2)
    # toldo
    for i in range(0, 20, 4):
        col = RED if (i // 4) % 2 == 0 else WHITE
        d.rectangle([x + i, y - 20, x + i + 4, y - 12], fill=col)
    d.rectangle([x + 2, y - 10, x + 6, y - 4], fill=WINDOW)
    d.rectangle([x + 10, y - 10, x + 14, y - 4], fill=WINDOW2)


def garden(d, x, y):
    for i in range(5):
        d.rectangle([x + i * 6, y, x + i * 6 + 3, y + 4], fill=(228, 122, 156) if i % 2 == 0 else GOLD)
        d.rectangle([x + i * 6 + 1, y + 4, x + i * 6 + 2, y + 8], fill=TREE)


def flag(d, x, y, col=RED):
    d.rectangle([x, y - 16, x + 1, y], fill=WOOD)
    d.polygon([(x + 1, y - 16), (x + 10, y - 13), (x + 1, y - 10)], fill=col)


def scene_for(level):
    im, d = new_scene()
    # Progreso por niveles: campamento -> aldea -> fortaleza
    campfire(d, 80, 80)
    if level >= 1:
        tent(d, 58, 80)
    if level >= 2:
        tent(d, 102, 80, col=(72, 104, 150))
        d.rectangle([84, 76, 88, 90], fill=WOOD)
        d.rectangle([80, 74, 92, 78], fill=WOOD2)
    if level >= 3:
        house(d, 30, 78, w=20, h=14)
    if level >= 4:
        house(d, 112, 78, w=22, h=15, wall=(116, 92, 74), roof=(120, 66, 84))
        well(d, 82, 82)
    if level >= 5:
        tower(d, 46, 76, w=14, h=34)
        garden(d, 64, 84)
    if level >= 6:
        house(d, 14, 86, w=18, h=12, lit=True)
        tree(d, 148, 70, 1)
    if level >= 7:
        market(d, 92, 82)
        flag(d, 76, 70)
    if level >= 8:
        tower(d, 132, 80, w=12, h=28)
        flag(d, 130, 48, CYAN)
    if level >= 9:
        garden(d, 26, 86)
        d.rectangle([76, 74, 88, 88], fill=STONE2)
        d.ellipse([74, 70, 90, 80], fill=STONE)
        d.rectangle([80, 76, 84, 84], fill=WATER)
    if level >= 10:
        # castillo central
        d.rectangle([70, 52, 90, 70], fill=STONE)
        d.rectangle([66, 44, 74, 70], fill=STONE2)
        d.rectangle([86, 44, 94, 70], fill=STONE2)
        for tx in (64, 68, 86, 90):
            d.rectangle([tx, 40, tx + 2, 44], fill=STONE)
        d.polygon([(64, 40), (70, 30), (76, 40)], fill=ROOF)
        d.polygon([(84, 40), (90, 30), (96, 40)], fill=ROOF)
        d.rectangle([77, 58, 83, 70], fill=WINDOW)
        flag(d, 70, 30, GOLD)
        flag(d, 90, 30, GOLD)
        # estrellas extra
        for x, y in [(20, 20), (50, 12), (100, 18), (140, 30)]:
            d.point((x, y), fill=GOLD)
    return im


# Las aldeas ahora se generan con tools/generate_village.py (estilo cálido de aldea).
# El código anterior queda como referencia histórica y no se ejecuta.
# for lvl in range(1, 11):
#     scene = scene_for(lvl)
#     scene.resize((SW * 2, SH * 2), Image.NEAREST).save(os.path.join(OUT, f"village_{lvl}.png"))

print("sonidos y capas de evolución generados (las aldeas se generan con generate_village.py)")
