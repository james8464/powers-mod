package com.powers.player;

import com.powers.item.ArtifactEnergyReservoir;
import com.powers.item.ArtifactRole;
import com.powers.item.ImportedArtifactItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Exact same-tick rollback frame for the player pool and carried reservoirs. */
public final class EnergyPaymentSnapshot {
	private record Reservoir(ItemStack stack, int energy) {
	}

	private final int playerEnergy;
	private final List<Reservoir> reservoirs;

	private EnergyPaymentSnapshot(int playerEnergy, List<Reservoir> reservoirs) {
		this.playerEnergy = playerEnergy;
		this.reservoirs = List.copyOf(reservoirs);
	}

	public static EnergyPaymentSnapshot capture(ServerPlayer player) {
		List<Reservoir> reservoirs = new ArrayList<>();
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.getItem() instanceof ImportedArtifactItem relic
					&& relic.role() == ArtifactRole.ENERGY_RESERVOIR) {
				reservoirs.add(new Reservoir(stack, ArtifactEnergyReservoir.stored(stack)));
			}
		}
		return new EnergyPaymentSnapshot(PlayerEnergyStorage.energy(player), reservoirs);
	}

	/** Record only actual debits. A ritual may outlive later payments, transfers or regeneration. */
	public EnergyPaymentSnapshot debits(ServerPlayer player) {
		var paid = new ArrayList<Reservoir>();
		for (Reservoir reservoir : reservoirs) {
			int amount = reservoir.energy() - ArtifactEnergyReservoir.stored(reservoir.stack());
			if (amount > 0) paid.add(new Reservoir(reservoir.stack(), amount));
		}
		return new EnergyPaymentSnapshot(Math.max(0, playerEnergy - PlayerEnergyStorage.energy(player)), paid);
	}

	/** Refund from the last pool charged first, without overwriting subsequent inventory changes. */
	public void refundPaid(ServerPlayer player, int penalty) {
		int withheld = Math.max(0, penalty);
		int refund = Math.max(0, playerEnergy - withheld);
		withheld = Math.max(0, withheld - playerEnergy);
		for (Reservoir paid : reservoirs) {
			int amount = Math.max(0, paid.energy() - withheld);
			withheld = Math.max(0, withheld - paid.energy());
			if (amount == 0) continue;
			var stack = paid.stack();
			boolean carried = false;
			for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
				if (player.getInventory().getItem(slot) == stack) {
					carried = true;
					break;
				}
			}
			if (carried) {
				int before = ArtifactEnergyReservoir.stored(stack);
				ArtifactEnergyReservoir.setStored(stack, before + amount);
				int after = ArtifactEnergyReservoir.stored(stack);
				amount -= after - before;
				PlayerEnergyHistory.record(player, EnergyHistorySource.TRANSACTION_ROLLBACK, before, after);
			}
			refund += amount;
		}
		if (refund > 0) PlayerEnergyStorage.refund(player, refund);
	}

	/** Restores exact pre-payment distribution, not merely the same total. */
	public void restore(ServerPlayer player) {
		int currentPlayerEnergy = PlayerEnergyStorage.energy(player);
		int currentReservoirEnergy = ArtifactEnergyReservoir.totalStored(player);
		PlayerEnergyStorage.store(player, playerEnergy);
		for (Reservoir reservoir : reservoirs) {
			ArtifactEnergyReservoir.setStored(reservoir.stack(), reservoir.energy());
		}
		PlayerEnergyHistory.record(player, EnergyHistorySource.TRANSACTION_ROLLBACK,
				currentPlayerEnergy, playerEnergy);
		PlayerEnergyHistory.record(player, EnergyHistorySource.TRANSACTION_ROLLBACK,
				currentReservoirEnergy, ArtifactEnergyReservoir.totalStored(player));
	}
}
