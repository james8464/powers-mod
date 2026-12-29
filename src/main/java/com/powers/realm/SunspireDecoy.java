package com.powers.realm;

import com.powers.mind.MindSessionManager;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** One battery, independent decoys. Nothing in the cell ever closes on a second visitor. */
public final class SunspireDecoy {
	public static final String COMPLETE="bellwake_sunspire_decoy";
	public static final BlockPos ROD=new BlockPos(1391,80,-3424);
	public static final BlockPos SWITCH=new BlockPos(1385,81,-3421);
	private static final int READY=80, LOST=180, COST=10;
	private static final Vec3 CORE=Vec3.atCenterOf(ROD);
	private static final Vec3 LATCH=Vec3.atCenterOf(SWITCH).add(.37,0,0);
	// Key by connection's player object. A respawn or immediate rejoin cannot inherit an attempt.
	private static final Map<ServerPlayer,Charge> ACTIVE=new IdentityHashMap<>();
	private static final class Charge { int ticks; }

	private SunspireDecoy() {}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "Sunspire · The Darkness followed your power into the battery. You got out before it did.";
		return "Sunspire · From the frozen pond at 1341, 86, -3389, go to the bunker at 1384, 91, -3408. "
				+"Use the end rod at "+ROD.toShortString()+" with an empty main hand. Leave 10 energy and head west. "
				+"After four seconds, black smoke closes around the rod. You have five seconds to press the outer button at "
				+SWITCH.toShortString()+".";
	}

	/** HarbourOrders filters the main hand. Claim the button on both sides to prevent a real redstone pulse. */
	static boolean use(Player player,BlockPos pos) {
		boolean rod=ROD.equals(pos);
		if (!rod && !SWITCH.equals(pos)) return false;
		var level=player.level();
		if (!player.getMainHandItem().isEmpty() || !player.isAlive() || player.isSpectator()
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !intact(level)) return false;
		if (!(player instanceof ServerPlayer owner)) return true;
		if (!allowed(owner)) {
			ACTIVE.remove(owner);
			return true;
		}
		var feet=owner.blockPosition();
		if (feet.getY()!=80 || !(rod?inside(feet):outside(feet))) {
			hint(owner,rod?"Step into the iron cell.":"Press from the hallway west of the cell.");
			return true;
		}
		var data=PlayerPowers.get(owner);
		if (data.realmMemories().contains(COMPLETE)) {
			hint(owner,"The cell is sealed. Your scent is gone.");
			return true;
		}
		var charge=ACTIVE.get(owner);
		if (charge==null) {
			if (!rod) hint(owner,"The battery is cold. Charge the end rod inside the cell.");
			else if (!data.consumeEnergy(COST)) hint(owner,"The battery needs 10 energy.");
			else {
				ACTIVE.put(owner,new Charge());
				PowersPackets.syncTo(owner);
				orbit(owner,0);
				sound(owner,CORE,SoundEvents.RESPAWN_ANCHOR_CHARGE,.6F,1.45F);
				owner.sendSystemMessage(Component.literal("The Darkness is following your energy. Leave by the west opening. "
						+"Press the outer button when the smoke closes in.").withColor(0xFFD268));
			}
		} else if (charge.ticks<READY) {
			if (rod) return true;
			hint(owner,"Too early. Wait for the smoke. "+Math.ceilDiv(READY-charge.ticks,20)+" s");
		} else if (rod) hint(owner,"Get outside and seal the cell!");
		else {
			ACTIVE.remove(owner);
			if (data.discoverRealmMemory(COMPLETE)) reward(owner,data);
		}
		return true;
	}

	private static boolean inside(BlockPos p) {
		return p.getX()>=1387 && p.getX()<=1395 && p.getZ()>=-3428 && p.getZ()<=-3420;
	}

	private static boolean outside(BlockPos p) {
		return p.getX()>=1383 && p.getX()<=1385 && p.getZ()>=-3428 && p.getZ()<=-3418;
	}

	private static boolean nearby(BlockPos p) {
		return p.getY()>=80 && p.getY()<=82 && (inside(p) || outside(p)
				|| p.getX()==1386 && p.getZ()>=-3425 && p.getZ()<=-3423);
	}

	private static boolean intact(Level level) {
		if (!level.hasChunk(ROD.getX()>>4,ROD.getZ()>>4) || !level.hasChunk(SWITCH.getX()>>4,SWITCH.getZ()>>4)) return false;
		var latch=level.getBlockState(SWITCH);
		return latch.is(Blocks.STONE_BUTTON) && latch.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
				&& latch.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.WEST
				&& level.getBlockState(SWITCH.east()).is(Blocks.IRON_BLOCK)
				&& level.getBlockState(ROD).is(Blocks.END_ROD) && level.getBlockState(ROD.below()).is(Blocks.GOLD_BLOCK);
	}

	private static boolean allowed(ServerPlayer player) {
		var level=player.level();
		return TemporalClocks.worldAdvances(level.getServer()) && OrangeInquiry.allowed(player,ROD)
				&& level.getWorldBorder().isWithinBounds(SWITCH) && !AmethystDampening.isDampenedAt(level,SWITCH)
				&& !PowerProtection.isSafeZone(level,LATCH) && PowerProtection.mayRitual(player,level,SWITCH)
				&& PowerProtection.mayRitual(player,level,player.blockPosition());
	}

	static boolean charging(ServerPlayer owner) { return ACTIVE.containsKey(owner); }

	public static void clear(MinecraftServer server) {
		ACTIVE.keySet().removeIf(p -> p.level().getServer()==server);
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var owner=entry.getKey();
			if (owner.level().getServer()!=server) continue;
			if (owner.hasDisconnected() || server.getPlayerList().getPlayer(owner.getUUID())!=owner
					|| !owner.isAlive() || owner.isRemoved()) {
				it.remove();
				continue;
			}
			int age=++entry.getValue().ticks;
			if (owner.isSpectator() || RealmAtlas.of(owner.level())!=RealmAtlas.BETWEEN || !nearby(owner.blockPosition())
					|| !TemporalClocks.worldAdvances(server) || !MagicUseGate.ongoingAllowed(owner)
					|| MindSessionManager.blocksOrdinaryMagic(owner.getUUID()) || !intact(owner.level())
					|| age%10==0 && !allowed(owner)) {
				it.remove();
				hint(owner,"The link broke. Charge the rod again.");
			} else if (age>=LOST) {
				it.remove();
				sound(owner,CORE,SoundEvents.FIRE_EXTINGUISH,.54F,.68F);
				hint(owner,"Too late. The Darkness escaped. Charge the rod again.");
			} else {
				if (age==READY || age%3==0) orbit(owner,age);
				if (age==40) sound(owner,CORE,SoundEvents.SCULK_BLOCK_SPREAD,.48F,.65F);
				if (age==READY) sound(owner,LATCH,SoundEvents.BELL_BLOCK,.68F,.68F);
				if (age>=READY && age%20==0)
					hint(owner,"Seal it now! West hallway · "+((LOST-age)/20)+" s");
			}
		}
	}

	private static void reward(ServerPlayer player,PlayerPowers.PlayerPowersData data) {
		var shields=MagicShieldManager.global();
		long now=player.level().getServer().getTickCount();
		var id=player.getUUID();
		String result;
		if (!shields.active(id,now) && shields.raise(id,id,20,now+600,false,false)) {
			result="A forcefield holds 20 damage for 30 seconds.";
		} else {
			int before=data.energy();
			if (data.regenerateEnergy(40)) PowersPackets.syncTo(player);
			result="Your forcefield is unchanged. Recovered "+(data.energy()-before)+" energy.";
		}
		sound(player,LATCH,SoundEvents.IRON_TRAPDOOR_CLOSE,.72F,.75F);
		sound(player,CORE,SoundEvents.BEACON_POWER_SELECT,.5F,1.24F);
		player.sendSystemMessage(Component.literal("Sunspire · The latch caught. The Darkness stayed with the battery. "
				+result).withColor(0xFFD268));
	}

	private static void orbit(ServerPlayer player,int age) {
		double spin=age*.16;
		for (int i=0;i<3;i++) {
			double angle=spin+i*(Math.PI*2/3);
			boolean dark=age>=READY || age>=40 && i==0;
			double radius=dark?.61:.44;
			var fx=dark?ParticleTypes.SMOKE:ParticleTypes.SMALL_FLAME;
			player.connection.send(new ClientboundLevelParticlesPacket(fx,true,false,
					CORE.x+radius*Math.cos(angle),CORE.y+.27*Math.sin(angle*2),CORE.z+radius*Math.sin(angle),
					.023F,.035F,.023F,.005F,dark?4:2));
			// The two rods are four blocks apart. Three strands climb to the ceiling,
			// then reverse direction as the hunters descend on the abandoned charge.
			double travel=((age+i*12)%36)/36.;
			double height=.32+3.32*(dark?1-travel:travel);
			double width=.35+.86*Math.sin(Math.PI*travel);
			var start=CORE.add(width*Math.cos(angle),height,width*Math.sin(angle));
			var end=CORE.add(width*Math.cos(angle+1.2),height+(dark?-.3:.3),width*Math.sin(angle+1.2));
			var trail=new TrailParticleOption(end,dark?0x12100E:0xFFAA26,13);
			player.connection.send(new ClientboundLevelParticlesPacket(trail,true,false,
					start.x,start.y,start.z,.045F,.045F,.045F,0,3));
		}
	}

	private static void sound(ServerPlayer player,Vec3 at,SoundEvent event,float volume,float pitch) {
		player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event),
				SoundSource.BLOCKS,at.x,at.y,at.z,volume,pitch,player.getRandom().nextLong()));
	}

	private static void hint(ServerPlayer player,String text) {
		player.sendSystemMessage(Component.literal(text).withColor(0xFFD268),true);
	}
}
