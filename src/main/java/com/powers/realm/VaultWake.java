package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The watch belongs to the world. Each reader keeps a separate rubbing of the lid. */
public final class VaultWake {
	public static final String KEY = "bellwake_vault_blue";
	public static final BlockPos SEAL = new BlockPos(ColourKingdom.BLUE.x() - 70, 77, ColourKingdom.BLUE.z() - 340);
	public static final BlockPos HOME = SEAL.offset(0, -2, 6);
	private static final KingdomDefenderPosts.Post WATCH =
			new KingdomDefenderPosts.Post(ColourKingdom.BLUE, HOME, true, KEY);
	private static final AABB AISLE = new AABB(HOME).expandTowards(new Vec3(0, 1, 0));

	private VaultWake() {}

	public static void brush(ServerPlayer player, BlockPos pos) {
		if (!SEAL.equals(pos) || !player.isAlive() || player.isSpectator()
				|| !player.getUseItem().is(Items.BRUSH) || !player.isWithinBlockInteractionRange(pos, 0)
				|| !GlobalTimeStopManager.mayAct(player)) return;
		var level = player.level();
		// The two carved end stones share the seal's chunk. A loose lapis block
		// at the same coordinates in an older save cannot found a new guard post.
		if (RealmAtlas.of(level) != RealmAtlas.BETWEEN || !LoadedChunks.contains(level, SEAL)
				|| !level.getBlockState(SEAL).is(Blocks.LAPIS_BLOCK)
				|| !level.getBlockState(SEAL.east()).is(Blocks.CHISELED_STONE_BRICKS)
				|| !level.getBlockState(SEAL.west()).is(Blocks.CHISELED_STONE_BRICKS)) return;
		var progress = level.getServer().overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		if (!progress.isComplete(level.dimension().identifier().toString(), KEY)) {
			if (!LoadedChunks.insideWorld(level, AISLE)) return;
			if (AmethystDampening.blocksPowerImpact(player)
					|| AmethystDampening.isDampenedAt(level, player.blockPosition())
					|| AmethystDampening.isDampenedAt(level, SEAL)
					|| AmethystDampening.isDampenedAt(level, HOME)) {
				player.sendSystemMessage(Component.literal("Amethyst stills the watch. The seal goes cold."));
				return;
			}
			// Only a successful settlement marks the world. A blocked aisle can be retried.
			if (!level.getEntitiesOfClass(LivingEntity.class, AISLE, e -> e.isAlive() && !e.isSpectator()).isEmpty()
					|| !KingdomDefenderPosts.settle(level, WATCH, progress)) {
				player.sendSystemMessage(Component.literal("A knock under the lid. Clear the centre aisle towards the door."));
				return;
			}
			var lid = Vec3.atCenterOf(SEAL).add(0, .6, 0);
			PowerFx.sound(level, lid, SoundEvents.CONDUIT_ACTIVATE, .45F, .85F);
			PowerFx.coloredBurst(level, lid, ColourKingdom.BLUE.colour(), 6, .25);
			PowerFx.sound(level, Vec3.atCenterOf(HOME), SoundEvents.BELL_RESONATE, .3F, 1.2F);
		}
		PlayerPowers.get(player).discoverRealmMemory(KEY);
		player.sendSystemMessage(Component.literal("The Eighth Fare · I scratched my name off the lid to wake the watchman. "
				+ "At breakfast my daughter asked who I was.").withColor(ColourKingdom.BLUE.colour()));
	}
}
