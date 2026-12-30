package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.testing.TestingOverrides;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.powers.realm.LightBenchRite.COMPLETE;
import static com.powers.realm.worldgen.LightBench.*;
import static net.minecraft.world.InteractionHand.*;

/** Two Survival connections watch the same generated redstone circuit on separate wires. */
public final class LightBenchRiteGameTests {
	@GameTest
	public void twoPairsOfHandsUseOneBench(GameTestHelper h) {
		var level=hub(h);
		var lever=level.getBlockState(LEVER);
		var signal=level.getBlockState(SIGNAL);
		var a=visitor(h,level,"WestLens");
		var b=visitor(h,level,"EastLens");
		a.learn(SnowReturn.KEY);
		b.learn(BeaconRescue.COMPLETE);
		a.tap(ORANGE,1);
		b.tap(BLUE,2);
		h.assertTrue(a.chimes()==0 && b.chimes()==0,"One memory opened the bench");
		a.learn(BeaconRescue.COMPLETE);
		b.learn(SnowReturn.KEY);
		a.tap(ORANGE,2);
		b.tap(BLUE,1);
		h.assertTrue(a.chimes()==0 && b.chimes()==0,"Mismatched crystals fitted the glass");
		a.tap(ORANGE,1);
		a.tap(ORANGE,1);
		b.tap(BLUE,2);
		a.tap(LEVER,3);
		b.tap(LEVER,3);
		advance(level,30);
		h.assertTrue(a.chimes()==1 && b.chimes()==1 && !a.done() && !b.done(),"Repeated or pooled notes");
		a.tap(BLUE,2);
		a.tap(LEVER,2);
		h.assertTrue(a.use(LEVER,OFF_HAND),"Offhand can power the real circuit");
		advance(level,30);
		h.assertFalse(a.done(),"A crystal or offhand pulled the lever");
		a.tap(LEVER,3);
		a.tap(LEVER,3);
		advance(level,15);
		h.assertTrue(!a.done() && a.lit() && !b.lit() && a.closes()==0,"Early reward or shared lamp");
		h.assertTrue(level.getBlockState(LEVER).equals(lever) && level.getBlockState(SIGNAL).equals(signal)
				&& !level.getBlockState(LEVER.east(3)).getValue(BlockStateProperties.LIT),"Physical redstone changed");
		advance(level,15);
		h.assertTrue(a.done() && a.closes()==1 && a.lastSwitch(false) && a.notesMeet() && a.heard("under the Ferryman"),
				"Missing private colour transfer, lever restoration or lead");
		h.assertTrue(!b.done() && b.closes()==0 && !b.heard("Ferryman") && !b.notesMeet(),"Borrowed another visitor's memory");
		b.tap(ORANGE,1);
		b.tap(LEVER,3);
		a.tap(LEVER,3);
		h.assertTrue(a.heard("sing again"),"Forgot the completed visit");
		a.tap(BLUE,2);
		a.tap(ORANGE,1);
		a.tap(LEVER,3);
		advance(level,30);
		h.assertTrue(b.done() && b.closes()==1 && a.closes()==2 && a.log().stream().filter(COMPLETE::equals).count()==1,
				"Independent reverse order or replay failed");
		for (var visitor:List.of(a,b)) {
			var bag=visitor.p.getInventory();
			h.assertTrue(bag.countItem(PowersItems.ORANGE_CRYSTAL)==1 && bag.countItem(PowersItems.BLUE_CRYSTAL)==1
					&& bag.getItem(1).is(PowersItems.ORANGE_CRYSTAL) && bag.getItem(2).is(PowersItems.BLUE_CRYSTAL)
					&& bag.getItem(3).isEmpty(),"Crystals moved, spent or copied");
		}
		h.succeed();
	}

