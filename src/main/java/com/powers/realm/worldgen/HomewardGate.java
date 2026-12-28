package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Seven measured WorldEdit models share only an opening and the return pad.
 * Carve the reveal on both sides of the obsidian. The live portal is inserted last. */
final class HomewardGate {
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block METAL=Blocks.CUT_COPPER.waxed().exposed();
	private static final int[] HANDS={-1,1};
	private static final String[] NAMES={"firewatch","caravan","dawnsong","greenarch","breakers","moonrise","irisbower"};
	private static final byte[][] SECTIONS=new byte[NAMES.length][];
	static {
		for (int i=0;i<NAMES.length;i++) {
			// The green gate grows through the lamp slots. Its timberwork takes both colours out of the palette.
			if (i==3) {
				var leaves=StoneAtlas.read(NAMES[i],19,27,9,"air","tuff_bricks","stone_bricks","dark_oak_wood[axis=y]",
						"cut_copper","deepslate_tiles");
				for (int j=0;j<leaves.length;j++) if (leaves[j]>=4) leaves[j]+=2;
				SECTIONS[i]=leaves;
				continue;
			}
			SECTIONS[i]=StoneAtlas.read(NAMES[i],19,27,9,"air","tuff_bricks","stone_bricks","dark_oak_wood[axis=y]",
					"sea_lantern","cyan_stained_glass","cut_copper","deepslate_tiles");
		}
	}

	private HomewardGate() {}

	static void build(KingdomCanvas c,int x,int z) {
		var p=new KingdomLot(c,x,z,0);
		var model=SECTIONS[c.index];
		Block[] palette={Blocks.AIR,c.base,c.wall,c.index==5?Blocks.POLISHED_BLACKSTONE:OAK,
				c.lamp,c.glass,c.index==4?Blocks.PRISMARINE_BRICKS:METAL,c.roof};
		for (int i=Math.max(c.minX-x,-9);i<=Math.min(c.minX+15-x,9);i++) {
			for (int j=Math.max(c.minZ-z,-4);j<=Math.min(c.minZ+15-z,4);j++) {
				for (int h=0;h<27;h++) {
					int b=model[(h*9+j+4)*19+i+9];
					if (b!=0) p.put(i,h+1,j,palette[b]);
				}
			}
		}
		for (int u=-5;u<=5;u++) for (int v=-5;v<=5;v++) {
			int r=u*u+v*v;
			if (r>25) continue;
			p.put(u,0,v,r==0 ? Blocks.LODESTONE:r<=2?c.lamp:
					r>=20?c.base:Math.abs(u)==Math.abs(v)?METAL:r>=13?c.accent:Blocks.SMOOTH_STONE);
		}
		for (int i=0;i<2;i++) face(p.at(0,0,i*2));
		switch (c.index) {
			case 0 -> pennant(p);
			case 1 -> caravan(p);
			case 2 -> bell(p);
			case 3 -> canopy(p);
			case 4 -> rig(p);
			case 5 -> eclipse(p);
			case 6 -> petals(p);
		}
	}

