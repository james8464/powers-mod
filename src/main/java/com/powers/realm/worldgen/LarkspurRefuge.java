package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A bridle path through the coppice behind the north wall. The old lodge floor is 928,92,-3572. */
final class LarkspurRefuge {
	private LarkspurRefuge() {}

	private static final int X=-232,Y=28,Z=-508;
	private static final int[] STEPS={11,12,20,21,29,30};

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int bend(int i) {
		return (Math.clamp(i,0,5)*4+2)/5;
	}

	// Straight runs at every descent. The south end meets the sally port level.
	static int path(int u) {
		return 4+bend(u-14)+bend(u-23);
	}

	private static int level(int u) {
		int y=0;
		for (int step:STEPS) if (u>step) y++;
		return y;
	}

	private static int verge(int u,int v) {
		int lane=Math.max(Math.max(7-u,u-33),Math.max(path(u)-v,v-path(u+1)));
		int gate=Math.max(Math.abs(u-33),12-v);
		return Math.max(0,Math.min(lane,gate));
	}

	private static int yard(int u,int v) {
		return Math.max(Math.max(-10-u,u-8),Math.abs(v)-7);
	}

	private static int garden(int u,int v) {
		return Math.max(Math.abs(u-26)-3,Math.max(-v,v-5));
	}

	private static int height(int u,int v,int edge) {
		if (yard(u,v)<=0) return 0;
		if (garden(u,v)<=0 || Math.abs(u-26)<=1 && v>=6 && v<=10) return 4;
		double rise=3+noise(u+27,v,11)*4.8+noise(u,v-4,5)*2.4;
		rise-=Math.max(0,-v-5)*.82;
		rise=4+(rise-4)*ease(garden(u,v)/6.);
		rise*=ease(yard(u,v)/5.);
		return (int)Math.round(level(u)+(rise-level(u))*ease((edge-1)/6.));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int ground,int seed) {
		int u=x-X,v=z-Z;
		if (u<=-36 || u>=54 || v<=-22 || v>=19) return false;
		int edge=verge(u,v);
		double lip=Math.min(Math.min((u+36)/10.,(54-u)/12.),Math.min((v+22)/11.,(19-v)/4.));
		int top=Y+height(u,v,edge);
		if (edge>1) top=(int)Math.round(ground+(top-ground)*ease(lip));
		KingdomLandscape.hillside(c,2,x,z,top,seed,false);
		if (edge<=1 || Math.abs(u-26)<=1 && v>=5 && v<=10) {
			boolean moss=noise(x,z,4)>.16;
			c.put(x,top,z,seed%5==0 ? Blocks.GRAVEL : moss ? Blocks.MOSSY_COBBLESTONE : Blocks.COARSE_DIRT);
			if (level(u+1)>level(u)) {
				c.put(x,top,z,Blocks.COBBLESTONE);
				c.stair(x,top+1,z,moss ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS,Direction.EAST);
			}
			return true;
		}
		c.put(x,top-1,z,Blocks.DIRT);
		c.put(x,top,z,Blocks.GRASS_BLOCK);
		if (yard(u,v)<=0 || garden(u,v)<=0) return true;
		double patch=noise(u,v,5);
		if (edge==2 && patch>.1) c.put(x,top,z,Blocks.COARSE_DIRT);
		else if (seed%7<4) {
			Block plant=patch<-.58 ? Blocks.FERN : patch>.58 ? (seed%3==0 ? Blocks.POPPY : Blocks.DANDELION)
					: seed%13==1 ? Blocks.AZALEA : Blocks.SHORT_GRASS;
			c.put(x,top+1,z,plant);
		}
		return true;
	}

