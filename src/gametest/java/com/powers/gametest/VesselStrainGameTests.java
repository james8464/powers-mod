package com.powers.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.powers.PowersEntities;
import com.powers.PowersWeapons;
import com.powers.companion.PrivateCompanionManager;
import com.powers.magic.runtime.CastSource;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.network.VesselControlPackets;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.player.SkillSystem;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.protection.ConsentKind;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** Exercise physical bodies, genuine Survival health, authority and the normal fatal return path. */
public final class VesselStrainGameTests {
	private static ServerPlayer pilot(GameTestHelper h, int z) {
		for (int x = 0; x < 8; x++) for (int i = 0; i < 9; i++) {
			h.setBlock(new BlockPos(x, 0, i), Blocks.STONE);
		}
		ServerPlayer p = RiteTestPilot.survival(h);
		BlockPos pos = h.absolutePos(new BlockPos(3, 1, z));
		p.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
		var data = PlayerPowers.get(p);
		data.setSkillLevel(p, SkillSystem.MAX_LEVEL);
		data.setSlots(p, List.of("powers:vessel_possession", "powers:forcefield", "powers:flight"));
		data.setConsent(ConsentKind.DREAMWALK, true);
		data.setConsent(ConsentKind.POSSESSION, true);
		return p;
	}

	private static void occupy(GameTestHelper h, ServerPlayer owner, LivingEntity host) {
		h.assertTrue(VesselPossessionAbility.beginDreamwalk(owner, host, 200, CastSource.CRYSTAL),
				"Unable to inhabit " + host.getType());
	}

	private static void pulse(GameTestHelper h, ServerPlayer owner, LivingEntity host, float percent) {
		float original = owner.getHealth();
		float hostHealth = host.getHealth();
		for (int i = 0; i < 3; i++) VesselPossessionAbility.tickAll(h.getLevel().getServer());
		h.assertTrue(VesselPossessionAbility.controllerOf(host) == owner, "Lease lost for " + host.getType());
		float expected = original - owner.getMaxHealth() * percent / 100;
		h.assertTrue(Math.abs(owner.getHealth() - expected) < 0.001,
				"Expected health " + expected + " for " + host.getType() + ", got " + owner.getHealth());
		h.assertTrue(host.getHealth() == hostHealth, "Backlash struck the host");
	}

	private static void detached(GameTestHelper h, ServerPlayer owner, LivingEntity host) {
		h.assertTrue(VesselPossessionAbility.controllerOf(host) == null
				&& MindSessionManager.activeFor(owner.getUUID()).isEmpty()
				&& MindSessionManager.activeFor(host.getUUID()).isEmpty()
				&& BodyProxyManager.bodyIdForOwner(owner.getUUID()) == null
				&& owner.getCamera() == owner && owner.gameMode() == GameType.SURVIVAL,
				"Body return left a camera, input lock, ticket or mind lease");
	}

	@GameTest
	public void corruptionIsChargedToTheBodyOncePerPulse(GameTestHelper h) {
		var owner = pilot(h, 1);
		var at = new BlockPos(3, 1, 6);
		var hosts = List.of(h.spawn(EntityTypes.COW, at), h.spawn(EntityTypes.COW, at),
				h.spawn(PowersEntities.DARKNESS_CREATURE, at), h.spawn(PowersEntities.LIGHT_HERALD, at),
				h.spawn(PowersEntities.DARK_HERALD, at), h.spawn(PowersEntities.FIRST_VESSEL, at));
		hosts.get(1).addTag(SkillSystem.DARKNESS_TAG);
		float[] rates = {0, 5, 5, 0, 10, 15};
		for (int i = 0; i < hosts.size(); i++) {
			var host = hosts.get(i);
			boolean noAi = host.isNoAi();
			occupy(h, owner, host);
			pulse(h, owner, host, rates[i]);
			h.assertTrue(BodyProxyManager.returnToBody(owner), "Unable to recall");
			detached(h, owner, host);
			h.assertTrue(host.isNoAi() == noAi, "Host AI changed on release");
			host.discard();
		}
		h.succeed();
	}

