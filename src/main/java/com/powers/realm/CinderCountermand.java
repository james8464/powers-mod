package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A personal memory below Sunspire. Neither the stolen fuse nor the soldiers exist in the shared world. */
public final class CinderCountermand {
	public static final String COMPLETE="bellwake_cinder_countermand";
	public static final BlockPos ENTRY=new BlockPos(1160,24,-3074), DECOY=new BlockPos(1160,36,-3125);
	static final BlockPos GUARD=new BlockPos(1160,25,-3101);
	// The dais rises one block from the audience floor.
	static final BlockPos THRONE=new BlockPos(1160,38,-3130);
	private static final Vec3 ASSISTANT=Vec3.atBottomCenterOf(GUARD);
	private static final Vec3 FUSE=Vec3.atCenterOf(DECOY).add(0,.64,0);
	private static final int ORDER=40, PROOF=30;
	private final int limit;
	private static final Map<ServerPlayer,CinderCountermand> ACTIVE=new IdentityHashMap<>();
	private int age,held,guard,vessel;

	private CinderCountermand(int seconds) { limit=seconds*20; }

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "Sunspire · The stolen Orange was a bomb. The flour queue was still there at sunrise.";
		return "Sunspire · Take the east stair at 1170, 65, -2993. Wear full gold armour and use an empty main hand on the "
				+"bridge lodestone at "+ENTRY.toShortString()+". You have "+LensLesson.seconds(log)+" seconds. Brush the note block at "+DECOY.toShortString()
				+" or crouch beside the assistant at "+GUARD.toShortString()+" holding the Orange Crystal in your main hand for 1.5 seconds.";
	}

	public static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		boolean entry=ENTRY.equals(pos);
		if ((!entry && !DECOY.equals(pos)) || hand!=InteractionHand.MAIN_HAND || !player.isAlive() || player.isSpectator()
				|| entry && !player.getMainHandItem().isEmpty() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.level().getBlockState(pos).is(entry?Blocks.LODESTONE:Blocks.NOTE_BLOCK)) return false;
		// Capture the note block on both sides. An accidental click must not tune it or cast a held crystal.
		if (!(player instanceof ServerPlayer p)) return true;
		var event=ACTIVE.get(p);
		if (!permitted(p) || !valid(p)) {
			if (event!=null) {
				ACTIVE.remove(p);
				event.dismiss(p);
			}
			hint(p,"The echo is out of reach.");
		} else if (PlayerPowers.get(p).realmMemories().contains(COMPLETE)) {
			if (!entry && p.getMainHandItem().isEmpty()) StolenFace.start(p);
			else hint(p,"The market is safe. Touch the cold note block with an empty hand to question the watch.");
		} else if (entry) {
			if (event!=null) event.countdown(p);
			else if (!disguised(p)) hint(p,"The guard checks every piece. Wear a full suit of gold armour.");
			else {
				int seconds=LensLesson.seconds(PlayerPowers.get(p).realmMemories());
				ACTIVE.put(p,new CinderCountermand(seconds));
				line(p,"The guard salutes your gold. Cross the bridge north. A fuse is burning. "+seconds+" seconds.");
				sound(p,SoundEvents.IRON_TRAPDOOR_CLOSE,.75F);
			}
		} else if (event==null) hint(p,"Start at the bridge lodestone in gold armour.");
		else if (event.age<ORDER) hint(p,"Listen for the order.");
		else if (!p.getMainHandItem().is(Items.BRUSH)) hint(p,"Brush the note block to lift the fuse.");
		else {
			ACTIVE.remove(p);
			event.save(p,false);
			event.dismiss(p);
		}
		return true;
	}

	private static boolean disguised(ServerPlayer p) {
		return p.getItemBySlot(EquipmentSlot.HEAD).is(Items.GOLDEN_HELMET)
				&& p.getItemBySlot(EquipmentSlot.CHEST).is(Items.GOLDEN_CHESTPLATE)
				&& p.getItemBySlot(EquipmentSlot.LEGS).is(Items.GOLDEN_LEGGINGS)
				&& p.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS);
	}

	static boolean inside(BlockPos p) {
		int x=Math.abs(p.getX()-1160),y=p.getY(),d=-3064-p.getZ();
		if (d<5 || d>73) return false;
		if (d<=32) return x<=1 && y>=25 && y<=28;
		if (d<=41) return x<=12 && y>=25 && y<=29;
		if (d<=53) return x<=4 && y>=d-17 && y<=d-13;
		return x<=12 && y>=37 && y<=42;
	}

	static boolean valid(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isSpectator() && !p.isPassenger() && inside(p.blockPosition())
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && TemporalClocks.worldAdvances(p.level().getServer())
				&& MagicUseGate.ongoingAllowed(p) && !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	// Short view distances can unload the bridge as the player reaches the throne.
	// Never request either remote chunk. Recheck each fixture while it is present.
	private static boolean permitted(ServerPlayer p) {
		var level=p.level();
		return OrangeInquiry.allowed(p,p.blockPosition()) && site(p,ENTRY) && site(p,GUARD) && site(p,DECOY) && site(p,THRONE)
				&& (!LoadedChunks.contains(level,ENTRY) || level.getBlockState(ENTRY).is(Blocks.LODESTONE))
				&& (!LoadedChunks.contains(level,DECOY) || level.getBlockState(DECOY).is(Blocks.NOTE_BLOCK));
	}

	private static boolean site(ServerPlayer p,BlockPos pos) {
		var level=p.level();
		return level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos))
				&& PowerProtection.mayRitual(p,level,pos)
				&& (!LoadedChunks.contains(level,pos) || !AmethystDampening.isDampenedAt(level,pos));
	}

	static boolean active(ServerPlayer p) { return ACTIVE.containsKey(p); }

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var event=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())!=p || !valid(p)
					|| event.age%10==0 && !permitted(p)) {
				if (!p.hasDisconnected() && p.isAlive()) hint(p,"The disguise slipped. Return to the bridge to try again.");
			} else if (!event.step(p)) continue;
			it.remove();
			event.dismiss(p);
		}
	}

	private boolean step(ServerPlayer p) {
		age++;
		if (age>=limit) {
			if (permitted(p)) {
				sound(p,SoundEvents.GENERIC_EXPLODE.value(),.65F);
				burst(p,ParticleTypes.EXPLOSION,p.position().add(0,1,-1.6),2);
				p.push(0,.17,.31);
				p.syncVelocity=true;
				line(p,"The false stone burst. The memory breaks. Try again at the bridge.");
			}
			return true;
		}
		if (age==1 || age%10==0) {
			if (guard==0 && LoadedChunks.contains(p.level(),GUARD)) guard=show(p,GUARD,false);
			if (vessel==0 && LoadedChunks.contains(p.level(),THRONE)) vessel=show(p,THRONE,true);
		}
		if (age==ORDER) {
			line(p,"The First Vessel orders the stolen Orange sent to the morning market. The assistant notices a fuse.");
			line(p,"Brush the note block at the throne or crouch beside the assistant holding the real Orange Crystal. No click needed.");
			sound(p,SoundEvents.WARDEN_HEARTBEAT,.7F);
		}
		if (age<ORDER) return false;
		if (age%20==0) countdown(p);
		if (age%10==0 && p.position().distanceToSqr(FUSE)<32*32) {
			burst(p,ParticleTypes.SMALL_FLAME,FUSE,3);
			burst(p,ParticleTypes.SMOKE,FUSE.add(0,.19,0),2);
		}
		if (age>=limit-100 && age%20==0) sound(p,SoundEvents.WARDEN_HEARTBEAT,1.2F);
		if (age==limit-12) sound(p,SoundEvents.GLASS.breakSound().orElseThrow().value(),.66F);
		if (guard==0 || !p.isShiftKeyDown() || p.getAbilities().flying || p.position().distanceToSqr(ASSISTANT)>9
				|| !p.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL)) {
			held=0;
			return false;
		}
		if (++held%5==1) burst(p,new TrailParticleOption(ASSISTANT.add(0,1.35,0),0xFF9A24,10),p.getEyePosition().add(0,-.48,0),3);
		if (held<PROOF) return false;
		if (permitted(p) && LoadedChunks.contains(p.level(),DECOY)) save(p,true);
		else hint(p,"The seal is out of reach. Try again from the bridge.");
		return true;
	}

	private void countdown(ServerPlayer p) {
		hint(p,"False Orange · "+Math.ceilDiv(limit-age,20)+" s · "+(p.position().distanceToSqr(ASSISTANT)<=9
				?"Crouch with Orange or continue north":"North to the throne"));
	}

	private void save(ServerPlayer p,boolean persuaded) {
		if (!PlayerPowers.get(p).discoverRealmMemory(COMPLETE)) return;
		if (persuaded) burst(p,ParticleTypes.HAPPY_VILLAGER,ASSISTANT.add(0,1.8,0),6);
		else burst(p,ParticleTypes.DUST_PLUME,FUSE,6);
		sound(p,SoundEvents.FIRE_EXTINGUISH,1.2F);
		p.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE,1200,0,true,true));
		line(p,(persuaded?"The assistant recognises the real stone and cuts the fuse. ":"Your brush lifts the fuse out of its wax bed. ")
				+"The market opens at dawn. Resistance I for one minute. Touch the cold note block empty-handed to question the watch. Watch their feet or bring a spyglass.");
	}

	private static int show(ServerPlayer p,BlockPos at,boolean boss) {
		int id=p.level().getNextEntityId();
		var v=Vec3.atBottomCenterOf(at);
		p.connection.send(new ClientboundAddEntityPacket(id,UUID.randomUUID(),v.x,v.y,v.z,0,0,
				boss?PowersEntities.FIRST_VESSEL:PowersEntities.DARK_HERALD,0,Vec3.ZERO,0));
		return id;
	}

	private static void burst(ServerPlayer p,ParticleOptions particle,Vec3 at,int count) {
		p.connection.send(new ClientboundLevelParticlesPacket(particle,false,false,at.x,at.y,at.z,.09F,.09F,.09F,.013F,count));
	}

	private static void sound(ServerPlayer p,SoundEvent event,float pitch) {
		var v=p.position();
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event),
				SoundSource.AMBIENT,v.x,v.y+1,v.z,.8F,pitch,p.getRandom().nextLong()));
	}

	private static void hint(ServerPlayer p,String text) { p.sendSystemMessage(Component.literal(text).withColor(0xFFBC55),true); }
	private static void line(ServerPlayer p,String text) { p.sendSystemMessage(Component.literal(text).withColor(0xFFBC55)); }

	private void dismiss(ServerPlayer p) {
		if (p.hasDisconnected()) return;
		if (guard!=0) p.connection.send(new ClientboundRemoveEntitiesPacket(guard));
		if (vessel!=0) p.connection.send(new ClientboundRemoveEntitiesPacket(vessel));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().dismiss(e.getKey());
			return true;
		});
	}
}
