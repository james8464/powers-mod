package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Cutaway transmissions flanking the sun. North is the back of each bearing. */
final class SunGears {
	private static final Block CASE=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block RIB=Blocks.POLISHED_DEEPSLATE;
	private static final Block SHADOW=Blocks.DEEPSLATE_TILES;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block HEAT=Blocks.SHROOMLIGHT;
	private static final Block RUBY=Blocks.STAINED_GLASS.red();
	private static final Block STEEL=Blocks.POLISHED_ANDESITE;
	private static final Block BOLT=Blocks.CHISELED_DEEPSLATE;
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ;
	private static final Block METAL=Blocks.IRON_BLOCK;

	// One octant, from the tips to the axle. The cardinal spokes on the
	// flywheel sit one block behind the polished faces of the diagonal arms.
	private static final String[] FLYWHEEL={
			"##","##.##","######","|..###.##","|....####","|....##",
			"|...++","|..++","|.++","+++","++","+"
	};
	private static final String[] IDLER={"..##","#####","...##","..++","+++","++","+"};
	private static final String[] DRIVE={"##","##..#","#####","...##","..++","+++","++","+"};
	private static final int[] SIDES={-1,1};

	private SunGears() {}

	static void paint(KingdomCanvas c) {
		for(int s:SIDES) {
			int first=s<0?-48:22;
			if(!c.near(first,-144,first+26,-122)) continue;
			casting(c,s);
			governor(c,s);
			if(c.near(first,-137,first+26,-122)) {
				wheel(c,s,35,34,FLYWHEEL);
				wheel(c,s,29,17,IDLER);
				wheel(c,s,41,9,DRIVE);
				wheel(c,s,31,-2,DRIVE);
			}
		}
	}

	private static void casting(KingdomCanvas c,int s) {
		// Bearing wall and return channels. The rear has a broad, shallow
		// plenum with two copper supply lines stepping out towards the centre.
		c.box(23*s,-18,-142,47*s,48,-138,CASE);
		c.box(25*s,-12,-143,45*s,46,-143,SHADOW);
		for(int x:new int[]{27,43}) {
			c.box(x*s,-14,-144,x*s,45,-144,BRASS);
			for(int y=-12;y<=45;y+=9)
				c.box((x-1)*s,y,-144,(x+1)*s,y,-144,STEEL);
		}
		c.box(27*s,45,-144,43*s,45,-144,BRASS);
		c.box(24*s,-10,-137,46*s,44,-137,SHADOW);
		for(int h:new int[]{-10,1,9,17,26,34,42}) {
			c.box(24*s,h,-137,46*s,h,-135,RIB);
			c.box(24*s,h,-134,46*s,h,-134,Blocks.POLISHED_BLACKSTONE);
		}
		for(int x:new int[]{26,31,39,44}) {
			c.box(x*s,-10,-136,x*s,44,-136,BRASS);
			c.box(x*s,-10,-135,x*s,44,-135,GRATE);
			for(int h:new int[]{-9,2,10,18,27,35,43}) {
				c.box(x*s,h,-135,x*s,h+1,-135,HEAT);
				c.box(x*s,h,-134,x*s,h+1,-134,RUBY);
			}
		}

		// Shoulders taper back into the vault; each capital steps forward
		// over the transmission and holds a row of downward work lights.
		for(int flank:SIDES) {
			int u=35+flank*12;
			c.box((u-1)*s,-21,-142,(u+1)*s,48,-129,CASE);
			c.box(u*s,-20,-138,u*s,45,-128,RIB);
			for(int y:new int[]{-18,-12,0,17,34,45}) {
				c.box((u-1)*s,y,-143,(u+1)*s,y+1,-128,RIB);
				c.put(u*s,y,-127,BOLT);
				c.put(u*s,y+1,-127,BRASS);
			}
			for(int j=0;j<5;j++) {
				int x=(u-j*flank)*s;
				c.box(x,41+j,-134,x,46,-127,CASE);
				c.put(x,41+j,-126,STEEL);
				c.stair(x,42+j,-126,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,Direction.NORTH);
			}
		}
		c.box(23*s,46,-141,47*s,48,-123,CASE);
		c.box(25*s,49,-140,45*s,50,-127,RIB);
		c.box(29*s,51,-138,41*s,51,-129,CASE);
		c.box(25*s,47,-123,45*s,47,-123,SHADOW);
		for(int x=26;x<=44;x+=3) {
			c.box(x*s,46,-125,x*s,46,-123,HEAT);
			c.put(x*s,47,-123,GRATE);
			c.put(x*s,48,-123,BOLT);
		}
	}

