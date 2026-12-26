from PIL import Image, ImageDraw
import os, math, random

OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "drawable-nodpi")
os.makedirs(OUT, exist_ok=True)

C = {
    'ink':'#14121f','ink2':'#241f38','navy':'#1b1830','purple':'#3b2a5a','purple2':'#5a3f85',
    'gold':'#f0c060','gold2':'#b98a35','red':'#c0392b','red2':'#e74c3c','green':'#3fa66a',
    'green2':'#6fd08c','blue':'#3b6fd4','blue2':'#70a5ff','skin':'#f2c48d','skin2':'#c98f5d',
    'white':'#f4f0e6','gray':'#8a8aa0','gray2':'#55536e','brown':'#5a3b2a','brown2':'#8a5a3a',
    'cyan':'#57d8d0','pink':'#e06a9c','yellow':'#ffe066','orange':'#e88a3a'
}

def new(w, h, bg=None):
    im = Image.new('RGBA', (w, h), bg or (0,0,0,0))
    return im, ImageDraw.Draw(im)

def rect(d, x, y, w, h, col):
    d.rectangle([x, y, x+w-1, y+h-1], fill=col)

def save(im, name, scale=4):
    if scale != 1:
        im = im.resize((im.width*scale, im.height*scale), Image.NEAREST)
    im.save(os.path.join(OUT, name))

def outline(im, col=C['ink']):
    # add 1px outline around opaque pixels
    w, h = im.size
    px = im.load()
    add = []
    for y in range(h):
        for x in range(w):
            if px[x,y][3] == 0:
                for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)):
                    nx, ny = x+dx, y+dy
                    if 0 <= nx < w and 0 <= ny < h and px[nx,ny][3] > 0:
                        add.append((x,y)); break
    for x,y in add:
        px[x,y] = Image.new('RGBA',(1,1),col).getpixel((0,0))
    return im

# ---------- characters (20x28 base) ----------
def character(kind):
    im, d = new(22, 30)
    skin = C['skin']; hair = C['brown2']
    if kind == 'warrior': tunic, trim, pants, boot = C['red'], C['gold'], C['gray2'], C['brown']
    elif kind == 'mage': tunic, trim, pants, boot = C['blue'], C['cyan'], C['purple'], C['ink2']
    elif kind == 'rogue': tunic, trim, pants, boot = C['green'], C['gold'], C['brown'], C['ink2']
    else: tunic, trim, pants, boot = C['white'], C['gold'], C['gray2'], C['brown']
    # legs
    rect(d, 7, 22, 3, 5, pants); rect(d, 12, 22, 3, 5, pants)
    rect(d, 6, 26, 5, 2, boot); rect(d, 11, 26, 5, 2, boot)
    # body
    rect(d, 6, 12, 10, 10, tunic)
    rect(d, 6, 20, 10, 2, trim)
    # arms
    rect(d, 3, 13, 3, 7, tunic); rect(d, 16, 13, 3, 7, tunic)
    rect(d, 3, 19, 3, 2, skin); rect(d, 16, 19, 3, 2, skin)
    # head
    rect(d, 7, 3, 8, 8, skin)
    # eyes
    rect(d, 8, 7, 2, 2, C['ink']); rect(d, 12, 7, 2, 2, C['ink'])
    rect(d, 9, 7, 1, 1, C['white']); rect(d, 13, 7, 1, 1, C['white'])
    # mouth
    rect(d, 10, 10, 2, 1, C['skin2'])
    if kind == 'warrior':
        # helmet
        rect(d, 6, 1, 10, 4, C['gray']); rect(d, 6, 4, 10, 2, C['gray2'])
        rect(d, 10, 5, 2, 3, C['gray'])
        rect(d, 1, 6, 2, 1, C['red2']); rect(d, 19, 6, 2, 1, C['red2'])
        # sword
        rect(d, 19, 0, 2, 14, C['gray']); rect(d, 19, 0, 2, 2, C['white'])
        rect(d, 17, 13, 6, 2, C['gold'])
    elif kind == 'mage':
        # hat
        rect(d, 4, 4, 14, 2, C['purple']); rect(d, 7, 1, 8, 4, C['purple'])
        rect(d, 5, 5, 12, 1, C['gold'])
        rect(d, 9, 0, 2, 2, C['gold'])
        # staff
        rect(d, 19, 4, 2, 22, C['brown2'])
        rect(d, 18, 1, 4, 4, C['cyan'])
        rect(d, 19, 2, 2, 2, C['white'])
        # beard
        rect(d, 8, 10, 6, 3, C['gray'])
    elif kind == 'rogue':
        # hood
        rect(d, 5, 2, 12, 4, C['green'])
        rect(d, 4, 5, 3, 8, C['green']); rect(d, 15, 5, 3, 8, C['green'])
        rect(d, 7, 3, 8, 2, C['green2'])
        # dagger
        rect(d, 19, 12, 2, 7, C['gray']); rect(d, 18, 11, 4, 2, C['gold'])
        # belt
        rect(d, 6, 19, 10, 1, C['brown'])
    else:
        # halo
        rect(d, 8, 0, 6, 1, C['gold']); rect(d, 6, 1, 2, 1, C['gold']); rect(d, 14, 1, 2, 1, C['gold'])
        # hair sides
        rect(d, 6, 4, 2, 4, C['gold']); rect(d, 14, 4, 2, 4, C['gold'])
        # cross
        rect(d, 10, 14, 2, 6, C['gold']); rect(d, 8, 16, 6, 2, C['gold'])
    outline(im)
    return im

