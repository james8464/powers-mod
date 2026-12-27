package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Winter entrance to the cartographers' keep. The navigators' star hangs between
 * two leaning blade-like piers, with a transverse walk inside the vaulted gate. */
final class NightglassGate extends CastleStone {
	private static final Block BASALT=Blocks.POLISHED_BASALT, PIER=Blocks.TUFF_BRICKS;
	private static final Block SILVER=Blocks.POLISHED_ANDESITE, PALE_EDGE=Blocks.CALCITE;
	private static final Block INK=Blocks.DEEPSLATE_TILES, SHALE=Blocks.DEEPSLATE_BRICKS;
	private static final Block SHADOW=Blocks.POLISHED_BLACKSTONE_BRICKS, SNOW=Blocks.SNOW;
	private static final Block INDIGO=Blocks.DYED_TERRACOTTA.blue(), GLASS=Blocks.STAINED_GLASS.blue();
	private static final Block ICE=Blocks.STAINED_GLASS.lightBlue(), LAMP=Blocks.SEA_LANTERN;

	NightglassGate(KingdomCanvas c) { super(c); }

	@Override void build() {
		vault();
		star();
		for (int s : SIDES) {
			fin(s);
			roof(s);
			sentinel(s);
			beacon(s);
			colours(s);
		}
	}

	private void vault() {
		if (!c.near(-28,19,28,48)) return;
		// The outer and inner parabolas use different centres. Their reveals deepen near ground level.
		for (int x=-26;x<=26;x++) {
			int d=Math.abs(x);
			int y=70-Math.max(0,d-5)*3/2;
			int spring=d<9 ? 23-d-d*d/13 : 14;
			int front=40-Math.max(0,d-10)/2;
			c.box(x,spring,23,x,y,front,PIER);
			c.box(x,spring,23,x,spring+1,front,SHADOW);
			for (int z=25;z<front;z+=5) {
				c.box(x,spring-1,z,x,spring,z+1,SHALE);
				if (d==4) c.put(x,spring-1,z,LAMP);
			}
			if (d<=12) {
				int tip=29-d-d*d/17;
				c.box(x,tip-2,front,x,tip+2,43,INK);
				c.box(x,tip-1,44,x,tip,44,SILVER);
				c.box(x,tip+1,44,x,tip+2,45,BASALT);
				c.put(x,tip+3,45,SNOW);
				if (d%3==0) c.put(x,tip-2,44,LAMP);
			}
			if (d<=7) {
				if (x%2==0) {
					c.box(x,10,34,x,spring,34,OAK);
					c.put(x,9,34,Blocks.IRON_BARS);
				}
				c.put(x,11,34,OAK);
				c.put(x,14,34,OAK);
			}
			// Raking stone shoulders flow into a short, snow-covered hipped cap.
			for (int z=22;z<=front+2;z++) {
				int r=Math.min(z-22,front+2-z);
				int high=y+Math.min(6,r);
				c.box(x,y-1,z,x,high,z,r<2 ? SHALE : INK);
				if (r==0 || hash(x,z)%7<4) c.put(x,high+1,z,SNOW);
			}
			c.box(x,y-2,front,x,y,front+2,SHALE);
		}
		c.box(-15,10,20,15,10,28,PIER);
		c.box(-15,11,20,15,13,28,Blocks.AIR);
		for (int s : SIDES) {
			c.box(9*s,1,24,12*s,16,40,PIER);
			c.box(9*s,11,20,12*s,13,28,Blocks.AIR);
			for (int z=28;z<=40;z+=6) {
				c.box(8*s,1,z,9*s,13,z+2,SHALE);
				c.box(8*s,2,z+1,8*s,12,z+1,BASALT);
				c.box(7*s,1,z,9*s,3,z+2,SHADOW);
				c.put(7*s,8,z+1,LAMP);
			}
			c.box(9*s,1,40,12*s,17,43,INK);
		}
	}

