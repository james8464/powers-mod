package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.TempleRite.DAIS;

/** Observe the actual outgoing entities at two connections, including their retirement. */
public final class TempleFlightGameTests {
	@GameTest(maxTicks = 600)
	public void sevenFiguresLeaveNoBodies(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var middle=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(middle!=null,"Missing Middleworld");
		TempleFlight.clear(server);
		for (int dx=-1; dx<=2; dx++) for (int dz=-1; dz<=1; dz++)
			middle.getChunkAt(DAIS.offset(dx*16,0,dz*16));
		var first=enter(h,middle,"torch");
		var second=enter(h,middle,"taper");
		h.runBeforeTestEnd(() -> TempleFlight.clear(server));
		h.assertTrue(TempleFlight.release(first.player),"The altar gave no vision");
		h.assertFalse(TempleFlight.release(second.player),"Two readers started two casts");
		var spawns=first.spawns();
		var ids=spawns.stream().map(ClientboundAddEntityPacket::getId).toList();
		h.assertTrue(ids.size()==7 && Set.copyOf(ids).size()==7
						&& ids.equals(second.spawns().stream().map(ClientboundAddEntityPacket::getId).toList()),
				"Readers saw different figures or duplicate IDs");
		for (var k : ColourKingdom.ALL) {
			h.assertTrue(spawns.stream().anyMatch(p -> TempleRite.feet(k).equals(
					BlockPos.containing(p.getX(),p.getY(),p.getZ()))),"No figure on "+k);
		}
		h.assertTrue(ids.stream().noneMatch(id -> middle.getEntity(id.intValue())!=null),"A projection became a real mob");
		h.startSequence()
				.thenIdle(75)
				.thenExecute(() -> h.assertTrue(ids.stream().allMatch(id -> first.moves(id).isEmpty()),
						"The circle moved before the silence ended"))
				.thenIdle(27)
				.thenExecute(() -> {
					long running=ids.stream().filter(id -> !first.moves(id).isEmpty()).count();
					h.assertTrue(running>0 && running<7,"Expected staggered departures, saw "+running);
				})
				.thenIdle(155)
				.thenExecute(() -> {
					h.assertTrue(first.spawns().size()==7 && second.spawns().size()==7,"The scene duplicated a figure");
					for (int id : ids) {
						var steps=first.moves(id);
						h.assertTrue(!steps.isEmpty() && steps.equals(second.moves(id)),"Viewers saw different paths");
						var end=steps.getLast().position().endPosition();
						h.assertTrue(end.x>-154 && end.x<-149 && end.y==91,"Unexpected last step "+end);
						for (var packet : steps) {
							var pos=packet.position().endPosition();
							h.assertTrue(pos.x<-161 || Math.abs(pos.z-DAIS.getZ()-.5)<=4,"Missed the aisle at "+pos);
						}
						h.assertTrue(first.removed(id)==1 && second.removed(id)==1,"A figure lingered after the flight");
					}
					first.player.setPos(DAIS.getX()+.5,DAIS.getY(),DAIS.getZ()+.5);
					h.assertTrue(TempleFlight.release(first.player),"Finished vision retained its server slot");
					var again=first.spawns().getLast().getId();
					TempleFlight.clear(server);
					h.assertTrue(first.removed(again)==1 && second.removed(again)==1,"Shutdown left a visible ghost");
				})
				.thenSucceed();
	}

	private record Witness(ServerPlayer player,EmbeddedChannel channel) {
		private <T> List<T> sent(Class<T> type) {
			channel.runPendingTasks();
			return channel.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}
		List<ClientboundAddEntityPacket> spawns() {
			return sent(ClientboundAddEntityPacket.class).stream()
					.filter(packet -> packet.getType()==PowersEntities.DARKNESS_CREATURE).toList();
		}
		List<ClientboundEntityPositionSyncPacket> moves(int id) {
			return sent(ClientboundEntityPositionSyncPacket.class).stream().filter(p -> p.id()==id).toList();
		}
		long removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().filter(p -> p.entityIds().contains(id)).count();
		}
	}

	private static Witness enter(GameTestHelper h,ServerLevel middle,String name) {
		var server=middle.getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var player=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var channel=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(player);
			channel.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.teleportTo(middle,DAIS.getX()+.5,DAIS.getY(),DAIS.getZ()+.5,Set.of(),0,0,false);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		return new Witness(player,channel);
	}
}