# Los sprites de personajes ahora provienen de Charles Gabriel (CC-BY 3.0) y se generan
# con tools/extract_characters.py. No sobrescribir aquí.
# for k in ('warrior','mage','rogue','priest'):
#     save(character(k), f'sprite_{k}.png', 4)

# ---------- scene background 320x180 ----------
def scene():
    im = Image.new('RGBA', (320, 180), C['navy'])
    d = ImageDraw.Draw(im)
    # sky bands
    bands = ['#12101f','#171428','#1d1833','#241d3e','#2b2248']
    for i, col in enumerate(bands):
        d.rectangle([0, i*22, 319, i*22+21], fill=col)
    # stars
    random.seed(7)
    for _ in range(70):
        x, y = random.randint(0,319), random.randint(0,95)
        col = random.choice([C['white'], C['gold'], C['blue2']])
        d.point((x,y), fill=col)
    # moon
    d.ellipse([250,18,282,50], fill=C['white'])
    d.ellipse([240,12,272,44], fill='#1d1833')
    # far mountains
    d.polygon([(0,130),(50,80),(100,125),(150,70),(210,128),(260,88),(320,125),(320,180),(0,180)], fill='#2e2748')
    d.polygon([(0,145),(70,105),(130,140),(190,95),(260,140),(320,110),(320,180),(0,180)], fill='#3b315c')
    # castle silhouette
    d.rectangle([120,100,190,160], fill='#1a1630')
    for tx in (116, 138, 164, 186):
        d.rectangle([tx,80,tx+12,160], fill='#1a1630')
        for mx in range(tx, tx+12, 4):
            d.rectangle([mx,76,mx+2,80], fill='#1a1630')
    d.rectangle([148,112,162,132], fill=C['yellow'])
    d.rectangle([152,116,158,128], fill=C['orange'])
    # lit windows
    for wx,wy in ((125,110),(131,120),(175,108),(180,122),(145,90),(165,92)):
        d.rectangle([wx,wy,wx+2,wy+3], fill=C['yellow'])
    # ground
    d.rectangle([0,150,319,179], fill='#1c3a2e')
    d.rectangle([0,160,319,179], fill='#142b22')
    for _ in range(90):
        x, y = random.randint(0,319), random.randint(151,178)
        d.line((x,y,x,y-2), fill='#2e5a43')
    return im

