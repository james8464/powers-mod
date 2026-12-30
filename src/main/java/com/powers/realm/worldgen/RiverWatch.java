package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The Green watch. The outer stair turns from the ferry to the guardroom
 * and then to the high road. The tree and both roads belong to the same tile. */
final class RiverWatch {
	private static final int X=336,Z=273,Y=20;
	private static final int[] SIDES={-1,1};
	private static final Block OAK=Blocks.DARK_OAK_WOOD, GRAIN=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block FIR=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().weathered();
	private RiverWatch() {}

	static void paint(KingdomCanvas land) {
		if (!land.near(317,256,355,287)) return;
		var c=new KingdomCanvas(land.index, land.minX-X, land.minZ-Z,
				(x,y,z,state)->land.state(x+X,y+Y,z+Z,state));
		var p=new KingdomLot(c,0,0,0);
		tree(p);
		foot(p);
		if (c.near(6,-12,19,7)) RiverGuard.paint(p);
		if (c.near(-11,-11,12,13)) RiverCrown.paint(p);
		if (c.near(-19,-3,-8,3)) crossing(p);
		if (c.near(-6,-6,6,6)) stair(p);
	}

	// Each step is two full stair blocks. A third course carries the outside
	// rail, leaving the inside of the bend free of fences and projecting caps.
	private static void stair(KingdomLot p) {
		int y=0;
		for (int turn=0;turn<4;turn++) {
			var side=p.at(0,0,-turn);
			for (int i=turn==0?1:-3;i<=3;i++) {
				y++;
				side.box(i,y-2,3,i,y-1,5,i==0?FIR:Blocks.COBBLESTONE);
				side.put(i,y,3,i%2==0?OAK:GRAIN);
				side.box(i,y+1,4,i,y+3,5,Blocks.AIR);
				for (int v=4;v<=5;v++) side.stair(i,y,v,
						v==5 && (i==1 || i==-3)?Blocks.MOSSY_COBBLESTONE_STAIRS:Blocks.COBBLESTONE_STAIRS,EAST);
				side.corbel(i,y-1,6,Blocks.DARK_OAK_STAIRS,NORTH);
				side.put(i,y,6,i==0?STUD:FIR);
				if (turn!=3 || y<23)
					side.put(i,y+1,6,i%2==0?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE);
			}
			side.box(4,y-1,4,5,y,5,FIR);
			side.box(4,y,4,5,y,5,Blocks.ANDESITE);
			side.box(4,y+1,4,5,y+3,5,Blocks.AIR);
			if (turn==3) break;
			side.box(6,y,4,6,y+1,6,Blocks.COBBLESTONE);
			if (turn!=1) side.box(4,y,6,5,y+1,6,Blocks.COBBLESTONE);
			side.box(6,y-2,6,6,y+2,6,OAK);
			side.put(6,y+2,6,STUD);
			side.put(6,y+3,6,Blocks.LANTERN);
			side.corbel(5,y-2,5,Blocks.DARK_OAK_STAIRS,WEST);
		}
	}

	private static void foot(KingdomLot p) {
		// A low west road bends behind the exposed root and joins the quay.
		for (int x=-19;x<=1;x++) for (int z=-1;z<=14;z++) {
			boolean low=x<=-7 && Math.abs(z)<=1 || x>=-8 && x<=-6 && z>=0 && z<=8;
			boolean bank=x>=-8 && z>=7 && z<=9 || x>=-1 && z>=4;
			if (!low && !bank) continue;
			p.box(x,-4,z,x,-2,z,Blocks.MOSSY_COBBLESTONE);
			p.put(x,-1,z,OAK);
			boolean edge=low && (x< -8?z!=0:x!=-7) || bank && (x< -1?z!=8:x!=0);
			p.put(x,0,z,edge?FIR:(x+z)%5==0?Blocks.ANDESITE:Blocks.COBBLESTONE);
			p.box(x,1,z,x,4,z,Blocks.AIR);
		}
		for (int x:new int[]{-18,-12}) for (int s:SIDES) {
			p.box(x,-4,s*2,x,1,s*2,OAK);
			p.put(x,2,s*2,Blocks.OAK_SLAB);
		}
		for (int s:SIDES) {
			p.box(s*2,-4,13,s*2,1,13,Blocks.MOSSY_COBBLESTONE);
			p.box(s*2,2,13,s*2,3,13,OAK);
			p.put(s*2,4,13,STUD);
			p.put(s*2,5,13,Blocks.LANTERN);
			p.workstation(s*2,3,14,Blocks.WALL_BANNER.green());
		}
		p.box(-5,-2,5,-4,1,6,OAK);
		p.put(-4,2,6,Blocks.LANTERN);
		p.put(-5,2,5,Blocks.AZALEA_LEAVES);
		p.put(-4,2,5,Blocks.MOSS_CARPET);
		p.box(2,-2,8,3,0,9,Blocks.MOSS_BLOCK);
		p.put(2,1,8,Blocks.FERN);
		p.put(3,1,9,Blocks.OXEYE_DAISY);
	}

