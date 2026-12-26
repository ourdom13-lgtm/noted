#!/usr/bin/env python3
"""Generate placeholder VectorDrawables for the Noted Android app.

These replace the raster illustrations that were missing from the source zip.
Everything is emitted as plain Android VectorDrawable XML (no bitmaps), so the
app builds with no binary assets.
"""
import os
import math

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "app", "src", "main", "res", "drawable")
os.makedirs(OUT, exist_ok=True)

INK = "#1C1C1E"
SUN = "#FFDC49"
HEART = "#EB606B"
CORAL = "#FF8877"
SKY = "#71ACF5"
LILAC = "#B091ED"
AMBER = "#FFC04D"
MINT = "#59CEA0"
PINK = "#F082AC"
TEAL = "#66C5D9"
CREAM = "#FFF7E6"
WHITE = "#FFFFFF"
PAPER = "#FFFDF6"


def rr(x, y, w, h, r):
    """Rounded rectangle path."""
    r = min(r, w / 2, h / 2)
    return (
        f"M{x + r},{y} h{w - 2 * r} a{r},{r} 0 0 1 {r},{r} v{h - 2 * r} "
        f"a{r},{r} 0 0 1 -{r},{r} h-{w - 2 * r} a{r},{r} 0 0 1 -{r},-{r} "
        f"v-{h - 2 * r} a{r},{r} 0 0 1 {r},-{r} Z"
    )


def circle(cx, cy, r):
    return (
        f"M{cx - r},{cy} a{r},{r} 0 1 0 {2 * r},0 a{r},{r} 0 1 0 -{2 * r},0 Z"
    )


def ellipse(cx, cy, rx, ry):
    return (
        f"M{cx - rx},{cy} a{rx},{ry} 0 1 0 {2 * rx},0 a{rx},{ry} 0 1 0 -{2 * rx},0 Z"
    )


def poly(points, close=True):
    d = "M" + " L".join(f"{x},{y}" for x, y in points)
    return d + (" Z" if close else "")


def line(x1, y1, x2, y2):
    return f"M{x1},{y1} L{x2},{y2}"


def vector(name, w, h, parts, viewport=None):
    """parts: list of dicts with 'd', 'fill', optional 'stroke', 'sw'."""
    vw, vh = viewport or (w, h)
    body = []
    for p in parts:
        attrs = []
        if p.get("fill"):
            attrs.append(f'android:fillColor="{p["fill"]}"')
        else:
            attrs.append('android:fillColor="@android:color/transparent"')
        if p.get("stroke"):
            attrs.append(f'android:strokeColor="{p["stroke"]}"')
            attrs.append(f'android:strokeWidth="{p["sw"]}"')
            attrs.append('android:strokeLineCap="round"')
            attrs.append('android:strokeLineJoin="round"')
        if p.get("alpha"):
            attrs.append(f'android:fillAlpha="{p["alpha"]}"')
        body.append(
            '    <path\n        android:pathData="%s"\n        %s />'
            % (p["d"], "\n        ".join(attrs))
        )
    xml = (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        f'    android:width="{w}dp"\n    android:height="{h}dp"\n'
        f'    android:viewportWidth="{vw}"\n    android:viewportHeight="{vh}">\n'
        + "\n".join(body)
        + "\n</vector>\n"
    )
    with open(os.path.join(OUT, name + ".xml"), "w") as f:
        f.write(xml)


# ---------------------------------------------------------------- 76 x 76 art
S = 76  # square stickers

# Light bulb: Idea
vector("art_idea", S, S, [
    {"d": rr(8, 6, 60, 64, 20), "fill": CREAM},
    {"d": circle(38, 31, 14), "fill": SUN},
    {"d": rr(32, 43, 12, 7, 2.5), "fill": "#6E6A5E"},
    {"d": rr(33, 52, 10, 4, 2), "fill": "#8A857A"},
    {"d": rr(34.5, 57.5, 7, 3.4, 1.7), "fill": "#A39D90"},
    {"d": line(38, 3, 38, 9), "stroke": AMBER, "sw": 2.4},
    {"d": line(14, 31, 20, 31), "stroke": AMBER, "sw": 2.4},
    {"d": line(56, 31, 62, 31), "stroke": AMBER, "sw": 2.4},
    {"d": line(20, 12, 24.5, 16.5), "stroke": AMBER, "sw": 2.4},
    {"d": line(56, 12, 51.5, 16.5), "stroke": AMBER, "sw": 2.4},
])

