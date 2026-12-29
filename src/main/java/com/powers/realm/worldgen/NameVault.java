package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A barrel vault cut into solid rock. The rubbing on the lid is the only blue stone in the room.
 * The timber name plates survive in the niches out of reach of water from the birches. */
final class NameVault {
	private static final Block BRICK = Blocks.STONE_BRICKS;
	private static final Block BROKEN = Blocks.CRACKED_STONE_BRICKS;
	private static final Block CUT = Blocks.CHISELED_STONE_BRICKS;
	private static final Block DAMP = Blocks.MOSSY_STONE_BRICKS;
	private static final Block RUBBLE = Blocks.MOSSY_COBBLESTONE;
	private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
	private static final Block SLAB = Blocks.STONE_BRICK_SLAB;
	private static final Block GREY = Blocks.POLISHED_ANDESITE;
	private static final Block DARK = Blocks.TUFF_BRICKS;
	private static final Block EDGE = Blocks.TUFF_BRICK_STAIRS;
	private static final Block LEAD = Blocks.POLISHED_DEEPSLATE;
	private static final Block SMOOTH = Blocks.SMOOTH_STONE;
	private static final int[] SIDES = {-1,1};
	private static final int[] CEILING = {15,15,15,14,14,13,12,11,10,9,8,7};

	private final KingdomCanvas c;
	private final KingdomLot room;

