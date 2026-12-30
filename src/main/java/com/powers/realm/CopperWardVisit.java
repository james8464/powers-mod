package com.powers.realm;

import com.powers.PowersItems;
import com.powers.network.PowersPackets;
import com.powers.player.EnergyPaymentSnapshot;
import com.powers.player.PlayerPowers;
import com.powers.power.ActivationCooldowns;
import com.powers.power.crystals.CrystalPowerRegistry;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

import static com.powers.realm.worldgen.CopperGarden.BELL;
import static com.powers.realm.worldgen.CopperGarden.SEAT;
import static com.powers.realm.worldgen.CopperGarden.STONE;

/** Seven down the mine, six on the pay slip. A visitor brings company to the empty bed. */
public final class CopperWardVisit {
	public static final String STONE_MEMORY="copper_ward_stone",COMPLETE="copper_ward_bell";
	private static final int REST=600;
	private static final BlockPos CABINET=BELL.below();
	private static final String BENCH="At the Coppercross garden bench, touch the carved sandstone at "
			+STONE.toShortString()+" with an empty main hand.";
	private static final String VISIT="Climb the covered bridge. Turn left inside. Hold any cobblestone and tap the bedside bell at "
			+BELL.toShortString()+". You keep the stone.";
	private static final String SHARE="Crouch to share two hearts with up to seven teammates in the ward. Without teams, both crouch.";
	private static final String AGAIN="Use the Orange Crystal on the bedside bell at "+BELL.toShortString()
			+" for two hearts. Orange rests for 30 seconds. "+SHARE;

