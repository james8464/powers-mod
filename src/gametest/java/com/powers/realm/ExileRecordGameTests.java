package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.ExileSeat.LECTERN;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class ExileRecordGameTests {
	@GameTest
	public void exileOfferingIsPersonalAndLeavesBooksAlone(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var camp=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(camp!=null && camp.getBlockState(LECTERN).is(Blocks.LECTERN)
				&& camp.getBlockState(LECTERN.below()).is(Blocks.BARREL),"Missing camp record");
		var a=reader(h,"WatchFirst");
		var b=reader(h,"WatchLast");
		var place=LECTERN.below().south(2);
		a.stand(server.overworld(),place);
		h.assertFalse(a.tap(MAIN_HAND),"Wrong dimension");
		a.stand(camp,place.south(5));
		h.assertFalse(a.tap(MAIN_HAND),"Read at range");
		a.stand(camp,place);
		b.stand(camp,place.west());
		a.player.setGameMode(GameType.SPECTATOR);
		h.assertFalse(ExileRecord.use(a.player,MAIN_HAND,LECTERN),"Spectator inspected");
		a.player.setGameMode(GameType.SURVIVAL);
		h.assertFalse(a.tap(OFF_HAND) || ExileRecord.use(a.player,MAIN_HAND,LECTERN.below()),"Offhand or barrel accepted");
		vanillaBook(h,camp,a);
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.GOLD_NUGGET,9));
		h.assertFalse(a.tap(MAIN_HAND) || a.remembers(ExileRecord.READ),"Wrong item inspected the roll");
		a.gold(8);
		h.assertTrue(a.tap(MAIN_HAND) && a.amount()==8 && !a.remembers(ExileRecord.COMPLETE)
				&& !a.remembers(ExileRecord.READ),"Paid before inspection");
		a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertTrue(a.tap(MAIN_HAND) && a.remembers(ExileRecord.READ)
				&& a.pages("4 gold ingots")==1 && b.pages("")==0,"Missing terms or shared reading");

		a.gold(3);
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.GOLD_INGOT,4));
		h.assertTrue(a.tap(MAIN_HAND) && a.amount()==3 && a.player.getOffhandItem().getCount()==4
				&& !a.remembers(ExileRecord.COMPLETE),"Split stack accepted");
		a.gold(8);
		h.assertFalse(a.tap(OFF_HAND) || a.remembers(ExileRecord.COMPLETE),"Offhand paid");
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(MAIN_HAND);
		h.assertTrue(a.amount()==8 && !a.remembers(ExileRecord.COMPLETE),"Suppressed offer consumed");
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		String claim="exile_record_claim";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=camp || !LECTERN.equals(q.position())),"Claim conflict");
		try {
			a.tap(MAIN_HAND);
			h.assertTrue(a.amount()==8 && !a.remembers(ExileRecord.COMPLETE),"Protected offer consumed");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		var data=PlayerPowers.get(a.player);
		data.discoverRealmMemory(Lockup.HOME);
		data.discoverRealmMemory(CinderCountermand.COMPLETE);
		h.assertTrue(a.tap(MAIN_HAND) && a.amount()==4 && a.remembers(ExileRecord.COMPLETE)
				&& a.pages("two names")==1 && a.pages("flour carts")==1 && b.pages("")==0,"Missing or shared receipt");
		h.assertTrue(a.tap(MAIN_HAND) && a.amount()==4 && !b.remembers(ExileRecord.READ)
				&& !b.remembers(ExileRecord.COMPLETE),"Repeated or shared offering");
		h.assertFalse(ExileRecord.empowered(a.player),"Payment alone boosted damage");
		a.armour();
		b.armour();
		h.assertTrue(ExileRecord.empowered(a.player) && ExileRecord.lightningDamage(a.player,20F)==22F
				&& ExileRecord.lightningDamage(b.player,20F)==20F,"Improper damage bonus");
		a.player.setItemSlot(EquipmentSlot.LEGS,ItemStack.EMPTY);
		h.assertFalse(ExileRecord.empowered(a.player),"Partial armour counted");
		h.assertTrue(b.tap(MAIN_HAND) && b.remembers(ExileRecord.READ),"No independent inspection");
		b.gold(4);
		h.assertTrue(b.tap(MAIN_HAND) && b.player.getMainHandItem().isEmpty() && ExileRecord.empowered(b.player)
				&& b.pages("flour carts")==0 && b.pages("two names")==0,"Second donor lost progress or inherited testimony");
		h.succeed();
	}

	private static void vanillaBook(GameTestHelper h,ServerLevel camp,Reader a) {
		var stack=new ItemStack(Items.WRITABLE_BOOK);
		a.player.setItemInHand(OFF_HAND,stack);
		h.assertFalse(a.tap(MAIN_HAND),"Offhand book blocked");
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		a.player.setItemInHand(MAIN_HAND,stack);
		h.assertFalse(a.tap(MAIN_HAND),"Book placement blocked");
		var state=camp.getBlockState(LECTERN);
		var lectern=(LecternBlockEntity)camp.getBlockEntity(LECTERN);
		h.assertTrue(lectern!=null && !lectern.hasBook(),"Missing or occupied lectern");
		try {
			h.assertTrue(LecternBlock.tryPlaceBook(a.player,camp,LECTERN,state,stack),"Cannot place a real book");
			a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			h.assertFalse(a.tap(MAIN_HAND) || !lectern.hasBook(),"Real book displaced");
		} finally {
			lectern.clearContent();
			camp.setBlock(LECTERN,state,Block.UPDATE_CLIENTS);
		}
	}

	private record Reader(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean remembers(String key) { return PlayerPowers.get(player).realmMemories().contains(key); }
		void gold(int n) { player.setItemInHand(MAIN_HAND,new ItemStack(Items.GOLD_INGOT,n)); }
		int amount() { return player.getMainHandItem().getCount(); }

		void armour() {
			player.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.GOLDEN_HELMET));
			player.setItemSlot(EquipmentSlot.CHEST,new ItemStack(Items.GOLDEN_CHESTPLATE));
			player.setItemSlot(EquipmentSlot.LEGS,new ItemStack(Items.GOLDEN_LEGGINGS));
			player.setItemSlot(EquipmentSlot.FEET,new ItemStack(Items.GOLDEN_BOOTS));
		}

		boolean tap(InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(LECTERN),Direction.SOUTH,LECTERN,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long pages(String text) {
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(p->p instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().startsWith("West watch · ") && chat.content().getString().contains(text)).count();
		}
	}

	private static Reader reader(GameTestHelper h,String name) {
		var server=h.getLevel().getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var player=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(()->{
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.getInventory().setSelectedSlot(1);
		return new Reader(player,wire);
	}
}