	private static void face(KingdomLot p) {
		for (int s:HANDS) {
			for (int x=5;x<=8;x++) {
				p.stair(x*s,1,4,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
				p.put(x*s,4,4,Blocks.POLISHED_TUFF_SLAB);
				p.corbel(x*s,9,3,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			}
			p.box(5*s,2,4,5*s,3,4,Blocks.CHISELED_TUFF_BRICKS);
			p.box(5*s,4,4,5*s,8,4,p.c.trim);
			p.put(5*s,5,4,Blocks.CHISELED_COPPER.waxed().exposed());
			p.corbel(5*s,9,4,p.tiles(),Direction.NORTH);
			p.box(6*s,5,3,6*s,8,3,p.c.glass);
			p.box(6*s,5,2,6*s,8,2,p.c.lamp);
			p.put(6*s,9,4,Blocks.DARK_OAK_SLAB);
			p.stair(6*s,10,4,p.tiles(),Direction.NORTH);
			p.box(s*5,10,3,s*5,11,3,p.c.roof);
			p.box(7*s,4,4,7*s,5,4,p.c.trim);
			p.stair(7*s,6,4,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
			p.box(8*s,5,2,8*s,9,2,p.c.base);
			p.box(8*s,7,3,8*s,10,3,OAK);
			p.put(8*s,8,4,Blocks.CHISELED_COPPER.waxed().exposed());
			p.box(7*s,10,3,7*s,10,4,OAK);
			p.put(7*s,9,4,Blocks.IRON_CHAIN);
			p.hanging(7*s,8,4);
			for (int x=1;x<=4;x++) {
				int y=14-x;
				p.corbel(x*s,y,3,p.tiles(),s<0?Direction.WEST:Direction.EAST);
				p.put(x*s,y+2,3,p.c.trim);
				p.stair(x*s,y+3,3,p.tiles(),s<0?Direction.EAST:Direction.WEST);
			}
		}
		p.box(-1,14,3,1,15,3,p.c.base);
		p.put(0,14,3,p.c.lamp);
		p.put(0,14,4,p.c.glass);
	}

	private static void pennant(KingdomLot p) {
		p.box(6,24,0,6,29,0,OAK);
		p.box(3,27,0,5,29,0,Blocks.WOOL.red());
		p.box(1,26,0,2,28,0,Blocks.WOOL.red());
		p.put(3,28,0,Blocks.WOOL.yellow());
		p.put(6,30,0,Blocks.GOLD_BLOCK);
		for (int s:HANDS) {
			int h=15+s*2;
			p.box(s*6,11,-2,s*6,h-1,2,p.c.lamp);
			for (int i:HANDS) p.box(s*6,11,i*3,s*6,h-1,i*3,p.c.glass);
			p.put(-6,21,0,Blocks.RED_NETHER_BRICK_WALL);
		}
	}

	private static void caravan(KingdomLot p) {
		p.box(0,15,0,0,17,0,Blocks.IRON_CHAIN);
		p.put(0,14,0,Blocks.OCHRE_FROGLIGHT);
		for (int x=-4;x<=4;x++) {
			p.put(x,17,-3,Blocks.CUT_COPPER.waxed().weathered());
			p.put(x,18,-3,Blocks.SMOOTH_SANDSTONE_SLAB);
		}
		for (int s:HANDS) {
			p.box(s*6,11,-2,s*6,13,2,Blocks.CUT_RED_SANDSTONE);
			p.put(s*6,18,0,Blocks.CHISELED_COPPER.waxed().exposed());
		}
		p.put(0,26,0,Blocks.END_ROD);
	}

	private static void bell(KingdomLot p) {
		p.box(-2,17,-3,2,20,3,Blocks.AIR);
		p.box(0,20,0,0,21,0,OAK);
		p.box(-1,18,0,1,19,0,Blocks.GOLD_BLOCK);
		p.put(0,17,0,Blocks.POLISHED_BLACKSTONE);
		for (int s:HANDS) {
			p.stair(s*2,18,0,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),s<0?Direction.EAST:Direction.WEST);
			p.box(6*s,11,-2,6*s,13,2,Blocks.OCHRE_FROGLIGHT);
			p.box(6*s,11,-3,6*s,13,-3,Blocks.STAINED_GLASS.yellow());
		}
		p.put(0,27,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}

	private static void canopy(KingdomLot p) {
		for (int s:HANDS) {
			p.line(s*7,8,-2,s*9,15,1,Blocks.OAK_WOOD);
			p.line(s*9,15,1,s*5,20,2,Blocks.OAK_WOOD);
			for (int x=4;x<=9;x++) {
				int top=21-Math.abs(x-6)-(s==1?1:0);
				p.box(s*x,top-3,-2,s*x,top,2,Blocks.AZALEA_LEAVES);
				p.put(s*x,top-2,-3,x%3==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.OAK_LEAVES);
				if (x%3==1) p.box(s*x,top-5,-3,s*x,top-3,-3,Blocks.OAK_LEAVES);
			}
		}
	}

	private static void rig(KingdomLot p) {
		for (int s:HANDS) {
			p.box(6*s,22,0,6*s,24,0,Blocks.DARK_PRISMARINE);
			p.box(6*s,11,-2,6*s,14,2,Blocks.PRISMARINE_BRICKS);
			p.box(6*s,11,-3,6*s,14,-3,Blocks.SEA_LANTERN);
			p.box(6*s,11,-4,6*s,14,-4,Blocks.STAINED_GLASS.lightBlue());
		}
		p.box(0,18,0,0,26,0,OAK);
		for (int y=19;y<=24;y++) {
			p.box(1,y,0,1+(24-y)*2/3,y,0,Blocks.WOOL.white());
			if (y<23) p.box(-1,y,0,-1-(22-y)/2,y,0,Blocks.WOOL.lightBlue());
		}
		p.box(0,26,0,3,26,0,Blocks.WOOL.blue());
	}

	private static void eclipse(KingdomLot p) {
		p.box(0,19,0,0,21,0,Blocks.IRON_CHAIN);
		p.put(0,18,0,Blocks.SEA_LANTERN);
		for (int s:HANDS) {
			int top=24+2*s;
			p.box(s*6,top+1,0,s*6,top+2,0,Blocks.DEEPSLATE_BRICK_WALL);
			p.put(s*6,top+3,0,Blocks.END_ROD);
			p.box(s*6,11,-2,s*6,13,2,Blocks.CHISELED_DEEPSLATE);
		}
	}

	private static void petals(KingdomLot p) {
		for (int s:HANDS) {
			p.box(6*s,11,-2,6*s,17,2,Blocks.STRIPPED_CHERRY_WOOD);
			p.line(6*s,12,-3,9*s,17,-3,Blocks.CHERRY_WOOD);
			p.box(7*s,16,-4,9*s,17,-2,Blocks.CHERRY_LEAVES);
			p.box(5*s,18,-3,8*s,19,-2,Blocks.CHERRY_LEAVES);
			p.box(9*s,14,-4,9*s,16,-4,Blocks.CHERRY_LEAVES);
		}
		p.box(0,20,-3,0,23,-3,Blocks.STRIPPED_CHERRY_WOOD);
		p.put(0,21,-4,Blocks.PEARLESCENT_FROGLIGHT);
	}
}
