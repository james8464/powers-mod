package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.power.AmethystDampening;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.worldgen.BeyondMeadow;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.BeyondMeadow.FOOT;
import static com.powers.realm.worldgen.BeyondMeadow.LANDING;
import static com.powers.realm.worldgen.BeyondMeadow.LAPIS;
import static com.powers.realm.worldgen.BeyondMeadow.WAYSTEP;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class MeadowGuideGameTests {
	@GameTest
	public void oneFieldTwoVisitors(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		for (int z=WAYSTEP.getZ();z<=FOOT.getZ();z+=16) level.getChunkAt(new BlockPos(8,74,z));
		level.getChunkAt(FOOT);
		h.assertTrue(level.getBlockState(LAPIS).is(Blocks.LAPIS_BLOCK) && level.getBlockState(LANDING).is(Blocks.SEA_LANTERN)
				&& level.getBlockState(FOOT).is(Blocks.PACKED_ICE),"Missing meadow markers");
		var a=visitor(h,level,"MeadowWalker");
		var b=visitor(h,level,"MeadowWatcher");
		h.runBeforeTestEnd(()->MeadowGuide.clear(server));

		a.p.setItemInHand(MAIN_HAND,new ItemStack(Items.DIRT));
		h.assertFalse(a.touch(MAIN_HAND),"A full hand started the guide");
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(a.touch(OFF_HAND),"Off hand started the guide");
		a.walk(2010);
		h.assertFalse(a.touch(MAIN_HAND),"Remote activation");
		a.walk(1992);
		a.suppress(h,true);
		a.touch(MAIN_HAND);
		a.suppress(h,false);
		String claim="guide_lapis";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.level()!=level || q.action()!=ProtectionAction.RITUAL
				|| !LAPIS.equals(q.position())),"Test claim conflict");
		try {
			a.touch(MAIN_HAND);
			h.assertTrue(a.images().isEmpty(),"Suppression or a claim was bypassed");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.touch(MAIN_HAND) && a.touch(MAIN_HAND),"Lapis not handled");
		int mine=a.image(h,1);
		advance(server,180);
		var held=a.positions(mine);
		h.assertTrue(!held.isEmpty() && held.getLast().z<LANDING.getZ()+.5 && !a.gone(mine)
				&& b.images().isEmpty() && b.positions(mine).isEmpty(),"Guide left a slow player or leaked");
		b.touch(MAIN_HAND);
		int theirs=b.image(h,1);
		advance(server,20);
		b.suppress(h,true);
		advance(server,1);
		b.suppress(h,false);
		h.assertTrue(theirs!=mine && b.gone(theirs) && !a.gone(mine) && b.positions(mine).isEmpty()
				&& a.positions(theirs).isEmpty(),"One player cancelled the other’s guide");

		for (int z=1993;z<=2097;z++) {
			a.walk(z);
			advance(server,5);
		}
		advance(server,80);
		var route=a.positions(mine);
		h.assertTrue(route.stream().anyMatch(v->v.z==LANDING.getZ()+.5 && v.y<75.7)
				&& route.getLast().z==FOOT.getZ()+.5 && route.getLast().y>97 && a.gone(mine),"Missed lamp or stairs");
		h.assertTrue(a.lines("field when it was blue")==1 && a.lines("waiting for you at the table")==1
				&& b.lines("field when it was blue")==0 && b.lines("waiting for you at the table")==0
				&& !b.gone(mine),"A line repeated or went to the wrong player");

		a.walk(1992);
		a.touch(MAIN_HAND);
		int again=a.image(h,2);
		a.p.setShiftKeyDown(true);
		a.touch(MAIN_HAND);
		a.p.setShiftKeyDown(false);
		h.assertTrue(a.gone(again),"Crouch-use did not dismiss");
		a.touch(MAIN_HAND);
		int abandoned=a.image(h,3);
		a.walk(2040);
		advance(server,1);
		h.assertTrue(a.gone(abandoned),"Projection stayed after the visitor left");
		a.walk(1992);
		a.touch(MAIN_HAND);
		int idle=a.image(h,4);
		advance(server,2000);
		h.assertTrue(a.gone(idle) && a.lines("waiting for you at the table")==1,"Abandoned walk stayed or completed itself");
		a.touch(MAIN_HAND);
		int last=a.image(h,5);
		MeadowGuide.clear(server);
		h.assertTrue(a.gone(last),"Shutdown left the guide visible");
		h.succeed();
	}

	private static void advance(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) MeadowGuide.tick(server);
	}

	private record Visitor(ServerPlayer p,EmbeddedChannel wire) {
		void walk(int z) { p.setPos(8.5,BeyondMeadow.walkHeight(z),z+.5); }
		boolean touch(InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(LAPIS),Direction.UP,LAPIS,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}
		void suppress(GameTestHelper h,boolean on) {
			p.setItemInHand(OFF_HAND,on?new ItemStack(Items.AMETHYST_SHARD):ItemStack.EMPTY);
			h.assertTrue(AmethystDampening.update(p)==on,"Unexpected suppression at "+p.blockPosition());
		}
		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}
		List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==EntityTypes.ALLAY)
					.map(ClientboundAddEntityPacket::getId).toList();
		}
		int image(GameTestHelper h,int expected) {
			var ids=images();
			h.assertTrue(ids.size()==expected && ids.stream().distinct().count()==expected
					&& p.level().getEntity(ids.getLast())==null,"Missing, duplicated or real allay "+ids);
			return ids.getLast();
		}
		boolean gone(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().anyMatch(q->q.entityIds().contains(id));
		}
		List<Vec3> positions(int id) {
			return sent(ClientboundEntityPositionSyncPacket.class).stream().filter(q->q.id()==id)
					.map(q->q.position().endPosition()).toList();
		}
		long lines(String text) {
			return sent(ClientboundSystemChatPacket.class).stream().filter(q->q.content().getString().contains(text)).count();
		}
	}

	private static Visitor visitor(GameTestHelper h,ServerLevel level,String name) {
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
		p.setGameMode(GameType.SURVIVAL);
		p.teleportTo(level,8.5,75,1992.5,Set.of(),0,25,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return new Visitor(p,wire);
	}
}
