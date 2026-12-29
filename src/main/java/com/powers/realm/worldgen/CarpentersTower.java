package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The masons are filling in the last bay beneath a working signal. The east lift serves
 * the unfinished wall. A separate stair stays open all the way up from the street. */
final class CarpentersTower {
	private static final Block ASHLAR = Blocks.STONE_BRICKS;
	private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
	private static final Block PIER = Blocks.DARK_OAK_LOG;
	private static final Block OAK = Blocks.STRIPPED_OAK_WOOD;
	private static final Block FIR = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block DECK = Blocks.SPRUCE_PLANKS;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block CAP = Blocks.DARK_OAK_SLAB;
	private static final Block BRACE = Blocks.DARK_OAK_STAIRS;
	private static final int[] SIDES = {-1, 1};
	private final KingdomCanvas c;
	private final KingdomLot front;

	private CarpentersTower(KingdomCanvas c) {
		this.c = c;
		this.front = new KingdomLot(c, 0, 0, 0);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(-12,-12,12,12)) new CarpentersTower(c.finished()).build();
	}

	private void build() {
		yard();
		c.box(-6,0,-6,6,0,6,Blocks.STONE);
		c.box(-5,0,-5,5,0,5,Blocks.POLISHED_ANDESITE);
		c.box(-5,1,-5,5,3,5,Blocks.AIR);
		for (int turn=0; turn<4; turn++) {
			var wall = front.at(0,0,turn);
			if (!wall.near(-7,6,7,8)) continue;
			masonry(wall,turn);
			timber(wall,turn);
		}
		door();
		stairs();
		workshop();
		if (c.near(5,-5,9,5)) staging();
		signal();
		if (c.near(3,0,12,4)) derrick();
	}

	/** Stone plinth, battered corner ribs, and raised bands casting a shadow across the rubble. */
	private void masonry(KingdomLot p,int side) {
		p.box(-6,1,6,6,2,6,Blocks.STONE);
		p.box(-4,3,6,4,10,6,Blocks.COBBLESTONE);
		p.box(-4,12,6,4,22,6,Blocks.COBBLESTONE);
		for (int i : SIDES) {
			p.box(i*5,1,6,i*6,23,6,ASHLAR);
			p.box(i*5,1,7,i*6,9,7,ASHLAR);
			p.box(i*5,12,7,i*6,20,7,ASHLAR);
			p.box(i*4,1,7,i*6,1,7,Blocks.POLISHED_ANDESITE);
			p.box(i*4,2,7,i*4,3,7,Blocks.ANDESITE_WALL);
			p.box(i*5,1,8,i*6,2,8,ASHLAR);
			for (int u=5; u<=6; u++) {
				p.stair(i*u,3,8,STEP,Direction.NORTH);
				p.corbel(i*u,9,8,STEP,Direction.NORTH);
				p.put(i*u,10,8,ASHLAR);
				p.stair(i*u,11,8,STEP,Direction.NORTH);
				p.stair(i*u,21,7,STEP,Direction.NORTH);
			}
			for (int y : new int[]{5,16}) p.put(i*5,y,7,Blocks.CHISELED_STONE_BRICKS);
			p.box(i*3,12,7,i*3,19,7,PIER);
			p.corbel(i*3,20,7,BRACE,Direction.NORTH);
		}
		for (int x=-4; x<=4; x++) {
			p.put(x,4,7,Blocks.STONE_BRICK_SLAB);
			p.corbel(x,10,7,STEP,Direction.NORTH);
			p.stair(x,12,7,STEP,Direction.NORTH);
		}
		p.box(-6,11,6,6,11,7,ASHLAR);
		p.box(-6,23,6,6,23,7,FIR);
		if (side!=0) lancet(p,0,5,4);
		if (side==0 || side==2) {
			lancet(p,-1,15,5);
			lancet(p,1,15,5);
			p.box(-2,21,7,2,21,7,OAK);
			p.put(0,20,7,c.trim);
		} else {
			lancet(p,0,15,4);
			p.box(-1,20,7,1,20,7,Blocks.STONE_BRICK_SLAB);
		}
	}

	private void lancet(KingdomLot p,int x,int y,int h) {
		p.put(x,y-1,6,Blocks.SMOOTH_STONE);
		p.put(x,y-1,7,Blocks.STONE_BRICK_SLAB);
		for (int n=0; n<h; n++) p.across(x,y+n,6,n==h-1 ? Blocks.STAINED_GLASS_PANE.orange() : Blocks.GLASS_PANE);
		p.corbel(x,y+h,7,STEP,Direction.NORTH);
		p.put(x,y+h,6,ASHLAR);
	}

	private void timber(KingdomLot p,int side) {
		// The cap and the two girts went up before the infill. On the east only the low courses are laid.
		p.box(-6,24,6,6,24,6,DARK);
		for (int x : new int[]{-6,-4,0,4,6}) p.box(x,25,6,x,35,6,PIER);
		for (int x=-5; x<=5; x++) {
			if (x==0 || Math.abs(x)==4) continue;
			int top=side==3 ? 25+(5-x)/2 : side==0 && x>0 ? 33-x : 34;
			p.box(x,25,6,x,top,6,side==3 ? ASHLAR : Blocks.SMOOTH_SANDSTONE);
			if (side==3) p.put(x,top+1,6,Blocks.STONE_BRICK_SLAB);
		}
		p.box(-6,31,6,6,31,6,FIR);
		p.box(-6,35,6,6,35,6,FIR);
		for (int i : SIDES) {
			if (side!=3 && !(side==0 && i==1)) {
				for (int u=1; u<=3; u++) {
					for (int y=27; y<=29; y++) p.across(i*u,y,6,y==29 ? Blocks.STAINED_GLASS_PANE.orange() : Blocks.GLASS_PANE);
					p.put(i*u,26,7,Blocks.SPRUCE_SLAB);
				}
				p.box(i*4,27,7,i*4,29,7,Blocks.SPRUCE_FENCE);
				p.box(i,30,7,i*4,30,7,FIR);
			}
			// The frame can be seen from both sides through the open top bays.
			for (int j=1; j<=3; j++) p.box(i*j,31+j,7,i*j,32+j,7,FIR);
			p.box(i*6,24,7,i*6,35,7,FIR);
			p.box(i*4,33,7,i*4,35,7,PIER);
			p.corbel(i*4,35,8,BRACE,Direction.NORTH);
		}
		p.box(-4,35,7,4,35,7,DARK);
		p.box(-6,36,7,6,36,7,FIR);
		for (int x=-6; x<=6; x++) {
			if (x%3==0) p.put(x,37,7,PIER);
			else p.across(x,37,7,Blocks.DARK_OAK_FENCE);
		}
		for (int x : new int[]{-6,6}) p.put(x,38,7,Blocks.LANTERN);
	}

	private void door() {
		c.box(-1,0,4,1,0,12,Blocks.SMOOTH_STONE);
		c.box(-1,1,5,1,5,12,Blocks.AIR);
		c.box(-2,1,6,2,4,7,Blocks.AIR);
		c.box(-3,6,6,3,6,7,ASHLAR);
		c.box(-2,7,7,2,7,7,FIR);
		c.box(-1,8,7,1,8,7,c.trim);
		c.put(0,8,7,c.lamp);
		for (int s : SIDES) {
			c.box(s*3,1,6,s*3,5,7,PIER);
			c.box(s*3,1,8,s*3,1,9,ASHLAR);
			c.box(s*3,2,9,s*3,5,9,PIER);
			c.box(s*3,5,8,s*3,5,10,FIR);
			front.corbel(s*2,5,7,BRACE,s<0 ? Direction.WEST : Direction.EAST);
			front.corbel(s*3,4,8,BRACE,Direction.SOUTH);
			front.hanging(s*3,4,10);
			c.box(s*4,2,6,s*4,5,6,ASHLAR);
			c.put(s*3,8,7,Blocks.STONE_BRICK_SLAB);
		}
		c.box(-3,5,9,3,5,9,FIR);
		for (int x=-4; x<=4; x++) {
			Block cloth=Math.abs(x)==3 ? Blocks.WOOL.white() : Blocks.WOOL.orange();
			c.box(x,6,8,x,6,9,cloth);
			c.put(x,5,10,cloth);
			front.shutter(x,5,11,Blocks.OAK_TRAPDOOR);
		}
	}

	/** Two treads wide. Every return has a landing two blocks deep, free of posts and lamps. */
	private void stairs() {
		for (int y : new int[]{12,24,36}) {
			int r=y==36 ? 6 : 5;
			c.box(-r,y,-r,r,y,r,DECK);
			if (y<36) c.box(-2,y,-3,2,y,2,Blocks.AIR);
			else c.box(1,y,-1,2,y,2,Blocks.AIR);
			for (int s : SIDES) {
				c.box(3*s,y-1,-5,3*s,y-1,5,FIR);
				c.box(3*s,y+1,-3,3*s,y+1,2,DARK);
			}
			c.box(-5,y-1,4,5,y-1,4,FIR);
			front.hanging(0,y-2,4);
		}
		for (int y : new int[]{6,18,30}) {
			c.box(-5,y,-5,5,y,-4,DECK);
			c.box(-5,y-1,-4,5,y-1,-4,FIR);
			for (int s : SIDES) {
				c.box(3*s,1,-4,3*s,35,-4,PIER);
				c.box(3*s,1,3,3*s,35,3,PIER);
				front.hanging(4*s,y-2,-4);
			}
		}
		for (int z : new int[]{-3,2}) c.box(0,1,z,0,37,z,PIER);
		for (int flight=0; flight<6; flight++) {
			boolean north=(flight%2==0);
			int side=north ? -1 : 1;
			for (int t=0; t<6; t++) {
				int y=6*flight+t+1, z=north ? 2-t : t-3;
				for (int width=1; width<=2; width++) {
					int x=side*width;
					c.put(x,y-1,z,FIR);
					c.stair(x,y,z,STEP,north ? Direction.NORTH : Direction.SOUTH);
				}
				if (z!=-3 && z!=2) c.box(0,y,z,0,y+1,z,FIR);
				c.put(side*3,y,z,DARK);
				c.stair(side*3,y+1,z,BRACE,north ? Direction.NORTH : Direction.SOUTH);
			}
		}
		for (int x : new int[]{-3,3}) c.put(x,38,-3,Blocks.LANTERN);
		for (int z=-3; z<=2; z++) c.put(0,37,z,FIR);
		for (int x=1; x<=2; x++) front.across(x,37,-2,Blocks.DARK_OAK_FENCE);
	}

	private void workshop() {
		// Cut list and templates below, the joiner's bench above, then a quiet mess under the winch floor.
		c.box(-5,1,-2,-4,1,1,OAK);
		front.at(-4,0,3).workstation(0,2,0,Blocks.LECTERN);
		c.put(-5,2,1,Blocks.LANTERN);
		c.put(-5,2,-1,Blocks.FLOWER_POT);
		c.box(5,1,-3,5,2,1,DECK);
		for (int z : new int[]{-3,-2,0}) front.at(5,z,1).workstation(0,1,0,Blocks.BARREL);
		c.put(5,3,1,Blocks.LANTERN);
		c.box(-5,13,-2,-5,13,2,FIR);
		c.put(-5,13,-1,Blocks.CRAFTING_TABLE);
		c.put(-5,13,1,Blocks.SMITHING_TABLE);
		front.at(-5,0,3).workstation(0,14,0,Blocks.GRINDSTONE);
		c.put(-5,14,-2,Blocks.LANTERN);
		c.box(5,13,-3,5,14,1,Blocks.BOOKSHELF);
		c.put(5,15,0,Blocks.LANTERN);
		c.box(-5,25,-3,-5,25,1,OAK);
		c.put(-5,26,-2,Blocks.CAKE);
		c.put(-5,26,1,Blocks.POTTED_FERN);
		c.stair(-4,25,-3,Blocks.OAK_STAIRS,Direction.NORTH);
		c.stair(-4,25,1,Blocks.OAK_STAIRS,Direction.SOUTH);
		c.put(5,25,-1,Blocks.WATER_CAULDRON);
		c.put(5,25,-2,Blocks.BARREL);
	}

	/** The poles pass clean through both plank walks. A builder can climb straight to either lift. */
	private void staging() {
		var bamboo=Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE,0);
		for (int z : new int[]{-5,5}) {
			c.box(9,1,z,9,31,z,Blocks.SPRUCE_LOG);
			c.put(9,32,z,Blocks.LANTERN);
		}
		for (int y : new int[]{12,24,30}) {
			c.box(7,y,-5,9,y,5,DECK);
			c.box(9,y-1,-5,9,y-1,5,FIR);
			for (int z : new int[]{-5,-2,2,5}) {
				c.box(7,y-1,z,9,y-1,z,FIR);
				c.put(7,y-3,z,DARK);
				c.box(7,y-2,z,8,y-2,z,FIR);
			}
			for (int z=-4; z<=4; z++) {
				if (y==24 && z>=1 && z<=3) continue;
				front.at(9,z,3).across(0,y+1,0,Blocks.SPRUCE_FENCE);
			}
			c.put(7,y+1,-3,Blocks.BARREL);
			c.put(7,y+2,-3,Blocks.LANTERN);
		}
		for (int z : new int[]{-4,0,4}) {
			c.put(8,0,z,Blocks.STONE);
			for (int y=1; y<=30; y++) c.state(8,y,z,bamboo);
		}
		// The receiving opening and incomplete masonry are carried by a lintel across the gap.
		c.box(6,25,1,6,28,3,Blocks.AIR);
		c.box(6,29,1,6,29,3,FIR);
		c.box(5,25,3,5,25,4,ASHLAR);
		c.put(5,26,4,Blocks.STONE_BRICK_SLAB);
	}

	private void signal() {
		for (int s : SIDES) {
			for (int t : SIDES) {
				c.box(4*s,37,4*t,4*s,40,4*t,PIER);
				front.corbel(3*s,39,4*t,BRACE,s<0 ? Direction.WEST : Direction.EAST);
				front.corbel(4*s,39,3*t,BRACE,t<0 ? Direction.NORTH : Direction.SOUTH);
				c.put(s*4,41,t*4,c.roof);
				c.put(s*4,42,t*4,CAP);
			}
			c.box(4*s,40,-5,4*s,40,5,FIR);
			c.box(-5,40,4*s,5,40,4*s,Blocks.STRIPPED_ACACIA_WOOD);
			c.box(-3,41,4*s,3,41,4*s,Blocks.SPRUCE_SLAB);
			front.hanging(-3*s,39,0);
		}
		c.box(-4,40,0,4,40,0,FIR);
		// Copper lantern above the central stringer. The sight line to the city runs down the open front.
		c.box(-1,40,-1,1,40,1,c.roof);
		c.box(-1,41,-1,1,41,1,Blocks.STAINED_GLASS.orange());
		c.put(0,41,0,c.lamp);
		c.box(-1,42,-1,1,42,1,CAP);
		c.put(0,42,0,c.trim);
		c.put(-4,37,1,Blocks.BARREL);
		front.workstation(-4,38,1,Blocks.GRINDSTONE);
	}

	private void derrick() {
		// A short counterweight to port, a braced boom and a suspended load at the delivery gap.
		c.box(4,37,2,4,41,2,PIER);
		c.box(3,40,2,11,40,2,FIR);
		c.box(4,39,2,6,39,2,FIR);
		c.box(5,38,2,6,38,2,PIER);
		for (int i=0; i<3; i++) c.box(6+i,37+i,2,7+i,37+i,2,FIR);
		c.box(3,39,2,3,40,2,Blocks.POLISHED_TUFF);
		c.put(11,40,2,Blocks.SPRUCE_LOG);
		front.workstation(11,41,2,Blocks.GRINDSTONE);
		c.box(11,18,2,11,39,2,Blocks.IRON_CHAIN);
		c.box(11,17,1,11,17,3,FIR);
		for (int z : new int[]{1,3}) {
			c.box(11,14,z,11,16,z,Blocks.IRON_CHAIN);
			c.box(10,13,z,12,13,z,FIR);
			for (int x=10; x<=12; x++) front.at(x,z,z==1 ? 2 : 0).shutter(0,13,1,Blocks.SPRUCE_TRAPDOOR);
		}
		c.box(10,13,2,12,13,2,OAK);
		c.box(10,14,2,12,14,2,ASHLAR);
		c.box(10,15,2,11,15,2,Blocks.STONE_BRICK_SLAB);
	}

	private void yard() {
		for (int x=-12; x<=12; x++) for (int z=-12; z<=12; z++) {
			if (!c.near(x,z,x,z) || Math.abs(x)<=6 && Math.abs(z)<=6) continue;
			if (z< -8 && Math.abs(x)>5 || z>=-8 && Math.abs(x)>10 && z<5) continue;
			double wear=RealmLandscape.noise(x,z,4);
			c.put(x,0,z,wear<-.15 ? Blocks.GRAVEL : wear>.18 ? Blocks.COARSE_DIRT : Blocks.ANDESITE);
			c.put(x,1,z,Blocks.AIR);
		}
		// The western rack holds sawn lengths above damp soil. Each end of the stack shows its cut.
		for (int z : new int[]{-5,-1}) c.box(-12,1,z,-9,1,z,PIER);
		var timber=Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		for (int x=-11; x<=-9; x++) for (int z=-6; z<=1; z++) {
			c.state(x,2,z,timber);
			if (x!=-9) c.state(x,3,z,timber);
		}
		c.box(-8,0,2,-7,0,4,DECK);
		front.at(-8,3,1).workstation(0,1,0,Blocks.CHEST);
		c.put(-8,1,2,Blocks.BARREL);
		c.put(-8,2,2,Blocks.LANTERN);
		c.box(-11,0,7,-9,0,10,FIR);
		c.box(-11,1,8,-9,1,8,OAK);
		front.workstation(-10,1,8,Blocks.STONECUTTER);
		c.put(-9,1,8,Blocks.CRAFTING_TABLE);
		c.put(-11,2,8,Blocks.LANTERN);
		c.box(7,0,7,11,0,11,Blocks.POLISHED_ANDESITE);
		c.box(9,1,7,11,2,8,Blocks.STONE);
		c.box(9,3,7,10,3,7,Blocks.STONE_SLAB);
		c.box(7,1,10,10,1,11,ASHLAR);
		c.box(8,2,10,9,2,11,ASHLAR);
		c.box(7,2,10,7,2,11,Blocks.STONE_BRICK_SLAB);
		c.put(11,1,11,Blocks.WATER_CAULDRON);
	}
}
