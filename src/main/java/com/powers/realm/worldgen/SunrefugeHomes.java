package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The covered grain exchange and the timber bents shared by its neighbours. */
final class SunrefugeHomes {
	private SunrefugeHomes() {}

	static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	static final Block OAK=Blocks.OAK_LOG, INK=Blocks.DARK_OAK_WOOD, HONEY=Blocks.DYED_TERRACOTTA.yellow();
	static final Block AMBER=Blocks.STAINED_GLASS_PANE.yellow();
	static final int[] BOTH={-1,1};

	// Profile from the drip edge to the king post, including the flared foot.
	private record Roof(int rise,int depth,int loft,boolean brick,int[] courses) {
		int width() {return courses.length-3;}
		int top(int x) {return rise+courses[width()+2-Math.abs(x)];}
	}
	private static final Roof GRAIN=new Roof(11,7,6,false,new int[]{0,0,1,2,3,5,7,9,10,11});
	private static final Roof DYER=new Roof(10,5,5,false,new int[]{0,0,1,2,4,6,7,8});
	private static final Roof HIVE=new Roof(5,4,0,false,new int[]{0,0,1,2,3,4,4});
	private static final Roof OVEN=new Roof(5,4,0,true,new int[]{0,0,1,2,3,4,5,6});
	private static final Roof CART=new Roof(5,4,0,false,new int[]{0,1,2,4,6,7,8});

	static void paint(KingdomCanvas c) {
		if (c.near(6,-11,30,7)) {
			var p=new KingdomLot(c,21,-2,1);
			bents(p,GRAIN);
			exchange(p);
			SunrefugeTrades.dormer(p.at(6,2,3),13);
		}
		if (c.near(-24,-26,-5,-11)) {
			var p=new KingdomLot(c,-17,-19,0);
			bents(p,DYER);
			SunrefugeTrades.dyer(p);
		}
		if (c.near(-20,13,-8,25)) {
			var p=new KingdomLot(c,-14,19,2);
			bents(p,HIVE);
			SunrefugeTrades.apiary(p);
		}
		if (c.near(-1,9,15,25)) {
			var p=new KingdomLot(c,8,19,2);
			bents(p,OVEN);
			SunrefugeTrades.baker(p);
		}
		if (c.near(-1,-25,14,-12)) {
			var p=new KingdomLot(c,5,-19,0);
			bents(p,CART);
			SunrefugeTrades.wright(p);
		}
	}

