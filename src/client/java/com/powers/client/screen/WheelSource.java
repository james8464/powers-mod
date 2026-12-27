package com.powers.client.screen;

import com.powers.PowersItems;
import com.powers.client.ClientActionRegistry;
import com.powers.item.MythicArtifactItem;
import com.powers.item.artifact.ArtifactAlignment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Match the server's selector ownership rules without sending a packet to probe them. */
enum WheelSource {
	PREVIEW, RAINBOW, SIZE, CREATION, SWORD, PARTISAN;

	static WheelSource weapon(ArtifactAlignment alignment) {
		return alignment == ArtifactAlignment.DARKNESS ? SWORD : PARTISAN;
	}

	boolean available(Minecraft client, long revision) {
		if (this == PREVIEW) return true;
		var player = client.player;
		return player != null && player.isAlive() && ClientActionRegistry.revision() <= revision
				&& (matches(player.getMainHandItem()) || matches(player.getOffhandItem()));
	}

	private boolean matches(ItemStack stack) {
		if (stack.isEmpty()) return false;
		if (stack.getItem() instanceof MythicArtifactItem blade) {
			return matchesBlade(blade.alignment(), ClientActionRegistry.artifactActionKey(blade.alignment()));
		}
		return switch (this) {
			case RAINBOW -> stack.is(PowersItems.RAINBOW_CRYSTAL);
			case SIZE -> stack.is(PowersItems.YELLOW_CRYSTAL) || stack.is(PowersItems.RAINBOW_CRYSTAL);
			case CREATION -> stack.is(PowersItems.ORANGE_CRYSTAL);
			default -> false;
		};
	}

	boolean matchesBlade(ArtifactAlignment alignment, String selected) {
		return switch (this) {
			case SWORD, PARTISAN -> this == weapon(alignment);
			case SIZE -> "crystal/size_shift".equals(selected);
			case CREATION -> "crystal/creativity_manifestation".equals(selected);
			default -> false;
		};
	}
}
