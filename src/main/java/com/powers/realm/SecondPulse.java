package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.PowersItems;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A personal decision beside the old cistern. A guest can accept healing without taking either oath. */
public final class SecondPulse {
	static final BlockPos DESK=new BlockPos(1172,65,-2925);
	static final BlockPos HEART=new BlockPos(1195,56,-2928);
	static final BlockPos GOLD=HEART.offset(-1,-1,-3), DARK=HEART.offset(-1,-1,3);
	static final BlockPos PAD=GOLD.offset(-2,-1,-2);
	static final String HEARD="bellwake_pulse_heard", BRACED="bellwake_pulse_gold", DRAWN="bellwake_pulse_dark";
	private static final String TITLE="The Second Pulse · ";
	private static final String ENTRY="Sunspire infirmary · Take the stairs under the grain hoist at "+DESK.offset(1,-1,-3).toShortString()+".";
	private static final String ORDER="Face the heart from the stairs.\n"
			+"Left · Gold steadies the ward. Regeneration II for 30s. One ally in sight can share it by crouching on lapis (same team or both unteamed).\n"
			+"Right · Obsidian grants Strength II for 90s. You glow through walls for 30s.\n"
			+"Choose once. Yellow Crystal in offhand, main hand empty. Crouch and use your block. You keep the crystal.";

	private SecondPulse() {}

	public static boolean started(List<String> log) {
		return log.contains(HEARD);
	}

	static String invitation(List<String> log) {
		if (log.contains(BRACED) || log.contains(DRAWN)) return "";
		return "\nBring a Yellow Crystal to the infirmary. Read the night watch’s lectern by the grain hoist at "
				+DESK.toShortString()+" with an empty main hand.";
	}

	public static String guide(List<String> log) {
		if (log.contains(BRACED)) return TITLE+"You held the ward. The watchkeeper’s pulse settled. A hand reached for the next cot.";
		if (log.contains(DRAWN)) return TITLE+"You drew the strain into yourself. The watchkeeper slept. Every sentry saw you leave.";
		if (started(log)) return ENTRY+"\n"+ORDER;
		return TITLE+"Bring a Yellow Crystal. From Sunspire’s return gate walk north to Z −2928, then east under the grain hoist. "
				+"Descend and use the redstone heart at "+HEART.toShortString()+" with an empty main hand.";
	}

	private static boolean intact(Level level) {
		// The instruments straddle one chunk boundary. Never load the other half on a click.
		return level.hasChunk(GOLD.getX()>>4,GOLD.getZ()>>4) && level.hasChunk(DARK.getX()>>4,DARK.getZ()>>4)
				&& level.getBlockState(HEART).is(Blocks.REDSTONE_BLOCK)
				&& level.getBlockState(HEART.below()).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
				&& level.getBlockState(GOLD).is(Blocks.GOLD_BLOCK) && level.getBlockState(DARK).is(Blocks.OBSIDIAN)
				&& level.getBlockState(PAD).is(Blocks.LAPIS_BLOCK);
	}

