package com.powers.realm;

import com.powers.realm.worldgen.AshenGlass;
import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RiverWorks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The same stone leads home or across the dry river. The fish stays with its owner. */
final class CinderPassage {
	static final String OUT="For Cinder Bank, crouch and touch the Blackcap lodestone with a pufferfish in your off hand and your main hand empty.";
	private static final String BACK="Touch this lodestone with both hands empty to return to Blackcap Bend.";
	static final String ARRIVAL="Cinder Bank · Cross the dry river north to the bell at -7379, 86, -3032. Ring it with your main hand empty and a pufferfish in your off hand to start the lightning trial. "+BACK+" "+HearthLine.OUT;

	private CinderPassage() {}

	static boolean use(Player who,BlockPos pos) {
		boolean bend=RiverWorks.LANDING.equals(pos);
		boolean glass=AshenGlass.LANDING.equals(pos);
		if ((!bend && !glass && !CinderBank.LANDING.equals(pos)) || who.isSpectator() || !who.isAlive()
				|| !who.getMainHandItem().isEmpty() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p) {
			if (glass) {
				if (p.getOffhandItem().isEmpty()) RosePassage.start(p,pos,RosePassage.Path.BANK);
				else RosePassage.hint(p,HearthLine.BACK);
			} else if (!bend && p.getOffhandItem().is(Items.FISHING_ROD)) {
				if (p.isShiftKeyDown()) RosePassage.start(p,pos,RosePassage.Path.ASHEN);
				else RosePassage.hint(p,HearthLine.OUT);
			} else if (!bend) {
				if (p.getOffhandItem().isEmpty()) RosePassage.start(p,pos,RosePassage.Path.BEND);
				else RosePassage.hint(p,BACK);
			} else if (!p.getOffhandItem().is(Items.PUFFERFISH)) RosePassage.start(p,pos,RosePassage.Path.RIM);
			else if (p.isShiftKeyDown()) RosePassage.start(p,pos,RosePassage.Path.CINDER);
			else RosePassage.hint(p,OUT);
		}
		return true;
	}

	// Recheck the held item and stance when the destination finishes loading.
	static boolean intact(ServerPlayer p,BlockPos from,RosePassage.Path path) {
		if (!p.level().getBlockState(from).is(Blocks.LODESTONE)) return false;
		if (path==RosePassage.Path.BANK) return AshenGlass.LANDING.equals(from) && p.getOffhandItem().isEmpty();
		if (path==RosePassage.Path.ASHEN) return CinderBank.LANDING.equals(from)
				&& p.getOffhandItem().is(Items.FISHING_ROD) && p.isShiftKeyDown();
		if (path==RosePassage.Path.BEND) return CinderBank.LANDING.equals(from) && p.getOffhandItem().isEmpty();
		if (!RiverWorks.LANDING.equals(from)) return false;
		boolean fish=p.getOffhandItem().is(Items.PUFFERFISH);
		return path==RosePassage.Path.CINDER ? fish && p.isShiftKeyDown() : path==RosePassage.Path.RIM && !fish;
	}
}
