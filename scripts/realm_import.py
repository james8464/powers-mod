"""Convert the pinned Overcast Community maps into chunk-indexed POWERS districts.

Run with Python 3.11+, nbtlib 2.0.4 and numpy. SOURCE holds the primary map
directories in the CommunityMaps tree (no script, template, player, tile or
entity tag is read as game content). Coordinates are relative to a road floor.
See src/main/resources/monuments/CREDITS.md for sources and terms.
"""
import argparse
import gzip
import io
import json
from pathlib import Path
import struct
import zlib

import nbtlib
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/monuments'
# path, anchor (X, floor, Z), inclusive bounds (x1,x2,z1,z2), realm, gate, road length
SITES = (
    ('touchdown/chess_cathedral', (0, 1, 0), (-59, 59, -94, 94), 'light', 'north', 48),
    ('dtcm/sanctum_veil', (0, 40, 0), (-156, 155, -76, 79), 'dark', 'north', 62),
    ('koth/nordic_village', (-20, 21, 32), (-58, 58, -55, 52), 'between', 'north', 64),
    ('dtcm/medieval_village', (4, 10, 17), (-38, 20, -61, 61), 'light', 'west', 41),
    ('other/bedwars/bodiam_castle', (0, 29, 0), (-105, 105, -105, 105), 'dark', 'west', 80),
    ('dtcm/osoi', (14, 28, 1), (-101, 101, -122, 122), 'between', 'west', 91),
    ('ctf/tuscany_hills', (1260, 201, 774), (-233, 232, -180, 180), 'light', 'east', 82),
    ('ctw/kingdom', (0, 11, 0), (-124, 124, -227, 227), 'dark', 'east', 96),
    ('ctw/sanctum_wasser', (-36, 7, 130), (-139, 139, -146, 146), 'between', 'east', 98),
    ('ctw/dragons_hearth', (0, 100, 368), (-128, 128, -367, 367), 'dark', 'south', 174),
)
WOODS = 'oak spruce birch jungle acacia dark_oak'.split()
COLOURS = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
# Wall, cornice, stained glass, relief, light, second accent.
PALETTE = {
    'light': ('quartz_bricks', 'smooth_quartz', 'light_blue', 'chiseled_quartz_block', 'sea_lantern', 'cut_sandstone'),
    'dark': ('deepslate_bricks', 'polished_blackstone', 'gray', 'chiseled_polished_blackstone', 'pearlescent_froglight', 'polished_basalt'),
    'between': ('stone_bricks', 'smooth_quartz', 'cyan', 'chiseled_stone_bricks', 'sea_lantern', 'oxidized_copper'),
}
STAIRS = {53:'oak', 67:'cobblestone', 108:'brick', 109:'stone_brick', 114:'nether_brick', 128:'sandstone',
          134:'spruce', 135:'birch', 136:'jungle', 156:'quartz', 163:'acacia', 164:'dark_oak', 180:'red_sandstone'}
FENCES = {85:'oak_fence', 113:'nether_brick_fence', 188:'spruce_fence', 189:'birch_fence',
          191:'dark_oak_fence', 192:'acacia_fence', 101:'iron_bars', 102:'glass_pane'}
