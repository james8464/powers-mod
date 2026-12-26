package com.powers.realm;

import com.powers.power.PowerTargeting;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.BellwakeRoad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Three witnesses left the same fare token in three places. Players recover their own copies. */
final class BellwakeRubbings {
	private BellwakeRubbings() {}

	static String inscription(BellwakeStory story, int index) {
		return (switch (story) {
			case ORRERY -> List.of(
					"Under the kite string, a copper fare. A mason has scratched a bridge on its back. The only word left on the town plan is ‘across’.",
					"The lens maker counted seven stars where the bridge had been. Through smoked glass she saw a man walking over empty air. The Unseen left no reflection.",
					"At noon the ferryman set seven crystals in the clock. He pressed his shadow into the cuts on the fare. By one, every stone of the bridge was back.");
			case REGISTRY -> List.of(
					"A child kept the names of the missing on her sleeve. Darkness copied the list onto her skin. On washing day the letters climbed the line into every shirt.",
					"Two fares in the pan. One has a nick where the ferryman tested his knife. The other grew the same nick as the clerk watched.",
					"Seven dents in the floor. When the crystals fell from his hands the ferryman went on ringing the bell. Under each dent the clerk wrote ‘First Vessel’.");
			case FERRY -> List.of(
					"Oil account, last watch. One lamp filled. Two burnt out. Father says his shadow has learnt to carry a light for those who missed the boat.",
					"Father taught the shadow our signal. Three short flashes for a passenger, one long for family. All night the far bank shone without a break.",
					"The ferryman’s child cut a new nick in her fare and shut it in this ledger. A second appeared beside it. This time she watched her father's hands. Both were still.");
		}).get(index);
	}

	static String key(BellwakeStory story, int index) {
		return story.key + "rubbing" + index;
	}

	static int count(BellwakeStory story, List<String> log) {
		int found = 0;
		for (int i = 0; i < story.scenes.size(); i++) if (log.contains(key(story, i))) found++;
		return found;
	}

	static WrittenBookContent book(BellwakeStory story) {
		String title = switch (story) {
			case ORRERY -> "The Lost Span";
			case REGISTRY -> "The Second Fare";
			case FERRY -> "Last Watch";
		};
		return new WrittenBookContent(Filterable.passThrough(title), story.place, 0,
				java.util.stream.IntStream.range(0, story.scenes.size()).mapToObj(i ->
						Filterable.<Component>passThrough(Component.literal(story.scenes.get(i).name()
								+ "\n\n" + inscription(story, i)))).toList(), true);
	}

	static void brush(ServerPlayer player, BellwakeStory story) {
		if (!player.getUseItem().is(Items.BRUSH) || player.getTicksUsingItem() < 16) return;
		if (!(PowerTargeting.blockRay(player, 4.5) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		BlockPos pos = hit.getBlockPos();
		if (pos.getY() != 64 || !BellwakeRoad.isPlate(story.realm, player.level().getBlockState(pos))) return;
		for (int i = 0; i < story.scenes.size(); i++) {
			var scene = story.scenes.get(i);
			if (pos.getX() != BellwakeRoad.X + scene.dx() || pos.getZ() != BellwakeRoad.Z + scene.dz()) continue;
			var data = PlayerPowers.get(player);
			if (!data.discoverRealmMemory(key(story, i))) return;
			PowerFx.sound(player.level(), Vec3.atCenterOf(pos), SoundEvents.AMETHYST_BLOCK_CHIME, .6F, .8F + .15F * i);
			player.sendSystemMessage(Component.literal(inscription(story, i)).withColor(story.color));
			if (count(story, data.realmMemories()) == story.scenes.size()) {
				var copy = new ItemStack(Items.WRITTEN_BOOK);
				copy.set(DataComponents.WRITTEN_BOOK_CONTENT, book(story));
				if (!player.addItem(copy)) player.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
			}
			return;
		}
	}
}
