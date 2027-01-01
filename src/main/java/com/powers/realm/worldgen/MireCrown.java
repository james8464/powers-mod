package com.powers.realm.worldgen;

import java.util.Arrays;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The drowned oak. An old leader snapped at the elbow, leaving a high fork over the nave. */
final class MireCrown {
	// Each knot is x, height, z, girth radius. A zero at the tip marks deadwood.
	private static final int[][] LIMBS={
		{0,124,0,21, -3,138,-2,19, -10,153,-6,17, -9,166,-10,14, -1,176,-16,10, 2,190,-17,8, -5,201,-23,6, -3,211,-27,4, 14,220,-24,2},
		{-4,202,-23,6, -23,208,-20,4, -36,206,-24,3, -51,212,-23,2},
		{-23,208,-20,4, -32,213,-11,3, -33,221,2,2},
		{1,189,-18,8, 18,193,-35,6, 29,203,-42,5, 46,206,-39,3, 57,212,-29,2},
		{27,202,-41,4, 22,207,-57,3, 27,210,-68,2},
		{-10,158,-7,13, -28,159,-2,10, -40,167,6,8, -46,181,4,6, -59,185,8,5, -72,196,7,2},
		{-42,170,5,8, -61,168,19,6, -79,171,16,4, -91,180,10,2},
		{-76,171,17,4, -83,182,26,2, -81,189,36,1},
		{-59,169,18,5, -64,164,31,3, -60,168,43,2},
		{-45,179,4,5, -41,192,12,3, -45,197,22,1},
		{-7,139,-3,13, -28,136,7,9, -36,129,23,6, -53,131,29,5, -67,137,28,3, -77,151,35,2},
		{-53,131,29,4, -55,143,44,3, -50,149,52,2},
		{-36,130,23,5, -34,144,34,3, -39,155,36,0},
		{-34,143,34,2, -27,147,36,1, -24,153,41,0},
		{-8,163,-9,13, 11,163,-1,11, 24,153,8,9, 45,157,11,7, 60,174,19,5, 78,175,19,4, 93,184,13,2},
		{44,157,11,7, 59,147,12,5, 74,146,8,3, 85,152,1,2},
		{59,148,12,5, 64,144,28,4, 79,149,39,2},
		{78,175,19,3, 80,189,26,2, 72,199,30,1},
		{20,155,5,8, 28,170,16,6, 29,187,24,5, 38,193,34,3, 47,201,32,2},
		{29,184,22,4, 18,188,33,3, 15,197,42,2},
		{27,171,18,5, 44,179,17,3, 48,191,10,0},
		{-1,131,2,12, 18,137,20,9, 29,135,40,6, 44,141,55,4, 49,157,65,2},
		{29,135,40,5, 23,142,55,4, 30,148,77,2},
		{44,141,55,4, 59,145,58,3, 67,146,64,1},
		{-11,157,-4,12, -16,170,17,9, -11,181,38,7, -19,191,53,5, -34,193,58,4, -48,199,66,2},
		{-17,189,51,5, -22,189,68,4, -15,199,85,2},
		{-12,179,36,6, 0,175,56,4, 1,177,80,3, 10,184,93,1},
		{-15,171,18,5, -19,169,35,3, -13,162,42,0},
		{-10,161,-9,12, -28,164,-24,8, -34,176,-42,6, -56,178,-57,4, -76,187,-60,2},
		{-33,176,-42,6, -29,183,-60,4, -36,195,-78,2},
		{-57,178,-57,4, -71,172,-39,3, -92,177,-30,2},
		{-3,141,-8,11, 11,138,-32,8, 4,146,-45,6, 6,161,-61,5, -3,167,-78,3, 4,177,-94,2},
		{4,146,-45,6, -16,144,-51,4, -36,151,-55,3, -50,156,-46,1},
		{10,139,-31,8, 31,150,-44,6, 56,152,-45,5, 76,166,-37,2},
		{32,150,-44,6, 45,164,-54,5, 49,181,-67,3, 59,186,-76,2}
	};

