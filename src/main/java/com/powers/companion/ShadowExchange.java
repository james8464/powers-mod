package com.powers.companion;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.rites.EarthRites;
import com.powers.power.state.EntityFreezeController;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.protection.PowerProtection;
import com.powers.spell.SpellFieldManager;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.regex.Pattern;

/** Both bodies have to fit at the other end. Never search for a nearby substitute. */
final class ShadowExchange {
	static final String KEY="powers:shadow_exchange";
	static final int COST=160, RECOVERY=100;
	private static final Pattern ORDER=Pattern.compile(
			"(?:(?:let's |let us )?(?:swap|switch|trade|exchange) (?:places|positions|spots)(?: with me)?"
			+"|(?:swap|switch) (?:with me|me with you))");
	private ShadowExchange() {}

	static boolean matches(String order) {
		return ORDER.matcher(order).matches();
	}

	static void perform(ServerPlayer owner,ShadowCompanionEntity body,ShadowOrders chain) {
		if (!ShadowSenses.bound(owner,body) || !body.revealed()) {
			chain.fail(owner,"Give me a body first. Let them see me.");
			return;
		}
		var data=PlayerPowers.get(owner);
		var id=owner.getUUID();
		var level=owner.level();
		if (!PrivateCompanionManager.eligible(owner) || !free(owner) || !free(body)
				|| owner.getCamera()!=owner || ShadowSight.active(owner) || data.mindBody()!=null
				|| TravelChunkLoader.busy(id) || !MagicUseGate.passes(owner,false)
				|| ShadowMagicState.blockedNow(owner,body) || EarthRites.silenced(owner)) {
			chain.fail(owner,"Something has us bound. I can’t pull us through.");
			return;
		}
		long now=level.getGameTime();
		boolean skipRecovery=TestingOverrides.cooldownsDisabled(id), unlimited=TestingOverrides.energyDisabled(id);
		if (!skipRecovery && now<data.cooldownReadyAt(KEY)) {
			chain.fail(owner,"Give me "+((data.cooldownReadyAt(KEY)-now+19)/20)+" more seconds.");
			return;
		}
		if (!unlimited && body.energy()<COST) {
			chain.fail(owner,"I need "+COST+" energy to take your place.");
			return;
		}
		var start=owner.position();
		var end=body.position();
		if (owner.distanceToSqr(body)>100 || start.distanceToSqr(end)<1
				|| !LoadedChunks.insideWorld(level,owner.getBoundingBox().minmax(body.getBoundingBox()))
				|| !owner.hasLineOfSight(body)) {
			chain.fail(owner,"Keep me in sight, between one and ten blocks away.");
			return;
		}
		if (!fits(level,owner,body) || !fits(level,body,owner)
				|| PowerProtection.isSafeZone(level,start)
				|| SpellFieldManager.blocksTravel(body,level,start)
				|| !PowerProtection.mayPortal(body,level,owner.blockPosition())
				|| !PowerProtection.mayForceMove(owner,body)
				|| !ShadowSenses.bound(owner,body) || owner.level()!=level
				|| !start.equals(owner.position()) || !end.equals(body.position())) {
			chain.fail(owner,"One of those places won’t hold us. Find clear ground.");
			return;
		}
		if (!move(owner,level,end)) {
			chain.fail(owner,"The crossing refused you.");
			return;
		}
		if (!owner.position().equals(end) || !PrivateCompanionManager.travelBody(body,level,start)) {
			move(owner,level,start);
			chain.fail(owner,"My grip slipped.");
			return;
		}
		body.getNavigation().stop();
		body.resetFallDistance();
		owner.setDeltaMovement(Vec3.ZERO);
		owner.syncVelocity=true;
		owner.resetFallDistance();
		if (!unlimited) body.setEnergy(body.energy()-COST);
		if (!skipRecovery) data.setCooldown(KEY,now+RECOVERY);
		ShadowStatusSync.active(owner,body);
		// Leave one quiet, low trace at each footprint. Pitch follows the owner.
		trace(level,start,.73f);
		trace(level,end,1.18f);
		ShadowCompanionMessaging.replyPrivate(owner,"Let them strike me instead.");
	}

	private static void trace(ServerLevel level,Vec3 feet,float pitch) {
		level.sendParticles(ParticleTypes.SQUID_INK,feet.x,feet.y+.4,feet.z,9,.18,.24,.18,.02);
		PowerFx.sound(level,feet,SoundEvents.ENDERMAN_TELEPORT,.48f,pitch);
	}

	private static boolean free(LivingEntity actor) {
		return !actor.isSpectator() && !actor.isPassenger() && !actor.isVehicle()
				&& !actor.isSleeping() && !EntityFreezeController.isFrozen(actor);
	}

	private static boolean fits(ServerLevel level,LivingEntity actor,LivingEntity other) {
		var box=actor.getBoundingBox().move(other.position().subtract(actor.position()));
		return LoadedChunks.insideWorld(level,box)
				&& SafeDestinationResolver.validate(actor,level,other.position(),TravelKind.COMPANION).allowed()
				&& level.getEntities(actor,box,e->e!=other && e instanceof LivingEntity
						&& e.isAlive() && !e.isSpectator()).isEmpty();
	}

	private static boolean move(ServerPlayer owner,ServerLevel level,Vec3 spot) {
		return owner.teleportTo(level,spot.x,spot.y,spot.z,Set.of(),owner.getYRot(),owner.getXRot(),false);
	}
}
