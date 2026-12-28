package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;

/** Coppercross's west clock. Two dials face the streets. Open louvres behind the dials
 * light the ladder shaft, which runs from the guard room to the bell ringer's gallery. */
final class CopperCampanile extends CastleStone {
	private static final int X=-65, Z=50;
	private static final Block IVORY=Blocks.QUARTZ_BRICKS;
	private static final Block INLAY=Blocks.CHISELED_QUARTZ_BLOCK;
	private static final Block OCHRE=Blocks.DYED_TERRACOTTA.orange();
	private static final Block GOLD=Blocks.GOLD_BLOCK;
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block FRESH=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block PATINA=Blocks.CUT_COPPER.waxed().oxidized();
	private static final Block SHADOW=Blocks.DARK_PRISMARINE;
	// Projecting drip edge, shallow drum, swelling dome and taper under the lantern.
	private static final int[] DOME={13,14,13,11,11,10,10,11,11,11,11,11,10,10,9,9,8,8,7,6,5,4,3};

	private CopperCampanile(KingdomCanvas c) { super(c); }

	static void paint(KingdomCanvas c) {
		if (!c.near(X-16,Z-16,X+16,Z+16)) return;
		new CopperCampanile(c).build();
	}

	@Override void build() {
		// The plinth is octagonal so the original four lanterns remain freestanding.
		for (int y=30;y<=33;y++) course(X,y,Z,9,14-(y-30),y==31 ? FRESH : IVORY);
		for (int turn=0;turn<4;turn++) {
			var face=new KingdomLot(c,X,Z,turn);
			lower(face);
			if (turn==0 || turn==3) dial(face);
			else louvres(face);
		}
		// The return ledge over the adjoining arcade rests on a stepped sandstone knee.
		c.box(X+6,16,Z-14,X+6,19,Z-12,Blocks.CUT_SANDSTONE);
		course(X,56,Z,0,12,IVORY);
		course(X,57,Z,0,13,JADE);
		course(X,58,Z,0,14,INLAY);
		course(X,59,Z,0,15,SHADOW);
		course(X,60,Z,0,15,Blocks.SMOOTH_QUARTZ);
		course(X,61,Z,15,15,FRESH);
		for (int i=0;i<32;i++) {
			int x=X+point(15,i), z=Z+point(15,i+8);
			c.put(x,61,z,FRESH);
			c.put(x,62,z,i%4==0 ? c.lamp : IVORY);
			if (i%4==0) c.put(x,63,z,Blocks.QUARTZ_SLAB);
		}
		for (int turn=0;turn<4;turn++) belfry(new KingdomLot(c,X,Z,turn));
		bell();
		dome();
		access();
	}

	private static int point(int r,int i) {
		return (int)Math.round(r*Math.sin(i*Math.PI/16));
	}

	private void lower(KingdomLot face) {
		if (!face.near(-11,5,11,15)) return;
		face.box(-8,32,9,8,56,10,IVORY);
		face.box(-7,34,11,7,35,11,Blocks.CUT_SANDSTONE);
		face.box(-7,54,11,7,55,11,FRESH);
		face.box(-7,36,10,7,53,10,OCHRE);
		for (int s : SIDES) {
			int x=8*s;
			face.box(x-s,32,7,x+s,57,11,Blocks.QUARTZ_PILLAR);
			face.box(x,33,12,x,55,12,FRESH);
			face.box(x,31,6,x+2*s,57,8,IVORY);
			for (int y : new int[]{34,37,51,55}) {
				face.box(x-s,y,9,x+s,y,12,INLAY);
				face.put(x,y,13,y==37 || y==51 ? GOLD : c.lamp);
				face.box(x,y,7,x+3*s,y,9,Blocks.CUT_SANDSTONE);
			}
			face.box(x,39,12,x,49,12,Blocks.CHISELED_RED_SANDSTONE);
			face.box(x,40,13,x,48,13,Blocks.QUARTZ_PILLAR);
			face.put(x,44,13,c.lamp);
			// Load-bearing brackets step out to meet the overhang of the gallery.
			for (int i=0;i<4;i++) {
				face.box((4+i)*s,53+i,11,(4+i)*s,58,13,Blocks.CUT_SANDSTONE);
				face.put((4+i)*s,54+i,13,SHADOW);
			}
		}
		for (int i=-6;i<=6;i+=3) {
			face.box(i,56,10,i,58,14,INLAY);
			face.put(i,58,14,JADE);
			face.put(i,56,13,c.lamp);
		}
		face.box(-3,30,8,3,34,13,Blocks.AIR);
		for (int s : SIDES) {
			face.box(3*s,30,10,3*s,34,13,Blocks.CUT_SANDSTONE);
			face.put(2*s,34,13,Blocks.CHISELED_RED_SANDSTONE);
		}
	}

