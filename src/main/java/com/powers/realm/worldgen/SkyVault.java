package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The ward's model of the sky. Four anchor chains hold a captive eclipse over the compass. */
final class SkyVault {
	private static final Block SHELL=Blocks.DEEPSLATE_TILES, RIB=Blocks.POLISHED_BLACKSTONE;
	private static final Block IRON=Blocks.CHISELED_POLISHED_BLACKSTONE, STONE=Blocks.POLISHED_ANDESITE;
	private static final Block IVORY=Blocks.SMOOTH_QUARTZ, BONE=Blocks.QUARTZ_BRICKS;
	private static final Block PIN=Blocks.CHISELED_COPPER.waxed().exposed(), BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block MESH=Blocks.COPPER_GRATE.waxed().exposed(), PIPE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LENS=Blocks.STAINED_GLASS.red(), RUBY=Blocks.RED_NETHER_BRICKS;
	private static final Block HOT=Blocks.SHROOMLIGHT, COLD=Blocks.SEA_LANTERN;
	private static final int[] SIDES={-1,1};

	private SkyVault() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(36,-131,92,-75)) return;
		var p=new KingdomLot(c,64,-103,0);
		for(int x=Math.max(-28,c.minX-64);x<=Math.min(28,c.minX-49);x++)
			for(int z=Math.max(-28,c.minZ+103);z<=Math.min(28,c.minZ+118);z++)
				column(p,x,z);
		for(int side=0;side<4;side++) {
			var bay=p.at(0,0,side);
			if(bay.near(-13,12,13,28)) gallery(bay,side);
			if(bay.near(11,11,23,23)) buttress(bay);
			if(bay.near(-2,3,2,26)) chain(bay);
		}
		if(p.near(-5,-5,5,5)) eclipse(p);
		p.box(-2,-9,26,2,-9,28,IVORY);
		p.box(-2,-8,26,2,-3,28,Blocks.AIR);
		p.put(0,-8,0,Blocks.LODESTONE);
	}

	private static void column(KingdomLot p,int x,int z) {
		int a=Math.abs(x), b=Math.abs(z), u=Math.max(a,b), v=Math.min(a,b);
		int edge=Math.max(u,u+v-12);
		if(edge>28) return;
		if(edge==28) {
			p.box(x,-10,z,x,22,z,SHELL);
			p.box(x,-6,z,x,-4,z,STONE);
			p.box(x,1,z,x,8,z,BONE);
			p.put(x,9,z,BRASS);
			p.put(x,10,z,HOT);
			return;
		}
		int r=(int)Math.round(Math.hypot(x,z));
		int top=29-Math.max(0,r-10)/2-Math.max(0,r-22);
		p.box(x,-8,z,x,top-1,z,Blocks.AIR);
		p.box(x,-11,z,x,-10,z,SHELL);
		boolean needle=v*4+u<=15 || (u-v)*3+u<=10;
		Block floor=r<=2?PIN:r==3?IVORY:r==4?RIB:needle?v==0||v==u?BRASS:RUBY:
				r==11||r==17?RIB:r==12?PIN:r==18?MESH:
				r<11?BONE:v==2?IVORY:v==0?BRASS:u==v?PIPE:STONE;
		p.put(x,-9,z,floor);
		if(floor==MESH || r==3 && v==0 || r==11 && (v==0||u==v)) {
			p.put(x,-10,z,r==18?HOT:COLD);
			p.put(x,-9,z,r==18?MESH:Blocks.GLASS);
		}
		// The fault crosses the longitudinal ribs and splits near the north wall.
		boolean fault=Math.abs(2*x-z+3*(z/5%2))<=3 || z< -4 && Math.abs(x-z-6)<2;
		boolean rib=v==0 || u==v || r==20 || r==24;
		boolean star=(x*x+13*z*z+x*z+7*x+17*z)%43==1;
		p.box(x,top,z,x,top+2,z,SHELL);
		if(fault || r==8 || r==9) {
			p.put(x,top+1,z,HOT);
			p.put(x,top,z,LENS);
		} else if(star) p.put(x,top,z,COLD);
		else if(rib) p.put(x,top,z,PIPE);
		if(rib && r>=9) p.put(x,top-1,z,r==20||r==24?BRASS:RIB);
	}

	private static void buttress(KingdomLot p) {
		for(int i=-2;i<=2;i++) {
			int x=16+i, z=16-i;
			p.box(x,-8,z,x+3,12,z+3,RIB);
			p.box(x,-6,z,x,9,z,i==0?BRASS:Blocks.QUARTZ_PILLAR);
			p.put(x,10,z,PIN);
			p.put(x,11,z,HOT);
			p.box(x-1,-8,z-1,x,-7,z,IRON);
			p.box(x-1,12,z-1,x,13,z,STONE);
		}
		for(int j=0;j<=6;j++) {
			int x=15-j;
			p.box(x,13+j,x,x+1,15+j,x+1,RIB);
			p.put(x,13+j,x,j%3==0?PIN:PIPE);
		}
		p.box(14,12,14,15,14,15,RIB);
		p.box(14,3,14,14,11,14,Blocks.IRON_CHAIN);
		p.put(14,2,14,PIN);
		p.box(14,-1,14,14,1,14,COLD);
		p.topSlab(14,-2,14,Blocks.POLISHED_BLACKSTONE_SLAB);
	}

	private static void gallery(KingdomLot p,int side) {
		p.box(-12,-3,21,12,-3,26,BONE);
		p.box(-12,-3,21,12,-3,21,PIN);
		p.box(-12,-4,21,12,-4,21,RIB);
		p.box(-12,-4,24,12,-4,24,COLD);
		for(int x=-12;x<=12;x++) {
			if(Math.abs(x)<6 || Math.abs(x)>8) p.across(x,-2,21,Blocks.STAINED_GLASS_PANE.red());
			p.put(x,-3,24,MESH);
		}
		for(int s:SIDES) {
			for(int i=0;i<6;i++) {
				int y=i-8, z=15+i;
				p.box(s*5,-9,z,s*9,y-1,z,SHELL);
				for(int j=6;j<=8;j++) p.stair(s*j,y,z,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.SOUTH);
				for(int j:new int[]{5,9}) {
					p.box(s*j,y,z,s*j,y+1,z,i==0||i==5?PIN:PIPE);
					if(i==0||i==5) p.put(s*j,y+2,z,Blocks.LANTERN);
				}
			}
			for(int j:new int[]{4,11}) {
				int x=s*j;
				p.box(x,-8,21,x,-5,25,STONE);
				p.box(x,-8,20,x,-6,20,RIB);
				p.box(x,-2,22,x,11,23,Blocks.QUARTZ_PILLAR);
				p.box(x,-2,21,x,9,21,PIPE);
				p.put(x,10,21,PIN);
				p.put(x,11,21,HOT);
				p.box(x-1,12,21,x+1,13,24,RIB);
			}
			for(int j=0;j<4;j++) {
				int x=s*(4-j);
				p.box(x,9+j,21,x,13,22,STONE);
				p.corbel(x,8+j,21,Blocks.POLISHED_BLACKSTONE_STAIRS,s>0?Direction.EAST:Direction.WEST);
			}
			p.box(5*s,-2,26,10*s,0,27,RIB);
			p.box(6*s,1,27,9*s,6,27,side==1?Blocks.BOOKSHELF:HOT);
			if(side!=1) p.box(6*s,1,26,9*s,6,26,side==3?Blocks.STAINED_GLASS.lightBlue():LENS);
			p.box(7*s,0,26,7*s,7,26,BRASS);
			p.box(7*s,8,26,7*s,14,26,PIPE);
			p.box(5*s,7,26,10*s,7,27,PIN);
			p.put(9*s,1,25,Blocks.LANTERN);
			p.box(9*s,-2,25,9*s,0,25,PIN);
			p.box(6*s,-2,25,8*s,-2,25,Blocks.DARK_OAK_PLANKS);
			p.workstation(7*s,-2,25,side==1?Blocks.LECTERN:Blocks.CARTOGRAPHY_TABLE);
			p.stair(7*s,-2,24,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		}
		p.box(-3,12,21,3,14,26,RIB);
		p.box(-10,8,27,10,8,27,Blocks.CONCRETE.orange());
		p.box(-10,9,27,10,9,27,HOT);
		p.box(-10,9,26,10,9,26,MESH);
		p.box(-2,9,25,2,11,26,BRASS);
		p.box(-1,9,24,1,11,24,IRON);
		p.put(0,10,24,HOT);
	}

	// Alternate vertical and flat links. Each clasp meets its neighbour inside the eye.
	private static void chain(KingdomLot p) {
		p.box(0,2,11,0,6,11,Blocks.IRON_CHAIN);
		p.put(0,1,11,PIN);
		p.put(0,0,11,COLD);
		p.topSlab(0,-1,11,Blocks.POLISHED_BLACKSTONE_SLAB);
		for(int i=0;i<5;i++) {
			int z=4+4*i, y=7+Math.max(0,i-1);
			for(int s:SIDES) {
				int x=i%2==0?0:s, dy=i%2==0?s:0;
				p.box(x,y+dy,z,x,y+dy,z+3,RIB);
				p.put(x,y+dy,z-1,RIB);
				p.put(x,y+dy,z+4,RIB);
			}
			p.put(0,y,z-1,IRON);
			p.put(0,y,z+4,IRON);
		}
	}

	private static void eclipse(KingdomLot p) {
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
			int r=x*x+z*z;
			if(r>=19 && r<=28) p.put(x,7,z,PIN);
			for(int y=-3;y<=3;y++) {
				int d=r+y*y;
				if(d<=14) p.put(x,y+7,z,d<=6?HOT:y==0||x+z==1?LENS:Blocks.OBSIDIAN);
			}
		}
		p.put(0,4,0,LENS);
	}
}
