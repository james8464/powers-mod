package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionCity.ease;

/** The west relay sits on a spur above the orchard. Follow the brass kerb from the lift. */
public final class ExchangeRoad {
	private static final int X=-108, Z=-30;
	public static final BlockPos DIAL=ScarletWood.CENTRE.offset(X,10,Z+18);
	private ExchangeRoad() {}

	private static double edge(int x,int z) {
		return Math.hypot(Math.max(0,Math.abs(x-X)-28),Math.max(0,Math.abs(z-Z-3)-31));
	}

	static int lane(int x) {
		return -12+(int)Math.round(4*Math.sin((x+81)*Math.PI/29));
	}

	private static double distance(int x,int z) {
		return Math.hypot(Math.max(0,Math.abs(x+53)-28),z-lane(x));
	}

	static boolean clearing(int x,int z) {
		return spring(x,z)<15 || x< -18 && (edge(x,z)<6 || distance(x,z)<9 || Math.abs(x-X)<8 && z>3 && z<26);
	}

	static double contour(int x,int z,double wild) {
		if (x> -28 || z>26 || x< -160 || z< -82) return wild;
		double e=edge(x,z);
		double bank=93+(wild-93)*ease(e/21);
		if(z>=4 && z<=25) bank=93+(bank-93)*ease((Math.abs(x-X)-4)/8.);
		double grade=83+10*ease((-x-29)/48.);
		double court=92+(bank-92)*ease((spring(x,z)-10)/8);
		return grade+(court-grade)*ease((distance(x,z)-4)/6);
	}

	static void paint(KingdomCanvas c) {
		if(!c.near(-136,-58,-23,25)) return;
		if(c.near(-78,-7,-52,18)) fountain(new KingdomLot(c,-65,5,0));
		var lot=new KingdomLot(c,X,Z,0);
		if(lot.near(-23,-27,23,1)) ScarletExchange.paint(lot);
		if(lot.near(-27,2,27,33)) ScarletParterre.paint(lot);
		for(int x=Math.max(-80,c.minX);x<=Math.min(-25,c.minX+15);x++) {
			int z=lane(x),y=ScarletWood.grade(x,z);
			for (int a=-3;a<=3;a++) {
				int n=RealmLandscape.hash(x,z+a);
				c.put(x,y+1,z+a,Blocks.AIR);
				if(Math.abs(a)==3) {
					c.put(x,y,z+a,n%7==0?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.TUFF_BRICKS);
				} else if (y>ScarletWood.grade(x+1,z+a)) {
					c.stair(x,y,z+a,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
				} else c.put(x,y,z+a,n%6==0?Blocks.ANDESITE:n%3==0?Blocks.STONE_BRICKS:Blocks.SMOOTH_STONE);
			}
			if(x%11==0) for(int a:new int[]{-4,4}) {
				c.box(x,y,z+a,x,y+1,z+a,Blocks.CHISELED_TUFF_BRICKS);
				c.put(x,y+2,z+a,Blocks.LANTERN);
			}
		}
		for(int z=4;z<=25;z++) for(int a=-2;a<=2;a++) {
			c.put(X+a,93,z,Math.abs(a)==2?Blocks.MOSSY_STONE_BRICKS:Blocks.GRAVEL);
			c.put(X+a,94,z,Blocks.AIR);
		}
	}

	private static double spring(int x,int z) {
		return Math.hypot(x+65,z-5);
	}

	private static void fountain(KingdomLot p) {
		var rim=Blocks.POLISHED_DIORITE;
		var stud=Blocks.CHISELED_COPPER.waxed().exposed();
		for(int x=-10;x<=10;x++) for(int z=-11;z<=10;z++) {
			int d=x*x+z*z;
			if(d>100 && !(z<0 && Math.abs(x)<=3)) continue;
			int y=ScarletWood.grade(x-65,z+5), n=RealmLandscape.hash(x,z);
			p.put(x,y+1,z,Blocks.AIR);
			p.put(x,y,z,d<=18?Blocks.DARK_PRISMARINE:d>=80 && Math.abs(x)>3?Blocks.STONE_BRICKS:
					n%6==0?Blocks.QUARTZ_BRICKS:n%5==0?Blocks.CALCITE:rim);
			if(d<=18) p.put(x,93,z,d==10?Blocks.SEA_LANTERN:Blocks.WATER);
			if(d>18 && d<=30) p.put(x,93,z,d==25?Blocks.CHISELED_STONE_BRICKS:rim);
		}
		p.box(0,93,0,0,100,0,Blocks.CHISELED_QUARTZ_BLOCK);
		p.put(0,100,0,Blocks.REDSTONE_BLOCK);
		p.put(0,101,0,stud);
		p.put(0,102,0,Blocks.LANTERN);
		for(int i=0;i<4;i++) {
			var face=p.at(0,0,i);
			face.put(0,93,3,Blocks.SEA_LANTERN);
			face.put(0,93,5,stud);
			face.box(-1,94,0,1,96,1,Blocks.STONE_BRICKS);
			face.put(0,95,1,stud);
			face.box(-1,97,1,1,97,1,rim);
			face.put(0,99,1,rim);
			face.put(0,100,1,Blocks.COPPER_GRATE.waxed().exposed());
			face.stair(0,101,1,Blocks.QUARTZ_STAIRS,Direction.NORTH);
			face.put(1,96,1,stud);
			face.put(1,95,1,Blocks.CHISELED_STONE_BRICKS);
			face.put(1,94,1,Blocks.POLISHED_TUFF);
			face.put(0,98,1,Blocks.WATER);
			face.put(1,98,1,rim);
			for(int y=94;y<=98;y++) face.fallingWater(0,y,2);
			face.box(5,93,5,6,93,6,Blocks.AZALEA_LEAVES);
			face.box(5,94,5,6,94,6,Blocks.FLOWERING_AZALEA_LEAVES);
			face.box(6,93,6,6,95,6,Blocks.TUFF_BRICK_WALL);
			face.put(6,96,6,stud);
			face.box(6,97,6,6,98,6,Blocks.DARK_OAK_FENCE);
			face.box(4,99,6,8,99,6,Blocks.POLISHED_DIORITE_SLAB);
			face.put(6,99,6,rim);
			face.put(6,100,6,Blocks.POLISHED_DIORITE_SLAB);
			for(int a:new int[]{4,8}) {
				face.put(a,98,6,Blocks.IRON_CHAIN);
				face.hanging(a,97,6);
			}
			if(i==2) continue;
			face.box(-2,93,8,2,93,8,Blocks.SPRUCE_SLAB);
			face.box(-2,93,9,2,93,9,Blocks.SPRUCE_PLANKS);
			face.box(-2,94,9,2,94,9,Blocks.SPRUCE_SLAB);
		}
	}
}
