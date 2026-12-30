package com.powers.realm;

import com.powers.PowersMod;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.player.RosePassageSync;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.PinkGlen;
import com.powers.realm.worldgen.RoseGate;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/** One wild flock shares the clearing. Only the person who put the dye down earns the crossing. */
public final class GlenFlock {
	public static final String OFFERING="irisfall_pink_dye";
	private static final ResourceKey<Level> BETWEEN=ResourceKey.create(Registries.DIMENSION,PowersMod.id("middleworld"));
	static final UUID PINK=UUID.fromString("ad9173e8-4b8e-4e50-ae47-a10c8de4952f");
	private static final String HINT="Drop pink dye in front of the pink sheep. Step three blocks back and wait.";

	private GlenFlock() {}

	static void initialize() {
		UseEntityCallback.EVENT.register((player,level,hand,target,hit)->{
			if (!(target instanceof Sheep) || !PINK.equals(target.getUUID())
					|| !BETWEEN.equals(level.dimension()) || player.isSpectator()) return InteractionResult.PASS;
			if (player instanceof ServerPlayer p && p.distanceToSqr(target)<36)
				RosePassage.hint(p,guide(PlayerPowers.get(p).realmMemories()));
			return InteractionResult.SUCCESS;
		});
	}

	public static String guide(List<String> log) {
		return (log.contains(OFFERING) ? "Walk north through the pink arch." : HINT+" Try the tulips nearby.")
				+" Touch the lodestone with an empty hand to go back.";
	}

	static boolean ready(ServerPlayer p) {
		return !p.isSpectator() && !p.hasDisconnected() && !p.isSleeping() && !p.isPassenger() && !p.isVehicle()
				&& MagicUseGate.ongoingAllowed(p);
	}

	public static void tick(MinecraftServer server) {
		var l=server.getLevel(BETWEEN);
		if (l==null || l.players().isEmpty()) return;
		int tick=server.getTickCount();
		boolean nearby=false;
		for (var p:l.players()) {
			if (!p.isAlive() || p.isSpectator() || !p.blockPosition().closerThan(PinkGlen.SHEEP,96)) continue;
			boolean atGate=RosePassage.inside(p.blockPosition());
			if (tick%5!=0 && !atGate) continue;
			boolean offered=PlayerPowers.get(p).realmMemories().contains(OFFERING);
			RosePassageSync.update(p,offered);
			if (atGate) {
				if (offered && (tick%40==0 || p.zo>=RoseGate.TRIGGER.getZ()+1))
					RosePassage.start(p,RoseGate.TRIGGER.offset(p.getBlockX()-RoseGate.TRIGGER.getX(),0,0),RosePassage.Path.MARKET);
				if (!offered && tick%40==0) RosePassage.hint(p,HINT);
			}
			if (p.blockPosition().closerThan(PinkGlen.SHEEP,58)) nearby=true;
		}
		if (!nearby || tick%5!=0 || !l.isPositionEntityTicking(PinkGlen.SHEEP)) return;
		if (tick%40==0) populate(l);
		if (l.getEntity(PINK) instanceof Sheep sheep && sheep.isAlive() && sheep.hurtTime==0 && !sheep.isPassenger()
				&& !sheep.isLeashed() && sheep.blockPosition().closerThan(PinkGlen.SHEEP,20)) offer(l,sheep);
	}

	private static void populate(ServerLevel l) {
		if (!LoadedChunks.contains(l,PinkGlen.LANDING) || !l.getBlockState(PinkGlen.LANDING).is(Blocks.LODESTONE)) return;
		if (l.getEntity(PINK) instanceof Sheep resident) tend(l,resident);
		else if (LoadedChunks.insideWorld(l,new AABB(PinkGlen.SHEEP).inflate(20,4,20))) {
			var pink=EntityTypes.SHEEP.create(l,EntitySpawnReason.STRUCTURE);
			if (KingdomDefenderPosts.place(l,PinkGlen.SHEEP,pink)) {
				pink.setUUID(PINK);
				pink.setColor(DyeColor.PINK);
				pink.setHomeTo(PinkGlen.SHEEP,6);
				pink.setPermanentlyInvulnerable(true);
				l.addFreshEntity(pink);
			}
		}
		var history=l.getServer().overworld().getDataStorage().computeIfAbsent(RealmLandmarkSavedData.TYPE);
		animal(l,history,"glen_ewe",PinkGlen.EWE,false,false);
		animal(l,history,"glen_lamb",PinkGlen.LAMB,false,true);
		animal(l,history,"glen_fox",PinkGlen.FOX,true,false);
		animal(l,history,"glen_kit",PinkGlen.KIT,true,true);
	}

