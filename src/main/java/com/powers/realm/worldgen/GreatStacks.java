package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The Hub's schoolroom is open to the dome. Two short flights meet over
 * the door of the old store, then a single stair climbs to the first gallery. */
final class GreatStacks {
	static final Block OAK=Blocks.OAK_PLANKS, DARK=Blocks.DARK_OAK_PLANKS;
	static final Block PALE=Blocks.STRIPPED_OAK_WOOD, WALNUT=Blocks.STRIPPED_DARK_OAK_WOOD;
	static final Block MOULDING=Blocks.DARK_OAK_SLAB, BOOKS=Blocks.BOOKSHELF;
	static final Block HONEY=Blocks.OCHRE_FROGLIGHT, GOLD=Blocks.GOLD_BLOCK;
	static final int[] SIDES={-1,1};
	private GreatStacks() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-35,-35,35,35)) return;
		for (int x=Math.max(-35,c.minX);x<=Math.min(c.minX+15,35);x++)
			for (int z=Math.max(-35,c.minZ);z<=Math.min(c.minZ+15,35);z++) floor(c,x,z);
		ReadingBays.paint(c);
		LibraryRepairs.paint(c);
		if (c.near(-12,-5,12,27)) classroom(c);
		if (c.near(-10,-33,10,-6)) {
			imperial(c);
			store(c);
			LibraryVault.mouth(c);
		}
		for (int s:SIDES) if (c.near(s*30-3,-19,s*30+3,-4)) upper(c,s);
		LibraryCatalogue.paint(c);
	}

	private static void floor(KingdomCanvas c,int x,int z) {
		int a=Math.abs(x),b=Math.abs(z),d=Math.max(a,b);
		double flaw=RealmLandscape.noise(x-4,z+5,6);
		int seed=RealmLandscape.hash(x+51,z-27);
		Block marble=flaw<-.39 && seed%5==0 ? Blocks.DIORITE : Blocks.POLISHED_DIORITE;
		if (d==34 || d==17 && a>3 && b>3) marble=Blocks.POLISHED_ANDESITE;
		if (d==33 || d==18 && a>3 && b>3) marble=WALNUT;
		if (z>=3 && a==3) marble=z%5==0 ? GOLD : PALE;
		if (z>=3 && z<=27 && a==2) marble=z%5==0?Blocks.CHISELED_QUARTZ_BLOCK:Blocks.SMOOTH_QUARTZ;
		if (z>=-6 && z<=2 && a>=9 && a<=11)
			marble=a==10?Blocks.POLISHED_DIORITE:Blocks.SMOOTH_QUARTZ;
		if (z==-6 && a>=4 && a<=10)
			marble=a==4 || a==10?Blocks.CUT_COPPER.waxed().exposed():Blocks.BIRCH_PLANKS;
		c.put(x,0,z,marble);
		if (d<19) return;
		boolean stair=a<=5 && z>=-23 && z<=-19;
		boolean upper=a>=28 && a<=32 && z>=-18 && z<=-6;
		Block floor=d==19 || d==22 || d==34 ? WALNUT : d==23 || d==32 ? PALE : OAK;
		if (!stair) c.put(x,13,z,floor);
		if (!upper) c.put(x,25,z,d>=24 && d<=31 ? Blocks.SPRUCE_PLANKS : floor);
	}

	private static void classroom(KingdomCanvas c) {
		var stage=new KingdomLot(c,0,0,0);
		c.box(-8,1,-5,8,1,1,OAK);
		c.box(-8,1,1,8,1,1,WALNUT);
		c.box(-4,1,-4,4,1,1,Blocks.STRIPPED_SPRUCE_WOOD);
		for (int x=-8;x<=8;x++) {
			if (Math.abs(x)<=3) c.stair(x,1,2,Blocks.OAK_STAIRS,Direction.NORTH);
			else stage.shutter(x,1,2,Blocks.OAK_TRAPDOOR);
			if (Math.abs(x)>2) stage.shutter(x,2,-5,Blocks.OAK_TRAPDOOR);
		}
		for (int s:SIDES) {
			var end=stage.at(s*8,0,s<0 ? 1 : 3);
			for (int z=-4;z<=0;z++) end.shutter(-s*z,2,0,Blocks.OAK_TRAPDOOR);
			for (int z:new int[]{-5,-2,1}) {
				c.box(8*s,1,z,8*s,2,z,WALNUT);
				c.put(8*s,3,z,z==-2 ? MOULDING : Blocks.LANTERN);
			}
			c.put(s*3,1,-2,HONEY);
			c.put(s*3,2,-2,Blocks.POTTED_POPPY);
			for (int z=5;z<=25;z+=5) table(c,s,z);
		}
		c.put(0,1,-2,HONEY);
		stage.workstation(0,2,-2,Blocks.LECTERN);
	}

	// Keep the reading lamps at the ends so pupils can see over the desks.
	private static void table(KingdomCanvas c,int s,int z) {
		if (!c.near(s*8-4,z,s*8+4,z+2)) return;
		var top=Blocks.SPRUCE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int i=4;i<=11;i++) {
			if (i==4 || i==11) c.put(i*s,1,z,WALNUT);
			else c.state(i*s,1,z,top);
		}
		c.put(s*(z%2==0 ? 11 : 4),2,z,Blocks.LANTERN);
		if (z==15 && s>0) c.put(11,2,z,Blocks.FLOWER_POT);
		if (z==10 && s<0) c.put(-4,2,z,Blocks.POTTED_AZURE_BLUET);
		// Left-open exercises, a row of swatches and one empty ink pot.
		if (s<0 && z==5) {
			c.put(-6,2,z,Blocks.CARPET.white());
			c.put(-7,2,z,Blocks.CARPET.white());
			c.put(-8,2,z,Blocks.FLOWER_POT);
		} else if (s>0 && z==10) {
			c.put(6,2,z,Blocks.CARPET.yellow());
			c.put(7,2,z,Blocks.CARPET.orange());
			c.put(8,2,z,Blocks.CARPET.red());
		} else if (s<0 && z==20) {
			c.put(-9,2,z,Blocks.CARPET.lightBlue());
			c.put(-10,2,z,Blocks.CARPET.white());
		}
		for (int seat:new int[]{5,7,9}) {
			int x=seat*s;
			c.stair(x,1,z+2,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			new KingdomLot(c,x,z+2,0).shutter(0,2,0,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	private static void imperial(KingdomCanvas c) {
		c.box(-10,5,-16,10,5,-13,WALNUT);
		c.box(-10,6,-16,10,6,-13,OAK);
		for (int x=-3;x<=3;x++) rail(c,x,6,-12,x==0,true);
		for (int s:SIDES) {
			for (int i=0;i<6;i++) {
				int z=-7-i,y=1+i;
				c.box(s*4,0,z,s*10,y-1,z,DARK);
				for (int x=5;x<=9;x++) c.stair(s*x,y,z,Blocks.OAK_STAIRS,Direction.NORTH);
				stringer(c,4*s,y,z,i==0,Direction.NORTH);
				stringer(c,10*s,y,z,i==0,Direction.NORTH);
			}
			// Braced outer cheeks carry recessed books below the return.
			c.box(10*s,1,-16,10*s,6,-13,WALNUT);
			c.box(10*s,1,-15,10*s,4,-14,BOOKS);
			c.box(10*s,4,-15,10*s,4,-14,Blocks.STRIPPED_OAK_WOOD);
			c.put(s*10,5,-13,Blocks.CHISELED_COPPER.waxed().unaffected());
			c.put(s*10,5,-16,Blocks.CHISELED_COPPER.waxed().unaffected());
			c.box(5*s,1,-16,5*s,5,-13,BOOKS);
			for (int x=5;x<=10;x++) rail(c,s*x,6,-16,x==10,true);
			for (int z=-15;z<=-13;z++) rail(c,s*10,6,z,z==-13,false);
		}
		for (int i=0;i<7;i++) {
			int y=i+7,z=-17-i;
			c.box(-5,y-2,z,5,y-1,z,WALNUT);
			for (int x=-4;x<=4;x++) c.stair(x,y,z,Blocks.OAK_STAIRS,Direction.NORTH);
			for (int s:SIDES) stringer(c,s*5,y,z,i==6,Direction.NORTH);
		}
		for (int s:SIDES) for (int z=-23;z<=-19;z++) rail(c,s*6,13,z,z==-23,false);
	}

	private static void stringer(KingdomCanvas c,int x,int y,int z,boolean post,Direction up) {
		boolean main=up==Direction.NORTH;
		c.put(x,y,z,main?Blocks.STRIPPED_BIRCH_WOOD:WALNUT);
		if (post) lantern(c,x,y,z);
		else c.stair(x,y+1,z,main?Blocks.BIRCH_STAIRS:Blocks.DARK_OAK_STAIRS,up);
		if (main && y>1) c.put(x,y-1,z,y==4 || y==9 || y==13?
				Blocks.CHISELED_COPPER.waxed().unaffected():PALE);
	}

	private static void rail(KingdomCanvas c,int x,int y,int z,boolean post,boolean across) {
		c.put(x,y,z,WALNUT);
		if (post) lantern(c,x,y,z);
		else new KingdomLot(c,x,z,across?0:1).across(0,y+1,0,y==25?Blocks.DARK_OAK_FENCE:Blocks.BIRCH_FENCE);
	}

	private static void lantern(KingdomCanvas c,int x,int y,int z) {
		c.put(x,y+1,z,DARK);
		c.put(x,y+2,z,Blocks.LANTERN);
	}

	private static void store(KingdomCanvas c) {
		// The narrow door sits below the central landing. The first archive has
		// a low timber ceiling, then opens out under the return flight.
		c.box(-4,1,-12,4,5,-12,DARK);
		c.box(-3,1,-32,3,4,-32,WALNUT);
		c.box(-3,5,-32,3,5,-13,DARK);
		for (int s:SIDES) {
			c.box(3*s,1,-31,3*s,4,-13,BOOKS);
			c.box(2*s,1,-12,2*s,4,-12,PALE);
			c.box(s,1,-12,s,3,-12,WALNUT);
			c.put(s,2,-12,Blocks.CHISELED_BOOKSHELF);
			c.put(2*s,3,-11,Blocks.LANTERN);
			c.put(2*s,2,-11,DARK);
			c.put(2*s,1,-11,Blocks.STRIPPED_DARK_OAK_LOG);
			c.put(2*s,4,-12,Blocks.CHISELED_COPPER.waxed().unaffected());
			c.put(s,4,-12,Blocks.STRIPPED_BIRCH_WOOD);
			c.box(3*s,1,-12,3*s,4,-12,WALNUT);
			c.put(3*s,2,-12,Blocks.STRIPPED_OAK_WOOD);
			for (int z:new int[]{-15,-21,-28,-31}) c.box(3*s,1,z,3*s,5,z,WALNUT);
			for (int z:new int[]{-17,-25,-30}) {
				var barrel=Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING,
						s<0 ? Direction.EAST : Direction.WEST);
				for (int y=1;y<=3;y++) c.state(2*s,y,z,barrel);
				c.put(2*s,4,z,MOULDING);
			}
			c.put(s*2,4,s<0 ? -19 : -27,Blocks.COBWEB);
			c.put(s*2,3,s<0 ? -23 : -15,Blocks.COBWEB);
		}
		for (int z:new int[]{-14,-22,-29}) {
			c.box(-2,4,z,2,4,z,WALNUT);
			new KingdomLot(c,0,z,0).hanging(0,3,0);
		}
		c.put(0,3,-12,HONEY);
		c.put(0,2,-32,Blocks.GILDED_BLACKSTONE);
		c.put(0,1,-31,Blocks.CHEST);
		var door=Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH);
		c.state(0,1,-12,door);
		c.state(0,2,-12,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	// Daylight returns to the staircase at the second landing. The wings
	// ascend southward, leaving a complete north aisle behind the first flight.
	private static void upper(KingdomCanvas c,int s) {
		for (int i=0;i<12;i++) {
			int z=-17+i,y=14+i;
			c.box(s*28,y-2,z,s*32,y-1,z,WALNUT);
			for (int x=29;x<=31;x++) c.stair(x*s,y,z,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			for (int x:new int[]{28,32}) stringer(c,s*x,y,z,i%5==0,Direction.SOUTH);
		}
		for (int z=-19;z<=-6;z++) for (int x:new int[]{27,33}) rail(c,x*s,25,z,z==-19 || z==-6,false);
		for (int x=28;x<=32;x++) rail(c,s*x,25,-19,false,true);
	}
}
