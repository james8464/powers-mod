package com.powers.realm;

import com.powers.PowersItems;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.LastMountain;
import com.powers.realm.worldgen.PrismBench;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.BeyondMeadow;
import net.minecraft.world.item.Items;
import com.powers.realm.worldgen.FallenCourt;
import com.powers.realm.worldgen.FurnaceReach;
import com.powers.realm.worldgen.IrisfallMarket;
import com.powers.realm.worldgen.PineRing;
import com.powers.realm.worldgen.CopperGarden;
import com.powers.realm.worldgen.PineCatacombs;
import com.powers.realm.worldgen.StillwaterHollow;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RoseGate;
import com.powers.realm.worldgen.RiverWorks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

record RosePassage(ServerPlayer player,BlockPos source,Vec3 start,RealmTether tether,Path path) {
	private static final BlockPos BULLSEYE=Path.RANGE.destination.offset(0,2,-7);
	private static final String ROUTE="rose_passage";

	static final BlockPos DIAL=new BlockPos(-106,81,899);

	enum Path {
		HOUR_GROVE(com.powers.realm.worldgen.DawnShore.GROVE,Blocks.LODESTONE,"Hour Grove · Use a clock on this lodestone. Empty hand to return."),
		FIRST_HOUR(FirstHour.SHORE,Blocks.LODESTONE,"Before the first sunrise · Follow the blue flowers north with a Nether Star or Rainbow Crystal. Touch this stone empty-handed to leave."),
		HOUR_HOME(LastMountain.LANDING,Blocks.LODESTONE,"Last Mountain · The chain is still here. So are the people you left behind."),
		LAST_MOUNTAIN(LastMountain.LANDING,Blocks.LODESTONE,"Last Mountain · North to the temple. Match your crystals to the seven plates or take the Rainbow Crystal to the east chest. Touch this lodestone empty-handed to return."),
		HUB_PRESS(PrismBench.PAD,Blocks.GOLD_BLOCK,"Rainbow Hub · You’re back at the press."),
		LAST_DAY(com.powers.realm.worldgen.ImpactBasin.DOCK,Blocks.LODESTONE,"Yellow · Go north, then west at the bottom of the steps. Touch the washhouse cauldron empty-handed. Touch this stone to leave."),
		SAFE_SHORE(com.powers.realm.worldgen.Sunrefuge.LANDING,Blocks.LODESTONE,"Sunrefuge · The bell still stands."),
		BREAK(com.powers.realm.worldgen.FractureRoad.START,Blocks.LODESTONE,"The wrong return · Run north. The blue lights are closing the break behind you. Touch the white centre beyond the glass."),
		MEND(new BlockPos(-112,80,898),Blocks.CHERRY_PLANKS,"Rose Landing · The clockmaker is waiting by the violet windows."),
		RETRACE(com.powers.realm.worldgen.FractureRoad.START,Blocks.LODESTONE,"Back at the hill. Touch the lodestone to race again, or crouch and touch it to leave."),
		BEYOND(BeyondMeadow.WAYSTEP,Blocks.CHISELED_STONE_BRICKS,"Ash Meadow · Touch the lapis two blocks south to call a guide. Use the floor here with your clock offhand to go back."),
		ROSE(new BlockPos(-112,80,898),Blocks.CHERRY_PLANKS,"Rose Landing · The stairs home are south of the garden."),
		MILL(com.powers.realm.worldgen.WestMill.LANDING,Blocks.LODESTONE,"West Mill · Walk west. Fit redstone dust in the copper socket beside the broken machine. Touch the landing empty-handed to return."),
		SLIP(ScarletRestart.BENCH,Blocks.LODESTONE,"Red Sun · Back beneath the lodge."),
		BASIN(com.powers.realm.worldgen.FetterBasin.LANDING,Blocks.LODESTONE,"Fetter Basin · Follow the red seam north. Crouch at the stopped clock to trade one echo shard for the apprentice. Touch this stone empty-handed to leave."),
		VISOR(ScarletRestart.ALTAR,Blocks.LODESTONE,"The Hush · South down the stairs to the marsh."),
		ESCAPE(com.powers.realm.worldgen.LensHill.EYE,Blocks.LODESTONE,"Glass Keep · Two sets of footprints lead down the stairs."),
		QUIET(com.powers.realm.worldgen.Mire.LANDING,Blocks.LODESTONE,"The Hush · Two minutes. Walk north under the arch without sprinting, flying or taking damage. Spyglass offhand on the visor or here to return."),
		KEEP(com.powers.realm.worldgen.LensHill.EYE,Blocks.LODESTONE,"Glass Keep · The air settles."),
		MIRE(com.powers.realm.worldgen.Mire.LANDING,Blocks.LODESTONE,"The Hush · Follow the pale stones north. Read the visor with your compass offhand. Touch this stone empty-handed to return."),
		COIL(ScarletRestart.BENCH,Blocks.LODESTONE,"The Red Sun · South to the lift. The Rose Exchange stands west of the lodge at 2196, 93, 2100."),
		UNDERCROFT(ScarletRestart.BOTTOM,Blocks.LODESTONE,"Scarlet Wood · Follow the bridge north to the containment doors."),
		HEADHOUSE(ScarletRestart.TOP,Blocks.LODESTONE,"Scarlet Wood · The air smells of pine."),
		DOWN(Vanished.COURT,Blocks.LODESTONE,Vanished.BELOW),
		UP(Vanished.GATE,Blocks.LODESTONE,"Head east to the stairs, then south to the street."),
		BEFORE(com.powers.realm.worldgen.RiverWorks.FULL,Blocks.LODESTONE,Vanished.BEFORE),
		AFTER(com.powers.realm.worldgen.RiverWorks.EMPTY,Blocks.LODESTONE,Vanished.AFTER),
		SCARLET(com.powers.realm.worldgen.ScarletWood.LANDING,Blocks.LODESTONE,"Scarlet Wood · North to the red windows. West to the ruined study. "+HiddenSupper.WOOD_BACK),
		GRAIN(com.powers.realm.worldgen.UnionCity.LANDING,Blocks.LODESTONE,UnionWatch.LEAVE),
		UNION(com.powers.realm.worldgen.UnionCity.LANDING,Blocks.LODESTONE,UnionWatch.ARRIVE),
		MERIDIAN(com.powers.realm.worldgen.Meridian.LANDING,Blocks.LODESTONE,MeridianTrial.ARRIVAL),
		SHELTER(com.powers.realm.worldgen.BuriedHub.LANDING,Blocks.LODESTONE,HiddenSupper.ARRIVAL),
		CLOCK(HiddenSupper.RETURN,Blocks.CHISELED_TUFF_BRICKS,"Clockmaker’s workshop · The hands are moving again."),
		ASHEN(com.powers.realm.worldgen.AshenGlass.LANDING,Blocks.LODESTONE,HearthLine.ARRIVAL),
		BANK(CinderBank.LANDING,Blocks.LODESTONE,CinderPassage.ARRIVAL),
		CINDER(CinderBank.LANDING,Blocks.LODESTONE,CinderPassage.ARRIVAL),
		BEND(RiverWorks.LANDING,Blocks.LODESTONE,"Blackcap Bend · "+Blackcap.TRAIL+" Touch this lodestone empty-handed for the ruined Hub. "+CinderPassage.OUT),
		RIM(FallenCourt.RETURN,Blocks.LODESTONE,"The white arch · Touch the lodestone empty-handed for the vault. Crouch with the spyglass in your off hand for Blackcap Bend. "+CinderPassage.OUT),
		ARCHIVE(ScarPassage.VAULT,Blocks.POLISHED_DEEPSLATE,"Great Library · The brass is cold. The tower lamps are a world away."),
		FALLEN_COURT(FallenCourt.RETURN,Blocks.LODESTONE,"The ruined Hub · Seven broken arches. The eighth still stands. Follow the rim east to the red weights at −5503, 92, −3021. Bring a bow. Touch this lodestone with an empty hand to return to the vault. "+Blackcap.OUT),
		VAULT(ScarPassage.VAULT,Blocks.POLISHED_DEEPSLATE,"Great Library · The carving is cold again."),
		READING_ROOM(GlassProof.LANDING,Blocks.CHISELED_COPPER.waxed().exposed(),"Great Library · Face west and touch the green copper on the inside of the door. Crouch and touch it empty-handed for the return trip."),
		HIGH_STREET(GlassProof.STAMP,Blocks.CHISELED_COPPER.waxed().unaffected(),"Coppercross · The library path ends here, between the workshops."),
		LAKE(StillwaterHollow.LANDING,Blocks.LODESTONE,"Stillwater Hollow. Walk north to the water. Follow the west shore to the split oak. Touch the black seat empty-handed. Crouch and touch it to escape to Emberwatch. Use this lodestone to return."),
		JETTY(PineRing.LANDING,Blocks.LODESTONE,"Pine Ring. The copper bench on the east bank returns you to the lake."),
		MAZE(PineCatacombs.ARRIVAL,Blocks.CHISELED_COPPER.waxed().exposed(),"I walked out of this room once. Keep the wall on your right. Count the torches in pairs. Crouch and touch the copper floor to get back."),
		SHIP(PineCatacombs.SEAL,Blocks.CHISELED_COPPER.waxed().exposed(),FerryMending.HOW),
		WARD(CopperGarden.ARRIVAL,Blocks.LODESTONE,"Coppercross. Look east for a seat beneath the oak. Someone left you a stone."),
		PINES(PineRing.LANDING,Blocks.LODESTONE,"Follow the lights up to the dome for lightning practice. The copper bench northeast of here leads to Stillwater Hollow. Touch this lodestone to return."),
		RANGE(new BlockPos(ColourKingdom.RED.x()+75,86,ColourKingdom.RED.z()-300),Blocks.CUT_COPPER.waxed().exposed(),"The middle target will take you back to the pines."),
		ASSIZE(FurnaceReach.CRYPT,Blocks.LODESTONE,LastRetreat.ARRIVAL),
		FURNACE(FurnaceReach.LANDING,Blocks.LODESTONE,"Furnace Reach. Read the black button where the tunnel ends. Touch this lodestone to leave."),
		CRYPT(ChamberGifts.RED.offset(0,-1,3),Blocks.SPRUCE_PLANKS,"Ember Lodge. The stairs are behind you."),
		GLEN(PinkGlen.LANDING,Blocks.LODESTONE,""),
		SEA(PinkGlen.FLOWER,Blocks.PURPUR_PILLAR,"The gold beam is twenty blocks east. The blue one is west."),
		MARKET(IrisfallMarket.CENTRE,Blocks.PURPUR_PILLAR,"Irisfall. Follow the smell of warm biscuits.");