	/** Layered compass glass. Eight blue backlit facets sit behind the raised white polar rays. */
	private void star() {
		if (!c.near(-15,23,15,48)) return;
		for (int x=-13;x<=13;x++) {
			int d=Math.abs(x), top=68-d*2, foot=31+(13-d)/3;
			c.box(x,foot,40,x,top,42,SHADOW);
			c.box(x,top,40,x,top+2,45,SHALE);
			c.box(x,top+1,46,x,top+2,46,SILVER);
			c.put(x,top+3,46,SNOW);
			if (d>=10) continue;
			int lo=36+d/2, hi=64-2*d;
			c.box(x,lo,23,x,hi,40,Blocks.AIR);
			c.box(x,lo,23,x,hi,23,GLASS);
			for (int y=lo;y<=hi;y++) {
				int j=y-48,v=Math.abs(j);
				int radius=d*d+v*v;
				boolean pole=d*5+v<=13 || v*4+d<=9;
				boolean facet=Math.abs(v-d)<2 && d+v<=12;
				Block pane=pole ? PALE_EDGE : facet ? ICE : radius>54 && radius<79 ? ICE : GLASS;
				c.box(x,y,40,x,y,42,pane);
				if (pole) c.put(x,y,43,d==0 || j==0 ? LAMP:ICE);
				if (d==9 || y==hi || y==lo) c.box(x,y,42,x,y,44,PIER);
				if (facet || radius>54 && radius<79) c.put(x,y,39,LAMP);
			}
		}
		for (int s : SIDES) {
			for (int i=0;i<11;i++) {
				int x=i*s, y=35-i/2;
				c.box(x,y,40,x,y+1,45,INK);
				c.put(x,y+1,46,SILVER);
				c.put(x,y+2,46,SNOW);
				if ((i&1)==1) c.box(x,y-2,42,x,y-1,44,SHALE);
			}
			c.box(4*s,62,42,4*s,72,44,SHALE);
			c.box(4*s,69,43,4*s,73,43,PALE_EDGE);
			c.put(4*s,74,43,Blocks.POLISHED_BLACKSTONE_WALL);
		}
		c.box(-1,67,39,1,78,43,INK);
		c.box(0,72,44,0,80,44,SILVER);
		c.put(0,81,44,LAMP);
		c.put(0,82,44,SNOW);
	}

	private void fin(int s) {
		if (!c.near(s<0 ? -29:7,29,s<0 ? -7:29,56)) return;
		for (int n=0;n<2;n++) {
			int x=s*(13+n*11), z=44-n*6, top=57-12*n;
			// Outward-facing retaining foot below the taper. A thin silver arris catches the light.
			for (int y=1;y<=top;y++) {
				int d=Math.max(0,8-y/3), w=y<8?4:y<21?3:2;
				int edge=z+d-(y>top-12?(y-top+12)/3:0);
				c.box(x-w,y,z-6,x+w,y,edge,y<7 ? SHADOW:SHALE);
				c.box(x-w+1,y,edge,x+w-1,y,edge+1,BASALT);
				c.put(x,y,edge+2,y<7 ? SHADOW : y<17 ? PIER:SILVER);
				if (y==7 || y==20 || y==top-12) {
					c.box(x-w-1,y,edge-1,x+w+1,y,edge+2,PIER);
					c.box(x-w-1,y+1,edge+2,x+w+1,y+1,edge+2,SNOW);
				}
			}
			int peak=top+9;
			for (int k=0;k<10;k++) {
				int w=k<4 ? 2:k<8?1:0;
				c.box(x-w,top+k,z-5-w,x+w,top+k,z-5+w,k==1 ? SILVER:INK);
			}
			c.put(x,peak+1,z-5,LAMP);
			c.put(x,peak+2,z-5,SNOW);
		}
		for (int i=0;i<=10;i++) {
			int y=12+i+i*i/7;
			c.box(16*s,y,51-i,17*s,y+3,51-i,PIER);
			c.put(16*s,y+4,51-i,SNOW);
		}
		c.box(15*s,1,49,18*s,13,52,SHALE);
		c.box(16*s,8,53,17*s,11,53,LAMP);
		c.box(15*s,12,53,18*s,12,54,INK);
		c.box(15*s,7,53,18*s,7,54,INK);
	}

