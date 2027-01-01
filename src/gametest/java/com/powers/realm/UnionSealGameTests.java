package com.powers.realm;

import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.state.MagicShieldManager;
import com.powers.power.travel.DestinationFailure;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.protection.ConsentKind;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class UnionSealGameTests {
	private static ServerPlayer pilot(GameTestHelper h,BlockPos at) {
		var player=RiteTestPilot.survival(h);
		h.getLevel().getChunkAt(at);
		player.snapTo(Vec3.atBottomCenterOf(at),0,2);
		player.setNoGravity(true);
		PlayerPowers.get(player).setConsent(ConsentKind.TELEPORT,true);
		player.setItemInHand(MAIN_HAND,new ItemStack(Items.PAPER));
		player.setItemInHand(OFF_HAND,new ItemStack(Blocks.IRON_CHAIN.asItem()));
		player.setShiftKeyDown(true);
		return player;
	}

	private static void cast(ServerPlayer p) {
		UseItemCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND);
	}

	private static void denied(GameTestHelper h,ServerPlayer p,ServerPlayer target,String why) {
		cast(p);
		h.assertFalse(UnionSeal.blocks(target,TravelKind.POWER),why);
		h.assertTrue(PlayerPowers.get(p).cooldownReadyAt(UnionSeal.ID)<=p.level().getGameTime(),"Spent failed cast");
	}

	@GameTest(padding=32,maxTicks=150)
	public void vanishedStreetRewardsTheCandleBearerWithAnEarlierEscape(GameTestHelper h) {
		var at=h.absolutePos(new BlockPos(3,3,3)).above(32);
		var p=pilot(h,at);
		var target=pilot(h,at.south(5));
		PlayerPowers.get(p).discoverRealmMemory(UnionWatch.SEAL);
		PlayerPowers.get(target).discoverRealmMemory(Vanished.WICK);
		target.setItemInHand(OFF_HAND,new ItemStack(Items.CANDLE));
		var level=h.getLevel();
		var rules=level.getGameRules();
		boolean previous=rules.get(GameRules.PVP);
		try {
			rules.set(GameRules.PVP,true,level.getServer());
			cast(p);
			h.assertTrue(UnionSeal.blocks(target,TravelKind.CRYSTAL),"Skipped the seal");
		} finally {
			rules.set(GameRules.PVP,previous,level.getServer());
		}
		h.runAfterDelay(61,()->{
			h.assertFalse(UnionSeal.blocks(target,TravelKind.CRYSTAL),"Candle failed");
			h.succeed();
		});
	}

	@GameTest(padding=32,maxTicks=180)
	public void sealBlocksEscapeButNotRecovery(GameTestHelper h) {
		var at=h.absolutePos(new BlockPos(3,3,3)).above(32);
		var p=pilot(h,at);
		var target=pilot(h,at.south(6));
		var level=h.getLevel();
		var rules=level.getGameRules();
		boolean previous=rules.get(GameRules.PVP);
		try {
			rules.set(GameRules.PVP,true,level.getServer());
			denied(h,p,target,"Missing lesson");
			PlayerPowers.get(p).discoverRealmMemory(UnionWatch.SEAL);
			cast(p);
			var to=target.position().add(1,0,0);
			for (var kind:TravelKind.values()) {
				var result=SafeDestinationResolver.validatePreload(target,level,to,kind);
				switch (kind) {
					case POWER, CRYSTAL, PROJECTION, COMPANION ->
							h.assertTrue(result.failure()==DestinationFailure.ANTI_PORTAL,"Escaped via "+kind);
					default -> h.assertTrue(result.allowed(),"Blocked recovery or exit via "+kind);
				}
			}
			h.assertTrue(PlayerPowers.get(p).cooldownReadyAt(UnionSeal.ID)==level.getGameTime()+UnionSeal.REST,"Wrong cooldown");
			h.assertFalse(UnionSeal.blocks(p,TravelKind.POWER),"Bound the caster");
		} finally {
			rules.set(GameRules.PVP,previous,level.getServer());
		}
		h.runAfterDelay(UnionSeal.DURATION+1,()->{
			h.assertFalse(UnionSeal.blocks(target,TravelKind.POWER),"Expired seal still active");
			h.succeed();
		});
	}

	@GameTest(padding=32)
	public void sealRequiresAnUnobstructedHostileTarget(GameTestHelper h) {
		var at=h.absolutePos(new BlockPos(3,3,3)).above(32);
		var p=pilot(h,at);
		var target=pilot(h,at.south(13));
		PlayerPowers.get(p).discoverRealmMemory(UnionWatch.SEAL);
		var level=h.getLevel();
		var rules=level.getGameRules();
		boolean previous=rules.get(GameRules.PVP);
		var wall=at.south(3).above();
		var before=level.getBlockState(wall);
		var shields=MagicShieldManager.global();
		try {
			rules.set(GameRules.PVP,true,level.getServer());
			denied(h,p,target,"Beyond range");
			target.snapTo(Vec3.atBottomCenterOf(at.south(6)),0,0);
			level.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			denied(h,p,target,"Through a wall");
			level.setBlockAndUpdate(wall,before);
			rules.set(GameRules.PVP,false,level.getServer());
			denied(h,p,target,"PvP disabled");
			rules.set(GameRules.PVP,true,level.getServer());
			shields.raise(target.getUUID(),60,Long.MAX_VALUE);
			denied(h,p,target,"Raised shield");
			shields.remove(target.getUUID());
			target.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
			denied(h,p,target,"Carried amethyst");
			target.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			p.setShiftKeyDown(false);
			denied(h,p,target,"Did not crouch");
			p.setShiftKeyDown(true);
			cast(p);
			h.assertTrue(UnionSeal.blocks(target,TravelKind.POWER),"No cast after clearing obstacles");
		} finally {
			rules.set(GameRules.PVP,previous,level.getServer());
			shields.remove(target.getUUID());
			level.setBlockAndUpdate(wall,before);
		}
		h.succeed();
	}
}
