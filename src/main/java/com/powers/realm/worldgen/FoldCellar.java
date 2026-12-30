package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.Half;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The third place at table. A gilded carrot hangs over the patch of sunlight. */
public final class FoldCellar {
	private static final int X=68,Y=-14,Z=-27;
	private static final BlockPos FLOOR=new BlockPos(ColourKingdom.HUB_X+X,RealmLandscape.FLOOR+Y,ColourKingdom.HUB_Z+Z);
	public static final BlockPos HATCH=FLOOR.offset(4,14,4);
	public static final BlockPos LECTERN=FLOOR.offset(2,2,-4);
	private static final Block BOARDS=Blocks.DARK_OAK_PLANKS, BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block JOIST=Blocks.STRIPPED_SPRUCE_WOOD, PALE=Blocks.STRIPPED_OAK_LOG;
	private static final Block EDGE=Blocks.DARK_OAK_STAIRS, COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PEG=Blocks.CHISELED_COPPER.waxed().exposed(), LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};
	private static final int[] BENTS={-5,1,7};

	private FoldCellar() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(X-10,Z-8,X+8,Z+8)) return;
		var room=new KingdomCanvas(c.index,c.minX-X,c.minZ-Z,(x,y,z,state)->c.state(X+x,Y+y,Z+z,state));
		var p=new KingdomLot(room,0,0,0);
		p.box(-7,1,-7,7,9,7,Blocks.AIR);
		deck(p);
		for (int turn=0;turn<4;turn++) lining(p.at(0,0,turn).at(0,-8,0),turn);
		roof(p);
		for (int s:SIDES) for (int z:new int[]{-5,1}) pier(p.at(4*s,z,s>0?1:3));
		supper(p);
		pantry(p.at(-8,-3,3));
		trough(p.at(8,-2,1));
		bench(p.at(-4,7,2));
		entry(room,p);
	}

	private static void deck(KingdomLot p) {
		p.box(-8,0,-8,8,0,8,BOARDS);
		for (int s:SIDES) {
			p.box(2*s,0,-2,2*s,0,6,BEAM);
			p.box(4*s,0,-7,4*s,0,7,BEAM);
			for (int z:BENTS) p.put(4*s,0,z,PEG);
			p.box(6*s,0,-6,6*s,0,5,Blocks.SPRUCE_PLANKS);
		}
		p.box(-2,0,7,2,0,7,BEAM);
		p.box(-1,1,0,1,1,6,Blocks.CARPET.pink());
		for (int s:SIDES) {
			p.put(s,1,5,Blocks.CARPET.magenta());
			p.put(2*s,1,4,Blocks.CARPET.pink());
			p.put(s,1,3,Blocks.CARPET.white());
			p.put(2*s,1,2,Blocks.CARPET.pink());
			p.put(s,1,0,Blocks.CARPET.magenta());
		}
		p.put(0,1,6,Blocks.CARPET.white());
		p.put(0,1,4,Blocks.CARPET.magenta());
	}

	// Set out the grey fields before framing them. The cracked areas follow
	// the joints at the footing and the two longer reaches below the rafters.
	private static void lining(KingdomLot p,int wall) {
		p.box(-8,1,0,8,9,0,Blocks.STONE_BRICKS);
		p.box(-8,1,0,8,1,0,Blocks.TUFF_BRICKS);
		p.box(-8,2,0,8,2,0,JOIST);
		p.box(-8,8,0,8,9,0,BEAM);
		patch(p,-6,3,wall%2==0?"cMaa ":" ccmk","mcak"," a");
		patch(p,1,5,wall<2?" kka":"  acm"," ccca","aa  ck");
		if (wall!=0) patch(p,-2,4,"  c","  ka"," kac","mcc");
		if (wall==3) patch(p,4,3,"ccmm","kca");
		for (int u:new int[]{-7,-3,3,7}) {
			p.box(u,1,0,u,8,0,JOIST);
			p.put(u,1,0,Blocks.POLISHED_TUFF);
			p.put(u,7,0,BEAM);
			p.corbel(u,8,1,EDGE,NORTH);
		}
	}

	private static void patch(KingdomLot p,int start,int low,String... rows) {
		for (int j=0;j<rows.length;j++) for (int i=0;i<rows[j].length();i++) {
			Block b=switch(rows[j].charAt(i)) {
				case 'k' -> Blocks.CRACKED_STONE_BRICKS;
				case 'a' -> Blocks.ANDESITE;
				case 'c' -> Blocks.COBBLESTONE;
				case 'm' -> Blocks.MOSSY_STONE_BRICKS;
				case 'M' -> Blocks.MOSSY_COBBLESTONE;
				default -> null;
			};
			if (b!=null) p.put(start+i,low+j,0,b);
		}
	}

	private static void roof(KingdomLot p) {
		p.box(-8,10,-8,8,10,8,Blocks.SPRUCE_PLANKS);
		for (int x=-6;x<=6;x+=3) p.box(x,9,-7,x,9,7,JOIST);
		for (int z:BENTS) {
			p.box(-7,8,z,7,8,z,BEAM);
			p.put(0,8,z,PEG);
			for (int s:SIDES) {
				p.corbel(s*2,7,z,EDGE,s<0?WEST:EAST);
				p.put(s*3,7,z,JOIST);
				p.put(s*4,7,z,BEAM);
				p.put(s*5,7,z,JOIST);
				p.corbel(s*6,7,z,EDGE,s<0?EAST:WEST);
			}
		}
		for (int s:SIDES) p.box(4*s,8,-7,4*s,8,7,BEAM);
		p.put(0,9,-2,LAMP);
		p.put(0,8,-2,Blocks.IRON_CHAIN);
		p.hanging(0,7,-2);
	}

	private static void pier(KingdomLot p) {
		p.box(0,1,0,0,6,0,PALE);
		for (int turn=0;turn<4;turn++) p.at(0,0,turn).shutter(0,1,1,Blocks.SPRUCE_TRAPDOOR);
		p.put(0,6,0,COPPER);
		p.put(0,6,1,BEAM);
		p.put(0,5,1,Blocks.IRON_CHAIN);
		p.hanging(0,4,1);
		p.corbel(0,5,-1,Blocks.SPRUCE_STAIRS,SOUTH);
		p.put(0,6,-1,JOIST);
	}

	private static void supper(KingdomLot p) {
		// A full block under every hoof. The golden squares sit flush with the
		// birch, leaving a three-by-three clear patch beside the reading stand.
		p.box(-3,1,-6,3,1,-2,Blocks.BIRCH_PLANKS);
		for (int s:SIDES) {
			p.put(3*s,1,-6,BEAM);
			p.put(3*s,1,-5,JOIST);
			p.put(3*s,1,-4,PEG);
			p.put(3*s,1,-3,JOIST);
			p.stair(3*s,1,-2,Blocks.SPRUCE_STAIRS,NORTH);
			p.put(2*s,1,-2,JOIST);
			p.put(2*s,1,-4,Blocks.STRIPPED_BIRCH_WOOD);
			for (int i:new int[]{-5,-3}) p.put(s,1,i,LAMP);
		}
		for (int x=-1;x<=1;x++) p.stair(x,1,-1,Blocks.BIRCH_STAIRS,NORTH);
		p.put(0,1,-4,Blocks.HONEYCOMB_BLOCK);
		p.workstation(2,2,-4,Blocks.LECTERN);

		p.box(-3,2,-8,3,8,-8,BOARDS);
		for (int s:SIDES) {
			p.box(s*3,2,-7,s*3,7,-7,BEAM);
			p.put(s*3,3,-7,PEG);
			p.put(s*3,7,-7,PEG);
			p.corbel(s*2,8,-7,EDGE,s<0?WEST:EAST);
			p.stair(s*2,2,-7,EDGE,s<0?EAST:WEST);
		}
		p.box(-1,8,-7,1,8,-7,JOIST);
		p.box(-1,2,-7,1,2,-7,JOIST);
		// A single carrot worked into the wall, one side in relief.
		String[] carrot={"  v l","  lvl","  Gga"," Gga "," Gg  ","Ga   "};
		for (int j=0;j<carrot.length;j++) for (int i=0;i<carrot[j].length();i++) {
			Block inlay=switch (carrot[j].charAt(i)) {
				case 'l' -> Blocks.WOOL.lime();
				case 'v' -> Blocks.MOSS_BLOCK;
				case 'a' -> Blocks.HONEYCOMB_BLOCK;
				case 'g' -> Blocks.STRIPPED_ACACIA_WOOD;
				case 'G' -> LAMP;
				default -> null;
			};
			if (inlay!=null) p.put(i-2,8-j,-7,inlay);
		}
	}

	// The casks turn their lids out into a recessed bay so they stay usable.
	private static void pantry(KingdomLot p) {
		p.box(-2,0,-2,2,5,-2,Blocks.COBBLESTONE);
		p.box(-2,0,-1,2,0,0,BOARDS);
		p.box(-2,1,-1,2,4,0,Blocks.AIR);
		p.box(-2,5,-1,2,5,0,JOIST);
		for (int s:SIDES) {
			p.box(2*s,1,-1,2*s,4,-1,JOIST);
			p.box(2*s,1,0,2*s,5,0,BEAM);
			p.put(2*s,5,0,PEG);
			p.corbel(s,4,0,EDGE,s<0?WEST:EAST);
			p.workstation(s,1,-1,Blocks.BARREL);
		}
		p.put(0,1,-1,Blocks.CRAFTING_TABLE);
		p.box(-1,3,-1,1,3,-1,Blocks.SPRUCE_PLANKS);
		p.put(-1,2,-1,Blocks.PUMPKIN);
		p.put(1,2,-1,Blocks.MELON);
		p.put(0,4,-1,LAMP);
		p.shutter(0,4,0,Blocks.OAK_TRAPDOOR);
		p.put(0,5,0,PEG);
		p.put(-2,1,1,Blocks.HAY_BLOCK);
		p.put(-2,2,1,Blocks.COMPOSTER);
	}

	// Two drinking places hold water. A third waits under a dry spout.
	private static void trough(KingdomLot p) {
		p.box(-2,1,0,2,4,0,Blocks.TUFF_BRICKS);
		p.box(-2,4,1,2,4,1,JOIST);
		p.put(-1,1,1,Blocks.WATER_CAULDRON);
		p.put(0,1,1,Blocks.WATER_CAULDRON);
		p.put(1,1,1,Blocks.CAULDRON);
		p.put(1,3,0,Blocks.CHISELED_COPPER.waxed().weathered());
		p.workstation(1,3,1,Blocks.TRIPWIRE_HOOK);
		for (int s:SIDES) {
			p.put(s*2,1,1,BEAM);
			p.corbel(s*2,3,1,EDGE,NORTH);
		}
		p.hanging(-1,3,1);
	}

	private static void bench(KingdomLot p) {
		p.box(-2,1,0,2,2,0,BEAM);
		for (int x=-1;x<=1;x++) p.stair(x,1,1,Blocks.SPRUCE_STAIRS,NORTH);
		for (int s:SIDES) p.put(s*2,1,1,Blocks.DARK_OAK_SLAB);
		p.box(-1,2,0,1,2,0,Blocks.WOOL.pink());
		p.put(0,2,0,Blocks.WOOL.white());
		p.put(0,5,0,JOIST);
		p.put(0,6,0,Blocks.IRON_CHAIN);
		p.put(0,7,0,Blocks.IRON_CHAIN);
		p.hanging(0,4,0);
	}

	private static void entry(KingdomCanvas c,KingdomLot p) {
		// Matching the hinge to the ladder makes the open hatch the last rung.
		// Step west off the top beside the tulip. Below, exit south to the rug.
		p.box(3,1,3,5,13,3,BOARDS);
		p.box(3,1,4,3,13,4,JOIST);
		p.box(5,1,4,5,13,4,JOIST);
		p.box(3,4,5,5,13,5,BEAM);
		for (int x:new int[]{3,5}) {
			p.box(x,1,5,x,4,5,PALE);
			p.put(x,1,5,Blocks.CHISELED_TUFF_BRICKS);
			p.put(x,4,5,PEG);
			p.corbel(x,4,6,EDGE,NORTH);
		}
		p.put(4,4,5,LAMP);
		p.shutter(4,4,6,Blocks.OAK_TRAPDOOR);
		p.put(4,8,3,LAMP);
		p.put(4,12,3,COPPER);
		var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,EAST);
		for (int y=1;y<=13;y++) c.state(4,y,4,ladder);
		c.state(4,14,4,Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
				.setValue(TrapDoorBlock.FACING,EAST).setValue(TrapDoorBlock.HALF,Half.TOP));
	}
}
