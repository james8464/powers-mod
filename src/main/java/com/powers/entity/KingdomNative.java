package com.powers.entity;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.storage.ValueInput;

/** The same local skin set is used by the watch, merchants and their neighbours. */
public interface KingdomNative {
	ColourKingdom kingdom();

	static ColourKingdom readKingdom(ValueInput input) {
		int id = input.getIntOr("Kingdom", 0);
		return id >= 0 && id < ColourKingdom.ALL.size() ? ColourKingdom.ALL.get(id) : ColourKingdom.RED;
	}
}
