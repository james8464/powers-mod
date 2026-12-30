package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.LastOrchard;
import com.powers.realm.worldgen.Meridian;
import com.powers.realm.worldgen.Meridian.Dial;
import com.powers.realm.worldgen.MeridianOffice;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** Read from the gallery, play on the floor. Only the listener's record changes. */
public final class MeridianTrial {
	static final String LEARNED="bellwake_last_chime";
	static final String BACK="Both hands empty. Touch the lodestone on the south pier at 992, 64, 2121 for the workshop.";
	private static final String ENTRY="Upstairs at the clockmaker’s, crouch with a feather in your off hand and an empty main hand. Touch the copper dial at 5, 77, -3155.";
	private static final String CLUE="Use a feather on the four brass bells. Read only the long hands. Ring the fewest minutes first.";
	private static final String ORCHARD="Through the east arch, touch the mossy stone by the sapling at 1058, 67, 2056 with your feather.";
	private static final String USE="Crouch and use a feather with a clock in your off hand. One hard landing in ten seconds. For a friend, switch hands and use the clock on them. Both crouch.";
	static final String ARRIVAL="House of Hours · "+CLUE+" "+BACK;
	private static final Dial[] ORDER=Dial.values();
	private static final String[] STROKE={"meridian_ten","meridian_thirty","meridian_forty_five","meridian_fifty_five"};

	private MeridianTrial() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(Meridian.LANDING,Blocks.LODESTONE);
		blocks.put(LastOrchard.STONE,Blocks.MOSSY_COBBLESTONE);
		blocks.put(MeridianOffice.DESK,Blocks.CARTOGRAPHY_TABLE);
		for (Dial dial:ORDER) {
			blocks.put(dial.bell,Blocks.BELL);
			blocks.put(dial.bell.below(),Blocks.GOLD_BLOCK);
		}
	}

	static int next(List<String> log) {
		int i=0;
		while (i<ORDER.length && log.contains(STROKE[i])) i++;
		return i;
	}

	public static String guide(List<String> log,boolean here,boolean exit,boolean lift,boolean power) {
		if (here && exit) return BACK;
		if (power && log.contains(LEARNED)) return USE;
		if (!here) return ENTRY;
		if (lift) return "Walk north through the amber door at 992, 65, 2057. At the top walk through the blue arch. Drop into the well, then leave by the north door.";
		int i=next(log);
		if (i==ORDER.length) return log.contains(LEARNED)?USE:ORCHARD;
		Dial d=ORDER[i];
		return "I can read a clock. The "+d.side.getSerializedName()+" hand points to "+d.minutes+". Feather in hand, ring the bell at "+d.bell.toShortString()+".";
	}

	static boolean touch(Player who,BlockPos pos) {
		if (!who.getMainHandItem().is(Items.FEATHER) || who.isSpectator() || !who.isAlive()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		boolean desk=MeridianOffice.DESK.equals(pos),stone=LastOrchard.STONE.equals(pos);
		int i=0;
		while (i<ORDER.length && !ORDER[i].bell.equals(pos)) i++;
		if (!desk && !stone && i==ORDER.length) return false;
		if (!who.level().getBlockState(pos).is(desk?Blocks.CARTOGRAPHY_TABLE:stone?Blocks.MOSSY_COBBLESTONE:Blocks.BELL)) return false;
		if (who instanceof ServerPlayer p && p.onGround() && TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)) {
			if (desk) say(p,"Three riggers in the register. One struck out. The margin reads, “When they fell, I learned to count the seconds.” "+CLUE);
			else if (stone) remember(p);
			else ring(p,i);
		}
		return true;
	}

	private static void ring(ServerPlayer p,int i) {
		Dial dial=ORDER[i];
		var level=p.level();
		if (!level.getBlockState(dial.bell.below()).is(Blocks.GOLD_BLOCK)
				|| !(Blocks.BELL instanceof BellBlock bell) || !bell.attemptToRing(p,level,dial.bell,dial.side.getOpposite())) return;
		var data=PlayerPowers.get(p);
		int at=next(data.realmMemories());
		if (at==ORDER.length) {
			say(p,ORCHARD);
		} else if (at!=i) {
			say(p,(i<at?"That note is already written. ":"Too late in the hour. ")+CLUE);
		} else if (data.discoverRealmMemory(STROKE[i])) {
			PowersPackets.syncTo(p);
			say(p,(i+1)+"/4 · "+dial.minutes+" minutes. "+switch (i) {
				case 0 -> "The rope frayed.";
				case 1 -> "The scaffold gave way.";
				case 2 -> "I caught two of them.";
				default -> "I planted a tree for the third. "+ORCHARD;
			});
		}
	}

	private static void remember(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (next(data.realmMemories())<ORDER.length) {
			say(p,"Four bells cut into the stone. "+CLUE);
			return;
		}
		if (data.discoverRealmMemory(LEARNED)) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.72F);
			say(p,"You can’t bring them back. You can catch the next one.");
		}
		say(p,USE);
	}

	private static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Last Chime · "+text).withColor(0xFFDB92));
	}
}
