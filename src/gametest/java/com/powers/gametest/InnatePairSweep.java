package com.powers.gametest;

import com.powers.PowersMod;
import com.powers.magic.runtime.MagicRuntime;
import com.powers.magic.runtime.MagicRayCollisionRuntime;
import com.powers.player.PlayerPowers;
import com.powers.power.AbilityActivationService;
import com.powers.power.Power;
import com.powers.power.PowerRegistry;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Exercises the real dispatcher on a new embedded connection per ordered pair.
 * A blocked follow-up is legal, for example while the caster is possessing a mob.
 * Record both outcomes and require a successful activation for every power. */
final class InnatePairSweep {
	private InnatePairSweep() {}

	static void start(GameTestHelper helper, boolean durable) {
		var powers=PowerRegistry.getAll();
		Set<Power> followups=new HashSet<>();
		int[] totals=new int[2];
		int ticks=1;
		for(var first:powers) for(var second:powers) {
			helper.runAtTickTime(ticks++,()->pair(helper,first,second,followups,totals,durable));
		}
		helper.runAtTickTime(ticks+4,()->{
			var missing=new HashSet<>(powers);
			missing.removeAll(followups);
			PowersMod.LOGGER.info("POWERS_PAIRS pairs={} powers={} starts={} followups={}",
					powers.size()*powers.size(),powers.size(),totals[0],totals[1]);
			helper.assertTrue(totals[0]==powers.size()*powers.size(),"Clean caster failed to activate a first power");
			helper.assertTrue(missing.isEmpty(),"Never activated as a follow-up for "+missing.stream().map(Power::id).toList());
			helper.assertTrue(helper.getLevel().getServer().getPlayerCount()==0,"Embedded players leaked");
			helper.assertTrue(MagicRuntime.global().activePresenceCellCount()==0,"Stale magic cells");
			helper.succeed();
		});
	}

	@SuppressWarnings("removal")
	private static void pair(GameTestHelper h,Power first,Power second,Set<Power> followups,int[] totals,boolean durable) {
		var player=h.makeMockServerPlayerInLevel();
		var level=h.getLevel();
		// Keep the original low ceiling as a collision case. The lower arena gives
		// Breezy Bash room to lift a target that Telekinesis is already moving.
		int y=durable ? 3 : 4;
		var origin=h.absolutePos(new BlockPos(3,y,2));
		level.setBlockAndUpdate(origin.below(),Blocks.BEDROCK.defaultBlockState());
		level.setBlockAndUpdate(origin.offset(2,-1,0),Blocks.BEDROCK.defaultBlockState());
		player.snapTo(Vec3.atBottomCenterOf(origin),0,0);
		player.setPermanentlyInvulnerable(true);
		var victim=h.spawn(EntityTypes.HUSK,new BlockPos(3,y,6));
		if (durable) {
			victim.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
			victim.setHealth(victim.getMaxHealth());
		}
		victim.setNoAi(true);
		victim.setNoGravity(true);
		var id=player.getUUID();
		TestingOverrides.setUnrestricted(id,true);
		var data=PlayerPowers.get(player);
		data.setSlots(player,Stream.concat(Stream.of(first,second),PowerRegistry.getAll().stream())
				.distinct().limit(3).map(p->p.id().toString()).toList());
		data.forceRestoreEnergy();
		int energy=data.energy();
		try {
			int i=0;
			for(Power p:List.of(first,second)) {
				var result=cast(player,p);
				if(i==1 && first.id().getPath().equals("vessel_possession")) {
					h.assertFalse(result==AbilityActivationService.Result.ACTIVATED,"Owner cast from inside a host");
				}
				if (durable && i==1 && first.id().getPath().equals("telekinesis")
						&& second.id().getPath().equals("breezy_bash")) {
					h.assertTrue(result==AbilityActivationService.Result.ACTIVATED,
							"A clear lift failed after Telekinesis");
				}
				if(result==AbilityActivationService.Result.ACTIVATED) {
					if (i==1) followups.add(p);
					totals[i]++;
				}
				PowersMod.LOGGER.info("POWERS_PAIR {} {} {} {}",first.id(),second.id(),i++,result);
				h.assertTrue(data.energy()==energy,"Testing mode charged "+p.id());
				h.assertTrue(Double.isFinite(player.getDeltaMovement().lengthSqr()),"Invalid motion after "+p.id());
			}
		} finally {
			player.connection.onDisconnect(new DisconnectionDetails(Component.literal("End of pair")));
			victim.discard();
		}
		h.assertFalse(TestingOverrides.unrestricted(id),"Disconnect retained operator privileges");
		h.assertFalse(first.ability().isSelectionAction(player) || second.ability().isSelectionAction(player),
				"Stale selection after "+first.id()+" and "+second.id());
	}

