package com.powers.player;

import com.powers.PowersItems;
import com.powers.item.GrimoireItem;
import com.powers.item.MythicArtifactItem;
import com.powers.spell.SpellDefinition;
import com.powers.spell.SpellCastingManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.List;

/** Creates and grants the one-time in-world controls and progression guide. */
public final class PlayerGuide {
	private static final String TITLE = "POWERS: First Awakening";
	private PlayerGuide() {
	}

	/** Gives or safely drops the guide exactly once for a persistent character. */
	public static void giveIfNeeded(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		if (data.hasReceivedGuide()) return;
		ItemStack guide = create(player);
		if (!player.addItem(guide)) player.drop(guide, false, net.minecraft.util.Prediction.SERVER_ONLY);
		data.markGuideReceived();
	}

	/** Builds a resolved vanilla written book; no custom screen or packet is required. */
	public static ItemStack create() {
		return create(null);
	}

	/** Builds the concise guide with bindings resolved from current saved selections. */
	public static ItemStack create(ServerPlayer player) {
		ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
		book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
				Filterable.passThrough(TITLE), "The Archivist", 0,
				player == null ? pages() : pages(player), true));
		return book;
	}

	static String title() {
		return TITLE;
	}

	static List<Filterable<Component>> pages() {
		return List.of(
				page("FIRST AWAKENING\n\nYour three innate powers are bound to V, X, C. "
						+ "Watch the blue gems above hunger. Sleep or wait to recover energy."),
				Filterable.passThrough(Component.literal("THE LABYRINTH\n\nPress ")
						.withStyle(ChatFormatting.DARK_PURPLE)
						.append(Component.keybind("key.powers.rank_maze"))
						.append(". Hover over a locked title to see both routes to your next rank, "
								+ "then awaken connected titles. Rank strengthens innate powers.")),
				Filterable.passThrough(Component.literal("THE ASTROLABE\n\nPress ")
						.append(Component.keybind("key.powers.astrolabe"))
						.append(" to choose a rite. Press ")
						.append(Component.keybind("key.powers.rite"))
						.append(" to cast. Cast again to hurl a sun, throw a captive or retrace your last thread. "
								+ "Only the first cast costs energy.")),
				page("BOOKS & CRYSTALS\n\nSneak-use a grimoire to turn its page; use normally to cast. "
						+ "Sneak-use multi-form crystals to change mode. Amethyst suppresses and poisons magic."),
				page("MIND & REALMS\n\nRealm travel, projection, possession, and distant marking leave a vulnerable "
						+ "physical body. Harm to that body returns to you. Realm exit requirements cannot be bypassed."),
				page("THE TWO RELICS\n\nThe Shadow Sword answers Darkness; the Heavenly Partisan answers Light. "
						+ "Sneak-use either to open its combat wheel. The Shadow can be addressed with messages beginning “shadow, …”."),
				page("COUNTER-MAGIC\n\nCopper chains lightning. Rods can stop it. "
						+ "Use Forcefield again to lower it. Matching magic costs 25% less HP, opposing 25% more. Even the breaking hit is blocked."));
	}

	private static List<Filterable<Component>> pages(ServerPlayer player) {
		PlayerPowers.PlayerPowersData data = PlayerPowers.get(player);
		var inventory = player.getInventory().getNonEquipmentItems();
		List<String> spells = inventory.stream().map(ItemStack::getItem)
				.filter(GrimoireItem.class::isInstance).map(GrimoireItem.class::cast)
				.map(item -> SpellCastingManager.registry().forTexture(item.key()))
				.filter(java.util.Objects::nonNull).limit(1)
				.map(book -> {
					List<String> ids = book.spells().stream().map(SpellDefinition::id).toList();
					return ids.get(data.selectedSpell(book.key(), ids));
				}).toList();
		List<String> crystals = inventory.stream().filter(PowersItems::isCrystal)
				.map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())
				.limit(1).toList();
		java.util.ArrayList<Filterable<Component>> result = new java.util.ArrayList<>(pages());
		var first = Component.literal("FIRST AWAKENING\n\n").withStyle(ChatFormatting.DARK_PURPLE);
		List<String> slots = data.getSlotIds();
		for (int i = 0; i < Math.min(3, slots.size()); i++) {
			first.append(Component.keybind("key.powers.slot" + (i + 1))).append(" → ")
					.append(com.powers.power.PowerRegistry.get(slots.get(i)).name()).append("\n");
		}
		first.append("\nEnergy sits above hunger. Wait or sleep to refill it.");
		if (slots.size() == 3) result.set(0, Filterable.passThrough(first));
		// Fresh players own no books or relics. Never create defaults for equipment they lack.
		int insert = 1;
		if (!spells.isEmpty() || !crystals.isEmpty()) {
			result.add(insert++, page(bindingDiagram(List.of(), spells, crystals, List.of())));
		}
		var alignments = inventory.stream().map(ItemStack::getItem)
				.filter(MythicArtifactItem.class::isInstance).map(MythicArtifactItem.class::cast)
				.map(MythicArtifactItem::alignment).distinct().toList();
		for (var alignment : alignments) {
			List<String> bindings = ArtifactSelectionState.favourites(player, alignment);
			for (int start = 0; start < bindings.size(); start += 3) {
				StringBuilder wheel = new StringBuilder(alignment.name() + " WHEEL\n\n");
				for (int i = start; i < Math.min(start + 3, bindings.size()); i++) {
					append(wheel, Integer.toString(i + 1), bindings.get(i));
				}
				result.add(insert++, page(wheel.toString()));
			}
		}
		return List.copyOf(result);
	}

	static String bindingDiagram(List<String> powers, List<String> spells,
			List<String> crystals, List<String> artifactFavourites) {
		StringBuilder diagram = new StringBuilder("CURRENT BINDINGS\n\n");
		String[] keys = {"V", "X", "C"};
		for (int index = 0; index < Math.min(keys.length, powers.size()); index++) {
			append(diagram, keys[index], powers.get(index));
		}
		if (!spells.isEmpty()) append(diagram, "Spell", spells.getFirst());
		if (!crystals.isEmpty()) append(diagram, "Crystal", crystals.getFirst());
		for (int index = 0; index < Math.min(8, artifactFavourites.size()); index++) {
			if (!artifactFavourites.get(index).isBlank()) {
				append(diagram, "Wheel " + (index + 1), artifactFavourites.get(index));
			}
		}
		return diagram.toString();
	}

	private static void append(StringBuilder diagram, String binding, String action) {
		diagram.append(binding).append(" → ").append(humanize(action)).append('\n');
	}

	private static String humanize(String value) {
		if (value == null || value.isBlank()) return "Unbound";
		return java.util.Arrays.stream(value.replace('/', '_').split("_"))
				.filter(word -> !word.isBlank())
				.map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
				.collect(java.util.stream.Collectors.joining(" "));
	}

	private static Filterable<Component> page(String text) {
		return Filterable.passThrough(Component.literal(text).withStyle(ChatFormatting.DARK_PURPLE));
	}
}