	private CopperWardVisit() {}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return AGAIN;
		if (!log.contains(LastCrossing.OPENED) && !log.contains(STONE_MEMORY)) return LastCrossing.guide(log,0,0,0,false);
		return log.contains(STONE_MEMORY) ? VISIT+" "+SHARE : BENCH;
	}

	static boolean use(Player player,BlockPos pos) {
		boolean bench=STONE.equals(pos),cabinet=CABINET.equals(pos);
		if (!bench && !BELL.equals(pos) && !cabinet || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
		var held=player.getMainHandItem();
		if (cabinet) {
			if (!held.is(PowersItems.ORANGE_CRYSTAL)) return false;
			if (player instanceof ServerPlayer p && p.isWithinBlockInteractionRange(pos,0))
				prompt(p,"Aim at the brass bell on top.");
			return true;
		}
		if (!held.isEmpty() && !held.is(Items.COBBLESTONE) && !held.is(PowersItems.ORANGE_CRYSTAL)) return false;
		// Claim these gestures on both sides before validating the site. A
		// denied visit must neither place the stone nor activate Orange.
		if (!(player instanceof ServerPlayer p) || !p.isWithinBlockInteractionRange(pos,0)
				|| !TemporalClocks.worldAdvances(p.level().getServer()) || !FerrymanGuard.present(p)
				|| !intact(p,bench) || !RealmTether.visible(p,pos) || !OrangeInquiry.allowed(p,pos)
				|| !permitted(p,p)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!TestingOverrides.unrestricted(p.getUUID()) && !log.contains(LastCrossing.OPENED)) {
			tell(p,guide(log));
		} else if (bench && held.isEmpty() && p.isShiftKeyDown() && board(p,pos)) {
			RosePassage.start(p,pos,RosePassage.Path.SHIP);
		} else if (log.contains(COMPLETE)) {
			if (bench) tell(p,FerryMending.RETURN);
			else if (held.is(PowersItems.ORANGE_CRYSTAL)) call(p,true);
			else prompt(p,"Hold Orange and tap the bedside bell to heal.");
		} else if (!log.contains(STONE_MEMORY)) {
			if (bench && held.isEmpty()) listen(p);
			else prompt(p,BENCH);
		} else if (!bench && held.is(Items.COBBLESTONE)) call(p,false);
		else prompt(p,"Tap the bedside bell with any cobblestone. You keep it.");
		return true;
	}

	static boolean board(ServerPlayer p,BlockPos pos) {
		if (!STONE.equals(pos) || !intact(p,true) || !permitted(p,p)) return false;
		var log=PlayerPowers.get(p).realmMemories();
		return TestingOverrides.unrestricted(p.getUUID()) || log.contains(COMPLETE) && log.contains(LastCrossing.OPENED);
	}

	private static void listen(ServerPlayer p) {
		if (!PlayerPowers.get(p).discoverRealmMemory(STONE_MEMORY)) return;
		var stone=Items.COBBLESTONE.getDefaultInstance();
		stone.set(DataComponents.CUSTOM_NAME,Component.literal("The Seventh Miner’s Stone"));
		p.setItemInHand(InteractionHand.MAIN_HAND,stone);
		PowersPackets.syncTo(p);
		tell(p,"Scratched into the bench · “All six of us knocked on the cage to go up. "
				+"Then a seventh knock came from my coat pocket.”\n"+VISIT+" "+SHARE);
	}

	private static boolean intact(ServerPlayer p,boolean bench) {
		var pos=bench?STONE:BELL;
		if (!LoadedChunks.contains(p.level(),pos)
				|| !p.level().getBlockState(pos).is(bench?Blocks.CHISELED_SANDSTONE:Blocks.BELL)) return false;
		if (bench) return marker(p,SEAT,Blocks.DARK_OAK_STAIRS);
		return inWard(p) && marker(p,CABINET,Blocks.STRIPPED_OAK_WOOD)
				&& marker(p,BELL.offset(2,-1,0),Blocks.BED.orange());
	}

	private static boolean marker(ServerPlayer p,BlockPos pos,Block block) {
		return LoadedChunks.contains(p.level(),pos) && p.level().getBlockState(pos).is(block)
				&& OrangeInquiry.siteAllowed(p,pos);
	}

	private static boolean inWard(ServerPlayer p) {
		var feet=p.blockPosition();
		int x=feet.getX()-BELL.getX(),z=feet.getZ()-BELL.getZ();
		return feet.getY()==BELL.getY()-1 && x>=-4 && x<=6 && z>=-6 && z<=2;
	}

	private static boolean permitted(ServerPlayer caller,ServerPlayer guest) {
		return FerrymanGuard.permitted(caller,caller.level(),guest) && FerrymanGuard.bodyAllowed(caller,guest);
	}

	private static void call(ServerPlayer p,boolean repeat) {
		var data=PlayerPowers.get(p);
		var orange=CrystalPowerRegistry.get(PowersItems.ORANGE_CRYSTAL);
		if (repeat && (orange==null || !TestingOverrides.cooldownsDisabled(p.getUUID())
				&& (p.getCooldowns().isOnCooldown(p.getMainHandItem()) || !ActivationCooldowns.isReady(p,orange)))) {
			prompt(p,"Let Orange rest.");
			return;
		}

		var guests=new ArrayList<ServerPlayer>();
		if (p.getHealth()<p.getMaxHealth()) guests.add(p);
		int limit=guests.size()+7;
		if (p.isShiftKeyDown()) for (var other:p.level().players()) {
			if (other==p || !inWard(other) || other.getHealth()>=other.getMaxHealth()
					|| !KingdomAnswers.acceptsRescue(p,other) || !FerrymanGuard.present(other)
					|| !permitted(p,other) || !RealmTether.visible(other,BELL)) continue;
			guests.add(other);
			if (guests.size()==limit) break;
		}
		if (repeat && guests.isEmpty()) {
			prompt(p,"No one needs help. Crouch together near the bell to share.");
			return;
		}
		var payment=repeat ? EnergyPaymentSnapshot.capture(p) : null;
		if (repeat && !data.spendEnergy(p,orange)) return;
		var state=p.level().getBlockState(BELL);
		if (!((BellBlock)Blocks.BELL).attemptToRing(p,p.level(),BELL,state.getValue(BellBlock.FACING))) {
			if (payment!=null) payment.restore(p);
			return;
		}
		if (!repeat) {
			if (!data.discoverRealmMemory(COMPLETE)) return;
			tell(p,"An echo from the empty bed · “I came up as a splinter of the crystal. "
					+"Each of the six takes a night to sit with me. Tonight it’s you.”\n"+AGAIN+"\n"+FerryMending.RETURN);
		}
		boolean healed=false;
		for (var guest:guests) {
			float before=guest.getHealth();
			guest.heal(4F);
			if (guest.getHealth()<=before) continue;
			healed=true;
			if (guest!=p) prompt(guest,"A friend rang the bedside bell. You feel steadier.");
		}
		// A mod can veto healing. In that case return the exact payment,
		// including energy drawn from carried reservoirs.
		if (repeat && healed) ActivationCooldowns.start(p,orange,REST);
		else if (payment!=null) payment.restore(p);
		PowersPackets.syncTo(p);
	}

	private static void tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(ColourKingdom.ORANGE.colour()));
	}

	private static void prompt(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(ColourKingdom.ORANGE.colour()),true);
	}
}