		final BlockPos destination;
		final Block marker;
		final String arrival;
		Path(BlockPos destination,Block marker,String arrival) {
			this.destination=destination;
			this.marker=marker;
			this.arrival=arrival;
		}
	}

	static boolean use(Player player,BlockPos pos) {
		if (PrismBench.PAD.equals(pos) || LastMountain.LANDING.equals(pos)) {
			if (!player.getMainHandItem().isEmpty() || player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
					|| !player.isWithinBlockInteractionRange(pos,0) || !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
					|| !mountainGate(player,pos)) return false;
			if (player instanceof ServerPlayer p) start(p,pos,PrismBench.PAD.equals(pos)?Path.LAST_MOUNTAIN:Path.HUB_PRESS);
			return true;
		}
		if ((DIAL.equals(pos) || BeyondMeadow.WAYSTEP.equals(pos)) && player.getMainHandItem().isEmpty()
				&& player.getOffhandItem().is(Items.CLOCK) && RealmAtlas.of(player.level())==RealmAtlas.BETWEEN
				&& !player.isSpectator() && player.isWithinBlockInteractionRange(pos,0)
				&& player.level().getBlockState(pos).is(DIAL.equals(pos)?Blocks.LODESTONE:Blocks.CHISELED_STONE_BRICKS)) {
			if (player instanceof ServerPlayer p) start(p,pos,DIAL.equals(pos)?Path.BEYOND:Path.ROSE);
			return true;
		}
		if ((BULLSEYE.equals(pos) || PineRing.LANDING.equals(pos)) && player.getMainHandItem().isEmpty()
				&& RealmAtlas.of(player.level())==RealmAtlas.BETWEEN && !player.isSpectator()) {
			if (player instanceof ServerPlayer p) start(p,pos,BULLSEYE.equals(pos)?Path.PINES:Path.RANGE);
			return true;
		}
		var tile=pos.getY()==PinkGlen.FLOWER.getY()?PinkGlen.petal(pos.getX(),pos.getZ()):null;
		boolean glen=tile!=null;
		if (!glen && !PinkGlen.LANDING.equals(pos) || !player.getMainHandItem().isEmpty() || player.isSpectator()
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !player.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !player.level().getBlockState(pos).is(glen ? tile : Blocks.LODESTONE)) return false;
		if (player instanceof ServerPlayer p) start(p,pos,glen ? Path.GLEN : Path.SEA);
		return true;
	}

