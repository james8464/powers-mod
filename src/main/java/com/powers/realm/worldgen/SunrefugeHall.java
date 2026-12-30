package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.SunrefugeCourt.SIDES;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The two hearths share a roof. The lower lintel shelters the bakers, the cross gable lights the desks. */
final class SunrefugeHall {
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_WOOD, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BOARD=Blocks.OAK_PLANKS, OAK=Blocks.STRIPPED_OAK_WOOD;
	private static final Block SOCKLE=Blocks.CHISELED_STONE_BRICKS, BRICK=Blocks.STONE_BRICKS;
	private static final Block RIB=Blocks.POLISHED_ANDESITE, STAIR=Blocks.STONE_BRICK_STAIRS;
	private static final Block BARGE=Blocks.DARK_OAK_STAIRS, TRIM=Blocks.SPRUCE_STAIRS;
	private static final Block SLATE=Blocks.DEEPSLATE_TILE_STAIRS, PATCH=Blocks.DEEPSLATE_BRICK_STAIRS;
	private static final Block PALE=Blocks.SMOOTH_SANDSTONE, GOLD=Blocks.DYED_TERRACOTTA.yellow();
	private static final Block BOSS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block PANE=Blocks.STAINED_GLASS_PANE.yellow();
	private static final int[] ROOF={22,21,20,18,17,15,14,12,11,10,9,8};

	private SunrefugeHall() {}

	static void paint(KingdomLot p) {
		for (int s:SIDES) {
			wall(p.at(s*9,-2,s<0?1:3));
			gable(p.at(0,s<0?-11:7,s<0?2:0),s>0);
			wing(p,s);
		}
		roof(p);
		window(p);
		lantern(p);
		entry(p);
	}

	private static void wall(KingdomLot p) {
		p.box(-9,1,0,9,2,0,BRICK);
		p.box(-9,3,0,9,8,0,BOARD);
		p.box(-9,9,0,9,9,0,POST);
		for (int u:new int[]{-9,-4,4,9}) {
			p.box(u,1,0,u,8,0,BEAM);
			p.put(u,1,0,SOCKLE);
			p.put(u,2,0,RIB);
			p.put(u,8,0,BOSS);
		}
		for (int x:new int[]{-7,-6,6,7}) {
			p.put(x,3,0,OAK);
			for (int y=4;y<=7;y++) p.across(x,y,0,y==7?PANE:Blocks.GLASS_PANE);
		}
		for (int s:SIDES) {
			p.box(s*2,1,0,s*2,4,0,BRICK);
			p.put(s*2,4,0,SOCKLE);
			p.corbel(s,4,0,STAIR,s<0?WEST:EAST);
		}
		p.box(-1,1,0,1,3,0,Blocks.AIR);
		p.box(-2,5,0,2,5,0,POST);
		p.box(-1,6,0,1,6,0,Blocks.BOOKSHELF);
	}

	private static void gable(KingdomLot p,boolean front) {
		p.box(-9,1,0,9,2,0,BRICK);
		p.box(-9,3,0,9,7,0,BOARD);
		p.box(-9,8,0,9,8,0,POST);
		for (int x=-9;x<=9;x++) {
			int a=Math.abs(x);
			p.box(x,9,0,x,ROOF[a]-1,0,a%3==0?BEAM:PALE);
			if (a<=7) p.box(x,9,1,x,9,1,POST);
			if (a<=5) p.put(x,17-a,1,POST);
			if (a<=6) p.put(x,18-a,1,BEAM);
		}
		p.box(0,15,0,0,20,0,POST);
		p.put(0,19,1,BOSS);
		p.put(0,20,1,POST);
		p.box(-2,17,0,2,17,0,BEAM);
		for (int s:SIDES) {
			for (int u:new int[]{3,7,9}) {
				int x=s*u;
				p.box(x,1,0,x,8,0,POST);
				p.box(x,1,1,x,4,1,BRICK);
				p.put(x,1,1,RIB);
				p.put(x,4,1,SOCKLE);
				p.box(x,5,1,x,8,1,BEAM);
				p.corbel(x,8,2,BARGE,NORTH);
				p.put(x,9,1,BOSS);
				if (u!=9) p.workstation(x,7,2,Blocks.WALL_BANNER.yellow());
			}
			for (int x=4;x<=6;x++) {
				p.put(x*s,2,1,Blocks.POLISHED_ANDESITE_SLAB);
				for (int y=3;y<=6;y++) p.across(x*s,y,0,y==6 || x==5?PANE:Blocks.GLASS_PANE);
				p.corbel(x*s,7,1,x==5?TRIM:BARGE,NORTH);
			}
			p.box(5*s,10,1,5*s,13,1,BEAM);
			p.put(5*s,11,1,BOSS);
			p.box(8*s,2,0,8*s,6,0,Blocks.DYED_TERRACOTTA.yellow());
			p.put(8*s,7,0,OAK);
			p.stair(7*s,1,2,Blocks.MOSSY_COBBLESTONE_STAIRS,NORTH);
		}
		// The market sign appears in coloured timber under the eastern eaves.
		// The corresponding western panel is a high light over the throne.
		for (int x=-4;x<=4;x++) for (int y=9;y<=17;y++) {
			int d=Math.abs(x)+Math.abs(y-13);
			if (d>4) continue;
			if (d==4) {
				p.put(x,y,1,POST);
				p.put(x,y,0,OAK);
			} else if (front) {
				p.put(x,y,0,d==3?Blocks.CALCITE:d==2?GOLD:Blocks.WOOL.yellow());
				if (d==0) p.put(x,y,1,Blocks.OCHRE_FROGLIGHT);
			} else p.put(x,y,0,d==3?Blocks.STAINED_GLASS.white():d==0?Blocks.OCHRE_FROGLIGHT:Blocks.STAINED_GLASS.yellow());
		}
	}

