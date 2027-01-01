package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;

/** The well marks the end of the cart road. Two quieter back lanes serve the shops. */
final class SunrefugeMarket {
	private SunrefugeMarket() {}
	private static final int[] BOTH={-1,1};
	private static final Block OAK=Blocks.OAK_LOG, BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block WHITE=Blocks.WOOL.white(), GOLD=Blocks.WOOL.yellow();

	static void paint(KingdomCanvas c) {
		if (!c.near(-32,-27,32,27)) return;
		paving(c);
		if (c.near(-3,-3,3,3)) well(new KingdomLot(c,0,0,0));
		stall(new KingdomLot(c,-24,-7,0),0);
		stall(new KingdomLot(c,-13,-7,0),1);
		stall(new KingdomLot(c,-19,7,2),2);
		stall(new KingdomLot(c,-8,7,2),3);
		lantern(c,-30,-4,0);
		lantern(c,-26,4,2);
		lantern(c,-18,-4,0);
		lantern(c,-5,-7,0);
		lantern(c,8,6,2);
		lantern(c,14,-13,1);
		lantern(c,19,16,2);
		lantern(c,-25,14,3);
		SunrefugeHomes.paint(c);
		yards(c);
	}

	private static void paving(KingdomCanvas c) {
		for (int x=Math.max(c.minX,-32);x<=Math.min(32,c.minX+15);x++)
			for (int z=Math.max(c.minZ,-27);z<=Math.min(27,c.minZ+15);z++) {
				int h=hash(x,z),a=Math.abs(z);
				boolean bend=x>=-8 && x<=10 && x*x+z*z<72;
				boolean road=x<15 && a<=2 || x>=-28 && x<=-4 && a<=(x< -21?4:5) || bend;
				boolean yard=x>=-28 && x<11 && a>=10 && a<=12
						|| x>=9 && x<=12 && z>=-16 && z<=15 || x>=-6 && x<=6 && a<17
						|| x>=-31 && x<=-29 && a<=12 || x>=-20 && x<=-14 && a<=15
						|| x>=4 && x<=23 && z>=9 && z<=12 || x>=21 && x<=29 && z>=8 && z<=14
						|| x>=29 && x<=31 && a<=13 || x>=12 && x<=30 && z>=-15 && z<=-13;
				if (!road && !yard) continue;
				boolean rim=(a==2 && x< -26 && x>=-32 || a==4 && x>=-26 && x<=-8 || x==11 && a>=7);
				Block b=rim?Blocks.STONE_BRICKS:h%8==0?Blocks.ANDESITE:h%13==1?Blocks.MOSSY_COBBLESTONE:
						road?Blocks.COBBLESTONE:h%5<3?Blocks.PACKED_MUD:Blocks.COARSE_DIRT;
				if (x*x+z*z<24) b=x*x+z*z<13?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS;
				if (x>3 && x<=14 && z==-2) b=x%5==0?STUD:Blocks.POLISHED_ANDESITE;
				c.put(x,0,z,b);
			}
	}

	private static void well(KingdomLot p) {
		p.box(-1,-1,-1,1,-1,1,Blocks.STONE_BRICKS);
		p.box(-1,0,-1,1,0,1,Blocks.COBBLESTONE);
		p.put(0,0,0,Blocks.WATER);
		for (int i=0;i<4;i++) {
			var side=p.at(0,0,i);
			side.put(-1,1,1,Blocks.MOSSY_STONE_BRICKS);
			side.stair(0,1,1,Blocks.STONE_BRICK_STAIRS,NORTH);
			side.put(0,0,2,STUD);
		}
		for (int s:BOTH) {
			p.put(s*2,1,0,Blocks.CHISELED_STONE_BRICKS);
			p.box(s*2,2,0,s*2,5,0,OAK);
			p.corbel(s*2,4,-1,Blocks.SPRUCE_STAIRS,SOUTH);
			p.corbel(s*2,4,1,Blocks.SPRUCE_STAIRS,NORTH);
			p.box(s*2,5,-2,s*2,5,2,BEAM);
			p.hanging(s*2,4,s*2);
			p.shutter(s*2,3,1,Blocks.OAK_TRAPDOOR);
		}
		p.box(-2,4,0,2,4,0,BEAM);
		p.put(0,3,0,Blocks.IRON_CHAIN);
		p.put(0,2,0,Blocks.CAULDRON);
		for (int x=-3;x<=3;x++) {
			for (int s:BOTH) {
				p.stair(x,5,s*2,Blocks.BRICK_STAIRS,s>0?NORTH:SOUTH);
				p.stair(x,6,s,Blocks.BRICK_STAIRS,s>0?NORTH:SOUTH);
			}
			p.put(x,5,0,Math.abs(x)==3?STUD:Blocks.BRICKS);
			p.put(x,6,0,Blocks.BRICKS);
			p.put(x,7,0,Math.abs(x)==3?Blocks.BRICK_WALL:Blocks.BRICK_SLAB);
		}
	}

