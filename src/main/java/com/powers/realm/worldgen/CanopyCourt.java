package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.DOWN;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BED;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARPET;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_COPPER;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.EMERALD_BLOCK;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LECTERN;
import static net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POTTED_DARK_OAK_SAPLING;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.POTTED_OAK_SAPLING;
import static net.minecraft.world.level.block.Blocks.REDSTONE_LAMP;
import static net.minecraft.world.level.block.Blocks.SCAFFOLDING;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** Elderbough's high library. The lower road spirals up inside a split oak.
 * X and Z below refer to its heartwood. Y is the same datum as the river watch. */
public final class CanopyCourt {
	private static final int X=277,Z=273;
	public static final BlockPos LEVER=new BlockPos(ColourKingdom.GREEN.x()+X-9,105,ColourKingdom.GREEN.z()+Z);
	public static final BlockPos LADDER=LEVER.offset(0,3,-3);
	public static final BlockPos DOORS=LEVER.offset(19,4,0);
	private static final int[] SIDES={-1,1};
	private static final Block BARK=DARK_OAK_WOOD, FIR=STRIPPED_SPRUCE_WOOD;
	private static final Block STUD=CHISELED_COPPER.waxed().weathered();

	private CanopyCourt() {}

	public static void paint(KingdomCanvas land) {
		if (!land.near(256,250,296,299)) return;
		var c=new KingdomCanvas(land.index,land.minX-X,land.minZ-Z,
				(x,y,z,s)->land.state(x+X,y,z+Z,s));
		var p=new KingdomLot(c,0,0,0);
		HighOak.grow(p);
		if (c.near(-12,-12,12,11)) {
			hall(p);
			library(p);
			chandelier(p);
			climb(p);
		}
		if (c.near(4,-4,19,4)) roads(p);
	}

	private static void hall(KingdomLot p) {
		var c=p.c;
		var pale=SMOOTH_STONE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=Math.max(c.minX,-12);x<=Math.min(c.minX+15,12);x++)
			for (int z=Math.max(c.minZ,-11);z<=Math.min(c.minZ+15,11);z++) {
				int a=Math.abs(x),b=Math.abs(z),d=Math.max(a-10,Math.max(b-9,a+b-15));
				if (d>2) continue;
				// Dark rolled drip board, lighter soffit and a moss roof sloping up into the fork.
				if (d>0) {
					p.put(x,53,z,d==2?DARK_OAK_SLAB:FIR);
					if (d==1) p.put(x,54,z,OAK_LEAVES);
					continue;
				}
				p.put(x,43,z,BARK);
				p.put(x,55,z,OAK_PLANKS);
				if (d==0) {
					p.box(x,44,z,x,53,z,Math.floorMod(x+z,3)==0?BARK:OAK_LOG);
					p.put(x,54,z,FIR);
					p.put(x,56,z,MOSS_CARPET);
					continue;
				}
				p.box(x,45,z,x,54,z,AIR);
				// A pale path inlaid through a darker oval. Two irregular old repairs
				// interrupt it near the bridge and behind the lectern.
				if (d==-1) p.put(x,44,z,FIR);
				else if (a+b==5 || b==2 && x>3) p.put(x,44,z,(x+z)%3==0?DARK_PRISMARINE:POLISHED_ANDESITE);
				else if ((x>=6 && z>=-1 && z<=x-7) || x< -2 && z<=-2 && a+b<9)
					p.put(x,44,z,(x-z)%3==0?MOSSY_STONE_BRICKS:ANDESITE);
				else c.state(x,44,z,pale);
				if (d==-1) {
					p.put(x,52,z,OAK_LEAVES);
					p.put(x,53,z,STRIPPED_OAK_WOOD);
					p.put(x,54,z,BARK);
				} else if (d==-2) p.put(x,54,z,FIR);
				else if (x==-5 || x==6 || z==-6 || z==5) p.put(x,54,z,STRIPPED_OAK_WOOD);
			}

