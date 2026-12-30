package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The garden infirmary, drawn looking out of the double doors. CopperGarden
 * turns the entire building, including its two beds, to face the council. */
final class CopperWard {
	private static final Block TOE=Blocks.TUFF_BRICKS,STONE=Blocks.STONE_BRICKS,ASH=Blocks.POLISHED_ANDESITE;
	private static final Block BEAM=Blocks.DARK_OAK_WOOD,TIE=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block FIRE=Blocks.STRIPPED_ACACIA_WOOD,BOARD=Blocks.ACACIA_PLANKS;
	private static final Block IVORY=Blocks.SMOOTH_SANDSTONE,BONE=Blocks.SMOOTH_SANDSTONE_STAIRS;
	private static final Block BOLT=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block RIDGE=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block BRACE=Blocks.DARK_OAK_STAIRS,CURVE=Blocks.ACACIA_STAIRS;
	private static final Block OAK=Blocks.OAK_PLANKS,SEAT=Blocks.SPRUCE_STAIRS;
	private static final Block PAD=Blocks.CARPET.orange();
	private static final int[] SIGNS={-1,1};

	private CopperWard() {}

	static void paint(KingdomLot p) {
		if (p.near(-15,-17,15,11)) {
			shell(p);
			windows(p);
			roof(p);
			hall(p);
			ward(p);
			CopperWardDetails.paint(p);
		}
		if (p.near(-6,8,6,26)) bridge(p);
	}

	private static void shell(KingdomLot p) {
		// The raised ward fills the east end of the old transverse hall.
		for (int k=0;k<2;k++) {
			int a=k==0?-12:-11,b=k==0?12:1,n=k==0?-4:-14,s=k==0?8:-4;
			p.box(a,1,n,b,3,s,STONE);
			p.box(a,1,n,b,1,s,TOE);
			p.box(a,4,n,b,4,s,BEAM);
			p.box(a+1,4,n+1,b-1,4,s-1,OAK);
			p.box(a,5,n,b,10,s,IVORY);
			p.box(a+1,5,n+1,b-1,10,s-1,Blocks.AIR);
			p.box(a,10,n,b,10,s,BEAM);
			p.box(a+1,10,n+1,b-1,10,s-1,Blocks.SPRUCE_PLANKS);
			for (int x:new int[]{a,b}) for (int z:new int[]{n,s}) {
				p.box(x,4,z,x,10,z,BEAM);
				p.put(x,9,z,BOLT);
			}
		}
		p.box(-6,5,-4,-3,8,-4,Blocks.AIR);
		p.box(-6,4,-4,-3,4,-4,TIE);
		p.box(-7,9,-4,-2,9,-4,BEAM);
		p.corbel(-6,8,-4,BRACE,WEST);
		p.corbel(-3,8,-4,BRACE,EAST);
		for (int x:new int[]{-7,-2}) {
			p.box(x,5,-4,x,9,-4,TIE);
			p.put(x,8,-4,BOLT);
			p.put(x,5,-4,ASH);
		}
		for (int x:new int[]{-11,-3,3,11}) post(p.at(x,8,0));
		for (int x:new int[]{2,11}) post(p.at(x,-4,2));
		for (int side:SIGNS) {
			var wall=p.at(12*side,2,side<0?1:3);
			for (int x:new int[]{-6,0,6}) post(wall.at(x,0,0));
		}
		post(p.at(-11,-14,2));
		post(p.at(1,-14,2));
	}

	private static void post(KingdomLot p) {
		p.box(0,1,1,0,2,1,TOE);
		p.put(0,3,1,ASH);
		p.put(0,4,1,Blocks.CHISELED_STONE_BRICKS);
		p.box(0,5,0,0,10,0,BEAM);
		p.box(0,5,1,0,8,1,TIE);
		p.put(0,9,1,BOLT);
		p.put(0,10,1,BEAM);
		p.corbel(0,10,2,BRACE,NORTH);
	}

