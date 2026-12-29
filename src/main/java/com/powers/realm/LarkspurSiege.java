package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** A memory of the siege. Keep the truce, including for players directly in the line of fire. */
public final class LarkspurSiege {
	public static final String COMPLETE="bellwake_larkspur_siege";
	static final BlockPos BELL=new BlockPos(973,117,-3493), WEST=BELL.west(3), EAST=BELL.east(3);
	private static final BlockPos RIDGE=new BlockPos(987,127,-3467);
	private static final Vec3 TARGET=Vec3.atCenterOf(RIDGE).add(0,5.5,0);
	private static final Map<MinecraftServer,LarkspurSiege> ACTIVE=new IdentityHashMap<>();
	private static final int OPEN=120, LAST=360, FLIGHT=16;
	private final ServerLevel level;
	private final BluffEcho echo;
	private final List<ServerPlayer> crew=new ArrayList<>(2);
	private int age, west=-1, east=-1, deadline=LAST;
	private static final Vec3 WALL=new Vec3(980.5,125.75,-3479.5);

	private LarkspurSiege(ServerLevel level) {
		this.level=level;
		this.echo=new BluffEcho(level);
	}

	static boolean use(Player player,BlockPos pos) {
		boolean bell=BELL.equals(pos);
		if (!bell && !WEST.equals(pos) && !EAST.equals(pos)) return false;
		var world=player.level();
		if (!player.getMainHandItem().isEmpty() || !player.isAlive() || player.isSpectator()
				|| RealmAtlas.of(world)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !intact(world)) return false;
		if (!(player instanceof ServerPlayer visitor)) return true;
		var server=visitor.level().getServer();
		if (!onDeck(visitor) || !permitted(visitor,pos)) {
			hint(visitor,"Stand on the east wall with your powers free.");
			return true;
		}
		var fight=ACTIVE.get(server);
		if (bell) {
			if (fight==null) {
				if (!LoadedChunks.contains(visitor.level(),RIDGE) || visitor.level().isEmptyBlock(RIDGE)) {
					hint(visitor,"The ridge is out of sight.");
					return true;
				}
				fight=new LarkspurSiege(visitor.level());
				ACTIVE.put(server,fight);
				PowerFx.sound(visitor.level(),Vec3.atCenterOf(BELL),SoundEvents.BELL_BLOCK,.82F,.64F);
			}
			if (!fight.crew.contains(visitor)) {
				if (fight.age>=fight.deadline || fight.east>=0 && fight.west>=0) {
					hint(visitor,"Wait for the last shot to land.");
					return true;
				}
				fight.crew.add(visitor);
			}
			fight.tell(visitor);
		} else if (fight==null || !fight.crew.contains(visitor)) {
			hint(visitor,"Ring the middle bell to join the defence.");
		} else fight.fire(visitor,pos);
		return true;
	}

	private static boolean onDeck(ServerPlayer p) {
		var b=p.blockPosition();
		return b.getX()>=966 && b.getX()<=980 && b.getY()>=116 && b.getY()<=118
				&& b.getZ()>=-3500 && b.getZ()<=-3494 && !p.isPassenger();
	}

	private static boolean permitted(ServerPlayer p,BlockPos at) {
		var l=p.level();
		return TemporalClocks.worldAdvances(l.getServer()) && OrangeInquiry.allowed(p,at)
				&& PowerProtection.mayRitual(p,l,p.blockPosition()) && PowerProtection.mayRitual(p,l,BELL);
	}

	private static boolean intact(Level world) {
		return world.hasChunk(BELL.getX()>>4,BELL.getZ()>>4) && world.getBlockState(BELL).is(Blocks.BELL)
				&& world.getBlockState(BELL.below()).is(Blocks.GOLD_BLOCK) && gun(world,WEST) && gun(world,EAST);
	}

	private static boolean gun(Level world,BlockPos button) {
		var end=button.south(5);
		if (!world.hasChunk(button.getX()>>4,button.getZ()>>4)
				|| !world.hasChunk(end.getX()>>4,end.getZ()>>4)) return false;
		var key=world.getBlockState(button);
		var muzzle=world.getBlockState(end);
		return key.is(Blocks.STONE_BUTTON) && key.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.NORTH
				&& key.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
				&& world.getBlockState(button.south()).is(Blocks.OBSIDIAN)
				&& world.getBlockState(button.south(3)).is(Blocks.WATER)
				&& muzzle.is(Blocks.DISPENSER) && muzzle.getValue(BlockStateProperties.FACING)==Direction.SOUTH;
	}

