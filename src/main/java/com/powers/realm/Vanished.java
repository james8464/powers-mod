package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.RiverWorks.EMPTY;
import static com.powers.realm.worldgen.RiverWorks.FULL;
import static com.powers.realm.worldgen.RiverWorks.REPORT;
import static com.powers.realm.worldgen.RiverWorks.SHOP;
import static com.powers.realm.worldgen.RiverWorks.TRADE;
import static com.powers.realm.worldgen.RiverWorks.YARD;

/** Two streets share the same address in the trader's ledger. No terrain gets replaced during play. */
public final class Vanished {
	static final String RECEIPT="hollow_receipt", NAME="hollow_missing", WICK="hollow_wick";
	static final String START="Take the east fork at -6501, 86, -3107. Use paper on the barrel behind the green windows at "+TRADE.toShortString()+".";
	static final String HOUSE="Take the old paved street east. Use paper on the lectern in the last house at "+REPORT.toShortString()+".";
	static final String CROSS="Touch the stone outside at "+EMPTY.toShortString()+" with both hands empty.";
	static final String RETURN="Touch the stone at "+FULL.toShortString()+" with both hands empty to go back.";
	static final String BEFORE="The shops are here again. Use paper on the four candles at "+SHOP.toShortString()+". "+RETURN;
	static final String AFTER="The shops are gone. Follow the broken road west, then head south from the builders’ yard.";
	static final String LESSON="Keep an undyed candle in your off hand to halve the time a Union Seal can hold you.";
	static final String DIAL_MEMORY="below_dial";
	static final BlockPos SOCKET=YARD.offset(150,-18,-60), GATE=YARD.offset(150,-18,-54);
	static final BlockPos COURT=YARD.offset(-20,-52,20), DIAL=COURT.offset(0,5,-42);
	static final String DOWN="Descend east of the last house at -6332, 97, -3076. Crouch with a clock in your off hand and touch the carved stone in front of the gate at "+SOCKET.toShortString()+" with an empty main hand.";
	static final String UP="Touch the stone at "+COURT.toShortString()+" with empty hands to return.";
	static final String BELOW="Cross north. Use a clock on the copper dial at "+DIAL.toShortString()+". "+UP;
	private Vanished() {}

	public static String guide(List<String> log,boolean bend,boolean past,boolean below,boolean leaving) {
		if (below) return leaving || log.contains(DIAL_MEMORY)?UP:BELOW;
		if (past) return leaving || log.contains(WICK)?RETURN:BEFORE;
		if (log.contains(WICK) && !leaving) return LESSON+" "+DOWN;
		if (!bend || leaving) return Blackcap.guide(log,bend,leaving);
		return log.contains(NAME)?CROSS:log.contains(RECEIPT)?HOUSE:START;
	}

	static void protect(Map<BlockPos,Block> blocks) {
		blocks.put(TRADE,Blocks.BARREL);
		blocks.put(REPORT,Blocks.LECTERN);
		blocks.put(EMPTY,Blocks.LODESTONE);
		blocks.put(FULL,Blocks.LODESTONE);
		for (int x=-1;x<=1;x++) blocks.put(SOCKET.offset(x,0,0),Blocks.CHISELED_STONE_BRICKS);
		blocks.put(GATE,Blocks.LODESTONE);
		blocks.put(COURT,Blocks.LODESTONE);
		blocks.put(DIAL,Blocks.CHISELED_COPPER.waxed().exposed());
		blocks.put(SHOP,Blocks.CANDLE);
	}

	private static boolean sill(BlockPos pos) {
		return pos.getZ()==SOCKET.getZ() && pos.getY()==SOCKET.getY() && Math.abs(pos.getX()-SOCKET.getX())<=1;
	}

	static boolean intact(ServerPlayer p,BlockPos source,RosePassage.Path path) {
		if (path==RosePassage.Path.DOWN) return sill(source) && p.isShiftKeyDown()
				&& p.getOffhandItem().is(Items.CLOCK) && knows(p,WICK) && p.level().getBlockState(source).is(Blocks.CHISELED_STONE_BRICKS);
		return p.getOffhandItem().isEmpty() && p.level().getBlockState(source).is(Blocks.LODESTONE)
				&& (path==RosePassage.Path.AFTER && FULL.equals(source)
				|| path==RosePassage.Path.UP && COURT.equals(source)
				|| path==RosePassage.Path.BEFORE && EMPTY.equals(source) && knows(p,NAME));
	}

	private static boolean knows(ServerPlayer p,String key) {
		return TestingOverrides.unrestricted(p.getUUID()) || PlayerPowers.get(p).realmMemories().contains(key);
	}

	static boolean use(Player who,BlockPos pos) {
		boolean stone=sill(pos) || COURT.equals(pos) || EMPTY.equals(pos) || FULL.equals(pos);
		if (!stone && !DIAL.equals(pos) && !TRADE.equals(pos) && !REPORT.equals(pos) && !SHOP.equals(pos)) return false;
		if (!who.isAlive() || who.isSpectator() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !(stone?who.getMainHandItem().isEmpty():who.getMainHandItem().is(DIAL.equals(pos)?Items.CLOCK:Items.PAPER))
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(sill(pos)?Blocks.CHISELED_STONE_BRICKS:
						DIAL.equals(pos)?Blocks.CHISELED_COPPER.waxed().exposed():stone?Blocks.LODESTONE:TRADE.equals(pos)?Blocks.BARREL:
						REPORT.equals(pos)?Blocks.LECTERN:Blocks.CANDLE)) return false;
		if (!(who instanceof ServerPlayer p) || !p.onGround() || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		if (stone) {
			var path=sill(pos)?RosePassage.Path.DOWN:COURT.equals(pos)?RosePassage.Path.UP:
					FULL.equals(pos)?RosePassage.Path.AFTER:RosePassage.Path.BEFORE;
			if (intact(p,pos,path)) RosePassage.start(p,pos,path);
			else tell(p,COURT.equals(pos)?UP:sill(pos) && knows(p,WICK)?DOWN:FULL.equals(pos)?RETURN:knows(p,NAME)?CROSS:knows(p,RECEIPT)?HOUSE:START);
		} else if (DIAL.equals(pos)) {
			if (knows(p,WICK)) record(p,DIAL_MEMORY,"The second hand skips five marks. Borrowed Seconds now lasts fifteen seconds. "+UP);
			else tell(p,START+" "+UP);
		} else if (TRADE.equals(pos)) {
			record(p,RECEIPT,"Two breakfasts. One candle. The shop that sold it is a patch of grass. "+HOUSE);
		} else if (!knows(p,RECEIPT)) tell(p,START);
		else if (REPORT.equals(pos)) {
			record(p,NAME,"‘My brother went across the street to buy a wick. Everyone says I grew up alone.’ "+CROSS);
		} else if (!knows(p,NAME)) tell(p,HOUSE);
		else record(p,WICK,"Under the wax, two names in the same handwriting as the report. "+LESSON+" "+RETURN+" "+DOWN);
		return true;
	}

	private static void record(ServerPlayer p,String key,String text) {
		if (PlayerPowers.get(p).discoverRealmMemory(key)) PowersPackets.syncTo(p);
		tell(p,text);
	}

	private static void tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("The missing street · "+text).withColor(0xC1E798));
	}
}