	// Wheat, boats and other mods can take the only guide beyond the clearing.
	static void tend(ServerLevel l,Sheep sheep) {
		if (!PINK.equals(sheep.getUUID()) || !sheep.isAlive()) return;
		if (sheep.isLeashed()) sheep.dropLeash();
		if (sheep.isPassenger()) sheep.stopRiding();
		var home=PinkGlen.SHEEP;
		sheep.setHomeTo(home,6);
		if (sheep.getColor()!=DyeColor.PINK) sheep.setColor(DyeColor.PINK);
		if (sheep.isSheared()) sheep.setSheared(false);
		if (sheep.blockPosition().closerThan(home,14)) return;
		for (var pos:BlockPos.spiralAround(home,2,Direction.EAST,Direction.SOUTH)) {
			var goal=Vec3.atBottomCenterOf(pos);
			var box=sheep.getBoundingBox().move(goal.subtract(sheep.position()));
			if (!LoadedChunks.insideWorld(l,box) || !l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),Direction.UP)
					|| !l.getFluidState(pos).isEmpty() || !l.noCollision(sheep,box)) continue;
			sheep.getNavigation().stop();
			sheep.setDeltaMovement(Vec3.ZERO);
			sheep.teleportTo(goal.x,goal.y,goal.z);
			sheep.resetFallDistance();
			return;
		}
	}

	private static void animal(ServerLevel l,RealmLandmarkSavedData history,String key,BlockPos pos,boolean fox,boolean baby) {
		var dimension=l.dimension().identifier().toString();
		if (history.isComplete(dimension,key) || !l.isPositionEntityTicking(pos)) return;
		var animal=fox ? EntityTypes.FOX.create(l,EntitySpawnReason.STRUCTURE) : EntityTypes.SHEEP.create(l,EntitySpawnReason.STRUCTURE);
		if (!KingdomDefenderPosts.place(l,pos,animal)) return;
		if (animal instanceof Sheep sheep) sheep.setColor(DyeColor.WHITE);
		if (baby) animal.setBaby(true);
		animal.setHomeTo(pos,fox ? 4 : 8);
		if (l.addFreshEntity(animal)) history.complete(dimension,key);
	}

	static void offer(ServerLevel l,Sheep sheep) {
		ItemEntity nearest=null;
		var grass=sheep.getBoundingBox().inflate(6,2,6);
		for (var drop:l.getEntitiesOfClass(ItemEntity.class,grass,e->e.getItem().is(Items.DYE.pink()))) {
			if (!drop.isAlive() || !drop.onGround() || drop.getAge()<15 || drop.getAge()>600
					|| !(drop.getOwner() instanceof ServerPlayer p) || p.level()!=l || !ready(p)
					|| p.distanceToSqr(drop)>144 || sheep.distanceToSqr(drop)>36 || !sheep.hasLineOfSight(drop)
					|| !p.hasLineOfSight(sheep) || !RealmTether.capture(p).matches(p)) continue;
			var data=PlayerPowers.get(p);
			if (data.realmMemories().contains(OFFERING)) continue;
			if (p.distanceToSqr(drop)<9 || p.distanceToSqr(sheep)<6.25) {
				if (drop.getAge()%40<5) RosePassage.hint(p,"Give her room. Three steps back.");
				continue;
			}
			if (!OrangeInquiry.allowed(p,drop.blockPosition()) || !OrangeInquiry.siteAllowed(p,sheep.blockPosition())
					|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) continue;
			if (sheep.distanceToSqr(drop)>2.25) {
				if (nearest==null || sheep.distanceToSqr(drop)<sheep.distanceToSqr(nearest)) nearest=drop;
				continue;
			}
			if (!data.discoverRealmMemory(OFFERING)) return;
			var rest=drop.getItem().copy();
			rest.shrink(1);
			if (rest.isEmpty()) drop.discard();
			else drop.setItem(rest);
			sheep.getNavigation().stop();
			sheep.setColor(DyeColor.PINK);
			sheep.setSheared(false);
			l.broadcastEntityEvent(sheep,(byte)10);
			BeaconRescue.sound(p,sheep.position(),SoundEvents.SHEEP_AMBIENT,1.17F);
			PowersPackets.syncTo(p);
			RosePassageSync.update(p,true);
			RosePassage.hint(p,"She took it. Walk north to the great pink arch.");
			return;
		}
		if (nearest!=null) sheep.getNavigation().moveTo(nearest.getX(),nearest.getY(),nearest.getZ(),1.05);
	}
}
