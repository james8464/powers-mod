package com.powers.realm;

import com.powers.PowerStatusEffects;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The brass tally and the recovered testimony belong to the reader.
 * The shooting range is ordinary redstone shared with everybody in the room. */
public final class Lockup {
	static final BlockPos MAP=new BlockPos(836,86,-3136);
	static final BlockPos WEST=new BlockPos(839,75,-3144), EAST=new BlockPos(847,75,-3144);
	static final BlockPos DESK=new BlockPos(836,75,-3139), TARGET=new BlockPos(853,76,-3139);
	private static final BlockPos CELL=new BlockPos(832,74,-3139);
	static final String FIRST="sunspire_west_cut", SECOND="sunspire_east_cut", READY="sunspire_heard",
			FREED="sunspire_middle_switch", HOME="sunspire_roll_call";
	private static final String ENTRY="At Yellow’s west turn (834, 78, −3064), follow the gravel north. "
			+"Down the stairs between the fletcher and mess at 840, 85, −3125. Bring a brush.";
	private static final String SHOT="Stand with your back to the lectern. From X 837–839, Z −3139, shoot an arrow east into the middle target between the lamps.";
	private static final String RETURN="Take the stairs by the lodestone. Use the camp map at "+MAP.toShortString()+" with an empty hand.";

	private Lockup() {}

	public static String guide(List<String> log) {
		if (log.contains(HOME)) return "Two names restored. The camp knows what happened under its own watch.";
		if (log.contains(FREED)) return RETURN;
		if (log.contains(READY)) return SHOT;
		boolean left=log.contains(FIRST),right=log.contains(SECOND);
		if (left && right) return "Read the lectern at "+DESK.toShortString()+" with an empty hand.";
		if (left || right) return "Brush the other copper plate at "+(left?EAST:WEST).toShortString()+".";
		return ENTRY+" Brush both copper plates on the north side, X 839 and 847, Y 75, Z −3144.";
	}

	static boolean use(Player player,BlockPos pos) {
		boolean map=MAP.equals(pos),desk=DESK.equals(pos),west=WEST.equals(pos);
		if (!map && !desk && !west && !EAST.equals(pos)) return false;
		var main=player.getMainHandItem();
		if (!(map || desk ? main.isEmpty() : main.is(Items.BRUSH))) return false;
		var level=player.level();
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !present(level,pos)
				|| !level.getBlockState(pos).is(map?Blocks.CARTOGRAPHY_TABLE:desk?Blocks.LECTERN:Blocks.CUT_COPPER.waxed().exposed())) return false;
		if (!(player instanceof ServerPlayer p) || !allowed(p,pos)) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (log.contains(HOME)) return tell(p,guide(log));
		if (map) {
			if (log.contains(FREED) && data.discoverRealmMemory(HOME)) {
				p.addEffect(PowerStatusEffects.hidden(MobEffects.SPEED,2400,0,true,true));
				return tell(p,"The sentry crosses out ‘deserted’ and writes two names back on the night watch. Speed I for two minutes.");
			}
			return tell(p,"Two empty bedrolls. Both soldiers left their boots.\n"+guide(log));
		}
		if (log.contains(FREED) || log.contains(READY)) return tell(p,guide(log));
		if (!desk) {
			if (!data.discoverRealmMemory(west?FIRST:SECOND)) return tell(p,guide(log));
			return tell(p,(west?"First cut · They told us the black rot stopped at the yellow banners."
					:"Second cut · We were in uniform when the captain locked us in. He’d already hidden the marks under his gloves.")
					+"\n"+guide(data.realmMemories()));
		}
		if (!log.contains(FIRST) || !log.contains(SECOND)) return tell(p,guide(log));
		if (!intact(level)) return tell(p,"The prison mechanism is damaged.");
		if (data.discoverRealmMemory(READY)) {
			for (var stack:List.of(new ItemStack(Items.STICK,4),new ItemStack(Items.STRING,3),
					new ItemStack(Items.FLINT),new ItemStack(Items.FEATHER)))
				p.getInventory().placeItemBackInInventory(stack,Prediction.SERVER_ONLY);
			echo(p,CELL.above(),DESK,0xFFC74E);
			return tell(p,"A hand pushes a bundle through the bars. Enough for a bow and four arrows. Use the crafting table beside the lectern.\n"+SHOT);
		}
		return true;
	}

	/** Called after vanilla processes the impact. No polling or shared 'last archer' state. */
	public static void struck(AbstractArrow arrow,BlockHitResult hit) {
		if (!TARGET.equals(hit.getBlockPos()) || hit.getDirection()!=Direction.WEST
				|| !(arrow.getOwner() instanceof ServerPlayer p) || p.level()!=arrow.level()
				|| !p.isAlive() || p.isSpectator() || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN) return;
		BlockPos feet=p.blockPosition();
		if (feet.getY()!=75 || feet.getX()<837 || feet.getX()>839 || Math.abs(feet.getZ()+3139)>1) return;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!log.contains(READY) || log.contains(FREED) || !intact(p.level())
				|| !allowed(p,TARGET) || !OrangeInquiry.allowed(p,CELL)) return;
		if (!data.discoverRealmMemory(FREED)) return;
		echo(p,CELL.above(),DESK.east(2),0xFFC74E);
		echo(p,DESK.east(2),new BlockPos(851,75,-3127),0xFFEC96);
		tell(p,"Two sets of footsteps, running. A voice behind you whispers ‘Count us in this time.’\n"+RETURN);
	}

	private static boolean present(Level level,BlockPos pos) {
		return level.hasChunk(pos.getX()>>4,pos.getZ()>>4);
	}

	private static boolean intact(Level level) {
		return present(level,CELL) && present(level,TARGET) && level.getBlockState(TARGET).is(Blocks.TARGET)
				&& level.getBlockState(CELL).is(Blocks.CHISELED_POLISHED_BLACKSTONE)
				&& level.getBlockState(DESK).is(Blocks.LECTERN);
	}

	private static boolean allowed(ServerPlayer p,BlockPos pos) {
		return OrangeInquiry.allowed(p,pos) && PowerProtection.mayRitual(p,p.level(),p.blockPosition());
	}

	private static void echo(ServerPlayer p,BlockPos pos,BlockPos goal,int colour) {
		var at=Vec3.atCenterOf(pos);
		p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(Vec3.atCenterOf(goal),colour,24),
				false,false,at.x,at.y+.6,at.z,.14F,.38F,.14F,0,7));
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.IRON_DOOR_OPEN),
				SoundSource.BLOCKS,at.x,at.y,at.z,.6F,1.1F,p.getRandom().nextLong()));
	}

	private static boolean tell(ServerPlayer p,String message) {
		p.sendSystemMessage(Component.literal("Roll Call · "+message).withColor(ColourKingdom.YELLOW.colour()));
		return true;
	}
}
