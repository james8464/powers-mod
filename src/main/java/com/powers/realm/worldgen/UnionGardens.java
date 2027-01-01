package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The cracked rose walk. A clipped parterre runs up to the palm house;
 * beyond the east bower the trees follow the old orchard tracks. */
public final class UnionGardens {
	public static final BlockPos FLOWER=UnionCity.CENTRE.offset(79,2,-66);
	private static final Block TILE=Blocks.POLISHED_CALCITE_BRICKS, PALE=Blocks.POLISHED_DIORITE;
	private static final Block OLD=Blocks.MOSSY_STONE_BRICKS, EDGE=Blocks.POLISHED_TUFF;
	private static final Block COPPER=Blocks.CUT_COPPER.waxed().weathered(), GOLD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_LOG, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block LEAF=Blocks.AZALEA_LEAVES, BLOOM=Blocks.FLOWERING_AZALEA_LEAVES;

	private UnionGardens() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(52,-87,120,-11)) return;
		var p=new KingdomLot(c,0,0,0);
		walks(c);
		if (c.near(62,-79,96,-51)) UnionGardensGlass.paint(p.at(79,-66,0));
		if (c.near(66,-48,92,-22)) beds(c);
		if (c.near(57,-21,67,-12)) bower(p.at(62,-16,0));
		if (c.near(94,-40,102,-30)) bower(p.at(98,-35,3));
		if (c.near(60,-87,103,-15)) benches(p);
		orchard(p);
		if (c.near(58,-68,110,-20)) fault(p);
	}

	// Outer paths turn at the trees. The two axes of the parterre meet in a
	// disk of pink stone that can be seen from the gate of the conservatory.
	private static void walks(KingdomCanvas c) {
		for (int x=Math.max(52,c.minX);x<=Math.min(120,c.minX+15);x++)
			for (int z=Math.max(-87,c.minZ);z<=Math.min(-11,c.minZ+15);z++) {
				int u=Math.abs(x-79),v=Math.abs(z+35),d=u*u+v*v,seed=hash(x,z);
				int bend=62+Math.max(0,-z-28);
				int main=50;
				if (z>=-35) main=Math.abs(x-bend);
				if (x>=60 && x<=100) main=Math.min(main,v);
				if (z>=-53 && z<=-18) main=Math.min(main,u);
				int side=50;
				if (u<=16 && v<=15) side=Math.min(Math.abs(u-15),Math.abs(v-14));
				if (x>=60 && x<=99) side=Math.min(side,Math.abs(z+50));
				if (z>=-76 && z<=-39) side=Math.min(side,Math.abs(x-60));
				if (z>=-71 && z<=-23) {
					int arc=100+Math.clamp((z+52)/3,0,6)-Math.max(0,(z+34)/2);
					side=Math.min(side,Math.abs(x-arc));
				}
				if (z>=-73 && z<=-54 && x<70) side=Math.min(side,Math.abs(z+59)+Math.max(0,x-64));
				if (x>=93 && x<=112) side=Math.min(side,Math.abs(z+35-Math.max(0,x-104)/2));
				if (x>=79 && x<=101) side=Math.min(side,Math.abs(z+21-Math.max(0,x-96)/2));
				if (x>=60 && x<=100) side=Math.min(side,Math.abs(z+81-Math.max(0,x-91)));
				if (z>=-81 && z<=-75) side=Math.min(side,Math.abs(x-60));
				Block slab;
				if (d<=27) slab=d>=21?COPPER:d<3?GOLD:u==v?TILE:d<14?Blocks.DYED_TERRACOTTA.pink():PALE;
				else if (main<=2) slab=z==-11 || main==2?TILE:seed%8==0?Blocks.STONE_BRICKS:PALE;
				else if (side==0) slab=seed%3==0?Blocks.PACKED_MUD:Blocks.COBBLESTONE;
				else if (side==1) slab=seed%7==0?OLD:seed%4==0?Blocks.COARSE_DIRT:Blocks.ANDESITE;
				else if (side==2 && seed%6==0) slab=Blocks.MOSSY_COBBLESTONE;
				else continue;
				c.put(x,0,z,slab);
			}
	}

	// Paired scrolls of clipped box and peony. The fault cuts through the eastern beds.
	private static final String[] FLOWER_BED={
			"..hhHhh....",
			".hptttphh..",
			"htpPrPtpHh.",
			"htPhhhPpth.",
			"HpH...hpth.",
			".ph.H.phth.",
			".hh.h.hhph.",
			"..hphhPtph.",
			"..httpppHh.",
			"...hptthh..",
			"....hHh...."
	};

	private static void beds(KingdomCanvas c) {
		for (int x=Math.max(66,c.minX);x<=Math.min(92,c.minX+15);x++)
			for (int z=Math.max(-48,c.minZ);z<=Math.min(-22,c.minZ+15);z++) {
				int a=Math.abs(x-79)-3,b=Math.abs(z+35)-3;
				if (a<0 || b<0) continue;
				char leaf=FLOWER_BED[b].charAt(a);
				if (leaf=='.') continue;
				c.put(x,0,z,a>7?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
				switch (leaf) {
					case 'H' -> c.put(x,1,z,BLOOM);
					case 'h' -> c.put(x,1,z,LEAF);
					case 't' -> c.put(x,1,z,Blocks.PINK_TULIP);
					case 'p' -> petals(c,x,z,2+hash(x,z)%3);
					case 'r' -> c.put(x,1,z,Blocks.ALLIUM);
					case 'P' -> {
						c.put(x,1,z,Blocks.PEONY);
						c.state(x,2,z,Blocks.PEONY.defaultBlockState()
								.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
					}
				}
			}
	}

	private static void petals(KingdomCanvas c,int x,int z,int n) {
		c.state(x,1,z,Blocks.PINK_PETALS.defaultBlockState().setValue(BlockStateProperties.FLOWER_AMOUNT,n));
	}

	private static void bower(KingdomLot p) {
		for (int x:new int[]{-3,3}) {
			p.box(x,1,-2,x,1,2,EDGE);
			p.box(x,2,-2,x,2,2,LEAF);
			for (int z:new int[]{-2,2}) {
				p.box(x,2,z,x,6,z,POST);
				p.put(x,5,z,GOLD);
				p.corbel(x<0?-2:2,5,z,Blocks.SPRUCE_STAIRS,x<0?WEST:EAST);
			}
			p.box(x,6,-3,x,6,3,BEAM);
			p.box(x,7,-3,x,7,2,LEAF);
			p.put(x,7,3,BLOOM);
			p.put(x,5,3,BEAM);
			p.hanging(x,4,3);
			for (int z:new int[]{-1,1}) p.put(x,3,z,BLOOM);
		}
		for (int z:new int[]{-2,0,2}) {
			p.box(-4,6,z,4,6,z,BEAM);
			p.box(-2,7,z,-1,7,z,LEAF);
			p.box(1,7,z,2,7,z,LEAF);
			p.put(-2,6,z,BLOOM);
		}
		p.box(-3,7,1,-1,7,1,LEAF);
		p.box(-2,8,0,0,8,1,BLOOM);
		p.put(0,5,2,Blocks.IRON_CHAIN);
		p.hanging(0,4,2);
		for (int x:new int[]{-4,-3,-2,2,4}) {
			p.vine(x,6,3);
			if (x==-4 || x==2) p.vine(x,5,3);
		}
	}

	private static void benches(KingdomLot p) {
		seat(p.at(61,-44,3));
		seat(p.at(91,-18,2));
		seat(p.at(102,-29,1));
		seat(p.at(76,-84,0));
		p.box(64,1,-51,68,1,-51,Blocks.POLISHED_CALCITE_SLAB);
		p.box(87,1,-51,93,1,-51,Blocks.POLISHED_CALCITE_SLAB);
		p.put(64,1,-51,EDGE);
		p.put(93,1,-51,EDGE);
		p.put(64,2,-51,Blocks.LANTERN);
		p.put(93,2,-51,Blocks.LANTERN);
	}

	private static void seat(KingdomLot p) {
		for (int i=-1;i<=1;i++) p.stair(i,1,0,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(-2,1,-1,2,1,-1,LEAF);
		for (int x:new int[]{-2,2}) {
			p.put(x,1,0,EDGE);
			p.put(x,2,0,x<0?Blocks.POTTED_AZURE_BLUET:Blocks.LANTERN);
		}
		p.put(1,2,-1,BLOOM);
	}

	private static final int[][] TREES={
			{56,-78,7,0},{56,-68,9,3},{55,-55,6,0},{56,-40,7,3},{55,-25,6,0},
			{72,-16,7,2},{85,-15,6,0},{98,-15,7,1},{110,-22,8,3},{107,-27,6,0},
			{116,-36,9,1},{109,-42,6,3},{106,-49,8,0},{113,-55,6,1},
			{106,-62,7,2},{99,-73,8,3},{91,-82,6,1},{69,-83,7,0}
	};

	private static void orchard(KingdomLot p) {
		for (int[] tree:TREES) {
			if (!p.near(tree[0]-4,tree[1]-4,tree[0]+4,tree[1]+4)) continue;
			cherry(p.at(tree[0],tree[1],tree[3]),tree[2],(tree[0]&1)==0);
		}
	}

	private static void cherry(KingdomLot p,int h,boolean old) {
		Block bark=old?Blocks.OAK_WOOD:Blocks.CHERRY_WOOD;
		Block leaf=old?Blocks.OAK_LEAVES:Blocks.CHERRY_LEAVES;
		p.put(0,0,0,Blocks.ROOTED_DIRT);
		p.put(1,0,0,Blocks.MOSS_BLOCK);
		p.put(1,1,0,Blocks.PINK_TULIP);
		p.put(1,0,-1,Blocks.GRASS_BLOCK);
		p.put(1,1,-1,Blocks.PINK_PETALS);
		p.put(-1,0,1,Blocks.GRASS_BLOCK);
		p.put(-1,1,1,Blocks.PINK_PETALS);
		p.box(0,1,0,0,h-2,0,bark);
		p.box(-1,h-2,0,-1,h+1,0,bark);
		p.box(0,h-1,-1,2,h-1,-1,bark);
		p.put(0,h-1,0,bark);
		p.put(2,h,-1,bark);
		p.box(-1,h,1,-1,h,2,bark);
		p.box(-2,h+1,2,0,h+2,3,leaf);
		p.box(-3,h,0,-2,h+2,2,leaf);
		p.box(-3,h+1,-2,0,h+2,1,leaf);
		p.box(-2,h+3,-1,0,h+3,2,leaf);
		p.box(1,h,-2,3,h+2,0,leaf);
		p.box(0,h+1,-2,2,h+2,-1,leaf);
		p.box(2,h+1,-3,3,h+1,-3,leaf);
		p.box(2,h-1,0,3,h,1,leaf);
		p.put(-3,h-1,1,old?BLOOM:leaf);
		p.box(-1,h-2,3,-1,h,3,leaf);
		p.put(-1,h-3,3,old?BLOOM:leaf);
		p.put(2,h-2,-1,Blocks.IRON_CHAIN);
		p.hanging(2,h-3,-1);
		p.vine(3,h,2);
		p.vine(3,h-1,2);
		p.vine(-3,h,3);
	}

	private static final int[][] SPLITS={
			{99,-54,97,-49,92,-47,88,-42,87,-38,83,-36,80,-36,76,-33,71,-32,68,-30},
			{92,-47,89,-47,85,-45,81,-44,79,-41},{87,-38,89,-35,89,-29,93,-26},
			{75,-33,75,-31,73,-28,73,-26,70,-24},
			{60,-65,60,-60,63,-57,66,-55,66,-51,67,-50,70,-49},
			{99,-54,102,-56,103,-58,109,-61},{99,-54,103,-49,104,-46,102,-43}
	};

	private static void fault(KingdomLot p) {
		for (int[] line:SPLITS) {
			for (int i=2;i<line.length;i+=2) {
				int x=line[i-2],z=line[i-1],dx=line[i]-x,dz=line[i+1]-z;
				int steps=Math.max(Math.abs(dx),Math.abs(dz));
				for (int j=0;j<steps;j++) {
					int a=x+Math.round((float)j*dx/steps),b=z+Math.round((float)j*dz/steps);
					p.put(a,0,b,j%3==0?Blocks.OBSIDIAN:Blocks.POLISHED_BLACKSTONE);
					if (a>=66 && a<=92 && b>=-48 && b<=-22) p.box(a,1,b,a,2,b,Blocks.AIR);
				}
			}
		}
		for (int[] root:new int[][]{{88,-42},{89,-29},{75,-31},{66,-55}}) {
			p.put(root[0],0,root[1],Blocks.OBSIDIAN);
			p.put(root[0],1,root[1],Blocks.POTTED_WITHER_ROSE);
		}
	}
}
