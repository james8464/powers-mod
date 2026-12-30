package com.powers.realm;

import com.powers.StillMirrorBlock;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.SevenPrisms;
import com.powers.realm.worldgen.StillSea;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.powers.realm.ColourKingdom.BLUE;
import static com.powers.realm.ColourKingdom.RED;

/** Two accounts of the crossing, written on opposite sides of the waterline. */
public final class SecondColour {
	public static final String READ="bellwake_sea_prism_red", COMPLETE="bellwake_sea_prism_blue";
	static final BlockPos CRIMSON=new BlockPos(70,107,938), AZURE=new BlockPos(70,46,938);
	private static final String ROUTE="On the Still Sea, face east at 40, 65, 938. Aim a plain spyglass at ";
	private static final String LOWER="the light blue prism in the mirror, just above the reflected green one.";
	private static final String COUNTER="Crouch with Blue against the First Vessel’s fireball, or Red against his ice. "
			+"Reversing a gift cools both crystals for ten seconds.";

	private SecondColour() {}

	public static String guide(List<String> log) {
		if (!log.contains(StillSeaTrial.COMPLETE)) return "Dive from Indigo’s tower first. In the Still Sea, hold still for three seconds with an empty hand.";
		if (!log.contains(COMPLETE)) return ROUTE+(log.contains(READ)?LOWER:"the top red prism.");
		for (var k:List.of(RED,BLUE)) if (!log.contains(SevenFares.key(k)))
			return "You read both sides. Brush the copper before the throne in "+k.capital()+" at "+SevenFares.copper(k)
					+". You need both Red and Blue rubbings to reverse a gift.";
		return COUNTER;
	}

	static ColourKingdom opposite(ColourKingdom k,List<String> log) {
		if (k!=RED && k!=BLUE || !log.contains(COMPLETE)
				|| !log.contains(SevenFares.key(RED)) || !log.contains(SevenFares.key(BLUE))) return null;
		return k==RED?BLUE:RED;
	}

	/** Called only for an active, plain spyglass, on the Star sight cadence. */
	static boolean observe(ServerPlayer p,PlayerPowers.PlayerPowersData data) {
		var feet=p.blockPosition();
		if (feet.getX()<30 || feet.getX()>53 || feet.getZ()<929 || feet.getZ()>946
				|| Math.abs(p.getY()-StillSea.PLANE)>.04 || !p.onGround() || p.isPassenger() || p.getAbilities().flying
				|| RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return false;
		var log=data.realmMemories();
		if (!log.contains(StillSeaTrial.COMPLETE) || log.contains(COMPLETE)) return false;
		var eye=p.getEyePosition();
		var look=p.getLookAngle();
		boolean lower=log.contains(READ);
		var stone=lower?AZURE:CRIMSON;
		var hit=facet(eye,look,stone);
		if (hit==null) {
			if (look.x>.3) PowerMessages.overlay(p,Component.literal(lower?"Find "+LOWER:"Study the top red prism."));
			return false;
		}
		var l=p.level();
		var centre=BlockPos.containing(hit);
		if (!LoadedChunks.insideWorld(l,new AABB(eye,hit)) || !LoadedChunks.contains(l,stone)
				|| !l.getBlockState(feet.below()).is(StillMirrorBlock.surface().getBlock())
				|| !SevenPrisms.matchesFacet(stone,l.getBlockState(stone))
				|| !OrangeInquiry.allowed(p,feet.below()) || !OrangeInquiry.allowed(p,centre)
				|| !PowerProtection.mayRitual(p,l,feet)) return false;
		// DDA visits every crossed tile, including both edges of the one-block
		// glass sheet. Removing the sheet must break the lower reading too.
		boolean open=BlockGetter.traverseBlocks(eye,hit,l,(world,pos)->{
			var state=world.getBlockState(pos);
			if (pos.getX()==stone.getX()) return SevenPrisms.matchesFacet(pos,state);
			if (lower && pos.getY()==StillSea.PLANE-1) return state.is(StillMirrorBlock.surface().getBlock())?null:Boolean.FALSE;
			return state.isAir()?null:Boolean.FALSE;
		},ignored->Boolean.FALSE);
		if (!open || !data.discoverRealmMemory(lower?COMPLETE:READ)) return false;
		light(p,eye.add(look.scale(3)),lower);
		String line=lower ? "An older hand drew a blue knot under the red. The first guard may have worn Blue. The signature washed away. "
				+guide(data.realmMemories())
				: "The last guard tied a red knot in the ferry rope. The next line runs under the water. Find "+LOWER;
		p.sendSystemMessage(Component.literal("Second colour · ").withColor(lower?0x92D7FF:0xFF9278)
				.append(Component.literal(line).withColor(0xFAEBD7)));
		return true;
	}

	static Vec3 facet(Vec3 eye,Vec3 look,BlockPos stone) {
		if (!(look.x>.2)) return null;
		double t=(stone.getX()+.001-eye.x)/look.x;
		if (!(t>0 && t<64)) return null;
		var hit=eye.add(look.scale(t));
		return Math.abs(hit.z-stone.getZ()-.5)<5.5 && Math.abs(hit.y-stone.getY()-.5)<1.5?hit:null;
	}

	private static void light(ServerPlayer p,Vec3 near,boolean lower) {
		for (var k:ColourKingdom.ALL) {
			int y=CRIMSON.getY()-6*k.ordinal();
			var edge=new Vec3(CRIMSON.getX()-.4,(lower?129-y:y)+.5,CRIMSON.getZ()+.5);
			var from=lower?edge:near;
			var ray=new TrailParticleOption(lower?near:edge,k.colour(),25+3*k.ordinal());
			p.connection.send(new ClientboundLevelParticlesPacket(ray,false,true,from.x,from.y,from.z,.05F,.05F,.05F,0,5));
		}
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(
				lower?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BELL_BLOCK),SoundSource.BLOCKS,
				near.x,near.y,near.z,.63F,lower?1.31F:.72F,p.getRandom().nextLong()));
	}
}