	private NameVault(KingdomCanvas c) {
		this.c=c;
		room=new KingdomLot(c,0,0,0);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(-13,-14,13,14)) new NameVault(c).build();
	}

	private void build() {
		if (c.near(-11,-11,11,11)) {
			shell();
			for (int z : new int[]{-9,-3,3,9}) rib(z);
		}
		for (int s : SIDES) {
			var aisle=room.at(s*12,0,s<0 ? 3 : 1);
			if (aisle.near(-10,0,10,4)) niches(aisle,s);
		}
		if (c.near(-9,-14,9,-9)) headwall();
		if (c.near(-9,9,9,14)) entrance();
		if (c.near(-5,-5,5,5)) bier();
	}

	/** A dark central seam, lighter returns and a pair of damp courses at the spring of the arch. */
	private void shell() {
		for (int x=-11; x<=11; x++) {
			if (!c.near(x,-11,x,11)) continue;
			int d=Math.abs(x), top=CEILING[d];
			c.box(x,1,-10,x,top-1,10,Blocks.AIR);
			c.box(x,top,-10,x,top,10,d<=2 ? DARK : BRICK);
			for (int z : new int[]{-11,11}) {
				c.box(x,1,z,x,top,z,BRICK);
				c.box(x,1,z,x,2,z,d>=6 ? DAMP : DARK);
				c.put(x,6,z,GREY);
			}
			for (int z=Math.max(c.minZ,-10); z<=Math.min(c.minZ+15,10); z++) {
				double patch=RealmLandscape.noise(x,z,4);
				int end=Math.abs(z);
				Block floor=patch>.42 ? Blocks.ANDESITE : BRICK;
				if (d>7 || end>8) floor=patch>.21 ? Blocks.GRAVEL : patch<-.19 ? RUBBLE : BROKEN;
				if (d==6 && end<=7 || end==7 && d<=6) floor=GREY;
				c.put(x,0,z,floor);
				if (d>2 && patch<-.27) c.put(x,top,z,d>=8 ? DAMP : BROKEN);
			}
		}
		// The lighter inlay survives as short, related fragments, with debris at the edge of the aisle.
		c.box(-6,0,4,-6,0,6,Blocks.DIORITE);
		c.box(-5,0,6,-4,0,6,Blocks.POLISHED_DIORITE);
		c.put(-3,0,7,Blocks.DIORITE);
		c.box(3,0,7,5,0,7,Blocks.DIORITE);
		c.put(6,0,6,Blocks.POLISHED_DIORITE);
		c.box(6,0,-5,6,0,-3,Blocks.DIORITE);
		c.put(5,0,-6,Blocks.DIORITE);
		c.put(-5,0,-7,Blocks.POLISHED_DIORITE);
		c.box(-4,0,-7,-2,0,-7,Blocks.DIORITE);
	}

	private void rib(int z) {
		if (!c.near(-11,z-1,11,z+1)) return;
		for (int s : SIDES) {
			c.box(9*s,1,z-1,11*s,7,z+1,DARK);
			c.box(8*s,1,z,9*s,6,z,BRICK);
			c.box(8*s,1,z-1,10*s,1,z+1,DAMP);
			for (int i : SIDES) {
				c.stair(8*s,2,z+i,STEP,s<0 ? Direction.WEST : Direction.EAST);
				c.put(9*s,5,z+i,CUT);
				room.corbel(8*s,6,z+i,EDGE,s<0 ? Direction.WEST : Direction.EAST);
			}
			c.box(8*s,7,z-1,10*s,7,z+1,GREY);
			c.put(8*s,5,z,Blocks.CHISELED_TUFF_BRICKS);
			for (int d=1; d<=8; d++) {
				int top=CEILING[d];
				c.box(d*s,top-2,z,d*s,top-1,z,DARK);
				if (d>2) room.corbel(d*s,top-3,z,EDGE,s<0 ? Direction.WEST : Direction.EAST);
			}
		}
		c.box(0,13,z,0,14,z,CUT);
		c.put(0,12,z,SLAB);
	}

	private void niches(KingdomLot p,int side) {
		p.box(-10,1,0,10,6,0,BROKEN);
		for (int i : new int[]{-6,0,6}) {
			var bay=p.at(i,0,0);
			bay.box(-1,1,0,1,5,0,BRICK);
			bay.box(-1,1,1,1,1,1,DAMP);
			for (int x : SIDES) {
				bay.corbel(x,5,1,STEP,x<0 ? Direction.WEST : Direction.EAST);
				bay.put(x,2,1,Blocks.STONE_BRICK_WALL);
				bay.put(x,4,1,CUT);
			}
			bay.put(0,5,1,CUT);
			plaque(bay,0,3,0,i+side>0);
			if (i==0) {
				bay.put(0,1,2,Blocks.SMOOTH_STONE_SLAB);
				bay.put(-1,1,2,Blocks.MOSSY_COBBLESTONE_SLAB);
				bay.put(0,2,1,Blocks.DECORATED_POT);
			} else if (i>0) {
				bay.put(0,2,1,side>0 ? Blocks.POTTED_BLUE_ORCHID : Blocks.FLOWER_POT);
				bay.put(1,1,2,Blocks.MOSSY_STONE_BRICK_SLAB);
			} else {
				bay.put(0,1,2,Blocks.POLISHED_TUFF);
				bay.put(0,2,2,side<0 ? Blocks.POTTED_BROWN_MUSHROOM : Blocks.CANDLE);
			}
		}
	}

	/** A weathered backing board and three raised marks survive in place of lettering. */
	private void plaque(KingdomLot p,int x,int y,int z,boolean worn) {
		Block board=worn ? Blocks.SPRUCE_PLANKS : Blocks.OAK_PLANKS;
		for (int i=-1; i<=1; i++) {
			p.put(x+i,y,z,board);
			p.workstation(x+i,y,z+1,i==0 ? Blocks.DARK_OAK_BUTTON : Blocks.SPRUCE_BUTTON);
		}
	}

	private void entrance() {
		// The caller opens the hillside at Z +14. Keep the whole five-by-four passage clear.
		c.box(-3,0,11,3,6,14,BRICK);
		c.box(-2,1,11,2,4,14,Blocks.AIR);
		c.box(-1,5,11,1,5,14,Blocks.AIR);
		c.box(-1,0,10,1,0,14,Blocks.ANDESITE);
		for (int s : SIDES) {
			c.box(s*3,1,10,s*4,5,10,DARK);
			c.put(s*3,4,10,CUT);
			room.corbel(s*2,5,10,STEP,s<0 ? Direction.WEST : Direction.EAST);
			plaque(room.at(s*6,11,2),0,3,0,s>0);
			c.box(s*5,1,10,s*7,1,10,DAMP);
			c.put(s*6,2,10,Blocks.MOSSY_STONE_BRICK_SLAB);
		}
		c.box(-2,6,10,2,6,10,GREY);
		c.put(0,6,10,CUT);
	}

	private void headwall() {
		// The broken central recess gives onto the bright passage beyond the crypt.
		c.box(-5,1,-14,5,10,-11,DARK);
		c.box(-3,1,-13,3,8,-10,Blocks.AIR);
		c.box(-3,0,-13,3,0,-10,GREY);
		c.box(-2,1,-13,2,6,-13,BRICK);
		c.box(-1,1,-14,1,4,-13,Blocks.AIR);
		c.box(-3,1,-12,-2,1,-12,SMOOTH);
		c.put(2,1,-12,SMOOTH);
		c.put(-2,2,-12,Blocks.DECORATED_POT);
		c.put(-3,2,-12,Blocks.CANDLE);
		c.put(2,2,-12,Blocks.POTTED_BLUE_ORCHID);
		c.box(-2,7,-13,2,7,-12,DARK);
		c.put(0,6,-12,CUT);
		for (int s : SIDES) {
			c.box(4*s,1,-10,4*s,7,-10,BRICK);
			c.box(4*s,1,-10,4*s,2,-10,RUBBLE);
			c.put(4*s,6,-10,CUT);
			room.corbel(3*s,7,-10,STEP,s<0 ? Direction.WEST : Direction.EAST);
			room.corbel(2*s,8,-10,STEP,s<0 ? Direction.WEST : Direction.EAST);
			c.box(5*s,1,-10,7*s,1,-10,DAMP);
			plaque(room.at(6*s,-11,0),0,4,0,s<0);
			c.put(6*s,5,-10,SLAB);
			c.put(5*s,2,-10,Blocks.FLOWER_POT);
		}
		c.box(-2,9,-10,3,9,-10,BRICK);
		c.put(-3,9,-10,BROKEN);
		c.put(0,9,-10,CUT);
		c.box(-7,1,-9,-6,1,-9,DARK);
		room.workstation(-6,2,-9,Blocks.CHEST);
		c.put(-7,2,-9,Blocks.CANDLE);
		c.box(6,1,-9,7,1,-9,RUBBLE);
		c.put(6,2,-9,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	private void bier() {
		c.box(-3,1,-4,3,1,4,DARK);
		c.box(-2,2,-4,2,2,4,GREY);
		c.box(-1,3,-3,1,3,3,SMOOTH);
		for (int s : SIDES) {
			Direction in=s<0 ? Direction.EAST : Direction.WEST;
			for (int z=-3; z<=3; z++) {
				c.stair(s*4,1,z,STEP,in);
				c.stair(s*3,2,z,STEP,in);
			}
			c.put(0,2,4*s,CUT);
			c.box(-1,3,3*s,1,3,3*s,BRICK);
			c.put(0,3,2*s,Blocks.POLISHED_DIORITE);
			c.put(s,3,0,CUT);
			for (int t : SIDES) {
				int x=3*s,z=4*t;
				c.put(x,1,z,LEAD);
				c.box(x,2,z,x,4,z,BRICK);
				c.put(x,3,z,CUT);
				c.put(x,5,z,Blocks.SMOOTH_STONE_SLAB);
				room.at(x,z,t<0 ? 2 : 0).workstation(0,4,1,Blocks.WALL_TORCH);
			}
		}
		c.put(0,3,0,Blocks.LAPIS_BLOCK);
		// Pendant and lifting chain. Keep the sightline to the stone open from both long sides.
		c.box(0,10,0,0,14,0,Blocks.IRON_CHAIN);
		c.put(0,9,0,SMOOTH);
		for (int i=0; i<4; i++) room.at(0,0,i).workstation(0,9,1,Blocks.WALL_TORCH);
	}
}
