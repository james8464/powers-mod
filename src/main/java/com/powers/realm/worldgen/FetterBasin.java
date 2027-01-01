package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** A ring of wind-cut shale behind the visor. Local horizontal coordinates, absolute elevations. */
public final class FetterBasin {
	public static final BlockPos CENTRE=new BlockPos(4016,80,2112);
	public static final BlockPos LANDING=CENTRE.offset(0,0,62);
	public static final BlockPos CRADLE=CENTRE.offset(0,6,-46);
	private static final int RIM=256;

	private FetterBasin() {}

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
		landmarks(c);
		return true;
	}

	static void landmarks(KingdomCanvas c) {
		effigies(c);
		FetterGate.paint(c);
		FetterCradle.paint(c);
		FetterSky.paint(c);
		c.put(0,80,62,Blocks.LODESTONE);
		c.put(0,86,-46,Blocks.LODESTONE);
	}

	static int grade(int x,int z) {
		double r=Math.hypot(x,z);
		double slope=ease((Math.max(Math.abs(x)-38,Math.abs(z)-76))/36.);
		double fold=r+noise(x,z,39)*19+noise(x,z,13)*7;
		double ridge=ease((fold-72)/56)*ease((217-fold)/67);
		double height=80+slope*(8*noise(x,z,25)+3*noise(x,z,7)+
				ridge*(58+27*noise(x+85,z,37)+12*noise(x,z,10)));
		return (int)Math.round(64+(height-64)*ease((RIM-r)/56));
	}

	private static void ground(KingdomCanvas c,int x,int y,int z) {
		c.put(x,-32,z,Blocks.BEDROCK);
		c.box(x,59,z,x,y-6,z,Blocks.STONE);
		double band=noise(x,z,17)*3+noise(x,z,6);
		for(int i=y-5;i<=y;i++) {
			double a=i+band;
			var rock=a>120?Blocks.DEEPSLATE:a>111?Blocks.TUFF:a>96?Blocks.ANDESITE:
					a>90?Blocks.TUFF:a>85?Blocks.GRANITE:Blocks.TERRACOTTA;
			if(i==y && a<86) rock=band<-.8?Blocks.GRANITE:band<.6?Blocks.DYED_TERRACOTTA.white():Blocks.TERRACOTTA;
			c.put(x,i,z,rock);
		}
		if(z>-26 && z<44 && Math.abs(x-7*Math.sin(z*.095))<2.8+band*.5)
			c.put(x,y,z,band<0?Blocks.POLISHED_GRANITE:Blocks.DYED_TERRACOTTA.red());
	}

	// Carved silhouettes. No entities to tick, release or accidentally kill.
	private static void effigies(KingdomCanvas c) {
		for(int i=Math.floorDiv(c.minX-13,13);i*13<=c.minX+17;i++)
			for(int j=Math.floorDiv(c.minZ-13,13);j*13<=c.minZ+17;j++) {
				int n=hash(i,j), x=i*13+3+n%7, z=j*13+3+(n/7)%7;
				if(!c.near(x-2,z-2,x+2,z+2) || Math.hypot(x,z)>105
						|| Math.abs(x)<29 && Math.abs(z)>21 || Math.abs(x-7*Math.sin(z*.095))<7
						|| Math.abs(Math.abs(x)-30)<10 && Math.abs(Math.abs(z)-30)<10) continue;
				int y=grade(x,z);
				var clay=Blocks.DYED_TERRACOTTA;
				var glass=Blocks.STAINED_GLASS;
				var coat=switch(n%5) {
					case 0 -> clay.cyan();
					case 1 -> clay.green();
					case 2 -> clay.red();
					case 3 -> clay.blue();
					default -> clay.yellow();
				};
				c.box(x-1,y-3,z-1,x+1,y,z+1,Blocks.TUFF);
				c.box(x,y+1,z,x,y+2,z,Blocks.POLISHED_BLACKSTONE);
				c.put(x,y+3,z,coat);
				int hand=n%2==0?1:-1;
				c.put(x-hand,y+3,z,coat);
				c.put(x+hand,y+3,z,coat);
				c.put(x+hand,y+2,z,Blocks.POLISHED_TUFF);
				c.put(x-hand,y+3,z+(z>0?-1:1),glass.lightBlue());
				c.put(x,y+4,z,Blocks.SEA_LANTERN);
				c.put(x,y+4,z+(z>0?-1:1),glass.cyan());
			}
	}
}