save(scene(), 'bg_scene.png', 1)

# ---------- icons (16x16) ----------
def icon_heart():
    im,d = new(16,16)
    pat = ["................","...##....##...","..####..####..","..##########..","..##########..","...########...","....######....",".....####.....","......##......"]
    for y,row in enumerate(pat):
        for x,ch in enumerate(row):
            if ch=='#': rect(d,x,y+3,1,1,C['red2'])
    rect(d,6,5,2,2,C['pink'])
    outline(im); return im

def icon_book(col=C['blue'], cover=C['blue2']):
    im,d = new(16,16)
    rect(d,2,3,12,11,col); rect(d,3,4,4,9,C['white']); rect(d,8,4,6,9,cover)
    rect(d,2,3,1,11,C['ink2']); rect(d,4,5,2,1,C['gold']); rect(d,4,7,2,1,C['gold'])
    rect(d,9,5,4,1,C['white']); rect(d,9,7,4,1,C['white'])
    outline(im); return im

def icon_owl():
    im,d = new(16,16)
    rect(d,3,4,10,9,C['brown2']); rect(d,2,6,2,5,C['brown']); rect(d,12,6,2,5,C['brown'])
    rect(d,4,2,3,3,C['brown2']); rect(d,9,2,3,3,C['brown2'])
    rect(d,4,6,3,3,C['white']); rect(d,9,6,3,3,C['white'])
    rect(d,5,7,2,2,C['ink']); rect(d,9,7,2,2,C['ink'])
    rect(d,7,8,2,2,C['orange'])
    rect(d,5,10,6,2,C['white'])
    outline(im); return im

def icon_shield():
    im,d = new(16,16)
    d.polygon([(3,2),(12,2),(12,9),(7,14),(3,9)], fill=C['blue'])
    d.polygon([(4,3),(11,3),(11,9),(7,12),(4,9)], fill=C['blue2'])
    rect(d,7,4,2,6,C['gold']); rect(d,5,6,6,2,C['gold'])
    outline(im); return im

def icon_brush():
    im,d = new(16,16)
    rect(d,9,1,2,8,C['brown2']); rect(d,10,1,1,3,C['gold'])
    rect(d,8,9,4,5,C['purple2']); rect(d,9,10,2,3,C['pink'])
    rect(d,3,11,4,3,C['cyan'])
    outline(im); return im

def icon_compass():
    im,d = new(16,16)
    d.ellipse([2,2,13,13], fill=C['brown2']); d.ellipse([3,3,12,12], fill=C['white'])
    d.polygon([(7,4),(9,7),(11,5),(9,8)], fill=C['red2'])
    d.polygon([(8,11),(6,8),(4,10),(6,7)], fill=C['blue'])
    rect(d,7,7,2,2,C['gold'])
    outline(im); return im

def icon_eye():
    im,d = new(16,16)
    d.ellipse([1,4,14,11], fill=C['white'])
    d.ellipse([5,5,10,11], fill=C['blue'])
    rect(d,7,7,2,2,C['ink']); rect(d,8,7,1,1,C['white'])
    rect(d,2,4,12,1,C['purple2'])
    outline(im); return im

def icon_star():
    im,d = new(16,16)
    d.polygon([(8,1),(10,6),(15,6),(11,9),(12,14),(8,11),(4,14),(5,9),(1,6),(6,6)], fill=C['gold'])
    rect(d,7,5,2,4,C['yellow'])
    outline(im); return im

def icon_scroll():
    im,d = new(16,16)
    rect(d,3,2,10,12,C['white']); rect(d,2,2,2,12,C['gold']); rect(d,12,2,2,12,C['gold'])
    for y in (5,8,11): rect(d,5,y,6,1,C['ink2'])
    outline(im); return im

def icon_sword():
    im,d = new(16,16)
    rect(d,11,1,2,10,C['gray']); rect(d,11,1,2,2,C['white'])
    rect(d,9,10,6,2,C['gold']); rect(d,10,12,2,3,C['brown2'])
    outline(im); return im

