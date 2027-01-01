package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** The watches mark the four corners of a survey rose in the exchange forecourt. */
final class ScarletParterre {
	private static final int[] SIDES={-1,1};
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block EDGE=Blocks.POLISHED_DIORITE, PALE=Blocks.SMOOTH_QUARTZ;
	private static final Block DARK=Blocks.POLISHED_TUFF, CLIP=Blocks.AZALEA_LEAVES;

	private ScarletParterre() {}

	static void paint(KingdomLot p) {
		p.box(-27,94,2,27,94,33,Blocks.AIR);
		for(int x=-27;x<=27;x++) for(int z=2;z<=33;z++) {
			if (!p.near(x,z,x,z)) continue;
			int u=Math.abs(x), v=Math.abs(z-18), d=Math.min(u,v);
			int r=u*u+v*v, n=hash(x,z);
			Block tile=d<=3 || r<=60 || z<=4 || z>=32 || u>=25
					? (n%9==0?Blocks.CALCITE:(x+z)%4==0?Blocks.QUARTZ_BRICKS:PALE)
					: Blocks.GRASS_BLOCK;
			if (d==3 || u==25 && v>3 || (z==4 || z==32) && u>3) tile=EDGE;
			if (d==2 && r>60) tile=(Math.max(u,v)%6==0)?STUD:Blocks.POLISHED_ANDESITE;
			if (r<=60) tile=r>=49?DARK:r>=40?EDGE:PALE;
			if (u==v && u<=5) tile=u==5?Blocks.OCHRE_FROGLIGHT:u==3?STUD:BRASS;
			if (u+v==3) tile=Blocks.RED_NETHER_BRICKS;
			if (d==0 && r>5 && r<=36) tile=r==36?STUD:Blocks.BRICKS;
			if (d==1 && (u==4 || v==4)) tile=Blocks.RED_NETHER_BRICKS;
			p.put(x,93,z,tile);
		}
		p.put(0,93,18,Blocks.LODESTONE);
		for(int s:SIDES) {
			for(int t:SIDES) {
				bed(p,s,t);
				bench(p.at(14*s,18+4*t,t<0?0:2));
				lamp(p,8*s,18+4*t);
				cypress(p,5*s,18+12*t,t<0?10:7);
				cypress(p,24*s,18+6*t,t<0?8:11);
				cypress(p,24*s,18+12*t,t<0?11:8);
			}
			arbour(p.at(s*21,18,0));
		}
	}

	// A clipped scroll enclosing a higher ribbon of roses, open to the gravel by the seats.
	private static void bed(KingdomLot p,int s,int t) {
		for(int u=4;u<=22;u++) for(int v=5;v<=13;v++) {
			int x=s*u,z=18+t*v;
			int n=hash(x,z);
			int corner=Math.max(0,8-u)+Math.max(0,9-v);
			if (u+v<13 && u<8) {
				p.put(x,93,z,EDGE);
				continue;
			}
			if (u>=11 && u<=17 && v<7) {
				p.put(x,93,z,n%3==0?Blocks.GRAVEL:Blocks.PACKED_MUD);
				continue;
			}
			if (u==4 || v==13 || u==22 || v==5 || corner==4 || v==7 && u>=11 && u<=17) {
				p.put(x,94,z,CLIP);
				continue;
			}
			int ridge=Math.abs(v-10)+Math.max(0,Math.abs(u-14)-5);
			if (ridge<=2) {
				p.put(x,94,z,ridge==2?Blocks.BRICKS:Blocks.GRASS_BLOCK);
				if (ridge==2) p.put(x,95,z,Blocks.BRICK_SLAB);
				else if (v==10 || n%3==0) rose(p,x,95,z);
				else p.put(x,95,z,n%2==0?Blocks.RED_TULIP:Blocks.POPPY);
			} else if (n%4!=0) {
				p.put(x,94,z,n%5==0?Blocks.WHITE_TULIP:n%3==0?Blocks.RED_TULIP:Blocks.POPPY);
			}
		}
	}

	private static void rose(KingdomLot p,int x,int y,int z) {
		var bloom=Blocks.ROSE_BUSH.defaultBlockState();
		p.state(x,y,z,bloom.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		p.state(x,y+1,z,bloom.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void bench(KingdomLot p) {
		for(int x=-2;x<=2;x++) {
			p.stair(x,94,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.at(x,-1,2).shutter(0,95,0,Blocks.DARK_OAK_TRAPDOOR);
		}
		for(int s:SIDES) {
			p.put(3*s,94,0,DARK);
			p.put(3*s,95,0,Blocks.POLISHED_TUFF_SLAB);
			p.put(2*s,94,-1,Blocks.DARK_OAK_LOG);
		}
	}

	private static void lamp(KingdomLot p,int x,int z) {
		p.put(x,94,z,Blocks.CHISELED_TUFF_BRICKS);
		p.box(x,95,z,x,96,z,Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
		p.put(x,97,z,STUD);
		p.put(x,98,z,Blocks.OCHRE_FROGLIGHT);
		p.put(x,99,z,Blocks.DEEPSLATE_TILE_SLAB);
	}

	private static void cypress(KingdomLot p,int u,int v,int h) {
		p.box(u,94,v,u,94+h-2,v,Blocks.SPRUCE_LOG);
		for(int y=0;y<h;y++) for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) {
			int d=Math.abs(x)+Math.abs(z);
			if (d==0 && y<h-3 || d>0 && (y>=h-2 || d==2 && (y==0 || y>=h-4))) continue;
			p.put(u+x,96+y,v,hash(u+x+y,v+z)%5==0?Blocks.DARK_OAK_LEAVES:Blocks.SPRUCE_LEAVES);
		}
	}

	// Slender paired pergolas frame the crosswalk without breaking the east sightline.
	private static void arbour(KingdomLot p) {
		for(int s:SIDES) {
			for(int t:SIDES) {
				int x=2*s,z=3*t;
				p.put(x,94,z,Blocks.CHISELED_STONE_BRICKS);
				p.box(x,95,z,x,98,z,Blocks.DARK_OAK_LOG);
				p.put(x,99,z,BRASS);
				p.corbel(x,98,2*t,Blocks.DARK_OAK_STAIRS,t<0?Direction.NORTH:Direction.SOUTH);
				p.put(x,94,4*t,Blocks.GRASS_BLOCK);
				rose(p,x,95,4*t);
			}
			p.box(2*s,100,-4,2*s,100,4,Blocks.DARK_OAK_WOOD);
			p.hanging(2*s,99,0);
		}
		for(int z=-4;z<=4;z+=2) p.box(-3,101,z,3,101,z,Blocks.SPRUCE_SLAB);
		for(int x=-3;x<=3;x++) for(int z=-4;z<=4;z++) {
			int n=hash(x,z);
			if (Math.abs(z)<2 && Math.abs(x)<2 || n%5==0) continue;
			int y=z%2==0?102:101;
			p.put(x,y,z,n%3==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.OAK_LEAVES);
			if (Math.abs(x)==3 && n%4==0) p.box(x,99,z,x,y-1,z,Blocks.OAK_LEAVES);
		}
	}
}
