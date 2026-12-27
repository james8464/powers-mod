package com.powers.gametest;

import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.AbilityActivationService;
import com.powers.power.PowerTargeting;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Blocks;

/** Real sword casts with daylight between the target and the terrain. */
public final class SkyImpactGameTests {
	@SuppressWarnings("removal")
	private static ServerPlayer caster(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		var origin = helper.absolutePos(new BlockPos(2, 64, 2));
		player.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
		player.setNoGravity(true);
		player.setYRot(0);
		player.setXRot(0);
		return player;
	}

	private static void cast(GameTestHelper helper, ServerPlayer player, String action) {
		boolean light = action.equals("starfall");
		ArtifactAlignment alignment = light ? ArtifactAlignment.LIGHT : ArtifactAlignment.DARKNESS;
		if (light) {
			PlayerPowers.get(player).setSkillLevel(player, 10);
		} else {
			player.addTag(SkillSystem.DARKNESS_TAG);
			PlayerPowers.get(player).setDarknessLevel(player, 10);
		}
		player.setItemInHand(InteractionHand.MAIN_HAND,
				PowersWeapons.weapon(light ? "heavenly_partisan" : "lycanbane").getDefaultInstance());
		helper.assertTrue(ArtifactWeaponManager.select(player, alignment,
				"innate/" + action, -1), "Sword rejected " + action);
		helper.assertTrue(ArtifactWeaponManager.activateSelected(player, alignment)
				== AbilityActivationService.Result.ACTIVATED, "Could not cast " + action);
	}

	@GameTest(maxTicks = 40)
	public void airborneWitherReceivesVanillaBoltAtBodyHeight(GameTestHelper helper) {
		airStrike(helper, "lightning_strike", 8);
	}

	@GameTest(maxTicks = 40)
	public void starfallOpensOnFlyingTarget(GameTestHelper helper) {
		airStrike(helper, "starfall", 20);
	}

	private static void airStrike(GameTestHelper helper, String power, int delay) {
		ServerPlayer player = caster(helper);
		helper.setBlock(new BlockPos(2, 48, 6), Blocks.STONE);
		var boss = helper.spawn(EntityTypes.WITHER, new BlockPos(2, 64, 6));
		boss.setNoAi(true);
		boss.setNoGravity(true);
		helper.assertTrue(PowerTargeting.findLivingTarget(player, 16) == boss, "Ray missed Wither");
		float health = boss.getHealth();
		cast(helper, player, power);
		var bolts = new java.util.HashSet<java.util.UUID>();
		for (int i = delay - 1; i <= delay + 3; i++) {
			helper.runAfterDelay(i, () -> helper.getLevel().getEntitiesOfClass(
					LightningBolt.class, boss.getBoundingBox().inflate(1.0), bolt -> !bolt.isSilent())
					.forEach(bolt -> bolts.add(bolt.getUUID())));
		}
		helper.runAfterDelay(delay + 4, () -> {
			helper.assertTrue(bolts.size() == 1, "Expected one visible bolt at Wither height, saw " + bolts.size());
			helper.assertTrue(boss.getHealth() < health, "Air strike never damaged Wither");
			helper.succeed();
		});
	}

	@GameTest
	public void sideHeadIsPickableUnlessObstructed(GameTestHelper helper) {
		var player = caster(helper);
		var boss = helper.spawn(EntityTypes.WITHER, new BlockPos(2, 64, 6));
		boss.setNoAi(true);
		boss.yBodyRot = 0;
		player.setPos(boss.getX() + 1.3, boss.getY() + 2.2 - player.getEyeHeight(), player.getZ());
		helper.assertTrue(PowerTargeting.findLivingTarget(player, 16) == boss, "Missed exposed side head");
		helper.setBlock(new BlockPos(3, 66, 4), Blocks.STONE);
		helper.assertTrue(PowerTargeting.findLivingTarget(player, 16) == null, "Head picked through cover");
		helper.succeed();
	}

	@GameTest(maxTicks = 45)
	public void unchargedFireballBitesIntoWallAndRespectsBedrock(GameTestHelper helper) {
		var player = caster(helper);
		var hit = new BlockPos(2, 65, 8);
		for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++)
			helper.setBlock(hit.offset(x,y,0), Blocks.STONE);
		helper.setBlock(hit.east(), Blocks.BEDROCK);
		helper.setBlock(hit.west(), Blocks.BARREL);
		var sheltered = helper.spawn(EntityTypes.PIG, hit.below().south());
		var exposed = helper.spawn(EntityTypes.PIG, hit.below().north().east());
		for (var pig : java.util.List.of(sheltered, exposed)) {
			pig.setNoAi(true);
			pig.setNoGravity(true);
		}
		cast(helper, player, "fireball");
		helper.runAfterDelay(24, () -> {
			helper.assertTrue(sheltered.getHealth() == sheltered.getMaxHealth() && !sheltered.isOnFire(),
					"Splash leaked through the wall before excavation");
			helper.assertTrue(exposed.getHealth() < exposed.getMaxHealth(), "Impact skipped the exposed side");
			helper.assertTrue(helper.getBlockState(hit).isAir(), "Ordinary fireball left the wall intact");
			helper.assertTrue(helper.getBlockState(hit.east()).is(Blocks.BEDROCK), "Destroyed bedrock");
			helper.assertTrue(helper.getBlockState(hit.west()).is(Blocks.BARREL), "Destroyed barrel");
			helper.assertTrue(helper.getBlockState(hit.offset(2, 2, 0)).is(Blocks.STONE), "Oversized crater");
			helper.succeed();
		});
	}
}
