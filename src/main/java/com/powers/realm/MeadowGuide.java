package com.powers.realm;

import com.powers.mind.MindSessionManager;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.BeyondMeadow;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;

import static com.powers.realm.worldgen.BeyondMeadow.FOOT;
import static com.powers.realm.worldgen.BeyondMeadow.LANDING;
import static com.powers.realm.worldgen.BeyondMeadow.LAPIS;

/** A little colour left in the field. Each visitor sees one allay on their own connection. */
public final class MeadowGuide {
	private static final Map<ServerPlayer,MeadowGuide> ACTIVE=new IdentityHashMap<>();
	private static final double START=LAPIS.getZ()+.5, LIGHT=LANDING.getZ()+.5, ICE=FOOT.getZ()+.5;
	private static final int CYAN=0x7DEBFF;
	private final int id;
	private Vec3 point;
	private int age, waiting, lantern, goodbye;

	private MeadowGuide(ServerPlayer p,Vec3 from) {
		point=from;
		id=p.level().getNextEntityId();
		float yaw=face(p);
		p.connection.send(new ClientboundAddEntityPacket(id,UUID.randomUUID(),from.x,from.y,from.z,
				0,yaw,EntityTypes.ALLAY,0,Vec3.ZERO,yaw));
		sound(p,SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM,.93F);
	}

	/** HarbourOrders dispatches main-hand interactions on both sides. */
	static boolean use(Player player,BlockPos pos) {
		if (!LAPIS.equals(pos) || !player.getMainHandItem().isEmpty() || !player.isAlive() || player.isSpectator()
				|| !player.isWithinBlockInteractionRange(pos,0) || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.level().getBlockState(pos).is(Blocks.LAPIS_BLOCK)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (p.isShiftKeyDown()) {
			var old=ACTIVE.remove(p);
			if (old!=null) old.hide(p);
			return true;
		}
		if (ACTIVE.containsKey(p) || !ready(p) || !OrangeInquiry.allowed(p,pos)) return true;
		var from=flight(START,0,0,0);
		if (clearance(p,from)) ACTIVE.put(p,new MeadowGuide(p,from));
		return true;
	}

	private static boolean ready(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isSpectator() && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN
				&& TemporalClocks.worldAdvances(p.level().getServer()) && MagicUseGate.ongoingAllowed(p)
				&& !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	private static boolean clearance(ServerPlayer p,Vec3 next) {
		var l=p.level();
		var tile=BlockPos.containing(next);
		return LoadedChunks.contains(l,tile) && l.getWorldBorder().isWithinBounds(tile)
				&& l.getBlockState(tile).isAir() && l.getBlockState(BlockPos.containing(next.add(0,.59,0))).isAir()
				&& !PowerProtection.isSafeZone(l,next) && !PowerProtection.isSafeZone(l,p.position())
				&& PowerProtection.mayRitual(p,l,tile) && PowerProtection.mayRitual(p,l,p.blockPosition());
	}

	private static boolean marker(ServerPlayer p,BlockPos pos,Block block) {
		var l=p.level();
		return LoadedChunks.contains(l,pos) && l.getBlockState(pos).is(block) && OrangeInquiry.siteAllowed(p,pos);
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var guide=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())==p && ready(p) && guide.step(p)) continue;
			it.remove();
			guide.hide(p);
		}
	}

	// Glide over the half steps instead of snapping to their tops. At the lamp she dips to
	// collect a fleck of colour, then carries it to the ice and releases it above her head.
	static Vec3 flight(double z,int age,int lantern,int goodbye) {
		int tile=(int)Math.floor(z-.5);
		double ground=BeyondMeadow.walkHeight(tile);
		ground+=(BeyondMeadow.walkHeight(tile+1)-ground)*(z-tile-.5);
		double rise=Math.min(1,age/14.);
		double wave=Math.sin((z-LIGHT)*.26)*Math.min(1,Math.min(z-START,ICE-z)/3.);
		double dip=lantern>0 && lantern<20 ? .88*Math.sin(lantern*Math.PI/20) : 0;
		return new Vec3(LANDING.getX()+.5+.70*wave,ground+.12+rise*(1.22+.12*Math.sin(age*.14))-dip+goodbye*.045,z);
	}

	private boolean step(ServerPlayer p) {
		double distance=p.position().distanceToSqr(point);
		if (++age>4800 || distance>24*24) return false;
		if ((age&1)!=0) return true;
		double z=point.z;
		// Wait for a walker who stopped to look around. A sprinter can overtake the guide.
		if (goodbye==0 && (z==ICE || p.getZ()<=z) && distance>(waiting>0 || z==ICE ? 25 : 49)) {
			waiting+=2;
			if (waiting>=1800) return false;
			if (waiting>2 && waiting%4!=0) return true;
		} else waiting=0;
		if (age>14 && waiting==0) {
			if (z==LIGHT && lantern<20) {
				if (lantern==0 && !marker(p,LANDING,Blocks.SEA_LANTERN)) return false;
				lantern+=2;
			} else if (z==ICE) {
				if (goodbye==0 && !marker(p,FOOT,Blocks.PACKED_ICE)) return false;
				goodbye+=2;
			} else {
				double speed=Math.clamp(.52+(p.getZ()+2-z)*.12,.1,.9);
				z=Math.min(lantern==0?LIGHT:ICE,z+speed);
			}
		}
		var next=flight(z,age,lantern,goodbye);
		if (!clearance(p,next)) return false;
		boolean glance=waiting>0 || age<=14 || z==LIGHT || z==ICE && goodbye<14;
		float yaw=glance ? face(p) : (float)Math.toDegrees(Math.atan2(point.x-next.x,next.z-point.z));
		point=next;
		p.connection.send(new ClientboundEntityPositionSyncPacket(id,PositionPath.of(next),yaw,goodbye>0?-28:0,yaw,false));
		if (waiting==100) sound(p,SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM,1.13F);
		if (waiting>0) return true;
		if (lantern==10) {
			spark(p,Vec3.atBottomCenterOf(LANDING.above()),point.add(0,1.24,0));
			sound(p,SoundEvents.AMETHYST_BLOCK_CHIME,.94F);
			line(p,"You should have seen this field when it was blue.");
		} else if (goodbye==2) {
			line(p,"Up the snow steps. Someone’s waiting for you at the table.");
			sound(p,SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM,1.22F);
		} else if (goodbye==26) {
			spark(p,point,point.add(0,1.2,1.6));
			sound(p,SoundEvents.ALLAY_ITEM_GIVEN,1.12F);
			return false;
		}
		return true;
	}

	private float face(ServerPlayer p) {
		return (float)Math.toDegrees(Math.atan2(point.x-p.getX(),p.getZ()-point.z));
	}

	private static void line(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("“"+text+"”").withColor(CYAN));
	}

	private static void spark(ServerPlayer p,Vec3 from,Vec3 to) {
		p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(to,CYAN,16),false,false,
				from.x,from.y,from.z,.11F,.06F,.11F,0,5));
	}

	private void sound(ServerPlayer p,SoundEvent sound,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.NEUTRAL,point.x,point.y,point.z,.7F,pitch,p.getRandom().nextLong()));
	}

	private void hide(ServerPlayer p) {
		if (!p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(id));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().hide(e.getKey());
			return true;
		});
	}
}
