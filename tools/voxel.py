"""Esculpe un ítem en una rejilla de 16 x 16 x 16 y lo exporta como modelo de Minecraft con su textura.

X va a la derecha, Y hacia arriba y Z hacia el sur. Cada capa visible es una sola cara recortada con transparencia, así
que un plato detallado cuesta unas decenas de caras y no miles. Sin dependencias.
"""
import hashlib
import json
import struct
import zlib
from math import ceil, cos, radians, sin
from pathlib import Path

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/gastronomia"
SIZE = 16
# dirección: (eje, signo)
SIDES = {"west": (0, -1), "east": (0, 1), "down": (1, -1), "up": (1, 1), "north": (2, -1), "south": (2, 1)}
LIGHT = {"up": 1.0, "north": 0.8, "south": 0.8, "west": 0.6, "east": 0.6, "down": 0.5}
MAX_GUI = 1.6


def chance(*key):
    """Azar fijo entre 0 y 1: el mismo script produce siempre los mismos bytes."""
    return int.from_bytes(hashlib.md5(repr(key).encode()).digest()[:4], "big") / 0xFFFFFFFF


def shade(color, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in color[:3])


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a[:3], b[:3]))


def write_png(path, width, height, pixels):
    raw = b"".join(b"\0" + b"".join(bytes(pixels.get((x, y), (0, 0, 0, 0))) for x in range(width)) for y in range(height))
    data = b"\x89PNG\r\n\x1a\n"
    for kind, body in ((b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)),
                       (b"IDAT", zlib.compress(raw, 9)), (b"IEND", b"")):
        data += struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


