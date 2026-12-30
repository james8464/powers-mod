package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.BlackAssize;
import com.powers.realm.worldgen.FurnaceReach;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** The accused rang the watch bell from the wrong side of the gate. Read both accounts. */
public final class LastRetreat {
	static final String HEARD="assize_rail", LEARNED="assize_retreat";
	static final String EXIT="Walk south. Touch the lodestone at -3200, 16, 959 with both hands empty.";
	static final String ENTRY="Free the voice at Furnace Reach. Put an iron nugget in your offhand. Crouch and touch the lodestone at -3200, 65, 1018 with your main hand empty.";
	static final String RAIL="Take the east stair. Touch the copper on the gallery rail at -3194, 27, 937 with an iron nugget.";
	static final String SEAT="Take the nugget to the carved black stone before the throne at -3200, 17, 861.";
	static final String ARRIVAL="The Black Assize · One guard held the gate. The court called it treason. "+RAIL;
	static final String USE="Reveal me. Say ‘Shadow, draw their fire’ when they come for you. I can draw up to five attackers now.";
	private static Block plate() { return Blocks.CHISELED_COPPER.waxed().unaffected(); }

	private LastRetreat() {}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(FurnaceReach.CRYPT,Blocks.LODESTONE);
		blocks.put(FurnaceReach.BALCONY,plate());
		blocks.put(BlackAssize.SEAL,Blocks.CHISELED_POLISHED_BLACKSTONE);
	}

	public static int limit(ServerPlayer owner) {
		return TestingOverrides.unrestricted(owner.getUUID()) || PlayerPowers.get(owner).realmMemories().contains(LEARNED)?5:1;
	}

	public static String guide(List<String> log,boolean here,boolean exit,boolean power) {
		if (here && exit) return EXIT;
		if (log.contains(LEARNED) && (power || here)) return USE;
		if (power) return "Reveal me. Say ‘Shadow, draw their fire’. I’ll take one attacker. Want the rest? "+(here?next(log):ENTRY);
		return here?next(log):ENTRY;
	}

	private static String next(List<String> log) {
		return log.contains(HEARD)?SEAT:RAIL;
	}

	static boolean intact(ServerPlayer p,BlockPos source,boolean down) {
		return source.equals(down?FurnaceReach.LANDING:FurnaceReach.CRYPT)
				&& (down?p.isShiftKeyDown() && p.getOffhandItem().is(Items.IRON_NUGGET) && EmberRescue.extended(p):p.getOffhandItem().isEmpty())
				&& p.level().getBlockState(source).is(Blocks.LODESTONE) && OrangeInquiry.siteAllowed(p,source);
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean down=pos.equals(FurnaceReach.LANDING) && who.isShiftKeyDown() && who.getOffhandItem().is(Items.IRON_NUGGET);
		boolean up=pos.equals(FurnaceReach.CRYPT), rail=pos.equals(FurnaceReach.BALCONY);
		if ((!down && !up && !rail && !pos.equals(BlackAssize.SEAL)) || who.isSpectator() || !who.isAlive()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		Block expected=down || up?Blocks.LODESTONE:rail?plate():Blocks.CHISELED_POLISHED_BLACKSTONE;
		if (!who.level().getBlockState(pos).is(expected)) return false;
		if (!(who instanceof ServerPlayer p)) return true;
		if (down || up) {
			if (!p.getMainHandItem().isEmpty() || !intact(p,pos,down)) say(p,down?ENTRY:EXIT);
			else RosePassage.start(p,pos,down?RosePassage.Path.ASSIZE:RosePassage.Path.FURNACE);
			return true;
		}
		if (!p.onGround() || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!p.getMainHandItem().is(Items.IRON_NUGGET) || !rail && !log.contains(HEARD)) say(p,next(log));
		else if (!EmberRescue.extended(p)) say(p,ENTRY);
		else {
			if (data.discoverRealmMemory(rail?HEARD:LEARNED)) {
				PowersPackets.syncTo(p);
				BeaconRescue.sound(p,p.position(),rail?SoundEvents.ANVIL_LAND:SoundEvents.BELL_RESONATE,.68F);
			}
			say(p,rail?"The verdict reads ‘He called the enemy to the gate.’ Beneath it, five names scratched in iron. "+SEAT
					:"Under the judge’s chair, a child wrote ‘We ran. They all chased him instead.’ "+USE);
		}
		return true;
	}

	private static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Black Assize · "+text).withColor(0xFFAC82));
	}
}
