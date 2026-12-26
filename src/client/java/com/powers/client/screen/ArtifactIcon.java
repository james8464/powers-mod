package com.powers.client.screen;

import com.powers.PowersItems;
import com.powers.client.AbilityGlyphRenderer;
import com.powers.item.artifact.ArtifactActionDefinition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** The library, bindings and wheel use the same glyph or inventory model for each route. */
record ArtifactIcon(ItemStack item, String glyph) {
	static ArtifactIcon of(ArtifactActionDefinition action) {
		if (action == null) return new ArtifactIcon(ItemStack.EMPTY, null);
		ItemStack item = switch (action.category()) {
			case ROUTED_RITE -> {
				var rite = ArtifactMenuState.rite(action);
				yield rite == null ? ItemStack.EMPTY : AstrolabeScreen.icon(rite);
			}
			case ROUTED_SPELL -> GrimoireIndexScreen.icon(action.abilityId());
			case ROUTED_CRYSTAL -> new ItemStack(switch (action.abilityId()) {
				case "inferno" -> PowersItems.RED_CRYSTAL;
				case "clone_swarm", "creativity_manifestation" -> PowersItems.ORANGE_CRYSTAL;
				case "size_shift" -> PowersItems.YELLOW_CRYSTAL;
				case "life_bloom" -> PowersItems.GREEN_CRYSTAL;
				case "chrono_stop", "dreamwalking" -> PowersItems.BLUE_CRYSTAL;
				case "middleworld" -> PowersItems.INDIGO_CRYSTAL;
				case "soul_link" -> PowersItems.VIOLET_CRYSTAL;
				case "light_crystal" -> PowersItems.LIGHT_CRYSTAL;
				case "dark_crystal" -> PowersItems.DARK_CRYSTAL;
				default -> PowersItems.RAINBOW_CRYSTAL;
			});
			default -> ItemStack.EMPTY;
		};
		return new ArtifactIcon(item, action.abilityId());
	}

	void draw(GuiGraphicsExtractor graphics, int x, int y, int tint) {
		if (item.isEmpty()) AbilityGlyphRenderer.draw(graphics, glyph, x, y, tint);
		else graphics.item(item, x - 8, y - 8);
	}
}
