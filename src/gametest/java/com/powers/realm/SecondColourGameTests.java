package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.StillMirrorBlock;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.SevenPrisms;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

import static com.powers.realm.SecondColour.AZURE;
import static com.powers.realm.SecondColour.COMPLETE;
import static com.powers.realm.SecondColour.CRIMSON;
import static com.powers.realm.SecondColour.READ;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Walk the clear lane, read both physical faces, and try the lesson in a real boss arena. */
public final class SecondColourGameTests {
	@GameTest(maxTicks=1200,padding=32)
	public void readTheReflectionAndReverseTwoGifts(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var middle=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(middle!=null,"Missing Middleworld");
		for (int x=8;x<=72;x+=16) middle.getChunkAt(new BlockPos(x,65,938));
		for (int x=8;x<=40;x++) open(h,middle,new BlockPos(x,65,928));
		for (int z=929;z<=938;z++) open(h,middle,new BlockPos(40,65,z));
		h.assertTrue(SevenPrisms.matchesFacet(CRIMSON,middle.getBlockState(CRIMSON))
				&& SevenPrisms.matchesFacet(AZURE,middle.getBlockState(AZURE)),"Missing original or reflection");

		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var first=BossControlResponseGameTests.capture(a);
		var second=BossControlResponseGameTests.capture(b);
		stand(a,middle,new BlockPos(40,65,938));
		stand(b,middle,new BlockPos(39,65,938));
		var data=PlayerPowers.get(a);
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.SPYGLASS));
		a.startUsingItem(MAIN_HAND);
		look(a,-54.2F);
		h.assertFalse(data.realmMemories().contains(READ),"Skipped the dive");
		data.discoverRealmMemory(StillSeaTrial.COMPLETE);
		look(a,34.3F);
		h.assertFalse(data.realmMemories().contains(COMPLETE),"Read the lower account first");
		a.setItemInHand(OFF_HAND,new ItemStack(PowersItems.DARK_CRYSTAL));
		look(a,-54.2F);
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		look(a,-54.2F);
		h.assertFalse(data.realmMemories().contains(READ),"Suppression or crystal sight allowed calibration");
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(a);

		var wall=new BlockPos(48,77,938);
		var old=middle.getBlockState(wall);
		try {
			middle.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
			look(a,-54.2F);
			h.assertFalse(data.realmMemories().contains(READ),"Read through stone");
		} finally {
			middle.setBlockAndUpdate(wall,old);
		}
		look(a,-54.2F);
		h.assertTrue(data.realmMemories().contains(READ),"Could not see red");
		look(a,-30);
		var pane=new BlockPos(43,64,938);
		old=middle.getBlockState(pane);
		try {
			middle.setBlockAndUpdate(pane,Blocks.AIR.defaultBlockState());
			look(a,34.3F);
			h.assertFalse(data.realmMemories().contains(COMPLETE),"A broken mirror still worked");
		} finally {
			middle.setBlockAndUpdate(pane,old);
		}
		String claim="prism_reading_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=middle || !AZURE.equals(q.position())),"Claim conflict");
		try {
			look(a,34.3F);
			h.assertFalse(data.realmMemories().contains(COMPLETE),"Ignored protected prism");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		look(a,34.3F);
		look(a,34.3F);
		h.assertTrue(data.realmMemories().contains(COMPLETE) && !PlayerPowers.get(b).realmMemories().contains(READ)
				&& first.stream().filter(m->m.content().getString().startsWith("Second colour")).count()==2
				&& second.stream().noneMatch(m->m.content().getString().startsWith("Second colour")),
				"Missing, repeated or public reading");
		battle(h,a,b);
		h.succeed();
	}

	private static void open(GameTestHelper h,ServerLevel level,BlockPos pos) {
		h.assertTrue(level.getBlockState(pos.below()).is(StillMirrorBlock.surface().getBlock())
				&& level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()),"Blocked approach at "+pos);
	}

	private static void look(ServerPlayer p,float pitch) {
		p.setXRot(pitch);
		StarSight.tick(p);
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet) {
		p.stopUsingItem();
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
	}

	private static void battle(GameTestHelper h,ServerPlayer a,ServerPlayer b) {
		var level=h.getLevel();
		var spot=new BlockPos(3,50,7);
		var boss=h.spawn(PowersEntities.FIRST_VESSEL,spot);
		boss.setNoAi(true);
		boss.setNoGravity(true);
		h.runBeforeTestEnd(boss::discard);
		var red=PowersItems.RED_CRYSTAL.getDefaultInstance();
		var blue=PowersItems.BLUE_CRYSTAL.getDefaultInstance();
		for (var p:new ServerPlayer[]{a,b}) {
			p.setNoGravity(true);
			stand(p,level,h.absolutePos(p==a?spot.north(6):spot.north(6).east(2)));
			p.setItemInHand(MAIN_HAND,blue.copy());
			p.setShiftKeyDown(true);
			PlayerPowers.get(p).discoverRealmMemory(SevenFares.key(ColourKingdom.RED));
		}
		h.assertFalse(KingdomAnswers.answer(level,boss,a,"fireball"),"Reversed with a missing rubbing");
		for (var p:new ServerPlayer[]{a,b}) PlayerPowers.get(p).discoverRealmMemory(SevenFares.key(ColourKingdom.BLUE));
		h.assertFalse(KingdomAnswers.answer(level,boss,b,"fireball"),"Ally supplied the reading");
		a.setShiftKeyDown(false);
		h.assertFalse(KingdomAnswers.answer(level,boss,a,"fireball"),"No crouch");
		a.setShiftKeyDown(true);
		h.assertTrue(KingdomAnswers.answer(level,boss,a,"fireball"),"Could not use blue for fire");
		var cooldowns=a.getCooldowns();
		h.assertTrue(cooldowns.isOnCooldown(blue) && cooldowns.isOnCooldown(red) && !b.getCooldowns().isOnCooldown(blue),
				"Wrong cooldown scope");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.setItemInHand(OFF_HAND,red);
		cooldowns.removeCooldown(cooldowns.getCooldownGroup(red));
		h.assertFalse(KingdomAnswers.answer(level,boss,a,"ice_manipulation"),"Swapping bypassed shared cooldown");
		cooldowns.removeCooldown(cooldowns.getCooldownGroup(blue));
		h.assertTrue(KingdomAnswers.answer(level,boss,a,"ice_manipulation") && a.getOffhandItem()==red,
				"Could not use offhand red for ice");
		h.assertTrue(KingdomAnswers.answer(level,boss,b,"ice_manipulation") && !b.getCooldowns().isOnCooldown(red),
				"Normal counter lost priority or consumed a second stone");
	}
}
