package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** The old keeper's descent. The timber cut gives way to a much older sanctuary in the spring. */
final class EmberCrypt {
	private static final Block RIB=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block BAND=Blocks.CHISELED_POLISHED_BLACKSTONE;
	private static final Block WORN=Blocks.CRACKED_DEEPSLATE_TILES;
	private static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block RUBY=Blocks.STAINED_GLASS.red();
	private static final int[] SIDES={-1,1};

	private EmberCrypt() {}

	static void paint(KingdomCanvas site) {
		if (!site.near(-28,-26,0,9)) return;
		if (site.near(-27,-11,0,9)) {
			hollow(site);
			stairs(site);
		}
		if (!site.near(-28,-26,-12,-12)) return;
		// Local zero now marks the pavement beneath the crystal, world -81,57,-4560.
		var cave=new KingdomCanvas(site.index,site.minX+19,site.minZ+22,
				(x,y,z,s)->site.state(x-19,y-17,z-22,s));
		vault(cave);
		water(cave);
		arcade(cave);
		memorial(cave);
		relic(cave);
	}

	private static void hollow(KingdomCanvas c) {
		// A worn trail around the outside of the rose walk. Keep the west sill unobstructed.
		for (int x=-14;x<=-4;x++) c.put(x,0,9,x==-10 || x==-6 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
		for (int z=0;z<9;z++) {
			c.put(-14,0,z,z==2 || z==6 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
			if (z>2) c.put(-13,0,z,z==4 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
		}
		// Only the opening and its two cheeks touch the surface. Trim both halves of tall grass.
		for (int x=-19;x<=-15;x++) for (int z=-3;z<=3;z++) {
			int h=EmberWood.bank(x,z);
			c.box(x,h+1,z,x,h+2,z,Blocks.AIR);
		}
		// The only tell from the bedroom is a mossy course set back under the stone lip.
		c.box(-19,-1,-1,-15,2,1,Blocks.AIR);
		c.box(-16,3,-1,-15,3,1,Blocks.AIR);
		c.box(-19,-2,-1,-15,-2,1,Blocks.STONE_BRICKS);
		c.box(-15,-1,-1,-15,-1,1,Blocks.MOSSY_COBBLESTONE);
		for (int z=-1;z<=1;z++) {
			c.stair(-15,0,z,z==-1?Blocks.MOSSY_STONE_BRICK_STAIRS:Blocks.STONE_BRICK_STAIRS,Direction.EAST);
			c.stair(-16,-1,z,Blocks.COBBLESTONE_STAIRS,Direction.EAST);
		}
		c.put(-17,-2,1,Blocks.MOSSY_STONE_BRICKS);
		c.put(-19,-2,0,Blocks.CRACKED_STONE_BRICKS);
		c.box(-19,2,-1,-17,2,1,Blocks.STONE);
		c.put(-17,2,1,Blocks.ROOTED_DIRT);
		for (int s:SIDES) {
			int z=s*2;
			c.box(-19,-1,z,-17,1,z,Blocks.STONE_BRICKS);
			c.put(-17,0,z,Blocks.MOSSY_STONE_BRICKS);
			c.put(-18,1,z,Blocks.CRACKED_STONE_BRICKS);
			c.put(-19,-1,z,Blocks.MOSSY_COBBLESTONE);
			c.box(-16,-1,z,-16,1,z,Blocks.DIRT);
			c.put(-16,2,z,Blocks.GRASS_BLOCK);
			c.put(-15,1,z,Blocks.GRASS_BLOCK);
			var lilac=Blocks.LILAC.defaultBlockState();
			c.state(-15,2,z,lilac);
			c.state(-15,3,z,lilac.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			int n=s<0?-4:4;
			c.box(-19,7,n-1,-16,8,n+1,Blocks.BIRCH_LEAVES);
			c.box(-17,6,n-1,-15,7,n+1,Blocks.BIRCH_LEAVES);
			c.box(-17,6,n-s*2,-16,6,n-s*2,Blocks.BIRCH_LEAVES);
			c.box(-18,9,n-1,-16,9,n+1,Blocks.BIRCH_LEAVES);
			c.box(-17,2,n,-17,8,n,Blocks.BIRCH_LOG);
		}
		c.box(-16,3,-1,-16,5,-1,Blocks.BIRCH_LEAVES);
		c.put(-16,5,-2,Blocks.BIRCH_LEAVES);
	}

	private static void stairs(KingdomCanvas c) {
		// Saving the old adit took three timber frames. Nothing here is held up by loose gravel.
		for (int i=0;i<5;i++) {
			int x=-20-i,y=-2-i;
			c.box(x,y+1,0,x,y+3,1,Blocks.AIR);
			for (int z=0;z<=1;z++) c.stair(x,y,z,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
			if ((i&1)==0) {
				c.box(x,y,-1,x,y+3,-1,BEAM);
				c.box(x,y,2,x,y+3,2,BEAM);
				c.box(x,y+4,-1,x,y+4,2,BEAM);
			}
		}
		c.box(-26,-7,-1,-25,-7,1,Blocks.POLISHED_ANDESITE);
		c.box(-26,-6,-1,-25,-3,1,Blocks.AIR);
		c.box(-27,-5,0,-27,-4,0,Blocks.AIR);
		c.put(-27,-6,0,Blocks.TUFF_BRICKS);
		c.put(-27,-5,0,Blocks.REDSTONE_TORCH);
		c.put(-26,-3,1,Blocks.HANGING_ROOTS);
		for (int i=0;i<10;i++) {
			int z=-2-i,y=-7-i;
			c.box(-26,y+1,z,-25,y+3,z,Blocks.AIR);
			for (int x=-26;x<=-25;x++) c.stair(x,y,z,i<4 ? Blocks.STONE_BRICK_STAIRS
					: Blocks.DEEPSLATE_BRICK_STAIRS,Direction.SOUTH);
			if (i==2 || i==7 || i==9) {
				for (int x:new int[]{-27,-24}) {
					c.box(x,y,z,x,y+3,z,RIB);
					c.put(x,y+2,z,BAND);
				}
				c.box(-27,y+4,z,-24,y+4,z,RIB);
				if (i==7) c.put(-24,y+1,z,Blocks.MOSSY_STONE_BRICKS);
			}
		}
		// Pairs of low red flames lead away from daylight, then disappear into the spring.
		for (int i:new int[]{2,7}) {
			int y=-5-i,z=-2-i;
			c.state(-26,y,z,Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
			c.state(-25,y,z,Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST));
		}
	}

	// Crown heights from the back wall south to the entry, x -9..7. Rock left uncut at the edges.
	private static final String[] CROWN={
			"00000000000000000",
			"00445567898765544",
			"00456678999876654",
			"03456788999887654",
			"03566778999887643",
			"34566788899876543",
			"34556778888876540",
			"34556677888876643",
			"03455667788876643",
			"03455666777766543",
			"04455566777665540",
			"03444556677655400",
			"03344555666544300",
			"00444445555430000",
			"00440000000000000"
	};

	private static void vault(KingdomCanvas c) {
		for (int z=-4;z<=10;z++) for (int x=-9;x<=7;x++) {
			int h=CROWN[z+4].charAt(x+9)-'0';
			if (h==0) continue;
			c.box(x,1,z,x,h-1,z,Blocks.AIR);
			c.put(x,h,z,h>=8 ? Blocks.DEEPSLATE : h>=6 ? Blocks.TUFF : Blocks.ANDESITE);
			c.put(x,0,z,h>=6 ? Blocks.DEEPSLATE_BRICKS : Blocks.TUFF);
		}
		// The original bridge turns across the spring. Its pale curb survives in long fragments.
		c.box(-7,0,5,-6,0,10,Blocks.POLISHED_ANDESITE);
		c.box(-6,0,5,1,0,6,Blocks.DEEPSLATE_TILES);
		c.box(-1,0,1,1,0,6,Blocks.DEEPSLATE_TILES);
		c.box(-5,0,7,-2,0,7,Blocks.POLISHED_ANDESITE);
		c.box(-4,0,5,-2,0,5,Blocks.POLISHED_ANDESITE);
		c.box(1,0,2,1,0,5,Blocks.POLISHED_ANDESITE);
		c.box(-1,0,3,-1,0,4,Blocks.POLISHED_ANDESITE);
		c.put(-5,0,6,WORN);
		c.put(-1,0,2,WORN);
		c.put(0,0,4,BAND);
		c.put(-7,0,8,Blocks.CRACKED_STONE_BRICKS);
		c.put(-7,0,6,Blocks.MOSSY_STONE_BRICKS);
		c.box(-8,1,5,-8,3,5,Blocks.TUFF);
		c.put(-8,1,6,Blocks.TUFF_SLAB);
		// The first rib broke into the spring, leaving a jagged stump across from its pier.
		c.box(-5,1,8,-5,3,8,RIB);
		c.put(-5,2,8,BAND);
		c.put(-5,4,8,Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
		c.put(-5,1,7,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		c.put(-4,1,8,Blocks.TUFF);
		c.put(-4,2,8,Blocks.TUFF_SLAB);
		c.put(-4,1,9,Blocks.COBBLESTONE_SLAB);
		c.put(-8,3,6,Blocks.HANGING_ROOTS);
		c.put(-6,3,7,Blocks.HANGING_ROOTS);
		c.put(-7,3,6,Blocks.HANGING_ROOTS);
	}

	private static void spring(KingdomCanvas c,int z,int left,int right) {
		for (int x=left;x<=right;x++) {
			c.put(x,-1,z,x==left || x==right ? Blocks.POLISHED_BASALT : Blocks.BLACKSTONE);
			c.put(x,0,z,Blocks.WATER);
		}
	}

	private static void water(KingdomCanvas c) {
		spring(c,0,-4,-3);
		spring(c,1,-5,-2);
		spring(c,2,-5,-2);
		spring(c,3,-5,-2);
		spring(c,4,-4,-2);
		c.put(-3,-1,1,Blocks.REDSTONE_ORE);
		c.put(-4,-1,2,Blocks.REDSTONE_ORE);
		c.box(-7,1,2,-7,3,2,RIB);
		c.put(-7,4,2,BAND);
		c.put(-6,4,2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		c.put(-6,1,2,Blocks.MOSSY_STONE_BRICKS);
		c.put(-6,1,3,Blocks.MOSSY_STONE_BRICK_SLAB);
		c.put(-5,1,4,Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
		c.put(-5,2,4,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		c.put(-6,1,0,Blocks.MOSS_BLOCK);
		c.put(-7,1,0,Blocks.TUFF);
		c.put(-7,2,0,Blocks.BROWN_MUSHROOM);
		c.put(-6,1,-1,Blocks.MOSSY_COBBLESTONE_SLAB);

		// A cold source picks out the calcite vein on the far bank, below the eastern ledge.
		spring(c,0,3,4);
		spring(c,1,2,5);
		spring(c,2,2,5);
		spring(c,3,2,5);
		spring(c,4,2,5);
		spring(c,5,3,5);
		spring(c,6,4,4);
		c.put(5,-1,3,Blocks.SEA_LANTERN);
		c.box(6,1,2,6,3,4,Blocks.TUFF);
		c.box(6,1,3,6,3,3,Blocks.CALCITE);
		c.box(5,4,3,6,4,3,Blocks.CALCITE);
		c.put(5,3,3,Blocks.CALCITE);
		c.put(5,1,0,Blocks.TUFF);
		c.put(6,1,1,Blocks.CALCITE);
		c.put(5,1,6,Blocks.ANDESITE);
		c.put(5,2,6,Blocks.CALCITE);
		c.put(4,1,7,Blocks.TUFF_SLAB);
		c.put(3,1,6,Blocks.MOSSY_STONE_BRICK_SLAB);
		c.put(3,1,7,Blocks.MOSS_BLOCK);
		c.put(3,2,7,Blocks.AZALEA);
		c.put(4,5,2,Blocks.HANGING_ROOTS);
		c.put(6,3,1,Blocks.HANGING_ROOTS);
	}

	private static void arcade(KingdomCanvas c) {
		// Six empty seats flank the seventh. Two of the copper caps are long gone.
		var trim=Blocks.CUT_COPPER.waxed().exposed();
		for (int x=-7;x<=7;x++) {
			int u=Math.abs(x);
			int top=u>=3 ? 5 : u==2 ? 6 : 7;
			c.box(x,1,-3,x,top,-3,Blocks.DEEPSLATE_TILES);
			if ((u&1)==1) {
				c.box(x,1,-2,x,top-1,-2,RIB);
				c.put(x,1,-2,Blocks.POLISHED_BLACKSTONE);
				c.put(x,top-1,-2,BAND);
			} else if (u>0) {
				c.put(x,1,-2,Blocks.POLISHED_BLACKSTONE);
				c.put(x,2,-2,Blocks.RED_NETHER_BRICK_SLAB);
				c.put(x,2,-3,BAND);
				c.put(x,3,-3,Blocks.POLISHED_BASALT);
				c.put(x,top-1,-2,x==-4 || x==6 ? WORN : trim);
			}
			c.put(x,top,-2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		}
		// The old copper hoop doubles back around a dark window behind the stone.
		for (int s:SIDES) {
			c.box(s,2,-3,s,6,-3,trim);
			c.box(2*s,4,-2,2*s,5,-2,trim);
			c.put(s,6,-2,trim);
			c.put(s,7,-2,RIB);
			c.put(2*s,1,-1,Blocks.RED_NETHER_BRICKS);
			c.state(2*s,2,-1,Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES,s<0?2:3)
					.setValue(BlockStateProperties.LIT,true));
		}
		c.put(0,7,-2,BAND);
		c.put(0,6,-2,trim);
		c.box(0,2,-3,0,5,-3,Blocks.OBSIDIAN);
		c.box(-2,1,7,-2,4,7,RIB);
		c.put(-2,2,7,BAND);
		c.box(2,1,7,2,4,7,RIB);
		c.put(2,2,7,BAND);
		var arch=new KingdomLot(c,0,7,0);
		for (int s:SIDES) {
			arch.corbel(s,4,0,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,s>0?Direction.EAST:Direction.WEST);
			arch.put(s*2,5,0,BAND);
		}
		arch.box(-1,5,0,1,5,0,RIB);
		arch.put(0,5,0,trim);
		arch.box(-1,6,0,1,6,0,Blocks.DEEPSLATE_BRICK_SLAB);
	}

	// Seven points of light at the foot of an empty bier. Look back through the broken arch.
	private static void memorial(KingdomCanvas c) {
		Block[] lights={Blocks.STAINED_GLASS.orange(),Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.green(),
				RUBY,Blocks.STAINED_GLASS.lightBlue(),Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.purple()};
		c.box(-3,1,9,3,4,9,Blocks.MOSSY_STONE_BRICKS);
		for (int x=-3;x<=3;x++) {
			int y=4-Math.abs(x);
			c.put(x,y,10,Blocks.OCHRE_FROGLIGHT);
			c.put(x,y,9,lights[x+3]);
			c.put(x,0,8,Blocks.SPRUCE_PLANKS);
		}
		c.put(0,2,9,Blocks.CHISELED_STONE_BRICKS);
		c.put(0,3,9,BAND);
		c.box(-1,1,8,1,1,8,Blocks.STRIPPED_SPRUCE_WOOD);
		c.box(-1,2,8,1,2,8,Blocks.DARK_OAK_SLAB);
		c.put(0,1,8,Blocks.CHISELED_COPPER.waxed().exposed());
		c.put(0,2,8,Blocks.POTTED_POPPY);
		for (int s:SIDES) {
			c.put(2*s,1,8,Blocks.TUFF_BRICKS);
			c.put(2*s,2,8,Blocks.LANTERN);
		}
	}

	private static void relic(KingdomCanvas c) {
		c.box(-1,0,-1,1,0,1,Blocks.POLISHED_BLACKSTONE);
		c.put(0,0,1,Blocks.CHISELED_NETHER_BRICKS);
		// A glass cross set into a timber raft. The west corner broke away over the water.
		c.box(-1,0,2,1,0,5,Blocks.SPRUCE_PLANKS);
		c.box(-4,0,6,1,0,6,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			int end=s<0?3:4;
			for (int z=2;z<=end;z++) {
				c.put(s,0,z,Blocks.GLASS);
				c.put(s,-1,z,z==3?Blocks.SHROOMLIGHT:Blocks.STRIPPED_SPRUCE_WOOD);
			}
			c.put(2*s,0,3,Blocks.GLASS);
			c.put(2*s,-1,3,Blocks.SHROOMLIGHT);
			c.box(2*s,2,0,2*s,4,0,Blocks.MOSSY_COBBLESTONE);
			c.put(2*s,1,0,Blocks.COBBLESTONE);
			c.stair(2*s,1,1,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			c.put(2*s,5,0,Blocks.COBBLESTONE_SLAB);
			c.state(s,3,0,Blocks.END_ROD.defaultBlockState()
					.setValue(BlockStateProperties.FACING,s<0?Direction.EAST:Direction.WEST));
		}
		c.put(0,1,0,Blocks.LODESTONE);
		c.put(0,2,0,RUBY);
		c.state(0,4,0,Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN));
		c.box(0,5,-1,0,7,0,Blocks.MOSSY_COBBLESTONE);
		c.box(-1,6,0,1,7,0,Blocks.COBBLESTONE);
		c.box(-1,7,-1,1,8,1,Blocks.ANDESITE);
	}
}
