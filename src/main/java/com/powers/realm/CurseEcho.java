package com.powers.realm;

import com.powers.power.state.PowerEntityState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.phys.Vec3;

/** A flying effigy. The encounter owns its position and the staff is its only point of contact. */
final class CurseEcho extends Mannequin {
	CurseEcho(ServerLevel level) {
		super(EntityTypes.MANNEQUIN,level);
		PowerEntityState.markEphemeral(this);
		noPhysics=true;
		setNoGravity(true);
		setSilent(true);
		setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.WITHER_SKELETON_SKULL));
		robe(EquipmentSlot.CHEST,Items.LEATHER_CHESTPLATE,0x831641,TrimMaterials.NETHERITE,TrimPatterns.RIB);
		robe(EquipmentSlot.LEGS,Items.LEATHER_LEGGINGS,0x360e2d,TrimMaterials.AMETHYST,TrimPatterns.SILENCE);
		robe(EquipmentSlot.FEET,Items.LEATHER_BOOTS,0x160f1e,TrimMaterials.REDSTONE,TrimPatterns.VEX);
		setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.ECHO_SHARD));
	}

	private void robe(EquipmentSlot slot,Item piece,int shade,ResourceKey<TrimMaterial> metal,ResourceKey<TrimPattern> cut) {
		var garment=new ItemStack(piece);
		garment.set(DataComponents.DYED_COLOR,new DyedItemColor(shade));
		var registries=level().registryAccess();
		garment.set(DataComponents.TRIM,new ArmorTrim(registries.lookupOrThrow(Registries.TRIM_MATERIAL).getOrThrow(metal),
				registries.lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(cut)));
		setItemSlot(slot,garment);
	}

	@Override
	public boolean hurtServer(ServerLevel level,DamageSource source,float amount) {
		return amount>0 && Float.isFinite(amount) && isAlive() && level()==level && source.is(DamageTypes.PLAYER_ATTACK)
				&& source.getDirectEntity() instanceof ServerPlayer attacker && source.getEntity()==attacker
				&& attacker.level()==level && attacker.isAlive() && !attacker.isSpectator()
				&& LastStand.strike(this,attacker);
	}

	// Leave normal equipment and facing synchronization in LivingEntity.tick.
	@Override public void aiStep() { setDeltaMovement(Vec3.ZERO); }
	@Override public boolean isPushable() { return false; }
	@Override public boolean isAffectedByFluids() { return false; }
	@Override protected boolean isAffectedByBlocks() { return false; }
	@Override public boolean canUsePortal(boolean allowPassengers) { return false; }
	@Override public boolean isAffectedByPotions() { return false; }
	@Override public boolean fireImmune() { return true; }
	@Override public boolean canFreeze() { return false; }
	@Override public boolean canBreatheUnderwater() { return true; }
	@Override public boolean shouldDropExperience() { return false; }
	@Override protected void dropAllDeathLoot(ServerLevel level,DamageSource source) {}
}
