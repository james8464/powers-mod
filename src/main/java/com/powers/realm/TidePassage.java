package com.powers.realm;

import com.powers.PowersItems;
import com.powers.power.crystals.RealmWaystep;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelChunkLoader;
import com.powers.power.travel.TravelKind;
import com.powers.realm.worldgen.CanopyCourt;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.ReefLanding;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A personal crossing. The owner, route, hand and original body must all still agree after chunk loading. */
record TidePassage(ServerPlayer player,BlockPos source,Vec3 start,RealmTether tether,boolean green) {
	static final BlockPos JETTY=new BlockPos(1496,67,-1584);
	private static final String ROUTE="tide_passage";

	static boolean start(ServerPlayer p,BlockPos pos,boolean green) {
		var id=p.getUUID();
		if (TravelChunkLoader.busy(id) || RealmWaystep.channeling(id)) return true;
		var trip=new TidePassage(p,pos.immutable(),p.position(),RealmTether.capture(p),green);
		var feet=trip.destination().above();
		if (!trip.valid() || !SafeDestinationResolver.validatePreload(p,p.level(),
				Vec3.atBottomCenterOf(feet),TravelKind.CRYSTAL).allowed()) {
			p.sendSystemMessage(Component.literal("Stand still on solid ground. The tide can’t reach you."),true);
			return true;
		}
		if (!LoadedChunks.contains(p.level(),feet))
			p.sendSystemMessage(Component.literal("Hold still. Listen for the sea."),true);
		TravelChunkLoader.request(id,p.level(),feet,ROUTE,trip::ready,trip::failed);
		return true;
	}

	private boolean outward() { return CanopyCourt.LEVER.equals(source); }

	private BlockPos destination() { return outward() ? ReefLanding.SPAWN : JETTY; }

	boolean valid() {
		var p=player;
		var level=p.level();
		if (!p.isAlive() || p.isRemoved() || p.isSpectator() || !p.onGround() || p.hurtTime>0 || p.fishing!=null
				|| p.getAbilities().flying || p.isFallFlying() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| p.distanceToSqr(start)>.36 || !p.isWithinBlockInteractionRange(source,0)
				|| !LoadedChunks.contains(level,source) || RealmWaystep.channeling(p.getUUID()) || !tether.matches(p)) return false;
		if (green ? !p.getMainHandItem().is(PowersItems.GREEN_CRYSTAL) : !p.getMainHandItem().isEmpty()) return false;
		if (outward() ? !level.getBlockState(source).is(Blocks.LEVER)
				: !TideKeeper.EMERALD.equals(source) || !TideKeeper.shrine(p)) return false;
		return TideKeeper.ready(p,source)
				&& SafeDestinationResolver.validateExact(p,level,p.position(),TravelKind.CRYSTAL).allowed()
				&& SafeDestinationResolver.validateExact(p,level,Vec3.atCenterOf(source),TravelKind.CRYSTAL).allowed();
	}

	Vec3 landing() {
		var level=player.level();
		var center=destination();
		if (!LoadedChunks.contains(level,center)
				|| !level.getBlockState(center).is(outward() ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.OAK_PLANKS)
				|| !OrangeInquiry.siteAllowed(player,center)) return null;
		// Only step aside for a companion. An obstructed or warded marker closes the route.
		for (int dx:new int[]{0,-1,1}) {
			var feet=center.offset(dx,1,0);
			var at=Vec3.atBottomCenterOf(feet);
			if (!LoadedChunks.contains(level,feet) || !OrangeInquiry.siteAllowed(player,feet)
					|| !OrangeInquiry.siteAllowed(player,feet.below())
					|| !SafeDestinationResolver.validate(player,level,at,TravelKind.CRYSTAL).allowed()) {
				if (dx==0) return null;
				continue;
			}
			var box=player.getBoundingBox().move(at.subtract(player.position())).inflate(.08);
			// A second arrival can resolve on the same tick, before the first player's
			// section is visible to a chunk entity query.
			boolean occupied=false;
			for (var other:level.getServer().getPlayerList().getPlayers()) {
				if (other!=player && other.level()==level && other.isAlive() && !other.isSpectator()
						&& other.getBoundingBox().intersects(box)) {
					occupied=true;
					break;
				}
			}
			if (!occupied && level.getEntities(player,box,e->e.isAlive() && !e.isSpectator() && e.isPickable()).isEmpty()) return at;
		}
		return null;
	}

	private void ready(MinecraftServer server,UUID id) {
		var p=player;
		if (server.getPlayerList().getPlayer(id)!=p || !TravelChunkLoader.owns(id,ROUTE)) return;
		var at=valid() ? landing() : null;
		if (at==null || p.teleport(new TeleportTransition(p.level(),at,Vec3.ZERO,180,outward() ? -16 : -8,
				TeleportTransition.DO_NOTHING))==null || p.distanceToSqr(at)>.01) {
			failed(server,id);
			return;
		}
		p.resetFallDistance();
		BeaconRescue.sound(p,at,SoundEvents.CONDUIT_ACTIVATE,outward() ? 1.24F : .78F);
		TideKeeper.say(p,outward()
				? "Dive north. Swim up the falls or climb beside them. The black cave on your left holds a diver’s charm."
				: "The trees remember us. Give the river my regards.");
	}

	private void failed(MinecraftServer server,UUID id) {
		if (server.getPlayerList().getPlayer(id)==player)
			player.sendSystemMessage(Component.literal("The tide turned. Check both landings and try again."),true);
	}
}
