package com.powers.realm;

import com.powers.PowersItems;
import com.powers.fx.PowerFx;
import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.CrystalTreasury;
import com.powers.realm.worldgen.FerryStand;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;
import java.util.WeakHashMap;

import static com.powers.realm.worldgen.CrystalTreasury.DESK;

/** One visitor's inventory and memories, read on demand. No items or progress belong to the case. */
final class CrystalLedger {
	private static final Map<ServerPlayer,Integer> NEXT_READ=new WeakHashMap<>();

	private CrystalLedger() {}

	/** HarbourOrders supplies only the main-hand click. Claim it on the client as well to prevent a cast. */
	static boolean use(Player player,BlockPos pos) {
		boolean desk=DESK.equals(pos);
		boolean outside=!desk && pos.getY()==FerryStand.socket(ColourKingdom.GREEN).getY()
				&& pos.distSqr(FerryStand.socket(ColourKingdom.GREEN))<=64;
		if (!desk && !outside && (pos.getZ()!=DESK.getZ()+2 || Math.abs(pos.getX()-DESK.getX())>3)) return false;
		Level level=player.level();
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !loaded(level,pos)) return false;
		if (outside) {
			boolean mount=false;
			for (var k:ColourKingdom.ALL) if (pos.equals(FerryStand.socket(k))) {
				mount=FerryStand.intact(level,k);
				break;
			}
			if (!mount) return false;
		} else if (desk) {
			if (!level.getBlockState(pos).is(CrystalTreasury.COUNTER)) return false;
		} else {
			var k=ColourKingdom.ALL.get(DESK.getX()+3-pos.getX());
			if (!pos.equals(CrystalTreasury.socket(k)) || !level.getBlockState(pos).is(CrystalTreasury.lens(k))) return false;
		}
		var held=player.getMainHandItem();
		if (!held.isEmpty() && !held.is(PowersItems.RAINBOW_CRYSTAL)
				&& ColourKingdom.ALL.stream().noneMatch(k->held.is(KingdomAnswers.stone(k)))) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		int now=p.level().getServer().getTickCount();
		if (now<NEXT_READ.getOrDefault(p,0) || !outside && (!loaded(level,DESK)
				|| !level.getBlockState(DESK).is(CrystalTreasury.COUNTER)
				|| !level.getBlockState(DESK.below()).is(Blocks.GOLD_BLOCK)
				|| !OrangeInquiry.allowed(p,DESK)) || !desk && !OrangeInquiry.allowed(p,pos)
				|| !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		NEXT_READ.put(p,now+20);

		var log=PlayerPowers.get(p).realmMemories();
		var row=Component.empty();
		int carried=0,fares=0,stored=0;
		var chest=p.getEnderChestInventory();
		for (var k:ColourKingdom.ALL) {
			var stone=KingdomAnswers.stone(k);
			boolean present=carries(p,stone),safe=false;
			for (int slot=0;slot<chest.getContainerSize();slot++) if (chest.getItem(slot).is(stone)) {
				safe=true;
				stored++;
				break;
			}
			boolean gift=log.contains(ChamberGifts.key(k)),fare=log.contains(SevenFares.key(k));
			if (fare) fares++;
			if (present) {
				carried++;
				var lens=outside?FerryStand.socket(k):CrystalTreasury.socket(k);
				var face=outside?FerryStand.face(k):Direction.NORTH;
				if (outside?FerryStand.intact(level,k):loaded(level,lens) && level.getBlockState(lens).is(CrystalTreasury.lens(k))) {
					p.connection.send(new ClientboundLevelParticlesPacket(PowerFx.dust(k.colour(),.8F),true,false,
							lens.getX()+.5+face.getStepX()*.62,lens.getY()+.5,lens.getZ()+.5+face.getStepZ()*.62,.14F,.21F,.03F,0,10));
				}
			}
			String icon=present?(safe?"◆▣":"◆"):safe?"▣":gift?"◇":fare?"+":"–";
			row.append(k==ColourKingdom.RED || k==ColourKingdom.BLUE?"\n":"   ");
			row.append(Component.literal(icon+" "+k.colourName()).withColor(k.colour()));
		}
		var message=Component.literal("Crystal treasury · "+carried+"/7 carried · "+fares+"/7 fares · "+stored+"/7 stored")
				.withColor(0xFFDA82).append(row)
				.append(Component.literal("\n◆ carried   ▣ Ender chest   ◇ gift claimed   + fare only   – missing").withColor(0xCBC5AD));
		if (carries(p,PowersItems.RAINBOW_CRYSTAL)) message.append("\nYou also carry the fused Rainbow Crystal.");
		p.sendSystemMessage(message);
		return true;
	}

	private static boolean loaded(Level level,BlockPos pos) {
		return level.hasChunk(pos.getX()>>4,pos.getZ()>>4);
	}

	private static boolean carries(Player player,Item item) {
		return player.getOffhandItem().is(item) || player.getInventory().getNonEquipmentItems().stream().anyMatch(s->s.is(item));
	}
}
