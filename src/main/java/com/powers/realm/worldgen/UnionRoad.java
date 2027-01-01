package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Limestone cart tracks, narrow civic gardens and the entrance used by a returning watch. */
final class UnionRoad {
	private static final Block EDGE=Blocks.POLISHED_ANDESITE, PALE=Blocks.POLISHED_DIORITE;
	private static final Block WOOD=Blocks.STRIPPED_SPRUCE_WOOD, TRIM=Blocks.DARK_OAK_SLAB;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered();
	private static final int[] SIDES={-1,1};

	private UnionRoad() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-149,-147,149,279)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double r=Math.hypot(x,z);
			int a=Math.abs(x), seed=hash(x,z);
			if (r<=145 && r>=139) c.put(x,0,z,r>144 || r<140?EDGE:sd(seed));
			boolean high=z>=-25 && z<=227 && a<=6;
			boolean east=a<=131 && Math.abs(z)<=3 || a<=12 && Math.abs(z-46)<=2;
			boolean fore=z<= -10 && z>=-25 && a<=13 || a<=28 && z>=-9 && z<=9;
			boolean garden=a>=60 && a<=64 && z>=-11 && z<=10;
			boolean yard=x>=-90 && x<=-86 && z>=-13 && z<=0 || x>=-52 && x<=-49 && z>=-26 && z<=0;
			if (high || east || fore || garden || yard || x>=-52 && x<=-48 && z>=-26 && z<=-22) {
				boolean kerb=high && a==6 && !(east || fore) || a>28 && (Math.abs(z)==3 && !garden && !yard);
				boolean band=a<=5 && z%18==0 && z>12 && z<140;
				c.put(x,0,z,kerb?EDGE:band?Blocks.POLISHED_CALCITE_BRICKS:pave(seed));
			}
			if (a<=28 && z>=-9 && z<=9 && a+Math.abs(z)>32) c.put(x,0,z,sd(seed));
		}
		for (int s:SIDES) {
			for (int z:new int[]{13,32,58,79,102,126,182,205,224}) if (c.near(s*9-2,z-3,s*9+2,z+3))
				post(c,s*9,z,s,z>140?Blocks.SPRUCE_LOG:WOOD);
			for (int a:new int[]{20,43,76,110}) if (c.near(s*a-2,-9,s*a+2,-4)) post(c,s*a,-7,s,WOOD);
			for (int z:new int[]{18,23,28,52,63,68,73,85,91,97}) bed(c,s*9,z);
			for (int x:new int[]{33,53,86,98,116}) bed(c,x*s,6);
			for (int z:new int[]{16,40,56,76,108,128,195,216}) tree(c,s*9,z,z%3==0?10:8,z%5==0);
			for (int x:new int[]{27,48,71,93,110,126}) tree(c,s*x,6,7+x%4,x%4!=0);
			for (int x:new int[]{17,40,64}) tree(c,s*x,-121+x/12,11,true);
		}
		for (int a=-3;a<=3;a++) for (int v=-3;v<=3;v++) {
			if (Math.abs(a)+Math.abs(v)>5) continue;
			int r=Math.max(Math.abs(a),Math.abs(v));
			c.put(a,0,221+v,r==3?EDGE:r==2 && (a==0 || v==0)?COPPER:PALE);
		}
		c.put(0,0,221,Blocks.LODESTONE);
		// Where the limestone fan runs out, the ruts lead to the loading yard.
		if (c.near(-16,207,16,279)) approach(c);
	}

	private static void approach(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-16);x<=Math.min(c.minX+15,16);x++) {
			for (int z=Math.max(c.minZ,207);z<=Math.min(279,c.minZ+15);z++) {
				int a=Math.abs(x), seed=hash(x,z);
				boolean lane=a>6 && Math.abs(z-(x>0?211:210))<=1;
				if (lane) {
					c.put(x,0,z,seed%7==0?Blocks.ANDESITE:seed%3==0?Blocks.GRAVEL:Blocks.PACKED_MUD);
					c.put(x,1,z,Blocks.AIR);
					continue;
				}
				if (z<228 || a>11) continue;
				double drift=UnionCity.ease((z-228)/20.0)*(4*Math.sin((z-228)*.13)+2);
				double verge=Math.abs(x-drift);
				double radius=2+4*UnionCity.ease((241-z)/13.0)-2*UnionCity.ease((z-260)/20.0);
				if (verge>radius+(seed%4)*.33 || z>=269 && seed%12<z-269) continue;
				int y=UnionCity.height(x,z,Math.hypot(x,z));
				var track=verge>radius-.8?Blocks.COARSE_DIRT:seed%3==0?Blocks.GRAVEL:Blocks.PACKED_MUD;
				c.put(x,y,z,z<240 && seed%12>=z-228?pave(seed):track);
				c.put(x,y+1,z,Blocks.AIR);
			}
		}
		for (int s:SIDES) {
			int gap=s>0?211:210;
			for (int z=206;z<=217;z++) {
				int a=Math.abs(z-gap);
				if (a<2 || a>4) continue;
				int x=s*14;
				c.put(x,1,z,a==2?Blocks.COBBLESTONE_WALL:Blocks.OAK_LEAVES);
				if (a==2) c.put(x,2,z,Blocks.LANTERN);
				if (a==3) c.put(x+s,1,z,Blocks.FLOWERING_AZALEA_LEAVES);
			}
		}
	}

	private static Block pave(int n) {
		return switch(n%19) {
			case 0 -> Blocks.POLISHED_CALCITE;
			case 1,2 -> Blocks.DIORITE;
			case 3,4,5,6,7 -> Blocks.POLISHED_DIORITE;
			default -> Blocks.POLISHED_CALCITE_BRICKS;
		};
	}

	private static Block sd(int n) {
		return switch(n%11) {
			case 0 -> Blocks.TUFF;
			case 1,2 -> Blocks.ANDESITE;
			case 3,4,5 -> Blocks.COBBLESTONE;
			default -> Blocks.STONE_BRICKS;
		};
	}

	private static void post(KingdomCanvas c,int x,int z,int s,Block wood) {
		c.put(x,1,z,Blocks.CHISELED_STONE_BRICKS);
		c.box(x,2,z,x,5,z,wood);
		c.put(x,4,z,Blocks.CHISELED_COPPER.waxed().exposed());
		c.box(x-s*2,6,z,x,6,z,wood);
		c.box(x-s*2,7,z,x,7,z,TRIM);
		c.put(x-s,5,z,Blocks.SPRUCE_FENCE);
		c.state(x-s*2,5,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void bed(KingdomCanvas c,int x,int z) {
		if (!c.near(x-1,z-2,x+1,z+2)) return;
		c.box(x-1,1,z-2,x+1,1,z+2,Blocks.STONE_BRICK_SLAB);
		c.box(x,1,z-1,x,1,z+1,Blocks.MOSS_BLOCK);
		c.put(x,2,z-1,Blocks.AZALEA_LEAVES);
		c.put(x,2,z,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(x,2,z+1,Blocks.AZALEA_LEAVES);
	}

	static void tree(KingdomCanvas c,int x,int z,int h,boolean birch) {
		tree(c,x,z,0,h,birch);
	}

	static void tree(KingdomCanvas c,int x,int z,int floor,int h,boolean birch) {
		if (!c.near(x-4,z-4,x+4,z+4)) return;
		Block log=birch?Blocks.BIRCH_LOG:Blocks.OAK_LOG,leaf=birch?Blocks.BIRCH_LEAVES:Blocks.OAK_LEAVES;
		int peak=floor+h,s=hash(x,z)%2==1?1:-1;
		for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) {
			int n=hash(a+x,b+z), q=a*a+b*b;
			if (q>11+n%4) continue;
			int low=peak-3+(q>=8?1:0)-n%2, top=peak+2-(q+n%3)/4;
			c.box(x+a,low,z+b,x+a,top,z+b,leaf);
			if (q<=4 && n%6==0) c.put(x+a,top+1,z+b,leaf);
		}
		c.box(x,floor+1,z,x,peak-1,z,log);
		c.box(x+s,peak-4,z,x+s,peak-2,z,log);
		c.box(x,peak-3,z-s,x,peak-2,z-s,log);
	}
}
