package com.powers.realm;

import com.powers.PowersItems;
import com.powers.protection.PowerProtection;
import com.powers.PowerStatusEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.AABB;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.IrisfallHouse;
import com.powers.realm.worldgen.IrisfallMarket;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** An invitation at the waterfront. A promise made freely, outside the house. */
public final class IrisfallPromise {
	public static final String READING="irisfall_lectern";
	public static final String GIFT=ChamberGifts.key(ColourKingdom.VIOLET);
	private static final String READ="Take the south road to Z −3853. Turn east up the lantern stairs to the lectern at −1084, 99, −3886.";
	private static final String VOW="Crouch and touch the carved quartz beside the pink tulip at −1070, 90, −3856 with an empty hand.";

	private IrisfallPromise() {}

	enum Sample {
		FLOWERS(IrisfallMarket.FLOWERS,Items.ALLIUM,8,"A posy for the visitors’ table. "+READ),
		LOVE(IrisfallMarket.POTIONS,Items.POTION,1,"A love potion? It can mend a heart. What you do with it is your affair."),
		OVEN(IrisfallMarket.COOKIES,Items.COOKIE,4,"Two for the stairs and two for the walk home."),
		CATCH(IrisfallMarket.SALMON,Items.COOKED_SALMON,2,"Hot smoked this morning. Mind the bones."),
		PUFF(IrisfallMarket.PUFFER,Items.PUFFERFISH,1,"For brewing only. The cook refuses to touch these.");

		static final Sample[] ALL=values();
		final BlockPos pos;
		final Item item;
		final int count;
		final String note,key;

		Sample(BlockPos pos,Item item,int count,String note) {
			this.pos=pos;
			this.item=item;
			this.count=count;
			this.note=note;
			key="irisfall_market_"+name().toLowerCase(java.util.Locale.ROOT);
		}

		ItemStack stack() {
			if (this!=LOVE) return new ItemStack(item,count);
			var result=PotionContents.createItemStack(Items.POTION,Potions.HEALING);
			result.set(DataComponents.CUSTOM_NAME,Component.literal("Irisfall Love Potion").withColor(0xFFB4D4));
			return result;
		}
	}

	public static String guide(List<String> log) {
		if (log.contains(GIFT)) return "Follow the road east past the pond, then north. Crouch with Violet and touch the bell to lift a crouching friend, or the hanging chain to lift yourself.";
		return log.contains(READING) ? VOW : READ;
	}

