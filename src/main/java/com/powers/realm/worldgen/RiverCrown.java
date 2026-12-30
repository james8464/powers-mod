package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The river pilot's gallery. The outer stair comes up through the west bay.
 * The deep octagonal roof has an open lantern and a river-facing green eye. */
final class RiverCrown {
	private static final int[] SIDES={-1,1};
	private static final Block OAK=Blocks.DARK_OAK_WOOD, SAP=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block FIR=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block BLUE=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final Block LIGHT=Blocks.STAINED_GLASS.lime();
	private RiverCrown() {}

	static void paint(KingdomLot p) {
		deck(p);
		porches(p);
		cabinet(p);
		roof(p);
		eye(p);
	}

	private static void deck(KingdomLot p) {
		// The radial floor joists are visible from the ships. Each bears
		// against a lower branch, away from the stairwell on the west face.
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			for (int side:SIDES) {
				face.box(2*side,23,2,2*side,23,8,FIR);
				if (turn==1 || turn==2 && side>0) continue;
				for (int i=1;i<=7;i++) {
					int x=side*(i+1)/2;
					face.box(side*i/2,14+i,i,x,16+i,i,OAK);
					face.corbel(x,13+i,i,Blocks.DARK_OAK_STAIRS,NORTH);
				}
			}
		}
		for (int x=-9;x<=9;x++) for (int z=-9;z<=9;z++) {
			int a=Math.abs(x),b=Math.abs(z),d=Math.max(a,b);
			if (a+b>14) continue;
			boolean rim=d==9 || a+b==14;
			p.box(x,25,z,x,29,z,Blocks.AIR);
			p.put(x,24,z,rim?SAP:a==b || a==2 || b==2?FIR:Blocks.SPRUCE_PLANKS);
			if (!rim) continue;
			p.put(x,23,z,OAK);
			if (x==-9 && b<=1 || z==9 && a<=3 || x==9 && b<=2) continue;
			if (a+b>=14) {
				p.put(x,25,z,Blocks.DARK_OAK_PLANKS);
				p.put(x,26,z,Blocks.SPRUCE_SLAB);
			} else if (a==9) p.at(x,0,1).across(z,25,0,Blocks.DARK_OAK_FENCE);
			else p.across(x,25,z,Blocks.DARK_OAK_FENCE);
		}
		p.box(-5,23,-3,-4,28,3,Blocks.AIR);
		for (int z=-3;z<=3;z++) {
			for (int x:new int[]{-6,-3}) p.at(x,0,1).across(z,25,0,Blocks.SPRUCE_FENCE);
		}
		p.box(-6,25,-4,-3,25,-4,SAP);
		p.put(-3,26,-4,Blocks.LANTERN);
		for (int s:SIDES) {
			p.box(-3,25,3*s,-3,26,3*s,SAP);
			p.box(-6,25,3*s,-6,26,3*s,SAP);
		}

