package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.PowerStatusEffects;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.realm.worldgen.StillSea;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A private account of a different sealing. All actors live only on the reader’s connection. */
public final class WhiteWitness {
	public static final String KEEP="bellwake_witness_keep", LEND="bellwake_witness_lend";
	private static final Map<ServerPlayer,WhiteWitness> ACTIVE=new IdentityHashMap<>();
	private static final Vec3 ARRIVAL=Vec3.atBottomCenterOf(StillSea.WITNESS_RETURN.above());
	private static final Vec3 WITNESS=ARRIVAL.add(0,0,6);
	// From the return stone, a ground-level third shade would disappear behind the witness.
	private static final List<Vec3> BREACH=List.of(WITNESS.add(-3.5,0,3),WITNESS.add(0,3.3,5),WITNESS.add(3.5,0,3));
	private static final String EXIT="Use the lodestone at 8, 64, 1256 with an empty main hand to return.";
	private static final String RESCUE="Stand on west gold at 6, 64, 1256 and brush it to bring the guard home. Tap it empty-handed for help.";
	private static final String OFFER="Crouch here for one second. Empty hand to keep watch, or hold a colour crystal to lend its light. You keep the stone.";
	private final int[] shades=new int[3];
	private int sentinel,age,held;
	private String gesture;
	private boolean released;

	private WhiteWitness() {}

	public static String guide(List<String> log) {
		if (log.contains(KEEP)) return "You kept the watch. Seven rulers took back their stones and erased the guard from their rolls. You kept the name.";
		if (log.contains(LEND)) return "You lent the guard a light. Seven rulers feared losing their stones more than losing the one who held the breach.";
		if (!log.contains(StillSeaTrial.COMPLETE))
			return "First, dive from Indigo’s tower. On the Still Sea, stand still for three seconds with an empty main hand.";
		return "Go south across the Still Sea. Brush the gold-marked lodestone at 8, 64, 966. Hear the guard out before you promise anything.";
	}

	public static void arrived(ServerPlayer p,boolean returning) {
		var old=ACTIVE.remove(p);
		if (old!=null) old.dismiss(p);
		if (returning || !valid(p) || ARRIVAL.distanceToSqr(p.position())>9 || !open(p)) return;
		var log=PlayerPowers.get(p).realmMemories();
		if (!log.contains(StillSeaTrial.COMPLETE)) return;
		if (log.contains(KEEP) || log.contains(LEND)) {
			line(p,guide(log)+"\n"+RESCUE+"\n"+EXIT);
			return;
		}
		ACTIVE.put(p,new WhiteWitness());
		line(p,"The White Reach · Face south. You can leave at any time.\n"+EXIT);
	}

