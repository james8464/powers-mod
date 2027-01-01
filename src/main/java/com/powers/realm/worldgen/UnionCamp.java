package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A field school between the old wall and the west road. */
public final class UnionCamp {
	public static final BlockPos BELL=new BlockPos(-2392,102,2069);
	public static final BlockPos BOOK=new BlockPos(-2370,85,2068);

	private static final Block POST=Blocks.DARK_OAK_LOG, POLE=Blocks.DARK_OAK_FENCE, PLANK=Blocks.SPRUCE_PLANKS;
	private static final Block WHITE=Blocks.WOOL.white(), FOLD=Blocks.WOOL.lightGray(), BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};
	private static final int[][] TRAILS={
			{-88,-12,-88,-17,-86,-22,-87,-27,-88,-32,-88,-34},
			{-52,-24,-62,-24,-71,-25,-80,-23,-88,-24,-96,-23,-100,-23},
			{-65,-24,-65,-29,-66,-36},
			{-88,-29,-80,-30,-75,-36,-75,-45,-78,-52,-76,-59,-71,-62,-67,-62},
			{-95,-23,-100,-30,-101,-39,-101,-51,-98,-56,-90,-58,-83,-56,-77,-56},
			{-90,-58,-90,-63,-87,-66}
	};

	private UnionCamp() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-112,-72,-52,-12)) return;
		lane(c);
		var lot=new KingdomLot(c,0,0,0);
		var captain=lot.at(-66,-42,0);
		if (captain.near(-6,-7,6,9)) {
			tent(captain,5,6,Blocks.WOOL.yellow());
			mapRoom(captain);
		}
		var fletcher=lot.at(-64,-62,1);
		if (fletcher.near(-5,-6,5,8)) {
			tent(fletcher,4,5,Blocks.WOOL.red());
			fletcher.box(-2,1,-3,2,1,-3,PLANK);
			fletcher.workstation(-1,1,-3,Blocks.FLETCHING_TABLE);
			fletcher.workstation(0,1,-3,Blocks.CRAFTING_TABLE);
			fletcher.put(2,2,-3,Blocks.LANTERN);
			fletcher.put(-2,2,-3,Blocks.POTTED_RED_TULIP);
			fletcher.box(-3,1,-1,-3,2,1,Blocks.HAY_BLOCK);
			fletcher.workstation(2,1,0,Blocks.GRINDSTONE);
			fletcher.put(3,1,1,Blocks.BARREL);
			fletcher.put(3,2,1,Blocks.TARGET);
			bowyer(fletcher);
		}
		var quarter=lot.at(-105,-57,3);
		if (quarter.near(-5,-5,5,7)) {
			tent(quarter,4,4,Blocks.WOOL.cyan());
			quarter.box(-3,1,-2,-1,1,-2,Blocks.BARREL);
			quarter.put(-2,2,-2,Blocks.LANTERN);
			quarter.put(-3,2,-2,Blocks.BARREL);
			quarter.put(3,1,-1,Blocks.SMITHING_TABLE);
			quarter.workstation(3,1,0,Blocks.FURNACE);
			quarter.workstation(2,1,-2,Blocks.GRINDSTONE);
			quarter.put(-3,1,1,Blocks.WATER_CAULDRON);
			quarter.put(2,1,3,Blocks.ANVIL);
			smithy(quarter);
		}
		var sick=lot.at(-104,-23,3);
		if (sick.near(-5,-5,5,7)) {
			tent(sick,4,4,Blocks.WOOL.green());
			infirmary(sick);
		}
		range(lot.at(-88,-68,0));
		apparatus(lot);
		verges(lot);
		grove(lot);
		UnionCampClimb.paint(lot.at(-88,-43,0));
	}

	private static void lane(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-112);x<=Math.min(c.minX+15,-52);x++) {
			for (int z=Math.max(c.minZ,-72);z<=Math.min(c.minZ+15,-12);z++) {
				double d=100;
				for (int[] path:TRAILS) for (int i=2;i<path.length;i+=2) {
					int a=path[i-2],b=path[i-1],dx=path[i]-a,dz=path[i+1]-b;
					double t=Math.clamp(((x-a)*dx+(z-b)*dz)/(double)(dx*dx+dz*dz),0.,1.);
					double u=x-a-t*dx, v=z-b-t*dz;
					d=Math.min(d,u*u+v*v);
				}
				int h=RealmLandscape.hash(x,z);
				double grit=RealmLandscape.noise(x+41,z,3);
				if (d<5+grit*3) {
					Block tile=grit>.26 ? Blocks.COARSE_DIRT : grit<-.35 ? Blocks.GRAVEL : Blocks.DIRT;
					c.put(x,0,z,h%7==0 ? Blocks.ANDESITE : tile);
				} else if (d<9 && h%5==0) c.put(x,0,z,Blocks.COARSE_DIRT);
			}
		}
	}

	private static void tent(KingdomLot p,int r,int depth,Block colour) {
		p.box(1-r,0,1-depth,r-1,0,depth-1,Blocks.COARSE_DIRT);
		p.box(-1,0,-depth,1,0,depth+1,PLANK);
		p.box(-r,1,-depth,r,3,-depth,WHITE);
		for (int x=-r;x<=r;x++) {
			int h=4+r-Math.abs(x);
			if (h>4) p.box(x,4,-depth,x,h-1,-depth,WHITE);
			if (h>5) p.box(x,5,depth,x,h-1,depth,WHITE);
			for (int z=-depth-1;z<=depth+1;z++) {
				if (x==0) p.put(x,h,z,z==depth+1 ? colour : WHITE);
				else p.stair(x,h,z,z==depth ? Blocks.WOOL_STAIRS.lightGray() : Blocks.WOOL_STAIRS.white(),
						x>0 ? Direction.WEST : Direction.EAST);
				p.put(x,h-1,z,z==0 && x!=0 ? FOLD : WHITE);
			}
		}
		p.box(0,r+3,-depth-1,0,r+3,depth+2,POST);
		p.put(0,r+2,depth,colour);
		p.put(0,r+1,depth,colour);
		p.put(0,r+1,depth+1,BRASS);
		p.box(0,5,depth+2,0,r+2,depth+2,Blocks.IRON_CHAIN);
		p.hanging(0,4,depth+2);
		for (int s:SIDES) {
			int x=s*r;
			p.box(x,1,-depth,x,3,depth,WHITE);
			for (int z:new int[]{-depth,0,depth}) {
				p.box(x,1,z,x,4,z,POST);
				p.put(x,3,z,BRASS);
				p.put(x+s,1,z,POLE);
				p.put(x+s,2,z,Blocks.DARK_OAK_SLAB);
			}
			p.box(3*s,1,depth,(r-1)*s,4,depth,WHITE);
			p.box(2*s,1,depth,2*s,5,depth,POST);
			p.box(2*s,4,depth+1,2*s,6,depth+1,colour);
			p.put(2*s,3,depth+1,BRASS);
			p.corbel(s,4,depth,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.box(x,2,1-depth,x,2,-2,FOLD);
			p.box(x,2,1,x,2,depth-2,FOLD);
			p.put(x,2,2,Blocks.STAINED_GLASS.yellow());
		}
		p.box(-2,5,depth,2,5,depth,POST);
		p.box(0,r+1,0,0,r+2,0,Blocks.IRON_CHAIN);
		p.hanging(0,r,0);
	}

	// The open stretcher end faces the parade ground. Keep the central aisle
	// free for two players and recess the linen press into the rear canvas.
	private static void infirmary(KingdomLot p) {
		var cot=Blocks.BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		for (int s:SIDES) {
			int x=2*s;
			p.state(x,1,-1,cot.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			p.state(x,1,0,cot.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
			p.put(x,1,-2,Blocks.BARREL);
			p.put(x,2,-2,s<0 ? Blocks.POTTED_FERN : Blocks.LANTERN);
			p.box(x,1,-4,x,4,-4,POST);
			p.box(x,4,-3,x,4,1,Blocks.SPRUCE_SLAB);
			p.put(x,3,1,Blocks.IRON_CHAIN);
			p.hanging(x,2,1);
			p.box(s*3,2,-1,s*3,3,0,Blocks.WOOL.green());
			p.put(s*3,2,1,Blocks.SPRUCE_TRAPDOOR);
			p.put(s*3,1,1,Blocks.BARREL);
		}
		p.box(-1,1,-3,1,1,-3,PLANK);
		p.put(-1,2,-3,Blocks.BREWING_STAND);
		p.put(0,1,-3,Blocks.WATER_CAULDRON);
		p.put(1,2,-3,Blocks.POTTED_OXEYE_DAISY);
		p.box(-1,3,-4,1,3,-4,Blocks.WOOL.green());
		p.box(0,2,-4,0,4,-4,Blocks.WOOL.green());
		p.box(-1,3,-3,1,3,-3,Blocks.DARK_OAK_SLAB);
		p.box(-1,1,2,1,1,3,Blocks.CARPET.green());
		p.box(-1,6,5,1,6,5,Blocks.WOOL.green());
		p.box(0,5,5,0,7,5,Blocks.WOOL.green());
		p.box(-4,1,5,-3,1,5,Blocks.BARREL);
		p.put(-4,2,5,Blocks.POTTED_FERN);
		p.put(-3,2,5,Blocks.POTTED_AZURE_BLUET);
		p.put(3,1,5,Blocks.WATER_CAULDRON);
	}

	private static void bowyer(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s*2,1,-4,s*2,4,-4,POST);
			p.box(s*3,1,-4,s*3,2,-3,Blocks.BARREL);
			p.put(s*2,4,-3,BRASS);
			p.put(s*2,1,6,Blocks.HAY_BLOCK);
			p.put(s*3,1,6,Blocks.HAY_BLOCK);
		}
		p.box(-2,4,-4,2,4,-4,PLANK);
		p.box(-1,1,-5,1,3,-5,Blocks.WOOL.red());
		p.put(0,3,-4,Blocks.TARGET);
		p.put(0,4,-4,Blocks.REDSTONE_LAMP);
		p.box(-1,2,-4,1,2,-4,Blocks.SPRUCE_SLAB);
		p.box(1,1,2,3,1,2,PLANK);
		p.put(2,1,2,Blocks.FLETCHING_TABLE);
		p.put(3,2,2,Blocks.LANTERN);
		p.put(-3,2,6,Blocks.TARGET);
		p.put(3,2,6,Blocks.LANTERN);
		p.box(-3,4,1,-3,4,4,Blocks.SPRUCE_SLAB);
		p.box(-3,1,3,-3,2,3,Blocks.BARREL);
	}

	private static void smithy(KingdomLot p) {
		// A lined flue and a cold forge. No campfire ticks inside wool.
		p.box(0,1,-4,2,4,-4,Blocks.TUFF_BRICKS);
		p.box(1,5,-4,1,8,-4,Blocks.STONE_BRICKS);
		p.put(1,9,-4,Blocks.STONE_BRICK_WALL);
		p.put(1,10,-4,Blocks.STONE_BRICK_SLAB);
		p.box(0,1,-3,2,1,-3,Blocks.POLISHED_TUFF);
		p.workstation(1,1,-3,Blocks.BLAST_FURNACE);
		p.box(0,2,-3,2,2,-3,Blocks.IRON_BARS);
		for (int x=0;x<=2;x++) p.stair(x,3,-3,Blocks.TUFF_BRICK_STAIRS,Direction.NORTH);
		p.put(1,4,-3,Blocks.CHISELED_TUFF_BRICKS);
		p.box(-3,3,-3,-1,3,-3,PLANK);
		p.put(-2,4,-3,Blocks.LANTERN);
		p.box(-3,1,2,-3,2,2,Blocks.BARREL);
		p.box(1,1,5,4,1,5,Blocks.POLISHED_TUFF_SLAB);
		p.put(4,1,5,Blocks.SMITHING_TABLE);
		p.put(4,2,5,Blocks.LANTERN);
		p.put(-3,1,5,Blocks.CAULDRON);
		p.put(-3,1,4,Blocks.BARREL);
	}

	private static void mapRoom(KingdomLot p) {
		for (int s:SIDES) {
			p.box(4*s,1,-5,4*s,4,-5,POST);
			p.box(2*s,4,-5,4*s,4,-5,PLANK);
			p.corbel(4*s,4,-4,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(2*s,5,-5,BRASS);
		}
		p.box(-1,1,-6,1,5,-6,Blocks.WOOL.yellow());
		p.box(0,2,-6,0,4,-6,Blocks.STAINED_GLASS.yellow());
		p.box(-2,5,-5,2,5,-5,PLANK);
		p.box(-1,0,0,1,0,4,Blocks.WOOL.brown());
		p.box(0,0,0,0,0,4,Blocks.WOOL.yellow());
		p.box(-3,1,-2,3,1,-2,PLANK);
		p.workstation(0,1,-2,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-2,1,-2,Blocks.LECTERN);
		p.put(2,2,-2,Blocks.POTTED_CORNFLOWER);
		p.put(3,2,-2,Blocks.LANTERN);
		p.stair(0,1,-4,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		p.box(-3,1,-5,-2,3,-5,Blocks.BOOKSHELF);
		p.box(2,1,-5,3,2,-5,Blocks.BOOKSHELF);
		p.put(3,3,-5,Blocks.LANTERN);
		p.box(-4,1,0,-4,1,2,Blocks.BARREL);
		p.put(-4,2,2,Blocks.POTTED_POPPY);
		p.put(4,1,-1,Blocks.CRAFTING_TABLE);
		p.box(4,1,0,4,1,2,Blocks.SPRUCE_SLAB);
		p.put(4,1,3,Blocks.BARREL);
		p.put(4,2,3,Blocks.LANTERN);
		p.put(4,1,7,Blocks.BARREL);
		p.put(4,2,7,Blocks.LANTERN);
		p.box(-4,1,7,-3,1,7,Blocks.HAY_BLOCK);
	}

	private static void range(KingdomLot p) {
		if (!p.near(-9,-2,9,6)) return;
		p.box(-8,0,-1,8,0,3,Blocks.COARSE_DIRT);
		for (int x=-8;x<=8;x++) {
			int h=Math.abs(x)<3 ? 5 : Math.abs(x)<7 ? 4 : 3;
			p.box(x,1,-1,x,h,-1,Math.abs(x)%4==0 ? POST : Blocks.HAY_BLOCK);
			p.put(x,h+1,-1,Blocks.DARK_OAK_SLAB);
			if (x%2==0) p.put(x,0,5,Blocks.POLISHED_ANDESITE);
		}
		for (int i=-1;i<=1;i++) {
			int x=i*5;
			p.box(x,1,0,x,2,0,POLE);
			int y=i==0 ? 3 : 2;
			p.put(x,y,0,Blocks.TARGET);
			p.put(x,y+1,0,Blocks.REDSTONE_LAMP);
			p.put(x,y+2,0,Blocks.DARK_OAK_SLAB);
			for (int s:SIDES) {
				p.put(x+s,y,-1,Blocks.WOOL.red());
				p.put(x+s,y+1,-1,WHITE);
			}
			p.put(x,0,5,BRASS);
		}
		p.put(-8,1,1,Blocks.BARREL);
		p.put(-8,2,1,Blocks.LANTERN);
		p.put(8,1,1,Blocks.FLETCHING_TABLE);
		p.put(7,1,1,Blocks.BARREL);
	}

	private static void apparatus(KingdomLot p) {
		armour(p.at(-72,-17,2),Blocks.WOOL.blue());
		armour(p.at(-107,-38,3),Blocks.WOOL.red());
		armour(p.at(-56,-42,1),Blocks.WOOL.yellow());
		for (int s:SIDES) {
			int x=-88+4*s;
			p.put(x,1,-31,Blocks.TUFF_BRICKS);
			p.box(x,2,-31,x,6,-31,POST);
			p.put(x,6,-31,BRASS);
			p.put(x-s,6,-31,PLANK);
			p.hanging(x-s,5,-31);
			p.box(x,7,-31,x,8,-31,POLE);
			p.box(x+s,7,-31,x+s,8,-31,WHITE);
			p.put(x+2*s,8,-31,Blocks.WOOL.yellow());
		}
		p.box(-80,1,-19,-79,1,-18,Blocks.HAY_BLOCK);
		p.put(-79,2,-19,Blocks.HAY_BLOCK);
		p.put(-78,1,-18,Blocks.BARREL);
		p.put(-78,2,-18,Blocks.LANTERN);
	}

	// Spare cuirasses and practice spears. Timber dress forms need no entities.
	private static void armour(KingdomLot p,Block sash) {
		if (!p.near(-4,-1,4,2)) return;
		p.box(-4,0,-1,4,0,2,Blocks.GRAVEL);
		for (int s:SIDES) {
			int x=s*2;
			p.put(x,1,0,POLE);
			p.put(x,2,0,sash);
			p.put(x,3,0,Blocks.POLISHED_ANDESITE);
			p.put(x,4,0,Blocks.POLISHED_ANDESITE_SLAB);
			p.box(4*s,1,0,4*s,4,0,POST);
			p.put(4*s,5,0,Blocks.LANTERN);
			p.box(x,2,-1,x,3,-1,PLANK);
			p.stair(x-1,2,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
			p.stair(x+1,2,0,Blocks.SPRUCE_STAIRS,Direction.WEST);
			p.box(3*s,1,1,3*s,4,1,POLE);
			p.put(3*s,5,1,Blocks.IRON_BARS);
		}
		p.box(-4,2,-1,4,2,-1,POST);
		p.put(0,1,0,Blocks.BARREL);
		p.workstation(0,2,0,Blocks.GRINDSTONE);
	}

	// Low banks on the outside of the worn paths. The long sightlines to
	// the ladder, the archery butts and the table stay open.
	private static void verges(KingdomLot p) {
		if (p.near(-99,-32,-92,-26)) {
			// Infirmary herb bed, edged with the same spruce as the cots.
			p.box(-97,1,-30,-94,1,-29,Blocks.GRASS_BLOCK);
			p.box(-98,1,-30,-98,1,-29,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(-93,1,-30,-93,1,-29,Blocks.STRIPPED_SPRUCE_WOOD);
			for (int x=-97;x<=-94;x++) {
				p.stair(x,1,-28,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				p.stair(x,1,-31,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				p.put(x,2,-30,x==-97?Blocks.POPPY:Blocks.FERN);
				p.put(x,2,-29,x==-95?Blocks.AZURE_BLUET:Blocks.OXEYE_DAISY);
			}
			p.put(-98,2,-29,Blocks.LANTERN);
			p.put(-93,2,-30,Blocks.POTTED_FERN);
			p.put(-94,1,-27,Blocks.SHORT_GRASS);
		}
		if (p.near(-83,-32,-77,-26)) {
			// A place to take off heavy boots before the dive.
			p.box(-82,1,-28,-79,1,-28,Blocks.TUFF_BRICKS);
			p.box(-81,1,-29,-78,1,-29,Blocks.GRASS_BLOCK);
			p.box(-81,2,-29,-79,2,-29,Blocks.OAK_LEAVES);
			p.put(-78,2,-29,Blocks.OXEYE_DAISY);
			p.put(-82,2,-28,Blocks.LANTERN);
			p.put(-79,2,-28,Blocks.POTTED_CORNFLOWER);
			p.stair(-81,1,-27,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.stair(-80,1,-27,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(-79,1,-27,Blocks.BARREL);
			p.put(-78,1,-28,Blocks.TUFF_BRICK_SLAB);
		}
		// Long grass catches on the leeward side of the canvas.
		bank(p.at(-61,-21,0),6);
		bank(p.at(-74,-48,1),7);
		bank(p.at(-111,-28,1),9);
		bank(p.at(-72,-70,0),12);
		bank(p.at(-95,-15,0),4);
	}

	private static void bank(KingdomLot p,int length) {
		if (!p.near(-1,-1,length,2)) return;
		for (int x=0;x<length;x++) {
			int z=(x<2 || x==length-1)?0:1;
			p.put(x,0,z,Blocks.GRASS_BLOCK);
			p.put(x,1,z,x==1?Blocks.FERN:x==length-2?Blocks.AZURE_BLUET:Blocks.SHORT_GRASS);
			if (x>1 && x<length-1) {
				p.put(x,1,z-1,x==2?Blocks.AZALEA_LEAVES:Blocks.OAK_LEAVES);
				if (x==3) p.put(x,2,z-1,Blocks.FLOWERING_AZALEA_LEAVES);
			}
		}
	}

	private static void grove(KingdomLot p) {
		birch(p.at(-108,-68,1),8);
		birch(p.at(-101,-67,2),6);
		birch(p.at(-109,-46,2),8);
		birch(p.at(-103,-33,1),6);
		birch(p.at(-77,-67,0),9);
		birch(p.at(-56,-32,0),8);
		birch(p.at(-57,-53,3),6);
		birch(p.at(-59,-16,0),7);
		birch(p.at(-95,-17,1),9);
	}

	private static void birch(KingdomLot p,int h) {
		if (!p.near(-3,-3,3,3)) return;
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int a=x*x+z*z,b=(x-1)*(x-1)+(z+1)*(z+1);
			if (a<=9 && (x!=0 || z!=0)) p.box(x,h-1,z,x,h,z,Blocks.BIRCH_LEAVES);
			if (b<=5) p.box(x,h-2,z,x,h-1,z,Blocks.BIRCH_LEAVES);
			if (a<=4) p.put(x,h+1,z,Blocks.BIRCH_LEAVES);
			if (a<=1) p.put(x,h+2,z,Blocks.BIRCH_LEAVES);
		}
		p.box(0,1,0,0,h,0,Blocks.BIRCH_LOG);
		p.put(1,h-2,-1,Blocks.BIRCH_LOG);
		p.put(1,h-2,0,Blocks.BIRCH_LOG);
		p.put(1,0,0,Blocks.ROOTED_DIRT);
		p.put(-1,1,-1,Blocks.FERN);
		p.put(1,1,2,Blocks.OXEYE_DAISY);
		p.put(2,1,1,Blocks.SHORT_GRASS);
		p.put(-2,1,2,Blocks.SHORT_GRASS);
	}
}
