package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The dark shelf in front of the temple. Two quartz piers survive from
 * the outer porch. The west one has lost its foot to a rockfall. */
final class LastOverhang {
	// Underside of the outer lip, west to east. A short, deep cleft above
	// the green window splits the eastern spur from the long central slab.
	private static final int[] LIP={
			10,11,11,13,12,14,14,15,17,17,16,16,15,18,
			18,20,20,21,20,20,22,22,21,22,23,23,23,
			22,
			22,23,22,20,20,19,20,22,25,24,21,18,17,
			17,16,14,14,15,16,13,13,12,11,11,10,10,9
	};

	private LastOverhang() {}

	static void cliff(KingdomCanvas c,int x,int z,int floor,int roof,int top,double inset,double grain,int seed) {
		int side=Math.abs(x);
		if (side>=15 && z<58) {
			// Loose scree buries the vertical join behind the old lamp piers.
			int rise=Math.min(21,side-14+(int)Math.round(grain*4))-(z-50)*2;
			if (rise>0) {
				floor+=rise;
				c.box(x,floor-rise,z,x,floor-1,z,grain<0?Blocks.TUFF:Blocks.ANDESITE);
				c.put(x,floor,z,grain<-.15?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE);
			}
		}
		if (floor>=roof-1) return;
		int depth=(int)Math.floor(inset);
		int arch=LIP[x+27]+Math.max(0,depth-4)/2+Math.max(0,54-z);
		int y=Math.max(floor+1,Math.min(roof,arch));
		double wet=noise(x-7,z,4)+grain*.42;
		if (y<roof) c.box(x,y,z,x,roof-1,z,Blocks.TUFF);
		if (depth<4) {
			// Fractured, moss-covered edge. Leave some of the seam visible
			// through the face, with a darker underside under the projection.
			int split=y+2+(int)Math.round(grain*2);
			for (int i=y;i<top;i++) {
				double damp=wet+.15*noise(x+i,z,3);
				c.put(x,i,z,i==split?Blocks.TUFF:damp>.21?Blocks.MOSSY_COBBLESTONE:
						damp<-.43?Blocks.ANDESITE:Blocks.COBBLESTONE);
			}
		}
		c.put(x,y,z,wet>.38?Blocks.MOSSY_COBBLESTONE:depth<2?Blocks.TUFF:
				wet<-.2?Blocks.COBBLED_DEEPSLATE:Blocks.DEEPSLATE);
		if (y-floor<=4 || z<54 || side<8) return;
		if (wet>.36 && seed%3==0) {
			c.put(x,y-1,z,Blocks.OAK_LEAVES);
			if (seed%2==0) c.put(x,y-2,z,Blocks.OAK_LEAVES);
		} else if (wet>-.18) TempleMouth.lichen(c,x,y,z,seed,y-floor-3);
	}

	static boolean drift(KingdomCanvas c,int x,int h,int z,double grain) {
		// Wind drives the west snow tongue farther down the pass.
		if (h<10 || h>45 || Math.abs(x)<24 || z<70 || z>129) return false;
		double snow=h+9*noise(z,x,24)+5*grain+11*noise(x,z+8,8)
				-Math.max(0,Math.abs(z-(x<0?101:92))-11)*1.65;
		if (snow<29) return false;
		if (snow>=35) c.put(x,h,z,Blocks.SNOW_BLOCK);
		else {
			c.put(x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,Blocks.GRASS_BLOCK);
		}
		c.state(x,h+1,z,Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS,
				Math.clamp((int)(snow-28),1,7)));
		return true;
	}

	static void pillars(KingdomCanvas c) {
		if (!c.near(-15,58,11,65)) return;
		// Expose the quartz in staggered strips. Keep the west vines
		// suspended alongside the break in the shaft.
		trim(c,-12,59,16,11,7);
		trim(c,10,64,17,6,12);
		c.box(-12,4,59,-12,7,59,Blocks.AIR);
		c.put(-12,8,59,Blocks.CHISELED_QUARTZ_BLOCK);
		c.put(-12,3,59,Blocks.QUARTZ_SLAB);
		c.put(-13,2,59,Blocks.QUARTZ_BRICKS);
		c.box(-13,21,59,-13,24,59,Blocks.TUFF);
		c.box(-11,23,59,-11,24,59,Blocks.TUFF);
		c.box(-12,22,60,-12,24,60,Blocks.MOSSY_COBBLESTONE);
		c.box(-12,23,58,-12,24,58,Blocks.TUFF);
		c.box(11,22,64,11,24,64,Blocks.MOSSY_COBBLESTONE);
		c.put(10,24,65,Blocks.TUFF);
		for (int z=60;z<=62;z++) {
			int y=LastMountain.approach(-14,z);
			c.put(-14,y+1,z,z==62?Blocks.QUARTZ_SLAB:Blocks.CHISELED_QUARTZ_BLOCK);
		}
		c.stair(10,5,65,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.NORTH);
		c.put(10,6,64,Blocks.CHISELED_QUARTZ_BLOCK);
	}

	private static void trim(KingdomCanvas c,int x,int z,int cap,int front,int side) {
		c.box(x-1,cap,z,x+1,cap+1,z,Blocks.QUARTZ_BRICKS);
		c.box(x,cap,z-1,x,cap+1,z+1,Blocks.QUARTZ_BRICKS);
		c.put(x,cap,z+1,Blocks.CHISELED_QUARTZ_BLOCK);
		c.box(x,LastMountain.approach(x,z+1)+2,z+1,x,front,z+1,Blocks.AIR);
		int inner=x-Integer.signum(x);
		c.box(inner,LastMountain.approach(inner,z)+2,z,inner,side,z,Blocks.AIR);
	}
}
