package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old coppice at the bend. The oldest caps sit in the well-lit openings
 * at the waterline. Cut limbs and windfall interrupt the oak canopy. */
final class RiverWood {
	private RiverWood() {}

	private static final Block BARK=Blocks.DARK_OAK_WOOD, LEAF=Blocks.DARK_OAK_LEAVES;
	// A negative height marks a dead snag. The fourth column turns the main fork.
	private static final int[][] TREES={
			{17,142,21,2},{-4,144,18,3},{2,151,19,0},{13,156,15,1},
			{-9,134,16,0},{-13,119,19,0},{11,124,17,1},{24,130,21,3},
			{-22,109,-11,2},{-29,106,16,1},{26,114,14,2},{-32,122,23,1},
			{22,72,17,2},{13,58,19,0},{29,56,-8,1},{-34,48,20,2},
			{-31,41,16,3},{-46,49,19,0},{-56,45,12,1},{-26,55,-6,0},
			{49,44,-7,2},{66,17,14,0},{-78,-47,-12,3},{-51,-81,-8,0}
	};
	// Radius with sign. Brown caps carry the broad undulating shelves.
	private static final int[][] CAPS={
			{0,137,11,4},{17,131,14,-5},{-5,128,7,3},{-14,111,13,5},
			{-20,115,6,-3},{4,118,9,4},{19,115,7,-3},{-37,97,13,6},
			{-31,94,6,-3},{4,74,10,5},{13,67,7,-3},{-17,55,7,-4},
			{9,48,10,4},{-44,55,8,4},{-50,51,5,-3},{-66,61,12,5},
			{15,-45,12,5},{11,-47,7,-3},{35,-47,11,-6},{46,-44,7,3},
			{58,-50,14,4},{69,-24,9,-4},{93,-23,12,5},{101,-38,7,-3},
			{47,63,14,-6},{49,54,7,3},{59,66,10,4},{-85,83,16,6}
	};

	static void paint(KingdomCanvas c,int[] height) {
		for (int i=Math.floorDiv(c.minX-10,15);i*15<c.minX+25;i++) {
			for (int j=Math.floorDiv(c.minZ-10,15);j*15<c.minZ+25;j++) {
				int seed=hash(i+24,j);
				int x=i*15+3+seed%8,z=j*15+3+seed/17%8;
				if (!c.near(x-9,z-9,x+9,z+9) || !wood(x,z)) continue;
				double canopy=noise(x,z,39);
				if (canopy<-.54 || canopy<0 && seed%4==0) continue;
				int y=RiverWorks.surface(x,z);
				if (y<81 || y>130) continue;
				if (seed%11==0 || seed%17==0) cap(c,x,z,y,6+seed%8,seed%2==0?4:-5);
				else oak(c,x,z,y,11+(seed>>>4)%11,(seed>>>1)&3);
			}
		}
		for (int[] t:TREES) {
			int x=t[0],z=t[1];
			if (c.near(x-9,z-9,x+9,z+9)) oak(c,x,z,RiverWorks.surface(x,z),t[2],t[3]);
		}
		for (int[] t:CAPS) {
			int x=t[0],z=t[1];
			if (!c.near(x-6,z-6,x+6,z+6)) continue;
			int y=RiverWorks.surface(x,z);
			if (y>=RiverWorks.WATER) cap(c,x,z,y,t[2],t[3]);
		}
		if (c.near(-21,108,19,146)) curls(c);
		if (c.near(-180,41,180,132)) shore(c,height);
	}

	private static boolean wood(int x,int z) {
		if (x<=-108 && z>=-66 && z<=22) return false;
		if (x>=96 && x<185 && z>=-53 && z<31) return false;
		if (x>=54 && x<=117 && z>=-105 && z<=-15) return false;
		if (x*x+z*z>181*181 || Math.abs(x)<77 && Math.abs(z)<48 || RiverCrag.site(x,z)) return false;
		if (z<=-32 && Math.abs(x)<55 && z>=-127 || z<=-30 && z>=-120 && Math.abs(x)<85) return false;
		if (z>=34 && z<=167 && Math.abs(x)<45) return false;
		return z<35 || z>140 || Math.abs(x)>86;
	}