	private static void windows(KingdomLot p) {
		window(p.at(-7,8,0),true);
		window(p.at(7,8,0),true);
		window(p.at(7,-4,2),false);
		for (int side:SIGNS) {
			var end=p.at(12*side,2,side<0?1:3);
			window(end.at(-3,0,0),false);
			window(end.at(3,0,0),false);
			window(p.at(-5+side*6,-9,side<0?1:3),true);
		}
		// A dried copper leaf over the lintel and two warm lights.
		p.box(-2,5,8,3,9,8,BEAM);
		for (int x=0;x<=1;x++) {
			var door=Blocks.ACACIA_DOOR.defaultBlockState().setValue(DoorBlock.FACING,NORTH)
					.setValue(DoorBlock.HINGE,x==0?DoorHingeSide.LEFT:DoorHingeSide.RIGHT);
			p.c.state(x,5,8,door);
			p.c.state(x,6,8,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
			p.put(x,7,8,FIRE);
			p.put(x,8,8,Blocks.STAINED_GLASS.orange());
			int i=x==0?-1:2;
			p.box(i,5,8,i,7,8,TIE);
			p.put(i,8,8,BOLT);
		}
	}

	private static void window(KingdomLot p,boolean broad) {
		p.box(-2,5,0,2,9,0,TIE);
		p.box(-1,5,0,1,5,0,FIRE);
		for (int x=-1;x<=1;x++) {
			for (int y=6;y<=8;y++) p.across(x,y,0,y==8 ? Blocks.STAINED_GLASS_PANE.orange() : Blocks.GLASS_PANE);
			p.corbel(x,5,1,BONE,NORTH);
			p.stair(x,9,1,CURVE,NORTH);
		}
		for (int s:SIGNS) for (int y=6;y<=8;y++) p.shutter(2*s,y,1,Blocks.ACACIA_TRAPDOOR);
		p.put(0,2,0,Blocks.IRON_BARS);
		p.put(0,3,0,ASH);
		p.put(0,2,-1,Blocks.OCHRE_FROGLIGHT);
		if (broad) {
			p.box(-1,5,1,1,5,1,Blocks.ROOTED_DIRT);
			p.put(-1,6,1,Blocks.AZURE_BLUET);
			p.put(0,6,1,Blocks.FERN);
			p.put(1,6,1,Blocks.ORANGE_TULIP);
			for (int u=-1;u<=1;u++) p.shutter(u,5,2,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	private static final int[] HALL={19,18,17,16,15,13,12,11,11};
	private static final int[] WARD={22,21,19,17,16,14,13,12,11};

	// Intersect the two pitches before laying tiles. The taller roof wins
	// above the crossing and both valleys run out over the rear gutters.
	private static void roof(KingdomLot p) {
		for (int x=-14;x<=14;x++) for (int z=-16;z<=10;z++) {
			int a=Math.abs(z-2),b=Math.abs(x+5);
			int hall=a<9?HALL[a]:0,ward=b<9?WARD[b]:0;
			int y=Math.max(hall,ward);
			if (y==0) continue;
			boolean tall=ward>hall;
			boolean end=tall ? z==10 || z==-16 : Math.abs(x)==14;
			boolean face=tall ? z==8 || z==-14 : Math.abs(x)==12;
			int d=tall ? b:a;
			if (face && y>11) p.box(x,11,z,x,y-1,z,IVORY);
			if (y>11) p.box(x,Math.max(11,y-2),z,x,y-1,z,end ? BEAM : BOARD);
			if (d==0) {
				p.put(x,y,z,end?IVORY:RIDGE);
				p.put(x,y+1,z,end?Blocks.SMOOTH_SANDSTONE_SLAB:Blocks.CUT_COPPER_SLAB.waxed().unaffected());
			} else if (d==7 && !tall) p.put(x,y,z,end?IVORY:FIRE);
			else {
				boolean valley=hall>0 && ward>0 && Math.abs(hall-ward)<=1 && d<8;
				Block tile=end?BONE:valley?Blocks.CUT_COPPER_STAIRS.waxed().exposed():CURVE;
				p.stair(x,y,z,tile,tall ? x< -5?EAST:WEST : z<2?SOUTH:NORTH);
			}
		}
		emblem(p.at(-5,8,0),true);
		emblem(p.at(-5,-14,2),false);
		for (int s:SIGNS) emblem(p.at(12*s,2,s<0?1:3),false);
		lanternWindow(p.at(7,9,0));
		// Catch runoff from the front valley in a little stone trough.
		p.box(-12,10,9,-12,10,11,TIE);
		p.put(-12,10,11,BOLT);
		p.box(-12,2,11,-12,9,11,Blocks.IRON_CHAIN);
		p.put(-12,1,11,Blocks.WATER_CAULDRON);
		p.put(-13,1,11,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(-11,1,11,Blocks.STONE_BRICK_SLAB);
		p.put(-13,1,10,Blocks.FERN);
		// A flue above the dispensary boiler, with a sheltered cap.
		p.box(8,10,-2,9,18,-1,Blocks.BRICKS);
		p.box(8,17,-2,9,17,-1,ASH);
		for (int x=8;x<=9;x++) {
			p.put(x,19,-2,Blocks.BRICK_WALL);
			p.put(x,19,-1,Blocks.BRICK_WALL);
		}
		p.box(8,20,-2,9,20,-1,Blocks.STONE_BRICK_SLAB);
	}

	private static void lanternWindow(KingdomLot p) {
		p.box(-2,12,-2,2,14,0,BEAM);
		p.box(-1,13,-1,1,14,-1,Blocks.OCHRE_FROGLIGHT);
		p.box(-1,13,0,1,14,0,Blocks.STAINED_GLASS.orange());
		p.box(0,13,0,0,14,0,TIE);
		p.box(-2,12,1,2,12,1,FIRE);
		for (int s:SIGNS) {
			p.put(2*s,13,1,BOLT);
			p.put(2*s,14,1,FIRE);
			for (int z=-2;z<=1;z++) {
				for (int i=1;i<=3;i++) {
					int y=17-i;
					p.put(s*i,y-1,z,z==1 ? BEAM : BOARD);
					p.stair(s*i,y,z,z==1 ? BONE : CURVE,s<0?EAST:WEST);
				}
				p.put(0,15,z,BEAM);
				p.put(0,16,z,z==1 ? IVORY : RIDGE);
				p.put(0,17,z,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
			}
		}
	}

	private static void emblem(KingdomLot p,boolean front) {
		p.box(-5,11,1,5,11,1,BEAM);
		p.box(-2,12,0,2,15,0,BEAM);
		p.box(-1,12,0,1,14,0,Blocks.STAINED_GLASS.orange());
		p.box(-1,12,-1,1,14,-1,Blocks.OCHRE_FROGLIGHT);
		for (int s:SIGNS) {
			p.put(2*s,11,1,BOLT);
			p.box(2*s,12,1,2*s,14,1,FIRE);
			p.put(s,15,1,FIRE);
			p.put(3*s,12,1,TIE);
			p.corbel(4*s,12,1,BRACE,s<0?WEST:EAST);
		}
		p.put(0,16,1,BOLT);
		if (front) {
			p.box(0,12,1,0,14,1,IVORY);
			p.box(-1,13,1,1,13,1,IVORY);
			p.box(0,17,1,0,20,1,BEAM);
		} else {
			p.box(0,12,1,0,14,1,TIE);
			p.put(0,15,1,FIRE);
		}
	}

	private static void hall(KingdomLot p) {
		for (int x:new int[]{-9,-4,3,10}) {
			p.box(x,9,-3,x,9,7,BEAM);
			p.corbel(x,8,-3,SEAT,NORTH);
			p.corbel(x,8,7,SEAT,SOUTH);
		}
		for (int z:new int[]{0,5}) {
			p.box(-11,9,z,11,9,z,TIE);
			for (int x:new int[]{-9,-4,3,10}) p.put(x,9,z,BOLT);
		}
		for (int x:new int[]{-7,0,7}) {
			p.put(x,9,2,Blocks.IRON_CHAIN);
			p.hanging(x,8,2);
		}
		// Carry the oak boards towards the open screen, with an orange
		// stitch marking the turn out of the waiting room.
		p.box(-5,4,1,1,4,2,Blocks.BIRCH_PLANKS);
		p.box(0,4,1,1,4,7,Blocks.BIRCH_PLANKS);
		p.box(-5,4,-3,-4,4,1,Blocks.BIRCH_PLANKS);
		for (int z=-3;z<=0;z++) p.put(-6,4,z,FIRE);
		for (int x=-6;x<=-1;x++) p.put(x,4,3,FIRE);
		p.put(-6,4,3,BOLT);
		for (int z=3;z<=7;z++) p.put(-1,4,z,FIRE);

		// Tea and a quiet bench in the afternoon window.
		for (int x=-10;x<=-8;x++) p.stair(x,5,7,SEAT,SOUTH);
		for (int x=-6;x<=-4;x++) p.stair(x,5,7,SEAT,SOUTH);
		p.put(-7,5,7,TIE);
		p.put(-7,6,7,Blocks.FLOWER_POT);
		p.box(-9,5,4,-5,5,5,Blocks.CARPET.brown());
		p.box(-8,5,4,-6,5,4,PAD);
		p.box(-11,5,0,-11,7,3,Blocks.BOOKSHELF);
		p.box(-11,8,0,-11,8,3,Blocks.SPRUCE_SLAB);
		p.put(-11,5,-2,TIE);
		p.put(-11,6,-2,Blocks.POTTED_FERN);
		p.workstation(-8,5,-2,Blocks.LECTERN);

		// Pharmacy counter, a staff passage at the short end, a brick
		// boiler under its flue, and a jar of honey above the sink.
		p.box(5,5,2,10,5,2,TIE);
		p.box(10,5,0,10,5,2,TIE);
		p.put(5,6,2,Blocks.POTTED_BLUE_ORCHID);
		p.put(7,6,2,Blocks.BREWING_STAND);
		p.put(10,6,2,Blocks.LANTERN);
		p.box(4,5,-3,7,5,-3,Blocks.SPRUCE_PLANKS);
		p.put(5,5,-3,Blocks.WATER_CAULDRON);
		p.put(6,6,-3,Blocks.FLOWER_POT);
		p.box(4,8,-3,7,8,-3,BEAM);
		p.put(5,9,-3,Blocks.HONEY_BLOCK);
		p.workstation(4,7,-3,Blocks.SPRUCE_SHELF);
		p.box(8,5,-2,9,9,-2,Blocks.BRICKS);
		p.workstation(8,5,-2,Blocks.SMOKER);
		p.put(9,6,-1,Blocks.BRICK_SLAB);
		p.put(9,5,-1,Blocks.BRICKS);
		p.put(8,7,-1,Blocks.IRON_TRAPDOOR);
		p.box(8,8,-1,9,9,-1,Blocks.BRICKS);
		p.box(11,5,-1,11,7,0,Blocks.BOOKSHELF);
		p.box(5,5,7,10,5,7,TIE);
		p.put(6,6,7,Blocks.POTTED_OXEYE_DAISY);
		p.put(9,6,7,Blocks.LANTERN);
		p.stair(7,5,6,SEAT,NORTH);
		p.stair(8,5,6,SEAT,NORTH);
	}

	private static void ward(KingdomLot p) {
		p.box(-5,4,-10,-4,4,-5,Blocks.BIRCH_PLANKS);
		for (int z:new int[]{-6,-11}) {
			p.box(-10,9,z,0,9,z,BEAM);
			p.corbel(-10,8,z,BRACE,WEST);
			p.corbel(0,8,z,BRACE,EAST);
			p.hanging(-9,8,z);
			p.hanging(-1,8,z);
		}
		for (int x:new int[]{-6,-3}) {
			var bed=(x==-6?Blocks.BED.orange():Blocks.BED.white()).defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
			p.c.state(x,5,-11,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
			p.c.state(x,5,-12,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		}
		p.put(-4,5,-11,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(-4,6,-11,Blocks.BELL);
		p.stair(-8,5,-11,SEAT,WEST);
		p.box(-10,5,-8,-10,5,-5,Blocks.SPRUCE_PLANKS);
		p.put(-10,5,-7,Blocks.WATER_CAULDRON);
		p.put(-10,6,-8,Blocks.FLOWER_POT);
		p.box(-10,6,-5,-10,7,-5,Blocks.WOOL.white());
		p.workstation(-10,8,-5,Blocks.SPRUCE_SHELF);
		p.box(0,5,-7,0,5,-6,OAK);
		p.put(0,6,-6,Blocks.LANTERN);
		p.put(0,6,-7,Blocks.POTTED_AZURE_BLUET);
		p.stair(-1,5,-6,SEAT,WEST);
		p.box(-7,5,-8,-6,5,-6,Blocks.CARPET.brown());
	}

	private static void bridge(KingdomLot p) {
		p.box(-2,0,23,2,0,26,STONE);
		p.box(-1,0,23,1,0,26,ASH);
		p.put(-1,0,24,Blocks.ANDESITE);
		p.put(1,0,25,Blocks.ANDESITE);
		for (int i=0;i<4;i++) {
			int z=22-i;
			p.box(-3,0,z,3,i,z,STONE);
			for (int x=-2;x<=2;x++) {
				boolean worn=i==0 && x==-2 || i==1 && x==1 || i==3 && x==2;
				p.stair(x,i+1,z,worn?Blocks.COBBLESTONE_STAIRS:Blocks.STONE_BRICK_STAIRS,NORTH);
			}
			for (int s:SIGNS) {
				p.put(3*s,i+1,z,ASH);
				p.put(3*s,i+2,z,i==0?Blocks.LANTERN:Blocks.POLISHED_ANDESITE_SLAB);
			}
		}
		p.box(-3,3,9,3,3,18,TIE);
		p.box(-3,4,9,3,4,18,BEAM);
		p.box(-2,4,9,2,4,18,BOARD);
		p.box(-1,4,9,1,4,18,OAK);
		for (int s:SIGNS) {
			int x=3*s;
			for (int z=9;z<=18;z++) {
				if (z==9 || z==14 || z==18) {
					p.box(x,0,z,x,4,z,STONE);
					p.put(x,1,z,TOE);
					p.put(x,4,z,ASH);
					p.put(x,5,z,BOLT);
					p.box(x,6,z,x,8,z,Blocks.ACACIA_FENCE);
					p.corbel(x-s,2,z,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
					p.corbel(x-s,8,z,CURVE,s<0?WEST:EAST);
					p.box(-2,4,z,2,4,z,TIE);
				} else {
					p.workstation(x,5,z,Blocks.ANVIL);
					p.put(x,6,z,PAD);
				}
			}
			for (int z:new int[]{10,13,15,17})
				p.corbel(x,2,z,Blocks.STONE_BRICK_STAIRS,z==10 || z==15?NORTH:SOUTH);
			p.hanging(s<0?-1:2,8,10);
			p.hanging(s*2,8,17);
		}
		p.box(-3,9,9,3,9,18,BOARD);
		for (int z:new int[]{9,14,18}) p.box(-3,9,z,3,9,z,FIRE);
		for (int s:SIGNS) {
			for (int z=11;z<=19;z++) {
				boolean edge=z==19;
				for (int d=1;d<=4;d++) {
					int y=13-d;
					if (d<4) p.put(s*d,y-1,z,d==3?BEAM:BOARD);
					p.stair(s*d,y,z,edge?BONE:CURVE,s<0?EAST:WEST);
				}
				p.put(0,12,z,edge?IVORY:RIDGE);
				p.put(0,13,z,edge?Blocks.SMOOTH_SANDSTONE_SLAB:Blocks.CUT_COPPER_SLAB.waxed().unaffected());
			}
			p.put(3*s,9,19,BOLT);
		}
		p.box(-2,10,18,2,10,18,FIRE);
		p.put(0,11,18,BOLT);
		p.put(0,10,18,Blocks.STAINED_GLASS.orange());
		p.put(0,10,17,Blocks.OCHRE_FROGLIGHT);
	}
}
