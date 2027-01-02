package com.powers.realm;

import com.powers.PowersMod;
import net.minecraft.world.effect.MobEffects;
import com.powers.PowersItems;
import com.powers.realm.worldgen.IrisfallHouse;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.IrisfallMarket;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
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

import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class IrisfallGameTests {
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
	public void theCraneOnlyLiftsWillingSurvivors(GameTestHelper h) {
		var bell=IrisfallPromise.BELL;
		var hook=IrisfallPromise.HOOK;
		var l=middle(h,bell,hook);
		for (int x=-1038;x<=-1016;x++) {
			var floor=new BlockPos(x,86,-3900);
			l.getChunkAt(floor);
			h.assertTrue(l.getBlockState(floor).isFaceSturdy(l,floor,Direction.UP),"Broken walk "+floor);
			for (int i=1;i<=15;i++) h.assertTrue(l.getBlockState(floor.above(i)).isAir(),"Buried road "+floor);
		}
		var p=visitor(h,l,bell.north().below());
		var other=visitor(h,l,hook.west(2).south(2));
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,PowersItems.VIOLET_CRYSTAL.getDefaultInstance());
		touch(h,p,bell);
		h.assertFalse(other.hasEffect(MobEffects.LEVITATION),"Unwilling passenger");
		other.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		touch(h,p,bell);
		h.assertFalse(other.hasEffect(MobEffects.LEVITATION),"Dampened rescue");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		touch(h,p,bell);
		h.assertTrue(other.hasEffect(MobEffects.LEVITATION) && other.hasEffect(MobEffects.SLOW_FALLING),"Missing rescue");
		h.assertFalse(p.hasEffect(MobEffects.LEVITATION),"Lifted operator");
		other.removeEffect(MobEffects.LEVITATION);
		touch(h,p,bell);
		h.assertFalse(other.hasEffect(MobEffects.LEVITATION),"Ignored cooldown");
		other.setItemInHand(MAIN_HAND,PowersItems.VIOLET_CRYSTAL.getDefaultInstance());
		touch(h,other,hook);
		h.assertTrue(other.hasEffect(MobEffects.LEVITATION),"Missing solo lift");
		h.succeed();
	}

	@GameTest
	public void marketSamplesAreSeparateAndNoCounterEatsItems(GameTestHelper h) {
		var desk=new BlockPos(-1124,71,-4110);
		var l=middle(h,IrisfallMarket.CENTRE,desk);
		h.assertTrue(l.getBlockEntity(desk) instanceof LecternBlockEntity lectern
				&& lectern.getBook().has(DataComponents.WRITTEN_BOOK_CONTENT)
				&& lectern.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw().equals("Tea on Credit"),
				"Tea house ledger missing from Irisfall");
		var p=visitor(h,l,IrisfallMarket.CENTRE.above());
		for (var deal:IrisfallPromise.Sample.ALL) {
			var feet=deal.pos.offset(0,0,deal.pos.getZ()<IrisfallMarket.CENTRE.getZ()?2:-2);
			stand(p,feet);
			var other=visitor(h,l,feet.east());
			h.assertFalse(tap(p,deal.pos,OFF_HAND),"Offhand gift");
			p.setItemInHand(MAIN_HAND,Items.STICK.getDefaultInstance());
			h.assertFalse(tap(p,deal.pos,MAIN_HAND),"Busy hand");
			h.assertTrue(p.getMainHandItem().is(Items.STICK),"Replaced stick");
			p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			for (var shopper:new ServerPlayer[]{p,other}) {
				touch(h,shopper,shopper==p ? deal.pos :
						deal.pos.offset(0,0,Integer.signum(deal.pos.getZ()-IrisfallMarket.CENTRE.getZ())));
				h.assertTrue(ItemStack.matches(deal.stack(),shopper.getMainHandItem()),"Missing "+deal+" at "+deal.pos+" from "+shopper.position());
				shopper.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
				touch(h,shopper,deal.pos);
				h.assertTrue(shopper.getMainHandItem().isEmpty(),"Infinite samples at "+deal);
			}
		}
		h.succeed();
	}

	@GameTest
	public void readInsideAndMakeThePromiseInTheGarden(GameTestHelper h) {
		var book=IrisfallHouse.LECTERN;
		var stone=IrisfallHouse.GARDEN;
		var l=middle(h,book,stone);
		var p=visitor(h,l,book.south(2));
		var other=visitor(h,l,stone.above().west());
		other.setShiftKeyDown(true);
		touch(h,p,book);
		h.assertTrue(PlayerPowers.get(p).realmMemories().contains(IrisfallPromise.READING),"Could not read");
		touch(h,other,stone);
		h.assertTrue(other.getMainHandItem().isEmpty(),"Shared a reading");
		stand(p,stone.above().south());
		touch(h,p,stone);
		h.assertTrue(p.getMainHandItem().isEmpty(),"Unintentional oath");
		p.setShiftKeyDown(true);
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		touch(h,p,stone);
		h.assertTrue(p.getMainHandItem().isEmpty(),"Dampening bypassed");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		String key="test_violet_promise";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->!q.position().equals(stone)
				|| q.action()!=ProtectionAction.RITUAL),"Claim refused");
		try {
			touch(h,p,stone);
			h.assertTrue(p.getMainHandItem().isEmpty(),"Stole from a closed garden");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		touch(h,p,stone);
		h.assertTrue(p.getMainHandItem().is(PowersItems.VIOLET_CRYSTAL),"Promised crystal lost");
		touch(h,p,stone);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		touch(h,p,stone);
		h.assertTrue(p.getMainHandItem().isEmpty(),"Received a second crystal");
		h.succeed();
	}
}