	static boolean inside(BlockPos feet) {
		int depth=feet.getZ()-RoseGate.TRIGGER.getZ();
		return depth>=-1 && depth<=0 && feet.getY()==RoseGate.TRIGGER.getY()+1
				&& Math.abs(feet.getX()-RoseGate.TRIGGER.getX())<=1;
	}

	static void start(ServerPlayer p,BlockPos pos,Path path) {
		var id=p.getUUID();
		if (!TravelChunkLoader.canContinue(id,ROUTE) || RealmWaystep.channeling(id)) return;
		var trip=new RosePassage(p,pos.immutable(),p.position(),RealmTether.capture(p),path);
		var feet=path.destination.above();
		if (!trip.valid() || !SafeDestinationResolver.validatePreload(p,p.level(),
				Vec3.atBottomCenterOf(feet),TravelKind.CRYSTAL).allowed()) {
			hint(p,"The path is shut. Stand on solid ground and check for amethyst.");
			return;
		}
		if (!LoadedChunks.contains(p.level(),feet)) hint(p,"Stand still. You can almost hear them.");
		TravelChunkLoader.request(id,p.level(),feet,ROUTE,trip::arrive,trip::failed);
	}

	// Only the ascent needs a crystal. A visitor who drops it can still return.
	private static boolean mountainGate(Player player,BlockPos source) {
		var state=player.level().getBlockState(source);
		return PrismBench.PAD.equals(source)
				?state.is(Blocks.GOLD_BLOCK) && (player.getOffhandItem().is(PowersItems.RAINBOW_CRYSTAL)
						|| player.getOffhandItem().is(Items.NETHER_STAR) && PrismFusion.carriesSeven(player))
				:LastMountain.LANDING.equals(source) && state.is(Blocks.LODESTONE);
	}

