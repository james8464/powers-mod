package com.powers.realm;

import com.powers.fx.VisualLightning;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.ExchangeRoad;
import com.powers.realm.worldgen.MarketSpur;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** A false arrival bell draws the fourth signal away from the lift. No global shutdown. */
final class ScarletAlarm {
	static final String MEMORY="scarlet_fourth_signal";
	private static final Map<ServerPlayer,ScarletAlarm> RUNS=new WeakHashMap<>();
	private final long deadline;
	private boolean distracted,below;

	private ScarletAlarm(long now) { deadline=now+6000; }

	static boolean covered(ServerPlayer p) {
		var at=p.blockPosition();
		if (ScarletScreen.inside(at)) return true;
		if (!PlayerPowers.get(p).realmMemories().contains(MEMORY)) return false;
		int x=at.getX(),y=at.getY(),z=at.getZ();
		return x>=2108 && x<=2168 && z>=2078 && z<=2122 && y>=93 && y<=122 || core(at);
	}

	static boolean core(BlockPos at) {
		int x=at.getX(),y=at.getY(),z=at.getZ();
		return x>=2284 && x<=2324 && z>=1994 && z<=2084 && y>=10 && y<=46;
	}

	private static ScarletAlarm active(ServerPlayer p) {
		var run=RUNS.get(p);
		if (run!=null && p.level().getGameTime()>=run.deadline && !TestingOverrides.unrestricted(p.getUUID())) {
			RUNS.remove(p);
			return null;
		}
		return run;
	}

	static void descend(ServerPlayer p) {
		var run=active(p);
		if (run==null || !run.distracted) return;
		run.below=true;
		hint(p,"Cross the bridge. Compass offhand on the southern black button at 2294, 16, 2026.");
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean dial=ExchangeRoad.DIAL.equals(pos), market=MarketSpur.SCALE.equals(pos);
		if (!dial && !market && !ScarletRestart.TRIP.equals(pos)) return false;
		if (who.isSpectator() || !who.isAlive() || !who.getMainHandItem().isEmpty()
				|| !who.getOffhandItem().is(Items.COMPASS) || dial && !who.isShiftKeyDown()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().getBlockState(pos).is(dial || market?Blocks.LODESTONE:Blocks.POLISHED_BLACKSTONE_BUTTON)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		if (data.realmMemories().contains(MEMORY)) {
			hint(p,"The fourth signal is gone. The watches cover you in the market and below the lodge when the coil is live.");
			return true;
		}
		if (!data.realmMemories().contains(FetterRescue.MEMORY) && !TestingOverrides.unrestricted(p.getUUID())) {
			hint(p,"First free the apprentice inside the armour.");
			return true;
		}
		var run=active(p);
		if (dial && run==null) {
			run=new ScarletAlarm(p.level().getGameTime());
			RUNS.put(p,run);
			BeaconRescue.sound(p,p.position(),SoundEvents.WARDEN_HEARTBEAT,.7F);
		}
		if (run==null) hint(p,"Crouch with a compass offhand at the rose dial to start a five-minute run.");
		else if (market && !run.distracted) {
			var bell=MarketSpur.BELL;
			if (!LoadedChunks.contains(p.level(),bell) || !p.level().getBlockState(bell).is(Blocks.GOLD_BLOCK)) {
				hint(p,"The gold cap on the bell tower is missing or out of reach.");
				return true;
			}
			VisualLightning.spawn(p.level(),Vec3.atCenterOf(bell.above()));
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.7F);
			run.distracted=true;
			hint(p,"False arrival sent. Run east past the roses to the lift at 2304, 83, 2080. Ride down.");
		} else if (!dial && !market && run.below) {
			RUNS.remove(p);
			if (data.discoverRealmMemory(MEMORY)) PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_AMBIENT_SHORT,.62F);
			hint(p,"Shutdown averted. The watch covers the market and core. Put a clock offhand at the east bench to reach West Mill.");
		} else {
			long seconds=(run.deadline-p.level().getGameTime()+19)/20;
			hint(p,(TestingOverrides.unrestricted(p.getUUID())?"":seconds+"s. ")+(!run.distracted?"Fourth signal detected. Compass offhand on the scales west of the roses at 2132, 93, 2100."
					:run.below?"Touch the south breaker with your compass offhand.":"Take the lift down from 2304, 83, 2080."));
		}
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Red Sun · "+line).withColor(0xffbb92));
	}
}
