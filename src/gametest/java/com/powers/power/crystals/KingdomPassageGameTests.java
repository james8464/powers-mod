package com.powers.power.crystals;

import com.powers.KingdomPortalBlock;
import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.PowersWeapons;
import com.powers.companion.PrivateCompanionManager;
import com.powers.fx.VisualLightning;
import com.powers.gametest.BossControlResponseGameTests;
import com.powers.gametest.GameTestClock;
import com.powers.gametest.RiteTestPilot;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.player.SkillSystem;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.realm.ColourKingdom;
import com.powers.realm.worldgen.BeaconCoast;
import com.powers.realm.worldgen.BeyondMeadow;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RealmGenerator;
import com.powers.realm.worldgen.StillSea;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/** Real gate polling, channel revalidation, destination checks and the arrival latch on a server pilot. */
public final class KingdomPassageGameTests {
	private static final BlockPos HUB = new BlockPos(ColourKingdom.HUB_X, 68, ColourKingdom.HUB_Z);

	@GameTest(maxTicks = 240)
	public void compassTeachesAllSevenCountersWithoutGrantingFares(GameTestHelper h) {
		var reader = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(reader);
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		reader.setItemInHand(hand, net.minecraft.world.item.Items.BRUSH.getDefaultInstance());
		for (var city : ColourKingdom.ALL) {
			h.runAfterDelay(1 + city.ordinal() * 30, () -> {
				var pos = new BlockPos(ColourKingdom.HUB_X + city.markerX(), 64, ColourKingdom.HUB_Z + city.markerZ());
				reader.stopUsingItem();
				reader.teleportTo(middle, pos.getX()+.5, 65, pos.getZ()+.5, Set.of(), 0, 90, false);
				h.assertTrue(middle.getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed()), city.title());
				reader.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				reader.startUsingItem(hand);
			});
			// A connectionless pilot needs a real use-item tick each server tick.
			for (int j = 2; j <= 27; j++) h.runAfterDelay(j + city.ordinal() * 30, reader::doTick);
			h.runAfterDelay(28 + city.ordinal() * 30, () -> {
				long lessons = messages.stream().filter(packet -> packet.content().getContents() instanceof TranslatableContents text
						&& text.getKey().equals("boss.powers.first_vessel.lesson")).count();
				h.assertTrue(lessons == city.ordinal() + 1, city.title() + " expected one lesson per plate, got " + lessons);
			});
		}
		h.runAfterDelay(214, () -> {
			h.assertTrue(PlayerPowers.get(reader).realmMemories().stream().noneMatch(id -> id.startsWith("bellwake_fare_")),
					"The Hub cannot grant a throne receipt");
			h.succeed();
		});
	}

	@GameTest(maxTicks = 640)
	public void sevenThronesYieldOnePersonalFareBook(GameTestHelper h) {
		var reader = RiteTestPilot.survival(h);
		var bystander = RiteTestPilot.survival(h);
		var middle = h.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null, "Missing Middleworld");
		var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
		reader.setItemInHand(hand, net.minecraft.world.item.Items.BRUSH.getDefaultInstance());
		int n = 0;
		for (var city : List.of(ColourKingdom.ORANGE, ColourKingdom.VIOLET, ColourKingdom.INDIGO,
				ColourKingdom.RED, ColourKingdom.BLUE, ColourKingdom.YELLOW, ColourKingdom.GREEN, ColourKingdom.GREEN)) {
			h.runAfterDelay(1 + n++ * 35, () -> {
				var pos = new BlockPos(city.x(), 67, city.z() - 35);
				reader.stopUsingItem();
				reader.teleportTo(middle, pos.getX()+.5, 68, pos.getZ()+.5, Set.of(), 0, 90, false);
				h.assertTrue(middle.getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed()), city.title());
				reader.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				reader.startUsingItem(hand);
				for (int j = 0; j < 18; j++) reader.doTick();
			});
		}
		h.runAfterDelay(285, () -> {
			var log = PlayerPowers.get(reader).realmMemories();
			h.assertTrue(log.stream().filter(id -> id.startsWith("bellwake_fare_")).count() == 7, "Missing receipt " + log);
			h.assertTrue(reader.getInventory().countItem(net.minecraft.world.item.Items.WRITTEN_BOOK) == 1,
					"Repeated plate duplicated the book");
			h.assertTrue(PlayerPowers.get(bystander).realmMemories().stream().noneMatch(id -> id.startsWith("bellwake_fare_")),
					"Receipts belong to the person holding the brush");
			reader.stopUsingItem();
		});
		int step=0;
		for (int index : new int[]{4,0,6,2,1,5,3,4}) {
			var post=com.powers.realm.WatchPost.at(index);
			h.runAfterDelay(300+step++*35, () -> {
				var pos=post.plate;
				reader.stopUsingItem();
				reader.teleportTo(middle,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,Set.of(),0,90,false);
				reader.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
				h.assertTrue(middle.getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed()),post.place);
				reader.startUsingItem(hand);
				for (int j=0;j<18;j++) reader.doTick();
			});
		}
		h.runAfterDelay(585, () -> {
			var log=PlayerPowers.get(reader).realmMemories();
			h.assertTrue(log.stream().filter(id->id.startsWith("bellwake_watch_")).count()==7,"Missing watch "+log);
			h.assertTrue(reader.getInventory().countItem(net.minecraft.world.item.Items.WRITTEN_BOOK)==2,
					"A second visit to the bell must not issue another book");
			h.assertTrue(PlayerPowers.get(bystander).realmMemories().stream().noneMatch(id->id.startsWith("bellwake_watch_")),
					"Another player learned the route");
			h.succeed();
		});
	}

	// This fixture physically seals the Coppercross landing. The crew fixture needs the same doorway.
	@GameTest(environment = "powers:blocked_gate_isolated", maxTicks = 1600)
	public void rainbowPassageRechecksBothEndsAndRequiresAFreshApproachToReturn(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(middle != null && middle.getChunkSource().getGenerator() instanceof RealmGenerator,
				"New Middleworld atlas missing");
		var route = KingdomPassage.GATES.stream()
				.filter(g -> g.destination().name().equals(ColourKingdom.ORANGE.title())).findFirst().orElseThrow();
		var destination = route.destination();
		var start = new BlockPos(route.x(),65,route.z());
		var city = new BlockPos(destination.x(),65,destination.z());
		var hub = HUB;
		for (var pos : new BlockPos[]{start,city,hub}) load(h,middle,pos);
		var player = RiteTestPilot.survival(h);
		var messages = BossControlResponseGameTests.capture(player);
		var id = player.getUUID();
		var roof = middle.getBlockState(city.above());
		var stone = middle.getBlockState(city.below());
		var arch = start.offset(3,1,-3);
		var panel = middle.getBlockState(arch);
		var doorway = city.south(2).above();
		var orange = middle.getBlockState(doorway);
		h.runBeforeTestEnd(() -> {
			middle.setBlock(arch,panel,18);
			middle.setBlock(doorway,orange,18);
			middle.setBlock(city.above(),roof,3);
			middle.setBlock(city.below(),stone,3);
			TravelChunkLoader.cancel(server,id);
			RealmWaystep.clear(id);
		});
		var approach = start.offset(-2,0,2);
		var outside = start.offset(-6,0,6);
		move(h,player,middle,outside);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		middle.setBlock(city.below(),Blocks.STONE.defaultBlockState(),3);
		h.assertFalse(KingdomPassage.intact(middle,destination), "An old chunk without a gate passed validation");
		middle.setBlock(city.below(),stone,3);
		h.assertTrue(KingdomPassage.intact(middle,destination), "Generated Coppercross portal is incomplete");
		middle.setBlock(doorway,orange.setValue(KingdomPortalBlock.HUE,ColourKingdom.RED.ordinal()),18);
		h.assertFalse(KingdomPassage.intact(middle,destination), "Wrong-colour destination still accepted travellers");
		middle.setBlock(doorway,orange.setValue(KingdomPortalBlock.AXIS,Direction.Axis.Z),18);
		h.assertFalse(KingdomPassage.intact(middle,destination), "Rotated destination still accepted travellers");
		middle.setBlock(doorway,orange,18);

		// This isolated test starts on a cold server. Entity ticking needs the complete
		// two-chunk halo. Resolve it here before timing the six-tick crossing.
		for (var pad : List.of(approach,city,hub)) {
			for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++)
				middle.getChunkAt(pad.offset(dx*16,0,dz*16));
		}
		whenTicking(h,middle,List.of(approach,city,hub), () -> {
			checkPad(h,player,middle);
			move(h,player,middle,approach);
			// Leave before the strike expires. Returning later starts a fresh crossing.
			h.runAfterDelay(3, () -> {
				h.assertTrue(KingdomPassage.onThreshold(player,destination), "No active source gate");
				h.assertFalse(KingdomPassage.onThreshold(player,KingdomPassage.HOME), "Gate accepted a different route");
				assertStrike(h,player);
				move(h,player,middle,outside);
			});
			h.runAfterDelay(7, () -> {
				h.assertTrue(player.blockPosition().equals(outside) && !TravelChunkLoader.busy(id),
						"Leaving the gate did not cancel the first crossing");
				move(h,player,middle,approach);
			});
			h.runAfterDelay(10, () -> {
				h.assertTrue(RealmWaystep.channeling(id), "Diagonal gate did not rearm");
				middle.setBlock(arch,Blocks.AIR.defaultBlockState(),18);
				h.assertFalse(route.present(middle), "Bare lodestone held a broken portal open");
			});
			h.runAfterDelay(13, () -> {
				h.assertFalse(RealmWaystep.channeling(id) || TravelChunkLoader.busy(id),
						"Breaking a panel during the strike did not cancel travel");
				middle.setBlock(arch,panel,18);
				h.assertTrue(route.present(middle), "Restored panel left the route blocked");
				move(h,player,middle,outside);
			});
			h.runAfterDelay(15, () -> {
				messages.clear();
				move(h,player,middle,approach);
			});
			h.runAfterDelay(18, () -> middle.setBlock(city.above(),Blocks.STONE.defaultBlockState(),3));
			h.runAfterDelay(35, () -> {
				h.assertTrue(player.blockPosition().equals(approach), "Arrived in a blocked doorway");
				middle.setBlock(city.above(),roof,3);
				h.assertTrue(messages.stream().anyMatch(packet -> packet.overlay()
						&& packet.content().getContents() instanceof TranslatableContents text
						&& text.getKey().equals("waystep.powers.blocked")), "No blocked crossing feedback");
			});
			h.runAfterDelay(95, () -> {
				h.assertTrue(player.blockPosition().equals(approach) && !TravelChunkLoader.busy(id),
						"Blocked crossing retried while stationary or leaked a ticket");
				move(h,player,middle,outside);
			});
			h.runAfterDelay(99, () -> move(h,player,middle,approach));
			h.runAfterDelay(102, () -> {
				assertStrike(h,player);
				move(h,player,middle,start); // ordinary movement crosses the old hold-still limit
			});
			h.runAfterDelay(115, () -> {
				h.assertTrue(player.blockPosition().equals(city), "Approach missed Coppercross");
				var session = java.util.UUID.randomUUID();
				var owner = new MindSessionManager.Participant(id, MindSessionManager.Role.OWNER);
				h.assertTrue(MindSessionManager.acquire(session, MindSessionManager.Kind.ASTRAL_PROJECTION,
						id, List.of(owner)).accepted(), "Could not reserve the traveller's mind");
				try {
					h.assertFalse(RealmReturn.returnHome(player), "Return bypassed another mind session");
				} finally {
					MindSessionManager.release(session);
				}
				h.assertTrue(KingdomPassage.onThreshold(player,KingdomPassage.HUB),
						"Refused return rearmed the gate under a stationary traveller");
			});
			h.runAfterDelay(235, () -> {
				h.assertTrue(player.blockPosition().equals(city) && !TravelChunkLoader.busy(id),
						"Arrival bounced back after the lease or cooldown expired");
				move(h,player,middle,city.north(7));
			});
			h.runAfterDelay(240, () -> move(h,player,middle,city.north(3)));
			h.runAfterDelay(243, () -> assertStrike(h,player));
			h.runAfterDelay(260, () -> {
				h.assertTrue(player.level() == middle && player.blockPosition().equals(hub), "Return missed the hub landing");
				h.assertTrue(player.getHealth() == player.getMaxHealth() && !player.isOnFire(), "Gate lightning caused harm");
				h.assertTrue(MindSessionManager.activeFor(id).isEmpty() && BodyProxyManager.bodyIdForOwner(id) == null
						&& PlayerPowers.get(player).mindBody() == null, "A local crossing created a body or mind session");
			});
			h.runAfterDelay(330, () -> {
				h.assertTrue(player.blockPosition().equals(hub) && !TravelChunkLoader.busy(id), "The platform bounced a traveller");
				restoreOldHub(h,middle);
				move(h,player,middle,city.north(3));
			});
			h.runAfterDelay(350, () -> {
				h.assertTrue(player.blockPosition().equals(hub.south(16).below(3)),
						"Old save landed in the water or missed its southern stone at " + player.blockPosition());
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks=1800)
	public void buriedHubSendsEightPilotsThroughTheirOwnGates(GameTestHelper h) {
		var server=h.getLevel().getServer();
		var middle=server.getLevel(ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld")));
		var starts=new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		var ends=new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		var centre=com.powers.realm.worldgen.BuriedHub.CENTRE;
		load(h,middle,centre.above(4));
		h.assertTrue(KingdomPassage.REFUGE.size()==8,"Missing refuge routes");
		for (int lane=0;lane<8;lane++) {
			var k=lane==7?null:ColourKingdom.ALL.get(lane);
			var gate=centre.offset(k==null?0:k.gateX(),1,k==null?52:k.gateZ());
			var end=k==null?new BlockPos(8,65,8):new BlockPos(k.x(),65,k.z()+ColourKingdom.RETURN_Z);
			load(h,middle,gate);
			if (k!=null) load(h,middle,end);
			else if (middle.setChunkForced(0,0,true)) h.runBeforeTestEnd(()->middle.setChunkForced(0,0,false));
			var p=RiteTestPilot.survival(h);
			h.runBeforeTestEnd(()->{
				TravelChunkLoader.cancel(server,p.getUUID());
				RealmWaystep.clear(p.getUUID());
			});
			move(h,p,middle,gate.offset(-Integer.signum(gate.getX()-centre.getX())*8,0,-Integer.signum(gate.getZ()-centre.getZ())*8));
			p.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			starts.put(p,gate);
			ends.put(p,end);
		}
		var pads=new java.util.ArrayList<>(starts.values());
		pads.addAll(ends.values());
		whenTicking(h,middle,pads,()->{
			starts.forEach((p,gate)->move(h,p,middle,gate));
			h.runAfterDelay(3,()->starts.keySet().forEach(p->assertStrike(h,p)));
			h.runAfterDelay(90,()->{
				ends.forEach((p,end)->{
					h.assertTrue(p.isAlive() && p.level()==middle && p.blockPosition().closerThan(end,2),
							"Wrong destination from "+starts.get(p)+" at "+p.position());
					h.assertFalse(TravelChunkLoader.busy(p.getUUID()),"Crossing ticket leaked");
				});
				h.succeed();
			});
		});
	}

	private static void checkPad(GameTestHelper h, ServerPlayer player, ServerLevel level) {
		var head = HUB.above();
		var unsafe = HUB.north().west().below();
		var floor = level.getBlockState(unsafe);
		try {
			level.setBlock(head,Blocks.STONE.defaultBlockState(),3);
			level.setBlock(unsafe,Blocks.MAGMA_BLOCK.defaultBlockState(),3);
			var alternative = RealmWaystep.landing(player,KingdomPassage.HUB);
			h.assertTrue(alternative != null && !BlockPos.containing(alternative).equals(HUB)
					&& !BlockPos.containing(alternative).equals(unsafe.above()), "Hub ignored a low ceiling or hazardous tile");
			for (var pos : BlockPos.betweenClosed(head.offset(-4,0,-4),head.offset(4,0,4)))
				level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
			h.assertTrue(RealmWaystep.landing(player,KingdomPassage.HUB) == null, "Blocked deck spilled onto stairs");
		} finally {
			level.setBlock(unsafe,floor,3);
			for (var pos : BlockPos.betweenClosed(head.offset(-4,0,-4),head.offset(4,0,4)))
				level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
		}
	}

	private static void restoreOldHub(GameTestHelper h, ServerLevel level) {
		var old = HUB.south(16).below(3);
		int x = old.getX() >> 4, z = old.getZ() >> 4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
		level.getChunkAt(old);
		for (var pos : List.of(HUB.below(4), HUB.below(3), HUB.below(2), HUB.below(), old.below(), old, old.above())) {
			var saved = level.getBlockState(pos);
			h.runBeforeTestEnd(() -> level.setBlock(pos,saved,18));
		}
		level.setBlock(HUB.below(),Blocks.AIR.defaultBlockState(),18);
		level.setBlock(HUB.below(4),Blocks.SEA_LANTERN.defaultBlockState(),18);
		level.setBlock(HUB.below(3),Blocks.WATER.defaultBlockState(),18);
		level.setBlock(HUB.below(2),Blocks.WATER.defaultBlockState(),18);
		level.setBlock(old.below(),Blocks.LODESTONE.defaultBlockState(),18);
		level.setBlock(old,Blocks.AIR.defaultBlockState(),18);
		level.setBlock(old.above(),Blocks.AIR.defaultBlockState(),18);
		h.assertTrue(KingdomPassage.oldPool(level), "Legacy pool was not recognised");
	}

	@GameTest(maxTicks = 1500)
	public void sevenCrewsCanLeaveTogetherAndShareTheReturnGate(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var hub = HUB;
		load(h,middle,hub);
		var crews = new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		var starts = new java.util.LinkedHashMap<ServerPlayer,BlockPos>();
		for (var k : ColourKingdom.ALL) {
			var gate = new BlockPos(ColourKingdom.HUB_X+k.gateX(),65,ColourKingdom.HUB_Z+k.gateZ());
			var city = new BlockPos(k.x(),65,k.z()+ColourKingdom.RETURN_Z);
			load(h,middle,gate);
			load(h,middle,city);
			var player = RiteTestPilot.survival(h);
			var id = player.getUUID();
			h.runBeforeTestEnd(() -> {
				TravelChunkLoader.cancel(server,id);
				RealmWaystep.clear(id);
			});
			move(h,player,middle,gate.offset(-Integer.signum(k.gateX())*8,0,-Integer.signum(k.gateZ())*8));
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
			crews.put(player,city);
			starts.put(player,gate);
		}
		// An eighth traveller, with no crystal or story unlock, waits on the edge of Wick's stone.
		var wick = new BlockPos(ColourKingdom.WICK_X,ColourKingdom.WICK_FLOOR_Y+1,ColourKingdom.WICK_Z);
		load(h,middle,wick);
		var walker = RiteTestPilot.survival(h);
		h.runBeforeTestEnd(() -> {
			TravelChunkLoader.cancel(server,walker.getUUID());
			RealmWaystep.clear(walker.getUUID());
		});
		h.assertTrue(walker.teleportTo(middle,wick.getX()+.03,wick.getY(),wick.getZ()+.5,Set.of(),0,0,false),
				"Could not position the Wick traveller");
		walker.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		// Approach together after the newly generated chunks have entered entity ticking.
		var pads = new java.util.ArrayList<>(starts.values());
		pads.addAll(crews.values());
		pads.add(hub);
		pads.add(wick);
		whenTicking(h,middle,pads, () -> {
			starts.forEach((player,gate) -> move(h,player,middle,gate));
			h.runAfterDelay(3, () -> crews.keySet().forEach(player -> assertStrike(h,player)));
			h.runAfterDelay(48, () -> crews.forEach((player,city) -> {
				h.assertTrue(player.level()==middle && city.equals(player.blockPosition()), "Wrong kingdom at " + city);
			}));
			h.runAfterDelay(175, () -> crews.forEach((player,city) -> {
				h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Lease remained at " + city);
				move(h,player,middle,city.north(8));
			}));
			h.runAfterDelay(182, () -> {
				h.assertTrue(walker.blockPosition().equals(wick) && !RealmWaystep.channeling(walker.getUUID())
						&& !TravelChunkLoader.busy(walker.getUUID()), "Skirting the Wick beam triggered travel");
				move(h,walker,middle,wick);
				crews.forEach((player,city) -> move(h,player,middle,city.north(3)));
			});
			h.runAfterDelay(185, () -> assertStrike(h,walker));
			h.runAfterDelay(216, () -> {
				h.assertTrue(RealmWaystep.onHubPlatform(walker), "Wick missed the Hub at " + walker.position());
				h.assertTrue(crews.keySet().stream().noneMatch(other -> walker.getBoundingBox()
						.intersects(other.getBoundingBox())), "Wick stacked a visitor on a returning crew");
			});
			h.runAfterDelay(217, () -> crews.forEach((player,city) -> {
				h.assertTrue(RealmWaystep.onHubPlatform(player) && player.blockPosition().closerThan(hub,4),
						"Shared exit lost a traveller from " + city + " at " + player.blockPosition());
				var toward = Vec3.atBottomCenterOf(starts.get(player)).subtract(player.position()).normalize();
				h.assertTrue(player.getLookAngle().dot(toward) > .98, "Returned facing away from the gate for " + city);
				h.assertTrue(crews.keySet().stream().noneMatch(other -> other != player
						&& player.getBoundingBox().intersects(other.getBoundingBox())), "Stacked visitors from " + city);
			}));
			h.runAfterDelay(290, () -> {
				h.assertTrue(walker.isAlive() && RealmWaystep.onHubPlatform(walker)
						&& !TravelChunkLoader.busy(walker.getUUID()), "Wick arrival bounced or leaked a lease");
				for (var player : crews.keySet()) {
					h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "Return lease leaked");
					h.assertTrue(player.isAlive(), "Return landing harmed a visitor");
				}
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks = 1500)
	public void twoTravellersShareTheWhiteGateWithoutStealingPendingTravel(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var middle = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		var white = new BlockPos(ColourKingdom.HUB_X,65,ColourKingdom.HUB_Z+52);
		var launch = new BlockPos(ColourKingdom.LAUNCH_X,ColourKingdom.LAUNCH_FLOOR_Y+1,ColourKingdom.LAUNCH_Z);
		load(h,middle,launch);
		var home = new BlockPos(KingdomPassage.HOME.x(),65,KingdomPassage.HOME.z());
		load(h,middle,white);
		load(h,middle,HUB);
		if (middle.setChunkForced(0,0,true)) h.runBeforeTestEnd(() -> middle.setChunkForced(0,0,false));
		// The accelerated server can spend all 1,500 ticks waiting for the last
		// neighbours of the four pads to reach FULL on a busy worldgen worker.
		// Warm the entity-ticking neighbourhood before the pilots arrive.
		for (var pad : List.of(white, home, HUB, launch)) {
			for (int dx=-2;dx<=2;dx++) for (int dz=-2;dz<=2;dz++) {
				middle.getChunkAt(pad.offset(dx*16,0,dz*16));
			}
		}
		var pair = List.of(RiteTestPilot.survival(h), RiteTestPilot.survival(h));
		for (int i=0; i<pair.size(); i++) {
			var player = pair.get(i);
			var id = player.getUUID();
			h.runBeforeTestEnd(() -> {
				TravelChunkLoader.cancel(server,id);
				RealmWaystep.clear(id);
			});
			move(h,player,middle,white.offset(i==0 ? -2 : 2,0,-8));
			player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		}
		var walker = RiteTestPilot.survival(h);
		h.runBeforeTestEnd(() -> {
			TravelChunkLoader.cancel(server,walker.getUUID());
			RealmWaystep.clear(walker.getUUID());
		});
		move(h,walker,middle,launch.west());
		walker.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		whenTicking(h,middle,List.of(white,home,HUB,launch), () -> {
			// Middleworld has no skylight channel. Inspect the actual air shaft.
			for (int y=launch.getY(); y<middle.getMaxY(); ++y) h.assertTrue(
					middle.getBlockState(new BlockPos(launch.getX(),y,launch.getZ())).isAir(), "Blocked launch at y=" + y);
			h.runAfterDelay(12, () -> {
				h.assertTrue(walker.level() == middle && walker.blockPosition().equals(launch.west()),
						"Walker left the adjacent tile at " + launch.west() + " for " + walker.position()
								+ " over " + middle.getBlockState(launch.west().below()) + " channel "
								+ RealmWaystep.channeling(walker.getUUID()) + " travel " + TravelChunkLoader.busy(walker.getUUID()));
				h.assertTrue(!RealmWaystep.channeling(walker.getUUID()) && !TravelChunkLoader.busy(walker.getUUID()),
						"Stepping beside the launch triggered travel");
				move(h,walker,middle,launch);
			});
			h.runAfterDelay(15, () -> {
				assertStrike(h,walker);
				move(h,walker,middle,launch.west(6).below(2));
			});
			h.runAfterDelay(24, () -> {
				h.assertTrue(!RealmWaystep.channeling(walker.getUUID()) && !TravelChunkLoader.busy(walker.getUUID()),
						"Leaving the launch did not cancel travel");
				move(h,walker,middle,launch);
			});
			h.runAfterDelay(27, () -> assertStrike(h,walker));
			h.runAfterDelay(45, () -> h.assertTrue(RealmWaystep.onHubPlatform(walker),
					"Empty-handed launch missed the Hub at " + walker.position()));
			for (int i=0; i<pair.size(); i++) {
				var player = pair.get(i);
				var id = player.getUUID();
				move(h,player,middle,white.offset(i==0 ? -2 : 2,0,-2));
				// Model the sixty-tick arrival lease of a previous journey, independently for both players.
				h.assertTrue(TravelChunkLoader.request(id,middle,white,"prior_trip",(s,o) -> {},(s,o) -> {}),
						"Previous trip could not get its ticket");
			}
			h.runAfterDelay(36, () -> pair.forEach(player -> {
				h.assertTrue(player.blockPosition().closerThan(white,4) && TravelChunkLoader.busy(player.getUUID()),
						"Automatic gate cancelled another trip");
				h.assertTrue(middle.getEntitiesOfClass(VisualLightning.class,player.getBoundingBox().inflate(4)).isEmpty(),
						"Gate fired during a previous lease");
			}));
			h.runAfterDelay(63, () -> pair.forEach(player -> assertStrike(h,player)));
			h.runAfterDelay(150, () -> {
				h.assertFalse(pair.getFirst().blockPosition().equals(pair.getLast().blockPosition()),
						"Same-tick travellers were stacked on the same block");
				for (var player : pair) {
					h.assertTrue(player.blockPosition().closerThan(home,2), "White gate missed Heartway at " + player.position());
					h.assertFalse(TravelChunkLoader.busy(player.getUUID()), "White gate leaked a ticket");
				}
			});
			// One player cycles to the Hub. The other asks Shadow for the same crossing.
			var first = pair.getFirst();
			var second = pair.getLast();
			int choices = RealmAtlas.BETWEEN.districts().size() + 1;
			h.runAfterDelay(180, () -> {
				h.assertFalse(RealmWaystep.toHub(second), "Shadow bypassed the crystal requirement");
				first.setItemInHand(InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL.getDefaultInstance());
				second.setItemInHand(InteractionHand.OFF_HAND,PowersItems.INDIGO_CRYSTAL.getDefaultInstance());
				second.addTag(SkillSystem.DARKNESS_TAG);
				PlayerPowers.get(second).setDarknessLevel(second,8);
				second.getInventory().add(PowersWeapons.weapon("lycanbane").getDefaultInstance());
			});
			for (int i = 0; i < choices; ++i) h.runAfterDelay(190 + i*10, () -> {
				first.setShiftKeyDown(true);
				first.setXRot(0);
				h.assertTrue(RealmWaystep.handle(first,InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL),
						"Failed to select a Middleworld road");
			});
			h.runAfterDelay(190 + choices*10, () -> {
				first.setShiftKeyDown(true);
				first.setXRot(-75);
				RealmWaystep.handle(first,InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL);
				first.setShiftKeyDown(false);
				PrivateCompanionManager.handleChat(second,"Shadow, take me to the Rainbow Hub");
				for (var player : pair) h.assertTrue(RealmWaystep.channeling(player.getUUID()),
						"No Hub channel for " + player.getName().getString());
			});
			h.runAfterDelay(190 + choices*10 + WaystepRules.CHANNEL + 15, () -> {
				h.assertTrue(RealmWaystep.onHubPlatform(first) && RealmWaystep.onHubPlatform(second),
						"Heartway arrivals missed the Hub at " + first.position() + " and " + second.position());
				h.assertFalse(first.blockPosition().equals(second.blockPosition()), "Shadow stacked the two arrivals");
				h.succeed();
			});
		});
	}

	@GameTest(maxTicks = 400)
	public void ashMeadowWaystepHonoursTheMarkerAndClaims(GameTestHelper h) {
		visitRoad(h, BeyondMeadow.WAYSTEP, WaystepRules.MEADOW, 3);
	}

	@GameTest(maxTicks = 400)
	public void beaconCoastWaystepReachesThePierAcrossChunks(GameTestHelper h) {
		visitRoad(h, BeaconCoast.BEACH, WaystepRules.COAST, 4);
	}

	private static void visitRoad(GameTestHelper h, BlockPos marker, WaystepRules.Stop stop, int pastDistricts) {
		var server = h.getLevel().getServer();
		var level = server.getLevel(ResourceKey.create(Registries.DIMENSION, PowersMod.id("middleworld")));
		h.assertTrue(level != null, "Missing Middleworld");
		boolean coast = stop == WaystepRules.COAST;
		var feet = marker.above();
		// Keep the old warm crossing. On a fresh coast let the travel ticket load the destination.
		if (!coast) {
			int x = marker.getX() >> 4, z = marker.getZ() >> 4;
			if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
			level.getChunkAt(marker);
		}
		// Begin beyond the Witness's circle. Holding Indigo in that circle can answer the guard.
		var shore = StillSea.WITNESS_RETURN.south(coast ? 40 : 18).above();
		int sx = shore.getX() >> 4, sz = shore.getZ() >> 4;
		if (level.setChunkForced(sx,sz,true)) h.runBeforeTestEnd(() -> level.setChunkForced(sx,sz,false));
		level.getChunkAt(shore);
		var player = RiteTestPilot.survival(h);
		var id = player.getUUID();
		h.runBeforeTestEnd(() -> {
			TravelChunkLoader.cancel(server,id);
			RealmWaystep.clear(id);
		});
		move(h,player,level,shore);
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		player.setItemInHand(InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL.getDefaultInstance());

		// Forced chunks still need their neighbours before they can tick entities. Give
		// generation workers real time during warmup, before starting the timed crossing.
		GameTestClock.atNormalServerRate(h, h.getTick()+1,60);
		whenTicking(h,level,coast ? List.of(shore) : List.of(shore,marker),() -> {
			if (!coast) checkRoadPad(h,player,level,marker,stop);
			int choices = RealmAtlas.BETWEEN.districts().size() + pastDistricts;
			for (int i = 0; i < choices; i++) h.runAfterDelay(5 + 10*i, () -> {
				player.setShiftKeyDown(true);
				player.setXRot(0);
				h.assertTrue(RealmWaystep.handle(player,InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL),
						"Indigo did not advance the road preview");
			});
			int confirm = 5 + choices*10;
			h.runAfterDelay(confirm, () -> {
				player.setShiftKeyDown(true);
				player.setXRot(-60);
				RealmWaystep.handle(player,InteractionHand.MAIN_HAND,PowersItems.INDIGO_CRYSTAL);
				player.setShiftKeyDown(false);
				h.assertTrue(RealmWaystep.channeling(id), stop.name() + " crossing did not start");
			});
			int loading = confirm + WaystepRules.CHANNEL;
			if (coast) {
				// The dedicated test server can run 80 game ticks in milliseconds.
				// Give the generation worker the same four seconds it has in play.
				GameTestClock.atNormalServerRate(h, h.getTick()+loading-1, TravelChunkLoader.DEFAULT_BUDGET.waitTicks()+3);
				h.runAfterDelay(loading+2, () -> h.assertTrue(TravelChunkLoader.owns(id,"waystep"),
						"Missing destination ticket. " + TravelChunkLoader.diagnostics()));
			}
			int ready = loading + (coast ? TravelChunkLoader.DEFAULT_BUDGET.waitTicks()+5 : 15);
			h.runAfterDelay(ready, () -> {
				if (!player.blockPosition().equals(feet) || player.getYRot()!=0 || RealmWaystep.channeling(id)) {
					String terrain = LoadedChunks.contains(level,marker)
							? level.getBlockState(marker)+" below "+level.getBlockState(feet)+" and "+level.getBlockState(feet.above())
							: "destination chunk unloaded";
					h.fail(stop.name() + " missed the south-facing pad at " + feet + " for " + player.position()
							+ ", yaw " + player.getYRot() + ", channeling " + RealmWaystep.channeling(id)
							+ ", " + terrain + ", " + TravelChunkLoader.diagnostics());
				}
				if (coast) {
					player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
					level.getChunkAt(marker.west());
					move(h,player,level,shore);
					checkRoadPad(h,player,level,marker,stop);
				}
			});
			h.runAfterDelay(ready + TravelChunkLoader.MAX_FOLLOWUP_TICKS + 10, () -> {
				h.assertFalse(TravelChunkLoader.busy(id), stop.name() + " leaked a travel ticket");
				h.succeed();
			});
		});
	}

	private static void checkRoadPad(GameTestHelper h, ServerPlayer player, ServerLevel level, BlockPos marker, WaystepRules.Stop stop) {
		boolean coast = stop == WaystepRules.COAST;
		var floor = level.getBlockState(marker);
		var feet = marker.above();
		h.assertTrue(floor.is(coast ? Blocks.PACKED_MUD : Blocks.CHISELED_STONE_BRICKS)
				&& Vec3.atBottomCenterOf(feet).equals(RealmWaystep.landing(player,stop)), "Missing marker at " + stop.name());
		var claim = coast ? "coast_waystep_test" : "meadow_waystep_test";
		h.assertTrue(PowerProtectionAdapters.register(claim,0,q -> q.action()!=ProtectionAction.PORTAL
				|| q.level()!=level || !player.getUUID().equals(q.actor()) || !feet.equals(q.position())), "Claim conflict");
		try {
			h.assertTrue(RealmWaystep.landing(player,stop)==null, "A denied centre spilled onto a neighbour");
		} finally {
			PowerProtectionAdapters.unregister(claim);
		}
		var ceiling = feet.above();
		for (var pos : BlockPos.betweenClosed(ceiling.offset(-1,0,-1),ceiling.offset(1,0,1)))
			h.assertTrue(level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isAir()
					&& (!coast || level.getBlockState(pos.below(2)).is(Blocks.PACKED_MUD)),
					"Unsafe " + stop.name() + " pad at " + pos);
		try {
			// Another sturdy floor would pass a generic landing check in an old chunk.
			level.setBlock(marker,Blocks.STONE.defaultBlockState(),3);
			h.assertTrue(RealmWaystep.landing(player,stop)==null, "Missing marker fell through to an ordinary landing");
			level.setBlock(marker,floor,3);
			level.setBlock(ceiling,Blocks.STONE.defaultBlockState(),3);
			var other = RealmWaystep.landing(player,stop);
			h.assertTrue(other != null && !BlockPos.containing(other).equals(feet)
					&& BlockPos.containing(other).distSqr(feet) <= 2, "No adjacent landing");
			for (var pos : BlockPos.betweenClosed(ceiling.offset(-1,0,-1),ceiling.offset(1,0,1)))
				level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
			h.assertTrue(RealmWaystep.landing(player,stop)==null, "A blocked pad spilled beyond its edges");
			if (coast) {
				h.assertTrue((marker.getX() >> 4) != (marker.west().getX() >> 4), "Expected a cross-chunk fallback");
				level.setBlock(ceiling.west(),Blocks.AIR.defaultBlockState(),3);
				h.assertTrue(Vec3.atBottomCenterOf(feet.west()).equals(RealmWaystep.landing(player,stop)),
						"West beach tile was the only open landing");
			}
		} finally {
			level.setBlock(marker,floor,3);
			for (var pos : BlockPos.betweenClosed(ceiling.offset(-1,0,-1),ceiling.offset(1,0,1)))
				level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
		}
	}

	// A forced chunk can expose its blocks before the server starts tracking its entities.
	private static void whenTicking(GameTestHelper h, ServerLevel level, Collection<BlockPos> positions, Runnable ready) {
		// A sequence runs after GameTest has iterated the scheduled callbacks. Registering the
		// entire trip inside runAfterDelay can resize that live map and replay the setup.
		h.startSequence().thenWaitUntil(() -> {
			for (var pos : positions) h.assertTrue(level.isPositionEntityTicking(pos),
					"Waiting for entity ticking at portal " + pos);
		}).thenExecute(ready);
	}

	private static void assertStrike(GameTestHelper h, ServerPlayer player) {
		h.assertFalse(player.isShiftKeyDown(), "Crossing depended on crouching");
		// Two crews can approach on adjacent blocks. Count every bolt at this player's feet.
		var bolts = player.level().getEntitiesOfClass(VisualLightning.class, player.getBoundingBox().inflate(2),
				bolt -> bolt.position().distanceToSqr(player.position()) < .01);
		h.assertTrue(bolts.size() == 1,
				"Expected a single inert vanilla bolt at " + player.position() + ", found " + bolts
						+ " ticking " + player.level().isPositionEntityTicking(player.blockPosition())
						+ " hurt " + player.hurtTime + " busy " + TravelChunkLoader.busy(player.getUUID()));
	}

	private static void load(GameTestHelper h, ServerLevel level, BlockPos pos) {
		int x = pos.getX() >> 4, z = pos.getZ() >> 4;
		if (level.setChunkForced(x,z,true)) h.runBeforeTestEnd(() -> level.setChunkForced(x,z,false));
		level.getChunkAt(pos);
		h.assertTrue(level.getBlockState(pos.below()).is(Blocks.LODESTONE)
				&& level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir(),
				"Unsafe generated threshold " + pos);
	}

	private static void move(GameTestHelper h, ServerPlayer player, ServerLevel level, BlockPos pos) {
		h.assertTrue(player.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),0,0,false),
				"Could not position the pilot at " + pos);
	}
}
