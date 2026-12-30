package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.RefugeTable;
import com.powers.realm.worldgen.FoldCellar;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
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

import static com.powers.realm.worldgen.BuriedHub.LANDING;
import static com.powers.realm.worldgen.WatchmakerCottage.DIAL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class HiddenSupperGameTests {
	@GameTest
	public void windingTheClockRequiresAnIntactPendulumAndTwoEmptyHandsLeadHome(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(LANDING);
		level.getChunkAt(HiddenSupper.RETURN);
		stand(p,level,FoldCellar.LECTERN.south(2),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertTrue(tap(p,FoldCellar.LECTERN,MAIN_HAND,Direction.SOUTH),"Register missing");
		stand(p,level,DIAL.west(3).below(3),-90);
		var clock=new ItemStack(Items.CLOCK);
		p.setItemInHand(OFF_HAND,clock);
		stay(h,p,DIAL,"Mere touch opened the clock");
		p.setShiftKeyDown(true);
		var trip=new RosePassage(p,DIAL,p.position(),RealmTether.capture(p),RosePassage.Path.SHELTER);
		h.assertTrue(trip.valid(),"Clock face or line of sight missing");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(trip.valid(),"Clock lost during load");
		p.setItemInHand(OFF_HAND,clock);
		var weight=DIAL.below(2);
		level.setBlockAndUpdate(weight,Blocks.STONE.defaultBlockState());
		h.assertFalse(trip.valid(),"Missing weight");
		level.setBlockAndUpdate(weight,Blocks.GOLD_BLOCK.defaultBlockState());
		p.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		stay(h,p,DIAL,"Carried amethyst worked");
		p.getInventory().setItem(9,ItemStack.EMPTY);
		AmethystDampening.update(p);
		String claim="shelter_landing";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !LANDING.equals(q.position())),"Claim registration");
		try { stay(h,p,DIAL,"Destination claim ignored"); }
		finally { PowerProtectionAdapters.unregister(claim); }
		cross(h,p,DIAL,LANDING);
		h.assertTrue(p.getOffhandItem().is(Items.CLOCK),"Clock consumed");
		stay(h,p,LANDING,"Left holding clock");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,LANDING,HiddenSupper.RETURN);
		h.succeed();
	}

	@GameTest
	public void oneTimedRescueSharesOneLoafAndDoesNotTeachThePatient(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var ally=RiteTestPilot.survival(h);
		var oven=RefugeTable.SMOKER;
		stand(p,level,oven.south(2),180);
		var bread=new ItemStack(Items.BREAD,3);
		p.setItemInHand(MAIN_HAND,bread);
		h.assertTrue(tap(p,oven,MAIN_HAND,Direction.SOUTH),"No kitchen");
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains(HiddenSupper.LEARNED)
				&& !PlayerPowers.get(ally).realmMemories().contains(HiddenSupper.LEARNED) && bread.getCount()==3,"Lesson");
		var feet=h.absolutePos(new BlockPos(3,3,3));
		stand(p,h.getLevel(),feet,-90);
		stand(ally,h.getLevel(),feet.east(2),90);
		p.hasChangedDimension();
		ally.hasChangedDimension();
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.CLOCK));
		p.setItemInHand(OFF_HAND,bread);
		ally.getFoodData().setFoodLevel(0);
		p.setShiftKeyDown(true);
		ally.setShiftKeyDown(true);
		lend(p,ally);
		h.assertTrue(bread.getCount()==3,"Kitchen granted the clock");
		PlayerPowers.get(p).discoverRealmMemory(BorrowedSeconds.LEARNED);
		ally.setShiftKeyDown(false);
		lend(p,ally);
		h.assertTrue(ally.getFoodData().getFoodLevel()==0 && bread.getCount()==3,"Fed a stranger");
		ally.setShiftKeyDown(true);
		lend(p,ally);
		lend(p,ally);
		h.assertTrue(ally.getFoodData().getFoodLevel()==5 && bread.getCount()==2,"Expected exactly one vanilla loaf");
		h.assertTrue(BorrowedSeconds.holds(ally,ally.damageSources().starve()),"No clock");
		h.succeed();
	}

	private static void lend(ServerPlayer p,ServerPlayer ally) {
		UseEntityCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,ally,null);
	}

	private static ServerLevel middleworld(GameTestHelper h) {
		return h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet,float yaw) {
		level.getChunkAt(feet);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),yaw,3,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos,InteractionHand hand,Direction side) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos).relative(side,.5),side,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
	}

	private static void stay(GameTestHelper h,ServerPlayer p,BlockPos pos,String reason) {
		var start=p.position();
		tap(p,pos,MAIN_HAND,Direction.UP);
		h.assertTrue(start.equals(p.position()),reason);
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos to) {
		h.assertTrue(tap(p,from,MAIN_HAND,from.equals(DIAL)?Direction.WEST:Direction.UP) && to.above().equals(p.blockPosition()),
				"Wrong landing from "+from+" at "+p.position());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
