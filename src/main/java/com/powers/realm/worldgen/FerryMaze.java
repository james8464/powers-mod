package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.PineCatacombs.BED;
import static com.powers.realm.worldgen.PineCatacombs.BRICK;
import static com.powers.realm.worldgen.PineCatacombs.CHIP;
import static com.powers.realm.worldgen.PineCatacombs.CUT;
import static com.powers.realm.worldgen.PineCatacombs.DARK;
import static com.powers.realm.worldgen.PineCatacombs.GREEN;
import static com.powers.realm.worldgen.PineCatacombs.PALE;
import static com.powers.realm.worldgen.PineCatacombs.SIDES;
import static com.powers.realm.worldgen.PineCatacombs.STAMP;
import static com.powers.realm.worldgen.PineCatacombs.arch;
import static com.powers.realm.worldgen.PineCatacombs.battered;

/** The right wall leads a traveller out of the east cell, past the burials and
 * through the old toll gate. None of the five abandoned headings rejoins it. */
final class FerryMaze {
	private record Run(int left,int north,int right,int south) {
		int distance(int x,int z) {
			return Math.max(Math.max(left-x,x-right),Math.max(north-z,z-south));
		}
	}

	private static final Run[] CUTS={
			new Run(18,104,27,104),new Run(18,83,18,104),
			new Run(6,92,33,92),new Run(33,69,33,92),
			new Run(22,77,45,77),new Run(45,60,45,77),
			new Run(13,60,45,60),new Run(27,51,27,60)
	};

	private FerryMaze() {}

	static void paint(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=3;
			for (var run:CUTS) d=Math.min(d,run.distance(x,z));
			if (d<=2) tunnel(c,x,z,d);
		}
		if (c.near(24,100,31,108)) cell(c);

		arch(new KingdomLot(c,18,98,0),49,false,false);
		arch(new KingdomLot(c,25,92,1),49,false,false);
		arch(new KingdomLot(c,33,85,0),49,false,false);
		arch(new KingdomLot(c,39,77,1),49,false,false);
		arch(new KingdomLot(c,45,69,0),49,false,false);
		arch(new KingdomLot(c,37,60,1),49,false,false);
		arch(new KingdomLot(c,27,55,0),49,false,true);

		if (c.near(3,89,10,95)) bier(new KingdomLot(c,6,92,1));
		if (c.near(15,80,21,87)) collapse(new KingdomLot(c,18,83,2));
		if (c.near(19,74,25,80)) tablets(new KingdomLot(c,22,77,1));
		if (c.near(30,66,36,72)) gate(new KingdomLot(c,33,69,2));
		if (c.near(9,57,17,63)) oars(new KingdomLot(c,13,60,1));

