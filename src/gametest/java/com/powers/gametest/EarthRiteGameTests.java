package com.powers.gametest;

import com.powers.config.SunderingPolicyFixture;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.power.abilities.LightningStrikeAbility;
import com.powers.power.abilities.ThunderclapAbility;
import com.powers.power.rites.EarthRites;
import com.powers.power.rites.Rite;
import com.powers.power.rites.ScarMemory;
import com.powers.power.rites.RiteCasting;
import com.powers.power.state.MagicShieldManager;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class EarthRiteGameTests {
	private static ServerPlayer caster(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		var base = h.absolutePos(BlockPos.ZERO);
		var pos = new BlockPos((base.getX() & ~15) + 7, 108, (base.getZ() & ~15) + 1);
		p.snapTo(Vec3.atBottomCenterOf(pos), 0, 0);
		p.level().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
		p.setOnGround(true);
		TestingOverrides.setUnrestricted(p.getUUID(), true);
		return p;
	}

	private static void finish(ServerPlayer p) {
		RiteCasting.clear(p.getUUID());
		TestingOverrides.clear(p.getUUID());
		MagicShieldManager.global().remove(p.getUUID());
	}

	@GameTest(padding = 48)
	public void mendingWaveRechecksTheGroundAndTheCaster(GameTestHelper h) {
		var p = caster(h);
		var level = p.level();
		var ground = p.blockPosition().below();
		var soil = Blocks.DIRT.defaultBlockState();
		try {
			for (int z = 1; z <= 9; z++) {
				var pos = ground.south(z);
				level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
				ScarMemory.record(level, pos, soil);
			}
			h.assertTrue(RiteCasting.cast(p, Rite.RECLAIM), "No initial step");
			h.assertTrue(level.getBlockState(ground.south()).is(Blocks.DIRT)
					&& level.getBlockState(ground.south(4)).isAir(), "Restored distant ground instantly");
			level.setBlockAndUpdate(ground.south(3), Blocks.CHEST.defaultBlockState());
			ScarMemory.record(level, ground.south(4), Blocks.STONE.defaultBlockState());
			for (int i = 0; i < 4; i++) RiteCasting.tick(level.getServer());
			h.assertTrue(level.getBlockState(ground.south(3)).is(Blocks.CHEST)
					&& level.getBlockState(ground.south(4)).isAir(), "Stale wave overwrote new work");
			h.assertTrue(level.getBlockState(ground.south(5)).is(Blocks.DIRT), "Wave stalled");
			RiteCasting.clear(p.getUUID());
			for (int i = 0; i < 12; i++) RiteCasting.tick(level.getServer());
			h.assertTrue(level.getBlockState(ground.south(9)).isAir(), "Orphaned wave survived cleanup");
		} finally { finish(p); }
		h.succeed();
	}

	@GameTest(padding = 48)
	public void thunderclapShattersOnlyExposedFrost(GameTestHelper h) {
		var p = caster(h);
		var shields = MagicShieldManager.global();
		var plain = h.spawn(EntityTypes.COW, new BlockPos(1, 2, 1));
		var frozen = h.spawn(EntityTypes.COW, new BlockPos(2, 2, 1));
		var warded = h.spawn(EntityTypes.COW, new BlockPos(3, 2, 1));
		try {
			int x = -2;
			// Compare equal distance and incidence angle under directional falloff.
			for (var mob : java.util.List.of(plain, warded, frozen)) {
				mob.setPos(p.position().add(x, 0, 5));
				mob.setDeltaMovement(Vec3.ZERO);
				mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
				mob.setHealth(500);
				x += 2;
			}
			frozen.setTicksFrozen(160);
			warded.setTicksFrozen(160);
			shields.raise(warded.getUUID(), 1, Long.MAX_VALUE);
			h.assertTrue(new ThunderclapAbility().activate(p, PlayerPowers.get(p)), "Thunderclap refused");
			float base = plain.getMaxHealth() - plain.getHealth();
			float bonus = frozen.getMaxHealth() - frozen.getHealth();
			h.assertTrue(base > 0 && Math.abs(bonus - base * 1.25f) < .001f
					&& frozen.getTicksFrozen() == 0, "Frost did not shatter for 25% extra damage");
			h.assertFalse(shields.active(warded.getUUID(), p.level().getServer().getTickCount()),
					"Clap missed the sacrificial ward");
			h.assertTrue(warded.getHealth() == warded.getMaxHealth() && warded.getTicksFrozen() == 160
					&& warded.getDeltaMovement().lengthSqr() == 0 && !warded.hasEffect(MobEffects.SLOWNESS)
					&& !warded.hasEffect(MobEffects.WEAKNESS), "Breaking hit bypassed the ward");
		} finally {
			shields.remove(warded.getUUID());
			plain.discard();
			frozen.discard();
			warded.discard();
			finish(p);
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void sunderingShocksOnlyExposedGroundedThreatsWithTerrainDisabled(GameTestHelper h) {
		var p = caster(h);
		var level = p.level();
		var ground = p.blockPosition().below();
		var archer = h.spawn(EntityTypes.SKELETON, new BlockPos(1, 2, 1));
		var guard = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 1));
		var leaping = h.spawn(EntityTypes.ZOMBIE, new BlockPos(3, 2, 1));
		var warded = h.spawn(EntityTypes.ZOMBIE, new BlockPos(4, 2, 1));
		var passive = h.spawn(EntityTypes.COW, new BlockPos(5, 2, 1));
		var mobs = java.util.List.of(archer, guard, leaping, warded, passive);
		var shields = MagicShieldManager.global();
		try {
			for (int z = 1; z <= 4; z++) for (int x = -2; x <= 2; x++)
				level.setBlockAndUpdate(ground.offset(x, 0, z), Blocks.DIRT.defaultBlockState());
			for (var mob : mobs) {
				mob.setPos(p.position().add(0, 0, 1));
				mob.setOnGround(mob != leaping);
				mob.setDeltaMovement(Vec3.ZERO);
			}
			archer.setItemInHand(InteractionHand.MAIN_HAND, Items.BOW.getDefaultInstance());
			guard.setItemInHand(InteractionHand.MAIN_HAND, Items.SHIELD.getDefaultInstance());
			archer.startUsingItem(InteractionHand.MAIN_HAND);
			guard.startUsingItem(InteractionHand.MAIN_HAND);
			h.assertTrue(archer.isUsingItem() && guard.isUsingItem(), "Missing draw or guard");
			shields.raise(warded.getUUID(), 40, Long.MAX_VALUE);
			SunderingPolicyFixture.withoutTerrain(() -> {
				h.assertFalse(RiteCasting.cast(p, Rite.SUNDERING), "Digging bypassed terrain policy");
				p.setShiftKeyDown(true);
				h.assertTrue(PowerProtectionAdapters.register("sundering_claim", 2000,
						q -> q.action() != ProtectionAction.TERRAIN || !ground.south().equals(q.position())), "Missing claim");
				try {
					h.assertFalse(RiteCasting.cast(p, Rite.SUNDERING), "Shock crossed a claim");
				} finally {
					PowerProtectionAdapters.unregister("sundering_claim");
				}
				h.assertTrue(RiteCasting.cast(p, Rite.SUNDERING), "Ground shock required terrain damage");
				p.setShiftKeyDown(false);
				h.assertTrue(!archer.isUsingItem() && !guard.isUsingItem(), "Use was not interrupted");
				h.assertTrue(archer.getHealth() < archer.getMaxHealth() && archer.getDeltaMovement().y > .3,
						"Ground shock missed a grounded archer");
				for (var mob : java.util.List.of(leaping, warded, passive))
					h.assertTrue(mob.getHealth() == mob.getMaxHealth() && mob.getDeltaMovement().y == 0,
							"Shock bypassed a jump, ward or passive target");
				archer.startUsingItem(InteractionHand.MAIN_HAND);
				RiteCasting.tick(level.getServer());
				h.assertTrue(archer.isUsingItem(), "One wave interrupted the same archer twice");
				h.assertTrue(level.getBlockState(ground.south()).is(Blocks.DIRT)
						&& level.getBlockState(ground.south(2)).is(Blocks.DIRT), "Shock excavated terrain");
			});
		} finally {
			shields.remove(warded.getUUID());
			mobs.forEach(mob -> mob.discard());
			finish(p);
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void faultRespectsMasonryAndMendsOnlyVacantCells(GameTestHelper h) {
		var p = caster(h);
		var world = p.level();
		var ground = p.blockPosition().below();
		try {
			for (int z = 1; z <= 7; z++) for (int x = -4; x <= 4; x++)
				world.setBlockAndUpdate(ground.offset(x, 0, z),
						(z == 5 ? Blocks.STONE_BRICKS : Blocks.DIRT).defaultBlockState());
			h.assertTrue(RiteCasting.cast(p, Rite.SUNDERING), "Failed to begin a fault");
			for (int i = 0; i < 10; i++) RiteCasting.tick(world.getServer());
			h.assertTrue(world.getBlockState(ground.south()).isAir(), "No excavation");
			int width = 0;
			for (int x = -4; x <= 4; x++)
				if (world.getBlockState(ground.offset(x, 0, 3)).isAir()) width++;
			h.assertTrue(width >= 3, "Full rank fault did not open both banks");
			h.assertTrue(world.getBlockState(ground.offset(-1, 0, 5)).is(Blocks.STONE_BRICKS)
					&& world.getBlockState(ground.offset(0, 0, 6)).is(Blocks.DIRT), "Fault crossed masonry");
			var intervening = ground.offset(-1, 0, 2);
			h.assertTrue(world.getBlockState(intervening).isAir(), "Second cell was not cut");
			world.setBlockAndUpdate(intervening, Blocks.CHEST.defaultBlockState());
			h.assertTrue(RiteCasting.cast(p, Rite.RECLAIM), "Reclamation failed");
			h.assertTrue(world.getBlockState(ground.south()).is(Blocks.DIRT), "Original soil lost");
			h.assertTrue(world.getBlockState(intervening).is(Blocks.CHEST), "Container overwritten");
			for (int i = 0; i < 12; i++) RiteCasting.tick(world.getServer());
			world.setBlockAndUpdate(intervening, Blocks.AIR.defaultBlockState());
			h.assertFalse(RiteCasting.cast(p, Rite.RECLAIM), "Replayed consumed history");
			RiteCasting.clear(p.getUUID());
			p.setYRot(45);
			world.setBlockAndUpdate(ground.west(), Blocks.DIRT.defaultBlockState());
			world.setBlockAndUpdate(ground.south().west(), Blocks.STONE_BRICKS.defaultBlockState());
			h.assertTrue(RiteCasting.cast(p, Rite.SUNDERING), "Diagonal excavation was not charged");
			RiteCasting.tick(world.getServer());
			h.assertTrue(world.getBlockState(ground.south().west()).is(Blocks.STONE_BRICKS),
					"Diagonal excavation breached masonry");
		} finally { finish(p); }
		h.succeed();
	}

	@GameTest(padding = 48)
	public void bellRepairsWithoutChangingOwnershipAndProtectsVillagers(GameTestHelper h) {
		var p = caster(h);
		var level = p.level();
		var bell = p.blockPosition().south(5).above();
		var shields = MagicShieldManager.global();
		var villager = h.spawn(EntityTypes.VILLAGER, new BlockPos(2, 3, 2));
		try {
			h.assertFalse(RiteCasting.cast(p, Rite.REFUGE), "Accepted an empty sky");
			level.setBlockAndUpdate(bell.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(bell, Blocks.BELL.defaultBlockState());
			villager.setPos(Vec3.atCenterOf(bell.east(2)));
			var donor = java.util.UUID.randomUUID();
			shields.raise(p.getUUID(), donor, 20, Long.MAX_VALUE, false, false);
			int tick = level.getServer().getTickCount();
			shields.absorb(p.getUUID(), 12, tick);
			h.assertTrue(RiteCasting.cast(p, Rite.REFUGE), "Bell refused");
			var after = shields.snapshot(p.getUUID(), tick).orElseThrow();
			h.assertTrue(after.sourceOwner().equals(donor) && after.integrity() > 8 && after.maximum() == 20,
					"Bell changed ownership or capacity");
			h.assertTrue(shields.active(villager.getUUID(), tick), "Villager unprotected");
			h.assertTrue(new LightningStrikeAbility().activate(p, PlayerPowers.get(p)), "Bell recharge failed");
			h.assertTrue(RiteCasting.cast(p, Rite.REFUGE), "Dismissal failed");
		} finally {
			shields.remove(villager.getUUID());
			villager.discard();
			finish(p);
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void magnetTurnsArrowsAndSilenceEndsWithItsAnchor(GameTestHelper h) {
		var p = caster(h);
		var level = p.level();
		var site = p.blockPosition().south(10).above();
		var arrow = h.spawn(EntityTypes.ARROW, new BlockPos(1, 2, 1));
		var mob = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 3, 2));
		try {
			arrow.setPos(Vec3.atCenterOf(site.west(4)));
			arrow.setDeltaMovement(0, 0, 1);
			level.setBlockAndUpdate(site, Blocks.LODESTONE.defaultBlockState());
			var held = LastBellGameTests.pausedArrow(h, mob, Vec3.atCenterOf(site.west(3)));
			var flight = held.getDeltaMovement();
			h.assertTrue(RiteCasting.cast(p, Rite.LODESTONE) && arrow.getDeltaMovement().x > .9, "Arrow missed the magnet");
			h.assertTrue(held.getDeltaMovement().equals(flight), "Lodestone redirected a suspended arrow");
			h.assertTrue(RiteCasting.cast(p, Rite.LODESTONE), "Failed to release magnet");
			mob.setPos(Vec3.atCenterOf(site.north(7)));
			mob.setOnGround(true);
			h.assertTrue(RiteCasting.cast(p, Rite.TREMOR), "No tremor detected");
			level.setBlockAndUpdate(site, Blocks.AMETHYST_BLOCK.defaultBlockState());
			h.assertTrue(RiteCasting.cast(p, Rite.SILENCE) && EarthRites.silenced(mob), "Amethyst reach unchanged");
			level.setBlockAndUpdate(site, Blocks.AIR.defaultBlockState());
			h.assertFalse(EarthRites.silenced(mob), "Phantom anchor");
		} finally {
			arrow.discard();
			mob.discard();
			finish(p);
		}
		h.succeed();
	}
}