	@GameTest
	public void claimsMovementAndSuppressionBreakTheCircuit(GameTestHelper h) {
		var level=hub(h);
		var a=visitor(h,level,"BenchRunner");
		var b=visitor(h,level,"BenchBystander");
		TestingOverrides.setUnrestricted(a.p.getUUID(),true);
		b.tap(BLUE,2);
		a.tap(BLUE,2);
		h.assertTrue(b.chimes()==0 && a.chimes()==1,"Testing override leaked or failed");
		a.tap(ORANGE,1);
		a.stand(PAD.south(2));
		a.tap(LEVER,3);
		advance(level,30);
		h.assertFalse(a.done() || a.lit(),"Reached the lever from off the gold");
		a.stand(PAD);
		a.tap(LEVER,3);
		advance(level,6);
		h.assertTrue(a.lit(),"Lever did not move for the tester");
		a.stand(PAD.east(2));
		advance(level,1);
		a.stand(PAD);
		advance(level,30);
		h.assertTrue(!a.done() && a.lastSwitch(false),"Walking out left a glowing lever or a reward");
		a.p.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(ORANGE,1);
		h.assertTrue(a.chimes()==2,"Amethyst did not suppress a testing player");
		a.p.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		a.tap(BLUE,2);
		a.tap(ORANGE,1);
		a.tap(LEVER,3);
		advance(level,6);
		String claim="private_light_bench";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q->q.level()!=level
				|| q.action()!=ProtectionAction.RITUAL || !q.position().equals(BLUE)),"Claim conflict");
		try {
			advance(level,25);
			h.assertTrue(a.chimes()==4 && !a.done() && a.lastSwitch(false),"New claim at Blue was ignored");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		a.tap(BLUE,2);
		a.tap(ORANGE,1);
		a.tap(LEVER,3);
		advance(level,30);
		h.assertTrue(a.done() && !a.log().contains(SnowReturn.KEY) && !a.log().contains(BeaconRescue.COMPLETE),
				"Testing should borrow light without granting the preceding journeys");
		b.learn(SnowReturn.KEY);
		b.learn(BeaconRescue.COMPLETE);
		var crystal=CrystalPowerRegistry.get(PowersItems.BLUE_CRYSTAL);
		ActivationCooldowns.start(b.p,crystal,90);
		b.tap(BLUE,2);
		h.assertTrue(b.chimes()==0 && !ActivationCooldowns.isReady(b.p,crystal),"An active Blue cooldown was ignored or reset");
		h.succeed();
	}

	private static ServerLevel hub(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var level=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level!=null,"Missing Middleworld");
		for (var pos:List.of(ORANGE,BLUE,LEVER)) level.getChunk(pos.getX()>>4,pos.getZ()>>4);
		h.assertTrue(level.getBlockState(LEVER).is(Blocks.LEVER) && level.getBlockState(PAD).is(Blocks.GOLD_BLOCK)
				&& level.getBlockState(SIGNAL).is(Blocks.REDSTONE_LAMP),"No intact bench in the generated Hub");
		h.runBeforeTestEnd(()->LightBenchRite.clear(server));
		return level;
	}

	private static void advance(ServerLevel level,int ticks) {
		while (ticks-->0) LightBenchRite.tick(level.getServer());
	}

	private record Visitor(GameTestHelper h,ServerPlayer p,EmbeddedChannel wire) {
		void learn(String key) { PlayerPowers.get(p).discoverRealmMemory(key); }
		List<String> log() { return PlayerPowers.get(p).realmMemories(); }
		boolean done() { return log().contains(COMPLETE); }
		void stand(BlockPos floor) {
			p.setPos(Vec3.atBottomCenterOf(floor.above()));
			p.setOnGround(true);
		}

		void tap(BlockPos pos,int slot) {
			p.getInventory().setSelectedSlot(slot);
			h.assertTrue(use(pos,MAIN_HAND),"Bench missed "+pos+" using slot "+slot);
		}

		boolean use(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(p,p.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		<T> List<T> sent(Class<T> type) {
			wire.runPendingTasks();
			wire.flushOutbound();
			return wire.outboundMessages().stream().filter(type::isInstance).map(type::cast).toList();
		}

		boolean heard(String phrase) {
			return sent(ClientboundSystemChatPacket.class).stream().anyMatch(q->q.content().getString().contains(phrase));
		}

		long chimes() {
			return sent(ClientboundSoundPacket.class).stream().filter(q->q.getSound().value()==SoundEvents.AMETHYST_BLOCK_CHIME).count();
		}

		long closes() {
			return sent(ClientboundSoundPacket.class).stream().filter(q->q.getSound().value()==SoundEvents.BEACON_POWER_SELECT).count();
		}

		boolean lit() {
			return sent(ClientboundBlockUpdatePacket.class).stream().anyMatch(q->q.getPos().equals(SIGNAL)
					&& q.getBlockState().getValue(BlockStateProperties.LIT));
		}

		boolean lastSwitch(boolean powered) {
			var packets=sent(ClientboundBlockUpdatePacket.class).stream().filter(q->q.getPos().equals(LEVER)).toList();
			return !packets.isEmpty() && packets.getLast().getBlockState().getValue(BlockStateProperties.POWERED)==powered;
		}

		boolean notesMeet() {
			var trails=sent(ClientboundLevelParticlesPacket.class).stream().map(ClientboundLevelParticlesPacket::particle)
					.filter(TrailParticleOption.class::isInstance).map(TrailParticleOption.class::cast).toList();
			var target=Vec3.atCenterOf(LEVER).add(0,.24,.26);
			for (var colour:List.of(ColourKingdom.BLUE,ColourKingdom.ORANGE))
				if (trails.stream().noneMatch(t->t.color()==colour.colour() && t.target().distanceToSqr(target)<.001)) return false;
			return trails.stream().anyMatch(t->t.color()==0xFFFFFF && t.target().distanceToSqr(p.getEyePosition())<.25);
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
			TestingOverrides.clear(p.getUUID());
			if (server.getPlayerList().getPlayer(p.getUUID())==p) server.getPlayerList().remove(p);
			wire.finishAndReleaseAll();
		});
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		p.setGameMode(GameType.SURVIVAL);
		p.teleportTo(level,PAD.getX()+.5,PAD.getY()+1,PAD.getZ()+.5,Set.of(),180,25,false);
		p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		var visitor=new Visitor(h,p,wire);
		visitor.stand(PAD);
		var bag=p.getInventory();
		bag.setItem(1,new ItemStack(PowersItems.ORANGE_CRYSTAL));
		bag.setItem(2,new ItemStack(PowersItems.BLUE_CRYSTAL));
		bag.setItem(3,ItemStack.EMPTY);
		bag.setSelectedSlot(3);
		return visitor;
	}
}
