package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** The watercourse rests on the high ferry vaults and eight lower pedestrian arches.
 * The recessed west and east faces of each pier are visible from inside the side passages. */
final class FerryArcade {
	// Highest full course on the existing FerryArches, from the key to the outer jamb.
	private static final int[] RIDGE={27,27,27,27,27,26,25,24,23,21,19,16};
	private static final int[] WALK={18,18,18,17,16,14,11};
	private static final int[] RISE={2,1,0,-1,-1,0,1,2};
	private static final int[] WEEP={-5,4,-4,5,5,-4,5,-5};
	private static final Block PEARL=Blocks.POLISHED_DIORITE, GREY=Blocks.SMOOTH_STONE;
	private static final Block ASH=Blocks.POLISHED_ANDESITE, SEAL=Blocks.CHISELED_STONE_BRICKS;
	private static final Block BRONZE=Blocks.CHISELED_COPPER.waxed().exposed();

	private FerryArcade() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-54,-54,54,54)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r2=x*x+z*z;
			if (r2<47*47 || r2>=55*55) continue;
			if (Math.abs(x-20)<=2 && Math.abs(z+47)<=2 || Math.abs(x+20)<=2 && Math.abs(z-47)<=2) continue;
			int d=(int)Math.sqrt(r2)-49;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int u=Math.abs((int)Math.round((spoke-Math.round(spoke))*41.6));
			int bay=Math.floorMod((int)Math.floor(spoke),8);
			double side=(spoke-Math.floor(spoke)-.5)*41.6;
			cornice(c,x,z,d,u);
			// The stalks of the leaded windows rise to 28 along the garden face.
			if (d==-2 && u>=9 && u<=16) continue;
			// A long sightline up the glass front of each water lift.
			if (Math.abs(x)==20 && x*z<0 && Math.abs(z)<=44) continue;
			if (u<=11 && d<=4) shoulder(c,x,z,d,u);
			else if (u<=8) outerBow(c,x,z,u);
			else if (u<=14) pier(c,x,z,d,u);
			else passage(c,x,z,d,bay,side);
		}
	}

	// Three courses turn the corner under the channel. The dentils point back
	// into the wall on both faces, deepening the shadow beneath the coping.
	private static void cornice(KingdomCanvas c,int x,int z,int d,int u) {
		boolean edge=d==-2 || d==5;
		c.put(x,31,z,edge?PEARL:GREY);
		c.put(x,30,z,edge?Blocks.POLISHED_CALCITE_BRICKS:ASH);
		if (!edge || u%4==0) {
			c.put(x,29,z,edge?(u==0?BRONZE:SEAL):GREY);
			return;
		}
		var out=Math.abs(x)>Math.abs(z)?x<0?Direction.WEST:Direction.EAST:z<0?Direction.NORTH:Direction.SOUTH;
		c.state(x,29,z,Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,d==-2?out:out.getOpposite())
				.setValue(BlockStateProperties.HALF,Half.TOP));
	}

	private static void shoulder(KingdomCanvas c,int x,int z,int d,int u) {
		// Keep the stepped slab lip visible above the inner arch.
		int first=d==-2?28:RIDGE[u]+1-Math.max(0,d-2);
		for (int y=first;y<=28;y++) {
			Block block;
			if (d==-2) block=u==0?Blocks.CHISELED_QUARTZ_BLOCK:u<5?PEARL:ASH;
			else if (y==first && u>=5) block=ASH;
			else if (d==-1 && u==10) block=y==22 || y==26?SEAL:Blocks.QUARTZ_PILLAR;
			else if (y==28) block=GREY;
			else block=d==4?PEARL:Blocks.STONE_BRICKS;
			c.put(x,y,z,block);
		}
	}

	private static void outerBow(KingdomCanvas c,int x,int z,int u) {
		// At radius 54 the obsidian head is still part of the working portal.
		int start=23-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
		c.put(x,start,z,ASH);
		c.put(x,start+1,z,u==0 || u==6?SEAL:PEARL);
		c.put(x,start+2,z,GREY);
		// Leave a recessed panel over the lower half of each haunch.
		if (u==0 || u==4 || u==8) {
			c.box(x,start+3,z,x,27,z,u==0?PEARL:Blocks.QUARTZ_PILLAR);
			c.put(x,28,z,SEAL);
		}
	}

	private static void pier(KingdomCanvas c,int x,int z,int d,int u) {
		boolean front=d==-1 || d==5;
		boolean flute=front && (u==10 || u==13) || u==14 && (d==1 || d==3);
		boolean bright=front || u==14;
		int damp=2+(int)Math.round(1.4*RealmLandscape.noise(x,z,5));
		for (int y=1;y<=28;y++) {
			Block block;
			if (y==1) block=Blocks.POLISHED_TUFF;
			else if (y<=damp) block=Blocks.MOSSY_STONE_BRICKS;
			else if (y<5) block=Blocks.TUFF_BRICKS;
			else if (y==5 || y==13 || y==26) block=ASH;
			else if (y==6 || y==12 || y==25) block=flute?SEAL:GREY;
			else if (y==14 || y>=27) block=bright?PEARL:GREY;
			else if (flute) continue;
			else if (bright) block=(u==12 || u==14 || u==9)?Blocks.QUARTZ_PILLAR:GREY;
			else block=y<14?Blocks.STONE_BRICKS:Blocks.POLISHED_ANDESITE;
			c.put(x,y,z,block);
		}
	}

	private static void passage(KingdomCanvas c,int x,int z,int d,int bay,double side) {
		int q=(int)Math.round(Math.abs(side));
		int base=WALK[q]+RISE[d+2];
		boolean rim=d==-2 || d==5;
		int moss=roots(c,x,z,d,bay,side,base);
		for (int y=base;y<=28;y++) {
			double eye=side*side+(y-25)*(y-25);
			if (eye<=4.5) continue;
			Block block;
			if (eye<11.5) {
				boolean cardinal=q==0 || y==25;
				block=rim && cardinal?BRONZE:rim?PEARL:d==-1 || d==4?ASH:GREY;
			} else if (y==base) {
				if (moss>0) block=Blocks.MOSS_BLOCK;
				else if (q==0) block=d==0 || d==3?Blocks.SEA_LANTERN:SEAL;
				else block=rim?PEARL:d==1 || d==2?Blocks.SMOOTH_STONE:ASH;
			} else if (y==base+1) block=q==0 || q==4?SEAL:PEARL;
			else if (rim) continue;
			else if (q==6) block=y==25?SEAL:Blocks.QUARTZ_PILLAR;
			else block=y==28?GREY:d==-1 || d==4?Blocks.STONE_BRICKS:ASH;
			c.put(x,y,z,block);
		}
	}

	private static int roots(KingdomCanvas c,int x,int z,int d,int bay,double side,int base) {
		// Each bay has a single leaky joint. The longest beard hangs in the
		// groove, with short threads at either edge, well above the walkers.
		double spread=Math.abs(side-WEEP[bay])+Math.abs(d-(bay%3==1?3:0))*.8;
		if (spread>2) return 0;
		int length=Math.min(base-7,1+(int)((2-spread)*1.7)+RealmLandscape.hash(x,z)%2);
		for (int i=1;i<=length;i++) c.state(x,base-i,z,Blocks.PALE_HANGING_MOSS.defaultBlockState()
				.setValue(HangingMossBlock.TIP,i==length));
		return length;
	}
}
