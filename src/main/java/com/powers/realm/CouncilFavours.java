package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.entity.KingdomCitizen;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.BoundedEntityCandidates;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** The people at the back of the queue. Held items are shown, never taken. */
public final class CouncilFavours {
	static final BlockPos PORCH=new BlockPos(839,90,-4464), STALL=new BlockPos(827,90,-4472);
	static final BlockPos OAK=new BlockPos(777,90,-4445), BENCH=new BlockPos(792,90,-4437);
	static final BlockPos BRICK=PORCH.south(2), MELON=STALL.offset(-4,1,-2);
	static final BlockPos WEST_SEAT=OAK.west(3), EAST_SEAT=BENCH.east(2);
	static final BlockPos LEDGER=new BlockPos(838,106,-4455), GROVE=new BlockPos(784,89,-4440);
	static final String STICK="orange_forked_stick", WHITE="orange_need_rest", ORANGE="orange_ready";
	static final String QUIET="orange_oak_shade", READ="orange_last_entry", RETURN="orange_invited";
	public static final String COMPLETE="orange_short_walk";

	private CouncilFavours() {}

	private static boolean answered(List<String> log) {
		return log.contains(WHITE) || log.contains(ORANGE);
	}

	private static boolean ready(List<String> log) {
		return log.contains(STICK) && answered(log) && log.contains(QUIET) && log.contains(RETURN);
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "The clerk has a place at supper. The grove’s gift is yours already.";
		if (!log.contains(STICK)) return "Turn south by the Warden at 814, 80, -4516. At the top go east. "
				+"Show the neighbour on the porch a stick near "+PORCH.toShortString()+". If they’re away, tap the bottom brick just east of the double doors.";
		if (!answered(log)) return "Show the flower seller near "+STALL.toShortString()
				+" a white tulip for a rest or an orange one if you feel ready. If the stall is empty, tap the melon on the counter.";
		if (!log.contains(READ)) return "Enter the brick hall. Take the east stairs, cross the gallery and climb the west stairs. "
				+"Read the empty lectern at "+LEDGER.toShortString()+" with an empty main hand.";
		if (!log.contains(QUIET)) return "At the west end of the avenue, turn south into the grove. "
				+"Crouch with an empty main hand and talk to the wool carrier near "+OAK.toShortString()+". If they’re away, touch the middle of the west bench.";
		if (!log.contains(RETURN)) return "Bring the invitation to the clerk holding paper near "+BENCH.toShortString()
				+". Speak with an empty main hand. If the clerk is away, touch the middle of the east bench.";
		return "Touch the grove lodestone at "+GROVE.toShortString()+" with an empty main hand for two minutes of Speed I.";
	}

	/** The server identifies each neighbour by their persistent home, even while they are out for a walk. */
	public static boolean visit(Player player,KingdomCitizen resident,InteractionHand hand) {
		if (hand!=InteractionHand.MAIN_HAND || resident.kingdom()!=ColourKingdom.ORANGE
				|| !resident.isAlive() || !player.isAlive() || player.isSpectator() || player.level()!=resident.level()
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
		var held=player.getMainHandItem();
		if (!held.isEmpty() && !held.is(Items.STICK) && !held.is(Items.WHITE_TULIP) && !held.is(Items.ORANGE_TULIP))
			return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!resident.hasHome()) return false;
		var home=resident.getHomePosition();
		if (!PORCH.equals(home) && !STALL.equals(home) && !BENCH.equals(home) && !OAK.equals(home)) return false;
		if (!player.isWithinEntityInteractionRange(resident.getBoundingBox(),0) || !player.hasLineOfSight(resident)
				|| !allowed(p,resident.blockPosition())) return true;
		return favour(p,home,false);
	}

	private static boolean favour(ServerPlayer p,BlockPos home,boolean away) {
		var held=p.getMainHandItem();
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (PORCH.equals(home)) {
			if (log.contains(STICK)) return tell(p,away?guide(log):"Mine’s still a little longer. Did you see the flowers across the way?");
			if (!held.is(Items.STICK)) return tell(p,"I found this forked one by the gate. Could you show me your stick? Just to compare.");
			data.discoverRealmMemory(STICK);
			return answer(p,away?"A twig scratched into the brick forks just above the tip of yours."
					:"Yours is straighter. Mine makes a better catapult. Let’s keep our own.");
		}
		if (STALL.equals(home)) {
			if (answered(log)) {
				if (away) return tell(p,guide(log));
				return tell(p,log.contains(WHITE)?"I kept a shady seat for you under the oak."
						:"There’s an orange tulip in the window for you.");
			}
			if (!held.is(Items.ORANGE_TULIP) && !held.is(Items.WHITE_TULIP))
				return tell(p,"Everyone asks what you can do. How are you? Show me a white tulip if you need a rest, orange if you’re ready.");
			boolean rest=held.is(Items.WHITE_TULIP);
			data.discoverRealmMemory(rest?WHITE:ORANGE);
			if (away) return answer(p,rest?"The white tally reads ‘Save a seat in the shade.’":"The orange tally reads ‘Ready.’");
			return answer(p,rest?"Then take a minute. I’ll mind your place in the queue."
					:"There’s that spark again. Save a little of it for yourself.");
		}
		if (OAK.equals(home)) {
			if (log.contains(QUIET)) return tell(p,away?guide(log):"Hear that? A wren. It’s been there all morning.");
			if (!held.isEmpty() || !p.isShiftKeyDown()) return tell(p,"The hall’s so loud. Would you crouch here with me? Empty hand, please.");
			data.discoverRealmMemory(QUIET);
			return answer(p,away?"A wren sings over a tuft of wool caught in the oak."
					:"I could hear those twelve keys all the way out here. Now I can hear the leaves again.");
		}
		if (log.contains(RETURN)) return tell(p,away?guide(log):"I’ve set out the extra plate. I’m coming in this time.");
		if (away && !log.contains(READ)) return tell(p,"A scrap of paper points to the supper roll at "+LEDGER.toShortString()+" in the attic.");
		if (!held.isEmpty() || !log.contains(READ)) return tell(p,"I wrote the supper list. I can’t put myself on it. "
				+"Read the empty attic lectern at "+LEDGER.toShortString()+", then come back empty-handed.");
		data.discoverRealmMemory(RETURN);
		return answer(p,away?"You tuck the invitation under the clerk’s papers. One more chair at supper."
				:"That last seat is mine? All these years I’ve eaten on the steps.");
	}

