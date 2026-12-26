#!/usr/bin/env python3
"""Genera los sprites de cambio de profesión/renacimiento de RPG Life.

Usa las mismas hojas CC-BY 3.0 de Charles Gabriel (compiladas por Jorhlok) que
tools/extract_characters.py. Los sprites base siguen siendo sprite_warrior.png,
sprite_mage.png, sprite_rogue.png y sprite_priest.png; aquí se crean las etapas
de novato, alto novato y las profesiones avanzadas.
"""
from PIL import Image
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_CHARS = os.path.join(ROOT, "assets", "CGabrielChars24x24.png")
OUT = os.path.join(ROOT, "..", "app", "src", "main", "res", "drawable-nodpi")
SCALE = 6

# Etapas:
#   novice        Aprendiz (nivel 1-9)
#   high_novice   Alto Aprendiz (renacido, nivel 1-9)
#   *_s2          profesión de 2.º escalón (CABALLERO, BRUJO, ASESINO, SUMO SACERDOTE)
#   *_s3          profesión máxima (LORD CABALLERO, ARCHIMAGO, ASESINO CRUZ, ALTO SACERDOTE)
JOB_SPRITES = {
    "novice": 18,           # Young Man A
    "high_novice": 19,      # Young Man B
    "warrior_s2": 17,       # M Soldier
    "warrior_s3": 49,       # Paladin
    "mage_s2": 9,           # F Magician
    "mage_s3": 3,           # M Magician (con corona/aura por nivel)
    "rogue_s2": 11,         # F Ninja
    "rogue_s3": 38,         # M Samurai
    "priest_s2": 32,        # Priest
    "priest_s3": 51,        # M Angel
}


def extract(sheet, idx, out_name):
    row0 = idx * 3
    frame = sheet.crop((24, row0 * 24, 48, row0 * 24 + 24))
    bbox = frame.getbbox()
    sx, sy, ex, ey = bbox
    sx, sy = max(0, sx - 1), max(0, sy - 1)
    ex, ey = min(24, ex + 1), min(24, ey + 1)
    content = frame.crop((sx, sy, ex, ey))
    w, h = content.size
    canvas = Image.new("RGBA", (w + 2, h + 2), (0, 0, 0, 0))
    canvas.paste(content, (1, 1), content)
    scaled = canvas.resize((canvas.width * SCALE, canvas.height * SCALE), Image.NEAREST)
    out = os.path.join(OUT, f"{out_name}.png")
    scaled.save(out)
    print("sprite", out_name, canvas.size, "->", scaled.size)


def main():
    sheet = Image.open(SRC_CHARS).convert("RGBA")
    for name, idx in JOB_SPRITES.items():
        extract(sheet, idx, f"sprite_{name}")


if __name__ == "__main__":
    main()
