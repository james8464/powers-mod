package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RedstoneSide;

/** The Signal School's ward, its pressure indicator and the independent three-switch bench. */
final class SignalLaboratory {
	private SignalLaboratory() {}

	private static final Block BASE=Blocks.DEEPSLATE_BRICKS;
	private static final Block TRIM=Blocks.POLISHED_TUFF;
	private static final Block BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block WOOD=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block WINE=Blocks.RED_NETHER_BRICKS;
	private static final Block GOLD=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().exposed();

	// The stand-alone terrain tests use a vanilla block registry.
	private static final Block WARD=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","amethyst_ward")).orElse(Blocks.AMETHYST_BLOCK);

	// Right of the stair, the old telegraph becomes a live ward demonstration.
	// The six-block passive field ends before the west stair. Stepping off
	// the plate always lets the circuit go dark, even after a disconnect.
	static void build(KingdomLot p) {
		p.box(-1,24,-5,6,24,6,Blocks.SMOOTH_QUARTZ);
		p.box(-1,24,1,3,24,1,WINE);
		p.box(3,24,2,3,24,4,WINE);
		p.box(4,24,4,6,24,4,GOLD);
		p.put(5,24,4,WARD);
		p.put(5,25,4,Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE);
		// One continuous lead from the plate to the aisle. Lamps below the dust
		// show the state from the stairs without a separate power source.
		var wire=Blocks.REDSTONE_WIRE.defaultBlockState()
				.setValue(BlockStateProperties.EAST_REDSTONE,RedstoneSide.SIDE)
				.setValue(BlockStateProperties.WEST_REDSTONE,RedstoneSide.SIDE);
		for (int x=1;x<=4;x++) {
			p.put(x,24,4,x%2==1 ? Blocks.REDSTONE_LAMP : BASE);
			p.state(x,25,4,wire);
		}
		p.box(6,25,3,6,28,5,Blocks.STAINED_GLASS.red());
		for (int z:new int[]{3,5}) {
			p.put(5,25,z,Blocks.REDSTONE_LAMP);
			p.box(5,26,z,5,28,z,Blocks.IRON_CHAIN);
			p.box(4,29,z,6,29,z,BASE);
			p.put(4,25,z,Blocks.CHISELED_TUFF_BRICKS);
			p.put(4,26,z,Blocks.STAINED_GLASS.red());
			p.put(4,27,z,Blocks.STAINED_GLASS.red());
			p.put(4,28,z,GRILLE);
		}
		p.box(4,29,4,6,29,4,TRIM);
		p.box(5,30,4,5,31,4,BEAM);
		p.put(5,29,4,LIGHT);
		// A short, insulated bank of repeaters behind the control levers.
		p.box(-1,25,-3,4,25,-3,WOOD);
		for (int x=0;x<=4;x+=2) {
			p.state(x,26,-3,Blocks.REPEATER.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
			p.put(x,26,-4,Blocks.REDSTONE_LAMP);
			p.put(x,25,-4,BASE);
		}
		for (int x:new int[]{1,3}) {
			p.put(x,25,-2,WOOD);
			p.put(x,26,-2,Blocks.SMOOTH_QUARTZ_SLAB);
			p.put(x,27,-2,BEAM);
		}
		p.put(-1,26,-3,Blocks.POTTED_RED_TULIP);
		p.box(0,28,-2,4,28,-2,Blocks.DARK_OAK_SLAB);
		for (int x:new int[]{0,4}) p.box(x,29,-2,x,31,-2,Blocks.IRON_CHAIN);
		p.put(2,28,-2,LIGHT);
		// The weights hang well above the sample bench so the brewing stand
		// stays usable from the ward side of the room.
		p.box(0,31,6,4,31,6,BEAM);
		for (int x:new int[]{0,4}) p.box(x,28,6,x,30,6,Blocks.IRON_CHAIN);
		for (int x=0;x<=4;x++) p.topSlab(x,27,6,Blocks.SMOOTH_QUARTZ_SLAB);
		for (int x=1;x<=3;x++) {
			p.put(x,28,6,x==2 ? LIGHT : Blocks.STAINED_GLASS.red());
			p.put(x,29,6,x==2 ? Blocks.STAINED_GLASS.red() : WINE);
		}
		p.box(-1,25,6,-1,27,6,Blocks.BOOKSHELF);
		p.box(0,25,6,0,26,6,Blocks.BOOKSHELF);
		p.box(1,25,6,3,25,6,WOOD);
		p.put(1,26,6,Blocks.BREWING_STAND);
		p.put(2,26,6,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(3,26,6,Blocks.POTTED_RED_TULIP);
		// A working circuit bench in the upper lab. Each lever is mounted
		// directly on its own lamp so it needs no neighbour updates at generation.
		for(int x=0;x<=4;x+=2) {
			p.put(x,25,-2,BEAM);
			p.put(x,26,-2,Blocks.REDSTONE_LAMP);
			p.state(x,26,-1,Blocks.LEVER.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
			p.put(x,27,-2,GRILLE);
		}
	}
}
