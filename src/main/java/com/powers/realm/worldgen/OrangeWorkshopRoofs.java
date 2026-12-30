package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.OrangeNeighbours.AMBER;
import static com.powers.realm.worldgen.OrangeNeighbours.BEAM;
import static com.powers.realm.worldgen.OrangeNeighbours.CAP;
import static com.powers.realm.worldgen.OrangeNeighbours.CLAY;
import static com.powers.realm.worldgen.OrangeNeighbours.RIB;
import static com.powers.realm.worldgen.OrangeNeighbours.SIDES;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Three trades under three roofs. All the oversails end inside the narrow house plots. */
final class OrangeWorkshopRoofs {
	private static final Block LIGHT=Blocks.SMOOTH_SANDSTONE, RIM=Blocks.SMOOTH_SANDSTONE_STAIRS;
	private static final Block SHADE=Blocks.DARK_OAK_STAIRS, TILE=Blocks.SMOOTH_RED_SANDSTONE_STAIRS;
	private static final Block RIDGE=Blocks.CUT_RED_SANDSTONE, END=Blocks.CHISELED_RED_SANDSTONE;
	private static final Block PALE=Blocks.STRIPPED_BIRCH_WOOD, BOARD=Blocks.ACACIA_PLANKS;
	private static final Block FLASH=Blocks.CUT_COPPER_SLAB.waxed().exposed();

	private OrangeWorkshopRoofs() {}

	// The loom gets a raised run of east and west lights. Keep it clear of
	// the brick range and the short transverse ridge over the cutting room.
	static void weave(KingdomLot p) {
		for (int z=-12;z<=0;z++) {
			int d=Math.abs(z+6),y=12-d;
			Direction up=z< -6?SOUTH:NORTH;
			for (int x=-10;x<=10;x++) {
				int a=Math.abs(x+6);
				boolean guild=a<=4 && z>=-6;
				int high=guild?WEAVER[a]:0;
				if (x>=-1 && x<=7 && d<=1) continue;
				if (high>y) continue;
				boolean end=Math.abs(x)==10;
				if (Math.abs(x)==9 && y>6) {
					p.box(x,6,z,x,y-1,z,d==0?BEAM:CLAY);
					if (d==2) p.put(x,6,z,PALE);
				}
				p.put(x,y-1,z,end || d==6?BEAM:Blocks.BIRCH_PLANKS);
				if (d==0) {
					p.put(x,y,z,end?END:RIDGE);
					p.put(x,y+1,z,end?FLASH:Blocks.CUT_RED_SANDSTONE_SLAB);
				} else if (high==y) p.put(x,y,z,CAP);
				else p.stair(x,y,z,end?RIM:d%3==0?TILE:Blocks.ACACIA_STAIRS,up);
			}
		}
		// The ventilated ridge has warm glazed cheeks and a clear underside.
		for (int x=-1;x<=7;x++) {
			boolean post=x==-1 || x==3 || x==7;
			for (int s:SIDES) {
				int z=-6+s;
				p.put(x,9,z,post?BEAM:Blocks.GLASS);
				p.put(x,10,z,post?BEAM:Blocks.GLASS);
				p.put(x,11,z,post?RIB:Blocks.STAINED_GLASS.yellow());
				p.stair(x,12,z,post?TILE:Blocks.ACACIA_STAIRS,s<0?SOUTH:NORTH);
			}
			p.put(x,12,-6,post?BEAM:Blocks.GLASS);
			p.put(x,13,-6,post?FLASH:Blocks.ACACIA_SLAB);
		}
		for (int x:new int[]{-1,7}) p.box(x,10,-6,x,11,-6,BEAM);
		guild(p);
	}

	private static final int[] WEAVER={14,13,11,9,7};

