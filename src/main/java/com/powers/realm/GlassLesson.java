package com.powers.realm;

import com.powers.entity.KingdomCitizen;
import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.power.state.GlobalTimeStopManager;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Three independent rubbings in Glass Wood. The rescued neighbours exist only in the reader's memory. */
public final class GlassLesson {
	static final BlockPos BELL=new BlockPos(788,92,-4579);
	static final BlockPos WEST=new BlockPos(780,85,-4591);
	static final BlockPos EAST=new BlockPos(788,85,-4591);
	private static final String REGISTER="bellwake_glass_bell", LOOM="bellwake_glass_west", MEALS="bellwake_glass_east";
	static final String SUPPER="bellwake_glass_supper";
	private static final String TITLE="Glass Wood · ";
	private static final String PATH="Follow the path north from 814, 80, -4541. Brush the bell at "+BELL.toShortString()+".";
	private static final String LESSON="Line the basin with gold or polished blackstone bricks. "
			+"One solid gold block protects up to three full glass blocks stacked directly above it from new Darkness growth. "
			+"The aura still reaches through. The glass cannot cure anyone.";

	private GlassLesson() {}

	public static boolean started(List<String> log) {
		return log.contains(REGISTER) || log.contains(LOOM) || log.contains(MEALS);
	}

	public static String guide(List<String> log) {
		return TITLE+(log.contains(REGISTER)?LESSON+" "+next(log):PATH);
	}

	private static String next(List<String> log) {
		if (!log.contains(REGISTER)) return PATH;
		if (!log.contains(LOOM)) return "Brush the chiseled black tile in the gold floor at "+WEST.toShortString()
				+(log.contains(MEALS)?".":" and its twin at "+EAST.toShortString()+".");
		if (!log.contains(MEALS)) return "Brush the eastern chiseled black tile at "+EAST.toShortString()+".";
		return "Both neighbours survived the crossing. "+(log.contains(SUPPER)
				? "Your apple went into their supper."
				: "Hold an apple in your main hand and offer it to any of the six residents on the avenue west of the tulip bridge.");
	}

	/** An ordinary exchange. Only the server knows the resident's saved address and the reader's journal. */
	public static boolean offer(Player player,KingdomCitizen neighbour,InteractionHand hand) {
		if (hand!=InteractionHand.MAIN_HAND || !player.getMainHandItem().is(Items.APPLE)
				|| neighbour.kingdom()!=ColourKingdom.ORANGE || !neighbour.isAlive() || !player.isAlive()
				|| player.isSpectator() || player.level()!=neighbour.level() || RealmAtlas.of(player.level())!=RealmAtlas.BETWEEN
				|| !player.isWithinEntityInteractionRange(neighbour.getBoundingBox(),0)) return false;
		if (!(player instanceof ServerPlayer visitor)) return true;
		var door=neighbour.hasHome()?KingdomPopulation.avenueDoor(neighbour.getHomePosition()):null;
		if (door==null || !visitor.hasLineOfSight(neighbour)) return false;
		if (GlobalTimeStopManager.rejectIfStopped(visitor)) return true;
		var data=PlayerPowers.get(visitor);
		var log=data.realmMemories();
		if (!log.contains(REGISTER) || !log.contains(LOOM) || !log.contains(MEALS))
			return tell(visitor,"Hold on to that. "+next(log));
		if (log.contains(SUPPER)) return tell(visitor,"You’ve already sent supper. Keep that apple for the road.");

		var apple=visitor.getMainHandItem();
		var flower=new ItemStack(Items.ORANGE_TULIP);
		if (apple.getCount()>1 && visitor.getInventory().getNonEquipmentItems().stream().noneMatch(stack ->
				stack.isEmpty() || ItemStack.isSameItemSameComponents(stack,flower) && stack.getCount()<stack.getMaxStackSize()))
			return tell(visitor,"Make room for an orange tulip first. Keep the apple for now.");
		if (!data.discoverRealmMemory(SUPPER)) return true;
		apple.shrink(1);
		visitor.getInventory().placeItemBackInInventory(flower,Prediction.SERVER_ONLY);
		var order=HarbourOrders.Job.FLOWERS;
		String use=log.contains(order.key())?"Keep this orange tulip. The fleet’s home now."
				:"This orange tulip counts toward the ten for the gazebo pot at "+order.pos.toShortString()+".";
		return tell(visitor,thanks(door)+" "+use);
	}

