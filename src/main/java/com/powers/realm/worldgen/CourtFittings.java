package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BIRCH_STAIRS;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CHISELED_QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_WALL;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONECUTTER;
import static net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

import static com.powers.realm.worldgen.BasilicaCraft.stair;
import static com.powers.realm.worldgen.CourtStone.repeat;

/** Glaziers' work, carved passage and side chapels, relative to the crossing. */
final class CourtFittings {
	private static final Block[] RUBY = {AIR, POLISHED_BLACKSTONE_BRICKS, GILDED_BLACKSTONE,
			SHROOMLIGHT, STAINED_GLASS.red(), DEEPSLATE_TILES, STAINED_GLASS.orange(),
			CHISELED_DEEPSLATE, OCHRE_FROGLIGHT};
	private static final Block[] SKY = {AIR, QUARTZ_BRICKS, GOLD_BLOCK, SEA_LANTERN,
			STAINED_GLASS.lightBlue(), DARK_PRISMARINE, STAINED_GLASS.blue(),
			CHISELED_QUARTZ_BLOCK, PEARLESCENT_FROGLIGHT};

	private CourtFittings() {}

	static void window(CourtStone c,int u,int depth,boolean dark) {
		Block[] glass=dark ? RUBY : SKY;
		int side=Math.abs(u);
		if (depth<=4) {
			c.shaft(1,44,glass[1]);
			c.set(4,glass[7]);
			if (depth==4) {
				int arch=40-side*side/6;
				c.set(arch,glass[7]);
				if (side==0) c.shaft(arch-1,arch+1,glass[2]);
				c.set(42,glass[7]);
				c.set(45,glass[5]);
				if (side%4<2) c.shaft(46,47,glass[5]);
			}
		}
		if (depth<=6) {
			for (int h=0;h<=32;h++) {
				int id=StoneAtlas.lancet(u+9,h,depth);
				if (id!=0 || depth>=3 && h<=27-side*side/6 && side<=6) c.set(h+7,glass[id]);
			}
		}
		if (depth>=5 && depth<=6) {
			c.set(6,glass[7]);
			c.set(5,dark ? DEEPSLATE_TILE_SLAB : SMOOTH_QUARTZ_SLAB);
			if(side==9) {
				c.shaft(1,32,glass[1]);
				c.shaft(32,43,glass[7]);
				c.set(4,glass[2]);
				c.set(33,glass[2]);
			}
		}
		if (depth==7 && side==9) {
			c.shaft(1,9,glass[5]);
			c.set(10,glass[7]);
			c.set(11,glass[8]);
			c.set(12,dark ? POLISHED_BLACKSTONE_SLAB : QUARTZ_SLAB);
		}
	}

	static void paint(CourtStone c,int dx,int dz,boolean dark) {
		int x=Math.abs(dx), z=Math.abs(dz);
		int d=Math.min(x,z), along=Math.max(x,z);
		Direction inward=x<z ? dx<0 ? Direction.EAST : Direction.WEST
				: dz<0 ? Direction.SOUTH : Direction.NORTH;
		if (dark) {
			if (along>=8 && along<=20 && d>=5 && d<=10)
				votive(c,along-14,d,inward,dx<0);
			if (along>=33 && along<=103 && d>=39 && d<=53)
				vestry(c,d,along,inward,dx<0);
			return;
		}
		if (x>=121 && x<=135 && z<=129 && repeat(z,24)<=9) {
			window(c,Math.floorMod(dz+12,24)-12,Math.abs(x-128),false);
		}
		if (along<=18 && d>=3 && d<=5) crypt(c,along,d,inward);
		if (d>=8 && d<=18 && along>=43 && along<=70)
			atelier(c,along,d,inward,dx<0);
	}

	// The dark inner relief is cut through to illuminated blue glass behind a gilt screen.
	private static void crypt(CourtStone c,int a,int d,Direction facing) {
		if (a<4) return;
		int bay=repeat(a-4,6);
		if (d==5) {
			c.shaft(1,4,SEA_LANTERN);
			c.set(5,QUARTZ_BRICKS);
		} else if (d==4) {
			c.shaft(1,5,DARK_PRISMARINE);
			if (bay>0) c.shaft(2,3+(bay>=2 ? 1:0),bay==3 ? STAINED_GLASS.yellow() : STAINED_GLASS.lightBlue());
		} else {
			c.shaft(1,5,AIR);
			if (bay==0) {
				c.shaft(1,4,QUARTZ_PILLAR);
				c.set(1,CHISELED_QUARTZ_BLOCK);
				c.set(4,GOLD_BLOCK);
				stair(c,5,QUARTZ_STAIRS,facing.getOpposite(),true);
			} else {
				c.set(1,SMOOTH_QUARTZ_SLAB);
				if (bay==1) stair(c,4,QUARTZ_STAIRS,facing.getOpposite(),true);
				if (bay==3) c.set(4,END_ROD);
			}
			c.set(5,bay==3 ? GOLD_BLOCK : QUARTZ_BRICKS);
		}
	}

