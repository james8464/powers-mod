package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** A glacial tarn below the fallen archive. Local horizontal coordinates, absolute elevations. */
public final class ScarletWood {
	public static final BlockPos CENTRE=new BlockPos(2304,83,2112);
	public static final BlockPos LANDING=CENTRE.offset(0,0,54);
	private static final int RIM=348;

	private ScarletWood() {}

	public static double weight(double x,double z) {
		double a=x-CENTRE.getX(), b=z-CENTRE.getZ();
		if (Math.abs(a)>=RIM || Math.abs(b)>=RIM) return 0;
		return ease((RIM-Math.hypot(a,b))/58);
	}

	static boolean paint(RealmLandscape land) {
		int a=land.minX-CENTRE.getX(), b=land.minZ-CENTRE.getZ();
		if (land.realm!=RealmAtlas.BETWEEN || a>=RIM || b>=RIM || a+15<=-RIM || b+15<=-RIM) return false;
		var c=new KingdomCanvas(0,a,b,(x,y,z,s)->land.state(CENTRE.getX()+x,y,CENTRE.getZ()+z,s));
		for(int x=a;x<a+16;x++) for(int z=b;z<b+16;z++) {
			int y=grade(x,z);
			if(y<=64) StillSea.column(land,CENTRE.getX()+x,CENTRE.getZ()+z,72);
			else ground(c,x,y,z);
		}
		trees(c);
		orchard(c);
		ScarletStudy.paint(c);
		ScarletLodge.paint(c);
		FirstHearth.build(c);
		PetitionWalk.paint(c);
		VacantChair.paint(c);
		WoodWatch.build(c);
		ScarletLift.paint(c);
		ScarletEngine.paint(c);
		WardDescent.paint(c);
		QuietWard.paint(c);
		HeartForge.paint(c);
		StaffDescent.paint(c);
		SkyVault.paint(c);
		VaultPassage.paint(c);
		ExchangeRoad.paint(c);
		LensHill.paint(c);
		MarketSpur.paint(c);
		return true;
	}

	private static double court(int x,int z) {
		return Math.max(Math.abs(x)-28,Math.abs(z+10)-28);
	}

	private static double library(int x,int z) {
		return Math.max(Math.abs(x+89)-31,Math.abs(z-54)-29);
	}

	private static double road(int x,int z) {
		return Math.min(Math.hypot(Math.max(0,Math.abs(x+29)-29),z-54-4*Math.sin(Math.PI*x/29)),
				Math.hypot(x-3*Math.sin(Math.PI*(z-18)/36),Math.max(0,Math.abs(z-36)-18)));
	}

	static int grade(int x,int z) {
		double r=Math.hypot(x,z);
		if(r>=RIM) return 64;
		if(court(x,z)<=0) return (int)Math.round(ScarletLift.bank(x,z,83));
		if(library(x,z)<=0) return 93;
		double hill=noise(x-51,z,49), stone=noise(x,z,16);
		double peaks=ease((r-110)/109)*(74+49*hill+11*stone+UnionRidge.relief(x,z));
		double tarn=Math.hypot((x-24)/104.,(z-132)/50.)+.12*stone;
		double hollow=26*ease((1.27-tarn)/.55);
		double y=86+hill*12+stone*4+noise(x,z,7)*2+peaks-hollow;
		y=93+(y-93)*ease(library(x,z)/26);
		y=83+(y-83)*ease(court(x,z)/22);
		if (r<120) {
			double lane=83+10*ease((-x-6)/49.);
			y=lane+(y-lane)*ease((road(x,z)-4)/17);
		}
		// Lift the far bank before the water mask ends so a low saddle cannot spill.
		double shore=Math.hypot(x-24,z-132);
		if (shore>112 && shore<158) y=Math.max(y,81-Math.abs(135-shore)*.52);
		y=MarketSpur.contour(x,z,y);
		y=FirstHearth.contour(x,z,LensHill.contour(x,z,ExchangeRoad.contour(x,z,y)));
		y=ScarletLift.bank(x,z,WoodWatch.contour(x,z,PetitionWalk.contour(x,z,y)));
		return (int)Math.round(64+(Math.max(67,y)-64)*ease((RIM-r)/65));
	}

	private static boolean lake(int x,int z) {
		return Math.hypot(x-24,z-132)<135;
	}

