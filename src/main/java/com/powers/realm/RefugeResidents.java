package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Two independent foundations. Taking the horse away must leave the stable empty. */
final class RefugeResidents {
	private static final BlockPos BELL = KeepersEscape.REFUGE;
	static final BlockPos LOOKOUT = BELL.offset(1, 0, -2);
	static final BlockPos HORSE = BELL.offset(-11, 0, -3);
	static final BlockPos HITCH = HORSE.offset(-2, 0, 1);
	private static final String RELIEF = "larkspur_relief", MOUNT = "larkspur_mount";

	private RefugeResidents() {}

	static int found(ServerLevel level, RealmLandmarkSavedData progress) {
		String dimension = level.dimension().identifier().toString();
		boolean lookout = !progress.isComplete(dimension, RELIEF);
		boolean horse = !progress.isComplete(dimension, MOUNT);
		// The bell, lookout and stable occupy three different chunks.
		if ((!lookout && !horse) || !LoadedChunks.contains(level, BELL)
				|| !level.getBlockState(BELL).is(Blocks.BELL)
				|| !level.getBlockState(BELL.below()).is(Blocks.GOLD_BLOCK)) return 0;
		int added = 0;
		if (lookout && clear(level, LOOKOUT) && postLookout(level)) {
			progress.complete(dimension, RELIEF);
			added++;
		}
		if (horse && clear(level, HORSE) && stableHorse(level)) {
			progress.complete(dimension, MOUNT);
			added++;
		}
		return added;
	}

	private static boolean clear(ServerLevel level, BlockPos feet) {
		return level.isPositionEntityTicking(feet) && LoadedChunks.contains(level, feet)
				&& level.getBlockState(feet.below()).isSolidRender()
				&& level.isEmptyBlock(feet) && level.isEmptyBlock(feet.above())
				&& level.getEntitiesOfClass(LivingEntity.class, new AABB(feet).inflate(.4, 1, .4),
						e -> e.isAlive() && !e.isSpectator()).isEmpty();
	}

	private static boolean postLookout(ServerLevel level) {
		if (!level.getBlockState(LOOKOUT.offset(1, 0, 0)).is(Blocks.COBBLESTONE_SLAB)) return false;
		var scout = PowersEntities.KINGDOM_CITIZEN.create(level, EntitySpawnReason.STRUCTURE);
		if (!KingdomDefenderPosts.place(level, LOOKOUT, scout)) return false;
		scout.settle(ColourKingdom.YELLOW, LOOKOUT, true);
		scout.setHomeTo(LOOKOUT, 4);
		scout.setYRot(-65);
		scout.setYBodyRot(-65);
		scout.setYHeadRot(-65);
		scout.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SPYGLASS));
		scout.setDropChance(EquipmentSlot.MAINHAND, 0);
		return level.addFreshEntity(scout);
	}

	private static boolean stableHorse(ServerLevel level) {
		if (!level.getBlockState(HORSE.below()).is(Blocks.ROOTED_DIRT)
				|| !level.getBlockState(HITCH).is(Blocks.DARK_OAK_FENCE)) return false;
		var horse = EntityTypes.HORSE.create(level, EntitySpawnReason.STRUCTURE);
		if (!KingdomDefenderPosts.place(level, HORSE, horse)) return false;
		horse.setAge(0);
		if (!level.addFreshEntity(horse)) return false;
		horse.setLeashedTo(LeashFenceKnotEntity.getOrCreateKnot(level, HITCH), true);
		return true;
	}
}
