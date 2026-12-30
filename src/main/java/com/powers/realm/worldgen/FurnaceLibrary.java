package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BREWING_STAND;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.COPPER_GRATE;
import static net.minecraft.world.level.block.Blocks.CRIMSON_PLANKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.FLOWER_POT;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GRINDSTONE;
import static net.minecraft.world.level.block.Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICK_WALL;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_STAIRS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.RED_NETHER_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;

/** The archive opens through a stair behind the east stack. Conduits rise from
 * the crucible to the cold room, where even the ceiling is burnt red. */
public final class FurnaceLibrary {
	public static final BlockPos RELEASE=FurnaceReach.LAB.offset(0,11,-5);
	public static final BlockPos ORANGE=FurnaceReach.LAB.offset(-19,13,-10);
	public static final BlockPos SEAL=FurnaceReach.LAB.offset(0,13,-12);
	private static final Block BAND=CUT_COPPER.waxed().exposed();
	private static final Block PLATE=POLISHED_BLACKSTONE_BRICKS;
	private static final Block FRAME=DEEPSLATE_TILES;
	private static final Block STRIP=CHISELED_COPPER.waxed().unaffected();
	private static final Block WHITE=SMOOTH_QUARTZ;
	private static final Block RELAY=OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private FurnaceLibrary() {}

	static void paint(KingdomCanvas c) {
		FurnaceStacks.paint(c);
		var p=new KingdomLot(c,0,0,0);
		deck(c);
		crown(p);
		for (int turn=0;turn<4;turn++) {
			var q=p.at(0,0,turn);
			if (q.near(-30,-30,30,-22)) gallery(q,turn);
		}
		if (c.near(20,-9,28,3)) landing(c,p);
		if (c.near(-24,-22,23,20)) FurnaceCircuit.paint(c,p);
	}

