package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Four stations of the old pilots, built round the original meridian
 * posts. Each stands between the open inner circuit and the outer windows. */
final class SeaObservatory {
	private static final int[] SIDES={-1,1};
	private static final Block LEAD=Blocks.POLISHED_BLACKSTONE;
	private static final Block DEEP=Blocks.DARK_PRISMARINE;
	private static final Block BONE=Blocks.SMOOTH_QUARTZ;
	private static final Block CHALK=Blocks.POLISHED_CALCITE;
	private static final Block CUT=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block GREEN=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().weathered();
	private static final Block RUSSET=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block DIAL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block BRONZE=Blocks.CUT_COPPER_STAIRS.waxed().exposed();
	private static final Block EDGE=Blocks.CUT_COPPER_SLAB.waxed().exposed();
	private static final Block FRAME=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block LIGHT=Blocks.SEA_LANTERN;
	private static final Block BLUE=Blocks.STAINED_GLASS.lightBlue();
	private static final Block AMBER=Blocks.OCHRE_FROGLIGHT;

	private SeaObservatory() {}

	// The pilots used the marks along the inner walk to count out a turn.
	// A pair of nested rhombi frames each landing, including the stair end.
	static Block paving(int x,int z,int r,Block stone) {
		if (r<=34 || r>=51) return stone;
		int arc=Math.min(Math.min(x,z),(int)Math.round(Math.abs(x-z)*.70710678));
		if (r<39) {
			if (arc==0 && r<=37) return r==36?DIAL:DEEP;
			if (arc==7 && r==36) return CUT;
			if (arc==7 && r==37 || arc==13 && r==36) return SEAL;
			if (r==37 && arc>=11 && arc<=13) return arc==12?DEEP:GREEN;
			if (arc==12 && r==38) return CUT;
			return stone;
		}
		int mark=Math.abs(arc-10)+Math.abs(r-44);
		if (mark==0) return LIGHT;
		if (mark==1) return SEAL;
		if (mark==2) return DEEP;
		if (mark==3) return BONE;
		if (mark==4) return GREEN;
		if (mark==5) return arc==10?DIAL:DEEP;
		if (arc==0 && r==50) return LIGHT;
		if (arc==1 && r>=47) return GREEN;
		return stone;
	}

