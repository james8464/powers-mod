package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.CrystalTreasury;
import com.powers.realm.worldgen.FerryStand;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.CrystalTreasury.CHEST;
import static com.powers.realm.worldgen.CrystalTreasury.DESK;
import static com.powers.realm.worldgen.CrystalTreasury.socket;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class CrystalLedgerGameTests {
	@GameTest(maxTicks=150)
	public void personalSocketsNeverDepositOrShare(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var hub=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(hub!=null && hub.getBlockState(DESK).is(CrystalTreasury.COUNTER),"Missing treasury desk");
		for (var k:ColourKingdom.ALL) h.assertTrue(hub.getBlockState(socket(k)).is(CrystalTreasury.lens(k)),"Missing "+k+" lens");
		var a=reader(h,"FirstAssayer");
		var b=reader(h,"LastAssayer");
		var orange=socket(ColourKingdom.ORANGE);
		a.stand(server.overworld(),DESK.north());
		h.assertFalse(a.tap(DESK,MAIN_HAND),"Overworld desk answered");
		privateStorage(h,hub,a,b);
		a.stand(hub,DESK.north().east(2));
		b.stand(hub,DESK.north(2));
		h.assertFalse(a.tap(DESK,OFF_HAND) || a.tap(socket(ColourKingdom.VIOLET),MAIN_HAND),"Offhand or remote read");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertFalse(a.tap(DESK,MAIN_HAND),"Unrelated tool intercepted");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(PowersItems.ORANGE_CRYSTAL));
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(orange,MAIN_HAND);
		h.assertTrue(a.lines("Crystal treasury")==0,"Suppressed visitor read a lens");
		a.player.setItemInHand(OFF_HAND,new ItemStack(PowersItems.YELLOW_CRYSTAL));
		var pack=a.player.getInventory();
		pack.setItem(9,new ItemStack(PowersItems.ORANGE_CRYSTAL));
		pack.setItem(35,new ItemStack(PowersItems.GREEN_CRYSTAL));
		b.player.getInventory().setItem(9,new ItemStack(PowersItems.RAINBOW_CRYSTAL));
		var data=PlayerPowers.get(a.player);
		data.discoverRealmMemory(ChamberGifts.key(ColourKingdom.RED));
		data.discoverRealmMemory(SevenFares.key(ColourKingdom.BLUE));
		var before=List.copyOf(data.realmMemories());
		var other=List.copyOf(PlayerPowers.get(b.player).realmMemories());
		String claim="treasury_desk_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=hub || !DESK.equals(q.position())),"Claim conflict");
		try {
			a.tap(orange,MAIN_HAND);
			h.assertTrue(a.lines("Crystal treasury")==0,"Lens bypassed the desk claim");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.tap(orange,MAIN_HAND) && a.tap(orange,MAIN_HAND) && b.tap(DESK,MAIN_HAND),"Reading gestures missed");
		h.assertTrue(a.lines("3/7 carried · 1/7 fares")==1 && a.lines("◆ Orange")==1 && a.lines("◇ Red")==1
				&& a.lines("▣ Violet")==1 && a.lines("1/7 stored")==1 && a.lines("+ Blue")==1 && a.lines("fused Rainbow Crystal")==0,"First reader's count or receipts");
		h.assertTrue(b.lines("0/7 carried · 0/7 fares")==1 && b.lines("fused Rainbow Crystal")==1
				&& b.lines("0/7 stored")==1 && b.lines("▣ Violet")==0 && b.lines("Crystal treasury")==1,"Fused stone counted as seven or neighbour's account leaked");
		h.assertTrue(a.lights(ColourKingdom.ORANGE)==1 && a.lights(ColourKingdom.YELLOW)==1
				&& b.lights(ColourKingdom.ORANGE)==0 && b.lights(ColourKingdom.YELLOW)==0,"Private lights leaked or repeated");
		h.assertTrue(a.player.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL) && pack.getItem(9).is(PowersItems.ORANGE_CRYSTAL)
				&& pack.getItem(35).is(PowersItems.GREEN_CRYSTAL) && a.player.getOffhandItem().is(PowersItems.YELLOW_CRYSTAL)
				&& b.player.getInventory().getItem(9).is(PowersItems.RAINBOW_CRYSTAL)
				&& before.equals(data.realmMemories()) && other.equals(PlayerPowers.get(b.player).realmMemories()),
				"A visitor deposited a stone or changed a receipt");
		b.player.setItemInHand(OFF_HAND,a.player.getOffhandItem());
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		h.startSequence().thenIdle(21).thenExecute(()->{
			h.assertTrue(a.tap(DESK,MAIN_HAND) && b.tap(DESK,MAIN_HAND),"Desk did not reopen");
			h.assertTrue(a.lines("2/7 carried")==1 && b.lines("1/7 carried")==1
					&& a.lights(ColourKingdom.YELLOW)==1 && b.lights(ColourKingdom.YELLOW)==1,
					"Transfer counts "+a.lines("2/7 carried")+" "+b.lines("1/7 carried")+" yellow "+a.lights(ColourKingdom.YELLOW)+" "+b.lights(ColourKingdom.YELLOW)+" pos "+a.player.blockPosition()+" "+b.player.blockPosition());
			for (var k:ColourKingdom.ALL) h.assertTrue(hub.getBlockState(socket(k)).is(CrystalTreasury.lens(k)),"Changed "+k+" lens");
		}).thenIdle(21).thenExecute(()->outdoorMounts(h,hub,a,b)).thenSucceed();
	}

	private static void outdoorMounts(GameTestHelper h,ServerLevel hub,Reader a,Reader b) {
		var positions=new HashSet<BlockPos>();
		for (var k:ColourKingdom.ALL) {
			var pos=FerryStand.socket(k);
			h.assertTrue(positions.add(pos) && hub.getBlockState(pos).is(FerryStand.wool(k))
					&& hub.getBlockState(pos.below()).is(Blocks.COBBLESTONE_WALL)
					&& hub.getBlockState(pos.above()).is(Blocks.SMOOTH_STONE_SLAB),"Broken outdoor mount "+k);
		}
		var orange=FerryStand.socket(ColourKingdom.ORANGE);
		var yellow=FerryStand.socket(ColourKingdom.YELLOW);
		var first=FerryStand.face(ColourKingdom.ORANGE);
		var second=FerryStand.face(ColourKingdom.YELLOW);
		h.assertFalse(a.tap(orange,MAIN_HAND,first),"Read outdoor wool from inside the treasury");
		a.stand(hub,orange.relative(first,2).below());
		b.stand(hub,yellow.relative(second,2).below());
		h.assertFalse(a.tap(orange,OFF_HAND,first),"Offhand opened the outdoor tally");
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		h.assertTrue(a.tap(orange,MAIN_HAND,first) && a.lines("2/7 carried")==1,"Suppression missed a mount or cast a crystal");
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		String key="ferry_mount_test";
		h.assertTrue(PowerProtectionAdapters.register(key,0,q->q.action()!=ProtectionAction.RITUAL || q.level()!=hub
				|| !yellow.equals(q.position()) && !DESK.equals(q.position())),"Mount claim conflict");
		try {
			h.assertTrue(b.tap(yellow,MAIN_HAND,second) && b.lines("1/7 carried")==1,"Claimed wool answered");
			h.assertTrue(a.tap(orange,MAIN_HAND,first) && a.lines("2/7 carried · 1/7 fares · 1/7 stored")==2,
					"A distant claim blocked a local reading or changed its tally");
		} finally {
			PowerProtectionAdapters.unregister(key);
		}
		h.assertTrue(b.tap(yellow,MAIN_HAND,second) && b.lines("1/7 carried · 0/7 fares · 0/7 stored")==2,
				"Empty hand missed the second visitor's tally");
		for (var k:ColourKingdom.ALL) {
			var pos=FerryStand.socket(k);
			var face=FerryStand.face(k);
			a.stand(hub,pos.relative(face,2).below());
			h.assertTrue(a.tap(pos,MAIN_HAND,face),"Held crystal fell through at "+k);
			h.assertTrue(a.lights(pos,face)==(k==ColourKingdom.ORANGE || k==ColourKingdom.GREEN ? 1 : 0)
					&& b.lights(pos,face)==(k==ColourKingdom.YELLOW ? 1 : 0),"Wrong private light at "+k);
		}
		h.assertTrue(a.lines("2/7 carried")==2 && a.player.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL)
				&& a.player.getEnderChestInventory().getItem(0).is(PowersItems.VIOLET_CRYSTAL),
				"Repeated outdoor read or missing crystal");
	}

	private static void privateStorage(GameTestHelper h,ServerLevel hub,Reader a,Reader b) {
		a.stand(hub,CHEST.south());
		b.stand(hub,CHEST.south(2));
		var hit=new BlockHitResult(Vec3.atCenterOf(CHEST).add(0,0,.5),Direction.SOUTH,CHEST,false);
		for (var reader:List.of(a,b)) {
			h.assertFalse(reader.tap(CHEST,MAIN_HAND),"The ledger intercepted the Ender chest");
			hub.getBlockState(CHEST).useWithoutItem(hub,reader.player,hit);
			h.assertTrue(reader.player.containerMenu instanceof ChestMenu,"Vanilla Ender chest did not open");
		}
		// Leave a crystal in safekeeping. The count at the desk must still include only carried stones.
		a.player.getEnderChestInventory().setItem(0,new ItemStack(PowersItems.VIOLET_CRYSTAL));
		h.assertTrue(a.player.containerMenu.getSlot(0).getItem().is(PowersItems.VIOLET_CRYSTAL)
				&& b.player.containerMenu.getSlot(0).getItem().isEmpty(),"Visitors shared a vault");
		a.player.closeContainer();
		b.player.closeContainer();
	}

	private record Reader(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),0,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			return tap(pos,hand,Direction.NORTH);
		}

		boolean tap(BlockPos pos,InteractionHand hand,Direction side) {
			var point=Vec3.atCenterOf(pos).add(.5*side.getStepX(),0,.5*side.getStepZ());
			var hit=new BlockHitResult(point,side,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long lines(String text) {
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundSystemChatPacket chat
					&& chat.content().getString().contains(text)).count();
		}

		long lights(ColourKingdom k) {
			return lights(socket(k),Direction.NORTH);
		}

		// Check the precise face so a particle behind a mount cannot count as a lit frame.
		long lights(BlockPos pos,Direction side) {
			wire.flushOutbound();
			var center=Vec3.atCenterOf(pos).add(.62*side.getStepX(),0,.62*side.getStepZ());
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundLevelParticlesPacket fx
					&& center.distanceToSqr(fx.x(),fx.y(),fx.z())<.01).count();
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
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.getInventory().setSelectedSlot(1); // First Awakening occupies slot zero.
		return new Reader(player,wire);
	}
}
