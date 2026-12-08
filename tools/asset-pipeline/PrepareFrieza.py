"""Pack the original Frieza drawings and their two battle palettes."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / "art/bosses/frieza/source"
OUT = ROOT / "assets/bosses"
SIZE = (240, 180)
PIVOT = (120, 156)
# Horizontal body anchors measured on a 512px-wide proof of each sheet.
# Hands and the long tail extend far beyond the torso during strikes.
ROWS = {
    "motion": [("idle", [75, 204, 331, 459]), ("walk", [72, 201, 329, 455]),
               ("jump", [73, 198, 325, 457]), ("fly", [76, 201, 327, 453])],
    "combat": [("attack", [66, 194, 321, 449]), ("tail_slam", [67, 186, 324, 454]),
               ("death_beam", [65, 193, 319, 448]), ("death_ball", [64, 193, 320, 448])],
    "reaction": [("hurt", [77, 199, 330, 456]), ("death", [74, 198, 325, 451]),
                 ("transform", [74, 198, 325, 450]), ("intro", [75, 198, 326, 455])],
}


def load_cell(sheet, row, col, row_cuts):
    # The reaction and effect sheets have unequal row heights. Columns have
    # verified transparent gutters at each quarter-width on all four sheets.
    w, h = sheet.size
    x = round(w * col / 4)
    y = row_cuts[row]
    cell = sheet.crop((x, y, round(w * (col + 1) / 4), row_cuts[row + 1]))
    return cell, x


def demo_bank(form):
    # The demo's authored frames share a foot pivot at (80, 104).
    sheet = Image.open(SOURCE / f"{form}_demo.png").convert("RGBA")
    clips = [clip for rows in ROWS.values() for clip, _ in rows]
    assert sheet.size == (4 * 160, len(clips) * 120)
    bank = {}
    for row, clip in enumerate(clips):
        frames = []
        for col in range(4):
            cell = sheet.crop((col*160, row*120, (col+1)*160, (row+1)*120))
            frames.append(cell.resize(SIZE, Image.Resampling.NEAREST))
        bank[clip] = frames
    return bank


def main():
    base = {}
    for name, rows in ROWS.items():
        sheet = Image.open(SOURCE / (name + ".png")).convert("RGBA")
        cuts = dict(motion=[0, 314, 615, 970, 1247], combat=[0, 306, 620, 925, 1246],
                    reaction=[0, 307, 607, 905, 1238])[name]
        assert cuts[-1] == sheet.height
        for row, (clip, anchors) in enumerate(rows):
            for col, anchor in enumerate(anchors):
                cell, origin = load_cell(sheet, row, col, cuts)
                cell.putalpha(cell.getchannel("A").point(lambda a: 255 if a >= 115 else 0))
                box = cell.getbbox()
                assert box and box[0] > 0 and box[2] < cell.width
                ratio = 96 / (270 if name == "motion" else 250)
                scaled = cell.crop(box).resize((round((box[2]-box[0])*ratio),
                                                round((box[3]-box[1])*ratio)), Image.Resampling.NEAREST)
                x = PIVOT[0] - round((anchor * sheet.width/512 - origin - box[0]) * ratio)
                y = PIVOT[1] - scaled.height
                if clip == "fly":
                    y = PIVOT[1] - 48 - scaled.height//2
                assert x > 0 and y >= 0 and x + scaled.width < SIZE[0]
                frame = Image.new("RGBA", SIZE)
                frame.paste(scaled, (x, y))
                base.setdefault(clip, []).append(frame)
    banks = {"frieza": base, "golden_frieza": demo_bank("golden_frieza"),
             "black_frieza": demo_bank("black_frieza")}
    for form, bank in banks.items():
        dest = OUT / form
        dest.mkdir(exist_ok=True)
        props = [f"frameWidth={SIZE[0]}", f"frameHeight={SIZE[1]}", f"pivotX={PIVOT[0]}",
                 f"pivotY={PIVOT[1]}", "scale=1", "anchor=feet"]
        bank["death_ball"].append(bank["attack"][0])
        for clip, frames in bank.items():
            for i, frame in enumerate(frames, 1):
                frame.save(dest / f"{clip}_{i}.png")
            if clip in ("attack", "tail_slam", "death_beam", "death_ball"):
                contact = 3 if clip == "death_ball" else 2
                props += [f"{clip}.activeFrame={contact}", f"{clip}.recoveryFrame={contact+1}"]
        (dest / "animation.properties").write_text("\n".join(props) + "\n", encoding="ascii")
    effects = Image.open(SOURCE / "effects.png").convert("RGBA")
    dest = OUT / "frieza" / "effects"
    dest.mkdir(exist_ok=True)
    for row, clip in enumerate(("shatter", "beam", "orb")):
        for col in range(4):
            cell, _ = load_cell(effects, row, col, [0, 348, 596, 915, 1254])
            box = cell.getchannel("A").point(lambda a: 255 if a > 18 else 0).getbbox()
            cell = cell.crop(box)
            scale = [.33, .36, .19, .34][row]
            cell = cell.resize((round(cell.width*scale), round(cell.height*scale)), Image.Resampling.NEAREST)
            tile = Image.new("RGBA", SIZE)
            y = 145-cell.height if clip == "shatter" else (SIZE[1]-cell.height)//2
            tile.paste(cell, ((SIZE[0]-cell.width)//2, y))
            tile.save(dest / f"{clip}_{col+1}.png")
    auras = Image.open(SOURCE / "transform_auras.png").convert("RGBA")
    for row, clip in enumerate(("aura", "black_aura")):
        for col in range(4):
            tile = Image.new("RGBA", SIZE)
            tile.paste(auras.crop((160*col, 120*row, 160*(col+1), 120*(row+1))), (40, 30))
            tile.save(dest / f"{clip}_{col+1}.png")


if __name__ == "__main__":
    main()
