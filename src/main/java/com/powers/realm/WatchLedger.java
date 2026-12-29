package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** A second account of the crossing. A rubbing gives only its reader a line to that watch. */
final class WatchLedger {
	private WatchLedger() {}

	static String journal(List<String> log) {
		int linked=0;
		WatchPost next=null;
		for (var k : ColourKingdom.ALL) {
			var post=WatchPost.at(k.ordinal());
			if (log.contains(post.key())) linked++;
			else if (next==null) next=post;
		}
		return "The Open Door · "+linked+"/7 watches. "+(next==null
				? "Shadow can hear all seven bells across the Middleworld."
				: next.kingdom().capital()+" · "+next.directions());
	}

	static WrittenBookContent book() {
		var pages=new ArrayList<Filterable<Component>>();
		for (var post : WatchPost.values()) {
			pages.add(Filterable.passThrough(Component.literal(post.place+"\n\n"+post.note)));
		}
		pages.add(Filterable.passThrough(Component.literal("Iven’s deposition\n\nI let it in.\n\nYou would have too. It was carrying my little girl.\n\nShe still sleeps with her ear to the floor. She says it misses the river.")));
		return new WrittenBookContent(Filterable.passThrough("The Open Door"),"Bellwake",0,pages,true);
	}

	static void brush(ServerPlayer player,BlockPos pos) {
		for (var k : ColourKingdom.ALL) {
			var post=WatchPost.at(k.ordinal());
			if (!post.plate.equals(pos)) continue;
			var data=PlayerPowers.get(player);
			boolean first=data.discoverRealmMemory(post.key());
			var log=data.realmMemories();
			long count=ColourKingdom.ALL.stream().filter(city->log.contains(WatchPost.at(city.ordinal()).key())).count();
			player.sendSystemMessage(Component.literal(post.place+" · "+count+"/7\n"+post.note).withColor(k.colour()));
			PowerFx.sound(player.level(),Vec3.atCenterOf(pos),SoundEvents.BELL_BLOCK,.45F,.76F+.08F*k.ordinal());
			if (!first) return;
			player.sendSystemMessage(Component.literal("Shadow can now hear "+k.capital()
					+" anywhere in the Middleworld. Ask “Shadow, who needs help?”"));
			if (count==ColourKingdom.ALL.size()) {
				var copy=new ItemStack(Items.WRITTEN_BOOK);
				copy.set(DataComponents.WRITTEN_BOOK_CONTENT,book());
				if (!player.addItem(copy)) player.drop(copy,false,net.minecraft.util.Prediction.SERVER_ONLY);
			}
			return;
		}
	}
}
