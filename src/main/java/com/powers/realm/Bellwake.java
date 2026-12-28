package com.powers.realm;

import com.powers.PowersMod;
import com.powers.fx.PowerFx;
import com.powers.item.CrystalItem;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.Ability;
import com.powers.power.PowerRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;

import java.util.List;

/** Personal chronicle. The two halves can be found in either order, including on old saves. */
public final class Bellwake {
	private static final String STAR = "bellwake_star_";
	private static final String ECHO = "bellwake_echo_";
	private static final String ANSWER = "bellwake_answer_";
	private static final List<MemorySite> LIGHT = RealmLayout.sites(RealmKind.LIGHT);
	private static final List<MemorySite> DARK = RealmLayout.sites(RealmKind.DARK);

	private Bellwake() {}

	private static int count(List<String> memories, List<MemorySite> sites) {
		int n = 0;
		for (var site : sites) if (memories.contains(site.id())) n++;
		return n;
	}

	public static boolean complete(List<String> memories) {
		return count(memories, LIGHT) == LIGHT.size() && count(memories, DARK) == DARK.size();
	}

	public static String answer(List<String> memories) {
		for (String key : memories) {
			if (key.startsWith(ANSWER) && PowerRegistry.contains(key.substring(ANSWER.length()))) {
				return key.substring(ANSWER.length());
			}
		}
		return "";
	}

	static boolean ready(List<String> memories, boolean middleworld, boolean bell) {
		return middleworld && bell && complete(memories) && answer(memories).isEmpty();
	}

	/** Only a committed use or raised toggle can leave a star. Selection and toggle-off never enter here. */
	public static void remember(ServerPlayer player, Ability ability) {
		var power = PowerRegistry.get(ability.id());
		if (power == null || power.ability() != ability) return;
		BellwakeCampaign.cast(player);
		var data = PlayerPowers.get(player);
		String id = power.id().getPath();
		boolean first = data.discoverRealmMemory(STAR + id);
		boolean infected = SkillSystem.hasDarknessTag(player) && data.discoverRealmMemory(ECHO + id);
		if (first || infected) {
			int page = 7 + PowerRegistry.getAll().indexOf(power) / 6;
			var inscription = first ? star(id).copy().withStyle(ChatFormatting.GOLD) : Component.empty();
			if (infected) {
				if (first) inscription.append("\n\n");
				inscription.append(echo(id));
			}
			var line = Component.translatable("bellwake.first", power.name(), page);
			player.sendSystemMessage(line.withStyle(style -> style
					.withColor(infected ? ChatFormatting.GRAY : ChatFormatting.GOLD)
					.withHoverEvent(new HoverEvent.ShowText(inscription))
					.withClickEvent(new ClickEvent.RunCommand("/powers bellwake " + page))));
		}
		boolean bell = player.getOffhandItem().is(Items.BELL);
		if (!bell) return;
		var level = (ServerLevel) player.level();
		if (!ready(data.realmMemories(), level.dimension().identifier().equals(PowersMod.id("middleworld")), bell)
				|| !data.discoverRealmMemory(ANSWER + id)) return;
		var pos = player.position();
		PowerFx.sound(level, pos, SoundEvents.BELL_BLOCK, .85f, .72f);
		PowerFx.sound(level, pos, SoundEvents.BELL_RESONATE, .58f, 1.25f);
		PowerFx.spiral(level, pos, 2.2, 14, 0xF3CB78, 23, 0);
		PowerFx.spiral(level, pos, 2.2, 14, 0x6EA9CF, 23, Math.PI);
		ending(player, id);
	}

	public static void homecoming(ServerPlayer player) {
		var data = PlayerPowers.get(player);
		if (!answer(data.realmMemories()).isEmpty() && data.discoverRealmMemory("bellwake_ferry")) {
			player.sendSystemMessage(ferry(data.realmMemories()).copy().withStyle(ChatFormatting.AQUA));
		}
	}

	private static Component ferry(List<String> memories) {
		return BellwakeCampaign.harbour(memories) == 2
				? Component.literal("A girl sits on the old keel above the harbour door. She whistles three notes. The man climbing the ladder whistles the fourth. The ledger closes by itself.")
				: Component.translatable("bellwake.ferry");
	}

	private static Component star(String id) {
		return Component.translatable("bellwake.star." + id);
	}

