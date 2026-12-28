package com.powers.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_SLAB;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LAPIS_BLOCK;
import static net.minecraft.world.level.block.Blocks.LIGHT;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.PALE_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_CALCITE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;

/** Three studies on the same crossroads. Compile them once, before any chunk is painted. */
final class LibraryCourt {
	static final int REACH = 13;
	private static final int[] SIGNS = {-1, 1};
	private static final Block TEAL = CUT_COPPER.waxed().oxidized();
	private static final Block LIGHT = PEARLESCENT_FROGLIGHT;
	private static final Block BEAM = STRIPPED_DARK_OAK_WOOD;
	private final Map<BlockPos, Block> tiles = new LinkedHashMap<>();

	private void put(int x, int y, int z, Block material) {
		tiles.put(new BlockPos(x, y, z), material);
	}

	private void post(int x, int bottom, int top, int z, Block material) {
		for (int y = bottom; y <= top; y++) put(x, y, z, material);
	}

	private List<MiddleworldLibrary.Tile> finish() {
		return tiles.entrySet().stream().map(e -> new MiddleworldLibrary.Tile(e.getKey(), e.getValue())).toList();
	}

	private LibraryCourt(Block inlay, Block floor) {
		// Continuous paths with inset glass over pale ice. Curved pools dissolve into
		// the paving at each corner, leaving the outer nine-block avenues untouched.
		for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
			int a = Math.max(Math.abs(x), Math.abs(z)), b = Math.min(Math.abs(x), Math.abs(z));
			if (a <= 8) {
				put(x, 0, z, b == 0 ? DARK_PRISMARINE : b == 1 ? SMOOTH_QUARTZ : a == 8
						? CHISELED_QUARTZ_BLOCK : a + b == 8 || b == 3 ? inlay : floor);
				continue;
			}
			if (b < 5) continue;
			int u = a - 9, v = b - 8;
			int d = 3*u*u + 2*v*v;
			if (d > 26) continue;
			if (d >= 16) put(x, 0, z, d == 18 ? inlay : SMOOTH_QUARTZ);
			else {
				put(x, -1, z, d == 5 ? SEA_LANTERN : PACKED_ICE);
				put(x, 0, z, STAINED_GLASS.lightBlue());
			}
		}
	}

	// Detached thresholds sit over the four ends of the aisles, clear of the
	// archivist's well and the uninterrupted central road at ground level.
	private void entrances(Block frame, Block trim, Block shade) {
		for (int s:SIGNS) for (int n=0;n<2;n++) {
			for (int u=-3;u<=3;u++) {
				int a=Math.abs(u), x=n==0?u:s*9,z=n==0?s*9:u;
				int h=8-a/2;
				if (a==2) {
					post(x,1,6,z,frame);
					put(x,1,z,TUFF_BRICKS);
					put(x,5,z,trim);
				}
				if (a<=2) {
					put(x,6,z,frame);
					put(x,7,z,a==0?LIGHT:trim);
				}
				int noseX=n==0?x:s*10,noseZ=n==0?s*10:z;
				put(noseX,h,noseZ,shade);
				put(noseX,h-1,noseZ,frame);
				if(a==2) {
					put(noseX,1,noseZ,trim);
					put(noseX,2,noseZ,LANTERN);
				} else if(a==0) put(noseX,h-2,noseZ,SEA_LANTERN);
				else if(a==3) {
					put(noseX,1,noseZ,MOSS_BLOCK);
					put(noseX,2,noseZ,FLOWERING_AZALEA);
				}
			}
		}
	}

	// Two deep book galleries face a vaulted reading aisle. The roof sign is an
	// illuminated folio with a gilt binding, uneven paper edges and a red ribbon.
	static List<MiddleworldLibrary.Tile> archive() {
		var c = new LibraryCourt(SPRUCE_PLANKS, STRIPPED_OAK_WOOD);
		for (int s : SIGNS) {
			for (int x = -9; x <= 9; x++) {
				int a = Math.abs(x);
				for (int z = 0; z <= 9; z++) {
					if (a <= 1 && z <= 1) continue;
					int h = 7 + (9-z)*2/3;
					Block skin = a == 9 || z == 9 ? DARK_OAK_PLANKS : a == 1 || a == 6 ? BEAM :
							z == 0 ? TEAL : a >= 3 && a <= 5 && z < 7 ? STAINED_GLASS.orange() : SPRUCE_PLANKS;
					c.put(x,h,s*z,skin);
					if (z == 9 || a == 9) c.put(x,h+1,s*z,DARK_OAK_SLAB);
					if (a == 7 || a == 2) c.put(x,h-1,s*z,z % 4 == 1 ? SEA_LANTERN : BEAM);
				}
				if (a < 2 || a > 8) continue;
				boolean timber = a == 2 || a == 5 || a == 8;
				for (int y=1; y<=7; y++) {
					c.put(x,y,8*s, timber || y == 4 ? BEAM : y == 1 ? TUFF_BRICKS : STAINED_GLASS.orange());
					c.put(x,y,7*s, timber ? SPRUCE_PLANKS : y == 4 || y == 7 ? DARK_OAK_PLANKS : BOOKSHELF);
				}
				if (!timber) c.put(x,1,6*s,DARK_OAK_SLAB);
			}
			for (int t : SIGNS) {
				for (int z=2; z<=7; z++) {
					int h = 7 + (9-z)*2/3;
					boolean rib = z==2 || z==7;
					c.post(8*t,1,h-1,z*s,rib ? BEAM : STAINED_GLASS.orange());
					c.put(8*t,1,z*s,TUFF_BRICKS);
					c.put(8*t,5,z*s,BEAM);
					if (!rib) {
						c.put(9*t,6,z*s,DARK_OAK_SLAB);
						c.put(7*t,2,z*s,BOOKSHELF);
						c.put(7*t,1,z*s,BOOKSHELF);
					}
				}
				c.post(2*t,1,10,3*s,BEAM);
				c.put(2*t,1,3*s,TUFF_BRICKS);
				c.put(2*t,8,3*s,GOLD_BLOCK);
				c.put(4*t,1,3*s,CARTOGRAPHY_TABLE);
				c.put(5*t,1,3*s,SPRUCE_PLANKS);
				c.put(5*t,2,3*s,LANTERN);
				c.put(4*t,1,4*s,SPRUCE_SLAB);
				c.post(7*t,1,3,11*s,BOOKSHELF);
				c.put(7*t,4,11*s,DARK_OAK_SLAB);
				c.put(6*t,1,11*s,DARK_OAK_PLANKS);
				c.put(6*t,2,11*s,LANTERN);
				c.put(8*t,1,11*s,SPRUCE_SLAB);
			}
			for (int z=0; z<=7; z++) {
				int h = 14 + new int[]{0,1,2,3,3,3,3,2}[z];
				c.put(3,h,s*z,BEAM);
				c.post(3,h+1,h+2,s*z,z==0 || z==7 ? GOLD_BLOCK : SMOOTH_SANDSTONE);
				c.put(3,h+3,s*z,z==0 ? LIGHT : SMOOTH_QUARTZ_SLAB);
				c.put(4,h,s*z,z==0 || z==7 ? GOLD_BLOCK : DARK_OAK_SLAB);
				if (z==5) c.post(4,h-2,h+2,s*z,s>0 ? RED_NETHER_BRICKS : GOLD_BLOCK);
			}
		}
		c.entrances(BEAM, SPRUCE_PLANKS, DARK_OAK_SLAB);
		return c.finish();
	}

	// Two paper workshops flank the north route. Deep eaves sweep upwards to
	// match the crescent above the garden. A quill rises from the eastern ink pot.
	static List<MiddleworldLibrary.Tile> scriptorium() {
		var c = new LibraryCourt(TEAL, PALE_OAK_PLANKS);
		for (int s : SIGNS) {
			for (int z=-9; z<=9; z++) {
				int a = Math.abs(z);
				for (int u=1; u<=9; u++) {
					int h=6+Math.max(0, 4-Math.abs(4-u)) + Math.max(0,a-6)/2 + (u==9 ? 1 : 0);
					Block skin = u==1 || u==9 || a==9 ? DARK_PRISMARINE : u==4 ? GOLD_BLOCK
							: u==3 || u==5 ? STAINED_GLASS.cyan() : TEAL;
					c.put(u*s,h,z,skin);
					if (u==4 || a==9 || u==9) c.put(u*s,h+1,z,PRISMARINE_BRICK_SLAB);
					if (a==2 || a==7) c.put(u*s,h-1,z,STRIPPED_CHERRY_WOOD);
				}
				if (a < 2 || a > 7) continue;
				c.post(8*s,1,6,z,a==2 || a==7 ? STRIPPED_CHERRY_WOOD : STAINED_GLASS.pink());
				c.put(8*s,1,z,CHERRY_PLANKS);
				c.put(8*s,6,z,DARK_PRISMARINE);
				if (a>=3 && a<=6) {
					c.put(7*s,1,z,BOOKSHELF);
					c.put(7*s,2,z,a==4 ? CARTOGRAPHY_TABLE : BOOKSHELF);
				}
			}
			for (int t : SIGNS) {
				for (int x : new int[]{2,7}) for (int z : new int[]{2,7}) {
					c.post(s*x,1,7,t*z,STRIPPED_CHERRY_WOOD);
					c.put(s*x,1,t*z,DARK_PRISMARINE);
					c.put(s*x,6,t*z,GOLD_BLOCK);
				}
				for (int x=3; x<=6; x++) {
					c.put(x*s,6,t*7,DARK_PRISMARINE);
					c.put(x*s,5,t*7,x==3 || x==6 ? LIGHT : STAINED_GLASS.pink());
					c.put(x*s,1,t*3,x==4 ? CARTOGRAPHY_TABLE : PALE_OAK_PLANKS);
					if (x!=4) c.put(x*s,2,t*3,x==6 ? LANTERN : CARPET.white());
				}
				c.put(4*s,1,4*t,CHERRY_SLAB);
				c.put(6*s,1,10*t,MOSS_BLOCK);
				c.put(6*s,2,10*t,FLOWERING_AZALEA);
				c.put(7*s,1,10*t,CHERRY_SLAB);
				c.put(8*s,1,10*t,CHERRY_PLANKS);
				c.put(8*s,2,10*t,LANTERN);
			}
		}
		for (int x=3;x<=5;x++) for (int z=2;z<=4;z++) {
			c.post(x,10,12,z,DARK_PRISMARINE);
			c.put(x,13,z,x==4 && z==3 ? BLACKSTONE : TEAL);
		}
		for (int h=0;h<=11;h++) {
			int x = 4 + h/2;
			int fringe = new int[]{0,0,0,1,2,2,2,2,1,1,1,0}[h];
			for (int u=-fringe; u<=fringe; u++) {
				if (u==-2 && h==6 || u==1 && h==9) continue;
				c.put(x+u,14+h,3,u==0 ? GOLD_BLOCK : u>0 ? CALCITE : LIGHT);
			}
			if (h>=3 && h<=10) c.put(x,14+h,4,SMOOTH_QUARTZ);
		}
		c.entrances(STRIPPED_CHERRY_WOOD, DARK_PRISMARINE, PRISMARINE_BRICK_SLAB);
		return c.finish();
	}

	// A round reading room opens onto a brass armillary. The hoops cross at
	// different inclinations and the star hangs off-axis, clear of the Archivist.
	static List<MiddleworldLibrary.Tile> observatory() {
		var c = new LibraryCourt(LAPIS_BLOCK, POLISHED_CALCITE_BRICKS);
		for (int x=-9;x<=9;x++) for (int z=-9;z<=9;z++) {
			int r = (int)Math.round(Math.hypot(x,z));
			int a = Math.min(Math.abs(x),Math.abs(z));
			if (r<2 || r>9) continue;
			if (r==8 && a>1) {
				boolean pier = a==2 || a==5;
				c.post(x,1,7,z,pier ? QUARTZ_PILLAR : STAINED_GLASS.blue());
				c.put(x,1,z,DEEPSLATE_TILES);
				c.put(x,6,z,pier ? SEA_LANTERN : LAPIS_BLOCK);
			}
			if (r==7 && a>2) c.post(x,1,2,z,BOOKSHELF);
			if (r>=7) {
				c.put(x,8,z,r==8 ? GOLD_BLOCK : DEEPSLATE_TILES);
				c.put(x,9,z,r==9 ? DEEPSLATE_TILE_SLAB : a==1 ? LIGHT : DARK_PRISMARINE);
			} else {
				int h=9+(7-r)/2;
				c.put(x,h,z,a==0 || Math.abs(x)==Math.abs(z) ? TEAL : STAINED_GLASS.lightBlue());
				if (r==2) c.put(x,h+1,z,GOLD_BLOCK);
			}
		}
		for (int s : SIGNS) for (int t : SIGNS) {
			c.post(3*s,1,9,3*t,QUARTZ_PILLAR);
			c.put(3*s,1,3*t,LAPIS_BLOCK);
			c.put(3*s,8,3*t,GOLD_BLOCK);
			c.put(3*s,1,4*t,CARTOGRAPHY_TABLE);
			c.put(4*s,1,4*t,DEEPSLATE_TILE_SLAB);
			c.post(10*s,1,2,7*t,CHISELED_QUARTZ_BLOCK);
			c.put(10*s,3,7*t,LAPIS_BLOCK);
			c.put(10*s,4,7*t,END_ROD);
			c.put(10*s,1,8*t,SMOOTH_QUARTZ_SLAB);
			c.put(10*s,1,6*t,SMOOTH_QUARTZ_SLAB);
		}
		for (int i=0;i<144;i++) {
			double angle = i*Math.TAU/144;
			int x=(int)Math.round(8*Math.cos(angle)), u=(int)Math.round(8*Math.sin(angle));
			c.put(x,19+u,2+x/3,i%18==0 ? LIGHT : GOLD_BLOCK);
			c.put(2-u/3,19+x,u,TEAL);
			c.put(x,19+(x-u)/3,u,i%18==0 ? SEA_LANTERN : DARK_PRISMARINE);
		}
		for (int j=-3;j<=3;j++) {
			c.put(2,19+j,2,Math.abs(j)==3 ? GOLD_BLOCK : LIGHT);
			c.put(2,19,2+j,Math.abs(j)==3 ? GOLD_BLOCK : LIGHT);
			c.put(2+j,19,2,Math.abs(j)==3 ? GOLD_BLOCK : LIGHT);
		}
		c.entrances(QUARTZ_PILLAR, LAPIS_BLOCK, DEEPSLATE_TILE_SLAB);
		return c.finish();
	}
}
