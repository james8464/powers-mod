package com.powers.gametest;

import com.powers.PowersEntities;
import com.powers.boss.BossReactionManager;
import com.powers.boss.BossReactionRules;
import com.powers.boss.BossReactionTarget;
import com.powers.item.artifact.ArtifactActionCatalogue;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.SkillSystem;
import com.powers.power.AmethystDampening;
import com.powers.power.ConcordCastManager;
import com.powers.power.PowerRegistry;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.crystals.CrystalAbilityCatalog;
import com.powers.spell.SpellRegistry;
import com.powers.testing.BossActionResponseMatrix;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;

/** Live boss reaction, paired casting and registered player-action checks. */
public final class BossActionResponseMatrixGameTests {
	@GameTest(maxTicks = 20)
	public void everyPlayerActionHasALiveBossResponseContract(GameTestHelper helper) {
		PowerRegistry.initialize();
		var vessel = helper.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(2, 1, 2));
		var light = helper.spawn(PowersEntities.LIGHT_HERALD, new BlockPos(5, 1, 2));
		var dark = helper.spawn(PowersEntities.DARK_HERALD, new BlockPos(8, 1, 2));
		var matrix = BossActionResponseMatrix.generated();
		helper.assertTrue(vessel.isPersistenceRequired() && light.isPersistenceRequired()
				&& dark.isPersistenceRequired(), "Boss response matrix lacks a live persistent host");
		long actionCount = PowerRegistry.getAll().size()
				+ SpellRegistry.defaults().definitions().stream().mapToLong(book -> book.spells().size()).sum()
				+ CrystalAbilityCatalog.defaults().values().stream().flatMap(java.util.List::stream).distinct().count()
				+ ArtifactActionCatalogue.all().size();
		helper.assertTrue(matrix.size() == actionCount
				* BossActionResponseMatrix.Boss.values().length,
				"Generated boss response matrix omitted a player action");
		helper.assertTrue(matrix.stream().noneMatch(entry -> entry.response()
				== BossActionResponseMatrix.Response.UNCLASSIFIED),
				"Generated boss response matrix contains an unclassified action");
		helper.succeed();
	}

	@GameTest(maxTicks = 30, padding = 48)
	public void bossReactionsRespectRangeCrowdsAndSharedRecovery(GameTestHelper helper) {
		var level = helper.getLevel();
		var caster = RiteTestPilot.survival(helper);
		var origin = net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 3, 2)));
		caster.setPos(origin);
		var spot = new BlockPos(2, 27, 2);
		var bosses = List.<Mob>of(helper.spawn(PowersEntities.FIRST_VESSEL, spot),
				helper.spawn(PowersEntities.LIGHT_HERALD, spot), helper.spawn(PowersEntities.DARK_HERALD, spot));
		long now = level.getServer().getTickCount();
		for (Mob boss : bosses) {
			boss.setNoAi(true);
			boss.setPos(origin.add(0, 24.01, 0));
		}
		helper.assertTrue(BossReactionManager.onArtifactActivated(caster, ArtifactAlignment.DARKNESS) == 0,
				"A boss outside the 24-block radius reacted through the edge of its hitbox");
		for (Mob boss : bosses) boss.setPos(origin.add(4, 23.9, 0));
		helper.assertTrue(BossReactionManager.onArtifactActivated(caster, ArtifactAlignment.LIGHT) == 0,
				"A corner of the broad-phase box counted as inside the artifact radius");
		// A crowd between caster and bosses must not exhaust the boss search.
		for (int i = 0; i < BossReactionRules.MAX_BOSS_CANDIDATES + 2; i++) {
			helper.spawn(EntityTypes.PIG, new BlockPos(2, 5, 2)).setNoAi(true);
		}
		for (Mob boss : bosses) boss.setPos(origin.add(0, 24, 0));
		for (boolean dark : List.of(false, true)) {
			var blade = dark ? ArtifactAlignment.DARKNESS : ArtifactAlignment.LIGHT;
			for (Mob boss : bosses) {
				((BossReactionTarget) boss).markBossReaction(now - 60);
				boss.removeAllEffects();
			}
			helper.assertTrue(BossReactionManager.onArtifactActivated(caster, blade) == 2,
					"An eligible boss at exact range was missed in a crowd for " + blade);
			for (Mob boss : bosses) {
				var state = (BossReactionTarget) boss;
				boolean vessel = boss.getType() == PowersEntities.FIRST_VESSEL;
				boolean opposed = vessel || (boss.getType() == PowersEntities.LIGHT_HERALD) == dark;
				helper.assertTrue(boss.hasEffect(MobEffects.GLOWING) == opposed
						&& boss.hasEffect(MobEffects.SLOWNESS) == opposed
						&& boss.hasEffect(MobEffects.WEAKNESS) == opposed, "Wrong reaction for " + boss.getType());
				if (opposed) {
					helper.assertTrue(boss.getEffect(MobEffects.WEAKNESS).getDuration() == (vessel ? 160 : 100),
							"Wrong vulnerability duration");
				}
				state.markBossReaction(now - 59);
				helper.assertFalse(BossReactionManager.onConcordImpact(level, boss, dark),
						"Concord bypassed the artifact recovery window");
				state.markBossReaction(now - 60);
				helper.assertTrue(BossReactionManager.onConcordImpact(level, boss, dark) == opposed,
						"Wrong Concord reaction at the end of recovery");
			}
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 30)
	public void concordRechecksTheFirstCasterBeforePayingEitherPartner(GameTestHelper helper) {
		var first = RiteTestPilot.survival(helper);
		var second = RiteTestPilot.survival(helper);
		var origin = net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 2, 2)));
		first.setPos(origin);
		second.setPos(origin.add(0, 12, 0));
		var ability = new ForcefieldAbility();
		try {
			for (String change : List.of("amethyst", "spectator", "faction", "range")) {
				ConcordCastManager.clear();
				helper.assertFalse(ConcordCastManager.record(first, ability), "First cast triggered a solo Concord");
				switch (change) {
					case "amethyst" -> first.getInventory().setItem(10, new ItemStack(Items.AMETHYST_SHARD));
					case "spectator" -> first.setGameMode(GameType.SPECTATOR);
					case "faction" -> first.addTag(SkillSystem.DARKNESS_TAG);
					case "range" -> second.setPos(origin.add(0, 12.01, 0));
				}
				helper.assertFalse(ConcordCastManager.record(second, ability),
						"Stale partner triggered a Concord after " + change);
				helper.assertTrue(!first.hasEffect(MobEffects.ABSORPTION) && !second.hasEffect(MobEffects.ABSORPTION)
						&& ConcordCastManager.diagnostics().coolingPairs() == 0, "Failed Concord paid a bonus or started recovery");
				first.getInventory().setItem(10, ItemStack.EMPTY);
				AmethystDampening.update(first);
				first.removeTag(SkillSystem.DARKNESS_TAG);
				first.setGameMode(GameType.SURVIVAL);
				second.setPos(origin.add(0, 12, 0));
			}
			ConcordCastManager.clear();
			ConcordCastManager.record(first, ability);
			helper.assertTrue(ConcordCastManager.record(second, ability), "Exactly 12 blocks should work");
			helper.assertFalse(ConcordCastManager.record(first, ability)
					|| ConcordCastManager.record(second, ability), "Recovery allowed a second Concord");
		} finally {
			ConcordCastManager.clear();
		}
		helper.succeed();
	}
}
