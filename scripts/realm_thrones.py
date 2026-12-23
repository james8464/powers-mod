"""Imprinted arenas and the paired fonts. Coordinates are local to the memory core."""

import math


def detail(site, dark, blocks, put):
    if site not in ("font", "herald_court"):
        return
    blocks.clear()
    stone, tile, vein, rib, gild, ring, shine, frost, jewel, gem, glass, shadow, step, slab = (
        ("polished_blackstone_bricks", "deepslate_tiles", "chiseled_polished_blackstone", "polished_basalt",
         "iron_block", "polished_deepslate", "pearlescent_froglight", "gray_stained_glass",
         "red_nether_bricks", "red_stained_glass", "black_stained_glass", "coal_block",
         "polished_blackstone_brick_stairs", "deepslate_tile_slab")
        if dark else
        ("quartz_bricks", "smooth_quartz", "chiseled_quartz_block", "quartz_pillar",
         "gold_block", "cut_sandstone", "sea_lantern", "light_blue_stained_glass", "oxidized_copper",
         "cyan_stained_glass", "yellow_stained_glass", "prismarine_bricks", "quartz_stairs", "smooth_quartz_slab")
    )

    def block(x, y, z, name, **props):
        put(x, y, z, "minecraft:" + name, props)

    def orbit(x, y, z, name, face=None, **props):
        """Rotate a block and its stair direction around the four avenues."""
        for facing in ("south", "west", "north", "east"):
            if face:
                props["facing"] = facing if face == "out" else dict(
                    south="north", north="south", west="east", east="west")[facing]
            block(x, y, z, name, **props)
            x, z = -z, x

    # Compass rose in the pavement. Every ray terminates on a door or a pier.
    for x in range(-11, 12):
        for z in range(-11, 12):
            a, b = sorted((abs(x), abs(z)))
            d = round(math.hypot(a, b))
            if a + b > (19 if site == "herald_court" else 16):
                continue
            mat = stone if d % 2 else tile
            if d in (4, 8, 11):
                mat = ring
            if a == b or a == 1 or a + b == 5 or (b - a == 2 and b < 6):
                mat = gild if d in (3, 5, 8, 11) else shadow
            if a == 0:
                mat = shine if b in (4, 8, 11) else vein
            if a >= 2 and d <= 6 and a != b and site == "font":
                mat = "magma_block" if dark else "powder_snow"
            block(x, 0, z, mat)

    def tooth(x, y, z, h):
        for k in range(h):
            orbit(x, y + k, z, (vein, gild, shine)[k] if k < 3 else rib)
        orbit(x, y+h, z, "polished_blackstone_wall" if dark else "end_rod", **({} if dark else {"facing":"up"}))

    if site == "herald_court":
        # The southern pair of hollow belfries are taller to mark the axis.
        for sx in (-1, 1):
            for sz in (-1, 1):
                height = (25 if dark else 20) + (5 if sz > 0 else 0)
                def tower(u, y, v, material, **props):
                    block(sx*(8+u), y, sz*(8+v), material, **props)
                for u in range(-3, 4):
                    for v in range(-3, 4):
                        a, b = sorted((abs(u), abs(v)))
                        if b > 2 or a == 2:
                            continue
                        tower(u, 0, v, tile)
                        for y in range(1, height+1):
                            if b < 2:
                                if y in (6, 13, height):
                                    tower(u, y, v, stone)
                                continue
                            if not a and y < 5 and (u < 0 or v < 0):
                                continue
                            if not a and y in (2, 3, 4, 8, 9, 10, 15, 16, 17):
                                material = gem if y in (3, 9, 16) else frost
                            elif not a and 17 < y < height-1:
                                continue
                            elif y in (1, 6, 13, height):
                                material = ring
                            elif y in (5, 12, height-1):
                                material = vein
                            else:
                                material = rib if a else tile
                            tower(u, y, v, material)
                for y in (6, 13, height):
                    for i in range(-1, 2):
                        for sign in (-1, 1):
                            tower(sign*3, y, i, slab, type="top")
                            tower(i, y, sign*3, slab, type="top")
                    for i in (-2, 2):
                        for j in (-2, 2):
                            tower(i, y-1, j, gild)
                            tower(i, y, j, shine)
                            tower(i, y+1, j, slab, type="bottom")
                # Canal-like ribs of light climb inside the open lantern room.
                for y in range(14, height):
                    tower(0, y, 0, shine if y % 3 == 0 else glass)
                roof = (3, 2, 2, 2, 1, 1, 1) if dark else (2, 3, 3, 2, 2, 1)
                for dy, r in enumerate(roof, 1):
                    for u in range(-r, r + 1):
                        for v in range(-r, r + 1):
                            if max(abs(u), abs(v)) != r or abs(u) + abs(v) > r + 1:
                                continue
                            mat = gild if (u*v == 0 and not dark) else shadow
                            tower(u, height+dy, v, mat if dy != 3 else jewel)
                if not dark:
                    for sign in (-1, 1):
                        tower(0, height+2, sign*2, gild)
                        tower(sign*2, height+2, 0, gild)
                tip = height + len(roof)
                # A backward sweeping barb for the Hollow Court; pearl and
                # spindle for the sun court. The strata catch light at a distance.
                for sign in (-1, 1):
                    for i in range(3):
                        u = sign*(i+1)
                        for y in range(height+1+i, height+5+i):
                            tower(u, y, u, ring if y == height+2+i else rib)
                            tower(u, y, u-sign, shadow if dark else jewel)
                        tower(u, height+5+i, u, "polished_blackstone_wall" if dark else "end_rod")
                for k, mat in enumerate((ring, gild, shine, rib, "lightning_rod")):
                    tower(0, tip + k, 0, mat)

        # Four gates, each with a double stepped arch, clerestory, rose window,
        # outer voussoirs and a stepped pediment above the stained glass.
        for x in range(-6, 7):
            a = abs(x)
            bottom = (10, 9, 8, 6, 4, 1, 1)[a]
            top = (23 - 2*a if dark else 19 - a)
            for y in range(bottom, top+1):
                d = math.hypot(x, y-14)
                if y == bottom:
                    orbit(x, y, 10, step, "in", half="top")
                    orbit(x, y, 11, gild if not a else ring)
                elif 2.7 <= d <= 4:
                    orbit(x, y, 10, vein)
                    orbit(x, y, 11, gild if a == 0 or y == 14 else rib)
                elif d < 3:
                    orbit(x, y, 10, shine if not d else gem if (a == abs(y-14)) else frost)
                    if not a or y == 14:
                        orbit(x, y, 11, shine if not d else glass)
                elif y == top:
                    orbit(x, y, 10, ring)
                else:
                    orbit(x, y, 10, tile if (x + y) % 3 else stone)
                if a in (5, 6) and y < 11:
                    orbit(x, y, 9, vein if y in (1, 5, 9) else rib)
                    orbit(x, y, 11, shine if y == 7 else rib)
            orbit(x, top, 11, shadow)
            orbit(x, top+1, 10, slab, type="bottom")
            if a in (0, 4):
                tooth(x, top+1, 10, 5 if not a else 3)
            # A carved inner ring faces the combatants, leaving the floor open.
            if a < 5:
                orbit(x, bottom, 9, gild if not a else vein)
                orbit(x, bottom+1, 9, stone)
                if a == 4:
                    for y in range(1, bottom):
                        orbit(x, y, 9, rib)
        for sign in (-1, 1):
            # Box seats and stairways recessed to either side of every gate.
            for x in range(3, 6):
                for z in range(7, 10):
                    for y in range(1, z - 5):
                        orbit(sign*x, y, z, step if y == z-6 else tile, "out" if y == z-6 else None)
                orbit(sign*x, 4, 9, "black_wool" if dark else "cyan_wool")
            for x in (3, 5):
                orbit(sign*x, 4, 8, gild)
                orbit(sign*x, 5, 8, shine)
                orbit(sign*x, 6, 8, slab, type="bottom")
            # Pennants with forked tails hang against the inner piers.
            for x in range(4, 7):
                for y in range(8 + (x == 5), 15):
                    orbit(sign*x, y, 8, gild if y == 14 else shine if x == 5 and y == 12
                          else "red_wool" if dark else "cyan_wool")
        # Wood screens on the gatehouse balconies sit between light wells.
        for sign in (-1, 1):
            for x in range(6, 11):
                orbit(sign*x, 6, 11, shine if x == 8 else vein)
                orbit(sign*x, 7, 11, slab if 6 < x < 10 else gild, **({"type":"bottom"} if 6 < x < 10 else {}))
                orbit(sign*x, 12, 11, step, "in", half="top")
                orbit(sign*x, 13, 11, shadow if x % 2 else vein)
                if x in (6, 10):
                    for y in range(8, 12):
                        orbit(sign*x, y, 11, "dark_oak_fence" if dark else "birch_fence")
                if x in (7, 9):
                    orbit(sign*x, 5, 11, step, "in", half="top")
                    orbit(sign*x, 4, 11, shine)
                    orbit(sign*x, 3, 11, step, "in", half="bottom")
                for y in range(15, 21):
                    if x in (6, 10):
                        orbit(sign*x, y, 10, vein if y == 18 else rib)
                    if x == 8:
                        orbit(sign*x, y, 10, gem if y == 18 else frost)
            # The hollow stairwell is visible through the lower slit windows.
            for i in range(1, 15):
                orbit(sign*8, i, 9, "ladder", "in")
            for i in range(1, 4):
                orbit(sign*7, i, 9, "bookshelf" if i < 3 else shine)
        # Each ladder rises through a trap in both galleries. The interior
        # arrowslits open into the court, opposite the protected rear panes.
        for sx in (-1, 1):
            for sz in (-1, 1):
                for y in (8, 9, 15, 16):
                    blocks.pop((sx*6, y, sz*8), None)
                    blocks.pop((sx*8, y, sz*6), None)
        block(0, 1, -6, "heavy_core")
        return

    # The font is a bowl held by four stone arms. The luminous hollow beneath
    # the bowl is accessible along all four avenues between the hazard pools.
    for x in range(-7, 8):
        for z in range(-7, 8):
            d = round(math.hypot(x, z))
            if 2 <= min(abs(x), abs(z)) and d == 7:
                block(x, 1, z, vein)
                block(x, 2, z, slab)
            if d == 2:
                block(x, 5, z, glass)
    for y in range(1, 10):
        orbit(0, y, 3, "amethyst_block" if y == 1 else shine if y in (2, 7) else glass)
    for y, radius in enumerate((4, 5, 6, 7, 8, 8, 9), 6):
        for x in range(-radius, radius+1):
            for z in range(-radius, radius+1):
                d = math.hypot(x, z)
                if radius-1.1 < d <= radius+.5:
                    mat = rib if min(abs(x), abs(z)) == 0 else ring if y in (7, 11) else tile
                    if abs(abs(x)-abs(z)) <= 1:
                        mat = shine if y % 3 == 0 else gild
                    block(x, y, z, mat)
                if y == 9 and 1 <= d < radius-1:
                    block(x, y, z, shine if round(d) in (2, 5) else frost)
                if y == 10 and 1 <= d < radius-1:
                    block(x, y, z, glass if d < 3 else gem)

    # Freestanding bridge arches straddle the four entrances.
    for x in range(-7, 8):
        a = abs(x)
        for z in (9, 10):
            h = (7, 7, 6, 5, 2, 1, 1, 1)[a]
            for y in range(h, 10):
                if a in (4, 6, 7) and 2 <= y < 7:
                    continue
                mat = step if y == h and a < 4 else vein if y in (2, 7) else rib if a >= 4 else stone
                orbit(x, y, z, mat, "in" if mat == step else None, **({"half":"top"} if mat == step else {}))
            orbit(x, 10, z, ring)
            orbit(x, 11, z, slab, type="bottom")
        if a < 5:
            orbit(x, h, 11, shine if not a else gild if a == 4 else tile)
            orbit(x, h+1, 11, slab)
        if 4 <= a <= 6:
            for y in range(1, 11):
                if a != 5 and 2 <= y < 7:
                    continue
                orbit(x, y, 8, shine if y in (3, 8) and a == 5 else glass if a == 5 else rib)
                orbit(x, y, 11, ring if y in (1, 6, 10) else frost if a == 5 else vein)
        elif a <= 3:
            orbit(x, 9, 11, jewel if not a else stone)
        if a in (5, 7):
            tooth(x, 11, 10, 4 if a == 5 else 3)

    # Buttresses and rib vaults at the four corners, with smaller
    # perforations facing the gaps between the cardinal approaches.
    for u in range(6, 10):
        for v in range(6, 10):
            if u+v > 17:
                continue
            for y in (0, 1, 8, 9, 10):
                orbit(u, y, v, ring if y == 8 else shadow if y == 1 else tile)
            if u == v:
                for y in range(2, 13):
                    orbit(u, y, v, shine if (u+y)%4 == 0 else rib)
            elif abs(u-v) == 1:
                for y in (2, 7, 11):
                    orbit(u, y, v, step, "in", half="top" if y == 7 else "bottom")
    for sign in (-1, 1):
        for x in range(2, 8):
            orbit(sign*x, 10, 11, shine if x == 5 else shadow)
            orbit(sign*x, 11, 11, step, "in")
        for y in range(2, 10):
            orbit(sign*5, y, 11, shine if y in (3, 8) else rib)
        for y in (1, 4, 7, 9):
            for x in (4, 6):
                orbit(sign*x, y, 11, step, "in", half="top" if y in (4, 7) else "bottom")
    # The upper cup splits into eight ribbed, concave petals. The diagonal
    # petals of the dark font curl back into claws above the suspended ember.
    for i in range(8):
        theta = math.pi*i/4
        diagonal = i % 2 == 1
        height = (19 if diagonal else 11) if dark else (11 if diagonal else 15)
        for k in range(height):
            t = k/(height-1)
            radius = 8.5 + 1.7*math.sin(math.pi*t) - (6 if dark and diagonal else 2)*t*t
            breadth = round(3.6*(1-t**1.6))
            for u in range(-breadth, breadth+1):
                depth = radius - 0.12*u*u
                x = round(depth*math.cos(theta) - u*math.sin(theta))
                z = round(depth*math.sin(theta) + u*math.cos(theta))
                edge = abs(u) == breadth
                mat = gild if edge else rib if not u else gem if abs(u) == 1 else frost
                orbit_height = 12+k
                block(x, orbit_height, z, shine if not u and k % 5 == 1 else mat)
                if edge or not u:
                    block(x, orbit_height+1, z, shine if edge and k % 4 == 3 else mat)
        # Each petal is anchored to a boss projecting from the rim.
        x, z = round(8.5*math.cos(theta)), round(8.5*math.sin(theta))
        for y, name in enumerate((ring, gild, shine, vein), 10):
            block(x, y, z, name)

    # Four streams rise from the basin to a faceted lozenge of captive light.
    for y in range(11, 24):
        t = (y-11)*math.pi/13 * (-1 if dark else 1)
        radius = 4 - 2*math.sin(math.pi*(y-11)/12)
        for offset in (0, .5, 1):
            x = round(radius*math.cos(t+offset*.23))
            z = round(radius*math.sin(t+offset*.23))
            orbit(x, y, z, shine if offset == .5 else glass)
            orbit(x, y+1, z, glass)
    for i in range(1, 5):
        orbit(i, 23, 0, shine if i == 3 else glass)
    for y in range(21, 36):
        radius = 5-abs(28-y)*.58
        for x in range(-5, 6):
            for z in range(-5, 6):
                d = abs(x) + abs(z)
                if 1 <= d <= round(radius):
                    mat = gem if d == round(radius) else shine if d <= round(radius)-2 else frost
                    if not x or not z:
                        mat = jewel if y == 28 else gild if d == round(radius) else shine
                    block(x, y, z, mat)