COLOURED = {35:'wool', 95:'stained_glass', 159:'terracotta', 160:'stained_glass_pane', 171:'carpet'}
# Exact decorative replacements for otherwise dynamic or unsafe blocks.
SAFE = {2:'grass_block', 3:'dirt', 8:'blue_stained_glass', 9:'light_blue_stained_glass',
        11:'shroomlight', 12:'sandstone', 13:'andesite', 14:'tuff', 15:'tuff', 16:'polished_andesite',
        20:'glass', 21:'polished_andesite', 22:'blue_glazed_terracotta', 23:'chiseled_stone_bricks',
        24:'sandstone', 25:'dark_oak_planks', 26:'red_carpet', 30:'cobweb', 32:'dead_bush',
        37:'dandelion', 39:'brown_mushroom', 40:'red_mushroom', 41:'yellow_terracotta', 42:'light_gray_concrete',
        45:'bricks', 47:'bookshelf', 48:'mossy_cobblestone', 49:'obsidian', 51:'shroomlight', 52:'iron_bars',
        54:'chiseled_bookshelf', 56:'tuff', 58:'crafting_table', 59:'wheat[age=7]', 60:'farmland[moisture=7]',
        61:'chiseled_stone_bricks', 73:'chiseled_deepslate', 79:'packed_ice', 80:'snow_block',
        82:'clay', 83:'bamboo_mosaic', 84:'dark_oak_planks', 86:'pumpkin', 87:'nether_bricks',
        88:'brown_terracotta', 91:'jack_o_lantern', 92:'white_carpet', 97:'stone_bricks',
        99:'brown_mushroom_block', 100:'red_mushroom_block', 103:'melon', 110:'moss_block',
        112:'nether_bricks', 116:'chiseled_bookshelf', 118:'cauldron', 120:'chiseled_deepslate',
        121:'end_stone_bricks', 123:'ochre_froglight', 124:'ochre_froglight', 129:'tuff', 130:'chiseled_deepslate',
        133:'green_terracotta', 138:'sea_lantern', 145:'polished_deepslate', 146:'dark_oak_planks',
        151:'smooth_stone_slab', 152:'red_terracotta', 153:'quartz_bricks', 154:'cauldron',
        165:'lime_stained_glass', 170:'hay_block', 172:'terracotta', 173:'black_concrete',
        174:'packed_ice', 179:'red_sandstone', 181:'red_sandstone', 251:'white_concrete'}


def material(block, meta, realm, site):
    wall, trim, glass, relief, lamp, accent = PALETTE[realm]
    dark = realm == 'dark'
    if block == 1:
        if dark:
            return ('deepslate','tuff','polished_tuff','andesite','polished_andesite','basalt','polished_basalt')[meta]
        return ('stone','granite','polished_granite','diorite','polished_diorite','andesite','polished_andesite')[meta]
    if block in (5, 125): return WOODS[meta] + '_planks'
    if block == 4: return 'cobbled_deepslate' if dark else 'cobblestone'
    if block in (17, 162):
        wood = WOODS[(4 if block == 162 else 0) + (meta & 3)]
        return wood + ('_wood' if meta >= 12 else f'_log[axis={"yxz"[meta >> 2]}]')
    if block in (18, 161):
        wood = WOODS[(4 if block == 161 else 0) + (meta & 3)]
        return ('dark_oak' if dark else wood) + '_leaves[persistent=true]'
    if block == 31: return 'fern' if meta == 2 else 'short_grass'
    if block == 38: return 'poppy blue_orchid allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy'.split()[meta]
    if block in (43, 44, 126, 182):
        if block == 43:
            return ('smooth_stone', 'sandstone', 'oak_planks', 'cobblestone', 'bricks', wall, 'nether_bricks', 'quartz_block')[meta & 7]
        kind = ('smooth_stone', 'sandstone', 'oak', 'cobblestone', 'brick', 'stone_brick', 'nether_brick', 'quartz')[meta & 7]
        if block == 126: kind = WOODS[meta & 7]
        if block == 182: kind = 'red_sandstone'
        if dark and kind == 'stone_brick': kind = 'deepslate_brick'
        return f'{kind}_slab[type={"top" if meta & 8 else "bottom"}]'
    if block in (50,75,76):
        if meta == 5: return 'soul_torch' if dark else 'torch'
        return ('soul_' if dark else '') + f'wall_torch[facing={("east","west","south","north")[meta-1]}]'
    if block in STAIRS:
        kind = STAIRS[block]
        if kind == 'stone_brick':
            kind = {'light':'quartz', 'dark':'deepslate_brick', 'between':kind}[realm]
        return f'{kind}_stairs[facing={("east","west","south","north")[meta&3]},half={"top" if meta & 4 else "bottom"}]'
    if block == 65: return f'ladder[facing={("north","south","west","east")[meta-2]}]'
    if block == 78: return f'snow[layers={meta+1}]'
    if block == 98: return (wall, 'mossy_stone_bricks', 'cracked_deepslate_bricks' if dark else 'cracked_stone_bricks', relief)[meta]
    if block == 155: return ('quartz_block', 'chiseled_quartz_block', 'quartz_pillar', 'quartz_pillar[axis=x]', 'quartz_pillar[axis=z]')[meta]
    if block in (89,169): return lamp
    if block in (96,167):
        return f'{"dark_oak" if dark else "oak"}_trapdoor[facing={("north","south","west","east")[meta&3]},open={str(bool(meta&4)).lower()},half={"top" if meta&8 else "bottom"}]'
    if block in (107,183,186):
        return f'{ {107:"oak",183:"spruce",186:"dark_oak"}[block]}_fence_gate[facing={("south","west","north","east")[meta&3]},open=true]'
    if block in FENCES: return FENCES[block]
    if block == 139: return 'polished_blackstone_wall' if dark else 'cobblestone_wall'
    if block == 168: return ('prismarine', 'prismarine_bricks', 'dark_prismarine')[meta]
    if block in COLOURED:
        colour = COLOURS[meta]
        if site == 'chess_cathedral':
            if block == 159: return {15:'polished_diorite',9:'dark_prismarine',12:accent,7:trim}.get(meta, wall)
            if block in (95,160): colour = {0:'white',4:'yellow',1:'orange'}.get(meta, glass)
        if site == 'dragons_hearth' and block == 159:
            return {9:'deepslate',8:'tuff',14:'red_nether_bricks',11:'blackstone',6:'red_terracotta',3:'polished_basalt',
                    15:'polished_blackstone',7:'deepslate_tiles'}.get(meta, 'gray_terracotta')
        if block == 159 and dark and meta in (9,11,14): return 'black_terracotta' if meta==11 else 'gray_terracotta'
        if block in (95,160) and dark: colour = 'red' if meta in (1, 4, 11, 14) else 'gray'
        elif meta in (11,14):
            colour = {'light':('cyan','yellow'),'dark':('black','red'),'between':('cyan','white')}[realm][meta==14]
        return colour + '_' + COLOURED[block]
    if block == 106:
        if not meta: return 'vine[up=true]'
        return 'vine[' + ','.join(f'{side}=true' for i,side in enumerate(('south','west','north','east')) if meta & (1<<i)) + ']'
    if block == 19: return 'moss_block'
    if block in (8,9) and dark: return 'black_stained_glass'
    if block == 54 or block == 116: return 'bookshelf'
    return SAFE.get(block)