	static void paint(KingdomCanvas c) {
		aisle(c);
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn).at(0,44,0);
			if (!p.near(-11,-7,11,5)) continue;
			vault(p);
			inlay(p);
			switch (turn) {
				case 0 -> armillary(p);
				case 1 -> telescope(p);
				case 2 -> chart(p);
				case 3 -> tides(p);
			}
		}
	}

	// Shallow coffers continue into the low diagonal bays. Keep the
	// anchor stones above the little columns and the outer eave intact.
	private static void aisle(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int u=Math.min(Math.abs(x),Math.abs(z)),v=Math.max(Math.abs(x),Math.abs(z));
			if (u<=11 || Math.abs(u-17)<=3 && Math.abs(v-40)<=3 || u>=30 && v<=32) continue;
			int r=(int)Math.round(Math.hypot(x,z));
			if (r<40 || r>47) continue;
			int y=129+Math.min(3,Math.min(r-39,48-r));
			int a=v-u;
			c.box(x,129,z,x,y-1,z,Blocks.AIR);
			c.put(x,y,z,a==0?DIAL:a==3?BONE:r==43 || r==44?GREEN:DEEP);
			if (a==3) c.put(x,y-1,z,r==42 || r==45?LIGHT:CUT);
		}
	}

	// Raise the roof above each instrument into a ribbed pocket in the
	// existing shell. The vault opens inward to the hanging green lantern.
	private static final int[] HEAD={138,138,138,137,137,136,135,134,133,132,131,130};

	private static void vault(KingdomLot p) {
		for (int u=-11;u<=11;u++) for (int v=-7;v<=5;v++) {
			int r=(int)Math.round(Math.hypot(u,v+44));
			if (r<38 || r>=50) continue;
			int a=Math.abs(u);
			boolean rib=v==-4 || v==3;
			int height=Math.max(129,HEAD[a]-Math.max(0,v-3)-Math.max(0,v-4)-(rib?1:0));
			if (r==38) height=Math.max(height,132);
			int lens=a+Math.abs(v);
			if (height>129) p.box(u,129,v,u,height-1,v,Blocks.AIR);
			Block tile=rib?BONE:a==7?GREEN:DEEP;
			if (lens<=1) tile=LIGHT;
			else if (lens==2) tile=RUSSET;
			else if (lens==3) tile=SEAL;
			else if (a==0) tile=GREEN;
			p.put(u,height,v,tile);
			if (rib && a>=4) p.put(u,height-1,v,a==8?LIGHT:CUT);
		}
		// A bracketed lamp hangs on either side of the opening. Alternate
		// warm and cool faces make the entrance legible from the stairs.
		for (int side:SIDES) {
			var f=p.at(8*side,-4,0);
			f.put(0,130,0,SEAL);
			f.put(0,129,0,AMBER);
			f.put(0,128,0,EDGE);
			f.corbel(side,129,0,BRONZE,side>0?Direction.WEST:Direction.EAST);
		}
	}

	private static void inlay(KingdomLot p) {
		for (int u=-6;u<=6;u++) for (int v=-5;v<=5;v++) {
			int a=Math.abs(u),b=Math.abs(v),d=a+b;
			if (d>7) continue;
			Block tile=CHALK;
			if (a==b && a<4) tile=a==3?DIAL:GREEN;
			else if (a==0 || b==0) tile=d==4?LIGHT:DEEP;
			else if (d==6) tile=DEEP;
			else if (d==5 || a==1 && b<=3) tile=RUSSET;
			else if (d==7) tile=CUT;
			p.put(u,124,v,tile);
		}
	}

	// South. An open globe with a vertical brass meridian and a second
	// band crossing it at the equator. Sight along the two low gold pins.
	private static void armillary(KingdomLot p) {
		for (int s:SIDES) {
			p.box(s,125,-1,s,126,1,DEEP);
			p.box(s,127,0,s,128,0,RUSSET);
			p.put(s,126,0,DIAL);
			p.stair(2*s,125,0,BRONZE,s>0?Direction.WEST:Direction.EAST);
			p.put(5*s,125,0,SEAL);
			p.put(5*s,126,0,EDGE);
			p.box(0,131,4*s,0,133,4*s,RUSSET);
			p.put(0,132,4*s,DIAL);
			for (int sign:SIDES) {
				p.box(0,132+4*sign,0,0,132+4*sign,s,RUSSET);
				p.box(0,132+3*sign,2*s,0,132+4*sign,2*s,RUSSET);
				p.box(0,132+2*sign,3*s,0,132+3*sign,3*s,DIAL);
				p.put(0,132+2*sign,4*s,RUSSET);
				p.box(3*s,131,2*sign,2*s,131,2*sign,SEAL);
				p.box(2*s,131,3*sign,s,131,3*sign,FRAME);
			}
			p.box(3*s,131,-1,3*s,131,1,FRAME);
			p.put(3*s,131,0,s<0?AMBER:SEAL);
			p.put(0,131,3*s,GREEN);
		}
		p.box(0,129,0,0,135,0,Blocks.IRON_CHAIN);
		p.box(-1,131,0,1,133,0,BLUE);
		p.box(0,131,-1,0,133,1,BLUE);
		p.put(0,130,0,Blocks.STAINED_GLASS.cyan());
		p.put(0,134,0,BLUE);
		p.put(0,132,0,LIGHT);
		p.put(0,136,0,DIAL);
	}

	// West. The larger objective bell looks out over the water. The
	// smaller eye end and the compass stone are beside the inside walk.
	private static void telescope(KingdomLot p) {
		for (int s:SIDES) {
			p.box(2*s,125,0,2*s,128,0,DEEP);
			p.put(2*s,128,0,DIAL);
			p.put(2*s,129,0,EDGE);
			p.stair(2*s,125,1,BRONZE,Direction.NORTH);
			p.stair(2*s,125,-1,BRONZE,Direction.SOUTH);
			p.corbel(s,127,0,BRONZE,s>0?Direction.EAST:Direction.WEST);
		}
		p.stair(0,125,-4,BRONZE,Direction.SOUTH);
		p.put(0,125,-3,DEEP);
		p.put(0,128,-3,Blocks.TINTED_GLASS);
		p.put(0,128,-2,LEAD);
		for (int v=-1;v<=4;v++) {
			int h=v<=1?128:127;
			boolean collar=v==0 || v==3;
			Block metal=collar?RUSSET:DEEP;
			p.box(-1,h,v,1,h,v,metal);
			p.box(0,h-1,v,0,h+1,v,metal);
			if (collar) {
				p.put(0,h+1,v,DIAL);
				for (int s:SIDES) {
					p.put(s,h-1,v,RUSSET);
					p.put(s,h+1,v,RUSSET);
				}
			}
		}
		p.box(-1,127,5,1,127,5,RUSSET);
		p.box(0,126,5,0,128,5,RUSSET);
		p.put(0,127,5,BLUE);
		p.put(0,127,4,LIGHT);
		p.put(3,125,-3,Blocks.LODESTONE);
		p.put(3,124,-3,DIAL);
	}

	// North. A relief chart, the four reefs in their actual bearings and
	// the little green silhouette of this very tower at the centre.
	private static void chart(KingdomLot p) {
		for (int u=-5;u<=5;u++) for (int v=-3;v<=3;v++) {
			int a=Math.abs(u),b=Math.abs(v);
			if (a+b>=8 || a+b==0) continue;
			boolean rim=a==5 || b==3;
			Block sea=a==4 || b==2?GREEN:DEEP;
			if (a+b==1) sea=BONE;
			p.put(u,125,v,rim?RUSSET:sea);
		}
		for (int u=-1;u<=1;u++) p.stair(u,125,-4,BRONZE,Direction.SOUTH);
		for (int s:SIDES) {
			p.put(s*5,125,0,Blocks.CARTOGRAPHY_TABLE);
			p.box(s,126,0,s,127,0,Blocks.PURPUR_PILLAR);
			p.put(s,128,0,DEEP);
			p.put(0,128,s,DEEP);
			p.put(s,129,0,Blocks.DARK_PRISMARINE_SLAB);
			p.put(0,129,s,Blocks.DARK_PRISMARINE_SLAB);
		}
		p.put(0,129,0,GREEN);
		p.put(0,130,0,Blocks.SMOOTH_QUARTZ_SLAB);
		p.put(-3,126,-2,Blocks.CONCRETE_SLAB.pink());
		p.put(3,126,-2,Blocks.CONCRETE_SLAB.magenta());
		p.put(3,126,2,Blocks.CONCRETE_SLAB.lightBlue());
		p.put(-3,126,2,Blocks.CONCRETE_SLAB.yellow());
		p.put(0,126,-3,Blocks.CONCRETE_SLAB.pink());
		p.put(1,126,-3,Blocks.BLACKSTONE_SLAB);
	}

	// East. The gauges preserve two different water marks. Each water
	// column is capped, floored and enclosed on all four sides in glass.
	private static void tides(KingdomLot p) {
		p.box(-4,133,0,4,133,0,GREEN);
		p.box(0,129,0,0,132,0,Blocks.IRON_CHAIN);
		p.put(0,132,0,DIAL);
		for (int s:SIDES) {
			var jar=p.at(3*s,0,0);
			int water=s<0?128:131;
			jar.box(-1,125,-1,1,125,1,DEEP);
			jar.put(0,125,0,LIGHT);
			jar.box(-1,132,-1,1,132,1,RUSSET);
			jar.put(0,132,0,LIGHT);
			for (int i=0;i<4;i++) {
				var side=jar.at(0,0,i);
				side.box(0,126,1,0,131,1,Blocks.GLASS);
				side.box(1,126,1,1,131,1,GREEN);
				side.put(1,water,1,DIAL);
				side.put(1,132,1,SEAL);
			}
			jar.box(0,126,0,0,water,0,Blocks.WATER);
			jar.put(0,133,0,SEAL);
			jar.put(0,134,0,EDGE);
			jar.put(0,water,-2,EDGE);
			jar.put(0,water,2,EDGE);
			jar.stair(0,125,-2,BRONZE,Direction.SOUTH);
			jar.stair(0,125,2,BRONZE,Direction.NORTH);
		}
	}
}
