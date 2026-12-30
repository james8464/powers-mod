package com.powers.realm;

import com.powers.PowersEffects;
import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.BeaconSewer;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** The Quiet Exit. One private rescue per visitor, from the drain and back again. */
public final class BeaconRescue {
	public static final String COMPLETE="bellwake_quiet_exit";
	public static final BlockPos ENTRY=BeaconSewer.EXIT;
	static final BlockPos CONTROL=new BlockPos(1608,87,-7), LATCH=new BlockPos(1568,88,1);
	private static final Map<ServerPlayer,BeaconRescue> ACTIVE=new IdentityHashMap<>();
	private static final String START="Touch the carved stone at "+ENTRY.toShortString()+" with an empty hand, at the top of the sewer stairs.";
	private static final String MACHINE="On the north face of the machine, pull the handle in line with the glass heart.";
	private static final String CELL="West cell block. Third door from the north. Pull the lever beside it.";
	private static final String EXIT="Lead them south down the cell passage. Turn east. Touch the carved stone at "+ENTRY.toShortString()+".";
	private static final String HIDE="Break sight. Crouch still in cover for two seconds.";
	private final BeaconScene scene=new BeaconScene();
	private Vec3 last,cover;
	private int age,freed,suspicion,quiet;
	private boolean alarm;