	private static void guild(KingdomLot p) {
		for (int x=-10;x<=-2;x++) {
			int offset=x+6,top=WEAVER[Math.abs(offset)];
			Direction up=offset<0?EAST:WEST;
			for (int z=0;z>=-6;z--) {
				int plane=6-z;
				if (top<=plane) continue;
				int seat=offset==0?top-1:Math.max(plane,WEAVER[Math.abs(offset)-1]-2);
				int bottom=Math.max(plane,top-1);
				if (z==-1) p.box(x,6,z,x,top-1,z,CLAY);
				p.box(x,bottom,z,x,seat,z,z==0?BEAM:RIB);
				if (offset==0) {
					p.put(x,top,z,z==0?END:RIDGE);
					p.put(x,top+1,z,z==0?FLASH:Blocks.CUT_RED_SANDSTONE_SLAB);
				} else p.stair(x,seat+1,z,z==0?RIM:TILE,up);
			}
		}
		p.box(-9,5,-1,-3,5,-1,BEAM);
		p.box(-9,6,0,-3,6,0,BEAM);
		for (int s:SIDES) {
			int x=-6+s;
			p.box(-6+s*2,6,-1,-6+s*2,9,-1,BEAM);
			p.corbel(-6+s*2,7,0,SHADE,s<0?WEST:EAST);
			p.put(x,7,0,Blocks.SMOOTH_SANDSTONE_SLAB);
			for (int y=8;y<=9;y++) p.across(x,y,-1,y==8?Blocks.GLASS_PANE:AMBER);
			p.shutter(-6+s*2,8,0,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(-6+s*2,9,0,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(-6,7,-1,-6,12,-1,PALE);
		p.box(-7,10,-1,-5,10,-1,RIB);
		p.put(-6,10,0,CAP);
		p.put(-6,11,0,Blocks.OAK_FENCE);
		p.put(-6,12,0,Blocks.LANTERN);
		p.box(-7,8,-10,-7,13,-10,Blocks.BRICKS);
		p.put(-7,12,-10,Blocks.CHISELED_TUFF_BRICKS);
		p.put(-7,14,-10,Blocks.BRICK_WALL);
		p.put(-7,15,-10,Blocks.BRICK_SLAB);
	}

	// The central roof rises above both gable ends. The valleys step in
	// one course at a time. There is no false ceiling over the clock chain.
	private static final int[] KEEL={23,22,20,18,16,14,12};
	static void clock(KingdomLot p) {
		for (int z=-12;z<=0;z++) for (int x=-10;x<=10;x++) {
			int a=Math.abs(x),d=Math.abs(z+6);
			boolean front=z==0 || z==-12;
			boolean end=a==10;
			int high=a<KEEL.length?KEEL[a]:0, across=18-d;
			if (a==9 && d<6) p.box(x,12,z,x,across-1,z,d==0?BEAM:CLAY);
			if ((z==-1 || z==-11) && high>12) p.box(x,12,z,x,high-1,z,CLAY);
			if (high>across) {
				int y=a==0?high:KEEL[a-1]-1;
				p.box(x,high-1,z,x,y-1,z,front?BEAM:a%2==0?RIB:BOARD);
				if (a==0) {
					p.put(x,y,z,front?END:RIDGE);
					p.put(x,y+1,z,front?FLASH:Blocks.CUT_RED_SANDSTONE_SLAB);
				} else {
					Direction up=x<0?EAST:WEST;
					p.stair(x,y,z,front?RIM:a==3?Blocks.ACACIA_STAIRS:TILE,up);
					if (front) p.put(x,high-1,z,LIGHT);
				}
			} else {
				p.put(x,across-1,z,end || d==6?BEAM:BOARD);
				if (d==0) {
					p.put(x,across,z,end?END:RIDGE);
					p.put(x,across+1,z,end?FLASH:Blocks.BRICK_SLAB);
				} else if (high==across) p.put(x,across,z,CAP);
				else p.stair(x,across,z,end?RIM:d==6?SHADE:d<=2?TILE:Blocks.BRICK_STAIRS,z< -6?SOUTH:NORTH);
			}
		}
		for (int side:SIDES) {
			int x=9*side;
			var end=p.at(x,-6,side>0?3:1);
			end.box(-2,12,0,2,12,0,BEAM);
			for (int s:SIDES) {
				end.box(s*2,13,0,s*2,14,0,RIB);
				end.across(s,13,0,AMBER);
				end.across(s,14,0,Blocks.GLASS_PANE);
			}
			end.put(0,15,1,CAP);
		}
		for (int z:new int[]{-1,-11}) {
			p.box(0,14,z,0,21,z,BEAM);
			p.box(-2,17,z,2,17,z,BEAM);
			for (int x:new int[]{-3,3}) p.box(x,12,z,x,16,z,BEAM);
			for (int s:SIDES) for (int y=15;y<=16;y++) p.across(s,y,z,y==16?AMBER:Blocks.GLASS_PANE);
		}
		// The winding bell sits in a small gable set out over the dial.
		for (int s:SIDES) {
			p.box(2*s,14,0,2*s,17,0,PALE);
			p.corbel(2*s,13,0,Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
			p.stair(2*s,18,0,SHADE,s<0?EAST:WEST);
			p.stair(s,19,0,SHADE,s<0?EAST:WEST);
			p.put(s,18,0,RIB);
		}
		p.box(-2,14,0,2,14,0,RIB);
		p.box(-1,17,0,1,17,0,BEAM);
		p.put(0,18,0,END);
		p.put(0,19,0,RIB);
		p.put(0,20,0,FLASH);
		p.workstation(0,15,0,Blocks.BELL);
	}

	// Two saw teeth. The upright northern faces admit soft light onto
	// the mixing table and the full width of the clay sunset.
	static void studio(KingdomLot p) {
		for (int x=-10;x<=4;x++) {
			boolean edge=x==-10 || x==4;
			for (int d=0;d<=12;d++) {
				int i=d<7?d:d-7;
				int y=7+i;
				if (d>=7) y++;
				if (d==6 || d==11) {
					int top=d==6?12:11;
					for (int h=7;h<=top;h++) {
						if (edge) p.put(x,h,-d,BEAM);
						else if (x%3==0) p.put(x,h,-d,RIB);
						else p.across(x,h,-d,h==top?AMBER:Blocks.GLASS_PANE);
					}
				}
				if ((x==-9 || x==3) && d!=0 && d!=12 && d!=6 && d!=11) {
					p.box(x,6,-d,x,y-1,-d,CLAY);
					p.put(x,y-1,-d,BEAM);
				}
				if (d==6 || d==12) {
					p.put(x,y,-d,edge?END:RIDGE);
					p.put(x,y+1,-d,x%3==0?FLASH:Blocks.CUT_RED_SANDSTONE_SLAB);
				} else {
					if (d!=11) p.put(x,y-1,-d,edge || x%3==0?BEAM:BOARD);
					p.stair(x,y,-d,edge?RIM:d%3==0?TILE:Blocks.ACACIA_STAIRS,NORTH);
				}
			}
		}
		for (int side:SIDES) {
			var end=p.at(side<0?-9:3,-3,side<0?1:3);
			end.put(0,6,1,END);
			end.box(0,7,0,0,8,0,RIB);
			for (int x:new int[]{-1,1}) {
				end.across(x,7,0,AMBER);
				end.put(x,6,1,Blocks.SMOOTH_SANDSTONE_SLAB);
			}
		}
		p.box(-9,6,-6,3,6,-6,BEAM);
		p.box(-9,6,-11,3,6,-11,BEAM);
		for (int x:new int[]{-6,0}) {
			p.hanging(x,5,-6);
		}
	}
}
