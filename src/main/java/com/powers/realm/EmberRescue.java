package com.powers.realm;

import com.powers.PowersItems;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.FurnaceLibrary;
import com.powers.realm.worldgen.FurnaceReach;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.powers.realm.worldgen.FurnaceLibrary.ORANGE;
import static com.powers.realm.worldgen.FurnaceLibrary.RELEASE;
import static com.powers.realm.worldgen.FurnaceReach.LANDING;
import static com.powers.realm.worldgen.FurnaceReach.SURVEY;

/** The machine stole a voice from Orange. The red switch reverses the theft once for each witness. */
public final class EmberRescue {
	static final String HEARD="furnace_warning", LINK="furnace_answer", FREE="furnace_voice";

	private EmberRescue() {}

	public static boolean extended(ServerPlayer player) {
		return TestingOverrides.unrestricted(player.getUUID()) || PlayerPowers.get(player).realmMemories().contains(FREE);
	}

	public static String guide(List<String> log,boolean here,boolean out) {
		if (out && here) return "Down the east stair behind the stacks. Cross the lava bridge south. Touch the lodestone at -3200, 65, 1018 empty-handed.";
		if (log.contains(FREE)) return "Orange took the thunder out of your step. Put Red in your offhand. Teleport yourself up to 48 blocks in this realm.";
		if (!here) return "Take Red at Ember Lodge. Crouch and touch the pedestal at -81, 58, -4560 empty-handed. Bring Orange.";
		if (!log.contains(HEARD)) return "Listen to the black button on your left before the lava bridge, at -3203, 66, 968.";
		if (!log.contains(LINK)) return "Across the lava. Past the pool. Take the stair behind the east bookcase, then use your Orange Crystal on the west glass at -3219, 95, 850.";
		return "Keep Orange in your offhand. Empty your main hand. Throw the switch at -3200, 93, 855. Let the voice go.";
	}

	static boolean crypt(ServerPlayer player,BlockPos pos) {
		var red=ChamberGifts.RED;
		return (red.equals(pos) || red.above().equals(pos))
				&& (TestingOverrides.unrestricted(player.getUUID()) || PlayerPowers.get(player).realmMemories().contains(ChamberGifts.key(ColourKingdom.RED)))
				&& intact(player,red,Blocks.LODESTONE) && intact(player,red.above(),Blocks.STAINED_GLASS.red());
	}

	private static boolean intact(ServerPlayer p,BlockPos pos,Block block) {
		return LoadedChunks.contains(p.level(),pos) && p.level().getBlockState(pos).is(block)
				&& OrangeInquiry.siteAllowed(p,pos);
	}

