package com.powers.realm;

import com.powers.PowersItems;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.DawnShore;
import com.powers.realm.worldgen.LastScar;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.IdentityHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** The traveller empties both hands. Nothing is ever dropped into the shared world. */
public final class FirstHour {
	static final BlockPos SHORE=DawnShore.LANDING, SPARK=DawnShore.SEED;
	public static final String CLOSED="bellwake_first_hour";
	private static final String CROSSED="bellwake_through_time";
	private record Rift(RealmTether tether,long until,GlassFigures face) {}
	private static final Map<ServerPlayer,Rift> OPEN=new IdentityHashMap<>();

	private FirstHour() {}

	static void initialize() {
		ServerLifecycleEvents.SERVER_STOPPING.register(server->OPEN.keySet().removeIf(p->p.level().getServer()==server));
		ServerTickEvents.END_SERVER_TICK.register(server->{
			if (OPEN.isEmpty()) return;
			OPEN.entrySet().removeIf(entry->{
				var p=entry.getKey();
				if (p.level().getServer()!=server) return false;
				var rift=entry.getValue();
				long left=rift.until-p.level().getGameTime();
				if (left<=0 || p.hasDisconnected() || !p.isAlive() || p.isRemoved() || p.isSpectator()
						|| RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN || !rift.tether.matches(p)
						|| p.distanceToSqr(Vec3.atCenterOf(DawnShore.ARCH))>32*32) {
					rift.face.clear();
					return true;
				}
				if (left%10==0) {
					var at=Vec3.atCenterOf(DawnShore.ARCH).add(0,1,1);
					LightBenchRite.trail(p,at.add(Math.sin(left*.11)*.6,2.5,0),at,0xF7FAFF,12);
				}
				if (left%20==0 && left<=100) {
					BeaconRescue.sound(p,p.position(),SoundEvents.NOTE_BLOCK_HAT.value(),1.2F);
					RosePassage.hint(p,"The rift closes in "+left/20+"…");
				}
				return false;
			});
		});
	}

