package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.power.PowerTargeting;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** One ferry ticket split along the folds. Read the cuts in any order. */
public final class SevenFares {
	private SevenFares() {}

	static String key(ColourKingdom kingdom) {
		return "bellwake_fare_" + kingdom.id();
	}

	private static String account(ColourKingdom kingdom) {
		return switch (kingdom) {
			case RED -> "A ferry nail, bent twice. The smith tested it on the anvil. Two blows opened the sky and the pull of the river stopped.";
			case ORANGE -> "They asked for a bridge. I made one. At dawn the toll house stood on both banks, each with my coat behind the door.";
			case YELLOW -> "When the sky came down I rang three times. Each flash took a tooth off the lock. On the third, the stars held still.";
			case GREEN -> "We planted a pip from each bank. The roots met under the river. By spring the black sap had reached both orchards.";
			case BLUE -> "My glass showed seven passengers with beating hearts. The boat drew water to the eighth mark. I asked the keeper to count again.";
			case INDIGO -> "I held the black crystal behind the lens. A hand had been resting on my shoulder all the way across.";
			case VIOLET -> "Seven fares paid in copper. The eighth paid in handwriting. I know the shape of my name. I have never written it with my left hand.";
		};
	}

	static WrittenBookContent book() {
		var pages = new java.util.ArrayList<Filterable<Component>>();
		for (var k : ColourKingdom.ALL) {
			pages.add(Filterable.passThrough(Component.literal(k.title() + "\n\n" + account(k))));
		}
		pages.add(Filterable.passThrough(Component.literal("The keeper’s tally\n\nI took seven home. The eighth held the line for me when my hands gave out. It knew which door was mine.\n\nIven")));
		return new WrittenBookContent(Filterable.passThrough("The Eighth Fare"), "Bellwake", 0, pages, true);
	}

	public static java.util.Optional<ColourKingdom> next(List<String> log) {
		return ColourKingdom.ALL.stream().filter(k -> !log.contains(key(k))).findFirst();
	}

	public static String copper(ColourKingdom k) {
		return k.x() + ", 67, " + (k.z() - 35);
	}

	static String journal(List<String> log) {
		return next(log).map(k -> "The Eighth Fare · Brush the copper in front of the throne in "
				+ k.title() + " at " + copper(k) + ".")
				.orElse("The Eighth Fare · Seven receipts, eight passengers. Iven's tally is complete.");
	}

	static void brush(ServerPlayer player) {
		if (player.getTicksUsingItem() < 16 || RealmAtlas.of(player.level()) != RealmAtlas.BETWEEN) return;
		if (!(PowerTargeting.blockRay(player, 4.5) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
		var pos = hit.getBlockPos();
		if (pos.getY() != 67 || !player.level().getBlockState(pos).is(Blocks.CUT_COPPER.waxed().exposed())) return;
		for (var k : ColourKingdom.ALL) {
			if (pos.getX() != k.x() || pos.getZ() != k.z() - 35) continue;
			var data = PlayerPowers.get(player);
			if (!data.discoverRealmMemory(key(k))) return;
			var memories = data.realmMemories();
			long count = ColourKingdom.ALL.stream().filter(city -> memories.contains(key(city))).count();
			player.sendSystemMessage(Component.literal(k.title() + " · " + count + "/7\n" + account(k)).withColor(k.colour()));
			PowerFx.sound(player.level(), Vec3.atCenterOf(pos), SoundEvents.AMETHYST_BLOCK_CHIME,
					.7F, .73F + .11F * k.ordinal());
			if (count == ColourKingdom.ALL.size()) {
				var copy = new ItemStack(Items.WRITTEN_BOOK);
				copy.set(DataComponents.WRITTEN_BOOK_CONTENT, book());
				if (!player.addItem(copy)) player.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
			}
			return;
		}
	}
}
