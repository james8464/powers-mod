package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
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
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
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

import static com.powers.realm.KingdomDefenderPosts.BIRCH_GATE;
import static com.powers.realm.PigTrail.COMPLETE;
import static com.powers.realm.PigTrail.FOUND;
import static com.powers.realm.PigTrail.SHELF;
import static com.powers.realm.PigTrail.STRIPE;
import static com.powers.realm.PigTrail.TRAIL;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

public final class PigTrailGameTests {
	@GameTest
	public void twoVisitorsOneRunaway(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middle World");
		var pen=BIRCH_GATE.south(2);
		for (var pos:List.of(BIRCH_GATE,pen,pen.west(8),STRIPE,STRIPE.north(7))) level.getChunkAt(pos);
		var gate=level.getBlockState(BIRCH_GATE);
		h.assertTrue(gate.is(Blocks.BIRCH_FENCE_GATE) && level.getBlockState(STRIPE).is(Blocks.STRIPPED_BIRCH_WOOD),
				"Missing pen gate or Coppercross stripe");
		var a=visitor(h,level,"FirstCarrot");
		var b=visitor(h,level,"LastCarrot");
		h.runBeforeTestEnd(()->PigTrail.clear(server));
		h.assertFalse(a.tap(BIRCH_GATE,MAIN_HAND),"Empty hand lost normal gate use");
		a.carrots(2);
		b.carrots(1);
		h.assertFalse(a.tap(BIRCH_GATE,OFF_HAND) || a.tap(STRIPE,MAIN_HAND),"Off-hand or remote use");
		b.stand(STRIPE.above());
		b.tap(STRIPE,MAIN_HAND);
		a.suppress(h,true);
		a.tap(BIRCH_GATE,MAIN_HAND);
		a.suppress(h,false);
		h.assertTrue(!a.has(TRAIL) && !b.has(TRAIL) && a.images().isEmpty() && b.images().isEmpty(),"Skipped or shared trail");

		h.assertTrue(a.tap(BIRCH_GATE,MAIN_HAND) && a.has(TRAIL),"Missed the shut gate");
		int dash=a.image(h,1);
		a.tap(BIRCH_GATE,MAIN_HAND);
		advance(server,56);
		h.assertTrue(a.removed(dash) && a.positions(dash).size()==28 && b.positions(dash).isEmpty()
				&& b.images().isEmpty() && !b.removed(dash) && a.images().size()==1,"Shared or interrupted escape");
		b.stand(pen);
		b.tap(BIRCH_GATE,MAIN_HAND);
		int second=b.image(h,1);
		for (var visitor:List.of(a,b)) visitor.stand(STRIPE.above());
		advance(server,1);
		h.assertTrue(b.removed(second),"Escape followed visitor into Coppercross");
		String claim="pig_trail_road";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.level()!=level || q.action()!=ProtectionAction.RITUAL
				|| !STRIPE.north(4).equals(q.position())),"Road claim conflict");
		try {
			a.tap(STRIPE,MAIN_HAND);
			h.assertTrue(a.images().size()==1,"Ran over claimed paving");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(a.tap(STRIPE,MAIN_HAND) && b.tap(STRIPE,MAIN_HAND),"Missed the stripe");
		int mine=a.image(h,2);
		int theirs=b.image(h,2);
		h.assertTrue(mine!=theirs,"Shared image");
		a.player.setShiftKeyDown(true);
		a.stand(STRIPE.above().south());
		advance(server,40);
		h.assertFalse(a.has(FOUND),"Neighbouring paving counted as the birch stripe");
		a.stand(STRIPE.above());
		advance(server,20);
		a.player.setYRot(0);
		b.suppress(h,true);
		advance(server,1);
		b.suppress(h,false);
		h.assertTrue(b.removed(theirs) && !a.removed(mine) && b.positions(mine).isEmpty(),"Suppression leaked");
		a.player.setYRot(180);
		b.tap(STRIPE,MAIN_HAND);
		int retry=b.image(h,3);
		b.player.setShiftKeyDown(true);
		advance(server,20);
		b.stand(STRIPE.above().east());
		advance(server,19);
		h.assertTrue(!a.has(FOUND) && !b.has(FOUND),"Disjoint crouching counted before tick 40");
		advance(server,1);
		h.assertTrue(a.has(FOUND) && !b.has(FOUND) && a.removed(mine) && !b.removed(retry)
				&& a.player.getInventory().countItem(Items.CARROT)==2,"Movement counted or private rescue failed");
		b.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		advance(server,1);
		b.carrots(1);
		advance(server,39);
		h.assertFalse(b.has(FOUND),"Kept progress without a carrot");
		advance(server,1);
		h.assertTrue(b.has(FOUND) && b.removed(retry) && !b.has(COMPLETE),"Retry failed");
		for (var visitor:List.of(a,b)) {
			visitor.player.setShiftKeyDown(false);
			visitor.stand(pen);
			var bag=visitor.player.getInventory();
			for (int i=0;i<bag.getNonEquipmentItems().size();i++)
				if (bag.getItem(i).isEmpty()) bag.setItem(i,new ItemStack(Items.DIRT,64));
		}
		a.tap(BIRCH_GATE,MAIN_HAND);
		var bag=a.player.getInventory();
		h.assertTrue(!a.has(COMPLETE) && bag.countItem(Items.CARROT)==2 && bag.countItem(Items.GOLDEN_CARROT)==0,
				"Full pack lost the carrot or dropped payment");
		b.tap(BIRCH_GATE,MAIN_HAND);
		h.assertTrue(b.has(COMPLETE) && b.player.getMainHandItem().is(Items.GOLDEN_CARROT)
				&& !a.has(COMPLETE),"Single carrot failed or another player received credit");
		bag.setItem(35,ItemStack.EMPTY);
		a.tap(BIRCH_GATE,MAIN_HAND);
		a.tap(BIRCH_GATE,MAIN_HAND);
		int home=a.image(h,3);
		advance(server,56);
		h.assertTrue(a.has(COMPLETE) && bag.countItem(Items.CARROT)==1 && bag.countItem(Items.GOLDEN_CARROT)==1
				&& a.positions(home).size()==28 && a.removed(home) && gate.equals(level.getBlockState(BIRCH_GATE)),
				"Incorrect reward, gate changed or homecoming missed");
		for (var pos:List.of(SHELF,SHELF.west(3).south())) level.getChunkAt(pos);
		a.stand(SHELF.south(2));
		h.assertTrue(a.tap(SHELF,MAIN_HAND),"The piglet missed the book");
		var pig=a.image(h,4);
		advance(server,32);
		h.assertTrue(a.positions(pig).getLast().equals(Vec3.atBottomCenterOf(SHELF.above()))
				&& b.positions(pig).isEmpty(),"Missed the shelf or the visitor");
		advance(server,88);
		h.assertTrue(a.removed(pig) && bag.countItem(Items.CARROT)==1 && bag.countItem(Items.GOLDEN_CARROT)==1,
				"The visit took or duplicated a carrot");
		h.succeed();
	}

	private static void advance(MinecraftServer server,int ticks) {
		for (int i=0;i<ticks;i++) PigTrail.tick(server);
	}

	private record Visitor(ServerPlayer player,EmbeddedChannel wire) {
		void stand(BlockPos feet) {
			player.setPos(Vec3.atBottomCenterOf(feet));
			player.setOnGround(true);
			player.setYRot(180);
		}
		void carrots(int n) { player.setItemInHand(MAIN_HAND,new ItemStack(Items.CARROT,n)); }
		boolean has(String key) { return PlayerPowers.get(player).realmMemories().contains(key); }
		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}
		void suppress(GameTestHelper h,boolean on) {
			player.setItemInHand(OFF_HAND,on?new ItemStack(Items.AMETHYST_SHARD):ItemStack.EMPTY);
			h.assertTrue(AmethystDampening.update(player)==on,"Unexpected suppression at "+player.blockPosition());
		}
		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}
		List<Integer> images() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(p->p.getType()==EntityTypes.PIG)
					.map(ClientboundAddEntityPacket::getId).filter(id->player.level().getEntity(id)==null).toList();
		}
		int image(GameTestHelper h,int expected) {
			var ids=images();
			h.assertTrue(ids.size()==expected && ids.stream().distinct().count()==expected,"Missing private piglet "+ids);
			int id=ids.getLast();
			h.assertTrue(sent(ClientboundSetEntityDataPacket.class).stream().anyMatch(q->q.id()==id
					&& q.packedItems().stream().anyMatch(it->Boolean.TRUE.equals(it.value()))),"Missing baby flag");
			return id;
		}
		boolean removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().anyMatch(p->p.entityIds().contains(id));
		}
		List<Vec3> positions(int id) {
			return sent(ClientboundEntityPositionSyncPacket.class).stream().filter(p->p.id()==id)
					.map(p->p.position().endPosition()).toList();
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
		var feet=BIRCH_GATE.south(2);
		p.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),180,25,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return new Visitor(p,wire);
	}
}