	static boolean touch(Player who,BlockPos pos) {
		boolean scar=pos.equals(LastScar.WOUND);
		boolean arch=pos.equals(DawnShore.ARCH);
		boolean exit=pos.equals(SHORE) || pos.equals(DawnShore.GROVE);
		if (!scar && !arch && !exit && !pos.equals(SPARK)) return false;
		if (scar && (!who.getMainHandItem().isEmpty() || !who.getOffhandItem().is(Items.CLOCK))) return false;
		if (RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().getBlockState(pos).is(scar?Blocks.CALCITE:exit?Blocks.LODESTONE:arch?Blocks.CHISELED_STONE_BRICKS:Blocks.SEA_LANTERN)) return false;
		if (!(who instanceof ServerPlayer p) || !FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		if (exit) {
			if (pos.equals(DawnShore.GROVE) && p.getMainHandItem().is(Items.CLOCK)) wind(p);
			else if (p.getMainHandItem().isEmpty()) RosePassage.start(p,pos,RosePassage.Path.HOUR_HOME);
			else RosePassage.hint(p,"Touch the stone with an empty hand to return.");
		} else if (scar) {
			if (won(p)) RosePassage.start(p,pos,RosePassage.Path.HOUR_GROVE);
			else RosePassage.hint(p,"The curse still holds this hour. Draw the echo out with the staff first.");
		} else if (arch) wind(p);
		else kindle(p);
		return true;
	}

	private static void wind(ServerPlayer p) {
		if (!won(p)) {
			RosePassage.hint(p,"The curse still holds this hour. Draw the echo out with the staff first.");
			return;
		}
		if (p.getMainHandItem().is(Items.CLOCK)) {
			if (OPEN.containsKey(p)) {
				RosePassage.hint(p,"The clock is running. Empty both hands and touch the chiseled floor under the arch.");
				return;
			}
			var face=new GlassFigures(p);
			OPEN.put(p,new Rift(RealmTether.capture(p),p.level().getGameTime()+400,face));
			HourFace.show(face);
			var foot=Vec3.atCenterOf(DawnShore.ARCH).add(0,.6,0);
			if (com.powers.util.LoadedChunks.contains(p.level(),DawnShore.ARCH) && OrangeInquiry.siteAllowed(p,DawnShore.ARCH))
				com.powers.fx.VisualLightning.spawn(p.level(),foot);
			for (int i=-3;i<=3;i++) {
				var tip=foot.add(i*.25,3.6-Math.abs(i)*.4,0);
				LightBenchRite.trail(p,tip,foot.add(i*.11,0,0),i==0?0xFFFFFF:0x76C9EF,26);
			}
			BeaconRescue.sound(p,foot,SoundEvents.BEACON_ACTIVATE,.65F);
			RosePassage.hint(p,"Twenty seconds. Empty both hands, walk through the clock and touch the chiseled floor.");
		} else if (intact(p,DawnShore.ARCH,RosePassage.Path.FIRST_HOUR)) {
			RosePassage.start(p,DawnShore.ARCH,RosePassage.Path.FIRST_HOUR);
		} else RosePassage.hint(p,"Use a clock on the chiseled floor, then touch it with both hands empty.");
	}

	public static boolean victorious(java.util.List<String> memories) {
		return memories.contains(LastStand.WON);
	}

	private static boolean won(ServerPlayer p) {
		return TestingOverrides.unrestricted(p.getUUID()) || victorious(PlayerPowers.get(p).realmMemories());
	}

	static boolean intact(ServerPlayer p,BlockPos source,RosePassage.Path path) {
		if (path==RosePassage.Path.HOUR_HOME) return (source.equals(SHORE) || source.equals(DawnShore.GROVE)) && p.level().getBlockState(source).is(Blocks.LODESTONE);
		if (path==RosePassage.Path.HOUR_GROVE) return source.equals(LastScar.WOUND) && p.getMainHandItem().isEmpty()
				&& p.getOffhandItem().is(Items.CLOCK) && won(p) && p.level().getBlockState(source).is(Blocks.CALCITE);
		var rift=OPEN.get(p);
		return path==RosePassage.Path.FIRST_HOUR && source.equals(DawnShore.ARCH) && rift!=null
				&& p.level().getGameTime()<rift.until && p.getOffhandItem().isEmpty() && p.getMainHandItem().isEmpty()
				&& rift.tether.matches(p) && won(p) && p.level().getBlockState(source).is(Blocks.CHISELED_STONE_BRICKS);
	}

	static void arrive(ServerPlayer p) {
		var rift=OPEN.remove(p);
		if (rift!=null) rift.face.clear();
		PlayerPowers.get(p).discoverRealmMemory(CROSSED);
	}

	private static void kindle(ServerPlayer p) {
		var data=PlayerPowers.get(p);
		if (!TestingOverrides.unrestricted(p.getUUID()) && (!won(p) || !data.realmMemories().contains(CROSSED))) {
			RosePassage.hint(p,"Come through the white scar. Walking here leaves the other end of the thread loose.");
			return;
		}
		if (!p.getMainHandItem().is(PowersItems.RAINBOW_CRYSTAL) && !p.getMainHandItem().is(Items.NETHER_STAR)) {
			RosePassage.hint(p,"There was no sun yet. Lend a Nether Star or the Rainbow Crystal to the first spark.");
			return;
		}
		if (!data.discoverRealmMemory(CLOSED)) {
			RosePassage.hint(p,"Your light is already here. The lodestone to the south leads home.");
			return;
		}
		var at=Vec3.atCenterOf(SPARK).add(0,.5,0);
		for (var k:ColourKingdom.ALL) {
			double angle=k.ordinal()*2*Math.PI/7;
			var edge=at.add(2*Math.cos(angle),1.2,2*Math.sin(angle));
			LightBenchRite.trail(p,edge,at.add(0,2,0),k.colour(),22);
		}
		BeaconRescue.sound(p,at,SoundEvents.BELL_RESONATE,1.25F);
		RosePassage.hint(p,"The light that guided you here was yours. Borrowed Seconds now rewinds in half a minute when lent to others.");
	}
}
