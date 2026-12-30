package com.powers.entity;

import com.powers.PowersBlocks;
import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.PowerEnergy;
import com.powers.power.PowerTargeting;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.crystals.LifeBloomAbility;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.UUID;

/** Aimed Green casts against real creatures, with ordinary multiplayer and terrain guards. */
public final class LifeBloomRootsGameTests {
	private static final BlockPos MARK = new BlockPos(3, 2, 7);

	private ServerPlayer bearer(GameTestHelper h, int z) {
		var player = RiteTestPilot.survival(h);
		var pos = h.absolutePos(new BlockPos(3, 2, z));
		player.snapTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
		player.setNoGravity(true);
		player.setItemInHand(InteractionHand.MAIN_HAND, PowersItems.GREEN_CRYSTAL.getDefaultInstance());
		PlayerPowers.get(player).forceRestoreEnergy();
		return player;
	}

	private DarknessCreature opponent(GameTestHelper h, ServerPlayer caster) {
		h.setBlock(MARK.below(), Blocks.STONE);
		var mob = h.spawn(PowersEntities.DARKNESS_CREATURE, MARK);
		mob.setTarget(caster);
		h.assertTrue(mob.canAttack(caster) && PowerTargeting.findLivingTarget(caster, 20) == mob,
				"Pilot missed the hostile creature");
		return mob;
	}

	@GameTest(maxTicks = 210)
	public void greenBreaksOneVolleyAndLeavesARecoveryWindow(GameTestHelper h) {
		var player = bearer(h, 1);
		var mob = opponent(h, player);
		var level = h.getLevel();
		mob.tickCount = 80;
		mob.customServerAiStep(level);
		var shots = level.getEntitiesOfClass(DarknessFireballProjectile.class, mob.getBoundingBox().inflate(4),
				shot -> shot.getOwner() == mob);
		h.assertTrue(shots.size() == 1, "Missing first shot of the volley");
		shots.getFirst().discard();
		var data = PlayerPowers.get(player);
		int energy = data.energy();
		float health = mob.getHealth();
		player.setHealth(3);
		mob.setDeltaMovement(.4, .14, -.4);
		h.assertTrue(CrystalPowerRegistry.tryActivate(player, PowersItems.GREEN_CRYSTAL)
				&& mob.heldByBloom() && !mob.usesSharedRangedCombat(), "Aimed Green failed to catch Darkness");
		h.assertTrue(player.getHealth() == player.getMaxHealth() && mob.getHealth() == health
				&& mob.getDeltaMovement().equals(new Vec3(0, .14, 0)), "Lost healing, damaged or suspended the creature");
		h.assertTrue(!CrystalPowerRegistry.tryActivate(player, PowersItems.GREEN_CRYSTAL)
				&& data.energy() == energy - PowerEnergy.baseCost("life_bloom"), "Green ignored normal price or cooldown");
		var ally = bearer(h, 3);
		h.assertTrue(CrystalPowerRegistry.tryActivate(ally, PowersItems.GREEN_CRYSTAL)
				&& !mob.rootByBloom(500), "Two players chained roots");
		// Skip AI until after the root ends. A postponed follow-up would fire on the first free tick.
		mob.setNoAi(true);
		mob.setDeltaMovement(Vec3.ZERO);
		h.runAfterDelay(82, () -> {
			h.assertTrue(!mob.heldByBloom() && mob.usesSharedRangedCombat() && !mob.rootByBloom(1),
					"Still pinned, or lacking a recovery window");
			mob.tickCount = 105;
			mob.setTarget(player);
			float absorption = player.getAbsorptionAmount();
			mob.customServerAiStep(level);
			h.assertTrue(player.getAbsorptionAmount() == absorption && player.getHealth() == player.getMaxHealth(),
					"Postponed rather than interrupted the second strike");
			mob.tickCount = 240;
			mob.customServerAiStep(level);
			var next = level.getEntitiesOfClass(DarknessFireballProjectile.class, mob.getBoundingBox().inflate(4),
					shot -> shot.getOwner() == mob);
			h.assertTrue(next.size() == 1, "Suppressed the next independent volley");
			next.getFirst().discard();
		});
		h.runAfterDelay(172, () -> {
			h.assertTrue(mob.rootByBloom(5), "Immunity outlived its recovery window");
			h.succeed();
		});
	}

