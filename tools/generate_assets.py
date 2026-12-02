#!/usr/bin/env python3
"""Génère les ressources de démonstration (textures, modèles 3D .obj, sprites, carte).
Usage : python3 tools/generate_assets.py     (nécessite Pillow)
Vous pouvez ensuite remplacer/ajouter vos propres fichiers dans src/main/resources."""
import math, random, os
from PIL import Image, ImageDraw

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
random.seed(7)

def P(*p): return os.path.join(RES, *p)
def mk(path):
    os.makedirs(os.path.dirname(path), exist_ok=True)

# ------------------------------------------------------------------ TEXTURES DE TUILES
def clamp(c): return tuple(max(0, min(255, int(v))) for v in c)
def shade(c, d): return clamp((c[0]+d, c[1]+d, c[2]+d))

def tex_grass(n=64):
    im = Image.new("RGB", (n, n), (96, 168, 60)); d = ImageDraw.Draw(im)
    for _ in range(260):
        x, y = random.randrange(n), random.randrange(n)
        d.point((x, y), fill=random.choice([(74, 140, 48), (120, 190, 74), (86, 156, 54)]))
    for _ in range(26):
        x, y = random.randrange(n), random.randrange(n)
        d.line((x, y, x, y-3), fill=(140, 205, 90)); d.line((x+1, y, x+2, y-2), fill=(70, 130, 45))
    return im

