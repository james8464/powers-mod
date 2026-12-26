package com.powers.gametest;

import com.powers.player.PlayerPowers;
import com.powers.power.rites.OrbitArts;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.ConsentKind;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;

final class HorizonGravityChecks {
	private HorizonGravityChecks() {}

	static void verify(GameTestHelper helper, ServerPlayer caster, ServerPlayer peer) {
		var level = caster.level();
		var server = level.getServer();
		var rules = level.getGameRules();
		boolean pvp = rules.get(GameRules.PVP);
		var shield = MagicShieldManager.global();
		var crowd = new ArrayList<Mob>();
		var focus = caster.position().add(0, 0, 8);
		try {
			rules.set(GameRules.PVP, true, server);
			PlayerPowers.get(caster).setConsent(ConsentKind.TELEPORT, false);
			PlayerPowers.get(peer).setConsent(ConsentKind.TELEPORT, false);
			helper.assertTrue(OrbitArts.castAt(caster, focus, true), "Gravity test well failed");
			// Fill more than the entire impulse budget with closer, eligible mobs.
			for (int i = 0; i < 22; i++) {
				var mob = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 3, 3));
				crowd.add(mob);
				mob.setNoAi(true);
				mob.snapTo(focus.add(0, 0, i == 0 ? 0 : -1), 0, 0);
				mob.setDeltaMovement(Vec3.ZERO);
			}
			var named = crowd.getFirst();
			named.setCustomName(Component.literal("Stoneguard"));
			named.getAttribute(Attributes.MAX_HEALTH).setBaseValue(150);
			pulse(caster, peer);
			helper.assertTrue(pulled(caster), "Survival caster needed consent to feel their own well");
			helper.assertTrue(named.getDeltaMovement().y > 0, "Name or high health granted boss immunity");
			helper.assertTrue(peer.getDeltaMovement().equals(Vec3.ZERO), "Well ignored denied consent");

			PlayerPowers.get(peer).setConsent(ConsentKind.TELEPORT, true);
			shield.raise(caster.getUUID(), 100, Long.MAX_VALUE);
			pulse(caster, peer);
			helper.assertTrue(pulled(peer), "Crowd blocked the consenting player's velocity update");
			helper.assertTrue(caster.getDeltaMovement().equals(Vec3.ZERO), "Caster's own ward failed");
			shield.remove(caster.getUUID());

			rules.set(GameRules.PVP, false, server);
			caster.setGameMode(GameType.CREATIVE);
			pulse(caster, peer);
			helper.assertTrue(peer.getDeltaMovement().equals(Vec3.ZERO), "Consent bypassed disabled PvP");
			helper.assertTrue(caster.getDeltaMovement().equals(Vec3.ZERO), "Pulled a creative non-tester");
			TestingOverrides.setUnrestricted(caster.getUUID(), true);
			rules.set(GameRules.PVP, true, server);
			peer.setGameMode(GameType.SPECTATOR);
			pulse(caster, peer);
			helper.assertTrue(pulled(caster), "Creative tester did not feel their own gravity");
			helper.assertTrue(peer.getDeltaMovement().equals(Vec3.ZERO), "Well pulled a spectator");
		} finally {
			rules.set(GameRules.PVP, pvp, server);
			TestingOverrides.clear(caster.getUUID());
			shield.remove(caster.getUUID());
			crowd.forEach(Mob::discard);
		}
	}

	private static void pulse(ServerPlayer caster, ServerPlayer peer) {
		for (var player : java.util.List.of(caster, peer)) {
			player.setOnGround(true);
			player.setDeltaMovement(Vec3.ZERO);
			player.syncVelocity = false;
		}
		OrbitArts.tick(caster.level().getServer());
		OrbitArts.tick(caster.level().getServer());
	}

	private static boolean pulled(ServerPlayer player) {
		var motion = player.getDeltaMovement();
		return player.syncVelocity && motion.y > .16 && motion.z > .25;
	}
}