# Stack of books
vector("art_books", S, S, [
    {"d": rr(8, 6, 60, 64, 18), "fill": "#FFF1C9"},
    {"d": rr(16, 46, 44, 11, 3), "fill": CORAL},
    {"d": rr(19, 46, 6, 11, 2), "fill": "#FFF7E6"},
    {"d": rr(13, 34, 44, 11, 3), "fill": SKY},
    {"d": rr(16, 34, 6, 11, 2), "fill": "#FFF7E6"},
    {"d": rr(19, 22, 44, 11, 3), "fill": MINT},
    {"d": rr(22, 22, 6, 11, 2), "fill": "#FFF7E6"},
    {"d": "M52,34 L62,29 L66,40 L56,45 Z", "fill": LILAC},
    {"d": line(20, 51.5, 44, 51.5), "stroke": "#FFFFFF", "sw": 1.6, "alpha": "0.8"},
])

# Coffee cup
vector("art_coffee", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#FFE9DB"},
    {"d": rr(18, 30, 32, 8, 3), "fill": CORAL},
    {"d": rr(18, 30, 32, 30, 8), "fill": WHITE},
    {"d": rr(18, 30, 32, 8, 3), "fill": CORAL},
    {"d": "M50,36 a9,9 0 0 1 0,18", "stroke": CORAL, "sw": 4},
    {"d": ellipse(34, 66, 26, 4), "fill": "#E9CBB8"},
    {"d": line(27, 22, 27, 14), "stroke": "#C8A38C", "sw": 2.6},
    {"d": line(35, 22, 35, 12), "stroke": "#C8A38C", "sw": 2.6},
    {"d": line(43, 22, 43, 15), "stroke": "#C8A38C", "sw": 2.6},
])

# Smiling daisy
petals = []
for i in range(8):
    a = math.radians(i * 45)
    cx = 38 + 17 * math.cos(a)
    cy = 32 + 17 * math.sin(a)
    petals.append({"d": ellipse(cx, cy, 8.5, 6.2), "fill": WHITE})
vector("art_daisy", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#EAF6E4"},
    *petals,
    {"d": circle(38, 32, 11), "fill": SUN},
    {"d": circle(34, 30, 1.9), "fill": INK},
    {"d": circle(42, 30, 1.9), "fill": INK},
    {"d": "M33.5,35.5 a5,5 0 0 0 9,0", "stroke": INK, "sw": 1.9},
    {"d": rr(28, 56, 20, 4, 2), "fill": "#B7D8A8"},
])

# Camera
vector("art_camera", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#E7EEFB"},
    {"d": rr(12, 26, 52, 34, 8), "fill": "#4B5566"},
    {"d": rr(24, 19, 16, 9, 3), "fill": "#4B5566"},
    {"d": circle(38, 43, 13), "fill": "#8E9AAB"},
    {"d": circle(38, 43, 8.5), "fill": SKY},
    {"d": circle(38, 43, 4), "fill": INK},
    {"d": circle(34.5, 39.5, 2.2), "fill": WHITE},
    {"d": rr(52, 31, 7, 4, 2), "fill": SUN},
])

# Cake
vector("art_cake", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#FFEFEF"},
    {"d": rr(14, 52, 48, 8, 4), "fill": "#E6D7CF"},
    {"d": rr(18, 34, 40, 20, 5), "fill": HEART},
    {"d": rr(18, 34, 40, 8, 4), "fill": "#FFF1F2"},
    {"d": rr(22, 24, 32, 12, 4), "fill": PINK},
    {"d": rr(22, 24, 32, 6, 3), "fill": "#FFF1F2"},
    {"d": line(38, 24, 38, 14), "stroke": "#B5895F", "sw": 2.6},
    {"d": ellipse(38, 12, 3.2, 4.2), "fill": AMBER},
    {"d": circle(26, 39, 2), "fill": "#FFF1F2"},
    {"d": circle(38, 39, 2), "fill": "#FFF1F2"},
    {"d": circle(50, 39, 2), "fill": "#FFF1F2"},
])