		c.put(19,53,89,Blocks.COBWEB);
		c.put(11,52,93,Blocks.COBWEB);
		c.put(26,53,76,Blocks.COBWEB);
		c.put(44,53,74,Blocks.COBWEB);
		c.put(16,53,61,Blocks.COBWEB);
		turn(c,18,92,false);
		turn(c,33,77,true);
		turn(c,27,60,true);
		well(c,33,92);
		well(c,45,77);
		well(c,45,60);
	}

	private static void tunnel(KingdomCanvas c,int x,int z,int d) {
		if (d==2) {
			for (int y=49;y<=55;y++) c.put(x,y,z,y==49?BED:y==54?DARK:battered(x,y,z));
			return;
		}
		boolean late=z<68;
		int crown=d==1?54:55;
		c.box(x,50,z,x,crown-1,z,Blocks.AIR);
		c.put(x,crown,z,d==0?late?PALE:BRICK:battered(x,53,z));
		var flags=battered(x,49,z);
		if (d==0) flags=late?Blocks.SMOOTH_SANDSTONE:Blocks.ANDESITE;
		else if (late && flags==BRICK) flags=Blocks.SMOOTH_STONE;
		c.put(x,49,z,flags);
	}

	private static void turn(KingdomCanvas c,int x,int z,boolean open) {
		c.put(x,49,z,CUT);
		c.put(x,55,z,open?Blocks.OCHRE_FROGLIGHT:Blocks.SHROOMLIGHT);
		c.put(x,54,z,Blocks.COPPER_GRATE.waxed().exposed());
		for (int s:SIDES) {
			c.put(x+s,54,z,PALE);
			c.put(x,54,z+s,PALE);
		}
	}

	private static void well(KingdomCanvas c,int x,int z) {
		c.put(x,48,z,Blocks.OCHRE_FROGLIGHT);
		c.put(x,49,z,Blocks.COPPER_GRATE.waxed().weathered());
	}

	private static void cell(KingdomCanvas c) {
		c.box(24,49,101,30,55,107,BRICK);
		c.box(25,50,102,29,54,106,Blocks.AIR);
		c.box(24,50,103,24,53,105,Blocks.AIR);
		c.box(24,49,103,28,49,105,Blocks.SMOOTH_STONE);
		c.put(27,48,104,Blocks.LODESTONE);
		c.put(27,49,104,STAMP);
		var p=new KingdomLot(c,27,104,0);
		for (int side:SIDES) {
			c.box(25,50,104+side*2,29,50,104+side*2,BED);
			c.box(25,54,104+side*2,29,54,104+side*2,DARK);
			c.put(24,51,104+2*side,CUT);
			c.put(30,52,104+2*side,CUT);
			p.corbel(-3,53,side,Blocks.STONE_BRICK_STAIRS,side<0?Direction.NORTH:Direction.SOUTH);
			for (int x:new int[]{25,29}) c.box(x,51,104+2*side,x,53,104+2*side,Blocks.STONE_BRICK_WALL);
		}
		c.box(30,51,103,30,53,105,DARK);
		c.put(31,52,104,Blocks.SHROOMLIGHT);
		c.put(30,52,104,Blocks.COPPER_GRATE.waxed().weathered());
		c.box(26,51,106,28,51,106,Blocks.SPRUCE_SLAB);
		c.put(26,51,102,Blocks.POTTED_BROWN_MUSHROOM);
		c.put(28,51,102,Blocks.FLOWER_POT);
		c.put(27,54,102,Blocks.COBWEB);
		c.put(24,54,104,CUT);
		c.put(24,49,104,DARK);
	}

	private static void bier(KingdomLot p) {
		p.box(-2,49,1,2,54,3,BED);
		p.box(-1,51,1,1,53,2,Blocks.AIR);
		p.box(-1,50,0,1,50,1,DARK);
		p.box(-1,51,0,1,51,0,Blocks.STONE_BRICK_SLAB);
		p.put(-1,51,1,Blocks.FLOWER_POT);
		p.put(0,52,3,CUT);
		p.put(0,53,2,Blocks.COBWEB);
		p.put(1,51,1,Blocks.LANTERN);
	}

	private static void collapse(KingdomLot p) {
		p.box(-1,50,0,1,53,1,Blocks.COBBLESTONE);
		p.box(-1,51,0,0,52,0,BED);
		p.put(1,50,-1,Blocks.MOSS_BLOCK);
		p.put(1,51,-1,Blocks.BROWN_MUSHROOM);
		p.put(0,50,-1,Blocks.COBBLESTONE_SLAB);
		p.put(-1,50,-2,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-1,52,-1,Blocks.COBWEB);
		p.put(1,53,-2,Blocks.COBWEB);
	}

	private static void tablets(KingdomLot p) {
		p.box(-2,50,0,2,54,2,DARK);
		for (int i=-1;i<=1;i++) {
			p.box(i,51,0,i,53,0,i==0?CHIP:PALE);
			p.put(i,52,0,i==1?GREEN:CUT);
			p.put(i,50,-1,Blocks.TUFF_SLAB);
		}
		p.put(-1,53,-1,Blocks.COBWEB);
		p.put(0,54,-1,Blocks.SHROOMLIGHT);
	}

	private static void gate(KingdomLot p) {
		p.box(-1,50,1,1,53,3,Blocks.AIR);
		p.box(-1,50,3,1,53,3,PALE);
		p.put(0,52,3,Blocks.OCHRE_FROGLIGHT);
		for (int x=-1;x<=1;x++) for (int y=50;y<=53;y++) p.across(x,y,0,Blocks.IRON_BARS);
		p.put(0,51,0,GREEN);
		p.box(-1,54,0,1,54,0,DARK);
	}

	private static void oars(KingdomLot p) {
		p.box(-2,49,-1,2,54,3,DARK);
		p.box(-1,50,-1,1,53,2,Blocks.AIR);
		p.box(-1,50,3,1,53,3,Blocks.OCHRE_FROGLIGHT);
		p.box(-1,50,2,1,53,2,Blocks.STAINED_GLASS.yellow());
		for (int s:SIDES) {
			p.box(s,50,0,s,52,0,Blocks.SPRUCE_FENCE);
			p.put(s,53,0,Blocks.STRIPPED_OAK_WOOD);
			p.put(s,50,-1,Blocks.SPRUCE_STAIRS);
		}
		p.put(0,51,1,Blocks.IRON_CHAIN);
		p.hanging(0,50,1);
		p.box(0,52,1,0,54,1,Blocks.IRON_CHAIN);
	}
}