	static boolean use(Player player,BlockPos pos) {
		boolean gate=player.isShiftKeyDown() && (pos.equals(ChamberGifts.RED) || pos.equals(ChamberGifts.RED.above()));
		boolean socket=pos.equals(ORANGE) || pos.equals(ORANGE.below()), lever=pos.equals(RELEASE), button=pos.equals(SURVEY);
		if (!gate && !button && !lever && !socket && !pos.equals(LANDING)) {
			if (Math.abs(pos.getX()-ORANGE.getX())>1 || Math.abs(pos.getZ()-ORANGE.getZ())>2
					|| Math.abs(pos.getY()-ORANGE.getY())>2 || !player.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL)
					|| player.isSpectator() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
			if (player instanceof ServerPlayer p) RosePassage.hint(p,"Aim at the orange glass or the square of carved quartz beneath it.");
			return true;
		}
		if (player.isSpectator()
				|| RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN) return false;
		boolean empty=player.getMainHandItem().isEmpty();
		if (!socket && !empty) {
			if (!lever) return false;
			if (player instanceof ServerPlayer p) RosePassage.hint(p,"Swap Orange to your offhand. Throw the lever with an empty hand.");
			return true;
		}
		if (!(player instanceof ServerPlayer p) || !p.isAlive() || !p.isWithinBlockInteractionRange(pos,0)
				|| !LoadedChunks.contains(p.level(),pos)) return true;
		var data=PlayerPowers.get(p);
		boolean testing=TestingOverrides.unrestricted(p.getUUID());
		var log=data.realmMemories();
		if (gate || pos.equals(LANDING)) {
			if (gate && !testing && !log.contains(ChamberGifts.key(ColourKingdom.RED))) {
				tell(p,"Stand up to take Red first. "+ChamberGifts.guide(ColourKingdom.RED,p));
			} else RosePassage.start(p,pos,gate ? RosePassage.Path.FURNACE : RosePassage.Path.CRYPT);
			return true;
		}
		if (!TideKeeper.ready(p,pos) || !RealmTether.capture(p).matches(p)
				|| !OrangeInquiry.siteAllowed(p,p.blockPosition())) return true;
		if (log.contains(FREE)) {
			tell(p,guide(log,true,false));
			return true;
		}
		var state=p.level().getBlockState(pos);
		if (button) {
			if (!state.is(Blocks.POLISHED_BLACKSTONE_BUTTON) || !intact(p,pos.west(),Blocks.CHISELED_COPPER.waxed().exposed())) return true;
			if (!state.getValue(ButtonBlock.POWERED)) ((ButtonBlock)state.getBlock()).press(state,p.level(),pos,p);
			if (data.discoverRealmMemory(HEARD)) tell(p,"A voice behind the wall whispers, “I can see the pool through the floor. They took my name.”");
			BeaconRescue.sound(p,p.position(),SoundEvents.SOUL_ESCAPE.value(),.66F);
		} else if (socket) {
			if (!testing && !log.contains(HEARD)) {
				tell(p,guide(log,true,false));
				return true;
			}
			if (!intact(p,ORANGE,Blocks.STAINED_GLASS.orange()) || !intact(p,ORANGE.below(),Blocks.CHISELED_QUARTZ_BLOCK)) return true;
			if (!testing && !p.getMainHandItem().is(PowersItems.ORANGE_CRYSTAL)) {
				tell(p,"An empty setting. Hold the Orange Crystal against the glass.");
				return true;
			}
			if (data.discoverRealmMemory(LINK)) tell(p,"Your crystal answers. The cold glass beats like a second heart.");
			BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.AMETHYST_BLOCK_CHIME,.86F);
		} else {
			if (!testing && (!log.contains(LINK) || !p.getOffhandItem().is(PowersItems.ORANGE_CRYSTAL))) {
				tell(p,guide(log,true,false));
				return true;
			}
			if (!state.is(Blocks.LEVER) || !intact(p,RELEASE.north(),Blocks.IRON_BLOCK)
					|| !intact(p,FurnaceLibrary.SEAL,Blocks.STAINED_GLASS.orange())
					|| !intact(p,FurnaceLibrary.SEAL.below(),Blocks.LODESTONE)
					|| !intact(p,ORANGE,Blocks.STAINED_GLASS.orange())) {
				tell(p,"The circuit between the glass and the lever is broken.");
				return true;
			}
			if (!data.discoverRealmMemory(FREE)) return true;
			if (!state.getValue(LeverBlock.POWERED)) ((LeverBlock)state.getBlock()).pull(state,p.level(),pos,p);
			LightBenchRite.trail(p,Vec3.atCenterOf(FurnaceLibrary.SEAL).add(0,0,.6),p.getEyePosition().add(0,-.5,0),0xFFAD4D,16);
			BeaconRescue.sound(p,p.position(),SoundEvents.ALLAY_ITEM_GIVEN,1.16F);
			tell(p,"“I thought I’d forgotten how to get home.” The second heartbeat fades.");
		}
		PowersPackets.syncTo(p);
		tell(p,guide(data.realmMemories(),true,false));
		return true;
	}

	private static void tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal(line).withColor(0xFFBD74));
	}
}
