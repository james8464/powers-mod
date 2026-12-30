package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.realm.worldgen.CopperGarden;
import com.powers.realm.worldgen.PineRing;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static com.powers.realm.worldgen.PineCatacombs.ARRIVAL;
import static com.powers.realm.worldgen.PineCatacombs.BENCH;
import static com.powers.realm.worldgen.PineCatacombs.SEAL;
import static com.powers.realm.worldgen.PineCatacombs.SWITCH;
import static com.powers.realm.worldgen.PineCatacombs.TORCH;
import static com.powers.realm.worldgen.StillwaterHollow.LANDING;
import static com.powers.realm.worldgen.StillwaterHollow.SEAT;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Two visitors share a physical relay but only the witness can follow its signal. */
public final class LastCrossingGameTests {
	@GameTest
	public void theWrongCrossingLeavesAnExitAndTheRightOneNeedsAWitness(GameTestHelper h) {
		var l=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(l!=null,"Missing Middleworld");
		for (var pos:List.of(BENCH,LANDING,SEAT,SEAT.west(),PineRing.LANDING,ARRIVAL,TORCH,SWITCH,
				SWITCH.north(5),SEAL,CopperGarden.ARRIVAL)) l.getChunkAt(pos);
		l.getChunkAt(RosePassage.Path.RANGE.destination);
		var a=visitor(h,l,BENCH.west(2));
		var guest=visitor(h,l,LANDING.above());
		cross(h,guest,LANDING,PineRing.LANDING);
		stand(guest,SEAT.east(2));
		guest.setShiftKeyDown(true);
		cross(h,guest,SEAT,RosePassage.Path.RANGE.destination);
		h.assertFalse(has(guest,LastCrossing.WITNESS),"An emergency exit counted as a visit");
		guest.setShiftKeyDown(false);
		stand(guest,BENCH.west().south(2));

		a.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		tap(a,BENCH);
		h.assertTrue(a.blockPosition().equals(BENCH.west(2)),"A full hand activated the bench");
		a.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(a,BENCH);
		h.assertTrue(a.blockPosition().equals(BENCH.west(2)),"Amethyst allowed a crossing");
		a.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(a);
		var head=l.getBlockState(LANDING.above());
		try {
			l.setBlockAndUpdate(LANDING.above(),Blocks.STONE.defaultBlockState());
			tap(a,BENCH);
			h.assertTrue(a.blockPosition().equals(BENCH.west(2)),"Blocked landing displaced a visitor");
		} finally {
			l.setBlockAndUpdate(LANDING.above(),head);
		}
		cross(h,a,BENCH,LANDING);
		cross(h,a,LANDING,PineRing.LANDING);
		stand(a,BENCH.west(2));
		cross(h,a,BENCH,LANDING);
		stand(a,SEAT.east(2));
		h.assertTrue(tap(a,SEAT) && has(a,LastCrossing.WITNESS) && !has(guest,LastCrossing.WITNESS)
				&& a.blockPosition().equals(SEAT.east(2)),"A witness was lost, shared or moved");
		stand(a,LANDING.above());
		a.setShiftKeyDown(true);
		cross(h,a,LANDING,PineRing.LANDING);
		a.setShiftKeyDown(false);
		stand(a,BENCH.west(2));
		cross(h,a,BENCH,LANDING);
		var floor=l.getBlockState(ARRIVAL);
		try {
			l.setBlockAndUpdate(ARRIVAL,Blocks.CHISELED_COPPER.weathering().unaffected().defaultBlockState());
			cross(h,a,LANDING,ARRIVAL);
		} finally {
			l.setBlockAndUpdate(ARRIVAL,floor);
		}

		stand(guest,ARRIVAL.above());
		tap(guest,ARRIVAL);
		h.assertTrue(guest.blockPosition().equals(ARRIVAL.above()),"A standing player was recalled");
		guest.setShiftKeyDown(true);
		cross(h,guest,ARRIVAL,PineRing.LANDING);
		guest.setShiftKeyDown(false);
		stand(guest,TORCH.offset(-1,-2,2));
		tap(guest,TORCH);
		h.assertFalse(has(guest,LastCrossing.VOICE),"The guest heard the unpaired light");
		stand(a,SWITCH.offset(2,-1,0));
		h.assertTrue(use(a,SWITCH)!=InteractionResult.PASS,"Unheard voice allowed vanilla lever use");
		h.assertFalse(has(a,LastCrossing.OPENED) || powered(l),"The switch skipped the voice");
		stand(a,TORCH.offset(-1,-2,1));
		h.assertTrue(tap(a,TORCH) && has(a,LastCrossing.VOICE),"The witness missed the voice");
		stand(a,SWITCH.offset(2,-1,0));
		var broken=SWITCH.north(3);
		var wire=l.getBlockState(broken);
		try {
			l.setBlockAndUpdate(broken,Blocks.AIR.defaultBlockState());
			tap(a,SWITCH);
			h.assertFalse(has(a,LastCrossing.OPENED) || powered(l),"A broken circuit carried the passenger");
		} finally {
			l.setBlockAndUpdate(broken,wire);
		}
		h.assertTrue(tap(a,SWITCH) && has(a,LastCrossing.OPENED) && powered(l),"The relay failed");
		int signal=l.getBlockState(SWITCH.north()).getValue(BlockStateProperties.POWER);
		h.assertTrue(signal>0,"No current reached the first redstone pad");
		h.assertTrue(use(a,SWITCH)!=InteractionResult.PASS && powered(l)
				&& l.getBlockState(SWITCH.north()).getValue(BlockStateProperties.POWER)==signal,
				"Repeated press cut the relay or allowed vanilla lever use");
		stand(guest,SWITCH.offset(2,-1,-1));
		var hit=new BlockHitResult(Vec3.atCenterOf(SWITCH),Direction.UP,SWITCH,false);
		h.assertTrue(UseBlockCallback.EVENT.invoker().interact(guest,l,OFF_HAND,hit)!=InteractionResult.PASS,
				"Vanilla offhand use could switch off the signal");
		h.assertTrue(use(guest,SWITCH)!=InteractionResult.PASS,"Guest allowed vanilla lever use");
		h.assertTrue(powered(l) && l.getBlockState(SWITCH.north()).getValue(BlockStateProperties.POWER)==signal
				&& !has(guest,LastCrossing.OPENED),"Guest cut the relay or inherited the witness’s memory");
		stand(guest,SEAL.south().east());
		tap(guest,SEAL);
		h.assertTrue(guest.blockPosition().equals(SEAL.south().east()),"The guest borrowed the powered seal");
		stand(a,SEAL.south(2));
		cross(h,a,SEAL,CopperGarden.ARRIVAL);
		h.assertTrue(guest.blockPosition().equals(SEAL.south().east()),"The seal pulled another visitor along");
		h.succeed();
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

	private static boolean has(ServerPlayer p,String key) {
		return PlayerPowers.get(p).realmMemories().contains(key);
	}

	private static boolean powered(ServerLevel l) {
		return l.getBlockState(SWITCH).getValue(BlockStateProperties.POWERED);
	}

	private static boolean tap(ServerPlayer p,BlockPos pos) {
		return use(p,pos)==InteractionResult.SUCCESS;
	}

	private static InteractionResult use(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit);
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos to) {
		h.assertTrue(tap(p,from) && p.blockPosition().equals(to.above()),
				"Failed crossing from "+from+" to "+to+" at "+p.position());
		p.setOnGround(true);
	}
}
