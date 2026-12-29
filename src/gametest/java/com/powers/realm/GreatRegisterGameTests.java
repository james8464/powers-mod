package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersItems;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.GreatRegister.DESK;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class GreatRegisterGameTests {
	@GameTest(maxTicks=100)
	public void privateLessons(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var hub=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(hub!=null && hub.getBlockState(DESK).is(Blocks.LECTERN),"Missing classroom desk");
		var a=reader(h,"FirstPupil");
		var b=reader(h,"LastPupil");
		a.stand(server.overworld(),DESK.south(2));
		h.assertFalse(a.tap(MAIN_HAND),"Wrong dimension answered");
		a.stand(hub,DESK.south(9));
		h.assertFalse(a.tap(MAIN_HAND),"Read from the back row");
		a.stand(hub,DESK.south(2));
		b.stand(hub,DESK.south(2).east());
		h.assertFalse(a.tap(OFF_HAND),"Offhand triggered a lesson");
		vanillaBook(h,hub,a);
		a.player.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.RAINBOW_CRYSTAL));
		h.assertFalse(a.tap(MAIN_HAND),"Fused crystal treated as one colour");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.BLUE_CRYSTAL));
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(MAIN_HAND);
		h.assertTrue(a.pages("")==0,"Suppression bypassed");
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		var claim="great_register_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=hub || !DESK.equals(q.position())),"Claim conflict");
		try {
			a.tap(MAIN_HAND);
			h.assertTrue(a.pages("")==0,"Desk claim ignored");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		var data=PlayerPowers.get(b.player);
		data.discoverRealmMemory(WhiteWitness.LEND);
		var before=List.copyOf(data.realmMemories());
		h.assertTrue(a.tap(MAIN_HAND) && a.tap(MAIN_HAND) && b.tap(MAIN_HAND),"Missed reading gesture");
		h.assertTrue(a.pages("")==1 && a.pages(VaultWake.SEAL.toShortString())==1
				&& b.pages("")==1 && b.pages("light you lent")==1,"Leaked, repeated or swapped lessons");
		h.assertTrue(before.equals(data.realmMemories()) && a.player.getMainHandItem().is(PowersItems.BLUE_CRYSTAL)
				&& !hub.getBlockState(DESK).getValue(LecternBlock.HAS_BOOK),"Lesson changed a stone, roll or desk");
		h.startSequence().thenIdle(21).thenExecute(()->{
			a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			h.assertTrue(a.tap(MAIN_HAND) && a.pages("scraped clean")==1 && b.pages("")==1,"Desk failed to reopen privately");
		}).thenSucceed();
	}

	private static void vanillaBook(GameTestHelper h,ServerLevel hub,Reader a) {
		var stack=new ItemStack(Items.WRITABLE_BOOK);
		a.player.setItemInHand(OFF_HAND,stack);
		h.assertFalse(a.tap(MAIN_HAND),"Offhand book blocked");
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		a.player.setItemInHand(MAIN_HAND,stack);
		h.assertFalse(a.tap(MAIN_HAND),"Book placement blocked");
		var state=hub.getBlockState(DESK);
		var lectern=(LecternBlockEntity)hub.getBlockEntity(DESK);
		h.assertTrue(lectern!=null && !lectern.hasBook(),"Missing or occupied lectern");
		try {
			h.assertTrue(LecternBlock.tryPlaceBook(a.player,hub,DESK,state,stack),"Cannot place a real book");
			a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
			h.assertFalse(a.tap(MAIN_HAND) || !lectern.hasBook(),"Real book displaced");
		} finally {
			lectern.clearContent();
			hub.setBlock(DESK,state,Block.UPDATE_CLIENTS);
		}
	}

	private record Reader(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean tap(InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(DESK),Direction.SOUTH,DESK,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long pages(String text) {
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(p->p instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().startsWith("Great Library · ") && chat.content().getString().contains(text)).count();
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
