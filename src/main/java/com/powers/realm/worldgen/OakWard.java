package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Elderbough's receiving house. The west porch takes stretchers straight into the ward.
 * A clean stair separates the watchkeepers' beds from the day rooms and the field kitchen. */
final class OakWard {
	private static final Block POST = Blocks.SPRUCE_LOG;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block LIME = Blocks.CALCITE;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block STEP = Blocks.DARK_OAK_STAIRS;
	private static final Block HALF = Blocks.SPRUCE_SLAB;
	private static final Block BOARD = Blocks.OAK_PLANKS;
	private static final Block GREEN = Blocks.WOOL.green();
	private static final int[] SIDES = {-1, 1};

	private final KingdomCanvas c;
	private final KingdomLot hall;

	private OakWard(KingdomCanvas canvas) {
		c = canvas;
		hall = new KingdomLot(c, 0, 0, 0);
	}

	static void paint(KingdomCanvas raw) {
		if (raw.near(-24, -18, 24, 18)) new OakWard(raw.finished()).build();
	}

	private void build() {
		oak();
		if (c.near(-22,-6,-5,14)) infirmary();
		if (c.near(5,-12,22,12)) kitchens();
		if (c.near(-8,-13,8,18)) reception();
		if (c.near(-18,9,19,18)) apron();
	}

	private void floor(int a, int b, int d, int e) {
		c.box(a,1,b,d,1,e,Blocks.AIR);
		c.box(a,0,b,d,0,e,BEAM);
		c.box(a+1,0,b+1,d-1,0,e-1,BOARD);
	}

	private void pier(int x, int z, int y) {
		c.put(x,0,z,Blocks.MOSSY_COBBLESTONE);
		c.put(x,1,z,Blocks.STONE_BRICKS);
		c.box(x,2,z,x,y,z,POST);
	}

	private void lantern(int x, int y, int z, int beam) {
		if (beam > y+1) c.box(x,y+1,z,x,beam-1,z,Blocks.IRON_CHAIN);
		hall.hanging(x,y,z);
	}

