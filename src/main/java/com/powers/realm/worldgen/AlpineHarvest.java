package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** U east and D south from the mill's south arch. The old water meadows have
 * a level floor. Above the scythe marks the old road climbs three stone shelves. */
final class AlpineHarvest {
	private AlpineHarvest() {}
	private static final int X=-353,Z=-254;

	private static double ease(double a) {
		double t=Math.clamp(a,0.,1.);
		return t*t*(3-2*t);
	}

	static int lane(int d) {
		return (int)Math.round(15*ease((d-20)/31.));
	}

	static int grade(int d) {
		return 32+Math.clamp(d-52,0,6)+Math.clamp(d-62,0,6)+Math.clamp(d-71,0,5);
	}

	private static int land(int u,int d,double fold,double grit) {
		int side=Math.min(u+64,46-u),end=99-d;
		int base=32-(Math.max(0,d-5)+2)/5;
		if (side<=1 || end<=1 || d<=2) return base;
		double apron=ease((side-1)/14.)*ease((end-1)/16.);
		double shelf=32;
		if (d>=49) {
			int dist=Math.abs(u-15);
			double reach=ease((dist-3)/8.);
			double lip=d+(fold*5+grit*1.5)*reach;
			double terrace=32+6*ease((lip-51)/6)+6*ease((lip-62)/5)+5*ease((lip-72)/6);
			// Wind-scoured shelves break into open scree at both ends. Even the
			// steep chalk bands are bedded in a full slope below the grass.
			double fade=ease((u+53)/44.)*ease((47-u)/21.);
			double slope=(terrace-32+3*fold+1.4*grit)*fade;
			shelf+=(slope*reach+(grade(d)-32)*(1-reach))*ease((d-48)/5.);
		}
		return (int)Math.round(base+(shelf-base)*apron);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int u=x-X,d=z-Z;
		if (u< -64 || u>46 || d<1 || d>99) return false;
		int offset=u-lane(d);
		boolean onPath=d<=82 && offset>=-1 && offset<=2;
		double fold=noise(u-47,d+11,11),grit=noise(u,d,4);
		int top=onPath?grade(d):land(u,d,fold,grit);
		KingdomLandscape.hillside(c,0,x,z,top,seed,false);
		c.put(x,top-1,z,Blocks.DIRT);
		if (onPath) {
			boolean border=offset==-1 || offset==2;
			if (top>grade(d-1)) {
				c.put(x,top-1,z,Blocks.CUT_SANDSTONE);
				c.stair(x,top,z,border?Blocks.SANDSTONE_STAIRS:Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.SOUTH);
			} else {
				Block flat=border?Blocks.CUT_SANDSTONE:grit>.33?Blocks.SANDSTONE:Blocks.SMOOTH_SANDSTONE;
				c.put(x,top,z,d>=52 || border ? flat : seed%8==0?Blocks.PACKED_MUD:flat);
			}
		} else if (crop(u,d)) {
			row(c,x,z,u,d,fold,grit,seed);
		} else if (d>=50 && top>29 && bank(u,d,top,grit)) {
			c.box(x,top-4,z,x,top-2,z,fold<-.24?Blocks.ANDESITE:Blocks.TUFF);
			c.put(x,top-1,z,grit>.12?Blocks.DIORITE:Blocks.CALCITE);
			c.put(x,top,z,fold>.22?Blocks.MOSS_BLOCK:grit<-.22?Blocks.ANDESITE:Blocks.CALCITE);
		} else {
			boolean bare=grit+fold*.7<-.46;
			c.put(x,top,z,bare?Blocks.COARSE_DIRT:Blocks.GRASS_BLOCK);
			if (Math.abs(offset)>=4 && seed%4==0) c.put(x,top+1,z,bare?Blocks.FERN:seed%13==0?Blocks.POPPY:Blocks.SHORT_GRASS);
			if (d>=53 && d<=79 && Math.abs(offset)>5 && grit>.32 && seed%4!=1)
				c.put(x,top+1,z,seed%3==0?Blocks.FERN:Blocks.SPRUCE_LEAVES);
		}
		return true;
	}

	private static boolean bank(int u,int d,int top,double grit) {
		int h=land(u,d-1,noise(u-47,d+10,11),noise(u,d-1,4));
		return top-h>=2 || top>h && grit>-.18;
	}

	private static boolean crop(int u,int d) {
		if (d<7 || d>48) return false;
		if (u>=-49 && u<=-8) {
			int start=7+Math.max(0,Math.abs(u+24)-14)/3;
			int end=48-Math.max(0,Math.abs(u+27)-12)/2;
			return d>=start && d<=end && (u>=-42 || d<42);
		}
		return u>=7 && u<=27 && (d<=20 || u>=14 && d<=34)
				&& d>=7+Math.max(0,u-20)/2 && d<=34-Math.abs(u-21)/2;
	}