	private static String thanks(BlockPos door) {
		boolean north=door.getZ()==-4526;
		return switch (door.getX()) {
			case 894 -> north?"Weaver · I’ll wrap it in clean linen this time."
					:"Citrus grower · You remembered the straw basket. I’ll pack it myself.";
			case 860 -> north?"Clockmaker · Supper’s at six. I’ll set the chimes."
					:"Apothecary · They can eat solid food again. I’ll cut it thin.";
			default -> north?"Painter · I’ll paint a red apple over that black sun."
					:"Baker · One apple and the last of my flour. Two little pies.";
		};
	}

	private static boolean tell(ServerPlayer reader,String line) {
		reader.sendSystemMessage(Component.literal(line).withColor(0xFFC46B));
		return true;
	}

	static boolean use(Player player,BlockPos pos) {
		boolean bell=BELL.equals(pos),west=WEST.equals(pos);
		if (!bell && !west && !EAST.equals(pos)) return false;
		var level=player.level();
		if (!player.getMainHandItem().is(Items.BRUSH) || !player.isAlive() || player.isSpectator()
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !player.isWithinBlockInteractionRange(pos,0)
				|| !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| !level.getBlockState(pos).is(bell?Blocks.BELL:Blocks.CHISELED_POLISHED_BLACKSTONE)) return false;
		if (!(player instanceof ServerPlayer reader) || !OrangeInquiry.allowed(reader,pos)) return true;
		var data=PlayerPowers.get(reader);
		if (!data.discoverRealmMemory(bell?REGISTER:west?LOOM:MEALS)) return true;

		String entry;
		if (bell) {
			var at=Vec3.atCenterOf(pos);
			reader.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BELL_BLOCK),
					SoundSource.BLOCKS,at.x,at.y,at.z,.42F,.86F,reader.getRandom().nextLong()));
			entry="Night register · Two neighbours brought in from Coppercross. Keep the second bed warm.\n"+LESSON;
		} else {
			trace(reader,pos,west);
			entry=west?"West tile · A snapped loom thread runs under the sill. I pulled it twice each morning so she knew I was awake."
					:"East tile · Two scratches for each supper. When his hands shook too much to pull the thread, I tapped back with my spoon.";
		}
		var log=data.realmMemories();
		String message=TITLE+entry+"\n"+next(log);
		if (log.contains(REGISTER) && log.contains(LOOM) && log.contains(MEALS)) {
			int before=data.energy();
			if (data.regenerateEnergy(40)) {
				PowersPackets.syncTo(reader);
				message+=" Recovered "+(data.energy()-before)+" energy.";
			}
		}
		reader.sendSystemMessage(Component.literal(message).withColor(0xFFC46B));
		return true;
	}

	// Two curls climb from the heels to the shoulders, then fade. The witnesses face one another.
	private static void trace(ServerPlayer reader,BlockPos tile,boolean west) {
		var base=Vec3.atBottomCenterOf(tile.above());
		for (int side:new int[]{-1,1}) {
			var shoulder=base.add(west?.12:-.12,1.4,.26*side);
			var light=new TrailParticleOption(shoulder,west?0xFFC46B:0xFFE6AD,34);
			reader.connection.send(new ClientboundLevelParticlesPacket(light,true,false,
					base.x,base.y+.07,base.z+.16*side,.06F,.035F,.035F,0,7));
		}
	}
}
