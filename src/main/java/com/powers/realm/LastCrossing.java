package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.RosePassage.Path;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillwaterHollow;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.powers.realm.worldgen.PineCatacombs.ARRIVAL;
import static com.powers.realm.worldgen.PineCatacombs.BENCH;
import static com.powers.realm.worldgen.PineCatacombs.SEAL;
import static com.powers.realm.worldgen.PineCatacombs.SWITCH;
import static com.powers.realm.worldgen.PineCatacombs.TORCH;
import static com.powers.realm.worldgen.StillwaterHollow.LANDING;
import static com.powers.realm.worldgen.StillwaterHollow.SEAT;

/** The second wake leads from a familiar jetty to a ferry that never reached the far bank.
 * The wire and the chamber are shared. Only a witness may take the ferryman's passenger home. */
public final class LastCrossing {
	static final String WITNESS="stillwater_return_wake", VOICE="ferry_unpaired_lamp", OPENED="ferry_released";
	private static final List<Block> STAMPS=List.copyOf(Blocks.CHISELED_COPPER.asList());
	private static final String ENTRY="From Pine Ring’s jetty go northeast to the copper bench at "
			+BENCH.toShortString()+". Touch the copper with an empty hand.";
	private static final String SHORE="Walk north to the lake. Follow the left shore to the split oak. Touch the black seat at "
			+SEAT.toShortString()+" with an empty hand.";
	private static final String RETURN="Touch the lodestone at "+LANDING.toShortString()+" empty-handed to follow the wake. Crouch as you touch it to return to the jetty.";
	private static final String MAZE="Leave the cell west. Keep your right hand on the wall. Touch the one red torch that has no partner.";
	private static final String RELAY="Through the white arch. Throw the lever on the left at "+SWITCH.toShortString()+" with an empty hand.";
	private static final String EXIT="Touch the copper between the glass sleeves at "+SEAL.toShortString()+". The other end is in Coppercross.";

	private LastCrossing() {}

	public static String guide(List<String> log) {
		if (log.contains(OPENED)) return EXIT;
		if (log.contains(VOICE)) return RELAY;
		if (log.contains(WITNESS)) return MAZE;
		return ENTRY;
	}

	/** A request for the way home takes priority over the next clue. */
	public static String guide(List<String> log,double x,double y,double z,boolean leave) {
		if (StillwaterHollow.weight(x,z)>.01) {
			if (leave) return "Crouch and touch the lodestone at "+LANDING.toShortString()+" empty-handed for the jetty. The same gesture on the black seat takes you to Emberwatch.";
			return log.contains(WITNESS) ? RETURN : SHORE;
		}
		if (y<76 && Math.abs(x+4352)<80 && Math.abs(z+530)<82) {
			if (leave) return "Back to the cell. Crouch and touch the copper floor empty-handed. Or go west to -4334, 50, -510 and turn south for the stairs.";
			if (!log.contains(WITNESS)) return "The stone won't answer until you've seen the lake. "+ENTRY;
			if (!log.contains(VOICE)) return MAZE+" It's at "+TORCH.toShortString()+".";
			return guide(log);
		}
		if (Math.hypot(x+4352,z+614)<150) return log.contains(WITNESS) ? ENTRY+" "+RETURN : ENTRY;
		return "Start at Emberwatch Academy in Middleworld. Tap the middle target at 83, 88, -4523 empty-handed. At the jetty, look northeast for the copper bench.";
	}

