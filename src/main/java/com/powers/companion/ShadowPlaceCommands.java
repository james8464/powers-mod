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


	static void rememberPlace(ServerPlayer owner, ShadowRequest request) {
		var result = rememberPlace(owner, request.subject());
		var session = PrivateCompanionManager.session(owner.getUUID());
		if (!result.accepted() && session != null) session.orders = null;
		String reply = result.accepted()
				? result.updated() ? "I’ve moved the mark." : "I’ve marked this place in the dark."
				: "Sixteen marks already. Tell me which one to erase.";
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), reply);
	}

	static void forgetPlace(ServerPlayer owner, ShadowRequest request) {
		boolean removed = forgetPlace(owner, request.subject()).removed();
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), removed
				? "I’ve erased the mark." : "I know no place by that name.");
	}

	static void listPlaces(ServerPlayer owner, ShadowRequest request) {
		String names = placeNames(owner);
		ShadowCompanionMessaging.replyAndRemember(owner, request.original(), names.isEmpty()
				? "You haven’t given me a place to remember yet." : "I remember " + names + ".");
	}
}