	private static Component echo(String id) {
		return Component.translatable("bellwake.echo", Component.translatable("bellwake.echo." + id))
				.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
	}

	private static void ending(ServerPlayer player, String id) {
		player.sendSystemMessage(Component.translatable("bellwake.third", Component.translatable("power.powers." + id))
				.withStyle(ChatFormatting.GOLD));
		player.sendSystemMessage(Component.translatable("bellwake.home").withStyle(ChatFormatting.AQUA));
	}

	static void discovery(ServerPlayer player, MemorySite site, List<String> memories) {
		int page = site.id().charAt(site.id().length() - 1) - '0';
		var landmark = Component.translatable("realm.powers.landmark."
				+ site.landmarkType().name().toLowerCase(java.util.Locale.ROOT));
		var line = Component.translatable("realm.powers.landmark_discovered", landmark)
				.append("  +" + site.rewardEnergy() + " ✦  /powers bellwake " + page);
		com.powers.util.PowerMessages.overlay(player, line.withStyle(
				complete(memories) ? ChatFormatting.GOLD : ChatFormatting.AQUA));
	}

	/** Read-only, private pages. Undiscovered evidence never appears in the component tree. */
	public static int read(ServerPlayer player, int page) {
		var memories = PlayerPowers.get(player).realmMemories();
		player.sendSystemMessage(Component.translatable("bellwake.title", count(memories, LIGHT), count(memories, DARK))
				.withStyle(ChatFormatting.GOLD));
		if (page == 0) {
			BellwakeCampaign.note(player, "Find the three inscriptions  ◆  /powers bellwake journey");
			player.sendSystemMessage(Component.translatable("bellwake.open"));
			var crystal = player.getMainHandItem();
			if (!(crystal.getItem() instanceof CrystalItem)) crystal = player.getOffhandItem();
			if (crystal.getItem() instanceof CrystalItem) {
				var id = BuiltInRegistries.ITEM.getKey(crystal.getItem());
				if (id != null && id.equals(PowersMod.id(id.getPath()))) {
					player.sendSystemMessage(Component.translatable("bellwake.line", crystal.getHoverName(),
							Component.translatable("bellwake.facet." + id.getPath())).withStyle(ChatFormatting.AQUA));
				}
			} else {
				player.sendSystemMessage(Component.translatable("bellwake.facets").withStyle(ChatFormatting.GRAY));
			}
			player.sendSystemMessage(Component.translatable("bellwake.read"));
			String answer = answer(memories);
			if (!answer.isEmpty()) {
				ending(player, answer);
				if (memories.contains("bellwake_ferry")) player.sendSystemMessage(ferry(memories));
			}
			else if (complete(memories)) player.sendSystemMessage(Component.translatable("bellwake.invitation"));
		} else if (page <= LIGHT.size()) {
			int found = 0;
			for (var site : List.of(LIGHT.get(page - 1), DARK.get(page - 1))) {
				boolean light = site.id().startsWith("light_");
				var text = memories.contains(site.id()) ? Component.translatable(site.memoryKey())
						: Component.translatable("bellwake.missing", site.x(), site.z());
				if (memories.contains(site.id())) {
					found++;
					text.append(" ").append(Component.translatable("realm.powers.path_offer",
							Component.translatable(site.pathKey()), site.offeredPath()));
				}
				player.sendSystemMessage(Component.translatable(light ? "bellwake.light" : "bellwake.dark", text)
						.withStyle(light ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
			}
			if (complete(memories)) player.sendSystemMessage(Component.translatable("bellwake.invitation"));
			if (found == 2) player.sendSystemMessage(Component.translatable("bellwake.pair." + page)
					.withStyle(ChatFormatting.AQUA));
		} else {
			var powers = PowerRegistry.getAll();
			int start = (page - 7) * 6;
			for (int i = start; i < Math.min(start + 6, powers.size()); i++) {
				var power = powers.get(i);
				String id = power.id().getPath();
				player.sendSystemMessage(Component.translatable("bellwake.line", power.name(),
						memories.contains(STAR + id) ? star(id) : Component.translatable("bellwake.sleep")));
				if (memories.contains(ECHO + id)) player.sendSystemMessage(echo(id));
			}
		}
		return 1;
	}
}
