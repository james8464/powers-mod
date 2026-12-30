package com.powers.realm;

import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class LifelineGameTests {
	@GameTest(padding=28)
	public void theHearthLineFindsOnlyAWillingFriendThroughOpenAir(GameTestHelper h) {
		var level=h.getLevel();
		var start=aboveCourt(h);
		var p=angler(h,start);
		var ally=angler(h,start.south(26));
		PlayerPowers.get(ally).setConsent(com.powers.protection.ConsentKind.TELEPORT,true);
		PlayerPowers.get(p).discoverRealmMemory(HearthLine.LEARNED);
		aim(p,ally);
		denied(h,p,ally,"Reached past the 24-block line");
		stand(ally,start.south(24));
		aim(p,ally);
		h.assertTrue(PowerTargeting.raycast(p,24) instanceof EntityHitResult hit && hit.getEntity()==ally,
				"The same ray a player would cast must reach the volunteer");
		ally.setShiftKeyDown(false);
		denied(h,p,ally,"Pulled an unwilling player");
		ally.setShiftKeyDown(true);
		p.setShiftKeyDown(false);
		denied(h,p,ally,"An ordinary cast triggered a rescue");
		p.setShiftKeyDown(true);
		var wall=start.south(7).above();
		var before=level.getBlockState(wall);
		try {
			level.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			h.assertTrue(PowerTargeting.raycast(p,24) instanceof BlockHitResult hit && wall.equals(hit.getBlockPos()),
					"Stone did not block the ray");
			denied(h,p,ally,"The line crossed a wall");
		} finally {
			level.setBlockAndUpdate(wall,before);
		}
		var board=level.getServer().getScoreboard();
		var suffix=p.getUUID().toString().substring(0,8);
		var crew=board.addPlayerTeam("line"+suffix);
		var rival=board.addPlayerTeam("rival"+suffix);
		try {
			board.addPlayerToTeam(p.getScoreboardName(),crew);
			board.addPlayerToTeam(ally.getScoreboardName(),rival);
			denied(h,p,ally,"Rescued a rival");
		} finally {
			board.removePlayerTeam(rival);
			board.removePlayerTeam(crew);
		}
		var claim="lifeline_test_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->!ally.blockPosition().equals(q.position())
				|| q.action()!=ProtectionAction.MOVEMENT && q.action()!=ProtectionAction.RITUAL),"Claim conflict");
		try {
			denied(h,p,ally,"Pulled someone out of a protected area");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		for (var visitor:List.of(p,ally)) {
			shard(visitor,true);
			denied(h,p,ally,"A shard permitted a rescue");
			shard(visitor,false);
		}
		h.assertTrue(KingdomAnswers.acceptsRescue(p,ally),"Ally no longer willing");
		h.assertTrue(p.hasLineOfSight(ally),"Aim blocked");
		h.assertTrue(OrangeInquiry.allowed(p,p.blockPosition()) && OrangeInquiry.allowed(ally,ally.blockPosition()),"Magic still blocked");
		h.assertTrue(com.powers.protection.PowerProtection.mayForceMove(p,ally),"No movement permission");
		var old=ally.position();
		h.assertTrue(cast(p) && floated(ally) && !p.hasEffect(MobEffects.SLOW_FALLING),"Missing ally rescue");
		h.assertTrue(old.equals(ally.position()) && ally.getDeltaMovement().z<0 && ally.getDeltaMovement().length()<2,
				"Expected a gentle pull towards the angler");
		h.assertTrue(ready(p)==level.getGameTime()+600 && ready(ally)==0 && equipped(p),"Wrong rescue cost");
		fall(p);
		cast(p);
		h.assertTrue(!p.hasEffect(MobEffects.SLOW_FALLING) && p.getDeltaMovement().y<-.2,
				"Self rescue bypassed the shared cooldown");
		h.succeed();
	}

	@GameTest
	public void anEmptyCastCatchesOnlyTheFallingAngler(GameTestHelper h) {
		var start=aboveCourt(h);
		var p=angler(h,start);
		fall(p);
		h.assertTrue(PowerTargeting.raycast(p,24).getType()==HitResult.Type.MISS,"Expected open sky");
		denied(h,p,p,"Unlearned rescue worked");
		PlayerPowers.get(p).discoverRealmMemory(HearthLine.LEARNED);
		p.setOnGround(true);
		denied(h,p,p,"A grounded player caught themselves");
		p.setOnGround(false);
		p.setDeltaMovement(0,-.2,0);
		denied(h,p,p,"The speed threshold included a slow descent");
		fall(p);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.SOUL_TORCH));
		denied(h,p,p,"A soul torch replaced the ordinary torch");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.TORCH));
		shard(p,true);
		denied(h,p,p,"An amethyst shard let the angler brake");
		shard(p,false);
		h.assertTrue(cast(p) && floated(p) && p.getDeltaMovement().y>=-.2 && p.fallDistance==0,
				"Empty cast failed to arrest the fall");
		h.assertTrue(ready(p)==p.level().getGameTime()+600 && equipped(p),"Wrong cost or lost tackle");

		var tester=angler(h,start.east(2));
		fall(tester);
		TestingOverrides.setUnrestricted(tester.getUUID(),true);
		try {
			h.assertTrue(cast(tester) && floated(tester) && ready(tester)==0
					&& !PlayerPowers.get(tester).realmMemories().contains(HearthLine.LEARNED),
					"Testing needed a lesson, recorded one or started a cooldown");
		} finally {
			TestingOverrides.clear(tester.getUUID());
		}
		h.succeed();
	}

	private static BlockPos aboveCourt(GameTestHelper h) {
		var feet=h.absolutePos(new BlockPos(3,3,3)).above(32);
		for (int dx:new int[]{-2,4}) for (int z=-2;z<=30;z+=8) h.getLevel().getChunkAt(feet.offset(dx,0,z));
		return feet;
	}

	private static ServerPlayer angler(GameTestHelper h,BlockPos pos) {
		var p=RiteTestPilot.survival(h);
		stand(p,pos);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.FISHING_ROD));
		p.setItemInHand(OFF_HAND,new ItemStack(Items.TORCH));
		return p;
	}

	private static void stand(ServerPlayer p,BlockPos feet) {
		p.teleportTo(p.level(),feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setDeltaMovement(Vec3.ZERO);
		p.setShiftKeyDown(true);
		p.setOnGround(true);
	}

	private static void aim(ServerPlayer p,ServerPlayer target) {
		var d=target.position().add(0,1.1,0).subtract(p.getEyePosition());
		p.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
		p.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
	}

	private static void fall(ServerPlayer p) {
		p.setXRot(-90);
		p.setOnGround(false);
		p.fallDistance=12;
		p.setDeltaMovement(0,-1.2,0);
	}

	private static boolean cast(ServerPlayer p) {
		return UseItemCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND)==InteractionResult.SUCCESS;
	}

	private static void denied(GameTestHelper h,ServerPlayer p,ServerPlayer ally,String message) {
		var velocity=ally.getDeltaMovement();
		cast(p);
		h.assertTrue(ally.getDeltaMovement().equals(velocity) && !ally.hasEffect(MobEffects.SLOW_FALLING)
				&& !p.hasEffect(MobEffects.SLOW_FALLING) && ready(p)==0,message);
	}

	private static void shard(ServerPlayer p,boolean held) {
		p.getInventory().setItem(7,held?new ItemStack(Items.AMETHYST_SHARD):ItemStack.EMPTY);
		AmethystDampening.update(p);
	}

	private static boolean equipped(ServerPlayer p) {
		return p.getMainHandItem().is(Items.FISHING_ROD) && p.getOffhandItem().is(Items.TORCH);
	}

	private static boolean floated(ServerPlayer p) {
		var effect=p.getEffect(MobEffects.SLOW_FALLING);
		return effect!=null && effect.getDuration()==160;
	}

	private static long ready(ServerPlayer p) { return PlayerPowers.get(p).cooldownReadyAt(HearthLine.READY); }
}