	private void dial(KingdomLot face) {
		if (!face.near(-8,8,8,14)) return;
		for (int i=-8;i<=8;i++) for (int h=-8;h<=8;h++) {
			int d=i*i+h*h;
			if (d>72) continue;
			int y=45+h;
			Block b=d<3 ? GOLD : d<34 ? PALE : d<43 ? GOLD : d<55 ? FRESH : SHADOW;
			face.box(i,y,10,i,y,d>42 ? 12 : 11,b);
			if (d>=55) face.put(i,y,13,JADE);
			if (d>31 && d<48 && (i==0 || h==0)) face.box(i,y,12,i,y,13,c.lamp);
		}
		for (int i=0;i<12;i++) {
			int x=(int)Math.round(5*Math.sin(i*Math.PI/6));
			int y=(int)Math.round(5*Math.cos(i*Math.PI/6));
			face.put(x,45+y,12,i%3==0 ? SHADOW : OCHRE);
		}
		// Both dials show the same time. The counterweight is visible through the back.
		face.line(0,45,12,2,48,12,SHADOW);
		face.line(0,45,12,-3,46,12,SHADOW);
		face.put(1,45,12,SHADOW);
		face.put(-1,46,12,SHADOW);
		face.put(0,45,13,GOLD);
	}

	private void louvres(KingdomLot face) {
		if (!face.near(-7,8,7,14)) return;
		for (int s : SIDES) for (int i=1;i<=5;i++) {
			int x=i*s, top=52-Math.abs(i-3)*2;
			face.box(x,37,9,x,top,11,Blocks.AIR);
			face.box(x,top+1,9,x,top+2,12,FRESH);
			face.put(x,top+2,13,INLAY);
			for (int y=38;y<top;y+=2) {
				face.stair(x,y,11,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
				face.put(x,y,10,BRONZE);
				if (i==1 || i==5 || i==3) face.put(x,y-1,10,SHADOW);
			}
			face.box(x,36,11,x,36,13,SHADOW);
		}
		face.box(0,36,11,0,53,12,Blocks.QUARTZ_PILLAR);
	}

	private void belfry(KingdomLot face) {
		if (!face.near(-11,5,11,13)) return;
		for (int s : SIDES) {
			int u=7*s;
			face.box(u-2,61,6,u+2,63,11,INLAY);
			face.box(u-1,64,7,u+1,83,10,Blocks.QUARTZ_PILLAR);
			face.box(u,64,10,u,80,10,FRESH);
			face.box(u,64,11,u,77,11,OCHRE);
			for (int y : new int[]{64,77,80}) {
				face.box(u-2,y,6,u+2,y,11,Blocks.CUT_SANDSTONE);
				face.put(u,y,11,c.lamp);
			}
			face.box(u,82,10,u,86,10,INLAY);
			face.put(u,87,10,GOLD);
			face.put(u,88,10,Blocks.END_ROD);
		}
		for (int u=-6;u<=6;u++) {
			int h=75+chord(6,u);
			face.box(u,h,7,u,84,10,IVORY);
			face.box(u,h-1,7,u,h-1,10,FRESH);
			face.put(u,h,11,INLAY);
			if (u%3==0) {
				face.box(u,82,10,u,84,12,SHADOW);
				face.put(u,82,12,c.lamp);
			}
		}
	}

	private void bell() {
		if (!c.near(X-9,Z-9,X+9,Z+9)) return;
		c.box(X-8,78,Z-1,X+8,80,Z+1,OAK);
		c.box(X-1,78,Z-8,X+1,80,Z+8,OAK);
		for (int s : SIDES) c.box(X+2*s,75,Z,X+2*s,79,Z,Blocks.IRON_CHAIN);
		c.box(X-2,75,Z,X+2,76,Z,SHADOW);
		for (int j=0;j<=7;j++) {
			int r=j==0 ? 5 : j==1 ? 4 : j>=6 ? 2 : 3;
			course(X,67+j,Z,j>5 ? 0 : r-1,r,j==0 || j==5 ? GOLD : BRONZE);
		}
		c.box(X,66,Z,X,74,Z,Blocks.IRON_CHAIN);
		c.box(X-1,65,Z-1,X+1,66,Z+1,Blocks.RAW_GOLD_BLOCK);
		c.put(X,64,Z,c.lamp);
		c.box(X-5,62,Z-2,X-5,79,Z-2,Blocks.IRON_CHAIN);
		c.box(X-5,79,Z-2,X-5,79,Z,OAK);
		c.put(X-5,61,Z-2,BRONZE);
	}

	private void dome() {
		if (!c.near(X-15,Z-15,X+15,Z+15)) return;
		course(X,84,Z,0,13,IVORY);
		for (int i=0;i<DOME.length;i++) {
			int r=DOME[i], y=85+i;
			Block stone=i<2 || i==5 ? SHADOW : i==4 ? FRESH : i>=15 ? JADE : PATINA;
			course(X,y,Z,r-2,r,stone);
			for (int turn=0;turn<32;turn+=4) {
				int x=X+point(r,turn), z=Z+point(r,turn+8);
				c.put(x,y,z,i==5 ? c.lamp : FRESH);
				int u=X+point(r+1,turn), v=Z+point(r+1,turn+8);
				if (x!=u && z!=v) c.put(x,y,v,FRESH);
				c.put(u,y,v,i%6==0 ? GOLD : JADE);
			}
		}
		course(X,108,Z,0,4,FRESH);
		course(X,109,Z,0,4,INLAY);
		for (int s : SIDES) {
			c.box(X+s*3,110,Z,X+s*3,116,Z,Blocks.QUARTZ_PILLAR);
			c.box(X,110,Z+s*3,X,116,Z+s*3,Blocks.QUARTZ_PILLAR);
		}
		c.box(X-1,110,Z-1,X+1,115,Z+1,c.lamp);
		for (int j=0;j<=7;j++) {
			int r=5-(j+1)/2;
			course(X,117+j,Z,0,r,j==0 || j==6 ? GOLD : j<4 ? JADE : SHADOW);
		}
		c.box(X,125,Z,X,130,Z,BRONZE);
		c.put(X,131,Z,c.lamp);
		c.put(X,132,Z,Blocks.END_ROD);
	}

	private void access() {
		if (!c.near(X-4,Z-9,X+4,Z+8)) return;
		c.box(X,30,Z-8,X,60,Z-8,OAK);
		var rung=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
		for (int y=30;y<=60;y++) c.state(X,y,Z-7,rung);
		c.box(X-1,61,Z-8,X+1,63,Z-6,Blocks.AIR);
		c.box(X-1,61,Z-8,X+1,61,Z-8,FRESH);
		c.put(X,62,Z-8,Blocks.LANTERN);
		// A floor winch, twin weights and the daylight gap at the foot of the clock.
		for (int s : SIDES) {
			int x=X+3*s;
			c.box(x,34+s*3,Z+2,x,54,Z+2,Blocks.IRON_CHAIN);
			c.box(x-1,31+s*2,Z+1,x+1,34+s*2,Z+3,BRONZE);
			c.box(x,55,Z+2,X,55,Z+2,OAK);
		}
		c.box(X-2,30,Z+5,X+2,30,Z+5,OAK);
		new KingdomLot(c,X,Z,0).workstation(0,31,5,Blocks.GRINDSTONE);
	}
}