	private static void votive(CourtStone c,int u,int d,Direction inward,boolean west) {
		int v=Math.abs(u);
		if (d==8 && v<=5) {
			c.set(1,POLISHED_BLACKSTONE_BRICKS);
			c.set(2,v==5 ? GILDED_BLACKSTONE : DARK_OAK_SLAB);
			if (v==0) {
				c.set(2,west ? BOOKSHELF : RED_NETHER_BRICKS);
				BasilicaCraft.candles(c,3,3);
			}
			if (v==5) {
				c.shaft(3,5,POLISHED_BLACKSTONE_WALL);
				c.set(6,SHROOMLIGHT);
				c.set(7,DEEPSLATE_TILE_SLAB);
			} else if (v==3) c.set(2,LANTERN);
		}
		if (d==6 && v<=3 && v!=1) stair(c,1,DARK_OAK_STAIRS,inward,false);
		if (d==5 && v==5) {
			c.set(1,CHISELED_DEEPSLATE);
			c.set(2,LANTERN);
		}
	}

	private static void vestry(CourtStone c,int d,int a,Direction facing,boolean west) {
		int v=repeat(a-16,32);
		boolean writing=(a / 32 % 2 == 0)==west;
		if (v>10) return;
		boolean pier=v%5==0;
		if (d==53) {
			c.shaft(1,10,pier ? STRIPPED_DARK_OAK_WOOD : BOOKSHELF);
			c.set(1,DARK_OAK_PLANKS);
			c.set(6,DARK_OAK_PLANKS);
			c.set(11,DARK_OAK_SLAB);
			if (!pier && v>=6 && !writing) {
				c.shaft(2,5,v%3==0 ? STRIPPED_DARK_OAK_WOOD : RED_NETHER_BRICKS);
				c.set(4,v%3==0 ? GILDED_BLACKSTONE : CHISELED_DEEPSLATE);
			}
		}
		if (d==52) {
			c.set(1,DARK_OAK_SLAB);
			c.set(6,west ? DARK_OAK_SLAB : POLISHED_BLACKSTONE_SLAB);
			if (pier) {
				c.shaft(1,10,POLISHED_BLACKSTONE_WALL);
				c.set(6,CHISELED_POLISHED_BLACKSTONE);
				c.set(7,SHROOMLIGHT);
			}
			stair(c,10,DARK_OAK_STAIRS,facing.getOpposite(),true);
			if (a%32==(writing ? 13:18)) {
				var rung=LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing);
				for(int y=1;y<=10;y++) c.state(y,rung);
			}
		}
		if (d==48 && v<=6) {
			c.set(1,v==6 || v==0 ? STRIPPED_SPRUCE_WOOD : DARK_OAK_PLANKS);
			if (v==4) BasilicaCraft.candles(c,2,writing ? 2 : 4);
			if (v==1 || v==2 && writing) c.set(2,writing ? CARPET.white() : CARPET.red());
			if (v==6) c.set(2,LANTERN);
			if (v==0) c.set(2,west ? CARTOGRAPHY_TABLE : BOOKSHELF);
		}
		if (v==3 && d==46) stair(c,1,SPRUCE_STAIRS,facing,false);
		if (d<=44 && v<=8) c.set(0,d==40 || v==8 ? GILDED_BLACKSTONE : RED_NETHER_BRICKS);
	}

	private static void atelier(CourtStone c,int a,int d,Direction inward,boolean west) {
		int u=a-54, v=Math.abs(u);
		if (v>9) return;
		if (d==17) {
			int h=6+(9-v)/3;
			c.shaft(1,h,v%3==0 ? QUARTZ_PILLAR : west ? BOOKSHELF : STAINED_GLASS.cyan());
			c.set(1,DARK_PRISMARINE);
			c.set(5,GOLD_BLOCK);
			c.set(h+1,SMOOTH_QUARTZ_SLAB);
			if (v==0 || v==9) c.set(h+2,OCHRE_FROGLIGHT);
		}
		if (d==16 && v%3==0) {
			c.set(1,CHISELED_QUARTZ_BLOCK);
			c.set(2,OCHRE_FROGLIGHT);
			stair(c,3,QUARTZ_STAIRS,inward.getOpposite(),true);
		}
		if (v<=5 && (d==12 || d==13)) {
			c.set(1,v==5 || v==0 ? STRIPPED_BIRCH_WOOD : SMOOTH_QUARTZ);
			if (v==1 && d==12) c.set(2,west ? CARPET.white() : CARPET.lightBlue());
			if (v==2 && d==13) BasilicaCraft.candles(c,2,3);
			if (v==0 && d==13) c.set(2,west ? CARTOGRAPHY_TABLE : STONECUTTER);
			if (v==5 && d==12) c.set(2,LANTERN);
			if (v==3 && d==13) c.set(2,west ? BOOKSHELF : CUT_COPPER.waxed().exposed());
		}
		if (d==14 && v==5) {
			c.shaft(1,5,STRIPPED_BIRCH_WOOD);
			c.set(3,CHISELED_QUARTZ_BLOCK);
			c.set(6,GOLD_BLOCK);
			c.shaft(7,8,END_ROD);
		}
		if (d>=12 && d<=16 && v<=5) {
			int h=6+(5-v)/2;
			if (d==12 || d==16 || v==5) {
				c.set(h,west ? DARK_PRISMARINE : CUT_COPPER.waxed().exposed());
				c.set(h+1,QUARTZ_SLAB);
			} else if (d==14 && v==0) {
				c.shaft(h-2,h-1,IRON_CHAIN);
				c.state(h-3,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
				c.set(h,OCHRE_FROGLIGHT);
			} else c.set(h,STAINED_GLASS.lightBlue());
		}
		if (v==2 && d==10) stair(c,1,BIRCH_STAIRS,inward,false);
		if (v<=6 && d>=9 && d<=14) c.set(0,v==6 || d==9 || d==14 ? GOLD_BLOCK : DARK_PRISMARINE);
	}
}
