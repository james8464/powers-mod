package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.powers.realm.worldgen.PineRing.BUTTON;
import static com.powers.realm.worldgen.PineRing.CENTRE;
import static com.powers.realm.worldgen.PineRing.station;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** A practice strike is a private aim selection. Nothing on either side of the glass conducts it. */
public final class PineLesson {
	public static final String COMPLETE="pine_ring_controlled_lightning";
	private static final int SITES=5, WINDOW=1200, FLASH=8;
	private static final Map<ServerPlayer,PineLesson> ACTIVE=new IdentityHashMap<>();
	private final ServerPlayer player;
	private final RealmTether tether;
	private int stage,age,flash,bolt;
	private boolean marked;

	private PineLesson(ServerPlayer player) {
		this.player=player;
		tether=RealmTether.capture(player);
	}

	/** Directions remain useful on replay, including for sword users. */
	public static String guide(List<String> log) {
		return (log.contains(COMPLETE)?"Five clean strikes. Practise again at ":"Pine Ring · Press the floor button at ")
				+BUTTON.toShortString()+" with an empty hand. Use your own Lightning Strike or select it on either sword. "
				+"Hit all five black tiles within a minute. Walk closer for a clearer angle.";
	}

	/** Treat a held key, a missed shot and the instant after the last hit as harmless inside the court. */
	public static boolean inRing(ServerPlayer p) {
		if (ACTIVE.containsKey(p)) return true;
		return inside(p) && LoadedChunks.contains(p.level(),CENTRE)
				&& p.level().getBlockState(CENTRE).is(Blocks.POLISHED_ANDESITE);
	}

	private static boolean inside(ServerPlayer p) {
		var pos=p.blockPosition();
		int dx=pos.getX()-CENTRE.getX(),dz=pos.getZ()-CENTRE.getZ(),height=pos.getY()-CENTRE.getY()-1;
		if (Math.abs(dx)>20 || Math.abs(dz)>20 || height<0 || height>22) return false;
		int radiusSq=dx*dx+dz*dz;
		// Exclude players standing on the sloping roof of the 22½-block glass dome.
		return radiusSq<=400 && radiusSq+height*height<=506 && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN;
	}

	static boolean use(Player visitor,InteractionHand hand,BlockPos pos) {
		if (!BUTTON.equals(pos) || RealmAtlas.of(visitor.level())!=RealmAtlas.BETWEEN
				|| !visitor.isWithinBlockInteractionRange(pos,0) || !visitor.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !visitor.level().getBlockState(pos).is(Blocks.STONE_BUTTON)) return false;
		if (hand!=InteractionHand.MAIN_HAND || !(visitor instanceof ServerPlayer p)
				|| !inside(p) || !p.onGround() || !RealmTether.visible(p,pos)) return true;
		if (p.isShiftKeyDown()) {
			var lesson=ACTIVE.remove(p);
			if (lesson!=null) lesson.dismiss();
			hint(p,"Practice stopped. Step outside the ring for live lightning.");
			return true;
		}
		if (ACTIVE.containsKey(p)) return true;
		if (!p.getMainHandItem().isEmpty()) {
			hint(p,"Start with an empty hand. Then select Lightning Strike.");
			return true;
		}
		var lesson=new PineLesson(p);
		if (!lesson.present() || !lesson.open()) {
			hint(p,"The court is silent. Check the stones and wards.");
			return true;
		}
		ACTIVE.put(p,lesson);
		p.sendSystemMessage(Component.literal("Pine Ring · Five marks, one minute. Cast Lightning Strike at the black stone under the ink. "
				+"Crouch and press the button to stop.").withColor(0xC9EEC3));
		lesson.reveal();
		return true;
	}

	private boolean present() {
		return !player.hasDisconnected() && inside(player) && player.isAlive() && !player.isRemoved()
				&& !player.isSpectator() && !player.isPassenger() && !player.isSleeping()
				&& TemporalClocks.worldAdvances(player.level().getServer())
				&& !MindSessionManager.blocksOrdinaryMagic(player.getUUID());
	}

