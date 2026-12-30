package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.animation.CastingPoseService;
import com.powers.entity.FirstVessel;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.crystals.ModeCrystalAbility;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;
import java.util.List;

import static com.powers.PowersItems.RAINBOW_CRYSTAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class RainbowRescueGameTests {
	private static final BlockPos THRONE = new BlockPos(3,50,7);
	private static final BlockPos MARK = THRONE.north(6);

	@GameTest(padding=32)
	public void fusedCrystalRequiresAllFaresAndTheRightMode(GameTestHelper h) {
		var vessel = vessel(h);
		var player = pilot(h,0);
		var wheel = (ModeCrystalAbility) CrystalPowerRegistry.get(RAINBOW_CRYSTAL);
		var data = PlayerPowers.get(player);
		int energy = data.energy();
		player.setItemInHand(MAIN_HAND,RAINBOW_CRYSTAL.getDefaultInstance());
		for (var k : ColourKingdom.ALL) if (k!=ColourKingdom.VIOLET) data.discoverRealmMemory(SevenFares.key(k));
		h.assertFalse(answer(vessel,player),"Six fares unlocked Rainbow");
		data.discoverRealmMemory(SevenFares.key(ColourKingdom.VIOLET));
		for (var k : ColourKingdom.ALL) {
			var hand = k.ordinal()%2==0 ? MAIN_HAND : OFF_HAND;
			player.setItemInHand(hand==MAIN_HAND ? OFF_HAND : MAIN_HAND,ItemStack.EMPTY);
			player.setItemInHand(hand,RAINBOW_CRYSTAL.getDefaultInstance());
			h.assertTrue(wheel.selectMode(player,wheel.modeIds().indexOf(KingdomAnswers.mode(k))),"Missing mode for "+k);
			for (var other : ColourKingdom.ALL) if (other!=k)
				h.assertFalse(KingdomAnswers.answer(h.getLevel(),vessel,player,KingdomAnswers.gift(other)),"Wrong hue "+k);
			h.assertTrue(KingdomAnswers.answer(h.getLevel(),vessel,player,KingdomAnswers.gift(k)),"No self parry "+k);
			h.assertTrue(cooling(player) && player.getItemInHand(hand).is(RAINBOW_CRYSTAL),"Missing recovery or spent stone");
			h.assertFalse(KingdomAnswers.answer(h.getLevel(),vessel,player,KingdomAnswers.gift(k)),"Repeated "+k);
			reset(player);
		}
		wheel.selectMode(player,0);
		h.assertTrue(data.energy()==energy,"Parry cast the mode");
		h.assertFalse(KingdomAnswers.answer(h.getLevel(),vessel,player,"world_suture")
				|| KingdomAnswers.answer(h.getLevel(),vessel,player,"last_firmament"),"Skipped a storm seal");
		ActivationCooldowns.start(player,wheel,50);
		h.assertFalse(answer(vessel,player),"Ignored surface recovery");
		ActivationCooldowns.restore(player,wheel,0);
		ActivationCooldowns.start(player,wheel.selectedAbility(player),50);
		h.assertFalse(answer(vessel,player),"Ignored underlying recovery");
		TestingOverrides.setCooldownsDisabled(player.getUUID(),true);
		h.assertTrue(answer(vessel,player) && !cooling(player),"Testing recovery override lost");
		player.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertFalse(answer(vessel,player),"Testing bypassed suppression");
		h.succeed();
	}

	@GameTest(padding=32)
	public void nearestConsentingRescuerInterceptsTheActualStolenGift(GameTestHelper h) throws Exception {
		var boss = vessel(h);
		var target = pilot(h,0);
		var far = pilot(h,6);
		var near = pilot(h,3);
		for (var p : List.of(far,near)) {
			for (var k : ColourKingdom.ALL) PlayerPowers.get(p).discoverRealmMemory(SevenFares.key(k));
			p.setItemInHand(p==near ? OFF_HAND : MAIN_HAND,RAINBOW_CRYSTAL.getDefaultInstance());
		}
		target.setShiftKeyDown(false);
		h.assertFalse(answer(boss,target),"Helped a standing stranger");
		target.setShiftKeyDown(true);
		PlayerPowers.get(target).discoverRealmMemory(SevenFares.key(ColourKingdom.RED));
		target.setItemInHand(MAIN_HAND,PowersItems.RED_CRYSTAL.getDefaultInstance());
		h.assertTrue(answer(boss,target) && target.getCooldowns().isOnCooldown(target.getMainHandItem())
				&& !cooling(near) && !cooling(far),"Stole a valid personal counter");
		target.setItemInHand(MAIN_HAND,ItemStack.EMPTY);

		// The production wind-up locks a target and consumes one cast interval at release.
		boss.setTarget(target);
		PlayerPowers.get(target).setSlots(target,List.of("powers:fireball","powers:flight","powers:forcefield"));
		var windup = FirstVessel.class.getDeclaredMethod("castStolenPower",ServerLevel.class,ServerPlayer.class);
		var release = FirstVessel.class.getDeclaredMethod("customServerAiStep",ServerLevel.class);
		windup.setAccessible(true);
		release.setAccessible(true);
		h.assertTrue((boolean)windup.invoke(boss,h.getLevel(),target),"Failed to steal Fireball");
		boss.tickCount += 30;
		release.invoke(boss,h.getLevel());
		h.assertTrue(cooling(near) && !cooling(far) && !cooling(target),"More than one responder or wrong priority");
		var ledger = FirstVessel.class.getDeclaredField("lastActionAt");
		ledger.setAccessible(true);
		h.assertTrue(Integer.valueOf(boss.tickCount).equals(((java.util.Map<?,?>)ledger.get(boss)).get("fireball")),
				"Rescued cast refunded the Vessel");
		h.assertTrue(answer(boss,target) && cooling(far),"Cooling guard blocked a ready one");
		reset(near);
		near.setItemInHand(MAIN_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		h.assertFalse(answer(boss,target) || cooling(near),"Suppressed rescuer intervened");
		near.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		var wheel=(ModeCrystalAbility)CrystalPowerRegistry.get(RAINBOW_CRYSTAL);
		target.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		for (var colour:List.of(ColourKingdom.ORANGE,ColourKingdom.VIOLET)) {
			h.assertTrue(wheel.selectMode(near,wheel.modeIds().indexOf(KingdomAnswers.mode(colour))),"Could not arm guard");
			h.assertFalse(KingdomAnswers.answer(h.getLevel(),boss,target,KingdomAnswers.gift(colour)) || cooling(near),
					"A throw already stopped by amethyst cost an ally their crystal");
		}
		wheel.selectMode(near,0);
		h.assertTrue(answer(boss,target) && cooling(near),"Amethyst alone does not stop fireballs");
		target.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		reset(near);
		near.setShiftKeyDown(false);
		h.assertFalse(answer(boss,target),"Standing ally intervened");
		near.setShiftKeyDown(true);
		move(h,near,9);
		h.assertFalse(answer(boss,target),"Out-of-range rescuer intervened");
		move(h,near,4);
		var wall = MARK.east(2).above();
		h.setBlock(wall,Blocks.STONE);
		try {
			h.assertFalse(answer(boss,target),"Rescued through a wall");
		} finally {
			h.setBlock(wall,Blocks.AIR);
		}
		String claim = "rainbow_guard_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| !q.position().equals(target.blockPosition())),"Claim conflict");
		try {
			h.assertFalse(answer(boss,target),"Rescued across a protected threshold");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}

		var board = h.getLevel().getServer().getScoreboard();
		String suffix = near.getUUID().toString().substring(0,10);
		var team = board.addPlayerTeam("a"+suffix);
		var rival = board.addPlayerTeam("b"+suffix);
		try {
			board.addPlayerToTeam(target.getScoreboardName(),team);
			board.addPlayerToTeam(near.getScoreboardName(),rival);
			h.assertFalse(answer(boss,target),"Crouching admitted a rival");
			board.addPlayerToTeam(near.getScoreboardName(),team);
			target.setShiftKeyDown(false);
			h.assertTrue(answer(boss,target) && cooling(near),"Standing teammate not protected");
			reset(near);
			target.setLastHurtByMob(near);
			h.assertFalse(answer(boss,target),"Recent attacker counted as an ally");
		} finally {
			board.removePlayerTeam(rival);
			board.removePlayerTeam(team);
		}
		spyglass(h,boss,target,near,windup,release,(java.util.Map<?,?>)ledger.get(boss));
		h.succeed();
	}

	// The stolen ward makes failure observable without inflicting damage on the pilot.
	private static void spyglass(GameTestHelper h, FirstVessel boss, ServerPlayer p, ServerPlayer other,
			Method windup, Method release, java.util.Map<?,?> ledger) throws Exception {
		var data=PlayerPowers.get(p);
		data.setSlots(p,List.of("powers:forcefield","powers:flight","powers:fireball"));
		var glass=Items.SPYGLASS.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,glass);
		p.startUsingItem(MAIN_HAND);
		var aim=boss.position().subtract(p.position());
		float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
		p.setYRot(yaw);
		var messages=BossControlResponseGameTests.capture(p);
		var witnesses=BossControlResponseGameTests.capture(other);
		failedReading(h,boss,p,windup,release,"A player without the chamber lesson stopped theft");
		data.discoverRealmMemory(StolenFace.COMPLETE);
		p.setYRot(yaw+90);
		failedReading(h,boss,p,windup,release,"A raised glass alone stopped theft");
		p.setYRot(yaw);
		var origin=p.position();
		p.setPos(boss.position().subtract(aim.normalize().scale(24.1)));
		failedReading(h,boss,p,windup,release,"The near edge of a distant hitbox extended the range");
		p.setPos(origin);
		var bystander=other.position();
		other.setPos(origin.add(aim.scale(.5)));
		failedReading(h,boss,p,windup,release,"Read through the wrong subject");
		other.setPos(bystander);
		p.setItemInHand(OFF_HAND,PowersItems.LIGHT_CRYSTAL.getDefaultInstance());
		failedReading(h,boss,p,windup,release,"Crystal sight also answered theft");
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		failedReading(h,boss,p,windup,release,"Carried amethyst allowed the counter");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var wall=MARK.south(3).above();
		h.setBlock(wall,Blocks.STONE);
		try {
			failedReading(h,boss,p,windup,release,"Read the caster through a wall");
		} finally {
			h.setBlock(wall,Blocks.AIR);
		}
		var session=java.util.UUID.randomUUID();
		h.assertTrue(MindSessionManager.acquire(session,MindSessionManager.Kind.POSSESSION,other.getUUID(),List.of(
				new MindSessionManager.Participant(other.getUUID(),MindSessionManager.Role.OWNER),
				new MindSessionManager.Participant(p.getUUID(),MindSessionManager.Role.HOST))).accepted(),"Busy pilot");
		try {
			failedReading(h,boss,p,windup,release,"Possession borrowed the victim's counter");
		} finally {
			MindSessionManager.release(session);
		}
		String claim="spyglass_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.OBSERVE
				|| !q.position().equals(boss.blockPosition())),"Claim conflict");
		try {
			failedReading(h,boss,p,windup,release,"A protected caster was read");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		p.stopUsingItem();
		boss.tickCount+=200;
		messages.clear();
		h.assertTrue((boolean)windup.invoke(boss,h.getLevel(),p),"No committed ward");
		String cue="boss.powers.first_vessel.spyglass_cue";
		h.assertTrue(messages.stream().anyMatch(packet->packet.overlay()
				&& packet.content().getContents() instanceof TranslatableContents t && cue.equals(t.getKey()))
				&& witnesses.stream().noneMatch(packet->packet.content().getContents() instanceof TranslatableContents t
				&& cue.equals(t.getKey())),"Warning was absent or shared");
		boss.tickCount+=29;
		h.assertTrue(boss.telegraph()!=null && !p.getCooldowns().isOnCooldown(glass),"No time to raise the glass");
		p.startUsingItem(MAIN_HAND);
		boss.tickCount++;
		release.invoke(boss,h.getLevel());
		h.assertTrue(!boss.hasEffect(MobEffects.RESISTANCE) && p.getCooldowns().isOnCooldown(glass)
				&& Integer.valueOf(boss.tickCount).equals(ledger.get("forcefield")),"Counter refunded or applied the ward");
		p.startUsingItem(MAIN_HAND);
		failedReading(h,boss,p,windup,release,"Reused a cooling glass");
	}

	@GameTest(padding=32)
	public void jumpAnswersOnlyTheWarnedTheftAndSharesSpyglassRecovery(GameTestHelper h) throws Exception {
		var boss=vessel(h);
		var p=pilot(h,0);
		var other=pilot(h,4);
		var data=PlayerPowers.get(p);
		data.setSlots(p,List.of("powers:forcefield","powers:flight","powers:fireball"));
		data.discoverRealmMemory(StolenFace.COMPLETE);
		data.discoverRealmMemory(WitnessLesson.LODGE);
		boss.setTarget(p);
		var windup=FirstVessel.class.getDeclaredMethod("castStolenPower",ServerLevel.class,ServerPlayer.class);
		var release=FirstVessel.class.getDeclaredMethod("customServerAiStep",ServerLevel.class);
		windup.setAccessible(true);
		release.setAccessible(true);
		var messages=BossControlResponseGameTests.capture(p);
		var witnesses=BossControlResponseGameTests.capture(other);
		var floor=h.absolutePos(MARK.below());
		var previous=h.getLevel().getBlockState(floor);
		h.setBlock(MARK.below(),Blocks.STONE);
		h.runBeforeTestEnd(()->h.getLevel().setBlockAndUpdate(floor,previous));
		var feet=p.position();
		var aim=boss.position().subtract(feet).normalize();
		float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
		p.setYRot(yaw);
		p.setXRot(5);
		p.setShiftKeyDown(false);
		p.setNoGravity(false);
		p.setOnGround(true);
		Runnable jump=()->{
			p.jumpFromGround();
			p.setPos(feet.add(0,.42,0));
			p.setOnGround(false);
		};
		var glass=Items.SPYGLASS.getDefaultInstance();
		var cooldowns=p.getCooldowns();
		failedReading(h,boss,p,windup,release,"Skipped the crown lesson",jump);
		data.discoverRealmMemory(WitnessLesson.CROWN);
		failedReading(h,boss,p,windup,release,"Standing still answered theft");
		failedReading(h,boss,p,windup,release,"A fall counted as a jump",()->p.setOnGround(false));
		jump.run();
		failedReading(h,boss,p,windup,release,"Jumped before the warning");
		p.setPos(feet);
		p.setDeltaMovement(Vec3.ZERO);
		p.setOnGround(true);
		failedReading(h,boss,p,windup,release,"Landed before release",jump,()->p.setOnGround(true));
		failedReading(h,boss,p,windup,release,"Looked away at release",jump,()->p.setYRot(yaw+90));
		p.setYRot(yaw);
		failedReading(h,boss,p,windup,release,"Left the twelve-block circle",jump,
				()->p.setPos(boss.position().subtract(aim.scale(12.1)).add(0,.42,0)));
		failedReading(h,boss,p,windup,release,"Rearmed before release",jump,
				()->p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance()));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		failedReading(h,boss,p,windup,release,"Shield use still allowed the step",jump,()->{
			p.setItemInHand(OFF_HAND,Items.SHIELD.getDefaultInstance());
			p.startUsingItem(OFF_HAND);
			h.assertTrue(p.isUsingItem(),"Pilot never raised the shield");
		});
		p.stopUsingItem();
		for (var item:List.of(PowersItems.LIGHT_CRYSTAL,Items.AMETHYST_SHARD)) {
			p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			failedReading(h,boss,p,windup,release,"Ignored offhand "+item,jump,
					()->p.setItemInHand(OFF_HAND,item.getDefaultInstance()));
		}
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		String claim="vessel_step_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.OBSERVE
				|| !q.position().equals(boss.blockPosition())),"Claim conflict");
		try {
			failedReading(h,boss,p,windup,release,"Jump read a protected caster",jump);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertFalse(cooldowns.isOnCooldown(glass) || stepMessage(messages,"answer"),"A miss spent recovery or reported success");
		cooldowns.addCooldown(glass,200);
		failedReading(h,boss,p,windup,release,"Jump bypassed glass recovery",jump);
		cooldowns.removeCooldown(cooldowns.getCooldownGroup(glass));
		messages.clear();
		boss.tickCount+=200;
		h.assertTrue((boolean)windup.invoke(boss,h.getLevel(),p) && "forcefield".equals(boss.telegraph().power())
				&& stepMessage(messages,"cue"),"No empty-hand theft warning");
		boss.tickCount+=29;
		release.invoke(boss,h.getLevel());
		h.assertTrue(boss.telegraph()!=null && !cooldowns.isOnCooldown(glass),"Released before the last tick");
		jump.run();
		boss.tickCount++;
		release.invoke(boss,h.getLevel());
		h.assertTrue(boss.telegraph()==null && !boss.hasEffect(MobEffects.RESISTANCE)
				&& stepMessage(messages,"answer") && cooldowns.isOnCooldown(glass),"The jump failed to answer the ward");
		h.assertFalse(stepMessage(witnesses,"cue") || stepMessage(witnesses,"answer"),"Bystander saw the private step");
		p.setPos(feet);
		p.setOnGround(true);
		p.setItemInHand(MAIN_HAND,glass);
		p.startUsingItem(MAIN_HAND);
		failedReading(h,boss,p,windup,release,"A fresh spyglass bypassed jump recovery");
		for (int i=0;i<199;i++) cooldowns.tick();
		h.assertTrue(cooldowns.isOnCooldown(glass),"Recovery ended before ten seconds");
		cooldowns.tick();
		h.assertFalse(cooldowns.isOnCooldown(glass),"Recovery exceeded ten seconds");
		h.succeed();
	}

	private static boolean stepMessage(List<ClientboundSystemChatPacket> packets,String suffix) {
		return packets.stream().anyMatch(q->q.content().getContents() instanceof TranslatableContents t
				&& ("boss.powers.first_vessel.step_"+suffix).equals(t.getKey()));
	}

	private static void failedReading(GameTestHelper h,FirstVessel boss,ServerPlayer p,Method windup,Method release,
			String failure,Runnable... atRelease) throws Exception {
		var start=p.position();
		boss.tickCount+=200;
		h.assertTrue((boolean)windup.invoke(boss,h.getLevel(),p) && "forcefield".equals(boss.telegraph().power()),
				"Ward unavailable");
		boss.tickCount+=29;
		for (var action:atRelease) action.run();
		boss.tickCount++;
		release.invoke(boss,h.getLevel());
		if (atRelease.length>0) {
			p.setPos(start);
			p.setOnGround(true);
			p.setDeltaMovement(Vec3.ZERO);
		}
		h.assertTrue(boss.hasEffect(MobEffects.RESISTANCE),failure);
		boss.removeEffect(MobEffects.RESISTANCE);
		boss.removeEffect(MobEffects.ABSORPTION);
	}

	private static boolean answer(FirstVessel boss,ServerPlayer player) {
		return KingdomAnswers.answer(player.level(),boss,player,"fireball");
	}

	private static boolean cooling(ServerPlayer player) {
		return player.getCooldowns().isOnCooldown(RAINBOW_CRYSTAL.getDefaultInstance());
	}

	private static void reset(ServerPlayer player) {
		var cooldowns = player.getCooldowns();
		cooldowns.removeCooldown(cooldowns.getCooldownGroup(RAINBOW_CRYSTAL.getDefaultInstance()));
	}

	@GameTest(padding=32)
	public void returnShotBracesOnlyTheAimingVictimAndTheStolenWardStillLands(GameTestHelper h) throws Exception {
		var boss=vessel(h);
		var p=pilot(h,0);
		var bystander=pilot(h,3);
		var data=PlayerPowers.get(p);
		data.setSlots(p,List.of("powers:forcefield","powers:flight","powers:fireball"));
		var cast=FirstVessel.class.getDeclaredMethod("castStolenPower",ServerLevel.class,ServerPlayer.class);
		var release=FirstVessel.class.getDeclaredMethod("customServerAiStep",ServerLevel.class);
		cast.setAccessible(true);
		release.setAccessible(true);
		float yaw=(float)Math.toDegrees(Math.atan2(p.getX()-boss.getX(),boss.getZ()-p.getZ()));
		for (var archer:List.of(p,bystander)) {
			archer.setItemInHand(MAIN_HAND,Items.BOW.getDefaultInstance());
			archer.setItemInHand(OFF_HAND,new net.minecraft.world.item.ItemStack(Items.ARROW,8));
			archer.setShiftKeyDown(false);
			archer.setYRot(yaw);
			archer.setXRot(4);
		}
		PlayerPowers.get(bystander).discoverRealmMemory(ReturnShot.KEY);
		bystander.startUsingItem(MAIN_HAND);
		for (String test:List.of("untrained","short","back","amethyst","release","hit")) {
			if (!test.equals("untrained")) data.discoverRealmMemory(ReturnShot.KEY);
			p.setYRot(test.equals("back")?yaw+90:yaw);
			boss.tickCount+=240;
			boss.removeEffect(MobEffects.RESISTANCE);
			boss.setTarget(p);
			h.assertTrue((boolean)cast.invoke(boss,h.getLevel(),p),"Missing windup "+test);
			p.startUsingItem(MAIN_HAND);
			for (int i=0;i<(test.equals("short")?11:15);i++) {
				p.doTick();
				bystander.doTick();
			}
			if (test.equals("release")) p.stopUsingItem();
			if (test.equals("amethyst")) p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
			data.transferEnergyBalance(20);
			int before=data.energy();
			boss.tickCount+=36;
			release.invoke(boss,h.getLevel());
			boolean learned=test.equals("hit");
			h.assertTrue(p.hasEffect(MobEffects.RESISTANCE)==learned && data.energy()==before+(learned?25:0),
					"Wrong return at "+test+" with "+p.getTicksUsingItem()+" ticks and "+data.energy()+" energy");
			h.assertFalse(bystander.hasEffect(MobEffects.RESISTANCE),"Returned to someone else");
			h.assertTrue(boss.hasEffect(MobEffects.RESISTANCE),"Stole back the Vessel's spell at "+test);
			if (learned) h.assertTrue(p.isUsingItem() && p.getEffect(MobEffects.RESISTANCE).getAmplifier()==1,"Dropped bow or wrong resistance");
			p.stopUsingItem();
			p.setItemInHand(OFF_HAND,new net.minecraft.world.item.ItemStack(Items.ARROW,8));
			com.powers.power.AmethystDampening.update(p);
		}
		h.succeed();
	}

	private static FirstVessel vessel(GameTestHelper h) {
		var boss = h.spawn(PowersEntities.FIRST_VESSEL,THRONE);
		boss.setNoAi(true);
		boss.setNoGravity(true);
		h.runBeforeTestEnd(() -> {
			CastingPoseService.clear(boss);
			boss.discard();
		});
		return boss;
	}

	private static ServerPlayer pilot(GameTestHelper h,int offset) {
		var p = RiteTestPilot.survival(h);
		p.setNoGravity(true);
		move(h,p,offset);
		p.setShiftKeyDown(true);
		h.runBeforeTestEnd(() -> TestingOverrides.clear(p.getUUID()));
		return p;
	}

	private static void move(GameTestHelper h,ServerPlayer p,int offset) {
		p.snapTo(Vec3.atBottomCenterOf(h.absolutePos(MARK.east(offset))),0,0);
	}
}
