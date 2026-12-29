package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;

import java.util.List;

import static com.powers.realm.BellwakeStory.REGISTRY;
import static com.powers.realm.BellwakeStory.FERRY;
import static com.powers.realm.BellwakeStory.ORRERY;
import static com.powers.realm.BellwakeStory.of;
import static com.powers.realm.BellwakeStory.outcome;
import static com.powers.realm.BellwakeStory.values;
import static com.powers.realm.worldgen.BellwakeRoad.X;
import static com.powers.realm.worldgen.BellwakeRoad.Z;

/** The monument is shared. Testimony, decisions and their consequences belong to the listener. */
public final class BellwakeCampaign {
	private BellwakeCampaign() {}

	static int harbour(List<String> log) {
		return FERRY.decision(log);
	}

	private static boolean near(ServerPlayer player, int dx, int dz, int radius) {
		double x = player.getX() - (X + dx + .5), z = player.getZ() - (Z + dz + .5);
		return Math.abs(player.getY() - 65) <= radius && x * x + z * z <= radius * radius;
	}

	private static boolean canListen(ServerPlayer player) {
		return player.isAlive() && !player.isSpectator() && GlobalTimeStopManager.mayAct(player);
	}

	private static BellwakeStory local(ServerPlayer player) {
		if (!near(player, 0, 0, 8) || !canListen(player)) return null;
		var realm = RealmAtlas.of(player.level());
		return realm == null ? null : of(realm);
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 != 0) return;
		for (var player : server.getPlayerList().getPlayers()) {
			if (player.getZ() < -1800 && player.getUseItem().is(net.minecraft.world.item.Items.BRUSH)
					&& canListen(player)) SevenFares.brush(player);
			if (Math.abs(player.getX() - X) > 85 || Math.abs(player.getZ() - Z) > 85) continue;
			var realm = RealmAtlas.of(player.level());
			if (realm == null || !canListen(player)) continue;
			var story = of(realm);
			BellwakeRubbings.brush(player, story);
			if (near(player, 0, 0, 7)) {
				var data = PlayerPowers.get(player);
				var log = data.realmMemories();
				if (story.available(log) && (!log.contains(story.key + "met")
						|| story.mayChoose(log) && !log.contains(story.key + "prompt")
						|| story == FERRY && story.decision(log) != 0 && log.contains("bellwake_ferry")
						&& !log.contains("bellwake_reunion"))) read(player);
			}
			advance(player, story, false);
		}
	}

	public static void cast(ServerPlayer player) {
		if (Math.abs(player.getX() - X) > 6 || Math.abs(player.getZ() - Z + 68) > 6) return;
		var realm = RealmAtlas.of(player.level());
		if (realm != null && canListen(player)) advance(player, of(realm), true);
	}

	private static boolean lit(ServerPlayer player) {
		for (var hand : InteractionHand.values()) {
			var item = player.getItemInHand(hand);
			if (item.is(Items.TORCH) || item.is(Items.LANTERN) || item.is(Items.SOUL_LANTERN) || item.is(Items.SOUL_TORCH)) return true;
		}
		return false;
	}

	private static void advance(ServerPlayer player, BellwakeStory story, boolean casting) {
		var data = PlayerPowers.get(player);
		var log = data.realmMemories();
		var scene = story.next(log);
		if (scene == null || !near(player, scene.dx(), scene.dz(), 5)) return;
		boolean fulfilled = switch (scene.task()) {
			case PAPER -> player.getMainHandItem().is(Items.PAPER) || player.getOffhandItem().is(Items.PAPER);
			case SKY -> player.getXRot() <= -65;
			case EMPTY -> player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
			case CROUCH -> player.isShiftKeyDown();
			case LIGHT -> lit(player);
			case CAST -> casting;
			case BELL -> casting && player.getOffhandItem().is(Items.BELL);
		};
		int index = story.scenes.indexOf(scene);
		if (!fulfilled) {
			if (data.discoverRealmMemory(story.key + "hint" + index)) say(player, story, scene.instruction());
			return;
		}
		if (!data.discoverRealmMemory(story.key + "site" + index)) return;
		var level = (ServerLevel) player.level();
		PowerFx.sound(level, player.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, .7f, .85f + .2f*index);
		PowerFx.spiral(level, player.position(), 1.6, 8, story.color, 23, .3);
		say(player, story, scene.discovery());
		guide(player, story, data.realmMemories());
	}

	private static void say(ServerPlayer player, BellwakeStory story, String line) {
		player.sendSystemMessage(Component.literal(story.name + "  ◆  ").withColor(story.color)
				.append(Component.literal(line).withStyle(ChatFormatting.WHITE)));
	}

	static void note(ServerPlayer player, String line) {
		player.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.AQUA));
	}

	private static void guide(ServerPlayer player, BellwakeStory story, List<String> log) {
		if (!story.available(log)) {
			note(player, "Resolve the Orrery and Registry and recover all twelve memories. /powers bellwake");
			return;
		}
		var scene = story.next(log);
		if (scene == null) {
			note(player, "Read the inscription at X 280, Z -264 in " + story.place + ".  [/powers bellwake read]");
		} else {
			note(player, scene.name() + "  ·  X " + (X + scene.dx()) + ", Z " + (Z + scene.dz()) + "  ·  " + scene.instruction());
		}
	}

	public static int journal(ServerPlayer player) {
		var log = PlayerPowers.get(player).realmMemories();
		note(player, "Bellwake  ◆  Read the compass rose at X 280, Z -264. In Light or Darkness, take the main aisle inside the Palace or Castle.");
		note(player, "Brush the copper set into the pavement at each clue. Three rubbings make a book.");
		for (var story : values()) {
			int decision = story.decision(log);
			String place = switch (story) { case ORRERY -> "Light"; case REGISTRY -> "Darkness"; case FERRY -> "Middleworld"; };
			say(player, story, place + " / " + story.place + " · " + BellwakeRubbings.count(story, log) + "/3 rubbings" + (decision == 0 ? "" : " · " + (decision == 1 ? story.first : story.second)));
			if (decision == 0) guide(player, story, log);
			else if (log.contains("bellwake_reunion")) say(player, story, story.memory(log));
		}
		note(player, SevenFares.journal(log));
		note(player, WatchLedger.journal(log));
		note(player, "Coppercross · "+HarbourOrders.next(log));
		note(player, "Temple of Seven Lights · "+TempleRite.guide(log));
		if (log.contains(TempleDoor.ECHO)) note(player,DryStorm.guide(log));
		if (FERRY.decision(log) != 0) conclusion(player, log);
		return 1;
	}

	public static void covenant(ServerPlayer player) {
		var log = PlayerPowers.get(player).realmMemories();
		if (FERRY.decision(log) == 0 || !canListen(player) || log.contains("bellwake_ferry")) return;
		if (ORRERY.decision(log) != 0) {
			boolean free = ORRERY.decision(log) == 1;
			say(player, ORRERY, free ? "The kite lifts you." : "The saved minute hardens around you.");
			player.addEffect(PowerStatusEffects.hidden(free ? MobEffects.SLOW_FALLING : MobEffects.RESISTANCE, 300, 0, true, true));
		}
		if (REGISTRY.decision(log) != 0) {
			boolean named = REGISTRY.decision(log) == 1;
			say(player, REGISTRY, named ? "The names burn through the dark." : "The Court loses your trail. Run.");
			player.addEffect(PowerStatusEffects.hidden(named ? MobEffects.NIGHT_VISION : MobEffects.SPEED, 400, 0, true, true));
		}
	}

	private static void conclusion(ServerPlayer player, List<String> log) {
		if (log.contains("bellwake_reunion")) note(player, outcome(log));
		else if (log.contains("bellwake_ferry")) note(player, "Read the compass rose at the Last Ferry for the final inscription.");
		else note(player, "Confront the First Vessel. Your decisions will resonate during the Last Covenant. Stay within 128 blocks at victory.");
	}

	public static int read(ServerPlayer player) {
		var story = local(player);
		if (story == null) return journal(player);
		var data = PlayerPowers.get(player);
		var log = data.realmMemories();
		if (story.decision(log) != 0) {
			say(player, story, story.memory(log));
			if (story == FERRY) {
				if (log.contains("bellwake_ferry") && data.discoverRealmMemory("bellwake_reunion")) {
					PowerFx.sound((ServerLevel) player.level(), player.position(), SoundEvents.BELL_RESONATE, .8f, 1.45f);
				}
				conclusion(player, data.realmMemories());
			}
			return 1;
		}
		if (!story.available(log)) {
			guide(player, story, log);
			return 0;
		}
		if (data.discoverRealmMemory(story.key + "met")) {
			say(player, story, story.intro);
			note(player, "Bring a brush. Each clue has a copper plate underfoot.");
			log = data.realmMemories();
		}
		if (!story.mayChoose(log)) {
			guide(player, story, log);
			return 1;
		}
		data.discoverRealmMemory(story.key + "prompt");
		say(player, story, story.dilemma);
		note(player, "Choose once for this character. Your gift lasts two minutes.");
		for (int choice = 1; choice <= 2; choice++) {
			String command = "/powers bellwake " + story.name.toLowerCase(java.util.Locale.ROOT) + " " + choice;
			player.sendSystemMessage(Component.literal("[" + (choice == 1 ? story.first : story.second) + "] " + command)
					.withStyle(style -> style.withColor(story.color).withClickEvent(new ClickEvent.RunCommand(command))));
		}
		return 1;
	}

	public static int choose(ServerPlayer player, BellwakeStory story, int choice) {
		var data = PlayerPowers.get(player);
		if (local(player) != story || choice < 1 || choice > 2 || !story.mayChoose(data.realmMemories())
				|| !data.discoverRealmMemory(story.key + choice)) {
			note(player, "That choice is unavailable. Check /powers bellwake journey.");
			return 0;
		}
		var blessing = switch (story) {
			case ORRERY -> choice == 1 ? MobEffects.SLOW_FALLING : MobEffects.RESISTANCE;
			case REGISTRY -> choice == 1 ? MobEffects.NIGHT_VISION : MobEffects.SPEED;
			case FERRY -> choice == 1 ? MobEffects.WATER_BREATHING : MobEffects.REGENERATION;
		};
		player.addEffect(PowerStatusEffects.hidden(blessing, 2400, 0, true, true));
		PowerFx.sound((ServerLevel) player.level(), player.position(), SoundEvents.BELL_BLOCK, .75f, choice == 1 ? 1.2f : .77f);
		say(player, story, story.memory(data.realmMemories()));
		if (story == FERRY) conclusion(player, data.realmMemories());
		else note(player, "Your decision is inked.  [/powers bellwake journey]");
		return 1;
	}
}
