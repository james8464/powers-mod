package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CinderCourt.ASH;
import static com.powers.realm.worldgen.CinderCourt.BRASS;
import static com.powers.realm.worldgen.CinderCourt.CHAR;
import static com.powers.realm.worldgen.CinderCourt.GLASS;
import static com.powers.realm.worldgen.CinderCourt.GOLD;
import static com.powers.realm.worldgen.CinderCourt.GRATE;
import static com.powers.realm.worldgen.CinderCourt.INK;
import static com.powers.realm.worldgen.CinderCourt.LIGHT;
import static com.powers.realm.worldgen.CinderCourt.LIP;
import static com.powers.realm.worldgen.CinderCourt.PALE;
import static com.powers.realm.worldgen.CinderCourt.SIDES;
import static com.powers.realm.worldgen.CinderCourt.STONE;
import static com.powers.realm.worldgen.CinderCourt.roof;

/** A radial screen of lit glass and gilt tracery behind the empty seat. */
final class CinderApse {
	private CinderApse() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-56,-77,56,-33)) return;
		c.box(-13,-41,-41,13,-40,-33,ASH);
		c.box(-13,-40,-38,13,-40,-38,PALE);
		c.box(-1,-40,-41,1,-40,-33,PALE);
		for (int s:SIDES) {
			screen(c,s);
			c.box(2*s,-40,-41,2*s,-40,-33,BRASS);
			c.box(6*s,-40,-33,14*s,-40,-33,PALE);
			c.box(6*s,-39,-33,14*s,-39,-33,LIP);
			c.box(14*s,-39,-41,14*s,-39,-34,LIP);
			for (int x:new int[]{6,12}) brazier(c,s*x,-40,-35);
			// The eastern and western aisles terminate at a deep cut.
			c.box(40*s,-40,-35,56*s,roof(40),-33,INK);
			c.box(6*s,-27,-54,56*s,-26,-54,INK);
			c.box(6*s,-26,-54,56*s,-26,-54,PALE);
			for (int i=0;i<12;i++) {
				int z=-42-i,y=-39+i;
				c.box(0,-40,z,6*s,y-1,z,ASH);
				for (int a=0;a<=4;a++) c.stair(s*a,y,z,a==2 ? Blocks.POLISHED_ANDESITE_STAIRS
						: Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
				CinderCourt.lampRail(c,5*s,y,z,i);
				c.put(6*s,y,z,STONE);
			}
			for (int z:new int[]{-45,-56,-69}) {
				pillar(c,s*20,z);
				pillar(c,s*37,z);
			}
		}
		if (c.near(-18,-77,18,-54)) {
			window(c);
			throne(c);
			marker(c);
			CinderApparatus.paint(c);
		}
	}

	// Two shallow choirs are recessed in the retaining wall. The vault ribs
	// spring from the lantern piers and meet over the stair and the dais.
	private static void screen(KingdomCanvas c,int s) {
		for (int u=0;u<=43;u++) {
			int x=u*s;
			int y=roof(u);
			for (int z:new int[]{-45,-56,-69}) {
				int d=Math.min(Math.abs(u-20),Math.abs(u-37));
				int h=y-2-Math.max(0,6-d)*2/3;
				c.box(x,h,z-1,x,y,z+1,INK);
				c.put(x,h,z,u%9==0 ? LIGHT : PALE);
				c.put(x,h,z+1,u%9==0 ? BRASS : STONE);
			}
			if (u<7 || u>=36) continue;
			int r=Math.abs(u-(u<19 ? 12 : 28));
			int apex=-30-r*(r+1)/4;
			c.box(x,-39,-54,x,-29,-54,r>=5 ? INK : ASH);
			if (r<=4) {
				c.box(x,-38,-53,x,apex,-53,INK);
				c.box(x,apex,-52,x,apex+1,-52,STONE);
				c.put(x,apex,-52,r==0 ? BRASS : PALE);
				if (r==2) {
					c.box(x,-37,-53,x,apex-1,-53,LIGHT);
					c.box(x,-37,-52,x,apex-1,-52,GLASS);
				}
				c.put(x,-39,-52,LIP);
			}
		}
	}

	private static void brazier(KingdomCanvas c,int x,int floor,int z) {
		c.box(x-1,floor+1,z-1,x+1,floor+1,z+1,INK);
		c.box(x,floor+2,z,x,floor+3,z,Blocks.CHISELED_DEEPSLATE);
		c.box(x-1,floor+4,z-1,x+1,floor+4,z+1,BRASS);
		c.put(x,floor+5,z,LIGHT);
		c.put(x,floor+6,z,Blocks.SHROOMLIGHT);
		for (int s:SIDES) {
			c.put(x+s,floor+5,z,GRATE);
			c.put(x,floor+5,z+s,GRATE);
		}
	}

	private static void pillar(KingdomCanvas c,int x,int z) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		int y=z>-54 ? -40 : -28,h=roof(Math.abs(x));
		c.box(x-3,y+1,z-3,x+3,y+2,z+3,CHAR);
		c.box(x-2,y+3,z-2,x+2,h,z+2,ASH);
		for (int edge:SIDES) {
			c.box(x-1,y+3,z+3*edge,x+1,h,z+3*edge,INK);
			c.box(x+edge*3,y+3,z-1,x+edge*3,h,z+1,INK);
			c.box(x+edge*3,y+5,z,x+edge*3,h-3,z,BRASS);
			c.box(x,y+4,z+edge*3,x,h-3,z+edge*3,LIGHT);
			c.box(x,y+4,z+edge*4,x,h-3,z+edge*4,GLASS);
		}
		for (int band:new int[]{y+3,h-2}) {
			c.box(x-3,band,z-3,x+3,band,z+3,STONE);
			c.box(x-3,band+1,z-3,x+3,band+1,z+3,PALE);
		}
	}

	private static void window(KingdomCanvas c) {
		for (int x=-17;x<=17;x++) {
			int u=Math.abs(x);
			if (!c.near(x,-77,x,-73)) continue;
			// Three concentric lancets. The low side lights sit behind the two finials.
			int apex=u<=8 ? -7-u*(u+3)/14 : -12-Math.abs(u-12)*2;
			for (int y=-27;y<=Math.min(roof(u)-1,apex);y++) {
				int v=y+16;
				int r=x*x+v*v;
				int edge=apex-y;
				boolean rim=u==17 || u==9 || edge==0 || y==-27;
				boolean gilt=u==16 || u==8 || edge==1 || y==-26;
				if (u<8 && r<=57) {
					boolean ray=u==0 || v==0 || u==Math.abs(v);
					rim=r>=47 || r<7 || ray && r>13;
					gilt=r>=36 || r<=13;
				} else if (u<8) {
					gilt|=u==3 || y==-24 || y<-21 && u==0;
				} else if (u>9) {
					gilt|=u==12 || Math.abs(u-12)+Math.abs(y+19)==3 || y==-23;
				}
				c.put(x,y,-77,y<-20 ? LIGHT : Blocks.SEA_LANTERN);
				c.put(x,y,-76,rim ? CHAR : gilt ? GOLD : u>9 || r<33 ? GLASS : Blocks.STAINED_GLASS.yellow());
				if (rim || gilt) c.put(x,y,-75,rim ? (r<7 ? GOLD : INK) : BRASS);
				if (edge==0 || u==9 || u==17) c.put(x,y,-74,PALE);
				if (r<=1) c.box(x,y,-76,x,y,-75,LIGHT);
			}
		}
		for (int s:SIDES) {
			c.box(s*15,-27,-73,s*17,-25,-56,STONE);
			c.box(s*16,-24,-73,s*16,-23,-56,PALE);
			for (int z:new int[]{-70,-60}) brazier(c,s*11,-28,z);
		}
	}

	private static void throne(KingdomCanvas c) {
		for (int x=-7;x<=7;x++) {
			int front=-63-Math.max(0,Math.abs(x)-4);
			c.box(x,-27,-73,x,-27,front,CHAR);
			c.stair(x,-27,front,Blocks.POLISHED_ANDESITE_STAIRS,Direction.NORTH);
			c.put(x,-27,-72,BRASS);
		}
		c.box(-2,-26,-69,2,-26,-67,Blocks.POLISHED_BLACKSTONE);
		c.box(-1,-26,-68,1,-26,-67,Blocks.DYED_TERRACOTTA.red());
		c.box(-2,-26,-69,2,-23,-69,INK);
		c.box(-1,-25,-68,1,-22,-68,Blocks.DYED_TERRACOTTA.red());
		c.put(0,-21,-68,GOLD);
		c.put(0,-22,-68,BRASS);
		for (int s:SIDES) {
			c.box(2*s,-25,-69,2*s,-20,-69,STONE);
			c.box(2*s,-25,-68,2*s,-25,-66,BRASS);
			c.put(2*s,-26,-66,Blocks.CHISELED_DEEPSLATE);
			c.put(2*s,-19,-69,GOLD);
			c.put(2*s,-18,-69,Blocks.END_ROD);
			c.box(6*s,-26,-70,6*s,-18,-70,INK);
			c.box(6*s,-24,-69,6*s,-19,-69,BRASS);
			c.put(6*s,-17,-70,LIGHT);
			c.put(6*s,-16,-70,LIP);
		}
	}

	private static void marker(KingdomCanvas c) {
		for (int x=-10;x<=10;x++) for (int z=-71;z<=-54;z++) {
			int radius=Math.abs(x)+Math.abs(z+61);
			c.put(x,-28,z,radius==5 || Math.abs(x)==3 ? BRASS : radius==4 ? PALE : CHAR);
		}
		c.box(-1,-29,-62,1,-29,-60,LIGHT);
		c.box(-1,-28,-62,1,-28,-60,GLASS);
		c.put(0,-28,-61,Blocks.NOTE_BLOCK);
		// The witness stands just inside the stair head. Two lines return to the cells.
		for (int s:SIDES) {
			c.put(s,-28,-55,BRASS);
			c.put(2*s,-28,-55,PALE);
			c.put(s,-28,-56,PALE);
			c.put(2*s,-28,-57,BRASS);
		}
		c.put(0,-28,-54,GOLD);
	}
}
