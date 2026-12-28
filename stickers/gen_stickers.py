#!/usr/bin/env python3
"""
Sticker art, one source of truth for both the app and the contact sheet.

Every sticker is a list of shapes in the same viewport the app already uses:
76x76 for square stickers, 100x60 for wide ones (the .595 aspect the card code
expects). The paths are written as plain SVG path data because Android vector
drawables and SVG share the syntax, so the preview below is a faithful render of
what the drawable will look like.

Style rules (from the existing thirteen):
  - flat fills, no gradients, no outlines, no drop shadows
  - a cream backing plate: 76x76 -> x8..68 y6..70 r20; 100x60 -> full bleed r14
  - strokes are only used for thin details, always round-capped
"""

CREAM = "#FFF7E6"
GOLD = "#FFC04D"
GOLD_D = "#E8A93C"
SUN = "#FFDC49"
SAND = "#D9B382"
SAND_D = "#C09A6E"
SAND_L = "#E8C9A0"
INK_SOFT = "#6E6A5E"
GREY = "#B9AE97"
GREEN = "#8FBF7A"
GREEN_D = "#6FA65E"
TEAL = "#59CEA0"
PINK = "#F082AC"
PINK_L = "#F7A8C4"
RED = "#EB606B"
RED_D = "#D9535E"
BLUE = "#8FB8E8"
WOOD = "#C08552"
ELEPHANT = "#9AA3AD"
ELEPHANT_D = "#858E99"
STONE = "#E4DAC6"


def plate(w, h):
    if w == 76:
        return {"d": "M28,6 h20 a20,20 0 0 1 20,20 v24 a20,20 0 0 1 -20,20 h-20 "
                     "a20,20 0 0 1 -20,-20 v-24 a20,20 0 0 1 20,-20 Z", "fill": CREAM}
    return {"d": "M14,0 h72 a14,14 0 0 1 14,14 v32 a14,14 0 0 1 -14,14 h-72 "
                 "a14,14 0 0 1 -14,-14 v-32 a14,14 0 0 1 14,-14 Z", "fill": CREAM}


def f(d, color):
    return {"d": d, "fill": color}


def s(d, color, width=2.4):
    return {"d": d, "stroke": color, "sw": width}


def circle(cx, cy, r, color):
    return f(f"M{cx - r},{cy} a{r},{r} 0 1 0 {2 * r},0 a{r},{r} 0 1 0 {-2 * r},0 Z", color)


def rect(x, y, w, h, r, color):
    return f(f"M{x + r},{y} h{w - 2 * r} a{r},{r} 0 0 1 {r},{r} v{h - 2 * r} "
             f"a{r},{r} 0 0 1 -{r},{r} h-{w - 2 * r} a{r},{r} 0 0 1 -{r},-{r} "
             f"v-{h - 2 * r} a{r},{r} 0 0 1 {r},-{r} Z", color)


def sticker(name, label, wide, shapes):
    return {"name": name, "label": label, "wide": wide, "shapes": shapes}


def bud(cx, base_y, half_w, tip_y, color):
    """An Angkor lotus-bud tower: straight sides, curved shoulder, pointed tip."""
    return f(
        f"M{cx - half_w},{base_y} L{cx - half_w},{base_y - (base_y - tip_y) * 0.45} "
        f"Q{cx - half_w},{tip_y + 6} {cx},{tip_y} "
        f"Q{cx + half_w},{tip_y + 6} {cx + half_w},{base_y - (base_y - tip_y) * 0.45} "
        f"L{cx + half_w},{base_y} Z", color)


