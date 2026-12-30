package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersEntities;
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
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.BeaconRescue.COMPLETE;
import static com.powers.realm.BeaconRescue.CONTROL;
import static com.powers.realm.BeaconRescue.ENTRY;
import static com.powers.realm.BeaconRescue.LATCH;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Use the generated fixtures and two Survival connections. The laboratory is never edited. */
public final class BeaconRescueGameTests {
	@GameTest
	public void twoOrangeFootprintsReturnToTheDrain(GameTestHelper h) {
		var level=lab(h);
		var control=level.getBlockState(CONTROL);
		var latch=level.getBlockState(LATCH);
		h.assertTrue(control.is(Blocks.LEVER) && latch.is(Blocks.LEVER)
				&& level.getBlockState(ENTRY).is(Blocks.CHISELED_STONE_BRICKS),"Missing laboratory controls");
		var a=visitor(h,level,"LeftShoe");
		var b=visitor(h,level,"RightShoe");
		h.runBeforeTestEnd(()->BeaconRescue.clear(level.getServer()));
		h.assertFalse(a.tap(ENTRY,OFF_HAND) || a.tap(CONTROL,MAIN_HAND),"Offhand or remote use");
		a.p.setItemInHand(MAIN_HAND,Items.BRUSH.getDefaultInstance());
		a.tap(ENTRY,MAIN_HAND);
		a.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(a.clue().contains("glass heart"),"Brush opened the drain");
		h.assertTrue(b.tap(ENTRY,MAIN_HAND) && b.clue().contains("glass heart"),"Second visitor missed the drain");
		run(h,a,b);
		h.assertTrue(!b.remembered() && b.images(PowersEntities.KINGDOM_CITIZEN).isEmpty()
				&& b.images(PowersEntities.DARKNESS_CREATURE).isEmpty(),"Shared private rescue");
		h.assertTrue(PlayerPowers.get(a.p).energy()==PlayerPowers.get(a.p).energyCapacity(),"No first refill");
		var guards=a.images(PowersEntities.DARKNESS_CREATURE);
		var prisoners=a.images(PowersEntities.KINGDOM_CITIZEN);
		h.assertTrue(guards.size()>=3 && prisoners.size()>=2,"Missing patrols or prisoners");
		var moved=a.sent(ClientboundEntityPositionSyncPacket.class);
		var gone=a.sent(ClientboundRemoveEntitiesPacket.class);
		var colours=a.sent(ClientboundSetEntityDataPacket.class);
		int escorts=0;
		for (int id:prisoners) {
			h.assertTrue(colours.stream().anyMatch(q->q.id()==id && q.packedItems().stream()
					.anyMatch(value->Integer.valueOf(ColourKingdom.ORANGE.ordinal()).equals(value.value()))),"Wrong prisoner colours");
			h.assertTrue(gone.stream().anyMatch(q->q.entityIds().contains(id)),"Left a prisoner behind");
			if (moved.stream().anyMatch(q->q.id()==id && q.position().endPosition().x>1638)) escorts++;
		}
		h.assertTrue(escorts==2,"Missing escort on eastbound walk "+escorts);
		for (int id:guards) h.assertTrue(gone.stream().anyMatch(q->q.entityIds().contains(id)),"Stale patrol");
		h.assertTrue(control.equals(level.getBlockState(CONTROL)) && latch.equals(level.getBlockState(LATCH))
				&& a.turned(CONTROL) && a.turned(LATCH) && !b.turned(CONTROL) && !b.turned(LATCH),
				"The switch never moved, or another visitor saw it move");
		run(h,a,null);
		h.assertTrue(PlayerPowers.get(a.p).energy()==5 && PlayerPowers.get(a.p).realmMemories().stream()
				.filter(COMPLETE::equals).count()==1,"Replay repeated the reward");
		h.succeed();
	}

