package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.util.LoadedChunks;
import com.powers.protection.PowerProtection;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.LecternBlock;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The classroom register only appears to its reader. A real book always has the desk. */
public final class GreatRegister {
	public static final BlockPos DESK=new BlockPos(8,96,-3309);
	private static final Map<ServerPlayer,Integer> NEXT_PAGE=new WeakHashMap<>();

	static final BlockPos GATE=new BlockPos(13,96,-3265);
	static final String RIVER="library_river";
	private static final String RIDDLE="A thousand mouths drink from me. I have banks, but no gold. I run from the hills to the sea. "
			+"Bring me a bucket of what I carry.";
	private static final String PRIVATE="Crouch at the empty lectern at "+DESK.toShortString()+" and touch it empty-handed to read the page I kept.";

	private GreatRegister() {}

	public static String door(String question,List<String> log) {
		if (question.contains("window")) return "He left a hole in the red window. Walk north from -6, 95, -3266. Mind the vines.";
		if (log.contains(RIVER)) return PRIVATE;
		if (question.contains("answer") || question.contains("solve"))
			return "A river. Take a water bucket to the green copper under the lantern at "+GATE.toShortString()+". The gate will leave it full.";
		return "At the Great Library, touch the green copper under the right lantern at "+GATE.toShortString()+" with an empty hand. Listen to the wood.";
	}

	static boolean gate(Player who,BlockPos pos) {
		if (!GATE.equals(pos) || !who.isAlive() || who.isSpectator() || !who.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN) return false;
		var held=who.getMainHandItem();
		boolean water=held.is(Items.WATER_BUCKET);
		if (!held.isEmpty() && !water && !held.is(Items.PUFFERFISH)) return false;
		if (!who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(Blocks.CHISELED_COPPER.waxed().weathered())) return false;
		if (!(who instanceof ServerPlayer p)) return true;
		var l=p.level();
		if (!LoadedChunks.contains(l,pos) || !l.getBlockState(pos.above()).is(Blocks.LANTERN)
				|| !l.getBlockState(pos.below()).is(Blocks.CHISELED_STONE_BRICKS)
				|| !FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)
				|| !OrangeInquiry.siteAllowed(p,pos.above()) || !OrangeInquiry.siteAllowed(p,pos.below())) return true;
		var data=PlayerPowers.get(p);
		boolean first=water && data.discoverRealmMemory(RIVER);
		if (first) PowersPackets.syncTo(p);
		int now=l.getServer().getTickCount();
		if (!first && now<NEXT_PAGE.getOrDefault(p,0)) return true;
		NEXT_PAGE.put(p,now+14);
		String words=held.is(Items.PUFFERFISH)?"The last visitor tried that too. Keep your fish."
				: first?"A river. You can have your water back. "+PRIVATE
				: data.realmMemories().contains(RIVER)?PRIVATE:RIDDLE;
		BeaconRescue.sound(p,Vec3.atCenterOf(pos),first?SoundEvents.BUCKET_FILL:SoundEvents.WOODEN_DOOR_OPEN,first?.92F:.58F);
		p.sendSystemMessage(Component.literal("The oak gate · ").withColor(0xFFCD85)
				.append(Component.literal(words).withColor(0xF2E5CE)));
		return true;
	}

	public static String guide(List<String> log) {
		return "Walk north from the Hub to the Great Library. Use the vacant lectern at "+DESK.toShortString()
				+" with an empty main hand to read "+(log.contains(CinderCountermand.COMPLETE) ? "the market roll"
				: log.contains(WhiteWitness.KEEP) || log.contains(WhiteWitness.LEND) ? "the guard’s entry" : "the class roll")
				+", or hold one colour crystal for directions.";
	}

	static String entry(List<String> log) {
		String guard=log.contains(WhiteWitness.KEEP) ? "The guard’s name is back on the roll. You recognise your own handwriting."
				: log.contains(WhiteWitness.LEND) ? "The guard’s line shines with the light you lent."
				: "Seven signed the roll. An eighth line has been scraped clean.";
		if (log.contains(CinderCountermand.COMPLETE))
			return guard+" A floury thumbprint on the next page. Every child from Sunspire’s market answered roll call.";
		if (log.contains(StillSeaTrial.COMPLETE) && !log.contains(WhiteWitness.KEEP) && !log.contains(WhiteWitness.LEND))
			return guard+" A note in the margin. Brush the gold-marked lodestone at 8, 64, 966 on the Still Sea.";
		return guard+" The teacher left a map folded under each colour.";
	}

	static String route(ColourKingdom k,List<String> log) {
		return switch (k) {
			case ORANGE -> "Glass Wood · Follow the path north from 814, 80, -4541. Brush the bell at "+GlassLesson.BELL.toShortString()+".";
			case YELLOW -> "Keep Yellow in your offhand. Read the infirmary lectern at "+SecondPulse.DESK.toShortString()+" with an empty main hand.";
			case BLUE -> "In the northern vault, clear the aisle. Brush the lapis seal at "+VaultWake.SEAL.toShortString()+".";
			case INDIGO -> "Turn west at Z -3363. Climb the tower to -1262, 240, -3366. Dive north down the shaft into the pool.";
			case RED, GREEN, VIOLET -> {
				var post=WatchPost.at(k.ordinal());
				yield log.contains(post.key()) && !log.contains(SevenFares.key(k))
						? "Brush the copper in front of the throne at "+SevenFares.copper(k)+" for the missing fare."
						: post.directions();
			}
		};
	}

	/** Capture the same gesture on both sides so the crystal cannot also cast. */
	public static boolean use(Player player,InteractionHand hand,BlockPos pos) {
		if (!DESK.equals(pos) || hand!=InteractionHand.MAIN_HAND || !player.isAlive() || player.isSpectator()
				|| !player.isWithinBlockInteractionRange(pos,0) || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| player.getOffhandItem().is(ItemTags.LECTERN_BOOKS)) return false;
		var desk=player.level().getBlockState(pos);
		if (!desk.is(Blocks.LECTERN) || desk.getValue(LecternBlock.HAS_BOOK)
				|| desk.getValue(LecternBlock.FACING)!=Direction.SOUTH
				|| !player.level().getBlockState(pos.below()).is(Blocks.OCHRE_FROGLIGHT)) return false;
		var held=player.getMainHandItem();
		ColourKingdom colour=null;
		if (!held.isEmpty()) {
			for (var k:ColourKingdom.ALL) if (held.is(KingdomAnswers.stone(k))) {
				colour=k;
				break;
			}
			if (colour==null) return false;
		}
		if (!(player instanceof ServerPlayer p)) return true;
		int now=p.level().getServer().getTickCount();
		if (now<NEXT_PAGE.getOrDefault(p,0) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		NEXT_PAGE.put(p,now+20);
		var log=PlayerPowers.get(p).realmMemories();
		String page=colour==null ? entry(log)+"\nUse a colour crystal here for directions."
				: colour.capital()+" · "+route(colour,log);
		if (colour==null && p.isShiftKeyDown() && log.contains(RIVER))
			page="A red reader signed away his own name to wear another. He borrowed a king’s face, but the crown gave him no power. "
					+"A copy inherits the weakness of the face it steals.\n"+WitnessLesson.guide(log);
		p.sendSystemMessage(Component.literal("Great Library · ").withColor(0xFFCF7D)
				.append(Component.literal(page).withColor(0xF4E9CD)));
		p.connection.send(new ClientboundSoundPacket(SoundEvents.BOOK_PAGE_TURN,SoundSource.BLOCKS,
				pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,.52F,1,p.getRandom().nextLong()));
		return true;
	}
}
