package com.powers.realm;

import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.CinderBreach;
import com.powers.realm.worldgen.CinderYard;
import com.powers.realm.worldgen.CopperGarden;
import com.powers.realm.worldgen.FallenCourt;
import com.powers.realm.worldgen.LibraryVault;
import com.powers.realm.worldgen.LibraryCatalogue;
import com.powers.realm.worldgen.SeaDesk;
import com.powers.realm.worldgen.PineCatacombs;
import com.powers.realm.worldgen.PineRing;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillwaterHollow;
import com.powers.realm.worldgen.RiverArch;
import com.powers.realm.worldgen.RiverWorks;
import com.powers.realm.worldgen.RiverYard;
import com.powers.realm.worldgen.Sunrefuge;
import com.powers.realm.worldgen.SunrefugeCourt;
import com.powers.realm.worldgen.SunrefugeWatch;
import com.powers.realm.worldgen.TakingHouse;
import com.powers.testing.TestingOverrides;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.PineCatacombs.SEAL;
import static com.powers.realm.worldgen.PineCatacombs.SWITCH;
import static com.powers.realm.worldgen.PineCatacombs.TORCH;

/** Keep a single visitor from stranding the next party. A replacement block remains removable. */
final class CrossingFixtures {
	private static final Map<BlockPos,Block> FIXED=fixtures();

	private CrossingFixtures() {}