	/** HarbourOrders sends only main-hand block taps. Both sides reserve Yellow around the controls
	 * so a missed block does not dispatch a normal size change instead. */
	static boolean use(Player player,BlockPos pos) {
		boolean desk=DESK.equals(pos);
		if (!desk && (pos.getX()<1189 || pos.getX()>1197 || pos.getY()<54 || pos.getY()>61
				|| Math.abs(pos.getZ()+2928)>6)) return false;
		var main=player.getMainHandItem();
		boolean yellow=main.is(PowersItems.YELLOW_CRYSTAL) || main.isEmpty() && player.getOffhandItem().is(PowersItems.YELLOW_CRYSTAL);
		if (!yellow && (!main.isEmpty() || !desk && !HEART.equals(pos) && !GOLD.equals(pos) && !DARK.equals(pos))) return false;
		var level=player.level();
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		if (desk ? !level.getBlockState(pos).is(Blocks.LECTERN) : !intact(level)) return false;
		if (!(player instanceof ServerPlayer p) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		if (!main.isEmpty()) return tell(p,"Put the Yellow Crystal in your offhand. Leave your main hand empty.");
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (log.contains(BRACED) || log.contains(DRAWN)) return tell(p,guide(log));
		if (desk) return tell(p,"Night watch · He asked us to cut the wire. His heart missed a beat the instant we lifted it.\n"+guide(log));
		if (!visible(p,pos) || !HEART.equals(pos) && !OrangeInquiry.allowed(p,HEART)) return true;
		if (HEART.equals(pos)) {
			if (data.discoverRealmMemory(HEARD)) {
				tone(p,SoundEvents.WARDEN_HEARTBEAT,.84F);
				return tell(p,"Watchkeeper · I let the Darkness in to hear it crossing the wall. Yellow keeps it at my heart. "
						+"Steady the ward, or take my watch.\n"+ORDER);
			}
			return tell(p,guide(log));
		}
		boolean gold=GOLD.equals(pos);
		if (!started(log) || !yellow || !p.isShiftKeyDown() || !gold && !DARK.equals(pos)) return tell(p,guide(log));
		if (!TestingOverrides.cooldownsDisabled(p.getUUID()) && p.getCooldowns().isOnCooldown(p.getOffhandItem()))
			return tell(p,"Let the Yellow Crystal recover before choosing.");
		if (!data.discoverRealmMemory(gold?BRACED:DRAWN)) return true;
		if (gold) {
			restore(p);
			var guest=patient(p);
			if (guest!=null) {
				restore(guest);
				tell(guest,"The other cot is warm. You share Regeneration II for 30s. Your own choice remains yours.");
			}
			return tell(p,guide(data.realmMemories())+(guest==null?" Regeneration II for 30s.":" Both of you share Regeneration II for 30s."));
		}
		p.addEffect(PowerStatusEffects.hidden(MobEffects.STRENGTH,1800,1,false,true));
		p.addEffect(PowerStatusEffects.hidden(MobEffects.GLOWING,600,0,false,true));
		trace(p,DARK,0x342936);
		tone(p,SoundEvents.SCULK_BLOCK_SPREAD,.78F);
		return tell(p,guide(data.realmMemories())+" Strength II for 90s. Glowing for 30s.");
	}

	private static boolean visible(ServerPlayer player,BlockPos pos) {
		var from=player.getEyePosition();
		var to=Vec3.atCenterOf(pos);
		var level=player.level();
		return LoadedChunks.insideWorld(level,new AABB(from,to))
				&& level.clip(new ClipContext(from,to,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player)).getBlockPos().equals(pos);
	}

	private static ServerPlayer patient(ServerPlayer caster) {
		var level=caster.level();
		if (!PowerProtection.mayRitual(caster,level,PAD)) return null;
		for (var guest:level.players()) {
			if (guest==caster || !guest.isAlive() || guest.isSpectator() || !guest.isShiftKeyDown()
					|| !guest.blockPosition().below().equals(PAD) || guest.isPassenger() || !guest.onGround()
					|| !caster.isAlliedTo(guest) && (caster.getTeam()!=null || guest.getTeam()!=null)
					|| !caster.hasLineOfSight(guest) || !OrangeInquiry.allowed(guest,PAD)) continue;
			if (PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.RITUAL,level,guest.blockPosition(),
					caster.getUUID(),guest.getUUID()))) return guest;
		}
		return null;
	}

	private static void restore(ServerPlayer player) {
		player.addEffect(PowerStatusEffects.hidden(MobEffects.REGENERATION,600,1,false,true));
		trace(player,GOLD,0xFFD055);
		tone(player,SoundEvents.AMETHYST_BLOCK_CHIME,1.14F);
	}

	private static void trace(ServerPlayer p,BlockPos source,int colour) {
		var from=Vec3.atCenterOf(source).add(0,.6,0);
		var pulse=new TrailParticleOption(p.getEyePosition().add(0,-.42,0),colour,18);
		p.connection.send(new ClientboundLevelParticlesPacket(pulse,true,false,from.x,from.y,from.z,.1F,.05F,.1F,0,9));
	}

	private static void tone(ServerPlayer p,SoundEvent sound,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),SoundSource.BLOCKS,
				HEART.getX()+.5,HEART.getY()+.5,HEART.getZ()+.5,.72F,pitch,p.getRandom().nextLong()));
	}

	private static boolean tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(ColourKingdom.YELLOW.colour()));
		return true;
	}
}
