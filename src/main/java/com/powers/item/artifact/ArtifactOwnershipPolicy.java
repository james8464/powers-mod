package com.powers.item.artifact;

import java.util.EnumSet;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Fail-closed mythic ownership scan over direct, exposed player-inventory slots only. */
public final class ArtifactOwnershipPolicy {
	private static final int ALIGNMENT_COUNT = ArtifactAlignment.values().length;

	private ArtifactOwnershipPolicy() {
	}

	/**
	 * Accepts direct entries exposed by the player inventory, including mod-added
	 * top-level slots. It intentionally never asks carrier items, data components,
	 * or foreign container APIs for nested contents.
	 */
	public static boolean carriesTopLevel(Container inventory, Predicate<ItemStack> matches) {
		if (inventory == null || matches == null) return false;
		return anyDirect(inventory.getContainerSize(), inventory::getItem,
				stack -> stack != null && !stack.isEmpty() && matches.test(stack));
	}

	/** Both tick paths need both alignments. Read the live inventory once, including added slots. */
	public static EnumSet<ArtifactAlignment> carriedAlignments(Container inventory,
			Function<ItemStack, ArtifactAlignment> resolve) {
		EnumSet<ArtifactAlignment> result = EnumSet.noneOf(ArtifactAlignment.class);
		if (inventory == null || resolve == null) return result;
		int size = inventory.getContainerSize();
		for (int slot = 0; slot < size; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack == null || stack.isEmpty()) continue;
			ArtifactAlignment alignment = resolve.apply(stack);
			if (alignment != null) result.add(alignment);
			if (result.size() == ALIGNMENT_COUNT) break;
		}
		return result;
	}

	static <T> boolean anyDirect(int size, IntFunction<T> entryAt, Predicate<T> matches) {
		if (size <= 0 || entryAt == null || matches == null) return false;
		for (int slot = 0; slot < size; slot++) {
			T entry = entryAt.apply(slot);
			if (entry != null && matches.test(entry)) return true;
		}
		return false;
	}
}
