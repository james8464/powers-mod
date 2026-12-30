package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Surveyed grades in blocks west and north of Emberwatch. Crossings share landings.
 * Compile the short ribbons once so terrain, planting and bridge use one exact survey. */
final class AlpineTracks {
	private AlpineTracks() {}

	private static final int LEFT=105, BASE=248, WIDTH=302, DEPTH=167;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block IVORY=Blocks.POLISHED_DIORITE;
	private static final Tread[] PLAN=survey();

	record Tread(int y,int edge,Direction up) {
		boolean walk() { return edge<=0; }
	}

	static Tread at(int west,int north) {
		int x=west-LEFT,z=north-BASE;
		return x<0 || z<0 || x>=WIDTH || z>=DEPTH ? null : PLAN[z*WIDTH+x];
	}

	private static Tread[] survey() {
		var map=new Tread[WIDTH*DEPTH];
		// Above the gate, a worn path vanishes round two outcrops. It widens
		// into dressed stone only as it emerges beneath the high firs.
		lane(map,false,305,315,124,124,23,28,1);
		lane(map,false,315,327,124,129,28,34,1);
		lane(map,false,327,338,129,131,34,36,1);
		lane(map,true,131,150,338,344,36,39,1);
		lane(map,true,150,177,344,345,39,44,1);
		lane(map,true,177,199,345,338,44,39,2);
		lane(map,true,199,222,338,336,39,38,2);
		lane(map,true,222,239,336,333,38,36,2);
		lane(map,false,316,333,248,239,31,36,2);
		lane(map,true,248,254,316,316,31,31,2);
		// Two ways through the houses, then on to the market and the square.
		lane(map,false,333,354,239,239,36,42,2);
		lane(map,true,267,276,395,395,42,37,2);
		lane(map,true,280,301,316,321,31,31,2);
		lane(map,true,301,325,321,333,31,32,3);
		lane(map,false,327,356,314,310,32,34,2);
		lane(map,false,356,373,310,314,34,37,3);
		// The corner of the mill sits close to the old moat. Keep the bend
		// outside its retaining wall, then turn along the watercourse.
		lane(map,true,300,312,273,273,32,32,2);
		lane(map,false,273,296,300,299,32,34,2);
		lane(map,false,296,321,299,301,34,31,2);
		// Round the downhill bank where the flour road turns. Each straight
		// contributes only its transverse grade, leaving the outside quarter
		// of the bend without any fill beneath the corner paving.
		for (int a=1;a<=16;a++) for (int b=1;b<=16;b++) {
			int edge=(int)Math.round(Math.hypot(Math.max(0,a-2),Math.max(0,b-2)));
			if (edge<=13) map[(273-b-BASE)*WIDTH+300-a-LEFT]=new Tread(32,Math.max(1,edge),null);
		}
		// The high crossing. Rest the flights on the two masonry piers.
		lane(map,false,333,349,325,337,32,34,2);
		lane(map,true,337,341,349,349,34,34,2);
		lane(map,true,341,353,349,349,34,44,2);
		lane(map,true,353,356,349,349,44,44,2);
		lane(map,true,356,367,349,349,44,53,2);
		lane(map,true,367,370,349,349,53,53,2);
		lane(map,true,370,382,349,349,53,63,2);
		lane(map,true,382,385,349,349,63,63,2);
		return map;
	}

	private static void lane(Tread[] map,boolean west,int from,int to,int a,int b,int low,int high,int width) {
		int length=to-from;
		for (int i=0;i<=length;i++) {
			double t=(double)i/length;
			int centre=a+(int)Math.round((b-a)*t);
			int h=low+(int)Math.round((high-low)*t);
			int next=i==length ? h : low+(int)Math.round((double)(high-low)*(i+1)/length);
			Direction up=null;
			if (h!=next) {
				up=west ? Direction.WEST : Direction.NORTH;
				if (h>next) up=up.getOpposite();
			}
			for (int offset=-width-14;offset<=width+14;offset++) {
				int u=west ? from+i : centre+offset,n=west ? centre+offset : from+i;
				int index=(n-BASE)*WIDTH+u-LEFT;
				int d=Math.abs(offset)-width;
				Tread old=map[index];
				if (old==null || d<old.edge || d==old.edge && up!=null)
					map[index]=new Tread(Math.min(h,next),d,up);
			}
		}
	}

	static boolean span(int u,int n) {
		return u>=341 && u<=385 && Math.abs(n-349)<=3;
	}

	static void pave(KingdomCanvas c,int u,int n,Tread tread,int seed) {
		boolean track=u<181,centre=tread.edge<0;
		boolean bridge=span(u,n);
		Block slab=track ? (seed%3==0 ? Blocks.GRAVEL : Blocks.COBBLESTONE)
				: bridge && !centre ? COPPER : !centre ? Blocks.POLISHED_ANDESITE :
				seed%9==0 ? Blocks.SMOOTH_STONE : IVORY;
		int y=tread.y;
		c.put(-u,y,-n,slab);
		if (tread.up==null) return;
		Block step=track ? Blocks.COBBLESTONE_STAIRS : bridge && !centre ?
				Blocks.CUT_COPPER_STAIRS.waxed().exposed() : centre ?
				Blocks.POLISHED_DIORITE_STAIRS : Blocks.POLISHED_ANDESITE_STAIRS;
		c.stair(-u,y+1,-n,step,tread.up);
	}

	static void bridge(KingdomCanvas c) {
		if (!c.near(-385,-353,-341,-345)) return;
		var rail=Blocks.IRON_BARS.defaultBlockState()
				.setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.WEST,true);
		for (int u=Math.max(341,-c.minX-15);u<=Math.min(385,-c.minX);u++) {
			var tread=at(u,349);
			int y=tread.y, top=tread.up==null ? y : y+1;
			int gap=Math.min(Math.min(u-341,383-u),Math.min(Math.abs(u-354),Math.abs(u-368)));
			boolean pier=gap<=1;
			int depth=gap<=2 ? 10 : gap==3 ? 7 : gap==4 ? 5 : gap==5 ? 4 : 3;
			c.box(-u,y-depth,-352,-u,y-1,-346,Blocks.STONE_BRICKS);
			if (pier) c.box(-u,8,-353,-u,y-3,-345,Blocks.POLISHED_TUFF);
			for (int n=347;n<=351;n++) pave(c,u,n,at(u,n),RealmLandscape.hash(u,n));
			for (int s : CrownLandmarks.SIDES) {
				int z=-349+s*3;
				c.box(-u,y-depth,z,-u,y-1,z,Blocks.POLISHED_ANDESITE);
				c.put(-u,y-depth,z,IVORY);
				c.box(-u,y,z,-u,top,z,Blocks.POLISHED_TUFF);
				if (gap==0) {
					c.box(-u,top+1,z,-u,top+2,z,Blocks.CHISELED_TUFF_BRICKS);
					c.put(-u,top+3,z,Blocks.OCHRE_FROGLIGHT);
					c.put(-u,top+4,z,Blocks.QUARTZ_SLAB);
				} else c.state(-u,top+1,z,rail);
				if (pier) c.put(-u,y-2,z+s,COPPER);
			}
		}
	}
}