class Sculpt:
    """Un ítem. ``flat`` inclina más la vista del inventario y lo cuelga de canto en un marco: para platos."""

    def __init__(self, name, flat=False, grain=0.07):
        self.name, self.flat, self.grain, self.cells = name, flat, grain, {}

    def put(self, x, y, z, color):
        if 0 <= x < SIZE and 0 <= y < SIZE and 0 <= z < SIZE:
            self.cells[x, y, z] = color(x, y, z) if callable(color) else color
        return self

    def cut(self, test):
        self.cells = {at: c for at, c in self.cells.items() if not test(*at)}
        return self

    def fill(self, test, color):
        for x in range(SIZE):
            for y in range(SIZE):
                for z in range(SIZE):
                    if test(x, y, z):
                        self.put(x, y, z, color)
        return self

    def box(self, a, b, color):
        return self.fill(lambda x, y, z: a[0] <= x <= b[0] and a[1] <= y <= b[1] and a[2] <= z <= b[2], color)

    def ball(self, center, radius, color):
        """Elipsoide. ``radius`` es un número o uno por eje."""
        r = radius if isinstance(radius, tuple) else (radius,) * 3
        return self.fill(lambda *p: sum(((p[i] - center[i]) / r[i]) ** 2 for i in range(3)) <= 1.0, color)

    def disc(self, center, radius, y0, y1, color):
        """Cilindro de pie. ``radius`` es un número, ``(rx, rz)`` o una función de la altura."""
        def inside(x, y, z):
            if not y0 <= y <= y1:
                return False
            r = radius(y) if callable(radius) else radius
            rx, rz = r if isinstance(r, tuple) else (r, r)
            return ((x - center[0]) / rx) ** 2 + ((z - center[1]) / rz) ** 2 <= 1.0
        return self.fill(inside, color)

    def rod(self, a, b, radius, color):
        """Tubo entre dos puntos. ``radius`` es un número o una función del avance, de 0 a 1."""
        ab = [q - p for p, q in zip(a, b)]
        length = sum(v * v for v in ab) or 1.0

        def inside(*p):
            t = max(0.0, min(1.0, sum((p[i] - a[i]) * ab[i] for i in range(3)) / length))
            r = radius(t) if callable(radius) else radius
            return sum((p[i] - a[i] - ab[i] * t) ** 2 for i in range(3)) <= r * r
        return self.fill(inside, color)

    def paint(self, test, color):
        """Cambia el color de lo que ya existe; ``color`` puede usar el anterior con ``color(x, y, z, viejo)``."""
        for at, old in list(self.cells.items()):
            if test(*at):
                self.cells[at] = color(*at, old) if callable(color) else color
        return self

    # --- Salida ---------------------------------------------------------------------------------------------------

    def layers(self):
        """``(lado, capa, {(u, v): color})``, con ``u`` y ``v`` como los pinta el juego."""
        found = {}
        for at, color in self.cells.items():
            for side, (axis, sign) in SIDES.items():
                beyond = list(at)
                beyond[axis] += sign
                if tuple(beyond) not in self.cells:
                    x, y, z = at
                    u, v = {"north": (15 - x, 15 - y), "south": (x, 15 - y), "west": (z, 15 - y), "east": (15 - z, 15 - y),
                            "up": (x, z), "down": (x, 15 - z)}[side]
                    found.setdefault((side, at[axis]), {})[u, v] = shade(
                        color, 1 - self.grain / 2 + self.grain * chance(self.name, side, at))
        for (side, layer), face in sorted(found.items()):
            edged = {}
            for (u, v), color in face.items():
                # Un borde algo más oscuro separa las capas entre sí
                edge = any((u + du, v + dv) not in face for du, dv in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                edged[u, v] = shade(color, 0.9) if edge and side != "up" else color
            yield side, layer, edged

    def corners(self):
        xs, ys, zs = zip(*self.cells)
        return [(x, y, z) for x in (min(xs), max(xs) + 1) for y in (min(ys), max(ys) + 1) for z in (min(zs), max(zs) + 1)]

    def gui(self):
        """Giro, escala y centro que llenan la casilla del inventario."""
        pitch, yaw = (42, 215) if self.flat else (22, 215)
        seen = set()
        for x, y, z in self.cells:
            for dx, dy, dz in ((0, 0, 0), (1, 1, 1), (1, 0, 0), (0, 1, 0), (0, 0, 1), (1, 1, 0), (0, 1, 1), (1, 0, 1)):
                seen.add(project((x + dx - 8, y + dy - 8, z + dz - 8), pitch, yaw)[:2])
        xs, ys = zip(*seen)
        scale = min(MAX_GUI, 15.5 / max(max(xs) - min(xs), max(ys) - min(ys)))
        center = ((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2)
        return pitch, yaw, scale, center

    def faces(self, texture):
        """Dibuja la textura y devuelve las caras del modelo y el lado de la imagen."""
        boxes = []
        for side, layer, face in self.layers():
            us, vs = zip(*face)
            boxes.append((max(vs) - min(vs) + 1, max(us) - min(us) + 1, min(us), min(vs), side, layer, face))
        boxes.sort(key=lambda b: (-b[0], -b[1], b[4], b[5]))
        for size in (32, 64, 128):
            placed = pack([(b[1], b[0]) for b in boxes], size)
            if placed:
                break
        else:
            raise ValueError(f"{self.name}: no cabe en la textura")
        pixels, elements, unit = {}, [], 16 / size
        for (h, w, u0, v0, side, layer, face), (px, py) in zip(boxes, placed):
            average = tuple(sum(c[i] for c in face.values()) // len(face) for i in range(3))
            for u in range(w):
                for v in range(h):
                    color = face.get((u0 + u, v0 + v))
                    # Lo transparente lleva el color medio: de lejos no aparece un filo negro
                    pixels[px + u, py + v] = (*color, 255) if color else (*average, 0)
            elements.append(element(side, layer, u0, v0, w, h,
                                    [round(n * unit, 4) for n in (px, py, px + w, py + h)]))
        write_png(ASSETS / f"textures/{texture}.png", size, size, pixels)
        return elements, size

    def save(self):
        elements, size = self.faces(f"item/plato/{self.name}")
        pitch, yaw, scale, (cx, cy) = self.gui()
        low = min(y for _, y, _ in self.cells)
        display = {
            "gui": {"rotation": [pitch, yaw, 0], "translation": [round(-cx * scale, 2), round(-cy * scale, 2), 0],
                    "scale": [round(scale, 3)] * 3},
            "ground": {"translation": [0, 3 - low * 0.5, 0], "scale": [0.5] * 3},
            # Tumbado de cara a quien mira: se adelanta lo que su base quedaría dentro de la pared
            "fixed": {"rotation": [-90, 0, 0], "translation": [0, 0, round(0.5 - (8 - low) * 0.9, 2)], "scale": [0.9] * 3}
                     if self.flat else {"rotation": [0, 180, 0], "scale": [0.9] * 3},
            "thirdperson_righthand": {"rotation": [70, 35, 0], "translation": [0, 2.5, 1], "scale": [0.45] * 3},
            "firstperson_righthand": {"rotation": [10, 35, 0], "translation": [0, 3.5, 0], "scale": [0.55] * 3},
            "firstperson_lefthand": {"rotation": [10, 215, 0], "translation": [0, 3.5, 0], "scale": [0.55] * 3},
            "head": {"translation": [0, 13, 0]}}
        write_model(f"item/{self.name}", {"gui_light": "side", "textures": {
            "all": f"gastronomia:item/plato/{self.name}", "particle": f"gastronomia:item/{self.name}"},
            "display": display, "elements": elements})
        return len(elements), size

    def save_block(self, particle):
        """Como bloque: el inventario y la mano lo muestran como cualquier otro."""
        elements, size = self.faces(f"block/{self.name}")
        write_model(f"block/{self.name}", {"parent": "minecraft:block/block", "textures": {
            "all": f"gastronomia:block/{self.name}", "particle": particle}, "elements": elements})
        return len(elements), size


def write_model(path, model):
    (ASSETS / f"models/{path}.json").write_text(json.dumps(model, separators=(",", ":")) + "\n")


def element(side, layer, u0, v0, w, h, uv):
    low, high = {"north": ((16 - u0 - w, 16 - v0 - h, layer), (16 - u0, 16 - v0, layer)),
                 "south": ((u0, 16 - v0 - h, layer + 1), (u0 + w, 16 - v0, layer + 1)),
                 "west": ((layer, 16 - v0 - h, u0), (layer, 16 - v0, u0 + w)),
                 "east": ((layer + 1, 16 - v0 - h, 16 - u0 - w), (layer + 1, 16 - v0, 16 - u0)),
                 "up": ((u0, layer + 1, v0), (u0 + w, layer + 1, v0 + h)),
                 "down": ((u0, layer, 16 - v0 - h), (u0 + w, layer, 16 - v0))}[side]
    return {"from": list(low), "to": list(high), "faces": {side: {"uv": uv, "texture": "#all"}}}


def pack(sizes, side):
    """Coloca por estantes; ``sizes`` viene de más alto a más bajo. Devuelve ``None`` si no cabe."""
    x = y = row = 0
    out = []
    for w, h in sizes:
        if x + w > side:
            x, y, row = 0, y + row, 0
        if y + h > side:
            return None
        out.append((x, y))
        x += w
        row = max(row, h)
    return out


def project(p, pitch, yaw):
    x, y, z = p
    a, b = radians(yaw), radians(pitch)
    x, z = x * cos(a) + z * sin(a), -x * sin(a) + z * cos(a)
    y, z = y * cos(b) - z * sin(b), y * sin(b) + z * cos(b)
    return x, y, z


def preview(sculpts, path, cell=150, columns=8):
    """Hoja de contactos para revisar los modelos sin abrir el juego."""
    rows = ceil(len(sculpts) / columns)
    pixels = {(x, y): (139, 139, 139, 255) if min(x % cell, y % cell) > 1 else (60, 60, 60, 255)
              for x in range(cell * columns) for y in range(cell * rows)}
    for i, sculpt in enumerate(sculpts):
        pitch, yaw, scale, (cx, cy) = sculpt.gui()
        k = scale * cell / 17
        depth = {}
        for side, layer, face in sculpt.layers():
            for (u, v), color in face.items():
                low = element(side, layer, u, v, 1, 1, None)
                a, b = low["from"], low["to"]
                axis = SIDES[side][0]
                across, down = [n for n in range(3) if n != axis]
                steps = ceil(k * 1.5)
                for s in range(steps + 1):
                    for t in range(steps + 1):
                        p = [float(a[0]), float(a[1]), float(a[2])]
                        p[across] += (b[across] - a[across]) * s / steps
                        p[down] += (b[down] - a[down]) * t / steps
                        x, y, z = project([n - 8 for n in p], pitch, yaw)
                        at = (round((x - cx) * k + cell / 2), round(cell / 2 - (y - cy) * k))
                        if z > depth.get(at, -1e9):
                            depth[at] = z
                            pixels[i % columns * cell + at[0], i // columns * cell + at[1]] = (
                                *shade(color, LIGHT[side]), 255)
    write_png(Path(path), cell * columns, cell * rows, pixels)
