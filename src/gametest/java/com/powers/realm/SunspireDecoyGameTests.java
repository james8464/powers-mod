package com.powers.realm;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.player.PlayerPowers;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.sounds.SoundEvent;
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

import java.util.Set;
import java.util.UUID;

import static com.powers.realm.SunspireDecoy.ROD;
import static com.powers.realm.SunspireDecoy.SWITCH;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.InteractionHand.OFF_HAND;

/** Three connections share the generated cell. Only their own clock and seal count. */
public final class SunspireDecoyGameTests {
	private static final BlockPos HALL=SWITCH.below().west();

	@GameTest(maxTicks=375)
	public void personalBatteriesAndOneOuterLatch(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var cell=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(cell!=null && cell.getBlockState(ROD).is(Blocks.END_ROD)
				&& cell.getBlockState(SWITCH).is(Blocks.STONE_BUTTON),"Missing Sunspire cell");
		var a=visitor(h,"DecoyKeeper");
		var b=visitor(h,"DecoyGuest");
		var c=visitor(h,"DecoyLate");
		var shields=MagicShieldManager.global();
		h.runBeforeTestEnd(() -> SunspireDecoy.clear(server));
		a.stand(server.overworld(),ROD.west());
		h.assertFalse(a.tap(ROD,MAIN_HAND),"Ordinary Overworld rod intercepted");
		a.stand(cell,ROD.west());
		b.stand(cell,HALL);
		c.stand(cell,ROD.south());
		denials(h,cell,a);
		h.assertFalse(b.tap(ROD,MAIN_HAND),"Remote charge");
		int before=a.data().energy();
		h.assertTrue(a.tap(ROD,MAIN_HAND) && a.tap(ROD,MAIN_HAND) && a.active() && a.data().energy()==before-10,
				"First click failed or repeat took another payment");
		h.assertTrue(a.motes(ParticleTypes.SMALL_FLAME)==3 && b.motes(ParticleTypes.SMALL_FLAME)==0
				&& a.hears(SoundEvents.RESPAWN_ANCHOR_CHARGE,ROD) && !b.hears(SoundEvents.RESPAWN_ANCHOR_CHARGE,ROD),
				"Initial cue missing, repeated or shared");
		a.stand(cell,HALL.north());
		a.tap(SWITCH,MAIN_HAND);
		h.assertTrue(a.active() && !a.done(),"Early press paid or cancelled");
		h.assertTrue(c.tap(ROD,MAIN_HAND) && c.active(),"Third trial did not start");

		h.startSequence().thenIdle(70).thenExecute(() -> {
			a.tap(SWITCH,MAIN_HAND);
			h.assertTrue(a.active() && !a.done() && !a.hears(SoundEvents.BELL_BLOCK,SWITCH)
					&& a.motes(ParticleTypes.SMOKE)>0,"Smoke should gather before the bell");
		}).thenIdle(17).thenExecute(() -> {
			h.assertTrue(a.hears(SoundEvents.BELL_BLOCK,SWITCH) && !b.hears(SoundEvents.BELL_BLOCK,SWITCH)
					&& b.motes(ParticleTypes.SMOKE)==0,"Ready signal shared or absent");
			b.tap(SWITCH,MAIN_HAND);
			h.assertTrue(!b.active() && !b.done(),"A bystander took another player's reward");
			a.stand(cell,SWITCH.below().east(2));
			a.tap(SWITCH,MAIN_HAND);
			h.assertTrue(a.active() && !a.done(),"Reached through the cell wall");
			a.stand(cell,HALL.north());
			a.tap(SWITCH,MAIN_HAND);
			long now=server.getTickCount();
			var ward=shields.snapshot(a.id(),now).orElseThrow();
			h.assertTrue(a.done() && !a.active() && ward.integrity()==20 && ward.expiresAt()==now+600
					&& ward.sourceOwner().equals(a.id()) && shields.absorb(a.id(),5,now).blocked(),
					"Missing finite ward");
			a.tap(SWITCH,MAIN_HAND);
			a.stand(cell,ROD.west());
			int balance=a.data().energy();
			a.tap(ROD,MAIN_HAND);
			h.assertTrue(!a.active() && a.data().energy()==balance && shields.snapshot(a.id(),now).orElseThrow().integrity()==15,
					"Reused reward");
			b.stand(cell,ROD.north());
			b.tap(ROD,MAIN_HAND);
			b.stand(cell,HALL);
			h.assertTrue(b.active() && c.active(),"Other charges disrupted");
		}).thenIdle(100).thenExecute(() -> {
			c.stand(cell,HALL.north());
			c.tap(SWITCH,MAIN_HAND);
			long now=server.getTickCount();
			h.assertTrue(!c.active() && !c.done() && !shields.active(c.id(),now)
					&& c.hears(SoundEvents.FIRE_EXTINGUISH,ROD),"Missed deadline retained a seal");
			h.assertTrue(shields.raise(b.id(),a.id(),13,now+900,true,true),"Failed to set up gifted ward");
			var gift=shields.snapshot(b.id(),now);
			b.data().emptyEnergy();
			b.tap(SWITCH,MAIN_HAND);
			b.tap(SWITCH,MAIN_HAND);
			h.assertTrue(b.done() && !b.active() && gift.equals(shields.snapshot(b.id(),now)) && b.data().energy()==40,
					"Existing ward overwritten, fallback missing or repeated");
			h.assertTrue(!cell.getBlockState(SWITCH).getValue(BlockStateProperties.POWERED)
					&& cell.getBlockState(ROD.below()).is(Blocks.GOLD_BLOCK),"Public apparatus changed");
			c.stand(cell,ROD.south());
			h.assertTrue(c.tap(ROD,MAIN_HAND) && c.active(),"Timed-out reader could not retry");
			c.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		}).thenIdle(12).thenExecute(() -> {
			h.assertTrue(!c.active() && !c.done(),"Dampened link survived");
			c.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
			c.tap(ROD,MAIN_HAND);
			h.assertTrue(c.active(),"Could not retry after suppression");
			SunspireDecoy.clear(server);
			h.assertTrue(!c.active() && !c.done(),"Shutdown kept a live attempt");
			c.tap(ROD,MAIN_HAND);
			h.assertTrue(c.active(),"Could not rearm after clear");
			server.getPlayerList().remove(c.player);
		}).thenIdle(3).thenExecute(() ->
				h.assertFalse(c.active(),"Disconnected battery kept ticking")).thenSucceed();
	}

