package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** A hilltop camera obscura. The high iris repeats in the apse and the visitor's floor inlay. */
final class GlassKeep {
	private static final Block SALT=Blocks.POLISHED_DIORITE, BONE=Blocks.QUARTZ_BRICKS, FLUTE=Blocks.QUARTZ_PILLAR;
	private static final Block BLOCK=Blocks.STONE_BRICKS, MASON=Blocks.CHISELED_STONE_BRICKS, FOOT=Blocks.TUFF_BRICKS;
	private static final Block RIB=Blocks.CHISELED_TUFF_BRICKS, SHADE=Blocks.POLISHED_DEEPSLATE;
	private static final Block COPPER=Blocks.CHISELED_COPPER.waxed().unaffected(), GOLD=Blocks.GOLD_BLOCK;
	private static final Block RED=Blocks.RED_NETHER_BRICKS, ROSE=Blocks.STAINED_GLASS.red(), RUBY=Blocks.STAINED_GLASS.orange();
	private static final Block FIRE=Blocks.OCHRE_FROGLIGHT, ICE=Blocks.PEARLESCENT_FROGLIGHT, CHAIN=Blocks.IRON_CHAIN;
	private static final Block INK=Blocks.CONCRETE.black(), WOOD=Blocks.DARK_OAK_WOOD;
	private static final int[] SIDES={-1,1};
	private static final int[] BAYS={-28,-20,-12,-4,4};
	private static final int[] VAULT={165,164,163,162,160,159,157,155,152,149,146};

	private GlassKeep() {}

	static void paint(KingdomLot p) {
		p.box(-23,133,-33,23,133,13,Blocks.AIR);
		p.box(-21,132,-30,21,132,8,FOOT);
		p.box(-19,132,-27,19,132,5,Blocks.SPRUCE_PLANKS);
		p.box(-23,132,-15,23,132,-9,SALT);
		p.box(-23,132,-13,23,132,-11,RED);
		p.box(-10,132,-28,10,132,13,SALT);
		for(int x=-8;x<=8;x++) for(int z=-27;z<=13;z++) {
			if(!p.near(x,z,x,z)) continue;
			int k=Math.abs(x), n=hash(x,z), r=x*x+z*z;
			Block tile=k>=7 || k==3?SHADE:k<=2?RED:n%6==0?Blocks.CALCITE:BONE;
			if(z>=-14 && z<=-10) tile=z==-14 || z==-10?SHADE:RED;
			if(k==3 && z%4==0) tile=COPPER;
			if(r<45) tile=r>=36?SHADE:r>=27?GOLD:r>=15?BONE:r>=6?RED:x==0?INK:FIRE;
			p.put(x,132,z,tile);
		}
		p.put(0,132,0,Blocks.LODESTONE);
		for(int s:SIDES) {
			side(p,s);
			for(int z:BAYS) rib(p,s,z);
			// Spring the transverse rib off a lintel where the side stairs meet the nave.
			p.box(9*s,133,-14,11*s,138,-10,Blocks.AIR);
			p.box(9*s,139,-15,11*s,139,-9,MASON);
			for(int z:new int[]{-15,-9}) {
				p.box(10*s,133,z,10*s,138,z,FLUTE);
				p.put(10*s,133,z,FOOT);
			}
		}
		for(int x=-10;x<=10;x++) {
			int y=VAULT[Math.abs(x)];
			Block tile=Math.abs(x)%4==0?RED:Blocks.NETHER_BRICKS;
			p.box(x,y,-30,x,y+1,7,tile);
			if(x!=0) p.box(x,y+2,-30,x,VAULT[Math.abs(x)-1]+1,7,tile);
			for(int z:BAYS) p.box(x,y-1,z,x,y+2,z,Math.abs(x)%4==0?COPPER:SALT);
		}
		p.box(0,167,-30,0,167,6,GOLD);
		gable(p.at(0,7,0),true);
		gable(p.at(0,-28,2),false);
		portal(p);
		for(int z:new int[]{-20,-4}) chandelier(p.at(0,z,0));
		throne(p.at(0,-23,0));
		lens(p.at(0,4,0));
	}

