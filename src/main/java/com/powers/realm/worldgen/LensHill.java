package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** A saddle between the two northern watches, reached from the east shoulder of the lift. */
public final class LensHill {
	private static final int X=24,Z=-149;
	public static final BlockPos EYE=ScarletWood.CENTRE.offset(X,49,Z);
	private LensHill() {}

	static double contour(int x,int z,double wild) {
		int a=x-X,b=z-Z;
		if (Math.abs(a)>89 || b< -74 || b>125) return wild;
		double dx=Math.max(0,Math.abs(a)-51), dz=Math.max(0,Math.max(-34-b,b-28));
		double edge=Math.hypot(dx,dz);
		double bank=132+(wild-132)*ease(edge/(29+8*noise(x,z,14)));
		if (b>=80) {
			double toe=ease((b-80)/19.)*ease((17-Math.abs(a))/11.)*ease((126-b)/7.);
			bank+=toe*(83-bank);
		}
		return LensStair.contour(a,b,bank);
	}

	static boolean clearing(int x,int z) {
		int a=x-X,b=z-Z;
		return Math.abs(a)<=56 && b>=-39 && b<=33 || LensStair.clearing(a,b)
				|| b>=96 && b<=124 && Math.abs(a)<=9;
	}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,X,Z,0);
		if(!p.near(-58,-34,58,122)) return;
		if(p.near(-51,-34,51,28)) {
			for(int a=Math.max(-51,c.minX-X);a<=Math.min(51,c.minX-X+15);a++)
				for(int b=Math.max(-34,c.minZ-Z);b<=Math.min(28,c.minZ-Z+15);b++) {
					int n=RealmLandscape.hash(a,b);
					boolean apron=b>=14 || Math.abs(a)>=24 && b>=23;
					p.put(a,132,b,apron && n%8==0?Blocks.ANDESITE:Blocks.STONE_BRICKS);
					p.put(a,133,b,Blocks.AIR);
					if((Math.abs(a)==51 || b==-34 || b==28 && Math.abs(a)>=23)) {
						if((a+b)%8==0) {
							p.box(a,133,b,a,134,b,Blocks.CHISELED_STONE_BRICKS);
							p.put(a,135,b,Blocks.LANTERN);
						} else p.put(a,133,b,Blocks.STONE_BRICK_WALL);
					}
				}
			if(p.near(-23,-33,23,13)) GlassKeep.paint(p);
			if(p.near(-50,-28,50,25)) LensWings.paint(p);
		}
		if(p.near(-22,14,22,101)) LensStair.paint(p);
		if(p.near(-58,14,58,65)) terraces(p);
		if(!p.near(-5,102,5,122)) return;
		for(int b=102;b<=122;b++) for(int a=-4;a<=4;a++) {
			int h=ScarletWood.grade(a+X,b+Z);
			if(Math.abs(a)==4 && b%7!=0) continue;
			p.put(a,h,b,Math.abs(a)==3?Blocks.ANDESITE:RealmLandscape.hash(a,b)%5==0?Blocks.COBBLESTONE:Blocks.STONE_BRICKS);
			p.put(a,h+1,b,Blocks.AIR);
			if(Math.abs(a)==4) {
				p.box(a,h+1,b,a,h+2,b,Blocks.OAK_FENCE);
				p.put(a,h+3,b,Blocks.LANTERN);
			}
		}
	}

	private static void terraces(KingdomLot p) {
		for(int side:new int[]{-1,1}) {
			for(int u=10;u<=50;u++) for(int z=15;z<=27;z++) {
				if(!p.near(side*u,z,side*u,z) || u>=24 && z<22) continue;
				int d=Math.abs(z-24);
				if(d<=2 && u<=39) {
					p.put(side*u,132,z,d==2?Blocks.POLISHED_DIORITE:d==0 && u%5==2?
							Blocks.CHISELED_COPPER.waxed().exposed():Blocks.POLISHED_ANDESITE);
				}
				if (u>11 && u<23 && z<22) {
					int q=(u-17)*(u-17)+(z-18)*(z-18);
					if(q<=12) {
						p.put(side*u,132,z,Blocks.MOSS_BLOCK);
						p.put(side*u,133,z,q>=8?Blocks.AZALEA_LEAVES:side<0?Blocks.POPPY:Blocks.WHITE_TULIP);
					}
				}
			}
			for(int u:new int[]{16,29,45}) {
				var seat=p.at(side*u,27,2);
				for(int a:new int[]{-3,3}) {
					seat.put(a,133,0,Blocks.CHISELED_TUFF_BRICKS);
					seat.put(a,134,0,Blocks.AZALEA_LEAVES);
					seat.put(a,135,0,side<0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
				}
				seat.box(-2,133,0,2,133,0,Blocks.DARK_OAK_PLANKS);
				for(int a=-2;a<=2;a++) seat.stair(a,133,1,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.NORTH);
			}
			// Ribbed retaining arcades follow the hill instead of ending on a sheer stone shelf.
			for(int u=23;u<=51;u++) {
				int x=side*u;
				if(!p.near(x,28,x,44)) continue;
				int d=Math.abs((u-23)%9-4),n=RealmLandscape.hash(x,67);
				int rise=d==4?0:d==3?3:d==2?5:6;
				for(int z=29;z<=(d==4?40:36);z++) {
					int y=ScarletWood.grade(x+X,z+Z);
					int cap=132-(z-29)*(d==4?1:2)-rise;
					if(y>cap || d!=4 && z>=35) continue;
					p.box(x,y,z,x,cap,z,d==4?Blocks.TUFF_BRICKS:Blocks.STONE_BRICKS);
					p.put(x,cap,z,d==4?Blocks.CHISELED_STONE_BRICKS:Blocks.MOSSY_STONE_BRICKS);
				}
				if(d<=2) {
					int count=2+n%6;
					p.box(x,132-count,30,x,132,30,Blocks.OAK_LEAVES);
					p.put(x,132,29,Blocks.OAK_LEAVES);
					p.put(x,133,30,n%4==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
				}
			}
			for(int[] tree:new int[][]{{31,47},{41,44},{50,54},{27,58},{39,57}}) {
				int a=side*tree[0], b=tree[1]+(side<0?0:3);
				if(!p.near(a-4,b-4,a+4,b+4)) continue;
				int h=ScarletWood.grade(X+a,Z+b);
				UnionRoad.tree(p.c,X+a,Z+b,h,8+tree[0]%6,false);
			}
		}
	}
}
