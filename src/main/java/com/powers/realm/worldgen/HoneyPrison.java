package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.CrownLandmarks.SIDES;

/** Three inspection walks look into one dark cell. The stairs run up
 * its west cheek and each hand lever faces into the east gallery. */
final class HoneyPrison {
	private static final Block HONEY=Blocks.SMOOTH_SANDSTONE;
	private static final Block PIER=Blocks.CUT_SANDSTONE;
	private static final Block SEAL=Blocks.CHISELED_SANDSTONE;
	private static final Block ORANGE=Blocks.CUT_RED_SANDSTONE;
	private static final Block RUST=Blocks.SMOOTH_RED_SANDSTONE;
	private static final Block DARK=Blocks.POLISHED_BLACKSTONE;
	private static final Block CAP=Blocks.POLISHED_ANDESITE;
	private static final Block CHALK=Blocks.SMOOTH_QUARTZ;
	private static final Block STAIR=Blocks.SMOOTH_SANDSTONE_STAIRS;
	private static final Block RIM=Blocks.SMOOTH_SANDSTONE_SLAB;
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block AMBER=Blocks.STAINED_GLASS.orange();
	private static final Block IRON=Blocks.IRON_CHAIN;

	private HoneyPrison() {}

	static void paint(KingdomLot p) {
		p.box(-11,0,-9,11,0,9,Blocks.POLISHED_ANDESITE);
		p.box(-11,0,10,11,0,11,PIER);
		p.box(-5,0,7,5,0,10,Blocks.POLISHED_TUFF);
		for (int tier=0;tier<3;tier++) {
			int h=tier*9;
			gallery(p,h);
			for (int turn=1;turn<=3;turn++) {
				var face=p.at(0,0,turn);
				outside(face,h,turn==2);
			}
			for (int s:SIDES) entrance(p,h,s);
			if (tier>0) flight(p,h);
			instruments(p,h);
		}
		cell(p);
		roof(p);
	}

	private static void gallery(KingdomLot p,int h) {
		p.box(-10,h,-8,10,h,-7,Blocks.SMOOTH_STONE);
		for (int s:SIDES) {
			p.box(7*s,h,-6,10*s,h,8,Blocks.SMOOTH_STONE);
			p.box(10*s,h,-8,10*s,h,8,PIER);
			p.box(7*s,h,-6,7*s,h,6,CAP);
			for (int z:new int[]{-6,0,6}) p.put(7*s,h,z,BOSS);
			p.box(6*s,h,-6,6*s,h+8,6,Blocks.TINTED_GLASS);
			p.box(6*s,h,-6,6*s,h,-6,DARK);
			for (int z:new int[]{-6,0,6}) {
				p.box(6*s,h,z,6*s,h+8,z,DARK);
				p.put(6*s,h+1,z,BOSS);
				p.put(6*s,h+7,z,SEAL);
			}
			p.box(6*s,h+8,-6,6*s,h+8,6,GREEN);
			p.box(7*s,h,7,11*s,h,9,PIER);
			p.box(7*s,h+6,7,7*s,h+8,8,PIER);
			p.box(9*s,h+7,7,9*s,h+8,8,PIER);
			p.put(8*s,h+7,7,LIGHT);
			if (h>0) {
				p.box(6*s,h,7,6*s,h+1,9,PIER);
				for (int z=7;z<=9;z++) p.at(6*s,z,1).across(0,h+2,0,Blocks.IRON_BARS);
			}
		}
		p.box(-5,h,-6,5,h+8,-6,Blocks.TINTED_GLASS);
		p.box(-5,h+8,-6,5,h+8,-6,DARK);
		p.box(-5,h,-8,5,h,-8,PIER);
		p.put(0,h,-7,BOSS);
		p.put(0,h+7,-7,LIGHT);
		p.put(0,h+8,-7,SEAL);
	}

