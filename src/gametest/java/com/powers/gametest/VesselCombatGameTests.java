package com.powers.gametest;

import com.powers.PowersItems;
import com.powers.PowersWeapons;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactAlignment;
import com.powers.magic.runtime.CastSource;
import com.powers.mind.MindSessionManager;
import com.powers.network.VesselControlPackets;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.ActivationCooldowns;
import com.powers.power.MagicUseGate;
import com.powers.power.abilities.ForcefieldAbility;
import com.powers.power.abilities.VesselPossessionAbility;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.crystals.InfernoAbility;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.PowerEntityState;
import com.powers.protection.ConsentKind;
import com.powers.protection.ConsentOverrideRules;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.List;
import java.util.UUID;

/** Real carrier equipment and magic costs under a two-player camera lease. */
public final class VesselCombatGameTests {
	private record Lease(ServerPlayer owner, ServerPlayer host, UUID session) implements AutoCloseable {
		void frame(int slot, int attack, boolean use, int power) {
			VesselPossessionAbility.applyControl(owner, new VesselControlPackets.InputPayload(
					1, 0, 0, false, false, 0, 0, slot, attack, use, power, session));
		}

		@Override
		public void close() {
			VesselPossessionAbility.clear(owner);
			ForcefieldAbility.clear(host.getUUID());
		}
	}

	private static Lease begin(GameTestHelper h, boolean dream) {
		return begin(h, dream, false);
	}

	private static Lease begin(GameTestHelper h, boolean dream, boolean jewel) {
		var owner = RiteTestPilot.survival(h);
		var host = RiteTestPilot.survival(h);
		for (var p : List.of(owner, host)) {
			p.setNoGravity(true);
			var pos = h.absolutePos(new BlockPos(2, 2, p == owner ? 1 : 4));
			p.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
			PlayerPowers.get(p).forceRestoreEnergy();
		}
		host.getInventory().setSelectedSlot(0);
		var data = PlayerPowers.get(host);
		data.setConsent(ConsentKind.POSSESSION, !jewel);
		data.setConsent(ConsentKind.DREAMWALK, !jewel);
		if (jewel) owner.getInventory().setItem(7, com.powers.ImportedPackItems.item(
				"imported_artifact_emperyeanjewel").getDefaultInstance());
		data.setSlots(host, List.of("powers:forcefield", "powers:flight", "powers:vessel_possession"));
		PlayerPowers.get(owner).setSlots(owner, List.of("powers:vessel_possession", "powers:fireball", "powers:forcefield"));
		boolean started = dream
				? VesselPossessionAbility.beginDreamwalk(owner, host, 160, CastSource.CRYSTAL)
				: new VesselPossessionAbility().activate(owner, PlayerPowers.get(owner));
		h.assertTrue(started && VesselPossessionAbility.controllerOf(host) == owner, "Could not enter consenting host");
		return new Lease(owner, host, MindSessionManager.activeFor(owner.getUUID()).orElseThrow().id());
	}

	@GameTest
	public void admissionPaysOneJewelSurchargeAndRequiresTheJewel(GameTestHelper h) {
		var lease = begin(h, false, true);
		var owner = lease.owner();
		var data = PlayerPowers.get(owner);
		int paid = data.energy();
		h.assertTrue(paid == data.energyCapacity() - ConsentOverrideRules.OVERRIDE_ENERGY_SURCHARGE,
				"Possession entry did not charge exactly one surcharge");
		h.runAfterDelay(4, () -> {
			try (lease) {
				lease.frame(0, -1, false, -1);
				h.assertTrue(VesselPossessionAbility.controllerOf(lease.host()) == owner
						&& data.energy() >= paid, "Control repeatedly charged a paid admission");
				owner.getInventory().setItem(7, ItemStack.EMPTY);
				lease.frame(1, -1, false, 0);
				h.assertTrue(VesselPossessionAbility.controllerOf(lease.host()) == null
						&& !new ForcefieldAbility().isSelectionAction(lease.host()),
						"An expired override still allowed host actions");
			}
			h.succeed();
		});
	}