STICKERS = [
    # ------------------------------------------------------------------ everyday
    sticker("sun", "Sun", False, [plate(76, 76),
        circle(38, 38, 13, SUN),
        s("M38,12 L38,18", GOLD, 2.6), s("M38,58 L38,64", GOLD, 2.6),
        s("M12,38 L18,38", GOLD, 2.6), s("M58,38 L64,38", GOLD, 2.6),
        s("M20,20 L24.5,24.5", GOLD, 2.6), s("M51.5,51.5 L56,56", GOLD, 2.6),
        s("M56,20 L51.5,24.5", GOLD, 2.6), s("M24.5,51.5 L20,56", GOLD, 2.6),
        circle(38, 38, 7, GOLD)]),

    sticker("moon", "Moon", False, [plate(76, 76),
        # Crescent without arcs that cancel: a gold disc with a cream disc punched
        # out of it, same colour as the plate.
        circle(34, 38, 18, GOLD),
        circle(44, 34, 15, CREAM),
        circle(50, 26, 2.6, SUN), circle(55, 38, 2.0, SUN), circle(48, 48, 2.4, SUN),
        s("M22,24 L22,28", GOLD, 2), s("M20,26 L24,26", GOLD, 2)]),

    sticker("leaf", "Leaf", False, [plate(76, 76),
        f("M38,58 C22,50 18,34 22,20 C34,20 46,22 52,32 C58,42 50,54 38,58 Z", GREEN),
        s("M38,58 C36,46 32,34 26,26", GREEN_D, 2.2),
        s("M34,44 L24,40", GREEN_D, 1.8), s("M33,38 L42,32", GREEN_D, 1.8),
        s("M30,32 L21,31", GREEN_D, 1.8)]),

    sticker("mushroom", "Mushroom", False, [plate(76, 76),
        rect(32, 38, 12, 20, 6, STONE),
        f("M16,38 a22,17 0 0 1 44,0 Z", RED),
        circle(28, 30, 3.2, CREAM), circle(41, 26, 2.4, CREAM), circle(49, 33, 2.8, CREAM),
        rect(24, 56, 28, 4, 2, SAND_L)]),

    sticker("gift", "Gift", False, [plate(76, 76),
        rect(18, 34, 40, 26, 5, RED),
        rect(18, 34, 40, 8, 5, RED_D),
        rect(34, 34, 8, 26, 2, GOLD),
        f("M38,34 C30,34 26,26 31,24 C35,22 38,28 38,34 Z", GOLD),
        f("M38,34 C46,34 50,26 45,24 C41,22 38,28 38,34 Z", GOLD)]),

    sticker("rainbow", "Rainbow", True, [plate(100, 60),
        circle(16, 40, 9, STONE), circle(24, 43, 7, STONE),
        circle(84, 40, 9, STONE), circle(76, 43, 7, STONE),
        s("M12,46 a38,38 0 0 1 76,0", RED, 4.4),
        s("M18,46 a32,32 0 0 1 64,0", GOLD, 4.4),
        s("M24,46 a26,26 0 0 1 52,0", GREEN, 4.4),
        s("M30,46 a20,20 0 0 1 40,0", BLUE, 4.4)]),

    # --------------------------------------------------------------------- khmer
    sticker("angkor", "Angkor Wat", True, [plate(100, 60),
        circle(50, 24, 11, SUN),
        # five towers, centre tallest
        bud(50, 44, 5, 12, SAND), bud(34, 44, 3.8, 24, SAND_D), bud(66, 44, 3.8, 24, SAND_D),
        bud(24, 44, 3.0, 32, SAND_D), bud(76, 44, 3.0, 32, SAND_D),
        rect(18, 44, 64, 4, 1, SAND_D),
        rect(14, 48, 72, 5, 1, SAND),
        s("M12,56 L88,56", SAND_L, 2)]),

    sticker("apsara", "Apsara dancer", False, [plate(76, 76),
        # crown
        f("M30,20 L31,12 L34,17 L36,9 L38,16 L40,9 L42,17 L45,12 L46,20 Z", GOLD_D),
        circle(38, 24, 4.2, GOLD),
        # torso and raised arm
        f("M33,29 C36,28 40,28 43,29 L44,42 L32,42 Z", GOLD),
        s("M33,31 C28,29 25,25 24,20", GOLD, 2.8),
        f("M24,20 C21,18 21,14 24,13 C27,12 29,15 27,18 Z", GOLD),
        s("M43,32 C48,34 51,37 51,41", GOLD, 2.8),
        f("M51,41 C54,41 56,44 54,46 C52,48 49,46 49,44 Z", GOLD),
        # skirt
        f("M31,42 L45,42 C48,50 46,57 44,60 L32,60 C29,56 28,50 31,42 Z", GOLD_D),
        s("M34,46 L33,58", CREAM, 1.4), s("M38,46 L38,59", CREAM, 1.4), s("M42,46 L43,58", CREAM, 1.4),
        # sash
        s("M32,42 L44,44", RED, 2)]),

    sticker("krama", "Krama scarf", True, [plate(100, 60),
        # the cloth, hanging with a soft sag at the fold
        f("M12,12 C20,15 80,15 88,12 L88,40 C80,44 20,44 12,40 Z", RED),
        # woven checks, two rows, offset like a real krama
        *[f(f"M{x},{y} h9 v9 h-9 Z", CREAM)
          for x in (16, 34, 52, 70) for y in (16, 34)],
        *[f(f"M{x},{y} h9 v9 h-9 Z", CREAM)
          for x in (25, 43, 61, 79) for y in (25,)],
        # fringe along the bottom edge only
        *[s(f"M{x},44 L{x + 1},50", RED_D, 1.8) for x in range(18, 84, 7)]]),


    sticker("lotus", "Lotus", False, [plate(76, 76),
        # leaves under the bloom
        f("M12,52 C12,46 22,42 32,44 C30,50 22,54 12,52 Z", GREEN),
        f("M64,52 C64,46 54,42 44,44 C46,50 54,54 64,52 Z", GREEN),
        # back petals, spread wide
        f("M20,50 C18,38 24,28 30,24 C34,32 32,44 30,50 Z", PINK),
        f("M56,50 C58,38 52,28 46,24 C42,32 44,44 46,50 Z", PINK),
        f("M27,52 C28,40 32,30 38,22 C44,30 48,40 49,52 Z", PINK_L),
        f("M22,51 C26,43 30,38 34,36 C32,44 30,49 29,52 Z", PINK),
        f("M54,51 C50,43 46,38 42,36 C44,44 46,49 47,52 Z", PINK),
        circle(38, 47, 3.2, SUN),
        s("M14,57 C24,62 52,62 62,57", BLUE, 2.2)]),

    sticker("elephant", "Elephant", False, [plate(76, 76),
        # back legs first so the body sits over them
        rect(24, 46, 7, 13, 2.5, ELEPHANT_D), rect(36, 46, 7, 13, 2.5, ELEPHANT_D),
        # body
        f("M16,36 C16,29 24,26 32,27 C40,28 46,30 50,33 L50,49 L16,49 Z", ELEPHANT),
        # ear, drawn over the body, and the head in front of it
        f("M42,31 C52,28 60,33 58,41 C56,47 48,49 44,46 Z", ELEPHANT_D),
        f("M50,33 C58,33 62,38 60,44 L56,46 C52,47 50,44 50,41 Z", ELEPHANT),
        # trunk: down, then a small curl back toward the body
        s("M59,43 C62,48 61,54 56,56 C53,57 51,56 51,55", ELEPHANT, 4.4),
        # tusk, eye, thin tail
        s("M57,47 C60,49 62,50 64,50", CREAM, 2),
        circle(56, 37, 1.7, CREAM),
        s("M16,34 C13,36 12,40 13,43", ELEPHANT_D, 1.6),
        # blanket
        f("M20,29 C28,32 38,33 46,33 L46,40 L20,39 Z", RED),
        *[s(f"M{x},31 L{x},39", CREAM, 1.3) for x in (26, 32, 38, 44)],
        s("M20,39 L46,40", GOLD, 1.6)]),

    sticker("palm", "Sugar palm", False, [plate(76, 76),
        s("M16,58 C24,54 30,54 38,56", GREEN_D, 2),
        f("M36,58 C37,48 39,38 41,30 L45,30 C43,38 41,48 40,58 Z", WOOD),
        # fronds
        s("M43,30 C36,24 28,22 22,24", GREEN, 3.2),
        s("M43,30 C34,28 26,30 21,34", GREEN, 3.2),
        s("M43,30 C44,22 40,16 34,13", GREEN, 3.2),
        s("M43,30 C50,22 58,20 63,22", GREEN, 3.2),
        s("M43,30 C52,28 59,30 64,34", GREEN, 3.2),
        s("M43,30 C46,22 52,17 58,16", GREEN, 3.2),
        circle(41, 32, 2.2, SAND_D), circle(46, 32, 2.2, SAND_D)]),

    sticker("naga", "Naga", False, [plate(76, 76),
        # coiled body
        s("M24,54 C34,54 38,48 38,42 C38,36 33,32 28,32", TEAL, 6),
        # hood
        f("M28,32 C22,28 22,18 30,14 C38,10 46,16 46,24 C46,30 38,34 28,32 Z", TEAL),
        # crown
        f("M30,14 L31,8 L34,12 L38,6 L41,12 L44,9 L45,16 Z", GOLD),
        circle(35, 22, 2, CREAM),
        s("M42,26 L50,28", RED, 2.2),
        s("M50,28 L55,25", RED, 2.2),
        s("M50,28 L55,31", RED, 2.2)]),

    sticker("pagoda", "Pagoda", False, [plate(76, 76),
        s("M40,10 L40,6", GOLD, 2.4),
        f("M38,20 L42,20 L40,10 Z", GOLD),
        f("M22,30 L54,30 L48,20 L28,20 Z", GOLD),
        f("M18,42 L58,42 L50,30 L26,30 Z", GOLD_D),
        rect(24, 42, 28, 16, 3, STONE),
        rect(33, 46, 10, 12, 2, SAND_D),
        s("M28,44 L28,56", SAND_L, 1.6), s("M48,44 L48,56", SAND_L, 1.6),
        rect(20, 58, 36, 3, 1, SAND)]),
]


