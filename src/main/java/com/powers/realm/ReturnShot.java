package com.powers.realm;

import com.powers.network.PowersPackets;
import com.powers.player.PlayerPowers;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

import static com.powers.realm.worldgen.TakingHouse.HANDLE;
import static com.powers.realm.worldgen.TakingHouse.RETURN_LAMP;
import static com.powers.realm.worldgen.TakingHouse.TABLE;
import static com.powers.realm.worldgen.TakingHouse.TARGET;

/** The receiver answers its own archer. An arrow fired from outside cannot teach a bystander. */
public final class ReturnShot {
	public static final String KEY="scar_return_shot";
	public static final String LESSON="When the First Vessel steals your power, aim a bow at it. Hold the draw through release. "
			+"You get energy and three seconds of Resistance II. It keeps the spell.";
	public static final String DRAW="Stand on the lodestone. Face west. Shoot the red target on the ground beyond the doorway.";
	private static final String SWITCH="Facing out, pull the lever on your right until the lamp by the red glass lights.";
	private ReturnShot() {}

	static boolean use(Player who,BlockPos pos) {
		if (!TABLE.equals(pos) || !who.getMainHandItem().isEmpty() || who.isSpectator() || !who.isAlive()
				|| RealmAtlas.of(who.level())!=RealmAtlas.BETWEEN || !who.isWithinBlockInteractionRange(pos,0)
				|| !who.level().hasChunk(pos.getX()>>4,pos.getZ()>>4) || !who.level().getBlockState(pos).is(Blocks.LODESTONE)) return false;
		if (who instanceof ServerPlayer p && FerrymanGuard.present(p) && TideKeeper.ready(p,pos))
			tell(p,PlayerPowers.get(p).realmMemories().contains(KEY)?LESSON:powered(p)?DRAW:SWITCH+" "+DRAW);
		return true;
	}

	public static void struck(AbstractArrow arrow,BlockHitResult hit) {
		if (!TARGET.equals(hit.getBlockPos()) || hit.getDirection()!=Direction.UP
				|| !(arrow.getOwner() instanceof ServerPlayer p) || arrow.level()!=p.level()
				|| !p.blockPosition().equals(TABLE.above()) || RealmAtlas.of(p.level())!=RealmAtlas.BETWEEN
				|| !FerrymanGuard.present(p) || !TideKeeper.ready(p,TABLE)
				|| !p.level().getBlockState(TABLE).is(Blocks.LODESTONE)
				|| !p.level().getBlockState(TARGET).is(Blocks.TARGET)
				|| !OrangeInquiry.siteAllowed(p,TARGET) || !OrangeInquiry.siteAllowed(p,HANDLE)
				|| !OrangeInquiry.siteAllowed(p,RETURN_LAMP)) return;
		if (!powered(p)) {
			tell(p,SWITCH);
			return;
		}
		if (!PlayerPowers.get(p).discoverRealmMemory(KEY)) return;
		PowersPackets.syncTo(p);
		BeaconRescue.sound(p,p.position(),SoundEvents.BEACON_ACTIVATE,1.3F);
		tell(p,"The string hums against your fingers. The echo has come back. "+LESSON);
	}

	private static boolean powered(ServerPlayer p) {
		var level=p.level();
		if (!LoadedChunks.contains(level,HANDLE) || !LoadedChunks.contains(level,RETURN_LAMP)) return false;
		var lever=level.getBlockState(HANDLE);
		var lamp=level.getBlockState(RETURN_LAMP);
		if (!lever.is(Blocks.LEVER) || !lever.getValue(BlockStateProperties.POWERED)
				|| !lamp.is(Blocks.REDSTONE_LAMP) || !lamp.getValue(BlockStateProperties.LIT)) return false;
		for (int i=1;i<=4;i++) {
			var signal=level.getBlockState(HANDLE.east(i));
			if (!signal.is(Blocks.REDSTONE_WIRE) || signal.getValue(BlockStateProperties.POWER)==0) return false;
		}
		return true;
	}

	private static void tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Return Shot · "+text).withColor(0xFFBB83));
	}
}