	/** Keep owners together for two seconds after firing. The paired test disconnects immediately. */
	@SuppressWarnings("removal")
	static void simultaneous(GameTestHelper helper) {
		// Resolve the clock owner last. Its activation blocks everyone else's input,
		// including the game clock that schedules this fixture's disconnect.
		var powers = new ArrayList<>(PowerRegistry.getAll());
		Power freeze = PowerRegistry.get("time_freeze");
		helper.assertTrue(powers.remove(freeze), "No Time Freeze registered");
		// Acquire living targets before the shock wave and ranged attacks displace them.
		powers.sort(java.util.Comparator.comparingInt(power -> switch (power.id().getPath()) {
			case "vessel_possession", "energy_drain", "breezy_bash", "telekinesis" -> 0;
			default -> 1;
		}));
		powers.add(freeze);
		List<ServerPlayer> owners = new ArrayList<>();
		var level = helper.getLevel();
		for (int i = 0; i < powers.size(); i++) {
			var player = helper.makeMockServerPlayerInLevel();
			owners.add(player);
			var lane = new BlockPos(3 + 10 * (i % 5), 4, 2 + 10 * (i / 5));
			var start = helper.absolutePos(lane);
			for (int dx : new int[]{0, 2}) {
				level.setBlockAndUpdate(start.offset(dx, -1, 0), Blocks.BEDROCK.defaultBlockState());
			}
			player.snapTo(Vec3.atBottomCenterOf(start), 0, 0);
			player.setPermanentlyInvulnerable(true);
			TestingOverrides.setUnrestricted(player.getUUID(), true);
			var data = PlayerPowers.get(player);
			var power = powers.get(i);
			data.setSlots(player, Stream.concat(Stream.of(power), powers.stream())
					.distinct().limit(3).map(p -> p.id().toString()).toList());
			data.forceRestoreEnergy();
			var victim = helper.spawn(EntityTypes.HUSK, lane.offset(0, 0, 4));
			victim.setNoAi(true);
			victim.setNoGravity(true);
		}
		helper.runAtTickTime(1, () -> {
			List<String> rejected = new ArrayList<>();
			for (int i = 0; i < owners.size(); i++) {
				var power = powers.get(i);
				if (cast(owners.get(i), power) != AbilityActivationService.Result.ACTIVATED) {
					rejected.add(power.id().toString());
				}
			}
			ServerPlayer clockOwner = owners.getLast();
			helper.assertTrue(GlobalTimeStopManager.isStopped(level.getServer()), "No clock freeze");
			helper.assertFalse(GlobalTimeStopManager.mayAct(owners.getFirst()), "Clock admitted a second player");
			cast(clockOwner, freeze);
			helper.assertFalse(GlobalTimeStopManager.isStopped(level.getServer()), "Clock did not resume");
			helper.assertTrue(rejected.isEmpty(), "Rejected simultaneous casts " + rejected);
			PowersMod.LOGGER.info("POWERS_SIMULTANEOUS owners={} accepted={}", owners.size(), powers.size());
		});
		helper.runAtTickTime(41, () -> {
			helper.assertTrue(level.getServer().getPlayerCount() == owners.size(), "Lost an active owner");
			for (var player : owners) {
				helper.assertTrue(Double.isFinite(player.getDeltaMovement().lengthSqr()), "Invalid player motion");
				player.connection.onDisconnect(new DisconnectionDetails(Component.literal("End concurrent casts")));
				helper.assertTrue(TestingOverrides.State.DEFAULT.equals(TestingOverrides.state(player.getUUID())),
						"Disconnect retained testing privileges");
			}
		});
		helper.runAtTickTime(46, () -> {
			helper.assertTrue(level.getServer().getPlayerCount() == 0, "Players remained connected");
			var magic = MagicRuntime.global();
			helper.assertTrue(magic.activePresenceCount() == 0 && magic.activePresenceCellCount() == 0
					&& MagicRayCollisionRuntime.activeSegmentCount() == 0, "Orphaned magic after simultaneous casts");
			helper.succeed();
		});
	}

	private static AbilityActivationService.Result cast(ServerPlayer player,Power p) {
		String key=p.id().getPath();
		if(key.equals("size_shift")) p.ability().selectOption(player,PlayerPowers.get(player),0);
		if(key.equals("time_shift")) return AbilityActivationService.activateTeleport(player,player,p.ability(),
				player.level().dimension(),player.getX()+2,player.getY(),player.getZ(),true);
		boolean healing=key.equals("plant_healing_acceleration");
		if(healing) {
			player.setHealth(10);
			player.setShiftKeyDown(true);
		}
		try {
			return AbilityActivationService.activate(player,p.ability(),p.id().toString());
		} finally {
			if(healing) player.setShiftKeyDown(false);
		}
	}
}
