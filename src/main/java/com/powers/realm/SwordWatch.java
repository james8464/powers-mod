package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The two gatekeepers' recollection belongs only to the visitor ringing the bell. */
public final class SwordWatch {
	public static final String RESCUED="bellwake_sword_watch", COMPLETE="bellwake_last_bell";
	static final BlockPos BELL=new BlockPos(1165,65,-2813), WEST=new BlockPos(1147,64,-2828),
			EAST=new BlockPos(1173,64,-2828), FLOOR=new BlockPos(1160,-11,-3213);
	private static final int FREEZE=60, END=FREEZE+400;
	private static final Map<ServerPlayer,SwordWatch> ACTIVE=new IdentityHashMap<>();
	private static final String LESSON="Crouch with Orange in your offhand and cast Telekinesis as two shots or one fireball approach. "
			+"Dodge before they move again. A willing ally within six blocks can share the pause.";
	private final Shot west,east;
	private int age;

	private SwordWatch(ServerPlayer p) {
		west=new Shot(p,WEST);
		east=new Shot(p,EAST);
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return LESSON;
		if (log.contains(RESCUED)) return "Behind the throne take the east stair at 1172, 65, -3122. Follow the galleries down. Touch the gold sun at 1160, -11, -3213 empty-handed.";
		return "Ring the bell on Sunspire’s south bridge at 1165, 65, -2813 empty-handed. When the fire stops, touch the carved stone in each gateway.";
	}

	public static String liveGuide(ServerPlayer p) {
		var watch=ACTIVE.get(p);
		if (watch==null) return "";
		if (watch.age<FREEZE) return "Face north. Wait for the fireballs to stop.";
		String which=watch.west.out()?"East gate · X 1173":watch.east.out()?"West gate · X 1147":"West and east gates · X 1147 and 1173";
		return which+" · Z -2828 · Touch the carved floor empty-handed · "+((END-watch.age+19)/20)+"s";
	}

	static boolean use(Player player,BlockPos pos) {
		boolean bell=BELL.equals(pos);
		boolean floor=pos.getY()==FLOOR.getY() && Math.abs(pos.getX()-FLOOR.getX())<=1
				&& Math.abs(pos.getZ()-FLOOR.getZ())<=1;
		if ((!bell && !floor && !WEST.equals(pos) && !EAST.equals(pos)) || !player.getMainHandItem().isEmpty()
				|| player.isSpectator() || !player.isAlive() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.level().getBlockState(pos).is(bell?Blocks.BELL:floor?Blocks.GOLD_BLOCK:Blocks.CHISELED_STONE_BRICKS)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!TemporalClocks.worldAdvances(p.level().getServer()) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) {
			cancel(p);
			return true;
		}
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (floor || log.contains(RESCUED)) {
			cancel(p);
			if (floor && (!p.level().getBlockState(FLOOR).is(Blocks.GOLD_BLOCK) || !OrangeInquiry.allowed(p,FLOOR))) return true;
			if (floor && log.contains(RESCUED) && data.discoverRealmMemory(COMPLETE)) {
				sound(p,p.position(),SoundEvents.BELL_BLOCK,.65F);
				p.sendSystemMessage(Component.literal("Both gatekeepers lived to speak here. The record says the world stopped. They heard a bell between two beats.").withColor(0xFFCE72));
				p.sendSystemMessage(Component.literal("Last Bell · "+LESSON));
			} else hint(p,guide(log));
			return true;
		}
		if (!valid(p)) {
			cancel(p);
			return true;
		}
		var watch=ACTIVE.get(p);
		if (watch==null && bell) {
			ACTIVE.put(p,new SwordWatch(p));
			sound(p,Vec3.atCenterOf(BELL),SoundEvents.BELL_BLOCK,.82F);
		} else if (watch!=null && !bell && watch.age>=FREEZE) {
			Shot shot=WEST.equals(pos)?watch.west:watch.east;
			if (!shot.out()) {
				shot.remove(p);
				sound(p,Vec3.atCenterOf(pos),SoundEvents.FIRE_EXTINGUISH,1.2F);
			}
			if (watch.east.out() && watch.west.out()) {
				ACTIVE.remove(p);
				data.discoverRealmMemory(RESCUED);
				p.sendSystemMessage(Component.literal("Both gates stand. "+guide(data.realmMemories())).withColor(0xFFCE72));
				return true;
			}
		}
		hint(p,ACTIVE.containsKey(p)?liveGuide(p):guide(log));
		return true;
	}