	private static void bents(KingdomLot p,Roof r) {
		int w=r.width(),d=r.depth;
		p.box(-w,0,-d,w,0,d,Blocks.COBBLESTONE);
		p.box(1-w,0,1-d,w-1,0,d-1,Blocks.OAK_PLANKS);
		p.box(-1,0,-d,1,0,d,Blocks.STRIPPED_OAK_WOOD);
		if (r.loft>0) {
			p.box(1-w,r.loft,1-d,w-1,r.loft,d-1,Blocks.SPRUCE_PLANKS);
			for (int v=-d+2;v<d;v+=3) p.box(1-w,r.loft,v,w-1,r.loft,v,Blocks.STRIPPED_OAK_WOOD);
		}
		for (int turn=0;turn<4;turn++) {
			int span=(turn&1)==0?w:d;
			var face=p.at(0,0,turn).at(0,(turn&1)==0?d:w,0);
			wall(face,r,span,turn);
			if ((turn&1)==0) gable(face,r);
		}
		tiles(p,r);
		p.put(0,0,d+1,Blocks.POLISHED_ANDESITE);
		p.put(0,0,d+2,Blocks.COBBLESTONE);
		p.put(0,3,d,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void wall(KingdomLot p,Roof r,int span,int turn) {
		int tie=r.loft==0?r.rise:r.loft;
		Block infill=r.brick?Blocks.BRICKS:Blocks.STONE_BRICKS;
		p.box(-span,1,0,span,tie-1,0,infill);
		p.box(-span,1,0,span,1,0,Blocks.COBBLESTONE);
		p.box(-span,tie,0,span,tie,0,BEAM);
		if (r.loft>0) {
			p.box(-span,tie+1,0,span,r.rise-1,0,Blocks.OAK_PLANKS);
			p.box(-span,r.rise,0,span,r.rise,0,BEAM);
		}
		if (turn!=0) p.box(0,1,0,0,r.rise,0,OAK);
		for (int s:BOTH) {
			int post=span*s,u=s*(span-2);
			p.box(post,1,0,post,r.rise,0,OAK);
			p.put(post,1,1,Blocks.COBBLESTONE);
			p.put(post,2,1,Blocks.STONE_BRICK_WALL);
			p.corbel(post,tie-1,1,Blocks.SPRUCE_STAIRS,NORTH);
			p.put(post,tie,1,BEAM);
			if (span>=5) {
				p.box(u-s,1,0,u-s,r.rise,0,OAK);
				p.put(u-s,tie,1,BEAM);
				p.corbel(u-s,tie-1,1,Blocks.SPRUCE_STAIRS,NORTH);
			}
			p.put(u,1,1,Blocks.STONE_BRICK_SLAB);
			p.across(u,2,0,Blocks.GLASS_PANE);
			p.across(u,3,0,AMBER);
			p.corbel(u,4,1,Blocks.STONE_BRICK_STAIRS,NORTH);
			if (r.loft==0) continue;
			p.box(u-1,tie,1,u+1,tie,1,BEAM);
			p.box(u,tie+1,0,u,tie+1,1,Blocks.STRIPPED_OAK_WOOD);
			p.across(u,tie+2,0,Blocks.GLASS_PANE);
			p.across(u,tie+3,0,AMBER);
			p.shutter(u+s,tie+2,1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(u+s,tie+3,1,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(u,r.rise-1,1,Blocks.SPRUCE_STAIRS,NORTH);
			p.put(u,tie+2,1,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_FERN);
			p.put(post,r.rise,1,STUD);
		}
	}

	private static void gable(KingdomLot p,Roof r) {
		int w=r.width(),h=r.rise;
		for (int u=-w;u<=w;u++) {
			int top=r.top(u);
			if (top<=h+1) continue;
			Block board=r.brick?Blocks.SMOOTH_SANDSTONE:Blocks.STRIPPED_OAK_WOOD;
			p.box(u,h+1,0,u,top-1,0,u%3==0?BEAM:board);
			if (Math.abs(u)>1 && top>h+2) {
				p.put(u,h,1,BEAM);
				p.corbel(u,h-1,1,Blocks.SPRUCE_STAIRS,NORTH);
				p.put(u,top-2,1,u<0?Blocks.OAK_PLANKS:BEAM);
			}
		}
		if (r.loft==0) {
			p.across(0,h+1,0,Blocks.GLASS_PANE);
			p.across(0,h+2,0,AMBER);
			p.put(0,h,1,STUD);
			return;
		}
		for (int s:BOTH) {
			p.box(s*3,h+1,1,s*3,h+3,1,OAK);
			p.box(s*2,h+1,0,s*2,h+3,0,Blocks.STAINED_GLASS.yellow());
			p.corbel(s*3,h+4,1,Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
		}
		p.box(-3,h+4,1,3,h+4,1,BEAM);
		p.box(0,h+5,1,0,r.top(0)-2,1,INK);
		p.put(0,h+5,2,STUD);
	}

	private static void tiles(KingdomLot p,Roof r) {
		int w=r.width(),d=r.depth;
		for (int v=-d-2;v<=d+2;v++) {
			boolean trim=Math.abs(v)==d+2;
			for (int u=-w-2;u<=w+2;u++) {
				int a=Math.abs(u),h=r.top(u);
				Block mass=trim?INK:r.brick?Blocks.BRICKS:a<3?Blocks.CONCRETE.yellow():HONEY;
				if (u==0) {
					p.put(0,h-1,v,BEAM);
					p.put(0,h,v,INK);
					p.put(0,h+1,v,trim?STUD:Blocks.SPRUCE_SLAB);
					continue;
				}
				boolean steep=a<=w+1 && h>r.top(a+1)+1;
				p.put(u,h-1,v,steep?mass:trim?BEAM:Blocks.SPRUCE_PLANKS);
				Block step=trim || a==w+2?Blocks.DARK_OAK_STAIRS:r.brick?Blocks.BRICK_STAIRS:
						a<3?Blocks.BAMBOO_MOSAIC_STAIRS:Blocks.BAMBOO_STAIRS;
				if (!trim && (steep || a==w+1)) p.put(u,h,v,mass);
				else p.stair(u,h,v,step,u<0?EAST:WEST);
				if (trim && a>1 && a<=w) p.corbel(u,h-2,v,Blocks.SPRUCE_STAIRS,u<0?EAST:WEST);
			}
		}
	}

	// A central amber lozenge inset in limewash. The timber tapers into a point.
	static void shield(KingdomLot p,int y) {
		for (int u=-2;u<=2;u++) {
			int a=Math.abs(u);
			for (int j=-2+a;j<=2;j++) {
				Block b=Math.abs(j)+a<=1?Blocks.CONCRETE.yellow():Blocks.DYED_TERRACOTTA.white();
				if (j==-2+a || j==2 || a==2) b=INK;
				p.put(u,y+j,0,b);
			}
		}
		p.put(0,y+2,0,STUD);
	}

	static void bed(KingdomCanvas c,int x,int y,int z,Direction head) {
		var state=Blocks.BED.yellow().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,head);
		c.state(x,y,z,state.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		c.state(x+head.getStepX(),y,z+head.getStepZ(),state.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
	}

	static void stair(KingdomLot p,int u,int v,int width,int height) {
		for (int i=0;i<height;i++) {
			for (int j=0;j<width;j++) {
				if (i>=1) p.box(u+j,1,v-i,u+j,i,v-i,Blocks.SPRUCE_PLANKS);
				p.stair(u+j,i+1,v-i,Blocks.OAK_STAIRS,NORTH);
				if (i>=height-3 && i<height-1) p.put(u+j,height,v-i,Blocks.AIR);
			}
			if (i>=height-3) p.at(u+width,v-i,1).across(0,height+1,0,Blocks.SPRUCE_FENCE);
		}
	}

	private static void exchange(KingdomLot p) {
		WardenHouse.door(p.c,14,1,-2,Blocks.SPRUCE_DOOR,EAST,DoorHingeSide.LEFT);
		WardenHouse.door(p.c,28,1,-2,Blocks.SPRUCE_DOOR,WEST,DoorHingeSide.RIGHT);
		stair(p,-5,4,2,6);
		// Cut-stone arch under the loading gallery. The exchange bell sits on
		// the lintel, leaving the cart track free from front door to back.
		var entrance=p.at(0,8,0);
		for (int s:BOTH) {
			entrance.box(s,1,0,s,2,0,Blocks.POLISHED_ANDESITE);
			entrance.corbel(s,3,0,Blocks.DARK_OAK_STAIRS,NORTH);
			entrance.corbel(s,4,0,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
			entrance.box(2*s,4,0,2*s,4,1,BEAM);
			entrance.hanging(2*s,3,1);
			entrance.box(4*s,1,0,5*s,1,0,Blocks.HAY_BLOCK);
			entrance.workstation(4*s,2,0,Blocks.BARREL);
		}
		entrance.box(-2,5,0,2,5,0,INK);
		entrance.put(0,4,0,STUD);
		entrance.across(0,3,-1,AMBER);
		entrance.put(0,4,1,Blocks.BELL);
		entrance.box(-1,3,1,1,3,1,BEAM);
		for (int s:BOTH) {
			p.box(s*3,1,-6,s*3,5,-6,OAK);
			p.box(s*3,1,4,s*3,5,4,OAK);
			p.box(s*3,5,-6,s*3,5,5,BEAM);
			p.box(s*3,6,7,s*3,6,10,BEAM);
			p.corbel(s*3,5,8,Blocks.SPRUCE_STAIRS,NORTH);
			p.box(s*3,1,9,s*3,5,9,OAK);
			p.put(s*3,1,9,Blocks.STONE_BRICKS);
			p.put(s*3,2,9,Blocks.CHISELED_STONE_BRICKS);
			p.put(s*3,5,10,BEAM);
			p.put(s*3,5,7,STUD);
			p.hanging(s*3,4,10);
		}
		p.box(-3,6,8,3,6,10,Blocks.SPRUCE_PLANKS);
		for (int i=-3;i<=3;i++) p.across(i,7,10,Blocks.SPRUCE_FENCE);
		for (int s:BOTH) {
			p.at(s*3,8,1).across(0,7,0,Blocks.SPRUCE_FENCE);
			p.box(s*3,7,9,s*3,10,9,OAK);
			p.put(s*3,8,10,Blocks.LANTERN);
			p.box(s*3,11,7,s*3,11,9,BEAM);
		}
		WardenHouse.door(p.c,14,7,-2,Blocks.OAK_DOOR,EAST,DoorHingeSide.RIGHT);
		p.across(0,9,7,AMBER);
		p.box(-3,11,9,3,11,9,BEAM);
		shield(p.at(0,9,0),14);
		// The sack sling hangs to one side of the balcony, clear of both doors.
		p.box(4,12,6,4,12,13,INK);
		p.box(4,9,13,4,11,13,Blocks.IRON_CHAIN);
		p.put(4,8,13,Blocks.HAY_BLOCK);
		p.put(4,13,12,STUD);
		p.corbel(4,11,10,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(0,22,-4,0,25,-4,Blocks.SPRUCE_FENCE);
		p.box(0,24,-7,0,25,-5,Blocks.WOOL.yellow());
		p.put(0,25,-6,Blocks.WOOL.white());
		p.put(0,23,-7,Blocks.WOOL.yellow());

		// Counting desk, grain scales, millstones and the night watch's table.
		p.box(2,1,-3,2,1,2,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(2,2,1,Blocks.LECTERN);
		p.put(2,2,-2,Blocks.LANTERN);
		p.workstation(4,1,-3,Blocks.GRINDSTONE);
		p.workstation(5,1,-3,Blocks.BARREL);
		p.box(4,1,3,6,1,5,Blocks.HAY_BLOCK);
		p.box(5,2,4,6,2,5,Blocks.HAY_BLOCK);
		p.box(-6,1,-6,-4,2,-5,Blocks.HAY_BLOCK);
		p.workstation(-2,1,-6,Blocks.CARTOGRAPHY_TABLE);
		p.workstation(-1,1,-6,Blocks.BARREL);
		p.box(-3,5,-3,3,5,-3,BEAM);
		p.hanging(0,4,-3);
		p.hanging(3,4,0);
		p.hanging(-3,4,0);
		p.box(-1,7,-2,1,7,2,Blocks.CARPET.yellow());
		// Two sleeping bays frame a shared central table.
		for (int s:BOTH) {
			bed(p.c,26,7,-2+s*4,EAST);
			p.put(s*5,7,-6,Blocks.SPRUCE_PLANKS);
			p.put(s*5,8,-6,Blocks.LANTERN);
			p.box(s*2,7,-6,s*2,9,-5,Blocks.BOOKSHELF);
			p.box(s*2,10,-6,s*2,10,-3,BEAM);
			p.across(s*2,8,7,AMBER);
			p.across(s*2,9,7,Blocks.GLASS_PANE);
			p.box(s*2,9,2,s*2,10,2,BEAM);
		}
		p.box(-2,11,2,2,11,2,BEAM);
		p.hanging(0,10,2);
		p.box(-1,7,-4,1,7,-4,Blocks.OAK_PLANKS);
		p.put(0,8,-4,Blocks.CAKE);
		p.stair(-1,7,-3,Blocks.SPRUCE_STAIRS,SOUTH);
		p.stair(1,7,-3,Blocks.SPRUCE_STAIRS,SOUTH);
		p.workstation(5,7,4,Blocks.CRAFTING_TABLE);
		p.box(5,7,5,6,8,5,Blocks.BOOKSHELF);
	}
}