	@GameTest
	public void possessionUsesHostRankAndEitherParticipantCanReturn(GameTestHelper h) throws CommandSyntaxException {
		var owner = pilot(h, 1);
		var host = pilot(h, 5);
		host.addTag(SkillSystem.DARKNESS_TAG);
		for (int rank : new int[]{1, 8, 10}) {
			PlayerPowers.get(host).setDarknessLevel(host, rank);
			h.assertTrue(new VesselPossessionAbility().activate(owner, PlayerPowers.get(owner)),
					"Possession denied at Darkness " + rank);
			pulse(h, owner, host, 2.5f + 0.5f * rank);
			var caller = rank == 8 ? owner : host;
			h.assertTrue(FixtureCommands.execute("powers return", caller.createCommandSourceStack()) == 1,
					"Emergency return failed");
			detached(h, owner, host);
		}
		// Give the host a sword only after entry. This isolates a voluntary escape
		// from Shadow's automatic protection against an incoming caster.
		var witness = pilot(h, 7);
		witness.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(witness).setDarknessLevel(witness, 8);
		witness.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		occupy(h, owner, host);
		host.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		h.assertTrue(PrivateCompanionManager.handleChat(witness, "Shadow, wake me up")
				&& VesselPossessionAbility.controllerOf(host) == owner, "Witness released another player's link");
		h.assertTrue(PrivateCompanionManager.handleChat(host, "Shadow, please wake me up"), "Plea was public");
		detached(h, owner, host);
		owner.addTag(SkillSystem.DARKNESS_TAG);
		PlayerPowers.get(owner).setDarknessLevel(owner, 8);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		var mob = h.spawn(EntityTypes.ZOMBIE, new BlockPos(3, 1, 4));
		occupy(h, owner, mob);
		PrivateCompanionManager.handleChat(owner, "Shadow, bring me back to my body");
		detached(h, owner, mob);
		h.succeed();
	}

	@GameTest
	public void revokedConsentEndsControlBeforeTheFirstPulse(GameTestHelper h) {
		var owner = pilot(h, 1);
		var host = pilot(h, 5);
		host.addTag(SkillSystem.DARKNESS_TAG);
		occupy(h, owner, host);
		PlayerPowers.get(host).setConsent(ConsentKind.DREAMWALK, false);
		float initial = owner.getHealth();
		VesselPossessionAbility.tickAll(h.getLevel().getServer());
		detached(h, owner, host);
		h.assertTrue(owner.getHealth() == initial, "Backlash ran after permission expired");
		h.succeed();
	}

	@GameTest
	public void dreamControlRespectsMovementClaimsAndHostDisconnect(GameTestHelper h) {
		var owner = pilot(h, 1);
		var host = pilot(h, 5);
		occupy(h, owner, host);
		var session = MindSessionManager.activeFor(owner.getUUID()).orElseThrow().id();
		var frame = new VesselControlPackets.InputPayload(1, 1, 0, false, false, 0, 0, 0, -1, session);
		var at = host.position();
		String claim = "no-control-" + session;
		PowerProtectionAdapters.register(claim, 100, q -> q.action() != ProtectionAction.MOVEMENT);
		try {
			VesselPossessionAbility.applyControl(owner, frame);
			h.assertTrue(at.equals(host.position()), "Observation rights bypassed a movement claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		VesselPossessionAbility.applyControl(owner, frame);
		h.assertTrue(host.getZ() > at.z, "Host did not move after claim release");
		VesselPossessionAbility.clear(host);
		detached(h, owner, host);
		var released = host.position();
		VesselPossessionAbility.applyControl(owner, frame);
		h.assertTrue(released.equals(host.position()), "Control survived host cleanup");
		h.succeed();
	}

	@GameTest(maxTicks = 65)
	public void breakingWardAbsorbsOnlyTheFirstSecond(GameTestHelper h) {
		var owner = pilot(h, 1);
		var host = h.spawn(EntityTypes.COW, new BlockPos(3, 1, 6));
		host.addTag(SkillSystem.DARKNESS_TAG);
		ForcefieldAbility.raiseSpellWard(h.getLevel(), owner, 0.5f);
		float start = owner.getHealth();
		occupy(h, owner, host);
		pulse(h, owner, host, 0);
		h.runAfterDelay(18, () -> h.assertTrue(owner.getHealth() == start, "Duplicate pulse before one second"));
		h.runAfterDelay(22, () -> {
			h.assertTrue(owner.getHealth() == start - owner.getMaxHealth() * 0.05f, "Second pulse missed or doubled");
			host.removeTag(SkillSystem.DARKNESS_TAG);
		});
		h.runAfterDelay(43, () -> {
			h.assertTrue(owner.getHealth() == start - owner.getMaxHealth() * 0.05f, "Cured host still caused damage");
			VesselPossessionAbility.clear(owner);
			detached(h, owner, host);
			h.succeed();
		});
	}

	@GameTest
	public void lethalStrainRecallsTheCasterAndRestoresMobAi(GameTestHelper h) {
		var owner = pilot(h, 1);
		var host = h.spawn(PowersEntities.FIRST_VESSEL, new BlockPos(3, 1, 6));
		boolean noAi = host.isNoAi();
		owner.setHealth(1);
		occupy(h, owner, host);
		VesselPossessionAbility.tickAll(h.getLevel().getServer());
		h.runAfterDelay(3, () -> {
			h.assertTrue(owner.isDeadOrDying(), "Fatal backlash did not resolve");
			detached(h, owner, host);
			h.assertTrue(host.isAlive() && host.isNoAi() == noAi, "Fatal return stranded the boss");
			h.succeed();
		});
	}
}
