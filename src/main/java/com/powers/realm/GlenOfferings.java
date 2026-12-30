package com.powers.realm;

import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;

/** Vanilla combines drops by pickup target, ignoring the thrower. Give each
 * visitor a separate stack before the sheep can mistake two gifts for one. */
public final class GlenOfferings {
	private GlenOfferings() {}

	public static void loaded(Entity entity,ServerLevel level) {
		if (!(entity instanceof ItemEntity dye) || dye.getAge()!=0 || !dye.getItem().is(Items.DYE.pink())
				|| !dye.blockPosition().closerThan(PinkGlen.SHEEP,25) || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !(dye.getOwner() instanceof ServerPlayer p) || p.level()!=level || !p.isAlive() || p.isSpectator()
				|| p.hasDisconnected() || p.distanceToSqr(dye)>4 || level.getServer().getPlayerList().getPlayer(p.getUUID())!=p) return;
		dye.setTarget(p.getUUID());
	}
}