	@GameTest(maxTicks = 30)
	public void obstructionProtectionAndOwnershipLeaveTheBlessingIntact(GameTestHelper h) {
		var caster = bearer(h, 1);
		var mob = opponent(h, caster);
		var wall = new BlockPos(3, 3, 4);
		h.setBlock(wall, Blocks.STONE);
		blessingOnly(h, caster, mob, "through a wall");
		h.setBlock(wall, Blocks.AIR);
		var wards = MagicShieldManager.global();
		long now = h.getLevel().getServer().getTickCount();
		wards.raise(mob.getUUID(), 45, now + 180);
		try {
			blessingOnly(h, caster, mob, "through a ward");
			h.assertTrue(wards.snapshot(mob.getUUID(), now).orElseThrow().integrity() == 45, "Damaged a ward");
		} finally {
			wards.remove(mob.getUUID());
		}
		var key = "bloom-" + UUID.randomUUID();
		h.assertTrue(PowerProtectionAdapters.register(key, 0, q -> q.action() != ProtectionAction.MOVEMENT
				|| !mob.getUUID().equals(q.target())), "Claim fixture");
		try {
			blessingOnly(h, caster, mob, "in a claim");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		mob.addTag(ControlResistance.IMMUNE_TAG);
		blessingOnly(h, caster, mob, "despite immunity");
		mob.removeTag(ControlResistance.IMMUNE_TAG);
		caster.addTag(SkillSystem.DARKNESS_TAG);
		blessingOnly(h, caster, mob, "against a fellow Darkness bearer");
		caster.removeTag(SkillSystem.DARKNESS_TAG);
		var friend = bearer(h, 4);
		friend.addTag(SkillSystem.DARKNESS_TAG);
		blessingOnly(h, caster, mob, "through a player");
		h.assertTrue(friend.entityTags().contains(SkillSystem.DARKNESS_TAG), "Forced a player cure");
		friend.snapTo(friend.getX() + 3, friend.getY(), friend.getZ(), 0, 0);
		mob.configureGuardian(friend.getUUID(), 200, true);
		blessingOnly(h, caster, mob, "against another player's guardian");
		h.succeed();
	}

	private void blessingOnly(GameTestHelper h, ServerPlayer caster, DarknessCreature mob, String reason) {
		caster.setHealth(4);
		h.assertTrue(new LifeBloomAbility().activate(caster, PlayerPowers.get(caster))
				&& caster.getHealth() == caster.getMaxHealth() && !mob.heldByBloom(), "Bad Green cast " + reason);
	}

	@GameTest(maxTicks = 30)
	public void pausesLocalGrowthButNeverOwnsTheGround(GameTestHelper h) {
		var caster = bearer(h, 1);
		var mob = opponent(h, caster);
		var source = MARK.east(2).below();
		h.setBlock(source, PowersBlocks.DARKNESS);
		for (var face : Direction.values()) h.setBlock(source.relative(face), Blocks.STONE);
		h.assertTrue(CrystalPowerRegistry.tryActivate(caster, PowersItems.GREEN_CRYSTAL)
				&& mob.heldByBloom(), "Missed roots above infected floor");
		h.assertTrue(h.getBlockState(source).is(PowersBlocks.DARKNESS) && !spread(h, source),
				"Bloom erased the source or failed to contain it");
		// Replanting a different source at the same cell must not inherit a stale hold.
		h.setBlock(source, Blocks.STONE);
		h.setBlock(source, PowersBlocks.DARKNESS);
		h.assertTrue(spread(h, source), "Indefinitely protected a patch of terrain");
		h.succeed();
	}

	private boolean spread(GameTestHelper h, BlockPos source) {
		for (int i = 0; i < 96; i++) h.randomTick(source);
		return Arrays.stream(Direction.values()).anyMatch(face -> h.getBlockState(source.relative(face)).is(PowersBlocks.DARKNESS));
	}
}
