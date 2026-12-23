"""Clockmakers' quarter and the turning citadel. All coordinates are local to a memory site."""

SIGNS = (-1, 1)


def detail(site, dark, blocks, put):
    def block(x, y, z, name, **properties):
        put(x, y, z, 'minecraft:' + name, properties or None)

    if site == "settlement":
        blocks.clear()
        _market(block, dark, lambda x, y, z: blocks.pop((x, y, z), None))
    elif site == "labyrinth":
        # Keep every puzzle coordinate and the original two-wide lanes.
        for xyz in list(blocks):
            if xyz[1] >= 4:
                del blocks[xyz]
        _citadel(block, dark)


def _market(b, dark, clear):
    beam, wood, shade = (("stripped_dark_oak_log", "dark_oak", "spruce") if dark
                         else ("stripped_spruce_log", "spruce", "birch"))
    stone = "polished_blackstone_bricks" if dark else "stone_bricks"
    cut = "chiseled_polished_blackstone" if dark else "chiseled_sandstone"
    trim = "polished_basalt" if dark else "cut_sandstone"
    lamp = "pearlescent_froglight" if dark else "ochre_froglight"
    lantern = "soul_lantern" if dark else "lantern"
    leaf = "dark_oak_leaves" if dark else "flowering_azalea_leaves"
    roof = "deepslate_tiles" if dark else "waxed_oxidized_cut_copper"
    roof_edge = "deepslate_tile_stairs" if dark else "waxed_oxidized_cut_copper_stairs"
    accent = "polished_deepslate" if dark else "waxed_exposed_cut_copper"
    glass = "gray_stained_glass" if dark else "light_blue_stained_glass"
    for x in range(-11, 12):
        for z in range(-11, 12):
            radius = abs(x) + abs(z)
            material = stone if (3*x+z) % 7 else trim
            if x == 0 or z == 0 or radius in (3, 6):
                material = trim if radius % 4 else lamp
            elif radius in (2, 5):
                material = cut
            b(x, 0, z, material)

    # The two entrances open onto the cross street. Houses face one another, with the
    # light atelier and smithy opposite the cloth merchant and cartographer.
    for index, (cx, cz, levels) in enumerate(((-7, -6, 3), (7, -6, 2), (-7, 6, 2), (7, 6, 3))):
        front = -1 if cz > 0 else 1
        facing = "south" if front == 1 else "north"
        back = "north" if front == 1 else "south"
        plaster = ("gray_terracotta", "tuff_bricks", "polished_tuff", "gray_concrete") if dark else (
            "smooth_sandstone", "white_terracotta", "calcite", "smooth_quartz")

        def house(u, y, v, name, **props):
            b(cx+u, y, cz+front*v, name, **props)

        for level in range(levels):
            base = level*5
            for u in range(-3, 4):
                for v in range(-3, 4):
                    if max(abs(u), abs(v)) < 3:
                        if (u, v) != (-2, -1) or not level:
                            house(u, base, v, shade+"_planks")
                        continue
                    for y in range(1, 6):
                        if level == 0 and v == 3 and not u and y < 4:
                            continue
                        if y == 5:
                            house(u, base+y, v, beam, axis="x" if abs(v) == 3 else "z")
                        elif (abs(v) == 3 and abs(u) in (1, 3)) or (abs(u) == 3 and v == 0):
                            house(u, base+y, v, cut if y == 1 and not level else beam)
                        elif y in (2, 3) and (abs(v) == 3 or abs(v) == 1):
                            house(u, base+y, v, lamp if not u and y == 3 else glass)
                        else:
                            house(u, base+y, v, stone if not level else plaster[index])
            # Climb through the hatch to the loft. The ladder backs onto a solid pier.
            if level < levels-1:
                for y in range(1, 7):
                    house(-3, base+y, -1, beam)
                    house(-2, base+y, -1, "ladder", facing="east")
            house(0, base+4, 0, lantern, hanging="true")
            house(0, base+5, 0, beam)
            for side in SIGNS:
                house(side*3, base+4, 4, wood+"_stairs", facing=back, half="top")
                house(side*3, base+5, 4, beam, axis="z")
                house(side*2, base+1, 4, wood+"_trapdoor", half="top")
                house(side*2, base+2, 4, leaf, persistent="true")
                for u in range(-2, 3):
                    house(u, base+5, side*4, wood+"_slab", type="top")
            # A strip of different stock at each shop counter and a reading nook upstairs.
            job = ("loom", "blast_furnace", "cartography_table", "stonecutter")[index]
            furnishing = "lectern" if level else job
            orient = {} if furnishing == "cartography_table" else {"facing": facing}
            house(0, base+1, -2, furnishing, **orient)
            for u in (-2, -1, 1, 2):
                house(u, base+1, -2, "bookshelf" if level else wood+"_planks")
                house(u, base+2, -2, ("bookshelf" if abs(u) == 2 else lantern))
            house(2, base+1, 0, wood+"_fence")
            house(2, base+2, 0, wood+"_pressure_plate")
            house(2, base+1, 1, wood+"_stairs", facing=facing)
            house(2, base+1, -1, wood+"_stairs", facing=back)
            if level:
                for u in range(-1, 2):
                    house(u, base, 4, wood+"_planks")
                    house(u, base+1, 4, wood+"_fence")
            else:
                house(0, 4, 4, lantern, hanging="true")

        # Layered gables have an inset bull's eye, deep eaves, and a weathered ridge.
        eave = levels*5
        for u in range(-4, 5):
            rise = 4-abs(u)
            for v in range(-4, 5):
                y = eave+1+rise
                if u == 0:
                    house(u, y, v, accent if abs(v) < 4 else lamp)
                    house(u, y+1, v, wood+"_slab")
                else:
                    house(u, y, v, roof_edge, facing="east" if u < 0 else "west")
                    house(u, y-1, v, beam if abs(v) == 4 else roof)
                if abs(v) == 3:
                    for h in range(1, rise):
                        house(u, eave+h, v, lamp if h == 2 and u == 0 else beam if h == 1 or u == 0 else plaster[index])
        for y in range(eave+2, eave+7):
            house(2, y, -2, "polished_blackstone_bricks" if dark else "bricks")
        house(2, eave+7, -2, "deepslate_tile_wall" if dark else "brick_wall")

    # Covered stalls at the street ends. Alternating short and long stripes make a scalloped valance.
    for s in SIGNS:
        for x in range(-2, 3):
            b(8*s+x, 1, 0, wood+"_planks" if x else "crafting_table")
            for z in range(-1, 2):
                stripe = ("black_wool" if dark else "cyan_wool") if x % 2 else ("gray_wool" if dark else "white_wool")
                b(8*s+x, 5 if z == 0 else 4, z, stripe)
                if z:
                    b(8*s+x, 4, 0, shade+"_planks")
                if abs(x) == 2 and z == 0:
                    for y in (2, 3):
                        b(8*s+x, y, z, wood+"_fence")
        b(8*s, 2, 0, lantern)

    # A high covered passage links the top of the southern lane. Both portals
    # open directly onto the first landing so this is a playable shortcut.
    for x in range(-4, 5):
        for z in range(4, 9):
            b(x, 5, z, beam if z in (4, 8) else shade+"_planks")
            if abs(x) == 4 and z in (5, 6, 7):
                for y in (6, 7, 8):
                    clear(x, y, z)
            height = 11 - abs(z-6)
            b(x, height, z, accent if abs(x) == 4 or z == 6 else roof)
            if z in (5, 7):
                b(x, height+1, z, roof)
            if z in (4, 8):
                for y in (6, 7, 8):
                    if x % 2 == 0:
                        b(x, y, z, beam)
                    elif y == 6:
                        b(x, y, z, wood+"_fence")
                    elif y == 8:
                        b(x, y, z, lantern, hanging="true")
                for y in range(5 - abs(x)//2, 5):
                    b(x, y, z, trim if y == 4 else cut)
                b(x, 10, z, wood+"_slab")
        if x in (-3, 3):
            for z in (4, 8):
                for y in range(1, 5):
                    b(x, y, z, cut if y == 1 else beam)
        if x % 2 == 0:
            b(x, 10, 6, beam)
    for x in (-3, 3):
        for z in (3, 9):
            b(x, 1, z, cut)
            b(x, 2, z, leaf, persistent="true")
            b(x, 3, z, lantern)
        for z in (-8, -6, -4):
            b(x, 6, z, lamp)
    # The two half-timbered shops flank a pair of lampposts on the south road.
    for x in (-2, 2):
        b(x, 1, 10, cut)
        for y in (2, 3, 4):
            b(x, y, 10, wood+"_fence")
        b(x, 5, 10, beam, axis="z")
        b(x, 5, 11, beam, axis="z")
        b(x, 4, 11, lantern, hanging="true")
        b(x, 6, 10, wood+"_slab")
    # Clock and belfry. Its ground floor forms a through passage from the north.
    def ring(u, y, r, name, **props):
        for x, z in ((u, r), (-r, u), (-u, -r), (r, -u)):
            b(x, y, z-7, name, **props)

    for y in range(1, 24):
        for u in range(-3, 4):
            if y <= 4 and abs(u) <= 1:
                continue
            if 14 <= y <= 20:
                d = u*u+(y-17)**2
                mat = beam if d > 10 else accent if d > 6 else lamp
                if (u == 0 and 17 <= y <= 19) or (u == 1 and y == 17):
                    mat = "black_concrete"
            elif y in (5, 12, 13, 21, 23):
                mat = cut if u % 2 == 0 else trim
            elif abs(u) in (2, 3):
                mat = beam if abs(u) == 3 else stone
            elif 7 <= y <= 11:
                mat = lamp if u == 0 and y % 3 == 1 else glass
            else:
                mat = stone
            ring(u, y, 3, mat)
        if y in (5, 13, 21, 23):
            for u in range(-4, 5):
                ring(u, y, 4, trim if u % 2 else cut)
    for height, r in enumerate((4, 3, 3, 2, 2, 2, 1, 1, 1) if dark else (4, 4, 3, 3, 2, 1), 24):
        for u in range(-r, r+1):
            ring(u, height, r, accent if abs(u) == r else roof)
            if abs(u) < r:
                ring(u, height, r-1, roof)
    b(0, height+1, -7, lamp)
    b(0, height+2, -7, wood+"_fence")
    b(0, height+3, -7, "end_rod")
    b(0, 1, -2, "bell", attachment="floor", facing="north")


def _citadel(b, dark):
    """Three concentric wards, inhabited wall walks and a suspended eclipse above the north gate."""
    ashlar = "polished_blackstone_bricks" if dark else "quartz_bricks"
    trim = "polished_tuff" if dark else "smooth_sandstone"
    carving = "chiseled_polished_blackstone" if dark else "chiseled_quartz_block"
    brick = "deepslate_tiles" if dark else "smooth_quartz"
    rib = "polished_basalt" if dark else "quartz_pillar"
    accent = "gilded_blackstone" if dark else "cut_copper"
    lamp = "pearlescent_froglight" if dark else "ochre_froglight"
    lantern = "soul_lantern" if dark else "lantern"
    rail = "polished_blackstone_wall" if dark else "sandstone_wall"
    cap = "polished_blackstone_slab" if dark else "smooth_quartz_slab"
    roof = "polished_blackstone" if dark else "waxed_weathered_cut_copper"
    stained = "gray_stained_glass" if dark else "cyan_stained_glass"
    for side in SIGNS:
        for u in range(-10, 11):
            for x, z in ((side*10, u), (u, side*10)):
                gate = z == -10 and abs(x) < 2
                pier = abs(u) in (2, 6)
                dx, dz = (0, side) if z == side*10 else (side, 0)
                if not gate:
                    for y in range(1, 7):
                        if pier:
                            b(x, y, z, rib)
                            b(x+dx, y, z+dz, carving if y in (1, 4) else lamp if y == 5 else trim)
                        else:
                            b(x, y, z, ashlar if y in (1, 2, 5) else trim if y == 6 else stained)
                # Three-wide parapets bind the four keeps into one upper gallery.
                for depth in (-1, 0, 1):
                    b(x+dx*depth, 7, z+dz*depth, carving if u % 3 == 0 else brick)
                b(x+dx, 8, z+dz, ashlar if u % 2 else cap)
                b(x-dx, 8, z-dz, rail)
                if u % 2:
                    b(x+dx, 9, z+dz, cap)
                if pier:
                    b(x, 6, z, lamp)
                    b(x-dx, 6, z-dz, trim)
                    b(x-dx, 5, z-dz, lantern, hanging="true")
            # Chevron medallions reflect the three keys at the centre.
            if abs(u) in (4, 7):
                for x, z in ((u, 0), (0, u)):
                    b(x, 0, z, lamp)

    # Corner belfries have open doors onto the parapet, paired lancets, stepped corbels,
    # a recessed ringing chamber and a distinct skyline on either side of the crossing.
    for sx in SIGNS:
        for sz in SIGNS:
            base = 17 + (3 if sz == 1 else 0) + (3 if dark and sx != sz else 0)
            for x in range(-2, 3):
                for z in range(-2, 3):
                    def tower(y, mat, **props):
                        b(9*sx+x, y, 9*sz+z, mat, **props)
                    r = max(abs(x), abs(z))
                    corner = abs(x) == abs(z) == 2
                    if r == 2:
                        for y in range(4, base+1):
                            if 8 <= y <= 10 and (x*sx == -2 and z == 0 or z*sz == -2 and x == 0):
                                continue
                            if corner:
                                mat = carving if y in (4, 8, base-4, base) else rib
                            elif y in (5, 7, 11, base-4, base):
                                mat = accent if y == base-4 else trim
                            elif x == 0 or z == 0:
                                mat = lamp if y in (6, 12) else stained
                            elif y > base-4:
                                continue
                            else:
                                mat = brick if y % 2 == 0 else ashlar
                            tower(y, mat)
                    else:
                        for y in (7, base-4, base):
                            tower(y, brick)
                    if corner:
                        tower(base+1, carving)
                        tower(base+2, lamp)
                        tower(base+3, rail)
                        tower(base+4, "end_rod")
                    elif r == 0:
                        tower(base-1, "iron_chain")
                        tower(base-2, lantern, hanging="true")
                    profile = (2, 2, 2, 1, 1, 1, 1, 0, 0) if dark else (2, 2, 1, 1, 0)
                    for offset, size in enumerate(profile, 1):
                        if r > size or corner:
                            continue
                        tower(base+offset, accent if r == size and abs(x) == abs(z) else roof)
                    if r == 0:
                        tower(base+len(profile)+1, lamp)
                        tower(base+len(profile)+2, rail)
                        tower(base+len(profile)+3, "end_rod")

    # Embed blind arcades on the upper curtain and split each belfry into
    # three bays with projecting cornices. Nothing narrows a ground-level lane.
    for side in SIGNS:
        for u in range(-6, 7):
            for x, z in ((side*10, u), (u, side*10)):
                if z == -10:
                    continue
                for y in range(8, 14):
                    if abs(u) % 4 == 2:
                        b(x, y, z, rib if y < 13 else carving)
                    elif y == 13:
                        b(x, y, z, trim)
                    elif y == 12:
                        b(x, y, z, lamp if u % 4 == 0 else brick)
                    elif y == 8:
                        b(x, y, z, rail)
                    elif y == 11 and u % 2:
                        b(x, y, z, accent)
                b(x, 14, z, cap if u % 2 else carving)
                if abs(u) == 2:
                    b(x, 15, z, lamp)
                    b(x, 16, z, rail)
        # A ceiling and framed lantern bays above the middle walk.
        for u in range(-6, 7):
            for x, z in ((side*5, u), (u, side*5)):
                b(x, 6, z, lamp if u % 3 == 0 else stained)
            for x, z in ((side*6, u), (u, side*6)):
                b(x, 6, z, rib if u % 3 == 0 else brick)
            for x, z in ((side*7, u), (u, side*7)):
                if abs(u) >= 2:
                    b(x, 5, z, stained if u % 2 else trim)
                b(x, 6, z, carving if u % 2 else accent)
        for u in (-4, -1, 1, 4):
            for x, z in ((side*4, u), (u, side*4)):
                b(x, 5, z, rib)
                b(x, 6, z, lamp)
                b(x, 7, z, cap)
    # Three standards above the side and rear approaches. A vertical rune in the
    # mantle glows at dusk; the split lower edge sits clear of the buttresses.
    for dx, dz in ((1, 0), (-1, 0), (0, 1)):
        for u in range(-2, 3):
            x, z = dx*11 - dz*u, dz*11 + dx*u
            b(x, 14, z, accent)
            for y in range(9 + (u == 0), 14):
                rune = (u == 0 and y == 12) or (abs(u) == 1 and y == 11)
                b(x, y, z, lamp if rune else ("black_wool" if dark else "cyan_wool"))
        for u in (-4, 4):
            x, z = dx*11 - dz*u, dz*11 + dx*u
            for y in range(1, 15):
                b(x, y, z, carving if y % 4 == 0 else lamp if y in (6, 13) else rib)
            b(x, 15, z, rail)
            b(x, 16, z, "end_rod")
    # A mirrored pair of flying ribs on each axis carries an open sky ring.
    for side in SIGNS:
        for radius in (4, 7):
            for u in range(1-radius, radius):
                for x, z in ((u, radius*side), (radius*side, u)):
                    if (x == 7 and abs(z) < 2) or (z == 4 and abs(x) < 2):
                        continue
                    b(x, 4, z, cap if u % 2 else carving)
                    if abs(u) == 2:
                        b(x, 5, z, lantern)
        for k in range(1, 8):
            for x, z in ((side*7, side*k), (side*k, side*7)):
                b(x, 13, z, trim)
                b(x, 14, z, accent if k % 3 == 1 else rib)
                for y in range(14-k, 14):
                    b(x, y, z, stained if k % 2 else brick)
                b(-x, 13, z, trim)
                b(-x, 14, z, accent if k % 3 == 1 else rib)
                for y in range(14-k, 14):
                    b(-x, y, z, stained if k % 2 else brick)
        for u in range(-6, 7):
            for x, z in ((side*7, u), (u, side*7)):
                b(x, 15, z, rail if u % 2 else cap)
                if not u:
                    for y in range(7, 13):
                        b(x, y, z, rib)
                    b(x, 16, z, lamp)

    # The front gate carries two mirrored horns or a gold solar wheel. Its dark face
    # is an iris with a slit pupil. The inner face is visible from the gallery.
    for x in range(-6, 7):
        for height in range(-5, 7):
            d = x*x + height*height
            y = 14+height
            if d <= 22:
                b(x, y, -10, stained if d < 15 else trim)
                if d >= 15:
                    b(x, y, -11, accent if d <= 18 else carving)
                elif dark and x == 0 or not dark and d < 5:
                    b(x, y, -11, lamp)
                elif abs(x) == abs(height) or not dark and x*height == 0:
                    b(x, y, -11, rib)
            if dark and abs(x) in (5, 6):
                b(x, y, -10, rib if abs(x) == 6 else lamp if height == 4 else ashlar)
        if abs(x) <= 4:
            b(x, 9, -10, trim)
            b(x, 8, -10, ashlar)
        if abs(x) in (2, 3):
            for y in range(1, 8):
                b(x, y, -11, rib if y < 6 else accent)
        if abs(x) < 2:
            for z in (-11, -10, -9):
                b(x, 6, z, trim)
            b(x, 5, -10, lamp if x == 0 else carving)
