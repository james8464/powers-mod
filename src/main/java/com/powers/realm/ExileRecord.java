package com.powers.realm;

import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.ExileSeat;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;

import java.util.List;

/** One pair of boots for the west watch. A real book has priority over the camp ledger. */
public final class ExileRecord {
	public static final String READ="sunspire_exile_roll", COMPLETE="sunspire_west_watch";
	private static final int PRICE=4;
	private static final String OFFER="Use the lectern again with 4 gold ingots in one main-hand stack. "
			+"The watch takes four. Full gold armour then adds 10% to your direct Lightning Strike damage.";
	private static final String LEDGER="I gave my steward the vault key. He took the Yellow Crystal. "
			+"Darkness carried his orders in my voice. My watch left in stocking feet.";

	private ExileRecord() {}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return receipt(log);
		String desk="the empty lectern at "+ExileSeat.LECTERN.toShortString();
		if (log.contains(READ)) return "Return to "+desk+". "+OFFER;
		return "At Yellow’s camp turn west at 834, 86, -3147. Pass the cut logs, descend both flights and turn east. "
				+"Read "+desk+" with an empty main hand.";
	}

	static String receipt(List<String> log) {
		String boots=log.contains(Lockup.HOME)?"The two names you restored take the first watch in shifts."
				:"One pair of gold boots goes to the west watch.";
		String market=log.contains(CinderCountermand.COMPLETE)?" Their first patrol escorts the flour carts.":"";
		return boots+market+" Wear full gold armour for 10% more direct Lightning Strike damage.";
	}

	public static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		if (hand!=InteractionHand.MAIN_HAND || !ExileSeat.LECTERN.equals(pos) || !player.isAlive() || player.isSpectator()
				|| !player.isWithinBlockInteractionRange(pos,0) || player.getOffhandItem().is(ItemTags.LECTERN_BOOKS)) return false;
		var held=player.getMainHandItem();
		if (!held.isEmpty() && !held.is(Items.GOLD_INGOT)) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var desk=level.getBlockState(pos);
		if (!desk.is(Blocks.LECTERN) || desk.getValue(LecternBlock.HAS_BOOK)
				|| desk.getValue(LecternBlock.FACING)!=Direction.SOUTH || !level.getBlockState(pos.below()).is(Blocks.BARREL))
			return false;
		if (!(player instanceof ServerPlayer p) || p.hasDisconnected() || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (log.contains(COMPLETE)) return note(p,held.isEmpty()?receipt(log):"The boots are paid for. Keep your gold.");
		if (held.isEmpty()) {
			if (data.discoverRealmMemory(READ)) sound(p,false);
			return note(p,LEDGER+"\n"+OFFER);
		}
		if (!log.contains(READ)) return note(p,"Read the roll with an empty main hand before offering gold.");
		if (held.getCount()<PRICE) return note(p,"The smith needs 4 gold ingots in one stack.");
		if (data.discoverRealmMemory(COMPLETE)) {
			held.shrink(PRICE);
			sound(p,true);
			note(p,receipt(log));
		}
		return true;
	}

	private static boolean note(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("West watch · ").withColor(0xFFCC79)
				.append(Component.literal(line).withColor(0xE8DFCF)));
		return true;
	}

	private static void sound(ServerPlayer p,boolean paid) {
		var pos=ExileSeat.LECTERN;
		p.connection.send(new ClientboundSoundPacket(paid?SoundEvents.ARMOR_EQUIP_GOLD:SoundEvents.BOOK_PAGE_TURN,
				SoundSource.BLOCKS,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,.63F,1,p.getRandom().nextLong()));
	}

	public static boolean empowered(ServerPlayer caster) {
		return caster!=null && !caster.isSpectator() && caster.getItemBySlot(EquipmentSlot.HEAD).is(Items.GOLDEN_HELMET)
				&& caster.getItemBySlot(EquipmentSlot.CHEST).is(Items.GOLDEN_CHESTPLATE)
				&& caster.getItemBySlot(EquipmentSlot.LEGS).is(Items.GOLDEN_LEGGINGS)
				&& caster.getItemBySlot(EquipmentSlot.FEET).is(Items.GOLDEN_BOOTS)
				&& MagicUseGate.ongoingAllowed(caster) && !MindSessionManager.blocksOrdinaryMagic(caster.getUUID())
				&& PlayerPowers.get(caster).realmMemories().contains(COMPLETE);
	}

	/** The watch empowers the initial hit. Chains and Dominion echoes keep their own damage. */
	public static float lightningDamage(ServerPlayer caster,float base) {
		return base>0 && empowered(caster)?base*1.10F:base;
	}
}
