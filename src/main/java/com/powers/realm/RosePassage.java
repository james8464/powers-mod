package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.realm.worldgen.FurnaceReach;
import com.powers.realm.worldgen.IrisfallMarket;
import com.powers.realm.worldgen.PineRing;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.RoseGate;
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

	enum Path {
		PINES(PineRing.LANDING,Blocks.LODESTONE,"Follow the lights up to the dome. Use the stone button on the floor to practise lightning. Touch this lodestone to return."),
		RANGE(new BlockPos(ColourKingdom.RED.x()+75,86,ColourKingdom.RED.z()-300),Blocks.CUT_COPPER.waxed().exposed(),"The middle target will take you back to the pines."),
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

	private boolean intact() {
		var level=player.level();
		if (path==Path.PINES) return source.equals(BULLSEYE) && level.getBlockState(source).is(Blocks.TARGET)
				&& level.getBlockState(source.above()).is(Blocks.REDSTONE_LAMP);
		if (path==Path.RANGE) return source.equals(PineRing.LANDING) && level.getBlockState(source).is(Blocks.LODESTONE);
		if (path==Path.FURNACE) return EmberRescue.crypt(player,source);
		if (path==Path.CRYPT) return source.equals(FurnaceReach.LANDING) && level.getBlockState(source).is(Blocks.LODESTONE);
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

	private void arrive(MinecraftServer server,UUID id) {
		var p=player;
		if (server.getPlayerList().getPlayer(id)!=p || !TravelChunkLoader.owns(id,ROUTE)) return;
		var at=valid() ? RealmTether.landing(p,path.destination,path.marker) : null;
		if (at==null || p.teleport(new TeleportTransition(p.level(),at,Vec3.ZERO,
				path==Path.SEA?-90:180,path==Path.GLEN?-7:-4,TeleportTransition.DO_NOTHING))==null || p.distanceToSqr(at)>.01) {
			failed(server,id);
			return;
		}
		p.resetFallDistance();
		BeaconRescue.sound(p,at,SoundEvents.AMETHYST_BLOCK_CHIME,.73F);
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
