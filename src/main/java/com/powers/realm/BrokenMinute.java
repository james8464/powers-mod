package com.powers.realm;

import com.powers.StillMirrorBlock;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.FractureRoad;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.WeakHashMap;

/** A private wave follows the path. Nobody else loses their floor when time catches up. */
final class BrokenMinute {
	private static final Map<ServerPlayer,BrokenMinute> RUNS=new WeakHashMap<>();
	private static final DustParticleOptions BLUE=new DustParticleOptions(0x319CFF,1.45F);
	private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> WORLD=
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
					com.powers.PowersMod.id("middleworld"));
	private int age;
	private double lastZ=2940.5;
	private boolean cleared;

	private BrokenMinute() {}

	static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server->{
			var world=server.getLevel(WORLD);
			if (world!=null) for (var p:world.players()) {
				if (p.getY()<156 && inside(p.blockPosition())) p.resetFallDistance();
			}
			if (!RUNS.isEmpty() && TemporalClocks.worldAdvances(server))
				RUNS.entrySet().removeIf(e->e.getKey().level().getServer()==server && e.getValue().tick(e.getKey()));
		});
	}

	private static boolean inside(BlockPos pos) {
		return Math.abs(pos.getX()+3200)<=60 && Math.abs(pos.getZ()-2880)<=84 && pos.getY()>=64;
	}

	static BrokenMinute begin(ServerPlayer p) {
		var run=new BrokenMinute();
		RUNS.put(p,run);
		BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.58F);
		return run;
	}

	static boolean intact(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		if (path==RosePassage.Path.BREAK)
			return SnowReturn.STEP.equals(pos) && SnowReturn.stair(p) && p.getOffhandItem().is(Items.CLOCK)
					&& SummitTable.knows(p);
		var state=p.level().getBlockState(pos);
		if (path==RosePassage.Path.RETRACE) return inside(pos) && pos.getY()==64 && state.getBlock() instanceof StillMirrorBlock;
		return FractureRoad.END.equals(pos) && state.is(Blocks.CHISELED_QUARTZ_BLOCK)
				|| FractureRoad.START.equals(pos) && state.is(Blocks.LODESTONE) && p.isShiftKeyDown();
	}

	static boolean touch(Player player,BlockPos pos) {
		if (!inside(pos) || !player.getMainHandItem().isEmpty() || player.isSpectator()
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)) return false;
		var state=player.level().getBlockState(pos);
		boolean retry=pos.getY()==64 && state.getBlock() instanceof StillMirrorBlock;
		boolean start=FractureRoad.START.equals(pos) && state.is(Blocks.LODESTONE);
		if (!start && !retry && !(FractureRoad.END.equals(pos) && state.is(Blocks.CHISELED_QUARTZ_BLOCK))) return false;
		if (player instanceof ServerPlayer p) {
			if (start && !p.isShiftKeyDown()) {
				if (SummitTable.knows(p) && TideKeeper.ready(p,pos)) begin(p);
				else RosePassage.hint(p,"Crouch at this lodestone to return to Rose Landing.");
			} else RosePassage.start(p,pos,retry?RosePassage.Path.RETRACE:RosePassage.Path.MEND);
		}
		return true;
	}

	static void finish(ServerPlayer p,BlockPos source) {
		var run=RUNS.remove(p);
		if (run!=null && run.cleared && FractureRoad.END.equals(source)
				&& PlayerPowers.get(p).discoverRealmMemory(SnowReturn.KEY))
			RosePassage.hint(p,"Second Breath · Crouch-use Blue on an injured ally. Without teams, both crouch.");
	}

	boolean tick(ServerPlayer p) {
		if (!p.isAlive() || p.hasDisconnected() || p.isRemoved() || p.isSpectator()
				|| RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN || !inside(p.blockPosition())
				|| p.getAbilities().flying || p.isFallFlying() || p.isPassenger()) return true;
		if (cleared) return p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(FractureRoad.END))>64;
		if (p.getY()<130) {
			RosePassage.hint(p,"Touch the mirror below with an empty hand to return to the hill.");
			return true;
		}
		if (++age%4!=0) return false;
		if (Math.abs(lastZ-p.getZ())>8 || Math.abs(p.getX()+3199.5)>17) {
			RosePassage.hint(p,"The thread broke. Return to the grove to start again.");
			return true;
		}
		lastZ=p.getZ();
		double z=2949-age*.15;
		if (p.getZ()>=z || age>=920) {
			BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.64F);
			RosePassage.hint(p,"The seam closed. The white centre still leads home. Restart at the grove for Second Breath.");
			return true;
		}
		if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(FractureRoad.END))<36 && p.onGround()) {
			cleared=true;
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.6F);
			RosePassage.hint(p,"Touch the carved quartz to escape.");
			return false;
		}
		if (z-p.getZ()>27) return false;
		double y=FractureRoad.floor((int)Math.floor(z)-2880)+1.5;
		for (int s=-1;s<=1;s+=2) {
			double x=-3199.5+(z<2850 && z>2832?1.6*Math.sin((2850-z)*Math.PI/18):0)+s*(1.8+Math.sin(age*.09)*.75);
			p.level().sendParticles(p,BLUE,true,false,x,y,z,9,.21,.48,.19,.01);
			p.level().sendParticles(p,BLUE,true,false,x,y+1.25,z,4,.17,.16,.15,.01);
		}
		if (age%40==0) BeaconRescue.sound(p,new net.minecraft.world.phys.Vec3(p.getX(),y,z),SoundEvents.WARDEN_HEARTBEAT,1.4F);
		return false;
	}
}
