package com.powers.gametest;

import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.DarknessConversion;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.artifact.ConversionRiteAbility;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import static com.powers.item.artifact.ArtifactAlignment.DARKNESS;
import static com.powers.item.artifact.ArtifactAlignment.LIGHT;

/** Two Survival players using the real catalogue selection, payment and hit detection paths. */
public final class ConversionRiteGameTests {
	private record Pair(ServerPlayer wielder, ServerPlayer target, ArtifactAlignment blade) {
		boolean strike() {
			return ArtifactWeaponManager.activateSelected(wielder, blade) == AbilityActivationService.Result.ACTIVATED;
		}

		boolean aligned() {
			return SkillSystem.hasDarknessTag(target) == (blade == DARKNESS);
		}
	}

	private static Pair setup(GameTestHelper h, ArtifactAlignment blade, int rank) {
		ServerPlayer wielder = RiteTestPilot.survival(h);
		ServerPlayer target = RiteTestPilot.survival(h);
		for (int z = 0; z <= 8; z++) for (int x = 0; x < 7; x++) h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		for (var p : new ServerPlayer[]{wielder, target}) {
			var pos = h.absolutePos(new BlockPos(3, 1, p == wielder ? 1 : 6));
			p.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
			p.setNoGravity(true);
		}
		boolean dark = blade == DARKNESS;
		var player = dark ? wielder : target;
		player.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(player).setDarknessLevel(player, dark ? rank : 8);
		if (!dark) PlayerPowers.get(wielder).setSkillLevel(wielder, rank);
		PlayerPowers.get(wielder).forceRestoreEnergy();
		wielder.setItemInHand(InteractionHand.MAIN_HAND,
				PowersWeapons.weapon(dark ? "lycanbane" : "heavenly_partisan").getDefaultInstance());
		boolean picked = ArtifactWeaponManager.select(wielder, blade,
				dark ? "unique/darkness_infusion" : "dominion/purification", -1);
		h.assertTrue(picked == (rank >= 8), "Wrong eligibility for " + blade + " at rank " + rank);
		h.runBeforeTestEnd(() -> {
			ConversionRiteAbility.forget(wielder.getUUID());
			ForcefieldAbility.clear(target.getUUID());
		});
		return new Pair(wielder, target, blade);
	}

	private static void complete(GameTestHelper h, Pair pair, int delay) {
		var target = pair.target();
		float hp = target.getHealth();
		for (int n = 1; n <= 30; n++) {
			int count = n;
			h.runAfterDelay(delay + n * 8L, () -> {
				if (count == 10) target.setYRot(90);
				int balance = PlayerPowers.get(pair.wielder()).energy();
				h.assertTrue(!pair.aligned(), "Changed allegiance early at " + count);
				if (!pair.strike()) {
					var p = pair.wielder();
					h.fail("Bolt " + count + " refused at rank " + SkillSystem.effectiveLevel(p)
							+ " with " + balance + " energy, sighted="
							+ (com.powers.power.PowerTargeting.findLivingTarget(p, 24) == target)
							+ " blade=" + p.getMainHandItem() + " selected="
							+ ArtifactWeaponManager.selected(p, pair.blade()).definition().key()
							+ " reason=" + com.powers.knowledge.MagicAttemptJournal.global().latestGlobalFailure());
				}
				h.assertTrue(PlayerPowers.get(pair.wielder()).energy() < balance, "No payment for " + count);
				h.assertTrue(!target.isOnFire() && target.getHealth() >= hp, "Lightning hurt the subject");
				h.assertTrue(pair.aligned() == (count == 30), "Wrong allegiance after bolt " + count);
				if (count == 30) {
					int earned = pair.blade() == DARKNESS ? 1 : 8;
					h.assertTrue(PlayerPowers.get(target).darknessLevel() == earned, "Wrong stored rank");
					h.assertTrue(SkillSystem.effectiveLevel(target) == (pair.blade() == DARKNESS ? 1 : 0),
							"Wrong active rank");
					h.succeed();
				}
			});
		}
	}

	@GameTest(maxTicks = 280)
	public void thirtyInfusionBoltsLeaveTheSubjectAlive(GameTestHelper h) {
		complete(h, setup(h, DARKNESS, 8), 0);
	}