	private boolean open() {
		var level=player.level();
		if (!tether.matches(player) || !LoadedChunks.contains(level,CENTRE) || !LoadedChunks.contains(level,BUTTON)
				|| !level.getBlockState(CENTRE).is(Blocks.POLISHED_ANDESITE)
				|| !level.getBlockState(BUTTON.below()).is(Blocks.CHISELED_STONE_BRICKS)) return false;
		var button=level.getBlockState(BUTTON);
		var pos=station(stage);
		return button.is(Blocks.STONE_BUTTON) && button.getValue(ATTACH_FACE)==AttachFace.FLOOR
				&& button.getValue(HORIZONTAL_FACING)==Direction.NORTH
				&& LoadedChunks.contains(level,pos) && level.getBlockState(pos).is(Blocks.CHISELED_STONE_BRICKS)
				&& level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.above(2)).isAir()
				&& OrangeInquiry.allowed(player,BUTTON) && PowerProtection.mayRitual(player,level,player.blockPosition())
				&& OrangeInquiry.siteAllowed(player,pos) && OrangeInquiry.siteAllowed(player,pos.above());
	}

	/** Called via the validated Lightning Strike selection path for both swords and innate casts. */
	public static boolean aim(ServerPlayer player) {
		var lesson=ACTIVE.get(player);
		if (lesson==null) {
			hint(player,"Practice only. Use the floor button at "+BUTTON.toShortString()+" with an empty hand.");
			return false;
		}
		if (!lesson.marked) return false;
		if (!lesson.present() || !lesson.open()) {
			ACTIVE.remove(player);
			lesson.dismiss();
			return false;
		}
		var pos=station(lesson.stage);
		var eye=player.getEyePosition();
		var point=Vec3.atBottomCenterOf(pos.above());
		double range=eye.distanceTo(point)+1;
		var end=eye.add(player.getLookAngle().scale(range));
		if (!LoadedChunks.insideWorld(player.level(),new AABB(eye,end).inflate(.01))) return false;
		var hit=PowerTargeting.raycast(player,range);
		if (!(hit instanceof BlockHitResult block) || hit.getType()!=HitResult.Type.BLOCK
				|| block.getDirection()!=Direction.UP || !pos.equals(block.getBlockPos())) {
			hint(player,hit.getType()==HitResult.Type.ENTITY?"Someone is in the way. Wait for a clear shot."
					:"Missed. Move closer and aim at the black stone, below the ink.");
			return false;
		}
		lesson.strike(point);
		return true;
	}

	private void strike(Vec3 point) {
		restore();
		flash=FLASH;
		bolt=player.level().getNextEntityId();
		player.connection.send(new ClientboundAddEntityPacket(bolt,UUID.randomUUID(),point.x,point.y,point.z,
				0,0,EntityTypes.LIGHTNING_BOLT,0,Vec3.ZERO,0));
		if (++stage==SITES) {
			boolean first=PlayerPowers.get(player).discoverRealmMemory(COMPLETE);
			player.sendSystemMessage(Component.literal(first?"Five strikes. The ink is gone. Every pine still stands."
					:"Five clean strikes. The glass falls quiet.").withColor(0xC9EEC3));
		}
	}

	private void reveal() {
		var pos=station(stage);
		var point=Vec3.atBottomCenterOf(pos.above());
		marked=true;
		player.connection.send(new ClientboundBlockUpdatePacket(pos,Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()));
		if (stage>0) LightBenchRite.trail(player,Vec3.atBottomCenterOf(station(stage-1).above()).add(0,.7,0),
				point.add(0,.3,0),0x101219,10);
		BeaconRescue.sound(player,point,SoundEvents.SCULK_BLOCK_SPREAD,.74F+.1F*stage);
		hint(player,(stage+1)+"/5 · Lightning Strike · "+pos.toShortString());
		ink();
	}

	private void ink() {
		var point=Vec3.atBottomCenterOf(station(stage).above());
		player.connection.send(new ClientboundLevelParticlesPacket(PowerFx.dust(0x080A0F,1.55F),false,false,
				point.x,point.y+.43,point.z,.17F,.24F,.17F,0,9));
	}

	private void restore() {
		if (!marked) return;
		marked=false;
		var pos=station(stage);
		if (!player.hasDisconnected() && RealmAtlas.of(player.level())==RealmAtlas.BETWEEN
				&& LoadedChunks.contains(player.level(),pos))
			player.connection.send(new ClientboundBlockUpdatePacket(player.level(),pos));
	}

	private void dismiss() {
		restore();
		if (flash>0 && !player.hasDisconnected()) player.connection.send(new ClientboundRemoveEntitiesPacket(bolt));
	}

	private boolean advance() {
		if (!present() || !MagicUseGate.ongoingAllowed(player)) return false;
		if (stage<SITES && ++age>=WINDOW) {
			hint(player,"Time. "+stage+"/5 marks. Press the button to try again.");
			return false;
		}
		if (flash>0) {
			if (--flash==0) {
				player.connection.send(new ClientboundRemoveEntitiesPacket(bolt));
				if (stage==SITES || !open()) return false;
				reveal();
			}
		} else if (age%8==0) {
			if (!open()) return false;
			ink();
		}
		return true;
	}

	private static void hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xC9EEC3),true);
	}

	/** Only visitors with a live target or their final flash need ticking. */
	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.values().iterator();it.hasNext();) {
			var lesson=it.next();
			var p=lesson.player;
			if (p.level().getServer()!=server) continue;
			if (server.getPlayerList().getPlayer(p.getUUID())==p && lesson.advance()) continue;
			it.remove();
			lesson.dismiss();
		}
	}

	/** Discard private projections before server teardown or a world switch. */
	public static void clear(MinecraftServer server) {
		ACTIVE.values().removeIf(lesson->{
			if (lesson.player.level().getServer()!=server) return false;
			lesson.dismiss();
			return true;
		});
	}
}