	static boolean switchAt(Player player,BlockPos pos) {
		return pos.equals(SWITCH) && RealmAtlas.of(player.level())==RealmAtlas.BETWEEN
				&& player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4) && player.level().getBlockState(pos).is(Blocks.LEVER);
	}

	static boolean escape(ServerPlayer p,BlockPos source) {
		return SEAT.equals(source) && intact(p,SEAT,Blocks.POLISHED_BLACKSTONE_STAIRS)
				&& intact(p,SEAT.west().above(),Blocks.CHISELED_POLISHED_BLACKSTONE);
	}

	static boolean stamped(Block marker) {
		return STAMPS.contains(marker);
	}

	private static boolean stamped(ServerPlayer p,BlockPos pos) {
		return LoadedChunks.contains(p.level(),pos) && stamped(p.level().getBlockState(pos).getBlock()) && OrangeInquiry.siteAllowed(p,pos);
	}

	private static boolean wired(ServerPlayer p) {
		if (!intact(p,SWITCH.north(5),Blocks.REDSTONE_LAMP)) return false;
		for (int i=1;i<=4;i++) if (!intact(p,SWITCH.north(i),Blocks.REDSTONE_WIRE)) return false;
		return true;
	}

	static boolean path(Path path) {
		return path==Path.LAKE || path==Path.JETTY || path==Path.MAZE || path==Path.WARD;
	}

	static boolean valid(ServerPlayer p,BlockPos source,Path path) {
		return switch (path) {
			case LAKE -> BENCH.equals(source) && stamped(p,BENCH);
			case JETTY -> LANDING.equals(source) && intact(p,LANDING,Blocks.LODESTONE)
					|| ARRIVAL.equals(source) && stamped(p,source) && intact(p,source.below(),Blocks.LODESTONE);
			case MAZE -> LANDING.equals(source) && witnessed(p) && intact(p,LANDING,Blocks.LODESTONE);
			case WARD -> SEAL.equals(source) && (PlayerPowers.get(p).realmMemories().contains(OPENED)
					|| TestingOverrides.unrestricted(p.getUUID())) && stamped(p,SEAL) && intact(p,SEAL.below(),Blocks.LODESTONE);
			default -> false;
		};
	}

	private static boolean witnessed(ServerPlayer p) {
		return PlayerPowers.get(p).realmMemories().contains(WITNESS) || TestingOverrides.unrestricted(p.getUUID());
	}

	private static boolean intact(ServerPlayer p,BlockPos pos,Block block) {
		return LoadedChunks.contains(p.level(),pos) && p.level().getBlockState(pos).is(block) && OrangeInquiry.siteAllowed(p,pos);
	}

	static boolean use(Player player,BlockPos pos) {
		if (!ARRIVAL.equals(pos) && !BENCH.equals(pos) && !LANDING.equals(pos) && !SEAT.equals(pos)
				&& !TORCH.equals(pos) && !SWITCH.equals(pos) && !SEAL.equals(pos)) return false;
		if (player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
		if (!player.getMainHandItem().isEmpty()) {
			if (!SWITCH.equals(pos)) return false;
			if (player instanceof ServerPlayer p) RosePassage.hint(p,"Use an empty hand on the lever.");
			return true;
		}
		if (!(player instanceof ServerPlayer p) || !p.isAlive() || !p.isWithinBlockInteractionRange(pos,0)
				|| !LoadedChunks.contains(p.level(),pos)) return true;
		if (ARRIVAL.equals(pos)) {
			if (p.isShiftKeyDown()) RosePassage.start(p,pos,Path.JETTY);
			else tell(p,"Crouch and touch this tile to return to the jetty.");
		} else if (BENCH.equals(pos)) RosePassage.start(p,pos,Path.LAKE);
		else if (LANDING.equals(pos)) RosePassage.start(p,pos,witnessed(p) && !p.isShiftKeyDown() ? Path.MAZE : Path.JETTY);
		else if (TideKeeper.ready(p,pos) && RealmTether.capture(p).matches(p)
				&& OrangeInquiry.siteAllowed(p,p.blockPosition())) visit(p,pos);
		return true;
	}

	private static void visit(ServerPlayer p,BlockPos pos) {
		var log=PlayerPowers.get(p).realmMemories();
		boolean testing=TestingOverrides.unrestricted(p.getUUID());
		if (SEAT.equals(pos)) {
			if (p.isShiftKeyDown()) {
				RosePassage.start(p,pos,Path.RANGE);
				return;
			}
			if (!escape(p,SEAT)) return;
			String clue=BellwakeStory.FERRY.decision(log)==2 ? "Your harbour light is here, reflected in the lake."
					: "One wake comes to shore. Its twin turns back halfway.";
			if (remember(p,WITNESS,clue+" Someone cut a tally in the seat. Six strokes, then a seventh pointing home.")) {
				LightBenchRite.trail(p,Vec3.atCenterOf(SEAT.above()),Vec3.atCenterOf(SEAT.east(5).below()),0x8AD6CF,30);
			}
			tell(p,RETURN);
		} else if (!witnessed(p)) tell(p,ENTRY);
		else if (TORCH.equals(pos)) {
			if (!intact(p,TORCH,Blocks.REDSTONE_WALL_TORCH) || !intact(p,TORCH.east(),Blocks.CHISELED_STONE_BRICKS)) return;
			remember(p,VOICE,"“I went back for the last one. Light the relay, would you? He’s freezing in there.”");
			tell(p,guide(PlayerPowers.get(p).realmMemories()));
		} else if (SWITCH.equals(pos)) {
			if (!testing && !log.contains(VOICE)) {
				tell(p,MAZE);
				return;
			}
			if (!intact(p,SWITCH,Blocks.LEVER) || !intact(p,SWITCH.below(),Blocks.POLISHED_BLACKSTONE)
					|| !stamped(p,SEAL) || !intact(p,SEAL.below(),Blocks.LODESTONE)) return;
			if (!wired(p)) {
				tell(p,"The relay is broken. Four lengths of redstone dust lead north from the switch to the lamp.");
				return;
			}
			var state=p.level().getBlockState(SWITCH);
			if (!state.getValue(LeverBlock.POWERED)) ((LeverBlock)state.getBlock()).pull(state,p.level(),SWITCH,p);
			if (remember(p,OPENED,"The passenger opens his hand. A lump of cobble falls out. The ferry has a seventh name.")) {
				LightBenchRite.trail(p,Vec3.atCenterOf(SWITCH),Vec3.atCenterOf(SEAL.above()),0xFFB654,14);
			}
			tell(p,EXIT);
		} else if (testing || log.contains(OPENED)) RosePassage.start(p,pos,Path.WARD);
		else tell(p,guide(log));
	}

	private static boolean remember(ServerPlayer p,String key,String line) {
		if (!PlayerPowers.get(p).discoverRealmMemory(key)) return false;
		PowersPackets.syncTo(p);
		BeaconRescue.sound(p,p.position(),SoundEvents.AMETHYST_BLOCK_CHIME,.65F);
		tell(p,line);
		return true;
	}

	private static void tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xB6D9C8));
	}
}