def icon_plus_sword():
    im,d = new(16,16)
    rect(d,10,1,2,9,C['gray']); rect(d,10,1,2,2,C['white'])
    rect(d,8,9,6,2,C['gold']); rect(d,9,11,2,3,C['brown2'])
    rect(d,2,4,2,6,C['green2']); rect(d,0,6,6,2,C['green2'])
    outline(im); return im

def icon_home():
    im,d = new(16,16)
    d.polygon([(8,2),(14,8),(2,8)], fill=C['red'])
    rect(d,4,8,8,6,C['brown2']); rect(d,7,10,2,4,C['brown'])
    rect(d,4,8,8,1,C['gold'])
    outline(im); return im

def icon_person():
    im,d = new(16,16)
    d.ellipse([5,2,10,7], fill=C['skin']); rect(d,5,8,6,6,C['blue'])
    rect(d,4,10,1,4,C['blue']); rect(d,11,10,1,4,C['blue'])
    rect(d,6,4,2,2,C['ink']); rect(d,9,4,1,2,C['ink'])
    outline(im); return im

def icon_more():
    im,d = new(16,16)
    for x in (2,7,12): rect(d,x,6,3,3,C['gold'])
    outline(im); return im

def icon_trophy():
    im,d = new(16,16)
    rect(d,4,2,8,5,C['gold']); rect(d,2,3,2,3,C['gold2']); rect(d,12,3,2,3,C['gold2'])
    rect(d,6,7,4,3,C['gold2']); rect(d,4,11,8,2,C['gold']); rect(d,6,13,4,2,C['brown'])
    rect(d,6,3,2,2,C['yellow'])
    outline(im); return im

def icon_gamepad():
    im,d = new(16,16)
    rect(d,2,5,12,5,C['gray2']); rect(d,1,7,14,4,C['gray2'])
    rect(d,4,7,1,3,C['white']); rect(d,3,8,3,1,C['white'])
    rect(d,10,7,2,2,C['red2']); rect(d,12,8,1,1,C['gold'])
    outline(im); return im

def icon_headphones():
    im,d = new(16,16)
    rect(d,3,3,10,2,C['purple2']); rect(d,2,4,2,6,C['purple2']); rect(d,12,4,2,6,C['purple2'])
    rect(d,2,9,3,5,C['blue']); rect(d,11,9,3,5,C['blue'])
    outline(im); return im

def icon_cap():
    im,d = new(16,16)
    d.polygon([(8,3),(2,9),(14,9)], fill=C['ink2']); rect(d,2,9,12,2,C['ink2'])
    rect(d,9,9,2,1,C['gold']); rect(d,9,10,1,3,C['gold'])
    outline(im); return im

def icon_potion():
    im,d = new(16,16)
    rect(d,6,2,4,2,C['gray']); rect(d,5,4,6,2,C['white'])
    d.ellipse([3,6,12,14], fill=C['red2']); d.ellipse([4,8,11,13], fill=C['red'])
    rect(d,5,8,2,2,C['pink'])
    outline(im); return im

def icon_medal():
    im,d = new(16,16)
    rect(d,6,1,4,2,C['blue']); rect(d,5,3,6,2,C['red'])
    d.ellipse([4,5,12,13], fill=C['gold']); d.ellipse([6,7,10,11], fill=C['yellow'])
    rect(d,7,8,2,2,C['white'])
    outline(im); return im

def icon_relic():
    im,d = new(16,16)
    d.polygon([(8,1),(13,8),(8,15),(3,8)], fill=C['cyan'])
    d.polygon([(8,3),(11,8),(8,13),(5,8)], fill=C['blue2'])
    rect(d,7,6,2,4,C['white'])
    outline(im); return im

def icon_title():
    im,d = new(16,16)
    rect(d,2,3,12,10,C['white']); rect(d,2,3,12,2,C['purple'])
    rect(d,4,7,8,1,C['ink2']); rect(d,4,9,5,1,C['ink2'])
    rect(d,2,12,12,1,C['gold'])
    outline(im); return im

