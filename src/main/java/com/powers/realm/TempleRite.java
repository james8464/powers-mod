package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.crystals.RealmWaystep;
import com.powers.mind.MindSessionManager;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import com.powers.PowerStatusEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Footsteps in the temple are personal. A second pilgrim may learn a different colour at the same time. */
public final class TempleRite {
	public static final String COMPLETE = "bellwake_seven_lights";
	public static final BlockPos DAIS = new BlockPos(-181,92,-4519);
	private static final BlockPos[] RING = {
			DAIS.west(10), DAIS.offset(-6,0,-8), DAIS.offset(2,0,-10), DAIS.offset(10,0,-6),
			DAIS.offset(10,0,6), DAIS.offset(2,0,10), DAIS.offset(-6,0,8)
	};

	private TempleRite() {}

	public static BlockPos feet(ColourKingdom city) {
		return RING[city.ordinal()];
	}

	public static String key(ColourKingdom city) {
		return "bellwake_prism_"+city.id();
	}

	public static Block colour(ColourKingdom city) {
		return switch(city) {
			case RED -> Blocks.CONCRETE.red();
			case ORANGE -> Blocks.CONCRETE.orange();
			case YELLOW -> Blocks.CONCRETE.yellow();
			case GREEN -> Blocks.CONCRETE.lime();
			case BLUE -> Blocks.CONCRETE.lightBlue();
			case INDIGO -> Blocks.CONCRETE.blue();
			case VIOLET -> Blocks.CONCRETE.purple();
		};
	}

	private static String account(ColourKingdom city) {
		return switch(city) {
			case RED -> "The gatekeeper took the first watch. His fire kept the road open.";
			case ORANGE -> "The shipwright built a second ferry. She knew the first would burn.";
			case YELLOW -> "At the third stroke, a bolt split the iron chain. Both boats were free.";
			case GREEN -> "We carried the wounded ashore. The healer had a name for every scar.";
			case BLUE -> "When the water froze, I heard my father singing under the ice.";
			case INDIGO -> "I tied our wrists together. If I forgot her face, the knot would hold.";
			case VIOLET -> "She cut the rope to save me. I kept my end. I still do.";
		};
	}

	public static String guide(List<String> log) {
		if (!log.contains(RealmWaystep.EMBER_ARRIVAL))
			return "The door recognises travellers from Blue. Brush the lapis lid at −1214, 77, −2252 and walk through the violet gate.";
		if (log.contains(COMPLETE)) return log.contains(TempleDoor.ECHO)
				? "Seven escaped. The eighth shadow stayed with you. "+SevenFares.journal(log)
				: "Walk out through the east door. Listen for the eighth.";
		for (var k : ColourKingdom.ALL) if (!log.contains(key(k))) {
			var at=feet(k);
			return "From the lodge turn west at Z −4519. Step on the lodestone at −146, 90, −4519. "
					+"Stand on the grey centre of "+k.colourName()+" at "+at.toShortString()+". Leave amethyst behind.";
		}
		return "Stand on the white dais at −181, 92, −4519. Face east. Watch the door.";
	}

	/** One-block inlays can be crossed in four ticks at a sprint. Check along with movement. */
	public static void step(ServerPlayer player) {
		if (Math.abs(player.getZ()+4518.5)>=11 || player.getX() < -191 || player.getX() >= -145) return;
		if (player.getX()>=-146) TempleDoor.visit(player);
		else if (player.blockPosition().getX()==TempleDoor.CENTRE.getX()) TempleDoor.crossing(player);
		else visit(player);
	}

	static void visit(ServerPlayer player) {
		BlockPos pos=player.blockPosition();
		if (pos.getY()!=92 || Math.abs(pos.getX()+181)>10 || Math.abs(pos.getZ()+4519)>10) return;
		boolean throne=pos.equals(DAIS);
		ColourKingdom station=null;
		if (!throne) {
			for (var city : ColourKingdom.ALL) if (pos.equals(feet(city))) station=city;
			if (station==null) return;
		}
		var level=player.level();
		if (!player.isAlive() || !player.onGround() || player.isSpectator() || player.getAbilities().flying || player.isFallFlying()
				|| player.isPassenger() || player.isVehicle() || Math.abs(player.getY()-92)>.02
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !GlobalTimeStopManager.mayAct(player)
				|| MindSessionManager.blocksOrdinaryMagic(player.getUUID())) return;
		var data=PlayerPowers.get(player);
		var log=data.realmMemories();
		if (!log.contains(RealmWaystep.EMBER_ARRIVAL) || log.contains(COMPLETE)
				|| !throne && log.contains(key(station))) return;
		var floor=pos.below();
		if (!LoadedChunks.contains(level,floor) || !level.getBlockState(floor).is(Blocks.SMOOTH_STONE)
				|| !LoadedChunks.contains(level,floor.east())
				|| !level.getBlockState(floor.east()).is(throne ? Blocks.QUARTZ_BLOCK : colour(station))
				|| AmethystDampening.blocksPowerImpact(player) || AmethystDampening.isDampenedAt(level,pos)) return;
		int count=0;
		for (var city : ColourKingdom.ALL) if (log.contains(key(city))) count++;
		if (!throne) {
			if (!data.discoverRealmMemory(key(station))) return;
			PowerFx.sound(level,Vec3.atCenterOf(pos),SoundEvents.AMETHYST_BLOCK_CHIME,.6F,.7F+.12F*station.ordinal());
			PowerFx.coloredBurst(level,Vec3.atCenterOf(pos),station.colour(),9,.28);
			player.sendSystemMessage(Component.literal(station.colourName()+" · "+(count+1)+"/7 · "+account(station))
					.withColor(station.colour()));
			if (count==0) player.sendSystemMessage(Component.literal(
					"To use each counter, first brush the copper at its kingdom’s throne."));
			player.sendSystemMessage(KingdomAnswers.lesson(station));
			if (count==6) player.sendSystemMessage(Component.literal("All seven spoke. Stand on the white stone between them and face the door."));
		} else if (count==7) {
			boolean started=TempleFlight.release(player);
			// A late chunk must not consume the one opportunity to start the flight.
			if (!started && !TempleFlight.playing(level.getServer())) return;
			if (!data.discoverRealmMemory(COMPLETE)) return;
			player.addEffect(PowerStatusEffects.hidden(MobEffects.ABSORPTION,2400,0,false,true));
			player.sendSystemMessage(Component.literal("The Eighth Fare · Seven names in the ledger. Eight shadows leaving the boat. "
					+ "The watchman marked the last one as mine. Listen on your way out.").withColor(0xF2DAAC));
			if (started) PowerFx.sound(level,Vec3.atCenterOf(DAIS),SoundEvents.SCULK_SHRIEKER_SHRIEK,.36F,.74F);
		}
	}
}