		for (int side:SIDES) {
			for (int x:new int[]{-4,0,4}) window(p.at(x,9*side,side>0?0:2));
			window(p.at(10,side*4,3));
			for (int t:SIDES) {
				p.box(7*t,45,7*side,7*t,51,7*side,BARK);
				p.put(7*t,51,7*side,STUD);
				p.put(7*t,52,7*side,AZALEA_LEAVES);
				p.box(6*t,53,6*side,6*t,54,6*side,FIR);
				c.state(6*t,52,6*side,END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,DOWN));
				p.box(2*t,53,7*side,2*t,54,7*side,FIR);
				c.state(2*t,52,7*side,END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,DOWN));
			}
		}
		// Two tall, slightly uneven shoots curl over the scriptorium.
		p.box(-9,45,-6,-9,50,-6,BARK);
		p.box(-8,50,-6,-8,52,-6,OAK_LEAVES);
		p.box(-8,45,6,-8,49,6,BARK);
		p.box(-8,50,6,-8,52,6,AZALEA_LEAVES);
		p.box(-9,51,4,-9,52,5,OAK_LEAVES);
		var bed=BED.green().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		for (int x=3;x<=4;x++) {
			c.state(x,45,-7,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			c.state(x,45,-6,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		}
		var table=SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE,0);
		for (int x:new int[]{2,5}) {
			c.state(x,45,-7,table);
			p.put(x,46,-7,x==2?POTTED_DARK_OAK_SAPLING:POTTED_OAK_SAPLING);
		}
		p.box(0,45,-5,6,45,-3,MOSS_CARPET);
		p.box(1,45,-4,5,45,-4,CARPET.green());
		p.put(-1,45,-4,MOSS_CARPET);
		p.put(7,45,-4,MOSS_CARPET);
		p.put(3,45,-4,CARPET.lime());
		// The high reading bench faces the south windows.
		p.box(-3,45,7,3,45,7,SPRUCE_SLAB);
		for (int x:new int[]{-3,3}) {
			p.put(x,45,7,FIR);
			p.put(x,46,7,x==3?LANTERN:POTTED_FERN);
		}
		p.put(0,45,7,CARTOGRAPHY_TABLE);
	}

	private static void window(KingdomLot p) {
		// Front is outside. A deep green stone saddle catches a narrow clear
		// strip of daylight between four-sided bark and shutters.
		p.box(0,47,1,0,50,2,AIR);
		p.box(0,47,0,0,50,0,GLASS);
		p.put(0,46,0,EMERALD_BLOCK);
		p.put(0,51,0,EMERALD_BLOCK);
		p.put(0,52,0,AZALEA_LEAVES);
		p.corbel(0,46,1,DARK_OAK_STAIRS,NORTH);
		p.stair(0,51,1,SPRUCE_STAIRS,NORTH);
		for (int s:SIDES) {
			p.box(s,45,0,s,52,0,BARK);
			p.box(s,47,1,s,50,1,OAK_LOG);
			p.corbel(s,46,1,SPRUCE_STAIRS,NORTH);
			p.box(s,51,1,s,52,1,OAK_LEAVES);
		}
		var inside=p.at(0,-1,2);
		for (int i=-1;i<=1;i++) inside.shutter(i,45,0,SPRUCE_TRAPDOOR);
	}

	private static void library(KingdomLot p) {
		var c=p.c;
		// The wide arch frames a writing recess. Its left return conceals the
		// top of a ladder, accessible by walking around the end of the stacks.
		for (int s:SIDES) {
			p.box(-5,45,3*s,-5,50,6*s,BOOKSHELF);
			p.box(-5,45,3*s,-5,50,3*s,OAK_LOG);
			p.box(-5,45,6*s,-5,50,6*s,BARK);
			p.box(-5,51,3*s,-5,51,6*s,OAK_LEAVES);
			p.corbel(-5,48,2*s,SPRUCE_STAIRS,s>0?SOUTH:NORTH);
			p.corbel(-5,49,s,SPRUCE_STAIRS,s>0?SOUTH:NORTH);
			p.put(-5,49,2*s,FIR);
			p.box(-4,49,3*s,-4,50,3*s,DARK_OAK_FENCE);
			p.hanging(-4,48,3*s);
		}
		p.box(-5,50,-5,-5,50,5,STRIPPED_OAK_WOOD);
		p.box(-5,51,-2,-5,51,2,AZALEA_LEAVES);
		p.box(-5,52,-6,-5,53,6,BARK);
		p.box(-4,51,-3,-4,51,3,FIR);
		p.at(-3,-2,1).workstation(0,45,0,LECTERN);
		p.box(-8,45,-4,-8,49,-1,BOOKSHELF);
		p.box(-8,50,-4,-8,50,-1,SPRUCE_SLAB);
		p.box(-8,45,2,-8,48,4,BOOKSHELF);
		p.box(-8,49,2,-8,49,4,SPRUCE_SLAB);
		p.put(-7,45,2,FIR);
		p.put(-7,46,2,LANTERN);
		p.put(-7,45,3,SPRUCE_SLAB);
		p.stair(-7,45,4,SPRUCE_STAIRS,SOUTH);

		p.box(-10,39,-4,-6,43,1,BARK);
		p.box(-9,39,-3,-7,39,0,SPRUCE_PLANKS);
		p.box(-9,40,-3,-7,43,0,AIR);
		p.box(-10,40,-3,-10,44,-3,BARK);
		for (int y=40;y<=44;y++) c.state(-9,y,-3,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,EAST));
		p.put(-7,40,-3,CARTOGRAPHY_TABLE);
		p.put(-7,41,-3,LANTERN);
		p.put(-7,40,-2,SPRUCE_STAIRS);
		p.box(-7,40,0,-7,42,0,BOOKSHELF);
		p.put(-8,41,1,REDSTONE_LAMP);
		p.put(-9,42,1,STUD);
		c.state(-9,41,0,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH)
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL));
	}

	private static void chandelier(KingdomLot p) {
		// The four arms are one block out of phase vertically. All of the
		// rails are joined explicitly, including where they meet the drop.
		p.put(1,54,-1,STRIPPED_OAK_WOOD);
		p.box(1,50,-1,1,53,-1,OAK_FENCE);
		p.put(1,49,-1,STUD);
		var cross=p.at(1,-1,0);
		for (int i=-3;i<=3;i++) cross.across(i,51,0,OAK_FENCE);
		var lower=cross.at(0,0,1);
		for (int i=-2;i<=2;i++) lower.across(i,50,0,OAK_FENCE);
		for (int s:SIDES) {
			cross.hanging(3*s,50,0);
			lower.hanging(2*s,49,0);
		}
		p.hanging(1,48,-1);
	}

	private static void landing(KingdomLot p,int x1,int x2,int y,int z1,int z2) {
		p.box(x1,y,z1,x2,y,z2,SPRUCE_PLANKS);
		p.box(x1,y+1,z1,x2,y+3,z2,AIR);
	}

	private static void step(KingdomCanvas c,int x,int y,int z,Direction up) {
		c.box(x,y+1,z,x,y+3,z,AIR);
		c.stair(x,y,z,SPRUCE_STAIRS,up);
	}

	private static void climb(KingdomLot p) {
		// One continuous turn of 28 steps. The high road passes the stairwell
		// on its north side, with the opening of the rail facing the doors.
		var c=p.c;
		for (int i=0;i<7;i++) {
			for (int x=4;x<=6;x++) {
				step(c,x,17+i,-1-i,NORTH);
				step(c,-x,31+i,-6+i,SOUTH);
			}
			for (int z=-9;z<=-8;z++) step(c,3-i,24+i,z,WEST);
			for (int z=3;z<=4;z++) step(c,-3+i,38+i,z,EAST);
		}
		landing(p,4,6,23,-9,-8);
		landing(p,-6,-4,30,-9,-7);
		landing(p,-6,-4,37,1,4);
		landing(p,4,6,44,3,4);
		// Wrap the two exposed corners where the trunk pinches away. Each
		// window turns onto the next flight, right down to the outer tread.
		for (int s:SIDES) {
			int y=s==1?23:30;
			p.box(5*s,y-2,-10,7*s,y+4,-10,BARK);
			p.box(7*s,y-2,-9,7*s,y+4,-8,BARK);
			p.box(5*s,y+1,-10,6*s,y+3,-10,GLASS);
			p.box(7*s,y+1,-9,7*s,y+3,-8,STAINED_GLASS.lime());
			p.box(5*s,y+4,-9,6*s,y+4,-8,STRIPPED_OAK_WOOD);
			p.put(7*s,y,-10,STUD);
			p.put(7*s,y+4,-10,AZALEA_LEAVES);
		}
		// Light falls in at each bend. The three openings follow the rising stair.
		for (int i=0;i<3;i++) {
			p.box(7,20+i,-3-i,12,21+i,-3-i,AIR);
			p.box(7,20+i,-3-i,7,21+i,-3-i,STAINED_GLASS.lime());
			p.box(1-i,27+i,-12,1-i,28+i,-10,AIR);
			p.box(1-i,27+i,-10,1-i,28+i,-10,GLASS);
			p.box(-11,33+i,-4+i,-7,34+i,-4+i,AIR);
			p.box(-7,33+i,-4+i,-7,34+i,-4+i,STAINED_GLASS.lime());
		}
		for (int[] seat:new int[][]{{3,25,-7},{-3,32,-6},{-3,39,1},{0,42,2}}) {
			// Recessed into the outer face of the turn so the treads stay full width.
			int x=seat[0],y=seat[1],z=seat[2];
			p.put(x,y,z,SHROOMLIGHT);
			p.put(x,y-1,z,STRIPPED_OAK_WOOD);
		}
		for (int x=0;x<=3;x++) {
			p.across(x,45,2,DARK_OAK_FENCE);
			p.across(x,45,5,DARK_OAK_FENCE);
		}
		for (int z=2;z<=5;z++) p.at(-1,z,1).across(0,45,0,DARK_OAK_FENCE);
		for (int z:new int[]{2,5}) {
			p.put(-1,45,z,FIR);
			p.put(3,45,z,FIR);
			p.put(3,46,z,LANTERN);
		}
	}

	private static void roads(KingdomLot p) {
		// Cool, bark-lined arch beneath the bridge. Match the watch's cobble,
		// timber and copper at both seams.
		p.box(4,16,0,19,16,1,COBBLESTONE);
		p.box(7,16,-1,19,16,-1,FIR);
		p.box(4,16,1,19,16,1,FIR);
		for (int x:new int[]{6,8,13,17}) p.put(x,16,0,ANDESITE);
		p.box(4,17,0,19,20,1,AIR);
		p.box(7,17,-1,19,20,-1,AIR);
		p.box(10,21,-1,10,21,1,OAK_LOG);
		p.put(10,21,0,STUD);
		for (int s:SIDES) {
			p.box(10,16,s*2,10,21,s*2,BARK);
			p.put(10,20,s*2,STUD);
			p.put(11,19,s*2,FIR);
			p.put(11,20,s*2,LANTERN);
			p.box(16,16,2*s,16,17,2*s,BARK);
			p.put(16,18,2*s,OAK_SLAB);
		}
		p.put(5,21,0,FIR);
		p.hanging(5,20,0);
		p.box(11,44,-1,19,44,1,SPRUCE_PLANKS);
		p.box(11,45,-1,19,49,1,AIR);
		p.box(10,45,0,10,47,1,AIR);
		p.box(10,47,0,10,47,1,STRIPPED_OAK_WOOD);
		p.box(10,48,0,10,50,1,STAINED_GLASS.lime());
		p.box(10,51,0,10,51,1,EMERALD_BLOCK);
		WardenHouse.door(p.c,10,45,0,DARK_OAK_DOOR,EAST,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,10,45,1,DARK_OAK_DOOR,EAST,DoorHingeSide.RIGHT);
		for (int s:SIDES) {
			p.box(11,43,s,19,43,s,BARK);
			p.box(11,44,2*s,19,44,2*s,FIR);
			for (int x=11;x<=19;x++) p.across(x,45,2*s,DARK_OAK_FENCE);
			for (int x:new int[]{11,15,18}) {
				p.box(x,42,2*s,x,46,2*s,BARK);
				p.put(x,46,2*s,STUD);
				p.put(x,47,2*s,x==15?LANTERN:SPRUCE_SLAB);
				p.box(x,43,-1,x,43,1,STRIPPED_DARK_OAK_WOOD);
			}
			p.box(10,44,s<0?-1:2,10,51,s<0?-1:2,BARK);
			p.box(11,48,2*s,11,52,2*s,OAK_LOG);
			p.box(12,48,2*s,12,49,2*s,AZALEA_LEAVES);
			p.box(11,50,2*s,13,50,2*s,FIR);
			p.hanging(13,49,2*s);
		}
		p.box(11,51,-1,12,51,1,SPRUCE_PLANKS);
		p.box(13,50,-1,13,50,1,DARK_OAK_SLAB);
		p.box(11,52,-1,11,52,1,AZALEA_LEAVES);
		p.put(15,44,0,CHISELED_STONE_BRICKS);
	}
}