	/** The panes, sill, opening shutters and planted box project out from the plaster. */
	private void casement(KingdomLot p, int y, boolean planted) {
		p.box(-2,y,0,2,y+4,0,LIME);
		p.box(-2,y,0,2,y,0,Blocks.STONE_BRICKS);
		for (int x=-1; x<=1; x++) for (int h=1; h<=3; h++)
			p.across(x,y+h,0,h==3 ? Blocks.STAINED_GLASS_PANE.lime() : Blocks.GLASS_PANE);
		for (int s : SIDES) {
			p.box(3*s,y,0,3*s,y+4,0,POST);
			for (int h=1; h<=3; h++) p.shutter(2*s,y+h,1,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(2*s,y+4,1,STEP,s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(-2,y+4,0,2,y+4,0,BEAM);
		p.box(-1,y+4,1,1,y+4,1,HALF);
		p.box(-1,y,1,1,y,1,planted ? Blocks.SPRUCE_PLANKS : HALF);
		if (planted) {
			for (int x=-1; x<=1; x++) p.shutter(x,y,2,Blocks.OAK_TRAPDOOR);
			p.put(-1,y+1,1,Blocks.AZALEA_LEAVES);
			p.put(0,y+1,1,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(1,y+1,1,Blocks.OAK_LEAVES);
		}
	}

	/** Swept eaves, dark verge boards and a raised ridge. Gables face along the local Z axis. */
	private void roof(KingdomLot p, int half, int north, int south, int low, Block tile) {
		for (int x=-half; x<=half; x++) {
			int d = Math.abs(x), y = low + Math.max(0,half-1-d);
			Direction in = x<0 ? Direction.EAST : Direction.WEST;
			p.box(x,y-1,north,x,y-1,south,d==half ? BEAM : Blocks.SPRUCE_PLANKS);
			for (int z=north; z<=south; z++) {
				if (!p.near(x,z,x,z)) continue;
				boolean rim = z==south || z==north || d==half;
				if (d==0 || d==half-1) p.put(x,y,z,rim || d==0 ? DARK : c.roof);
				else p.stair(x,y,z,rim ? STEP : tile,in);
			}
			for (int z : new int[]{north+2,south-2}) {
				if (north==1 && z==north+2) continue;
				if (d<=half-2 && y>=low+2) p.box(x,low,z,x,y-2,z,LIME);
				p.put(x,y-1,z,BEAM);
				if (d>0 && d<half-1) p.corbel(x,y-1,z+(z==north+2 ? -1 : 1),STEP,in);
			}
		}
		int high=low+half-1;
		p.box(0,high+1,north,0,high+1,south,Blocks.DARK_OAK_SLAB);
		for (int z : new int[]{north,south}) {
			p.put(0,high+1,z,BEAM);
			p.put(0,high+2,z,Blocks.DARK_OAK_FENCE);
		}
	}

	private void reception() {
		floor(-6,-10,6,11);
		roof(hall,8,-12,11,9,Blocks.DARK_PRISMARINE_STAIRS);
		for (int s : SIDES) {
			int x=6*s;
			c.box(x,1,-10,x,8,9,LIME);
			for (int z : new int[]{-10,-5,1,5,9}) pier(x,z,9);
			c.box(x,5,-10,x,5,10,DARK);
			c.box(x,9,-11,x,9,10,BEAM);
			// The lean-to roofs meet the loft here. Recess herb drawers under the rafters.
			c.box(x,7,-3,x,7,-1,BEAM);
			c.put(x,8,-3,Blocks.POTTED_FERN);
			c.put(x,8,-2,Blocks.POTTED_AZURE_BLUET);
			c.put(x,8,-1,Blocks.FLOWER_POT);
			for (int z : new int[]{-6,7}) hall.at(x,z,s>0 ? 1 : 3).workstation(0,7,0,Blocks.BARREL);
			for (int z : new int[]{-7,-2,3,7}) {
				c.box(x,1,z,x,4,z+1,Blocks.AIR);
				hall.corbel(x,4,z,STEP,Direction.NORTH);
				hall.corbel(x,4,z+1,STEP,Direction.SOUTH);
			}
			// Wide openings to the west ward and the cookhouse. The tree occupies the north-west corner.
			c.box(x,1,-10,x,5,s<0 ? -4 : -10,BEAM);
			c.box(3*s,1,9,6*s,9,9,LIME);
			c.box(3*s,1,9,3*s,9,9,POST);
			c.box(x,1,9,x,9,9,POST);
			for (int u=4; u<=5; u++) for(int y=2; y<=4; y++) hall.across(s*u,y,9,Blocks.GLASS_PANE);
			c.box(3*s,5,9,x,5,10,BEAM);
			c.box(3*s,6,9,x,6,9,DARK);
			c.line(3*s,7,10,5*s,9,10,BEAM);
			pier(3*s,11,5);
			hall.corbel(2*s,4,11,STEP,s<0 ? Direction.WEST : Direction.EAST);
			c.box(3*s,5,9,3*s,5,11,POST);
			lantern(3*s,3,10,5);
			c.box(2*s,0,2,2*s,0,11,Blocks.STRIPPED_DARK_OAK_WOOD);
		}
		c.box(-6,1,-10,6,9,-10,LIME);
		c.box(-1,1,2,1,3,18,Blocks.AIR);
		c.box(-6,5,-10,6,5,-10,BEAM);
		c.box(-6,5,9,6,5,11,DARK);
		c.box(-5,6,-9,5,6,10,Blocks.SPRUCE_PLANKS);
		casement(hall.at(0,-10,2),1,false);
		casement(hall.at(0,-10,2),7,false);
		// A sheltered balcony overlooks the receiving apron. White linen cross on the green gable.
		c.box(-3,9,9,3,9,9,BEAM);
		c.box(-3,10,10,3,10,10,BEAM);
		c.box(-2,11,10,2,13,10,GREEN);
		c.box(-1,12,10,1,12,10,Blocks.WOOL.white());
		c.box(0,11,10,0,13,10,Blocks.WOOL.white());
		c.put(0,12,10,c.lamp);
		c.put(0,14,10,BEAM);
		c.box(-3,6,11,3,6,11,BOARD);
		for (int x=-3; x<=3; x++) hall.across(x,7,11,Blocks.DARK_OAK_FENCE);
		for (int x : new int[]{-3,3}) {
			c.box(x,7,11,x,9,11,POST);
			c.box(x,9,9,x,9,11,BEAM);
			hall.hanging(x,8,10);
		}
		c.box(-1,0,2,1,0,11,GREEN);
		for (int z : new int[]{3,9}) c.box(-1,0,z,1,0,z,Blocks.WOOL.white());
		for (int s : SIDES) {
			c.put(2*s,0,6,Blocks.CUT_COPPER.waxed().weathered());
			c.put(s,0,6,c.lamp);
		}
		stairAndLoft();
		// Admission desk, lantern and herb ledger to the left. Waiting bench on the right.
		c.box(-5,1,4,-3,1,4,Blocks.SPRUCE_PLANKS);
		hall.workstation(-4,2,4,Blocks.LECTERN);
		c.put(-5,2,4,Blocks.LANTERN);
		c.put(-3,2,4,Blocks.POTTED_FERN);
		c.stair(-4,1,2,Blocks.OAK_STAIRS,Direction.NORTH);
		for (int z=3; z<=5; z++) c.stair(4,1,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
		c.put(4,1,6,Blocks.WATER_CAULDRON);
		lantern(0,4,6,6);
	}

	private void stairAndLoft() {
		c.box(-1,6,-4,1,6,1,Blocks.AIR);
		for (int i=1; i<=6; i++) {
			int z=2-i;
			if (i>1) c.box(-1,1,z,1,i-1,z,BEAM);
			for (int x=-1; x<=1; x++) c.stair(x,i,z,Blocks.OAK_STAIRS,Direction.NORTH);
			for (int s : SIDES) {
				c.put(2*s,i,z,DARK);
				c.stair(2*s,i+1,z,STEP,Direction.NORTH);
			}
		}
		for (int s : SIDES) {
			for (int z : new int[]{-4,1}) c.box(2*s,1,z,2*s,z<0 ? 7 : 2,z,POST);
			c.put(2*s,3,1,Blocks.LANTERN);
			c.put(2*s,8,-4,Blocks.LANTERN);
			c.box(5*s,1,-4,5*s,2,-3,Blocks.BOOKSHELF);
			c.put(5*s,3,-3,Blocks.POTTED_OAK_SAPLING);
			sleepingMat(hall.at(4*s,-9,0),6);
			c.box(5*s,7,3,5*s,8,5,Blocks.BOOKSHELF);
			c.put(5*s,9,4,Blocks.LANTERN);
			c.box(s,7,3,s,7,7,Blocks.CARPET.green());
		}
		for (int z : new int[]{-6,1,6}) {
			c.box(-5,10,z,5,10,z,BEAM);
			hall.hanging(0,9,z);
		}
		c.box(-1,7,-7,1,7,-6,Blocks.CARPET.green());
		hall.box(-1,7,6,1,7,6,Blocks.OAK_PLANKS);
		hall.workstation(0,8,6,Blocks.CARTOGRAPHY_TABLE);
		c.put(-1,8,6,Blocks.LANTERN);
	}

	private void sleepingMat(KingdomLot p, int y) {
		p.box(0,y+1,0,1,y+1,2,Blocks.SPRUCE_PLANKS);
		p.box(0,y+2,0,1,y+2,0,Blocks.CARPET.white());
		p.box(0,y+2,1,1,y+2,2,Blocks.CARPET.green());
		for (int x=0; x<=1; x++) p.shutter(x,y+1,3,Blocks.SPRUCE_TRAPDOOR);
	}

	private void infirmary() {
		floor(-20,-4,-6,8);
		roof(hall.at(-6,2,1),7,1,16,5,Blocks.SPRUCE_STAIRS);
		// Twin roof lights between the trusses. Lime glass on the two lower rows softens the sun.
		for (int x=-16; x<=-10; x++) for (int z=4; z<=7; z++)
			c.box(x,12-z,z,x,13-z,z,(x+16)%3==0 ? DARK : z<6 ? Blocks.GLASS : Blocks.STAINED_GLASS.lime());
		// A low arm of the oak rests on the old shingles above the washstand.
		c.box(-20,8,6,-18,8,6,Blocks.OAK_LEAVES);
		c.box(-21,7,7,-18,7,7,Blocks.AZALEA_LEAVES);
		c.box(-20,6,8,-17,6,8,Blocks.OAK_LEAVES);
		c.box(-19,5,9,-18,6,9,Blocks.FLOWERING_AZALEA_LEAVES);
		c.box(-19,4,10,-19,5,10,Blocks.AZALEA_LEAVES);
		for (int x : new int[]{-17,-11}) casement(hall.at(x,-4,2),1,false);
		c.box(-7,1,-4,-7,5,-4,POST);
		for (int z : new int[]{-1,5}) casement(hall.at(-20,z,1),1,true);
		casement(hall.at(-17,8,0),1,true);
		c.box(-14,5,8,-6,5,8,BEAM);
		c.box(-9,1,8,-6,4,8,LIME);
		pier(-9,8,5);
		c.box(-15,0,9,-8,0,12,Blocks.SPRUCE_PLANKS);
		for (int x=-15; x<=-8; x++) {
			c.put(x,4,10,DARK);
			c.stair(x,4,11,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			c.put(x,3,12,HALF);
		}
		for (int x : new int[]{-15,-8}) {
			pier(x,11,3);
			c.box(x,3,8,x,3,11,BEAM);
			hall.corbel(x,2,10,STEP,Direction.SOUTH);
		}
		// A folded stretcher at the open doors. Keep its carry path clear to each bay.
		c.box(-14,1,11,-13,1,11,Blocks.WOOL.white());
		for (int x=-14; x<=-13; x++) hall.shutter(x,1,12,Blocks.OAK_TRAPDOOR);
		lantern(-11,3,10,4);
		for (int x : new int[]{-18,-14,-10}) {
			sleepingMat(hall.at(x,-3,0),0);
			c.put(x+2,1,-3,Blocks.BARREL);
			c.put(x+2,2,-3,x==-14 ? Blocks.POTTED_LILY_OF_THE_VALLEY : Blocks.LANTERN);
			c.box(x-1,5,-3,x-1,5,1,BEAM);
			c.box(x-1,3,-3,x-1,4,-2,Blocks.WOOL.white());
			c.put(x-1,4,-1,GREEN);
			c.box(x-1,6,1,x-1,9,1,Blocks.SPRUCE_FENCE);
			lantern(x-1,4,1,5);
		}
		c.box(-19,1,5,-16,1,6,Blocks.POLISHED_ANDESITE);
		c.put(-18,2,6,Blocks.BREWING_STAND);
		c.put(-17,2,5,Blocks.POTTED_BROWN_MUSHROOM);
		c.put(-16,1,5,Blocks.WATER_CAULDRON);
		c.put(-19,2,6,Blocks.LANTERN);
		c.box(-9,1,5,-7,1,6,BEAM);
		c.put(-8,2,5,Blocks.POTTED_AZURE_BLUET);
		hall.workstation(-7,2,6,Blocks.LOOM);
		hall.workstation(-9,2,6,Blocks.BARREL);
		for(int x : new int[]{-16,-10}) {
			c.box(x,6,-3,x,6,7,BEAM);
			lantern(x,4,4,6);
		}
	}

	private void kitchens() {
		floor(6,-10,19,9);
		roof(hall.at(6,-4,3),7,1,15,5,Blocks.SPRUCE_STAIRS);
		// South-facing dormer over the serving hatch. A light shaft cuts through the pitched roof.
		c.box(11,6,-2,13,9,0,Blocks.AIR);
		c.box(10,6,1,14,8,1,LIME);
		c.box(10,6,2,14,6,2,BEAM);
		for (int s : SIDES) {
			c.box(12+2*s,6,-1,12+2*s,9,1,POST);
			for (int d=1; d<=3; d++) {
				int x=12+d*s, y=11-d;
				c.box(x,y-1,-2,x,y-1,2,BEAM);
				for (int z=-2; z<=2; z++) c.stair(x,y,z,STEP,s<0 ? Direction.EAST : Direction.WEST);
			}
		}
		c.box(12,10,-3,12,11,2,DARK);
		c.put(12,9,1,c.lamp);
		for (int x=11; x<=13; x++) for(int y=7; y<=8; y++) hall.across(x,y,1,Blocks.GLASS_PANE);
		for (int x : new int[]{9,15}) casement(hall.at(x,-10,2),1,false);
		for (int z : new int[]{-7,-1}) casement(hall.at(19,z,3),1,true);
		c.box(7,5,2,19,5,2,BEAM);
		c.box(7,1,2,10,4,2,LIME);
		c.box(14,1,2,18,1,2,BEAM);
		for (int x : new int[]{10,14,18}) pier(x,2,5);
		// Bread oven and a single tall chimney with an offset stone cap.
		c.box(14,1,-9,16,5,-8,Blocks.STONE_BRICKS);
		c.box(14,6,-9,15,13,-8,Blocks.BRICKS);
		for (int y : new int[]{9,12,14}) c.box(14,y,-9,15,y,-8,Blocks.STONE_BRICKS);
		c.box(14,15,-9,15,15,-8,Blocks.BRICK_SLAB);
		hall.workstation(15,1,-8,Blocks.SMOKER);
		hall.workstation(14,1,-8,Blocks.FURNACE);
		for (int x=14; x<=16; x++) hall.corbel(x,3,-7,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
		c.box(8,1,-9,13,1,-9,BEAM);
		c.put(11,1,-9,Blocks.WATER_CAULDRON);
		c.put(9,2,-9,Blocks.POTTED_FERN);
		c.put(13,2,-9,Blocks.LANTERN);
		c.box(10,1,-5,14,1,-4,BOARD);
		c.put(11,2,-5,Blocks.CAKE);
		c.put(14,2,-4,Blocks.PUMPKIN);
		for (int x : new int[]{10,12,14}) c.stair(x,1,-3,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.box(8,6,-5,18,6,-5,BEAM);
		for (int x : new int[]{9,16}) lantern(x,4,-5,6);
		c.put(16,2,2,Blocks.CAKE);
		c.put(15,2,2,Blocks.LANTERN);
		// Covered benches face a serving hatch. Leave the aisle from the stores open.
		for (int x=7; x<=20; x++) for(int z=3; z<=11; z++) {
			int h=5-(z-3)/3;
			if (z%3==2) c.stair(x,h,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			else c.put(x,h,z,x==7 || x==20 ? DARK : Blocks.SPRUCE_PLANKS);
		}
		for (int x : new int[]{7,14,19}) pier(x,9,3);
		c.box(7,3,9,19,3,9,BEAM);
		c.box(7,1,9,10,2,9,LIME);
		c.box(7,2,9,10,2,9,BEAM);
		for (int x=8; x<=10; x++) hall.shutter(x,2,10,Blocks.DARK_OAK_TRAPDOOR);
		c.box(8,0,10,14,0,10,Blocks.COBBLESTONE);
		hall.workstation(11,1,10,Blocks.CHEST);
		c.put(10,1,10,Blocks.BARREL);
		hall.hanging(13,2,9);
		for (int y : new int[]{1,2}) {
			c.box(8,y,3,8,y,7,Blocks.SPRUCE_PLANKS);
			for(int z : new int[]{3,5,6}) hall.at(8,z,3).workstation(0,y,0,Blocks.BARREL);
		}
		c.box(9,1,3,10,2,4,Blocks.HAY_BLOCK);
		for (int x=15; x<=18; x++) c.stair(x,1,8,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.put(18,1,4,Blocks.WATER_CAULDRON);
		lantern(16,3,6,4);
	}

	private void apron() {
		// The road widens where two bearers can set a stretcher down outside the lodge.
		for (int z=12; z<=18; z++) for (int x=-8; x<=8; x++) {
			if (Math.abs(x)+z>18 || z==12 && x<=-8) continue;
			c.put(x,1,z,Blocks.AIR);
			c.put(x,0,z,Math.abs(x)+z==18 ? Blocks.MOSSY_STONE_BRICKS :
					RealmLandscape.noise(x,z,3)<-.1 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
		}
		for (int s:SIDES) {
			int x=4*s;
			c.box(x,0,12,x,1,13,Blocks.MOSSY_STONE_BRICKS);
			c.put(x,2,12,Blocks.AZALEA_LEAVES);
			c.put(x,2,13,Blocks.LANTERN);
		}
		// Raised physic garden and a low border, with stepping stones up to the porch.
		for (int x=-16; x<=-7; x++) {
			if (x==-11 || x==-10) {
				c.box(x,0,13,x,0,16,Blocks.GRAVEL);
				c.box(x,1,13,x,1,16,Blocks.AIR);
				continue;
			}
			c.box(x,0,14,x,0,15,Blocks.MOSS_BLOCK);
			c.put(x,1,14,x%3==0 ? Blocks.FERN : Blocks.AZURE_BLUET);
			c.put(x,1,15,x%2==0 ? Blocks.AZALEA : Blocks.OXEYE_DAISY);
			c.put(x,1,16,Blocks.MOSSY_COBBLESTONE_SLAB);
		}
		// A paused supply cart. Exposed end grain reads as the axle through each wheel.
		c.box(8,1,12,10,1,14,BOARD);
		for (int x:new int[]{7,11}) {
			c.state(x,1,13,Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
			c.box(x,1,14,x,1,17,Blocks.SPRUCE_SLAB);
		}
		c.put(8,2,12,Blocks.BARREL);
		c.put(9,2,12,Blocks.HAY_BLOCK);
		c.put(10,2,13,Blocks.PUMPKIN);
	}

	/** An old pollard. The cut stem reaches over the ridge, the surviving low fork shades the porch. */
	private void oak() {
		branch(-11,1,-10,-20,0,-6,2);
		branch(-11,2,-10,-14,0,-16,2);
		branch(-10,2,-10,-4,0,-15,2);
		branch(-11,0,-10,-11,9,-10,4);
		branch(-11,8,-10,-9,17,-8,3);
		branch(-10,14,-9,-6,24,-10,3);
		branch(-6,24,-10,-2,30,-8,2);
		branch(-10,9,-10,-16,13,-5,2);
		branch(-16,13,-5,-17,16,5,2);
		branch(-17,16,5,-13,17,13,1);
		branch(-17,16,5,-22,19,7,1);
		branch(-9,16,-8,-11,22,1,3);
		branch(-11,22,1,-4,24,9,2);
		branch(-4,24,9,1,22,14,1);
		branch(-11,22,1,-17,25,-3,2);
		branch(-7,22,-9,3,20,-7,2);
		branch(3,20,-7,12,23,-4,2);
		branch(3,20,-7,9,20,4,1);
		branch(-5,25,-10,1,26,-14,2);
		for (int[] lobe : CROWN) leaves(lobe);
		// Three distinct pendants give the night watch a bearing from the approach.
		lantern(-13,9,13,17);
		lantern(-17,12,5,16);
		lantern(1,16,14,22);
	}

	private static final int[][] CROWN = {
			{-14,18,12,6,5,3}, {-9,18,13,5,5,3}, {-20,19,6,5,6,3},
			{-17,20,1,7,6,4}, {-16,24,-4,8,7,5}, {-18,20,-9,5,5,3},
			{-10,25,5,8,9,5}, {-3,25,9,7,7,4}, {2,23,13,6,5,3},
			{-3,29,-3,9,9,6}, {-8,29,-10,8,7,5}, {0,30,-9,7,6,5},
			{2,27,-13,7,5,3}, {7,24,-7,9,7,5}, {13,23,-3,6,5,4},
			{9,22,4,7,6,4}, {7,20,8,4,4,3}, {0,25,3,8,7,5}
	};

	private void branch(int x,int y,int z,int u,int h,int v,int r) {
		for (int i=1-r; i<r; i++) for (int j=1-r; j<r; j++) {
			if (i*i+j*j >= r*r) continue;
			Block bark = i+j <= -r+1 && r>=3 ? Blocks.DARK_OAK_WOOD : Blocks.OAK_WOOD;
			c.line(x+i,y,z+j,u+i,h,v+j,bark);
			if (Math.max(Math.abs(x-u),Math.abs(z-v)) > h-y)
				c.line(x+i,y+1,z+j,u+i,h+1,v+j,bark);
		}
	}

	private void leaves(int[] l) {
		int x=l[0],y=l[1],z=l[2],a=l[3],b=l[4],h=l[5];
		if (!c.near(x-a,z-b,x+a,z+b)) return;
		for (int u=Math.max(x-a,c.minX); u<=Math.min(x+a,c.minX+15); u++)
			for (int v=Math.max(z-b,c.minZ); v<=Math.min(z+b,c.minZ+15); v++) {
				if (Math.abs(u)>24 || Math.abs(v)>18 || Math.abs(u)+Math.abs(v)>35) continue;
				double wash=RealmLandscape.noise(u+y,v,3);
				double edge=1-(u-x)*(u-x)/(double)(a*a)-(v-z)*(v-z)/(double)(b*b)+.27*wash;
				if(edge<=0) continue;
				int rise=(int)Math.round(h*Math.sqrt(edge));
				int base=y-(rise+1)/2;
				c.box(u,base,v,u,y+rise,v,wash<-.35 ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES);
				if (edge<.28 && wash>.15) c.box(u,base-1,v,u,base,v,Blocks.AZALEA_LEAVES);
				if (edge<.15 && wash>.36) c.put(u,base-2,v,Blocks.FLOWERING_AZALEA_LEAVES);
			}
	}
}
