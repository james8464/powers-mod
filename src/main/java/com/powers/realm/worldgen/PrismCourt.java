package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LILY_PAD;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.POPPY;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_PILLAR;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ;
import static net.minecraft.world.level.block.Blocks.SMOOTH_QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The seven ferries meet in an open, terraced garden. The undecorated eighth road leads home. */
final class PrismCourt {
	private static final Block[] BAND = {CONCRETE.red(), CONCRETE.orange(), CONCRETE.yellow(),
			CONCRETE.lime(), CONCRETE.lightBlue(), CONCRETE.blue(), CONCRETE.purple(), QUARTZ_BRICKS};
	private static final Block[] LENS = {STAINED_GLASS.red(), STAINED_GLASS.orange(), STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(), STAINED_GLASS.lightBlue(), STAINED_GLASS.blue(), STAINED_GLASS.purple(), GLASS};

	private PrismCourt() {}

	static void paint(KingdomCanvas c) {
		for (int x=c.minX; x<c.minX+16; x++) for (int z=c.minZ; z<c.minZ+16; z++) {
			double rad = Math.hypot(x,z);
			if (rad > 79) continue;
			int radius = (int)Math.round(rad);
			int arc = Math.floorMod((int)Math.round(Math.atan2(x,-z)*4/Math.PI), 8);
			int hue = arc == 4 ? 7 : arc < 4 ? arc : arc-1;
			double cross = Math.min(Math.min(Math.abs(x),Math.abs(z)),Math.abs(Math.abs(x)-Math.abs(z))*.7071);
			int lane = (int)Math.round(cross);
			int seed = RealmLandscape.hash(x,z);
			if (radius < 10) {
				c.put(x,0,z,radius == 9 ? POLISHED_BLACKSTONE : radius == 8 ? GOLD_BLOCK : SEA_LANTERN);
				c.put(x,1,z,radius >= 8 ? SMOOTH_QUARTZ_SLAB : WATER);
				if (radius == 7) c.put(x,1,z,BAND[hue]);
			} else if (radius <= 22 || lane <= 6 && radius <= 63 || Math.abs(radius-43) <= 3) {
				Block tile = seed%7 == 0 ? POLISHED_DIORITE : SMOOTH_QUARTZ;
				if (radius == 21 || radius == 13 || lane == 5) tile = POLISHED_BLACKSTONE;
				if (lane == 4 || radius == 20 || lane == 0 && radius > 22) tile = BAND[hue];
				if (lane==0 && radius%6==0 || lane==5 && radius%8==0) tile = SEA_LANTERN;
				c.put(x,0,z,tile);
			} else if (radius <= 39) {
				if (radius == 39 || radius == 23 || lane == 7) c.put(x,1,z,QUARTZ_SLAB);
				else if (radius >= 28 && radius <= 34) {
					c.put(x,-1,z,PRISMARINE_BRICKS);
					c.put(x,0,z,WATER);
					if (seed%17==0) c.put(x,1,z,LILY_PAD);
				} else if (seed%3==0) c.put(x,1,z,seed%2==0 ? POPPY : OXEYE_DAISY);
			} else if (radius >= 59 && radius <= 63 && lane > 7) {
				c.box(x,1,z,x,64-radius,z,STONE_BRICKS);
				c.put(x,65-radius,z,MOSS_BLOCK);
			} else if (seed%8==1 && lane>8) c.put(x,1,z,SHORT_GRASS);
		}
		gardens(c);
		c.put(0,0,16,LODESTONE);
		for (var k : ColourKingdom.ALL) {
			int dx=Integer.signum(k.gateX()), dz=Integer.signum(k.gateZ());
			gate(c,k.gateX(),k.gateZ(),dx,dz,BAND[k.ordinal()],LENS[k.ordinal()]);
		}
		gate(c,0,52,0,1,BAND[7],LENS[7]);
		if (c.near(-20,-20,20,20)) prism(c);
		for (int i=0;i<8;i++) {
			double angle = (i+.5)*Math.PI/4;
			int x = (int)Math.round(Math.cos(angle)*35), z = (int)Math.round(Math.sin(angle)*35);
			if (!c.near(x-3,z-3,x+3,z+3)) continue;
			for (int y=0;y<=13;y++) {
				int width = y<2 ? 3 : y==2 || y==11 ? 2 : 1;
				c.box(x-width,y,z-width,x+width,y,z+width,y==12 ? SEA_LANTERN : QUARTZ_PILLAR);
			}
			c.box(x,14,z,x,18,z,GOLD_BLOCK);
			c.put(x,19,z,END_ROD);
		}
	}