# Cat
vector("art_cat", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#FDF0DA"},
    {"d": poly([(17, 34), (19, 14), (33, 26)]), "fill": "#F4B860"},
    {"d": poly([(59, 34), (57, 14), (43, 26)]), "fill": "#F4B860"},
    {"d": circle(38, 39, 19), "fill": "#FFD79B"},
    {"d": circle(31, 36, 2.6), "fill": INK},
    {"d": circle(45, 36, 2.6), "fill": INK},
    {"d": poly([(36, 43), (40, 43), (38, 46)]), "fill": HEART},
    {"d": "M38,46 a4,3.4 0 0 1 -4,-2.6", "stroke": INK, "sw": 1.5},
    {"d": "M38,46 a4,3.4 0 0 0 4,-2.6", "stroke": INK, "sw": 1.5},
    {"d": line(16, 38, 26, 39), "stroke": "#B98F5C", "sw": 1.4},
    {"d": line(16, 45, 26, 45), "stroke": "#B98F5C", "sw": 1.4},
    {"d": line(60, 38, 50, 39), "stroke": "#B98F5C", "sw": 1.4},
    {"d": line(60, 45, 50, 45), "stroke": "#B98F5C", "sw": 1.4},
])

# Headphones
vector("art_tunes", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#EFE7FE"},
    {"d": "M15,44 a23,23 0 0 1 46,0", "stroke": LILAC, "sw": 6},
    {"d": rr(11, 40, 11, 20, 5), "fill": LILAC},
    {"d": rr(54, 40, 11, 20, 5), "fill": LILAC},
    {"d": rr(13.5, 44, 6, 12, 3), "fill": "#D9C9FB"},
    {"d": rr(56.5, 44, 6, 12, 3), "fill": "#D9C9FB"},
    {"d": circle(56, 22, 3), "fill": SUN},
    {"d": line(46, 18, 48, 22), "stroke": SUN, "sw": 2},
])

# Houseplant
vector("art_plant", S, S, [
    {"d": rr(6, 6, 64, 64, 20), "fill": "#EDF6EC"},
    {"d": line(38, 44, 38, 26), "stroke": "#5E9A6A", "sw": 2.6},
    {"d": ellipse(29, 28, 9, 6), "fill": MINT},
    {"d": ellipse(48, 32, 9, 6), "fill": "#3FA97C"},
    {"d": ellipse(31, 40, 8, 5.5), "fill": "#3FA97C"},
    {"d": ellipse(47, 20, 7.5, 5.5), "fill": MINT},
    {"d": poly([(24, 46), (52, 46), (49, 62), (27, 62)]), "fill": CORAL},
    {"d": rr(22, 43, 32, 7, 3), "fill": "#F5A092"},
    {"d": ellipse(38, 66, 18, 3.5), "fill": "#DCEDD9"},
])

# ---------------------------------------------------------------- 100 x 60 art
W, H = 100, 60

# Mount Fuji
vector("art_japan", W, H, [
    {"d": rr(0, 0, 100, 60, 14), "fill": "#FDE6DE"},
    {"d": circle(76, 17, 8), "fill": HEART},
    {"d": poly([(8, 54), (34, 18), (60, 54)]), "fill": "#7C8DC4"},
    {"d": poly([(27, 28), (34, 18), (41, 28), (37, 25), (34, 29), (31, 25)]), "fill": WHITE},
    {"d": poly([(40, 54), (62, 26), (84, 54)]), "fill": "#A7B4DE"},
    {"d": poly([(56, 35), (62, 26), (68, 35), (65, 33), (62, 36), (59, 33)]), "fill": WHITE},
    {"d": rr(0, 52, 100, 8, 0), "fill": "#F6C9BC"},
    {"d": ellipse(22, 14, 9, 3.2), "fill": WHITE, "alpha": "0.85"},
    {"d": ellipse(88, 40, 7, 2.8), "fill": WHITE, "alpha": "0.8"},
])

# Camping
vector("art_camp", W, H, [
    {"d": rr(0, 0, 100, 60, 14), "fill": "#2C3A56"},
    {"d": circle(78, 16, 7), "fill": "#FFF0B8"},
    {"d": circle(71, 15, 7), "fill": "#2C3A56"},
    {"d": circle(24, 13, 1.6), "fill": WHITE},
    {"d": circle(44, 9, 1.2), "fill": WHITE},
    {"d": circle(58, 18, 1.4), "fill": WHITE},
    {"d": rr(0, 46, 100, 14, 0), "fill": "#22304A"},
    {"d": poly([(34, 46), (50, 20), (66, 46)]), "fill": "#F4A259"},
    {"d": poly([(44, 46), (50, 30), (56, 46)]), "fill": "#3A2718"},
    {"d": poly([(50, 20), (66, 46), (58, 46)]), "fill": "#DE8A3F"},
    {"d": line(50, 20, 50, 12), "stroke": "#F4A259", "sw": 1.6},
    {"d": poly([(20, 46), (26, 34), (32, 46)]), "fill": "#1D6B54"},
    {"d": poly([(70, 46), (76, 32), (82, 46)]), "fill": "#1D6B54"},
])

