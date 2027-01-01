package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.UnionCamp;
import com.powers.realm.worldgen.UnionBunker;
import com.powers.realm.worldgen.ScarletStudy;
import com.powers.realm.worldgen.ScarletLodge;
import com.powers.realm.worldgen.UnionGardens;
import com.powers.realm.worldgen.UnionKeep;
import com.powers.realm.worldgen.UnionSluice;
import com.powers.realm.worldgen.UnionWall;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;

import java.util.List;
import java.util.Map;

/** Every guard carries the same plain paper. Above or below the wall, one patrol will do. */
public final class UnionWatch {
	static final String PASS="union_watch", HIGH="union_signal", LOW="union_sluice", OATH="union_oath";
	static final String ARRIVE="Union City · The road is full. The blue and indigo families have nowhere to sleep. Take your paper to the guard’s copper seal on the right at -2297, 86, 2277.";
	static final String ENTRY="Take paper to the Hub clock at 5, 77, -3155. Crouch and touch the dial with your main hand empty and paper in your off hand.";
	static final String LEAVE="Through the south gate. Empty both hands and touch the lodestone at -2304, 84, 2333 for the clock. Crouch there with only a poppy in your offhand for Scarlet Wood.";
	static final String ROUTES="Choose a patrol. Use your paper on the bell at -2392, 102, 2069 over the west camp, or the lever under the east wall.";
	static final String COUNCIL="Take the paper north to the council. Touch the copper seal at -2304, 88, 2032.";
	static final String BELOW="Take the ladder at -2224, 85, 2298 outside the wall. Follow the water north. Paper on the lever at -2224, 74, 2216. The west ladder comes up inside.";
	static final String DRILL="Climb the yellow ladder in the west camp. Jump west, north twice, climb again, then east three times. Use paper on the bell. Dive from the blue board.";
	static final String CALL="Crouch and use paper in the air with a bell in your off hand. Speed and two gold hearts for your group. Stay within twelve blocks.";

	static final String RECORD="scarlet_record", TUNE="scarlet_tune", PLAN="scarlet_map", SEAL="scarlet_seal";
	static final String STUDY="Follow the trail west. Touch paper to the lectern at 2204, 94, 2166.";
	static final String LODGE="Take the paper to the note block at 2299, 85, 2094 inside the lodge.";
	static final String MAP="Descend the ladder at -2373, 84, 2072 in the west camp. Use paper on the map table at -2394, 64, 2053.";
	static final String RING="Use the paper on the bunker bell at -2394, 65, 2040.";
	static final String CHAIN="Crouch with an iron chain in your offhand. Use paper in the air while looking at your opponent within twelve blocks. Six seconds without magical escape.";

	public static String trail(List<String> log,boolean wood,boolean city,boolean leaving) {
		if (wood && leaving) return HiddenSupper.WOOD_BACK;
		if (log.contains(SEAL)) return CHAIN;
		if (wood) return log.contains(TUNE)?HiddenSupper.WOOD_BACK+" "+MAP:log.contains(RECORD)?LODGE:STUDY;
		if (!city) return ENTRY;
		return log.contains(PLAN)?RING:log.contains(TUNE)?MAP:LEAVE;
	}

	private UnionWatch() {}

	public static String guide(List<String> log,boolean city,boolean leaving,String q) {
		if (leaving && city) return LEAVE;
		if (q.contains("rally") && log.contains(OATH)) return CALL;
		if (!city) return ENTRY;
		if (q.contains("treasury") || q.contains("vault"))
			return "Inside the palace. Stairs at -2321 and -2287, floor 84, z 2064. Descend north, under the council.";
		if (q.contains("conservatory")) return "East of the palace. Take paper to the pink tulip at -2225, 86, 2046.";
		if (q.contains("archery")) return "In the east market, stand at -2215, 85, 2168. Aim north. A hit lights the lamp above. A perfect shot lights the far one too.";
		if (!log.contains(PASS)) return ARRIVE;
		if (q.contains("sluice") || q.contains("sewer")) return BELOW;
		if (q.contains("bell") || q.contains("tower")) return DRILL;
		if (log.contains(OATH)) return CALL;
		if (log.contains(HIGH) || log.contains(LOW)) return COUNCIL;
		return ROUTES+" "+BELOW;
	}

	private static Block required(BlockPos pos) {
		if (pos.equals(ScarletStudy.RECORD)) return Blocks.LECTERN;
		if (pos.equals(ScarletLodge.NOTE)) return Blocks.NOTE_BLOCK;
		if (pos.equals(UnionBunker.TABLE)) return Blocks.CARTOGRAPHY_TABLE;
		if (pos.equals(UnionBunker.BELL)) return Blocks.BELL;
		if (pos.equals(UnionWall.MARKER)) return Blocks.CHISELED_COPPER.waxed().exposed();
		if (pos.equals(UnionCamp.BOOK)) return Blocks.CARTOGRAPHY_TABLE;
		if (pos.equals(UnionCamp.BELL)) return Blocks.BELL;
		if (pos.equals(UnionSluice.SWITCH)) return Blocks.LEVER;
		if (pos.equals(UnionGardens.FLOWER)) return Blocks.POTTED_PINK_TULIP;
		if (pos.equals(UnionKeep.COUNCIL)) return Blocks.CHISELED_COPPER.waxed().unaffected();
		if (pos.equals(UnionKeep.TERRACE)) return Blocks.LODESTONE;
		return null;
	}

