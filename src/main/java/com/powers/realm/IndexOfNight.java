package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.SeaDesk;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.LibraryCatalogue.CABINET;
import static com.powers.realm.worldgen.LibraryCatalogue.DESK;

/** The carpenter cut the upper landing from a discarded chart. The sixth strip holds the cabinet number. */
public final class IndexOfNight {
	static final String NOTE="night_index", MARK="night_colour", BOUND="night_bound", SEEN="night_breach";
	static final BlockPos INDIGO=new BlockPos(10,100,-3323);
	private static final String START="Read the empty lectern by the white tulip at 2, 96, -3310 in the Great Library. Bring one plain book.";
	private static final String CLUE="Halfway up the main stairs, seven colours shine underfoot. Count from red. Touch the sixth pane with an empty hand.";
	private static final String BIND="Climb to the brass dial at 8, 109, -3339. Crouch and touch the carved bookshelf with one plain book in your main hand. It becomes your copy.";
	private static final String SEA="On the Still Sea go west from the return stone to -60, 65, 920. Hold the Index in your off hand. Crouch, touch either grey chair with an empty hand and look past the board to your right.";
	private static final String GLASS="Long sight · Learn Star sight at Emberwatch. With the Index in your off hand, aim a spyglass at an invisible monster up to 40 blocks away.";
	private static final Map<ServerPlayer,Reading> READERS=new IdentityHashMap<>();

	private IndexOfNight() {}

	private static Filterable<Component> page(String s) {
		return Filterable.passThrough(Component.literal(s));
	}

	private static final WrittenBookContent COPY=new WrittenBookContent(
			Filterable.passThrough("Index of Night"),"The west clerk",0,List.of(
			page("Missing names\n\nThe traveller gave no name. I tried to enter him under Stars. The carpenter moved my hand six lines down, to Indigo."),
			page("A loose page\n\nHe could see a light go out in one world from the window of another. I asked if he could hear us too.\n\nHe knocked on the back of the paper."),
			page("The breach\n\nThe dark found the road he used. It came up through the glass. The first thing it swallowed was its own reflection."),
			page("The lesson\n\nStill Sea, west of the return stone\n-60, 65, 920\n\nCarry this in your off hand. Crouch and touch either chair with an empty hand. Look right of the board."),
			page("Long sight\n\nLearn Star sight at the red observatory. Carry this in your off hand. Look straight at a hidden monster with a spyglass. Reach extends to 40 blocks."),
			page("Inside cover\n\nPass this copy on. For another, crouch and use one plain book on the carved shelf under the gold dial at 8, 109, -3339.")),true);

	static ItemStack copy() {
		var book=new ItemStack(Items.WRITTEN_BOOK);
		book.set(DataComponents.WRITTEN_BOOK_CONTENT,COPY);
		return book;
	}

	static boolean isCopy(ItemStack book) {
		return book.is(Items.WRITTEN_BOOK) && COPY.equals(book.get(DataComponents.WRITTEN_BOOK_CONTENT));
	}

	public static String guide(List<String> log,boolean lesson,boolean longSight) {
		if (longSight) return GLASS;
		if (lesson) return SEA;
		if (log.contains(BOUND)) return (log.contains(SEEN)?GLASS:SEA)+" For another copy, take one book to the brass dial at 8, 109, -3339. Crouch and touch the carved shelf.";
		return log.contains(MARK)?BIND:log.contains(NOTE)?CLUE:START;
	}

	private static boolean stripe(BlockPos pos) {
		return pos.getY()==INDIGO.getY() && pos.getZ()==INDIGO.getZ() && pos.getX()>=5 && pos.getX()<=11;
	}

