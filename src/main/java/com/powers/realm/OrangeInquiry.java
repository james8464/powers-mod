package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.fx.PowerFx;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.AmethystDampening;
import com.powers.power.MagicUseGate;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

/** A private inquiry on the avenue. Each front door gives one witness, in any order. */
public final class OrangeInquiry {
	static final BlockPos LECTERN=new BlockPos(798,92,-4516);
	static final String COMPLETE="bellwake_orange_seal";
	private static final String TITLE="The Missing Seal · ";
	private static final String RECORD="The Warden’s note, pressed backwards into the blotter\n"
			+"I mended my seal with a ferry nail. Darkness bled down the shank into the wax. "
			+"By the time the seal went missing, I’d stamped a parcel for every house.\n"
			+"Stand beside this lectern and raise Forcefield to shelter players inside the hall. Crouch to decline.\n"
			+"The smith’s account · Brush the throne copper in Emberwatch at "+SevenFares.copper(ColourKingdom.RED)+".\n"
			+"Two neighbours were taken to Glass Wood. Follow the path north from 814, 80, -4541 and brush the bell.";

	private record Witness(BlockPos door,String key,String reply) {}
	private static Witness at(int x,int y,int z,String name,String line) {
		return new Witness(new BlockPos(x,y,z),"bellwake_orange_"+name,line);
	}
	private static final Witness[] STREET={
			at(894,77,-4526,"weaver","Weaver · I wrapped six bolts in white linen. Each came back with one black thread, right under the wax."),
			at(894,77,-4506,"grower","Citrus grower · I took the Warden a basket of apples. He tipped it out to search the straw for his seal."),
			at(860,79,-4526,"clockmaker","Clockmaker · He wanted the seal fixed before the tide turned. I told him a ship’s nail would split the handle."),
			at(860,79,-4506,"apothecary","Apothecary · The first three sick folk all had the same mark. A little black sun on the thumb they used to break the wax."),
			at(828,79,-4526,"painter","Painter · I painted that little sun above the Warden’s desk. Last night someone cut the canvas out of the frame."),
			at(828,79,-4506,"baker","Baker · My flour came late. The boy swore the bag was moving. I heard it too, scratching at the seal.")
	};

	private OrangeInquiry() {}

	private static int heard(List<String> log) {
		int n=0;
		for (var witness:STREET) if (log.contains(witness.key)) n++;
		return n;
	}

	public static boolean started(List<String> log) {
		return log.contains(COMPLETE) || heard(log)>0;
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return TITLE+RECORD;
		return TITLE+switch (heard(log)) {
			case 0 -> "Go west from the tulip bridge to the avenue at 894, 77, -4516. "
					+"Crouch and use a closed front door with an empty main hand. Ask two neighbours.";
			case 1 -> "One more witness. Crouch and use a different closed door with an empty main hand. Try "
					+(log.contains(STREET[0].key)?STREET[1]:STREET[0]).door.toShortString()+".";
			default -> "Follow the avenue west to the Warden’s hall. Take both flights upstairs and brush the lectern at "
					+LECTERN.toShortString()+".";
		};
	}