	static void protect(Map<BlockPos,Block> blocks) {
		for (var pos:List.of(ScarletStudy.RECORD,ScarletLodge.NOTE,UnionBunker.TABLE,UnionBunker.BELL,UnionWall.MARKER,UnionCamp.BOOK,UnionCamp.BELL,UnionSluice.SWITCH,UnionGardens.FLOWER,
				UnionKeep.COUNCIL,UnionKeep.TERRACE)) blocks.put(pos,required(pos));
		blocks.put(UnionCamp.BELL.below(),Blocks.CHISELED_POLISHED_BLACKSTONE);
		blocks.put(UnionSluice.SWITCH.north(),Blocks.CHISELED_COPPER.waxed().weathered());
		blocks.put(com.powers.realm.worldgen.ScarletWood.LANDING,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.UnionCity.LANDING,Blocks.LODESTONE);
	}

	static boolean touch(Player who,BlockPos pos) {
		if (!who.getMainHandItem().is(Items.PAPER) || who.isSpectator() || !who.isAlive()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN) return false;
		var expected=required(pos);
		if (expected==null || !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(expected)) return false;
		if (who instanceof ServerPlayer p && p.onGround() && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) read(p,pos);
		return true;
	}

	private static void read(ServerPlayer p,BlockPos pos) {
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (pos.equals(ScarletStudy.RECORD)) {
			record(p,RECORD,"The last page is music. Four notes, then a chain drawn through the fifth. "+LODGE);
		} else if (pos.equals(ScarletLodge.NOTE)) {
			if (!log.contains(RECORD)) { say(p,STUDY); return; }
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.72F);
			record(p,TUNE,"The missing note comes from under the city. "+HiddenSupper.WOOD_BACK+" "+MAP);
		} else if (pos.equals(UnionBunker.TABLE)) {
			if (!log.contains(TUNE)) { say(p,LEAVE); return; }
			record(p,PLAN,"The pins mark the places the prisoner vanished. Connect them and the line ends here. "+RING);
		} else if (pos.equals(UnionBunker.BELL)) {
			if (!log.contains(PLAN)) { say(p,MAP); return; }
			if (Blocks.BELL instanceof BellBlock bell && bell.attemptToRing(p,p.level(),pos,Direction.NORTH))
				record(p,SEAL,"The fifth note holds the prisoner in place. "+CHAIN+" Show your paper to the red watch by the map.");
		} else if (pos.equals(UnionCamp.BOOK)) {
			say(p,"The first watch wore its own colours. None would leave their own gate. Now they wear grey. "+DRILL);
		} else if (pos.equals(UnionGardens.FLOWER)) {
			say(p,"One tulip left from the day the court fell. Every black rose here grew from the earth they brought with it.");
		} else if (pos.equals(UnionKeep.TERRACE)) {
			say(p,log.contains(OATH)?"Look down. The road you opened runs all the way to the fields. "+CALL:LEAVE);
		} else if (pos.equals(UnionWall.MARKER)) {
			record(p,PASS,"Your orders are to count the strangers. Someone has crossed out ‘count’ and written ‘shelter’. "+ROUTES);
		} else if (!log.contains(PASS)) say(p,ARRIVE);
		else if (pos.equals(UnionCamp.BELL)) {
			if (p.level().getBlockState(pos.below()).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
					&& Blocks.BELL instanceof BellBlock bell && bell.attemptToRing(p,p.level(),pos,Direction.NORTH))
				record(p,HIGH,"The line outside the gate answers your bell. They’ve been waiting all night. "+COUNCIL);
		} else if (pos.equals(UnionSluice.SWITCH)) {
			if (!p.level().getBlockState(pos.north()).is(Blocks.CHISELED_COPPER.waxed().weathered())) return;
			var state=p.level().getBlockState(pos);
			if (!state.getValue(LeverBlock.POWERED) && state.getBlock() instanceof LeverBlock lever)
				lever.pull(state,p.level(),pos,p);
			if (p.level().getBlockState(pos).getValue(LeverBlock.POWERED))
				record(p,LOW,"Footprints beside the water. All of them small. Leave the lamps burning. "+COUNCIL);
		} else if (!log.contains(HIGH) && !log.contains(LOW)) say(p,ROUTES);
		else {
			if (!log.contains(OATH)) BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.82F);
			record(p,OATH,"The petition passes. The mill opens its loft. The inn gives up its hall. "+CALL+" "+LEAVE);
		}
	}

	private static void record(ServerPlayer p,String key,String line) {
		if (PlayerPowers.get(p).discoverRealmMemory(key)) PowersPackets.syncTo(p);
		say(p,line);
	}

	static void say(ServerPlayer p,String message) {
		p.sendSystemMessage(Component.literal("Union City · "+message).withColor(0xFFD790));
	}
}