	@GameTest(maxTicks = 280)
	public void thirtyPartisanBoltsCleanseAndPreserveEarnedRanks(GameTestHelper h) {
		complete(h, setup(h, LIGHT, 8), 0);
	}

	@GameTest(maxTicks = 280)
	public void movementBetweenBoltsResetsProgress(GameTestHelper h) {
		var pair = setup(h, DARKNESS, 10);
		var target = pair.target();
		var anchor = target.position();
		h.assertTrue(pair.strike() && !pair.strike(), "Same-tick duplicate was counted");
		h.runAfterDelay(2, () -> target.setPos(anchor.add(0.4, 0, 0)));
		h.runAfterDelay(4, () -> target.setPos(anchor));
		complete(h, pair, 6);
	}

	@GameTest(maxTicks = 280)
	public void wardGroundingResetsProgress(GameTestHelper h) {
		var pair = setup(h, DARKNESS, 8);
		var target = pair.target();
		h.assertTrue(pair.strike(), "Missing initial charge");
		h.runAfterDelay(6, () -> ForcefieldAbility.raiseSpellWard(h.getLevel(), target, 1));
		h.runAfterDelay(11, () -> {
			h.assertTrue(pair.strike(), "Grounded strike did not resolve");
			h.assertTrue(ForcefieldAbility.wardOwner(target, h.getLevel().getServer().getTickCount()) == null,
					"Ward did not take the strike");
		});
		complete(h, pair, 13);
	}

	@GameTest(maxTicks = 280)
	public void regainingTheShadowSwordNullifiesAnActivePurification(GameTestHelper h) {
		var pair = setup(h, LIGHT, 9);
		var target = pair.target();
		h.assertTrue(pair.strike(), "Unarmed Shadow prevented purification");
		h.runAfterDelay(7, () -> {
			target.setItemInHand(InteractionHand.OFF_HAND, PowersWeapons.weapon("lycanbane").getDefaultInstance());
			int balance = PlayerPowers.get(pair.wielder()).energy();
			h.assertFalse(pair.strike(), "Shadow failed to nullify");
			h.assertTrue(PlayerPowers.get(pair.wielder()).energy() == balance, "Blocked attempt was charged");
			target.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		});
		complete(h, pair, 10);
	}

	@GameTest
	public void wrongRankClaimsAndWallsCannotConvert(GameTestHelper h) {
		var pair = setup(h, DARKNESS, 7);
		var caster = pair.wielder();
		var data = PlayerPowers.get(caster);
		data.setDarknessLevel(caster, 8);
		h.assertTrue(ArtifactWeaponManager.select(caster, DARKNESS, "unique/darkness_infusion", -1), "Rank 8 still locked");
		data.setDarknessLevel(caster, 7);
		h.assertFalse(pair.strike(), "Stale rank-eight selection allowed a cast");
		data.setDarknessLevel(caster, 8);
		int balance = data.energy();
		String claim = "infusion-" + caster.getUUID();
		PowerProtectionAdapters.register(claim, 100, q -> q.action() != ProtectionAction.DAMAGE);
		try {
			h.assertFalse(pair.strike(), "Rite ignored the target's claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
		h.assertFalse(pair.strike(), "Rite passed through a wall");
		h.assertTrue(data.energy() == balance && !pair.aligned(), "Failed casts spent energy or converted");
		h.succeed();
	}

	@GameTest
	public void cleansingIsReversibleAndDoesNotEraseProgress(GameTestHelper h) {
		var pair = setup(h, LIGHT, 7);
		var player = pair.target();
		var data = PlayerPowers.get(player);
		data.setSkillLevel(player, 4);
		h.assertTrue(DarknessConversion.purify(player) && !DarknessConversion.purify(player), "Purification repeated");
		h.assertTrue(SkillSystem.effectiveLevel(player) == 4, "Lost earned Light rank");
		h.assertTrue(DarknessConversion.infect(player) && !DarknessConversion.infect(player), "Infection repeated");
		h.assertTrue(SkillSystem.effectiveLevel(player) == 8, "Lost earned Darkness rank");
		h.succeed();
	}
}
