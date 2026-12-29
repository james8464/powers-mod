package com.powers.realm;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.ChamberGifts.ORANGE;
import static com.powers.realm.ChamberGifts.RED;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class ChamberGiftsGameTests {
	@GameTest(maxTicks=150)
	public void eachChamberTrustsItsOwnVisitor(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(ORANGE).is(Blocks.LODESTONE)
				&& level.getBlockState(ORANGE.above()).is(Blocks.STAINED_GLASS.orange())
				&& level.getBlockState(RED).is(Blocks.LODESTONE)
				&& level.getBlockState(RED.above()).is(Blocks.STAINED_GLASS.red()),"Missing native chamber");
		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		// New Survival visitors spawn holding First Awakening in slot zero.
		a.getInventory().setSelectedSlot(1);
		b.getInventory().setSelectedSlot(1);
		h.assertTrue(a.getMainHandItem().isEmpty() && b.getMainHandItem().isEmpty(),"Visitors need empty hands");
		var log=PlayerPowers.get(a);
		var witness=PlayerPowers.get(b);
		var glass=ORANGE.above();
		stand(a,server.overworld(),glass.west(2));
		h.assertFalse(tap(a,glass,MAIN_HAND),"Overworld chamber");
		stand(a,level,glass.west(2));
		stand(b,level,glass.west(3));
		h.assertFalse(tap(a,glass,OFF_HAND) || tap(a,RED,MAIN_HAND),"Offhand or distant claim");
		for (var job:HarbourOrders.Job.values()) if (job!=HarbourOrders.Job.HONEY) log.discoverRealmMemory(job.key());
		h.assertTrue(tap(a,glass,MAIN_HAND),"Empty hand missed the Orange glass");
		h.assertTrue(a.getMainHandItem().isEmpty() && !log.realmMemories().contains(ChamberGifts.key(ColourKingdom.ORANGE)),
				"Five receipts earned the gift");
		log.discoverRealmMemory(HarbourOrders.Job.HONEY.key());
		String claim="chamber_glass_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.level()!=level
				|| q.action()!=ProtectionAction.RITUAL || !glass.equals(q.position())),"Claim conflict");
		try {
			tap(a,ORANGE,MAIN_HAND);
			h.assertTrue(a.getMainHandItem().isEmpty(),"Pedestal bypassed the glass claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		tap(a,glass,MAIN_HAND);
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(a.getMainHandItem().isEmpty(),"Amethyst failed to block the gift");
		var inv=a.getInventory();
		inv.setSelectedSlot(0);
		for (int i=0;i<inv.getNonEquipmentItems().size();i++) inv.setItem(i,new ItemStack(Items.DIRT,64));
		tap(a,glass,MAIN_HAND);
		h.assertTrue(!log.realmMemories().contains(ChamberGifts.key(ColourKingdom.ORANGE))
				&& inv.countItem(PowersItems.ORANGE_CRYSTAL)==0 && a.getMainHandItem().getCount()==64,"Full bag lost its claim");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		tap(a,glass,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL)
				&& inv.countItem(PowersItems.ORANGE_CRYSTAL)==1,"The only free slot did not receive Orange");
		inv.setItem(9,a.getMainHandItem().copy());
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.setShiftKeyDown(true);
		tap(a,ORANGE,MAIN_HAND);
		a.setShiftKeyDown(false);
		h.assertTrue(a.getMainHandItem().isEmpty(),"Second face or crouching doubled Orange");
		tap(b,glass,MAIN_HAND);
		h.assertTrue(b.getMainHandItem().isEmpty(),"The second visitor borrowed the first visitor’s trust");
		witness.discoverRealmMemory(OrangeInquiry.COMPLETE);
		tap(b,glass,MAIN_HAND);
		h.assertTrue(b.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL),"The seal could not substitute for six receipts");
		b.setItemInHand(MAIN_HAND,ItemStack.EMPTY);

		stand(a,level,RED.south(2));
		stand(b,level,RED.south(3));
		var other=BossControlResponseGameTests.capture(b);
		int slot=10;
		for (var k:ColourKingdom.ALL) if (k!=ColourKingdom.RED && k!=ColourKingdom.VIOLET) {
			witness.discoverRealmMemory(SevenFares.key(k));
			if (k!=ColourKingdom.ORANGE) inv.setItem(slot++,new ItemStack(KingdomAnswers.stone(k)));
		}
		a.setItemInHand(OFF_HAND,new ItemStack(PowersItems.RAINBOW_CRYSTAL));
		tap(a,RED,MAIN_HAND);
		tap(b,RED,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().isEmpty() && b.getMainHandItem().isEmpty(),"Five colours sufficed");
		a.setItemInHand(OFF_HAND,new ItemStack(PowersItems.VIOLET_CRYSTAL));
		h.assertTrue(ChamberGifts.guide(ColourKingdom.RED,a).contains(RED.toShortString()),"Guide missed physical stones");
		tap(a,RED,MAIN_HAND);
		h.assertTrue(a.getMainHandItem().is(PowersItems.RED_CRYSTAL) && tap(a,RED,MAIN_HAND),
				"Six crystals failed or holding use could cast Inferno");
		for (var k:ColourKingdom.ALL) h.assertTrue(a.getOffhandItem().is(KingdomAnswers.stone(k))
				|| inv.countItem(KingdomAnswers.stone(k))==1,"A stone was consumed or doubled at "+k);
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		tap(a,RED.above(),MAIN_HAND);
		h.assertTrue(a.getMainHandItem().isEmpty() && log.realmMemories().contains(ChamberGifts.key(ColourKingdom.RED)),
				"Giving Red away reset the gift");
		h.startSequence().thenIdle(1).thenExecute(() -> {
			h.assertTrue(other.stream().noneMatch(m->m.content().getString().contains("the fire is yours"))
					&& !witness.realmMemories().contains(ChamberGifts.key(ColourKingdom.RED)),"Shared Red claim");
			witness.discoverRealmMemory(SevenFares.key(ColourKingdom.VIOLET));
			tap(b,RED.above(),MAIN_HAND);
			h.assertTrue(b.getMainHandItem().is(PowersItems.RED_CRYSTAL)
					&& level.getBlockState(RED.above()).is(Blocks.STAINED_GLASS.red())
					&& level.getBlockState(glass).is(Blocks.STAINED_GLASS.orange()),"Six rubbings failed or chamber changed");
		}).thenSucceed();
	}

	private static void stand(ServerPlayer player,ServerLevel level,BlockPos feet) {
		player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setOnGround(true);
	}

	private static boolean tap(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.getX()==RED.getX()?Direction.SOUTH:Direction.WEST,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
