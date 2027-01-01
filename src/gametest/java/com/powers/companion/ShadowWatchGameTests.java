package com.powers.companion;

import com.mojang.authlib.GameProfile;
import com.powers.PowersWeapons;
import com.powers.PowersEntities;
import com.powers.entity.TestActorPowerState;
import com.powers.companion.combat.ShadowCombatController;
import com.powers.companion.combat.ShadowRequestRange;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.player.PlayerPowers;
import com.powers.protection.ConsentKind;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import java.util.List;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import com.powers.player.SkillSystem;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Explicitly run the staggered companion pulses in a loaded test arena. */
public final class ShadowWatchGameTests {
	@SuppressWarnings("removal")
	private static ServerPlayer setup(GameTestHelper helper) {
		for (int x = 0; x <= 13; x++) for (int z = 0; z <= 7; z++)
			helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		var owner = helper.makeMockServerPlayerInLevel();
		owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(10, 1, 4))));
		owner.setYRot(-90);
		owner.setYHeadRot(-90);
		owner.addTag(SkillSystem.DARKNESS_TAG);
		com.powers.player.PlayerPowers.get(owner).setDarknessLevel(owner, 8);
		owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
		PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
		PrivateCompanionManager.tickPlayer(owner, helper.getLevel().getServer().getTickCount());
		return owner;
	}

	private static void clearArena(GameTestHelper helper, ServerPlayer owner, ShadowCompanionEntity body) {
		for (int x = 1; x <= 12; x++) for (int z = 1; z <= 6; z++) for (int y = 1; y <= 3; y++)
			helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
		owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))));
		body.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 5))));
	}

	@GameTest(padding = 48)
	@SuppressWarnings("removal")
	public void retrievalHonoursReservationsAndPickupDelay(GameTestHelper h) {
		var level=h.getLevel();
		var player=h.makeMockServerPlayerInLevel();
		var other=h.makeMockServerPlayerInLevel();
		var at=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,1,3)));
		var drop=new ItemEntity(level,at.x,at.y,at.z,new ItemStack(Items.ARROW,5),0,0,0);
		level.addFreshEntity(drop);
		try {
			java.util.function.Supplier<Boolean> found=()->ShadowItemRetrieval.find(level,at,Items.ARROW,2,
					player.getUUID()).orElse(null)==drop;
			drop.setNeverPickUp();
			h.assertTrue(!found.get(),"Display item became loot");
			drop.setNoPickUpDelay();
			h.assertTrue(found.get(),"Public drop was missed");
			drop.setThrower(other);
			h.assertTrue(!found.get(),"Took another player's arrows");
			drop.setTarget(player.getUUID());
			h.assertTrue(found.get(),"Ignored intended recipient");
			drop.setThrower(player);
			drop.setTarget(other.getUUID());
			h.assertTrue(!found.get() && !ShadowItemRetrieval.deliver(player,drop,2),"Bypassed a changed reservation");
			drop.setTarget(null);
			h.assertTrue(found.get(),"Could not retrieve own drop");
			h.assertTrue(ShadowItemRetrieval.find(level,at.add(24,0,24),Items.ARROW,2,
					player.getUUID()).isEmpty(),"Reached outside 32-block radius");
			h.assertTrue(ShadowItemRetrieval.deliver(player,drop,2) && drop.getItem().getCount()==3
					&& player.getInventory().countItem(Items.ARROW)==2,"Partial transfer changed the total");
		} finally {
			drop.discard();
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void huntDrainsOnceThenHitsTheSpentTarget(GameTestHelper h) {
		var owner=setup(h);
		var enemy=h.spawn(PowersEntities.POWER_TEST_ACTOR,new BlockPos(9,1,5));
		try {
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(h,owner,body);
			int tick=owner.level().getServer().getTickCount();
			TestActorPowerState.setEnergy(enemy.getUUID(),160);
			float health=enemy.getHealth();
			body.setEnergy(100);
			body.orderAttack(enemy);
			var first=ShadowCombatController.tick(owner.level(),body,owner,tick,tick,ShadowRequestRange.AUTO,"");
			h.assertTrue(first.acted() && first.decision().action().id().equals("energy_drain")
					&& enemy.getHealth()==health && TestActorPowerState.energy(enemy.getUUID())==0
					&& body.energy()==230,"Did not recover the available reserve: "+first.decision());
			var next=ShadowCombatController.tick(owner.level(),body,owner,tick+20,tick,ShadowRequestRange.AUTO,"");
			h.assertTrue(next.acted() && !next.decision().action().id().equals("energy_drain")
					&& enemy.getHealth()<health,"Wasted the opening after draining the target: "+next.decision());
		} finally {
			TestActorPowerState.clear(enemy.getUUID());
			enemy.discard();
			PrivateCompanionManager.dismiss(owner);
		}
		h.succeed();
	}

	@GameTest(padding = 48)
	public void interceptsThreatWithoutWastingWardOnMisses(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var body = PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(helper, owner, body);
			body.setEnergy(1850);
			var level = helper.getLevel();
			var skeleton = helper.spawn(EntityTypes.SKELETON, new BlockPos(10, 1, 2));
			var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(EntityTypes.ARROW, level);
			arrow.setOwner(skeleton);
			arrow.setPos(owner.position().add(6, 1, 0));
			arrow.setDeltaMovement(1, 0, 0);
			level.addFreshEntity(arrow);
			skeleton.setPos(owner.position().add(40, 0, 0));
			int tick = level.getServer().getTickCount();
			var wards = com.powers.power.state.MagicShieldManager.global();
			ShadowCombatController.tick(level, body, owner, tick, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(!wards.active(owner.getUUID(), tick), "Spent ward on receding arrow");
			arrow.setDeltaMovement(-1, 0, 0);
			helper.setBlock(new BlockPos(5, 2, 2), Blocks.STONE);
			ShadowCombatController.tick(level, body, owner, tick + 10, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(!wards.active(owner.getUUID(), tick + 10), "Spent ward through cover");
			helper.setBlock(new BlockPos(5, 2, 2), Blocks.AIR);
			var cast = ShadowCombatController.tick(level, body, owner, tick + 20, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(cast.acted() && wards.active(owner.getUUID(), tick + 20)
					&& body.energy() < 1850 && arrow.isAlive(), "No ward before an unobserved archer’s shot");
			int left = body.energy();
			ShadowCombatController.tick(level, body, owner, tick + 50, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(body.energy() == left, "Double charged the same rescue");
			skeleton.discard();
		} finally {
			com.powers.power.abilities.ForcefieldAbility.clear(owner.getUUID());
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void shadowReportsLiveInjuryAndSuppression(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var session = PrivateCompanionManager.session(owner.getUUID());
			var body = session.body;
			clearArena(helper, owner, body);
			helper.assertTrue(body.getMaxHealth() == 20 && body.getHealth() == 20, "Shadow needs ten full hearts");
			body.hurtServer(owner.level(), body.damageSources().magic(), 10);
			helper.assertTrue(body.getHealth() > 10 && body.getHealth() < 20, "Revealed Shadow did not resist damage");
			body.setHealth(6);
			helper.assertTrue(session.battle.answer(owner, body, "Are you hurt?").contains("3 hearts"), "Stale report");
			ShadowMagicState.tick(owner, body);
			helper.assertTrue(body.getHealth() == 8, "Recovery pulse missed");
			owner.getInventory().add(net.minecraft.world.item.Items.AMETHYST_SHARD.getDefaultInstance());
			int reserve = body.energy();
			var result = ShadowConjurationManager.begin(owner, body, net.minecraft.world.item.Items.DIRT, 1);
			helper.assertTrue(!result.accepted() && "amethyst_suppressed".equals(result.reason())
					&& body.energy() == reserve, "Conjured between inventory change and next pulse");
			String blocked = session.battle.answer(owner, body, "Why can’t I cast anything?");
			helper.assertTrue(blocked.contains("carrying amethyst"), "Misdiagnosed carried amethyst: " + blocked);
			ShadowMagicState.tick(owner, body);
			helper.assertTrue(body.getHealth() == 8, "Regenerated through amethyst");
			owner.getInventory().clearContent();
			helper.setBlock(new BlockPos(2, 1, 9), Blocks.AMETHYST_BLOCK);
			result = ShadowConjurationManager.begin(owner, body, net.minecraft.world.item.Items.DIRT, 1);
			helper.assertTrue(!result.accepted() && "amethyst_suppressed".equals(result.reason())
					&& !com.powers.power.AmethystDampening.isDampened(owner), "Revealed body bypassed local amethyst");
			helper.setBlock(new BlockPos(4, 1, 3), Blocks.AMETHYST_BLOCK);
			helper.assertTrue(session.battle.answer(owner, body, "what should I use?").contains("six blocks"), "Advised a suppressed cast");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void mobOrdersUseAimSpeciesAndFreshMarks(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var body = PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(helper, owner, body);
			var near = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(4, 1, 5));
			var far = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(10, 1, 2));
			var sheep = helper.spawn(EntityTypes.SHEEP, new BlockPos(1, 1, 4));
			PrivateCompanionManager.handleChat(owner, "shadow, kill it");
			helper.assertTrue(body.getTarget() == far && body.followingAttackOrder(),
					"A first pronoun needed a name or ignored the crosshair");
			PrivateCompanionManager.handleChat(owner, "shadow, attack the closest zombie");
			helper.assertTrue(body.getTarget() == near, "Nearest selector lost to aim or a passive mob");
			PrivateCompanionManager.handleChat(owner, "shadow, could you attack that mob?");
			helper.assertTrue(body.getTarget() == far, "A sighted mob lost to the previous target");
			owner.setXRot(-90);
			PrivateCompanionManager.handleChat(owner, "shadow, stop");
			PrivateCompanionManager.handleChat(owner, "shadow, attack a mob");
			helper.assertTrue(body.getTarget() == near, "Generic order needed a name or picked a bystander");
			var phantom = helper.spawn(EntityTypes.PHANTOM, new BlockPos(2, 2, 4));
			PrivateCompanionManager.handleChat(owner, "shadow, attack the nearest enemy");
			helper.assertTrue(body.getTarget() == phantom, "A flying hostile outside the Monster subclass was ignored");
			PrivateCompanionManager.handleChat(owner, "shadow, stay here");
			int tick = owner.level().getServer().getTickCount();
			ShadowCombatController.tick(owner.level(), body, owner, tick, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(!body.followingAttackOrder() && body.getTarget() == null && body.getNavigation().isDone(),
					"A new stay order left a live hunt");
			PrivateCompanionManager.handleChat(owner, "shadow, attack the phantom");
			PrivateCompanionManager.handleChat(owner, "shadow, follow me");
			helper.assertTrue(body.getTarget() == null && !body.followingAttackOrder(), "Follow left a pursuit running");
			PrivateCompanionManager.handleChat(owner, "shadow, attack the phantom");
			PrivateCompanionManager.handleChat(owner, "shadow, guard me");
			helper.assertTrue(body.getTarget() == null && !body.followingAttackOrder(), "Guard kept chasing an old mark");
			phantom.discard();
			var skeleton = helper.spawn(EntityTypes.SKELETON, new BlockPos(8, 1, 5));
			PrivateCompanionManager.handleChat(owner, "shadow, take down the skeleton");
			helper.assertTrue(body.getTarget() == skeleton, "Unnamed species was never selected");
			skeleton.discard();
			owner.setXRot(0);
			PrivateCompanionManager.handleChat(owner, "shadow, kill it");
			helper.assertTrue(body.getTarget() != far, "Immediate follow-up silently switched to a sighted bystander");
			PrivateCompanionManager.handleChat(owner, "shadow, stop");
			owner.setXRot(-90);
			PrivateCompanionManager.handleChat(owner, "shadow, kill it");
			helper.assertTrue(body.getTarget() == null, "A lost mark redirected to another victim");
			PrivateCompanionManager.handleChat(owner, "shadow, kill SomeoneAbsent");
			helper.assertTrue(body.getTarget() == null, "An unknown name redirected to a bystander");
			owner.setXRot(0);
			PrivateCompanionManager.handleChat(owner, "shadow, kill it");
			helper.assertTrue(body.getTarget() == far && body.followingAttackOrder(), "A stopped hunt blocked a fresh aimed order");
			PrivateCompanionManager.handleChat(owner, "shadow, strike the nearest zombie with lightning");
			helper.assertTrue(near.getHealth() < near.getMaxHealth() && sheep.getHealth() == sheep.getMaxHealth(),
					"A named spell could not use the same nearest-mob selector");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void retaliationFindsShooterAndYieldsToOwner(GameTestHelper helper) {
		var owner = setup(helper);
		var level = helper.getLevel();
		try {
			var body = PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(helper, owner, body);
			var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(4, 1, 2));
			var shooter = helper.spawn(EntityTypes.SKELETON, new BlockPos(10, 1, 5));
			var arrow = helper.spawn(EntityTypes.ARROW, new BlockPos(3, 1, 5));
			arrow.setOwner(shooter);
			body.orderAttack(zombie);
			helper.assertTrue(body.hurtServer(level, body.damageSources().arrow(arrow, shooter), 3)
					&& body.getTarget() == zombie && body.followingAttackOrder(),
					"A hit stole a live owner order");
			PrivateCompanionManager.handleChat(owner, "shadow, hit what attacked you");
			helper.assertTrue(body.getTarget() == shooter && body.followingAttackOrder(),
					"Could not identify the shooter on request");
			PrivateCompanionManager.handleChat(owner, "shadow, stand down");
			int tick = level.getServer().getTickCount() + 50;
			ShadowCombatController.tick(level, body, owner, tick, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(body.getTarget() == null, "Stop was undone by the next AI pulse");
			body.damageCooldownTime = 0;
			helper.assertTrue(body.hurtServer(level, body.damageSources().arrow(arrow, shooter), 4)
					&& body.getTarget() == shooter && !body.followingAttackOrder(),
					"Revealed Shadow did not immediately turn on the shooter");
			var response = ShadowCombatController.tick(level, body, owner, tick + 10, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(response.acted() && shooter.getHealth() < shooter.getMaxHealth(),
					"Shadow looked at his attacker without fighting back: " + response.decision());
			body.damageCooldownTime = 0;
			helper.assertTrue(body.hurtServer(level, body.damageSources().mobAttack(zombie), 4),
					"Melee hit rejected at " + body.getHealth() + " HP");
			helper.assertTrue(body.getTarget() == zombie, "Melee retaliation failed, body HP " + body.getHealth()
					+ ", target HP " + zombie.getHealth() + ", can pursue " + ShadowCombatController.canPursue(owner, body, zombie)
					+ ", ordered " + body.followingAttackOrder());
			var golem = helper.spawn(EntityTypes.IRON_GOLEM, new BlockPos(6, 1, 4));
			body.damageCooldownTime = 0;
			helper.assertTrue(body.hurtServer(level, body.damageSources().mobAttack(golem), 2)
					&& body.getTarget() == golem, "Fresh neutral attacker ignored");
			owner.setXRot(-90);
			PrivateCompanionManager.handleChat(owner, "shadow, attack a mob");
			helper.assertTrue(body.getTarget() == golem && body.followingAttackOrder(),
					"Generic attack dropped a verified neutral attacker in favour of an unrelated monster");
			PrivateCompanionManager.handleChat(owner, "shadow, stay here");
			body.damageCooldownTime = 0;
			helper.assertTrue(body.hurtServer(level, body.damageSources().mobAttack(golem), 2), "Post hit rejected");
			var fromPost = ShadowCombatController.tick(level, body, owner, tick + 40, tick, ShadowRequestRange.AUTO, "");
			helper.assertTrue(fromPost.acted() && golem.getHealth() < golem.getMaxHealth()
					&& body.getTarget() == null && body.getNavigation().isDone(),
					"Shadow failed to fight back from a held position: " + fromPost.decision());
			PrivateCompanionManager.handleChat(owner, "shadow, hide");
			body.damageCooldownTime = 0;
			helper.assertTrue(!body.hurtServer(level, body.damageSources().mobAttack(zombie), 4)
					&& body.getTarget() == null && ShadowCombatController.recentAttacker(body) == null,
					"Hidden Shadow kept a physical grudge");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 160)
	public void ordersWaitForArrivalAndStopOnFailure(GameTestHelper helper) {
		var owner = setup(helper);
		var session = PrivateCompanionManager.session(owner.getUUID());
		helper.assertTrue(session.body.getGoalSelector().getAvailableGoals().stream()
				.noneMatch(goal -> goal.getGoal() instanceof net.minecraft.world.entity.ai.goal.RandomStrollGoal),
				"Random wandering can replace the ordered path or leave a guarded post");
		// Keep the entire route inside the eight-block arena, away from the boundary.
		session.body.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(6, 1, 4))), 0, 0);
		var start = owner.position();
		var camp = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 4)));
		owner.setPos(camp);
		PrivateCompanionManager.handleChat(owner, "shadow, mark here as camp");
		owner.setPos(start);
		helper.startSequence().thenWaitUntil(() -> helper.assertTrue(session.body.onGround(), "Shadow never landed"))
				.thenExecute(() -> {
					PrivateCompanionManager.handleChat(owner, "shadow, go to nowhere then mark here as wrong");
					helper.assertTrue(session.orders == null && session.watch == null, "Unknown mark kept the queue");
					PrivateCompanionManager.handleChat(owner, "shadow, go to camp then mark here as arrived");
					helper.assertTrue(session.watch != null && session.watch.walking(), "No monitored path");
					var queue = session.orders;
					PrivateCompanionManager.handleChat(owner, "shadow, where is the next watch post?");
					helper.assertTrue(session.orders == queue && session.watch.walking(), "Directions interrupted the walk");
					session.orders.tick(owner, session, owner.level().getServer().getTickCount() + 6);
					helper.assertTrue(ShadowCompanionStore.get(owner).places().find("arrived").isEmpty(),
							"Follow-up ran before actual arrival");
				}).thenWaitUntil(() -> {
					PrivateCompanionManager.tickPlayer(owner, owner.level().getServer().getTickCount());
					helper.assertTrue(ShadowCompanionStore.get(owner).places().find("arrived").isPresent(),
							"No arrival at " + camp + " from " + session.body.position()
									+ ", path done=" + session.body.getNavigation().isDone()
									+ ", watch=" + (session.watch != null) + ", orders=" + (session.orders != null));
				}).thenExecute(() -> {
					helper.assertTrue(session.body.distanceToSqr(camp) <= 4, "False arrival");
					PrivateCompanionManager.dismiss(owner);
				}).thenSucceed();
	}

	@GameTest
	public void watchGuardsThePostUntilCancelled(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var session = PrivateCompanionManager.session(owner.getUUID());
			session.body.setPos(owner.position());
			checkHiddenBody(helper, owner, session.body);
			PrivateCompanionManager.handleChat(owner, "shadow, protect this village while I'm gone");
			helper.assertTrue(session.watch != null, "Watch did not start");
			for (int x = 5; x <= 11; x++) for (int y = 1; y <= 3; y++)
				helper.setBlock(new BlockPos(x, y, 4), Blocks.AIR);
			var threat = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 4));
			var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(5, 1, 3));
			float before = threat.getHealth();
			session.watch.tick(owner, session, owner.level().getServer().getTickCount());
			helper.assertTrue(threat.getHealth() < before, "Guard left the monster alone");
			helper.assertTrue(villager.getHealth() == villager.getMaxHealth(), "Guard hurt a bystander");
			PrivateCompanionManager.handleChat(owner, "shadow, report in");
			helper.assertTrue(session.watch != null, "Question ended the watch");
			PrivateCompanionManager.handleChat(owner, "shadow, end your watch");
			helper.assertTrue(session.watch == null && session.body.getNavigation().isDone(), "Watch continued after cancellation");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	private static void checkHiddenBody(GameTestHelper helper, ServerPlayer owner, ShadowCompanionEntity body) {
		var zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 4));
		zombie.setTarget(body);
		helper.assertTrue(zombie.getTarget() == body, "Revealed Shadow was not a valid target");
		body.igniteForSeconds(5);
		body.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
		PrivateCompanionManager.handleChat(owner, "shadow, hide yourself");
		helper.assertTrue(zombie.getTarget() == null && !zombie.canAttack(body)
				&& !body.canBeHitByProjectile() && !body.isAttackable() && !body.isPickable()
				&& !body.isPushable() && !body.canPickUpLoot() && body.isIgnoringBlockTriggers()
				&& !body.isPreventingPlayerRest(helper.getLevel(), owner), "Hidden Shadow interfered with the world");
		var motion = body.getDeltaMovement();
		body.push(1, 1, 1);
		body.knockback(1, 1, 0, zombie.damageSources().mobAttack(zombie), 5);
		body.setNoGravity(false);
		body.setInvisible(false);
		body.igniteForSeconds(5);
		body.setTicksFrozen(100);
		helper.assertTrue(body.isInvisible() && body.isNoGravity() && body.getDeltaMovement().equals(motion)
				&& !body.isOnFire() && body.getTicksFrozen() == 0 && !body.isAffectedByPotions()
				&& !body.hasEffect(MobEffects.POISON) && !body.addEffect(new MobEffectInstance(MobEffects.POISON, 60))
				&& !body.hurtServer(helper.getLevel(), body.damageSources().fellOutOfWorld(), 20),
				"A hidden projection was affected by the environment");
		var shields = com.powers.power.state.MagicShieldManager.global();
		var session = PrivateCompanionManager.session(owner.getUUID());
		session.lastOrderTarget = zombie.getUUID();
		var followUp = new ShadowRequest(true, ShadowRequest.Kind.ATTACK, "Zombie", 1,
				ShadowRequest.Range.AUTO, "finish him off", "");
		int energy = body.energy();
		PrivateCompanionManager.handleChat(owner, "shadow, shield me");
		int after = body.energy();
		helper.assertTrue(after < energy && shields.active(owner.getUUID(), helper.getLevel().getServer().getTickCount()),
				"Hidden Shadow did not spend its own energy to ward the owner");
		PrivateCompanionManager.handleChat(owner, "shadow, shield me");
		helper.assertTrue(body.energy() == after, "An existing ward was charged twice");
		shields.remove(owner.getUUID());
		helper.assertTrue(ShadowOrderTarget.attack(owner, body, followUp).target() == zombie,
				"Shielding the owner replaced the last combat mark");
		PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
		zombie.setTarget(body);
		helper.assertTrue(zombie.getTarget() == body && body.isPickable() && body.canBeHitByProjectile()
				&& !body.isNoGravity() && body.isAffectedByPotions() && !body.isInvisible(),
				"Reveal failed to restore the same physical body");
		zombie.discard();
		helper.assertTrue("lost_mark".equals(ShadowOrderTarget.attack(owner, body, followUp).failure()),
				"A follow-up silently redirected to a different target");
	}

	@GameTest(padding = 48)
	public void twoPlayersCanRevokeTracking(GameTestHelper helper) {
		var level = helper.getLevel();
		// The template wall crosses the eastward track. Establish an open sightline before adding the test wall.
		for (int x=1; x<=13; x++) for (int z=1; z<=7; z++) for (int y=1; y<=4; y++)
			helper.setBlock(new BlockPos(x,y,z), Blocks.AIR);
		try (var observer = connect(level, "Watcher"); var guest = connect(level, "Finch")) {
			var owner = observer.player();
			var seen = guest.player();
			var center = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(6, 1, 6)));
			owner.setPos(center);
			owner.addTag(SkillSystem.DARKNESS_TAG);
			com.powers.player.PlayerPowers.get(owner).setDarknessLevel(owner, 8);
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			seen.setPos(center.add(-4, 0, 0));
			PrivateCompanionManager.handleChat(owner, "shadow, reveal yourself");
			int tick = level.getServer().getTickCount();
			PrivateCompanionManager.tickPlayer(owner, tick);
			var session = PrivateCompanionManager.session(owner.getUUID());
			session.body.setPos(center);
			var replies = BossControlResponseGameTests.capture(owner);
			var other = BossControlResponseGameTests.capture(seen);
			helper.assertTrue(ShadowSenses.bearing(session.body, center.add(1, 0, 0)).equals("1 block east of me.")
					&& ShadowSenses.bearing(session.body, center.add(0, -3, 0)).equals("3 blocks below me."),
					"Misleading close or vertical bearing");
			owner.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,
					net.minecraft.world.item.Items.SPYGLASS.getDefaultInstance());
			PrivateCompanionManager.handleChat(owner, "shadow, what am I holding?");
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("spyglass")),
					"Revealed Shadow ignored the actual equipment");
			helper.assertTrue(other.stream().noneMatch(packet -> packet.content().getString().contains("spyglass")),
					"Revealed Shadow exposed the owner’s equipment");
			replies.clear();
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, false);
			PrivateCompanionManager.handleChat(owner, "shadow, follow Finch");
			helper.assertTrue(session.watch == null, "Followed a player who withheld locator consent");
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, true);
			PrivateCompanionManager.handleChat(owner, "shadow, guard here");
			var post = session.watch;
			helper.assertTrue(post != null, "Location watch failed");
			PlayerPowers.get(owner).discoverRealmMemory("bellwake_watch_red");
			other.clear();
			PrivateCompanionManager.handleChat(owner, "Shadow, where is the Blue watch?");
			PrivateCompanionManager.handleChat(owner, "Shadow, which bells are linked?");
			helper.assertTrue(session.watch == post && replies.stream().anyMatch(p -> p.content().getString()
					.contains(com.powers.realm.WatchPost.ORCHID.directions())) && replies.stream().anyMatch(
					p -> p.content().getString().contains("1/7 bells across Middleworld. Red.")), "Missing private watch report");
			helper.assertTrue(other.isEmpty(), "Revealed Shadow exposed a watch question or its answer");
			PrivateCompanionManager.handleChat(owner, "shadow, track Finch and tell me when they move");
			helper.assertTrue(session.watch != null && session.watch != post, "Tracking did not replace guard duty");
			seen.setPos(center.add(5, 0, 0));
			session.watch.tick(owner, session, tick + 100);
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("Finch moved. 5 blocks east")),
					"Movement report did not match the actual player " + replies.stream().map(p -> p.content().getString()).toList());
			helper.assertTrue(other.stream().noneMatch(packet -> packet.content().getString().contains("Finch")),
					"Revealed Shadow broadcast a private tracking order");
			replies.clear();
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, false);
			seen.setPos(center.add(-5, 0, 0));
			PrivateCompanionManager.handleChat(owner, "shadow, report in");
			session.watch.tick(owner, session, tick + 200);
			helper.assertTrue(session.watch == null && session.body.getNavigation().isDone(),
					"Lost consent did not clear the pursuit");
			helper.assertTrue(replies.stream().noneMatch(packet -> packet.content().getString().contains("west")),
					"Lost consent still leaked the new bearing");
			PlayerPowers.get(seen).setConsent(ConsentKind.LOCATOR, true);
			PrivateCompanionManager.handleChat(owner, "shadow, track Finch");
			helper.assertTrue(session.watch != null, "A new order could not start after consent was restored");
			PrivateCompanionManager.handleChat(owner, "shadow, stop tracking");
			helper.assertTrue(session.watch == null, "Owner cancellation left the watch active");

			seen.setPos(center.add(5, 0, 0));
			PlayerPowers.get(seen).setConsent(ConsentKind.COMPANION, false);
			PrivateCompanionManager.handleChat(owner, "shadow, escort Finch");
			helper.assertTrue(session.watch == null, "Locator consent alone allowed a combat escort");
			PlayerPowers.get(seen).setConsent(ConsentKind.COMPANION, true);
			PrivateCompanionManager.handleChat(owner, "shadow, follow Finch and protect them");
			helper.assertTrue(session.watch != null && session.orders == null, "Escort split into unrelated commands");
			var idle = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(11, 1, 5));
			var stalker = helper.spawn(EntityTypes.HUSK, new BlockPos(11, 1, 3));
			stalker.setTarget(seen);
			int energy = session.body.energy();
			session.watch.tick(owner, session, tick);
			helper.assertTrue(stalker.getHealth() < stalker.getMaxHealth() && session.body.energy() < energy,
					"Escort failed to intercept the mob targeting Finch before its first strike");
			helper.assertTrue(idle.getHealth() == idle.getMaxHealth() && seen.getHealth() == seen.getMaxHealth(),
					"Escort hit the nearer idle mob or its charge");
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("after Finch.")),
					"Escort omitted its interception report");
			replies.clear();
			var shooter = helper.spawn(EntityTypes.SKELETON, new BlockPos(12, 1, 6));
			shooter.setTarget(owner);
			for (int y = 1; y <= 4; y++) helper.setBlock(new BlockPos(8, y, 6), Blocks.STONE);
			session.watch.tick(owner, session, tick + 20);
			session.watch.tick(owner, session, tick + 40);
			helper.assertTrue(replies.stream().filter(packet -> packet.content().getString().contains("lost sight of Finch")).count() == 1,
					"Occlusion should cause one warning, not repeated position updates");
			PrivateCompanionManager.handleChat(owner, "shadow, report in");
			helper.assertTrue(replies.stream().noneMatch(packet -> packet.content().getString().contains("east")),
					"Reported the player's bearing through a wall");
			PrivateCompanionManager.handleChat(owner, "shadow, who is coming for me?");
			helper.assertTrue(replies.stream().anyMatch(packet -> {
				String text = packet.content().getString();
				return text.contains("coming for you") && text.contains("6 blocks east") && text.contains("blocks my view");
			}), "Shadow missed the active threat behind cover in favour of a closer idle mob");
			for (int y = 1; y <= 4; y++) helper.setBlock(new BlockPos(8, y, 6), Blocks.AIR);
			session.watch.tick(owner, session, tick + 60);
			helper.assertTrue(replies.stream().anyMatch(packet -> packet.content().getString().contains("Finch is back in sight")),
					"Escort failed to resume when sight returned");
			replies.clear();
			for (int y = 1; y <= 4; y++) helper.setBlock(new BlockPos(8, y, 6), Blocks.STONE);
			session.watch.tick(owner, session, tick + 80);
			helper.assertTrue(replies.isEmpty(), "Brief second obstruction repeated the warning");
			seen.setPos(center.add(-5, 0, 0));
			session.watch.tick(owner, session, tick + 100);
			session.watch.tick(owner, session, tick + 160);
			helper.assertTrue(replies.stream().filter(packet -> packet.content().getString().contains("Finch moved. 5 blocks west")).count() == 1,
					"Brief cover swallowed the change of direction");
			PlayerPowers.get(seen).setConsent(ConsentKind.COMPANION, false);
			idle.setTarget(seen);
			session.watch.tick(owner, session, tick + 180);
			helper.assertTrue(session.watch == null && idle.getHealth() == idle.getMaxHealth(),
					"Revoked escort continued to fight");
			helper.assertTrue(other.stream().noneMatch(packet -> packet.content().getString().contains("Finch")),
					"Escort orders or reports leaked into public chat");
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void aWhisperNeverGivesShadowAway(GameTestHelper helper) {
		var level=helper.getLevel();
		try (var host=connect(level,"Vesper"); var guest=connect(level,"Rook")) {
			var owner=host.player();
			var friend=guest.player();
			owner.addTag(SkillSystem.DARKNESS_TAG);
			PlayerPowers.get(owner).setDarknessLevel(owner,8);
			owner.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			owner.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2,1,2))));
			helper.assertFalse(PrivateCompanionManager.handleChat(owner,"Can anyone hear you?"),"Captured unrelated chat before focus");
			PrivateCompanionManager.handleChat(owner,"Shadow, reveal yourself");
			int tick=level.getServer().getTickCount();
			PrivateCompanionManager.tickPlayer(owner,tick);
			var body=PrivateCompanionManager.session(owner.getUUID()).body;
			clearArena(helper,owner,body);
			friend.setPos(owner.position().add(7,0,0));
			owner.setXRot(0);
			owner.setYRot(-90);
			owner.setYHeadRot(-90);
			friend.setXRot(0);
			friend.setYRot(90);
			friend.setYHeadRot(90);
			PlayerPowers.get(friend).setConsent(ConsentKind.LOCATOR,true);
			var replies=BossControlResponseGameTests.capture(owner);
			var overheard=BossControlResponseGameTests.capture(friend);
			var history=ShadowCompanionStore.get(owner).memory().turns();
			var timeline=ShadowChatContext.snapshot(owner,tick);
			helper.assertTrue(PrivateCompanionManager.handleChat(owner,"Shadow, who can see you?"),"Did not consume a whisper");
			helper.assertTrue(replies.size()==1 && replies.getFirst().content().getString().contains("Rook"),"Missed the visible witness");
			friend.setInvisible(true);
			helper.assertTrue(PrivateCompanionManager.handleChat(owner,"Who can see you?"),"Follow-up would have reached public chat");
			helper.assertTrue(replies.size()==2 && !replies.getLast().content().getString().contains("Rook"),"Named an invisible player");
			friend.setInvisible(false);
			helper.setBlock(new BlockPos(5,2,2),Blocks.STONE);
			PrivateCompanionManager.handleChat(owner,"Shadow, who can see you?");
			helper.assertTrue(replies.size()==3 && !replies.getLast().content().getString().contains("Rook"),"Named a player behind a wall");
			helper.assertTrue(PrivateCompanionManager.handleChat(owner,"Can my friend hear you?"),"Shared an audience question");
			helper.assertTrue(replies.getLast().content().getString().contains("everyone"),"Missed public replies while revealed");
			PrivateCompanionManager.handleChat(owner,"Shadow, can I borrow your eyes?");
			helper.assertTrue(!ShadowSight.active(owner) && body.revealed(),"A question changed the view or body");
			helper.assertTrue(overheard.isEmpty() && ShadowChatContext.snapshot(owner,tick).equals(timeline)
					&& ShadowCompanionStore.get(owner).memory().turns().equals(history),"Leaked a private question or its answer");
			PrivateCompanionManager.handleChat(owner,"Shadow, hide");
			overheard.clear();
			PrivateCompanionManager.handleChat(owner,"Shadow, am I imagining you?");
			helper.assertTrue(replies.getLast().content().getString().contains("Only you") && !body.revealed(),"Wrong hidden state");
			PrivateCompanionManager.dismiss(owner);
			PrivateCompanionManager.handleChat(owner,"Shadow, are you in the blade?");
			helper.assertTrue(replies.getLast().content().getString().contains("blade") && !PrivateCompanionManager.requested(owner.getUUID())
					&& PrivateCompanionManager.session(owner.getUUID())==null && overheard.isEmpty(),"Checking the blade recalled Shadow or leaked chat");
		}
		helper.succeed();
	}

	private record Guest(ServerPlayer player, EmbeddedChannel channel) implements AutoCloseable {
		@Override public void close() {
			player.level().getServer().getPlayerList().remove(player);
			channel.finishAndReleaseAll();
		}
	}

	private static Guest connect(ServerLevel level, String name) {
		var profile = new GameProfile(UUID.randomUUID(), name);
		var cookie = CommonListenerCookie.createInitial(profile, false);
		var player = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var channel = new EmbeddedChannel(connection);
		level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		return new Guest(player, channel);
	}

	@GameTest(padding = 48)
	public void huntKeepsOriginalVisibleMobsAndWaitsBeforeRecall(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var session = PrivateCompanionManager.session(owner.getUUID());
			var body = session.body;
			clearArena(helper, owner, body);
			var first = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(8, 1, 2));
			var second = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(11, 1, 5));
			var behind = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
			var hidden = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(8, 1, 4));
			hidden.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 400));
			var sheep = helper.spawn(EntityTypes.SHEEP, new BlockPos(8, 1, 6));
			PrivateCompanionManager.handleChat(owner, "Shadow, use your darkness powers to kill every zombie I can see then come back");
			helper.assertTrue(session.hunt.active() && body.getTarget() == first && session.orders != null,
					"Could not acquire the visible group with the crosshair target first");
			int start = owner.level().getServer().getTickCount();
			session.orders.tick(owner, session, start + 6);
			helper.assertTrue(body.getTarget() == first, "The next step cut the hunt short");
			var late = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 3));
			int phase = Math.floorMod((int) session.id - start, 10);
			for (int t = start + phase; t < start + 90 && session.hunt.active(); t += 5)
				PrivateCompanionManager.tickPlayer(owner, t);
			helper.assertTrue(first.isDeadOrDying() && second.isDeadOrDying() && !session.hunt.active(),
					"An accepted order failed to defeat both visible mobs. " + session.hunt.report(start + 90)
					+ " HP " + first.getHealth() + "/" + second.getHealth() + " " + session.battle.recall(start + 90));
			helper.assertTrue(List.of(behind, hidden, sheep, late).stream().allMatch(e -> e.getHealth() == e.getMaxHealth()),
					"Hit a hidden, late, or unrelated entity");
			helper.assertTrue(session.orders != null, "Lost the promised return");
			session.orders.tick(owner, session, start + 100);
			helper.assertTrue(body.getTarget() == null && owner.distanceToSqr(body) < 16, "Did not return to the owner");
			PrivateCompanionManager.handleChat(owner, "Shadow, how many are left?");
			String response = ShadowCompanionStore.get(owner).memory().turns().getLast().shadow();
			helper.assertTrue(response.contains("None left") && response.contains("both"),
					"Recall forgot the completed hunt or counted bystanders: " + response);
			helper.assertTrue(session.hunt.answer("How many are left?", start + 500).isEmpty(),
					"An expired hunt still answered a follow-up");
			session.hunt.mark(owner, body, "cows", start + 120);
			helper.assertTrue(session.hunt.answer("How many are left?", start + 121).isEmpty(),
					"A new search inherited the previous hunt's kills");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}

	@GameTest(padding = 48)
	public void huntRejectsWallsStaleMarksSuppressorsAndStops(GameTestHelper helper) {
		var owner = setup(helper);
		try {
			var session = PrivateCompanionManager.session(owner.getUUID());
			var body = session.body;
			clearArena(helper, owner, body);
			var covered = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(9, 1, 2));
			for (int y = 1; y <= 3; y++) helper.setBlock(new BlockPos(6, y, 2), Blocks.STONE);
			PrivateCompanionManager.handleChat(owner, "shadow, kill the mobs in front of me");
			helper.assertTrue(!session.hunt.active(), "Selected through stone");
			var open = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(6, 1, 5));
			PrivateCompanionManager.handleChat(owner, "shadow, mark the zombies I can see");
			helper.assertTrue(!session.hunt.active(), "Marking is not permission to attack");
			var late = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(5, 1, 2));
			PrivateCompanionManager.handleChat(owner, "shadow, deal with them");
			helper.assertTrue(body.getTarget() == open, "The new arrival replaced a mark");
			PrivateCompanionManager.handleChat(owner, "shadow, leave them alone");
			helper.assertTrue(body.getTarget() == null && !session.hunt.active(), "Stop left an active group");
			int now = owner.level().getServer().getTickCount();
			helper.assertTrue(session.hunt.answer("Are they dead?", now).isEmpty(), "Stopping the hunt invented a kill");
			session.hunt.mark(owner, body, "zombies", now - 400);
			PrivateCompanionManager.handleChat(owner, "shadow, kill them");
			helper.assertTrue(!session.hunt.active(), "Expired marks fell through to the nearest mob");
			PrivateCompanionManager.handleChat(owner, "shadow, take out the two closest zombies");
			helper.assertTrue(session.hunt.active(), "Could not resolve a quantity");
			owner.getInventory().setItem(7, net.minecraft.world.item.Items.AMETHYST_SHARD.getDefaultInstance());
			PrivateCompanionManager.tickPlayer(owner, now + Math.floorMod((int) session.id - now, 10));
			helper.assertTrue(!session.hunt.active() && open.getHealth() == open.getMaxHealth()
					&& late.getHealth() == late.getMaxHealth() && covered.isAlive(), "Amethyst failed to interrupt a hunt");
		} finally {
			PrivateCompanionManager.dismiss(owner);
		}
		helper.succeed();
	}
}
