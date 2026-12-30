package com.powers.realm;

import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import java.util.Set;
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

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import static com.powers.realm.worldgen.TakingHouse.TABLE;
import static com.powers.realm.worldgen.TakingHouse.HANDLE;
import static com.powers.realm.worldgen.TakingHouse.TARGET;
import static com.powers.realm.ScarPassage.VAULT;
import static com.powers.realm.worldgen.FallenCourt.RETURN;
import static com.powers.realm.worldgen.LibraryVault.MARKER;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class ScarPassageGameTests {
	@GameTest
	public void theTorchOpensOnlyTheOutwardJourney(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		level.getChunkAt(MARKER);
		level.getChunkAt(RETURN);
		level.getChunkAt(RETURN.west());
		h.assertTrue(level.getBlockState(VAULT).is(Blocks.POLISHED_DEEPSLATE)
				&& level.getBlockState(RETURN).is(Blocks.LODESTONE),"Missing crossing floor");
		var p=reader(h,level);
		var data=PlayerPowers.get(p);
		var torch=Items.TORCH.getDefaultInstance();
		p.setItemInHand(OFF_HAND,torch);
		h.assertTrue(tap(p,MARKER) && data.realmMemories().contains(VaultIndex.KEY)
				&& p.blockPosition().equals(VAULT.above()),"First crouch skipped the note");
		p.setShiftKeyDown(false);
		stay(h,p,MARKER,"Standing reader travelled");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		stay(h,p,MARKER,"No torch");
		p.setItemInHand(OFF_HAND,torch);
		p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
		stay(h,p,MARKER,"Occupied main hand");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		deny(h,p,MARKER,ProtectionAction.RITUAL,MARKER);
		deny(h,p,MARKER,ProtectionAction.PORTAL,RETURN.above());
		deny(h,p,MARKER,ProtectionAction.RITUAL,RETURN);
		var obstruction=RETURN.above();
		var old=level.getBlockState(obstruction);
		try {
			level.setBlockAndUpdate(obstruction,Blocks.STONE.defaultBlockState());
			stay(h,p,MARKER,"Obstruction at landing");
		} finally {
			level.setBlockAndUpdate(obstruction,old);
		}
		var ward=RETURN.east(2).above();
		var state=level.getBlockState(ward);
		try {
			level.setBlockAndUpdate(ward,Blocks.AMETHYST_BLOCK.defaultBlockState());
			stay(h,p,MARKER,"Arrival inside amethyst");
		} finally {
			level.setBlockAndUpdate(ward,state);
		}
		var pending=new RosePassage(p,MARKER,p.position(),RealmTether.capture(p),RosePassage.Path.FALLEN_COURT);
		h.assertTrue(pending.valid(),"Restored passage still closed");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.assertFalse(pending.valid(),"Torch check lost while loading");
		p.setItemInHand(OFF_HAND,torch);
		cross(h,p,MARKER,RETURN,180);
		h.assertTrue(torch.getCount()==1 && p.getOffhandItem().is(Items.TORCH),"Travel consumed torch");
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		stay(h,p,RETURN,"Carried amethyst");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		deny(h,p,RETURN,ProtectionAction.RITUAL,VAULT);
		cross(h,p,RETURN,VAULT,-90);

		// An unfamiliar visitor never needs the note or a torch to leave.
		p.setPos(Vec3.atBottomCenterOf(VAULT.above().south(2)));
		var visitor=reader(h,level);
		visitor.setItemInHand(OFF_HAND,Items.TORCH.getDefaultInstance());
		TestingOverrides.setUnrestricted(visitor.getUUID(),true);
		try { cross(h,visitor,MARKER,RETURN,180); }
		finally { TestingOverrides.clear(visitor.getUUID()); }
		visitor.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		cross(h,visitor,RETURN,VAULT,-90);
		h.assertFalse(PlayerPowers.get(visitor).realmMemories().contains(VaultIndex.KEY),"Test visit granted a memory");
		h.succeed();
	}

	@GameTest
	public void onlyTheArcherAtTheLiveReceiverLearnsReturnShot(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		level.getChunkAt(TABLE);
		level.getChunkAt(TARGET);
		var p=RiteTestPilot.survival(h);
		p.teleportTo(level,TABLE.getX()+.5,93,TABLE.getZ()+.5,Set.of(),90,9,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		h.assertTrue(tap(p,TABLE),"Receiver silent");
		loose(h,p);
		var data=PlayerPowers.get(p);
		h.assertFalse(data.realmMemories().contains(ReturnShot.KEY),"Dead circuit taught the shot");
		var handle=level.getBlockState(HANDLE);
		var hit=new BlockHitResult(Vec3.atCenterOf(HANDLE),Direction.EAST,HANDLE,false);
		handle.useWithoutItem(level,p,hit);
		String claim="deny_receiver";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL || !TARGET.equals(q.position())),"Claim");
		try {
			loose(h,p);
			h.assertFalse(data.realmMemories().contains(ReturnShot.KEY),"Protected range");
		} finally { PowerProtectionAdapters.unregister(claim); }
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		loose(h,p);
		h.assertFalse(data.realmMemories().contains(ReturnShot.KEY),"Dampened archer");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		loose(h,p);
		h.assertTrue(data.realmMemories().contains(ReturnShot.KEY),"Bow, signal or impact did not reach the receiver");
		level.getBlockState(HANDLE).useWithoutItem(level,p,hit);
		h.succeed();
	}

	private static void loose(GameTestHelper h,ServerPlayer p) {
		var shaft=new Arrow(EntityTypes.ARROW,p.level());
		shaft.setOwner(p);
		shaft.setPos(p.getEyePosition().add(0,-.1,0));
		shaft.setDeltaMovement(-2.96,-.45,0);
		h.assertTrue(p.level().addFreshEntity(shaft),"Arrow launch");
		try {
			for (int i=0;i<5;i++) shaft.tick();
			h.assertTrue(shaft.position().distanceToSqr(Vec3.atCenterOf(TARGET.above()))<1,"Missed at "+shaft.position());
		} finally { shaft.discard(); }
	}

	private static ServerPlayer reader(GameTestHelper h,ServerLevel level) {
		var p=RiteTestPilot.survival(h);
		h.runBeforeTestEnd(()->TravelChunkLoader.cancel(level.getServer(),p.getUUID()));
		p.teleportTo(level,20.5,84,-3333.5,Set.of(),-90,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		p.setShiftKeyDown(true);
		return p;
	}

	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(MARKER)?Direction.WEST:Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}

	private static void stay(GameTestHelper h,ServerPlayer p,BlockPos pos,String reason) {
		var at=p.position();
		tap(p,pos);
		h.assertTrue(at.equals(p.position()),reason);
	}

	private static void deny(GameTestHelper h,ServerPlayer p,BlockPos source,ProtectionAction mode,BlockPos blocked) {
		String key="scar_passage_ward";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=mode || !blocked.equals(q.position())),"Claim registration");
		try { stay(h,p,source,"Ignored "+mode+" claim at "+blocked); }
		finally { PowerProtectionAdapters.unregister(key); }
	}

	private static void cross(GameTestHelper h,ServerPlayer p,BlockPos from,BlockPos target,int yaw) {
		h.assertTrue(tap(p,from) && target.above().equals(p.blockPosition()),"Wrong landing leaving "+from+" at "+p.position());
		h.assertTrue(Math.abs(Math.IEEEremainder(p.getYRot()-yaw,360))<.01,"Visitor facing away");
		p.setOnGround(true);
		p.setShiftKeyDown(false);
	}
}
