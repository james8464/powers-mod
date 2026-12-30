package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CHISELED_TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICK_STAIRS;

/** Three terraces around an open testing hall. Gates face the pier and the alder path. */
final class BeaconLab {
	private static final Block BASIN=POLISHED_TUFF, BELT=DEEPSLATE_TILES, RIB=POLISHED_ANDESITE;
	private static final Block CRUST=CUT_COPPER.waxed().weathered(), PORT=STAINED_GLASS.gray();
	private static final int[] BOTH={-1,1};

	private BeaconLab() {}

	static void paint(RealmLandscape land) {
		int i=land.minX-1608,j=land.minZ-8;
		if (i>60 || i+15< -60 || j>54 || j+15< -54) return;
		var c=new KingdomCanvas(5,i,j,(x,y,z,state)->land.state(1608+x,86+y,8+z,state));
		var p=new KingdomLot(c,0,0,0);
		for (int x=Math.max(-54,i);x<=Math.min(54,i+15);x++)
			for (int z=Math.max(-50,j);z<=Math.min(50,j+15);z++) {
				if (Math.abs(x)<=52 && Math.abs(z)<=48 && Math.abs(x)+Math.abs(z)<=94
						&& !(x>=37 && x<=46 && z>=31 && z<=37))
					c.put(x,0,z,paving(x,z));
				course(c,x,z,52,48,0);
				course(c,x,z,43,39,12);
				course(c,x,z,34,30,24);
			}
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			boolean front=turn%2==0;
			int deep=front?48:52;
			for (int iTier=0;iTier<3;iTier++)
				wall(face.at(0,deep-iTier*9,0),12*iTier,(front?52:48)-9*iTier,iTier);
			if (face.near(-9,deep-3,9,deep+5)) {
				if (turn==2) gate(face.at(0,deep,0));
				else ventilator(face.at(0,deep,0));
			}
		}
		if (c.near(21,45,33,54)) sluice(p.at(27,48,0));
		if (c.near(-32,-28,32,28)) BeaconChamber.paint(c,p);
		if (c.near(-51,-38,-27,36)) BeaconCells.paint(c,p);
		if (c.near(-43,-46,43,46)) walks(c,p);
		BeaconWorks.paint(c,p);
		BeaconCondensers.paint(c,p);
		if (c.near(22,-44,50,-15)) BeaconLantern.paint(c);
	}

	private static Block paving(int x,int z) {
		int a=Math.abs(x),b=Math.abs(z);
		if (a<=26 && b<=26) {
			if (a+b==34 || a==25 || b==25) return RIB;
			if (a==24 || b==24) return BASIN;
			if (a==21 && b%6<=2 || b==21 && a%6<=2) return SEA_LANTERN;
			if (a+b==24) return CRUST;
			if (a==17 && b<=16 || b==17 && a<=16) return CHISELED_STONE_BRICKS;
			if (a+b>34) return STONE_BRICKS;
			return a%6==0 || b%6==0?SMOOTH_STONE:IRON_BLOCK;
		}
		if (a==4 || a==34 || a==38 || b==32 || b==36) return POLISHED_DEEPSLATE;
		if (a<4 || b==34 || a==36) return Math.floorMod(x+z,8)==2?CHISELED_STONE_BRICKS:SMOOTH_STONE;
		if (b==33 || b==35 || a==35 || a==37) return RIB;
		return noise(x+46,z-77,5)>.35?TUFF_BRICKS:STONE_BRICKS;
	}

	private static int edge(int x,int z,int w,int d) {
		return Math.max(Math.max(Math.abs(x)-w,Math.abs(z)-d),Math.abs(x)+Math.abs(z)-w-d+6);
	}

	private static void course(KingdomCanvas c,int x,int z,int w,int d,int base) {
		int wall=edge(x,z,w,d);
		if (wall>2) return;
		if (wall>=-1) {
			if (wall<=0) {
				double patina=2.8*noise(x-z*2,base-x/4,8)+noise(x+z,base,3);
				for (int y=1;y<10;y++) {
					double band=y+.25*base+patina;
					Block b=band<3?DEEPSLATE_BRICKS:band<6?TUFF_BRICKS:band<11?STONE_BRICKS:
							band<15?ANDESITE:RIB;
					if (y==3 || y==9) b=base==0?BASIN:RIB;
					c.put(x,base+y,z,b);
				}
			}
			if (wall==1) {
				c.put(x,base+1,z,BASIN);
				c.put(x,base+2,z,TUFF_BRICK_SLAB);
				c.put(x,base+9,z,DEEPSLATE_TILE_SLAB);
			}
			c.put(x,base+10,z,BELT);
			c.put(x,base+11,z,wall==2?SMOOTH_STONE_SLAB:RIB);
		}
		if (wall<=1 && (base==24 || edge(x,z,w-9,d-9)>=-1)) {
			int deck=base+12;
			c.put(x,deck-1,z,wall< -2?DEEPSLATE_BRICKS:BASIN);
			c.put(x,deck,z,wall==1?SMOOTH_STONE_SLAB:wall==0?RIB:wall== -1?CRUST:STONE_BRICKS);
			if (wall==0 && base<24) c.put(x,deck+1,z,TUFF_BRICK_SLAB);
			if (base==24 && Math.abs(x)+Math.abs(z)<=18) {
				boolean bars=Math.abs(x)%6==0 || Math.abs(z)%6==0;
				c.put(x,deck-1,z,bars?IRON_BLOCK:PORT);
				c.put(x,deck,z,bars?POLISHED_DEEPSLATE:STAINED_GLASS.lightBlue());
			}
		}
	}

	private static void wall(KingdomLot p,int y,int width,int tier) {
		if (!p.near(-width,-1,width,3)) return;
		for (int x=-width+8;x<=width-8;x++) {
			int a=Math.abs(x), channel=(a+4)%9-4;
			if (channel==0 || a==width-8) {
				p.box(x,y+1,1,x,y+9,1,BASIN);
				p.box(x,y+1,2,x,y+2,2,DEEPSLATE_BRICKS);
				p.stair(x,y+3,2,TUFF_BRICK_STAIRS,NORTH);
				p.corbel(x,y+9,2,TUFF_BRICK_STAIRS,NORTH);
				p.put(x,y+6,1,CHISELED_TUFF_BRICKS);
				if (tier==0 && (a==18 || a==36)) p.hanging(x,y+8,2);
			} else if (Math.abs(channel)>=3) {
				boolean light=channel==4;
				p.box(x,y+4,-1,x,y+7,0,PORT);
				p.put(x,y+4,-1,light?OCHRE_FROGLIGHT:CRUST);
				p.stair(x,y+3,1,POLISHED_ANDESITE_STAIRS,NORTH);
				p.corbel(x,y+8,1,POLISHED_ANDESITE_STAIRS,NORTH);
				if (channel==3 || channel==-3) p.shutter(x,y+5,1,IRON_TRAPDOOR);
			}
		}
	}

	private static void gate(KingdomLot p) {
		for (int i=-8;i<=8;i++) {
			int a=Math.abs(i), rise=a>6?7:a>4?10:12;
			p.box(i,1,0,i,rise,3,a>=6?TUFF_BRICKS:POLISHED_DEEPSLATE);
			p.put(i,rise,4,CRUST);
			p.stair(i,rise+1,3,STONE_BRICK_STAIRS,NORTH);
			if (a>5) {
				p.box(i,1,4,i,2,4,DEEPSLATE_BRICKS);
				p.stair(i,3,4,DEEPSLATE_BRICK_STAIRS,NORTH);
			} else {
				int arch=9-Math.max(0,a-2)*2;
				p.box(i,1,-2,i,arch,3,AIR);
				p.box(i,arch+1,1,i,arch+1,3,SEA_LANTERN);
				p.corbel(i,arch+1,4,POLISHED_ANDESITE_STAIRS,NORTH);
				p.box(i,0,-1,i,0,5,a>=4?BASIN:SMOOTH_STONE);
			}
		}
		for (int s:BOTH) {
			p.box(6*s,3,3,6*s,9,3,CRUST);
			p.box(5*s,1,2,5*s,5,2,SEA_LANTERN);
			p.box(3*s,1,-2,3*s,8,-2,RIB);
			p.box(4*s,1,-2,4*s,6,-2,IRON_BLOCK);
		}
		p.box(-4,8,-2,4,9,-2,RIB);
		p.box(-2,8,-1,2,9,-1,SEA_LANTERN);
		p.box(-1,11,4,1,11,4,CHISELED_TUFF_BRICKS);
		p.put(0,11,4,PEARLESCENT_FROGLIGHT);
	}

	private static void ventilator(KingdomLot p) {
		for (int n=-3;n<=3;n++) {
			p.box(n,4,0,n,7,0,BELT);
			for (int h=4;h<=7;h++) p.across(n,h,1,IRON_BARS);
			p.put(n,3,1,CRUST);
		}
		p.put(0,5,0,OCHRE_FROGLIGHT);
	}

	private static void sluice(KingdomLot p) {
		p.box(-3,1,-2,3,6,2,DEEPSLATE_BRICKS);
		p.box(-2,1,-2,2,4,3,AIR);
		p.box(-2,0,-2,2,0,6,TUFF_BRICKS);
		for (int s:BOTH) {
			p.box(3*s,1,3,3*s,4,3,CRUST);
			p.corbel(2*s,4,3,TUFF_BRICK_STAIRS,s>0?EAST:WEST);
			p.hanging(2*s,3,3);
		}
		p.box(-2,5,3,2,5,3,IRON_BLOCK);
		p.put(0,4,2,OCHRE_FROGLIGHT);
	}

	private static void walks(KingdomCanvas c,KingdomLot p) {
		for (int s:BOTH) {
			for (int t:BOTH) {
				p.box(s*25,1,t*24,s*27,24,t*26,DEEPSLATE_BRICKS);
				p.box(s*26,1,t*25,s*26,24,t*25,BASIN);
				for (int h:new int[]{1,11,22}) {
					p.box(s*24,h,t*24,s*28,h+1,t*26,BASIN);
					p.put(s*24,h+1,t*24,OCHRE_FROGLIGHT);
				}
			}
			for (int a:new int[]{-18,-9,0,9,18}) {
				if (a!=0) p.box(a,1,s*29,a,9,s*29,TUFF_BRICKS);
				p.box(s*30,1,a,s*30,10,a,TUFF_BRICKS);
			}
			for (int x=-27;x<=27;x+=9) {
				if (x!=0) {
					p.box(x,1,s*31,x,8,s*31,DEEPSLATE_BRICKS);
					p.box(x,9,s*29,x,9,s*31,BASIN);
					p.hanging(x,8,s*30);
				}
			}
			p.box(-28,10,s*32,28,11,s*28,POLISHED_ANDESITE);
			p.box(s*29,10,-29,s*32,11,29,POLISHED_ANDESITE);
		}
		for (int i=0;i<4;i++) {
			var wing=p.at(0,0,i);
			for (int n=-27;n<=27;n+=9) {
				wing.box(n,12,28,n,23,28,BASIN);
				wing.box(n,22,26,n,23,27,BASIN);
				wing.box(n,23,24,n,23,25,BASIN);
				wing.box(n,11,26,n,21,26,IRON_CHAIN);
				wing.hanging(n,10,26);
			}
			wing.box(-27,24,26,27,24,29,BELT);
		}
	}
}
