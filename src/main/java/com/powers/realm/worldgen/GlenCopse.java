package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Birch on the shoulders, conifers in the cool lee and a single spreading
 * oak between the spring and the nearest bend of the stream. */
final class GlenCopse {
	private static final Block OAK=Blocks.OAK_WOOD;
	private static final Block LEAF=Blocks.OAK_LEAVES;
	private static final Block BIRCH=Blocks.BIRCH_LEAVES;
	private static final Block PINE=Blocks.SPRUCE_LEAVES;

	// Root, height and quarter-turn. The long grass under the north window
	// stays clear right back to the foot of the stone wall.
	private static final int[][] BIRCHES={
			{-47,-18,15,1},{-50,-11,12,3},{-45,-6,16,2},{-42,7,13,3},{-49,11,11,0},
			{-33,4,16,3},{-37,11,12,1},{-28,13,14,1},{-43,22,15,3},
			{-36,34,14,0},{-26,48,12,1},{-32,45,16,2},{-10,46,13,1},
			{15,39,15,1},{19,44,13,2},{28,39,11,3},{37,29,16,1},{41,23,13,3},
			{43,5,14,0},{39,-8,15,2},{46,-10,13,1},{31,-15,11,0},
			{21,-16,14,3},{25,-26,17,3},{33,-28,12,1},{26,-36,16,2}
	};
	private static final int[][] OAKS={
			{-47,16,8,1},{-38,22,10,3},{-43,34,8,2},{-17,45,10,1},
			{-9,35,7,0},{4,53,10,2},{23,32,9,3},{38,15,8,2},
			{30,-5,10,0},{15,-11,8,1},{38,-22,11,3},{24,-43,9,2}
	};
	private static final String[] OAK_FAN={
			"   12  "," 23321 ","1233432"," 344332","123332 ","  2221 ","   1   "
	};
	private static final String[] BIRCH_FAN={
			"  21 "," 3432","24541"," 3442","  21 "
	};
	private static final String[] SPRAY={
			" 211 ","23321","1322 "," 21  ","  1  "
	};