	private static void crossing(KingdomLot p) {
		p.box(-19,24,-1,-8,24,1,Blocks.SPRUCE_PLANKS);
		p.box(-19,25,-1,-8,28,1,Blocks.AIR);
		for (int s:SIDES) {
			p.box(-19,23,s,-8,23,s,OAK);
			p.box(-19,24,2*s,-9,24,2*s,FIR);
			for (int x=-19;x<=-9;x++) p.across(x,25,2*s,Blocks.DARK_OAK_FENCE);
			for (int x:new int[]{-18,-13,-9}) {
				p.box(x,22,2*s,x,26,2*s,OAK);
				p.put(x,26,2*s,STUD);
				p.put(x,27,2*s,x==-13?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
				p.box(x,23,-1,x,23,1,GRAIN);
			}
		}
		p.put(-13,24,0,Blocks.CHISELED_STONE_BRICKS);
	}

	private static void tree(KingdomLot p) {
		// The split and two old cut faces wind up the bole with the stair.
		p.box(-2,-4,-1,2,23,1,OAK);
		p.box(-1,-4,-2,1,23,2,OAK);
		for (int i=0;i<4;i++) {
			var t=p.at(0,0,i);
			t.box(-2,-4,2,-2,13+2*i,2,OAK);
			t.box(0,2+i,2,0,9+i,2,GRAIN);
			t.box(-1,7+i,3,-1,13+i,3,OAK);
			t.box(-2,12+i,2,-2,17+i,2,GRAIN);
			t.box(1,-4,3,1,4+i,3,OAK);
			t.box(2,-4,2,3,2+i,3,OAK);
			t.box(0,18,2,0,23,2,Blocks.SPRUCE_WOOD);
			t.box(0,14+i,3,1,14+i,3,Blocks.DARK_OAK_SLAB);
		}
		// Four root flares, forked low enough to clear the lowest turn.
		limb(p,-2,4,1,-6,1,4,1);
		limb(p,-6,1,4,-10,-1,5,0);
		limb(p,-1,5,-2,-5,1,-7,1);
		limb(p,-5,1,-7,-11,-1,-10,1);
		limb(p,1,5,-2,6,1,-8,1);
		limb(p,6,1,-8,7,0,-13,0);
		limb(p,2,2,0,8,0,5,1);
		limb(p,8,0,5,13,-1,6,0);

		// The guardroom sits on a low eastern fork. Two roots run back
		// under its balcony, with the old bark still visible between braces.
		limb(p,2,1,0,8,5,-3,1);
		limb(p,7,5,-3,15,8,-8,1);
		limb(p,7,4,-3,11,8,2,1);
		limb(p,10,7,1,16,9,4,1);
		limb(p,6,4,-3,9,9,-4,0);
		limb(p,2,11,1,5,15,6,1);
		limb(p,5,15,6,10,20,8,1);
		limb(p,10,20,8,14,22,5,0);
		limb(p,10,20,8,9,21,12,0);
		limb(p,1,18,-1,7,21,-6,1);
		limb(p,7,21,-6,14,23,-8,1);
		limb(p,14,23,-8,16,28,-9,0);
		limb(p,14,23,-8,15,24,-13,0);

		// This old limb bends out over the river to the left of the
		// stair. A lower branch supports the west crossing from below.
		limb(p,-1,9,1,-7,14,4,1);
		limb(p,-7,14,4,-11,17,7,1);
		limb(p,-11,17,7,-16,20,7,0);
		limb(p,-11,17,7,-12,23,10,1);
		limb(p,-12,23,10,-15,28,9,0);
		limb(p,-12,23,10,-9,24,12,0);
		limb(p,-8,15,4,-12,19,1,1);
		limb(p,-12,19,1,-18,22,0,1);
		limb(p,-1,7,-2,-6,10,-9,1);
		limb(p,-6,10,-9,-9,16,-12,1);
		limb(p,-9,16,-12,-12,20,-11,1);
		limb(p,-12,20,-11,-14,24,-9,0);
		limb(p,-12,20,-11,-7,22,-14,0);

		// Broad shelves overlap at the forks. The gap over the south
		// stair and the sightline from the speaking window stay open.
		bough(p,-15,20,7,1,SPRAY);
		bough(p,-12,23,10,0,FAN);
		bough(p,-15,27,9,2,SPRAY);
		bough(p,-9,24,11,3,SPRAY);
		bough(p,9,21,10,1,SPRAY);
		bough(p,13,22,6,0,FAN);
		bough(p,14,23,-8,2,FAN);
		bough(p,16,28,-9,1,SPRAY);
		bough(p,14,24,-13,0,SPRAY);
		bough(p,-14,24,-9,3,FAN);
		bough(p,-9,19,-12,2,FAN);
		bough(p,-7,22,-14,2,SPRAY);
		p.put(-11,16,7,Blocks.SPORE_BLOSSOM);
		p.put(10,19,8,Blocks.SPORE_BLOSSOM);
	}

	private static void limb(KingdomLot p,int x,int y,int z,int a,int b,int d,int r) {
		if (!p.near(Math.min(x,a)-r,Math.min(z,d)-r,Math.max(x,a)+r,Math.max(z,d)+r)) return;
		int n=Math.max(1,Math.max(Math.abs(x-a),Math.max(Math.abs(y-b),Math.abs(z-d))));
		int previous=x;
		for (int i=0;i<=n;i++) {
			double t=(double)i/n;
			int u=x+(int)Math.round((a-x)*t),h=y+(int)Math.round((b-y)*t),v=z+(int)Math.round((d-z)*t);
			p.box(u-r,h,v-r,u+r,h,v+r,OAK);
			p.box(previous,h-1,v,u,h+r,v,OAK);
			previous=u;
			if (r==1) {
				p.box(u-1,h-1,v,u+1,h-1,v,OAK);
				p.box(u,h-1,v-1,u,h-1,v+1,OAK);
			}
		}
	}

	// Staggered lobes rather than a solid crown. Lower digit tips trail
	// down beneath the green mantle. The old oak stays visible at the core.
	private static final String[] FAN={
			"   11    ", " 11221 11", "12233221 ", " 23333321", "12333321 ",
			" 12332211", "  121 1  ", "  1      "
	};
	private static final String[] SPRAY={
			"  11   ", " 12221 ", "1233321", " 23321 ", " 122 1 ", "  1    "
	};

	private static void bough(KingdomLot p,int x,int y,int z,int turn,String[] leaves) {
		var b=p.at(x,z,turn);
		if (!b.near(-4,-3,4,4)) return;
		int width=leaves[0].length()/2;
		for (int j=0;j<leaves.length;j++) for (int i=0;i<leaves[j].length();i++) {
			int h=leaves[j].charAt(i)-'0',u=i-width,v=j-3;
			if (h<1) continue;
			if (h<=2) b.put(u,y,v,Blocks.DARK_OAK_LEAVES);
			if (h==1 && (i+j)%3==0) {
				b.put(u,y-1,v,Blocks.DARK_OAK_LEAVES);
				b.put(u,y-2,v,Blocks.OAK_LEAVES);
			}
			if (h>=2) b.put(u,y+1,v,Blocks.OAK_LEAVES);
			if (h==3) b.put(u,y+2,v,Blocks.AZALEA_LEAVES);
		}
	}
}
