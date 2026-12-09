"""Text overlays and the end card for the trailer, drawn with ECLIPSE's own art and Mindustry's font.

  python titles.py <assets dir with fonts/font.woff> <repo root> <out dir>

Writes text-<n>.png overlays (1920x1080, transparent) and endcard.mp4 (from the cut to black to the end).
"""
import math, os, subprocess, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

sys.path.insert(0, os.path.dirname(__file__))
import plan

W, H = 1920, 1080
assets, repo, out = sys.argv[1], sys.argv[2], sys.argv[3]
os.makedirs(out, exist_ok=True)
FONT = os.path.join(assets, "fonts", "font.woff")
GOLD = (255, 211, 127)
AMBER = (245, 158, 11)


def font(size):
    return ImageFont.truetype(FONT, size)


def spaced(draw, xy, text, f, fill, spacing, anchor_center=True):
    """Text with letter spacing; xy is the centre of the line (or its left end)."""
    widths = [draw.textlength(c, font=f) for c in text]
    total = sum(widths) + spacing * (len(text) - 1)
    x = xy[0] - total / 2 if anchor_center else xy[0]
    for c, w in zip(text, widths):
        draw.text((x, xy[1]), c, font=f, fill=fill, anchor="lm")
        x += w + spacing
    return total


def line_card(text, path, y=0.85, size=52, spacing=7, bar=True):
    """A lower-third line: white text with a soft dark shadow and a short gold rule above it."""
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    f = font(size)
    shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    cy = int(H * y)
    total = spaced(sd, (W / 2, cy), text, f, (0, 0, 0, 200), spacing)
    shadow = shadow.filter(ImageFilter.GaussianBlur(10))
    img.alpha_composite(shadow)
    d = ImageDraw.Draw(img)
    spaced(d, (W / 2, cy), text, f, (255, 255, 255, 255), spacing)
    if bar:
        bw = min(220, total * 0.35)
        d.rectangle([W / 2 - bw / 2, cy - size * 0.95, W / 2 + bw / 2, cy - size * 0.95 + 3], fill=GOLD + (255,))
    img.save(path)


def word_card(words, index, path, y=0.85, size=62, spacing=8, gap=74):
    """One word of a row of words, at its place in the row (the others are empty)."""
    f = font(size)
    probe = ImageDraw.Draw(Image.new("RGBA", (8, 8)))
    widths = [sum(probe.textlength(c, font=f) for c in wd) + spacing * (len(wd) - 1) for wd in words]
    total = sum(widths) + gap * (len(words) - 1)
    x = W / 2 - total / 2 + sum(widths[:index]) + gap * index
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    spaced(ImageDraw.Draw(shadow), (x, int(H * y)), words[index], f, (0, 0, 0, 210), spacing, anchor_center=False)
    img.alpha_composite(shadow.filter(ImageFilter.GaussianBlur(10)))
    color = GOLD if index == len(words) - 1 else (255, 255, 255)
    spaced(ImageDraw.Draw(img), (x, int(H * y)), words[index], f, color + (255,), spacing, anchor_center=False)
    img.save(path)


def text_overlays():
    words = [t for t, *_ in plan.TEXT if _[2].startswith("word")]
    for i, (text, t0, t1, style) in enumerate(plan.TEXT):
        p = os.path.join(out, "text-%d.png" % i)
        if style == "line":
            line_card(text, p)
        else:
            word_card(words, int(style[4:]), p)


# ---- end card ----

def load(p):
    return Image.open(p).convert("RGBA")


def smooth(a, b, v):
    t = min(max((v - a) / (b - a), 0.0), 1.0)
    return t * t * (3 - 2 * t)


