package com.powers.realm;

import com.powers.PowersMod;
import com.powers.StillMirrorBlock;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.AshenGlass;
import com.powers.realm.worldgen.CinderBank;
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

import static com.powers.realm.worldgen.AshenGlass.EAST;
import static com.powers.realm.worldgen.AshenGlass.NORTH;
import static com.powers.realm.worldgen.AshenGlass.WEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class HearthLineGameTests {
	private static final BlockPos BANK=CinderBank.LANDING, ASHEN=AshenGlass.LANDING;

	@GameTest
	public void crouchedRodFindsTheAshAndEmptyHandsReturnToTheBank(GameTestHelper h) {
		var level=middleworld(h);
		level.getChunkAt(BANK);
		level.getChunkAt(ASHEN);
		h.assertTrue(level.getBlockState(BANK).is(Blocks.LODESTONE) && level.getBlockState(ASHEN).is(Blocks.LODESTONE),
				"Missing Cinder or Ashen lodestone");
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		stand(p,level,BANK.above(),180);
		var rod=Items.FISHING_ROD.getDefaultInstance();
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,rod);
		stay(h,p,BANK,"Rod without crouching opened a route");
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		stay(h,p,BANK,"Occupied main hand opened a route");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		var out=new RosePassage(p,BANK,p.position(),RealmTether.capture(p),RosePassage.Path.ASHEN);
		h.assertTrue(out.valid(),"No path from the bank");
		p.setShiftKeyDown(false);
		h.assertFalse(out.valid(),"Released crouch during loading");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(out.valid(),"Swapped rod during loading");
		stay(h,p,BANK,"Stick replaced the rod");
		p.setItemInHand(OFF_HAND,rod);
		p.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		stay(h,p,BANK,"Carried amethyst did not stop passage");
		p.getInventory().setItem(9,ItemStack.EMPTY);
		AmethystDampening.update(p);

		String claim="ashen_landing";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !ASHEN.equals(q.position())),"Claim registration");
		try { stay(h,p,BANK,"Ignored a claim on the glass"); }
		finally { PowerProtectionAdapters.unregister(claim); }
		cross(h,p,BANK,ASHEN);
		h.assertTrue(p.getOffhandItem().is(Items.FISHING_ROD) && p.getOffhandItem().getDamageValue()==0,
				"The crossing consumed or damaged the rod");
		stay(h,p,ASHEN,"Returned still holding the rod");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var back=new RosePassage(p,ASHEN,p.position(),RealmTether.capture(p),RosePassage.Path.BANK);
		h.assertTrue(back.valid(),"Both empty hands failed to open the return");
		p.setItemInHand(MAIN_HAND,rod);
		h.assertFalse(back.valid(),"Main hand changed during return");
		stay(h,p,ASHEN,"Returned with occupied main hand");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(back.valid(),"Offhand changed during return");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,ASHEN,BANK);
		h.succeed();
	}

	@GameTest
	public void theThreeFurnacesRememberDistinctMouthsInAnyOrder(GameTestHelper h) {
		var level=middleworld(h);
		var p=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		p.setItemInHand(MAIN_HAND,Items.FISHING_ROD.getDefaultInstance());
		p.setItemInHand(OFF_HAND,Items.TORCH.getDefaultInstance());
		face(h,p,level,EAST,Direction.WEST,-90);
		h.assertTrue(tap(p,EAST,MAIN_HAND,Direction.WEST),"East furnace did not intercept the cast");
		tap(p,EAST,MAIN_HAND,Direction.WEST);
		face(h,p,level,NORTH,Direction.SOUTH,180);
		h.assertTrue(tap(p,NORTH,MAIN_HAND,Direction.SOUTH),"North furnace did not intercept the cast");
		h.assertFalse(data.realmMemories().contains(HearthLine.LEARNED),"Repeated east counted for west");
		face(h,p,level,WEST,Direction.EAST,90);
		tap(p,WEST,OFF_HAND,Direction.EAST);
		h.assertFalse(data.realmMemories().contains(HearthLine.LEARNED),"Wrong hand lit the last furnace");
		p.setItemInHand(OFF_HAND,Items.REDSTONE_TORCH.getDefaultInstance());
		tap(p,WEST,MAIN_HAND,Direction.EAST);
		h.assertFalse(data.realmMemories().contains(HearthLine.LEARNED),"Wrong torch lit the last furnace");
		p.setItemInHand(OFF_HAND,Items.TORCH.getDefaultInstance());
		p.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(p,WEST,MAIN_HAND,Direction.EAST);
		h.assertFalse(data.realmMemories().contains(HearthLine.LEARNED),"Amethyst allowed ignition");
		p.getInventory().setItem(9,ItemStack.EMPTY);
		AmethystDampening.update(p);
		h.assertTrue(tap(p,WEST,MAIN_HAND,Direction.EAST) && data.realmMemories().contains(HearthLine.LEARNED),
				"Three different furnaces failed to teach the lesson");
		var learned=data.realmMemories();
		tap(p,WEST,MAIN_HAND,Direction.EAST);
		h.assertTrue(learned.equals(data.realmMemories()),"Repeating the final mark changed the record");
		h.assertTrue(p.getMainHandItem().is(Items.FISHING_ROD) && p.getMainHandItem().getDamageValue()==0
				&& p.fishing==null,"The lesson wore the rod or left a real hook");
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

	private static void face(GameTestHelper h,ServerPlayer p,ServerLevel level,BlockPos mark,Direction face,float yaw) {
		level.getChunkAt(mark);
		h.assertTrue(level.getBlockState(mark).equals(StillMirrorBlock.furnace(face)),"Missing furnace at "+mark);
		stand(p,level,mark.relative(face,2).below(),yaw);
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
