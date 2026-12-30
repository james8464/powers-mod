package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowersItems;
import com.powers.entity.KingdomCitizen;
import com.powers.player.PlayerPowers;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.CinderCountermand.DECOY;

/** Two images wearing one face. Which one draws breath is private to the viewer. */
public final class StolenFace {
	public static final String COMPLETE="bellwake_stolen_face";
	private static final Map<ServerPlayer,StolenFace> ACTIVE=new IdentityHashMap<>();
	private static final BlockPos WEST=DECOY.offset(-10,1,-4), EAST=DECOY.offset(10,1,-4);
	private static final int HOP=10, REST=80;
	private static final String LESSON="Stand on the gold tile at the top of the stairs, seven blocks south. Face the throne and jump. "
			+"The copy has to watch before he moves. Or check both cells with a plain spyglass. Only one pane fogs with breath. "
			+"Aim at the impostor and hold crouch to accuse.";
	private static final String COUNTER="When the First Vessel tries to steal your power, keep a plain spyglass aimed at him within 24 blocks until release. It takes 10 seconds to recover.";
	private final int[] images=new int[2];
	private final int copy;
	private int age,seen,watching=-1,focus,accuse;
	private int jumps,beat,nextJump;
	private boolean answered;

	private StolenFace(ServerPlayer p) {
		copy=p.getRandom().nextInt(2);
		jumps=p.getStats().getValue(Stats.CUSTOM,Stats.JUMP);
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return COUNTER+" "+WitnessLesson.guide(log);
		if (!log.contains(CinderCountermand.COMPLETE)) return "First, save the market. "+CinderCountermand.guide(log);
		return "Below Sunspire, touch the cold note block at "+DECOY.toShortString()+" with an empty main hand. "+LESSON;
	}

	static BlockPos impostor(ServerPlayer p) {
		var scene=ACTIVE.get(p);
		return scene==null?null:feet(scene.copy);
	}

	private static BlockPos feet(int index) { return index==0?WEST:EAST; }

	/** The note block callback already established a completed market rescue and checked the court. */
	static void start(ServerPlayer p) {
		if (PlayerPowers.get(p).realmMemories().contains(COMPLETE)) {
			line(p,guide(PlayerPowers.get(p).realmMemories()));
			return;
		}
		if (ACTIVE.containsKey(p)) {
			line(p,LESSON);
			return;
		}
		if (!ready(p)) {
			line(p,"The two cells are out of reach.");
			return;
		}
		var scene=new StolenFace(p);
		ACTIVE.put(p,scene);
		for (int i=0;i<2;i++) {
			var pos=feet(i);
			var figure=new KingdomCitizen(PowersEntities.KINGDOM_CITIZEN,p.level());
			figure.settle(ColourKingdom.YELLOW,pos,false);
			int id=p.level().getNextEntityId();
			scene.images[i]=id;
			p.connection.send(new ClientboundAddEntityPacket(id,figure.getUUID(),pos.getX()+.5,pos.getY(),pos.getZ()+.5,
					0,0,figure.getType(),0,Vec3.ZERO,0));
			p.connection.send(new ClientboundSetEntityDataPacket(id,figure.getEntityData().getNonDefaultValues()));
		}
		line(p,"Two men signed the same name on the gate roll. "+LESSON);
	}

