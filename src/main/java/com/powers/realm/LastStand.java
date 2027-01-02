package com.powers.realm;

import com.powers.PowersItems;
import com.powers.fx.VisualLightning;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.LastMountain;
import com.powers.realm.worldgen.LastScar;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;

/** One echo in the pass. Only the player who called it risks a colour. */
final class LastStand {
	static final String WON="bellwake_last_stand";
	static final BlockPos FALL=LastMountain.CENTRE.offset(0,-9,92);
	private static final Map<MinecraftServer,LastStand> LIVE=new IdentityHashMap<>();
	private final ServerPlayer hero;
	private final CurseEcho echo;
	private final RealmTether tether;
	private int age,focus,ground;
	private Vec3 mark;

	private LastStand(ServerPlayer p) {
		hero=p;
		tether=RealmTether.capture(p);
		echo=new CurseEcho(p.level());
		echo.setPos(Vec3.atBottomCenterOf(FALL.north(20).above(10)));
	}

	static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(LastStand::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(LastStand::clear);
	}

	private static void clear(MinecraftServer server) {
		var run=LIVE.remove(server);
		if (run!=null) run.echo.discard();
	}

	private static boolean armed(ServerPlayer p) {
		return p.getOffhandItem().is(PowersItems.RAINBOW_CRYSTAL) && HeartStaff.ready(p,p.getMainHandItem())
				&& LastMantle.lit(p);
	}

	static boolean touch(Player who,BlockPos pos) {
		if (!pos.equals(LastScar.WOUND) || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().getBlockState(pos).is(Blocks.CALCITE)) return false;
		if (!(who instanceof ServerPlayer p) || !TideKeeper.ready(p,pos) || !FerrymanGuard.present(p)) return true;
		var server=p.level().getServer();
		if (LIVE.containsKey(server)) return hint(p,"An echo already walks the pass.");
		if (!armed(p)) return hint(p,"Wear the Last Mantle. Hold the charged staff and the Rainbow Crystal offhand.");
		var run=new LastStand(p);
		if (!LoadedChunks.contains(p.level(),run.echo.blockPosition()) || !OrangeInquiry.siteAllowed(p,run.echo.blockPosition())
				|| !p.level().addFreshEntity(run.echo)) return hint(p,"The pass is sealed.");
		LIVE.put(server,run);
		VisualLightning.spawn(p.level(),run.echo.position());
		return hint(p,"Run south towards the return stone. Draw it away from the door.");
	}

	static void tick(MinecraftServer server) {
		var run=LIVE.get(server);
		if (run==null || !TemporalClocks.worldAdvances(server)) return;
		if (!run.advance()) clear(server);
	}

	private boolean present() {
		return hero.isAlive() && !hero.isRemoved() && !hero.hasDisconnected() && !hero.isSpectator()
				&& echo.isAlive() && hero.level()==echo.level() && tether.matches(hero)
				&& hero.distanceToSqr(Vec3.atCenterOf(FALL))<46*46 && LastMantle.lit(hero);
	}

	private boolean advance() {
		if (!present() || ++age>1800) {
			if (!hero.hasDisconnected()) hint(hero,"The echo slipped away. Call it again at the white scar.");
			return false;
		}
		var level=hero.level();
		var at=Vec3.atBottomCenterOf(FALL);
		double lead=Math.clamp(hero.getZ()-at.z+12,0.,20.);
		boolean drawn=lead>=16;
		boolean falling=focus>=40;
		var to=falling?at:at.add(Math.sin(age*.055)*1.7,10-lead*.18+Math.sin(age*.09)*.55,Math.min(0,lead-20));
		var next=echo.position().lerp(to,falling?.17:.09);
		if (!LoadedChunks.contains(level,BlockPos.containing(next))) return false;
		aim(next);
		if (falling) {
			if (next.distanceToSqr(at)<.02) {
				if (ground++==0) {
					aim(at);
					VisualLightning.spawn(level,at);
					hint(hero,"Strike it now with the staff!");
				}
				if (ground>160) {
					focus=ground=0;
					hint(hero,"It broke free. Draw it south and aim again.");
				}
			}
			return true;
		}
		if (age%4!=0) return true;
		boolean ready=armed(hero) && hero.hasLineOfSight(echo);
		if (drawn && ready && hero.isShiftKeyDown() && hero.getLookAngle().dot(echo.getEyePosition()
				.subtract(hero.getEyePosition()).normalize())>.97) {
			LightBenchRite.trail(hero,hero.getEyePosition(),echo.getEyePosition(),ColourKingdom.ALL.get(focus/6).colour(),5);
			focus+=4;
			if (focus>=40) {
				mark=null;
				BeaconRescue.sound(hero,hero.position(),SoundEvents.BEACON_ACTIVATE,.65F);
			}
		} else focus=Math.max(0,focus-4);
		if (age%40==0) hint(hero,drawn?"Crouch and aim the staff at its head · "+(focus*100/40)+"%"
				:"Run south past the bend, towards the return stone.");
		if (focus<40) attack(ready);
		return age<=1800;
	}

	private void aim(Vec3 next) {
		echo.setPos(next);
		float yaw=(float)Math.toDegrees(Math.atan2(next.x-hero.getX(),hero.getZ()-next.z));
		echo.setYRot(yaw);
		echo.setYHeadRot(yaw);
		echo.setYBodyRot(yaw);
	}

	private void attack(boolean ready) {
		var level=hero.level();
		if (age%100==60 && hero.hasLineOfSight(echo)) {
			mark=hero.position();
			BeaconRescue.sound(hero,mark,SoundEvents.WARDEN_HEARTBEAT,1.2F);
			hint(hero,"Move out of the smoke!");
		}
		if (mark==null) return;
		if (age%100!=0) {
			level.sendParticles(ParticleTypes.LARGE_SMOKE,mark.x,mark.y+.15,mark.z,9,.55,.08,.55,0);
			return;
		}
		VisualLightning.spawn(level,mark);
		if (hero.distanceToSqr(mark)<4 && hero.hasLineOfSight(echo)) {
			if (!ready || !LastMantle.cover(hero,hero)) {
				hint(hero,"The binding broke your hold on the echo.");
				age=1801;
			}
		}
		mark=null;
	}

	static boolean strike(CurseEcho target,ServerPlayer p) {
		var server=p.level().getServer();
		var run=LIVE.get(server);
		if (run==null || run.echo!=target || run.hero!=p || !run.present() || run.ground==0
				|| !armed(p) || !p.isWithinEntityInteractionRange(target,0) || !p.hasLineOfSight(target)
				|| !OrangeInquiry.allowed(p,FALL) || !TemporalClocks.worldAdvances(server)) return false;
		clear(server);
		VisualLightning.spawn(p.level(),target.position());
		HeartStaff.spend(p,p.getMainHandItem(),"The echo is gone.");
		PlayerPowers.get(p).discoverRealmMemory(WON);
		p.sendSystemMessage(Component.literal("The white scar remains. Touch the scar empty-handed with a clock offhand. The east chest can recharge your staff with redstone.").withColor(0xffdcac));
		return true;
	}

	private static boolean hint(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xffdcac),true);
		return true;
	}
}
