package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.UUID;

import static com.powers.realm.worldgen.BeaconShelter.EYE;
import static net.minecraft.world.InteractionHand.*;

public final class BeaconSalmonGameTests {
	@GameTest(maxTicks=150)
	public void onlyTheRescuersHearTheSalmon(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null && level.getBlockState(EYE).is(Blocks.CHISELED_COPPER.waxed().unaffected()),"Missing fish eye");
		var a=reader(h,level,"Pocket",0);
		var b=reader(h,level,"Fin",1);
		a.tap(MAIN_HAND);
		h.assertTrue(a.heard(0) && a.memories()==0,"Spoke before the rescue");
		PlayerPowers.get(a.p).discoverRealmMemory(BeaconRescue.COMPLETE);
		h.assertFalse(a.tap(OFF_HAND),"Offhand triggered the fish");
		a.p.setItemInHand(MAIN_HAND,Items.SALMON.getDefaultInstance());
		h.assertFalse(a.tap(MAIN_HAND),"A held fish opened the memory");
		h.assertTrue(a.p.getMainHandItem().is(Items.SALMON),"Consumed the fish");
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		String claim="beacon_salmon_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
				|| q.level()!=level || !EYE.equals(q.position())),"Claim conflict");
		try {
			a.tap(MAIN_HAND);
			h.assertTrue(a.heard(0) && a.memories()==0,"A protected mosaic spoke");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.tap(MAIN_HAND) && a.tap(MAIN_HAND) && a.heard(1) && a.memories()==1,"Missing or repeated voices");
		h.assertTrue(b.heard(0) && b.memories()==0,"A companion overheard the memory");
		PlayerPowers.get(b.p).discoverRealmMemory(BeaconRescue.COMPLETE);
		h.assertTrue(b.tap(MAIN_HAND) && b.heard(1) && b.memories()==1,"Second rescuer shared the delay");
		h.startSequence().thenIdle(95).thenExecute(()->{
			h.assertTrue(a.tap(MAIN_HAND) && a.heard(1),"Replayed before five seconds");
		}).thenIdle(6).thenExecute(()->{
			h.assertTrue(a.tap(MAIN_HAND) && a.heard(2) && a.memories()==1 && b.heard(1)
					&& a.p.getMainHandItem().isEmpty(),"Missed replay or duplicated the discovery");
		}).thenSucceed();
	}

	private record Reader(ServerPlayer p,EmbeddedChannel wire) {
		boolean tap(InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(EYE),Direction.SOUTH,EYE,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long memories() {
			return PlayerPowers.get(p).realmMemories().stream().filter(BeaconSalmon.MEMORY::equals).count();
		}

		boolean heard(int times) {
			wire.runPendingTasks();
			wire.flushOutbound();
			int voices=0,sounds=0;
			for (Object packet:wire.outboundMessages()) {
				if (packet instanceof ClientboundSystemChatPacket chat
						&& chat.content().getString().contains("salmon in my pocket")
						&& chat.content().getString().contains("which way to swim")) voices++;
				if (packet instanceof ClientboundSoundPacket sound && sound.getSound().value()==SoundEvents.SALMON_FLOP
						&& sound.getX()==EYE.getX()+.5 && sound.getY()==69 && sound.getZ()==EYE.getZ()+1.5) sounds++;
			}
			return voices==times && sounds==times;
		}
	}

	private static Reader reader(GameTestHelper h,ServerLevel level,String name,int offset) {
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
		p.teleportTo(level,EYE.getX()+.5+offset,69,EYE.getZ()+3.5,Set.of(),180,-15,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return new Reader(p,wire);
	}
}
