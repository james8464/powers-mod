package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.SwordWatch.BELL;
import static com.powers.realm.SwordWatch.COMPLETE;
import static com.powers.realm.SwordWatch.EAST;
import static com.powers.realm.SwordWatch.FLOOR;
import static com.powers.realm.SwordWatch.RESCUED;
import static com.powers.realm.SwordWatch.WEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Two private attacks on one pair of real gates. Advance only the encounter clock. */
public final class SwordWatchGameTests {
	@GameTest
	public void twoWatchersMustSaveTheirOwnGates(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middle World");
		for (var pos:List.of(BELL,WEST,EAST,FLOOR)) level.getChunkAt(pos);
		h.assertTrue(level.getBlockState(BELL).is(Blocks.BELL) && level.getBlockState(BELL.below()).is(Blocks.GOLD_BLOCK)
				&& level.getBlockState(WEST).is(Blocks.CHISELED_STONE_BRICKS) && level.getBlockState(EAST).is(Blocks.CHISELED_STONE_BRICKS)
				&& level.getBlockState(FLOOR).is(Blocks.GOLD_BLOCK),"Missing native bell, thresholds or palace sun");
		var a=watcher(h,level,"EastFirst");
		var b=watcher(h,level,"WestFirst");
		h.runBeforeTestEnd(() -> SwordWatch.clear(server));

		a.tap(FLOOR);
		a.tap(WEST);
		a.tap(EAST);
		h.assertTrue(a.count(COMPLETE)==0 && a.count(RESCUED)==0,"Skipped the watch");
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.BRUSH));
		h.assertFalse(a.tap(BELL),"Occupied hand intercepted");
		a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		a.suppress(h,true);
		a.tap(BELL);
		a.suppress(h,false);
		h.assertTrue(a.images().isEmpty(),"Suppressed or occupied hand started the attack");
		h.assertTrue(a.tap(BELL),"Bell missed");
		var abandoned=a.pair(h,0);
		h.assertTrue(b.images().isEmpty(),"Bystander saw the attack");
		a.stand(BELL.south(14)); // z -2799, one block beyond the south limit
		advance(server,1);
		h.assertTrue(abandoned.stream().allMatch(a::removed) && abandoned.stream().noneMatch(b::removed),
				"Leaving the bridge left ghosts or sent bystander removals");

		a.tap(BELL);
		b.tap(BELL);
		var first=a.pair(h,2);
		var second=b.pair(h,0);
		h.assertTrue(first.stream().noneMatch(second::contains),"Watchers shared fireball IDs");
		advance(server,59);
		a.tap(WEST);
		advance(server,1);
		h.assertTrue(first.stream().allMatch(id -> a.positions(id).size()>1 && b.positions(id).isEmpty()),"Private flight missing or broadcast");
		h.assertTrue(a.tap(EAST) && b.tap(WEST),"Frozen thresholds missed");
		a.tap(EAST);
		h.assertTrue(a.count(RESCUED)==0 && b.count(RESCUED)==0,"Early, repeated or another watcher's touch counted");
		a.tap(WEST);
		h.assertTrue(a.count(RESCUED)==1 && a.count(COMPLETE)==0 && first.stream().allMatch(a::removed)
				&& second.stream().anyMatch(id -> !b.removed(id)),"First rescue failed or closed both attacks");
		var frozen=second.stream().filter(id -> !b.removed(id)).findFirst().orElseThrow();
		var stopped=b.positions(frozen).getLast();
		advance(server,399);
		h.assertTrue(!b.removed(frozen) && b.positions(frozen).getLast().equals(stopped),"Fireball moved or vanished before timeout");
		advance(server,1);
		b.tap(EAST);
		b.tap(FLOOR);
		h.assertTrue(second.stream().allMatch(b::removed) && b.count(RESCUED)==0 && b.count(COMPLETE)==0,
				"Tick 460 still allowed a rescue or inherited the other reward");

		b.tap(BELL);
		var retry=b.pair(h,2);
		advance(server,60);
		b.tap(WEST);
		advance(server,399);
		b.tap(EAST);
		h.assertTrue(b.count(RESCUED)==1 && retry.stream().allMatch(b::removed),"Tick 459 lost the west-first rescue");
		a.stand(FLOOR.above());
		a.suppress(h,true);
		a.tap(FLOOR);
		a.suppress(h,false);
		h.assertTrue(a.count(COMPLETE)==0 && b.count(COMPLETE)==0,"Suppressed visit completed the watch");
		for (var visitor:List.of(a,b)) {
			h.assertTrue(visitor.count(COMPLETE)==0 && visitor.tap(visitor==a?FLOOR:FLOOR.east()),"Palace sun missed or shared");
			visitor.tap(FLOOR);
			h.assertTrue(visitor.count(COMPLETE)==1 && visitor.count(RESCUED)==1,"Missing or duplicate palace memory");
		}
		h.succeed();
	}

	private static void advance(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) SwordWatch.tick(server);
	}

	private record Watcher(ServerPlayer player,EmbeddedChannel wire) {
		void stand(BlockPos feet) {
			player.setPos(Vec3.atBottomCenterOf(feet));
			player.setOnGround(true);
		}
		boolean tap(BlockPos pos) {
			stand(pos.equals(BELL)?pos.south():pos.above());
			return SwordWatch.use(player,pos);
		}
		void suppress(GameTestHelper h,boolean on) {
			player.setItemInHand(OFF_HAND,on?new ItemStack(Items.AMETHYST_SHARD):ItemStack.EMPTY);
			h.assertTrue(AmethystDampening.update(player)==on,"Unexpected suppression at "+player.blockPosition());
		}
		long count(String memory) {
			return PlayerPowers.get(player).realmMemories().stream().filter(memory::equals).count();
		}
		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}
		List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(p -> p.getType()==EntityTypes.FIREBALL)
					.map(ClientboundAddEntityPacket::getId).toList();
		}
		List<Integer> pair(GameTestHelper h,int previous) {
			var ids=images();
			h.assertTrue(ids.size()==previous+2 && ids.stream().distinct().count()==ids.size()
					&& ids.stream().noneMatch(id -> player.level().getEntity(id)!=null),"Missing, reused or physical fireball "+ids);
			return ids.subList(previous,ids.size());
		}
		boolean removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().anyMatch(p -> p.entityIds().contains(id));
		}
		List<Vec3> positions(int id) {
			return sent(ClientboundEntityPositionSyncPacket.class).stream().filter(p -> p.id()==id)
					.map(p -> p.position().endPosition()).distinct().toList();
		}
	}

	private static Watcher watcher(GameTestHelper h,ServerLevel level,String name) {
		var server=level.getServer();
		var profile=new GameProfile(UUID.randomUUID(),name);
		var cookie=CommonListenerCookie.createInitial(profile,false);
		var p=new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection=new Connection(PacketFlow.SERVERBOUND);
		var wire=new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,p,cookie);
		h.runBeforeTestEnd(() -> {
			server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		var feet=BELL.south();
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,50,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return new Watcher(p,wire);
	}
}