	private static void ground(KingdomCanvas c,int x,int y,int z) {
		int seed=hash(x,z);
		c.put(x,-32,z,Blocks.BEDROCK);
		c.box(x,59,z,x,y-3,z,Blocks.STONE);
		if(y<=78 && lake(x,z)) {
			c.box(x,y-2,z,x,y,z,seed%7==0?Blocks.CLAY:Blocks.GRAVEL);
			if(y<78) {
				c.box(x,y+1,z,x,78,z,Blocks.WATER);
				if(y>=75 && seed%9==0 && noise(x,z,9)>.14) c.put(x,79,z,Blocks.LILY_PAD);
			} else if (seed%4==1) c.put(x,79,z,seed%3==0?Blocks.MOSSY_COBBLESTONE:Blocks.ANDESITE);
			return;
		}
		if(y>112) {
			UnionRidge.stone(c,x,y,z,y-82+noise(x,z,12)*7);
			return;
		}
		c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		double distance=road(x,z);
		boolean road=distance<1.65+seed%4*.2;
		c.put(x,y,z,road?(seed%5==0?Blocks.GRAVEL:seed%3==0?Blocks.COARSE_DIRT:Blocks.PACKED_MUD):Blocks.GRASS_BLOCK);
		if (x< -6 && x> -56 && distance<=2.5 && grade(x+1,z)<y) {
			c.stair(x,y,z,seed%5==0?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,net.minecraft.core.Direction.WEST);
		} else if (lake(x,z) && y>=79 && y<=82 && distance>5 && library(x,z)>0 && court(x,z)>0) {
			double bank=noise(x+27,z-11,6);
			if (bank>.21) {
				c.put(x,y,z,seed%3==0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
				if(seed%3!=1) c.put(x,y+1,z,bank>.5?Blocks.OAK_LEAVES:Blocks.FERN);
			} else if (bank<-.35) {
				c.put(x,y,z,seed%3==0?Blocks.GRAVEL:Blocks.ANDESITE);
				if(bank<-.58) c.put(x,y+1,z,seed%5==0?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE);
			}
		} else if (Math.abs(x)<=2 && Math.abs(z-54)<=2) {
			c.put(x,y,z,x==0 && z==54?Blocks.LODESTONE:Blocks.MOSSY_STONE_BRICKS);
		} else if (!road && distance>3 && court(x,z)>0 && library(x,z)>0 && seed%5==0)
			c.put(x,y+1,z,seed%9==0?Blocks.POPPY:Blocks.SHORT_GRASS);
	}

	// The old sheltered orchard has outlived the west wall.
	private static void orchard(KingdomCanvas c) {
		if (!c.near(-121,24,-55,85)) return;
		for (int x=Math.max(c.minX,-119);x<=Math.min(c.minX+15,-58);x++)
			for(int z=Math.max(c.minZ,25);z<=Math.min(c.minZ+15,82);z++) {
				if (x< -85 && x> -115 && z>34 && z<78 || Math.abs(z-54)<7 || x>=-71 && z<66 && z>54) continue;
				double patch=noise(x-3,z,5);
				int n=hash(x,z);
				if(patch>.34) c.put(x,93,z,n%6==0?Blocks.COARSE_DIRT:Blocks.MOSS_BLOCK);
				if(patch>.42 || n%6==0)
					c.put(x,94,z,n%7==0?Blocks.POPPY:n%5==0?Blocks.FERN:Blocks.SHORT_GRASS);
			}
		UnionRoad.tree(c,-65,93,39,10,false);
		UnionRoad.tree(c,-75,93,33,13,true);
		UnionRoad.tree(c,-61,93,73,11,false);
		UnionRoad.tree(c,-81,93,78,9,false);
		UnionRoad.tree(c,-114,93,31,14,true);
		UnionRoad.tree(c,-105,93,80,10,false);
		for (int x=-77;x<=-62;x++) {
			if (x==-72 || x==-71) continue;
			c.put(x,94,44,x%4==0?Blocks.MOSSY_STONE_BRICKS:Blocks.MOSSY_COBBLESTONE);
			if (x< -74 || x> -66) c.put(x,95,44,Blocks.OAK_LEAVES);
		}
	}

	private static void trees(KingdomCanvas c) {
		for (int i=Math.floorDiv(c.minX-4,7);i<=Math.floorDiv(c.minX+19,7);i++)
			for (int j=Math.floorDiv(c.minZ-4,7);j<=Math.floorDiv(c.minZ+19,7);j++) {
				int seed=hash(i-527,j);
				int x=i*7+seed%6,z=j*7+(seed>>9)%6;
				if (PetitionWalk.clearing(x,z) || MarketSpur.clearing(x,z) || LensHill.clearing(x,z) || ExchangeRoad.clearing(x,z) || WoodWatch.clearing(x,z) || FirstHearth.clearing(x,z) || road(x,z)<6 || court(x,z)<5 || library(x,z)<5 || !c.near(x-4,z-4,x+4,z+4)) continue;
				int y=grade(x,z);
				if(y<80 || y>112 || Math.abs(grade(x+1,z)-grade(x-1,z))>4
						|| Math.abs(grade(x,z+1)-grade(x,z-1))>4) continue;
				double grove=noise(x-19,z,21)+noise(x,z,7)*.45;
				if (grove<-.32 || seed%11==0) continue;
				if (grove<-.12 || seed%9==1) {
					c.put(x,y+1,z,Blocks.OAK_LOG);
					c.put(x,y+2,z,Blocks.OAK_LEAVES);
					for (int u=-1;u<=1;u++) for(int v=-1;v<=1;v++)
						if (Math.abs(u)+Math.abs(v)==1 && grade(x+u,z+v)==y)
							c.put(x+u,y+1,z,Blocks.OAK_LEAVES);
				} else if (y>97 || seed%4==1) UnionWoods.spruce(c,x,y,z,11+(seed>>4)%13);
				else UnionRoad.tree(c,x,z,y,8+(seed>>6)%8,seed%7==1);
			}
	}
}