	// The trestles line up along the old cart track. Keep a clear aisle
	// behind the counter so each vendor can step out at either end.
	private static void stall(KingdomLot p,int trade) {
		if (!p.near(-4,-3,4,3)) return;
		p.box(-3,0,-2,3,0,2,Blocks.SPRUCE_PLANKS);
		for (int s:BOTH) {
			for (int t:BOTH) {
				p.put(3*s,1,2*t,BEAM);
				p.box(3*s,2,2*t,3*s,4,2*t,Blocks.OAK_FENCE);
			}
			p.box(-3,4,2*s,3,4,2*s,BEAM);
			p.box(3*s,4,-1,3*s,4,1,BEAM);
		}
		switch (trade) {
			case 0 -> breadTent(p);
			case 1 -> silk(p);
			case 2 -> parasol(p);
			case 3 -> store(p);
		}
		p.box(-2,1,1,2,1,1,trade==0?Blocks.STRIPPED_BIRCH_WOOD:trade==2?Blocks.BAMBOO_MOSAIC:BEAM);
		p.box(-2,1,-2,0,1,-2,Blocks.SPRUCE_PLANKS);
		if (trade==0 || trade==1)
			for (int u=-1;u<=2;u++) p.shutter(u,1,2,trade==0?Blocks.OAK_TRAPDOOR:Blocks.BIRCH_TRAPDOOR);
		p.workstation(-2,1,1,Blocks.BARREL);
		switch (trade) {
			case 0 -> {
				p.put(-2,2,1,Blocks.CAKE);
				p.put(-1,2,1,Blocks.BAMBOO_MOSAIC_SLAB);
				p.put(0,2,1,Blocks.BAMBOO_MOSAIC_SLAB);
				p.put(2,2,1,Blocks.HONEYCOMB_BLOCK);
				p.put(-2,2,-2,Blocks.HAY_BLOCK);
				p.workstation(-1,2,-2,Blocks.SPRUCE_SHELF);
				p.put(-3,1,-1,Blocks.CRAFTING_TABLE);
				p.put(3,1,2,Blocks.HAY_BLOCK);
			}
			case 1 -> {
				p.put(1,2,1,Blocks.CARPET.white());
				p.put(2,2,1,GOLD);
				p.put(-2,2,1,Blocks.WOOL.orange());
				p.workstation(-2,2,-2,Blocks.LOOM);
				p.put(0,2,-2,Blocks.POTTED_DANDELION);
				p.box(-3,1,-1,-3,2,-1,WHITE);
			}
			case 2 -> {
				p.put(-2,2,1,Blocks.HONEYCOMB_BLOCK);
				p.put(-1,2,1,Blocks.FLOWER_POT);
				p.put(2,2,1,Blocks.POTTED_DANDELION);
				p.workstation(-1,2,-2,Blocks.BEEHIVE);
				p.workstation(0,2,-2,Blocks.BARREL);
				p.put(-3,1,-1,Blocks.COMPOSTER);
			}
			case 3 -> {
				p.put(2,2,1,Blocks.PUMPKIN);
				p.put(-2,2,1,Blocks.HAY_BLOCK);
				p.put(0,2,1,Blocks.OAK_SLAB);
				p.put(-2,2,-2,Blocks.MELON);
				p.box(-3,1,-1,-2,1,-1,Blocks.HAY_BLOCK);
				p.workstation(-1,2,-2,Blocks.BARREL);
			}
		}
	}

