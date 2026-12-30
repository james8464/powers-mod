package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SeaVault.BONE;
import static com.powers.realm.worldgen.SeaVault.COPPER;
import static com.powers.realm.worldgen.SeaVault.DARK;
import static com.powers.realm.worldgen.SeaVault.GOLD;
import static com.powers.realm.worldgen.SeaVault.IRIS;
import static com.powers.realm.worldgen.SeaVault.LIGHT;
import static com.powers.realm.worldgen.SeaVault.SEA;
import static com.powers.realm.worldgen.SeaVault.SEAL;
import static com.powers.realm.worldgen.SeaVault.SIDES;
import static com.powers.realm.worldgen.SeaVault.TIDE;
import static com.powers.realm.worldgen.SeaVault.WHITE;

/** A stone ray above the ferry crossing. Tide stains are measured from the
 * water plane at zero. Underwater carvings use solid, non-falling blocks. */
final class SeaUndercroft {
	private SeaUndercroft() {}

	private static final Block SALT=Blocks.END_STONE_BRICKS;
	private static final Block INK=Blocks.PURPUR_PILLAR;
	private static final Block DEEP=Blocks.LAPIS_BLOCK;
	private static final int[] TALL={21,21,20,20,19,18,17,15,13,10,7};
	private static final int[] SHORT={18,18,17,16,15,13,10,7};

	static void paint(KingdomLot p,int turn) {
		if (p.near(-25,19,25,58)) {
			span(p,27);
			span(p,50);
			for (int s:SIDES) {
				pier(p.at(s*12,27,0));
				pier(p.at(s*12,50,0));
				pier(p.at(s*21,47,0));
				side(p.at(s*12,39,1));
				outlet(p.at(s*21,36,1));
				shoal(p.at(s*16,46,turn),s>0 ^ turn>=2);
			}
		}
		if (p.near(10,10,31,31)) diagonal(p,12,27);
		if (p.near(17,17,51,51)) {
			diagonal(p,21,47);
			pier(p.at(34,34,0));
			shoal(p.at(32,29,turn),turn==0 || turn==3);
			reef(p.at(34,39,turn));
		}
		if (turn==0 && p.near(-16,-17,16,10)) ray(p);
	}

	private static void pier(KingdomLot p) {
		if (!p.near(-4,-4,4,4)) return;
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int a=Math.abs(x),b=Math.abs(z), d=a+b, edge=Math.max(a,b);
			if (d>5) continue;
			if (edge==4) {
				p.box(x,-9,z,x,-8,z,SALT);
				p.box(x,20,z,x,23,z,DARK);
				continue;
			}
			p.box(x,-9,z,x,-7,z,Blocks.QUARTZ_BRICKS);
			p.put(x,-6,z,DEEP);
			if (edge==3 || d==4) {
				p.put(x,-5,z,d==4 ? SALT : Blocks.PRISMARINE);
				p.box(x,16,z,x,18,z,SEA);
				p.box(x,19,z,x,22,z,DARK);
				p.put(x,23,z,Blocks.STONE_BRICKS);
				continue;
			}
			p.box(x,-5,z,x,-2,z,d==3 ? WHITE : DARK);
			p.box(x,-1,z,x,2,z,Blocks.MOSSY_STONE_BRICKS);
			p.box(x,3,z,x,4,z,Blocks.TUFF_BRICKS);
			p.box(x,5,z,x,14,z,d==3 ? BONE : d==2 ? DARK : Blocks.STONE_BRICKS);
			p.put(x,15,z,SEA);
			p.box(x,16,z,x,23,z,Blocks.PRISMARINE);
		}
		for (int turn=0;turn<4;turn++) {
			var q=p.at(0,0,turn);
			q.box(0,-5,2,0,-2,2,INK);
			q.put(0,-4,3,LIGHT);
			q.put(0,-3,3,TIDE);
			q.put(0,1,2,Blocks.MOSSY_COBBLESTONE);
			q.put(0,5,2,SEAL);
			q.put(0,13,2,SEAL);
			q.box(0,15,3,0,16,3,DARK);
			q.corbel(0,15,4,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
			q.put(0,16,4,SEA);
			q.put(0,17,4,SEAL);
			q.put(0,18,4,LIGHT);
			q.put(0,19,4,DARK);
		}
	}

	private static void span(KingdomLot p,int z) {
		for (int x=-10;x<=10;x++) {
			int i=Math.abs(x),y=TALL[i],edge=i==0 ? y : TALL[i-1];
			p.box(x,y,z-2,x,23,z+2,Blocks.TUFF_BRICKS);
			p.box(x,y,z-2,x,edge,z+2,Blocks.QUARTZ_BRICKS);
			for (int s:SIDES) {
				p.box(x,y+1,z+s*3,x,edge+1,z+s*3,SEA);
				p.put(x,edge+2,z+s*3,DARK);
				p.put(x,edge+3,z+s*3,COPPER);
				if (i>0 && i!=1 && i!=3)
					p.corbel(x,y-1,z+2*s,Blocks.SMOOTH_QUARTZ_STAIRS,x>0 ? Direction.EAST : Direction.WEST);
			}
		}
		p.box(0,20,z-2,0,21,z+2,SEAL);
		p.put(0,19,z,LIGHT);
		p.put(0,18,z,IRIS);
	}