	// The west aisle holds a scriptorium, the east holds models of the red lens.
	private static void side(KingdomLot p,int s) {
		if(!p.near(10*s,-32,23*s,12)) return;
		for(int z=-28;z<=5;z++) {
			p.box(20*s,133,z,20*s,135,z,FOOT);
			p.box(20*s,136,z,20*s,145,z,BLOCK);
			p.box(10*s,146,z,21*s,146,z,FOOT);
			p.box(10*s,147,z,21*s,147,z,Blocks.SMOOTH_STONE);
			p.put(21*s,148,z,SALT);
			if(Math.floorMod(z,4)<2) p.put(21*s,149,z,MASON);
			p.put(19*s,145,z,WOOD);
		}
		for(int z:new int[]{-24,-16,-8,0}) {
			window(p.at(20*s,z,s>0?3:1),136);
			var room=p.at(15*s,z==-16?-17:z==-8?-7:z,0);
			if(s<0) {
				room.box(-3,133,-3,-3,138,2,Blocks.BOOKSHELF);
				room.box(-3,139,-3,-3,139,2,WOOD);
				room.box(-1,133,-1,1,133,0,Blocks.DARK_OAK_PLANKS);
				room.workstation(0,134,0,Blocks.LECTERN);
				room.put(-1,134,-1,Blocks.LANTERN);
				room.stair(0,133,2,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			} else {
				room.box(-1,133,-1,1,133,1,SHADE);
				room.put(0,134,0,COPPER);
				room.put(0,135,0,FIRE);
				for(int d:SIDES) {
					room.put(d,135,0,z%3==0?RUBY:ROSE);
					room.put(0,135,d,z%3==0?ROSE:RUBY);
				}
				room.put(0,136,0,GOLD);
				room.box(0,137,0,0,145,0,CHAIN);
			}
		}
		for(int z:BAYS) {
			int x=20*s;
			p.box(11*s,144,z,x,145,z,WOOD);
			p.box(x-s,133,z,x+2*s,136,z,RIB);
			p.box(x,137,z,x+s,147,z,SALT);
			p.box(x+s,138,z,x+s,144,z,FLUTE);
			p.put(x+s,145,z,COPPER);
			p.put(x+s,150,z,Blocks.STONE_BRICK_SLAB);
		}
		for(int z:new int[]{-28,5}) {
			var end=p.at(15*s,z,z==5?0:2);
			end.box(-5,133,0,5,145,0,BLOCK);
			end.box(-5,133,0,5,135,0,FOOT);
			end.box(-5,146,0,5,146,1,SALT);
			end.box(-5,147,1,5,148,1,BLOCK);
			for(int x=-5;x<=5;x+=3) end.box(x,149,1,x+1,149,1,MASON);
			window(end,136);
			for(int d:SIDES) finial(end.at(4*d,1,0),149,6);
		}
		p.box(20*s,133,-14,22*s,138,-10,Blocks.AIR);
		p.box(20*s,139,-13,22*s,139,-11,Blocks.AIR);
	}

	private static void window(KingdomLot w,int floor) {
		for(int x=-2;x<=2;x++) {
			int k=Math.abs(x), top=floor+8-k;
			w.box(x,floor,0,x,top,0,k==1?ROSE:RUBY);
			w.put(x,floor-1,1,MASON);
			w.put(x,top,1,BONE);
			w.put(x,top-1,0,k==1?FIRE:ROSE);
			w.put(x,floor+3,0,k==0?GOLD:ROSE);
			if(k==2) w.box(x,floor,1,x,top-1,1,FLUTE);
		}
		w.put(0,floor+8,1,COPPER);
		w.put(0,floor+9,1,Blocks.QUARTZ_SLAB);
	}

	private static void rib(KingdomLot p,int s,int z) {
		int x=10*s;
		p.box(x-s,133,z-1,x+s,135,z+1,FOOT);
		p.box(x,136,z-1,x,146,z+1,BLOCK);
		p.box(x-s,136,z,x-s,145,z,FLUTE);
		p.put(x-s,139,z,COPPER);
		p.box(x-s,145,z-1,x+s,146,z+1,MASON);
		for(int i=0;i<10;i++) {
			int u=(i+1)*s, y=VAULT[i];
			p.box(u,VAULT[i+1]-1,z,u,y-1,z,BONE);
			p.put(u,y-2,z,i%3==1?COPPER:SALT);
		}
		for (int t:SIDES) {
			p.box(x,141,z+t,x,146,z+t,BLOCK);
			p.box(x,143,z+2*t,x,146,z+2*t,BLOCK);
			p.box(x,145,z+3*t,x,146,z+4*t,BLOCK);
			p.corbel(x,142,z+2*t,Blocks.STONE_BRICK_STAIRS,t>0?Direction.NORTH:Direction.SOUTH);
		}
		p.put(x-s,141,z,WOOD);
		p.put(x-2*s,141,z,WOOD);
		p.hanging(x-2*s,140,z);
	}

	private static void gable(KingdomLot p,boolean gate) {
		for(int x=-10;x<=10;x++) {
			int k=Math.abs(x), y=VAULT[k];
			int base=gate && k<5?148-k:133;
			p.box(x,base,0,x,y,0,BLOCK);
			p.box(x,y,0,x,y+2,1,SALT);
			if(k>0) p.box(x,y+2,1,x,VAULT[k-1]+1,1,BONE);
			p.put(x,y+2,1,k%2==0?COPPER:MASON);
			if(k<=6) {
				int h=(int)Math.floor(Math.sqrt(36-k*k));
				int cy=gate?155:147;
				for(int a=-h;a<=h;a++) {
					int q=a*a+k*k;
					Block b=q>=27?SALT:q>=20?GOLD:q<=2?FIRE:(k==0 || a==0)?RUBY:ROSE;
					p.put(x,cy+a,0,b);
					if(q>=27) p.put(x,cy+a,1,MASON);
					else if(k==Math.abs(a)) p.put(x,cy+a,1,COPPER);
				}
			}
		}
		if(!gate) {
			for(int s:SIDES) {
				p.box(8*s,133,1,9*s,150,3,FOOT);
				p.box(8*s,136,3,8*s,148,3,FLUTE);
				finial(p.at(8*s,3,0),151,9);
			}
		}
	}

	private static void portal(KingdomLot p) {
		for(int s:SIDES) {
			int x=8*s;
			p.box(5*s,133,6,10*s,136,12,FOOT);
			p.box(5*s,137,7,10*s,150,11,BLOCK);
			p.box(6*s,137,12,9*s,138,12,MASON);
			p.box(6*s,139,11,9*s,147,11,SALT);
			p.box(7*s,139,12,7*s,147,12,FLUTE);
			p.box(8*s,139,12,8*s,147,12,RED);
			p.put(8*s,141,13,FIRE);
			p.put(8*s,142,13,COPPER);
			p.box(6*s,148,11,9*s,149,12,MASON);
			p.box(6*s,150,10,9*s,151,12,FOOT);
			p.box(6*s,152,10,9*s,152,12,SALT);
			finial(p.at(x,11,0),153,12);
			p.box(x,151,5,x,166,7,FOOT);
			p.box(x,152,8,x,164,8,FLUTE);
			p.put(x,165,8,GOLD);
			p.box(5*s,134,8,5*s,143,9,BONE);
			p.put(5*s,136,10,COPPER);
			for(int k=0;k<=5;k++) {
				int y=148-k;
				p.box(k*s,y,7,k*s,y+2,10,BONE);
				p.put(k*s,y,10,RED);
				p.put(k*s,y+1,11,k==0?GOLD:MASON);
				p.put(k*s,y+2,11,Blocks.STONE_BRICK_SLAB);
			}
		}
		p.box(0,144,9,0,147,9,CHAIN);
		p.hanging(0,143,9);
	}

	private static void finial(KingdomLot p,int y,int height) {
		p.box(-1,y,-1,1,y+height/2,1,BLOCK);
		for(int d:SIDES) {
			p.box(d,y+1,0,d,y+height/2,0,FLUTE);
			p.box(0,y+1,d,0,y+height/2,d,FLUTE);
			p.stair(d,y+height/2+1,0,Blocks.STONE_BRICK_STAIRS,d>0?Direction.WEST:Direction.EAST);
			p.stair(0,y+height/2+1,d,Blocks.STONE_BRICK_STAIRS,d>0?Direction.NORTH:Direction.SOUTH);
		}
		p.box(0,y+height/2+1,0,0,y+height,0,Blocks.DIORITE_WALL);
		p.put(0,y+height-1,0,GOLD);
		p.put(0,y+height,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}

	private static void chandelier(KingdomLot p) {
		p.box(0,149,0,0,166,0,CHAIN);
		for(int i=0;i<4;i++) {
			var arm=p.at(0,0,i);
			arm.box(0,149,0,0,149,4,COPPER);
			arm.put(0,150,4,ROSE);
			arm.put(0,148,4,FIRE);
			arm.hanging(0,147,4);
			arm.put(1,149,4,GOLD);
			arm.put(-1,149,4,GOLD);
			arm.put(2,149,3,COPPER);
			arm.put(3,149,2,COPPER);
			arm.put(3,149,3,RUBY);
			arm.hanging(3,148,3);
		}
		p.box(0,146,0,0,148,0,RUBY);
		p.put(0,145,0,ICE);
	}

	private static void throne(KingdomLot p) {
		p.box(-6,133,-4,6,133,3,FOOT);
		p.box(-4,134,-4,4,134,1,BONE);
		for(int x=-4;x<=4;x++) {
			p.stair(x,133,4,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.stair(x,134,2,Blocks.QUARTZ_STAIRS,Direction.NORTH);
		}
		for(int x=-1;x<=1;x++) {
			p.box(x,135,-3,x,140-Math.abs(x),-3,RED);
			p.put(x,141-Math.abs(x),-3,GOLD);
			p.stair(x,135,-2,Blocks.RED_NETHER_BRICK_STAIRS,Direction.NORTH);
		}
		for(int s:SIDES) {
			p.box(2*s,135,-3,2*s,136,-1,SHADE);
			p.put(2*s,136,-1,GOLD);
			p.box(5*s,134,1,5*s,136,1,MASON);
			p.put(5*s,137,1,FIRE);
			p.put(5*s,138,1,Blocks.QUARTZ_SLAB);
			for(int z:new int[]{6,8,14,17}) {
				for(int x=4;x<=7;x++) p.stair(x*s,133,z,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
				p.put(7*s,134,z,Blocks.LANTERN);
			}
		}
	}

	// A tilted eyelid of nested arcs on a pivot. Clear sky separates the red iris from the upper bow.
	private static void lens(KingdomLot p) {
		for(int s:SIDES) {
			p.box(8*s,159,-2,10*s,172,1,BLOCK);
			p.box(8*s,163,2,9*s,172,2,BONE);
			p.box(9*s,166,3,9*s,173,3,COPPER);
			p.box(8*s,173,-1,10*s,178,1,MASON);
			p.box(9*s,176,-2,9*s,179,2,GOLD);
			for(int i=0;i<7;i++) {
				p.box((10+i)*s,169+i,-1,(10+i)*s,172+i,1,BLOCK);
				p.put((10+i)*s,171+i,2,SALT);
				p.put((10+i)*s,172+i,2,GOLD);
			}
			finial(p.at(16*s,0,0),178,12);
		}
		for(int i=-8;i<=8;i++) p.box(i,VAULT[Math.abs(i)]+1,-1,i,168,1,FOOT);
		p.box(-8,168,2,8,168,2,GOLD);
		p.box(-6,169,-1,6,171,1,BONE);
		for(int x=-16;x<=16;x++) {
			int u=Math.abs(x);
			int h=(int)Math.round(11*Math.cos(u*Math.PI/32));
			for(int s:SIDES) {
				int y=182+s*h;
				p.box(x,y-1,-1,x,y+1,1,SHADE);
				p.put(x,y,2,u%4==0?COPPER:GOLD);
				p.put(x,y+s,2,BONE);
				if(s>0 && u%4==0) {
					p.box(x,y+2,0,x,y+3,0,MASON);
					p.put(x,y+4,0,Blocks.QUARTZ_SLAB);
				}
			}
			if(u<=8) for(int v=-8;v<=8;v++) {
				int q=x*x+v*v;
				if(q>68) continue;
				int y=182+v;
				Block b=q>=53?COPPER:q>=42?GOLD:q>=27?ROSE:RUBY;
				p.box(x,y,-1,x,y,1,b);
				if(q<42) p.put(x,y,0,q<26?FIRE:ICE);
				if(u*6+v*v<=24) p.put(x,y,2,INK);
				if(x==1 && v==2) p.put(x,y,3,ICE);
			}
		}
	}
}
