package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Between fruit seller and grove, the shade trees spread into low, crooked, overlapping crowns. */
final class CouncilGrove {
	private static final int[] SIDES={-1,1};
	private static final Block ORANGE=Blocks.DYED_TERRACOTTA.orange();

	private CouncilGrove() {}

	// The back of the orchard rises in folds, leaving both walks to the neighbours level.
	// The hollow behind the survey stone collects water. No block ticks are needed to fill it.
	private static final String[] SPRING={
			"   ...      ",
			"  .ooo..    ",
			" .oo*ooo.   ",
			".o**oo*oo.. ",
			" .oooo***oo.",
			"  ..oo**oo. ",
			"    .oooo.  ",
			"     .oo.   ",
			"      ..    "
	};

	private static int rise(int x,int z) {
		if (Math.abs(x)<=2 && z<=0 || Math.abs(x)<=12 && z>=-6 && z<=12
				|| x>=4 && x<=8 && z>=-8 && z<=-4 || x==-13 && z>=-5 && z<=-4) return 0;
		double west=Math.hypot(x+17,(z-2)*.67);
		double back=Math.hypot((x+2)*.73,z-17);
		double east=Math.hypot(x-16,(z-10)*.82);
		double north=Math.hypot(Math.abs(x)-12,(z+14)*.78);
		double hill=Math.max(Math.max(4.1-.54*west,3.7-.53*back),Math.max(3.2-.44*east,4.1-.49*north));
		double edge=23-Math.hypot(x,z);
		double room=Math.max(Math.abs(x)-12,Math.max(-6-z,z-12));
		return Math.max(0,(int)Math.round(Math.min(Math.min(edge,room),hill+noise(x+21,z,4)*.88)));
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-24,-24,24,24)) return;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			if (x*x+z*z<=23*23) meadow(c,x,z);
		}
		// Each leaning bough carries its own outlying crown. Keep the opening above the survey stone.
		for (int[] tree:new int[][]{{-13,-15,8,1},{-6,-16,10,1},{7,-13,7,-1},{16,-9,8,-1},
				{16,8,6,1},{9,15,9,-1},{-4,17,7,1},{-16,5,8,-1},{-17,-4,6,1}}) {
			branch(c,tree[0],tree[1],tree[2],tree[3]);
		}
		branch(c,-11,-8,10,1);
		branch(c,13,3,9,-1);
		branch(c,-11,11,8,1);
		branch(c,4,13,7,-1);
		seat(new KingdomLot(c,-10,-5,0),false);
		seat(new KingdomLot(c,10,3,1),true);
		seat(new KingdomLot(c,4,11,2),false);
		seat(new KingdomLot(c,-10,9,2),true);
		picnic(c);
		c.put(0,0,0,Blocks.LODESTONE);
	}

	private static void meadow(KingdomCanvas c,int x,int z) {
		int seed=hash(x,z),a=Math.abs(x);
		int ring=a+Math.abs(z);
		if (ring<=3) {
			// The avenue ends in a small stone compass, even with the surrounding soil.
			if (ring<3 || a==0 || z==0)
				c.put(x,0,z,ring==1?Blocks.CHISELED_SANDSTONE:a==1?Blocks.CUT_SANDSTONE:
						ring==2?Blocks.CHISELED_RED_SANDSTONE:Blocks.POLISHED_ANDESITE);
			return;
		}
		if (a<=2 && z<0) {
			if (z>=-9 && a==2) c.put(x,0,z,z%3==0?Blocks.MOSSY_COBBLESTONE:
					z< -6?Blocks.ANDESITE:Blocks.ROOTED_DIRT);
			if (z>=-6 && a<=1) c.put(x,0,z,a==0?Blocks.POLISHED_ANDESITE:
					seed%2==0?Blocks.COBBLESTONE:Blocks.ANDESITE);
			return;
		}
		if (z>=5 && z<5+SPRING.length && x>=-8 && x<4) {
			char shore=SPRING[z-5].charAt(x+8);
			if (shore!=' ') {
				if (shore=='.') {
					c.put(x,0,z,seed%4==0?Blocks.MOSSY_COBBLESTONE:Blocks.MOSS_BLOCK);
					if (seed%4==0) c.put(x,1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
					else if (seed%4==2) c.put(x,1,z,Blocks.FERN);
				} else {
					int bed=shore=='*'?-2:-1;
					c.put(x,bed,z,seed%3==0?Blocks.GRAVEL:Blocks.CLAY);
					c.box(x,bed+1,z,x,0,z,Blocks.WATER);
					if (x==-6 && z==8 || x==-2 && z==11 || x==1 && z==9) c.put(x,1,z,Blocks.LILY_PAD);
				}
				return;
			}
		}
		int lift=rise(x,z);
		double patch=noise(x+15,z-9,4);
		if (lift>0) {
			c.box(x,0,z,x,lift-1,z,lift>1 && patch>.28?Blocks.TUFF:Blocks.DIRT);
			c.put(x,lift,z,patch<0?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		}
		// Footways run directly past the two speakers, then curl down to the waterside seats.
		if (x>=-12 && x<0 && Math.abs(z+5)<=1 || x>=0 && x<=10 && Math.abs(z-3)<=1
				|| x>=-11 && x<=-9 && z>=-4 && z<=9 || x>=4 && x<=6 && z>=4 && z<=11) {
			if (seed%5>0) c.put(x,0,z,seed%3==0?Blocks.ROOTED_DIRT:Blocks.COARSE_DIRT);
			return;
		}
		if (x>=4 && x<=8 && z>=-8 && z<=-4) return;
		if (lift>=2 && patch>.1 || x*x+z*z>290 && patch>.28) {
			c.put(x,lift+1,z,seed%6==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			if (patch>.55) c.put(x,lift+2,z,Blocks.OAK_LEAVES);
		} else if (patch<-.31 || seed%6<3) {
			Block sprig=patch<-.33?seed%4==0?Blocks.WHITE_TULIP:Blocks.ORANGE_TULIP:
					seed%7==1?Blocks.OXEYE_DAISY:seed%8==3?Blocks.FERN:Blocks.SHORT_GRASS;
			c.put(x,lift+1,z,sprig);
		}
	}

	private static void branch(KingdomCanvas c,int x,int z,int h,int lean) {
		if (!c.near(x-7,z-6,x+7,z+6)) return;
		int base=rise(x,z), fork=base+h-3;
		int tip=x+lean*4;
		crown(c,x-lean,fork+4,z-1,4);
		crown(c,x-lean*3,fork+2,z,3);
		crown(c,x+lean,fork+3,z+2,4);
		crown(c,tip,fork+1,z+1,3);
		crown(c,x+lean*2,fork+2,z-3,3);
		c.box(x,1,z,x,fork+2,z,Blocks.OAK_LOG);
		c.box(x-lean,rise(x-lean,z)+1,z,x-lean,base+3,z,Blocks.OAK_WOOD);
		c.stair(x,rise(x,z-1)+1,z-1,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		c.box(x,fork+1,z,x-lean*3,fork+1,z,Blocks.OAK_WOOD);
		c.box(x,fork+2,z-3,x,fork+2,z+3,Blocks.OAK_WOOD);
		c.box(x,fork,z,x+2*lean,fork,z,Blocks.OAK_WOOD);
		c.box(x+2*lean,fork,z,x+2*lean,fork,z+1,Blocks.OAK_WOOD);
		c.box(x+2*lean,fork+1,z+1,tip,fork+1,z+1,Blocks.OAK_WOOD);
		if (fork>=6) {
			c.box(tip,fork-1,z+1,tip,fork,z+1,Blocks.IRON_CHAIN);
			new KingdomLot(c,tip,z+1,0).hanging(0,fork-2,0);
		}
		if (fork>=5) {
			int y=fork-1;
			c.put(x,y+2,z+3,Blocks.OAK_LEAVES);
			c.put(x,y+1,z+3,Blocks.CAVE_VINES_PLANT);
			c.state(x,y,z+3,Blocks.CAVE_VINES.defaultBlockState().setValue(BlockStateProperties.AGE_25,25)
					.setValue(BlockStateProperties.BERRIES,true));
		}
	}

	private static void picnic(KingdomCanvas c) {
		// A half cut cake and the carrier's wool on the way down to the water.
		for (int x=5;x<=8;x++) for (int z=-7;z<=-5;z++)
			c.put(x,1,z,((x+z)&1)==0?Blocks.CARPET.orange():Blocks.CARPET.white());
		c.put(8,1,-7,Blocks.BARREL);
		c.state(8,2,-7,Blocks.CAKE.defaultBlockState().setValue(BlockStateProperties.BITES,3));
		c.put(7,1,-7,Blocks.OAK_SLAB);
		c.put(8,1,-6,Blocks.LANTERN);
		c.put(-13,1,-5,Blocks.WOOL.white());
		c.put(-13,2,-5,Blocks.CARPET.orange());
		c.put(-13,1,-4,Blocks.BARREL);
		c.put(-13,2,-4,Blocks.POTTED_WHITE_TULIP);
		c.put(9,1,6,Blocks.MOSSY_COBBLESTONE);
		c.put(9,2,6,Blocks.LANTERN);
		c.put(10,1,6,Blocks.FLOWERING_AZALEA);
		c.put(-6,1,5,Blocks.FERN);
	}

	private static void seat(KingdomLot p,boolean basket) {
		for (int i=-1;i<=1;i++) {
			p.stair(i,1,0,Blocks.OAK_STAIRS,Direction.NORTH);
			p.put(i,1,1,Blocks.AIR);
			if (basket) p.shutter(i,1,-1,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int s:SIDES) {
			p.put(s*2,1,0,Blocks.OAK_LOG);
			p.put(s*2,2,0,basket && s<0?Blocks.POTTED_ORANGE_TULIP:Blocks.OAK_SLAB);
			p.put(s*2,1,-1,Blocks.OAK_LEAVES);
		}
	}

	// North of the grove the cross street has an open centre. The trunks sit outside both kerbs.
	static void avenue(KingdomCanvas c) {
		for (int x:new int[]{-45,-32,-17,-7,8}) {
			int z=3;
			// Lift the two crowns opposite the white shop out of the seller's sightline.
			oak(c,x,z,x==-32?8:x==-17 || x==-7?9:6);
			for (int i=-2;i<=2;i++) if (Math.abs(i)==2 && hash(x,i)%3!=0)
				c.put(x+i,1,z,i<0?Blocks.WHITE_TULIP:Blocks.ORANGE_TULIP);
		}
		for (int z=4;z<=6;z++) {
			for (int s:SIDES) {
				c.put(s*3,0,z,Blocks.GRASS_BLOCK);
				c.put(s*3,1,z,z%3==0?Blocks.WHITE_TULIP:Blocks.ORANGE_TULIP);
				c.put(s*4,0,z,Blocks.GRASS_BLOCK);
				c.put(s*4,1,z,Blocks.AZALEA_LEAVES);
			}
		}
	}

	private static void oak(KingdomCanvas c,int x,int z,int h) {
		if (!c.near(x-6,z-6,x+6,z+6)) return;
		int n=(hash(x,z)&1)==0?1:-1;
		// Paint foliage first. Crooks and lateral limbs are solid to the tips.
		crown(c,x+n,h+2,z,3);
		crown(c,x-2*n,h,z+1,3);
		crown(c,x+2*n,h-1,z-1,3);
		crown(c,x-1,h,z-3,2);
		crown(c,x+1,h,z+3,2);
		c.box(x,1,z,x,h+1,z,Blocks.OAK_LOG);
		c.box(x+n,1,z,x+n,2,z,Blocks.OAK_WOOD);
		c.put(x,h+1,z+1,Blocks.OAK_WOOD);
		for (int s:SIDES) {
			c.box(x,h-2,z,x+2*s,h-2,z,Blocks.OAK_WOOD);
			c.put(x+2*s,h-1,z,Blocks.OAK_WOOD);
			c.box(x,h-1,z,x,h-1,z+2*s,Blocks.OAK_WOOD);
			c.put(x,h,z+2*s,Blocks.OAK_WOOD);
		}
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		for (int a=-r;a<=r;a++) for (int b=-r;b<=r;b++) {
			int seed=hash(x+a,z+b);
			int edge=r*r-a*a-b*b;
			if (edge+seed%4<1) continue;
			int low=edge>r?(seed%5==0?2:1):0;
			int high=edge>r+1?1:0;
			c.box(x+a,y-low,z+b,x+a,y+high,z+b,Blocks.OAK_LEAVES);
			if (low>0 && seed%17==1) c.put(x+a,y-low,z+b,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	// The whitewashed shop opens directly onto the avenue. A deep orange lintel runs over the counter.
	static void stall(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		c.box(-6,0,-4,6,0,3,Blocks.SMOOTH_SANDSTONE);
		c.box(-5,1,-3,5,6,-3,Blocks.SMOOTH_QUARTZ);
		c.box(-5,6,-2,5,6,2,Blocks.BIRCH_PLANKS);
		c.box(-4,7,-2,4,8,1,ORANGE);
		c.box(-5,5,2,5,5,2,ORANGE);
		for (int x=-6;x<=6;x++) {
			for (int z=-4;z<=3;z++) {
				int rise=Math.min(Math.min(z+4,3-z),6-Math.abs(x));
				if (rise>=2) c.put(x,9,z,Blocks.RED_SANDSTONE_SLAB);
				else {
					Direction face=z==-4+rise?Direction.SOUTH:z==3-rise?Direction.NORTH:
							x<0?Direction.EAST:Direction.WEST;
					c.stair(x,7+rise,z,Blocks.RED_SANDSTONE_STAIRS,face);
				}
			}
		}
		for (int s:SIDES) {
			c.box(s*5,1,-2,s*5,5,1,Blocks.SMOOTH_QUARTZ);
			c.box(s*5,2,-1,s*5,3,0,Blocks.GLASS);
			c.box(s*5,4,-1,s*5,4,0,ORANGE);
			c.box(s*5,1,2,s*5,5,2,Blocks.QUARTZ_PILLAR);
			c.put(s*5,1,2,Blocks.CHISELED_QUARTZ_BLOCK);
			c.box(s*2,1,2,s*2,4,2,ORANGE);
			c.box(s*4,1,2,s*3,1,2,Blocks.BARREL);
			c.put(s*3,2,2,Blocks.POTTED_ORANGE_TULIP);
			c.put(s*4,2,2,s<0?Blocks.MELON:Blocks.PUMPKIN);
			c.box(s*2,2,-3,s*4,4,-3,Blocks.GLASS);
			c.box(s*2,5,-3,s*4,5,-3,ORANGE);
			c.box(s*3,1,-2,s*4,1,-2,Blocks.SPRUCE_PLANKS);
			c.put(s*3,2,-2,s<0?Blocks.POTTED_WHITE_TULIP:Blocks.POTTED_AZURE_BLUET);
			c.put(s*4,2,-2,Blocks.LANTERN);
			p.hanging(s*3,4,2);
			for (int y=s<0?2:4;y<=6;y++) p.vine(s*5,y,3);
		}
		// Orange canvas scallops, a white lining and a pair of cuttings that can be picked.
		for (int x=-4;x<=4;x++) {
			boolean stripe=(x&1)==0;
			c.put(x,5,3,stripe?Blocks.WOOL.orange():Blocks.WOOL.white());
			c.put(x,6,3,stripe?Blocks.CARPET.orange():Blocks.CARPET.white());
			if (stripe) p.shutter(x,4,3,Blocks.ACACIA_TRAPDOOR);
		}
		for (int s:SIDES) {
			c.put(s*6,1,2,Blocks.DIRT);
			c.put(s*6,2,2,s<0?Blocks.WHITE_TULIP:Blocks.ORANGE_TULIP);
			p.shutter(s*6,1,3,Blocks.SPRUCE_TRAPDOOR);
			c.put(s*3,1,0,Blocks.BARREL);
			c.put(s*3,2,0,s<0?Blocks.HAY_BLOCK:Blocks.MELON);
		}
		c.put(0,1,-2,Blocks.COMPOSTER);
		c.put(1,1,-2,Blocks.BARREL);
		c.put(-1,1,-2,Blocks.CRAFTING_TABLE);
	}
}