	private static void flight(KingdomLot p,int h) {
		p.box(-10,h,-4,-9,h,4,Blocks.AIR);
		for (int i=0;i<9;i++) {
			int y=h-8+i,z=4-i;
			p.box(-10,y-1,z,-9,y-1,z,PIER);
			for (int x=-10;x<=-9;x++) p.stair(x,y,z,STAIR,Direction.NORTH);
			p.put(-11,y+1,z,COPPER);
			if (i==1 || i==6) p.put(-11,y+2,z,LIGHT);
		}
		p.box(-8,h,-3,-8,h+1,4,PIER);
		for (int z=-3;z<=4;z++) p.at(-8,z,1).across(0,h+2,0,Blocks.IRON_BARS);
		p.put(-8,h+2,4,BOSS);
		p.put(-8,h+3,4,Blocks.LANTERN);
	}

	private static void instruments(KingdomLot p,int h) {
		p.box(6,h+1,4,6,h+4,4,CAP);
		p.put(6,h+1,4,BOSS);
		p.put(6,h+2,4,DARK);
		p.put(6,h+3,4,LIGHT);
		p.c.state(7,h+2,4,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		for (int i=0;i<=h/9;i++) p.put(7,h,4-i,COPPER);
		// The keeper's bench changes with the job on each level.
		var bench=p.at(10,-2,1);
		bench.box(-2,h+1,0,2,h+1,0,Blocks.STRIPPED_SPRUCE_WOOD);
		bench.put(2,h+2,0,Blocks.LANTERN);
		if (h==0) {
			bench.workstation(-1,1,0,Blocks.LECTERN);
			bench.put(-2,2,0,Blocks.POTTED_DEAD_BUSH);
		} else if (h==9) {
			bench.box(-2,h+2,0,0,h+3,0,Blocks.BOOKSHELF);
			bench.box(-2,h+4,0,0,h+4,0,Blocks.SPRUCE_SLAB);
			bench.put(1,h+2,0,Blocks.CARPET.white());
		} else {
			bench.put(-2,h+1,0,Blocks.WATER_CAULDRON);
			bench.put(-1,h+2,0,Blocks.BREWING_STAND);
			bench.put(0,h+2,0,Blocks.FLOWER_POT);
		}
	}

	private static void outside(KingdomLot p,int h,boolean rear) {
		int depth=rear?9:11,w=rear?11:9;
		if (!p.near(-w,depth,w,depth+1)) return;
		Block wall=h==0?RUST:HONEY,frame=h==0?ORANGE:PIER;
		p.box(-w,h,depth,w,h+8,depth,wall);
		p.box(-w,h,depth,w,h,depth,frame);
		p.box(-w,h+8,depth,w,h+8,depth,frame);
		p.box(-w+1,h+8,depth+1,w-1,h+8,depth+1,RIM);
		for (int s:SIDES) {
			for (int i=2;i<=w-4;i++) {
				int x=i*s;
				p.box(x,h+2,depth,x,h+6,depth,i==4?frame:AMBER);
				if (i==4) p.box(x,h+2,depth+1,x,h+6,depth+1,COPPER);
				p.stair(x,h+1,depth+1,STAIR,Direction.NORTH);
				p.corbel(x,h+7,depth+1,STAIR,Direction.NORTH);
			}
			for (int i:new int[]{1,w-3}) {
				int x=i*s;
				p.box(x,h+1,depth+1,x,h+7,depth+1,frame);
				p.put(x,h+2,depth+1,SEAL);
				p.put(x,h+6,depth+1,SEAL);
			}
			p.box(w*s,h+1,depth,w*s,h+7,depth,frame);
			p.put(w*s,h,depth,BOSS);
			rods(p,(w-1)*s,h,depth+1);
			rods(p,(w-2)*s,h,depth+1);
		}
		p.box(0,h+2,depth,0,h+6,depth,COPPER);
		p.put(0,h+4,depth,LIGHT);
		p.put(0,h+4,depth+1,AMBER);
	}

	private static void rods(KingdomLot p,int x,int h,int z) {
		p.put(x,h,z,BOSS);
		p.put(x,h+1,z,CHALK);
		p.box(x,h+2,z,x,h+7,z,Blocks.END_ROD);
		p.put(x,h+8,z,CHALK);
	}

	// The level bands stop short of the central window. Seen from
	// the slope, the head and the shackles are in one uninterrupted pane.
	private static void entrance(KingdomLot p,int h,int s) {
		Direction out=s<0?Direction.WEST:Direction.EAST;
		Block wall=h==0?RUST:HONEY,frame=h==0?ORANGE:PIER;
		p.box(6*s,h,9,11*s,h+8,9,wall);
		p.box(6*s,h+1,7,6*s,h+8,9,frame);
		p.box(6*s,h+1,10,6*s,h+8,10,frame);
		p.box(6*s,h+3,10,6*s,h+5,10,CHALK);
		p.put(6*s,h,10,COPPER);
		p.put(6*s,h+2,10,SEAL);
		p.put(6*s,h+6,10,BOSS);
		p.box(6*s,h+8,10,11*s,h+8,10,RIM);
		p.corbel(7*s,h+6,10,STAIR,out.getOpposite());
		p.corbel(9*s,h+6,10,STAIR,out);
		p.put(8*s,h+7,10,LIGHT);
		p.put(8*s,h+7,9,SEAL);
		if (h==0) {
			p.box(7*s,1,9,9*s,5,9,Blocks.AIR);
			p.corbel(7*s,5,9,STAIR,out.getOpposite());
			p.corbel(9*s,5,9,STAIR,out);
			p.box(7*s,0,9,9*s,0,12,CAP);
			p.put(8*s,0,10,BOSS);
			p.hanging(8*s,6,10);
			rods(p,10*s,h,10);
			rods(p,11*s,h,10);
		} else {
			p.box(7*s,h+2,9,9*s,h+5,9,Blocks.STAINED_GLASS.yellow());
			p.box(8*s,h+2,9,8*s,h+5,9,AMBER);
			p.box(7*s,h+1,10,9*s,h+1,10,PIER);
			p.box(7*s,h+1,11,9*s,h+1,11,RIM);
			rods(p,10*s,h,10);
			rods(p,11*s,h,10);
		}
		p.box(5*s,h,7,5*s,h+8,7,DARK);
		p.box(5*s,h+2,7,5*s,h+6,7,Blocks.POLISHED_DEEPSLATE);
		p.put(5*s,h+1,7,BOSS);
		p.put(5*s,h+7,7,BOSS);
	}

	private static void cell(KingdomLot p) {
		p.box(-5,0,-5,5,0,5,DARK);
		p.box(-5,1,6,5,26,6,Blocks.TINTED_GLASS);
		p.box(-5,0,6,5,0,6,GREEN);
		p.box(-5,0,7,5,0,7,CAP);
		p.box(-5,0,8,5,0,8,Blocks.CHISELED_POLISHED_BLACKSTONE);
		for (int s:SIDES) {
			p.box(5*s,1,-5,5*s,26,-5,HONEY);
			p.box(4*s,1,-5,4*s,26,-5,LIGHT);
			p.box(5*s,1,4,5*s,26,4,LIGHT);
			p.box(5*s,1,5,5*s,26,5,AMBER);
			p.box(5*s,1,-4,5*s,26,-4,COPPER);
			p.box(s*3,0,-3,s*3,0,3,BOSS);
			p.box(s*4,0,-3,s*4,0,3,LIGHT);
		}
		p.box(-3,1,-5,3,26,-5,CHALK);
		p.box(0,1,-5,0,26,-5,LIGHT);
		captive(p);
	}

	// Side cuts through the captive. The long front arm breaks the
	// outline of the ribs. The two eyes sit just behind the brow.
	private static final String[] BODY={
			".x.........",
			".xx......x.",
			"..xo....xx.",
			"...oo..ox..",
			"...xmmmox..",
			"...mwmwm...",
			"...ommmx...",
			"....omo....",
			"...oomoo...",
			"..oommmmo..",
			".xommmmmo..",
			".oomomomox.",
			".o.ommmo.o.",
			".o..ommo.o.",
			".o...oo..o.",
			".x..ooo..o.",
			"...ommm..o.",
			"..oommo..x.",
			"..om.om....",
			".oo..om....",
			".oo...oo...",
			".ox...oo...",
			".o.....o...",
			".ox....oo..",
			".ooo...oox.",
			".ooo...ooo."
	};

	private static void captive(KingdomLot p) {
		for (int i=0;i<BODY.length;i++) {
			int y=BODY.length-i;
			for (int j=0;j<11;j++) {
				char key=BODY[i].charAt(j);
				if (key=='.') continue;
				int x=j-5;
				int depth=key=='x'?0:key=='o'?1:2;
				int lean=y<16 && x==4?2:y>17?1:0;
				p.box(x,y,lean-depth,x,y,lean+depth,Blocks.CONCRETE.black());
				if (key=='w') p.put(x,y,lean+depth,Blocks.PEARLESCENT_FROGLIGHT);
				if (key=='x') p.put(x,y,lean,Blocks.OBSIDIAN);
			}
		}
		p.box(4,15,0,4,15,2,Blocks.CONCRETE.black());
		p.box(2,4,-1,2,6,1,Blocks.CONCRETE.black());
		p.box(-1,22,4,1,22,4,Blocks.WOOL.black());
		p.put(0,20,4,Blocks.WOOL.black());
		p.box(3,10,3,4,10,3,Blocks.CONCRETE.black());
		p.box(3,9,3,3,9,4,Blocks.OBSIDIAN);
		for (int s:SIDES) {
			int x=4*s,y=s<0?12:11,z=s<0?0:2;
			p.box(x,y,z-2,x,y,z+2,IRON);
			p.put(x,y,z+2,BOSS);
			p.box(x,y+1,z-1,x,25,z-1,IRON);
			p.put(x,26,z-1,COPPER);
			p.box(3*s,3,1,4*s,3,1,COPPER);
			p.put(3*s,3,2,BOSS);
		}
	}

	private static void roof(KingdomLot p) {
		p.box(-11,27,-9,11,27,9,PIER);
		p.box(-5,27,-5,5,27,5,Blocks.STAINED_GLASS.yellow());
		p.box(-5,27,7,5,27,9,Blocks.AIR);
		p.box(-6,26,6,6,27,7,DARK);
		p.box(-5,27,8,5,27,9,PIER);
		p.box(-4,27,10,4,27,10,HONEY);
		p.box(-3,27,11,3,27,11,RIM);
		for (int sign:SIDES) {
			p.box(sign*2,27,-5,sign*2,27,5,COPPER);
			p.box(-5,27,sign*2,5,27,sign*2,COPPER);
			p.box(-10,28,sign*9,10,28,sign*9,HONEY);
			p.box(11*sign,28,-9,11*sign,28,9,HONEY);
			for (int end:SIDES) {
				p.box(9*sign,28,7*end,11*sign,29,9*end,PIER);
				p.box(9*sign,30,7*end,11*sign,30,9*end,RIM);
				p.put(10*sign,30,8*end,BOSS);
				p.put(10*sign,31,8*end,LIGHT);
				p.put(10*sign,32,8*end,Blocks.SMOOTH_QUARTZ_SLAB);
			}
			p.box(7*sign,28,-7,7*sign,28,7,GREEN);
			p.box(-6,28,7*sign,6,28,7*sign,GREEN);
			for (int u=-6;u<=6;u++) {
				p.stair(u,28,8*sign,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),sign<0?Direction.SOUTH:Direction.NORTH);
				p.stair(8*sign,28,u,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),sign<0?Direction.EAST:Direction.WEST);
			}
			p.box(6*sign,28,-6,6*sign,29,6,HONEY);
			p.box(-5,28,6*sign,5,29,6,HONEY);
			p.box(6*sign,30,-6,6*sign,30,6,RIM);
			p.box(-5,30,6*sign,5,30,6,RIM);
		}
		p.box(-2,27,10,2,28,10,HONEY);
		p.put(0,28,11,BOSS);
		p.put(0,29,10,SEAL);
		p.put(0,30,10,RIM);
	}
}
