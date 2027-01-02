package com.powers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

/** Fragments have the silhouette of everyday blocks without inventory, sleep or falling logic.
 * The reflection is visible to the section mesher but absent from picking, collision and support. */
final class MemoryFragmentBlock extends Block {
	enum Piece implements StringRepresentable {
		GRASS(Blocks.GRASS_BLOCK), DIRT(Blocks.DIRT), COBBLE(Blocks.COBBLESTONE),
		STONE(Blocks.STONE), BOOKS(Blocks.BOOKSHELF), OAK(Blocks.OAK_PLANKS),
		LOG(Blocks.OAK_LOG), FURNACE(Blocks.FURNACE, Blocks.SMOOTH_STONE),
		CRAFTING(Blocks.CRAFTING_TABLE), HEAD(Blocks.WOOL.white()), FOOT(Blocks.WOOL.red()),
		CHEST(Blocks.CHEST, Blocks.STRIPPED_OAK_WOOD), SPRUCE(Blocks.SPRUCE_PLANKS),
		GRAVEL(Blocks.GRAVEL, Blocks.ANDESITE), SAND(Blocks.SAND, Blocks.SANDSTONE),
		BIRCH(Blocks.BIRCH_PLANKS);

		private static final Piece[] ALL = values();
		private final Block source;
		final Block placeholder;

		Piece(Block source) { this(source, source); }
		Piece(Block source, Block placeholder) {
			this.source = source;
			this.placeholder = placeholder;
		}

		static Piece of(Block source) {
			for (var piece : ALL) if (source == piece.source) return piece;
			throw new IllegalArgumentException("Unknown Still Sea fragment " + source);
		}

		@Override
		public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
	}

	static final EnumProperty<Piece> PIECE = EnumProperty.create("piece", Piece.class);
	static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	static final BooleanProperty REFLECTED = BooleanProperty.create("reflected");
	private static final VoxelShape BED = Block.box(0, 0, 0, 16, 9, 16);
	private static final VoxelShape CHEST = Block.box(1, 0, 1, 15, 14, 15);

	MemoryFragmentBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(PIECE, Piece.STONE)
				.setValue(FACING, Direction.NORTH).setValue(REFLECTED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PIECE, FACING, REFLECTED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (state.getValue(REFLECTED)) return Shapes.empty();
		return switch (state.getValue(PIECE)) {
			case HEAD, FOOT -> BED;
			case CHEST -> CHEST;
			default -> Shapes.block();
		};
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return state.getValue(REFLECTED) || super.propagatesSkylightDown(state);
	}
}