		// A narrow bow over the water. The broad east return is a covered
		// reading balcony, and the north edge stays on the original octagon.
		p.box(-3,24,10,3,24,11,Blocks.SPRUCE_PLANKS);
		p.box(-2,24,12,2,24,12,FIR);
		for (int s:SIDES) {
			p.box(3*s,23,9,3*s,23,11,OAK);
			p.box(3*s,25,10,3*s,25,11,Blocks.DARK_OAK_PLANKS);
			p.box(2*s,23,12,2*s,26,12,FIR);
			p.put(2*s,26,12,BRONZE);
			p.put(2*s,27,12,Blocks.LANTERN);
			p.corbel(2*s,22,12,Blocks.DARK_OAK_STAIRS,NORTH);
			p.box(2*s,23,8,2*s,23,11,FIR);
			p.corbel(2*s,22,10,Blocks.DARK_OAK_STAIRS,NORTH);
		}
		for (int i=-1;i<=1;i++) p.across(i,25,12,Blocks.DARK_OAK_FENCE);
		p.box(10,24,-3,12,24,3,Blocks.SPRUCE_PLANKS);
		for (int z=-3;z<=3;z++) p.at(12,0,1).across(z,25,0,Blocks.DARK_OAK_FENCE);
		for (int s:SIDES) {
			p.box(8,23,3*s,12,23,3*s,OAK);
			p.box(11,24,3*s,11,29,3*s,SAP);
			p.put(11,26,3*s,BRONZE);
			p.box(10,25,3*s,12,25,3*s,FIR);
			p.box(8,30,3*s,11,30,3*s,FIR);
		}
		for (int z=-3;z<=3;z++) {
			p.stair(12,30,z,Blocks.DARK_OAK_STAIRS,WEST);
			p.box(8,31,z,11,31,z,Blocks.DARK_PRISMARINE);
		}
		p.box(10,25,-2,11,25,-2,Blocks.DARK_OAK_SLAB);
		p.put(11,25,2,Blocks.CHISELED_STONE_BRICKS);
		p.put(11,26,2,Blocks.POTTED_FERN);
	}

	private static void porches(KingdomLot p) {
		for (int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.box(-5,31,7,5,31,7,SAP);
			face.box(-5,32,7,5,32,7,OAK);
			for (int s:SIDES) {
				int x=5*s;
				face.box(x,21,7,x,31,7,OAK);
				face.put(x,24,7,FIR);
				face.put(x,25,7,Blocks.POLISHED_TUFF);
				face.put(x,26,7,BRONZE);
				face.put(x,30,7,JADE);
				face.box(x,31,8,x,31,10,OAK);
				face.corbel(x,30,8,Blocks.DARK_OAK_STAIRS,NORTH);
				face.corbel(x,30,9,Blocks.SPRUCE_STAIRS,NORTH);
				face.box(x,28,10,x,30,10,Blocks.IRON_CHAIN);
				face.hanging(x,27,10);
				face.box(4*s,29,7,4*s,30,7,FIR);
				face.corbel(3*s,30,7,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
				face.box(6*s,30,6,6*s,32,6,FIR);
				face.put(6*s,31,7,JADE);
				face.put(6*s,30,7,Blocks.DARK_OAK_SLAB);
				face.put(x,29,8,Blocks.DARK_OAK_SLAB);
			}
			for (int x=-2;x<=2;x++) face.across(x,30,7,Blocks.STAINED_GLASS_PANE.lime());
			face.put(0,29,7,Blocks.EMERALD_BLOCK);
			face.corbel(-1,29,7,Blocks.DARK_OAK_STAIRS,EAST);
			face.corbel(1,29,7,Blocks.DARK_OAK_STAIRS,WEST);
		}
	}

	private static void cabinet(KingdomLot p) {
		// The bole continues through a four-sided chart cabinet. The river
		// and bridge sightlines are deliberately clear at standing height.
		p.box(-1,23,-1,1,31,1,OAK);
		for (int i=0;i<4;i++) {
			var wall=p.at(0,0,i);
			wall.put(0,26,1,LAMP);
			wall.put(0,27,1,LIGHT);
			wall.box(-1,28,1,1,28,1,JADE);
			wall.box(0,29,2,0,30,2,SAP);
			wall.box(0,31,1,0,31,6,OAK);
			wall.corbel(0,30,3,Blocks.DARK_OAK_STAIRS,NORTH);
			wall.corbel(0,29,3,Blocks.SPRUCE_STAIRS,NORTH);
			wall.put(0,30,5,Blocks.IRON_CHAIN);
			wall.hanging(0,29,5);
		}
		p.put(0,25,2,Blocks.CARTOGRAPHY_TABLE);
		p.put(2,25,0,Blocks.CRAFTING_TABLE);
		p.put(0,25,-2,Blocks.BARREL);
		p.box(2,25,-6,4,27,-6,Blocks.BOOKSHELF);
		p.box(4,25,-5,4,25,-3,FIR);
		p.workstation(3,25,-5,Blocks.LECTERN);
		p.put(4,26,-5,Blocks.LANTERN);
		p.put(4,26,-3,Blocks.POTTED_OAK_SAPLING);
		p.stair(3,25,-3,Blocks.DARK_OAK_STAIRS,WEST);
		p.box(4,25,4,5,25,5,Blocks.SPRUCE_SLAB);
		p.workstation(4,25,6,Blocks.BARREL);
		p.put(4,26,6,Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.box(-1,24,4,1,24,8,Blocks.WOOL.green());
		p.put(0,24,6,Blocks.WOOL.lime());
		p.put(-1,24,6,Blocks.WOOL.white());
		p.put(1,24,6,Blocks.WOOL.white());
		for (int turn=0;turn<4;turn++) {
			var rafter=p.at(0,0,turn);
			for (int v=1;v<=7;v++) rafter.box(0,38-v,v,0,39-v,v,SAP);
			rafter.put(0,35,1,LIGHT);
			rafter.put(0,34,1,BRONZE);
		}
		p.box(0,32,0,0,39,0,OAK);
		p.put(0,35,0,LAMP);
	}

	// Horizontal reach and the flat half-facet of each row. The long tail
	// of the spire rises more sharply than the broad skirt over the balconies.
	private static final int[][] COURSES={
			{10,5},{9,5},{8,5},{8,4},{7,4},{7,3},{6,4},{6,3},{6,3},
			{5,3},{5,3},{5,2},{5,2},{4,2},{4,2},{4,2},{3,2},{3,2},
			{3,2},{3,1},{2,1},{2,1},{2,1},{2,1},{1,1},{1,0},{1,0}
	};

	private static void roof(KingdomLot p) {
		for (int i=0;i<COURSES.length;i++) {
			int y=32+i,r=COURSES[i][0],l=COURSES[i][1];
			int n=i+1==COURSES.length?0:COURSES[i+1][0];
			int edge=i+1==COURSES.length?0:n+COURSES[i+1][1];
			for (int x=Math.max(-r,p.c.minX);x<=Math.min(r,p.c.minX+15);x++)
				for (int z=Math.max(-r,p.c.minZ);z<=Math.min(r,p.c.minZ+15);z++) {
					int a=Math.abs(x),b=Math.abs(z),d=Math.max(a,b),sum=a+b;
					// Back the corners and lap each course over the one below.
					if (sum>r+l || d<r-1 && sum<r+l-1 && d<n && sum<edge) continue;
					boolean rib=d==r && sum==r+l;
					Block tile=rib?i<9?JADE:BLUE:d<r?Blocks.DARK_OAK_PLANKS:Blocks.SPRUCE_PLANKS;
					if (i==5 || i==15 || i==23) tile=Blocks.DARK_PRISMARINE;
					if (i==24) tile=BRONZE;
					p.put(x,y,z,tile);
				}
			for (int turn=0;turn<4;turn++) {
				var side=p.at(0,0,turn);
				if (n<r && i<9) for (int x=1-l;x<l;x++)
					side.stair(x,y,r,i==0?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,NORTH);
				if (i<6 || i>22) continue;
				int key=Math.min(Math.abs(i-9),Math.min(Math.abs(i-14),Math.abs(i-20)));
				if (key==0) {
					side.put(0,y,r,Blocks.EMERALD_BLOCK);
					side.put(-1,y,r,JADE);
					side.put(1,y,r,JADE);
				} else if (key==1) side.put(0,y,r,JADE);
				else if (i==17) {
					side.put(0,y,r,LIGHT);
					side.put(0,y,r-1,LAMP);
				} else side.put(0,y,r,Blocks.DARK_PRISMARINE);
			}
		}
		p.box(0,56,0,0,60,0,BLUE);
		p.put(0,59,0,Blocks.EMERALD_BLOCK);
		p.box(0,61,0,0,65,0,Blocks.DARK_OAK_FENCE);
		p.put(0,66,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
		p.box(1,63,0,3,64,0,Blocks.WOOL.green());
		p.put(1,64,0,Blocks.WOOL.lime());
		p.put(2,63,0,Blocks.WOOL.lime());
		p.put(4,63,0,Blocks.WOOL.green());
		p.put(4,62,0,Blocks.WOOL.green());
		p.put(5,62,0,Blocks.WOOL.lime());
	}

	// A hooded green light above the river. Its gable breaks the lower cone.
	private static void eye(KingdomLot p) {
		for (int i=-3;i<=3;i++) {
			int h=36-Math.abs(i);
			p.box(i,32,9,i,h,10,SAP);
			p.stair(i,h+1,10,Blocks.DARK_PRISMARINE_STAIRS,i<0?EAST:WEST);
			p.stair(i,h+1,11,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),i<0?EAST:WEST);
			p.corbel(i,31,10,Blocks.SPRUCE_STAIRS,NORTH);
		}
		p.box(-2,33,9,2,33,9,LAMP);
		p.box(-1,34,9,1,34,9,LAMP);
		p.box(-2,33,10,2,33,10,LIGHT);
		p.box(-1,34,10,1,34,10,LIGHT);
		p.put(0,33,10,Blocks.EMERALD_BLOCK);
		p.put(0,35,10,JADE);
		p.put(0,37,11,Blocks.DARK_PRISMARINE_SLAB);
		p.put(0,37,10,BLUE);
		p.put(0,38,10,Blocks.COPPER_LANTERN.waxed().weathered());
	}
}
