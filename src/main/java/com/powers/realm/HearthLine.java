package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.StillMirrorBlock;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.power.PowerTargeting;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.AshenGlass;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/** Three stoves slipped through the glass. Each owner remembers a different use for a fishing line. */
public final class HearthLine {
	static final String LEARNED="bellwake_hearth_line", READY="powers:hearth_line";
	static final String OUT="To reach Ashen Glass, crouch and touch the Cinder Bank lodestone with a fishing rod in your off hand and your main hand empty.";
	static final String BACK="Touch the Ashen Glass lodestone at -888, 64, 1000 with both hands empty to return to Cinder Bank.";
	private static final String TOOLS="Fishing rod in your main hand. Ordinary torch in the other.";
	private static final String LESSON="Touch the three low furnaces beside the blue fires. "+TOOLS;
	static final String ARRIVAL="Ashen Glass · "+LESSON+" Begin northwest at "+AshenGlass.WEST.toShortString()+". "+BACK;
	private static final String CAST=TOOLS+" Crouch and cast at a crouching friend within 24 blocks. To catch your own fall, crouch and cast into open sky.";
	private record Memory(BlockPos at,Direction direction,String key,String voice) {
		boolean present(Player p) {
			return p.level().hasChunk(at.getX()>>4,at.getZ()>>4)
					&& p.level().getBlockState(at)==StillMirrorBlock.furnace(direction);
		}
	}
	private static final List<Memory> FIRES=List.of(
			new Memory(AshenGlass.WEST,Direction.EAST,"hearth_west","I lost the bank in the dark. Mother tied a torch to the end of her line."),
			new Memory(AshenGlass.NORTH,Direction.SOUTH,"hearth_north","Her hook caught my sleeve. I bent my knees and she pulled."),
			new Memory(AshenGlass.EAST,Direction.WEST,"hearth_east","When the ice gave way beneath her, she cast straight up. The line held."));

	private HearthLine() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(AshenGlass.LANDING,net.minecraft.world.level.block.Blocks.LODESTONE);
		for (var fire:FIRES) blocks.put(fire.at,StillMirrorBlock.furnace(fire.direction).getBlock());
	}

	public static String guide(List<String> log,boolean leaving) {
		if (leaving) return BACK;
		if (log.contains(LEARNED)) return CAST+" The line softens the landing for eight seconds.";
		for (var fire:FIRES) if (!log.contains(fire.key)) return OUT+" "+LESSON+" Try "+fire.at.toShortString()+".";
		return BACK;
	}

	private static boolean tools(Player p) {
		return p.getMainHandItem().is(Items.FISHING_ROD) && p.getOffhandItem().is(Items.TORCH)
				&& p.fishing==null && p.isAlive() && !p.isSpectator();
	}

	static boolean touch(Player who,BlockPos pos) {
		if (pos.getY()!=AshenGlass.WEST.getY() || !tools(who) || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN) return false;
		for (var fire:FIRES) if (fire.at.equals(pos) && who.isWithinBlockInteractionRange(pos,0) && fire.present(who)) {
			if (who instanceof ServerPlayer p && p.onGround() && TideKeeper.ready(p,pos)
					&& RealmTether.capture(p).matches(p)) remember(p,fire);
			return true;
		}
		return false;
	}

	private static void remember(ServerPlayer p,Memory fire) {
		var data=PlayerPowers.get(p);
		boolean changed=data.discoverRealmMemory(fire.key);
		Memory next=null;
		for (var candidate:FIRES) if (!data.realmMemories().contains(candidate.key)) {
			next=candidate;
			break;
		}
		if (next==null) changed|=data.discoverRealmMemory(LEARNED);
		if (changed) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,Vec3.atCenterOf(fire.at),SoundEvents.FISHING_BOBBER_SPLASH,.85F);
			say(p,fire.voice);
		}
		say(p,next==null?CAST:"Follow the blue fire to "+next.at.toShortString()+".");
	}

	static void initialize() {
		UseItemCallback.EVENT.register((p,level,hand)->{
			if (hand!=InteractionHand.MAIN_HAND || !p.isShiftKeyDown() || !tools(p)) return InteractionResult.PASS;
			if (p instanceof ServerPlayer caster) cast(caster);
			return InteractionResult.SUCCESS;
		});
	}

	private static boolean ready(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.hasDisconnected() && !p.isSleeping() && !p.isSpectator()
				&& !p.isPassenger() && !p.isVehicle() && !p.isFallFlying() && !p.getAbilities().flying
				&& MagicUseGate.ongoingAllowed(p) && OrangeInquiry.allowed(p,p.blockPosition())
				&& RealmTether.capture(p).matches(p);
	}

	private static void cast(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!data.realmMemories().contains(LEARNED) && !TestingOverrides.unrestricted(p.getUUID())) {
			say(p,OUT);
			return;
		}
		if (!ready(p)) return;
		long now=p.level().getGameTime();
		boolean timed=!TestingOverrides.cooldownsDisabled(p.getUUID());
		long left=data.cooldownReadyAt(READY)-now;
		if (timed && left>0) {
			say(p,"The line is winding back. "+((left+19)/20)+" seconds.");
			return;
		}
		var hit=PowerTargeting.raycast(p,24);
		if (hit instanceof EntityHitResult found && found.getEntity() instanceof ServerPlayer ally) {
			if (!ally.isShiftKeyDown() || !KingdomAnswers.acceptsRescue(p,ally) || !ready(ally)
					|| !p.hasLineOfSight(ally) || !PowerProtection.mayForceMove(p,ally)) {
				say(p,"Both crouch. Check teams, wards and permission for teleportation.");
				return;
			}
			Vec3 back=p.position().subtract(ally.position());
			double pull=Math.min(.82,back.horizontalDistance()*.1);
			Vec3 impulse=new Vec3(back.x,0,back.z).normalize().scale(pull).add(0,Math.clamp(.25+.04*back.y,.15,.78),0);
			catchFall(ally,impulse);
			BeaconRescue.sound(p,p.position(),SoundEvents.FISHING_BOBBER_RETRIEVE,.88F);
		} else if (hit.getType()==HitResult.Type.MISS && !p.onGround() && p.getDeltaMovement().y<-.2) {
			catchFall(p,p.getDeltaMovement().multiply(1,0,1));
		} else {
			say(p,CAST);
			return;
		}
		if (timed) data.setCooldown(READY,now+600);
		PowersPackets.syncTo(p);
	}

	// Walk the last few blocks. The line never teleports a player through the side of a cliff.
	private static void catchFall(ServerPlayer who,Vec3 velocity) {
		who.resetFallDistance();
		who.setDeltaMovement(velocity);
		who.connection.send(new ClientboundSetEntityMotionPacket(who));
		who.addEffect(PowerStatusEffects.hidden(MobEffects.SLOW_FALLING,160,0,true,false));
		BeaconRescue.sound(who,who.position(),SoundEvents.FISHING_BOBBER_RETRIEVE,1.12F);
		say(who,"The line caught. You have eight seconds to land.");
	}

	private static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Hearth Line · "+text).withColor(0x9ACDE7));
	}
}
