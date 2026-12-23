package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import java.util.List;

import static com.powers.realm.BellwakeStory.KES;
import static com.powers.realm.BellwakeStory.MARA;
import static com.powers.realm.BellwakeStory.NIA;
import static com.powers.realm.BellwakeStory.of;
import static com.powers.realm.BellwakeStory.outcome;
import static com.powers.realm.BellwakeStory.values;
import static com.powers.realm.worldgen.BellwakeRoad.X;
import static com.powers.realm.worldgen.BellwakeRoad.Z;

/** The monument is shared. Testimony, decisions and their consequences belong to the listener. */
public final class BellwakeCampaign {
	private BellwakeCampaign() {}

	public static void register() {
		UseEntityCallback.EVENT.register((user, world, hand, entity, hit) -> {
			if (!(user instanceof ServerPlayer player) || hand != InteractionHand.MAIN_HAND
					|| !ArchivistLifecycle.isArchivist(entity)) return InteractionResult.PASS;
			var realm = RealmAtlas.of(world);
			if (realm == null) return InteractionResult.PASS;
			if (realm == RealmAtlas.BETWEEN && (entity.entityTags().contains(tag(NIA) + "quay")
					|| entity.entityTags().contains(tag(KES) + "quay"))) {
				if (player.distanceToSqr(entity) < 36 && canListen(player)) {
					companion(player, entity.entityTags().contains(tag(NIA) + "quay") ? NIA : KES);
				}
				return InteractionResult.SUCCESS_SERVER;
			}
			if (!entity.entityTags().contains(tag(of(realm)))) return InteractionResult.PASS;
			if (player.distanceToSqr(entity) < 36) talk(player);
			return InteractionResult.SUCCESS_SERVER;
		});
	}