	private boolean intact() {
		if (path==Path.HOUR_GROVE || path==Path.FIRST_HOUR || path==Path.HOUR_HOME) return FirstHour.intact(player,source,path);
		if (path==Path.LAST_MOUNTAIN || path==Path.HUB_PRESS)
			return source.equals(path==Path.LAST_MOUNTAIN?PrismBench.PAD:LastMountain.LANDING) && mountainGate(player,source);
		if (path==Path.LAST_DAY || path==Path.SAFE_SHORE) return RefugeBell.crossing(player,source,path==Path.LAST_DAY);
		if (path==Path.BREAK || path==Path.MEND || path==Path.RETRACE)
			return BrokenMinute.intact(player,source,path);
		if (path==Path.MILL || path==Path.SLIP) return ClockRescue.intact(player,source,path);
		if (path==Path.BASIN || path==Path.VISOR || path==Path.ESCAPE) return FetterRescue.intact(player,source,path);
		if (path==Path.QUIET || path==Path.KEEP) return QuietCrossing.intact(player,source,path);
		if (path==Path.MIRE || path==Path.COIL || path==Path.UNDERCROFT || path==Path.HEADHOUSE) return ScarletRestart.intact(player,source,path);
		var level=player.level();
		if (path==Path.DOWN || path==Path.UP || path==Path.BEFORE || path==Path.AFTER) return Vanished.intact(player,source,path);
		if (path==Path.SCARLET || path==Path.GRAIN || path==Path.UNION || path==Path.SHELTER || path==Path.MERIDIAN || path==Path.CLOCK) return HiddenSupper.intact(player,source,path);
		if (path==Path.READING_ROOM || path==Path.HIGH_STREET) return GlassProof.crossing(player,source,path);
		if (path==Path.ASHEN || path==Path.BANK || path==Path.CINDER || path==Path.RIM || path==Path.BEND && source.equals(CinderBank.LANDING))
			return CinderPassage.intact(player,source,path);
		if (path==Path.BEND || path==Path.ARCHIVE) return Blackcap.intact(player,source,path);
		if (path==Path.FALLEN_COURT || path==Path.VAULT) return ScarPassage.intact(player,source,path);
		if (path==Path.SHIP) return CopperWardVisit.board(player,source);
		if (LastCrossing.path(path)) return LastCrossing.valid(player,source,path);
		if (path==Path.PINES) return source.equals(BULLSEYE) && level.getBlockState(source).is(Blocks.TARGET)
				&& level.getBlockState(source.above()).is(Blocks.REDSTONE_LAMP);
		if (path==Path.RANGE) return source.equals(PineRing.LANDING) && level.getBlockState(source).is(Blocks.LODESTONE)
				|| LastCrossing.escape(player,source);
		if (path==Path.ASSIZE) return LastRetreat.intact(player,source,true);
		if (path==Path.FURNACE) return source.equals(FurnaceReach.CRYPT)?LastRetreat.intact(player,source,false):EmberRescue.crypt(player,source);
		if (path==Path.CRYPT) return source.equals(FurnaceReach.LANDING) && level.getBlockState(source).is(Blocks.LODESTONE);
		if (path==Path.BEYOND || path==Path.ROSE) {
			boolean out=path==Path.BEYOND;
			return source.equals(out?DIAL:BeyondMeadow.WAYSTEP) && player.getOffhandItem().is(Items.CLOCK)
					&& level.getBlockState(source).is(out?Blocks.LODESTONE:Blocks.CHISELED_STONE_BRICKS);
		}
		if (path==Path.SEA) return level.getBlockState(source).is(Blocks.LODESTONE);
		var tile=PinkGlen.petal(source.getX(),source.getZ());
		return tile!=null && level.getBlockState(source).is(tile)
				&& level.getBlockState(PinkGlen.FLOWER).is(Blocks.PURPUR_PILLAR)
				&& OrangeInquiry.siteAllowed(player,PinkGlen.FLOWER);
	}