	private static void side(KingdomLot p) {
		for (int x=-10;x<=9;x++) {
			int i=Math.abs(x),y=TALL[i]-2;
			p.box(x,y,-1,x,23,1,DARK);
			p.box(x,y,-2,x,i==0 ? y : TALL[i-1]-2,2,WHITE);
			for (int s:SIDES) p.put(x,y+1,s*2,SEA);
		}
	}

	private static void outlet(KingdomLot p) {
		pier(p.at(-9,0,0));
		for (int x=-7;x<=8;x++) {
			int i=Math.min(7,Math.abs(x)),y=SHORT[i];
			p.box(x,y,-1,x,23,1,Blocks.PRISMARINE);
			p.box(x,y,-2,x,i==0 ? y : SHORT[i-1],2,WHITE);
			if (i==0) p.put(x,y-1,0,LIGHT);
		}
	}

	private static void diagonal(KingdomLot p,int x,int z) {
		int span=z-x;
		for (int k=0;k<=span;k++) {
			int edge=Math.min(k,span-k);
			if (span>16) edge=Math.abs(edge-6);
			else edge=7-edge;
			int y=SHORT[edge];
			p.box(x+k,y,z-k-1,x+k,23,z-k+1,DARK);
			p.box(x+k,y,z-k-2,x+k,edge==0 ? y : SHORT[edge-1],z-k+2,WHITE);
		}
	}

	private static void shoal(KingdomLot p,boolean blue) {
		Block colony=blue ? Blocks.TUBE_CORAL_BLOCK : Blocks.BUBBLE_CORAL_BLOCK;
		Block fan=blue ? Blocks.TUBE_CORAL_FAN : Blocks.BUBBLE_CORAL_FAN;
		p.box(-1,-9,0,2,-9,1,Blocks.PRISMARINE);
		p.box(-2,-9,0,0,-8,0,colony);
		p.put(-1,-7,0,fan);
		p.box(1,-8,0,1,-6,0,colony);
		p.put(1,-5,0,fan);
		p.put(0,-8,1,Blocks.SEA_PICKLE);
		p.put(2,-8,1,Blocks.SEAGRASS);
	}

	private static void reef(KingdomLot p) {
		// A fallen lintel. Its broken end has been colonised, while two
		// of the coloured windows still lie whole beneath the rubble.
		p.box(-3,-9,0,2,-9,1,Blocks.QUARTZ_BRICKS);
		p.box(2,-9,1,4,-9,2,Blocks.CALCITE);
		p.box(-2,-8,0,2,-8,0,SALT);
		p.put(-1,-8,0,DEEP);
		p.box(0,-8,1,1,-8,1,IRIS);
		p.box(3,-8,2,4,-8,2,TIDE);
		p.put(-2,-7,0,Blocks.BUBBLE_CORAL);
		p.put(2,-7,0,Blocks.SEA_PICKLE);
		p.put(4,-8,1,Blocks.SEAGRASS);
	}

	// Coordinates of the forward and trailing edge of each fin, read
	// outwards from the spine. The little unevenness at the tips matters.
	private static final int[] NOSE={7,7,8,7,6,6,5,5,4,4,3,3,3,2,2,1};
	private static final int[] TAIL={-9,-6,-4,-3,-2,-1,0,0,1,1,1,1,0,0,-1,-1};
	private static final int[] RISE={10,10,10,10,11,11,12,13,14,14,15,15,15,16,16,16};
	private static void ray(KingdomLot p) {
		for (int s:SIDES) for (int i=0;i<NOSE.length;i++) {
			int y=RISE[i],x=s*i, far=NOSE[i],back=TAIL[i];
			if (s<0 && i>12) y--;
			for (int z=back;z<=far;z++) {
				boolean rim=z==far || z==back;
				Block skin=rim ? WHITE : z==far-1 || i==0 ? DARK : SEA;
				if (z==back+1 && i>2 && i<8) skin=TIDE;
				p.put(x,y,z,skin);
				if (i<=3 && !rim) p.put(x,y-1,z,z==4 || z==0 && i==0 ? LIGHT : Blocks.SMOOTH_QUARTZ);
				if (i>=4 && RISE[i]!=RISE[i-1]) p.put(x,y-1,z,rim ? SALT : SEA);
			}
			if (i==3) p.put(x,10,6,DEEP);
			if (i==5 || i==10) p.put(x,y,3,LIGHT);
		}
		for (int s:SIDES) {
			p.box(2*s,10,8,2*s,11,9,BONE);
			p.put(2*s,10,10,SEA);
			p.box(10*s,16,2,10*s,22,2,Blocks.IRON_CHAIN);
			p.put(10*s,23,2,SEAL);
			p.box(2*s,11,5,2*s,22,5,Blocks.IRON_CHAIN);
			p.put(2*s,23,5,SEAL);
		}
		p.box(0,10,-12,0,10,-9,DARK);
		p.box(-1,11,-14,0,11,-12,SEA);
		p.box(-1,12,-16,-1,12,-14,DARK);
		p.put(-1,12,-17,SEAL);
		p.box(-1,13,-17,-1,22,-17,Blocks.IRON_CHAIN);
		p.put(-1,23,-17,GOLD);
	}
}
