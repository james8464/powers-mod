package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.LibraryVault;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The maker's marginalia only catch the light from one side. */
public final class VaultIndex {
	static final String KEY="bellwake_gold_sill";
	static final String DOWN="Through the oak door under the central stair, descend at 9, 95, -3325. Pull the lever left of the iron doors.";
	private static final String LIGHT="Hold a torch in your off hand and touch the black carving at 23, 85, -3334 with your empty main hand.";
	private static final String PROOF="Set the glass on solid gold. The first three blocks above it resist the spread of Darkness. Seal the corners. Its aura still passes through.";

	private static final String SCAR="To see the ruined Hub, crouch and touch the carving again. Keep the torch in your off hand and your main hand empty.";

	private VaultIndex() {}

	public static String guide(List<String> log,boolean below) {
		if (log.contains(KEY)) return PROOF+" "+SCAR;
		return below?LIGHT:DOWN+" "+LIGHT;
	}

	static boolean use(Player who,BlockPos pos) {
		if (!LibraryVault.MARKER.equals(pos) || !who.getMainHandItem().isEmpty() || who.isSpectator()
				|| !who.isAlive() || RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN
				|| !who.isWithinBlockInteractionRange(pos,0) || !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !who.level().getBlockState(pos).is(Blocks.CHISELED_DEEPSLATE)) return false;
		if (!(who instanceof ServerPlayer p)) return true;
		if (!FerrymanGuard.present(p) || !TideKeeper.ready(p,pos)) return true;
		if (ScarPassage.invoked(p)) {
			RosePassage.start(p,pos,RosePassage.Path.FALLEN_COURT);
			return true;
		}
		var powers=PlayerPowers.get(p);
		if (!powers.realmMemories().contains(KEY)) {
			if (!p.getOffhandItem().is(Items.TORCH)) {
				line(p,"Scratches, too fine to read. "+LIGHT);
				return true;
			}
			if (powers.discoverRealmMemory(KEY)) {
				PowersPackets.syncTo(p);
				BeaconRescue.sound(p,Vec3.atCenterOf(pos),SoundEvents.BOOK_PAGE_TURN.value(),.8F);
				line(p,"The glazier’s tally · Three panes held. My brother slept against the fourth. By dawn his shadow stood up without him.");
			}
		}
		line(p,PROOF+" "+SCAR);
		return true;
	}

	private static void line(ServerPlayer p,String message) {
		p.sendSystemMessage(Component.literal("The gold sill · ").withColor(0xEDBE66)
				.append(Component.literal(message).withColor(0xF6EEDA)));
	}
}