	public static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		boolean book=LEDGER.equals(pos);
		var home=BRICK.equals(pos)?PORCH:MELON.equals(pos)?STALL:WEST_SEAT.equals(pos)?OAK:EAST_SEAT.equals(pos)?BENCH:null;
		if ((home==null && !book && !GROVE.equals(pos)) || hand!=InteractionHand.MAIN_HAND || !player.isAlive()
				|| player.isSpectator() || !player.isWithinBlockInteractionRange(pos,0)
				|| book && player.getOffhandItem().is(ItemTags.LECTERN_BOOKS)) return false;
		var level=player.level();
		if (RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		if (home!=null) return atStation(player,pos,home);
		if (!player.getMainHandItem().isEmpty()) return false;
		var block=level.getBlockState(pos);
		if (book) {
			if (!block.is(Blocks.LECTERN) || block.getValue(LecternBlock.HAS_BOOK)
					|| block.getValue(LecternBlock.FACING)!=Direction.SOUTH) return false;
		} else if (!block.is(Blocks.LODESTONE)) return false;
		if (!(player instanceof ServerPlayer p) || !allowed(p,pos)) return true;
		var data=PlayerPowers.get(p);
		if (book) {
			if (data.discoverRealmMemory(READ)) sound(p,pos);
			if (data.realmMemories().contains(RETURN)) return tell(p,"Supper roll · The clerk has signed in beside the others.");
			return tell(p,"Supper roll · One more chair for the hand that wrote these names. "
					+"Tell the clerk carrying paper near "+BENCH.toShortString()+" in the grove. Go empty-handed. If the clerk is away, touch the middle of the east bench.");
		}
		var log=data.realmMemories();
		if (log.contains(COMPLETE) || !ready(log)) return tell(p,guide(log));
		if (p.hasEffect(MobEffects.SPEED)) return tell(p,"The grove can wait. Return when your Speed wears off.");
		if (data.discoverRealmMemory(COMPLETE)) {
			p.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED,2400,0,true,true));
			sound(p,pos);
			tell(p,(log.contains(WHITE)?"The bench is still warm from your rest.":"Orange petals catch on your boots.")
					+" The walk home feels lighter. Speed I for two minutes.");
		}
		return true;
	}

	// The street saves each household once. A lost resident leaves a trace on the original fixture.
	private static boolean atStation(Player player,BlockPos pos,BlockPos home) {
		var held=player.getMainHandItem();
		var block=player.level().getBlockState(pos);
		if (PORCH.equals(home)) {
			if (!block.is(Blocks.BRICKS) || !held.is(Items.STICK)) return false;
		} else if (STALL.equals(home)) {
			if (!block.is(Blocks.MELON) || !held.is(Items.WHITE_TULIP) && !held.is(Items.ORANGE_TULIP)) return false;
		} else if (!block.is(Blocks.OAK_STAIRS) || !held.isEmpty() || OAK.equals(home) && !player.isShiftKeyDown()) return false;
		if (!(player instanceof ServerPlayer p) || !LoadedChunks.contains(p.level(),home)
				|| !allowed(p,pos) || !OrangeInquiry.allowed(p,home)) return true;
		if (!BoundedEntityCandidates.ofClass(p.level(),KingdomCitizen.class,new AABB(home).inflate(6),8,
				c -> c.isAlive() && c.kingdom()==ColourKingdom.ORANGE && c.hasHome()
						&& home.equals(c.getHomePosition()) && p.hasLineOfSight(c)).isEmpty())
			return tell(p,"Your neighbour is close by. Speak to them directly.");
		return favour(p,home,true);
	}

	private static void sound(ServerPlayer p,BlockPos pos) {
		p.connection.send(new ClientboundSoundPacket(LEDGER.equals(pos)?SoundEvents.BOOK_PAGE_TURN:SoundEvents.ARMOR_EQUIP_LEATHER,
				SoundSource.BLOCKS,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,.6F,1,p.getRandom().nextLong()));
	}

	private static boolean allowed(ServerPlayer p,BlockPos pos) {
		return !p.hasDisconnected() && OrangeInquiry.allowed(p,pos)
				&& PowerProtection.mayRitual(p,p.level(),p.blockPosition());
	}

	private static boolean answer(ServerPlayer p,String reply) {
		var log=PlayerPowers.get(p).realmMemories();
		return tell(p,ready(log)?reply+" "+guide(log):reply);
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xFFC46B));
		return true;
	}
}
