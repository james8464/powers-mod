package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.StillMirrorBlock;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillSea;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

/** The jumper alone sees the sea answer. No entity is created, tracked or targeted on the server. */
public final class StillSeaTrial {
	public static final String COMPLETE="bellwake_still_sea_trial";
	private static final Vec3 LANDING=Vec3.atBottomCenterOf(StillSea.RETURN_STONE.south(8).above());
	private static final Map<ServerPlayer,StillSeaTrial> ACTIVE=new IdentityHashMap<>();
	private static final int HOLD=60, LIMIT=400;
	private final int id;
	private final UUID uuid=UUID.randomUUID();
	private final Vec3 direction;
	private final float yaw;
	private Vec3 feet, anchor;
	private int age, still;
	private boolean visible;

	StillSeaTrial(int id,float facing) {
		this.id=id;
		yaw=facing+180;
		double radians=Math.toRadians(facing);
		direction=new Vec3(-Math.sin(radians),0,Math.cos(radians));
	}

	/** Only called after the high dive has actually delivered its passenger. */
	public static void begin(ServerPlayer player) {
		if (ACTIVE.containsKey(player) || player.hasDisconnected() || !player.isAlive() || player.isRemoved()
				|| player.isSpectator() || player.position().distanceToSqr(LANDING)>2.01
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| PlayerPowers.get(player).realmMemories().contains(COMPLETE)
				|| !TemporalClocks.worldAdvances(player.level().getServer()) || !allowed(player)) return;
		var trial=new StillSeaTrial(player.level().getNextEntityId(),player.getYRot());
		ACTIVE.put(player,trial);
		trial.show(player,trial.approach(player.position()));
		sound(player,trial.feet,SoundEvents.WARDEN_HEARTBEAT,.78F);
		player.sendSystemMessage(Component.literal("Still Sea · It waits for you to draw first. Stand still with an empty main hand for three seconds.").withColor(0xB5E9FA));
	}

	private static boolean allowed(ServerPlayer player) {
		var floor=BlockPos.containing(player.getX(),StillSea.PLANE-1,player.getZ());
		return LoadedChunks.contains(player.level(),floor)
				&& player.level().getBlockState(floor).is(StillMirrorBlock.surface().getBlock())
				&& OrangeInquiry.allowed(player,floor);
	}

	// Compare against the start of the hold so small movements cannot accumulate into a walk.
	enum Result { WAITING, PASSED, EXPIRED, LEFT }

	Result advance(Vec3 position,boolean ready) {
		if (position.distanceToSqr(LANDING)>36) return Result.LEFT;
		age++;
		if (!ready || Math.abs(position.y-StillSea.PLANE)>.04) {
			anchor=null;
			still=0;
		} else if (anchor==null || anchor.distanceToSqr(position)>.08*.08) {
			anchor=position;
			still=1;
		} else if (++still>=HOLD) return Result.PASSED;
		return age>=LIMIT ? Result.EXPIRED : Result.WAITING;
	}

	Vec3 approach(Vec3 player) {
		double t=Math.min(1,age/(double)HOLD);
		return new Vec3(player.x,StillSea.PLANE,player.z).add(direction.scale(12-10*t*t*(3-2*t)));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var trial=entry.getValue();
			if (p.hasDisconnected() || p.isRemoved() || !p.isAlive() || p.isSpectator()
					|| server.getPlayerList().getPlayer(p.getUUID())!=p || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN
					|| !TemporalClocks.worldAdvances(server) || !MagicUseGate.ongoingAllowed(p)
					|| MindSessionManager.blocksOrdinaryMagic(p.getUUID())) {
				it.remove();
				trial.hide(p);
				continue;
			}
			var result=trial.advance(p.position(),p.getMainHandItem().isEmpty() && !p.getAbilities().flying
					&& !p.isPassenger() && !p.isVehicle() && !p.isFallFlying());
			if (result!=Result.LEFT && (trial.age%20==0 || result==Result.PASSED) && !allowed(p)) result=Result.LEFT;
			if (result==Result.WAITING) trial.follow(p);
			else {
				it.remove();
				trial.hide(p);
				if (result==Result.LEFT) continue;
				trial.scatter(p);
				if (result==Result.PASSED) reward(p);
				else p.sendSystemMessage(Component.literal("The reflection scatters. Dive from Indigo Tower to try again."),true);
			}
		}
	}

	private void follow(ServerPlayer p) {
		// Two brief interruptions of the same silhouette just before it dissolves.
		if (age==374 || age==391) {
			hide(p);
			scatter(p);
		} else if (age==378 || age==394) show(p,approach(p.position()));
		else if (visible && age%3==0) {
			var next=approach(p.position());
			if (feet.distanceToSqr(next)<.0001) return;
			feet=next;
			p.connection.send(new ClientboundEntityPositionSyncPacket(id,PositionPath.of(feet),yaw,0,yaw,true));
			if (age==36) sound(p,feet,SoundEvents.WARDEN_HEARTBEAT,1.06F);
		}
	}

	private void show(ServerPlayer p,Vec3 pos) {
		visible=true;
		feet=pos;
		p.connection.send(new ClientboundAddEntityPacket(id,uuid,pos.x,pos.y,pos.z,0,yaw,
				PowersEntities.DARKNESS_CREATURE,0,Vec3.ZERO,yaw));
	}

	private void hide(ServerPlayer p) {
		if (visible && !p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(id));
		visible=false;
	}

	private void scatter(ServerPlayer p) {
		p.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.SMOKE,true,false,
				feet.x,feet.y+.85,feet.z,.28F,.56F,.28F,.025F,14));
	}

	private static void reward(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!data.discoverRealmMemory(COMPLETE)) return;
		data.regenerateEnergy(20);
		PowersPackets.syncTo(p);
		sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,1.2F);
		p.sendSystemMessage(Component.literal("Still Sea · The shape opened its hand when you did. A drawn blade would have given it yours. "
				+"The pale beam north leads to the foot. Gold in the east leads to the loft. Brush the southern stone at 8, 64, 966 to hear a witness.\n"
				+SecondColour.guide(data.realmMemories())).withColor(0xB5E9FA));
	}

	private static void sound(ServerPlayer p,Vec3 pos,SoundEvent event,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event),
				SoundSource.AMBIENT,pos.x,pos.y,pos.z,.74F,pitch,p.getRandom().nextLong()));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(entry -> {
			if (entry.getKey().level().getServer()!=server) return false;
			entry.getValue().hide(entry.getKey());
			return true;
		});
	}
}