	private static boolean valid(ServerPlayer p) {
		var pos=p.blockPosition();
		var level=p.level();
		return !p.hasDisconnected() && !p.isRemoved() && p.isAlive() && !p.isSpectator()
				&& RealmAtlas.of(level)==RealmAtlas.BETWEEN && TemporalClocks.worldAdvances(level.getServer())
				&& pos.getX()>=1139 && pos.getX()<=1181 && pos.getZ()>=-2835 && pos.getZ()<=-2800
				&& pos.getY()>=64 && pos.getY()<=70
				&& LoadedChunks.contains(level,BELL) && LoadedChunks.contains(level,WEST) && LoadedChunks.contains(level,EAST)
				&& level.getBlockState(BELL).is(Blocks.BELL) && level.getBlockState(BELL.below()).is(Blocks.GOLD_BLOCK)
				&& level.getBlockState(WEST).is(Blocks.CHISELED_STONE_BRICKS) && level.getBlockState(EAST).is(Blocks.CHISELED_STONE_BRICKS)
				&& PowerProtection.mayRitual(p,level,pos) && OrangeInquiry.allowed(p,BELL)
				&& OrangeInquiry.siteAllowed(p,WEST) && OrangeInquiry.siteAllowed(p,EAST);
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		ACTIVE.entrySet().removeIf(entry -> {
			var p=entry.getKey();
			var watch=entry.getValue();
			if (p.level().getServer()!=server) return false;
			if (!valid(p) || ++watch.age>=END) {
				watch.dismiss(p);
				if (watch.age>=END) hint(p,"The fire falls. Ring the bridge bell to try again.");
				return true;
			}
			watch.west.move(p,watch.age);
			watch.east.move(p,watch.age);
			if (watch.age==FREEZE) sound(p,p.position(),SoundEvents.BELL_BLOCK,1.45F);
			if (watch.age>=FREEZE && watch.age%20==0) hint(p,liveGuide(p));
			return false;
		});
	}

	private static final class Shot {
		private final BlockPos gate;
		private int id;
		Shot(ServerPlayer p,BlockPos gate) {
			this.gate=gate;
			id=p.level().getNextEntityId();
			var v=position(0);
			p.connection.send(new ClientboundAddEntityPacket(id,UUID.randomUUID(),v.x,v.y,v.z,0,0,EntityTypes.FIREBALL,0,Vec3.ZERO,0));
		}
		private Vec3 position(double t) {
			double offset=gate.getX()-1160;
			return new Vec3(1160.5+offset*(.17+.83*t),85-17*t*t,-2818.5-6*t*t*t);
		}
		void move(ServerPlayer p,int age) {
			if (out() || age%2!=0 || age>FREEZE && age%10!=0) return;
			boolean still=age>=FREEZE;
			var v=position(Math.min(1,age/(double)FREEZE));
			if (age<=FREEZE) p.connection.send(new ClientboundEntityPositionSyncPacket(id,PositionPath.of(v),0,0,0,true));
			p.connection.send(new ClientboundLevelParticlesPacket(still?ParticleTypes.WAX_ON:ParticleTypes.SMOKE,false,false,
					v.x,v.y+.5,v.z,.38F,.35F,.38F,.01F,3));
			if (still) p.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.WAX_ON,false,false,
					gate.getX()+.5,65.12,gate.getZ()+.5,.27F,.07F,.27F,.02F,5));
		}
		boolean out() { return id==0; }
		void remove(ServerPlayer p) {
			if (!out() && !p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(id));
			id=0;
		}
	}

	private static void hint(ServerPlayer p,String text) { p.sendSystemMessage(Component.literal(text).withColor(0xFFCE72),true); }

	private static void sound(ServerPlayer p,Vec3 v,SoundEvent event,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event),
				SoundSource.BLOCKS,v.x,v.y,v.z,.8F,pitch,p.getRandom().nextLong()));
	}

	private void dismiss(ServerPlayer p) {
		west.remove(p);
		east.remove(p);
	}

	private static void cancel(ServerPlayer p) {
		var watch=ACTIVE.remove(p);
		if (watch!=null) watch.dismiss(p);
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e -> {
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().dismiss(e.getKey());
			return true;
		});
	}
}
