package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The copyist's margin note and the exile's account can be found in either order. */
public final class WitnessLesson {
	public static final BlockPos POST=new BlockPos(-4,70,-3126), DESK=new BlockPos(813,72,-3124);
	public static final String LODGE="violet_footfall", CROWN="exile_empty_crown";
	private static final String STEP="When the First Vessel tries to steal your power, keep him in your sights within 12 blocks. "
			+"Empty your main hand before the warning. Jump just before release. The step and spyglass share ten seconds of recovery.";
	private static final String LIGHT="At the Hub, between Violet and Red, touch the copper beneath the balcony lamp at "
			+POST.toShortString()+" empty-handed.";
	private static final String BED="At Yellow’s camp turn west at 834, 86, -3147. Go down past the logs. "
			+"Turn south at 807, 74, -3136. Touch the carved sandstone beside the bed at "+DESK.toShortString()+" empty-handed.";

	private WitnessLesson() {}

	public static boolean learned(List<String> log) {
		return log.contains(LODGE) && log.contains(CROWN) && log.contains(StolenFace.COMPLETE);
	}

	public static String guide(List<String> log) {
		if (!log.contains(LODGE)) return LIGHT;
		if (!log.contains(CROWN)) return BED;
		if (!log.contains(StolenFace.COMPLETE)) return StolenFace.guide(log);
		return STEP;
	}

	static boolean use(Player who,BlockPos pos) {
		boolean lamp=POST.equals(pos);
		if ((!lamp && !DESK.equals(pos)) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)) return false;
		var other=lamp?pos.above():pos.east().above();
		if (!(who instanceof ServerPlayer p)) return true;
		var l=p.level();
		if (!LoadedChunks.contains(l,pos) || !LoadedChunks.contains(l,other)
				|| !l.getBlockState(pos).is(lamp?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.CHISELED_SANDSTONE)
				|| !l.getBlockState(other).is(lamp?Blocks.LANTERN:Blocks.POTTED_ORANGE_TULIP)) return false;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos) || !OrangeInquiry.siteAllowed(p,other)) return true;
		var data=PlayerPowers.get(p);
		if (data.discoverRealmMemory(lamp?LODGE:CROWN)) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,Vec3.atCenterOf(pos),lamp?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BOOK_PAGE_TURN.value(),lamp?.84F:.74F);
		}
		String line=lamp?"In the margin · “I leapt from the sill. My other self waited until my boots hit the boards.”"
				:"Under the pillow · “He wore my crown to court. The only thing he couldn’t steal was the step I hadn’t taken.”";
		p.sendSystemMessage(Component.literal(line).withColor(lamp?0xE2C0FF:0xFFCD79)
				.append(Component.literal("\n"+guide(data.realmMemories())).withColor(0xECE6CE)));
		return true;
	}
}