	private MireCrown() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-115,-115,115,115)) return;
		int[] bottom=new int[256];
		Arrays.fill(bottom, Integer.MAX_VALUE);
		for(int[] arm:LIMBS) {
			int i=arm.length-4;
			if(arm[i+3]==0) continue;
			int x=arm[i], y=arm[i+1], z=arm[i+2];
			if(!c.near(x-21,z-21,x+21,z+21)) continue;
			bower(c,bottom,x,y,z,14+arm[i+3]);
			for(int j=0;j<5;j++) {
				double a=1.257*j+x;
				bower(c,bottom,x+(int)(11*Math.cos(a)),y+hash(x+j,z)%10-6,z+(int)(11*Math.sin(a)),7+hash(x,z+j)%4);
			}
		}
		// Drape only the lowest leaves in a column, before carving the boughs through them.
		for(int i=0;i<256;i++) {
			int y=bottom[i];
			if(y==Integer.MAX_VALUE) continue;
			int x=c.minX+i%16,z=c.minZ+i/16, seed=hash(x,z);
			if(seed%13>1 || noise(x,z,9)<-.24) continue;
			int n=Math.min(y-124,5+seed/13%18+(int)(10*noise(x,z,6)));
			for(int j=1;j<=n;j++) c.state(x,y-j,z,Blocks.PALE_HANGING_MOSS.defaultBlockState()
					.setValue(HangingMossBlock.TIP,j==n));
		}
		for(int[] arm:LIMBS) for(int i=4;i<arm.length;i+=4) limb(c,arm,i);
	}

	private static void bower(KingdomCanvas c,int[] bottom,int u,int y,int v,int r) {
		for(int x=Math.max(c.minX,u-r);x<=Math.min(c.minX+15,u+r);x++)
			for(int z=Math.max(c.minZ,v-r);z<=Math.min(c.minZ+15,v+r);z++) {
				int dx=x-u,dz=z-v;
				double h=r*r-dx*dx-dz*dz+3*r*noise(x,z,4)+hash(x,z)%15-7;
				if(h<1) continue;
				int top=y+(int)(Math.sqrt(h)*.55), low=y-(int)(Math.sqrt(h)*.35)-hash(z,x)%3;
				int index=x-c.minX+16*(z-c.minZ);
				bottom[index]=Math.min(bottom[index],low);
				if(low<top) c.box(x,low,z,x,top-1,z,noise(x,z,8)>.22?Blocks.MANGROVE_LEAVES:Blocks.DARK_OAK_LEAVES);
				c.put(x,top,z,noise(x+12,z,5)>.1?Blocks.AZALEA_LEAVES:Blocks.MANGROVE_LEAVES);
			}
	}

	private static void limb(KingdomCanvas c,int[] arm,int i) {
		int u=arm[i-4],v=arm[i-2],y=arm[i-3],r=arm[i-1];
		int dx=arm[i]-u,dy=arm[i+1]-y,dz=arm[i+2]-v;
		int pad=r+2;
		if(!c.near(Math.min(u,u+dx)-pad,Math.min(v,v+dz)-pad,Math.max(u,u+dx)+pad,Math.max(v,v+dz)+pad)) return;
		int steps=(int)Math.ceil(Math.sqrt(dx*dx+dy*dy+dz*dz)/Math.max(1,arm[i+3]*.45));
		for(int j=0;j<=steps;j++) {
			double t=(double)j/steps, size=Math.max(1,r+t*(arm[i+3]-r)), cx=u+t*dx, cz=v+t*dz;
			for(int x=Math.max(c.minX,(int)cx-pad);x<=Math.min(c.minX+15,(int)cx+pad);x++)
				for(int z=Math.max(c.minZ,(int)cz-pad);z<=Math.min(c.minZ+15,(int)cz+pad);z++) {
					double d=size*size-(x-cx)*(x-cx)-(z-cz)*(z-cz);
					if(d<0) continue;
					double h=Math.sqrt(d), grain=noise(x,z,3);
					int base=Math.max(124,(int)Math.round(y+t*dy-h)),cap=(int)Math.round(y+t*dy+h);
					if(cap<base) continue;
					c.box(x,base,z,x,cap,z,grain<-.51?Blocks.MANGROVE_WOOD:grain>.33?Blocks.SPRUCE_WOOD:Blocks.DARK_OAK_WOOD);
					if(grain>.42 && size>3) c.put(x,cap+1,z,Blocks.MOSS_BLOCK);
				}
		}
	}
}