def icon_cosmetic():
    im,d = new(16,16)
    d.polygon([(5,2),(11,2),(13,13),(8,11),(3,13)], fill=C['purple2'])
    rect(d,6,3,4,2,C['gold']); rect(d,5,6,6,3,C['purple']); rect(d,4,10,8,1,C['gold'])
    outline(im); return im

def icon_collectible():
    im,d = new(16,16)
    d.ellipse([3,3,13,13], fill=C['green']); d.ellipse([5,5,11,11], fill=C['green2'])
    rect(d,7,6,2,4,C['white']); rect(d,6,7,4,2,C['white'])
    outline(im); return im

def icon_lock():
    im,d = new(16,16)
    rect(d,5,2,6,2,C['gray']); rect(d,4,4,2,4,C['gray']); rect(d,10,4,2,4,C['gray'])
    rect(d,3,7,10,7,C['gold2']); rect(d,7,9,2,3,C['ink'])
    outline(im); return im

def icon_flame():
    im,d = new(16,16)
    d.polygon([(8,1),(11,6),(13,9),(11,13),(5,13),(3,9),(5,7),(6,9),(7,5)], fill=C['orange'])
    d.polygon([(8,6),(10,10),(8,13),(6,10)], fill=C['yellow'])
    outline(im); return im

def icon_backpack():
    im,d = new(16,16)
    rect(d,4,4,8,10,C['brown2']); rect(d,3,6,2,6,C['brown']); rect(d,11,6,2,6,C['brown'])
    rect(d,6,2,4,3,C['brown']); rect(d,5,7,6,3,C['brown']); rect(d,7,8,2,1,C['gold'])
    outline(im); return im

sprite_funcs = {
 'ic_skill_vitalidad': icon_heart,
 'ic_skill_intelecto': icon_book,
 'ic_skill_sabiduria': icon_owl,
 'ic_skill_disciplina': icon_shield,
 'ic_skill_creatividad': icon_brush,
 'ic_skill_exploracion': icon_compass,
 'ic_skill_concentracion': icon_eye,
 'ic_achievement': icon_trophy,
 'ic_quest': icon_scroll,
 'ic_activity': icon_sword,
 'ic_tab_home': icon_home,
 'ic_tab_quests': icon_scroll,
 'ic_tab_activities': icon_plus_sword,
 'ic_tab_character': icon_person,
 'ic_tab_more': icon_more,
 'ic_book': icon_book,
 'ic_game': icon_gamepad,
 'ic_audio': icon_headphones,
 'ic_course': icon_cap,
 'ic_potion': icon_potion,
 'ic_medal': icon_medal,
 'ic_relic': icon_relic,
 'ic_title': icon_title,
 'ic_cosmetic': icon_cosmetic,
 'ic_collectible': icon_collectible,
 'ic_lock': icon_lock,
 'ic_flame': icon_flame,
 'ic_backpack': icon_backpack,
 'ic_star': icon_star,
}
# Los iconos de interfaz (ic_*.png) provienen del RPG Icon Mega-Pack (CC0) y se instalan
# con tools/install_icons.py. No sobrescribir aquí.
# for name, fn in sprite_funcs.items():
#     save(fn(), name + '.png', 4)

# app icon 48x48 base
im, d = new(48, 48, C['ink'])
rect(d, 2, 2, 44, 44, C['purple'])
rect(d, 4, 4, 40, 40, C['navy'])
# gold frame corners
for x,y in ((4,4),(40,4),(4,40),(40,40)):
    rect(d, x, y, 4, 4, C['gold'])
im.paste(character('warrior').resize((28,38), Image.NEAREST), (10, 6), character('warrior').resize((28,38), Image.NEAREST))
save(im, 'ic_launcher.png', 4)

print('generated', len(os.listdir(OUT)), 'assets')
