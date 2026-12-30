package com.powers.realm;

import com.powers.PowersMod;
import com.powers.PowersItems;
import static com.powers.realm.worldgen.FurnaceLibrary.SEAL;
import static com.powers.realm.worldgen.FurnaceLibrary.RELEASE;
import static com.powers.realm.worldgen.FurnaceLibrary.ORANGE;
import static com.powers.realm.worldgen.FurnaceReach.SURVEY;
import static com.powers.realm.worldgen.FurnaceReach.LANDING;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.TravelChunkLoader;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class EmberRescueGameTests {
	private static ServerLevel middle(GameTestHelper h,BlockPos... anchors) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"No Middleworld");
		for (var pos:anchors) level.getChunkAt(pos);
		return level;
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel l,BlockPos feet) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(l.getServer(),p.getUUID()));
		p.teleportTo(l,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return p;
	}

	private static void stand(ServerPlayer p,BlockPos feet) {
		p.level().getChunkAt(feet);
		p.setPos(Vec3.atBottomCenterOf(feet));
		p.setOnGround(true);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void touch(GameTestHelper h,ServerPlayer p,BlockPos pos) {
		h.assertTrue(tap(p,pos,MAIN_HAND),"Missed "+pos+" from "+p.position()+" facing "+p.level().getBlockState(pos));
	}

	@GameTest
	public void redPedestalOpensOnlyForTheWitnessAndReturnsToTheRaft(GameTestHelper h) {
		var red=ChamberGifts.RED;
		var l=middle(h,red,LANDING,red.south(3));
		var start=red.south(3);
		var p=visitor(h,l,start);
		var guest=visitor(h,l,start.east());
		p.setShiftKeyDown(true);
		touch(h,p,red.above());
		h.assertTrue(p.blockPosition().equals(start),"Entered without Red");
		p.setShiftKeyDown(false);
		p.getInventory().setSelectedSlot(8);
		for (var k:ColourKingdom.ALL) if (k!=ColourKingdom.RED) p.getInventory().add(new ItemStack(KingdomAnswers.stone(k)));
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,red.above());
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains(ChamberGifts.key(ColourKingdom.RED)),"Failed to take Red");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setShiftKeyDown(true);
		touch(h,p,red.above());
		h.assertTrue(p.blockPosition().equals(LANDING.above()),"Missed the refuge "+p.position());
		h.assertTrue(guest.blockPosition().equals(start.east()),"Uninvited visitor");
		p.setShiftKeyDown(false);
		p.setOnGround(true);
		touch(h,p,LANDING);
		h.assertTrue(p.blockPosition().equals(start),"Missed the timber raft "+p.position());
		h.succeed();
	}

	@GameTest
	public void noRescueThroughGlassAndNoStolenCrystal(GameTestHelper h) {
		var l=middle(h,SURVEY,SURVEY.east(3),ORANGE,ORANGE.east(3),RELEASE,SEAL,RELEASE.south(3),RELEASE.west(15).north(5),RELEASE.east(15).north(11));
		var p=visitor(h,l,SURVEY.east(3));
		var guest=visitor(h,l,RELEASE.south(3).east());
		var log=PlayerPowers.get(p);
		touch(h,p,SURVEY);
		h.assertTrue(log.realmMemories().contains(EmberRescue.HEARD),"Button had no voice");
		stand(p,ORANGE.east(3).below());
		var crystal=PowersItems.ORANGE_CRYSTAL.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,crystal);
		var wall=ORANGE.east();
		var old=l.getBlockState(wall);
		l.setBlockAndUpdate(wall,Blocks.GLASS.defaultBlockState());
		touch(h,p,ORANGE);
		h.assertFalse(log.realmMemories().contains(EmberRescue.LINK),"Touched through glass");
		l.setBlockAndUpdate(wall,old);
		touch(h,p,ORANGE);
		h.assertTrue(log.realmMemories().contains(EmberRescue.LINK) && p.getMainHandItem()==crystal && crystal.getCount()==1,"Socket rejected or ate Orange");
		stand(p,RELEASE.south(3).below());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,RELEASE);
		h.assertFalse(EmberRescue.extended(p),"No owner present");
		p.setItemInHand(OFF_HAND,crystal);
		guest.setItemInHand(OFF_HAND,new ItemStack(PowersItems.ORANGE_CRYSTAL));
		stand(guest,RELEASE.south(3).below());
		touch(h,guest,RELEASE);
		h.assertFalse(EmberRescue.extended(guest),"Guest inherited someone else’s voice");
		var lamp=SEAL.east().above();
		var before=l.getBlockState(lamp);
		l.setBlockAndUpdate(lamp,Blocks.AMETHYST_BLOCK.defaultBlockState());
		touch(h,p,RELEASE);
		h.assertFalse(EmberRescue.extended(p),"Amethyst at the captive");
		l.setBlockAndUpdate(lamp,before);
		com.powers.power.AmethystDampening.update(p);
		touch(h,p,RELEASE);
		h.assertTrue(EmberRescue.extended(p) && p.getOffhandItem()==crystal,"Failed to rescue Orange or consumed the stone");
		touch(h,p,RELEASE);
		h.assertTrue(l.getBlockState(RELEASE).getValue(net.minecraft.world.level.block.LeverBlock.POWERED),"Repeat reversed the shared lever");
		stand(guest,SURVEY.east(3));
		touch(h,guest,SURVEY);
		stand(guest,ORANGE.east(3).below());
		guest.setItemInHand(MAIN_HAND,guest.getOffhandItem().copy());
		touch(h,guest,ORANGE);
		guest.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		stand(guest,RELEASE.south(3).below());
		touch(h,guest,RELEASE);
		h.assertTrue(EmberRescue.extended(guest) && l.getBlockState(RELEASE).getValue(net.minecraft.world.level.block.LeverBlock.POWERED),
				"Second rescue turned off the room");
		for (int s:new int[]{-1,1}) {
			var console=RELEASE.offset(s,0,0);
			h.assertTrue(l.getBlockState(console).is(Blocks.REDSTONE_LAMP)
					&& l.getBlockState(console).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT),
					"Console stayed dark at "+console);
			var wire=RELEASE.offset(2*s,-1,-1);
			h.assertTrue(l.getBlockState(wire).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER)>0,
					"No signal on the lower wire at "+wire);
		}
		h.succeed();
	}
}