	private static Map<BlockPos,Block> fixtures() {
		var blocks=new HashMap<BlockPos,Block>();
		var range=RosePassage.Path.RANGE.destination;
		blocks.put(range,Blocks.CUT_COPPER.waxed().exposed());
		blocks.put(range.offset(0,2,-7),Blocks.TARGET);
		blocks.put(range.offset(0,3,-7),Blocks.REDSTONE_LAMP);
		blocks.put(PineRing.LANDING,Blocks.LODESTONE);
		blocks.put(StillwaterHollow.LANDING,Blocks.LODESTONE);
		blocks.put(StillwaterHollow.SEAT,Blocks.POLISHED_BLACKSTONE_STAIRS);
		blocks.put(StillwaterHollow.SEAT.west().above(),Blocks.CHISELED_POLISHED_BLACKSTONE);
		blocks.put(PineCatacombs.ARRIVAL.below(),Blocks.LODESTONE);
		blocks.put(TORCH,Blocks.REDSTONE_WALL_TORCH);
		blocks.put(TORCH.east(),Blocks.CHISELED_STONE_BRICKS);
		blocks.put(SWITCH,Blocks.LEVER);
		blocks.put(SWITCH.below(),Blocks.POLISHED_BLACKSTONE);
		for (int i=1;i<=4;i++) {
			blocks.put(SWITCH.north(i),Blocks.REDSTONE_WIRE);
			blocks.put(SWITCH.north(i).below(),Blocks.RED_NETHER_BRICKS);
		}
		blocks.put(SWITCH.north(5),Blocks.REDSTONE_LAMP);
		blocks.put(SEAL.below(),Blocks.LODESTONE);
		blocks.put(FerryMending.PANE.above(),Blocks.STRIPPED_DARK_OAK_WOOD);
		blocks.put(FerryMending.PANE.north(),Blocks.OCHRE_FROGLIGHT);
		blocks.put(CopperGarden.ARRIVAL,Blocks.LODESTONE);
		blocks.put(CopperGarden.SEAT,Blocks.DARK_OAK_STAIRS);
		blocks.put(CopperGarden.STONE,Blocks.CHISELED_SANDSTONE);
		blocks.put(CopperGarden.BELL,Blocks.BELL);
		blocks.put(CopperGarden.BELL.below(),Blocks.STRIPPED_OAK_WOOD);
		blocks.put(CopperGarden.BELL.offset(2,-1,0),Blocks.BED.orange());
		blocks.put(CopperGarden.BELL.offset(2,-1,1),Blocks.BED.orange());
		blocks.put(FallenCourt.RETURN,Blocks.LODESTONE);
		blocks.put(ScarPassage.VAULT,Blocks.POLISHED_DEEPSLATE);
		blocks.put(LibraryVault.MARKER,Blocks.CHISELED_DEEPSLATE);
		blocks.put(TakingHouse.TABLE,Blocks.LODESTONE);
		blocks.put(TakingHouse.TARGET,Blocks.TARGET);
		blocks.put(TakingHouse.HANDLE,Blocks.LEVER);
		blocks.put(TakingHouse.HANDLE.west(),Blocks.POLISHED_ANDESITE);
		blocks.put(TakingHouse.RETURN_LAMP,Blocks.REDSTONE_LAMP);
		for (int i=1;i<=4;i++) {
			blocks.put(TakingHouse.HANDLE.east(i),Blocks.REDSTONE_WIRE);
			blocks.put(TakingHouse.HANDLE.east(i).below(),Blocks.IRON_BLOCK);
		}
		blocks.put(Sunrefuge.LANDING,Blocks.LODESTONE);
		blocks.put(SunrefugeWatch.BELL,Blocks.BELL);
		blocks.put(SunrefugeWatch.BELL.below(),Blocks.CHISELED_STONE_BRICKS);
		blocks.put(SunrefugeWatch.LEDGER,Blocks.LECTERN);
		blocks.put(SunrefugeCourt.THRONE,Blocks.GOLD_BLOCK);
		blocks.put(RiverWorks.LANDING,Blocks.LODESTONE);
		blocks.put(RiverWorks.COVER,Blocks.MOSSY_STONE_BRICKS);
		blocks.put(RiverArch.ALTAR,Blocks.CHISELED_QUARTZ_BLOCK);
		blocks.put(RiverArch.ALTAR.south().below(),Blocks.IRON_BLOCK);
		blocks.put(RiverYard.BUTTON,Blocks.POLISHED_BLACKSTONE_BUTTON);
		blocks.put(Blackcap.LAMP,Blocks.REDSTONE_LAMP);
		for (int i=0;i<7;i++) {
			var wire=RiverYard.BUTTON.offset(i+1,1+i/2,0);
			blocks.put(wire,Blocks.REDSTONE_WIRE);
			blocks.put(wire.below(),i==0?Blocks.CHISELED_COPPER.waxed().exposed():Blocks.GOLD_BLOCK);
		}
		for (var key:new BlockPos[]{RiverArch.WEST_KEY,RiverArch.EAST_KEY}) {
			blocks.put(key,Blocks.LEVER);
			blocks.put(key.north(),Blocks.GOLD_BLOCK);
			blocks.put(key.offset(0,10,-13),Blocks.REDSTONE_LAMP);
			for (int i=0;i<11;i++) {
				var wire=key.offset(0,i,-2-i);
				blocks.put(wire,Blocks.REDSTONE_WIRE);
				blocks.put(wire.below(),Blocks.GOLD_BLOCK);
			}
		}
		blocks.put(SeaDesk.LEFT,Blocks.POLISHED_ANDESITE_STAIRS);
		blocks.put(SeaDesk.RIGHT,Blocks.POLISHED_ANDESITE_STAIRS);
		blocks.put(SeaDesk.BOARD,Blocks.OAK_PLANKS);
		blocks.put(LibraryCatalogue.DESK,Blocks.LECTERN);
		blocks.put(LibraryCatalogue.DESK.below(),Blocks.CUT_COPPER.waxed().oxidized());
		blocks.put(LibraryCatalogue.CABINET,Blocks.CHISELED_BOOKSHELF);
		blocks.put(LibraryCatalogue.CABINET.above(2),Blocks.GOLD_BLOCK);
		blocks.put(IndexOfNight.INDIGO,Blocks.STAINED_GLASS.blue());
		blocks.put(CinderBank.LANDING,Blocks.LODESTONE);
		HearthLine.protect(blocks);
		HiddenSupper.protect(blocks);
		UnionWatch.protect(blocks);
		WatchSignal.protect(blocks);
		ScarletRestart.protect(blocks);
		blocks.put(HeartArmour.SWITCH,Blocks.LEVER);
		blocks.put(HeartArmour.NORTH,Blocks.LODESTONE);
		blocks.put(HeartArmour.SOUTH,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.LastMountain.LANDING,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.PrismBench.PAD,Blocks.GOLD_BLOCK);
		blocks.put(com.powers.realm.worldgen.LastScar.WOUND,Blocks.CALCITE);
		blocks.put(com.powers.realm.worldgen.DawnShore.GROVE,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.DawnShore.ARCH,Blocks.CHISELED_STONE_BRICKS);
		blocks.put(FirstHour.SHORE,Blocks.LODESTONE);
		blocks.put(FirstHour.SPARK,Blocks.SEA_LANTERN);
		blocks.put(LastMantle.SEAT,Blocks.GOLD_BLOCK);
		blocks.put(LastMantle.CHEST,Blocks.CHEST);
		blocks.put(LastMantle.SWITCH,Blocks.LEVER);
		blocks.put(LastMantle.SWITCH.below(),Blocks.GOLD_BLOCK);
		for (var k:ColourKingdom.ALL) {
			var socket=com.powers.realm.worldgen.HeroEngine.socket(k);
			blocks.put(socket,Blocks.SEA_LANTERN);
			blocks.put(socket.above(),Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		}
		blocks.put(HeartStaff.CRADLE,Blocks.LODESTONE);
		blocks.put(TideKeeper.COUNCIL,Blocks.LECTERN);
		blocks.put(TideKeeper.BREAKER,Blocks.LODESTONE);
		blocks.put(BorrowedSeconds.VAULT,Blocks.LODESTONE);
		blocks.put(WardMask.COIL,Blocks.LODESTONE);
		blocks.put(WardMask.HEART,Blocks.LODESTONE);
		blocks.put(TowerPursuit.MAP,Blocks.CARTOGRAPHY_TABLE);
		blocks.put(com.powers.realm.worldgen.WestMill.LANDING,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.WestMill.SOCKET,Blocks.CHISELED_COPPER.waxed().exposed());
		blocks.put(com.powers.realm.worldgen.MarketSpur.SCALE,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.MarketSpur.BELL,Blocks.GOLD_BLOCK);
		blocks.put(com.powers.realm.worldgen.FetterBasin.LANDING,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.FetterBasin.CRADLE,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.LensHill.EYE,Blocks.LODESTONE);
		blocks.put(com.powers.realm.worldgen.ExchangeRoad.DIAL,Blocks.LODESTONE);
		Vanished.protect(blocks);
		LastRetreat.protect(blocks);
		MeridianTrial.protect(blocks);
		blocks.put(CinderYard.HORN,Blocks.BELL);
		blocks.put(CinderYard.HORN.below(),Blocks.CHISELED_POLISHED_BLACKSTONE);
		blocks.put(CinderBreach.CORE,Blocks.SEA_LANTERN);
		for (var rod:new BlockPos[]{CinderBreach.WEST,CinderBreach.CENTRE,CinderBreach.EAST}) {
			blocks.put(rod,Blocks.LIGHTNING_ROD.waxed().unaffected());
			blocks.put(rod.below(),Blocks.GOLD_BLOCK);
		}
		blocks.put(com.powers.realm.worldgen.FerryFold.DIAL,Blocks.LAPIS_BLOCK);
		return Map.copyOf(blocks);
	}

	static void initialize() {
		PlayerBlockBreakEvents.BEFORE.register((level,p,pos,state,entity) ->
				RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !fixed(pos,state.getBlock())
						|| p.isCreative() || TestingOverrides.unrestricted(p.getUUID()));
	}

	private static boolean fixed(BlockPos pos,Block block) {
		if (FIXED.get(pos)==block) return true;
		if (FerryMending.PANE.equals(pos)) return block==Blocks.CRACKED_STONE_BRICKS || block==Blocks.STAINED_GLASS.orange();
		return (pos.equals(SEAL) || pos.equals(PineCatacombs.ARRIVAL) || pos.equals(PineCatacombs.BENCH))
				&& LastCrossing.stamped(block);
	}
}
