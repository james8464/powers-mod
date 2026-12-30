package com.powers.realm;

import com.powers.player.PlayerPowers;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.LensVault;
import com.powers.realm.worldgen.RealmAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.LensVault.DESK;

/** The instrument maker's seven images. No dropped item or inventory transaction exists on the server. */
public final class LensLesson {
	public static final String COMPLETE="bellwake_lens_proof";
	private static final Map<ServerPlayer,LensLesson> ACTIVE=new IdentityHashMap<>();
	private static final String RULE="Seven images. One has a fuse. Brush the wool under the stone that answers twice.";
	private final int[] images=new int[ColourKingdom.ALL.size()];
	private final ColourKingdom copy;
	private int age;

	private LensLesson(ColourKingdom copy) { this.copy=copy; }

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "Below the Hub stands at 15, 54, -3108. "+(log.contains(CinderCountermand.COMPLETE)
				? "You found the second beat in the false Orange. I’d hide the real stones behind the west shelves at -2, 55, -3110."
				: "You know how to slow the fuse. You have 45 seconds in the Court of Cinders. Store originals behind the west shelves at -2, 55, -3110.");
		return "At the Hub, go round the wool stands to the stair at 14, 65, -3095. Bring a brush. Touch the copper cross at "
				+DESK.toShortString()+" with an empty main hand. "+RULE;
	}

	static int seconds(List<String> log) { return log.contains(COMPLETE)?45:35; }

	/** HarbourOrders handles main-hand use on both sides. */
	static boolean use(Player player,BlockPos pos) {
		boolean desk=LensVault.key(pos);
		ColourKingdom mount=null;
		if (desk) {
			if (!player.getMainHandItem().isEmpty()) return false;
		} else {
			if (pos.getZ()!=DESK.getZ()-4 || pos.getY()!=DESK.getY()+2
					|| !player.getMainHandItem().is(Items.BRUSH)) return false;
			for (var k:ColourKingdom.ALL) if (LensVault.socket(k).equals(pos)) mount=k;
			if (mount==null) return false;
		}
		var level=player.level();
		if (!player.isAlive() || player.isSpectator() || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !player.isWithinBlockInteractionRange(pos,0) || !level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
				|| (desk?!LensVault.plate(level,pos):!LensVault.intact(level,mount))) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		var lesson=ACTIVE.get(p);
		if (!present(p) || !open(p) || !DESK.equals(pos) && !OrangeInquiry.allowed(p,pos)) {
			if (lesson!=null) end(p,lesson);
			return true;
		}
		var data=PlayerPowers.get(p);
		if (lesson==null) {
			if (!desk) return tell(p,"Touch the copper cross with an empty main hand to light the images.");
			var next=new LensLesson(ColourKingdom.ALL.get(p.getRandom().nextInt(ColourKingdom.ALL.size())));
			ACTIVE.put(p,next);
			next.show(p);
			return tell(p,RULE+" Watch for the extra spark, or touch the cross again for the written reading.");
		}
		if (lesson.age<13) return true;
		if (desk) return tell(p,lesson.readout());
		end(p,lesson);
		if (mount!=lesson.copy) return tell(p,"Only one beat. The fuse was under "+lesson.copy.colourName()+". Touch the cross to try again.");
		lesson.pulse(p,lesson.copy);
		data.discoverRealmMemory(COMPLETE);
		return tell(p,"You ease the fuse from the wax before the second spark. "+guide(data.realmMemories()));
	}

	private String readout() {
		var row=new StringBuilder();
		for (var k:ColourKingdom.ALL) {
			if (!row.isEmpty()) row.append("   ");
			row.append(k.colourName()).append(k==copy?" ··":" ·");
		}
		return row.toString();
	}

	private static boolean open(ServerPlayer p) {
		var level=p.level();
		if (!level.hasChunk(DESK.getX()>>4,DESK.getZ()>>4) || !level.getBlockState(DESK).is(LensVault.COUNTER)
				|| !level.getBlockState(DESK.below()).is(Blocks.GOLD_BLOCK) || !OrangeInquiry.allowed(p,DESK)
				|| !PowerProtection.mayRitual(p,level,p.blockPosition())) return false;
		for (var k:ColourKingdom.ALL)
			if (!LensVault.intact(level,k) || !PowerProtection.mayRitual(p,level,LensVault.socket(k))) return false;
		return true;
	}

	private static boolean present(ServerPlayer p) {
		var a=p.blockPosition();
		return !p.hasDisconnected() && p.isAlive() && !p.isSpectator() && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN
				&& a.getY()>=55 && a.getY()<=60 && Math.abs(a.getX()-DESK.getX())<=11
				&& a.getZ()>=-3115 && a.getZ()<=-3105;
	}

	private void show(ServerPlayer p) {
		for (var k:ColourKingdom.ALL) {
			var v=Vec3.atBottomCenterOf(LensVault.socket(k)).add(0,2.15,0);
			var image=new ItemEntity(p.level(),v.x,v.y,v.z,new ItemStack(KingdomAnswers.stone(k)),0,0,0);
			image.setNoGravity(true);
			int id=p.level().getNextEntityId();
			images[k.ordinal()]=id;
			p.connection.send(new ClientboundAddEntityPacket(id,image.getUUID(),v.x,v.y,v.z,0,0,image.getType(),0,Vec3.ZERO,0));
			p.connection.send(new ClientboundSetEntityDataPacket(id,image.getEntityData().getNonDefaultValues()));
		}
	}

	private void pulse(ServerPlayer p,ColourKingdom k) {
		var from=Vec3.atBottomCenterOf(LensVault.socket(k)).add(0,2.37,0);
		var spark=new TrailParticleOption(from.add(0,1.45,0),k.colour(),8);
		p.connection.send(new ClientboundLevelParticlesPacket(spark,false,false,from.x,from.y,from.z,.10F,.06F,.10F,0,7));
	}

	private void ring(ServerPlayer p,boolean echo) {
		if (echo) pulse(p,copy);
		else for (var k:ColourKingdom.ALL) pulse(p,k);
		var v=Vec3.atCenterOf(echo?LensVault.socket(copy):DESK);
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME),
				SoundSource.BLOCKS,v.x,v.y+1,v.z,.62F,echo?.73F:1.36F,p.getRandom().nextLong()));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var lesson=entry.getValue();
			int age=++lesson.age;
			if (age>=600 || !present(p) || server.getPlayerList().getPlayer(p.getUUID())!=p || age%20==1 && !open(p)) {
				it.remove();
				lesson.dismiss(p);
			} else if (age%48==1 || age%48==13) lesson.ring(p,age%48==13);
		}
	}

	private static boolean tell(ServerPlayer p,String text) {
		p.sendSystemMessage(Component.literal("Lens vault · ").withColor(0xFFD78E).append(Component.literal(text).withColor(0xF0E8D9)));
		return true;
	}

	private static void end(ServerPlayer p,LensLesson lesson) {
		ACTIVE.remove(p);
		lesson.dismiss(p);
	}

	private void dismiss(ServerPlayer p) {
		if (!p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(images));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().dismiss(e.getKey());
			return true;
		});
	}
}