def to_xml(st):
    w, h = (100, 60) if st["wide"] else (76, 76)
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           f'    android:width="{w}dp"', f'    android:height="{h}dp"',
           f'    android:viewportWidth="{w}"', f'    android:viewportHeight="{h}">']
    for sh in st["shapes"]:
        out.append('    <path')
        out.append(f'        android:pathData="{sh["d"]}"')
        if sh.get("fill"):
            out.append(f'        android:fillColor="{sh["fill"]}"')
        else:
            out.append('        android:fillColor="@android:color/transparent"')
            out.append(f'        android:strokeColor="{sh["stroke"]}"')
            out.append(f'        android:strokeWidth="{sh["sw"]}"')
            out.append('        android:strokeLineCap="round"')
            out.append('        android:strokeLineJoin="round"')
        out.append('        />')
    out.append('</vector>')
    return "\n".join(out) + "\n"


def to_svg(st, size=150):
    w, h = (100, 60) if st["wide"] else (76, 76)
    body = []
    for sh in st["shapes"]:
        if sh.get("fill"):
            body.append(f'<path d="{sh["d"]}" fill="{sh["fill"]}"/>')
        else:
            body.append(f'<path d="{sh["d"]}" fill="none" stroke="{sh["stroke"]}" '
                        f'stroke-width="{sh["sw"]}" stroke-linecap="round" stroke-linejoin="round"/>')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size * h / w}" '
            f'viewBox="0 0 {w} {h}">' + "".join(body) + '</svg>')