	// Each seven-by-seven stand has one capped irrigation point. The curved
	// edge of the harvest passes through the rows instead of ending at each plot.
	private static void row(KingdomCanvas c,int x,int z,int u,int d,double fold,double grit,int seed) {
		int a=Math.floorMod(u,7),b=d%7;
		if (a==3 && b==3) {
			c.state(x,32,z,Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP)
					.setValue(BlockStateProperties.WATERLOGGED,true));
			c.put(x,33,z,Blocks.LIGHT);
			return;
		}
		double cut=u<0 ? 25+11*fold+5*grit-(u+27)*.64 : 8+9*fold+1.4*(u-9);
		if (a==0 || d>cut && (a!=6 || seed%3!=0)) {
			c.put(x,32,z,a==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
			if (a!=0 && seed%7!=0) c.put(x,33,z,Blocks.SHORT_DRY_GRASS);
		} else {
			c.state(x,32,z,Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7));
			c.state(x,33,z,Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,7));
		}
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-417,-253,-307,-155)) return;
		// An evening's work rests on the headlands. No bale covers a growing row.
		stook(c,-13,3,2);
		stook(c,-21,4,4);
		stook(c,21,38,3);
		stook(c,-38,51,4);
		stook(c,-32,50,2);
		fence(c,-52,11,42);
		fence(c,29,12,33);
		for (int d:new int[]{8,22,39,51,60,70,79}) {
			int x=X+lane(d)+(d%2==0?-3:4),z=Z+d,y=grade(d);
			c.box(x,y,z,x,y+1,z,Blocks.POLISHED_TUFF);
			c.put(x,y+2,z,Blocks.SPRUCE_FENCE);
			c.put(x,y+3,z,Blocks.LANTERN);
		}
		for (int d:new int[]{52,62,71}) for (int s:AlpineMill.SIGNS) {
			int x=X+(s<0?13:18);
			for (int i=0;i<=(d==71?4:5);i++) {
				int z=Z+d+i+1,y=grade(d+i+1);
				c.box(x,y-1,z,x,y,z,Blocks.POLISHED_DIORITE);
				c.stair(x,y+1,z,Blocks.SMOOTH_SANDSTONE_STAIRS,Direction.SOUTH);
			}
		}
		pine(c,-55,10,16);
		pine(c,-57,22,11);
		pine(c,-54,34,20);
		pine(c,-55,46,12);
		pine(c,34,11,13);
		pine(c,36,25,19);
		pine(c,34,39,16);
		pine(c,-17,68,17);
		pine(c,-11,74,22);
		pine(c,-3,66,14);
		pine(c,-2,79,18);
		pine(c,6,73,18);
		pine(c,3,84,16);
		pine(c,10,85,23);
		pine(c,20,85,18);
		pine(c,24,74,20);
		pine(c,29,81,14);
		pine(c,28,64,18);
		pine(c,33,70,12);
		pine(c,-32,60,11);
		pine(c,-44,66,15);
		pine(c,-38,70,16);
		pine(c,-28,72,21);
		pine(c,33,47,13);
	}

	private static void fence(KingdomCanvas c,int u,int first,int last) {
		int x=X+u;
		if (!c.near(x-1,Z+first,x+1,Z+last)) return;
		var fence=new KingdomLot(c,x,Z,1);
		for (int d=first;d<=last;d++) {
			int y=land(u,d,noise(u-47,d+11,11),noise(u,d,4));
			if ((d-first)%6==0 || d==last) {
				c.put(x,y+1,Z+d,Blocks.STRIPPED_SPRUCE_WOOD);
				c.put(x,y+2,Z+d,(d==first || d==last)?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
			} else fence.across(d,y+1,0,Blocks.SPRUCE_FENCE);
		}
	}

	private static void stook(KingdomCanvas c,int u,int d,int size) {
		int x=X+u,z=Z+d;
		if (!c.near(x-2,z-1,x+2,z+1)) return;
		c.box(x-2,32,z-1,x+2,32,z+1,Blocks.COARSE_DIRT);
		c.box(x-2,33,z-1,x+2,33,z+1,Blocks.AIR);
		var across=Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		for (int i=-2;i<=1;i++) for (int j=-1;j<=1;j++) {
			int count=size-(Math.abs(i)+Math.abs(j))-(i>0?1:0);
			for (int h=0;h<count;h++) c.state(x+i,33+h,z+j,
					i==0 || h%2==1?Blocks.HAY_BLOCK.defaultBlockState():across);
		}
		c.state(x+1,33,z+1,across);
		c.put(x+2,33,z-1,Blocks.BARREL);
		if (size==4) c.put(x+2,34,z-1,Blocks.LANTERN);
	}

	private static void pine(KingdomCanvas c,int u,int d,int height) {
		int x=X+u,z=Z+d;
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		int base=land(u,d,noise(u-47,d+11,11),noise(u,d,4)),top=base+height;
		int open=3+hash(u,d)%3;
		for (int depth=0;depth<=height-open;depth++) {
			int w=Math.min(4,(depth+2)/4);
			if (depth>4 && (depth+height)%4==1) w--;
			int y=top-depth;
			for (int a=-w;a<=w;a++) for (int b=-w;b<=w;b++) {
				int r=a*a+b*b;
				int key=hash(x+a+y,z+b);
				if (r>w*w || r>3 && r>w*w-4 && key%4==0) continue;
				c.put(x+a,y,z+b,Blocks.SPRUCE_LEAVES);
				if (r>3 && key%3==0) c.put(x+a,y-1,z+b,Blocks.SPRUCE_LEAVES);
			}
		}
		c.put(x,base,z,Blocks.ROOTED_DIRT);
		c.box(x,base+1,z,x,top-2,z,Blocks.SPRUCE_LOG);
	}
}