	// The orange selvage on the baker's linen picks up the red brick of the oven roof.
	private static void breadTent(KingdomLot p) {
		for (int u=-4;u<=4;u++) {
			int a=Math.abs(u);
			Block b=a==4?Blocks.WOOL.orange():a==3?GOLD:WHITE;
			p.box(u,5,-2,u,5,2,b);
			p.put(u,4,3,a==4?BEAM:a%2==0?GOLD:WHITE);
			p.put(u,5,3,b);
			p.put(u,6,-1,a==4?BEAM:b);
			p.put(u,6,0,a==4?BEAM:b);
		}
		p.box(-3,4,0,3,4,0,BEAM);
		p.hanging(2,3,0);
		p.box(3,2,2,3,4,2,Blocks.OAK_FENCE);
		p.put(3,4,1,BEAM);
		p.shutter(-3,3,3,Blocks.OAK_TRAPDOOR);
		p.shutter(3,3,3,Blocks.OAK_TRAPDOOR);
	}

	// The cloth tent climbs to a high cross pole. Long folded ends hang
	// against the posts instead of masking the view over the whole counter.
	private static void silk(KingdomLot p) {
		for (int u=-4;u<=4;u++) {
			int a=Math.abs(u);
			int y=8-a;
			Block b=a==0?Blocks.WOOL.orange():a<3?GOLD:WHITE;
			for (int v=-2;v<=3;v++) {
				p.put(u,y,v,b);
				if (a<=3) p.put(u,y-1,v,b);
			}
		}
		for (int s:BOTH) {
			p.box(0,5,s*2,0,7,s*2,BEAM);
			p.box(3*s,2,3,3*s,4,3,s<0?Blocks.WOOL.orange():GOLD);
			p.put(3*s,3,3,WHITE);
		}
		p.box(0,7,-2,0,7,3,BEAM);
		p.put(0,7,3,STUD);
		p.box(-2,4,-2,2,4,-2,BEAM);
		p.put(0,6,3,Blocks.IRON_CHAIN);
		p.hanging(0,5,3);
	}

	// A squat golden umbrella with clipped corners and a cream crown.
	private static void parasol(KingdomLot p) {
		for (int u=-4;u<=4;u++) for (int v=-3;v<=3;v++) {
			int a=Math.abs(u),d=Math.abs(v);
			if (a+d>5) continue;
			boolean edge=d==3 || a==4 || a+d==5;
			p.put(u,5,v,edge?GOLD:Blocks.WOOL.orange());
			if (!edge) p.put(u,6,v,a+d<2?WHITE:GOLD);
			if (edge && a+d==5) p.put(u,4,v,WHITE);
		}
		p.box(-3,4,0,3,4,0,BEAM);
		p.put(0,7,0,STUD);
		p.hanging(-2,3,0);
		for (int s:BOTH) {
			p.put(s*2,1,2,Blocks.BEEHIVE);
			p.put(s*2,2,2,Blocks.POTTED_DANDELION);
		}
	}

	// An open-fronted rack with a sloping board roof. The loose end of
	// the canvas only covers the grain, leaving the melons in the light.
	private static void store(KingdomLot p) {
		for (int u=-3;u<=3;u++) {
			p.box(u,5,-2,u,5,0,Blocks.SPRUCE_SLAB);
			p.box(u,5,1,u,5,2,Blocks.OAK_PLANKS);
			p.stair(u,5,3,Blocks.OAK_STAIRS,NORTH);
			if (u<0) {
				p.box(u,6,0,u,6,2,u==-2?WHITE:GOLD);
				p.put(u,5,3,u==-2?WHITE:GOLD);
				p.put(u,4,3,u==-2?WHITE:GOLD);
			}
		}
		p.box(-3,4,0,3,4,0,BEAM);
		p.box(1,4,2,3,4,2,BEAM);
		p.hanging(2,3,2);
		p.put(-3,1,2,Blocks.HAY_BLOCK);
		p.put(-3,2,2,Blocks.HAY_BLOCK);
		p.put(-2,1,2,Blocks.MELON);
	}

	private static void lantern(KingdomCanvas c,int x,int z,int rotation) {
		var p=new KingdomLot(c,x,z,rotation);
		if (!p.near(-1,0,1,2)) return;
		p.put(0,1,0,Blocks.MOSSY_COBBLESTONE);
		p.put(0,2,0,Blocks.COBBLESTONE_WALL);
		p.box(0,3,0,0,6,0,Blocks.SPRUCE_FENCE);
		p.box(0,6,0,0,6,2,BEAM);
		p.corbel(0,5,1,Blocks.SPRUCE_STAIRS,NORTH);
		p.put(0,7,0,STUD);
		p.put(0,5,2,Blocks.IRON_CHAIN);
		p.hanging(0,4,2);
	}

