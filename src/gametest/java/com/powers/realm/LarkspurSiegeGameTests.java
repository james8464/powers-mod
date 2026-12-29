package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
import com.powers.PowersMod;
import com.powers.player.PlayerEnergyHistory;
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
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.LarkspurSiege.BELL;
import static com.powers.realm.LarkspurSiege.EAST;
import static com.powers.realm.LarkspurSiege.WEST;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** One real rampart. Let the first siege time out, then share the opposite firing order. */
public final class LarkspurSiegeGameTests {
	@GameTest(maxTicks=1190)
	public void twoGunsOneBluff(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		var ridge=new BlockPos(987,127,-3467);
		h.assertTrue(level!=null && level.getBlockState(BELL).is(Blocks.BELL)
				&& level.getBlockState(BELL.below()).is(Blocks.GOLD_BLOCK)
				&& !level.isEmptyBlock(ridge),"Missing native deck or bluff");
		gun(h,level,WEST,false);
		gun(h,level,EAST,false);
		var a=visitor(h,"BluffWest");
		var b=visitor(h,"BluffEast");
		var outsider=visitor(h,"BluffLookout");
		h.runBeforeTestEnd(() -> LarkspurSiege.clear(server));
		a.stand(server.overworld(),BELL);
		h.assertFalse(a.tap(BELL,MAIN_HAND),"An Overworld bell started a siege");
		a.stand(level,BELL);
		b.stand(level,EAST);
		outsider.stand(level,WEST);
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		h.assertFalse(a.tap(BELL,MAIN_HAND),"Occupied main hand joined");
		a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(a.tap(BELL,OFF_HAND),"Offhand joined");
		h.assertTrue(a.tap(BELL,MAIN_HAND) && a.tap(BELL,MAIN_HAND),"Bell callback missing");
		a.stand(level,WEST);
		outsider.stand(level,BELL);
		h.startSequence().thenIdle(111).thenExecute(() -> {
			a.tap(WEST,MAIN_HAND);
			gun(h,level,WEST,false);
			h.assertTrue(a.echoes().size()==1 && b.echoes().isEmpty() && outsider.echoes().isEmpty(),
					"Bell started duplicate or public echoes");
			a.verifyEcho(h,level,a.echoes().getFirst());
		}).thenIdle(15).thenExecute(() -> {
			h.assertTrue(a.heard(SoundEvents.WARDEN_HEARTBEAT) && !b.heard(SoundEvents.WARDEN_HEARTBEAT),
					"Private channel warning missing or public");
			b.tap(EAST,MAIN_HAND);
			gun(h,level,EAST,false);
			denials(h,level,a);
			h.assertTrue(a.tap(WEST,MAIN_HAND),"West control callback missing");
			gun(h,level,WEST,true);
			gun(h,level,EAST,false);
		}).thenIdle(30).thenExecute(() -> {
			gun(h,level,WEST,false);
			a.tap(WEST,MAIN_HAND);
			gun(h,level,WEST,false);
			a.stand(level,EAST);
			b.stand(level,WEST);
		}).thenIdle(209).thenExecute(() -> {
			a.tap(EAST,MAIN_HAND);
			gun(h,level,EAST,false);
			h.assertTrue(a.heard(SoundEvents.WARDEN_SONIC_CHARGE) && !outsider.heard(SoundEvents.WARDEN_SONIC_CHARGE),
					"Final warning leaked or never arrived");
		}).thenIdle(22).thenExecute(() -> {
			h.assertTrue(a.removed(a.echoes().getFirst())==1 && a.rewards()==0 && b.rewards()==0
					&& outsider.rewards()==0 && outsider.echoes().isEmpty(),"Incomplete defence survived timeout or paid");
			a.stand(level,BELL);
			a.tap(BELL,MAIN_HAND);
			a.stand(level,WEST);
			b.stand(level,BELL);
			b.tap(BELL,MAIN_HAND);
			b.stand(level,EAST);
		}).thenIdle(126).thenExecute(() -> {
			h.assertTrue(a.echoes().size()==2 && b.echoes().size()==1 && a.echoes().getLast().equals(b.echoes().getFirst())
					&& !a.echoes().getFirst().equals(a.echoes().getLast()),"Crew did not share one fresh echo");
			b.verifyEcho(h,level,b.echoes().getFirst());
			h.assertTrue(b.tap(EAST,MAIN_HAND),"East control callback missing");
			gun(h,level,EAST,true);
			gun(h,level,WEST,false);
		}).thenIdle(30).thenExecute(() -> {
			gun(h,level,EAST,false);
			b.tap(EAST,MAIN_HAND);
			gun(h,level,EAST,false);
			a.tap(WEST,MAIN_HAND);
			gun(h,level,WEST,true);
		}).thenIdle(15).thenExecute(() -> {
			for (var visitor:List.of(a,b,outsider)) PlayerPowers.get(visitor.player).emptyEnergy();
			h.assertTrue(a.rewards()==0 && b.rewards()==0 && a.removed(a.echoes().getLast())==0,
					"Defence completed with the last shot still in flight");
		}).thenIdle(1).thenExecute(() -> {
			h.assertTrue(a.rewards()==1 && b.rewards()==1 && outsider.rewards()==0 && outsider.echoes().isEmpty(),
					"Missing or public siege memory");
			h.assertTrue(a.credits()==1 && b.credits()==1 && outsider.credits()==0,"Wrong energy payment");
			int echo=a.echoes().getLast();
			h.assertTrue(a.removed(echo)==1 && b.removed(echo)==1 && level.getEntity(echo)==null,
					"Victory left a ghost behind");
		}).thenIdle(15).thenExecute(() -> {
			a.tap(WEST,MAIN_HAND);
			b.tap(EAST,MAIN_HAND);
			gun(h,level,WEST,false);
			gun(h,level,EAST,false);
			// For the replay, light all three actual cells. A solo keeper can use the extra six seconds.
			for (int x:new int[]{925,929,933}) {
				var lever=new BlockPos(x,100,-3545);
				var lamp=lever.south().above();
				var before=level.getBlockState(lever);
				var off=level.getBlockState(lamp);
				h.runBeforeTestEnd(() -> {
					level.setBlock(lever,before,2);
					level.setBlock(lamp,off,2);
				});
				b.player.teleportTo(level,x+.5,99,-3546.5,Set.of(),0,0,false);
				b.player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				h.assertTrue(b.tap(lever,MAIN_HAND) && level.getBlockState(lamp).getValue(BlockStateProperties.LIT),
						"Keeper failed to light cell at "+lever);
			}
			h.assertTrue(LarkspurGuardhouse.powered(level),"Bluff shield not ready");
			a.stand(level,BELL);
			a.tap(BELL,MAIN_HAND);
			a.stand(level,WEST);
		}).thenIdle(431).thenExecute(() -> {
			h.assertTrue(a.echoes().size()==3 && b.echoes().size()==1,"Replay revived the old crew");
			PlayerPowers.get(a.player).emptyEnergy();
			a.tap(WEST,MAIN_HAND);
			gun(h,level,WEST,true);
			a.stand(level,EAST);
			a.tap(EAST,MAIN_HAND);
			gun(h,level,EAST,true);
		}).thenIdle(32).thenExecute(() -> {
			h.assertTrue(a.rewards()==1 && b.rewards()==1 && outsider.rewards()==0 && a.credits()==1
					&& PlayerPowers.get(a.player).energy()<40 && a.removed(a.echoes().getLast())==1,
					"Solo replay paid twice or left the echo behind");
			gun(h,level,WEST,false);
			gun(h,level,EAST,false);
		}).thenSucceed();
	}

