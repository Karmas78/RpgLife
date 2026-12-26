#!/usr/bin/env python3
"""Extrae los personajes de RPG Life desde las hojas CC-BY de Charles Gabriel
(repack de Jorhlok) y genera PNG listos para Android.

Clases:
  Guerrero -> M Warrior   (índice 2 de la hoja de sprites)
  Mago     -> M Magician  (índice 3)
  Pícaro   -> M Ninja     (índice 5)
  Sacerdote-> M Healer    (índice 4)

Los retratos corresponden a la fila 2 (índice 1) de la hoja de caras, columnas 0..3.
"""
from PIL import Image
import os

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC_CHARS = os.path.join(ROOT, "assets", "CGabrielChars24x24.png")
SRC_FACES = os.path.join(ROOT, "assets", "CGabrielFaces48x48.png")
OUT = os.path.join(ROOT, "..", "app", "src", "main", "res", "drawable-nodpi")

CHARACTERS = {
    "warrior": 2,
    "mage": 3,
    "rogue": 5,
    "priest": 4,
}
PORTRAIT_COLS = {"warrior": 0, "mage": 1, "rogue": 3, "priest": 2}
SCALE_SPRITE = 6
SCALE_PORTRAIT = 4


def extract_sprites():
    sheet = Image.open(SRC_CHARS).convert("RGBA")
    for name, idx in CHARACTERS.items():
        # Cada personaje ocupa 3 filas de 24x24: abajo, derecha(luego izquierda), arriba.
        # Fila 0, columna 1 = fotograma "Stand" mirando al frente.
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
        scaled = canvas.resize((canvas.width * SCALE_SPRITE, canvas.height * SCALE_SPRITE), Image.NEAREST)
        out = os.path.join(OUT, f"sprite_{name}.png")
        scaled.save(out)
        print("sprite", name, canvas.size, "->", scaled.size, out)


def extract_portraits():
    sheet = Image.open(SRC_FACES).convert("RGBA")
    for name, col in PORTRAIT_COLS.items():
        cell = sheet.crop((col * 48, 1 * 48, (col + 1) * 48, 2 * 48))
        scaled = cell.resize((48 * SCALE_PORTRAIT, 48 * SCALE_PORTRAIT), Image.NEAREST)
        out = os.path.join(OUT, f"portrait_{name}.png")
        scaled.save(out)
        print("portrait", name, "->", scaled.size, out)


if __name__ == "__main__":
    extract_sprites()
    extract_portraits()