	private static void deck(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-30);x<=Math.min(c.minX+15,30);x++)
			for (int z=Math.max(c.minZ,-29);z<=Math.min(c.minZ+15,29);z++) {
				int a=Math.abs(x),b=Math.abs(z);
				int edge=Math.max(Math.max(a,b),a+b-32);
				boolean hot=a+b<11;
				Block tile=edge>22 ? DARK_OAK_PLANKS : edge==22 ? STRIPPED_DARK_OAK_WOOD :
						edge==21 || edge==20 ? FRAME : edge==19 ? BAND : IRON_BLOCK;
				if (edge<=18) {
					if (a==16 || b==16) tile=SMOOTH_STONE;
					if (a==16 && b==16) tile=STRIP;
					if (b==8 && a>2 && z>0) tile=SMOOTH_QUARTZ;
					if (a==6 && b<=5 || a<6 && b==5) tile=PLATE;
					if (hot && a<=5 && b<=4) tile=a==5 || b==4 ? BAND :
							a==0 || b==0 ? COPPER_GRATE.waxed().exposed() : GLASS;
				}
				if (edge==21 && (b==6 || a==6)) tile=RELAY;
				c.put(x,9,z,tile);
			}
	}

	private static void landing(KingdomCanvas c,KingdomLot p) {
		p.box(24,9,-5,26,9,1,AIR);
		for (int x=24;x<=26;x++) c.stair(x,9,-5,RED_NETHER_BRICK_STAIRS,NORTH);
		for (int x:new int[]{23,27}) {
			p.box(x,10,-5,x,10,2,POLISHED_BLACKSTONE_BRICK_WALL);
			for (int z:new int[]{-5,2}) {
				p.box(x,10,z,x,11,z,CHISELED_POLISHED_BLACKSTONE);
				p.put(x,12,z,LANTERN);
			}
		}
		p.box(24,10,2,26,10,2,POLISHED_BLACKSTONE_BRICK_WALL);
		for (int x=19;x<=27;x++) p.put(x,9,-7,x==19 || x==27 ? RELAY : BAND);
	}

	private static void crown(KingdomLot p) {
		p.box(-30,24,-29,30,24,29,RED_NETHER_BRICKS);
		for (int s:SIDES) {
			for (int z:new int[]{-21,-12,0,12,21}) {
				p.box(29*s,21,z,8*s,23,z,FRAME);
				p.box(24*s,20,z,15*s,20,z,BAND);
				p.box(21*s,22,z-1,10*s,22,z+1,NETHER_BRICKS);
				p.box(13*s,21,z,13*s,21,z,STRIP);
				p.box(9*s,22,z,9*s,23,z,RELAY);
			}
			p.box(8*s,22,-29,8*s,23,29,PLATE);
			p.box(7*s,23,-29,7*s,23,29,BAND);
			for (int z:new int[]{-21,-6,7,20}) {
				p.box(-7,22,z,7,22,z,FRAME);
				for (int x:new int[]{3,13,24}) {
					if (x!=3 && z<0) continue;
					int y=x==24?16:18;
					p.box(x*s,y+1,z,x*s,23,z,IRON_CHAIN);
					p.put(x*s,y,z,RELAY);
					p.put(x*s,y+1,z,CHISELED_POLISHED_BLACKSTONE);
					p.put(x*s,y-1,z,POLISHED_BLACKSTONE_SLAB);
				}
			}
		}
		for (int z:new int[]{-14,0,14}) {
			// A rounded iron inspection hatch above each tray.
			p.box(-4,23,z-2,4,23,z+2,IRON_BLOCK);
			p.box(-2,23,z-4,2,23,z+4,IRON_BLOCK);
			p.box(-2,22,z-2,2,22,z+2,PLATE);
			p.box(-1,22,z-1,1,22,z+1,RELAY);
			p.put(0,22,z,STRIP);
		}
	}

	// The furnace side has deep flues. The cooler south bays hold instruments.
	private static void gallery(KingdomLot q,int turn) {
		int back=(turn&1)==0 ? -29 : -30;
		q.box(-28,10,back,28,12,back+1,FRAME);
		q.box(-28,13,back,28,13,back+1,BAND);
		q.box(-28,14,back,28,23,back,RED_NETHER_BRICKS);
		q.box(-28,20,back+1,28,21,back+1,PLATE);
		for (int x=-27;x<=27;x+=9) {
			if (!q.near(x-2,back,x+8,-22)) continue;
			q.box(x-1,10,back+1,x+1,22,back+2,PLATE);
			q.box(x,11,back+3,x,19,back+3,POLISHED_BASALT);
			for (int y:new int[]{10,18,22}) {
				q.box(x-1,y,back+1,x+1,y,back+3,FRAME);
				q.put(x,y,back+3,STRIP);
			}
			for (int s:SIDES) {
				q.stair(x+s,11,back+3,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				q.corbel(x+s,17,back+3,POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				q.corbel(x+s,19,back+4,POLISHED_BLACKSTONE_STAIRS,NORTH);
			}
			if (x>=27) continue;
			q.box(x+2,18,back+2,x+7,18,back+2,FRAME);
			q.box(x+2,19,back+2,x+7,19,back+2,BAND);
			q.box(x+2,14,back+1,x+7,17,back+1,NETHER_BRICKS);
			q.box(x+3,14,back+1,x+6,16,back+1,RELAY);
			for (int u=x+3;u<=x+6;u++)
				q.box(u,14,back+2,u,16,back+2,turn==0 ? STAINED_GLASS.red() :
						u==x+3 || u==x+6 ? COPPER_GRATE.waxed().exposed() : STAINED_GLASS.orange());
			q.box(x+2,13,back+2,x+7,13,back+2,POLISHED_BLACKSTONE_SLAB);
			if (turn==2 && x<=9 && x>=-18) {
				q.box(x+2,10,back+2,x+7,10,back+2,CRIMSON_PLANKS);
				q.put(x+2,11,back+2,LANTERN);
				q.put(x+4,11,back+2,x<0 ? BREWING_STAND : GRINDSTONE);
				q.put(x+6,11,back+2,x==-9 ? FLOWER_POT : HEAVY_WEIGHTED_PRESSURE_PLATE);
				q.stair(x+4,10,back+4,DARK_OAK_STAIRS,SOUTH);
			}
		}
	}
}