if __name__ == "__main__":
    import pathlib
    drawable = pathlib.Path(__file__).resolve().parents[1] / "app/src/main/res/drawable"
    for st in STICKERS:
        (drawable / f"art_{st['name']}.xml").write_text(to_xml(st))
    cards = "".join(
        f'<figure><div class="tile">{to_svg(st, 150)}</div>'
        f'<figcaption>{st["label"]}<br><span>{st["name"]} · '
        f'{"wide" if st["wide"] else "square"}</span></figcaption></figure>'
        for st in STICKERS)
    html = f"""<!doctype html><html><head><meta charset="utf-8"><style>
      body {{ background:#FBF6EA; font-family: ui-sans-serif, -apple-system, sans-serif;
             margin:0; padding:28px; }}
      h1 {{ font-size:19px; color:#1C1C1E; margin:0 0 4px; }}
      p.sub {{ color:#8A857A; font-size:13px; margin:0 0 22px; }}
      .grid {{ display:grid; grid-template-columns: repeat(5, 1fr); gap:20px 14px; }}
      figure {{ margin:0; }}
      .tile {{ background:#FFFDF7; border-radius:16px; padding:10px;
               display:flex; align-items:center; justify-content:center; height:132px; }}
      figcaption {{ font-size:11.5px; color:#3A3A3C; margin-top:7px; line-height:1.35; }}
      figcaption span {{ color:#A39D90; font-size:10.5px; }}
    </style></head><body>
      <h1>New stickers — {len(STICKERS)}</h1>
      <p class="sub">Rendered from the same path data the drawables use. Cream plate, flat fills, no outlines.</p>
      <div class="grid">{cards}</div>
    </body></html>"""
    (pathlib.Path(__file__).parent / "contact-sheet.html").write_text(html)
    print(f"wrote {len(STICKERS)} drawables + contact-sheet.html")
