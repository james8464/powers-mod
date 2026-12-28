package com.powers;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A collision-solid, light-transmitting sheet. Mirrored geometry lives below its top face. */
public final class StillMirrorBlock extends TransparentBlock {
	StillMirrorBlock(Properties properties) {
		super(properties);
	}

	// The vanilla-only terrain harness has no Fabric entrypoint. Resolve once at first use
	// after registry freeze, so the same painter can run there without registering mod content.
	private static final class Palette {
		static final BlockState SURFACE = lookup("still_mirror") instanceof StillMirrorBlock mirror
				? mirror.defaultBlockState() : Blocks.STAINED_GLASS.lightBlue().defaultBlockState();
		static final MemoryFragmentBlock FRAGMENT = lookup("memory_fragment") instanceof MemoryFragmentBlock block
				? block : null;

		private static Block lookup(String name) {
			return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(PowersMod.MOD_ID, name));
		}
	}

	public static BlockState surface() {
		return Palette.SURFACE;
	}

	public static BlockState fragment(Block block) {
		return fragment(MemoryFragmentBlock.Piece.of(block), Direction.NORTH);
	}

	public static BlockState furnace(Direction facing) {
		return fragment(MemoryFragmentBlock.Piece.FURNACE, facing);
	}

	public static BlockState chest(Direction facing) {
		return fragment(MemoryFragmentBlock.Piece.CHEST, facing);
	}

	public static BlockState bed(Direction feetToHead, boolean head) {
		return fragment(head ? MemoryFragmentBlock.Piece.HEAD : MemoryFragmentBlock.Piece.FOOT, feetToHead);
	}

	private static BlockState fragment(MemoryFragmentBlock.Piece piece, Direction facing) {
		if (Palette.FRAGMENT == null) return piece.placeholder.defaultBlockState();
		return Palette.FRAGMENT.defaultBlockState().setValue(MemoryFragmentBlock.PIECE, piece)
				.setValue(MemoryFragmentBlock.FACING, facing);
	}

	public static BlockState reflection(BlockState state) {
		return state.getBlock() instanceof MemoryFragmentBlock
				? state.setValue(MemoryFragmentBlock.REFLECTED, true) : state;
	}
}