	static void paint(KingdomCanvas raw) {
		if (!raw.near(X-33,Z-16,X+48,Z+18)) return;
		var c=new KingdomCanvas(raw.index,raw.minX-X,raw.minZ-Z,
				(x,y,z,state)->raw.state(X+x,Y+y,Z+z,state));
		wood(c);
		if (c.near(21,-4,31,6)) grave(new KingdomLot(c,26,2,0));
		if (c.near(9,0,36,16)) screens(c);
		if (c.near(-10,-7,8,7)) KeeperLodge.paint(c);
	}

	private static void grave(KingdomLot p) {
		// The bed of yellow flowers outlived its enclosure. One place is always kept clear.
		p.box(-3,5,-2,3,5,-2,Blocks.MOSSY_COBBLESTONE);
		p.box(-3,5,-1,-3,5,1,Blocks.MOSSY_COBBLESTONE);
		p.box(3,5,0,3,5,2,Blocks.COBBLESTONE);
		p.put(3,5,-2,Blocks.MOSSY_COBBLESTONE_WALL);
		p.put(2,6,-2,Blocks.COBBLESTONE_WALL);
		p.put(-3,6,-2,Blocks.MOSSY_COBBLESTONE_WALL);
		p.put(-3,5,2,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.put(-2,5,3,Blocks.COBBLESTONE_SLAB);
		p.box(-2,5,-1,-1,5,-1,Blocks.AZALEA_LEAVES);
		p.put(-2,6,-1,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(0,5,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,6,0,Blocks.STONE_BRICK_SLAB);
		p.put(0,5,1,Blocks.STONE_SLAB);
		p.put(0,5,2,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.put(1,5,0,Blocks.LANTERN);
		p.put(-1,5,0,Blocks.OXEYE_DAISY);
		p.put(-1,5,2,Blocks.DANDELION);
		p.put(1,5,2,Blocks.POPPY);
		p.put(-2,5,1,Blocks.CORNFLOWER);
		p.put(2,5,0,Blocks.MOSSY_COBBLESTONE);
		p.put(2,5,1,Blocks.POTTED_RED_TULIP);
		p.put(2,5,3,Blocks.FERN);
		// The last bays of an almshouse. Their shutters survived, the roof did not.
		for (int u=-4;u<=4;u++) {
			int high=u<3 ? 11 : 14-u;
			p.box(u,-1,-4,u,5,-3,Blocks.STONE_BRICKS);
			p.box(u,6,-4,u,high,-4,Blocks.DYED_TERRACOTTA.yellow());
			p.put(u,6,-3,Blocks.BIRCH_PLANKS);
			p.put(u,high+1,-4,Blocks.STONE_BRICK_SLAB);
			if (u%4==0) {
				p.box(u,6,-3,u,high,-3,Blocks.POLISHED_ANDESITE);
				p.put(u,high,-3,Blocks.CHISELED_STONE_BRICKS);
				for (int h=high-1;h>=(u==0?8:6);h--) p.vine(u,h,-2);
			} else {
				p.put(u,10,-3,Blocks.BIRCH_SLAB);
				if ((u&1)!=0) {
					p.shutter(u,8,-3,Blocks.BIRCH_TRAPDOOR);
					p.shutter(u,9,-3,Blocks.BIRCH_TRAPDOOR);
				} else {
					p.put(u,8,-4,Blocks.STAINED_GLASS.yellow());
					p.put(u,9,-4,Blocks.STAINED_GLASS.yellow());
					p.put(u,7,-3,u<0?Blocks.POTTED_OXEYE_DAISY:Blocks.POTTED_FERN);
				}
				if (u<3) p.corbel(u,11,-3,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			}
		}
	}

	// Stretches of old dry stone, on alternating sides of the track. Leave the gaps usable.
	private static void screens(KingdomCanvas c) {
		for (int u=15;u<=19;u++) {
			int v=path(u)+3,h=height(u,v,verge(u,v));
			c.put(u,h+1,v,Blocks.MOSSY_COBBLESTONE);
			c.put(u,h+2,v,u<=17?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE_SLAB);
			if (u<17) c.put(u,h+3,v,Blocks.OAK_LEAVES);
		}
		for (int u=30;u<=35;u++) {
			int h=height(u,9,verge(u,9));
			c.put(u,h+1,9,u==32?Blocks.COBBLESTONE_SLAB:Blocks.MOSSY_COBBLESTONE);
			if (u>32) c.put(u,h+2,9,Blocks.AZALEA_LEAVES);
		}
		for (int u=9;u<=13;u++) {
			int h=height(u,1,verge(u,1));
			c.put(u,h+1,1,u==13?Blocks.MOSSY_COBBLESTONE_SLAB:Blocks.MOSSY_COBBLESTONE);
			if (u<12) c.put(u,h+2,1,Blocks.OAK_LEAVES);
		}
	}

	// The open space between the two oaks on the last bend frames the pennant.
	// Signed heights distinguish spreading oaks from birches.
	private static final int[][] TREES={
			{-25,-7,10},{-23,0,-9},{-25,8,12},{-20,12,-10},{-17,5,11},{-19,-4,9},
			{-15,-10,-10},{-14,0,-9},{-13,12,10},{-9,11,-8},{-5,13,9},
			{-9,-11,10},{-2,-11,-11},{4,-10,12},{9,-9,-10},{13,-6,11},{18,-10,-9},
			{2,13,-10},{9,11,9},{13,13,11},{13,8,-13},{16,1,12},{18,-4,-10},
			{21,14,-9},{26,14,11},{30,15,-9},{21,0,-10},{23,-8,12},{27,-5,-8},
			{32,-7,10},{35,-11,-10},{40,-7,11},{34,1,-10},{31,4,12},{37,5,9},
			{42,0,-9},{41,10,11},{37,13,-10}
	};

	private static void wood(KingdomCanvas c) {
		for (int pass=0;pass<2;pass++) for (int[] tree:TREES) {
			int x=tree[0],z=tree[1];
			if (!c.near(x-5,z-4,x+5,z+4)) continue;
			int y=height(x,z,verge(x,z)),top=y+Math.abs(tree[2]);
			boolean oak=tree[2]>0;
			int lean=hash(x,z)%2==1 ? 1:-1;
			if (pass==0) {
				crown(c,x,top,z,oak?3:2,oak ? Blocks.OAK_LEAVES : Blocks.BIRCH_LEAVES);
				if (oak) {
					crown(c,x+3*lean,top-2,z+1,2,Blocks.OAK_LEAVES);
					crown(c,x-lean,top-2,z-2,2,Blocks.OAK_LEAVES);
				} else if (top>=9) crown(c,x-lean,top-2,z,2,Blocks.BIRCH_LEAVES);
			} else {
				c.put(x,y,z,Blocks.ROOTED_DIRT);
				c.box(x,y+1,z,x,top,z,oak ? Blocks.OAK_LOG : Blocks.BIRCH_LOG);
				if (oak) {
					c.box(x,top-4,z,x+lean,top-4,z,Blocks.OAK_WOOD);
					c.box(x+lean,top-3,z,x+3*lean,top-3,z,Blocks.OAK_WOOD);
					c.box(x,top-3,z-1,x,top-3,z,Blocks.OAK_WOOD);
					c.put(x-lean,top-3,z-1,Blocks.OAK_WOOD);
					c.box(x+3*lean,top-3,z,x+3*lean,top-3,z+1,Blocks.OAK_WOOD);
					c.box(x+3*lean,top-3,z+1,x+3*lean,top-1,z+1,Blocks.OAK_LOG);
				}
			}
		}
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r,Block leaf) {
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int depth=r*r-i*i-j*j,seed=hash(x+i,z+j);
			if (depth< -1 || depth<=0 && seed%3==1) continue;
			c.box(x+i,y-(depth>=2?1+seed%2:0),z+j,x+i,y+(depth>5?2:depth>0?1:0),z+j,leaf);
		}
	}
}
