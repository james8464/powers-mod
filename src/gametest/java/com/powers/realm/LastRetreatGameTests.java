package com.powers.realm;

import com.powers.PowersMod;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static com.powers.realm.worldgen.BlackAssize.SEAL;
import static com.powers.realm.worldgen.FurnaceReach.BALCONY;
import static com.powers.realm.worldgen.FurnaceReach.CRYPT;
import static com.powers.realm.worldgen.FurnaceReach.LANDING;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class LastRetreatGameTests {
	@GameTest
	public void theIronRoadTestsBothHandsAndTheRescue(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		level.getChunkAt(CRYPT);
		stand(p,level,LANDING.above(),180);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,new ItemStack(Items.IRON_NUGGET));
		p.setShiftKeyDown(true);
		stay(h,p,LANDING,"Admitted someone who left the voice behind");
		PlayerPowers.get(p).discoverRealmMemory(EmberRescue.FREE);
		var trip=new RosePassage(p,LANDING,p.position(),RealmTether.capture(p),RosePassage.Path.ASSIZE);
		h.assertTrue(trip.valid(),"Entry refused after rescue");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(trip.valid(),"Dropped nugget while loading");
		p.setItemInHand(OFF_HAND,new ItemStack(Items.IRON_NUGGET));
		cross(h,p,LANDING,CRYPT);
		stay(h,p,CRYPT,"Left without putting away the nugget");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,CRYPT,LANDING);
		h.succeed();
	}

	@GameTest
	public void twoSidesOfTheVerdictBelongToOneReader(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var other=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		data.discoverRealmMemory(EmberRescue.FREE);
		stand(p,level,SEAL.south(3),180);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.IRON_NUGGET));
		tap(p,SEAL,MAIN_HAND,Direction.SOUTH);
		h.assertTrue(LastRetreat.limit(p)==1,"Skipped the gallery");
		stand(p,level,BALCONY.south().east(),117);
		tap(p,BALCONY,MAIN_HAND,Direction.EAST);
		h.assertTrue(data.realmMemories().contains(LastRetreat.HEARD),"Missed the gallery");
		stand(p,level,SEAL.south(3),180);
		tap(p,SEAL,MAIN_HAND,Direction.SOUTH);
		h.assertTrue(LastRetreat.limit(p)==5 && LastRetreat.limit(other)==1,"Wrong beneficiary");
		h.assertTrue(p.getMainHandItem().getCount()==1,"Used up the token");
		h.succeed();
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
		h.assertTrue(tap(p,from,MAIN_HAND,Direction.UP) && to.above().equals(p.blockPosition()),
				"Wrong landing from "+from+" at "+p.position());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
