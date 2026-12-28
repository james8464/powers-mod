package com.powers.entity;

import com.powers.realm.ColourKingdom;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Vanilla profession, brain, reputation, offers and trading screen with a kingdom skin. */
public final class KingdomMerchant extends Villager implements KingdomNative {
	private static final EntityDataAccessor<Integer> KINGDOM =
			SynchedEntityData.defineId(KingdomMerchant.class, EntityDataSerializers.INT);

	public KingdomMerchant(EntityType<? extends KingdomMerchant> type, Level level) {
		super(type, level);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(KINGDOM, 0);
	}

	@Override public ColourKingdom kingdom() { return ColourKingdom.ALL.get(getEntityData().get(KINGDOM)); }
	public void setKingdom(ColourKingdom kingdom) { getEntityData().set(KINGDOM, kingdom.ordinal()); }

	@Override protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Kingdom", kingdom().ordinal());
	}

	@Override protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		setKingdom(KingdomNative.readKingdom(in));
	}
}