def read_world(folder):
    """Read only terrain from original Anvil chunks, using numeric pre-flattening IDs."""
    rows = []
    for path in sorted((folder / 'region').glob('*.mca')):
        data = path.read_bytes()
        for off in range(0, 4096, 4):
            start = int.from_bytes(data[off:off+3], 'big') * 4096
            if not start: continue
            end = start + 4 + int.from_bytes(data[start:start+4], 'big')
            if data[start+4] != 2: raise ValueError(path)
            level = nbtlib.File.parse(io.BytesIO(zlib.decompress(data[start+5:end])))['Level']
            for section in level.get('Sections', []):
                if 'Blocks' not in section: continue
                ids = np.asarray(section['Blocks']).view('u1')
                bits = np.asarray(section['Data']).view('u1')
                idx, = np.nonzero(ids)
                if not idx.size: continue
                meta = (bits[idx//2] >> (4 * (idx%2))) & 15
                rows.append(np.column_stack((idx%16 + int(level['xPos'])*16, idx//256 + int(section['Y'])*16,
                                              (idx//16)%16 + int(level['zPos'])*16, ids[idx], meta)).astype('i2'))
    return np.concatenate(rows)


def approach(grid, lo, palette, realm, site, edge, length):
    """Lay a nine-block ceremonial avenue and cut a lit vault through each occluding ridge."""
    wall, trim, glass, relief, lamp, accent = PALETTE[realm]
    road = {'light':'polished_diorite','dark':'deepslate_tiles','between':'polished_andesite'}[realm]
    dx, dy, dz = lo
    sx, sy, sz = grid.shape

    def coords(depth, y, lateral):
        u = lateral + 8
        if edge == 'north': return u-dx, y-dy, depth
        if edge == 'south': return u-dx, y-dy, sz-1-depth
        if edge == 'east': return sx-1-depth, y-dy, u-dz
        return depth, y-dy, u-dz

    # The central nave and the half-sunken gatehouses need tall thresholds.
    for i in range(length+1):
        for j in range(-4,5):
            a = abs(j)
            height = 7 if a < 3 else 6 if a == 3 else 4
            for y in range(1,height+1): grid[coords(i,y,j)] = 0
            if grid[coords(i,height+1,j)]:
                grid[coords(i,height+1,j)] = palette(lamp if a == 0 and i%6 == 0 else wall)
            if a == 4 and grid[coords(i,height+1,j)]:
                for y in range(1,height+1):
                    grid[coords(i,y,j)] = palette(relief if i%4==0 else wall)
            floor = trim if a in (1,4) else accent if a==3 else road
            if a==0 and i%8 in (0,1): floor=lamp
            grid[coords(i,0,j)] = palette(floor)
            if not grid[coords(i,-1,j)]: grid[coords(i,-1,j)] = palette(wall)
            if a == 4 and 1 <= i < length-3:
                grid[coords(i,1,j)] = palette(trim)
                if i%8 == 4:
                    for y,b in enumerate((relief,lamp,accent),2): grid[coords(i,y,j)] = palette(b)
            if a in (3,4) and i%16 in (5,6,7):
                for y in range(-2,-min(10,-dy),-1):
                    if grid[coords(i,y,j)]: break
                    grid[coords(i,y,j)] = palette(trim if y%3 else accent)
        # Alternating lantern vaults frame the road even where the original map had void.
        if i%32 in (5,6) and i < length-10:
            for j in range(-4,5):
                a = abs(j)
                h = (10,10,9,8,7)[a]
                if a==4:
                    for y in range(2,h): grid[coords(i,y,j)] = palette(lamp if y==4 else trim)
                for y in (h,h+1): grid[coords(i,y,j)] = palette( lamp if y==h and not a else relief if a==3 else accent)
    # Join the high islands beyond the causeway, keeping a parapet along the open ends.
    if site in ('osoi', 'medieval_village'):
        left, right = (-33,18) if site=='osoi' else (-32,17)
        for lateral in range(left,right+1):
            for delta in range(-6,1):
                x,y,z=coords(length+delta,0,lateral)
                rim=delta in (-6,0)
                floor=trim if rim else lamp if delta==-3 and lateral%5==0 else road
                grid[x,y-1:y+1,z]=[palette(wall),palette(floor)]
                grid[x,y+1:y+6,z]=0
                if rim and abs(lateral)>3 and left+2<lateral<right-2:
                    grid[x,y+1,z]=palette(relief)
                    if lateral%7==0:
                        grid[x,y+2:y+4,z]=[palette(lamp),palette(trim)]
    if site=='sanctum_veil':
        for j in range(-4,5):
            grid[coords(length+1,-1,j)]=palette(trim)
    return [int(v+b) for v,b in zip(coords(2,1,0),lo)]


def emit(target, grid, lo, names):
    """One gzip payload per occupied chunk. No cross-chunk references or deferred edits."""
    dx,dy,dz = lo
    chunks = 0
    count = 0
    with target.open('wb') as stream:
        stream.write(struct.pack('>i',len(names)))
        for name in names:
            raw = ('minecraft:'+name).encode('utf8')
            stream.write(struct.pack('>H',len(raw))+raw)
        here = stream.tell()
        stream.write(bytes(4))
        for cx in range(dx//16,(dx+grid.shape[0]-1)//16+1):
            for cz in range(dz//16,(dz+grid.shape[2]-1)//16+1):
                x,z = cx*16-dx, cz*16-dz
                start_x, start_z = max(0,x),max(0,z)
                section=grid[start_x:x+16,:,start_z:z+16]
                a,b,c=np.nonzero(section)
                if not len(a): continue
                records=np.empty(len(a),dtype=[('xz','u1'),('y','>i2'),('index','>u2')])
                records['xz']=(a+start_x-x)*16+(c+start_z-z)
                records['y']=b+dy
                records['index']=section[a,b,c]-1
                payload=gzip.compress(records.tobytes(),compresslevel=4,mtime=0)
                stream.write(struct.pack('>iii',cx,cz,len(payload))+payload)
                chunks+=1
                count+=len(a)
        stream.seek(here)
        stream.write(struct.pack('>i',chunks))
    return chunks, count


def generate(source, out, info):
    path, anchor, bounds, realm, edge, length = info
    site=Path(path).name
    b=read_world(source/path)
    b[:,:3]-=anchor
    x,y,z,n,d=b.T
    xmin,xmax,zmin,zmax=bounds
    valid=(x>=xmin)&(x<=xmax)&(z>=zmin)&(z<=zmax)
    if site=='kingdom': valid &= y<=57
    if site=='nordic_village': valid &= y<=75
    solid=site in ('sanctum_veil','tuscany_hills')
    if solid: valid &= (y>=-7)
    ymin=min(-10,int(y[valid].min())); ymax=int(y[valid].max())
    lo=(xmin,ymin,zmin)
    grid=np.zeros((xmax-xmin+1,ymax-ymin+1,zmax-zmin+1),dtype='u2')
    names={}
    def palette(name):
        return names.setdefault(name,len(names)+1) if name else 0
    table=np.zeros(4096,dtype='u2')
    encoded=n*16+d
    for code in np.unique(encoded[valid]):
        table[code]=palette(material(int(code)//16,int(code)%16,realm,site))
    translated=table[encoded]
    valid &= translated!=0
    grid[x[valid]-xmin,y[valid]-ymin,z[valid]-zmin]=translated[valid]
    if solid:
        # Where the source's irregular terrain ends, grow a sloping grass verge to the boundary.
        filled=grid[:, -7-ymin:, :].any(axis=1)
        xx,zz=np.indices(filled.shape)
        undulation=(np.sin(xx*.135)+np.cos(zz*.153))*.95
        for h in range(-7,2):
            layer=grid[:,h-ymin,:]
            layer[~filled&(h<=undulation)]=palette('dirt')
            layer[~filled&(h==np.floor(undulation))]=palette('grass_block')
        for h in range(-7,0):
            layer=grid[:,h-ymin,:]
            layer[(layer==0)&grid[:,h-ymin+1:,:].any(axis=1)]=palette('stone' if h<-2 else 'dirt')
    arrival=approach(grid,lo,palette,realm,site,edge,length)
    # Emissive rose-window panes and patterned light wells remain legible under a black sky.
    if realm=='dark':
        for name, index in list(names.items()):
            if name.endswith('stained_glass') and name!='black_stained_glass':
                a,b,c=np.nonzero(grid==index)
                mask=((a+c+2*b)%9==0)
                grid[a[mask],b[mask],c[mask]]=palette('pearlescent_froglight')
    # Neighbour updates are deliberately disabled at generation time, so prejoin panes and rails.
    relink={idx:name for name,idx in names.items() if name.endswith(('_pane','_wall','_fence')) or name=='iron_bars'}
    if relink:
        table=np.zeros(len(names)+1,dtype=bool)
        table[list(relink)]=True
        a,b,c=np.nonzero(table[grid])
        old=grid[a,b,c]
        mask=np.zeros(len(a),dtype='u1')
        for i,(di,dj) in enumerate(((0,-1),(1,0),(0,1),(-1,0))):
            px,pz=a+di,c+dj
            ok=(px>=0)&(px<grid.shape[0])&(pz>=0)&(pz<grid.shape[2])
            mask[ok]|=(grid[px[ok],b[ok],pz[ok]]>0).astype('u1')<<i
        for idx in sorted(relink):
            name=relink[idx]
            for m in np.unique(mask[old==idx]):
                if not m: continue
                arms=','.join(f'{d}={"low" if name.endswith("_wall") else "true"}'
                              for i,d in enumerate(('north','east','south','west')) if m&(1<<i))
                use=(old==idx)&(mask==m)
                grid[a[use],b[use],c[use]]=palette(f'{name}[{arms}]')
    chunks,count=emit(out/(site+'.bin'), grid,lo,names)
    print(f'{site} {chunks} chunks, {count:,} blocks, {len(names)} states',flush=True)
    ix,iy,iz=arrival
    vx,vz,yaw={'north':(0,1,0),'south':(0,-1,180),'west':(1,0,-90),'east':(-1,0,90)}[edge]
    depth=min(length-6,30)
    view=[ix+vx*depth,iy+2,iz+vz*depth,yaw,-18]
    return dict(min=[xmin,ymin,zmin],max=[xmax,ymax,zmax],blocks=count,chunks=chunks,arrival=arrival,
                gate=edge,solid=solid,view=view)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source',type=Path)
    parser.add_argument('--out',type=Path,default=ASSETS)
    args=parser.parse_args()
    args.out.mkdir(parents=True,exist_ok=True)
    results={Path(s[0]).name: generate(args.source,args.out,s) for s in SITES}
    (args.out/'extents.json').write_text(json.dumps(results,indent=2)+'\n')


if __name__=='__main__': main()