	private static void denials(GameTestHelper h,ServerLevel level,Visitor a) {
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(WEST,MAIN_HAND);
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		gun(h,level,WEST,false);
		String claim="larkspur_cannon_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.level()!=level
				|| q.action()!=ProtectionAction.TERRAIN || !WEST.south(5).east(2).equals(q.position())),"Claim conflict");
		try {
			a.tap(WEST,MAIN_HAND);
			gun(h,level,WEST,false);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
	}

	private static void gun(GameTestHelper h,ServerLevel level,BlockPos control,boolean powered) {
		var key=level.getBlockState(control);
		var muzzle=level.getBlockState(control.south(5));
		h.assertTrue(key.is(Blocks.STONE_BUTTON) && key.getValue(BlockStateProperties.POWERED)==powered,
				"Wrong button state at "+control+", expected powered="+powered);
		h.assertTrue(muzzle.is(Blocks.DISPENSER) && !muzzle.getValue(BlockStateProperties.TRIGGERED)
				&& level.getBlockState(control.south(3)).is(Blocks.WATER),"Unsafe or empty gun at "+control);
		for (int dx:new int[]{-2,2}) {
			var lamp=control.offset(dx,0,5);
			var state=level.getBlockState(lamp);
			h.assertTrue(state.is(Blocks.REDSTONE_LAMP) && state.getValue(BlockStateProperties.LIT)==powered,
					"Signal lamp at "+lamp+" expected lit="+powered);
		}
	}

	private record Visitor(ServerPlayer player,EmbeddedChannel wire) {
		void stand(ServerLevel level,BlockPos control) {
			player.teleportTo(level,control.getX()+.5,116,-3494.5,Set.of(),0,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.NORTH,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long rewards() {
			return PlayerPowers.get(player).realmMemories().stream().filter(LarkspurSiege.COMPLETE::equals).count();
		}

		// Isolate the discrete reward from ordinary one-second energy regeneration.
		long credits() {
			return PlayerEnergyHistory.snapshot(player).history().stream().filter(e -> e.delta()==40).count();
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<Integer> echoes() {
			return sent(ClientboundAddEntityPacket.class).stream().filter(p -> p.getType()==PowersEntities.FIRST_VESSEL)
					.map(ClientboundAddEntityPacket::getId).toList();
		}

		boolean heard(SoundEvent event) {
			return sent(ClientboundSoundPacket.class).stream().anyMatch(p -> p.getSound().value()==event);
		}

		long removed(int id) {
			return sent(ClientboundRemoveEntitiesPacket.class).stream().filter(p -> p.entityIds().contains(id)).count();
		}

		void verifyEcho(GameTestHelper h,ServerLevel level,int id) {
			h.assertTrue(level.getEntity(id)==null && sent(ClientboundUpdateAttributesPacket.class).stream()
					.filter(p -> p.getEntityId()==id).flatMap(p -> p.getValues().stream())
					.anyMatch(v -> v.attribute().equals(Attributes.SCALE) && v.base()==5),"Real mob or missing giant scale");
			h.assertTrue(sent(ClientboundEntityPositionSyncPacket.class).stream().anyMatch(p -> p.id()==id
					&& p.position().endPosition().distanceToSqr(987.5,128,-3466.5)<.01),"Echo did not reach its mark");
		}
	}

	private static Visitor visitor(GameTestHelper h,String name) {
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
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		return new Visitor(player,wire);
	}
}
