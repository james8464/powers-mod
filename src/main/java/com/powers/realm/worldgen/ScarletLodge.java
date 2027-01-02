package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

/** An old forester's room, a high music hall and a lower, later kitchen around a rose court. */
public final class ScarletLodge {
	public static final BlockPos DOOR=ScarletWood.CENTRE.offset(0,2,2);
	public static final BlockPos NOTE=ScarletWood.CENTRE.offset(-5,2,-18);
	private static final Block POST=Blocks.DARK_OAK_LOG, FRAME=Blocks.DARK_OAK_WOOD, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block GOLD=Blocks.STRIPPED_SPRUCE_WOOD, FLOOR=Blocks.OAK_PLANKS, DECK=Blocks.SPRUCE_PLANKS;
	private static final Block TRIM=Blocks.DARK_OAK_STAIRS, STOOL=Blocks.SPRUCE_STAIRS, LIP=Blocks.DARK_OAK_SLAB;
	private static final Block RED=Blocks.MANGROVE_PLANKS, GLASS=Blocks.STAINED_GLASS.red(), LIME=Blocks.DYED_TERRACOTTA.white();
	private static final Block STONE=Blocks.STONE_BRICKS, TOE=Blocks.TUFF_BRICKS, STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block LEAF=Blocks.AZALEA_LEAVES, BLOOM=Blocks.FLOWERING_AZALEA_LEAVES;
	private static final int[] SIDES={-1,1};
	private static final int[] RIDGE={111,110,108,106,105,103,102,101,100,99,98,97,97};
	private static final int[] WEST_CAP={101,100,98,97,95,94,93,92,92};
	private static final int[] EAST_CAP={100,99,97,95,94,93,92,92};

