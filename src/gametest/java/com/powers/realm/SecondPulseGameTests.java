package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.SecondPulse.BRACED;
import static com.powers.realm.SecondPulse.DARK;
import static com.powers.realm.SecondPulse.DESK;
import static com.powers.realm.SecondPulse.DRAWN;
import static com.powers.realm.SecondPulse.GOLD;
import static com.powers.realm.SecondPulse.HEART;
import static com.powers.realm.SecondPulse.PAD;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class SecondPulseGameTests {
	@GameTest(maxTicks=300)
	public void twoKeepersChooseAtTheSameHeart(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(HEART).is(Blocks.REDSTONE_BLOCK)
				&& level.getBlockState(GOLD).is(Blocks.GOLD_BLOCK) && level.getBlockState(DARK).is(Blocks.OBSIDIAN)
				&& level.getBlockState(PAD).is(Blocks.LAPIS_BLOCK),"Missing heart or terminals");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var c=RiteTestPilot.survival(h);
		for (var player:List.of(a,b,c)) player.getInventory().setSelectedSlot(1);
		stand(a,server.overworld(),HEART.below().west(3));
		h.assertFalse(tap(a,HEART),"Overworld interaction intercepted");
		stand(a,level,DESK.west());
		h.assertTrue(tap(a,DESK) && !tap(a,HEART) && !SecondPulse.started(log(a)),"Desk made the decision");
		stand(a,level,GOLD.west(2));
		a.setShiftKeyDown(true);
		a.setItemInHand(OFF_HAND,new ItemStack(PowersItems.YELLOW_CRYSTAL));
		h.assertTrue(tap(a,GOLD) && !log(a).contains(BRACED),"Skipped diagnosis");
		stand(a,level,HEART.below().west(3));
		a.setShiftKeyDown(false);
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		tap(a,HEART);
		h.assertFalse(SecondPulse.started(log(a)),"Amethyst failed to silence the heart");
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(a,HEART) && SecondPulse.started(log(a)) && !SecondPulse.started(log(b))
				&& SecondPulse.guide(log(a)).contains("through walls"),"Disclosure missing or shared");
		stand(a,level,GOLD.west(2));
		a.setShiftKeyDown(true);
		a.setItemInHand(OFF_HAND,new ItemStack(PowersItems.RED_CRYSTAL));
		tap(a,GOLD);
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		a.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.YELLOW_CRYSTAL));
		h.assertTrue(tap(a,GOLD) && tap(a,GOLD.below()),"Main-hand Yellow fell through to Size Shift");
		a.setItemInHand(OFF_HAND,a.getMainHandItem());
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.setShiftKeyDown(false);
		tap(a,GOLD);
		a.setShiftKeyDown(true);
		String key="pulse_terminal_test";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.level()!=level || q.action()!=ProtectionAction.RITUAL
				|| !GOLD.equals(q.position())),"Claim registration");
		try {
			tap(a,GOLD);
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		h.assertFalse(log(a).contains(BRACED) || a.hasEffect(MobEffects.REGENERATION),"Claim or gesture bypass");

		stand(b,level,PAD.above());
		b.setShiftKeyDown(true);
		stand(c,level,PAD.above().west());
		c.setShiftKeyDown(true);
		h.assertTrue(tap(a,GOLD) && log(a).contains(BRACED) && !SecondPulse.started(log(b))
				&& a.hasEffect(MobEffects.REGENERATION) && b.hasEffect(MobEffects.REGENERATION)
				&& b.getEffect(MobEffects.REGENERATION).getDuration()==600
				&& b.getEffect(MobEffects.REGENERATION).getAmplifier()==1
				&& !c.hasEffect(MobEffects.REGENERATION),"Healing did not respect the lapis tile");
		a.removeEffect(MobEffects.REGENERATION);
		tap(a,GOLD);
		stand(a,level,DARK.west(2));
		a.setShiftKeyDown(true);
		tap(a,DARK);
		h.assertFalse(log(a).contains(DRAWN) || a.hasEffect(MobEffects.STRENGTH)
				|| a.hasEffect(MobEffects.REGENERATION),"Repeated or reversed choice");
		stand(b,level,HEART.below().west(3));
		b.setShiftKeyDown(false);
		tap(b,HEART);
		stand(b,level,DARK.west(3));
		b.setShiftKeyDown(true);
		b.setItemInHand(OFF_HAND,new ItemStack(PowersItems.YELLOW_CRYSTAL));
		h.assertTrue(tap(b,DARK) && log(b).contains(DRAWN) && !log(b).contains(BRACED)
				&& b.hasEffect(MobEffects.STRENGTH) && b.getEffect(MobEffects.STRENGTH).getDuration()==1800
				&& b.getEffect(MobEffects.STRENGTH).getAmplifier()==1
				&& b.hasEffect(MobEffects.GLOWING) && b.getEffect(MobEffects.GLOWING).getDuration()==600
				&& !a.hasEffect(MobEffects.GLOWING) && !c.hasEffect(MobEffects.GLOWING),"Obsidian choice leaked or blocked");
		for (var player:List.of(a,b)) h.assertTrue(player.getOffhandItem().is(PowersItems.YELLOW_CRYSTAL)
				&& !SkillSystem.hasDarknessTag(player),"The rite infected a visitor or consumed their crystal");
		h.succeed();
	}

	private static List<String> log(ServerPlayer player) {
		return PlayerPowers.get(player).realmMemories();
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet) {
		level.getBlockState(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(-.5,0,0),Direction.WEST,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}
}
