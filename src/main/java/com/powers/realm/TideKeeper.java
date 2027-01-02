package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.PowersItems;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.CanopyCourt;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.SeaCavern;
import com.powers.realm.worldgen.SeaTemple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The keeper lends Green to anyone who remembers one of the four families lost at sea. */
public final class TideKeeper {
	static final BlockPos COUNCIL=new BlockPos(1600,70,-1492), BREAKER=new BlockPos(1579,70,-1531);
	private static final String TIDE="powers:held_breaker";
	static final BlockPos EMERALD=SeaTemple.CHEST.below(2);
	public static final String GIFT="bellwake_chamber_green";
	private static final String ASK="Empty hand · touch one bell, basin, chart table or copper boat lamp.";
	private static final String HOME="Touch the emerald under the chest to go back to the jetty.";

	private TideKeeper() {}

	enum Name {
		CHART(31,27,33,Blocks.CARTOGRAPHY_TABLE,SoundEvents.BOOK_PAGE_TURN.value(),
				"Nell drew the channel by lantern light. On her last chart the reef is a mile nearer the town."),
		BELL(-28,28,29,Blocks.BELL,SoundEvents.BELL_BLOCK,
				"Orin rang the warning until the rope cut his hands. The last boat cleared the quay on the ninth stroke."),
		WATER(-29,28,-29,Blocks.WATER_CAULDRON,SoundEvents.BUCKET_FILL,
				"Mira filled this basin with rain. Her children carried the water to the sick. It still tastes sweet."),
		BOAT(29,30,-34,Blocks.COPPER_LANTERN.waxed().weathered(),SoundEvents.BOAT_PADDLE_WATER,
				"Perrin gave his coat to patch this sail. Seven children came home under it.");

		static final Name[] ALL=values();
		final BlockPos pos;
		final Block block;
		final SoundEvent voice;
		final String story,key;

		Name(int x,int y,int z,Block block,SoundEvent voice,String story) {
			pos=SeaTemple.CHEST.offset(x,y-32,z);
			this.block=block;
			this.voice=voice;
			this.story=story;
			key="tide_"+name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static boolean heard(List<String> memories) {
		for (var name:Name.ALL) if (memories.contains(name.key)) return true;
		return false;
	}

	static boolean use(Player player,BlockPos pos) {
		if (COUNCIL.equals(pos) || BREAKER.equals(pos)) return hold(player,pos);
		boolean leave=CanopyCourt.LEVER.equals(pos),home=EMERALD.equals(pos);
		boolean chest=SeaTemple.CHEST.equals(pos),cave=SeaCavern.BUTTON.equals(pos);
		Name name=null;
		if (!leave && !home && !chest && !cave) {
			if (pos.getX()<3130 || pos.getX()>3191 || pos.getY()<91 || pos.getY()>94) return false;
			for (var n:Name.ALL) if (n.pos.equals(pos)) name=n;
			if (name==null) return false;
		}
		var hand=player.getMainHandItem();
		boolean green=hand.is(PowersItems.GREEN_CRYSTAL);
		if (leave && !player.isShiftKeyDown() || !hand.isEmpty() && !(green && (home || chest))
				|| !player.isAlive() || player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		Block expected=leave ? Blocks.LEVER : home ? Blocks.EMERALD_BLOCK : chest ? Blocks.CHEST
				: cave ? Blocks.POLISHED_BLACKSTONE_BUTTON : name.block;
		if (!player.level().getBlockState(pos).is(expected)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!ready(p,pos)) return true;
		if (leave || home) return TidePassage.start(p,pos,green);
		if (cave) {
			if (!p.level().getBlockState(pos.west()).is(Blocks.CHISELED_QUARTZ_BLOCK)
					|| !OrangeInquiry.siteAllowed(p,pos.west())) return true;
			boolean speed=refresh(p,MobEffects.DOLPHINS_GRACE);
			boolean breath=refresh(p,MobEffects.WATER_BREATHING);
			if (speed || breath) {
				BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.CONDUIT_ACTIVATE,1.2F);
				say(p,"Ninety seconds of breath and speed. Swim north for the falls. There’s air behind the curtain.");
			}
			return true;
		}
		var data=PlayerPowers.get(p);
		if (name!=null) {
			if (data.discoverRealmMemory(name.key)) {
				BeaconRescue.sound(p,Vec3.atCenterOf(pos),name.voice,.86F);
				say(p,name.story+(data.realmMemories().contains(GIFT) ? "" : " The keeper waits at the central chest."));
			} else p.sendSystemMessage(Component.literal("The keeper remembers. The chest is in the centre."),true);
			return true;
		}
		var log=data.realmMemories();
		if (log.contains(GIFT) || green) {
			p.sendSystemMessage(Component.literal(HOME),true);
			return true;
		}
		if (!heard(log)) {
			p.sendSystemMessage(Component.literal(ASK),true);
			return true;
		}
		if (shrine(p) && data.discoverRealmMemory(GIFT)) {
			p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(PowersItems.GREEN_CRYSTAL));
			BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_ACTIVATE,.75F);
			say(p,"Keep their names. Carry Green to the living. Aim Life Bloom at wild Darkness to pin it down. "+HOME);
		}
		return true;
	}

