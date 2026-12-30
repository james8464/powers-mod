package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Rooms in the two forks of the library oak. The old tide ledger is kept below the public stacks. */
final class CanopyRetreat {
	private static final int[] SIDES={-1,1};
	private static final Block BARK=Blocks.DARK_OAK_WOOD, OAK=Blocks.OAK_LOG;
	private static final Block TIE=Blocks.STRIPPED_SPRUCE_WOOD, PALE=Blocks.STRIPPED_OAK_WOOD;
	private static final Block SHOOT=Blocks.AZALEA_LEAVES, LEAF=Blocks.OAK_LEAVES;
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block STEP=Blocks.SPRUCE_STAIRS, BRACE=Blocks.DARK_OAK_STAIRS;
	private static final Block GREEN=Blocks.EMERALD_BLOCK, BOOKS=Blocks.BOOKSHELF;

	private CanopyRetreat() {}

	static void paint(KingdomLot p) {
		if (p.near(-1,-12,8,-2)) {
			sunlight(p.at(4,-9,2));
			daybed(p);
		}
		if (p.near(8,-7,14,7)) entrance(p);
		if (p.near(-19,-6,-9,4)) {
			brackets(p);
			study(p);
			lookout(p.at(-16,-1,1));
		}
	}

	private static void sunlight(KingdomLot front) {
		// The top lights follow the old leadwork. Open a real view through
		// the boughs, leaving one clear course outside the glow of the glass.
		front.box(-1,47,1,1,50,3,Blocks.AIR);
		front.box(-2,44,0,2,45,0,BARK);
		front.box(-1,46,0,1,46,0,GREEN);
		front.box(-1,51,0,1,51,0,GREEN);
		front.box(-2,52,0,2,52,0,LEAF);
		for (int x=-1;x<=1;x++) {
			for (int y=47;y<=50;y++)
				front.across(x,y,0,y==50 && x!=0 ? Blocks.STAINED_GLASS_PANE.lime() : Blocks.GLASS_PANE);
			front.corbel(x,46,1,STEP,NORTH);
			front.stair(x,51,1,BRACE,NORTH);
			front.shutter(x,45,-1,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int s:SIDES) {
			int post=s*2;
			front.box(post,43,0,post,52,0,OAK);
			front.box(post,44,1,post,46,1,BARK);
			front.put(post,46,1,STUD);
			for (int y=47;y<=49;y++) front.shutter(post,y,1,Blocks.DARK_OAK_TRAPDOOR);
			front.corbel(post,50,1,BRACE,NORTH);
			front.box(post,51,1,post,52,1,SHOOT);
		}
	}

	private static void entrance(KingdomLot p) {
		for (int s:SIDES) {
			sunlight(p.at(10,4*s,3));
			p.box(11,43,3*s,11,43,6*s,BARK);
			p.box(11,44,3*s,11,44,5*s,TIE);
			p.put(11,44,4*s,Blocks.MOSS_BLOCK);
			p.put(11,45,4*s,Blocks.FERN);
			p.put(11,45,5*s,SHOOT);
			p.put(11,45,3*s,s<0?Blocks.FLOWERING_AZALEA_LEAVES:LEAF);
			p.box(12,51,2*s,12,51,5*s,TIE);
			p.put(12,50,5*s,LEAF);
			p.put(12,52,4*s,SHOOT);
			p.corbel(12,49,s,BRACE,s<0?NORTH:SOUTH);
			p.box(11,47,2*s,11,51,2*s,OAK);
			p.put(11,49,2*s,STUD);
			p.box(11,52,2*s,12,52,2*s,BARK);
			p.put(12,51,2*s,STUD);
			p.put(12,48,6*s,SHOOT);
			p.box(11,47,6*s,11,50,6*s,LEAF);
			p.box(11,46,7*s,11,48,7*s,LEAF);
			p.put(11,45,7*s,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(12,50,-1,12,50,1,PALE);
		p.box(12,52,-1,12,52,1,Blocks.OAK_SLAB);
		p.put(12,50,0,STUD);
		p.put(11,50,0,Blocks.SHROOMLIGHT);
		p.put(13,50,0,BARK);
		p.put(13,51,0,Blocks.OAK_SLAB);
	}

	// Two tall book presses turn in at the foot of the bed. The old tree
	// grows through one end of the canopy and drops a light over the other.
	private static void daybed(KingdomLot p) {
		for (int x:new int[]{1,6}) {
			int inward=x==1?1:-1;
			p.box(x,45,-8,x,50,-8,OAK);
			p.box(x,45,-7,x,49,-6,BOOKS);
			p.box(x,45,-5,x,49,-5,BARK);
			p.put(x,49,-5,STUD);
			p.box(x,50,-8,x,50,-5,TIE);
			p.corbel(x+inward,49,-5,STEP,x==1?WEST:EAST);
			p.put(x,49,-4,SHOOT);
			p.box(x,50,-5,x,51,-4,LEAF);
			p.box(x,51,-7,x,51,-5,BARK);
		}
		p.box(2,50,-5,5,50,-5,PALE);
		p.box(2,51,-6,5,51,-5,Blocks.OAK_SLAB);
		p.put(2,50,-6,SHOOT);
		p.put(3,51,-5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(5,50,-7,5,50,-6,TIE);
		p.hanging(5,49,-7);
		p.put(2,49,-6,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(3,45,-8,4,45,-8,TIE);
		p.box(3,46,-8,4,46,-8,Blocks.SPRUCE_SLAB);
		// The carpet traces a fern with the pale thread running down its midrib.
		String[] rug={"..gggg..","mggllggm",".glgglg.","..gggg.."};
		for (int z=0;z<rug.length;z++) for (int x=0;x<8;x++) {
			char dye=rug[z].charAt(x);
			if (dye!='.') p.put(x,45,z-5,dye=='l'?Blocks.CARPET.lime():
					dye=='m'?Blocks.MOSS_CARPET:Blocks.CARPET.green());
		}
	}

	// A hooked pair of lower limbs carries the room out over the old roots.
	private static void brackets(KingdomLot p) {
		for (int s:SIDES) {
			int z=3*s-1;
			p.box(-12,34,z,-9,37,z,BARK);
			p.box(-14,36,z,-11,38,z,BARK);
			p.box(-16,38,z,-13,38,z,OAK);
			p.box(-15,37,z,-13,37,z,Blocks.OAK_WOOD);
			p.corbel(-16,37,z,BRACE,EAST);
			p.put(-15,38,z,STUD);
			p.box(-16,39,z,-16,44,z,OAK);
			p.box(-15,43,z+s,-15,48,z+s,BARK);
			p.box(-15,47,z,-13,48,z,Blocks.OAK_WOOD);
			p.box(-13,48,z,-11,49,z,Blocks.OAK_WOOD);
			p.box(-14,49,z,-12,49,z,LEAF);
			p.box(-16,46,z,-15,47,z,SHOOT);
			p.put(-16,46,z+s,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		p.box(-17,47,-6,-15,47,-5,LEAF);
		p.box(-16,46,-6,-16,48,-4,SHOOT);
		p.box(-17,44,-6,-17,46,-6,LEAF);
		p.box(-17,42,-5,-17,45,-5,SHOOT);
		p.put(-17,41,-5,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-14,36,2,-13,36,3,SHOOT);
		p.box(-14,34,3,-14,35,3,LEAF);
	}

	private static void study(KingdomLot p) {
		// The ladder and the switch stay on their old bearings. Two open
		// courses beside the ladder frame the setting sun across the desk.
		p.box(-15,38,-4,-10,38,2,BARK);
		p.box(-15,39,-4,-10,39,2,Blocks.SPRUCE_PLANKS);
		p.box(-15,40,-4,-11,43,2,Blocks.AIR);
		p.box(-10,40,-2,-10,42,-1,Blocks.AIR);
		p.box(-10,43,-2,-10,43,-1,PALE);
		p.box(-10,40,0,-10,43,2,BARK);
		p.box(-10,40,-4,-10,43,-3,BARK);
		p.box(-15,44,-4,-11,44,2,Blocks.OAK_PLANKS);
		for (int s:SIDES) {
			int z=4*s-1;
			p.box(-15,38,z,-10,44,z,OAK);
			p.box(-15,44,z,-11,44,z,BARK);
			p.box(-15,40,z-s,-11,42,z-s,BOOKS);
			p.box(-15,43,z-s,-11,43,z-s,TIE);
			p.box(-15,40,z-s,-15,43,z-s,BARK);
			p.box(-11,40,z-s,-11,43,z-s,OAK);
			p.box(-14,44,z-2*s,-11,44,z-2*s,TIE);
			p.stair(-13,40,z-2*s,STEP,s<0?NORTH:SOUTH);
		}
		// Four belongings from the drowned court. Keep the sightline to
		// the window open between the two chairs.
		p.workstation(-15,40,-1,Blocks.CARTOGRAPHY_TABLE);
		p.put(-15,40,-2,PALE);
		p.put(-15,41,-2,Blocks.POTTED_FERN);
		p.put(-15,40,0,PALE);
		p.put(-15,41,0,Blocks.COPPER_LANTERN.waxed().weathered());
		p.put(-11,40,1,Blocks.WATER_CAULDRON);
		p.put(-11,40,-3,TIE);
		p.workstation(-11,41,-3,Blocks.BELL);
		p.box(-14,40,-1,-11,40,-1,Blocks.CARPET.green());
		p.put(-13,40,-2,Blocks.CARPET.lime());
		p.put(-12,40,0,Blocks.CARPET.lime());
		p.box(-12,44,-1,-11,44,-1,PALE);
		p.hanging(-12,43,-1);
		// Moss catches on the back of the oak and falls over the eave on the wet side.
		p.box(-15,45,-4,-11,45,2,Blocks.MOSS_BLOCK);
		p.box(-14,46,-3,-11,46,1,SHOOT);
		p.box(-12,47,-2,-11,47,1,LEAF);
		p.box(-15,46,-3,-15,46,-2,LEAF);
		p.box(-16,45,1,-15,46,2,LEAF);
		p.put(-15,46,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-14,45,3,-12,45,3,SHOOT);
		p.box(-14,43,4,-14,45,4,LEAF);
		p.put(-14,42,4,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void lookout(KingdomLot front) {
		front.box(-2,38,0,2,39,0,BARK);
		front.box(-2,41,1,2,43,3,Blocks.AIR);
		for (int x=-2;x<=2;x++) {
			front.put(x,40,0,Math.abs(x)==2?PALE:GREEN);
			front.put(x,44,0,Math.abs(x)==2?STUD:GREEN);
			front.across(x,41,0,Blocks.GLASS_PANE);
			front.across(x,42,0,Blocks.GLASS_PANE);
			front.across(x,43,0,Math.abs(x)==2?Blocks.STAINED_GLASS_PANE.green():Blocks.GLASS_PANE);
			front.corbel(x,40,1,STEP,NORTH);
			front.stair(x,44,1,BRACE,NORTH);
			front.put(x,45,0,LEAF);
		}
		for (int s:SIDES) {
			int x=s*3;
			front.box(x,39,1,x,44,1,BARK);
			front.put(x,41,1,STUD);
			front.box(x,45,0,x,45,1,SHOOT);
			front.box(x,38,0,x,38,1,Blocks.OAK_WOOD);
			front.corbel(x,37,1,BRACE,NORTH);
			front.vine(x,40,2);
			front.vine(x,41,2);
			front.vine(x,42,2);
		}
		front.put(-3,44,2,SHOOT);
		front.put(-2,45,1,Blocks.FLOWERING_AZALEA_LEAVES);
	}
}
