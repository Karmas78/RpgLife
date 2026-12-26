#!/usr/bin/env python3
"""Instala los iconos de RPG Life desde el RPG Icon Mega-Pack (CC0, DesignClarity).

Los PNG de origen están en tools/assets/icons-megapack/png32/ (32x32, pixel art sobre
cuadrícula 16x16). Se escalan 4x con vecino más cercano a 128x128 y se guardan con los
nombres de recursos que usa la app en app/src/main/res/drawable-nodpi/.
"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "assets", "icons-megapack", "png32")
OUT = os.path.join(ROOT, "..", "app", "src", "main", "res", "drawable-nodpi")
SCALE = 4

MAPPING = {
    "ic_tab_home": "items/tent_night.png",
    "ic_tab_quests": "items/scroll_map_marked.png",
    "ic_tab_activities": "weapons/iron_curved_straight_round_sword.png",
    "ic_tab_character": "armor/steel_knight_helmet.png",
    "ic_tab_more": "treasure/wooden_chest_closed.png",
    "ic_skill_vitalidad": "ui/red_heart_full.png",
    "ic_skill_intelecto": "magic/azure_spellbook_star.png",
    "ic_skill_sabiduria": "magic/violet_spellbook_moon.png",
    "ic_skill_disciplina": "armor/steel_heater_shield.png",
    "ic_skill_creatividad": "magic/arcane_orb_swirl.png",
    "ic_skill_exploracion": "items/compass_0.png",
    "ic_skill_concentracion": "monsters/floating_eye_blue_slit.png",
    "ic_achievement": "treasure/gold_royal_crown.png",
    "ic_quest": "magic/open_scroll_gold.png",
    "ic_activity": "weapons/bronze_straight_round_square_sword.png",
    "ic_backpack": "treasure/golden_chest_closed.png",
    "ic_book": "items/red_tome_open.png",
    "ic_game": "monsters/green_slime_happy.png",
    "ic_audio": "items/horn_notes.png",
    "ic_course": "items/blue_tome_closed.png",
    "ic_relic": "magic/ruby_crystal_prism.png",
    "ic_medal": "ui/gold_star_sparkle.png",
    "ic_title": "magic/rolled_scroll_gold.png",
    "ic_cosmetic": "armor/blue_royal_cloak.png",
    "ic_collectible": "treasure/emerald_diamond_gem.png",
    "ic_lock": "treasure/ironbound_chest_locked.png",
    "ic_star": "ui/gold_star_plain.png",
    "ic_flame": "items/torch_lit.png",
    "ic_potion": "potions/healing_potion_flask_cork.png",
    "ic_category_rest": "items/tent_day.png",
}


def main():
    for resource, rel in MAPPING.items():
        path = os.path.join(SRC, rel)
        if not os.path.isfile(path):
            raise SystemExit(f"Falta el icono fuente: {path}")
        src = Image.open(path).convert("RGBA")
        target = src.resize((src.width * SCALE, src.height * SCALE), Image.NEAREST)
        out = os.path.join(OUT, f"{resource}.png")
        target.save(out)
        print(f"{resource}.png <- {rel} ({target.size[0]}x{target.size[1]})")


if __name__ == "__main__":
    main()
