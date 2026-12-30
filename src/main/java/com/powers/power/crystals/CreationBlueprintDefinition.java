package com.powers.power.crystals;

import net.minecraft.resources.Identifier;

import java.util.List;

/** Immutable, validated server-data definition for Creativity Manifestation. */
public record CreationBlueprintDefinition(
		String id, String name, List<BlockEntry> blocks, Identifier template, boolean clearFloor) {
	public CreationBlueprintDefinition(String id, String name, List<BlockEntry> blocks, Identifier template) {
		this(id, name, blocks, template, false);
	}

	public record Offset(int x, int y, int z) { }
	public record BlockEntry(Offset offset, Identifier block, String orientation) {
		public BlockEntry(Offset offset, Identifier block) {
			this(offset, block, "");
		}
	}

	public CreationBlueprintDefinition {
		blocks = List.copyOf(blocks);
	}

	public boolean isVanillaTemplate() {
		return template != null;
	}
}
