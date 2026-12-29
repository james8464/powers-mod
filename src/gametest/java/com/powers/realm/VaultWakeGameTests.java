package com.powers.realm;

import com.mojang.serialization.JsonOps;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.entity.KingdomDefender;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Set;

import static com.powers.realm.VaultWake.HOME;
import static com.powers.realm.VaultWake.KEY;
import static com.powers.realm.VaultWake.SEAL;

/** One world-owned post, separate rubbings for two readers at the generated Blue tomb. */
public final class VaultWakeGameTests {
	@GameTest(maxTicks = 1400)
	public void twoTravellersWakeOnlyOneDefender(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var progress = server.overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		var first = RiteTestPilot.survival(h);
		var second = RiteTestPilot.survival(h);

		visit(first, server.overworld(), SEAL.above());
		first.startUsingItem(InteractionHand.MAIN_HAND);
		VaultWake.brush(first, SEAL);
		h.assertTrue(readings(first) == 0 && !progress.isComplete(server.overworld().dimension().identifier().toString(), KEY),
				"The watch answered in the Overworld");

		int x = SEAL.getX() >> 4, z = SEAL.getZ() >> 4;
		if (middle.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> middle.setChunkForced(x,z,false));
		// Resolve the two-chunk halo before timing interactions on a fresh server.
		for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++)
			middle.getChunkAt(SEAL.offset(dx*16,0,dz*16));
		visit(second, middle, HOME.south(4));
		h.startSequence()
				.thenWaitUntil(() -> h.assertTrue(middle.isPositionEntityTicking(HOME), "Waiting for the vault watch"))
				.thenExecute(() -> inspect(h, middle, first, second, progress))
				.thenSucceed();
	}

	private static void inspect(GameTestHelper h, ServerLevel middle, ServerPlayer first, ServerPlayer second,
								RealmLandmarkSavedData progress) {
		var dimension = middle.dimension().identifier().toString();
		h.assertTrue(middle.getBlockState(SEAL).is(Blocks.LAPIS_BLOCK)
				&& middle.getBlockState(SEAL.west()).is(Blocks.CHISELED_STONE_BRICKS)
				&& middle.getBlockState(SEAL.east()).is(Blocks.CHISELED_STONE_BRICKS), "Missing carved lid at " + SEAL);
		h.assertTrue(middle.isEmptyBlock(HOME) && middle.isEmptyBlock(HOME.above())
				&& middle.getBlockState(HOME.below()).isSolidRender(), "No clear watch post at " + HOME);
		second.startUsingItem(InteractionHand.MAIN_HAND);
		rejected(h, second, progress, "Brush reached the seal from the doorway");

		visit(first, middle, SEAL.above());
		rejected(h, first, progress, "Idle brush woke the watch");
		first.startUsingItem(InteractionHand.MAIN_HAND);
		first.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.AMETHYST_SHARD));
		rejected(h, first, progress, "Carried amethyst failed to suppress the wake");
		first.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		for (var pos : List.of(SEAL.west(), HOME.above())) {
			var before = middle.getBlockState(pos);
			try {
				middle.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
				rejected(h, first, progress, "A blocked vault consumed the only wake at " + pos);
			} finally {
				middle.setBlockAndUpdate(pos, before);
			}
		}

		// Look straight down at the real lid and exercise the campaign's use-time and ray checks.
		for (int tick = 0; tick < 18; tick++) first.doTick();
		h.assertTrue(first.getTicksUsingItem() == 18, "Brush held for " + first.getTicksUsingItem());
		h.assertTrue(com.powers.power.PowerTargeting.blockRay(first,4.5) instanceof net.minecraft.world.phys.BlockHitResult hit
				&& hit.getBlockPos().equals(SEAL), "Pilot lost sight of lapis seal");
		SevenFares.brush(first);
		var watch = guards(middle);
		h.assertTrue(watch.size() == 1 && readings(first) == 1 && readings(second) == 0,
				"Expected one guard and one personal rubbing, found " + watch.size() + " guards and " + readings(first) + " rubbings");
		var guard = watch.getFirst();
		visit(second, middle, SEAL.east(2));
		second.startUsingItem(InteractionHand.MAIN_HAND);
		VaultWake.brush(second, SEAL);
		VaultWake.brush(first, SEAL);
		h.assertTrue(guards(middle).equals(watch) && readings(first) == 1 && readings(second) == 1,
				"Second reader replaced the guard or repeated a rubbing");

		var codec = RealmLandmarkSavedData.CODEC;
		var saved = codec.encodeStart(JsonOps.INSTANCE, progress).getOrThrow();
		h.assertTrue(progress.isDirty() && codec.parse(JsonOps.INSTANCE, saved).getOrThrow().isComplete(dimension, KEY),
				"Vault completion lost on save");
		var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, middle.registryAccess());
		guard.saveWithoutId(out);
		var copy = PowersEntities.KINGDOM_DEFENDER.create(middle, EntitySpawnReason.LOAD);
		copy.load(TagValueInput.create(ProblemReporter.DISCARDING, middle.registryAccess(), out.buildResult()));
		h.assertTrue(copy.kingdom() == ColourKingdom.BLUE && copy.isPersistenceRequired()
				&& copy.getHomePosition().equals(HOME) && copy.getHomeRadius() == 22, "Guard lost its post on reload");
		guard.discard();
		VaultWake.brush(second, SEAL);
		h.assertTrue(guards(middle).isEmpty() && readings(second) == 1, "An empty aisle allowed a second wake");
	}

	private static void visit(ServerPlayer player, ServerLevel level, BlockPos feet) {
		player.stopUsingItem();
		player.teleportTo(level, feet.getX()+.5, feet.getY(), feet.getZ()+.5, Set.of(), 0, 90, false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
	}

	private static List<KingdomDefender> guards(ServerLevel level) {
		return level.getEntitiesOfClass(KingdomDefender.class, new AABB(HOME).inflate(1));
	}

	private static long readings(ServerPlayer player) {
		return PlayerPowers.get(player).realmMemories().stream().filter(KEY::equals).count();
	}

	private static void rejected(GameTestHelper h, ServerPlayer player, RealmLandmarkSavedData progress, String why) {
		VaultWake.brush(player, SEAL);
		h.assertTrue(readings(player) == 0 && !progress.isComplete(player.level().dimension().identifier().toString(), KEY)
				&& guards(player.level()).isEmpty(), why);
	}
}
