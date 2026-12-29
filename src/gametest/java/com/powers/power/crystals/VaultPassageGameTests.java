package com.powers.power.crystals;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.VaultWake;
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

/** Pin both ends and resolve terrain before the accelerated GameTest clock starts. */
public final class VaultPassageGameTests {
	private static final BlockPos SILL = new BlockPos(-1214,75,-2281);
	private static final BlockPos LODGE = new BlockPos(-62,75,-4538);

	@GameTest(maxTicks = 2200)
	public void onlyTheAwakenedCanCrossToEmberLodge(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var player = RiteTestPilot.survival(h);
		var id = player.getUUID();
		var messages = BossControlResponseGameTests.capture(player);
		int x = SILL.getX() >> 4, z = SILL.getZ() >> 4;
		boolean pinned = middle.setChunkForced(x,z,true);
		int tx = LODGE.getX() >> 4, tz = LODGE.getZ() >> 4;
		boolean atLodge = middle.setChunkForced(tx,tz,true);
		h.runBeforeTestEnd(() -> {
			TravelChunkLoader.cancel(server,id);
			RealmWaystep.clear(id);
			if (pinned) middle.setChunkForced(x,z,false);
			if (atLodge) middle.setChunkForced(tx,tz,false);
		});
		// Resolve the two-chunk halo before timing interactions on a fresh server.
		for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) {
			middle.getChunkAt(SILL.offset(dx*16,0,dz*16));
			middle.getChunkAt(LODGE.offset(dx*16,0,dz*16));
		}
		h.assertTrue(KingdomPassage.VAULT.present(middle), "Missing lapis vault threshold or violet panels");
		move(h,player,middle,SILL.south());
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());

		h.startSequence()
				.thenWaitUntil(() -> h.assertTrue(middle.isPositionEntityTicking(SILL)
						&& middle.isPositionEntityTicking(LODGE), "Waiting for vault and lodge"))
				.thenExecute(() -> move(h,player,middle,SILL))
				.thenIdle(25)
				.thenExecute(() -> {
					h.assertTrue(player.blockPosition().equals(SILL) && !RealmWaystep.channeling(id)
							&& !TravelChunkLoader.busy(id), "Unawakened visitor crossed the gate");
					h.assertTrue(messages.stream().filter(m -> m.overlay()
							&& m.content().getString().contains("lapis seal")).count() == 1,
							"The locked threshold should give exactly one clue");
					PlayerPowers.get(player).discoverRealmMemory(VaultWake.KEY);
					move(h,player,middle,SILL.south());
				})
				.thenIdle(8)
				.thenExecute(() -> {
					h.assertFalse(RealmWaystep.channeling(id) || TravelChunkLoader.busy(id), "Gallery is not the sill");
					move(h,player,middle,SILL);
				})
				.thenIdle(3)
				.thenExecute(() -> {
					h.assertTrue(RealmWaystep.channeling(id), "Personal rubbing did not open the route");
					move(h,player,middle,SILL.south());
				})
				.thenIdle(8)
				.thenExecute(() -> {
					h.assertTrue(!RealmWaystep.channeling(id) && !TravelChunkLoader.busy(id),
							"Withdrawing one block left a trip active");
					h.assertFalse(PlayerPowers.get(player).realmMemories().contains(RealmWaystep.EMBER_ARRIVAL),
							"A locked or interrupted crossing left an arrival memory");
					var roof = middle.getBlockState(LODGE.above());
					h.runBeforeTestEnd(() -> middle.setBlock(LODGE.above(),roof,3));
					messages.clear();
					move(h,player,middle,SILL);
				})
				.thenIdle(3)
				.thenExecute(() -> {
					h.assertTrue(RealmWaystep.channeling(id), "Second trip did not start");
					middle.setBlock(LODGE.above(), Blocks.STONE.defaultBlockState(),3);
				})
				.thenWaitUntil(() -> h.assertTrue(messages.stream().anyMatch(m ->
						m.content().getContents() instanceof TranslatableContents t && t.getKey().equals("waystep.powers.blocked")),
						"No blocked exit feedback"))
				.thenExecute(() -> {
					h.assertTrue(player.blockPosition().equals(SILL), "Passed through a blocked exit");
					h.assertFalse(PlayerPowers.get(player).realmMemories().contains(RealmWaystep.EMBER_ARRIVAL),
							"A blocked landing left an arrival memory");
					middle.setBlock(LODGE.above(), Blocks.AIR.defaultBlockState(),3);
				})
				.thenIdle(75)
				.thenExecute(() -> {
					h.assertTrue(player.blockPosition().equals(SILL) && !RealmWaystep.channeling(id)
							&& !TravelChunkLoader.busy(id), "Stationary visitor retried after a blocked landing");
					move(h,player,middle,SILL.south());
				})
				.thenIdle(8)
				.thenExecute(() -> move(h,player,middle,SILL.east(2)))
				.thenIdle(3)
				.thenExecute(() -> {
					h.assertTrue(RealmWaystep.channeling(id), "Outside lane missed the gate");
					move(h,player,middle,SILL.east(2).north());
				})
				.thenWaitUntil(() -> h.assertTrue(player.blockPosition().equals(LODGE),
						"Runner did not reach Ember Lodge from the portal plane: " + player.position()))
				.thenExecute(() -> h.assertTrue(Math.abs(player.getYRot()) < .1
						&& middle.getBlockState(LODGE.below()).is(Blocks.LODESTONE), "Unsafe or reversed arrival"))
				.thenIdle(75)
				.thenExecute(() -> {
					h.assertTrue(player.blockPosition().equals(LODGE) && !RealmWaystep.channeling(id)
							&& !TravelChunkLoader.busy(id), "Lodge bounced the visitor or retained its travel ticket");
					h.assertTrue(PlayerPowers.get(player).realmMemories().contains(RealmWaystep.EMBER_ARRIVAL),
							"Successful crossing did not record an Ember Lodge arrival");
				})
				.thenSucceed();
	}

	private static void move(GameTestHelper h, ServerPlayer player, ServerLevel level, BlockPos feet) {
		h.assertTrue(player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false),
				"Could not position pilot at " + feet);
	}
}