	private ScarletLodge() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-28,-38,28,18)) return;
		var p=new KingdomLot(c,0,0,0);
		garden(p);
		if (p.near(-12,-21,12,7)) hall(p);
		if (p.near(-23,-17,-10,-1)) hearth(p.at(-10,-9,1));
		if (p.near(8,-13,22,6)) kitchen(p.at(15,4,0));
		if (p.near(-10,-23,10,2)) interior(p);
	}

	private static void hall(KingdomLot p) {
		p.box(-10,83,-19,10,84,2,TOE);
		p.box(-9,84,-18,9,84,1,FLOOR);
		p.box(-10,92,-19,10,92,2,DECK);
		p.box(-4,92,-11,4,92,-5,Blocks.AIR);
		for (int s:SIDES) {
			int x=s*10;
			p.box(x,85,-19,x,97,2,OAK);
			for (int z:new int[]{-19,-14,-9,-4,2}) p.box(x,85,z,x,97,z,POST);
			p.box(x,91,-19,x,92,2,FRAME);
			var side=p.at(x,-16,s>0 ? 3 : 1);
			window(side,86,1);
			window(side,94,1);
			for (int z:new int[]{-13,-3}) {
				p.box(5*s,85,z,5*s,98,z,POST);
				p.put(5*s,86,z,GOLD);
				p.put(5*s,90,z,STUD);
				p.corbel(4*s,90,z,TRIM,s>0 ? EAST : WEST);
			}
			p.box(5*s,99,-19,5*s,100,2,FRAME);
		}
		for (int z:new int[]{-18,-13,-3,1}) p.box(-9,91,z,9,91,z,FRAME);
		for (int z:new int[]{-16,-9,-2}) {
			p.box(-9,97,z,9,97,z,FRAME);
			for (int s:SIDES) {
				p.box(4*s,98,z,4*s,103,z,POST);
				p.corbel(8*s,96,z,TRIM,s>0 ? EAST : WEST);
			}
		}
		for (int z:new int[]{-19,2}) {
			var face=p.at(0,z,z==2 ? 0 : 2);
			face.box(-10,85,0,10,97,0,OAK);
			face.box(-10,91,0,10,92,0,FRAME);
			for (int x:new int[]{-10,-3,3,10}) {
				face.box(x,85,0,x,97,0,POST);
				face.box(x,85,1,x,87,1,STONE);
				face.box(x,88,1,x,96,1,POST);
				face.put(x,92,1,STUD);
			}
			for (int s:SIDES) {
				window(face.at(s*6,0,0),86,2);
				window(face.at(s*6,0,0),94,1);
			}
			gable(face,97,RIDGE);
		}
		roof(p,-21,4,RIDGE);
		porch(p);
	}

	private static void roof(KingdomLot p,int from,int to,int[] height) {
		for (int x=1-height.length;x<height.length;x++) {
			int a=Math.abs(x),y=height[a];
			if (!p.near(x,from,x,to)) continue;
			for (int z=from;z<=to;z++) {
				boolean end=z==from || z==to;
				if (x==0) {
					p.box(0,y-1,z,0,y,z,end ? POST : FRAME);
					p.put(0,y+1,z,end ? STUD : LIP);
				} else {
					int top=Math.max(y,height[a-1]-1);
					p.box(x,y-1,z,x,top-1,z,end ? FRAME : RED);
					boolean hem=a==height.length-1 || end;
					Block tile=hem ? TRIM : a<=2 || a==height.length-3
							? Blocks.RED_NETHER_BRICK_STAIRS : Blocks.MANGROVE_STAIRS;
					p.stair(x,top,z,tile,x<0 ? EAST : WEST);
				}
			}
		}
	}

	private static void gable(KingdomLot p,int y,int[] h) {
		for (int x=2-h.length;x<h.length-1;x++) {
			int a=Math.abs(x),top=h[a]-1;
			if (top<y) continue;
			p.box(x,y,0,x,top,0,a==0 || a==3 ? POST : LIME);
			p.put(x,top,1,GOLD);
			if (a>0 && y+a<top) p.put(x,y+a,1,FRAME);
		}
		p.box(2-h.length,y,0,h.length-2,y,1,FRAME);
		for (int s:SIDES) {
			p.box(s,y+2,0,s,y+4,0,GLASS);
			p.put(2*s,y+3,0,GLASS);
			p.put(3*s,y,1,STUD);
		}
		p.put(0,y+3,1,STUD);
		p.put(0,y+5,0,GLASS);
	}

	private static void window(KingdomLot p,int y,int w) {
		for (int x=-w;x<=w;x++) for (int j=y;j<=y+2;j++) p.across(x,j,0,Blocks.STAINED_GLASS_PANE.red());
		if (w==2) p.box(0,y,0,0,y+2,0,FRAME);
		p.box(-w,y-1,1,w,y-1,1,GOLD);
		p.box(-w,y+3,1,w,y+3,1,LIP);
		for (int s:SIDES) {
			for (int i=0;i<3;i++) p.shutter(s*(w+1),y+i,1,Blocks.SPRUCE_TRAPDOOR);
			p.put(s*w,y,1,s>0 ? Blocks.POTTED_POPPY : Blocks.POTTED_RED_TULIP);
		}
	}

	private static void porch(KingdomLot p) {
		p.box(-4,83,3,4,84,6,STONE);
		p.box(-3,84,3,3,84,6,DECK);
		for (int x=-2;x<=2;x++) p.stair(x,84,7,Blocks.STONE_BRICK_STAIRS,NORTH);
		for (int s:SIDES) {
			p.box(s*4,85,5,s*4,90,5,POST);
			p.put(s*4,85,5,TOE);
			p.put(s*4,89,5,STUD);
			p.corbel(s*3,90,5,TRIM,s>0 ? EAST : WEST);
			p.box(s*4,91,2,s*4,91,6,FRAME);
			p.hanging(s*4,90,6);
			p.box(s*3,85,6,s*3,86,6,TOE);
			p.put(s*3,87,6,Blocks.LANTERN);
			p.workstation(s*2,88,3,Blocks.WALL_BANNER.red());
			p.workstation(s*3,95,4,Blocks.WALL_BANNER.red());
		}
		p.box(-4,91,5,4,91,5,FRAME);
		p.box(-4,92,3,4,92,6,DECK);
		p.box(-4,92,6,4,92,6,FRAME);
		for (int x=-3;x<=3;x++) p.across(x,93,6,Blocks.DARK_OAK_FENCE);
		for (int s:SIDES) {
			p.put(4*s,93,6,POST);
			p.put(4*s,94,6,Blocks.LANTERN);
			for (int z=3;z<=5;z++) p.at(4*s,z,1).across(0,93,0,Blocks.DARK_OAK_FENCE);
			p.put(2*s,93,4,Blocks.SPRUCE_SLAB);
		}
		p.box(-1,93,2,1,95,2,Blocks.AIR);
		p.box(-1,96,3,1,96,3,FRAME);
		p.box(-1,88,3,1,88,3,FRAME);
		p.box(0,87,2,1,87,2,GLASS);
		door(p,0,85,2,SOUTH,DoorHingeSide.RIGHT);
		door(p,1,85,2,SOUTH,DoorHingeSide.LEFT);
	}

	private static void door(KingdomLot p,int x,int y,int z,Direction direction,DoorHingeSide hinge) {
		var leaf=Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,direction)
				.setValue(DoorBlock.HINGE,hinge);
		p.state(x,y,z,leaf);
		p.state(x,y+1,z,leaf.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	private static void garden(KingdomLot p) {
		for (int z=8;z<=18;z++) for (int x=-2;x<=2;x++) {
			int n=RealmLandscape.hash(x,z);
			p.put(x,83,z,n%5==0?Blocks.COBBLESTONE:n%3==0?Blocks.GRAVEL:Blocks.PACKED_MUD);
		}
		for (int s:SIDES) {
			p.box(s*4,84,10,s*4,84,17,LEAF);
			for (int z:new int[]{10,11,14,16}) rose(p,s*3,z);
			for (int z:new int[]{9,17}) {
				p.put(s*4,84,z,TOE);
				p.box(s*4,85,z,s*4,86,z,Blocks.OAK_FENCE);
				p.put(s*4,87,z,Blocks.OCHRE_FROGLIGHT);
				p.put(s*4,88,z,LIP);
				for (int i=0;i<4;i++) p.at(s*4,z,i).shutter(0,87,1,Blocks.OAK_TRAPDOOR);
			}
			for (int x:new int[]{5,6,8,9}) rose(p,s*x,4);
			for (int x=2;x<=9;x++) {
				p.put(s*x,84,-22,LEAF);
				if (x%3==0) p.put(s*x,85,-22,BLOOM);
				else rose(p,s*x,-21);
			}
		}
		for (int x=-25;x<=-8;x++) p.put(x,84,15,x%4==0?BLOOM:LEAF);
		for (int z=2;z<=13;z++) {
			p.put(-25,84,z,LEAF);
			if (z%3==0) rose(p,-24,z);
		}
		for (int x=-20;x<=-14;x++) {
			p.stair(x,84,8,STOOL,NORTH);
			if (x==-20 || x==-14) {
				p.put(x,84,8,POST);
				p.put(x,85,8,Blocks.LANTERN);
			}
		}
		for (int i=0;i<9;i++) {
			rose(p,-21+i,-17);
			rose(p,12+i,7);
			if (i%2==0) rose(p,22,-9+i);
		}
	}

	private static void rose(KingdomLot p,int x,int z) {
		var stem=Blocks.ROSE_BUSH.defaultBlockState();
		p.put(x,83,z,Blocks.GRASS_BLOCK);
		p.state(x,84,z,stem);
		p.state(x,85,z,stem.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void hearth(KingdomLot p) {
		p.box(-6,83,1,6,84,11,TOE);
		p.box(-5,84,1,5,84,10,DECK);
		for (int s:SIDES) {
			p.box(s*6,85,1,s*6,92,11,OAK);
			for (int z:new int[]{1,6,11}) p.box(s*6,85,z,s*6,92,z,POST);
			p.box(s*6,90,1,s*6,90,11,FRAME);
			window(p.at(s*6,4,s<0?1:3),86,1);
			window(p.at(s*6,8,s<0?1:3),86,1);
		}
		p.box(-6,85,11,6,92,11,GOLD);
		for (int i:new int[]{-6,-2,2,6}) p.box(i,85,11,i,92,11,FRAME);
		for (int s:SIDES) window(p.at(4*s,11,0),86,1);
		gable(p.at(0,11,0),92,WEST_CAP);
		roof(p,0,13,WEST_CAP);
		p.box(-2,85,0,2,88,0,Blocks.AIR);
		p.box(-2,89,0,2,89,0,FRAME);
		p.box(-5,91,5,5,91,5,FRAME);
		for (int s:SIDES) {
			p.box(s*3,89,5,s*3,90,5,Blocks.IRON_CHAIN);
			p.hanging(s*3,88,5);
			for (int z=3;z<=7;z++) p.stair(s*4,85,z,TRIM,s<0?WEST:EAST);
			p.put(s*4,85,8,Blocks.BARREL);
			p.put(s*4,86,8,Blocks.POTTED_POPPY);
		}
		p.box(-2,84,7,2,84,11,STONE);
		p.box(-2,85,10,2,90,11,STONE);
		for (int s:SIDES) {
			p.box(2*s,85,9,2*s,88,9,TOE);
			p.put(s,89,9,Blocks.LANTERN);
			p.put(s,85,9,Blocks.CAMPFIRE);
		}
		p.box(-1,86,10,1,87,10,Blocks.DEEPSLATE_BRICKS);
		p.put(0,85,9,Blocks.CAMPFIRE);
		p.box(-2,88,9,2,88,9,Blocks.POLISHED_TUFF);
		p.box(-1,91,10,1,103,12,STONE);
		for (int y:new int[]{94,100,103}) p.box(-1,y,10,1,y,12,TOE);
		p.put(0,103,11,Blocks.CAMPFIRE);
		p.put(0,104,11,Blocks.COPPER_GRATE.waxed().exposed());
		for (int x=-2;x<=2;x++) for (int z=3;z<=6;z++)
			p.put(x,85,z,Math.abs(x)==2 || z==3 || z==6?Blocks.CARPET.red():Blocks.CARPET.brown());
	}

	private static void kitchen(KingdomLot p) {
		p.box(-5,83,-15,5,84,0,TOE);
		p.box(-4,84,-14,4,84,-1,FLOOR);
		for (int s:SIDES) {
			p.box(5*s,85,-15,5*s,92,0,OAK);
			for (int z:new int[]{-15,-10,-5,0}) p.box(5*s,85,z,5*s,92,z,POST);
			p.box(5*s,90,-15,5*s,90,0,FRAME);
			if (s>0) for (int z:new int[]{-12,-7,-2}) window(p.at(5,z,3),86,1);
		}
		for (int z:new int[]{0,-15}) {
			var face=p.at(0,z,z==0?0:2);
			face.box(-4,85,0,4,92,0,GOLD);
			window(face,86,2);
			gable(face,92,EAST_CAP);
		}
		roof(p,-17,2,EAST_CAP);
		p.box(-5,85,-11,-5,88,-8,Blocks.AIR);
		p.box(-5,89,-11,-5,89,-8,FRAME);
		p.box(-4,91,-7,4,91,-7,FRAME);
		p.box(0,89,-7,0,90,-7,Blocks.IRON_CHAIN);
		p.hanging(0,88,-7);
		p.box(-4,85,-14,4,85,-14,DECK);
		p.box(-4,89,-14,4,89,-14,DECK);
		for (int x:new int[]{-4,-3,3,4}) {
			p.workstation(x,85,-14,Blocks.FURNACE);
			p.put(x,88,-14,Blocks.BARREL);
		}
		p.put(-1,86,-14,Blocks.POTTED_RED_TULIP);
		p.put(0,86,-14,Blocks.CAKE);
		p.put(3,85,-13,Blocks.WATER_CAULDRON);
		p.put(4,85,-13,Blocks.SMOKER);
		for (int x=-2;x<=2;x++) {
			p.put(x,85,-5,Blocks.DARK_OAK_FENCE);
			p.put(x,86,-5,Blocks.SPRUCE_SLAB);
			if (x%2==0) {
				p.stair(x,85,-3,STOOL,SOUTH);
				p.stair(x,85,-7,STOOL,NORTH);
			}
		}
	}

	private static void interior(KingdomLot p) {
		// The music corner is directly beneath the sleeper. Leave the note and chest lids clear.
		p.put(-5,85,-18,Blocks.NOTE_BLOCK);
		p.workstation(-4,85,-18,Blocks.CHEST);
		p.put(-6,85,-18,Blocks.JUKEBOX);
		p.box(-9,85,-18,-8,89,-18,Blocks.BOOKSHELF);
		p.box(-3,85,-18,3,89,-18,Blocks.BOOKSHELF);
		p.box(-3,87,-18,3,87,-18,DECK);
		p.box(-2,85,-17,2,85,-17,DECK);
		p.put(-2,86,-17,Blocks.LANTERN);
		p.put(2,86,-17,Blocks.POTTED_POPPY);
		p.workstation(0,85,-16,Blocks.LECTERN);
		for (int x=-3;x<=3;x++) for (int z=-12;z<=-4;z++) {
			int r=Math.abs(x)+Math.abs(z+8);
			p.put(x,84,z,r==3?GOLD:r==1?RED:Math.abs(x)==3 || Math.abs(z+8)==4?FRAME:DECK);
		}
		for (int s:SIDES) {
			for (int z:new int[]{-11,-8,-5}) {
				p.stair(3*s,85,z,STOOL,SOUTH);
				p.stair(2*s,85,z,STOOL,SOUTH);
			}
			p.box(8*s,85,1,9*s,87,1,Blocks.BOOKSHELF);
			p.put(7*s,85,1,DECK);
			p.put(7*s,86,1,Blocks.LANTERN);
			p.box(5*s,88,0,5*s,91,0,Blocks.IRON_CHAIN);
			p.put(5*s,92,0,FRAME);
			p.hanging(5*s,87,0);
		}
		p.box(0,93,-9,0,96,-9,Blocks.IRON_CHAIN);
		p.put(0,92,-9,STUD);
		p.hanging(0,91,-9);
		for (int i=0;i<4;i++) {
			var arm=p.at(0,-9,i);
			arm.corbel(0,92,1,TRIM,NORTH);
			arm.put(0,92,2,STUD);
			arm.hanging(0,91,2);
		}

		for (int x=-4;x<=4;x++) for (int z:new int[]{-12,-4}) p.across(x,93,z,Blocks.DARK_OAK_FENCE);
		for (int s:SIDES) {
			for (int z=-11;z<=-5;z++) p.at(s*5,z,1).across(0,93,0,Blocks.DARK_OAK_FENCE);
			for (int z:new int[]{-12,-4}) {
				p.put(5*s,93,z,POST);
				p.put(5*s,94,z,Blocks.LANTERN);
			}
		}
		for (int step=0;step<8;step++) {
			int y=85+step,z=-5-step;
			for (int x=6;x<=7;x++) {
				p.box(x,85,z,x,y,z,DECK);
				p.stair(x,y,z,STOOL,NORTH);
				p.box(x,y+1,z,x,95,z,Blocks.AIR);
			}
			p.at(8,z,1).across(0,93,0,Blocks.DARK_OAK_FENCE);
		}
		for (int x=6;x<=8;x++) p.across(x,93,-4,Blocks.DARK_OAK_FENCE);

		var bed=Blocks.BED.red().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
		p.state(-5,93,-18,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
		p.state(-5,93,-17,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		p.put(-6,93,-18,DECK);
		p.put(-6,94,-18,Blocks.POTTED_RED_TULIP);
		p.put(-4,93,-18,DECK);
		p.put(-4,94,-18,Blocks.LANTERN);
		p.box(-9,93,-18,-9,96,-15,Blocks.BOOKSHELF);
		p.box(-9,93,-10,-9,96,-6,Blocks.BOOKSHELF);
		p.box(-8,93,-9,-8,93,-7,DECK);
		p.put(-8,94,-9,Blocks.LANTERN);
		p.stair(-7,93,-8,STOOL,EAST);
		p.box(4,93,-18,8,93,-18,DECK);
		p.workstation(5,93,-18,Blocks.CARTOGRAPHY_TABLE);
		// Twin brass sound horns face the four watches from the back gable.
		for (int s:SIDES) {
			p.put(6+s*3,96,-19,STUD);
			p.box(6+s*3,96,-22,6+s*3,96,-20,Blocks.CUT_COPPER.waxed().exposed());
			p.put(6+s*3,96,-23,Blocks.COPPER_GRATE.waxed().exposed());
			p.put(6+s*3,95,-22,FRAME);
			p.box(6+s*3,95,-21,6+s*3,95,-20,FRAME);
			p.put(6+s*3,97,-22,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		}
		p.box(3,96,-18,9,96,-18,FRAME);
		for(int x:new int[]{3,6,9}) p.put(x,96,-18,STUD);
		p.put(4,94,-18,Blocks.POTTED_RED_TULIP);
		p.put(6,94,-18,Blocks.LANTERN);
		// A log of the last bearings and a pair of tuned receivers flank the chart.
		p.box(1,93,-18,2,95,-18,Blocks.BOOKSHELF);
		p.box(1,96,-18,2,96,-18,FRAME);
		p.workstation(3,93,-18,Blocks.LECTERN);
		p.stair(2,93,-16,STOOL,WEST);
		p.put(8,94,-18,Blocks.COMPARATOR);
		p.box(9,93,-18,9,94,-18,Blocks.NOTE_BLOCK);
		p.put(9,95,-18,Blocks.LIGHTNING_ROD.waxed().unaffected());
		p.box(9,93,-17,9,93,-16,DECK);
		p.put(9,94,-16,Blocks.LANTERN);
		p.put(7,93,-17,Blocks.DARK_OAK_SLAB);
		for(int x=3;x<=6;x++) for(int z=-17;z<=-15;z++)
			if(x!=5 || z!=-16) p.put(x,93,z,z==-16?Blocks.CARPET.orange():Blocks.CARPET.red());
		p.workstation(7,93,-18,Blocks.BARREL);
		for (int x=-7;x<=-3;x++) p.put(x,93,-16,Blocks.CARPET.red());
	}
}