	private GlenCopse() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-57,-54,54,61)) {
			for (int[] a:BIRCHES) tree(c,a[0],a[1],a[2],a[3],true);
			for (int[] a:OAKS) tree(c,a[0],a[1],a[2],a[3],false);
			if (c.near(-41,-24,-23,-8)) oldOak(c);
			if (c.near(7,-6,20,9)) fold(c);
			if (c.near(20,2,42,26)) {
				spruce(c,26,13,15);
				spruce(c,32,7,11);
				spruce(c,34,19,13);
				spruce(c,26,21,9);
			}
		}
		// Beyond the lip, small stands follow wind-sheltered patches of
		// unbroken soil. Visit only the stems within one crown of this tile.
		for (int i=(c.minX-7)>>4;i<=(c.minX+22)>>4;i++) for (int j=(c.minZ-7)>>4;j<=(c.minZ+22)>>4;j++) {
			int h=hash(i+220,j-741),x=i*16+2+(h>>5)%12,z=j*16+2+(h>>12)%12;
			if (x*x+z*z<78*78 || x*x+z*z>142*142 || h%7==0) continue;
			if (!c.near(x-7,z-7,x+7,z+7)) continue;
			int y=PinkGlen.surface(x,z);
			if (y<6 || Math.abs(PinkGlen.surface(x-4,z)-y)>3 || Math.abs(PinkGlen.surface(x+4,z)-y)>3
					|| Math.abs(PinkGlen.surface(x,z+4)-y)>3 || Math.abs(PinkGlen.surface(x,z-4)-y)>3) continue;
			tree(c,x,z,9+h%5,h&3,(h&16)!=0);
		}
	}

	private static void spray(KingdomLot p,int x,int y,int z,String[] plate,Block leaves) {
		int d=plate.length/2;
		for (int j=0;j<plate.length;j++) for (int i=0;i<plate[j].length();i++) {
			int h=plate[j].charAt(i)-'0';
			if (h>0) p.box(x+i-d,y,z+j-d,x+i-d,y+h-1,z+j-d,leaves);
		}
	}

	private static void tree(KingdomCanvas c,int x,int z,int h,int rot,boolean birch) {
		if (!c.near(x-6,z-6,x+6,z+6)) return;
		int y=PinkGlen.surface(x,z);
		var p=new KingdomLot(c,x,z,rot);
		Block leaf=birch ? BIRCH : LEAF, bark=birch ? Blocks.BIRCH_WOOD : OAK;
		spray(p,0,y+h-2,0,birch ? BIRCH_FAN : OAK_FAN,leaf);
		spray(p,-2,y+h-4,-1,SPRAY,leaf);
		spray(p,2,y+h-3,1,SPRAY,leaf);
		if (!birch) spray(p,0,y+h-4,3,SPRAY,leaf);
		p.box(-2,y+h-4,-1,-1,y+h-4,-1,bark);
		p.put(-1,y+h-4,0,bark);
		p.box(1,y+h-3,1,2,y+h-3,1,bark);
		p.put(1,y+h-3,0,bark);
		if (!birch) {
			p.box(0,y+h-4,1,0,y+h-4,3,bark);
			var foot=Direction.EAST;
			for (int i=0;i<rot;i++) foot=foot.getClockWise();
			if (PinkGlen.surface(x+foot.getStepX(),z+foot.getStepZ())==y) p.put(1,y+1,0,bark);
		}
		p.put(0,y,0,Blocks.ROOTED_DIRT);
		p.box(0,y+1,0,0,y+h-1,0,birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG);
	}

	private static void spruce(KingdomCanvas c,int x,int z,int h) {
		int y=PinkGlen.surface(x,z);
		for (int i=3;i<=h;i++) {
			int w=1+(h-i)/4;
			if ((i-3)%3==2) w=Math.max(1,w-2);
			for (int a=-w;a<=w;a++) for (int b=-w;b<=w;b++) {
				int d=Math.abs(a)+Math.abs(b);
				if (d<=w || d==w+1 && (hash(x+a,z+b)+i&3)==0) c.put(x+a,y+i,z+b,PINE);
			}
		}
		c.put(x,y,z,Blocks.ROOTED_DIRT);
		c.box(x,y+1,z,x,y+h-2,z,Blocks.SPRUCE_LOG);
		c.put(x,y+h+1,z,PINE);
	}

	private static void oldOak(KingdomCanvas c) {
		var p=new KingdomLot(c,-32,-16,0);
		int y=PinkGlen.surface(-32,-16);
		spray(p,-3,y+7,1,OAK_FAN,LEAF);
		spray(p,2,y+8,2,OAK_FAN,LEAF);
		spray(p,3,y+9,-2,OAK_FAN,LEAF);
		spray(p,-1,y+10,-1,OAK_FAN,LEAF);
		spray(p,-4,y+7,-2,SPRAY,LEAF);
		spray(p,5,y+6,1,SPRAY,LEAF);
		p.box(-1,y,0,0,y+5,0,OAK);
		p.box(-1,y+5,-1,-1,y+11,-1,OAK);
		p.box(0,y+4,0,1,y+7,0,OAK);
		p.box(-3,y+6,0,-1,y+6,0,OAK);
		p.box(-4,y+7,0,-3,y+7,0,OAK);
		p.box(-4,y+7,-2,-4,y+7,1,OAK);
		p.put(-5,y+8,1,OAK);
		p.put(-5,y+7,1,OAK);
		p.box(1,y+7,0,1,y+7,2,OAK);
		p.box(1,y+8,2,3,y+8,2,OAK);
		p.box(3,y+7,1,5,y+7,1,OAK);
		p.put(3,y+8,1,OAK);
		p.box(1,y+7,-2,1,y+8,0,OAK);
		p.box(1,y+8,-2,3,y+8,-2,OAK);
		p.put(3,y+9,-2,OAK);
		p.box(0,y,1,0,y+2,1,OAK);
		p.box(-2,y,0,-2,y+2,0,OAK);
		p.put(-3,y+1,0,OAK);
		p.put(-2,y+1,-1,OAK);
		p.put(0,y+1,2,OAK);
	}

	// A shallow fold under roots and moss, open towards the meadow.
	// Floor and two-block clearance continue all the way out to the sheep.
	private static void fold(KingdomCanvas c) {
		c.box(12,15,-4,15,17,-3,Blocks.STONE);
		c.box(14,15,-3,16,18,3,Blocks.ANDESITE);
		c.box(12,15,2,15,17,3,Blocks.STONE);
		c.box(11,18,-3,15,18,2,Blocks.STONE);
		c.box(9,18,-2,10,18,1,Blocks.MOSSY_COBBLESTONE);
		c.box(9,19,-3,15,19,2,Blocks.MOSS_BLOCK);
		c.box(9,18,2,11,18,2,Blocks.TUFF);
		c.box(9,19,3,12,19,3,Blocks.AZALEA_LEAVES);
		c.put(9,18,3,Blocks.FLOWERING_AZALEA_LEAVES);
		c.box(8,19,-2,8,19,0,Blocks.OAK_LEAVES);
		c.put(8,18,-2,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(10,17,-3,Blocks.AZALEA_LEAVES);
		c.put(10,18,-3,Blocks.AZALEA_LEAVES);
		c.put(12,16,-3,Blocks.MOSSY_COBBLESTONE);
		c.put(12,15,2,Blocks.ROOTED_DIRT);
		c.box(14,15,-1,14,17,-1,Blocks.ROOTED_DIRT);
		c.put(14,16,-2,Blocks.MOSSY_COBBLESTONE);
		c.put(14,17,0,Blocks.TUFF);
		c.put(13,17,-2,Blocks.HANGING_ROOTS);
		c.put(13,15,-1,Blocks.MOSS_CARPET);
		c.put(13,15,0,Blocks.MOSS_BLOCK);
		c.put(13,16,0,Blocks.FERN);
		c.put(11,15,2,Blocks.MOSS_BLOCK);
		c.put(11,16,2,Blocks.FERN);
		c.put(11,20,-2,Blocks.FLOWERING_AZALEA);
		c.box(14,15,1,14,25,1,OAK);
		c.box(13,16,2,14,20,2,OAK);
		c.put(13,15,3,OAK);
		c.box(13,18,2,13,18,3,OAK);
		c.box(12,19,3,13,19,3,OAK);
		var p=new KingdomLot(c,14,1,0);
		spray(p,-2,24,1,OAK_FAN,LEAF);
		spray(p,2,23,-1,OAK_FAN,LEAF);
		spray(p,0,26,-1,OAK_FAN,LEAF);
		p.box(-2,24,1,0,24,1,OAK);
		p.box(0,23,-1,2,23,-1,OAK);
		p.box(0,22,0,0,27,0,OAK);
	}
}