	private static void run(GameTestHelper h,Visitor a,Visitor b) {
		a.age=0;
		a.p.setShiftKeyDown(true);
		h.assertTrue(a.tap(ENTRY,MAIN_HAND) && a.clue().contains("glass heart"),"Missed the stair stone from the west");
		a.walk(1630,42);
		a.walk(1630,-12);
		a.walk(1608,-12);
		a.walk(1608,-8);
		a.until(600);
		h.assertTrue(a.clue().contains("glass heart"),"The first patrol never cleared "+a.clue());
		if (b!=null) {
			b.p.setPos(a.p.position());
			b.tap(CONTROL,MAIN_HAND);
			h.assertFalse(b.clue().contains("cell block"),"A teleport skipped the patrol");
			String claim="beacon_machine";
			h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.action()!=ProtectionAction.RITUAL
					|| !CONTROL.equals(q.position())),"Claim conflict");
			try {
				a.tap(CONTROL,MAIN_HAND);
				h.assertTrue(a.clue().contains("glass heart"),"Claimed machine released the prisoner");
			} finally {
				PowerProtectionAdapters.unregister(claim);
			}
		}
		a.p.setShiftKeyDown(false);
		h.assertTrue(a.tap(CONTROL,OFF_HAND) && a.clue().contains("glass heart"),"An offhand click reached the real relay");
		a.tap(CONTROL.west(),MAIN_HAND);
		a.until(640);
		a.tap(CONTROL,MAIN_HAND);
		h.assertTrue(a.clue().contains("Break sight"),"Wrong switch failed to lock the machine");
		a.p.setShiftKeyDown(true);
		a.until(676);
		h.assertTrue(a.clue().contains("Break sight"),"Recovered before two seconds of cover");
		a.until(680);
		a.tap(CONTROL,MAIN_HAND);
		h.assertTrue(a.clue().contains("cell block"),"Machine still locked "+a.clue());
		a.walk(1608,-12);
		a.walk(1572,-12);
		a.walk(1572,1);
		a.walk(1569,1);
		a.until(1120);
		a.tap(LATCH,MAIN_HAND);
		h.assertTrue(a.clue().contains("Lead them"),"Captain still locked "+a.clue());
		a.walk(1572,1);
		a.walk(1572,42);
		a.walk(1645,42);
		a.until(1680);
		PlayerPowers.get(a.p).transferEnergyBalance(5);
		a.tap(ENTRY,MAIN_HAND);
		h.assertTrue(a.remembered() && a.clue().contains("came home"),"Missed the return "+a.clue());
	}

	@GameTest
	public void oneBlockOfRealCoverAndAnInterruptedEscape(GameTestHelper h) {
		var level=lab(h);
		var a=visitor(h,level,"BenchTest");
		h.runBeforeTestEnd(()->BeaconRescue.clear(level.getServer()));
		a.p.setPos(1611.5,87,-8.5);
		var watch=new BeaconScene.Watch(new Vec3(1611.5,87,-11.5),0);
		h.assertTrue(watch.sees(a.p,15) && !watch.sees(a.p,0),"Light or standing sight wrong");
		a.p.setShiftKeyDown(true);
		h.assertFalse(watch.sees(a.p,15),"Saw through the solid waist-high wall");
		for (var tile:List.of(new BlockPos(1608,87,-11),new BlockPos(1587,87,8),new BlockPos(1573,87,1)))
			h.assertTrue(Math.max(level.getBrightness(LightLayer.BLOCK,tile),level.getBrightness(LightLayer.BLOCK,tile.above()))>=5,
					"Unlit patrol "+tile);
		a.p.setPos(1645.5,87,42.5);
		a.tap(ENTRY,MAIN_HAND);
		a.walk(1630,42);
		a.walk(1630,-12);
		h.assertTrue(!a.images(PowersEntities.DARKNESS_CREATURE).isEmpty(),"No patrol near the north aisle");
		a.walk(1608,-12);
		a.walk(1608,-11);
		a.until(700);
		h.assertTrue(a.clue().contains("glass heart"),"No quiet gap before the patrol");
		a.p.setShiftKeyDown(false);
		a.until(752);
		h.assertTrue(a.clue().contains("Break sight"),"Guard missed a standing player in the lamplight");
		a.walk(1608,-9);
		a.walk(1611,-9);
		a.p.setShiftKeyDown(true);
		a.until(862);
		h.assertTrue(a.clue().contains("glass heart"),"Cover never cleared the alarm");
		a.p.setItemInHand(OFF_HAND,Items.AMETHYST_SHARD.getDefaultInstance());
		com.powers.power.AmethystDampening.update(a.p);
		a.until(a.age+1);
		h.assertTrue(!a.remembered() && a.clue().contains("eastern shore"),"Suppression kept or completed the escape");
		var gone=a.sent(ClientboundRemoveEntitiesPacket.class);
		for (int id:a.images(PowersEntities.DARKNESS_CREATURE))
			h.assertTrue(gone.stream().anyMatch(q->q.entityIds().contains(id)),"Abandoned patrol stayed visible");
		h.succeed();
	}

	private static ServerLevel lab(GameTestHelper h) {
		var level=h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		for (int x=1564>>4;x<=1646>>4;x++) for (int z=-17>>4;z<=42>>4;z++) level.getChunk(x,z);
		return level;
	}

	private static final class Visitor {
		final ServerPlayer p;
		final GameTestHelper h;
		final EmbeddedChannel wire;
		int age;

		Visitor(ServerPlayer p,GameTestHelper h,EmbeddedChannel wire) { this.p=p; this.h=h; this.wire=wire; }
		String clue() { return BeaconRescue.liveGuide(p); }
		boolean remembered() { return PlayerPowers.get(p).realmMemories().contains(COMPLETE); }

		void until(int stop) {
			h.assertTrue(stop>=age,"Walk missed the patrol timing");
			while (age<stop) {
				BeaconRescue.tick(p.level().getServer());
				age++;
			}
		}

		void walk(int x,int z) {
			int a=p.getBlockX(),b=p.getBlockZ();
			h.assertTrue(a==x || b==z,"Cut across a corner");
			while (a!=x || b!=z) {
				a+=Integer.compare(x,a);
				b+=Integer.compare(z,b);
				var floor=new BlockPos(a,86,b);
				h.assertTrue(!p.level().getBlockState(floor).isAir(),"No ground on escape route at "+floor);
				for (var pos:List.of(floor.above(),floor.above(2)))
					h.assertTrue(p.level().getBlockState(pos).getCollisionShape(p.level(),pos).isEmpty(),"Blocked route "+pos);
				p.setPos(Vec3.atBottomCenterOf(floor.above()));
				until(age+4);
			}
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),pos.equals(LATCH)?Direction.EAST:Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		List<Integer> images(EntityType<?> type) {
			return sent(ClientboundAddEntityPacket.class).stream().filter(q->q.getType()==type)
					.map(ClientboundAddEntityPacket::getId).filter(id->p.level().getEntity(id)==null).toList();
		}

		boolean turned(BlockPos pos) {
			return sent(ClientboundBlockUpdatePacket.class).stream().anyMatch(q->pos.equals(q.getPos())
					&& q.getBlockState().is(Blocks.LEVER) && q.getBlockState().getValue(BlockStateProperties.POWERED));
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
		p.teleportTo(level,1645.5,87,42.5,Set.of(),90,25,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		p.setOnGround(true);
		return new Visitor(p,h,wire);
	}
}