	private static void yards(KingdomCanvas c) {
		if (c.near(-31,-25,-22,-13)) {
			oak(c,-27,-20);
			border(c,-30,-16,7);
			c.box(-29,1,-24,-26,1,-24,Blocks.HAY_BLOCK);
			c.box(-28,2,-24,-27,2,-24,Blocks.HAY_BLOCK);
		}
		if (c.near(-31,14,-20,26)) {
			oak(c,-26,21);
			border(c,-29,16,8);
			border(c,-30,24,9);
			var bees=new KingdomLot(c,-23,19,2);
			bees.box(-1,1,0,1,1,0,BEAM);
			for (int i=-1;i<=1;i++) {
				bees.workstation(i,2,0,Blocks.BEEHIVE);
				bees.put(i,3,0,Blocks.OAK_SLAB);
			}
		}
		if (c.near(16,-25,31,-15)) {
			oak(c,23,-20);
			border(c,16,-18,5);
			c.box(25,1,-23,28,1,-23,Blocks.OAK_LEAVES);
			c.box(28,1,-23,28,1,-17,Blocks.OAK_LEAVES);
			c.box(25,1,-21,26,1,-20,Blocks.HAY_BLOCK);
			c.put(26,2,-21,Blocks.HAY_BLOCK);
			c.put(26,1,-18,Blocks.WATER_CAULDRON);
		}
		if (c.near(16,14,31,26)) {
			c.box(17,1,18,17,1,24,Blocks.OAK_LEAVES);
			c.box(17,1,24,28,1,24,Blocks.OAK_LEAVES);
			border(c,20,22,8);
			border(c,23,16,6);
			for (int z=18;z<=20;z++) for (int x=20;x<=27;x++) {
				if (x==24 && z==19) {
					c.state(x,0,z,Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP)
							.setValue(BlockStateProperties.WATERLOGGED,true));
					c.put(x,2,z,Blocks.LIGHT);
					continue;
				}
				if (z==18 && (x==22 || x==23)) {
					c.put(x,0,z,Blocks.COARSE_DIRT);
					c.put(x,1,z,Blocks.PUMPKIN);
					continue;
				}
				c.state(x,0,z,Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7));
				c.state(x,1,z,Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7,5+hash(x,z)%3));
			}
			c.put(19,1,17,Blocks.COMPOSTER);
		}
		if (c.near(-31,-11,-28,12)) {
			border(c,-31,-9,3);
			border(c,-31,8,4);
		}
		if (c.near(-6,17,0,24)) {
			border(c,-6,20,6);
			border(c,-5,22,4);
			sunflower(c,-5,21);
			sunflower(c,-4,21);
		}
	}

	private static void border(KingdomCanvas c,int x,int z,int n) {
		for (int i=0;i<n;i++) {
			c.put(x+i,0,z,Blocks.GRASS_BLOCK);
			c.put(x+i,1,z,i%5==4?Blocks.OXEYE_DAISY:i%4==1?Blocks.FERN:Blocks.DANDELION);
		}
	}

	private static void sunflower(KingdomCanvas c,int x,int z) {
		c.put(x,1,z,Blocks.SUNFLOWER);
		c.state(x,2,z,Blocks.SUNFLOWER.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void oak(KingdomCanvas c,int x,int z) {
		for (int i=1;i<=3;i++) {
			c.put(x-i,3+i,z,OAK);
			c.put(x-i+1,3+i,z,OAK);
			c.put(x+1,4+i,z-1,OAK);
		}
		for (int[] b:new int[][]{{-2,6,1},{2,7,-1},{0,9,0},{1,7,2},{-2,8,-1}}) {
			for (int i=-2;i<=2;i++) for (int j=-2;j<=2;j++) {
				int d=Math.abs(i)+Math.abs(j);
				if (d>3 || d==3 && hash(x+i+b[0],z+j+b[2])%3==1) continue;
				int h=b[1]-(d>>1),u=x+i+b[0],v=z+j+b[2];
				c.box(u,h,v,u,h+(d<3?1:0),v,Blocks.OAK_LEAVES);
			}
		}
		c.box(x,1,z,x,7,z,OAK);
		c.put(x+1,5,z,OAK);
	}
}