	/** A pig on the west quay and one pink sheep above the fishmonger’s steps. */
	static int settle(ServerLevel l,RealmLandmarkSavedData history,int limit) {
		if (limit<1 || !l.isPositionEntityTicking(IrisfallMarket.CENTRE)
				|| !l.getBlockState(IrisfallMarket.CENTRE).is(Blocks.PURPUR_PILLAR)) return 0;
		int added=0;
		var dimension=l.dimension().identifier().toString();
		for (int side:new int[]{-1,1}) {
			String key=side<0?"irisfall_quay_pig":"irisfall_quay_sheep";
			var pos=IrisfallMarket.CENTRE.offset(11*side,1,0);
			if (history.isComplete(dimension,key) || !l.isPositionEntityTicking(pos)
					|| !l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),net.minecraft.core.Direction.UP)) continue;
			var animal=side<0 ? EntityTypes.PIG.create(l,EntitySpawnReason.STRUCTURE)
					: EntityTypes.SHEEP.create(l,EntitySpawnReason.STRUCTURE);
			if (!KingdomDefenderPosts.place(l,pos,animal)) continue;
			if (animal instanceof Sheep sheep) sheep.setColor(DyeColor.PINK);
			animal.setHomeTo(pos,5);
			if (!l.addFreshEntity(animal)) continue;
			history.complete(dimension,key);
			if (++added>=limit) break;
		}
		return added;
	}

	static final BlockPos BELL=new BlockPos(-998,88,-3882);
	static final BlockPos HOOK=new BlockPos(-1001,82,-3896);
	private static final AABB LANDING=new AABB(-1006,82,-3896,-998,84,-3892);
	private static final String LIFT="powers:irisfall_hoist";

	private static boolean hoist(Player actor,BlockPos pos) {
		boolean bell=pos.equals(BELL);
		if (!actor.getMainHandItem().is(PowersItems.VIOLET_CRYSTAL) || !actor.isShiftKeyDown()
				|| actor.isSpectator() || !actor.isAlive() || RealmAtlas.of(actor.level())!=RealmAtlas.BETWEEN
				|| !actor.isWithinBlockInteractionRange(pos,0)
				|| !actor.level().getBlockState(pos).is(bell?Blocks.BELL:Blocks.IRON_CHAIN)) return false;
		if (!(actor instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var l=p.level();
		var data=PlayerPowers.get(p);
		boolean free=com.powers.testing.TestingOverrides.unrestricted(p.getUUID());
		if (!free && data.cooldownReadyAt(LIFT)>l.getGameTime()) return say(p,"Let the line settle.");
		boolean lifted=false;
		for (var guest:l.getEntitiesOfClass(ServerPlayer.class,LANDING)) {
			if (!LANDING.contains(guest.position()) || !guest.isShiftKeyDown() || guest.isSpectator()
					|| guest.isPassenger() || guest.isVehicle() || guest.isSleeping() || guest.hasDisconnected()
					|| guest.hasEffect(MobEffects.LEVITATION)
					|| (bell ? !KingdomAnswers.acceptsRescue(p,guest) : guest!=p)
					|| !com.powers.power.MagicUseGate.ongoingAllowed(guest)
					|| !OrangeInquiry.allowed(guest,guest.blockPosition())
					|| !PowerProtection.mayRitual(p,l,guest.blockPosition())) continue;
			if (!guest.addEffect(PowerStatusEffects.hidden(MobEffects.LEVITATION,40,3,false,true))) continue;
			guest.addEffect(PowerStatusEffects.hidden(MobEffects.SLOW_FALLING,160,0,false,true));
			say(guest,"Drift south toward the lanterns.");
			lifted=true;
		}
		if (!lifted) return say(p,bell?"Have a friend crouch on the landing beneath the chain.":"Stand on the landing under the chain.");
		if (!free) data.setCooldown(LIFT,l.getGameTime()+160);
		BeaconRescue.sound(p,net.minecraft.world.phys.Vec3.atCenterOf(pos),SoundEvents.BELL_RESONATE,.84F);
		return true;
	}

	static boolean use(Player player,BlockPos pos) {
		if (BELL.equals(pos) || HOOK.equals(pos)) return hoist(player,pos);
		boolean read=pos.equals(IrisfallHouse.LECTERN),vow=pos.equals(IrisfallHouse.GARDEN);
		Sample sample=null;
		if (!read && !vow) {
			var m=IrisfallMarket.CENTRE;
			if (pos.getY()!=m.getY()+1 || Math.abs(pos.getZ()-m.getZ())>5 || Math.abs(pos.getX()-m.getX())>8) return false;
			// The pale square is a large hit target for a tiny dark button.
			for (var s:Sample.ALL) {
				if (s.pos.getX()!=pos.getX()) continue;
				int sign=Integer.signum(s.pos.getZ()-m.getZ());
				if (s.pos.equals(pos) || s.pos.getZ()+sign==pos.getZ()) sample=s;
			}
			if (sample==null) return false;
		}
		var l=player.level();
		if (RealmAtlas.of(l)!=RealmAtlas.BETWEEN || !player.isAlive() || player.isSpectator()
				|| !player.isWithinBlockInteractionRange(pos,0) || !l.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !l.getBlockState(pos).is(read?Blocks.LECTERN:vow?Blocks.CHISELED_QUARTZ_BLOCK:sample.pos.equals(pos)?Blocks.POLISHED_BLACKSTONE_BUTTON:Blocks.POLISHED_CALCITE))
			return false;
		if (sample!=null && (!l.getBlockState(sample.pos).is(Blocks.POLISHED_BLACKSTONE_BUTTON)
				|| !l.getBlockState(sample.pos.offset(0,0,Integer.signum(sample.pos.getZ()-IrisfallMarket.CENTRE.getZ())))
						.is(Blocks.POLISHED_CALCITE))) return false;
		if (!player.getMainHandItem().isEmpty())
			return vow && player.getMainHandItem().is(PowersItems.VIOLET_CRYSTAL);
		if (!(player instanceof ServerPlayer p) || !TideKeeper.ready(p,sample==null ? pos : sample.pos)
				|| sample!=null && !OrangeInquiry.siteAllowed(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (sample!=null) {
			if (!data.discoverRealmMemory(sample.key)) return say(p,"You’ve had your share. "+guide(log));
			p.setItemInHand(InteractionHand.MAIN_HAND,sample.stack());
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.ITEM_PICKUP,.8F);
			return say(p,sample.note);
		}
		if (log.contains(GIFT)) return say(p,guide(log));
		if (read) {
			if (data.discoverRealmMemory(READING)) PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.BOOK_PAGE_TURN.value(),.85F);
			return say(p,"When the last boat leaves, would you turn back for someone wearing your enemy’s colours? "
					+"If you would, make that promise in the garden. "+VOW);
		}
		if (!log.contains(READING)) return say(p,READ);
		if (!p.isShiftKeyDown()) return say(p,VOW);
		if (data.discoverRealmMemory(GIFT)) {
			p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(PowersItems.VIOLET_CRYSTAL));
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,1.44F);
			say(p,"Then take Violet. May you never have to choose who gets the last seat.");
		}
		return true;
	}

	private static boolean say(ServerPlayer p,String story) {
		p.sendSystemMessage(Component.literal("Irisfall · "+story).withColor(0xFFC2DC));
		return true;
	}
}
