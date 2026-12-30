package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The west stack carries most of the weight. A thin remnant of harder stone
 * reaches over the cleft, broader where the softer east shoulder has slipped. */
final class RiverCrag {
	private RiverCrag() {}

	// Elevation and depth along a section through the old valley, every five metres.
	private static final int[] CROWN={102,121,138,154,161,183,187,176,171,168,171,167,160,153,149,157,155,139,130,116,97};
	private static final int[] FLANK={2,9,13,14,19,22,21,17,13,10,9,12,13,16,17,15,14,12,9,6,1};

	private static double profile(int[] points,double u) {
		double offset=Math.clamp((u+50)/5.,0.,19.9999);
		int a=(int)offset;
		return points[a]+(points[a+1]-points[a])*(offset-a);
	}

	static boolean site(int x,int z) {
		return x>=-126 && x<=-11 && z>=-181 && z<=-112;
	}

	static void paint(KingdomCanvas c) {
		for (int x=c.minX;x<=c.minX+15;x++) for (int z=c.minZ;z<=c.minZ+15;z++) {
			if (!site(x,z)) continue;
			double grain=noise(x,z,6),chip=noise(x+17,z-9,3);
			double u=x+68+grain*1.9+chip;
			double v=z+146-u*.19-4*Math.sin(u*.145)+grain;
			double width=profile(FLANK,u)+chip*1.5;
			if (Math.abs(u)>50 || Math.abs(v)>=width) continue;
			int toe=RiverWorks.surface(x,z);
			double lip=Math.max(0,Math.abs(v)-width*.46);
			int top=(int)Math.round(profile(CROWN,u)+grain*4+chip*2-.46*Math.abs(v)-lip*lip*.46);
			if (top<=toe+1) continue;
			double breach=u-1+grain*2-.17*v;
			int opening=(int)Math.floor(146-.052*breach*breach-.17*Math.abs(v)+3*grain);
			int bottom=Math.max(toe,opening);
			if (top<bottom+3) continue;
			double tilt=.13*x-.18*z+grain*3;
			for (int y=bottom;y<top;y++) {
				double course=y-tilt;
				Block stone=course<104?Blocks.TUFF:course<111?Blocks.ANDESITE:course<117?Blocks.GRANITE:
						course<130?Blocks.STONE:course<134?Blocks.DIORITE:course<149?Blocks.ANDESITE:
						course<153?Blocks.TUFF:course<159?Blocks.GRANITE:Blocks.STONE;
				if (y==bottom && bottom>toe) stone=grain>.1?Blocks.COBBLED_DEEPSLATE:Blocks.TUFF;
				c.put(x,y,z,stone);
			}
			boolean green=lip<2 || chip>.3;
			c.put(x,top,z,green?Blocks.MOSS_BLOCK:grain<-.27?Blocks.COBBLESTONE:Blocks.ANDESITE);
			if (green && hash(x,z)%7==0) c.put(x,top+1,z,chip>.5?Blocks.OAK_LEAVES:Blocks.FERN);
			if (bottom>toe+6 && v>4 && grain<-.12) {
				int h=Math.min(bottom-toe-2,1+hash(x,z)%5);
				c.box(x,bottom-h,z,x,bottom-1,z,Blocks.AZALEA_LEAVES);
			}
		}
	}
}
