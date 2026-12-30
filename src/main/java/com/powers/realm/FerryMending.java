package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.testing.TestingOverrides;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.powers.realm.worldgen.PineCatacombs.SEAL;

/** The ship carries one light for each passenger. One repair changes the room for everybody. */
public final class FerryMending {
	static final BlockPos PANE=SEAL.offset(0,2,-10);
	static final String MENDED="seventh_ship_light";
	static final String RETURN="Crouch and touch the garden’s carved stone empty-handed to go back to the ferry. Bring the cobble.";
	static final String HOW="Find the ship on the north wall. Tap the cracked brick or orange window beneath the mast with cobblestone.";
	private static final String AFTER="A seventh light. I can see the water again. Tell the six that I’m ready to go home.";

	private FerryMending() {}

	public static String guide(List<String> log,boolean aboard) {
		if (!log.contains(CopperWardVisit.COMPLETE)) return CopperWardVisit.guide(log);
		if (log.contains(MENDED)) return "Seven windows lit. He’s home. The copper tile in the middle goes to Coppercross.";
		return aboard ? HOW : RETURN;
	}

	static boolean use(Player who,BlockPos pos) {
		if (!PANE.equals(pos) || who.isSpectator() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN) return false;
		boolean hasStone=who.getMainHandItem().is(Items.COBBLESTONE);
		if (!hasStone && !who.getMainHandItem().isEmpty()) return false;
		if (!(who instanceof ServerPlayer p) || !p.isWithinBlockInteractionRange(pos,0)
				|| !LoadedChunks.contains(p.level(),pos) || !LoadedChunks.contains(p.level(),pos.north())
				|| !FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		var level=p.level();
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!TestingOverrides.unrestricted(p.getUUID()) && (!log.contains(CopperWardVisit.COMPLETE) || !log.contains(LastCrossing.OPENED))) {
			RosePassage.hint(p,"Someone in the Coppercross ward is still waiting for that light.");
			return true;
		}
		if (!hasStone) {
			RosePassage.hint(p,HOW);
			return true;
		}
		if (!level.getBlockState(pos.north()).is(Blocks.OCHRE_FROGLIGHT)
				|| !level.getBlockState(pos.above()).is(Blocks.STRIPPED_DARK_OAK_WOOD)
				|| !OrangeInquiry.siteAllowed(p,pos.north()) || !OrangeInquiry.siteAllowed(p,pos.above())) return true;
		var glass=Blocks.STAINED_GLASS.orange();
		if (!level.getBlockState(pos).is(glass)) {
			if (!PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.TERRAIN,level,pos,p.getUUID(),null))
					|| !level.getBlockState(pos).is(Blocks.CRACKED_STONE_BRICKS)
					|| !level.setBlockAndUpdate(pos,glass.defaultBlockState()) || !level.getBlockState(pos).is(glass)) return true;
		}
		if (data.discoverRealmMemory(MENDED)) {
			PowersPackets.syncTo(p);
			BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.AMETHYST_BLOCK_CHIME,.72F);
			p.sendSystemMessage(Component.literal("A voice behind the ship · “"+AFTER+"”\nTouch the copper tile to return to Coppercross.").withColor(0xF8C372));
		} else RosePassage.hint(p,"Seven lights on the water. The ferryman has gone.");
		return true;
	}
}