	private BeaconRescue(ServerPlayer player) { last=player.position(); }

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "The Quiet Exit. Both came home. Crouch at the carved stone to walk it again.";
		return "Follow the water in from Middleworld’s eastern shore at "+BeaconSewer.MOUTH.toShortString()+". "+START;
	}

	public static String liveGuide(ServerPlayer player) {
		var visit=ACTIVE.get(player);
		return visit==null?guide(PlayerPowers.get(player).realmMemories()):visit.next();
	}

	private String next() {
		if (alarm) return HIDE;
		return freed==0?MACHINE:freed==1?CELL:EXIT;
	}

	static boolean machine(BlockPos pos) {
		return pos.getY()==87 && pos.getZ()==-7 && Math.abs(pos.getX()-1608)<=2;
	}

	static boolean cell(BlockPos pos) {
		return pos.getX()==1568 && pos.getY()==88 && pos.getZ()>=-19 && pos.getZ()<=31 && (pos.getZ()-1)%10==0;
	}

	// Claim the offhand too. A second use packet must never power a shared cell door.
	static boolean switchAt(Player p, BlockPos pos) {
		return (machine(pos) || cell(pos)) && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN
				&& p.level().hasChunk(pos.getX()>>4,pos.getZ()>>4) && p.level().getBlockState(pos).is(Blocks.LEVER);
	}

	static boolean use(Player player,BlockPos pos) {
		boolean entry=ENTRY.equals(pos);
		if (!entry && !machine(pos) && !cell(pos)) return false;
		var level=player.level();
		if (!player.isAlive() || player.isSpectator() || !player.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(entry?Blocks.CHISELED_STONE_BRICKS:Blocks.LEVER)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!p.getMainHandItem().isEmpty()) return hint(p,"Use an empty hand.");
		var visit=ACTIVE.get(p);
		if (!ready(p) || !visible(p,pos) || !OrangeInquiry.allowed(p,pos) || !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		if (visit!=null && visit.last.distanceToSqr(p.position())>25) {
			visit.end(p);
			return hint(p,"You left the trail. Start again at the sewer stairs.");
		}
		if (visit==null) {
			if (!entry) return hint(p,START);
			if (PlayerPowers.get(p).realmMemories().contains(COMPLETE) && !p.isShiftKeyDown())
				return hint(p,"Both came home. Crouch and touch the stone to retrace the escape.");
			ACTIVE.put(p,new BeaconRescue(p));
			line(p,"Two sets of wet footprints go in. Neither comes back. "+MACHINE);
			hint(p,"Stay out of lamplight. Crouch behind low walls. They hear you sprint.");
			sound(p,p.position(),SoundEvents.IRON_TRAPDOOR_CLOSE,.74F);
			return true;
		}
		if (visit.alarm) return hint(p,HIDE);
		if (entry) {
			if (visit.freed<2) return hint(p,visit.next());
			if (!visit.scene.together(p)) return hint(p,"Stay close. Wait for both of them.");
			visit.finish(p);
			return true;
		}
		return visit.pull(p,pos);
	}

	private static boolean visible(ServerPlayer p,BlockPos pos) {
		var l=p.level();
		var eye=p.getEyePosition();
		var shape=l.getBlockState(pos).getShape(l,pos);
		if (shape.isEmpty()) return false;
		var point=shape.bounds().getCenter().add(pos.getX(),pos.getY(),pos.getZ());
		return LoadedChunks.insideWorld(l,new AABB(eye,point).inflate(.01))
				&& l.clip(new ClipContext(eye,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos);
	}

	private boolean pull(ServerPlayer p,BlockPos pos) {
		if (freed==2 || machine(pos)!=(freed==0)) return hint(p,next());
		var spotted=scene.scan(p,age,false);
		if (spotted!=null) return alert(p,spotted,"A shadow sees your hand.");
		var at=Vec3.atCenterOf(pos);
		scene.click(p,pos,age);
		sound(p,at,SoundEvents.LEVER_CLICK,.85F);
		if (!pos.equals(freed==0?CONTROL:LATCH))
			return alert(p,at,machine(pos)?"The wrong relay shrieks.":"An empty bunk. The lock screams.");
		scene.release(p,freed++);
		var glow=new TrailParticleOption(p.getEyePosition().add(0,-.32,0),ColourKingdom.ORANGE.colour(),12);
		p.connection.send(new ClientboundLevelParticlesPacket(glow,false,false,at.x,at.y,at.z,.1F,.06F,.1F,0,5));
		if (freed==1) {
			line(p,"“Don’t leave yet. I heard the captain knocking.” "+CELL);
			sound(p,at,SoundEvents.AMETHYST_BLOCK_CHIME,.8F);
		} else {
			line(p,"“I kept knocking so you’d know I was still here.” "+EXIT);
			sound(p,at,SoundEvents.IRON_DOOR_OPEN,.78F);
		}
		return true;
	}

	private static boolean ready(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isSpectator() && !p.isPassenger() && !p.getAbilities().flying
				&& p.getX()>=1558 && p.getX()<1654 && p.getZ()>=-23 && p.getZ()<49 && p.getY()>=85 && p.getY()<108
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && TemporalClocks.worldAdvances(p.level().getServer())
				&& MagicUseGate.ongoingAllowed(p) && !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var visit=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())==p && ready(p) && visit.step(p)) continue;
			it.remove();
			visit.scene.dismiss(p);
			if (!p.hasDisconnected() && !p.isRemoved() && p.isAlive() && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN)
				hint(p,"The trail went cold. Return to the carved stone.");
		}
	}

	private boolean step(ServerPlayer p) {
		if (++age>12000 || p.position().distanceToSqr(last)>25) return false;
		last=p.position();
		scene.switches(p,age);
		if ((age&1)!=0) return true;
		if (age%4==0) {
			if (PowerProtection.isSafeZone(p.level(),last) || !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return false;
			var seen=scene.scan(p,age,true);
			if (alarm) calm(p,seen==null);
			else if (seen!=null) {
				if (suspicion==0) {
					hint(p,"A shadow turns. Get behind something.");
					sound(p,seen,SoundEvents.WARDEN_LISTENING,.92F);
				}
				suspicion+=p.isShiftKeyDown()?2:p.isSprinting()?8:4;
				if (suspicion>=24) alert(p,seen,"The lamps start to hum.");
			} else suspicion=Math.max(0,suspicion-8);
		}
		scene.follow(p,freed);
		return true;
	}

	private boolean alert(ServerPlayer p,Vec3 at,String cause) {
		alarm=true;
		suspicion=0;
		sound(p,at,SoundEvents.WARDEN_LISTENING_ANGRY,.84F);
		return hint(p,cause+" "+HIDE);
	}

	private void calm(ServerPlayer p,boolean hidden) {
		if (!hidden || !p.isShiftKeyDown() || cover!=null && p.position().distanceToSqr(cover)>.04) {
			quiet=0;
			cover=null;
			if (age%60==0) hint(p,HIDE);
			return;
		}
		if (cover==null) cover=p.position();
		quiet+=4;
		if (quiet<40) return;
		alarm=false;
		cover=null;
		quiet=0;
		hint(p,"The footsteps recede. "+next());
	}

	private void finish(ServerPlayer p) {
		end(p);
		var data=PlayerPowers.get(p);
		boolean first=data.discoverRealmMemory(COMPLETE);
		boolean refill=first && !p.hasEffect(PowersEffects.EXHAUSTION);
		if (refill) data.restoreEnergy();
		if (first) PowersPackets.syncTo(p);
		sound(p,p.position(),SoundEvents.IRON_TRAPDOOR_OPEN,.92F);
		line(p,"The Quiet Exit · The captain counts three heads under the grate. Then, at last, a laugh."
				+(refill?" Your energy returns.":""));
	}

	private void end(ServerPlayer p) {
		ACTIVE.remove(p);
		scene.dismiss(p);
	}

	private static void line(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFBC86));
	}

	private static boolean hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFE8C2),true);
		return true;
	}

	static void sound(ServerPlayer p,Vec3 at,SoundEvent sound,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.AMBIENT,at.x,at.y,at.z,sound==SoundEvents.WARDEN_STEP?.28F:.76F,pitch,p.getRandom().nextLong()));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().scene.dismiss(e.getKey());
			return true;
		});
	}
}