	private static void denials(GameTestHelper h,ServerLevel cell,Visitor a) {
		a.player.setItemInHand(MAIN_HAND,new ItemStack(Items.APPLE));
		h.assertFalse(a.tap(ROD,MAIN_HAND),"Occupied main hand");
		a.player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		h.assertFalse(a.tap(ROD,OFF_HAND),"Offhand started trial");
		a.data().emptyEnergy();
		a.tap(ROD,MAIN_HAND);
		h.assertFalse(a.active(),"Charged an empty battery");
		a.data().restoreEnergy();
		int balance=a.data().energy();
		a.player.setItemInHand(OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
		a.tap(ROD,MAIN_HAND);
		a.player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
		String claim="sunspire_switch_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.RITUAL
				|| q.level()!=cell || !SWITCH.equals(q.position())),"Claim conflict");
		try {
			a.tap(ROD,MAIN_HAND);
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		h.assertTrue(!a.active() && balance==a.data().energy(),"Suppression or protected switch took payment");
	}

	private record Visitor(ServerPlayer player,EmbeddedChannel wire) {
		UUID id() { return player.getUUID(); }
		PlayerPowers.PlayerPowersData data() { return PlayerPowers.get(player); }
		boolean done() { return data().realmMemories().contains(SunspireDecoy.COMPLETE); }
		boolean active() { return SunspireDecoy.charging(player); }

		void stand(ServerLevel level,BlockPos feet) {
			level.getBlockState(feet);
			player.teleportTo(level,feet.getX()+.5,feet.getY(),feet.getZ()+.5,Set.of(),-90,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}

		boolean tap(BlockPos pos,InteractionHand hand) {
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.WEST,pos,false);
			return UseBlockCallback.EVENT.invoker().interact(player,player.level(),hand,hit)==InteractionResult.SUCCESS;
		}

		long motes(ParticleOptions type) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundLevelParticlesPacket fx
					&& fx.particle()==type && Vec3.atCenterOf(ROD).distanceToSqr(fx.x(),fx.y(),fx.z())<1).count();
		}

		boolean hears(SoundEvent event,BlockPos pos) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().anyMatch(p -> p instanceof ClientboundSoundPacket sound
					&& sound.getSound().value()==event && BlockPos.containing(sound.getX(),sound.getY(),sound.getZ()).equals(pos));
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
			if (server.getPlayerList().getPlayer(player.getUUID())==player) server.getPlayerList().remove(player);
			MagicShieldManager.global().remove(player.getUUID());
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
		PlayerPowers.get(player).restoreEnergy();
		return new Visitor(player,wire);
	}
}