	private static void gardens(KingdomCanvas c) {
		// Low orchard galleries between gates frame long views without blocking the roads.
		for (int n=0;n<8;n++) {
			double axis = (n+.5)*Math.PI/4;
			for (int station=-2;station<=2;station++) {
				double angle=axis+station*.103;
				int x=(int)Math.round(Math.cos(angle)*55),z=(int)Math.round(Math.sin(angle)*55);
				if (!c.near(x-4,z-4,x+4,z+4)) continue;
				boolean flower = station==0 || n%3==1;
				Block leaves = flower ? Blocks.CHERRY_LEAVES : Blocks.AZALEA_LEAVES;
				int y = 10-Math.abs(station)*2;
				for (int h=-2;h<=1;h++) {
					int r=h==1 ? 2 : h==-2 ? 3 : 4;
					c.box(x-r,y+h,z-r+2,x+r,y+h,z+r-2,leaves);
					c.box(x-r+2,y+h,z-r,x+r-2,y+h,z+r,leaves);
					c.box(x-r+1,y+h,z-r+1,x+r-1,y+h,z+r-1,leaves);
				}
				c.box(x,1,z,x,y,z,flower ? Blocks.CHERRY_LOG : Blocks.OAK_LOG);
				if (station%2==0) {
					c.box(x-2,1,z-2,x+2,1,z+2,STONE_BRICKS);
					c.box(x-1,1,z-1,x+1,1,z+1,Blocks.MOSS_BLOCK);
					for (int i : new int[]{-1,1}) for (int j : new int[]{-1,1})
						c.put(x+i,2,z+j,Blocks.FLOWERING_AZALEA);
				}
			}
			int sx=(int)Math.round(Math.cos(axis)*26),sz=(int)Math.round(Math.sin(axis)*26);
			if (!c.near(sx-2,sz-2,sx+2,sz+2)) continue;
			c.box(sx-1,1,sz-1,sx+1,1,sz+1,POLISHED_BLACKSTONE);
			c.box(sx,2,sz,sx,3,sz,QUARTZ_PILLAR);
			c.put(sx,4,sz,SEA_LANTERN);
			c.put(sx,5,sz,Blocks.CUT_COPPER.waxed().weathered());
		}
	}

	private static void prism(KingdomCanvas c) {
		// Suspended, faceted lens and seven bands of light falling into the basin.
		for (int y=0;y<35;y++) {
			int r = y < 7 ? 1 : y < 20 ? (y-6)/2 : (35-y)/2;
			for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
				int d = Math.abs(x)+Math.abs(z);
				if (d>r) continue;
				Block b = d==0 ? SEA_LANTERN : d==r && (x==0 || z==0) ? GOLD_BLOCK : LENS[Math.floorMod(y/2,7)];
				c.put(x,y,z,b);
			}
		}
		for (int i=0;i<7;i++) for (int step=0;step<49;step++) {
			double t=step/48.0, angle=i*Math.TAU/7+t*2.2;
			double radius=4+10*Math.sin(Math.PI*t);
			int x=(int)Math.round(Math.sin(angle)*radius), z=(int)Math.round(Math.cos(angle)*radius);
			int y=2+(int)Math.round(t*35);
			c.put(x,y,z, step%12==0 ? SEA_LANTERN : LENS[i]);
			c.put(x,y+1,z,LENS[i]);
		}
	}

	static void gate(KingdomCanvas c,int x,int z,int dx,int dz,Block colour,Block lens) {
		if (!c.near(x-13,z-13,x+13,z+13)) return;
		// Seven clear blocks across the threshold. Keep this plane open for passage and sight.
		for (int u=-9;u<=9;u++) {
			int a=Math.abs(u), px=x+u*dz, pz=z-u*dx;
			int top=16-Math.max(0,a-1) - Math.max(0,a-4);
			for (int v=-2;v<=2;v++) {
				int i=px+v*dx, j=pz+v*dz;
				int base=a<5 ? top-3 : 1;
				for (int y=base;y<=top;y++) {
					Block block = Math.abs(v)==2 ? (a==6 || y==top ? colour : QUARTZ_BRICKS)
							: a==5 || y==base ? GOLD_BLOCK : POLISHED_BLACKSTONE;
					if (a>=7 && a<9 && y>3 && y<top-1) block = v==0 ? SEA_LANTERN : lens;
					if (a>7 && y>2 && Math.abs(v)>1) continue;
					c.put(i,y,j,block);
					if (dx*dz!=0) c.put(i+dx,y,j,block);
				}
			}
			if (a==6) {
				c.box(px-1,top,pz-1,px+1,top+4,pz+1,colour);
				c.put(px,top+5,pz,SEA_LANTERN);
				c.put(px,top+6,pz,END_ROD);
			}
		}
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int d=i*i+j*j;
			if (d<=25) c.put(x+i,0,z+j,d==0 ? LODESTONE : d>=16 ? colour : d<=4 ? SEA_LANTERN : QUARTZ_BRICKS);
		}
		// Recess the crest above the walking plane. Even the diagonal gates have a full open doorway.
		for (int u=-4;u<=4;u++) {
			int i=x+u*dz, j=z-u*dx;
			for (int y=5;y<14;y++) {
				int d=Math.abs(u)+Math.abs(y-9);
				if (d==3 || d==2 || d==0) {
					Block b=d==0 ? SEA_LANTERN : d==3 ? colour : lens;
					c.put(i,y,j,b);
					if (dx*dz!=0) c.put(i+dx,y,j,b);
				}
			}
		}
		for (int side : new int[]{-1,1}) {
			int i=x+side*7*dz-3*dx,j=z-side*7*dx-3*dz;
			c.box(i-1,1,j-1,i+1,2,j+1,POLISHED_BLACKSTONE);
			c.box(i,3,j,i,7,j,QUARTZ_PILLAR);
			c.put(i,4,j,GOLD_BLOCK);
			c.put(i,8,j,SEA_LANTERN);
			c.put(i,9,j,colour);
			c.put(i,10,j,END_ROD);
			for (int u=2;u<5;u++) {
				int ax=x+side*u*dz-dx,az=z-side*u*dx-dz;
				c.box(ax,12-u,az,ax,14-u,az,lens);
			}
		}
		c.box(x-1,16,z-1,x+1,18,z+1,lens);
		c.put(x,17,z,SEA_LANTERN);
		c.put(x,19,z,GOLD_BLOCK);
	}
}
