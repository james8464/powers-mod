package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.WestMill;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The clock takes a silent detour through the repair house. The original hub route stays open. */
final class ClockRescue {
	static final String MEMORY="scarlet_clock_rescue";

	private ClockRescue() {}

	private static boolean ready(ServerPlayer p) {
		return TestingOverrides.unrestricted(p.getUUID()) || PlayerPowers.get(p).realmMemories().contains(ScarletAlarm.MEMORY);
	}

	static boolean intact(ServerPlayer p,BlockPos pos,RosePassage.Path path) {
		return p.level().getBlockState(pos).is(Blocks.LODESTONE) && (path==RosePassage.Path.MILL
				? ScarletRestart.BENCH.equals(pos) && p.getOffhandItem().is(Items.CLOCK) && ready(p)
				: WestMill.LANDING.equals(pos) && ready(p));
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean enter=ScarletRestart.BENCH.equals(pos) && who.getOffhandItem().is(Items.CLOCK);
		boolean repair=WestMill.SOCKET.equals(pos);
		if (!enter && !repair && !WestMill.LANDING.equals(pos)) return false;
		if (who.isSpectator() || !who.isAlive() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.getMainHandItem().isEmpty() && !(repair && who.getMainHandItem().is(Items.REDSTONE))
				|| !who.level().getBlockState(pos).is(repair?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.LODESTONE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		if (!ready(p)) hint(p,"Trace the fourth signal in Scarlet Wood first. For the Hub, head east to the clocks and leave by the south pier.");
		else if (!repair) RosePassage.start(p,pos,enter?RosePassage.Path.MILL:RosePassage.Path.SLIP);
		else if (PlayerPowers.get(p).realmMemories().contains(MEMORY)) hint(p,"The drive is turning. The clock can take you back to the Red Sun.");
		else if (!p.getMainHandItem().is(Items.REDSTONE) || !p.isShiftKeyDown()) hint(p,"Crouch and use one redstone dust on the copper socket to reconnect the drive.");
		else if (PlayerPowers.get(p).discoverRealmMemory(MEMORY)) {
			if (!TestingOverrides.unrestricted(p.getUUID())) p.getMainHandItem().consume(1,p);
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_ACTIVATE,.76F);
			hint(p,"Drive restored. A live watch now repels melee hits in the core. Use the scanner with a clock offhand to lure the intruder out.");
		}
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("West Mill · "+line).withColor(0xffd691));
	}
}
