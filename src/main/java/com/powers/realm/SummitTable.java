package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Two people remember a different end to the same dinner. Each chair lets the visitor ask one question. */
public final class SummitTable {
	static final BlockPos FLOWER=new BlockPos(8,170,2208), STONE=new BlockPos(6,161,2217);
	static final String WEST="bellwake_summit_host", EAST="bellwake_summit_guest";
	public static final String BEARING="bellwake_summit_bearing";
	private static final String INVITE="Each white bench is a chair. Stand on one and touch the white flower with an empty hand.";
	private static final String BELOW="Take the stairs in the east room. Touch the lodestone below the plumb by the south window.";
	private static final String LEDGE="Back upstairs, touch the dark oak step at the balcony rail with an empty hand. Wait for the chime, then walk south over the step.";
	private static final String HOST="“Did the crystals leave you?”\n"
			+"“One by one. Blue stayed a winter longer. I kept an extra place laid until the ice took the stairs.”";
	private static final String GUEST="“Who should carry Blue now?”\n"
			+"“I thought it would be the strongest of us. Then I saw you go back for someone who couldn’t walk.”";

	private SummitTable() {}

	public static boolean knows(ServerPlayer p) {
		return PlayerPowers.get(p).realmMemories().contains(BEARING);
	}

	public static String guide(List<String> log) {
		if (log.contains(BEARING)) return LEDGE;
		boolean west=log.contains(WEST),east=log.contains(EAST);
		if (west && east) return BELOW;
		if (!west && !east) return INVITE;
		return "Touch the flower again from the "+(west?"east":"west")+" bench, across the table.";
	}

	static boolean use(Player player,BlockPos pos) {
		boolean table=FLOWER.equals(pos);
		if (!table && !STONE.equals(pos)) return false;
		var level=player.level();
		if (!player.getMainHandItem().isEmpty() || !player.isAlive() || player.isSpectator()
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(table?Blocks.POTTED_WHITE_TULIP:Blocks.LODESTONE)) return false;
		// A prediction on both sides also keeps the only flower in its pot for the next guest.
		if (!(player instanceof ServerPlayer p) || !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!table) {
			if (!log.contains(WEST) || !log.contains(EAST)) return tell(p,guide(log));
			if (!level.getBlockState(pos.below()).isSolidRender()) return true;
			if (data.discoverRealmMemory(BEARING)) sound(p,STONE,1.22f);
			return tell(p,"The last bearing · A line scratched in the glass points out to sea.\n"+LEDGE);
		}
		var seat=seat(player.position());
		if (seat==null) return tell(p,guide(log));
		if (!LoadedChunks.contains(p.level(),seat) || !OrangeInquiry.siteAllowed(p,seat)
				|| !level.getBlockState(pos.below()).is(Blocks.SMOOTH_QUARTZ)) return true;
		var state=level.getBlockState(seat);
		boolean west=seat.getX()<FLOWER.getX();
		if (!state.is(Blocks.SMOOTH_QUARTZ_STAIRS) || state.getValue(StairBlock.FACING)!=(west?Direction.WEST:Direction.EAST))
			return true;
		if (data.discoverRealmMemory(west?WEST:EAST))
			sound(p,new BlockPos(west?11:5,169,2208),west?.74f:1.06f);
		return tell(p,(west?HOST:GUEST)+"\n"+guide(data.realmMemories()));
	}

	static BlockPos seat(Vec3 feet) {
		int x=(int)Math.floor(feet.x),z=(int)Math.floor(feet.z);
		if (Math.abs(x-FLOWER.getX())!=3 || Math.abs(z-FLOWER.getZ())>2 || feet.y<169.49 || feet.y>170.01)
			return null;
		return new BlockPos(x,169,z);
	}

	private static void sound(ServerPlayer p,BlockPos pos,float pitch) {
		var sound=pos.equals(STONE)?SoundEvents.AMETHYST_BLOCK_CHIME:SoundEvents.BOOK_PAGE_TURN.value();
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.BLOCKS,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,.85f,pitch,p.getRandom().nextLong()));
	}

	private static boolean tell(ServerPlayer p,String words) {
		p.sendSystemMessage(Component.literal(words).withColor(0x99DAF1));
		return true;
	}
}
