package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The village lane crosses the low point between the two courthouse flights. */
final class PetitionWalk {
	private static final Block STONE=Blocks.STONE_BRICKS, CAP=Blocks.SMOOTH_STONE;
	private static final Block POST=Blocks.DARK_OAK_WOOD, PIN=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};

	private PetitionWalk() {}

	static double contour(int x,int z,double wild) {
		if(x<29 || x>60 || z< -37 || z>40) return wild;
		double edge=Math.max(0,Math.max(Math.abs(x-42)-11, -26-z));
		if(z<=-7) return wild+(88-wild)*UnionCity.ease((12-edge)/12.)*UnionCity.ease((x-28)/3.);
		double bank=84+4*UnionCity.ease((3-z)/10.)+3*UnionCity.ease((z-16)/9.);
		double reach=UnionCity.ease((13-Math.abs(x-42))/8.)*UnionCity.ease((40-z)/10.);
		if(z<1) reach=Math.max(reach,UnionCity.ease((1-z)/8.)*UnionCity.ease((x-28)/3.));
		return wild+(bank-wild)*reach;
	}

	static boolean clearing(int x,int z) {
		return z<0 ? x>=26 && x<=58 && z>=-31 : z<=35 && x>=32 && x<=52;
	}

	private static void crossingLantern(KingdomLot p) {
		for(int side:SIDES) {
			int x=3*side;
			p.box(x,94,3,x,95,15,POST);
			for(int z:new int[]{2,16}) {
				int inward=z==2?1:-1;
				p.line(x,90,z,x,94,z+4*inward,POST);
				p.put(x,91,z,PIN);
			}
			p.box(x,95,6,x,95,12,Blocks.RED_NETHER_BRICKS);
			p.box(x,95,7,x,96,11,POST);
			p.put(x,95,9,PIN);
			p.put(x,94,9,Blocks.IRON_CHAIN);
			p.hanging(x,93,9);
		}
		for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
			int ring=Math.max(Math.abs(x),Math.abs(z));
			if(ring==2) {
				p.box(x,98,z+9,x,99,z+9,POST);
				Block face=x*z!=0?POST:x==0||z==0?Blocks.STAINED_GLASS.orange():PIN;
				p.box(x,100,z+9,x,101,z+9,face);
			} else p.box(x,99,z+9,x,101,z+9,Blocks.AIR);
		}
		p.box(0,99,9,0,101,9,Blocks.OCHRE_FROGLIGHT);
		for(int i=3;i>=0;i--) p.box(-i,105-i,9-i,i,105-i,9+i,i==3?POST:i==1?PIN:Blocks.RED_NETHER_BRICKS);
		p.put(0,106,9,Blocks.DARK_OAK_FENCE);
		p.put(0,107,9,Blocks.LANTERN);
	}

	static void paint(KingdomCanvas c) {
		if(!c.near(35,-6,49,30)) return;
		var p=new KingdomLot(c,42,0,0);
		for(int z=-6;z<=29;z++) {
			int y=84+Math.clamp(-z,0,4)+Math.clamp(z-17,0,3);
			for(int x=-3;x<=3;x++) {
				p.box(x,y-3,z,x,y-1,z,STONE);
				p.box(x,y+1,z,x,93,z,Blocks.AIR);
				if(z>=-4 && z<=-1 || z>=18 && z<=20)
					p.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,z<0?Direction.NORTH:Direction.SOUTH);
				else p.put(x,y,z,Math.abs(x)==2?Blocks.DYED_TERRACOTTA.red():
						Math.abs(x)==3?STONE:Math.abs(x)==1 && z%6==0?Blocks.CHISELED_STONE_BRICKS:CAP);
			}
			if(z>25) continue;
			for(int s:SIDES) {
				p.put(s*3,95,z,POST);
				p.put(s*4,95,z,Blocks.STONE_BRICK_SLAB);
				for(int k=0;k<=4;k++) {
					int top=100-k;
					Block tile=z==25 || z==-6?Blocks.DARK_OAK_STAIRS:k==4 || z==24 || z==-5?
							Blocks.RED_NETHER_BRICK_STAIRS:Blocks.BRICK_STAIRS;
					if(k!=0) p.stair(k*s,top,z,tile,s<0?Direction.EAST:Direction.WEST);
					p.put(k*s,top-1,z,Blocks.DYED_TERRACOTTA.red());
				}
			}
			p.put(0,100,z,z%6==0?PIN:Blocks.BRICK_SLAB);
		}
		for(int z:new int[]{-4,2,16,23}) {
			int base=z<0?88:z>20?87:84;
			for(int side:SIDES) {
				int x=side*3;
				p.box(x,base,z,x,94,z,Blocks.POLISHED_ANDESITE);
				p.box(x+side,base-3,z,x+side,base+1,z,Blocks.MOSSY_STONE_BRICKS);
				p.put(x+side,base+2,z,Blocks.CHISELED_STONE_BRICKS);
				p.stair(x+side,base+3,z,Blocks.STONE_BRICK_STAIRS,side<0?Direction.EAST:Direction.WEST);
				for(int sign:SIDES) {
					p.put(x,94,z+sign,STONE);
					p.corbel(x,93,z+sign,Blocks.STONE_BRICK_STAIRS,sign<0?Direction.SOUTH:Direction.NORTH);
				}
				p.put(x,94,z,PIN);
				p.put(x+side,94,z,Blocks.CHISELED_STONE_BRICKS);
				p.hanging(x+side,93,z);
				p.line(x,95,z,0,98,z,POST);
			}
			p.box(-3,95,z,3,95,z,POST);
			p.put(0,94,z,Blocks.IRON_CHAIN);
			p.hanging(0,93,z);
		}
		crossingLantern(p);
		// Clerks sit at the south end, away from the chair and the traffic.
		for(int s:SIDES) {
			p.box(3*s,88,24,3*s,88,28,Blocks.SPRUCE_PLANKS);
			p.box(3*s,89,24,3*s,89,28,Blocks.FLOWERING_AZALEA_LEAVES);
			for(int z=25;z<=27;z++) p.stair(2*s,88,z,Blocks.OAK_STAIRS,s<0?Direction.WEST:Direction.EAST);
			p.put(2*s,88,24,POST);
			p.put(2*s,89,24,Blocks.LANTERN);
			p.put(2*s,88,28,Blocks.CHISELED_STONE_BRICKS);
			p.put(2*s,89,28,s<0?Blocks.POTTED_RED_TULIP:Blocks.POTTED_FERN);
		}
	}
}
