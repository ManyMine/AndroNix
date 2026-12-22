#!/usr/bin/env python3
"""Gera bootanimation.zip (anel neon + partículas). Requer Pillow."""
import io, math, random, sys, zipfile
from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H, N = 640, 360, 45
BLUE, PURPLE = (50, 170, 255), (170, 80, 255)
random.seed(7)
parts = [(random.random(), random.uniform(60, 170), random.choice([BLUE, PURPLE])) for _ in range(70)]
try:
    font = ImageFont.truetype("DejaVuSans-Bold.ttf", 28)
except OSError:
    font = ImageFont.load_default()

def frame(i):
    t = i / N
    glow = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(glow)
    cx, cy = W // 2, 145
    for k, col in enumerate((BLUE, PURPLE)):
        start = t * 360 + k * 180
        d.arc((cx - 62, cy - 62, cx + 62, cy + 62), start, start + 140, fill=col, width=9)
    for phase, r, col in parts:
        a = phase * math.tau + t * math.tau
        x, y = cx + r * math.cos(a) * 1.5, cy + r * math.sin(a) * .7
        d.ellipse((x - 2, y - 2, x + 2, y + 2), fill=col)
    img = Image.blend(glow.filter(ImageFilter.GaussianBlur(8)), glow, .6)
    d = ImageDraw.Draw(img)
    d.text((cx, cy), "OU", font=font, fill="white", anchor="mm")
    d.text((cx, 275), "OREO ULTIMATE", font=font, fill=(225, 230, 255), anchor="mm")
    return img

out = sys.argv[1] if len(sys.argv) > 1 else "bootanimation.zip"
with zipfile.ZipFile(out, "w", zipfile.ZIP_STORED) as z:  # Android exige sem compressão
    z.writestr("desc.txt", f"{W} {H} 30\np 0 0 part0\n")
    for i in range(N):
        b = io.BytesIO(); frame(i).save(b, "PNG")
        z.writestr(f"part0/{i:04d}.png", b.getvalue())