def endcard():
    loading = os.path.join(repo, "assets", "sprites", "loading")
    sprites = os.path.join(repo, "assets", "sprites")
    backdrop = load(os.path.join(loading, "eclipse-bg.png")).resize((W, H), Image.LANCZOS)
    suns = [load(os.path.join(loading, "sun", "%d.png" % i)) for i in range(8)]
    moons = [load(os.path.join(loading, "moon", "%d.png" % i)) for i in range(8)]
    logo = load(os.path.join(sprites, "logo.png"))
    glow = load(os.path.join(sprites, "logo-glow.png"))
    scale = 2
    lw, lh = logo.width * scale, logo.height * scale
    logo_big = logo.resize((lw, lh), Image.NEAREST)
    # the soft vertical gradient the menu draws over the letters
    shade = np.linspace(1.0, 0.82, lh)[:, None, None]
    arr = np.asarray(logo_big).astype(np.float32)
    arr[..., :3] *= shade
    logo_big = Image.fromarray(arr.clip(0, 255).astype(np.uint8), "RGBA")
    glow_big = glow.resize((lw, lh), Image.NEAREST)
    logo_shadow = Image.new("RGBA", (lw, lh), (0, 0, 0, 0))
    logo_shadow.putalpha(logo_big.getchannel("A").point(lambda a: int(a * 0.6)))

    sun_x, sun_y = 0.7659 * W, H - 0.6551 * H
    sun_size = int(W * 640 / 2560)
    m0 = (0.1773 * W, H - 0.2608 * H)
    logo_cx, logo_cy = 640, 452
    title_y, soon_y = logo_cy + lh / 2 + 78, logo_cy + lh / 2 + 150

    # text layers, drawn once
    title = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    td = ImageDraw.Draw(title)
    spaced(td, (logo_cx, title_y), "CHEMISTRY UPDATE", font(60), GOLD + (255,), 12)
    title_glow = title.filter(ImageFilter.GaussianBlur(14))
    soon = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    spaced(ImageDraw.Draw(soon), (logo_cx, soon_y), "COMING SOON", font(34), (235, 235, 240, 255), 16)

    t_start, t_end = plan.T_BLACK, 60.0
    t_form0, t_form1 = plan.T_BLACK + 0.35, plan.T_LOGO
    t_title, t_soon = plan.T_LOGO + 0.95, plan.T_LOGO + 2.75
    n = round((t_end - t_start) * plan.FPS)
    proc = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", "%dx%d" % (W, H),
                             "-r", str(plan.FPS), "-i", "-", "-c:v", "libx264", "-preset", "slow", "-crf", "12", "-pix_fmt", "yuv444p",
                             os.path.join(out, "endcard.mp4")], stdin=subprocess.PIPE)
    for i in range(n):
        t = t_start + i / plan.FPS
        frame = Image.new("RGBA", (W, H), (0, 0, 0, 255))
        p = smooth(t_form0, t_form1, t)
        if t >= t_form0:
            sky = backdrop.copy()
            sp = p * 7
            si = min(int(sp), 6)
            sf = sp - si
            for k, a in ((si, 1.0), (si + 1, sf)):
                s = suns[k].resize((sun_size, sun_size), Image.LANCZOS)
                if a < 1:
                    s.putalpha(s.getchannel("A").point(lambda v, a=a: int(v * a)))
                sky.alpha_composite(s, (int(sun_x - sun_size / 2), int(sun_y - sun_size / 2)))
            r = (183.7 + (192.6 - 183.7) * p) / 1080 * H
            size = int(r * 2.4)
            mx = m0[0] + (sun_x - m0[0]) * p
            my = m0[1] + (sun_y - m0[1]) * p
            mi = min(int(p * 7), 6)
            mf = p * 7 - mi
            for k, a in ((mi, 1.0), (mi + 1, mf)):
                m = moons[k].resize((size, size), Image.LANCZOS)
                if a < 1:
                    m.putalpha(m.getchannel("A").point(lambda v, a=a: int(v * a)))
                sky.alpha_composite(m, (int(mx - size / 2), int(my - size / 2)))
            # the sky comes up out of the black
            fade = smooth(t_form0, t_form0 + 0.9, t)
            frame = Image.blend(frame, sky, fade)
        if t >= plan.T_LOGO:
            k = t - plan.T_LOGO
            punch = 1.0 + 0.05 * (1 - smooth(0, 0.35, k))
            pw, ph = int(lw * punch), int(lh * punch)
            lb = logo_big.resize((pw, ph), Image.NEAREST)
            ls = logo_shadow.resize((pw, ph), Image.NEAREST)
            x0, y0 = int(logo_cx - pw / 2), int(logo_cy - ph / 2)
            frame.alpha_composite(ls, (x0 + 8, y0 + 8))
            frame.alpha_composite(lb, (x0, y0))
            pulse = 0.3 + 0.35 * abs(math.sin(t * 60 / 40))
            g = glow_big.resize((pw, ph), Image.NEAREST)
            garr = np.asarray(g).astype(np.float32)
            add = np.zeros((H, W, 3), np.float32)
            a = garr[..., 3:4] / 255 * pulse
            add[y0:y0 + ph, x0:x0 + pw] = a * np.array([255, 184, 77], np.float32)
            base = np.asarray(frame).astype(np.float32)
            base[..., :3] = np.minimum(base[..., :3] + add, 255)
            frame = Image.fromarray(base.astype(np.uint8), "RGBA")
            # the hit: a short flash
            flash = 0.4 * (1 - smooth(0, 0.22, k))
            if flash > 0:
                frame = Image.blend(frame, Image.new("RGBA", (W, H), (255, 244, 216, 255)), flash)
        if t >= t_title:
            a = smooth(t_title, t_title + 0.6, t)
            for layer, mul in ((title_glow, 0.8), (title, 1.0)):
                l = layer.copy()
                l.putalpha(l.getchannel("A").point(lambda v, a=a * mul: int(v * a)))
                frame.alpha_composite(l)
        if t >= t_soon:
            a = smooth(t_soon, t_soon + 0.7, t)
            l = soon.copy()
            l.putalpha(l.getchannel("A").point(lambda v, a=a: int(v * a)))
            frame.alpha_composite(l)
        # out to black at the very end
        out_fade = smooth(t_end - 0.9, t_end - 0.1, t)
        if out_fade > 0:
            frame = Image.blend(frame, Image.new("RGBA", (W, H), (0, 0, 0, 255)), out_fade)
        proc.stdin.write(frame.convert("RGB").tobytes())
    proc.stdin.close()
    proc.wait()


if __name__ == "__main__":
    text_overlays()
    endcard()
    print("titles done")
