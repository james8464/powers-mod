package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.HarbourOrders.Job;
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
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.HarbourOrders.NOTE;
import static com.powers.realm.HarbourOrders.QUAY_CHEST;
import static com.powers.realm.HarbourOrders.STEMS;
import static com.powers.realm.HarbourOrders.TRADER;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class TulipTrailGameTests {
	@GameTest(maxTicks=150)
	public void threeStemsStillNeedSevenMore(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(TRADER).is(Blocks.CRAFTING_TABLE)
				&& level.getBlockState(TRADER.above()).is(Blocks.POTTED_ORANGE_TULIP)
				&& level.getBlockState(QUAY_CHEST).is(Blocks.CHEST)
				&& level.getBlockState(QUAY_CHEST.west()).is(Blocks.BARREL)
				&& level.getBlockState(QUAY_CHEST.west(2)).is(Blocks.BARREL),"Missing native trader landmarks");
		var box=(ChestBlockEntity)level.getBlockEntity(QUAY_CHEST);
		h.assertTrue(box!=null && box.isEmpty(),"Expected an ordinary empty harbour chest");
		var marker=new ItemStack(Items.BREAD,2);
		h.runBeforeTestEnd(()->box.setItem(0,ItemStack.EMPTY));
		box.setItem(0,marker);

		var a=RiteTestPilot.survival(h);
		var b=RiteTestPilot.survival(h);
		var first=PlayerPowers.get(a);
		var second=PlayerPowers.get(b);
		var mine=BossControlResponseGameTests.capture(a);
		var theirs=BossControlResponseGameTests.capture(b);
		stand(h,a,level,TRADER.south());
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(tap(a,TRADER,MAIN_HAND),"Hijacked crafting");
		a.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertFalse(tap(a,TRADER,OFF_HAND) || tap(a,QUAY_CHEST,MAIN_HAND),"Offhand or distant search");
		h.assertTrue(tap(a,TRADER,MAIN_HAND) && tap(a,TRADER,MAIN_HAND)
				&& first.realmMemories().contains(NOTE) && !second.realmMemories().contains(NOTE)
				&& mine.stream().filter(m->m.content().getString().contains("folded note")).count()==1
				&& theirs.stream().noneMatch(m->m.content().getString().contains("folded note")),"Shared or repeated note");

		stand(h,a,level,QUAY_CHEST.north());
		stand(h,b,level,QUAY_CHEST.north().east());
		b.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(tap(b,QUAY_CHEST,MAIN_HAND),"Hijacked opening a chest");
		b.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertTrue(tap(b,QUAY_CHEST,MAIN_HAND) && !second.realmMemories().contains(STEMS)
				&& b.getInventory().countItem(Items.ORANGE_TULIP)==0,"Skipped the trader");
		String id="tulip_chest_claim";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.level()!=level || q.action()!=ProtectionAction.RITUAL
				|| !QUAY_CHEST.equals(q.position())),"Claim conflict");
		try {
			tap(a,QUAY_CHEST,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(id);
		}
		a.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		tap(a,QUAY_CHEST,MAIN_HAND);
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var bag=a.getInventory();
		for (int i=0;i<bag.getNonEquipmentItems().size();i++)
			if (bag.getItem(i).isEmpty()) bag.setItem(i,new ItemStack(Items.DIRT,64));
		tap(a,QUAY_CHEST,MAIN_HAND);
		h.assertTrue(!first.realmMemories().contains(STEMS) && bag.countItem(Items.ORANGE_TULIP)==0,
				"Protection, amethyst or a full inventory lost the parcel");
		for (var job:Job.values()) if (job!=Job.FLOWERS) first.discoverRealmMemory(job.key());
		bag.setItem(7,new ItemStack(Items.ORANGE_TULIP,7));
		h.assertTrue(tap(a,QUAY_CHEST,MAIN_HAND) && tap(a,QUAY_CHEST,MAIN_HAND)
				&& bag.countItem(Items.ORANGE_TULIP)==10 && first.realmMemories().contains(STEMS)
				&& !first.realmMemories().contains(Job.FLOWERS.key()) && bag.countItem(Items.SPYGLASS)==0
				&& ChamberGifts.guide(ColourKingdom.ORANGE,a).contains("Missing Seal"),"Pickup bypassed payment or failed to merge");

		stand(h,a,level,Job.FLOWERS.pos.south());
		bag.setSelectedSlot(7);
		a.setShiftKeyDown(true);
		h.assertTrue(tap(a,Job.FLOWERS.pos,MAIN_HAND) && first.realmMemories().contains(Job.FLOWERS.key())
				&& bag.countItem(Items.ORANGE_TULIP)==0 && bag.countItem(Items.SPYGLASS)==1,"Sixth delivery failed");
		stand(h,b,level,TRADER.south());
		tap(b,TRADER,MAIN_HAND);
		stand(h,b,level,QUAY_CHEST.north());
		tap(b,QUAY_CHEST,MAIN_HAND);
		h.assertTrue(b.getInventory().countItem(Items.ORANGE_TULIP)==3 && !second.realmMemories().contains(Job.FLOWERS.key())
				&& level.getBlockEntity(QUAY_CHEST)==box && box.getItem(0).is(Items.BREAD) && box.getItem(0).getCount()==2,
				"Second parcel missing or a visitor's real chest contents changed");
		h.succeed();
	}

	private static void stand(GameTestHelper h,ServerPlayer player,ServerLevel level,BlockPos feet) {
		h.assertTrue(level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir(),"Blocked at "+feet);
		player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}

	private static boolean tap(ServerPlayer player,BlockPos pos,InteractionHand hand) {
		var face=player.getZ()<pos.getZ()?Direction.NORTH:Direction.SOUTH;
		var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(0,0,face.getStepZ()*.5),face,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
	}
}
