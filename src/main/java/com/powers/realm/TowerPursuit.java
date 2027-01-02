package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** A private pursuit. Each mark fixes a position, so movement or solid cover beats the curse. */
final class TowerPursuit {
	static final BlockPos MAP=new BlockPos(2309,93,2094);
	static final String MEMORY="scarlet_towers_online";
	private static final String REUSE="powers:tower_recall";
	private static final Map<ServerPlayer,TowerPursuit> RUNS=new WeakHashMap<>();
	private static final DustParticleOptions INK=new DustParticleOptions(0x100e0d,1.6F);
	private final long until;
	private boolean upstairs, spentMask;
	private long raised=-1;
	private Vec3 mark;

	private TowerPursuit(long now) { until=now+1800; }

	private boolean ready(long now) { return raised>=0 && now-raised>=600 && now<until; }

	static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server->{
			if (RUNS.isEmpty() || !TemporalClocks.worldAdvances(server)) return;
			RUNS.entrySet().removeIf(e->e.getKey().level().getServer()==server && e.getValue().tick(e.getKey()));
		});
	}

	private boolean tick(ServerPlayer p) {
		if (!p.isAlive() || p.isRemoved() || p.hasDisconnected() || p.isSpectator()
				|| RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return true;
		long now=p.level().getGameTime();
		if (now>=until || upstairs && !ScarletScreen.inside(p.blockPosition())) {
			hint(p,"The trail went cold. Restart at the scanner.");
			return true;
		}
		if (!upstairs) return false;
		if (raised<0) {
			if (p.distanceToSqr(Vec3.atCenterOf(ScarletRestart.TOP))<36 || !exposed(p,p.position())) return false;
			raised=now;
			hint(p,"It followed you. Stay clear of the falling shadows for thirty seconds.");
		}
		long age=now-raised;
		if (age==600) {
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.26F);
			hint(p,"Repairs complete. Use the map table above the lodge with a clock offhand.");
		}
		if (age%100==0) p.sendSystemMessage(Component.literal(age<600?
				"Repairs · "+((600-age)/20)+"s · Find cover":"Towers ready · "+((until-now+19)/20)+"s · 2309, 93, 2094"),true);
		if (age%4!=0 || age>=600) return false;
		int phase=(int)(age%100);
		if (phase==40 && exposed(p,p.position())) {
			mark=p.position();
			BeaconRescue.sound(p,mark,SoundEvents.WARDEN_HEARTBEAT,1.3F);
		}
		if (mark==null) return false;
		if (phase<80) {
			p.level().sendParticles(p,INK,true,false,mark.x,mark.y+8-(phase-40)*.18,mark.z,6,.13,.16,.13,.01);
			p.level().sendParticles(p,INK,true,false,mark.x,mark.y+.1,mark.z,14,.72,.03,.72,.01);
			return false;
		}
		boolean caught=p.distanceToSqr(mark)<4 && exposed(p,mark);
		mark=null;
		if (caught && !spentMask && p.getOffhandItem().is(Items.REDSTONE)
				&& (TestingOverrides.unrestricted(p.getUUID()) || PlayerPowers.get(p).realmMemories().contains(WardMask.MEMORY))
				&& TideKeeper.ready(p,p.blockPosition().below())) {
			spentMask=true;
			hint(p,"The shadow struck a false pulse. Your mask is spent. Move!");
			return false;
		}
		if (caught) hint(p,"The curse found you. Move two blocks when the shadow falls or get under a roof. Retry at the scanner.");
		return caught;
	}

	static boolean exposed(ServerPlayer p,Vec3 at) {
		var from=at.add(0,8,0);
		var to=at.add(0,1,0);
		return LoadedChunks.insideWorld(p.level(),new AABB(from,to))
				&& p.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()==HitResult.Type.MISS;
	}

	static boolean tracking(ServerPlayer p) {
		var run=RUNS.get(p);
		return run!=null && run.raised>=0;
	}

	static void surface(ServerPlayer p) {
		var run=RUNS.get(p);
		if (run==null || run.upstairs) return;
		run.upstairs=true;
		hint(p,"Move six blocks away from the lift under open sky. Move two blocks from each mark or take cover. Use the east stairs inside the lodge.");
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean map=MAP.equals(pos);
		if (!map && !ScarletRestart.SCANNER.equals(pos)) return false;
		if (!who.getMainHandItem().isEmpty() || !who.getOffhandItem().is(Items.CLOCK)
				|| !who.isAlive() || who.isSpectator() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().getBlockState(pos).is(map?Blocks.CARTOGRAPHY_TABLE:Blocks.POLISHED_BLACKSTONE_BUTTON)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		boolean test=TestingOverrides.unrestricted(p.getUUID());
		long now=p.level().getGameTime();
		var run=RUNS.get(p);
		if (!test && !data.realmMemories().contains(ClockRescue.MEMORY)) hint(p,"Repair the drive at West Mill first.");
		else if (!map) {
			RUNS.put(p,new TowerPursuit(now));
			hint(p,"Ninety seconds. Take the lift up, then stay under cover. The lodge map table is at 2309, 93, 2094.");
		} else if (!test && !data.realmMemories().contains(MEMORY) && (run==null || !run.ready(now)))
			hint(p,"Take the lift up after tracing the intruder at the scanner. Stay in Scarlet Wood for thirty seconds.");
		else {
			RUNS.remove(p);
			if (data.discoverRealmMemory(MEMORY)) PowersPackets.syncTo(p);
			expel(p,now);
		}
		return true;
	}

	private static void expel(ServerPlayer p,long now) {
		var data=PlayerPowers.get(p);
		if (!TestingOverrides.cooldownsDisabled(p.getUUID())) {
			if (data.cooldownReadyAt(REUSE)>now) { hint(p,"The towers need a minute to recharge."); return; }
			data.setCooldown(REUSE,now+1200);
		}
		var centre=Vec3.atCenterOf(MAP);
		int count=0;
		for (var mob:p.level().getEntitiesOfClass(Mob.class,new AABB(MAP).inflate(24),m->m instanceof Enemy && m.isAlive())) {
			if (mob.distanceToSqr(centre)>576 || !PowerProtection.mayForceMove(p,mob)) continue;
			double force=1-Math.clamp(mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE),0,1);
			if (force<=0) continue;
			var away=mob.position().subtract(centre).multiply(1,0,1).normalize();
			mob.push(away.x*1.5*force,.36*force,away.z*1.5*force);
			if (++count==32) break;
		}
		BeaconRescue.sound(p,centre,SoundEvents.BELL_RESONATE,.62F);
		hint(p,"Towers online. Repelled "+count+" nearby hostiles. Use the clock here to pulse again in a minute.");
	}

	private static void hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Four watches · "+text).withColor(0xffbc97));
	}
}
