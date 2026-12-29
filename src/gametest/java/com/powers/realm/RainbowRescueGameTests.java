package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.animation.CastingPoseService;
import com.powers.entity.FirstVessel;
import com.powers.gametest.RiteTestPilot;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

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
		h.succeed();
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