	private static void wheel(KingdomCanvas c,int side,int centre,int height,String[] pattern) {
		int r=pattern.length-1;
		int x0=centre*side;
		if(!c.near(x0-r,-137,x0+r,-122)) return;
		// The shaft is keyed into a sleeve at the back. A stepped shoulder
		// holds it clear of the wall so the gaps read through the wheel.
		c.box(x0-3,height-3,-137,x0+3,height+3,-133,CASE);
		c.box(x0-2,height-2,-132,x0+2,height+2,-131,BRASS);
		c.box(x0-1,height-1,-130,x0+1,height+1,-126,STEEL);
		int start=Math.max(c.minX-x0,-r),end=Math.min(c.minX+15-x0,r);
		for(int a=start;a<=end;a++) for(int b=-r;b<=r;b++) {
			int outer=Math.max(Math.abs(a),Math.abs(b));
			int inner=Math.min(Math.abs(a),Math.abs(b));
			String row=pattern[r-outer];
			if(inner>=row.length() || row.charAt(inner)=='.') continue;
			char cut=row.charAt(inner);
			int x=x0+a,y=height+b;
			c.put(x,y,-128,STEEL);
			c.box(x,y,-127,x,y,-126,cut=='#'?Blocks.POLISHED_DIORITE:METAL);
			if(cut=='|') continue;
			c.put(x,y,-125,cut=='#'?IVORY:METAL);
			if(cut=='#' && outer==r-2 && inner==0) c.put(x,y,-124,Blocks.CHISELED_QUARTZ_BLOCK);
		}
		// Small wheels wear a red cross. The larger flywheel has an annular
		// lens with a dark key in the middle.
		boolean large=pattern==FLYWHEEL;
		for(int i=-2;i<=2;i++) for(int j=-2;j<=2;j++) {
			int reach=Math.abs(i)+Math.abs(j);
			if(reach>(large?3:2)) continue;
			int x=x0+i,y=height+j;
			if(reach==(large?3:2)) {
				c.put(x,y,-124,Blocks.CHISELED_QUARTZ_BLOCK);
				continue;
			}
			c.put(x,y,-124,HEAT);
			c.put(x,y,-123,RUBY);
		}
		if(large) {
			c.put(x0,height,-123,BRASS);
			c.put(x0,height,-122,BOLT);
		}
	}

	private static void governor(KingdomCanvas c,int s) {
		// The return drum is offset from the final pinion. Two chains carry
		// a counterweight between the rails of the lower guide cage.
		c.box(24*s,-20,-139,46*s,-17,-127,CASE);
		c.box(25*s,-18,-126,45*s,-17,-126,RIB);
		c.box(26*s,-16,-134,36*s,-12,-128,SHADOW);
		for(int x=27;x<=35;x++) {
			Block b=x==27||x==35?STEEL:BRASS;
			c.box(x*s,-15,-129,x*s,-12,-126,b);
			c.box(x*s,-14,-125,x*s,-13,-125,x%2==1?GRATE:HEAT);
		}
		for(int x:new int[]{28,34}) c.box(x*s,-11,-126,x*s,-6,-126,Blocks.IRON_CHAIN);
		for(int x:new int[]{38,46}) {
			c.box(x*s,-19,-131,x*s,3,-128,RIB);
			c.box(x*s,-18,-127,x*s,2,-127,STEEL);
			c.put(x*s,-17,-126,BOLT);
		}
		for(int x:new int[]{40,44}) c.box(x*s,-10,-127,x*s,5,-127,Blocks.IRON_CHAIN);
		c.box(39*s,-15,-129,45*s,-10,-126,RIB);
		c.box(40*s,-14,-125,44*s,-11,-125,BRASS);
		c.box(41*s,-14,-124,43*s,-11,-124,GRATE);
		c.box(42*s,-13,-125,42*s,-12,-125,HEAT);
		c.box(25*s,-19,-130,45*s,-19,-124,SHADOW);
		for(int x=26;x<=44;x+=2) c.put(x*s,-19,-124,BRASS);
	}
}
