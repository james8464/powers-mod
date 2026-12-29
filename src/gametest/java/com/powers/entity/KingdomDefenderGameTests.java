package com.powers.entity;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEffects;
import com.powers.power.PowerDamage;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.PowerStatusEffects;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.realm.ColourKingdom;
import com.powers.realm.HarbourOrders;
import com.powers.realm.KingdomDistress;
import com.powers.realm.KingdomPostChecks;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class KingdomDefenderGameTests {
	@GameTest(maxTicks = 540)
	public void hubBellsFollowTheWatch(GameTestHelper h) {
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var listener = RiteTestPilot.survival(h);
		var view = watchVisitor(h);
		var visitor = view.player();
		for (var city : List.of(ColourKingdom.RED, ColourKingdom.BLUE)) {
			var gate = new BlockPos(ColourKingdom.HUB_X + city.gateX(), 65, ColourKingdom.HUB_Z + city.gateZ());
			int x = gate.getX() >> 4, z = gate.getZ() >> 4;
			if (middle.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> middle.setChunkForced(x,z,false));
			middle.getChunkAt(gate);
		}
		var messages = BossControlResponseGameTests.capture(listener);
		var late = BossControlResponseGameTests.capture(visitor);
		enterHub(listener, middle);
		hitWatch(h, middle, ColourKingdom.RED);
		hitWatch(h, middle, ColourKingdom.BLUE);
		h.runAfterDelay(30, () -> {
			h.assertTrue(calls(messages, "call", ColourKingdom.RED) == 1
					&& calls(messages, "call", ColourKingdom.BLUE) == 1, "One alarm drowned out the other");
			h.assertTrue(calls(late, "call", ColourKingdom.RED) == 0, "A Hub call reached the Overworld");
			h.assertTrue(view.signals().isEmpty(), "Gate signal reached the Overworld");
			var report = KingdomDistress.report(listener);
			h.assertTrue(report.contains("Red gate") && report.contains("Blue gate")
					&& !report.contains("Green gate"), "Incorrect watch report");
			h.assertFalse(KingdomDistress.report(visitor).contains("Red gate"), "Bell report leaked to Overworld");
			visitor.teleportTo(middle,ColourKingdom.HUB_X+.5,80,ColourKingdom.HUB_Z+91.5,Set.of(),0,0,false);
			visitor.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			h.assertFalse(KingdomDistress.report(visitor).contains("Red gate"),"Unknown watch beyond the Hub");
			visitor.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_PLANKS, 2));
			var tower = HarbourOrders.Job.TIMBER.pos.toShortString();
			h.assertFalse(KingdomDistress.report(visitor).contains(tower), "Cargo hint far from Coppercross");
			visitor.setPos(ColourKingdom.ORANGE.x()+.5, 65, ColourKingdom.ORANGE.z()+ColourKingdom.RETURN_Z+.5);
			String cargo = KingdomDistress.report(visitor);
			h.assertTrue(cargo.contains(tower) && cargo.contains("2 more")
					&& visitor.getMainHandItem().getCount() == 2, "Missing or consuming cargo advice " + cargo);
			com.powers.player.PlayerPowers.get(visitor).discoverRealmMemory("bellwake_watch_red");
			String distant=KingdomDistress.report(visitor);
			h.assertTrue(distant.contains("Red gate") && !distant.contains("Blue gate") && !distant.contains(tower),
					"Private links or cargo suppressed the alarm " + distant);
			arrival(visitor, ColourKingdom.RED, 0);
			arrival(listener, ColourKingdom.ORANGE, 0);
			arrival(listener, ColourKingdom.RED, 2);
			h.assertTrue(bearings(late) == 0 && bearings(messages) == 0, "Unheard, unrelated or off-pad call");
			arrival(listener, ColourKingdom.RED, 0);
			arrival(listener, ColourKingdom.RED, 1);
			h.assertTrue(bearings(late) == 0 && bearings(messages) == 1 && messages.stream().anyMatch(packet ->
					packet.content().getString().contains("22 blocks north at 14, 65, -4081")),
					"Missing, repeated or broadcast post directions");
			enterHub(visitor, middle);
		});
		h.runAfterDelay(65, () -> {
			h.assertTrue(calls(late, "call", ColourKingdom.BLUE) == 1
					&& calls(late, "call", ColourKingdom.RED) == 1, "A late visitor missed the open calls");
			h.assertTrue(view.paired(ColourKingdom.RED) && view.paired(ColourKingdom.BLUE),
					"A late visitor could not see both calling arches");
			arrival(visitor, ColourKingdom.RED, 1);
			h.assertTrue(bearings(late) == 1, "Off-centre landing or second traveller missed the post");
			hitWatch(h, middle, ColourKingdom.RED);
		});
		h.runAfterDelay(430, () -> {
			h.assertTrue(calls(messages, "quiet", ColourKingdom.BLUE) == 1
					&& calls(messages, "quiet", ColourKingdom.RED) == 0, "The two calls shared a timer");
			h.assertTrue(calls(messages, "call", ColourKingdom.RED) == 1
					&& calls(late, "call", ColourKingdom.RED) == 1, "A second hit repeated the call");
			arrival(listener, ColourKingdom.BLUE, 0);
			arrival(listener, ColourKingdom.RED, 0);
			h.assertTrue(bearings(messages) == 1, "Expired or repeated post directions");
			view.clearSignals();
		});
		h.runAfterDelay(460, () -> {
			h.assertTrue(view.paired(ColourKingdom.RED) && view.signals().stream().allMatch(p ->
					p.particle() instanceof TrailParticleOption t && t.color() == ColourKingdom.RED.colour()),
					"Only the refreshed Red arch should still be calling");
		});
		h.runAfterDelay(492, () -> {
			h.assertFalse(KingdomDistress.report(listener).contains("gate"), "Shadow repeated a stale call");
			h.assertTrue(calls(messages, "quiet", ColourKingdom.RED) == 1
					&& calls(late, "quiet", ColourKingdom.RED) == 1, "A quiet watch did not stand down");
			view.clearSignals();
		});
		h.runAfterDelay(513, () -> {
			h.assertTrue(view.signals().isEmpty(), "A quiet arch continued sending particles");
			h.succeed();
		});
	}

	private record WatchVisitor(ServerPlayer player, EmbeddedChannel wire) {
		List<ClientboundLevelParticlesPacket> signals() {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundLevelParticlesPacket fx
					&& fx.particle() instanceof TrailParticleOption).map(ClientboundLevelParticlesPacket.class::cast).toList();
		}

		void clearSignals() {
			wire.runPendingTasks();
			wire.outboundMessages().removeIf(p -> p instanceof ClientboundLevelParticlesPacket);
		}

		boolean paired(ColourKingdom city) {
			var outward = new Vec3(city.gateX(),0,city.gateZ()).normalize();
			var origin = new Vec3(ColourKingdom.HUB_X+.5, ColourKingdom.HUB_FLOOR_Y+1.5, ColourKingdom.HUB_Z+.5);
			return signals().stream().filter(p -> p.particle() instanceof TrailParticleOption trail
					&& trail.color() == city.colour() && trail.target().subtract(origin).normalize().dot(outward) > .9
					&& trail.target().y > p.y() && trail.duration() == 20)
					.map(p -> new Vec3(p.x(),p.y(),p.z())).distinct().count() == 2;
		}
	}

	private static WatchVisitor watchVisitor(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var profile = new GameProfile(UUID.randomUUID(), "LateListener");
		var cookie = CommonListenerCookie.createInitial(profile,false);
		var player = new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var link = new Connection(PacketFlow.SERVERBOUND);
		var wire = new EmbeddedChannel(link);
		server.getPlayerList().placeNewPlayer(link,player,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		return new WatchVisitor(player,wire);
	}

	private static void arrival(ServerPlayer player, ColourKingdom city, int offset) {
		var previous = player.position();
		player.setPos(city.x()+offset+.5, 65, city.z()+ColourKingdom.RETURN_Z+.5);
		KingdomDistress.onArrival(player);
		player.setPos(previous);
	}

	private static long bearings(List<ClientboundSystemChatPacket> packets) {
		return packets.stream().filter(packet -> !packet.overlay()
				&& packet.content().getString().contains("The watch called from")).count();
	}

	@GameTest(maxTicks = 60)
	public void hubBellsRespectTheTruce(GameTestHelper h) {
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var listener = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(listener);
		enterHub(listener, middle);
		var guard = post(middle, ColourKingdom.GREEN);
		var husk = EntityTypes.HUSK.create(middle, EntitySpawnReason.EVENT);
		husk.setPos(guard.position().add(1, 0, 0));
		h.assertFalse(guard.hurtServer(middle, middle.damageSources().playerAttack(listener), 8), "Player broke truce");
		h.assertFalse(guard.hurtServer(middle, middle.damageSources().fall(), 8), "Fall broke truce");
		var resident = PowersEntities.KINGDOM_CITIZEN.create(middle, EntitySpawnReason.EVENT);
		resident.setPos(guard.position());
		resident.settle(ColourKingdom.GREEN, guard.blockPosition(), false);
		h.assertFalse(resident.hurtServer(middle, middle.damageSources().mobAttack(husk), 8), "Civilian lost protection");
		guard.setHomeTo(guard.blockPosition().offset(100, 0, 0), 22);
		h.assertTrue(guard.hurtServer(middle, middle.damageSources().mobAttack(husk), 8), "Away guard was immune");
		h.runAfterDelay(35, () -> {
			h.assertTrue(calls(messages, "call", ColourKingdom.GREEN) == 0, "An invalid hit rang the bells");
			h.succeed();
		});
	}

	private static void enterHub(ServerPlayer player, ServerLevel middle) {
		player.teleportTo(middle, ColourKingdom.HUB_X + .5, ColourKingdom.HUB_FLOOR_Y + 1,
				ColourKingdom.HUB_Z + .5, Set.of(), 0, 0, false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}

	private static KingdomDefender post(ServerLevel middle, ColourKingdom kingdom) {
		var guard = PowersEntities.KINGDOM_DEFENDER.create(middle, EntitySpawnReason.EVENT);
		guard.setKingdom(kingdom);
		guard.setPos(kingdom.x() + 6.5, 65, kingdom.z() + 135.5);
		guard.setHomeTo(guard.blockPosition(), 22);
		return guard;
	}

	private static void hitWatch(GameTestHelper h, ServerLevel middle, ColourKingdom kingdom) {
		var guard = post(middle, kingdom);
		var husk = EntityTypes.HUSK.create(middle, EntitySpawnReason.EVENT);
		husk.setPos(guard.position().add(1, 0, 0));
		h.assertTrue(guard.hurtServer(middle, middle.damageSources().mobAttack(husk), 8), "Watch ignored a monster");
	}

	private static long calls(List<ClientboundSystemChatPacket> messages, String kind, ColourKingdom kingdom) {
		Object[] args = kind.equals("call")
				? new Object[]{kingdom.capital(), kingdom.colourName(),
						ColourKingdom.HUB_X + kingdom.gateX(), ColourKingdom.HUB_Z + kingdom.gateZ(),
						kingdom.x()+6, kingdom.z()+135}
				: new Object[]{kingdom.capital()};
		return messages.stream().filter(packet -> packet.content().getContents() instanceof TranslatableContents text
				&& text.getKey().equals("realm.powers.watch_" + kind)
				&& java.util.Arrays.equals(text.getArgs(), args)).count();
	}

	@GameTest(maxTicks = 40, padding = 24)
	@SuppressWarnings("removal")
	public void kingdomWatchesKeepTheirColoursAndProtectBystanders(GameTestHelper h) {
		KingdomPostChecks.verify(h);
		var level = h.getLevel();
		var visitor = h.makeMockServerPlayerInLevel();
		var trader = h.spawn(EntityTypes.VILLAGER, new BlockPos(4, 2, 3));
		float life = trader.getHealth();
		for (var colour : ColourKingdom.ALL) {
			var guard = h.spawn(PowersEntities.KINGDOM_DEFENDER, new BlockPos(1, 2, 3));
			guard.setKingdom(colour);
			guard.setHomeTo(guard.blockPosition(), 22);
			var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
			guard.saveWithoutId(out);
			var copy = PowersEntities.KINGDOM_DEFENDER.create(level, EntitySpawnReason.LOAD);
			copy.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
			h.assertTrue(copy.kingdom() == colour && copy.getHomePosition().equals(guard.blockPosition()),
					colour + " lost its watch on reload");
			h.assertFalse(guard.canAttack(visitor) || guard.canAttack(trader) || guard.canAttack(copy),
					colour + " selected a bystander");

			var enemy = h.spawn(EntityTypes.PILLAGER, new BlockPos(7, 2, 3));
			// Naturally rolled leather equipment makes some targets immune to freezing.
			for (var slot : new EquipmentSlot[]{EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD})
				enemy.setItemSlot(slot, ItemStack.EMPTY);
			if (colour == ColourKingdom.BLUE) {
				enemy.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
				CombatCombinations.chill(enemy);
				h.assertFalse(CombatCombinations.chilled(enemy), "Frost passed through leather");
				enemy.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
				h.assertTrue(enemy.canFreeze(), "Unarmoured test target immune to cold");
				var undead = h.spawn(EntityTypes.HUSK, new BlockPos(6, 2, 5));
				CombatCombinations.chill(undead);
				h.assertFalse(CombatCombinations.chilled(undead), "Frost ignored undead immunity");
				undead.discard();
			}
			float initial = enemy.getHealth();
			h.assertTrue(guard.canAttack(enemy), colour + " failed to identify a pillager");
			guard.setTarget(enemy);
			guard.setHealth(22);
			enemy.addEffect(PowerStatusEffects.hidden(PowersEffects.AMETHYST_POISONING, 35, 0, false, true));
			guard.customServerAiStep(level);
			h.assertTrue(guard.shouldCloseIn() && enemy.getHealth() == initial, colour + " shot through amethyst");
			enemy.removeEffect(PowersEffects.AMETHYST_POISONING);
			guard.tickCount += 21;
			guard.customServerAiStep(level);
			h.assertTrue(enemy.getHealth() < initial, colour + " failed to land a hit");
			boolean effect = switch (colour) {
				case RED -> enemy.isOnFire();
				case ORANGE -> enemy.getDeltaMovement().x > .5;
				case YELLOW -> !level.getEntitiesOfClass(LightningBolt.class, enemy.getBoundingBox().inflate(1)).isEmpty();
				case GREEN -> enemy.hasEffect(MobEffects.SLOWNESS) && guard.getHealth() > 22;
				case BLUE -> CombatCombinations.chilled(enemy);
				case INDIGO -> enemy.hasEffect(PowersEffects.AMETHYST_POISONING) && enemy.hasEffect(MobEffects.WEAKNESS);
				case VIOLET -> enemy.hasEffect(MobEffects.LEVITATION);
			};
			h.assertTrue(effect, colour + " lost its signature effect");
			h.assertTrue(life == trader.getHealth() && !trader.isOnFire(), colour + " hit the trader");
			enemy.discard();
			guard.discard();
		}

		var middle = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var guard = PowersEntities.KINGDOM_DEFENDER.create(middle, EntitySpawnReason.EVENT);
		var enemy = EntityTypes.HUSK.create(middle, EntitySpawnReason.EVENT);
		var vendor = EntityTypes.VILLAGER.create(middle, EntitySpawnReason.EVENT);
		var strike = middle.damageSources().mobAttack(guard);
		h.assertFalse(vendor.hurtServer(middle, strike, 8), "The watch broke the truce with residents");
		h.assertFalse(guard.hurtServer(middle, middle.damageSources().playerAttack(visitor), 8),
				"The watch broke the player truce");
		h.assertTrue(enemy.hurtServer(middle, PowerDamage.source(guard), 8),
				"The realm suppressed the guard's magic");
		h.assertFalse(vendor.hurtServer(middle, PowerDamage.source(guard), 8),
				"The watch could use magic against residents");
		h.assertTrue(guard.hurtServer(middle, middle.damageSources().mobAttack(enemy), 8),
				"The watch was invulnerable to a monster");
		h.succeed();
	}
}
