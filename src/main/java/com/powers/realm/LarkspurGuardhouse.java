package com.powers.realm;

import com.powers.fx.PowerFx;
import com.powers.power.state.MagicShieldManager;
import com.powers.protection.PowerProtection;
import com.powers.protection.PowerProtectionAdapters;
import com.powers.protection.ProtectionAction;
import com.powers.protection.ProtectionQuery;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The actual switches and their lamps are the circuit, shared by every visitor. */
public final class LarkspurGuardhouse {
	private LarkspurGuardhouse() {}

	static final BlockPos STONE=new BlockPos(922,100,-3547);
	private static final BlockPos[] SWITCHES={
			new BlockPos(925,100,-3545),new BlockPos(929,100,-3545),new BlockPos(933,100,-3545)
	};
	private static final String PRICE="Use one gold ingot on the west lodestone to mend up to 12 points of your forcefield.";

	/** Main-hand callback. Leave compasses and ordinary placement to vanilla. */
	public static boolean use(Player player,BlockPos pos) {
		boolean stone=STONE.equals(pos);
		if (!stone && !SWITCHES[0].equals(pos) && !SWITCHES[1].equals(pos) && !SWITCHES[2].equals(pos)) return false;
		var level=player.level();
		var held=player.getMainHandItem();
		if (!player.isAlive() || player.isSpectator() || !player.isWithinBlockInteractionRange(pos,0)
				|| RealmAtlas.of(level)!=RealmAtlas.BETWEEN || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		if (stone) {
			if (!level.getBlockState(pos).is(Blocks.LODESTONE) || !held.isEmpty() && !held.is(Items.GOLD_INGOT)) return false;
		} else if (!switchAt(level,pos) || player.isSecondaryUseActive()
				&& (!held.isEmpty() || !player.getOffhandItem().isEmpty())) return false;
		if (!(player instanceof ServerPlayer visitor) || !OrangeInquiry.allowed(visitor,pos)) return true;
		if (!stone) {
			var server=visitor.level();
			if (!canSwitch(visitor,pos) || !canSwitch(visitor,pos.south().above())) return true;
			// Use the lever itself, so neighbouring redstone, listeners and the click stay vanilla.
			var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.NORTH,pos,false);
			server.getBlockState(pos).useWithoutItem(server,visitor,hit);
			if (server.getBlockState(pos).is(Blocks.LEVER)
					&& server.getBlockState(pos).getValue(BlockStateProperties.POWERED)) flare(server,pos);
		}
		int lit=0;
		for (var lever:SWITCHES) {
			var server=visitor.level();
			if (!LoadedChunks.contains(server,lever) || !switchAt(server,lever))
				return tell(visitor,"A cell is disconnected. Check the gold cores, levers and lamps.");
			if (stone && (!PowerProtection.mayRitual(visitor,server,lever)
					|| PowerProtection.isSafeZone(server,Vec3.atCenterOf(lever)))) return true;
			if (lit(server,lever)) lit++;
		}
		if (lit<3) return tell(visitor,lit+"/3 cells lit. Switch on all three banks along the south wall.");
		if (!stone || held.isEmpty()) return tell(visitor,"The dome is up. It buys the east guns six seconds. "+PRICE);

		var shields=MagicShieldManager.global();
		var id=visitor.getUUID();
		long tick=visitor.level().getServer().getTickCount();
		var ward=shields.snapshot(id,tick).orElse(null);
		if (ward==null) return tell(visitor,"Raise a forcefield first. Keep the gold.");
		float restored=shields.mend(id,tick,ward.dark(),12);
		if (restored<=0) return tell(visitor,"Your forcefield is intact. Keep the gold.");
		held.shrink(1);
		for (var lever:SWITCHES) flare(visitor.level(),lever);
		PowerFx.sound(visitor.level(),Vec3.atCenterOf(pos),SoundEvents.BEACON_POWER_SELECT,.62F,1.18F);
		return tell(visitor,"Forcefield mended to "+Math.round(100*(ward.integrity()+restored)/ward.maximum())+"%. Its lifetime is unchanged.");
	}

	public static boolean powered(Level level) {
		return liveCells(level)==SWITCHES.length;
	}

	/** Hide even the broken arc until the whole circuit is present and loaded. */
	public static int liveCells(Level level) {
		int count=0;
		for (var lever:SWITCHES) {
			if (!level.hasChunk(lever.getX()>>4,lever.getZ()>>4) || !switchAt(level,lever)) return 0;
			if (lit(level,lever)) count++;
		}
		return count;
	}

	// A redstone lamp glows briefly after its lever has been shut off.
	private static boolean lit(Level level,BlockPos lever) {
		return level.getBlockState(lever).getValue(BlockStateProperties.POWERED)
				&& level.getBlockState(lever.south().above()).getValue(BlockStateProperties.LIT);
	}

	private static boolean switchAt(Level level,BlockPos pos) {
		var lever=level.getBlockState(pos);
		return lever.is(Blocks.LEVER) && lever.getValue(BlockStateProperties.ATTACH_FACE)==AttachFace.WALL
				&& lever.getValue(BlockStateProperties.HORIZONTAL_FACING)==Direction.NORTH
				&& level.getBlockState(pos.south()).is(Blocks.GOLD_BLOCK)
				&& level.getBlockState(pos.south().above()).is(Blocks.REDSTONE_LAMP);
	}

	private static boolean canSwitch(ServerPlayer player,BlockPos pos) {
		var level=player.level();
		return level.getWorldBorder().isWithinBounds(pos) && !PowerProtection.isSafeZone(level,Vec3.atCenterOf(pos))
				&& PowerProtectionAdapters.allows(new ProtectionQuery(ProtectionAction.TERRAIN,level,pos,player.getUUID(),null));
	}

	private static void flare(ServerLevel level,BlockPos pos) {
		PowerFx.burst(level,Vec3.atCenterOf(pos.above()),ParticleTypes.FLAME,10,.18,.025);
	}

	private static boolean tell(ServerPlayer player,String text) {
		player.sendSystemMessage(Component.literal("Larkspur · "+text).withColor(0xFFDA73));
		return true;
	}
}
