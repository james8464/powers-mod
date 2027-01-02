package com.powers.realm;

import com.powers.power.AmethystDampening;
import com.powers.realm.worldgen.HeroEngine;
import com.powers.realm.worldgen.LastMountain;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

import static com.powers.realm.LastMantle.SEAT;
import static com.powers.realm.LastMantle.SWITCH;

/** Every pilgrim plays their own sequence. Only the lever spends anything. */
final class TempleFusion {
	private static final Map<ServerPlayer,PrismFusion.Visit> VISITS=new WeakHashMap<>();

	private TempleFusion() {}

	static boolean touch(Player who,BlockPos pos) {
		if (pos.getY()<=LastMountain.CENTRE.getY() || pos.getY()>LastMountain.CENTRE.getY()+2 || Math.abs(pos.getX()-SEAT.getX())>8
				|| Math.abs(pos.getZ()-SEAT.getZ())>8 || who.isSpectator()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var k=station(pos);
		boolean pull=SWITCH.equals(pos) && who.getMainHandItem().is(Items.NETHER_STAR);
		if (!pull && k==null) return false;
		if (!(who instanceof ServerPlayer p) || !FerrymanGuard.present(p) || p.containerMenu!=p.inventoryMenu
				|| !p.containerMenu.getCarried().isEmpty() || AmethystDampening.hasAmethystItem(p) || !TideKeeper.ready(p,pos)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return true;
		var tether=RealmTether.capture(p);
		long now=p.level().getGameTime();
		var visit=VISITS.get(p);
		if (visit==null || !visit.current(tether,now)) {
			VISITS.remove(p);
			visit=new PrismFusion.Visit(tether,0,now);
		}
		if (pull) return finish(p,visit);
		if (!p.getMainHandItem().is(KingdomAnswers.stone(k)))
			return hint(p,"Touch this plate with the "+k.colourName()+" Crystal in your main hand.");
		if (!intact(p,k)) return hint(p,"The "+k.colourName()+" station is blocked.");
		var next=visit.add(k,now);
		if (next!=visit) {
			VISITS.put(p,next);
			var at=Vec3.atCenterOf(HeroEngine.socket(k)).add(0,.65,0);
			LightBenchRite.trail(p,p.getEyePosition().add(0,-.3,0),at,k.colour(),8);
			BeaconRescue.sound(p,at,SoundEvents.AMETHYST_BLOCK_CHIME,.65F+.1F*Integer.bitCount(next.notes()));
		}
		var missing=next.missing();
		return hint(p,missing==null?"7/7 · Stand on the gold pedestal. Pull the lever with a Nether Star."
				:k.colourName()+" · "+Integer.bitCount(next.notes())+"/7. Find "+missing.colourName()+".");
	}

	private static ColourKingdom station(BlockPos pos) {
		var base=pos.getY()==LastMountain.CENTRE.getY()+1?pos:pos.below();
		for (var k:ColourKingdom.ALL) if (HeroEngine.socket(k).equals(base)) return k;
		return null;
	}

	private static boolean intact(ServerPlayer p,ColourKingdom k) {
		var base=HeroEngine.socket(k);
		var level=p.level();
		return LoadedChunks.contains(level,base) && level.getBlockState(base).is(Blocks.SEA_LANTERN)
				&& level.getBlockState(base.above()).is(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
				&& OrangeInquiry.siteAllowed(p,base) && OrangeInquiry.siteAllowed(p,base.above());
	}

	private static boolean finish(ServerPlayer p,PrismFusion.Visit visit) {
		var missing=visit.missing();
		if (missing!=null) return hint(p,"Touch the "+missing.colourName()+" plate with its matching crystal first.");
		if (!p.blockPosition().equals(SEAT.above()) || Math.abs(p.getY()-SEAT.getY()-1)>.02
				|| !p.level().getBlockState(SEAT).is(Blocks.GOLD_BLOCK) || !OrangeInquiry.siteAllowed(p,SEAT)
				|| !p.level().getBlockState(SWITCH).is(Blocks.LEVER))
			return hint(p,"Check the lever and stand on the gold pedestal.");
		for (var k:ColourKingdom.ALL) if (!intact(p,k)) return hint(p,"The "+k.colourName()+" station is blocked.");
		var error=PrismFusion.exchange(p,true);
		if (error!=null) return hint(p,error);
		VISITS.remove(p);
		p.inventoryMenu.broadcastChanges();
		for (var k:ColourKingdom.ALL)
			LightBenchRite.trail(p,Vec3.atCenterOf(HeroEngine.socket(k)).add(0,.65,0),p.getEyePosition(),k.colour(),16);
		BeaconRescue.sound(p,p.position(),SoundEvents.BEACON_POWER_SELECT,1.28F);
		return hint(p,"Seven colours, one Rainbow Crystal. Touch the east chest with it.");
	}

	private static boolean hint(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal(text).withColor(0xffdf93),true);
		return true;
	}
}
