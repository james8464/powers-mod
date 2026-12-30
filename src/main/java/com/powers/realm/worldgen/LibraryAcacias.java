package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Wind-shaped trees in the old cutting. Heights here are relative to the individual root flare. */
final class LibraryAcacias {
	private static final Block BARK=Blocks.DARK_OAK_WOOD, HEART=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block GOLD=Blocks.YELLOW_POPLAR_LEAVES, RUST=Blocks.ORANGE_POPLAR_LEAVES;
	private static final Block GREEN=Blocks.ACACIA_LEAVES;

	private LibraryAcacias() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-59,-145,-24,-118)) lookout(tree(c,-41,-132,0));
		if (c.near(-10,-134,23,-108)) prow(tree(c,4,-122,0));
		if (c.near(-51,-170,-19,-145)) arch(tree(c,-34,-157,0));
		if (c.near(18,-182,51,-154)) fork(tree(c,33,-168,0));

		// Younger trees mark the places where the soil holds water after rain.
		young(c,-36,-95,0,7,GREEN);
		young(c,-10,-107,2,10,GOLD);
		young(c,-53,-117,1,13,RUST);
		young(c,-27,-137,0,10,GOLD);
		young(c,-51,-153,3,9,GREEN);
		young(c,-47,-174,0,13,GOLD);
		young(c,-27,-175,0,9,GREEN);
		young(c,21,-146,2,10,GOLD);
		young(c,32,-136,3,7,GREEN);
		young(c,44,-146,2,12,RUST);
		young(c,49,-165,1,8,GREEN);
	}

	private static KingdomLot tree(KingdomCanvas c,int x,int z,int turn) {
		int y=LibraryHeath.surface(x,z);
		var plot=new KingdomCanvas(c.index,c.minX,c.minZ,(a,h,b,s)->c.state(a,y+h,b,s));
		var p=new KingdomLot(plot,x,z,turn);
		p.put(0,0,0,Blocks.ROOTED_DIRT);
		return p;
	}

	// A long clear stem west of the bend. The lower two branches are steps
	// in the silhouette, well below the broad umbrella of the upper forks.
	private static void lookout(KingdomLot p) {
		fan(p,-9,16,-2,1,FAN,GOLD);
		fan(p,-6,15,-4,3,TIP,RUST);
		fan(p,8,22,4,0,WING,GOLD);
		fan(p,10,21,0,1,TIP,GOLD);
		fan(p,-10,33,4,2,WING,GOLD);
		fan(p,-4,35,0,0,TABLE,GOLD);
		fan(p,1,36,-3,3,FAN,GOLD);
		fan(p,7,34,-3,2,WING,GOLD);
		fan(p,9,33,2,0,FAN,GOLD);
		fan(p,2,34,5,0,WING,GOLD);
		p.box(-1,0,0,0,10,1,BARK);
		p.box(-1,11,0,0,19,0,BARK);
		p.box(0,20,0,0,27,0,BARK);
		p.box(-1,18,1,-1,24,1,BARK);
		p.box(-1,19,0,-1,26,0,BARK);
		limb(p,-1,9,0, -3,12,0, -6,13,-2, -9,16,-2);
		limb(p,-5,13,-1, -6,15,-4);
		limb(p,0,15,0, 3,19,2, 6,19,3, 8,22,4);
		limb(p,5,19,3, 8,20,1, 10,21,0);
		limb(p,-1,22,0, -3,27,-1, -3,31,-1, -5,35,0);
		limb(p,-3,27,-1, -7,29,1, -10,33,4);
		limb(p,-7,29,1, -11,32,1);
		limb(p,-3,31,-1, -6,33,-4);
		limb(p,0,24,0, 2,28,0, 6,31,-1, 7,34,-3);
		limb(p,6,31,-1, 9,32,1, 10,33,2);
		limb(p,2,28,0, 1,30,-2, 1,36,-3);
		limb(p,1,26,0, 1,30,4, 3,34,5);
		p.box(0,1,2,0,5,2,BARK);
		limb(p,0,3,2, 1,1,4, 3,-1,4);
		limb(p,-1,4,0, -3,3,0, -5,1,-1, -6,0,-1);
		limb(p,0,3,0, 2,2,-1, 4,-1,-2);
		p.put(-1,6,1,HEART);
	}

	// A high windward crown. An old broken limb below it exposes pale wood.
	private static void prow(KingdomLot p) {
		fan(p,-6,25,-2,0,FAN,GOLD);
		fan(p,-1,27,3,2,WING,GOLD);
		fan(p,4,28,-1,0,TABLE,GOLD);
		fan(p,7,26,-6,0,FAN,GOLD);
		fan(p,13,27,1,2,WING,GOLD);
		fan(p,11,26,5,1,TIP,RUST);
		fan(p,7,16,-4,3,WING,GREEN);
		p.box(0,0,0,1,8,0,BARK);
		p.box(0,1,1,1,4,1,BARK);
		limb(p,0,7,0, 0,13,0, 1,16,0, 1,21,0, 4,24,0, 4,28,-1);
		limb(p,1,6,0, 1,14,0, 2,16,0, 2,21,0, 4,23,0);
		limb(p,1,11,0, 4,14,-1, 6,14,-3, 7,16,-4);
		limb(p,1,16,0, -1,20,0, -4,22,-2, -6,25,-2);
		limb(p,-1,20,0, -1,24,1, -2,27,4);
		limb(p,3,22,0, 6,24,-3, 8,26,-6);
		limb(p,4,23,0, 9,25,1, 13,27,1);
		limb(p,8,25,1, 11,26,5);
		limb(p,0,9,0, -2,11,1);
		p.put(-2,12,1,HEART);
		limb(p,0,3,1, -2,1,2, -3,-2,3);
		limb(p,1,5,0, 3,3,0, 4,1,-1);
		limb(p,0,4,0, 0,1,-2, -1,-2,-3);
	}

	private static void arch(KingdomLot p) {
		fan(p,-10,19,-3,2,FAN,GREEN);
		fan(p,-5,21,1,0,WING,GOLD);
		fan(p,-3,22,-5,3,WING,GOLD);
		fan(p,2,24,0,0,TABLE,GOLD);
		fan(p,8,22,4,2,FAN,GOLD);
		fan(p,9,23,-2,1,TIP,GOLD);
		p.box(-1,0,0,0,8,1,BARK);
		limb(p,-1,6,1, -3,10,0, -4,16,0, -5,21,1);
		limb(p,-1,7,0, -3,10,-1, -4,16,-1, -3,19,-2, -3,22,-5);
		limb(p,-4,13,0, -7,16,-1, -9,16,-2, -10,19,-3);
		limb(p,0,7,0, 2,11,1, 2,19,1, 2,24,0);
		limb(p,0,7,1, 2,11,2, 2,16,2);
		limb(p,2,14,2, 4,18,4, 7,19,4, 8,22,4);
		limb(p,2,19,1, 5,20,-1, 8,20,-1, 9,23,-2);
		limb(p,0,4,1, 2,2,1, 3,0,3);
		limb(p,-1,3,0, -3,1,-1, -5,-1,-1);
		p.put(0,5,1,HEART);
	}

	// A lightning split by the eastern stair meadow.
	private static void fork(KingdomLot p) {
		fan(p,-6,26,1,0,WING,GOLD);
		fan(p,-9,25,-3,3,FAN,GOLD);
		fan(p,-3,28,-4,2,FAN,GOLD);
		fan(p,5,31,0,2,TABLE,GOLD);
		fan(p,11,30,2,2,WING,GOLD);
		fan(p,9,29,-5,3,FAN,GOLD);
		fan(p,4,20,6,0,TIP,RUST);
		p.box(0,0,-1,1,8,0,BARK);
		p.box(0,9,0,1,14,0,BARK);
		limb(p,0,8,-1, -1,12,-1, -1,19,-1, -4,22,0, -6,26,1);
		limb(p,0,12,0, -1,18,0, -4,21,0);
		limb(p,-1,19,-1, -3,23,-3, -3,28,-4);
		limb(p,-3,22,0, -7,23,-1, -9,25,-3);
		limb(p,1,13,0, 3,17,0, 3,25,0, 4,31,0);
		limb(p,1,11,0, 2,16,0, 2,23,0, 4,26,0);
		limb(p,2,15,0, 4,17,3, 4,20,6);
		limb(p,3,21,0, 7,26,1, 11,27,1, 12,30,2);
		limb(p,3,24,0, 5,26,-2, 8,27,-5, 9,29,-5);
		limb(p,1,6,-1, 2,3,-2, 4,1,-2);
		limb(p,0,3,0, -2,2,1, -3,-2,3);
		p.box(0,0,1,0,4,1,BARK);
	}

	private static void young(KingdomCanvas c,int x,int z,int turn,int h,Block leaves) {
		if (!c.near(x-9,z-9,x+9,z+9)) return;
		var p=tree(c,x,z,turn);
		if (h>=11) {
			fan(p,-2,h,0,turn,WING,leaves);
			fan(p,3,h-3,2,1,TIP,leaves==RUST?GOLD:GREEN);
			limb(p,0,h-7,0, 1,h-5,2, 3,h-3,2);
		} else {
			fan(p,-2,h,0,turn,FAN,leaves);
			fan(p,1,h-1,-2,2,TIP,leaves);
			limb(p,0,h-4,0, 1,h-1,-2);
		}
		limb(p,0,1,0, 0,h-4,0, -2,h-2,0, -2,h,0);
		limb(p,0,2,0, -1,1,1, -1,-1,1);
	}

	// Step along each axis separately so even the long diagonal arms have
	// full face contact in every chunk, including their last fork.
	private static void limb(KingdomLot p,int... joints) {
		int x=joints[0],y=joints[1],z=joints[2];
		p.put(x,y,z,BARK);
		for (int i=3;i<joints.length;i+=3) {
			int a=x,b=y,d=z,dx=joints[i]-x,dy=joints[i+1]-y,dz=joints[i+2]-z;
			int steps=Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz)));
			for (int n=1;n<=steps;n++) {
				double t=(double)n/steps;
				int u=a+(int)Math.round(t*dx),h=b+(int)Math.round(t*dy),v=d+(int)Math.round(t*dz);
				if (u!=x) p.put(x=u,y,z,BARK);
				if (v!=z) p.put(x,y,z=v,BARK);
				if (h!=y) p.put(x,y=h,z,BARK);
			}
		}
	}

	private static void fan(KingdomLot p,int x,int y,int z,int turn,String[] outline,Block leaf) {
		var f=p.at(x,z,turn);
		int w=outline[0].length()/2,d=outline.length/2;
		if (!f.near(-w,-d,w,d)) return;
		for (int b=0;b<outline.length;b++) for (int a=0;a<outline[b].length();a++) {
			int size=outline[b].charAt(a)-'0';
			if (size==0) continue;
			int u=a-w,v=b-d;
			if (size>=3) f.put(u,y-1,v,leaf==GOLD?RUST:leaf);
			if (size==5) f.put(u,y-2,v,GREEN);
			f.box(u,y,v,u,y+(size>=4 ? 2:size>=2 ? 1:0),v,leaf);
		}
	}

	// Horizontal scans of the canopy. The thickest ribs dip below each fan.
	private static final String[] TABLE={
			"000000111000000","000112222001100","001233333223210","122334444333210",
			"123444555544321","023345555544321","012334544443321","112333344332110",
			"012222333211100","000110121100000","000000110000000"
	};
	private static final String[] WING={
			"00011000000","00122211100","01233333211","12344544321",
			"12334443321","01233332210","00110221000"
	};
	private static final String[] FAN={
			"001111000","012332100","123343321","133444321","112333321","001221110","000110000"
	};
	private static final String[] TIP={"0110000","1233211","1233321","0121110","0100000"};
}