	/** HarbourOrders already checks the main hand. Match the gesture on both sides to keep the door shut. */
	static boolean use(Player player,BlockPos pos) {
		boolean desk=LECTERN.equals(pos);
		if (!desk && (pos.getZ()!=-4526 && pos.getZ()!=-4506 || !player.isShiftKeyDown()
				|| !player.getMainHandItem().isEmpty())) return false;
		var level=player.level();
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		if (desk) {
			if (!player.getMainHandItem().is(Items.BRUSH) || !level.getBlockState(pos).is(Blocks.LECTERN)) return false;
			if (player instanceof ServerPlayer reader && allowed(reader,pos)) read(reader);
			return true;
		}
		for (var witness:STREET) {
			var door=witness.door;
			if (!door.equals(pos) && !door.above().equals(pos)) continue;
			var lower=level.getBlockState(door);
			if (!DoorBlock.isWoodenDoor(lower) || lower.getValue(DoorBlock.OPEN)
					|| lower.getValue(DoorBlock.HALF)!=DoubleBlockHalf.LOWER
					|| !lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER).equals(level.getBlockState(door.above()))) return false;
			if (player instanceof ServerPlayer reader && allowed(reader,door)) knock(reader,witness);
			return true;
		}
		return false;
	}

	static boolean allowed(ServerPlayer player,BlockPos pos) {
		return !GlobalTimeStopManager.rejectIfStopped(player) && !MagicUseGate.timeLocked(player)
				&& !MindSessionManager.blocksOrdinaryMagic(player.getUUID()) && !AmethystDampening.update(player)
				&& !PowerProtection.isSafeZone(player.level(),player.position()) && siteAllowed(player,pos);
	}

	/** Additional sites in the same interaction share the caster check. */
	static boolean siteAllowed(ServerPlayer player,BlockPos pos) {
		var level=player.level();
		return !AmethystDampening.isDampenedAt(level,pos) && level.getWorldBorder().isWithinBounds(pos)
				&& !PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos)) && PowerProtection.mayRitual(player,level,pos);
	}

	/** A fresh personal cast can use the hall instead of the usual two-block sharing circle.
	 * Once selected, even an empty or protected hall must not fall back to proximity sharing. */
	public static boolean shelter(ServerPlayer caster,Predicate<ServerPlayer> raise) {
		var feet=caster.blockPosition();
		if (feet.getY()!=LECTERN.getY() || Math.abs(feet.getX()-LECTERN.getX())>1
				|| Math.abs(feet.getZ()-LECTERN.getZ())>1 || feet.equals(LECTERN)) return false;
		var level=caster.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !caster.onGround() || caster.isPassenger()
				|| !caster.isAlive() || caster.isSpectator() || !LoadedChunks.contains(level,LECTERN)
				|| !level.getBlockState(LECTERN).is(Blocks.LECTERN)
				|| !PlayerPowers.get(caster).realmMemories().contains(COMPLETE)) return false;
		if (!allowed(caster,LECTERN) || !PowerProtection.mayRitual(caster,level,feet)) return true;
		int count=0;
		long tick=level.getServer().getTickCount();
		for (ServerPlayer guest:level.players()) {
			if (guest==caster || !inside(guest.blockPosition()) || !guest.isAlive() || guest.isSpectator()
					|| guest.isShiftKeyDown() || MagicShieldManager.global().active(guest.getUUID(),tick)) continue;
			var pos=guest.blockPosition();
			if (!level.getWorldBorder().isWithinBounds(pos) || PowerProtection.isSafeZone(level,guest.position())
					|| AmethystDampening.blocksPowerImpact(guest) || AmethystDampening.isDampenedAt(level,pos)
					|| !PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.RITUAL,level,pos,
							caster.getUUID(),guest.getUUID()))) continue;
			if (raise.test(guest)) count++;
		}
		if (count>0) {
			PowerFx.beam(level,new Vec3(808.9,80.15,-4515.95),new Vec3(808.9,80.15,-4514.05),
					PowerFx.dust(0xFFAB32,.95F),12);
			tell(caster,"The Warden’s seal shelters "+count+(count==1?" guest.":" guests."));
		}
		return true;
	}

	// WardenHouse faces east. Only the recessed entry and two enclosed bays project past the east wall.
	private static boolean inside(BlockPos pos) {
		int x=pos.getX(),y=pos.getY(),z=pos.getZ();
		if (y<80 || y>96 || x<789 || x>808 || z< -4527 || z> -4504) return false;
		if (x<=806) return true;
		return y<=83 && z>=-4517 && z<=-4514
				|| (y>=86 && y<=90 || y>=92) && z>=-4519 && z<=-4512;
	}

	private static void knock(ServerPlayer reader,Witness witness) {
		var data=PlayerPowers.get(reader);
		if (!data.discoverRealmMemory(witness.key)) return;
		var at=Vec3.atCenterOf(witness.door);
		reader.connection.send(new ClientboundSoundPacket(
				BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.WOODEN_DOOR_CLOSE),
				SoundSource.BLOCKS,at.x,at.y+.5,at.z,.45F,1.35F,reader.getRandom().nextLong()));
		var log=data.realmMemories();
		tell(reader,witness.reply+(heard(log)<=2?"\n"+guide(log):""));
	}

	private static void read(ServerPlayer reader) {
		var data=PlayerPowers.get(reader);
		var log=data.realmMemories();
		if (heard(log)<2) {
			tell(reader,guide(log));
			return;
		}
		if (!data.discoverRealmMemory(COMPLETE)) return;
		reader.removeEffect(MobEffects.WITHER);
		reader.addEffect(PowerStatusEffects.hidden(MobEffects.RESISTANCE,1200,0,true,true));
		tell(reader,TITLE+RECORD+"\nThe wax crumbles. Wither clears. Resistance I for one minute.");
	}

	private static void tell(ServerPlayer reader,String message) {
		reader.sendSystemMessage(Component.literal(message).withColor(ColourKingdom.ORANGE.colour()));
	}
}
