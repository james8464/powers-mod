package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static com.powers.realm.worldgen.UnionCity.ease;

/** A hidden marsh around the prison oak. Local horizontal coordinates, absolute elevations. */
public final class Mire {
	public static final BlockPos CENTRE=new BlockPos(3200,71,2112);
	public static final BlockPos LANDING=CENTRE.offset(0,0,154);
	private static final int RIM=256;

	private Mire() {}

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
		grove(c);
		MireTrunk.paint(c);
		MireCrown.paint(c);
		MireHall.paint(c);
		c.put(0,71,154,Blocks.LODESTONE);
		return true;
	}

	static double centreline(int z) {
		return 12*Math.sin((z-64)*Math.PI/45)*ease((z-60)/35.);
	}

	private static double trail(int x,int z) {
		double bend=centreline(z);
		return Math.hypot(x-bend,Math.max(0,Math.abs(z-91)-65));
	}

	static int grade(int x,int z) {
		double r=Math.hypot(x,z);
		if (r>=RIM) return 64;
		double d=trail(x,z);
		double bog=69+5*noise(x,z,21)+2*noise(x,z,6);
		double bank=ease((z-82)/38.)*ease((d-5)/16)*ease((58-d)/22);
		double rim=ease((r-155)/30);
		double hill=bog+bank*(17+11*noise(x,z,27))+rim*(23+13*noise(x,z,31));
		double rise=ease((z-90)/22.)*ease((145-z)/24.);
		double y=71+5*rise+(hill-71-5*rise)*ease((d-4)/9)*ease((r-32)/26);
		return (int)Math.round(64+(Math.max(66,y)-64)*ease((RIM-r)/40));
	}

	private static void ground(KingdomCanvas c,int x,int y,int z) {
		int n=hash(x,z);
		c.put(x,-32,z,Blocks.BEDROCK);
		c.box(x,59,z,x,y-3,z,Blocks.STONE);
		c.box(x,y-2,z,x,y-1,z,Blocks.DIRT);
		if (y<70 && Math.hypot(x,z)<186) {
			c.put(x,y,z,n%4==0?Blocks.CLAY:Blocks.MUD);
			c.box(x,y+1,z,x,70,z,Blocks.WATER);
			if (n%11==0 && y>=68) c.put(x,71,z,Blocks.LILY_PAD);
			return;
		}
		double d=trail(x,z);
		if (d<2+n%4*.36) {
			c.put(x,y,z,n%9==0?Blocks.CALCITE:n%3==0?Blocks.GRAVEL:n%5==0?Blocks.COARSE_DIRT:Blocks.DIRT_PATH);
			return;
		}
		c.put(x,y,z,noise(x,z,5)>.15?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		if (d>3 && n%5==0 && x*x+z*z>900) c.put(x,y+1,z,n%7==0?Blocks.RED_MUSHROOM:Blocks.FERN);
	}

	private static void grove(KingdomCanvas c) {
		for (int i=Math.floorDiv(c.minX-13,8);i*8<=c.minX+22;i++)
			for (int j=Math.floorDiv(c.minZ-13,8);j*8<=c.minZ+22;j++) {
				int n=hash(i,j),x=i*8+n%6,z=j*8+n/7%6;
				double r=Math.hypot(x,z);
				if(r<64 || r>209 || trail(x,z)<4 || n%6==0) continue;
				int floor=grade(x,z), top=floor+10+n%13;
				if(floor<68) continue;
				for(int a=-6;a<=6;a++) for(int b=-6;b<=6;b++) {
					int q=a*a+b*b,k=hash(x+a,z+b);
					if(q>25+k%12) continue;
					int low=top-3-k%3+q/12;
					c.box(x+a,low,z+b,x+a,top+3-q/10,z+b,Blocks.MANGROVE_LEAVES);
					if(q>14 && k%9==0 && trail(x+a,z+b)>3)
						c.box(x+a,low-1-k%5,z+b,x+a,low-1,z+b,Blocks.PALE_HANGING_MOSS);
				}
				c.box(x,floor+1,z,x,top-1,z,Blocks.OAK_LOG);
				int s=n%2==0?1:-1;
				c.box(x+s,top-7,z,x+s,top-3,z,Blocks.OAK_WOOD);
				c.box(x,top-6,z+s,x,top-3,z+s,Blocks.OAK_WOOD);
				c.box(x,top-5,z+2*s,x,top-3,z+2*s,Blocks.OAK_WOOD);
				for(int k=0;k<4;k++) {
					int dx=k==0?1:k==1?-1:0,dz=k==2?1:k==3?-1:0;
					int length=2+hash(x+k,z)%2;
					for(int t=1;t<=length;t++) {
						int a=x+t*dx,b=z+t*dz;
						if (trail(a,b)<3) break;
						int y=grade(a,b),high=floor+length-t+1;
						if(y>=high) break;
						c.box(a,y+1,b,a,high,b,t==1?Blocks.OAK_WOOD:Blocks.MANGROVE_ROOTS);
					}
				}
			}
	}
}