	static boolean use(Player who,BlockPos pos) {
		boolean seat=pos.equals(SeaDesk.LEFT) || pos.equals(SeaDesk.RIGHT);
		boolean board=pos.equals(SeaDesk.BOARD), shelf=pos.equals(CABINET);
		if ((!shelf && !seat && !board && !pos.equals(DESK) && !stripe(pos)) || who.isSpectator() || !who.isAlive()
				|| !who.isWithinBlockInteractionRange(pos,0) || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var hand=who.getMainHandItem();
		if (shelf ? !who.isShiftKeyDown() || !hand.is(Items.BOOK) : !hand.isEmpty()) return false;
		var block=who.level().getBlockState(pos);
		if (shelf && !block.is(Blocks.CHISELED_BOOKSHELF) || seat && !block.is(Blocks.POLISHED_ANDESITE_STAIRS)
				|| board && !block.is(Blocks.OAK_PLANKS) || pos.equals(DESK) && (!block.is(Blocks.LECTERN)
				|| block.getValue(LecternBlock.HAS_BOOK) || !who.getOffhandItem().isEmpty())
				|| stripe(pos) && !(block.getBlock() instanceof net.minecraft.world.level.block.StainedGlassBlock)) return false;
		if (!(who instanceof ServerPlayer p)) return true;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		boolean free=TestingOverrides.unrestricted(p.getUUID());
		if (board || seat) {
			if (board || !p.isShiftKeyDown() || !isCopy(p.getOffhandItem())) return tell(p,log.contains(BOUND)?SEA:START+" "+SEA);
			if (READERS.containsKey(p)) return true;
			if (!available(p)) return tell(p,"The far part of the mirror is hidden.");
			READERS.put(p,new Reading(p,pos));
			return tell(p,"Look to the right of the board, towards -66, 65, 912. Stay by the chair.");
		}
		if (pos.equals(DESK)) {
			if (data.discoverRealmMemory(NOTE)) {
				PowersPackets.syncTo(p);
				return tell(p,"The register ends with a hole the size of a name. The carpenter left me a number. "+CLUE);
			}
			return tell(p,guide(log,false,false));
		}
		if (!free && !log.contains(NOTE)) return tell(p,START);
		if (!shelf) {
			if (!pos.equals(INDIGO) || !block.is(Blocks.STAINED_GLASS.blue())) return tell(p,"The ink washes away. "+CLUE);
			if (data.discoverRealmMemory(MARK)) PowersPackets.syncTo(p);
			return tell(p,"Indigo. A brass number comes up through the glass. "+BIND);
		}
		if (!free && !log.contains(MARK)) return tell(p,CLUE);
		if (hand.getCount()!=1 || !ItemStack.isSameItemSameComponents(hand,Items.BOOK.getDefaultInstance()))
			return tell(p,"One plain book. Leave named books and stacks in your pack.");
		if (!p.level().getBlockState(CABINET.above(2)).is(Blocks.GOLD_BLOCK)) return tell(p,"The brass dial is missing.");
		p.setItemInHand(InteractionHand.MAIN_HAND,copy());
		if (data.discoverRealmMemory(BOUND)) PowersPackets.syncTo(p);
		BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.AMETHYST_BLOCK_CHIME,.92F);
		return tell(p,"Index of Night · The margins have filled themselves in. "+SEA);
	}

	private static boolean available(ServerPlayer p) {
		var breach=SeaDesk.BREACH;
		return LoadedChunks.contains(p.level(),breach) && OrangeInquiry.allowed(p,breach)
				&& LoadedChunks.contains(p.level(),SeaDesk.BOARD) && p.level().getBlockState(SeaDesk.BOARD).is(Blocks.OAK_PLANKS);
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("The west clerk · "+line).withColor(0xBACBFF));
		return true;
	}

	private static final class Reading {
		final BlockPos chair;
		final SeaBreach scene;
		final RealmTether tether;
		int age;

		Reading(ServerPlayer p,BlockPos pos) {
			chair=pos.immutable();
			scene=new SeaBreach(p);
			tether=RealmTether.capture(p);
		}

		boolean advance(ServerPlayer p) {
			if (!FerrymanGuard.present(p) || !tether.matches(p) || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN
					|| p.distanceToSqr(Vec3.atCenterOf(chair))>36 || !isCopy(p.getOffhandItem())
					|| !LoadedChunks.contains(p.level(),chair) || !p.level().getBlockState(chair).is(Blocks.POLISHED_ANDESITE_STAIRS)
					|| !com.powers.power.MagicUseGate.ongoingAllowed(p) || !OrangeInquiry.allowed(p,chair) || !available(p)) return false;
			scene.step(++age);
			if (age<100) return true;
			if (PlayerPowers.get(p).discoverRealmMemory(SEEN)) {
				PowersPackets.syncTo(p);
				tell(p,"Two chairs and just one shadow. The missing name belonged to the one who stayed behind. "+GLASS);
			}
			return false;
		}
	}

	public static void tick(MinecraftServer server) {
		if (READERS.isEmpty()) return;
		READERS.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server || e.getValue().advance(e.getKey())) return false;
			e.getValue().scene.clear();
			return true;
		});
	}

	public static void clear(MinecraftServer server) {
		READERS.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().scene.clear();
			return true;
		});
	}
}
