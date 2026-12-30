package com.powers.gametest;

import com.powers.PowersItems;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.ActivationCooldowns;
import com.powers.power.AmethystDampening;
import com.powers.power.abilities.BreezyBashAbility;
import com.powers.power.abilities.ProjectileControl;
import com.powers.power.abilities.TelekinesisAbility;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.SwordWatch;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Moving projectiles and genuine survival pilots exercise the same activation and
 * tick hooks as a live server, including the unsuccessful transaction paths. */
public final class LastBellGameTests {
	private static final BlockPos START = new BlockPos(3, 3, 1);
	private final TelekinesisAbility ability = new TelekinesisAbility();

	private static ServerPlayer witness(GameTestHelper h) {
		var p = RiteTestPilot.survival(h);
		p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(START)), 0, 0);
		p.setNoGravity(true);
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND, PowersItems.ORANGE_CRYSTAL.getDefaultInstance());
		var data = PlayerPowers.get(p);
		data.setSlots(p, List.of("powers:telekinesis", "powers:flight", "powers:forcefield"));
		data.forceRestoreEnergy();
		data.discoverRealmMemory(SwordWatch.COMPLETE);
		h.runBeforeTestEnd(() -> {
			TelekinesisAbility.clear(p.getUUID());
			TestingOverrides.clear(p.getUUID());
		});
		return p;
	}

	private boolean press(ServerPlayer p) {
		return AbilityActivationService.activate(p, ability, ability.id().toString())
				== AbilityActivationService.Result.ACTIVATED;
	}

	private static LivingEntity shooter(GameTestHelper h) {
		var archer = h.spawn(EntityTypes.PILLAGER, START.south(9));
		archer.setNoAi(true);
		archer.setNoGravity(true);
		return archer;
	}

	private static Arrow arrow(GameTestHelper h, LivingEntity shooter, Vec3 from) {
		var arrow = new Arrow(EntityTypes.ARROW, h.getLevel());
		arrow.setPos(from);
		arrow.setOwner(shooter);
		arrow.setDeltaMovement(0, 0, -.54);
		h.getLevel().addFreshEntity(arrow);
		h.runBeforeTestEnd(arrow::discard);
		return arrow;
	}

	/** The suspended arrow retains real velocity, so a speed check alone cannot protect it. */
	public static Arrow pausedArrow(GameTestHelper h, LivingEntity shooter, Vec3 from) {
		var player = witness(h);
		player.snapTo(from.add(0, -1.2, -2.5), 0, 0);
		var first = arrow(h, shooter, from);
		var second = arrow(h, shooter, from.add(.2, 0, .4));
		h.assertTrue(new TelekinesisAbility().activate(player, PlayerPowers.get(player))
				&& TelekinesisAbility.suspended(first) && TelekinesisAbility.suspended(second)
				&& first.getDeltaMovement().z < -.5, "Failed to pause a moving volley");
		return first;
	}

	@GameTest(padding = 48, maxTicks = 160)
	public void pauseOnlyTheIncomingVolleyThenRestoreItsFlight(GameTestHelper h) {
		var level = h.getLevel();
		var start = h.absolutePos(START);
		var end = start.south(9);
		int x = start.getX() >> 4;
		for (int chunk = start.getZ() >> 4; chunk <= end.getZ() >> 4; chunk++) {
			int z = chunk;
			if (level.setChunkForced(x, z, true)) h.runBeforeTestEnd(() -> level.setChunkForced(x, z, false));
		}
		h.startSequence().thenWaitUntil(() -> h.assertTrue(level.isPositionEntityTicking(start)
				&& level.isPositionEntityTicking(end), "Volley lane failed to load")).thenExecute(() -> volley(h));
	}

	private void volley(GameTestHelper h) {
		var p = witness(h);
		var mob = shooter(h);
		var origin = p.position().add(0, 1.4, 4.8);
		h.assertTrue(h.getLevel().isEmptyBlock(BlockPos.containing(origin)), "Obstructed test lane");
		var first = arrow(h, mob, origin);
		var passing = arrow(h, mob, origin.add(2, 0, 0));
		var data = PlayerPowers.get(p);
		int energy = data.energy();
		h.assertFalse(press(p), "One arrow and a near miss counted as a volley");
		h.assertTrue(data.energy() == energy && ActivationCooldowns.isReady(p, ability)
				&& !p.getCooldowns().isOnCooldown(p.getOffhandItem()), "An empty parry spent recovery or energy");
		var second = arrow(h, mob, origin.add(.2, 0, -.6));
		var turned = arrow(h, mob, origin.add(-.2, 0, .6));
		h.runAfterDelay(2, () -> {
			var caught = first.position();
			var motion = first.getDeltaMovement();
			var pickup = first.pickup;
			h.assertTrue(caught.z < origin.z && motion.z < 0, "The fixture never flew from "+origin+" to "+caught+" at "+motion);
			h.assertTrue(press(p) && TelekinesisAbility.suspended(first) && TelekinesisAbility.suspended(second)
					&& TelekinesisAbility.suspended(turned), "Failed to suspend the moving volley");
			h.assertTrue(!TelekinesisAbility.suspended(passing) && !ProjectileControl.available(first),
					"Touched a miss or allowed the paused shot to be claimed");
			h.assertTrue(p.getCooldowns().isOnCooldown(p.getOffhandItem()) && !ActivationCooldowns.isReady(p, ability)
					&& data.energy() < energy, "Missing Telekinesis cost or Orange recovery");
			h.assertFalse(press(p), "An extra press stole the current cast");
			turned.setOwner(p);
			turned.setDeltaMovement(.25, .1, 0);
			p.setShiftKeyDown(false);
			p.setPos(p.position().add(-3, 0, 0));
			h.runAfterDelay(10, () -> {
				h.assertTrue(first.position().equals(caught) && first.getDeltaMovement().equals(motion)
						&& !first.isNoGravity(), "Paused arrow drifted or its saved physics changed");
				h.assertTrue(!TelekinesisAbility.suspended(turned) && turned.getOwner() == p
						&& turned.getDeltaMovement().x > 0, "An external deflection was stolen");
				h.assertTrue(passing.getZ() < caught.z - 2, "The entire server froze");
			});
			h.runAfterDelay(35, () -> {
				h.assertTrue(!TelekinesisAbility.suspended(first) && !TelekinesisAbility.suspended(second)
						&& first.getZ() < caught.z - 1 && first.getOwner() == mob && first.pickup == pickup,
						"Arrow failed to resume its own flight");
				h.succeed();
			});
		});
	}

	@GameTest(padding = 48)
	public void fireballRescueHonoursConsentWallsAndSuppression(GameTestHelper h) {
		var p = witness(h);
		var ally = RiteTestPilot.survival(h);
		ally.snapTo(p.position().add(3, 0, 0), 0, 0);
		ally.setNoGravity(true);
		var mob = shooter(h);
		var ball = new LargeFireball(h.getLevel(), mob, new Vec3(0, 0, -1), 1);
		ball.setPos(ally.position().add(0, 1.2, 5));
		ball.setDeltaMovement(0, 0, -.45);
		h.getLevel().addFreshEntity(ball);
		h.runBeforeTestEnd(ball::discard);
		h.assertFalse(press(p), "A standing stranger was included");
		ally.setShiftKeyDown(true);
		String claim = "last_bell_movement";
		h.assertTrue(PowerProtectionAdapters.register(claim, 0, q -> q.action() != ProtectionAction.MOVEMENT
				|| !ball.getUUID().equals(q.target())), "Claim fixture already active");
		try {
			h.assertFalse(press(p), "Reached through a movement claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		var wall = START.east(3).south(2).above();
		h.setBlock(wall, Blocks.STONE);
		try {
			h.assertFalse(press(p), "Protected a target behind stone");
		} finally {
			h.setBlock(wall, Blocks.AIR);
		}
		p.setItemInHand(MAIN_HAND, Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertFalse(press(p), "Suppressed player stopped the attack");
		p.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
		AmethystDampening.update(p);
		var cooldowns = p.getCooldowns();
		cooldowns.addCooldown(p.getOffhandItem(), 10);
		h.assertFalse(press(p), "Ignored the shared Orange cooldown");
		cooldowns.removeCooldown(cooldowns.getCooldownGroup(p.getOffhandItem()));
		var nearer = RiteTestPilot.survival(h);
		nearer.snapTo(p.position().add(-2, 0, 0), 0, 0);
		nearer.setNoGravity(true);
		nearer.setShiftKeyDown(true);
		var lone = arrow(h, mob, nearer.position().add(0, 1.2, 4));
		h.assertTrue(press(p) && TelekinesisAbility.suspended(ball) && ProjectileControl.available(lone),
				"A nearer ally's lone arrow preempted the fireball rescue");
		var before = ball.getDeltaMovement();
		var wind = PlayerPowers.get(ally);
		wind.setSlots(ally, List.of("powers:breezy_bash", "powers:flight", "powers:forcefield"));
		wind.setSkillLevel(ally, 10);
		checkGust(h, ally, ball, lone);
		TelekinesisAbility.clear(p.getUUID());
		h.assertTrue(ProjectileControl.available(ball) && ball.getOwner() == mob && ball.getDeltaMovement().equals(before)
				&& !ball.isRemoved(), "Disconnect cleanup stranded or destroyed the fireball");
		ball.discard();

		// An ordinary grip still owns its crouch-release, even while Orange is recovering.
		ActivationCooldowns.restore(p, ability, 0);
		PlayerPowers.get(p).forceRestoreEnergy();
		p.setShiftKeyDown(false);
		p.setXRot(-80);
		var shaft = arrow(h, mob, p.position().add(0, 1, 3));
		h.assertTrue(press(p) && TelekinesisAbility.suspended(shaft), "Ordinary grip failed");
		checkGust(h, ally, shaft, arrow(h, mob, ally.position().add(-1, 1, 4)));
		p.setShiftKeyDown(true);
		h.assertTrue(press(p) && !TelekinesisAbility.suspended(shaft) && shaft.getDeltaMovement().y < 0
				&& shaft.getOwner() == mob, "The bell swallowed a drop");
		h.succeed();
	}

	private static void checkGust(GameTestHelper h, ServerPlayer caster, Projectile held, Arrow free) {
		var paused = held.getDeltaMovement();
		var flying = free.getDeltaMovement();
		try {
			h.assertTrue(new BreezyBashAbility().activate(caster, PlayerPowers.get(caster))
					&& !free.getDeltaMovement().equals(flying), "Mastered gust failed to curve the free arrow");
			h.assertTrue(TelekinesisAbility.suspended(held) && held.getDeltaMovement().equals(paused),
					"Mastered gust changed a suspended shot");
		} finally {
			BreezyBashAbility.clear(h.getLevel().getServer(), caster.getUUID());
			free.discard();
		}
	}
}
