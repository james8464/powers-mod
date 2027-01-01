package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** The old weigh house sent a false arrival signal over the western ridge. */
public final class MarketSpur {
	private static final int X=-172,Z=-12;
	public static final BlockPos SCALE=ScarletWood.CENTRE.offset(X,10,Z);
	public static final BlockPos BELL=SCALE.offset(30,25,-11);

	private MarketSpur() {}

	private static double edge(int x,int z) {
		return Math.hypot(Math.max(0,Math.max(X-25-x,x+136)),Math.max(0,Math.abs(z-Z)-23));
	}

	static boolean clearing(int x,int z) {
		return x<-130 && edge(x,z)<7;
	}

	static double contour(int x,int z,double wild) {
		if(x>=-135 || x<X-56 || z< -76 || z>50) return wild;
		double distance=edge(x,z);
		if(distance>31) return wild;
		return 93+(wild-93)*UnionCity.ease(distance/(25+5*RealmLandscape.noise(x,z,12)));
	}

	static void paint(KingdomCanvas c) {
		if(!c.near(X-24,Z-22,-136,Z+22)) return;
		var p=new KingdomLot(c,X,Z,0);
		p.box(25,94,-22,36,94,22,Blocks.AIR);
		ScarletMarket.paint(p);
		p.put(0,93,0,Blocks.LODESTONE);
		if(!p.near(25,-22,36,22)) return;
		for(int x=25;x<=36;x++) for(int z=-18;z<=18;z++) {
			int a=Math.abs(z);
			if(a<=3) p.put(x,93,z,a==3?Blocks.POLISHED_DIORITE:a==2 && x%5==0?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.QUARTZ_BRICKS);
			else if(a<=6 || x==30) p.put(x,93,z,Blocks.STONE_BRICKS);
			else if(a>13 && RealmLandscape.noise(x,z,4)>.12) {
				p.put(x,93,z,Blocks.GRASS_BLOCK);
				p.put(x,94,z,(x+z)%4==0?Blocks.POPPY:Blocks.AZALEA_LEAVES);
			}
		}
		steeple(p.at(30,-11,0));
		var cart=p.at(30,9,0);
		cart.box(-3,95,-1,3,95,1,Blocks.DARK_OAK_PLANKS);
		for(int s:new int[]{-1,1}) {
			cart.box(s*2,94,-1,s*2,94,1,Blocks.POLISHED_BLACKSTONE);
			cart.box(s*3,96,0,s*3,98,0,Blocks.OAK_FENCE);
			cart.put(s*2,96,0,Blocks.COMPOSTER);
			cart.put(s*2,97,0,Blocks.AZALEA_LEAVES);
		}
		for(int i=-3;i<=3;i++) for(int j=-2;j<=2;j++)
			cart.put(i,99-Math.abs(j)/2,j,i%2==0?Blocks.WOOL.red():Blocks.WOOL.white());
	}

	private static void steeple(KingdomLot p) {
		var trim=Blocks.CUT_COPPER.waxed().exposed();
		p.box(-4,93,-4,4,94,4,Blocks.TUFF_BRICKS);
		for(int side=0;side<4;side++) {
			var f=p.at(0,0,side);
			f.box(-3,95,3,3,103,3,Blocks.BRICKS);
			f.box(-1,96,3,1,101,3,Blocks.STAINED_GLASS.red());
			f.box(-1,95,4,1,95,4,trim);
			for(int s:new int[]{-1,1}) {
				f.box(s*3,95,3,s*3,109,3,Blocks.POLISHED_TUFF);
				f.box(s*2,96,4,s*2,102,4,Blocks.SMOOTH_SANDSTONE);
				f.put(s*2,107,3,trim);
			}
			f.box(-4,103,4,4,103,4,trim);
			f.box(-3,108,3,3,108,3,Blocks.CHISELED_STONE_BRICKS);
		}
		p.box(-3,104,-3,3,104,3,Blocks.DARK_OAK_PLANKS);
		p.box(0,106,0,0,108,0,Blocks.IRON_CHAIN);
		p.box(-1,105,-1,1,105,1,Blocks.OCHRE_FROGLIGHT);
		p.put(0,106,0,Blocks.GOLD_BLOCK);
		for(int h=0;h<8;h++) {
			int w=4-h/2;
			p.box(-w,109+h,-w,w,109+h,w,h%2==0?Blocks.RED_NETHER_BRICKS:Blocks.NETHER_BRICKS);
		}
		p.put(0,117,0,trim);
		p.put(0,118,0,Blocks.GOLD_BLOCK);
	}
}
