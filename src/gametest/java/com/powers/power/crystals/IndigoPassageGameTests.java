package com.powers.power.crystals;

import com.mojang.authlib.GameProfile;
import com.powers.PowersMod;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;
import java.util.UUID;

/** Two survival connections sample the upper shaft and splashdown. The intervening drop is checked against native terrain. */
public final class IndigoPassageGameTests {
	private static final BlockPos POOL = new BlockPos(-1262,81,-3373);
	private static final BlockPos HIGH = POOL.above(153);
	private static final BlockPos EXIT = POOL.south(5).above();
	private static final BlockPos SEA = new BlockPos(8,65,928);
	private static final BlockPos BEAM = SEA.north(8);
	private static final BlockPos FOOT = POOL.east(15);
	private static final BlockPos GOLD = new BlockPos(63,65,928);
	private static final BlockPos GALLERY = new BlockPos(-1262,241,-3366);

	@GameTest(maxTicks = 2200)
	public void onlyTheHighDiveOpensTheSeaAndTheBeamBringsYouBack(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var level = server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		h.assertTrue(level != null,"Missing Middleworld");
		for (var pos : new BlockPos[]{POOL, FOOT, SEA, BEAM, GOLD}) {
			int x = pos.getX() >> 4, z = pos.getZ() >> 4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
			for (int i=-2; i<=2; i++) for (int j=-2; j<=2; j++) level.getChunkAt(pos.offset(i*16,0,j*16));
		}
		h.assertTrue(IndigoPassage.POOL.present(level) && IndigoPassage.seaReady(level)
				&& KingdomPassage.intact(level,IndigoPassage.FOOT),"Missing tower, mirror or beam");
		h.assertTrue(IndigoPassage.GOLD.present(level) && KingdomPassage.intact(level,IndigoPassage.GALLERY)
				&& level.getBlockState(GALLERY).isAir() && level.getBlockState(GALLERY.above()).isAir(),
				"Missing teaching mosaic or gallery landing");
		for (var cell : BlockPos.betweenClosed(POOL.offset(-4,0,-4),POOL.offset(4,0,4))) {
			h.assertTrue(level.getBlockState(cell).is(Blocks.WATER),"Dry splashdown at " + cell);
			var air = new BlockPos.MutableBlockPos();
			for (int y=82; y<=240; y++) {
				air.set(cell.getX(),y,cell.getZ());
				if (!level.getBlockState(air).isAir()) h.fail("Obstruction in the drop at " + air);
			}
		}
		h.assertTrue(level.getBlockState(EXIT).isAir() && level.getBlockState(EXIT.above()).isAir()
				&& !level.getBlockState(EXIT.below()).isAir(),"No southern walk-out");
		var a = pilot(h,level,"SeaDiverA");
		var b = pilot(h,level,"SeaDiverB");
		var lamp = level.getBlockState(BEAM);
		level.setBlock(BEAM,Blocks.STONE.defaultBlockState(),3);
		try {
			h.assertTrue(RealmWaystep.landing(a.player,IndigoPassage.SEA)==null,
					"The dive approved a landing without a usable return beam");
		} finally {
			level.setBlock(BEAM,lamp,3);
		}
		var mirror = level.getBlockState(SEA.below());
		h.runBeforeTestEnd(() -> level.setBlock(SEA.below(),mirror,3));
		var mosaic = level.getBlockState(GOLD.below());
		var head = level.getBlockState(GALLERY.above());
		h.runBeforeTestEnd(() -> {
			level.setBlock(GOLD.below(),mosaic,3);
			level.setBlock(GALLERY.above(),head,3);
		});
		String claim = "indigo_dive_test";
		h.startSequence()
				.thenWaitUntil(() -> h.assertTrue(level.isPositionEntityTicking(POOL)
						&& level.isPositionEntityTicking(BEAM) && level.isPositionEntityTicking(GOLD),
						"Waiting for the shaft and both return beams"))
				.thenExecute(() -> {
					a.move(HIGH);
					b.move(POOL);
				})
				.thenIdle(12)
				.thenExecute(() -> {
					h.assertTrue(b.at(POOL) && !b.busy(),"A ground-level swimmer crossed");
					h.assertTrue(a.particles(ParticleTypes.PORTAL,221)>0 && b.particles(ParticleTypes.PORTAL,221)==0,
							"The high cloud was missing or broadcast");
					a.player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.AMETHYST_SHARD));
					a.move(POOL.east(2));
				})
				.thenIdle(12)
				.thenExecute(() -> {
					h.assertTrue(!a.busy() && a.messages("Amethyst silences")==1 && a.player.getHealth()==20,
							"Suppressed dive charged, retried or caused damage");
					a.player.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
					a.move(HIGH);
					h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.PORTAL
							|| q.level()!=level || !SEA.equals(q.position())),"Conflicting travel claim");
					h.runBeforeTestEnd(() -> PowerProtectionAdapters.unregister(claim));
				})
				.thenIdle(4).thenExecute(() -> a.move(POOL.west()))
				.thenIdle(9).thenExecute(() -> {
					PowerProtectionAdapters.unregister(claim);
					h.assertTrue(!a.busy() && a.messages("passage is sealed")==1,"Ignored destination claim");
					a.move(HIGH);
				})
				.thenIdle(2).thenExecute(() -> a.move(POOL.west()))
				.thenIdle(3).thenExecute(() -> {
					h.assertTrue(a.busy() && a.particles(ParticleTypes.ELECTRIC_SPARK,81)>0
							&& b.particles(ParticleTypes.ELECTRIC_SPARK,81)==0,"Dive sparks not personal");
					a.move(EXIT);
				})
				.thenIdle(8).thenExecute(() -> {
					h.assertTrue(!a.busy() && a.at(EXIT) && a.messages("slipped away")==1,"Walk-out did not cancel");
					a.move(HIGH);
				})
				.thenIdle(2).thenExecute(() -> a.move(POOL.west()))
				.thenIdle(3).thenExecute(() -> {
					h.assertTrue(a.busy(),"Expected a channel before damaging the mirror");
					level.setBlock(SEA.below(),Blocks.STONE.defaultBlockState(),3);
				})
				.thenWaitUntil(() -> h.assertTrue(a.messages("far landing is unsafe")==1,"Missing unsafe landing feedback"))
				.thenExecute(() -> level.setBlock(SEA.below(),mirror,3))
				.thenIdle(70).thenExecute(() -> {
					h.assertTrue(!a.busy() && a.at(POOL.west()),"Stationary swimmer retried a blocked trip");
					a.move(HIGH);
					b.move(HIGH.east(3));
				})
				.thenIdle(3).thenExecute(() -> {
					a.move(POOL);
					b.move(POOL.east(4).south(4));
				})
				.thenWaitUntil(() -> h.assertTrue(a.onSea() && b.onSea(),"Both divers must reach the Still Sea"))
				.thenIdle(70).thenExecute(() -> {
					h.assertTrue(a.onSea() && b.onSea() && !a.at(b.player.blockPosition()) && !a.busy() && !b.busy(),
							"Overlapping, bouncing or stuck passengers");
					h.assertTrue(Math.abs(a.player.getYRot())==180 && a.messages("beam ahead")==1,
							"Lost the sightline or hint to the beam");
					a.move(BEAM);
				})
				.thenWaitUntil(() -> h.assertTrue(a.at(FOOT),"Beam did not bring the diver to Indigo Tower"))
				.thenIdle(70).thenExecute(() -> h.assertTrue(a.at(FOOT) && b.onSea() && !a.busy() && !b.busy(),
						"Return bounced, dragged a companion or retained tickets"))
				.thenExecute(() -> {
					// Previously explored sea chunks have mirror here, not a mosaic marker.
					level.setBlock(GOLD.below(),mirror,3);
					b.move(GOLD);
				})
				.thenIdle(10).thenExecute(() -> {
					h.assertTrue(b.at(GOLD) && !b.busy(),"Old mirror floor acted as a return gate");
					level.setBlock(GOLD.below(),mosaic,3);
				})
				.thenIdle(3).thenExecute(() -> {
					h.assertTrue(RealmWaystep.channeling(b.player.getUUID()),"Gold beam did not start");
					level.setBlock(GALLERY.above(),Blocks.STONE.defaultBlockState(),3);
				})
				.thenWaitUntil(() -> h.assertTrue(b.messages("far landing is unsafe")==1,"Blocked gallery accepted a traveller"))
				.thenExecute(() -> level.setBlock(GALLERY.above(),head,3))
				.thenIdle(70).thenExecute(() -> {
					h.assertTrue(b.at(GOLD) && !b.busy(),"Blocked gallery redirected or retried the trip");
					b.move(GOLD.west());
				})
				.thenIdle(3).thenExecute(() -> b.move(GOLD))
				.thenWaitUntil(() -> h.assertTrue(b.at(GALLERY),"Gold beam did not return to the upper gallery"))
				.thenIdle(70).thenExecute(() -> h.assertTrue(a.at(FOOT) && b.at(GALLERY)
						&& Math.abs(b.player.getYRot())==180 && !a.busy() && !b.busy(),
						"Upper gallery reversed, bounced or interfered with another traveller"))
				.thenSucceed();
	}

	private record Pilot(ServerPlayer player, EmbeddedChannel wire, ServerLevel level) {
		void move(BlockPos pos) {
			player.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),0,0,false);
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}
		boolean at(BlockPos pos) { return player.blockPosition().equals(pos); }
		boolean onSea() {
			var pos = player.blockPosition();
			return pos.getY()==65 && Math.abs(pos.getX()-8)<=1 && Math.abs(pos.getZ()-928)<=1;
		}
		boolean busy() {
			return RealmWaystep.channeling(player.getUUID()) || TravelChunkLoader.busy(player.getUUID());
		}
		long particles(ParticleOptions type, int y) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundLevelParticlesPacket fx
					&& fx.particle()==type && Math.floor(fx.y())==y).count();
		}
		long messages(String text) {
			wire.runPendingTasks();
			return wire.outboundMessages().stream().filter(p -> p instanceof ClientboundSystemChatPacket chat
					&& chat.overlay() && chat.content().getString().contains(text)).count();
		}
	}

	private static Pilot pilot(GameTestHelper h, ServerLevel level, String name) {
		var server = level.getServer();
		var profile = new GameProfile(UUID.randomUUID(),name);
		var cookie = CommonListenerCookie.createInitial(profile,false);
		var player = new ServerPlayer(server,server.overworld(),profile,cookie.clientInformation());
		var connection = new Connection(PacketFlow.SERVERBOUND);
		var wire = new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection,player,cookie);
		h.runBeforeTestEnd(() -> {
			TravelChunkLoader.cancel(server,player.getUUID());
			RealmWaystep.clear(player.getUUID());
			server.getPlayerList().remove(player);
			wire.finishAndReleaseAll();
		});
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setGameMode(GameType.SURVIVAL);
		var pilot = new Pilot(player,wire,level);
		pilot.move(FOOT);
		return pilot;
	}
}