	@GameTest
	public void controlledHostCannotBorrowClaimPermissions(GameTestHelper h) {
		var victim = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 6));
		var lease = begin(h, false);
		String claim = "vessel-" + lease.session();
		PowerProtectionAdapters.register(claim, 100, query -> !lease.owner().getUUID().equals(query.actor())
				|| query.action() == ProtectionAction.MOVEMENT && lease.host().getUUID().equals(query.target()));
		try (lease) {
			h.assertFalse(PowerProtection.mayHarm(lease.host(), victim), "Borrowed damage permission");
			h.assertFalse(PowerProtection.mayForceMove(lease.host(), victim), "Borrowed movement permission");
			h.assertFalse(PowerProtection.mayRitual(lease.host(), h.getLevel(), victim.blockPosition()),
					"Borrowed ritual permission");
			float before = victim.getHealth();
			lease.frame(0, VesselControlPackets.RAYCAST_ATTACK, false, -1);
			h.assertTrue(victim.getHealth() == before, "Attack bypassed controller protection");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.succeed();
	}

	@GameTest
	public void controlledInnatePaysHostAndKeepsTheMagicLock(GameTestHelper h) {
		try (var lease = begin(h, false)) {
			var host = lease.host();
			var data = PlayerPowers.get(host);
			int energy = data.energy();
			int ownerEnergy = PlayerPowers.get(lease.owner()).energy();
			lease.frame(0, -1, false, 0);
			h.assertTrue(new ForcefieldAbility().isSelectionAction(host), "Host never raised a ward");
			h.assertTrue(data.energy() < energy && PlayerPowers.get(lease.owner()).energy() == ownerEnergy,
					"Wrong payer for the delegated ward");
			h.assertFalse(MagicUseGate.passes(host, false), "The controller's permission leaked to the host");
			lease.frame(0, -1, false, 0);
			h.assertTrue(new ForcefieldAbility().isSelectionAction(host), "Held input dismissed its own ward");
		}
		h.succeed();
	}

	@GameTest
	public void hostRecoveryBlocksControllerCast(GameTestHelper h) {
		try (var lease = begin(h, false)) {
			var host = lease.host();
			int energy = PlayerPowers.get(host).energy();
			var ward = new ForcefieldAbility();
			ActivationCooldowns.start(host, ward, 200);
			lease.frame(0, -1, false, 0);
			h.assertTrue(!ward.isSelectionAction(host) && PlayerPowers.get(host).energy() == energy,
					"Controller bypassed the host's cooldown");
			h.assertTrue(ActivationCooldowns.remainingTicks(host, ward) == 200
					&& ActivationCooldowns.isReady(lease.owner(), ward), "Recovery migrated between players");
		}
		h.succeed();
	}

	@GameTest
	public void leaseExitEndsOnlyTheBorrowedFlightGrant(GameTestHelper h) {
		var lease = begin(h, false);
		var host = lease.host();
		try (lease) {
			lease.frame(0, -1, false, 1);
			h.assertTrue(host.getAbilities().mayfly && !lease.owner().getAbilities().instabuild
					&& PlayerPowers.get(host).isToggleActive("powers:flight"), "Host never gained flight");
		}
		h.assertTrue(!host.getAbilities().mayfly && !PlayerPowers.get(host).isToggleActive("powers:flight"),
				"Flight outlasted the lease");
		h.succeed();
	}

	@GameTest
	public void nestedPossessionDoesNotChangeTheSession(GameTestHelper h) {
		try (var lease = begin(h, false)) {
			var other = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 6));
			var host = lease.host();
			int energy = PlayerPowers.get(host).energy();
			lease.frame(0, -1, false, 2);
			h.assertTrue(MindSessionManager.activeFor(host.getUUID()).orElseThrow().id().equals(lease.session())
					&& VesselPossessionAbility.controllerOf(other) == null && host.getCamera() == host
					&& PlayerPowers.get(host).energy() == energy, "Host entered a nested camera or spent energy");
		}
		h.succeed();
	}

	@GameTest
	public void dreamwalkerUsesTheExistingBladeSelection(GameTestHelper h) {
		try (var lease = begin(h, true)) {
			var host = lease.host();
			host.addTag(SkillSystem.DARKNESS_TAG);
			var blade = PowersWeapons.weapon("lycanbane").getDefaultInstance();
			var previous = lease.owner().getMainHandItem().copy();
			host.getInventory().setItem(0, blade);
			h.assertTrue(ArtifactWeaponManager.select(host, ArtifactAlignment.DARKNESS, "innate/forcefield", -1),
					"Could not prepare host blade");
			lease.frame(0, -1, true, -1);
			h.assertTrue(new ForcefieldAbility().isSelectionAction(host), "Held blade did not cast its selection");
			h.assertTrue(host.getMainHandItem() == blade && ItemStack.matches(lease.owner().getMainHandItem(), previous)
					&& !lease.owner().getInventory().contains(stack -> stack.is(blade.getItem())),
					"Blade transferred to controller");
		}
		h.succeed();
	}

	@GameTest
	public void heldGreenCrystalHealsTheHostAndChargesItsPool(GameTestHelper h) {
		try (var lease = begin(h, true)) {
			var host = lease.host();
			host.setHealth(6);
			var crystal = PowersItems.GREEN_CRYSTAL;
			host.getInventory().setItem(1, crystal.getDefaultInstance());
			var bloom = CrystalPowerRegistry.get(crystal);
			int energy = PlayerPowers.get(host).energy();
			lease.frame(1, -1, true, -1);
			h.assertTrue(host.getHealth() == host.getMaxHealth() && PlayerPowers.get(host).energy() < energy,
					"Life Bloom did not use the host's crystal and energy");
			h.assertTrue(!ActivationCooldowns.isReady(host, bloom) && ActivationCooldowns.isReady(lease.owner(), bloom)
					&& host.getMainHandItem().is(crystal), "Wrong crystal owner");
		}
		h.succeed();
	}

	@GameTest
	public void heldInfernoEndsWhenControlEnds(GameTestHelper h) {
		var lease = begin(h, false);
		var host = lease.host();
		try (lease) {
			host.getInventory().setItem(0, PowersItems.RED_CRYSTAL.getDefaultInstance());
			lease.frame(0, -1, true, -1);
			h.assertFalse(ActivationCooldowns.isReady(host, new InfernoAbility()), "Red crystal never ignited");
		}
		try {
			// Inferno refuses to stack. Probe the field directly without changing its paid cooldown.
			h.assertTrue(new InfernoAbility().activate(host, PlayerPowers.get(host)),
					"The controlled firestorm was still active after release");
		} finally {
			InfernoAbility.clear(host.getUUID());
		}
		h.succeed();
	}

	@GameTest
	public void heldBlueCrystalCannotFreezeTheServer(GameTestHelper h) {
		try (var lease = begin(h, true)) {
			var host = lease.host();
			host.getInventory().setItem(0, PowersItems.BLUE_CRYSTAL.getDefaultInstance());
			int energy = PlayerPowers.get(host).energy();
			lease.frame(0, -1, true, -1);
			h.assertTrue(!GlobalTimeStopManager.isStopped(host.level().getServer())
					&& PlayerPowers.get(host).energy() == energy && host.getCamera() == host,
					"Borrowed blue crystal opened a second camera or stopped the server");
		}
		h.succeed();
	}

	@GameTest
	public void bowChargeCancelsOnReleaseAndRestoresHostSlot(GameTestHelper h) {
		var lease = begin(h, false);
		var host = lease.host();
		try (lease) {
			host.getInventory().setItem(2, new ItemStack(Items.BOW));
			host.getInventory().setItem(3, new ItemStack(Items.ARROW, 4));
			lease.frame(2, -1, true, -1);
			h.assertTrue(host.isUsingItem() && host.getUseItem().is(Items.BOW), "Bow never drew");
		}
		h.assertFalse(host.isUsingItem(), "Exit fired or stranded the bow");
		h.assertTrue(host.getInventory().getSelectedSlot() == 0 && host.getInventory().getItem(3).getCount() == 4,
				"Exit changed ammunition or selected slot");
		h.succeed();
	}

	@GameTest
	public void releasedArrowRespectsTheControllerClaimAfterReturn(GameTestHelper h) {
		var lease = begin(h, false);
		var host = lease.host();
		Arrow arrow;
		try (lease) {
			host.getInventory().setItem(0, new ItemStack(Items.BOW));
			host.getInventory().setItem(1, new ItemStack(Items.ARROW, 4));
			lease.frame(0, -1, true, -1);
			for (int tick = 0; tick < 20; tick++) host.doTick();
			h.assertTrue(host.getTicksUsingItem() >= 18, "The host did not charge its bow");
			lease.frame(0, -1, false, -1);
			var shots = host.level().getEntitiesOfClass(Arrow.class, host.getBoundingBox().inflate(3),
					shot -> shot.getOwner() == host);
			h.assertTrue(shots.size() == 1 && host.getInventory().getItem(1).getCount() == 3,
					"Release did not consume one arrow and fire one shot");
			arrow = shots.getFirst();
			var origin = PowerEntityState.controlledShot(arrow);
			h.assertTrue(origin != null && origin.owner().equals(lease.owner().getUUID())
					&& origin.host().equals(host.getUUID()), "Shot lost its origin");
		}
		var level = h.getLevel();
		var saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
		arrow.saveWithoutId(saved);
		var restored = EntityTypes.ARROW.create(level, EntitySpawnReason.LOAD);
		h.assertTrue(restored != null, "Arrow load failed");
		restored.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved.buildResult()));
		h.assertTrue(PowerEntityState.controlledShot(arrow).equals(PowerEntityState.controlledShot(restored)),
				"Reloaded shot lost the controller");
		var victim = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 6));
		String claim = "vessel-" + lease.session();
		float before = victim.getHealth();
		PowerProtectionAdapters.register(claim, 100, query -> query.action() != ProtectionAction.DAMAGE
				|| !lease.owner().getUUID().equals(query.actor()));
		try {
			victim.hurtServer(level, host.damageSources().arrow(restored, host), 8);
			h.assertTrue(victim.getHealth() == before, "Returning to the body bypassed a projectile claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		victim.hurtServer(level, host.damageSources().arrow(restored, host), 8);
		h.assertTrue(victim.getHealth() < before, "An authorized delayed arrow was rejected");
		h.succeed();
	}

	@GameTest
	public void hostSwordCannotHitThroughCover(GameTestHelper h) {
		try (var lease = begin(h, false)) {
			var host = lease.host();
			host.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
			var target = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 6));
			target.setNoAi(true);
			h.setBlock(new BlockPos(2, 3, 5), Blocks.STONE);
			float before = target.getHealth();
			lease.frame(0, target.getId(), false, -1);
			h.assertTrue(target.getHealth() == before, "Spoofed attack crossed a wall");
		}
		h.succeed();
	}

	@GameTest
	public void hostSwordDamagesTheVisibleVictim(GameTestHelper h) {
		try (var lease = begin(h, false)) {
			var host = lease.host();
			host.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
			var target = h.spawn(EntityTypes.ZOMBIE, new BlockPos(2, 2, 6));
			target.setNoAi(true);
			float before = target.getHealth();
			lease.frame(0, VesselControlPackets.RAYCAST_ATTACK, false, -1);
			h.assertTrue(target.getHealth() < before, "Controlled melee missed an unobstructed target");
		}
		h.succeed();
	}

	@GameTest
	public void staleFramesAndUnrelatedConsumablesAreRejected(GameTestHelper h) {
		try (var lease = begin(h, true)) {
			var host = lease.host();
			host.getInventory().setItem(0, new ItemStack(Items.GOLDEN_APPLE));
			VesselPossessionAbility.applyControl(lease.owner(), new VesselControlPackets.InputPayload(
					1, 0, 0, false, false, 0, 0, 4, -1, false, 0, UUID.randomUUID()));
			h.assertTrue(host.getInventory().getSelectedSlot() == 0 && !new ForcefieldAbility().isSelectionAction(host),
					"A stale frame changed equipment or cast magic");
			lease.frame(0, -1, true, -1);
			h.assertFalse(host.isUsingItem(), "Remote item use consumed unrelated inventory");
			h.assertTrue(MindSessionManager.activeFor(host.getUUID()).orElseThrow().id().equals(lease.session()),
					"Host authority changed during a refused action");
		}
		h.succeed();
	}
}