	private void colours(int s) {
		int x=19*s;
		// Just two long pennants. A pale woven edge follows each fold.
		c.box(x-4,41,36,x+4,42,40,OAK);
		for (int i=-3;i<=3;i++) {
			int z=40+(i>0?1:0), tip=12+Math.abs(i)*2;
			c.box(x+i,tip,z,x+i,40,z+1,Math.abs(i)==3?INDIGO:Blocks.WOOL.blue());
			c.put(x+i,tip+1,z+1,Blocks.WOOL.lightGray());
			for (int j=-5;j<=5;j++) if (Math.abs(i)*2+Math.abs(j)<=5)
				c.put(x+i,30+j,z+1,i==0 || j==0 ? Blocks.WOOL.white():Blocks.WOOL.lightBlue());
		}
	}

	private void roof(int s) {
		if (!c.near(s<0?-46:25,20,s<0?-25:46,38)) return;
		for (int i=25;i<=46;i++) for (int z=20;z<=37;z++) {
			int inset=Math.min(46-i,Math.min(z-20,37-z));
			int y=27+Math.max(0,inset)+Math.max(0,35-i);
			Block slate=inset<=1 ? SHALE : inset==5 ? INDIGO : INK;
			c.box(i*s,25,z,i*s,y,z,slate);
			if (inset<=2 || hash(i,z)%9<3) c.put(i*s,y+1,z,SNOW);
		}
		for (int i=29;i<=44;i+=3) {
			c.box(i*s,14,35,i*s,23,36,BASALT);
			c.box(i*s,22,36,i*s,25,37,INK);
			c.put(i*s,21,37,LAMP);
		}
	}

	private void sentinel(int s) {
		int x=56*s;
		if (!c.near(x-17,7,x+17,47)) return;
		int y=s<0 ? 50:60;
		// One summit is an open beacon platform. The other has a steep, faceted slate helm.
		if (s>0) {
			for (int i=0;i<35;i++) {
				int r=Math.max(1,14-(i+1)/2+Math.max(0,i-13)/5);
				for (int u=-r;u<=r;u++) {
					int d=Math.min(r,r+r/2-Math.abs(u));
					c.box(x+u,y+6+i,24-d,x+u,y+6+i,24+d,i<3 ? SHALE : i<11 ? INDIGO:INK);
					if (Math.abs(u)==r || Math.abs(u)==r/2) {
						c.put(x+u,y+6+i,24-d,SILVER);
						c.put(x+u,y+6+i,24+d,SILVER);
					}
					if (i<4 && Math.abs(u)>6) c.put(x+u,y+7+i,24+d,SNOW);
				}
			}
			c.box(x,y+40,24,x,y+48,24,PIER);
			c.put(x,y+49,24,LAMP);
			c.put(x,y+50,24,Blocks.END_ROD);
		}
		for (int t : SIDES) {
			int u=x+9*t;
			for (int j=0;j<y-6;j++) {
				int z=37+Math.max(0,7-j/3);
				c.box(u-1,j,33,u+1,j,z,j<10 ? SHADOW:SHALE);
				c.put(u,j,z+1,j<12 ? PIER:SILVER);
				if (j==8 || j%20==17) {
					c.box(u-2,j,z-1,u+2,j,z+1,PIER);
					c.put(u,j+1,z+1,LAMP);
					c.box(u-2,j+1,z+1,u+2,j+1,z+1,SNOW);
				}
			}
		}
	}

	private void beacon(int s) {
		// Sagged iron lines run from the summit galleries to the keep, clear of the stairway.
		for (int i=23;i<=46;i++) {
			int sag=(i-23)*(46-i)/17;
			int y=42+(i-23)*(s>0?8:0)/23-sag;
			c.box(s*i,y,32,s*i,y+1,32,Blocks.IRON_CHAIN);
			if ((i-23)%6!=4) continue;
			c.box(s*i,y-3,32,s*i,y-1,32,Blocks.IRON_CHAIN);
			c.put(s*i,y-4,32,LAMP);
			c.put(s*i,y-5,32,Blocks.POLISHED_BLACKSTONE_SLAB);
		}
	}
}