	private static boolean valid(ServerPlayer p) {
		return p.isAlive() && !p.isRemoved() && !p.hasDisconnected() && !p.isSpectator()
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && ARRIVAL.distanceToSqr(p.position())<16*16
				&& TemporalClocks.worldAdvances(p.level().getServer()) && MagicUseGate.ongoingAllowed(p)
				&& !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	private static boolean open(ServerPlayer p) {
		var stone=StillSea.WITNESS_RETURN;
		return LoadedChunks.contains(p.level(),stone) && p.level().getBlockState(stone).is(Blocks.LODESTONE)
				&& OrangeInquiry.allowed(p,stone);
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var story=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())!=p || !valid(p)
					|| story.age%20==0 && !open(p) || story.step(p)) {
				it.remove();
				story.dismiss(p);
			}
		}
	}

	private boolean step(ServerPlayer p) {
		switch (++age) {
			case 15 -> {
				sentinel=show(p,WITNESS,false);
				line(p,"Seven crowns each lent a stone. The guard they woke had no crown and no name.");
				sound(p,SoundEvents.AMETHYST_BLOCK_CHIME,.82F);
			}
			case 44, 52, 60 -> {
				for (var k:ColourKingdom.ALL) {
					double angle=k.ordinal()*Math.PI*2/7;
					trail(p,WITNESS.add(2.55*Math.sin(angle),1,2.55*Math.cos(angle)),WITNESS.add(0,1.4,0),k.colour());
				}
			}
			case 90 -> {
				line(p,"The last stone arrived too late for Red. Three whole streets had fallen silent.");
				sound(p,SoundEvents.WARDEN_HEARTBEAT,.72F);
				for (int i=0;i<3;i++) shades[i]=show(p,BREACH.get(i),true);
			}
			case 141, 149 -> {
				for (int i=0;i<3;i++)
					trail(p,WITNESS.add(0,1.45,0),BREACH.get(i).add(0,1,0),0xFFF1AB);
			}
			case 180 -> {
				hideShades(p);
				line(p,"The breach closed. Before the guard could turn around, each crown called its stone home.");
				for (var k:ColourKingdom.ALL)
					trail(p,WITNESS.add(0,1.1,0),WITNESS.add((k.ordinal()-3)*1.7,3.1,3),k.colour());
				sound(p,SoundEvents.BEACON_DEACTIVATE,1.4F);
			}
			case 240 -> line(p,"You can answer for the last crown.\n"+OFFER);
			case 700 -> line(p,OFFER+"\n"+EXIT);
			case 1200 -> {
				line(p,"You left the question open. Brush the southern stone to visit again. "+EXIT);
				return true;
			}
		}
		if (age<240) return false;
		if (!p.isShiftKeyDown()) released=true;
		String next=choice(p);
		if (next==null || !next.equals(gesture)) held=0;
		gesture=next;
		if (next==null || ++held<20) return false;
		if (!open(p) || !OrangeInquiry.allowed(p,p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (!log.contains(KEEP) && !log.contains(LEND) && data.discoverRealmMemory(next)) {
			boolean lend=next.equals(LEND);
			p.addEffect(PowerStatusEffects.hidden(lend?MobEffects.REGENERATION:MobEffects.RESISTANCE,lend?600:1200,0,true,true));
			sound(p,SoundEvents.AMETHYST_BLOCK_CHIME,lend?1.4F:.94F);
			line(p,guide(data.realmMemories())+"\n"+(lend?"Regeneration I for 30 seconds. ":"Resistance I for one minute. ")+EXIT+"\n"+RESCUE);
		}
		return true;
	}

	private String choice(ServerPlayer p) {
		if (!released || !p.isShiftKeyDown() || p.getAbilities().flying || p.isPassenger() || p.isFallFlying()
				|| Math.abs(p.getY()-ARRIVAL.y)>.05 || p.position().distanceToSqr(ARRIVAL)>36) return null;
		var item=p.getMainHandItem();
		if (item.isEmpty()) return KEEP;
		for (var k:ColourKingdom.ALL) if (item.is(KingdomAnswers.stone(k))) return LEND;
		return null;
	}

	private static int show(ServerPlayer p,Vec3 pos,boolean dark) {
		int id=p.level().getNextEntityId();
		p.connection.send(new ClientboundAddEntityPacket(id,UUID.randomUUID(),pos.x,pos.y,pos.z,0,180,
				dark?PowersEntities.DARKNESS_CREATURE:PowersEntities.RADIANT_SENTINEL,0,Vec3.ZERO,180));
		return id;
	}

	private static void sound(ServerPlayer p,SoundEvent sound,float pitch) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
				SoundSource.AMBIENT,WITNESS.x,WITNESS.y+1,WITNESS.z,.85F,pitch,p.getRandom().nextLong()));
	}

	private static void trail(ServerPlayer p,Vec3 from,Vec3 to,int colour) {
		p.connection.send(new ClientboundLevelParticlesPacket(new TrailParticleOption(to,colour,26),false,false,
				from.x,from.y,from.z,.13F,.11F,.13F,0,5));
	}

	private static void line(ServerPlayer p,String message) {
		p.sendSystemMessage(Component.literal(message).withColor(0xC5EBFF));
	}

	private void hideShades(ServerPlayer p) {
		if (shades[0]==0) return;
		if (!p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(shades.clone()));
		shades[0]=0;
	}

	private void dismiss(ServerPlayer p) {
		hideShades(p);
		if (sentinel!=0 && !p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(sentinel));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().dismiss(e.getKey());
			return true;
		});
	}
}