	private static String tag(BellwakeStory story) {
		return ArchivistLifecycle.TAG_PREFIX + story.key;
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
			if (Math.abs(player.getX() - X) > 85 || Math.abs(player.getZ() - Z) > 85) continue;
			var realm = RealmAtlas.of(player.level());
			if (realm == null || !canListen(player)) continue;
			var story = of(realm);
			if (near(player, 0, 0, 20)) {
				var level = (ServerLevel) player.level();
				ensureWitness(level, story, false);
				if (story == MARA) {
					ensureWitness(level, NIA, true);
					ensureWitness(level, KES, true);
				}
				if (near(player, 0, 0, 7) && PlayerPowers.get(player).discoverRealmMemory(story.key + "arrival")) {
					say(player, story, "Over here. Speak to me at the crossing.  [/powers bellwake talk]");
				}
			}
			advance(player, story, false);
		}
	}

	private static void ensureWitness(ServerLevel level, BellwakeStory story, boolean quay) {
		String id = quay ? story.key + "quay" : story.key;
		BlockPos stand = quay ? new BlockPos(X - 2, 65, Z + (story == NIA ? -2 : 2)) : new BlockPos(X + 2, 65, Z);
		if (!LoadedChunks.contains(level, stand) || ArchivistLifecycle.data(level).occupied(id)) return;
		if (!level.isEmptyBlock(stand) || !level.isEmptyBlock(stand.above()) || level.isEmptyBlock(stand.below())) {
			stand = stand.atY(RealmTerrain.arrivalY(level, stand.getX(), stand.getZ()));
		}
		var actor = EntityTypes.VILLAGER.create(level, EntitySpawnReason.EVENT);
		if (actor == null) return;
		actor.setPos(stand.getX() + .5, stand.getY(), stand.getZ() + .5);
		actor.setCustomName(Component.literal(story.name).withColor(story.color));
		actor.setCustomNameVisible(true);
		actor.setNoAi(true);
		actor.setPermanentlyInvulnerable(true);
		actor.setPersistenceRequired();
		actor.addTag(ArchivistLifecycle.TAG_PREFIX + id);
		actor.setVillagerData(actor.getVillagerData().withProfession(level.registryAccess(), switch (story) {
			case NIA -> VillagerProfession.CARTOGRAPHER;
			case KES -> VillagerProfession.ARMORER;
			case MARA -> VillagerProfession.LIBRARIAN;
		}));
		actor.setYRot(quay ? -90 : 90);
		actor.setYHeadRot(actor.getYRot());
		if (level.addFreshEntity(actor)) ArchivistLifecycle.loaded(actor, level);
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
			note(player, "Mara needs Nia’s and Kes’s decisions and all twelve memories. /powers bellwake");
			return;
		}
		var scene = story.next(log);
		if (scene == null) {
			note(player, "Meet " + story.name + " at X 280, Z -264 in " + story.place + ".  [/powers bellwake talk]");
		} else {
			note(player, scene.name() + "  ·  X " + (X + scene.dx()) + ", Z " + (Z + scene.dz()) + "  ·  " + scene.instruction());
		}
	}

	public static int journal(ServerPlayer player) {
		var log = PlayerPowers.get(player).realmMemories();
		note(player, "Bellwake  ◆  Follow the east avenue to X 280, then north to Z -264. Speak at the compass rose.");
		for (var story : values()) {
			int decision = story.decision(log);
			String place = switch (story) { case NIA -> "Light"; case KES -> "Darkness"; case MARA -> "Middleworld"; };
			say(player, story, place + " / " + story.place + (decision == 0 ? "" : " — " + (decision == 1 ? story.first : story.second)));
			if (decision == 0) guide(player, story, log);
			else if (log.contains("bellwake_reunion")) say(player, story, story.afterword(log));
		}
		if (MARA.decision(log) != 0) conclusion(player, log);
		return 1;
	}

	private static void companion(ServerPlayer player, BellwakeStory friend) {
		var data = PlayerPowers.get(player);
		var log = data.realmMemories();
		if (friend.decision(log) == 0) {
			say(player, friend, "I’m only a reflection here. Meet me in " + friend.place + ".");
			return;
		}
		if (log.contains("bellwake_reunion")) {
			say(player, friend, friend.afterword(log));
			return;
		}
		if (MARA.decision(log) != 0 && !log.contains("bellwake_ferry") && data.discoverRealmMemory(friend.key + "promise")) {
			say(player, friend, friend == NIA
					? "Take this thread. When the Vessel breaks its last seal, pull. I’ll know."
					: "Two quick knocks inside your armour. When you hear them in the fight, it’s me.");
			note(player, "An ally will help during the Last Covenant.");
			return;
		}
		say(player, friend, friend.memory(log));
	}

	/** Brief aid on the final phase only. The boss keeps its normal objectives and damage rules. */
	public static void covenant(ServerPlayer player) {
		var log = PlayerPowers.get(player).realmMemories();
		if (MARA.decision(log) == 0 || !canListen(player) || log.contains("bellwake_ferry")) return;
		if (log.contains(NIA.key + "promise")) {
			boolean free = NIA.decision(log) == 1;
			say(player, NIA, free ? "I have the string. Jump!" : "Stay close. I saved you a second.");
			player.addEffect(PowerStatusEffects.hidden(free ? MobEffects.SLOW_FALLING : MobEffects.RESISTANCE, 300, 0, true, true));
		}
		if (log.contains(KES.key + "promise")) {
			boolean named = KES.decision(log) == 1;
			say(player, KES, named ? "I can see you. Follow the white marks." : "The Court lost your trail. Run.");
			player.addEffect(PowerStatusEffects.hidden(named ? MobEffects.NIGHT_VISION : MobEffects.SPEED, 400, 0, true, true));
		}
	}

	private static void conclusion(ServerPlayer player, List<String> log) {
		note(player, outcome(log));
		if (log.contains("bellwake_ferry")) {
			say(player, MARA, "Iven’s daughter brought me your page. She wanted the last word. Here it is.");
			note(player, log.contains("bellwake_reunion")
					? "“You can put the pen down now, Aunt Mara.”  ◆  The End"
					: "Return to Mara at the Last Ferry to finish the ledger.");
		} else {
			note(player, "Speak to Nia and Kes beside Mara before the Last Covenant. Stay within 128 blocks when the First Vessel falls, then return to Mara.");
			note(player, "Nia  ·  " + (log.contains(NIA.key + "promise") ? "Thread tied" : "Awaiting you") +
					"    Kes  ·  " + (log.contains(KES.key + "promise") ? "Watch sworn" : "Awaiting you"));
			note(player, "A rank-ten Darkness bearer can crouch-use the Shadow Sword on an Arcane Crucible. Place Darkness three blocks along each axis and Pure Light two along both diagonals at altar height. All eight anchors are spent.");
		}
	}

	public static int talk(ServerPlayer player) {
		var story = local(player);
		if (story == null) return journal(player);
		var data = PlayerPowers.get(player);
		var log = data.realmMemories();
		if (story.decision(log) != 0) {
			if (story != MARA && MARA.decision(log) != 0) {
				companion(player, story);
				return 1;
			}
			say(player, story, log.contains("bellwake_reunion") ? story.afterword(log) : story.memory(log));
			if (story == MARA) {
				if (log.contains("bellwake_ferry") && data.discoverRealmMemory("bellwake_reunion")) {
					PowerFx.sound((ServerLevel) player.level(), player.position(), SoundEvents.BELL_RESONATE, .8f, 1.45f);
				}
				conclusion(player, data.realmMemories());
			}
			return 1;
		}
		if (!story.available(log)) {
			say(player, story, "I won’t fill a blank with a guess. Bring both sides of the story.");
			guide(player, story, log);
			return 0;
		}
		if (data.discoverRealmMemory(story.key + "met")) {
			say(player, story, story.intro);
			if (story == MARA) {
				say(player, MARA, NIA.decision(log) == 1 ? "Nia’s clock runs again. Start at the mooring." : "With the minute held, we need the lens first.");
				say(player, MARA, KES.decision(log) == 1 ? "Kes sent a list. I recognised my brother’s handwriting." : "Kes sent a blank page. I know what that means. No passenger list.");
			}
			log = data.realmMemories();
		}
		if (!story.mayChoose(log)) {
			guide(player, story, log);
			return 1;
		}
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
			case NIA -> choice == 1 ? MobEffects.SLOW_FALLING : MobEffects.RESISTANCE;
			case KES -> choice == 1 ? MobEffects.NIGHT_VISION : MobEffects.SPEED;
			case MARA -> choice == 1 ? MobEffects.WATER_BREATHING : MobEffects.REGENERATION;
		};
		player.addEffect(PowerStatusEffects.hidden(blessing, 2400, 0, true, true));
		PowerFx.sound((ServerLevel) player.level(), player.position(), SoundEvents.BELL_BLOCK, .75f, choice == 1 ? 1.2f : .77f);
		say(player, story, story.memory(data.realmMemories()));
		if (story == MARA) conclusion(player, data.realmMemories());
		else note(player, "Your decision is inked.  [/powers bellwake journey]");
		return 1;
	}
}