	private static boolean ready(ServerPlayer p) {
		if (!OrangeInquiry.allowed(p,p.blockPosition()) || !LoadedChunks.contains(p.level(),DECOY)
				|| !p.level().getBlockState(DECOY).is(Blocks.NOTE_BLOCK) || !OrangeInquiry.siteAllowed(p,DECOY)) return false;
		for (int i=0;i<2;i++) {
			var pos=feet(i);
			var pane=pos.above().south();
			if (!LoadedChunks.contains(p.level(),pos) || !LoadedChunks.contains(p.level(),pane)
					|| !p.level().getBlockState(pos).isAir() || !p.level().getBlockState(pos.above()).isAir()
					|| !p.level().getBlockState(pane).is(i==0?Blocks.STAINED_GLASS.yellow():Blocks.TINTED_GLASS)
					|| !OrangeInquiry.siteAllowed(p,pos) || !OrangeInquiry.siteAllowed(p,pane)) return false;
		}
		return true;
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var scene=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())==p && CinderCountermand.valid(p)
					&& p.blockPosition().distSqr(DECOY)<=144 && ++scene.age<=1200
					&& (scene.age%10!=1 || ready(p)) && !scene.step(p)) continue;
			it.remove();
			scene.dismiss(p);
		}
	}

	private static boolean bothInView(ServerPlayer p) {
		var eye=p.getEyePosition();
		var look=p.getLookAngle();
		if (eye.z<=WEST.getZ()+2 || look.z>=0) return false;
		for (int i=0;i<2;i++) {
			var pane=feet(i).above().south();
			var end=Vec3.atCenterOf(pane).add(0,0,.49);
			if (end.subtract(eye).normalize().dot(look)<.54
					|| !LoadedChunks.insideWorld(p.level(),new AABB(eye,end))) return false;
			var hit=p.level().clip(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
			if (!pane.equals(hit.getBlockPos())) return false;
		}
		return true;
	}

	private static boolean room(ServerPlayer p) {
		for (int i=0;i<2;i++) {
			var floor=feet(i).below();
			var head=feet(i).above(2);
			if (!p.level().getBlockState(head).isAir() || p.level().getBlockState(floor).isAir()
					|| !OrangeInquiry.siteAllowed(p,head) || !OrangeInquiry.siteAllowed(p,floor)) return false;
		}
		return true;
	}

	private boolean challenge(ServerPlayer p) {
		// A server-recorded takeoff survives a short key press between ticks. A fall never increments it.
		int current=p.getStats().getValue(Stats.CUSTOM,Stats.JUMP);
		boolean jumped=current>jumps;
		jumps=current;
		if (beat==0) {
			if (!jumped || age<nextJump || p.onGround() || p.getAbilities().flying || p.isFallFlying()
					|| p.isUsingItem() || !bothInView(p)) return false;
			nextJump=age+REST;
		}
		if (!ready(p) || !room(p)) return true;
		int image=beat<HOP ? 1-copy : copy;
		int t=beat%HOP+1;
		beat++;
		// A 0.9-block hop leaves the watchman's head below the low press.
		var at=Vec3.atBottomCenterOf(feet(image)).add(0,.036*t*(HOP-t),0);
		p.connection.send(new ClientboundEntityPositionSyncPacket(images[image],PositionPath.of(at),0,0,0,t==HOP));
		if (t==HOP) {
			p.level().getBlockState(feet(image).below()).getSounds(p.level()).stepSound().ifPresent(sound->
					p.connection.send(new ClientboundSoundPacket(sound,SoundSource.BLOCKS,at.x,at.y,at.z,
							1.6F,image==copy?.85F:1.08F,p.getRandom().nextLong())));
		}
		if (beat==2*HOP) {
			beat=0;
			answered=true;
			line(p,(copy==0?"The right cell landed first. The left followed.":"The left cell landed first. The right followed.")
					+" The copy waited for the first landing. Aim at his window empty-handed and hold crouch.");
		}
		return false;
	}

	private static int sight(ServerPlayer p) {
		var eye=p.getEyePosition();
		var look=p.getLookAngle();
		if (look.z>=0 || eye.z<=WEST.getZ()+2) return -1;
		var end=eye.add(look.scale(22));
		for (int i=0;i<2;i++) {
			var pane=feet(i).south();
			var box=new AABB(pane).expandTowards(0,1.45,0).inflate(.65,0,0);
			var contact=box.clip(eye,end);
			if (contact.isEmpty() || !LoadedChunks.insideWorld(p.level(),new AABB(eye,contact.get()))) continue;
			var hit=p.level().clip(new ClipContext(eye,contact.get().add(look.scale(.2)),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p));
			var at=hit.getBlockPos();
			if (at.getZ()==pane.getZ() && p.level().getBlockState(at).is(i==0?Blocks.STAINED_GLASS.yellow():Blocks.TINTED_GLASS) && Math.abs(at.getX()-pane.getX())<=1
					&& at.getY()>=pane.getY() && at.getY()<=pane.getY()+2) return i;
		}
		return -1;
	}

	private boolean step(ServerPlayer p) {
		if (challenge(p)) return true;
		boolean glass=p.getUseItem().is(Items.SPYGLASS) && !p.getOffhandItem().is(PowersItems.DARK_CRYSTAL)
				&& !p.getOffhandItem().is(PowersItems.LIGHT_CRYSTAL);
		boolean point=answered && p.isShiftKeyDown() && !p.isUsingItem() && p.getMainHandItem().isEmpty();
		int site=glass || point ? sight(p) : -1;
		if (watching!=site) {
			watching=site;
			focus=accuse=0;
		}
		if (site<0) return false;
		if (glass && (++focus==10 || focus%40==0)) {
			seen|=1<<site;
			breath(p,site);
			var text=site==copy?"Smoke inside. The glass stays clear.":"The glass mists with each breath.";
			line(p,text+(seen==3 || answered?" Crouch while watching the impostor.":" Check the other cell."));
		}
		if ((!answered && seen!=3) || !p.isShiftKeyDown()) {
			accuse=0;
			return false;
		}
		if (++accuse<15) return false;
		if (!ready(p)) return true;
		if (site!=copy) line(p,"He draws another breath. The other man slips through the gate. Touch the note block to try again.");
		else if (PlayerPowers.get(p).discoverRealmMemory(COMPLETE)) {
			if (glass) breath(p,site);
			line(p,"The face slides off like wet paper. You saved the watchman. "+guide(PlayerPowers.get(p).realmMemories()));
		}
		return true;
	}

	private void breath(ServerPlayer p,int index) {
		var v=Vec3.atBottomCenterOf(feet(index)).add(0,1.5,1.54);
		p.connection.send(new ClientboundLevelParticlesPacket(index==copy?ParticleTypes.SMOKE:ParticleTypes.SNOWFLAKE,
				false,false,v.x,v.y,v.z,.11F,.06F,.01F,.006F,6));
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(
				index==copy?SoundEvents.SCULK_BLOCK_SPREAD:SoundEvents.WARDEN_HEARTBEAT),
				SoundSource.BLOCKS,v.x,v.y,v.z,.8F,index==copy?.73F:1.25F,p.getRandom().nextLong()));
	}

	private static void line(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Stolen face · ").withColor(0xFFBF77).append(Component.literal(text).withColor(0xF2E5D2)));
	}

	private void dismiss(ServerPlayer p) {
		if (!p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(images));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().dismiss(e.getKey());
			return true;
		});
	}
}
