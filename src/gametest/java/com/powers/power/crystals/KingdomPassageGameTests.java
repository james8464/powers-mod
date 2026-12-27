package com.powers.power.crystals;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import com.powers.testing.TestingOverrides;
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

import java.util.Set;

/** Real gate polling, channel revalidation, destination checks and the crouch latch on a server pilot. */
public final class KingdomPassageGameTests {
	@GameTest(maxTicks = 390)
	public void rainbowPassageRechecksBothEndsAndRequiresAFreshCrouchToReturn(GameTestHelper h) {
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
			TestingOverrides.clear(id);
		});
		move(h,player,middle,start);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		h.assertTrue(KingdomPassage.onThreshold(player,destination), "No active source gate");
		h.assertFalse(KingdomPassage.onThreshold(player,KingdomPassage.HOME), "Gate accepted a different route");
		middle.setBlock(city.below(),Blocks.STONE.defaultBlockState(),3);
		h.assertFalse(KingdomPassage.intact(middle,destination), "An old chunk without a gate passed validation");
		middle.setBlock(city.below(),stone,3);

		// Leave, then step back before the channel would finish. A cancelled request cannot resume.
		h.runAfterDelay(3, () -> RealmWaystep.start(player,RealmAtlas.BETWEEN,destination,null,null));
		h.runAfterDelay(10, () -> move(h,player,middle,start.offset(4,0,0)));
		h.runAfterDelay(20, () -> move(h,player,middle,start));
		h.runAfterDelay(40, () -> {
			h.assertTrue(player.blockPosition().equals(start) && !TravelChunkLoader.busy(id),
					"Movement did not cancel the first crossing");
			player.setShiftKeyDown(true);
		});
		h.runAfterDelay(48, () -> {
			player.setShiftKeyDown(false);
			messages.clear();
			middle.setBlock(city.above(),Blocks.STONE.defaultBlockState(),3);
		});
		h.runAfterDelay(80, () -> {
			h.assertTrue(player.blockPosition().equals(start), "Arrived in a blocked doorway");
			middle.setBlock(city.above(),roof,3);
		});
		h.runAfterDelay(110, () -> {
			h.assertTrue(messages.stream().anyMatch(packet -> packet.overlay()
					&& packet.content().getContents() instanceof TranslatableContents text
					&& text.getKey().equals("waystep.powers.blocked")), "No blocked crossing feedback");
			h.assertFalse(messages.stream().anyMatch(packet -> packet.overlay()
					&& packet.content().getString().contains("Crouch to cross")), "Gate hint hid blocked crossing feedback");
		});
		h.runAfterDelay(145, () -> {
			h.assertFalse(TravelChunkLoader.busy(id), "Failed crossing leaked a ticket");
			TestingOverrides.setCooldownsDisabled(id,true);
			player.setShiftKeyDown(true);
		});
		h.runAfterDelay(192, () -> h.assertTrue(player.blockPosition().equals(city), "Crouch did not reach Coppercross"));
		// Keep holding through the 60-tick destination lease and another full channel.
		h.runAfterDelay(295, () -> {
			h.assertTrue(player.blockPosition().equals(city) && !TravelChunkLoader.busy(id),
					"Arrival triggered a second crossing without a new crouch");
			player.setShiftKeyDown(false);
		});
		h.runAfterDelay(310, () -> player.setShiftKeyDown(true));
		h.runAfterDelay(360, () -> {
			h.assertTrue(player.level() == middle && player.blockPosition().equals(hub), "Return missed the hub landing");
			h.assertTrue(MindSessionManager.activeFor(id).isEmpty() && BodyProxyManager.bodyIdForOwner(id) == null
					&& PlayerPowers.get(player).mindBody() == null, "A local crossing created a body or mind session");
			h.succeed();
		});
	}

	@GameTest(maxTicks = 340)
	public void sevenCrewsCanLeaveTogetherAndShareTheReturnGate(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var hub = new BlockPos(KingdomPassage.HUB.x(),65,KingdomPassage.HUB.z());
		load(h,middle,hub);
		var crews = new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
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
			move(h,player,middle,gate);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			crews.put(player,city);
		}
		crews.keySet().forEach(player -> player.setShiftKeyDown(true));
		h.runAfterDelay(48, () -> crews.forEach((player,city) -> {
			h.assertTrue(player.level()==middle && city.equals(player.blockPosition()), "Wrong kingdom at " + city);
			player.setShiftKeyDown(false);
		}));
		h.runAfterDelay(175, () -> crews.forEach((player,city) -> {
			h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Lease remained at " + city);
			player.setShiftKeyDown(true);
		}));
		h.runAfterDelay(217, () -> crews.forEach((player,city) -> {
			h.assertTrue(player.level()==middle && player.blockPosition().closerThan(hub,4),
					"Shared exit lost a traveller from " + city + " at " + player.blockPosition());
			player.setShiftKeyDown(false);
		}));
		h.runAfterDelay(290, () -> {
			for (var player : crews.keySet()) {
				h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Return lease leaked");
				h.assertTrue(player.isAlive(), "Return landing harmed a visitor");
			}
			h.succeed();
		});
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
