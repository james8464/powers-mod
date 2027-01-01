package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.abilities.ProjectileControl;
import com.powers.realm.worldgen.ExchangeRoad;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.ScarletWood;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;

import com.powers.protection.PowerProtection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import java.util.Map;
import java.util.WeakHashMap;

/** The four watches share one capacitor. A quiet district does no per-tick work. */
public final class ScarletScreen {
	static final String MEMORY="scarlet_exchange";
	private static final Map<ServerLevel,ScarletScreen> ACTIVE=new WeakHashMap<>();
	private final long start;
	private int left=12;

	private ScarletScreen(long start) { this.start=start; }

	private static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Rose Exchange · "+text).withColor(0xffbf98));
	}

	static boolean touch(Player who,BlockPos pos) {
		if (!ExchangeRoad.DIAL.equals(pos) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| !who.isAlive() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) tune(p);
		return true;
	}

	private static void tune(ServerPlayer p) {
		var level=p.level();
		var data=PlayerPowers.get(p);
		var now=level.getGameTime();
		var live=ACTIVE.get(level);
		if (live!=null && live.online(now)) {
			say(p,live.left+" interceptions left. "+((live.start+2419-now)/20)+" seconds on the coil.");
			return;
		}
		if (!TestingOverrides.unrestricted(p.getUUID())) {
			var log=data.realmMemories();
			if (!log.contains(WatchSignal.MEMORY) || !log.contains(ScarletRestart.ONLINE)) {
				say(p,"Link the four watches and restart the Red Sun below the lodge."); return;
			}
			if (!log.contains(ScarletRestart.ECHO)) {
				say(p,"The watches can’t tell a prisoner from a captor. Read the visor in the Hush first."); return;
			}
		}
		if (live!=null && now<live.start+3600 && !TestingOverrides.cooldownsDisabled(p.getUUID())) {
			say(p,"Cooling for "+((live.start+3619-now)/20)+" more seconds."); return;
		}
		if (!p.getOffhandItem().is(Items.REDSTONE) && !TestingOverrides.unrestricted(p.getUUID())) {
			say(p,"Hold redstone dust in your other hand to tune the four watches."); return;
		}
		ACTIVE.put(level,new ScarletScreen(now));
		if (data.discoverRealmMemory(MEMORY)) {
			PowersPackets.syncTo(p);
			say(p,"An old log matches the pulse. Before he built the sun, the apprentice heard that same voice in chains beneath the sea. Take a spyglass to Glass Keep, up the orchard steps northeast of the lift.");
		}
		for (var q:level.players()) if (ScarletAlarm.covered(q)) {
			BeaconRescue.sound(q,q.position(),SoundEvents.BELL_RESONATE,.86F);
			say(q,"Twelve shared charges for two minutes. "+(PlayerPowers.get(q).realmMemories().contains(ScarletAlarm.MEMORY)?"Market and core linked.":"Stay above ground."));
		}
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK,ExchangeRoad.DIAL.getX()+.5,ExchangeRoad.DIAL.getY()+1.2,ExchangeRoad.DIAL.getZ()+.5,24,1,.3,1,.04);
	}


	/** Inclusive surface coverage of the four watches, in Middle World coordinates. */
	public static boolean inside(BlockPos pos) {
		long x=pos.getX()-ScarletWood.CENTRE.getX(),z=pos.getZ()-ScarletWood.CENTRE.getZ();
		return pos.getY()>=78 && pos.getY()<=166 && x*x+z*z<=144*144;
	}

	private boolean online(long now) { return left>0 && now<start+2400; }

	/** A repaired drive can spend the same fuse as a projectile on a direct monster strike. */
	public static boolean repel(ServerPlayer p,DamageSource hit) {
		if (ACTIVE.isEmpty() || !ScarletAlarm.core(p.blockPosition()) || !hit.is(DamageTypes.MOB_ATTACK)
				|| !(hit.getDirectEntity() instanceof Mob mob) || !(mob instanceof Enemy) || hit.getEntity()!=mob
				|| mob.level()!=p.level() || !mob.isAlive() || mob.distanceToSqr(p)>25) return false;
		var screen=ACTIVE.get(p.level());
		if (screen==null || !screen.online(p.level().getGameTime()) || !p.isAlive() || p.isSpectator()
				|| !PlayerPowers.get(p).realmMemories().contains(ClockRescue.MEMORY)
				|| !MagicUseGate.ongoingAllowed(p) || !OrangeInquiry.siteAllowed(p,p.blockPosition())
				|| !PowerProtection.mayForceMove(p,mob)) return false;
		var direction=mob.position().subtract(p.position()).multiply(1,0,1).normalize();
		mob.push(direction.x*.68,.17,direction.z*.68);
		screen.spend(p);
		return true;
	}

	/** Resolve only direct impacts. The shooter's identity is checked after any player deflection. */
	public static boolean intercept(Projectile shot,EntityHitResult contact) {
		if (!(contact.getEntity() instanceof ServerPlayer p) || ACTIVE.isEmpty()) return false;
		var level=p.level();
		var screen=ACTIVE.get(level);
		if (screen==null || !screen.online(level.getGameTime()) || shot.level()!=level || !ScarletAlarm.covered(p)
				|| !p.isAlive() || p.isSpectator() || !(shot.getOwner() instanceof Enemy)
				|| !ProjectileControl.available(shot) || !MagicUseGate.ongoingAllowed(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return false;
		var at=contact.getLocation();
		shot.discard();
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK,at.x,at.y,at.z,10,.2,.2,.2,.04);
		screen.spend(p);
		return true;
	}

	private void spend(ServerPlayer p) {
		left--;
		BeaconRescue.sound(p,p.position(),SoundEvents.SHIELD_BLOCK.value(),.65F+left*.05F);
		if (left==0) {
			for (var q:p.level().players()) if (ScarletAlarm.covered(q)) say(q,"The last fuse went. Take cover.");
		} else p.sendSystemMessage(Component.literal("Watch charges · "+left),true);
	}
}
