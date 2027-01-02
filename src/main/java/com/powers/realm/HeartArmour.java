package com.powers.realm;

import com.powers.PowersDataComponents;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A chestplate needs a complete circuit. A blade discharges through its target. */
public final class HeartArmour {
	static final BlockPos SWITCH=new BlockPos(2395,-14,2066);
	static final BlockPos NORTH=new BlockPos(2408,-16,2058), SOUTH=NORTH.south(20);
	public static final int CAPACITY=6;

	private HeartArmour() {}

	private static boolean suited(ServerPlayer p) {
		return p.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE)
				&& p.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
				&& p.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS)
				&& p.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS);
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean blade=who.getMainHandItem().is(Items.IRON_SWORD);
		if ((!NORTH.equals(pos) && !SOUTH.equals(pos)) || !blade && !who.getMainHandItem().isEmpty()
				|| !who.isAlive() || who.isSpectator() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		boolean free=TestingOverrides.unrestricted(p.getUUID()) || p.isCreative();
		var item=blade?p.getMainHandItem():p.getItemBySlot(EquipmentSlot.CHEST);
		var fuel=p.getOffhandItem();
		if (!p.blockPosition().equals(pos.above())) hint(p,"Stand on the stone inside the frame.");
		else if (!TestingOverrides.unrestricted(p.getUUID()) && !PlayerPowers.get(p).realmMemories().contains(WardMask.MEMORY))
			hint(p,"Mask your pulse in the Quiet Ward first.");
		else if (!blade && !suited(p)) hint(p,"Wear a full iron suit. The charge stays with your chestplate.");
		else if (item.getOrDefault(PowersDataComponents.HEART_CHARGES,0)>=CAPACITY) hint(p,"All six fuses are live.");
		else if (!free && !fuel.is(Items.REDSTONE_BLOCK)) hint(p,"Hold one block of redstone offhand.");
		else if (!TestingOverrides.unrestricted(p.getUUID()) && !powered(p)) hint(p,"Raise the lever by the west entrance at 2395, -14, 2066.");
		else {
			if (!free) fuel.shrink(1);
			item.set(PowersDataComponents.HEART_CHARGES,CAPACITY);
			p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK,p.getX(),p.getY()+1,p.getZ(),18,.3,.5,.3,.03);
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.6F);
			hint(p,blade?"Six fuses. Crouch and strike a monster to weaken it. Hold a Rainbow Crystal offhand to interrupt the First Vessel’s recovery.":"Six fuses. Keep all four pieces on to stop monster blows and Wither damage.");
		}
		return true;
	}

	public static float channelPressure(com.powers.entity.FirstVessel vessel,DamageSource hit,float pressure) {
		float maximum=vessel.effectiveMaximumHealth();
		if (vessel.effectiveHealth()<=0 || com.powers.boss.FirstVesselRules.channelInterrupted(pressure,maximum)) return pressure;
		return discharge(vessel,hit)?maximum:pressure;
	}

	public static boolean discharge(net.minecraft.world.entity.LivingEntity target,DamageSource hit) {
		boolean channel=target instanceof com.powers.entity.FirstVessel;
		if (!(hit.getEntity() instanceof ServerPlayer p) || hit.getDirectEntity()!=p
				|| !p.isShiftKeyDown() || !p.getMainHandItem().is(Items.IRON_SWORD)
				|| !hit.is(DamageTypes.PLAYER_ATTACK)) return false;
		var blade=p.getMainHandItem();
		int count=blade.getOrDefault(PowersDataComponents.HEART_CHARGES,0);
		if (count<=0 || !p.isAlive() || p.isSpectator() || !target.isAlive() || target.level()!=p.level()
				|| p.isAlliedTo(target) || !p.isWithinEntityInteractionRange(target,0) || !p.hasLineOfSight(target)
				|| !MagicUseGate.ongoingAllowed(p) || com.powers.power.AmethystDampening.hasAmethystItem(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())
				|| !com.powers.protection.PowerProtection.mayHarm(p,target)) return false;
		if (channel) {
			if (!p.getOffhandItem().is(com.powers.PowersItems.RAINBOW_CRYSTAL)) return false;
		} else if (!(target instanceof Enemy)
				|| target.hasEffect(MobEffects.WEAKNESS)
				|| !target.addEffect(com.powers.PowerStatusEffects.hidden(MobEffects.WEAKNESS,100,0,false,true),p)) return false;
		blade.set(PowersDataComponents.HEART_CHARGES,count-1);
		p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK,target.getX(),target.getY()+target.getBbHeight()*.6,target.getZ(),9,.18,.2,.18,.03);
		BeaconRescue.sound(p,target.position(),SoundEvents.BELL_RESONATE,.8F+count*.1F);
		hint(p,(channel?"Channel broken. ":"Weakened. ")+(count-1)+" of six fuses left.");
		return true;
	}

	private static boolean powered(ServerPlayer p) {
		if (!LoadedChunks.contains(p.level(),SWITCH)) return false;
		var state=p.level().getBlockState(SWITCH);
		return state.is(Blocks.LEVER) && state.getValue(BlockStateProperties.POWERED);
	}

	static boolean drawDecay(ServerPlayer p,ServerPlayer patient) {
		var chest=p.getItemBySlot(EquipmentSlot.CHEST);
		int count=chest.getOrDefault(PowersDataComponents.HEART_CHARGES,0);
		if (!suited(p) || count<=0) {
			hint(p,"Wear all four iron pieces and charge the chestplate first.");
			return false;
		}
		if (!patient.removeEffect(MobEffects.WITHER)) {
			hint(p,"No Wither to draw out.");
			return false;
		}
		chest.set(PowersDataComponents.HEART_CHARGES,count-1);
		BeaconRescue.sound(p,patient.position(),SoundEvents.BELL_RESONATE,1.4F);
		hint(patient,"Your decay broke against the iron.");
		hint(p,"Wither removed. "+(count-1)+" of six fuses left.");
		return true;
	}

	public static boolean absorb(ServerPlayer p,DamageSource hit) {
		if (!hit.is(DamageTypes.WITHER) && !(hit.is(DamageTypes.MOB_ATTACK)
				&& hit.getDirectEntity() instanceof Mob mob && mob instanceof Enemy && mob.isAlive()
				&& mob==hit.getEntity() && mob.level()==p.level() && mob.distanceToSqr(p)<=25)) return false;
		var chest=p.getItemBySlot(EquipmentSlot.CHEST);
		int count=chest.getOrDefault(PowersDataComponents.HEART_CHARGES,0);
		if (count<=0 || !suited(p) || !p.isAlive() || p.isSpectator()
				|| !MagicUseGate.ongoingAllowed(p) || com.powers.power.AmethystDampening.hasAmethystItem(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return false;
		chest.set(PowersDataComponents.HEART_CHARGES,count-1);
		BeaconRescue.sound(p,p.position(),SoundEvents.SHIELD_BLOCK.value(),.65F+count*.12F);
		hint(p,count==1?"Last fuse spent. Return to the forge.":(count-1)+" of six fuses left.");
		return true;
	}

	private static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Heart Forge · "+line).withColor(0xffbc97),true);
	}
}
