package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** The relic stays on display. Each visitor can accept a single gift at either pedestal. */
public final class ChamberGifts {
	public static final BlockPos ORANGE=new BlockPos(943,45,-4551);
	public static final BlockPos RED=new BlockPos(-81,58,-4560);
	private static final BlockPos AMBER=ORANGE.above(), RUBY=RED.above();

	private ChamberGifts() {}

	public static String key(ColourKingdom k) {
		return "bellwake_chamber_"+k.id();
	}

	private static boolean carriesSix(ServerPlayer player) {
		if (player==null) return false;
		for (var k:ColourKingdom.ALL) if (k!=ColourKingdom.RED) {
			var item=KingdomAnswers.stone(k);
			if (!player.getOffhandItem().is(item) && player.getInventory().getNonEquipmentItems()
					.stream().noneMatch(stack->stack.is(item))) return false;
		}
		return true;
	}

	private static String missing(ColourKingdom k,List<String> log,ServerPlayer player) {
		if (k==ColourKingdom.ORANGE) {
			if (log.contains(OrangeInquiry.COMPLETE) || log.contains(CopperHunt.COMPLETE)) return "";
			for (var job:HarbourOrders.Job.values()) if (!log.contains(job.key()))
				return "The shipwright trusts whoever solved the Missing Seal, bound the beast at Honey Hill or finished all six harbour deliveries. "
						+(OrangeInquiry.started(log) ? OrangeInquiry.guide(log) : HarbourOrders.next(log));
		} else {
			for (var city:ColourKingdom.ALL) if (city!=ColourKingdom.RED && !log.contains(SevenFares.key(city))) {
				if (carriesSix(player)) return "";
				return "Red comes last. Bring the six other colour crystals together and keep them, or take all six throne rubbings. "
						+"Brush the copper in "+city.capital()+" at "+SevenFares.copper(city)+".";
			}
		}
		return "";
	}

	public static String guide(ColourKingdom k,List<String> log) {
		return guide(k,log,null);
	}

	public static String guide(ColourKingdom k,ServerPlayer player) {
		return guide(k,PlayerPowers.get(player).realmMemories(),player);
	}

	private static String guide(ColourKingdom k,List<String> log,ServerPlayer player) {
		if (k!=ColourKingdom.ORANGE && k!=ColourKingdom.RED) return "";
		if (log.contains(key(k))) return "You’ve already taken the "+k.colourName()+" gift. "+lesson(k);
		String clue=missing(k,log,player);
		return clue.isEmpty() ? directions(k) : clue;
	}

	public static String directions(ColourKingdom k) {
		if (k!=ColourKingdom.ORANGE && k!=ColourKingdom.RED) return "";
		return (k==ColourKingdom.ORANGE
				? "Behind Orange Avenue, climb the stair at 880, 76, -4541. Descend the shaft. Follow the north walk around the lava, then head east under the harbour to "+ORANGE.toShortString()
				: "Take the rose walk around the west side of Ember Lodge. Slip through the birches at -80, 73, -4538. Descend the stairs to "+RED.toShortString())
				+". Use the glass or its lodestone with an empty main hand.";
	}

	private static String lesson(ColourKingdom k) {
		return k==ColourKingdom.ORANGE
				? "Sneak-use the Orange Crystal to switch between Clone Swarm and Creativity Manifestation."
				: "Red casts Inferno. Keep it in your offhand for quiet Teleports up to 24 blocks. Crouch and touch the pedestal with an empty hand to find Furnace Reach.";
	}

	/** HarbourOrders accepts main-hand clicks only. The orange stone sits flush with the floor. */
	public static boolean use(Player player,BlockPos pos) {
		ColourKingdom k;
		if (ORANGE.equals(pos) || AMBER.equals(pos)) k=ColourKingdom.ORANGE;
		else if (RED.equals(pos) || RUBY.equals(pos)) k=ColourKingdom.RED;
		else return false;
		var level=player.level();
		var base=k==ColourKingdom.ORANGE ? ORANGE : RED;
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(base).is(Blocks.LODESTONE)
				|| !level.getBlockState(base.above()).is(k==ColourKingdom.ORANGE
						? Blocks.STAINED_GLASS.orange() : Blocks.STAINED_GLASS.red())) return false;
		var item=KingdomAnswers.stone(k);
		// Holding use after receiving Red must not set the crypt on fire.
		if (!player.getMainHandItem().isEmpty()) return player.getMainHandItem().is(item);
		if (!(player instanceof ServerPlayer p) || !OrangeInquiry.allowed(p,base)
				|| !OrangeInquiry.allowed(p,base.above())
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		String clue=log.contains(key(k)) ? guide(k,log,p) : missing(k,log,p);
		if (!clue.isEmpty()) {
			p.sendSystemMessage(Component.literal(clue).withColor(k.colour()));
			return true;
		}
		// The empty hotbar slot is the destination even if every other slot is full.
		if (!data.discoverRealmMemory(key(k))) return true;
		p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
		String line=k==ColourKingdom.ORANGE
				? "The shipwright · When my boat split, I built another. Take this for the day you need two pairs of hands."
				: "The smith · Six hands carried the wounded. I stayed behind to keep the road lit. Now the fire is yours.";
		p.sendSystemMessage(Component.literal(line+" "+lesson(k)).withColor(k.colour()));
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME),
				SoundSource.BLOCKS,base.getX()+.5,base.getY()+1,base.getZ()+.5,.68F,
				k==ColourKingdom.ORANGE ? 1.2F : .75F,p.getRandom().nextLong()));
		return true;
	}
}
