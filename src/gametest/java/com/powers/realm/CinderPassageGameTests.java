package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.RiverWorks;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class CinderPassageGameTests {
	private static final BlockPos BEND=RiverWorks.LANDING, BANK=CinderBank.LANDING;

	@GameTest
	public void fishChoosesTheDryRiverAndEmptyHandsBringYouHome(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		level.getChunkAt(BEND);
		level.getChunkAt(BANK);
		h.assertTrue(level.getBlockState(BEND).is(Blocks.LODESTONE) && level.getBlockState(BANK).is(Blocks.LODESTONE),
				"Missing Cinder or Blackcap lodestone");
		var p=visitor(h,level);
		var fish=p.getOffhandItem();
		stay(h,p,BEND,"Fish without crouching opened a route");
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		stay(h,p,BEND,"Occupied main hand opened a route");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);

		var request=new RosePassage(p,BEND,p.position(),RealmTether.capture(p),RosePassage.Path.CINDER);
		h.assertTrue(request.valid(),"No path to the dry river");
		p.setShiftKeyDown(false);
		h.assertFalse(request.valid(),"Released crouch during loading");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(request.valid(),"Removed fish during loading");
		p.setItemInHand(OFF_HAND,fish);
		p.getInventory().setItem(9,Items.AMETHYST_SHARD.getDefaultInstance());
		stay(h,p,BEND,"Carried amethyst");
		p.getInventory().setItem(9,ItemStack.EMPTY);
		AmethystDampening.update(p);

		String claim="cinder_landing";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| !BANK.equals(q.position())),"Claim registration");
		try { stay(h,p,BEND,"Ignored claim at Cinder landing"); }
		finally { PowerProtectionAdapters.unregister(claim); }
		var ward=BANK.east(2).above();
		var old=level.getBlockState(ward);
		try {
			level.setBlockAndUpdate(ward,Blocks.AMETHYST_BLOCK.defaultBlockState());
			stay(h,p,BEND,"Amethyst at destination");
		} finally { level.setBlockAndUpdate(ward,old); }

		cross(h,p,BEND,BANK);
		h.assertTrue(p.getOffhandItem().is(Items.PUFFERFISH) && p.getOffhandItem().getCount()==1,"Consumed the fish");
		var friend=visitor(h,level);
		friend.setShiftKeyDown(true);
		cross(h,friend,BEND,BANK.west());
		h.assertTrue(p.blockPosition().equals(BANK.above()),"Second visitor displaced the first");
		stay(h,p,BANK,"Returned with the fish still held");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var back=new RosePassage(p,BANK,p.position(),RealmTether.capture(p),RosePassage.Path.BEND);
		h.assertTrue(back.valid(),"No return with both hands empty");
		p.setItemInHand(OFF_HAND,Items.STICK.getDefaultInstance());
		h.assertFalse(back.valid(),"Return lost its offhand check during loading");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,p,BANK,BEND);
		h.succeed();
	}

	private static ServerPlayer visitor(GameTestHelper h,ServerLevel level) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		p.teleportTo(level,BEND.getX()+.5,BEND.getY()+1,BEND.getZ()+.5,Set.of(),0,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setOnGround(true);
		p.setShiftKeyDown(false);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setItemInHand(OFF_HAND,Items.PUFFERFISH.getDefaultInstance());
		return p;
	}

	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}

	private static void stay(GameTestHelper h,ServerPlayer p,BlockPos pos,String reason) {
		var start=p.position();
		tap(p,pos);
		h.assertTrue(start.equals(p.position()),reason);
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos to) {
		h.assertTrue(tap(p,from) && to.above().equals(p.blockPosition()),"Wrong landing from "+from+" at "+p.position());
		h.assertTrue(Math.abs(Math.IEEEremainder(p.getYRot()-180,360))<.01,"Not facing north");
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
