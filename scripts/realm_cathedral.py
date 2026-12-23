"""Two walkable, full-scale sanctuaries. Coordinates are relative to the memory stone."""

from math import hypot


def detail(site, dark, blocks, put):
    if site not in ("archive", "shrine"):
        return
    blocks.clear()
    stone, rib, cornice, relief, tile, cap, metal, band, gem, glass, veil, light, step, slab, wood = (
        ("polished_blackstone_bricks", "polished_basalt", "polished_blackstone",
         "chiseled_polished_blackstone", "deepslate_tiles", "polished_deepslate", "iron_block",
         "red_nether_bricks", "gilded_blackstone", "red_stained_glass", "gray_stained_glass",
         "pearlescent_froglight", "polished_blackstone_stairs", "deepslate_tile_slab", "dark_oak")
        if dark else
        ("quartz_bricks", "quartz_pillar", "smooth_quartz", "chiseled_quartz_block", "prismarine_bricks",
         "dark_prismarine", "gold_block", "cut_sandstone", "waxed_weathered_cut_copper",
         "light_blue_stained_glass", "yellow_stained_glass", "sea_lantern",
         "quartz_stairs", "smooth_quartz_slab", "spruce")
    )

    def place(x, y, z, material, **props):
        put(x, y, z, "minecraft:" + material, props)

    def radial(x, y, z, material, **props):
        for _ in range(4):
            place(x, y, z, material, **props)
            x, z = -z, x

    def pinnacle(x, y, z, height):
        for i in range(height):
            radial(x, y+i, z, light if i == height-2 else relief if i == 0 else
                   "polished_blackstone_wall" if dark else "sandstone_wall")
        radial(x, y+height, z, "end_rod", facing="up")

    def outline(y, radius, bevel, field, binding, accent):
        # Chamfered corners have a diagonal seam one block deep, joining adjacent facets.
        for x in range(-radius, radius):
            z = min(radius, radius * 2 - bevel - abs(x))
            radial(x, y, z, accent if not x else binding if abs(x) == radius-bevel else field)
            if z < radius:
                radial(x, y, z+1, binding)

    archive = site == "archive"
    for x in range(-11, 12):
        for z in range(-11, 12):
            a, b = sorted([abs(x), abs(z)])
            if not archive and b > 9 and a > 3 and a+b > 19:
                continue
            # Star compass flanked by running borders along every approach.
            floor = cornice if b < 5 else stone
            if b == 11 or a == 2 or a+b == 6:
                floor = band
            if a == b or a+b == 7:
                floor = metal if b in (3, 5) else cap
            if a == 0:
                floor = light if b in (2, 6, 10) else gem
            elif a == 1:
                floor = tile
            place(x, 0, z, floor)

    if archive:
        # North and south portals. A wheel window fills the tympanum above each.
        for s in (-1, 1):
            for x in range(-7, 8):
                a = abs(x)
                for y in range(1, 14):
                    if a <= 2 and y <= 5-a//2:
                        continue
                    r = hypot(a, y-9)
                    wall = stone
                    if r < 3.7:
                        wall = (relief if r == 0 else light if a == 0 or y == 9 else
                                glass if a == abs(y-9) else veil)
                    elif a == 5:
                        wall = rib
                    elif a == 4 and y in (2, 3, 4):
                        wall = glass
                    place(x, y, s*9, wall)
                    if 3.25 <= r < 4.2:
                        place(x, y, s*10, metal if a == 0 or y == 9 else band)
                    if (y <= 5 and (a == 3 or a == 2 and y == 5)) or (a <= 1 and y == 6):
                        place(x, y, s*10, relief if y == 1 else rib)
                    if (a == 5 and y != 1) or (y in (7, 13) and a >= 4):
                        place(x, y, s*10, light if y in (3, 10) else cornice)
                place(x, 13, s*11, slab)
                if a < 4:
                    place(x, 6, s*11, slab, type="top")
            # Clerestory lights over solid, book-lined side walls.
            for z in range(-7, 8):
                for y in range(1, 14):
                    pier = z % 3 == 0
                    place(s*9, y, z, rib if pier else stone if y < 8 else
                          band if y == 12 else glass if y < 11 else veil)
                    if pier or y in (1, 6, 13):
                        place(s*10, y, z, relief if y in (1, 6) else light if y == 11 else cornice)
                    if not pier and y in (7, 12):
                        place(s*10, y, z, slab, type="top" if y == 12 else "bottom")
            # Reading galleries and one flight of stairs on either side.
            for z in range(-7, 8):
                for x in range(5, 9):
                    if not (x in (6, 7) and -4 <= z <= 1):
                        place(s*x, 6, z, wood+"_planks" if x > 5 else band)
                place(s*5, 7, z, wood+"_fence")
                for y in range(1, 12):
                    if z % 4 == 0:
                        place(s*8, y, z, rib if y not in (4, 10) else light)
                    elif y in (1, 2, 3, 4, 7, 8, 9, 10):
                        place(s*8, y, z, "bookshelf")
                    elif y in (5, 11):
                        place(s*8, y, z, wood+"_slab")
            for i in range(6):
                for x in (6, 7):
                    place(s*x, i+1, i-4, wood+"_stairs", facing="south")
                    if i:
                        place(s*x, i, i-4, wood+"_stairs", facing="north", half="top")
            for z in (-6, -2, 2, 6):
                for y in range(1, 14):
                    place(s*5, y, z, relief if y in (1, 5, 8, 12) else rib)
                for k in range(1, 4):
                    place(s*(5-k), 11+k, z, band)
                    place(s*(5-k), 10+k, z, step, facing="east" if s > 0 else "west", half="top")
            for z in (-5, 5):
                place(s*3, 1, z, "lectern", facing="north" if z > 0 else "south")
                place(s*3, 1, z - (1 if z > 0 else -1), wood+"_stairs",
                      facing="north" if z > 0 else "south")
                place(s*4, 1, z, "cartography_table")
                place(s*4, 2, z, "lantern")
            place(s*6, 7, 5, "lectern", facing="north")
            place(s*6, 7, -6, "cartography_table")
            place(s*6, 8, -6, "soul_lantern" if dark else "lantern")

        # The projecting corner lanterns carry moulded stringcourses and four roof supports.
        for y in range(1, 19):
            radius = 2 if y in (1, 6, 12, 13, 18) else 1
            for dx in range(-radius, radius+1):
                for dz in range(-radius, radius+1):
                    if radius == 2 and abs(dx*dz) == 4:
                        continue
                    m = (band if radius == 2 else rib if dx*dz else
                         light if y in (4, 10, 16) else glass if y > 13 else relief)
                    radial(8+dx, y, 8+dz, m)
            radial(8, y, 8, light if radius == 2 else stone)
        for y in range(19, 23 if dark else 21):
            for k in range(-1, 2):
                radial(8+k, y, 8, tile if k else cap)
                radial(8, y, 8+k, tile if k else cap)
        for i in range(-1, 2):
            for j in range(-1, 2):
                radial(8+i, 19, 8+j, cap if i or j else light)
        # Inlaid strings of alternating pointed pendants beneath the arcade eaves.
        for x in range(-6, 7):
            radial(x, 12, 10, relief if x % 3 == 0 else band)
            radial(x, 13, 11, slab)
            if x % 3 == 0:
                radial(x, 12, 11, light)
                radial(x, 11, 11, "end_rod", facing="down")
        pinnacle(8, 23 if dark else 21, 8, 8 if dark else 4)
        for x in range(-9, 10):
            for z in range(-9, 10):
                if 7 <= max(abs(x), abs(z)) and min(abs(x), abs(z)) < 7:
                    place(x, 13, z, cap)
        for y in range(14, 19):
            outline(y, 7, 4, veil if y in (15, 17) else glass, rib, light)
            if y in (14, 18):
                outline(y, 8, 4, tile, band, metal)
        # Buttresses frame the cupola. In darkness the arches grow inward from the turrets.
        for sign in (-1, 1):
            if dark:
                for i in range(6):
                    for y in (20+i, 21+i):
                        radial(sign*(7-i), y, 8, cap)
                        radial(sign*(7-i), y, 7, gem if i % 2 else relief)
                    radial(sign*(7-i), 19+i, 8, glass)
                pinnacle(sign*2, 27, 8, 4)
            else:
                for i in range(5):
                    radial(sign*(7-i), 17+i, 7, cornice)
                    radial(sign*(7-i), 18+i, 7, band)
                    radial(sign*(7-i), 17+i, 6, glass)
                radial(sign*3, 21, 7, light)
        # Stepped copper cupola in light, long ribbed graphite witch-cap in darkness.
        profile = (7, 6, 6, 5, 5, 4, 4, 4, 3, 3, 3, 2, 2) if dark else (7, 7, 7, 6, 6, 5, 4, 3, 2)
        for y, radius in enumerate(profile, 19):
            outline(y, radius, radius//2, gem if y % 3 == 1 else tile, cap, band)
            if radius >= 2:
                radial(0, y, radius+1, light if y % 4 == 0 else metal)
        h = 19 + len(profile)
        for y in range(h, h+6):
            outline(y, 2 if y in (h, h+4) else 1, 1, glass, cornice, light if y % 2 else metal)
        for y in (h, h+4):
            outline(y, 1, 0, cap, cornice, gem)
        pinnacle(0, h+6, 1, 4 if dark else 2)
    else:
        _reliquary(dark, place, radial, pinnacle, outline, stone, rib, cornice, relief,
                    tile, cap, metal, band, gem, glass, veil, light, step, slab, wood)


def _reliquary(dark, place, radial, pinnacle, outline, stone, rib, cornice, relief,
                tile, cap, metal, band, gem, glass, veil, light, step, slab, wood):
    # Four open procession gates. The aisle widens to a court between the two colonnades.
    for side in (-1, 1):
        for x in (3, 4, 5):
            for z in range(7, 11):
                radial(side*x, 1, z, cornice if x == 3 else tile)
                if z in (7, 10):
                    for y in range(2, 9):
                        radial(side*x, y, z, rib if x != 4 else light if y == 4 else
                               glass if y < 8 else relief)
                radial(side*x, 8, z, band if z in (8, 9) else relief)
                radial(side*x, 9, z, slab)
        for z in (7, 10):
            for k in range(3):
                radial(side*(2-k), 7+k, z, stone)
                radial(side*(2-k), 8+k, z, light if k == 2 else band)
                radial(side*(2-k), 9+k, z, cap)
            radial(side*4, 9, z, light)
            pinnacle(side*4, 10, z, 4 if dark else 2)
        radial(side*3, 1, 11, slab)
        radial(side*4, 1, 11, relief)
        radial(side*4, 2, 11, "soul_lantern" if dark else "lantern")
        for z in (3, 4, 5):
            # Choir stalls, kneelers and votive lights.
            radial(side*3, 1, z, wood+"_slab")
            radial(side*4, 1, z, wood+"_planks")
            radial(side*4, 2, z, wood+"_trapdoor", half="bottom")
        for z in (2, 6):
            radial(side*3, 1, z, band)
            radial(side*3, 2, z, "black_candle" if dark else "white_candle", candles="3", lit="true")
    radial(0, 1, 5, "chiseled_copper")
    # An open-work belfry on each diagonal. Wide plinths give way to long stained glass lancets.
    for y in range(1, 23):
        r = 3 if y in (1, 2, 10, 16, 21) else 2
        for dx in range(-r, r+1):
            for dz in range(-r, r+1):
                a,b = sorted([abs(dx), abs(dz)])
                if b < r or r == 3 and a == 3:
                    continue
                if r == 3:
                    material = relief if a == 0 else band if a == 1 else cornice
                elif a == 2:
                    material = rib
                elif a == 1:
                    material = tile if y < 9 or y >= 17 else veil
                else:
                    material = light if y in (3, 8, 12, 18, 20) else glass
                radial(8+dx, y, 8+dz, material)
        if y in (2, 3, 10, 16, 21):
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    radial(8+dx, y, 8+dz, light if not dx and not dz else stone)
        if y not in (1, 2, 10, 16, 21):
            radial(11, y, 8, relief if y % 4 == 0 else rib)
            radial(8, y, 11, relief if y % 4 == 0 else rib)
    for i in (-2, 2):
        for j in (-2, 2):
            pinnacle(8+i, 22, 8+j, 7 if i+j > 0 and dark else 4)
    for y in range(22, 29 if dark else 26):
        radius = 2 if y < 24 else 1
        for x in range(-radius, radius+1):
            for z in range(-radius, radius+1):
                if abs(x)+abs(z) <= radius+1:
                    radial(8+x, y, 8+z, cap if not x or not z else gem)
    pinnacle(8, 29 if dark else 26, 8, 8 if dark else 4)

    # A set of quartered cloister windows over the procession. The dark towers
    # project swept horns and the light towers carry a sweeping gold fillet.
    for sign in (-1, 1):
        for i in range(6):
            x = sign*(6-i)
            top = 21 + i if dark else 18 - i
            radial(x, top, 9, band)
            radial(x, top+1, 9, cap if dark else metal)
            radial(x, top, 10, gem if i % 2 else cornice)
            if i % 2 == 0:
                radial(x, top-1, 9, light)
                radial(x, top-2, 9, "end_rod", facing="down")
        if dark:
            pinnacle(sign, 28, 9, 3)
        else:
            radial(0, 13, 9, light)
            radial(0, 12, 9, metal)
            radial(0, 11, 9, "end_rod", facing="down")
    # A four-sided halo holds the suspended crystal above the compass.
    for y, r in enumerate((1, 2, 3, 4, 4, 4, 3, 2, 1), 6):
        for k in range(r):
            radial(k, y, r-k, light if k == 0 else glass)
            radial(k+1, y, r-k, metal if y == 10 else veil)
    for y in (8, 13):
        outline(y, 5, 3, gem, metal, light)
    for y in (8, 13):
        radial(0, y, 4, metal)
        radial(0, y, 3, light)
    for y in range(6, 22):
        radial(5, y, 5, light if y % 5 == 0 else rib)
        radial(5, y, 4, band if y % 4 else relief)
        radial(4, y, 5, band if y % 4 else relief)
    # Vault ribs spring from the four towers. The central spire is hollow for the memory shaft.
    for y in range(14, 27):
        span = min(6, 26-y)
        for side in (-1, 1):
            radial(side*span, y, 6, cornice)
            radial(side*span, y, 7, light if y % 3 == 0 else band)
            if y > 19:
                radial(side*(span+1), y, 6, tile)
                radial(side*(span+1), y, 7, cap)
            # Translucent panels form the upper half of each pointed opening.
            for k in range(span+1, 6):
                radial(side*k, y, 6, gem if (k+y) % 3 == 0 else glass)
        if 18 <= y <= 22:
            radial(0, y, 6, light if y == 20 else veil)
            radial(1, y, 6, metal if y == 20 else glass)
            radial(-1, y, 6, metal if y == 20 else glass)
        if 23 <= y <= 25:
            radial(0, y, 6, band)
    for y, r in enumerate((6, 6, 5, 5, 4, 3, 2, 2, 2, 2, 3, 3, 2, 1), 26):
        outline(y, r, r//2, tile if y < 32 else glass, rib,
                light if y % 3 == 0 else metal)
        radial(0, y, r+1, gem)
        if y == 36:
            radial(0, y, r-1, light)
    pinnacle(0, 40, 1, 2)
