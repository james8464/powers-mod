package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.abilities.ControlResistance;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.BrittleArmorManager;
import com.powers.power.abilities.EnergyBeamAbility;
import com.powers.power.abilities.FlightAbility;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.IceManipulationAbility;
import com.powers.power.state.MagicShieldManager;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Optional Fabric server suite. Requires the pinned external mods in docs/quality/external-combat.md. */
public final class ExternalCombatGameTests {
	private static ServerPlayer pilot(GameTestHelper h, int x) {
		var p = RiteTestPilot.survival(h);
		p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(x, 3, 1))), 0, 0);
		p.setNoGravity(true);
		var data = PlayerPowers.get(p);
		data.setSlots(p, List.of("powers:ice_manipulation", "powers:energy_beam", "powers:forcefield"));
		data.forceRestoreEnergy();
		h.runBeforeTestEnd(() -> {
			EnergyBeamAbility.clear(p.getUUID());
			ForcefieldAbility.clear(p.getUUID());
		});
		return p;
	}

	private static void cast(GameTestHelper h, ServerPlayer p, Ability ability) {
		var result = AbilityActivationService.activate(p, ability, ability.id().toString());
		h.assertTrue(result == AbilityActivationService.Result.ACTIVATED, ability.id() + " returned " + result);
	}

	private static Mob mob(GameTestHelper h, String id, int x, int z) {
		var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)).orElseThrow();
		var mob = (Mob) h.spawn(type, new BlockPos(x, 3, z));
		mob.setNoGravity(true);
		mob.setNoAi(true);
		h.runBeforeTestEnd(() -> {
			BrittleArmorManager.clear(mob);
			mob.discard();
		});
		return mob;
	}

	private static void command(ServerPlayer p, String command) {
		var server = p.level().getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withEntity(p)
				.withPosition(p.position()).withRotation(p.getRotationVector()), command);
	}

	private static float integrity(ServerPlayer p) {
		return MagicShieldManager.global().snapshot(p.getUUID(), p.level().getServer().getTickCount())
				.orElseThrow().integrity();
	}

	private static Projectile shard(GameTestHelper h, Mob boss, int x) {
		var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse("iceologermod:ice_shard")).orElseThrow();
		var shot = (Projectile) h.spawn(type, new BlockPos(x, 4, 6));
		shot.setOwner(boss);
		shot.setDeltaMovement(0, 0, -1);
		return shot;
	}

	@GameTest(maxTicks = 40, padding = 16)
	public void crystalSightRecognisesExternalPursuit(GameTestHelper h) {
		var p = pilot(h, 3);
		var subject = mob(h, "iceologermod:frost_emperor", 3, 7);
		com.powers.power.crystals.CrystalSightChecks.verify(h, p, subject);
		h.succeed();
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void simultaneousShardVolleysChargeEachOwnerOnce(GameTestHelper h) {
		for (int x : List.of(1, 3, 5, 7)) {
			var victim = pilot(h, x);
			var boss = mob(h, "iceologermod:frost_emperor", x, 7);
			ForcefieldAbility.raiseSpellWard(h.getLevel(), victim, 500);
			for (int wave = 0; wave < 3; wave++) {
				h.runAfterDelay(1 + 9 * wave, () -> {
					for (int i = 0; i < 32; i++) shard(h, boss, x);
				});
				int remaining = 500 - 5 * 32 * (wave + 1);
				h.runAfterDelay(9 + 9 * wave, () -> {
					h.assertTrue(integrity(victim) == remaining, "Overlapping wards charged another player or missed shots");
					h.assertTrue(victim.getHealth() == 20 && victim.getTicksFrozen() == 0, "Volley leaked");
				});
			}
		}
		h.runAfterDelay(28, h::succeed);
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void reflectiveWardReturnsShardToEmperor(GameTestHelper h) {
		var p = pilot(h, 3);
		var boss = mob(h, "iceologermod:frost_emperor", 3, 7);
		float before = boss.getHealth();
		MagicShieldManager.global().raise(p.getUUID(), 40, Long.MAX_VALUE, true);
		var shot = shard(h, boss, 3);
		h.runAfterDelay(7, () -> {
			h.assertTrue(!shot.isRemoved() && shot.getOwner() == p && shot.getDeltaMovement().z > 0, "Reflected shard lost its new owner or velocity");
			h.assertTrue(integrity(p) == 35 && p.getTicksFrozen() == 0, "Reflected shard leaked or charged twice");
		});
		h.runAfterDelay(15, () -> {
			h.assertTrue(shot.isRemoved() && boss.getHealth() < before, "Shard never struck its sender");
			h.succeed();
		});
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void emperorMeleeVersusWard(GameTestHelper h) {
		var p = pilot(h, 3);
		var boss = mob(h, "iceologermod:frost_emperor", 3, 2);
		cast(h, p, new ForcefieldAbility());
		float before = integrity(p);
		boss.doHurtTarget(h.getLevel(), p);
		h.assertTrue(p.getHealth() == 20 && p.getTicksFrozen() == 0 && integrity(p) < before, "Ward did not absorb emperor melee");
		ForcefieldAbility.clear(p.getUUID());
		boss.doHurtTarget(h.getLevel(), p);
		h.assertTrue(p.getHealth() < 20 && p.getTicksFrozen() > 0, "Unshielded control missed");
		h.succeed();
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void emperorShardsVersusWard(GameTestHelper h) {
		var p = pilot(h, 3);
		var control = pilot(h, 6);
		cast(h, p, new ForcefieldAbility());
		float before = integrity(p);
		for (var target : List.of(p, control)) {
			int x = target == p ? 3 : 6;
			var boss = mob(h, "iceologermod:frost_emperor", x, 7);
			shard(h, boss, x);
		}
		h.runAfterDelay(8, () -> {
			h.assertTrue(control.getHealth() < 20 && control.getTicksFrozen() > 0, "Unshielded shard control missed");
			h.assertTrue(p.getHealth() == 20 && integrity(p) == before - 5, "Shard must drain a ward exactly once");
			h.assertTrue(p.getTicksFrozen() == 0, "Ward leaked " + p.getTicksFrozen() + " frozen ticks");
			h.succeed();
		});
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void finalShardBreaksWardAndNextOneFreezes(GameTestHelper h) {
		var p = pilot(h, 3);
		var boss = mob(h, "iceologermod:frost_emperor", 3, 7);
		ForcefieldAbility.raiseSpellWard(h.getLevel(), p, 15);
		for (int i = 0; i < 3; i++) shard(h, boss, 3);
		h.runAfterDelay(8, () -> {
			h.assertTrue(ForcefieldAbility.wardOwner(p, p.level().getServer().getTickCount()) == null, "Ward survived exact depletion");
			h.assertTrue(p.getHealth() == 20 && p.getTicksFrozen() == 0, "Shattering blow leaked");
			shard(h, boss, 3);
		});
		h.runAfterDelay(16, () -> {
			h.assertTrue(p.getHealth() < 20 && p.getTicksFrozen() > 0, "Broken ward still intercepted");
			h.succeed();
		});
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void externalBossesTakeFrostAndBeam(GameTestHelper h) {
		List<String> ids = List.of("iceologermod:frost_emperor", "iceage:iceologer", "mutantmonsters:mutant_zombie",
				"mutantmonsters:mutant_skeleton", "mutantmonsters:mutant_creeper");
		for (int i = 0; i < ids.size(); i++) {
			int x = 1 + 5 * i;
			var player = pilot(h, x);
			String id = ids.get(i);
			var boss = mob(h, id, x, 6);
			h.assertTrue(ControlResistance.outcome(boss) == ControlResistance.Outcome.RESISTED,
					id + " should resist hard control");
			float before = boss.getHealth();
			cast(h, player, new IceManipulationAbility());
			float after = boss.getHealth();
			h.assertTrue(after < before, id + " took no frost damage");
			boss.setInvulnerableTime(0);
			boss.damageCooldownTime = 0;
			boss.setDeltaMovement(Vec3.ZERO);
			cast(h, player, new EnergyBeamAbility());
			h.runAfterDelay(13, () -> h.assertTrue(boss.getHealth() < after, id + " took no beam damage"));
		}
		h.runAfterDelay(14, h::succeed);
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void nativeIceboundAttackVersusWard(GameTestHelper h) throws ReflectiveOperationException {
		var summon = Class.forName("com.teri.iceage.entity.IceChunk")
				.getMethod("summonAbove", Level.class, LivingEntity.class, LivingEntity.class);
		var p = pilot(h, 3);
		var control = pilot(h, 6);
		cast(h, p, new ForcefieldAbility());
		float before = integrity(p);
		var boss = mob(h, "iceage:iceologer", 5, 6);
		for (var target : List.of(p, control)) {
			target.setPos(target.position().add(0, 10, 0));
			h.setBlock(target == p ? new BlockPos(3, 12, 1) : new BlockPos(6, 12, 1), Blocks.STONE);
			h.assertTrue((boolean) summon.invoke(null, h.getLevel(), boss, target), "Icebound attack refused");
		}
		h.runAfterDelay(37, () -> {
			h.assertTrue(control.getHealth() < 20, "Icebound control missed");
			h.assertTrue(p.getHealth() == 20 && integrity(p) < before, "Icebound attack escaped ward");
			h.assertFalse(p.hasEffect(MobEffects.FREEZING), "Icebound effect escaped ward");
			h.succeed();
		});
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void elementalSwordsWhileShielded(GameTestHelper h) {
		var swords = List.of("fire", "water", "earth", "air", "fusion");
		var effects = List.of(MobEffects.FIRE_RESISTANCE, MobEffects.WATER_BREATHING,
				MobEffects.STRENGTH, MobEffects.SLOW_FALLING, MobEffects.REGENERATION);
		for (int i = 0; i < swords.size(); i++) {
			var p = pilot(h, 2 + i);
			cast(h, p, new ForcefieldAbility());
			var id = Identifier.fromNamespaceAndPath("elementalswords", swords.get(i) + "_sword");
			var sword = new ItemStack(BuiltInRegistries.ITEM.getOptional(id).orElseThrow());
			p.setItemInHand(InteractionHand.MAIN_HAND, sword);
			sword.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
			h.assertTrue(p.hasEffect(effects.get(i)), id + " refused use with a ward");
			ForcefieldAbility.clear(p.getUUID());
			h.assertTrue(p.hasEffect(effects.get(i)), "Ward cleanup removed buff from " + id);
		}
		h.succeed();
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void svmDamageTypesPayIntegrity(GameTestHelper h) {
		var caster = pilot(h, 2);
		var target = pilot(h, 5);
		var types = List.of("bypass_cooldown", "exact", "fire", "mob_aggro", "no_cooldown", "no_cooldown_projectile");
		ForcefieldAbility.raiseSpellWard(h.getLevel(), target, 60);
		for (String name : types) {
			float before = integrity(target);
			command(target, "damage @s 4 svm_ep:" + name + " by " + caster.getUUID());
			h.assertTrue(integrity(target) == before - 4 && target.getHealth() == 20, "Damage accounting mismatch for " + name);
		}
		h.succeed();
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void svmFireAndFrostCoexist(GameTestHelper h) {
		var p = pilot(h, 3);
		command(p, "function svm_ep:power/fire/obtain");
		command(p, "scoreboard players set @s svm_ep.mana 100");
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RAW_IRON));
		command(p, "function svm_ep:power/fire/ability/use/1");
		h.assertTrue(p.getMainHandItem().is(Items.IRON_INGOT), "SVM fire did not smelt raw iron");
		var boss = mob(h, "iceage:iceologer", 3, 6);
		float before = boss.getHealth();
		cast(h, p, new IceManipulationAbility());
		h.assertTrue(boss.getHealth() < before && p.entityTags().contains("svm_ep.fire_user"), "Frost lost SVM state or missed boss");
		h.succeed();
	}

	@GameTest(padding = 18, maxTicks = 100)
	public void newExternalGrantsSurviveMovementShutdown(GameTestHelper h) {
		ExternalMovementChecks.run(h, pilot(h, 3), ExternalCombatGameTests::command);
	}

	@GameTest(padding = 18, maxTicks = 80)
	public void everlastingFlightSurvivesPowerToggle(GameTestHelper h) {
		var p = pilot(h, 3);
		command(p, "everlastingabilities abilities add @s everlastingabilities:special/flight 1");
		h.runAfterDelay(26, () -> {
			h.assertTrue(p.getAbilities().mayfly, "External flight never granted");
			var flight = new FlightAbility();
			flight.activateToggleOn(p, PlayerPowers.get(p));
			flight.activateToggleOff(p, PlayerPowers.get(p));
			h.assertTrue(p.getAbilities().mayfly, "Flight toggle revoked the external grant");
			h.succeed();
		});
	}
}