	boolean valid() {
		var p=player;
		var l=p.level();
		if (!p.isAlive() || p.isRemoved() || p.isSpectator() || !p.onGround() || p.hurtTime>0 || p.fishing!=null
				|| p.getAbilities().flying || p.isFallFlying() || RealmAtlas.of(l)!=RealmAtlas.BETWEEN
				|| !LoadedChunks.contains(l,source) || RealmWaystep.channeling(p.getUUID()) || !tether.matches(p)) return false;
		if (path==Path.MARKET) {
			if (!inside(p.blockPosition()) || !PlayerPowers.get(p).realmMemories().contains(GlenFlock.OFFERING)
					|| !l.getBlockState(RoseGate.TRIGGER).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
					|| !l.getBlockState(RoseGate.TRIGGER.above(8)).is(Blocks.PEARLESCENT_FROGLIGHT)
					|| !l.getBlockState(source).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
					|| !l.getBlockState(source.above()).isAir() || !l.getBlockState(source.above(2)).isAir()
					|| !GlenFlock.ready(p) || !OrangeInquiry.allowed(p,source)
					|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return false;
		} else if (p.distanceToSqr(start)>.36 || !p.isWithinBlockInteractionRange(source,0)
				|| !p.getMainHandItem().isEmpty() || !intact()
				|| !TideKeeper.ready(p,source)) return false;
		return SafeDestinationResolver.validateExact(p,l,p.position(),TravelKind.CRYSTAL).allowed()
				&& SafeDestinationResolver.validateExact(p,l,Vec3.atCenterOf(source),TravelKind.CRYSTAL).allowed();
	}

	private float facing() {
		return switch (path) {
			case BEYOND, SLIP, ESCAPE, VISOR, KEEP, COIL, BEFORE, HEADHOUSE -> 0;
			case UP, SEA, VAULT, ARCHIVE, HUB_PRESS -> -90;
			case MILL, CLOCK, MAZE, READING_ROOM, HIGH_STREET -> 90;
			case WARD -> -44;
			case LAKE -> 12;
			default -> 180;
		};
	}

	private void arrive(MinecraftServer server,UUID id) {
		var p=player;
		if (server.getPlayerList().getPlayer(id)!=p || !TravelChunkLoader.owns(id,ROUTE)) return;
		Block marker=path.marker;
		if ((path==Path.MAZE || path==Path.SHIP) && LoadedChunks.contains(p.level(),path.destination)) {
			var copper=p.level().getBlockState(path.destination).getBlock();
			if (LastCrossing.stamped(copper)) marker=copper;
		}
		var at=valid() ? RealmTether.landing(p,path.destination,marker) : null;
		if (at==null || p.teleport(new TeleportTransition(p.level(),at,Vec3.ZERO,
				facing(),path==Path.MERIDIAN?-29:path==Path.SHELTER?-25:path==Path.READING_ROOM?-25:path==Path.GLEN?-7:-4,TeleportTransition.DO_NOTHING))==null || p.distanceToSqr(at)>.01) {
			failed(server,id);
			return;
		}
		p.resetFallDistance();
		if (path==Path.FIRST_HOUR) FirstHour.arrive(p);
		if (path==Path.SAFE_SHORE) RefugeBell.report(p);
		if (path==Path.BREAK) BrokenMinute.begin(p);
		if (path==Path.MEND) BrokenMinute.finish(p,source);
		if (path==Path.UNDERCROFT) ScarletAlarm.descend(p);
		if (path==Path.HEADHOUSE) TowerPursuit.surface(p);
		if (path==Path.QUIET || path==Path.KEEP) QuietCrossing.arrive(p,path==Path.QUIET);
		else if (path!=Path.MILL && path!=Path.SLIP) BeaconRescue.sound(p,at,SoundEvents.AMETHYST_BLOCK_CHIME,.73F);
		var line=path==Path.GLEN ? GlenFlock.guide(PlayerPowers.get(p).realmMemories()) : path.arrival;
		p.sendSystemMessage(Component.literal(line).withColor(0xFFC2DC));
	}

	static void hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xFFC2DC),true);
	}

	private void failed(MinecraftServer server,UUID id) {
		if (server.getPlayerList().getPlayer(id)==player) hint(player,"The path closed. Check both landings and try again.");
	}
}