# Island / beach
vector("art_beach", W, H, [
    {"d": rr(0, 0, 100, 60, 14), "fill": "#CFEAF7"},
    {"d": circle(24, 15, 7.5), "fill": AMBER},
    {"d": rr(0, 38, 100, 22, 0), "fill": "#6FC5DE"},
    {"d": ellipse(58, 42, 26, 8), "fill": "#F7E3B4"},
    {"d": line(58, 40, 52, 24), "stroke": "#A9764A", "sw": 2.6},
    {"d": ellipse(46, 22, 9, 4.2), "fill": "#3FA97C"},
    {"d": ellipse(60, 18, 9, 4.2), "fill": "#2F8F68"},
    {"d": ellipse(68, 24, 8, 3.8), "fill": "#3FA97C"},
    {"d": line(24, 45, 24, 36), "stroke": WHITE, "sw": 1.8},
    {"d": "M24,36 a9,7 0 0 1 -9,7 Z", "fill": HEART},
    {"d": "M24,36 a9,7 0 0 0 9,7 Z", "fill": "#F08A92"},
    {"d": ellipse(40, 53, 12, 2.4), "fill": WHITE, "alpha": "0.6"},
])

# Canal houses
vector("art_canal", W, H, [
    {"d": rr(0, 0, 100, 60, 14), "fill": "#E8E3F6"},
    {"d": rr(0, 44, 100, 16, 0), "fill": "#8FC3D8"},
    {"d": poly([(14, 44), (14, 24), (22, 16), (30, 24), (30, 44)]), "fill": "#C97B6A"},
    {"d": poly([(30, 44), (30, 20), (38, 12), (46, 20), (46, 44)]), "fill": "#7D8FC4"},
    {"d": poly([(46, 44), (46, 26), (55, 18), (64, 26), (64, 44)]), "fill": "#6FA88C"},
    {"d": poly([(64, 44), (64, 22), (72, 14), (80, 22), (80, 44)]), "fill": "#D4A24C"},
    {"d": rr(47.5, 20, 4, 5, 1), "fill": CREAM},
    {"d": rr(57.5, 20, 4, 5, 1), "fill": CREAM},
    {"d": rr(47.5, 30, 4, 6, 1), "fill": CREAM},
    {"d": rr(57.5, 30, 4, 6, 1), "fill": CREAM},
    {"d": rr(18, 30, 8, 8, 1.5), "fill": CREAM},
    {"d": rr(33, 28, 10, 7, 1.5), "fill": CREAM},
    {"d": rr(66, 28, 10, 7, 1.5), "fill": CREAM},
    {"d": rr(0, 52, 100, 3, 0), "fill": "#6FA9C4"},
])

# ---------------------------------------------------------------- logo + icon
LOGO = [
    {"d": rr(0, 0, 96, 96, 26), "fill": SUN},
    {"d": poly([(26, 22), (70, 22), (70, 74), (26, 74)]), "fill": INK},
    {"d": poly([(26, 22), (70, 22), (70, 74), (26, 74)]), "fill": WHITE},
    {"d": poly([(62, 22), (70, 22), (70, 30)]), "fill": "#F0EAD8"},
    {"d": rr(33, 36, 26, 4, 2), "fill": INK},
    {"d": rr(33, 46, 30, 4, 2), "fill": "#8A8578"},
    {"d": rr(33, 56, 20, 4, 2), "fill": "#8A8578"},
]
vector("noted_logo", 96, 96, LOGO, viewport=(96, 96))

# Launcher foreground: logo mark inside the 108dp adaptive safe zone.
vector("ic_launcher_foreground", 108, 108, [
    {"d": poly([(34, 30), (74, 30), (74, 78), (34, 78)]), "fill": INK},
    {"d": poly([(34, 30), (74, 30), (74, 78), (34, 78)]), "fill": WHITE},
    {"d": poly([(66, 30), (74, 30), (74, 38)]), "fill": "#F0EAD8"},
    {"d": rr(41, 44, 26, 4, 2), "fill": INK},
    {"d": rr(41, 54, 30, 4, 2), "fill": "#8A8578"},
    {"d": rr(41, 64, 20, 4, 2), "fill": "#8A8578"},
], viewport=(108, 108))

print("wrote", len([n for n in os.listdir(OUT) if n.endswith(".xml")]), "vectors to", OUT)
