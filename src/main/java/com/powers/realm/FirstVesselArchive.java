package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.util.LoadedChunks;
import com.powers.util.PowerMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;

import java.util.List;

/** The original stays on the lectern. Each visitor can carry one copy out of the chamber. */
final class FirstVesselArchive {
	private static final BlockPos DESK = new BlockPos(8, 65, -108);
	private static final List<String> LEAVES = List.of(
			"The Eighth Shadow\n\nThey buried nobody here. Seven witnesses watched one ferryman step into this circle. "
					+ "Seven shadows left with him. An eighth stayed by the door.",
			"The Unseen could change a thing by crossing out its name. One morning the bridge was gone. "
					+ "The next, none of us knew what a bridge was. The ferryman still took fares across.",
			"We put the seven stones in his hands. He made a darkness that could cling to things our eyes forgot. "
					+ "At night we saw the enemy by the holes they left in it.",
			"He let the darkness into his blood so we could find him too. At sunrise each stone fell loose. "
					+ "The light called him infected. The dark called him a thief. Both courts sent hunters.",
			"On the reverse, in a child's hand\n\nFather left these instructions. Hold a crystal and use it. "
					+ "Sneak and use it to change forms where a stone has two gifts.",
			"Red | Inferno\n\nThe fire moves with you. Walk towards a group of foes. "
					+ "For eight seconds it rains sparks around you, burning nearby foes and scorching the ground. Keep clear of homes.",
			"Orange | Making\n\nClone Swarm sends out copies of you. "
					+ "Sneak and use Orange to choose a building. Look at the ground and use it again to build. Leave room.",
			"Yellow | Size Shift\n\nSneak and use Yellow to choose a height. Use it standing to change size. Leave enough room overhead before you grow.",
			"Green | Life Bloom\n\nStand with the wounded. You and nearby players regain health, lose harmful effects and keep healing. "
					+ "There is no need to aim. At normal reach, stay within twenty blocks.",
			"Blue | Stolen hours\n\nChrono Stop stills time. For Dreamwalking, look at a living host and use the stone. "
					+ "Use it again to leave. Hide your own body first.",
			"Indigo | The Crossing\n\nThis stone opens the Middleworld. Your body waits at the far end of the thread. "
					+ "Use the same stone again to return.",
			"Violet | Soul Link\n\nBind nearby foes, then wound one. The others feel it too. "
					+ "Stay close and strike before the bond fades.",
			"Rainbow | The Vessel\n\nSneak and use Rainbow to choose a voice from the wheel. Listen closely when all seven sing. "
					+ "Light remembers what he saved. Darkness remembers who paid.",
			"If you find his name, bring a bell. Carry it in your other hand and awaken a power here after reading both sets of memories. "
					+ "Your journal answers to /powers bellwake.");

	private FirstVesselArchive() {}

	private static ItemStack book() {
		var stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT, content());
		return stack;
	}

	static WrittenBookContent content() {
		return new WrittenBookContent(
				Filterable.passThrough("The Eighth Shadow"), "The Ferryman's Child", 0,
				LEAVES.stream().map(text -> Filterable.<Component>passThrough(Component.literal(text))).toList(), true);
	}

	static void visit(ServerLevel level, RealmLandmarkSavedData progress) {
		String dimension = level.dimension().identifier().toString();
		String deskKey = "eighth_shadow_lectern";
		for (var player : level.players()) {
			if (player.isSpectator()) continue;
			var data = PlayerPowers.get(player);
			if (player.blockPosition().distSqr(DESK) > 36) {
				if (data.discoverRealmMemory("archive_bearing")) {
					PowerMessages.overlay(player, Component.literal("Follow the northern stars to the crystal archive (8, -108)."));
				}
				continue;
			}
			if (!LoadedChunks.contains(level, DESK)) continue;
			// No edits to existing worlds. On an older map the journal still appears at the same bearing.
			if (!progress.isComplete(dimension, deskKey) && level.getBlockState(DESK.below()).is(Blocks.LODESTONE)) {
				if (level.isEmptyBlock(DESK)) level.setBlockAndUpdate(DESK, Blocks.LECTERN.defaultBlockState());
				var state = level.getBlockState(DESK);
				if (state.is(Blocks.LECTERN) && (state.getValue(LecternBlock.HAS_BOOK)
						|| LecternBlock.tryPlaceBook(player, level, DESK, state, book()))) {
					progress.complete(dimension, deskKey);
				}
			}
			if (data.discoverRealmMemory("archive_eighth_shadow")) {
				var copy = book();
				if (!player.addItem(copy)) player.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
				PowerMessages.overlay(player, Component.literal("You found the First Vessel's crystal journal."));
			}
		}
	}
}
