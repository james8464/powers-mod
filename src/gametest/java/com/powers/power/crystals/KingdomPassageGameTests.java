package com.powers.power.crystals;

import com.powers.PowersMod;
import com.powers.fx.VisualLightning;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/** Real gate polling, channel revalidation, destination checks and the arrival latch on a server pilot. */
public final class KingdomPassageGameTests {
	@GameTest(maxTicks = 240)
	public void compassTeachesAllSevenCountersWithoutGrantingFares(GameTestHelper h) {
		var reader = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(reader);
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		reader.setItemInHand(hand, net.minecraft.world.item.Items.BRUSH.getDefaultInstance());
		for (var city : ColourKingdom.ALL) {
			h.runAfterDelay(1 + city.ordinal() * 30, () -> {
				var pos = new BlockPos(ColourKingdom.HUB_X + city.markerX(), 64, ColourKingdom.HUB_Z + city.markerZ());
				reader.stopUsingItem();
				reader.teleportTo(middle, pos.getX()+.5, 65, pos.getZ()+.5, Set.of(), 0, 90, false);
				h.assertTrue(middle.getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed()), city.title());
				reader.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				reader.startUsingItem(hand);
			});
			// A connectionless pilot needs a real use-item tick each server tick.
			for (int j = 2; j <= 27; j++) h.runAfterDelay(j + city.ordinal() * 30, reader::doTick);
			h.runAfterDelay(28 + city.ordinal() * 30, () -> {
				long lessons = messages.stream().filter(packet -> packet.content().getContents() instanceof TranslatableContents text
						&& text.getKey().equals("boss.powers.first_vessel.lesson")).count();
				h.assertTrue(lessons == city.ordinal() + 1, city.title() + " expected one lesson per plate, got " + lessons);
			});
		}
		h.runAfterDelay(214, () -> {
			h.assertTrue(PlayerPowers.get(reader).realmMemories().stream().noneMatch(id -> id.startsWith("bellwake_fare_")),
					"The Hub cannot grant a throne receipt");
			h.succeed();
		});
	}

	@GameTest(maxTicks = 340)
	public void sevenThronesYieldOnePersonalFareBook(GameTestHelper h) {
		var reader = RiteTestPilot.survival(h);
		var bystander = RiteTestPilot.survival(h);
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		reader.setItemInHand(hand, net.minecraft.world.item.Items.BRUSH.getDefaultInstance());
		int n = 0;
		for (var city : List.of(ColourKingdom.ORANGE, ColourKingdom.VIOLET, ColourKingdom.INDIGO,
				ColourKingdom.RED, ColourKingdom.BLUE, ColourKingdom.YELLOW, ColourKingdom.GREEN, ColourKingdom.GREEN)) {
			h.runAfterDelay(1 + n++ * 35, () -> {
				var pos = new BlockPos(city.x(), 67, city.z() - 35);
				reader.stopUsingItem();
				reader.teleportTo(middle, pos.getX()+.5, 68, pos.getZ()+.5, Set.of(), 0, 90, false);
				h.assertTrue(middle.getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed()), city.title());
				reader.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				reader.startUsingItem(hand);
				for (int j = 0; j < 18; j++) reader.doTick();
			});
		}
		h.runAfterDelay(285, () -> {
			var log = PlayerPowers.get(reader).realmMemories();
			h.assertTrue(log.stream().filter(id -> id.startsWith("bellwake_fare_")).count() == 7, "Missing receipt " + log);
			h.assertTrue(reader.getInventory().countItem(net.minecraft.world.item.Items.WRITTEN_BOOK) == 1,
					"Repeated plate duplicated the book");
			h.assertTrue(PlayerPowers.get(bystander).realmMemories().stream().noneMatch(id -> id.startsWith("bellwake_fare_")),
					"Receipts belong to the person holding the brush");
			h.succeed();
		});
	}

	// This fixture physically seals the Coppercross landing. The crew fixture needs the same doorway.
	@GameTest(environment = "powers:blocked_gate_isolated", maxTicks = 1500)
	public void rainbowPassageRechecksBothEndsAndRequiresAFreshApproachToReturn(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null && middle.getChunkSource().getGenerator() instanceof RealmGenerator,
				"New Middleworld atlas missing");
		var route = KingdomPassage.GATES.stream()
				.filter(g -> g.destination().name().equals(ColourKingdom.ORANGE.title())).findFirst().orElseThrow();
		var destination = route.destination();
		var start = new BlockPos(route.x(),65,route.z());
		var city = new BlockPos(destination.x(),65,destination.z());
		var hub = new BlockPos(KingdomPassage.HUB.x(),65,KingdomPassage.HUB.z());
		for (var pos : new BlockPos[]{start,city,hub}) load(h,middle,pos);
		var player = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(player);
		var id = player.getUUID();
		var roof = middle.getBlockState(city.above());
		var stone = middle.getBlockState(city.below());
		h.runBeforeTestEnd(() -> {
			middle.setBlock(city.above(),roof,3);
			middle.setBlock(city.below(),stone,3);
			TravelChunkLoader.cancel(server,id);
			RealmWaystep.clear(id);
		});
		var approach = start.offset(-2,0,2);
		var outside = start.offset(-6,0,6);
		move(h,player,middle,outside);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		middle.setBlock(city.below(),Blocks.STONE.defaultBlockState(),3);
		h.assertFalse(KingdomPassage.intact(middle,destination), "An old chunk without a gate passed validation");
		middle.setBlock(city.below(),stone,3);

		whenTicking(h,middle,List.of(approach,city,hub), () -> {
			move(h,player,middle,approach);
			// Leave before the strike expires. Returning later starts a fresh crossing.
			h.runAfterDelay(3, () -> {
				h.assertTrue(KingdomPassage.onThreshold(player,destination), "No active source gate");
				h.assertFalse(KingdomPassage.onThreshold(player,KingdomPassage.HOME), "Gate accepted a different route");
				assertStrike(h,player);
				move(h,player,middle,outside);
			});
			h.runAfterDelay(15, () -> {
				h.assertTrue(player.blockPosition().equals(outside) && !TravelChunkLoader.busy(id),
						"Leaving the gate did not cancel the first crossing");
				messages.clear();
				move(h,player,middle,approach);
			});
			h.runAfterDelay(18, () -> middle.setBlock(city.above(),Blocks.STONE.defaultBlockState(),3));
			h.runAfterDelay(35, () -> {
				h.assertTrue(player.blockPosition().equals(approach), "Arrived in a blocked doorway");
				middle.setBlock(city.above(),roof,3);
				h.assertTrue(messages.stream().anyMatch(packet -> packet.overlay()
						&& packet.content().getContents() instanceof TranslatableContents text
						&& text.getKey().equals("waystep.powers.blocked")), "No blocked crossing feedback");
			});
			h.runAfterDelay(95, () -> {
				h.assertTrue(player.blockPosition().equals(approach) && !TravelChunkLoader.busy(id),
						"Blocked crossing retried while stationary or leaked a ticket");
				move(h,player,middle,outside);
			});
			h.runAfterDelay(99, () -> move(h,player,middle,approach));
			h.runAfterDelay(102, () -> {
				assertStrike(h,player);
				move(h,player,middle,start); // ordinary movement crosses the old hold-still limit
			});
			h.runAfterDelay(115, () -> h.assertTrue(player.blockPosition().equals(city), "Approach missed Coppercross"));
			h.runAfterDelay(235, () -> {
				h.assertTrue(player.blockPosition().equals(city) && !TravelChunkLoader.busy(id),
						"Arrival bounced back after the lease or cooldown expired");
				move(h,player,middle,city.north(7));
			});
			h.runAfterDelay(240, () -> move(h,player,middle,city.north(3)));
			h.runAfterDelay(243, () -> assertStrike(h,player));
			h.runAfterDelay(260, () -> {
				h.assertTrue(player.level() == middle && player.blockPosition().equals(hub), "Return missed the hub landing");
				h.assertTrue(player.getHealth() == player.getMaxHealth() && !player.isOnFire(), "Gate lightning caused harm");
				h.assertTrue(MindSessionManager.activeFor(id).isEmpty() && BodyProxyManager.bodyIdForOwner(id) == null
						&& PlayerPowers.get(player).mindBody() == null, "A local crossing created a body or mind session");
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks = 1500)
	public void sevenCrewsCanLeaveTogetherAndShareTheReturnGate(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var hub = new BlockPos(KingdomPassage.HUB.x(),65,KingdomPassage.HUB.z());
		load(h,middle,hub);
		var crews = new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		var starts = new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		for (var k : ColourKingdom.ALL) {
			var gate = new BlockPos(ColourKingdom.HUB_X+k.gateX(),65,ColourKingdom.HUB_Z+k.gateZ());
			var city = new BlockPos(k.x(),65,k.z()+ColourKingdom.RETURN_Z);
			load(h,middle,gate);
			load(h,middle,city);
			var player = RiteTestPilot.survival(h);
			var id = player.getUUID();
			h.runBeforeTestEnd(() -> {
				TravelChunkLoader.cancel(server,id);
				RealmWaystep.clear(id);
			});
			move(h,player,middle,gate.offset(-Integer.signum(k.gateX())*8,0,-Integer.signum(k.gateZ())*8));
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			crews.put(player,city);
			starts.put(player,gate);
		}
		// Approach together after the newly generated chunks have entered entity ticking.
		var pads = new java.util.ArrayList<>(starts.values());
		pads.addAll(crews.values());
		pads.add(hub);
		whenTicking(h,middle,pads, () -> {
			starts.forEach((player,gate) -> move(h,player,middle,gate));
			h.runAfterDelay(3, () -> crews.keySet().forEach(player -> assertStrike(h,player)));
			h.runAfterDelay(48, () -> crews.forEach((player,city) -> {
				h.assertTrue(player.level()==middle && city.equals(player.blockPosition()), "Wrong kingdom at " + city);
			}));
			h.runAfterDelay(175, () -> crews.forEach((player,city) -> {
				h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Lease remained at " + city);
				move(h,player,middle,city.north(8));
			}));
			h.runAfterDelay(182, () -> crews.forEach((player,city) -> move(h,player,middle,city.north(3))));
			h.runAfterDelay(217, () -> crews.forEach((player,city) -> {
				h.assertTrue(player.level()==middle && player.blockPosition().closerThan(hub,4),
						"Shared exit lost a traveller from " + city + " at " + player.blockPosition());
			}));
			h.runAfterDelay(290, () -> {
				for (var player : crews.keySet()) {
					h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Return lease leaked");
					h.assertTrue(player.isAlive(), "Return landing harmed a visitor");
				}
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks = 1500)
	public void twoTravellersShareTheWhiteGateWithoutStealingPendingTravel(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var white = new BlockPos(ColourKingdom.HUB_X,65,ColourKingdom.HUB_Z+52);
		var home = new BlockPos(KingdomPassage.HOME.x(),65,KingdomPassage.HOME.z());
		load(h,middle,white);
		if (middle.setChunkForced(0,0,true)) h.runBeforeTestEnd(() -> middle.setChunkForced(0,0,false));
		middle.getChunkAt(home);
		var pair = List.of(RiteTestPilot.survival(h), RiteTestPilot.survival(h));
		for (int i=0; i<pair.size(); i++) {
			var player = pair.get(i);
			var id = player.getUUID();
			h.runBeforeTestEnd(() -> {
				TravelChunkLoader.cancel(server,id);
				RealmWaystep.clear(id);
			});
			move(h,player,middle,white.offset(i==0 ? -2 : 2,0,-8));
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}
		whenTicking(h,middle,List.of(white,home), () -> {
			for (int i=0; i<pair.size(); i++) {
				var player = pair.get(i);
				var id = player.getUUID();
				move(h,player,middle,white.offset(i==0 ? -2 : 2,0,-2));
				// Model the sixty-tick arrival lease of a previous journey, independently for both players.
				h.assertTrue(TravelChunkLoader.request(id,middle,white,"prior_trip",(s,o) -> {},(s,o) -> {}),
						"Previous trip could not get its ticket");
			}
			h.runAfterDelay(36, () -> pair.forEach(player -> {
				h.assertTrue(player.blockPosition().closerThan(white,4) && TravelChunkLoader.busy(player.getUUID()),
						"Automatic gate cancelled another trip");
				h.assertTrue(middle.getEntitiesOfClass(VisualLightning.class,player.getBoundingBox().inflate(4)).isEmpty(),
						"Gate fired during a previous lease");
			}));
			h.runAfterDelay(63, () -> pair.forEach(player -> assertStrike(h,player)));
			h.runAfterDelay(150, () -> {
				h.assertFalse(pair.getFirst().blockPosition().equals(pair.getLast().blockPosition()),
						"Same-tick travellers were stacked on the same block");
				for (var player : pair) {
					h.assertTrue(player.blockPosition().closerThan(home,2), "White gate missed Heartway at " + player.position());
					h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "White gate leaked a ticket");
				}
				h.succeed();
			});
		});
	}

	// A forced chunk can expose its blocks before the server starts tracking its entities.
	private static void whenTicking(GameTestHelper h, ServerLevel level, Collection<BlockPos> positions, Runnable ready) {
		// An accelerated headless server can simulate hundreds of ticks during terrain generation.
		// The actual approach, strike, travel and lease deadlines all start after this barrier.
		h.assertTrue(h.getTick() < 1200, "Timed out preparing forced portal chunks for entity tracking");
		if (positions.stream().allMatch(level::isPositionEntityTicking)) ready.run();
		else h.runAfterDelay(1, () -> whenTicking(h,level,positions,ready));
	}

	private static void assertStrike(GameTestHelper h, ServerPlayer player) {
		h.assertFalse(player.isShiftKeyDown(), "Crossing depended on crouching");
		// Two crews can approach on adjacent blocks. Count every bolt at this player's feet.
		var bolts = player.level().getEntitiesOfClass(VisualLightning.class, player.getBoundingBox().inflate(2),
				bolt -> bolt.position().distanceToSqr(player.position()) < .01);
		h.assertTrue(bolts.size() == 1,
				"Expected a single inert vanilla bolt at " + player.position() + ", found " + bolts
						+ " ticking " + player.level().isPositionEntityTicking(player.blockPosition())
						+ " hurt " + player.hurtTime + " busy " + TravelChunkLoader.busy(player.getUUID()));
	}

	private static void load(GameTestHelper h, ServerLevel level, BlockPos pos) {
		int x = pos.getX() >> 4, z = pos.getZ() >> 4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
		level.getChunkAt(pos);
		h.assertTrue(level.getBlockState(pos.below()).is(Blocks.LODESTONE)
				&& level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir(),
				"Unsafe generated threshold " + pos);
	}

	private static void move(GameTestHelper h, ServerPlayer player, ServerLevel level, BlockPos pos) {
		h.assertTrue(player.teleportTo(level,pos.getX()+.5,65,pos.getZ()+.5,Set.of(),0,0,false),
				"Could not position the pilot at " + pos);
	}
}