	private static void door(KingdomLot p,int x,int z) {
		var leaf=Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH);
		p.c.state(x,1,z,leaf);
		p.c.state(x,2,z,leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void entry(KingdomLot p) {
		p.box(-2,0,7,2,0,10,RIB);
		p.box(-1,0,7,1,0,9,BOARD);
		door(p,0,7);
		p.put(0,3,7,Blocks.STAINED_GLASS.yellow());
		p.box(-2,4,7,2,4,7,POST);
		p.box(-2,5,7,2,5,7,BEAM);
		p.put(0,4,8,BOSS);
		p.put(0,4,6,BOSS);
		p.box(-2,5,6,2,5,6,BEAM);
		for (int s:SIDES) {
			p.box(s,1,7,s,3,7,OAK);
			p.corbel(s,4,6,TRIM,s<0?WEST:EAST);
			p.hanging(2*s,4,6);
			p.put(2*s,1,8,Blocks.STRIPPED_SPRUCE_LOG);
			p.put(2*s,2,8,s<0?Blocks.POTTED_DANDELION:Blocks.POTTED_OXEYE_DAISY);
			p.corbel(s,4,8,TRIM,s<0?WEST:EAST);
			p.box(s*2,2,7,s*2,3,7,Blocks.STAINED_GLASS.yellow());
			p.stair(3*s,1,9,STAIR,NORTH);
			p.box(3*s,1,10,3*s,4,10,BRICK);
			p.put(3*s,2,10,SOCKLE);
			p.put(3*s,4,10,BOSS);
			p.corbel(2*s,4,10,STAIR,s<0?WEST:EAST);
			p.box(3*s,5,8,3*s,5,10,BEAM);
			p.hanging(3*s,4,9);
		}
		p.box(-3,5,10,3,5,10,POST);
		for (int x=-4;x<=4;x++) {
			int high=9-Math.abs(x);
			for (int z=8;z<=11;z++) {
				p.put(x,high-1,z,z==11?BEAM:BOARD);
				if (x==0) p.put(x,high,z,z==11?BOSS:POST);
				else p.stair(x,high,z,z==11?BARGE:SLATE,x<0?EAST:WEST);
			}
			if (high>6) p.box(x,6,10,x,high-1,10,x==0?POST:GOLD);
		}
		p.put(0,6,11,Blocks.OCHRE_FROGLIGHT);
		p.put(0,7,11,BEAM);
	}

	private static void roof(KingdomLot p) {
		for (int x=-11;x<=11;x++) {
			int d=Math.abs(x),h=ROOF[d];
			for (int z=-13;z<=9;z++) {
				boolean edge=z==-13 || z==9;
				p.put(x,h-1,z,edge || d==11?POST:BEAM);
				if (d==0) {
					p.put(x,h,z,edge?BOSS:Blocks.DARK_OAK_WOOD);
					p.put(x,h+1,z,edge?Blocks.OAK_FENCE:Blocks.DARK_OAK_SLAB);
					if (edge) p.put(x,h+2,z,Blocks.LANTERN);
					continue;
				}
				int y=h;
				if (ROOF[d-1]-h==2) {
					p.put(x,h,z,edge?BEAM:Blocks.DEEPSLATE_TILES);
					y++;
				}
				boolean seam=z==-8 || z==3 || d==6;
				p.stair(x,y,z,edge || d==11?BARGE:seam?PATCH:SLATE,x<0?EAST:WEST);
				if (edge && d>=2) p.corbel(x,h-2,z,TRIM,x<0?EAST:WEST);
			}
		}
	}

	// An open-sided smoke lantern above the central truss.
	private static void lantern(KingdomLot p) {
		p.box(-2,21,-4,2,22,0,POST);
		p.box(-1,20,-3,1,22,-1,Blocks.AIR);
		p.box(-1,22,-3,1,24,-1,Blocks.STAINED_GLASS.yellow());
		p.put(0,23,-2,Blocks.OCHRE_FROGLIGHT);
		for (int x:new int[]{-2,2}) for (int z:new int[]{-4,0})
			p.box(x,22,z,x,24,z,BEAM);
		for (int x=-3;x<=3;x++) for (int z=-5;z<=1;z++) {
			int d=Math.max(Math.abs(x),Math.abs(z+2)),y=28-d;
			p.put(x,y-1,z,d==3?POST:Blocks.DEEPSLATE_TILES);
			if (d==0) p.put(x,y,z,BOSS);
			else p.stair(x,y,z,d==3?BARGE:SLATE,Math.abs(x)==d?x<0?EAST:WEST:z< -2?SOUTH:NORTH);
		}
		p.put(0,29,-2,Blocks.DARK_OAK_FENCE);
		p.put(0,30,-2,Blocks.LANTERN);
	}

	private static void wing(KingdomLot p,int s) {
		p.box(10*s,0,-8,15*s,0,3,BOARD);
		p.box(10*s,1,-8,15*s,5,-8,BEAM);
		p.box(10*s,1,3,15*s,5,3,OAK);
		p.box(15*s,1,-8,15*s,5,3,BOARD);
		var end=p.at(15*s,-2,s<0?1:3);
		for (int z:new int[]{-8,-3,3}) {
			p.box(15*s,1,z,15*s,5,z,POST);
			p.put(15*s,1,z,SOCKLE);
			p.stair(16*s,1,z,STAIR,s<0?EAST:WEST);
		}
		for (int x=-5;x<=5;x++) {
			if (x==0) continue;
			end.put(x,1,0,BRICK);
			if (Math.abs(x)==1 || Math.abs(x)==2 || Math.abs(x)==4) {
				end.across(x,2,0,Blocks.GLASS_PANE);
				end.across(x,3,0,PANE);
				end.put(x,2,1,Blocks.SPRUCE_SLAB);
			}
		}
		p.box(10*s,5,3,15*s,5,3,POST);
		p.box(11*s,1,3,13*s,4,3,BEAM);
		door(p,12*s,3);
		p.put(12*s,3,3,Blocks.STAINED_GLASS.yellow());
		p.put(14*s,1,3,SOCKLE);
		p.across(14*s,2,3,Blocks.GLASS_PANE);
		p.across(14*s,3,3,PANE);
		for (int z=-9;z<=4;z++) for (int i=11;i<=16;i++) {
			int y=8-(i-11)/2;
			p.put(i*s,y-1,z,z==-9 || z==4?POST:BEAM);
			if ((i&1)==1) p.stair(i*s,y,z,z==-9 || z==4?BARGE:SLATE,s<0?EAST:WEST);
			else p.put(i*s,y,z,z==-9 || z==4?Blocks.DARK_OAK_SLAB:Blocks.DEEPSLATE_TILE_SLAB);
			if ((z==-8 || z==3) && y>6) p.box(s*i,5,z,s*i,y-1,z,BEAM);
		}
		p.corbel(14*s,4,4,TRIM,NORTH);
		p.box(11*s,5,4,11*s,6,4,Blocks.IRON_CHAIN);
		p.hanging(11*s,4,4);
	}

	private static void window(KingdomLot p) {
		// A second ridge runs across the roof over the northern writing desks.
		for (int z=-7;z<=3;z++) {
			int d=Math.abs(z+2),hi=13-d;
			for (int x=7;x<=16;x++) {
				if (x<=11 && ROOF[x]>hi) continue;
				if (x==15) p.box(x,5,z,x,hi-1,z,d==0?POST:OAK);
				p.put(x,hi-1,z,x==16?POST:BEAM);
				if (d==0) p.put(x,hi,z,x==16?BOSS:Blocks.DARK_OAK_WOOD);
				else p.stair(x,hi,z,x==16?BARGE:SLATE,z< -2?SOUTH:NORTH);
			}
		}
		p.box(15,6,-6,15,6,2,POST);
		var wall=p.at(15,-2,3);
		for (int s:SIDES) {
			wall.box(3*s,6,0,3*s,8,0,BEAM);
			for (int i=7;i<=9;i++) wall.across(s,i,0,i==9?PANE:Blocks.GLASS_PANE);
			wall.shutter(2*s,8,1,Blocks.DARK_OAK_TRAPDOOR);
			wall.put(2*s,7,1,Blocks.SPRUCE_SLAB);
		}
		wall.put(0,8,1,BOSS);
	}
}