def tex_stone(n=64):
    im = Image.new("RGB", (n, n), (84, 88, 96)); d = ImageDraw.Draw(im)
    cell = 8
    for cy in range(n//cell):
        for cx in range(n//cell):
            ox = cx*cell + (cell//2 if cy % 2 else 0)
            g = random.randint(150, 205)
            r = random.randint(3, 4)
            x, y = ox + cell//2 + random.randint(-1, 1), cy*cell + cell//2 + random.randint(-1, 1)
            for wrap in (-n, 0, n):
                d.ellipse((x-r-1+wrap, y-r, x+r+1+wrap, y+r), fill=(g, g, min(255, g+8)), outline=(110, 112, 120))
                d.ellipse((x-r+1+wrap, y-r+1, x+wrap, y-1), fill=(min(255, g+30),)*3)
    return im

def tex_cobble(n=64):
    im = Image.new("RGB", (n, n), (170, 130, 70)); d = ImageDraw.Draw(im)
    r = 8
    for row in range(-1, n//r*2+2):
        for col in range(-1, n//(2*r)+2):
            x = col*2*r + (r if row % 2 else 0); y = row*r//1
            base = (222+random.randint(-10, 10), 190+random.randint(-10, 10), 112+random.randint(-10, 10))
            d.pieslice((x-r, y-r, x+r, y+r), 180, 360, fill=clamp(base), outline=(168, 128, 70))
            d.pieslice((x-r+3, y-r+3, x+r-3, y+r-3), 200, 340, fill=clamp(shade(base, 18)))
    return im

def tex_water(n=64):
    im = Image.new("RGB", (n, n), (46, 138, 212)); d = ImageDraw.Draw(im)
    for _ in range(26):
        x, y = random.randrange(n), random.randrange(n); l = random.randint(4, 10)
        d.line((x, y, x+l, y), fill=(130, 205, 245)); d.line((x+2, y+1, x+l-2, y+1), fill=(90, 175, 235))
    for _ in range(14):
        x, y = random.randrange(n), random.randrange(n); d.point((x, y), fill=(30, 105, 180))
    return im

def tex_wall(n=64):
    im = Image.new("RGB", (n, n), (150, 150, 158)); d = ImageDraw.Draw(im)
    bh, bw = 8, 16
    for row in range(n//bh):
        off = bw//2 if row % 2 else 0
        for col in range(-1, n//bw+1):
            x, y = col*bw + off, row*bh
            g = random.randint(190, 222)
            d.rectangle((x+1, y+1, x+bw-1, y+bh-1), fill=(g, g, g+4))
            d.line((x+1, y+1, x+bw-1, y+1), fill=(240, 240, 244))
    return im

def tex_wood(n=64):
    im = Image.new("RGB", (n, n), (176, 124, 62)); d = ImageDraw.Draw(im)
    for i in range(0, n, 16):
        base = (190+random.randint(-14, 14), 138+random.randint(-10, 10), 70)
        d.rectangle((i, 0, i+15, n), fill=clamp(base), outline=(110, 70, 30))
        for _ in range(5):
            y = random.randrange(n); d.line((i+3, y, i+12, y), fill=clamp(shade(base, -22)))
    return im

def tex_crate(n=64):
    im = tex_wood(n); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, n-1, n-1), outline=(96, 60, 24), width=5)
    d.line((5, 5, n-6, n-6), fill=(96, 60, 24), width=5); d.line((n-6, 5, 5, n-6), fill=(110, 72, 30), width=3)
    return im

def tex_shingle(n=64):
    im = Image.new("RGB", (n, n), (40, 90, 150)); d = ImageDraw.Draw(im)
    r = 8
    for row in range(-1, n//(r//2)+2):
        for col in range(-1, n//(2*r)+2):
            x = col*2*r + (r if row % 2 else 0); y = row*r//2 + r
            c = (46+random.randint(-8, 8), 104+random.randint(-10, 10), 170+random.randint(-10, 10))
            d.pieslice((x-r, y-r, x+r, y+r), 0, 180, fill=clamp(c), outline=(24, 60, 110))
    return im

def save(im, *p):
    mk(P(*p)); im.save(P(*p))

for name, fn in [("grass", tex_grass), ("stone", tex_stone), ("cobble", tex_cobble), ("water", tex_water), ("mur", tex_wall)]:
    save(fn(), "textures", "tiles", name + ".png")

# ------------------------------------------------------------------ MODÈLES OBJ
class Obj:
    def __init__(self, name):
        self.name = name; self.v = []; self.vt = [(0, 0), (1, 0), (1, 1), (0, 1)]; self.f = {}; self.mats = {}
    def mat(self, name, kd=None, tex=None):
        self.mats[name] = (kd, tex); self.f.setdefault(name, [])
    def _vi(self, p):
        self.v.append(p); return len(self.v)
    def face(self, mat, pts, out=None, uvs=(1, 2, 3, 4)):
        if out is not None:
            a, b, c = pts[0], pts[1], pts[2]
            u = (b[0]-a[0], b[1]-a[1], b[2]-a[2]); w = (c[0]-a[0], c[1]-a[1], c[2]-a[2])
            n = (u[1]*w[2]-u[2]*w[1], u[2]*w[0]-u[0]*w[2], u[0]*w[1]-u[1]*w[0])
            if n[0]*out[0]+n[1]*out[1]+n[2]*out[2] < 0:
                pts = pts[::-1]; uvs = uvs[::-1]
        idx = [self._vi(p) for p in pts]
        self.f[mat].append([(i, t) for i, t in zip(idx, uvs)])
    def box(self, x0, y0, z0, x1, y1, z1, mat):
        self.face(mat, [(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)])
        self.face(mat, [(x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)])
        self.face(mat, [(x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)])
        self.face(mat, [(x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)])
        self.face(mat, [(x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)])
    def frustum(self, cx, cz, y0, y1, r0, r1, n, mat, cap=True):
        for i in range(n):
            a0, a1 = 2*math.pi*i/n, 2*math.pi*(i+1)/n
            am = (a0+a1)/2; out = (math.cos(am), 0.3, math.sin(am))
            p = lambda a, r, y: (cx+r*math.cos(a), y, cz+r*math.sin(a))
            if r1 > 0.0001:
                self.face(mat, [p(a0, r0, y0), p(a1, r0, y0), p(a1, r1, y1), p(a0, r1, y1)], out)
            else:
                self.face(mat, [p(a0, r0, y0), p(a1, r0, y0), (cx, y1, cz)], out, (1, 2, 3))
            if cap and r1 > 0.0001:
                self.face(mat, [p(a0, r1, y1), p(a1, r1, y1), (cx, y1, cz)], (0, 1, 0), (1, 2, 3))
    def save(self, folder):
        d = P("props", folder); os.makedirs(d, exist_ok=True)
        with open(os.path.join(d, self.name + ".mtl"), "w") as m:
            for k, (kd, tex) in self.mats.items():
                m.write("newmtl %s\n" % k)
                m.write("Kd %.3f %.3f %.3f\n" % (kd if kd else (1, 1, 1)))
                if tex: m.write("map_Kd %s\n" % tex)
        with open(os.path.join(d, self.name + ".obj"), "w") as o:
            o.write("mtllib %s.mtl\n" % self.name)
            for p in self.v: o.write("v %.4f %.4f %.4f\n" % p)
            for t in self.vt: o.write("vt %.3f %.3f\n" % t)
            for k, faces in self.f.items():
                if not faces: continue
                o.write("usemtl %s\n" % k)
                for f in faces: o.write("f " + " ".join("%d/%d" % x for x in f) + "\n")

def rgb(r, g, b): return (r/255, g/255, b/255)
def props_file(folder, **kw):
    with open(P("props", folder, "prop.properties"), "w", encoding="utf-8") as f:
        for k, v in kw.items(): f.write("%s=%s\n" % (k, v))

# --- Maison (toit bleu, murs en briques)
o = Obj("house"); o.mat("wall", tex="wall.png"); o.mat("roof", tex="roof.png")
o.mat("door", rgb(150, 85, 40)); o.mat("gold", rgb(214, 160, 50)); o.mat("glass", rgb(60, 40, 30)); o.mat("trim", rgb(200, 200, 205))
W, D, H, RH = 1.5, 1.0, 1.6, 0.95
o.box(-W, 0, -D, W, H, D, "wall")
o.box(-W-0.05, 0, -D-0.05, -W+0.0, 0.12, D+0.05, "trim"); o.box(W, 0, -D-0.05, W+0.05, 0.12, D+0.05, "trim")
ex, ez = W+0.2, D+0.3
o.face("roof", [(-ex, H, ez), (ex, H, ez), (ex, H+RH, 0), (-ex, H+RH, 0)], (0, 0.6, 1))
o.face("roof", [(ex, H, -ez), (-ex, H, -ez), (-ex, H+RH, 0), (ex, H+RH, 0)], (0, 0.6, -1))
gy = H + RH*D/ez
for sx in (-1, 1):
    o.face("wall", [(sx*W, H, -D), (sx*W, H, D), (sx*W, gy, 0)], (sx, 0, 0), (1, 2, 3))
o.box(-0.32, 0, D, 0.32, 1.05, D+0.07, "door"); o.box(-0.4, 1.05, D, 0.4, 1.12, D+0.09, "trim")
o.box(0.07, 0.45, D+0.07, 0.12, 0.55, D+0.09, "gold")
for wx in (-1.0, 0.85):
    o.box(wx-0.22, 0.65, D, wx+0.22, 1.2, D+0.05, "gold"); o.box(wx-0.16, 0.71, D+0.05, wx+0.16, 1.14, D+0.07, "glass")
o.save("house"); save(tex_wall(), "props", "house", "wall.png"); save(tex_shingle(), "props", "house", "roof.png")
props_file("house", name="Maison", model="house.obj", hitboxWidth=2.9, hitboxDepth=1.9, solid="true", icon="roof.png",
           interact="La porte est verrouillée.|Quelqu'un a laissé un mot : « De retour bientôt ! »")

# --- Caisse
o = Obj("crate"); o.mat("wood", tex="crate.png"); o.box(-0.42, 0, -0.42, 0.42, 0.84, 0.42, "wood"); o.save("crate")
save(tex_crate(), "props", "crate", "crate.png")
props_file("crate", name="Caisse", model="crate.obj", hitboxWidth=0.84, hitboxDepth=0.84, solid="true", icon="crate.png",
           interact="Une caisse en bois solide.|Elle est remplie de pommes de terre.")

# --- Tonneau
o = Obj("barrel"); o.mat("wood", rgb(160, 105, 52)); o.mat("band", rgb(70, 50, 35)); o.mat("top", rgb(200, 150, 85))
o.frustum(0, 0, 0, 0.32, 0.27, 0.34, 10, "wood", False); o.frustum(0, 0, 0.32, 0.64, 0.34, 0.27, 10, "wood", False)
o.frustum(0, 0, 0.07, 0.12, 0.28, 0.285, 10, "band", False); o.frustum(0, 0, 0.52, 0.57, 0.29, 0.285, 10, "band", False)
for i in range(10):
    a0, a1 = 2*math.pi*i/10, 2*math.pi*(i+1)/10
    o.face("top", [(0.27*math.cos(a0), 0.64, 0.27*math.sin(a0)), (0.27*math.cos(a1), 0.64, 0.27*math.sin(a1)), (0, 0.64, 0)], (0, 1, 0), (1, 2, 3))
o.save("barrel")
props_file("barrel", name="Tonneau", model="barrel.obj", hitboxWidth=0.6, hitboxDepth=0.6, solid="true", color="#a06934",
           interact="Un tonneau. Il sent le cidre.")

# --- Sapin
o = Obj("tree"); o.mat("bark", rgb(110, 70, 38)); o.mat("l1", rgb(36, 124, 52)); o.mat("l2", rgb(46, 146, 62)); o.mat("l3", rgb(60, 168, 74))
o.frustum(0, 0, 0, 0.5, 0.09, 0.07, 6, "bark", False)
o.frustum(0, 0, 0.3, 0.95, 0.62, 0.0, 9, "l1"); o.frustum(0, 0, 0.75, 1.4, 0.5, 0.0, 9, "l2"); o.frustum(0, 0, 1.15, 1.85, 0.36, 0.0, 9, "l3")
o.save("tree")
props_file("tree", name="Sapin", model="tree.obj", hitboxWidth=0.35, hitboxDepth=0.35, solid="true", color="#2e8b3a")

# --- Lampadaire
o = Obj("lamp"); o.mat("iron", rgb(48, 72, 84)); o.mat("glass", rgb(250, 240, 190))
o.frustum(0, 0, 0, 0.18, 0.13, 0.08, 8, "iron"); o.frustum(0, 0, 0.18, 1.7, 0.045, 0.04, 8, "iron", False)
o.box(-0.32, 1.55, -0.02, 0.32, 1.6, 0.02, "iron")
for sx in (-0.3, 0, 0.3):
    y = 1.65 if sx == 0 else 1.62
    if sx == 0: o.frustum(0, 0, 1.7, 1.78, 0.04, 0.04, 6, "iron", False)
    o.frustum(sx, 0, y, y+0.2, 0.07, 0.1, 6, "glass"); o.frustum(sx, 0, y+0.2, y+0.26, 0.11, 0.0, 6, "iron")
o.save("lamp")
props_file("lamp", name="Lampadaire", model="lamp.obj", hitboxWidth=0.25, hitboxDepth=0.25, solid="true", color="#304854",
           interact="Un lampadaire en fer forgé.")

# --- Barrière
o = Obj("fence"); o.mat("post", rgb(214, 160, 50)); o.mat("rail", rgb(176, 124, 40)); o.mat("cap", rgb(240, 200, 100))
for i in range(6):
    x = -0.5 + 0.1 + i*0.16
    o.box(x-0.045, 0, -0.045, x+0.045, 0.55, 0.045, "post"); o.box(x-0.05, 0.55, -0.05, x+0.05, 0.6, 0.05, "cap")
o.box(-0.5, 0.12, -0.02, 0.5, 0.2, 0.02, "rail"); o.box(-0.5, 0.36, -0.02, 0.5, 0.44, 0.02, "rail")
o.save("fence")
props_file("fence", name="Barrière", model="fence.obj", hitboxWidth=1.0, hitboxDepth=0.2, solid="true", color="#d6a032")

# --- Parterre de fleurs
o = Obj("flowerbed"); o.mat("wood", rgb(190, 110, 50)); o.mat("soil", rgb(100, 64, 38))
o.mat("f1", rgb(220, 50, 60)); o.mat("f2", rgb(250, 190, 60)); o.mat("f3", rgb(240, 120, 170)); o.mat("leaf", rgb(60, 150, 60))
o.box(-1.0, 0, -0.35, 1.0, 0.3, 0.35, "wood"); o.box(-0.92, 0.3, -0.27, 0.92, 0.33, 0.27, "soil")
for i in range(18):
    fx, fz = -0.85 + (i % 9)*0.21, -0.18 + (i//9)*0.36 + random.uniform(-0.04, 0.04)
    o.box(fx-0.03, 0.33, fz-0.03, fx+0.03, 0.4, fz+0.03, "leaf"); o.box(fx-0.06, 0.4, fz-0.06, fx+0.06, 0.47, fz+0.06, "f%d" % random.randint(1, 3))
o.save("flowerbed")
props_file("flowerbed", name="Parterre", model="flowerbed.obj", hitboxWidth=2.0, hitboxDepth=0.7, solid="true", color="#e0505a",
           interact="De jolies fleurs. Elles sentent bon.")

# ------------------------------------------------------------------ SPRITES (3 colonnes x 4 lignes : bas, gauche, droite, haut)
FW, FH = 24, 32
def outline(im):
    px = im.load(); w, h = im.size; out = im.copy(); o = out.load()
    for y in range(h):
        for x in range(w):
            if px[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x+dx, y+dy
                    if 0 <= nx < w and 0 <= ny < h and px[nx, ny][3] > 200 and px[nx, ny][:3] != (0, 0, 0):
                        o[x, y] = (40, 28, 36, 255); break
    return out

def human(dirn, frame, pal):
    im = Image.new("RGBA", (FW, FH), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    skin, hair, cloth, cloth2, pants, hat = pal["skin"], pal["hair"], pal["cloth"], pal["cloth2"], pal["pants"], pal.get("hat")
    step = {0: -1, 1: 0, 2: 1}[frame]
    # jambes
    ly = 25
    if dirn in (0, 3):
        d.rectangle((8, ly + (1 if step > 0 else 0)-(1 if step < 0 else 0)*0, 11, 30 - (1 if step < 0 else 0)), fill=pants)
        d.rectangle((13, ly, 16, 30 - (1 if step > 0 else 0)), fill=pants)
        d.rectangle((8, 29 - (1 if step < 0 else 0), 11, 30 - (1 if step < 0 else 0)), fill=(70, 46, 34))
        d.rectangle((13, 29 - (1 if step > 0 else 0), 16, 30 - (1 if step > 0 else 0)), fill=(70, 46, 34))
    else:
        off = step*2
        d.rectangle((10+off, ly, 13+off, 30), fill=pants); d.rectangle((11-off, ly, 14-off, 30), fill=shade(pants, -20))
        d.rectangle((10+off, 29, 14+off, 30), fill=(70, 46, 34))
    # corps
    d.rectangle((7, 16, 16, 25), fill=cloth); d.rectangle((7, 22, 16, 23), fill=cloth2)
    if dirn == 0: d.rectangle((11, 16, 12, 22), fill=cloth2)
    # bras
    if dirn in (0, 3):
        d.rectangle((5, 17+(step > 0), 6, 23+(step > 0)), fill=cloth); d.rectangle((17, 17+(step < 0), 18, 23+(step < 0)), fill=cloth)
        d.rectangle((5, 24+(step > 0), 6, 24+(step > 0)), fill=skin); d.rectangle((17, 24+(step < 0), 18, 24+(step < 0)), fill=skin)
    else:
        ax = 10 if dirn == 1 else 12
        d.rectangle((ax+step, 17, ax+2+step, 23), fill=shade(cloth, -12)); d.rectangle((ax+step, 24, ax+2+step, 24), fill=skin)
    # tête
    d.rectangle((6, 6, 17, 16), fill=skin); d.rectangle((7, 5, 16, 5), fill=skin); d.rectangle((7, 17, 16, 17), fill=skin)
    if dirn == 0:
        d.rectangle((5, 3, 18, 8), fill=hair); d.rectangle((6, 2, 17, 2), fill=hair); d.rectangle((5, 8, 6, 12), fill=hair); d.rectangle((17, 8, 18, 12), fill=hair)
        d.rectangle((8, 11, 9, 13), fill=(30, 30, 60)); d.rectangle((14, 11, 15, 13), fill=(30, 30, 60)); d.point((9, 11), fill=(255, 255, 255)); d.point((15, 11), fill=(255, 255, 255))
    elif dirn == 3:
        d.rectangle((5, 3, 18, 16), fill=hair); d.rectangle((6, 2, 17, 2), fill=hair)
    else:
        d.rectangle((5, 3, 18, 8), fill=hair)
        if dirn == 1:
            d.rectangle((11, 6, 18, 15), fill=hair); d.rectangle((7, 11, 8, 13), fill=(30, 30, 60))
        else:
            d.rectangle((5, 6, 12, 15), fill=hair); d.rectangle((15, 11, 16, 13), fill=(30, 30, 60))
    if hat == "witch":
        d.polygon([(2, 8), (21, 8), (17, 5), (7, 5)], fill=(52, 70, 170)); d.polygon([(8, 5), (16, 5), (13, -3), (11, -3)], fill=(60, 80, 190))
        d.polygon([(11, 5), (16, 5), (14, 0), (12, 0)], fill=(52, 70, 170)); d.rectangle((8, 5, 16, 6), fill=(230, 190, 70))
    if hat == "hood":
        d.rectangle((5, 3, 18, 7), fill=cloth); d.rectangle((4, 7, 6, 16), fill=cloth); d.rectangle((17, 7, 19, 16), fill=cloth); d.rectangle((6, 2, 17, 2), fill=cloth)
    if hat == "cap":
        d.rectangle((5, 2, 18, 6), fill=(190, 40, 50)); d.rectangle((4, 6, 19, 7), fill=(150, 30, 40))
    return outline(im)

def slime(frame, pal):
    im = Image.new("RGBA", (FW, FH), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    sq = {0: 0, 1: 2, 2: -1}[frame]
    d.ellipse((3-sq, 15+sq, 20+sq, 30), fill=pal["body"]); d.ellipse((6, 17+sq, 14, 22+sq), fill=pal["hi"])
    d.rectangle((7, 22+sq//2, 9, 25+sq//2), fill=(20, 30, 40)); d.rectangle((14, 22+sq//2, 16, 25+sq//2), fill=(20, 30, 40))
    d.point((7, 22+sq//2), fill=(255, 255, 255)); d.point((14, 22+sq//2), fill=(255, 255, 255))
    return outline(im)

def sheet(name, fn):
    img = Image.new("RGBA", (FW*3, FH*4), (0, 0, 0, 0))
    for r in range(4):
        for c in range(3): img.paste(fn(r, c), (c*FW, r*FH))
    save(img, "sprites", name + ".png")

pals = {
 "hero":     dict(skin=(250, 214, 178), hair=(236, 112, 40), cloth=(150, 90, 52), cloth2=(224, 176, 70), pants=(94, 62, 44)),
 "mage":     dict(skin=(250, 220, 190), hair=(90, 190, 90), cloth=(120, 90, 200), cloth2=(240, 220, 120), pants=(90, 60, 150), hat="witch"),
 "villager": dict(skin=(236, 196, 160), hair=(110, 70, 140), cloth=(150, 70, 150), cloth2=(110, 50, 110), pants=(70, 50, 80), hat="hood"),
 "merchant": dict(skin=(240, 205, 170), hair=(60, 40, 30), cloth=(70, 140, 90), cloth2=(230, 230, 230), pants=(90, 80, 60), hat="cap"),
}
for n, pal in pals.items(): sheet(n, lambda r, c, pal=pal: human(r, c, pal))
sheet("slime", lambda r, c: slime(c, dict(body=(80, 200, 110), hi=(170, 240, 180))))
sheet("slime_red", lambda r, c: slime(c, dict(body=(220, 80, 80), hi=(250, 170, 160))))

# ------------------------------------------------------------------ CARTE PAR DÉFAUT
W_, H_ = 40, 28
g = [["g"]*W_ for _ in range(H_)]
def fill(ch, x0, y0, x1, y1):
    for y in range(y0, y1+1):
        for x in range(x0, x1+1): g[y][x] = ch
fill("w", 0, 1, W_-1, 2)                    # canal
fill("s", 9, 12, 30, 23)                    # place pavée grise
fill("c", 19, 1, 20, 26)                    # grande allée dorée
fill("c", 0, 10, W_-1, 11)                  # rue dorée
fill("c", 9, 12, 10, 23); fill("c", 29, 12, 30, 23); fill("c", 9, 22, 30, 23)
for x in range(W_): g[H_-1][x] = "m"        # mur sud
fill("c", 18, H_-1, 21, H_-1)
props, spawns = [], []
def prop(i, x, y, r=0): props.append("prop %s %.1f %.1f %d" % (i, x, y, r))
for x in range(2, 18): prop("fence", x+0.5, 3.4)
for x in range(22, 38): prop("fence", x+0.5, 3.4)
for x, y in [(1, 0.5), (4, 0.5), (8, 0.5), (13, 0.5), (26, 0.5), (31, 0.5), (36, 0.5), (38, 0.5)]: prop("tree", x+0.5, y)
for x, y in [(2, 6), (5, 5), (13, 5), (16, 6), (24, 6), (27, 5), (35, 6), (37, 5)]: prop("tree", x+0.5, y+0.5)
prop("house", 5.5, 8.0); prop("house", 33.5, 8.0)
prop("house", 5.5, 15.5); prop("house", 5.5, 21.5); prop("house", 34.5, 16.0); prop("house", 34.5, 22.0)
for y in (5.5, 9.5, 13.5, 17.5, 21.5):
    prop("lamp", 17.5, y); prop("lamp", 22.5, y)
prop("flowerbed", 14.0, 9.0); prop("flowerbed", 26.0, 9.0)
for x, y in [(8.5, 10.0), (11.5, 14.5), (12.5, 14.5), (11.5, 15.4), (27.5, 15.5), (28.5, 15.5), (27.5, 20.5), (3.0, 12.5), (37.0, 13.0)]:
    prop("crate", x, y)
for x, y in [(8.6, 11.9), (12.5, 20.5), (28.0, 14.0), (36.8, 19.0)]: prop("barrel", x, y)
for x, y in [(2, 24), (4, 25), (12, 26), (15, 25), (25, 26), (28, 25), (35, 25), (38, 24), (2, 17), (38, 12)]: prop("tree", x+0.5, y+0.5)
spawns.append("npc mage 16.5 8.5 Mira|Bonjour, voyageur ! Je suis Mira, apprentie magicienne.|Le village est calme aujourd'hui... mais les slimes rôdent près du mur sud.|Prends garde à toi, et reviens me voir si tu te sens perdu !")
spawns.append("npc villager 22.5 13.5 Gaspard|Hé ! Tu as vu ces maisons ? Elles ont toutes un toit bleu.|On dit que le toit de la grande maison est fait d'écailles de dragon.|Moi je n'y crois pas trop...")
spawns.append("npc merchant 12.0 18.5 Lina la marchande|Bienvenue ! Je n'ai plus rien à vendre, mais j'ai de bonnes histoires.|Savais-tu que tu peux ajouter tes propres modèles 3D dans le dossier resources ?")
spawns.append("npc villager 30.5 6.5 Vieux Théo|Ah, la vie au bord du canal... Rien ne vaut le bruit de l'eau.")
for x, y in [(33.5, 25.0), (27.5, 25.5), (8.5, 26.0)]: spawns.append("enemy slime %.1f %.1f" % (x, y))
spawns.append("enemy slime_red 3.5 19.5")
mk(P("maps", "village.laby"))
with open(P("maps", "village.laby"), "w", encoding="utf-8") as f:
    f.write("name Village\nsize %d %d\nstart 19.5 8.5\ntiles\n" % (W_, H_))
    for row in g: f.write("".join(row) + "\n")
    f.write("end\n" + "\n".join(props) + "\n" + "\n".join(spawns) + "\n")
print("OK")
