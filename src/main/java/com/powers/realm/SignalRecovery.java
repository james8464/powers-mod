package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The Signal School's upper circuit takes a single dose only after a wounded patient responds. */
final class SignalRecovery {
	static final BlockPos CONSOLE=new BlockPos(77,119,-4536);
	static final BlockPos PLATE=new BlockPos(79,119,-4534);
	private static final BlockPos RECORD=new BlockPos(82,119,-4536);
	private static final String NOTE="Night register · Year 103\n"
			+"The clock has kept our archivist alive for a century. The cut on her thumb is a month old.\n"
			+"We built a second circuit above the stacks. I was reaching for the switch when she took my hand. "
			+"She wanted to know whose memories she would wake up with.\n"
			+"I took the spare coil out. She gave the signal herself.\n"
			+"Morning shift · She turned six pages. She corrected my spelling on three.";
	private static final BlockPos LAMP=PLATE.below();
	private static final String HOW="Stand on the black plate. Use one redstone dust on the copper to mend up to four hearts. Crouch to let a friend treat you.";

	private SignalRecovery() {}

	static boolean use(Player player,BlockPos pos) {
		if ((!CONSOLE.equals(pos) && !RECORD.equals(pos)) || player.isSpectator() || !player.isAlive()) return false;
		var held=player.getMainHandItem();
		if (!held.isEmpty() && !held.is(Items.REDSTONE)) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.hasChunk(PLATE.getX()>>4,PLATE.getZ()>>4)) return false;
		var state=level.getBlockState(pos);
		if (RECORD.equals(pos)) {
			if (!held.isEmpty() || !player.getOffhandItem().isEmpty() || !state.is(Blocks.LECTERN)
					|| state.getValue(LecternBlock.HAS_BOOK)) return false;
		} else if (!state.is(Blocks.CHISELED_COPPER.waxed().unaffected())) return false;
		if (!(player instanceof ServerPlayer operator)) return true;
		if (!operator.isWithinBlockInteractionRange(pos,0) || !FerrymanGuard.present(operator)
				|| !TideKeeper.ready(operator,pos)) return true;
		if (held.isEmpty()) {
			// Long entries need wrapping and scrollback. Only send them to the reader.
			operator.sendSystemMessage(Component.literal(RECORD.equals(pos) ? NOTE : HOW).withColor(0xFFDAAB));
			return true;
		}
		var plate=level.getBlockState(PLATE);
		var lamp=level.getBlockState(LAMP);
		if (!plate.is(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE) || !plate.getValue(BlockStateProperties.POWERED)
				|| !lamp.is(Blocks.REDSTONE_LAMP) || !lamp.getValue(BlockStateProperties.LIT))
			return hint(operator,"The circuit is dark. Stand on the plate until the lamp lights.");
		if (!OrangeInquiry.siteAllowed(operator,PLATE) || !OrangeInquiry.siteAllowed(operator,LAMP)) return true;

		// Stacked players must never choose a recipient by login order.
		ServerPlayer patient=null;
		for (var other:operator.level().players()) {
			if (!PLATE.equals(other.blockPosition()) || !FerrymanGuard.present(other)) continue;
			if (patient!=null) return hint(operator,"One patient at a time.");
			patient=other;
		}
		if (patient==null) return hint(operator,HOW);
		if (patient!=operator) {
			if (!patient.isShiftKeyDown()) return hint(operator,"The patient must crouch to accept treatment.");
			if (!operator.hasLineOfSight(patient) || !TideKeeper.ready(patient,pos)
					|| !OrangeInquiry.siteAllowed(patient,LAMP)) return true;
		}
		if (!FerrymanGuard.permitted(operator,operator.level(),patient) || !FerrymanGuard.bodyAllowed(operator,patient))
			return true;
		float before=patient.getHealth();
		if (before>=patient.getMaxHealth()) return hint(operator,"No treatment needed.");
		patient.heal(8F);
		if (patient.getHealth()<=before) return hint(operator,"The pulse failed. Keep the dust.");
		held.consume(1,operator);
		PowerFx.sound(operator.level(),patient.position(),SoundEvents.BEACON_POWER_SELECT,.55F,1.4F);
		if (patient!=operator) hint(operator,"The patient’s pulse steadies.");
		return hint(patient,"Your pulse steadies.");
	}

	private static boolean hint(ServerPlayer p,String line) {
		RosePassage.hint(p,line);
		return true;
	}
}
