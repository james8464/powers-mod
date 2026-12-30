package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.gametest.RiteTestPilot;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static com.powers.realm.IndexOfNight.INDIGO;
import static com.powers.realm.worldgen.LibraryCatalogue.CABINET;
import static com.powers.realm.worldgen.LibraryCatalogue.DESK;
import static com.powers.realm.worldgen.SeaDesk.BREACH;
import static com.powers.realm.worldgen.SeaDesk.LEFT;
import static com.powers.realm.worldgen.SeaDesk.RIGHT;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class NightIndexGameTests {
	private static ServerLevel site(GameTestHelper h) {
		return h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
	}

	private static void stand(ServerPlayer p,ServerLevel level,BlockPos feet) {
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,0,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setShiftKeyDown(false);
		p.setOnGround(true);
	}


	private static boolean tap(ServerPlayer p,BlockPos pos) {
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
		return UseBlockCallback.EVENT.invoker().interact(p,p.level(),MAIN_HAND,hit)==InteractionResult.SUCCESS;
	}


	@GameTest
	public void theSixthPaneBindsExactlyOneUnmarkedBook(GameTestHelper h) {
		var l=site(h);
		for (var pos:new BlockPos[]{DESK,INDIGO,CABINET}) l.getChunkAt(pos);
		var p=RiteTestPilot.survival(h);
		var data=PlayerPowers.get(p);
		stand(p,l,CABINET.south(3).below());
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.BOOK));
		h.assertTrue(tap(p,CABINET) && p.getMainHandItem().is(Items.BOOK),"Early binding");
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		stand(p,l,DESK.south(2));
		h.assertTrue(tap(p,DESK) && data.realmMemories().contains(IndexOfNight.NOTE),"Missing desk");
		stand(p,l,INDIGO.above());
		tap(p,INDIGO.west());
		h.assertFalse(data.realmMemories().contains(IndexOfNight.MARK),"Wrong colour");
		p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		tap(p,INDIGO);
		h.assertFalse(data.realmMemories().contains(IndexOfNight.MARK),"Read through amethyst");
		p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		AmethystDampening.update(p);
		h.assertTrue(tap(p,INDIGO) && data.realmMemories().contains(IndexOfNight.MARK),"Lost inscription");
		stand(p,l,CABINET.south(3).below());
		p.setShiftKeyDown(true);
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.BOOK,2));
		h.assertTrue(tap(p,CABINET) && p.getMainHandItem().getCount()==2,"Replaced the whole stack");
		var bound=new ItemStack(Items.BOOK);
		bound.set(DataComponents.CUSTOM_NAME,Component.literal("A keepsake"));
		p.setItemInHand(MAIN_HAND,bound);
		tap(p,CABINET);
		h.assertTrue(p.getMainHandItem()==bound,"Overwrote named property");
		p.setItemInHand(MAIN_HAND,new ItemStack(Items.BOOK));
		String id="cabinet_claim";
		h.assertTrue(PowerProtectionAdapters.register(id,0,q->q.action()!=ProtectionAction.RITUAL || !CABINET.equals(q.position())),"Claim");
		try {
			tap(p,CABINET);
			h.assertTrue(p.getMainHandItem().is(Items.BOOK) && !data.realmMemories().contains(IndexOfNight.BOUND),"Bypassed claim");
		} finally { PowerProtectionAdapters.unregister(id); }
		h.assertTrue(tap(p,CABINET) && IndexOfNight.isCopy(p.getMainHandItem()) && data.realmMemories().contains(IndexOfNight.BOUND),"No book");
		h.succeed();
	}

	@GameTest
	public void aLoanLetsOnlyTheReaderSeeTheBreach(GameTestHelper h) {
		var level=site(h);
		var server=level.getServer();
		for (var pos:new BlockPos[]{BREACH,LEFT,RIGHT,LEFT.west(5)}) level.getChunkAt(pos);
		var a=reader(h,level,"Binder");
		var b=reader(h,level,"Visitor");
		h.runBeforeTestEnd(()->IndexOfNight.clear(server));
		stand(a.p,level,LEFT.north());
		stand(b.p,level,RIGHT.south());
		a.p.setShiftKeyDown(true);
		a.p.setItemInHand(OFF_HAND,IndexOfNight.copy());
		var floor=level.getBlockState(BREACH);
		h.assertTrue(tap(a.p,LEFT),"Chair lost");
		for (int i=0;i<60;i++) IndexOfNight.tick(server);
		h.assertTrue(a.drawn()>20 && b.drawn()==0 && a.drawn()>a.gone(),"A reflection leaked or is missing");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		IndexOfNight.tick(server);
		h.assertTrue(a.drawn()==a.gone() && !a.learned(),"Did not clear on book transfer");
		b.p.setItemInHand(OFF_HAND,IndexOfNight.copy());
		b.p.setShiftKeyDown(true);
		h.assertTrue(tap(b.p,RIGHT),"Second chair");
		for (int i=0;i<100;i++) IndexOfNight.tick(server);
		h.assertTrue(b.drawn()>20 && b.drawn()==b.gone() && b.learned() && !a.learned(),"Shared story or stranded displays");
		h.assertTrue(level.getBlockState(BREACH)==floor && level.getBlockState(BREACH.above()).isAir(),"Changed mirror");
		h.succeed();
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		boolean learned() { return PlayerPowers.get(p).realmMemories().contains(IndexOfNight.SEEN); }

		<T> java.util.List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		java.util.List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==EntityTypes.BLOCK_DISPLAY)
					.map(ClientboundAddEntityPacket::getId).toList();
		}

		int drawn() { return images().size(); }

		int gone() {
			var removed=sent(ClientboundRemoveEntitiesPacket.class);
			return (int)images().stream().filter(id->removed.stream().anyMatch(pkt->pkt.entityIds().contains(id.intValue()))).count();
		}
	}

	private static Reader reader(GameTestHelper h,ServerLevel level,String name) {
		var server=level.getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(()->{
			if (server.getPlayerList().getPlayer(p.getUUID())==p) server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		return new Reader(p,wire);
	}
}