	private static boolean hold(Player player,BlockPos pos) {
		boolean wave=BREAKER.equals(pos);
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0)
				|| !player.level().getBlockState(pos).is(wave?Blocks.LODESTONE:Blocks.LECTERN)
				|| (wave?!player.getMainHandItem().is(Items.CLOCK):!player.getMainHandItem().isEmpty())) return false;
		if (!(player instanceof ServerPlayer p) || !ready(p,pos) || !RealmTether.capture(p).matches(p)) return true;
		var data=PlayerPowers.get(p);
		long now=p.level().getGameTime();
		boolean free=com.powers.testing.TestingOverrides.unrestricted(p.getUUID());
		if (wave) {
			if (!free && !data.realmMemories().contains(BorrowedSeconds.LEARNED)) {
				say(p,"Wind a clock at the east market lapis in the Hub, 86, 66, −3088.");
				return true;
			}
			data.setCooldown(TIDE,now+1200);
			BeaconRescue.sound(p,p.position(),SoundEvents.CONDUIT_ACTIVATE,.65F);
			p.level().sendParticles(p,net.minecraft.core.particles.ParticleTypes.SNOWFLAKE,true,false,
					pos.getX()+.5,pos.getY()+1.4,pos.getZ()+.5,24,.7,.25,.7,.03);
			say(p,"The tide is holding. Take the south walk, then turn east. Touch the council lectern empty-handed within one minute.");
		} else if (!free && data.cooldownReadyAt(TIDE)<=now) {
			say(p,"Hold the wave with a clock at the north pier, 1579, 70, −1531. Then return here.");
		} else {
			data.setCooldown(TIDE,0);
			if (data.discoverRealmMemory(GIFT)) {
				p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(PowersItems.GREEN_CRYSTAL));
				say(p,"The families on the water saw you hold the tide. You have their blessing. Take Green.");
			} else say(p,"Green is already in your keeping. The watch will remember you.");
			BeaconRescue.sound(p,p.position(),SoundEvents.BELL_RESONATE,1.25F);
			com.powers.network.PowersPackets.syncTo(p);
		}
		return true;
	}

	private static boolean refresh(ServerPlayer p,Holder<MobEffect> effect) {
		var current=p.getEffect(effect);
		if (current!=null && (current.isInfiniteDuration() || current.getDuration()>=1600)) return false;
		return p.addEffect(PowerStatusEffects.hidden(effect,1800,0,true,false));
	}

	static boolean ready(ServerPlayer p,BlockPos pos) {
		return !p.isSleeping() && !p.isVehicle() && !p.isPassenger() && !p.hasDisconnected()
				&& MagicUseGate.ongoingAllowed(p) && RealmTether.visible(p,pos) && OrangeInquiry.allowed(p,pos)
				&& PowerProtection.mayRitual(p,p.level(),p.blockPosition());
	}

	static boolean shrine(ServerPlayer p) {
		var level=p.level();
		var rod=EMERALD.above();
		return level.getBlockState(EMERALD).is(Blocks.EMERALD_BLOCK) && level.getBlockState(rod).is(Blocks.END_ROD)
				&& level.getBlockState(SeaTemple.CHEST).is(Blocks.CHEST)
				&& OrangeInquiry.siteAllowed(p,EMERALD) && OrangeInquiry.siteAllowed(p,rod)
				&& OrangeInquiry.siteAllowed(p,SeaTemple.CHEST);
	}

	static void say(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("The keeper · "+text).withColor(0xA0E7D6));
	}
}