	private static void shore(KingdomCanvas c,int[] height) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			if (Math.abs(x+9)<7 || Math.abs(x-RiverWorks.lane(z))<6 || z<45 || z>125) continue;
			int at=19+x-c.minX+18*(z-c.minZ),y=height[at];
			if (y!=78 || Math.min(Math.min(height[at-1],height[at+1]),Math.min(height[at-18],height[at+18]))>=78) continue;
			int seed=hash(x,z);
			double shelter=noise(x+54,z,8);
			if (shelter>.26 && seed%4!=0) {
				c.put(x,y,z,Blocks.GRASS_BLOCK);
				c.box(x,79,z,x,79+seed%3,z,Blocks.SUGAR_CANE);
			} else if (shelter<-.36) {
				c.put(x,y,z,Blocks.MOSSY_COBBLESTONE);
				if (seed%3!=0) c.put(x,y+1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
			}
		}
	}

	private static void oak(KingdomCanvas c,int x,int z,int base,int height,int turn) {
		var p=new KingdomLot(c,x,z,turn);
		int y=base+Math.abs(height);
		boolean old=height>=16;
		if (height>0) {
			crown(p,0,y,0,old?5:4);
			crown(p,4,y-3,1,old?5:4);
			crown(p,-3,y-2,2,4);
			crown(p,0,y-4,-4,4);
			if (old) crown(p,-4,y-7,-1,4);
			p.box(0,y-5,0,0,y,0,BARK);
			p.box(1,y-6,0,3,y-5,0,BARK);
			p.box(3,y-5,1,4,y-4,1,BARK);
			p.box(-2,y-5,1,0,y-4,1,BARK);
			p.box(-3,y-4,1,-2,y-3,2,BARK);
			p.box(0,y-6,-3,0,y-5,-1,BARK);
			if (old) {
				p.box(-3,y-9,0,0,y-8,0,BARK);
				p.box(-4,y-8,-1,-3,y-7,0,BARK);
			}
		} else {
			p.put(0,y+1,0,Blocks.STRIPPED_DARK_OAK_WOOD);
			p.box(-2,y-3,0,-1,y-3,0,BARK);
			p.put(-2,y-2,0,Blocks.BLACKSTONE);
		}
		p.box(0,base-1,0,1,height<0?y:y-5,1,BARK);
		for (int side=0;side<4;side++) {
			var root=p.at(side==1 || side==2?1:0,side>1?1:0,side);
			root.box(0,base-2,-1,0,base+(side==0?4:2),-1,BARK);
			root.box(0,base-2,-2,0,base+1,-2,BARK);
		}
	}

	private static void crown(KingdomLot p,int u,int y,int v,int r) {
		if (!p.near(u-r,v-r,u+r,v+r)) return;
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int t=hash(i+y,j+u),d=i*i+j*j+t%5-2;
			if (d>r*r) continue;
			int h=d<7?2:d<r*r*.66?1:0;
			int fringe=d>r*r-6 && t%5==0?3:d>r*r-3?0:1;
			p.box(u+i,y-fringe,v+j,u+i,y+h,v+j,t%13==0?Blocks.OAK_LEAVES:LEAF);
		}
	}

	private static void cap(KingdomCanvas c,int x,int z,int y,int high,int size) {
		int r=Math.abs(size),top=y+high;
		boolean red=size>0;
		Block skin=red?Blocks.RED_MUSHROOM_BLOCK:Blocks.BROWN_MUSHROOM_BLOCK;
		var rim=skin.defaultBlockState().setValue(BlockStateProperties.DOWN,false);
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int d=i*i+j*j;
			if (d>r*r+1 || !c.near(x+i,z+j,x+i,z+j)) continue;
			int h=top-(red?(d>(r-1)*(r-1)?2:d>(r-2)*(r-2)?1:0):j>=r-1?1:0);
			boolean edge=d>r*r-r*2;
			c.state(x+i,h,z+j,rim);
			if (edge && red) c.box(x+i,h-2,z+j,x+i,h-1,z+j,skin);
			else if (d<r*r-r*2) {
				boolean vein=i==0 || j==0 || Math.abs(i)==Math.abs(j);
				if (vein || red) c.put(x+i,h-1,z+j,vein?Blocks.MUSHROOM_STEM:Blocks.BROWN_MUSHROOM_BLOCK);
			}
		}
		c.box(x,y,z,x,top-1,z,Blocks.MUSHROOM_STEM);
		c.put(x,y,z,Blocks.PODZOL);
		if (r>=5) c.box(x+1,y+1,z,x+1,top-1,z,Blocks.MUSHROOM_STEM);
	}

	private static void curls(KingdomCanvas c) {
		for (int[] pair:new int[][]{{1,139},{-1,138},{-2,136},{15,134},{15,133},{17,128},{-4,126},
				{-15,114},{-17,112},{-19,110},{-18,110},{3,116},{2,117},{14,142},{13,144}}) {
			int x=pair[0],z=pair[1];
			if (!c.near(x,z,x,z) || Math.abs(x-RiverWorks.lane(z))<=3) continue;
			int y=RiverWorks.surface(x,z);
			c.put(x,y,z,Blocks.PODZOL);
			c.put(x,y+1,z,(x+z)%2==0?Blocks.RED_MUSHROOM:Blocks.BROWN_MUSHROOM);
		}
	}
}
