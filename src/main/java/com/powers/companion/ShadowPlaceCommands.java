package com.powers.companion;

import net.minecraft.server.level.ServerPlayer;

/** Owner-local saved places. */
final class ShadowPlaceCommands {
	private ShadowPlaceCommands() { }

	static ShadowPlaceMemory.RememberResult rememberPlace(ServerPlayer owner, String name) {
		ShadowCompanionData stored = ShadowCompanionStore.get(owner);
		var result = stored.places().remember(name, owner.level().dimension().identifier(),
				owner.blockPosition());
		if (result.accepted()) {
			ShadowCompanionStore.update(owner, state -> state.withPlaces(result.memory()));
		}
		return result;
	}

	static ShadowPlaceMemory.ForgetResult forgetPlace(ServerPlayer owner, String name) {
		var result = ShadowCompanionStore.get(owner).places().forget(name);
		if (result.removed()) {
			ShadowCompanionStore.update(owner, state -> state.withPlaces(result.memory()));
		}
		return result;
	}

	static String placeNames(ServerPlayer owner) {
		return String.join(", ", ShadowCompanionStore.get(owner).places().places().stream()
				.map(ShadowPlaceMemory.Place::name).toList());
	}

}
