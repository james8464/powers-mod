package com.powers.realm;

import com.powers.PowersDataComponents;
import com.powers.PowersMod;
import com.powers.entity.FirstVessel;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** A single portable core. Every strike trades away one chance to escape the Vessel's control. */
public final class HeartStaff {
	static final BlockPos CRADLE=new BlockPos(2402,-25,2135);
	private static final Identifier MODEL=PowersMod.id("forge/heart_staff");

	private HeartStaff() {}

	public static boolean matches(ItemStack stack) {
		return stack.is(Items.BLAZE_ROD) && MODEL.equals(stack.get(DataComponents.ITEM_MODEL))
				&& stack.has(PowersDataComponents.HEART_CHARGES) && stack.getCount()==1;
	}

	static boolean touch(Player who,BlockPos pos) {
		if (!CRADLE.equals(pos) || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || who.isSpectator()
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !FerrymanGuard.present(p)) return true;
		var rod=p.getMainHandItem();
		return charge(p,pos,rod);
	}

	static boolean charge(ServerPlayer p,BlockPos pos,ItemStack rod) {
		boolean test=TestingOverrides.unrestricted(p.getUUID());
		boolean free=test || p.isCreative();
		if (!test && !PlayerPowers.get(p).realmMemories().contains(WardMask.MEMORY))
			return tell(p,"First, mask your pulse in the Quiet Ward.");
		if (!rod.is(Items.BLAZE_ROD) || rod.getCount()!=1)
			return tell(p,"Bring one blaze rod in your main hand and a block of redstone offhand.");
		if (rod.getOrDefault(PowersDataComponents.HEART_CHARGES,0)>=HeartArmour.CAPACITY)
			return tell(p,"The core is full.");
		if (!free && !p.getOffhandItem().is(Items.REDSTONE_BLOCK)) return tell(p,"Hold a redstone block offhand.");
		if (!free) p.getOffhandItem().shrink(1);
		rod.set(DataComponents.MAX_STACK_SIZE,1);
		rod.set(DataComponents.ITEM_MODEL,MODEL);
		rod.set(DataComponents.ITEM_NAME,Component.literal("Supercharged Redstone Staff").withColor(0xFF7262));
		rod.set(PowersDataComponents.HEART_CHARGES,HeartArmour.CAPACITY);
		BeaconRescue.sound(p,net.minecraft.world.phys.Vec3.atCenterOf(pos),SoundEvents.BEACON_ACTIVATE,1.55F);
		return tell(p,"Six fuses. Hold it against the Vessel’s bindings or strike the Vessel to weaken it.");
	}

	static boolean ready(ServerPlayer p,ItemStack item) {
		return matches(item) && item.getOrDefault(PowersDataComponents.HEART_CHARGES,0)>0
				&& p.isAlive() && !p.isSpectator() && MagicUseGate.ongoingAllowed(p)
				&& !com.powers.power.AmethystDampening.hasAmethystItem(p) && OrangeInquiry.siteAllowed(p,p.blockPosition());
	}

	/** Only deflect the Vessel's binding effects. Damage and unrelated status effects still land. */
	public static boolean ward(LivingEntity target) {
		if (!(target instanceof ServerPlayer p)) return false;
		if (LastMantle.cover(p,p)) return true;
		var rod=p.getMainHandItem();
		if (!ready(p,rod)) {
			rod=p.getOffhandItem();
			if (!ready(p,rod)) return LastMantle.rescue(p);
		}
		spend(p,rod,"Binding deflected.");
		return true;
	}

	/** Called only after a direct blow penetrates the Vessel's health layer. */
	public static float strike(FirstVessel boss,DamageSource source) {
		if (!(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity()!=p
				|| !source.is(DamageTypes.PLAYER_ATTACK) || !ready(p,p.getMainHandItem())
				|| boss.level()!=p.level() || p.isAlliedTo(boss) || !p.isWithinEntityInteractionRange(boss,0)
				|| !p.hasLineOfSight(boss) || !PowerProtection.mayHarm(p,boss)
				|| boss.hasEffect(MobEffects.WEAKNESS)
				|| !boss.addEffect(com.powers.PowerStatusEffects.hidden(MobEffects.WEAKNESS,100,1,false,true),p)) return 0;
		spend(p,p.getMainHandItem(),"Vessel weakened.");
		return 100;
	}

	static void spend(ServerPlayer p,ItemStack rod,String message) {
		int remaining=rod.getOrDefault(PowersDataComponents.HEART_CHARGES,0)-1;
		rod.set(PowersDataComponents.HEART_CHARGES,remaining);
		p.level().sendParticles(ParticleTypes.ELECTRIC_SPARK,p.getX(),p.getY()+1,p.getZ(),10,.3,.4,.3,.015);
		BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,.8F+.1F*remaining);
		tell(p,message+" "+remaining+" of six fuses left.");
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("Redstone Staff · "+line).withColor(0xffbc97),true);
		return true;
	}
}
