package com.powers.network;

import com.powers.PowersItems;
import com.powers.PowersMod;
import com.powers.item.ArtifactWeaponManager;
import com.powers.item.artifact.ArtifactActionCategory;
import com.powers.player.CreationBlueprintSelectionStore;
import com.powers.player.PlayerPowers;
import com.powers.power.Ability;
import com.powers.power.crystals.CreationBlueprintDefinition;
import com.powers.power.crystals.CreationBlueprintRegistry;
import com.powers.power.crystals.CreationBlueprintReloadListener;
import com.powers.power.crystals.CrystalSizeShiftRules;
import com.powers.power.crystals.SizeShiftAbility;
import com.powers.util.PowerMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.power.crystals.ModeCrystalAbility;
import com.powers.magic.runtime.MagicRuntime;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Authenticated Rainbow convergence selector transport. */
public final class CrystalSelectorPackets {
	private static final StreamCodec<io.netty.buffer.ByteBuf, String> MODE_CODEC =
			ByteBufCodecs.stringUtf8(160);

	public record OpenPayload(long revision, List<String> modes, List<String> discovered, int selected)
			implements CustomPacketPayload {
		public static final Type<OpenPayload> TYPE = new Type<>(PowersMod.id("open_crystal_selector"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenPayload> STREAM_CODEC =
				StreamCodec.composite(ByteBufCodecs.VAR_LONG, OpenPayload::revision,
						MODE_CODEC.apply(ByteBufCodecs.list(8)), OpenPayload::modes,
						MODE_CODEC.apply(ByteBufCodecs.list(8)), OpenPayload::discovered,
						ByteBufCodecs.VAR_INT, OpenPayload::selected, OpenPayload::new);
		public OpenPayload {
			modes = List.copyOf(modes);
			discovered = discovered.stream().filter(modes::contains).distinct().limit(8).toList();
			selected = Math.clamp(selected, 0, Math.max(0, modes.size() - 1));
		}
		public OpenPayload(long revision, List<String> modes, int selected) {
			this(revision, modes, modes, selected);
		}
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	/** Typed choices are authored by the server, including names contributed by datapacks. */
	public record OptionsPayload(long revision, String action, List<String> keys, List<String> names,
			int selected) implements CustomPacketPayload {
		public static final Type<OptionsPayload> TYPE = new Type<>(PowersMod.id("open_crystal_options"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OptionsPayload> STREAM_CODEC =
				StreamCodec.composite(ByteBufCodecs.VAR_LONG, OptionsPayload::revision,
						MODE_CODEC, OptionsPayload::action,
						MODE_CODEC.apply(ByteBufCodecs.list(CreationBlueprintRegistry.MAX_CHOICES)), OptionsPayload::keys,
						MODE_CODEC.apply(ByteBufCodecs.list(CreationBlueprintRegistry.MAX_CHOICES)), OptionsPayload::names,
						ByteBufCodecs.VAR_INT, OptionsPayload::selected, OptionsPayload::new);
		public OptionsPayload {
			keys = List.copyOf(keys);
			names = List.copyOf(names);
			if (keys.isEmpty() || keys.size() > CreationBlueprintRegistry.MAX_CHOICES || names.size() != keys.size()
					|| !action.equals("size_shift") && !action.equals("creativity_manifestation")) {
				throw new IllegalArgumentException("Invalid crystal choices");
			}
			selected = Math.clamp(selected, 0, keys.size() - 1);
		}
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	public record SelectPayload(long revision, String actionKey) implements CustomPacketPayload {
		public static final Type<SelectPayload> TYPE = new Type<>(PowersMod.id("select_crystal_mode"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SelectPayload> STREAM_CODEC =
				StreamCodec.composite(ByteBufCodecs.VAR_LONG, SelectPayload::revision,
						MODE_CODEC, SelectPayload::actionKey, SelectPayload::new);
		@Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
	}

	private CrystalSelectorPackets() {
	}

	static void initialize() {
		PayloadTypeRegistry.clientboundPlay().register(OpenPayload.TYPE, OpenPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OptionsPayload.TYPE, OptionsPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SelectPayload.TYPE, SelectPayload.STREAM_CODEC);
		PowersPlayNetworking.registerReceiver(SelectPayload.TYPE,
				(payload, player) -> select(player, payload));
	}

	public static void open(ServerPlayer player, ModeCrystalAbility convergence) {
		PowersPlayNetworking.send(player,
				new OpenPayload(MagicRuntime.catalogue().snapshot().revision(),
						convergence.modeIds(), com.powers.testing.TestingOverrides.unrestricted(player.getUUID())
								? convergence.modeIds() : convergence.discoveredModes(player),
						convergence.selectedIndex(player)));
	}

	public static void openSizes(ServerPlayer player) {
		var scales = CrystalSizeShiftRules.SCALES;
		PowersPlayNetworking.send(player, new OptionsPayload(MagicRuntime.catalogue().snapshot().revision(),
				"size_shift", scales.stream().map(String::valueOf).toList(),
				scales.stream().map(scale -> scale + "×").toList(), SizeShiftAbility.selectedOption(player)));
	}

	public static void openBlueprints(ServerPlayer player) {
		var definitions = CreationBlueprintReloadListener.registry().definitions();
		if (definitions.isEmpty()) return;
		var ids = definitions.stream().map(CreationBlueprintDefinition::id).toList();
		PowersPlayNetworking.send(player, new OptionsPayload(MagicRuntime.catalogue().snapshot().revision(),
				"creativity_manifestation", ids, definitions.stream().map(CreationBlueprintDefinition::name).toList(),
				ids.indexOf(CreationBlueprintSelectionStore.selected(player, ids))));
	}

	private static boolean permits(ServerPlayer player, ItemStack held, String action) {
		Ability bound = CrystalPowerRegistry.get(held.getItem());
		if (bound instanceof ModeCrystalAbility mode) bound = mode.selectedAbility(player);
		if (bound != null) return bound.id().getPath().equals(action);
		var alignment = ArtifactWeaponManager.alignment(held);
		if (alignment == null || !ArtifactWeaponManager.authorized(player, alignment)) return false;
		var selected = ArtifactWeaponManager.selected(player, alignment);
		return selected != null && selected.definition().category() == ArtifactActionCategory.ROUTED_CRYSTAL
				&& selected.definition().abilityId().equals(action);
	}

	private static void selectOption(ServerPlayer player, long revision, String action, String key) {
		if (!"size_shift".equals(action) && !"creativity_manifestation".equals(action)) return;
		ActionSubmissionService.submit(MagicRuntime.catalogue().snapshot(),
				new ActionSubmissionService.Request(revision, action),
				() -> permits(player, player.getMainHandItem(), action)
						|| permits(player, player.getOffhandItem(), action),
				() -> ActionSubmissionService.refresh(player, "crystal"),
				() -> PacketRateLimiter.allow(player, PacketRateLimiter.Lane.ARTIFACT),
				() -> {
					if ("size_shift".equals(action)) {
						int option = CrystalSizeShiftRules.SCALES.stream().map(String::valueOf).toList().indexOf(key);
						CrystalPowerRegistry.getAbility(action).selectOption(player, PlayerPowers.get(player), option);
						return;
					}
					var registry = CreationBlueprintReloadListener.registry();
					if (CreationBlueprintSelectionStore.select(player, registry.ids(), key)) {
						PowerMessages.overlay(player, Component.translatable(
								"crystal.powers.blueprint_selected", registry.findOrFirst(key).name()));
					} else {
						// A datapack reload can retire a plan while its wheel is still open.
						openBlueprints(player);
					}
				});
	}

	private static void select(ServerPlayer player, SelectPayload payload) {
		int separator = payload.actionKey().indexOf('#');
		if (separator > 0) {
			selectOption(player, payload.revision(), payload.actionKey().substring(0, separator),
					payload.actionKey().substring(separator + 1));
			return;
		}
		boolean holds = player.getMainHandItem().is(PowersItems.RAINBOW_CRYSTAL)
				|| player.getOffhandItem().is(PowersItems.RAINBOW_CRYSTAL);
		Ability ability = CrystalPowerRegistry.get(PowersItems.RAINBOW_CRYSTAL);
		ModeCrystalAbility convergence = ability instanceof ModeCrystalAbility mode ? mode : null;
		int selected = convergence == null ? -1 : convergence.modeIds().indexOf(payload.actionKey());
		ActionSubmissionService.submit(MagicRuntime.catalogue().snapshot(),
				new ActionSubmissionService.Request(payload.revision(), payload.actionKey()),
				() -> holds && convergence != null && convergence.radialSelector() && selected >= 0,
				() -> {
					if (holds && convergence != null && convergence.radialSelector()) open(player, convergence);
					else ActionSubmissionService.refresh(player, "crystal");
				},
				() -> PacketRateLimiter.allow(player, PacketRateLimiter.Lane.ARTIFACT),
				() -> convergence.selectMode(player, selected));
	}
}