	private void fire(ServerPlayer visitor,BlockPos pos) {
		if (age<OPEN || age>=deadline || (pos.equals(WEST)?west:east)>=0) {
			tell(visitor);
			return;
		}
		var button=level.getBlockState(pos);
		if (button.getValue(BlockStateProperties.POWERED)) return;
		// The redstone and lamps really switch, so respect claims along the wire.
		for (int x=-2;x<=2;x++) for (int z=0;z<=5;z++) {
			var p=pos.offset(x,0,z);
			if (!LoadedChunks.contains(level,p) || !level.getWorldBorder().isWithinBounds(p)
					|| PowerProtection.isSafeZone(level,Vec3.atCenterOf(p))
					|| !PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.TERRAIN,level,p,visitor.getUUID(),null))) {
				hint(visitor,"The firing line is protected.");
				return;
			}
		}
		var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.NORTH,pos,false);
		button.useWithoutItem(level,visitor,hit);
		var down=level.getBlockState(pos);
		if (!down.is(Blocks.STONE_BUTTON) || !down.getValue(BlockStateProperties.POWERED)) return;
		if (pos.equals(WEST)) west=age;
		else east=age;
		PowerFx.sound(level,Vec3.atCenterOf(pos.south(5)),SoundEvents.FIREWORK_ROCKET_LAUNCH,.84F,.68F);
		for (var player:crew) tell(player);
	}

	private void tell(ServerPlayer p) {
		if (age<OPEN) hint(p,"Face the ridge. Wait for the fire in its hands. "+Math.ceilDiv(OPEN-age,20)+" s");
		else if (west>=0 && east>=0) hint(p,"Both seals are under fire.");
		else if (age<deadline) {
			String action=west>=0?"Fire the east cannon":east>=0?"Fire the west cannon":"Fire both cannons";
			hint(p,(age>=LAST?"Dome holding! ":"")+action+" · "+Math.ceilDiv(deadline-age,20)+" s");
		}
	}

	private static void hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xFFDA74),true);
	}

	public static void clear(MinecraftServer server) {
		var fight=ACTIVE.remove(server);
		if (fight!=null) fight.echo.clear();
	}

	public static void tick(MinecraftServer server) {
		var fight=ACTIVE.get(server);
		if (fight!=null && !fight.advance()) clear(server);
	}

	private boolean advance() {
		if (!intact(level) || !LoadedChunks.contains(level,RIDGE) || level.isEmptyBlock(RIDGE)) return false;
		crew.removeIf(p->p.level()!=level || p.isRemoved() || p.hasDisconnected() || !p.isAlive() || p.isSpectator()
				|| !onDeck(p) || level.getServer().getPlayerList().getPlayer(p.getUUID())!=p || !permitted(p,BELL));
		if (crew.isEmpty()) return false;
		age++;
		boolean covered=age>=OPEN && age<=LAST && LarkspurGuardhouse.powered(level);
		if (age==LAST && covered && (west<0 || east<0)) {
			deadline+=120;
			PowerFx.sound(level,WALL,SoundEvents.BEACON_POWER_SELECT,1.4F,.66F);
		}
		echo.update(crew,age);
		if (age%20==0 && age<deadline) for (var p:crew) tell(p);
		if (age>=OPEN && age<deadline && (west<0 || east<0))
			threat(covered || deadline>LAST && LarkspurGuardhouse.powered(level));
		flight(WEST,west);
		flight(EAST,east);
		if (west>=0 && east>=0 && age>=Math.max(west,east)+FLIGHT) {
			for (var p:crew) {
				hint(p,"Both seals broken. Larkspur holds.");
				var data=PlayerPowers.get(p);
				boolean first=data.discoverRealmMemory(COMPLETE);
				if (first) {
					data.regenerateEnergy(40);
					PowersPackets.syncTo(p);
				}
				p.sendSystemMessage(Component.literal("Larkspur · The ridge is empty. The warning reached the town."
						+(first?" The watch returns up to 40 energy.":"")).withColor(0xFFDA74));
			}
			PowerFx.sound(level,Vec3.atCenterOf(BELL),SoundEvents.BEACON_POWER_SELECT,.65F,1.4F);
			return false;
		}
		if (age>=deadline+20) {
			PowerFx.sound(level,Vec3.atCenterOf(BELL),SoundEvents.FIRE_EXTINGUISH,.72F,.52F);
			for (var p:crew) hint(p,"The signal failed. Ring the middle bell to try again.");
			return false;
		}
		return true;
	}

	// Two concentrated shots make the direction of the attack readable from the deck.
	private void threat(boolean covered) {
		int beat=(age-OPEN)%60;
		var end=covered?WALL:Vec3.atCenterOf(BELL).add(0,1,0);
		var hand=TARGET.add(2,0,-1.7);
		if (beat==0) PowerFx.sound(level,hand,SoundEvents.BLAZE_SHOOT.value(),2.5F,.5F);
		var point=hand.lerp(end,Math.min(1,beat/42.));
		for (var p:crew) {
			if (beat<=42 && beat%2==0) {
				p.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.FLAME,true,false,
						point.x,point.y,point.z,.28F,.28F,.28F,.015F,14));
				p.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.LARGE_SMOKE,true,false,
						point.x,point.y,point.z,.22F,.22F,.22F,.02F,4));
			}
			if (beat==42) p.connection.send(new ClientboundLevelParticlesPacket(
					covered?ParticleTypes.ELECTRIC_SPARK:ParticleTypes.SMOKE,true,false,
					end.x,end.y,end.z,.55F,.35F,.55F,.19F,25));
			if (beat>=46 && beat%3==1) p.connection.send(new ClientboundLevelParticlesPacket(
					new TrailParticleOption(hand,0xFFB537,60-beat),true,false,
					hand.x,hand.y,hand.z,.8F,.8F,.8F,0,7));
		}
	}

	private void flight(BlockPos gun,int fired) {
		if (fired<0 || age>fired+FLIGHT) return;
		int t=age-fired;
		double f=(double)t/FLIGHT;
		Vec3 point=Vec3.atCenterOf(gun.south(6)).lerp(TARGET,f).add(0,14*f*(1-f),0);
		boolean impact=t==FLIGHT;
		for (var p:crew) {
			p.connection.send(new ClientboundLevelParticlesPacket(impact?ParticleTypes.EXPLOSION:ParticleTypes.FIREWORK,
					true,false,point.x,point.y,point.z,.16F,.16F,.16F,.04F,impact?2:6));
			p.connection.send(new ClientboundLevelParticlesPacket(impact?ParticleTypes.FLAME:ParticleTypes.SMOKE,
					true,false,point.x,point.y,point.z,.14F,.14F,.14F,impact?.18F:.03F,impact?24:3));
		}
		if (impact) PowerFx.sound(level,TARGET,SoundEvents.GENERIC_EXPLODE.value(),2.8F,.82F);
	}
}
