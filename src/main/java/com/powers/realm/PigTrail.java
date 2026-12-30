package com.powers.realm;

import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.MagicUseGate;
import com.powers.protection.PowerProtection;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.time.TemporalClocks;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.KingdomDefenderPosts.BIRCH_GATE;

/** A piglet's last escape, remembered by one traveller. The two living pigs stay in the pen. */
public final class PigTrail {
	public static final String TRAIL="bellwake_pig_trail", FOUND="bellwake_pig_found", COMPLETE="bellwake_pig_home";
	static final BlockPos STRIPE=new BlockPos(ColourKingdom.ORANGE.x(),64,ColourKingdom.ORANGE.z()+136);
	static final BlockPos SHELF=new BlockPos(844,90,-4458);
	private static final Vec3 LANE=Vec3.atBottomCenterOf(STRIPE.above());
	private static final Vec3 PEN=Vec3.atBottomCenterOf(BIRCH_GATE);
	private static final String GATE="Touch the closed birch gate at "+BIRCH_GATE.toShortString()+" with a carrot in your main hand.";
	private static final String COAX="Face north on the stripe. Crouch still for two seconds with the carrot.";
	private static final Map<ServerPlayer,PigTrail> ACTIVE=new IdentityHashMap<>();
	private static final int HOLD=40, LIMIT=600, RUN=56;
	private enum Scene { ESCAPE, COAXING, HOME, LIBRARY }
	private final Scene scene;
	private final int id;
	private Vec3 feet, anchor;
	private int age, hold;

	private PigTrail(ServerPlayer p,Scene scene,Vec3 start) {
		this.scene=scene;
		id=p.level().getNextEntityId();
		feet=start;
		float yaw=scene==Scene.HOME || scene==Scene.LIBRARY ? -90 : 0;
		var piglet=new Pig(EntityTypes.PIG,p.level());
		piglet.setAge(-1200);
		p.connection.send(new ClientboundAddEntityPacket(id,piglet.getUUID(),feet.x,feet.y,feet.z,
				0,yaw,EntityTypes.PIG,0,Vec3.ZERO,yaw));
		p.connection.send(new ClientboundSetEntityDataPacket(id,piglet.getEntityData().getNonDefaultValues()));
		squeak(p);
	}

	public static String guide(List<String> log) {
		if (log.contains(COMPLETE)) return "Three snouts at breakfast. Two pigs in the pen. Tempt the third with a carrot at the council bookshelf, "+SHELF.toShortString()+".";
		if (log.contains(FOUND)) return "Take the piglet back to the Hub in your shadow. "+GATE;
		if (log.contains(TRAIL)) return "Take the Orange gate to Coppercross. Go 20 blocks north from the landing. "
				+"Tap the pale birch stripe at "+STRIPE.toShortString()+" with a carrot. "+COAX;
		return "Check the pen beside the Hub’s Orange sail loft. "+GATE;
	}

	/** HarbourOrders filters the interaction hand before dispatch on both sides. */
	static boolean use(Player player,BlockPos pos) {
		boolean gate=BIRCH_GATE.equals(pos), shelf=SHELF.equals(pos);
		if (!gate && !shelf && !(pos.getY()==STRIPE.getY() && pos.getZ()==STRIPE.getZ() && Math.abs(pos.getX()-STRIPE.getX())<=1))
			return false;
		var level=player.level();
		if (!player.getMainHandItem().is(Items.CARROT) || !player.isAlive() || player.isSpectator()
				|| !player.isWithinBlockInteractionRange(pos,0) || RealmAtlas.of(level)!=RealmAtlas.BETWEEN
				|| !marker(level,pos,gate)) return false;
		if (!(player instanceof ServerPlayer p)) return true;
		if (!ready(p) || !OrangeInquiry.allowed(p,pos) || !PowerProtection.mayRitual(p,p.level(),p.blockPosition())) return true;
		var data=PlayerPowers.get(p);
		var log=data.realmMemories();
		if (shelf) {
			if (!log.contains(FOUND)) return tell(p,guide(log));
			if (ACTIVE.containsKey(p)) return true;
			var start=perch(0);
			if (passable(p,BlockPos.containing(start)) && passable(p,SHELF.above()))
				ACTIVE.put(p,new PigTrail(p,Scene.LIBRARY,start));
			return true;
		}
		if (log.contains(COMPLETE) || !gate && (!log.contains(TRAIL) || log.contains(FOUND))) return tell(p,guide(log));
		if (gate && log.contains(FOUND)) return home(p);
		if (gate && log.contains(TRAIL)) return tell(p,guide(log));
		var trail=ACTIVE.get(p);
		if (!gate && trail!=null && trail.scene==Scene.COAXING) return tell(p,COAX);
		if (!gate && !available(p)) return tell(p,"The cart track north of the birch stripe is blocked.");
		if (gate) data.discoverRealmMemory(TRAIL);
		begin(p,gate?Scene.ESCAPE:Scene.COAXING);
		return tell(p,gate?"The gate stayed shut. A third pig made for the Orange portal. "+guide(data.realmMemories())
				:"There she is, up the lane. "+COAX);
	}

	private static boolean marker(Level l,BlockPos pos,boolean gate) {
		if (!l.hasChunk(pos.getX()>>4,pos.getZ()>>4)) return false;
		var block=l.getBlockState(pos);
		if (SHELF.equals(pos)) return block.is(Blocks.BOOKSHELF) && l.getBlockState(pos.west()).is(Blocks.ENCHANTING_TABLE);
		return gate ? block.is(Blocks.BIRCH_FENCE_GATE) && !block.getValue(BlockStateProperties.OPEN)
				&& block.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()==Direction.Axis.Z
				&& l.getBlockState(pos.offset(0,-1,-4)).is(Blocks.WATER_CAULDRON)
				&& l.getBlockState(pos.offset(-1,-1,-4)).is(Blocks.HAY_BLOCK)
				: block.is(Blocks.STRIPPED_BIRCH_WOOD) && l.getBlockState(STRIPE).is(Blocks.STRIPPED_BIRCH_WOOD);
	}

	private static boolean ready(ServerPlayer p) {
		return !p.hasDisconnected() && !p.isRemoved() && p.isAlive() && !p.isSpectator()
				&& RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && TemporalClocks.worldAdvances(p.level().getServer())
				&& MagicUseGate.ongoingAllowed(p) && !MindSessionManager.blocksOrdinaryMagic(p.getUUID());
	}

	private static boolean road(ServerPlayer p) {
		var level=p.level();
		for (int i=0;i<=7;i++) {
			var floor=STRIPE.north(i);
			if (!passable(p,floor.above())
					|| !level.getBlockState(floor).isSolidRender() || !PowerProtection.mayRitual(p,level,floor)) return false;
		}
		return true;
	}

	private static boolean home(ServerPlayer p) {
		var hand=p.getMainHandItem();
		var prize=new ItemStack(Items.GOLDEN_CARROT);
		var bag=p.getInventory();
		if (hand.getCount()>1 && bag.getFreeSlot()<0 && bag.getSlotWithRemainingSpace(prize)<0)
			return tell(p,"Make room for a golden carrot. She can wait.");
		if (!PlayerPowers.get(p).discoverRealmMemory(COMPLETE)) return true;
		if (hand.getCount()==1) p.setItemInHand(InteractionHand.MAIN_HAND,prize);
		else {
			hand.shrink(1);
			bag.placeItemBackInInventory(prize,Prediction.SERVER_ONLY);
		}
		begin(p,Scene.HOME);
		return tell(p,"The piglet spits out a golden carrot. Apparently she ordered the ordinary kind. Try the low bookshelf beside the council hall’s open book with another carrot.");
	}

	private static boolean tell(ServerPlayer p,String line) {
		p.sendSystemMessage(Component.literal("The third pig · ").withColor(0xFFA38C)
				.append(Component.literal(line).withColor(0xF4EAD5)));
		return true;
	}

	private static boolean passable(ServerPlayer p,BlockPos tile) {
		var level=p.level();
		return LoadedChunks.contains(level,tile) && level.getBlockState(tile).isAir()
				&& level.getWorldBorder().isWithinBounds(tile) && !PowerProtection.isSafeZone(level,Vec3.atCenterOf(tile))
				&& PowerProtection.mayRitual(p,level,tile);
	}

	private static void begin(ServerPlayer p,Scene scene) {
		var old=ACTIVE.remove(p);
		if (old!=null) old.hide(p);
		var start=scene==Scene.COAXING ? LANE.add(0,0,-7) : dash(scene==Scene.HOME?RUN:0);
		if (passable(p,BlockPos.containing(start))) ACTIVE.put(p,new PigTrail(p,scene,start));
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		for (var it=ACTIVE.entrySet().iterator();it.hasNext();) {
			var entry=it.next();
			var p=entry.getKey();
			if (p.level().getServer()!=server) continue;
			var trail=entry.getValue();
			if (server.getPlayerList().getPlayer(p.getUUID())==p && ready(p) && trail.step(p)) continue;
			it.remove();
			trail.hide(p);
		}
	}

	private boolean step(ServerPlayer p) {
		age++;
		if (scene==Scene.LIBRARY) return read(p);
		if (scene!=Scene.COAXING) {
			if (p.position().distanceToSqr(PEN)>196) return false;
			int t=scene==Scene.HOME ? RUN-age : age;
			if (age%2==0) {
				var next=dash(t);
				if (!passable(p,BlockPos.containing(next))) return false;
				move(p,next,(t<=22?0:90)+(scene==Scene.HOME?180:0));
			}
			if (age<RUN) return true;
			if (scene==Scene.HOME) hearts(p);
			else squeak(p);
			return false;
		}
		if (p.position().distanceToSqr(LANE)>49 || age>=LIMIT) return false;
		if (age%10==0 && !available(p)) return false;
		boolean still=canCoax(p);
		if (still) hold++;
		else {
			if (hold>=12) {
				squeak(p);
				p.sendSystemMessage(Component.literal("She’s quicker than you. "+COAX).withColor(0xFFA38C),true);
			}
			hold=0;
			anchor=null;
		}
		if (age%2==0 || hold==HOLD) {
			var goal=still ? LANE.add(0,0,Math.min(0,anchor.z-LANE.z-1.25)) : LANE.add(0,0,-7);
			var delta=goal.subtract(feet);
			if (delta.lengthSqr()>.0001) {
				var step=delta.scale(Math.min(1,(still?.45:.64)/delta.length()));
				var next=feet.add(step);
				if (!passable(p,BlockPos.containing(next))) return false;
				move(p,next,(float)Math.toDegrees(Math.atan2(-step.x,step.z)));
			}
		}
		if (hold<HOLD) return true;
		if (available(p) && PlayerPowers.get(p).discoverRealmMemory(FOUND)) {
			hearts(p);
			tell(p,"She vanishes under your boots. "+guide(PlayerPowers.get(p).realmMemories()));
		}
		return false;
	}

	// She reads over the visitor’s shoulder, then looks down at the open book.
	private boolean read(ServerPlayer p) {
		if (age>=120 || !p.blockPosition().closerThan(SHELF,9)) return false;
		if (age%2!=0) return true;
		if (age%10==0 && (!marker(p.level(),SHELF,false) || !OrangeInquiry.allowed(p,SHELF))) return false;
		var next=perch(age);
		if (!passable(p,BlockPos.containing(next))) return false;
		if (age<=32 || age==50 || age==84) {
			move(p,next,age<=18 ? -90 : age<=32 ? -180 : age==50 ? 90 : 25);
			if (age==50) squeak(p);
			if (age==84) hearts(p);
		}
		return true;
	}

	static Vec3 perch(int tick) {
		var landing=Vec3.atBottomCenterOf(SHELF.above());
		if (tick<=18) return landing.add(-3+tick/6.,-1,1);
		double t=Math.min(1,(tick-18)/14.);
		return landing.add(0,(1-t)*(4*t-1),1-t*t);
	}

	private static boolean available(ServerPlayer p) {
		return marker(p.level(),STRIPE,false) && OrangeInquiry.allowed(p,STRIPE)
				&& PowerProtection.mayRitual(p,p.level(),p.blockPosition()) && road(p);
	}

	private boolean canCoax(ServerPlayer p) {
		var v=p.position();
		if (!p.isShiftKeyDown() || !p.getMainHandItem().is(Items.CARROT) || p.getDirection()!=Direction.NORTH
				|| p.isPassenger() || p.getAbilities().flying || !p.onGround()
				|| Math.abs(v.y-LANE.y)>.04 || Math.abs(p.getBlockX()-STRIPE.getX())>1
				|| p.getBlockZ()!=STRIPE.getZ() || !marker(p.level(),p.blockPosition().below(),false)) return false;
		if (anchor==null) anchor=v;
		return anchor.distanceToSqr(v)<=.01;
	}

	// A single arc over the gate joins the packed-mud path. The return reverses the same run.
	static Vec3 dash(int tick) {
		if (tick<22) {
			double phase=(tick-6)/6.0;
			return PEN.add(0,Math.max(0,2.1*(1-phase*phase)),-1+4*tick/22.);
		}
		return PEN.add(-8*(tick-22)/34.,0,3+.22*Math.sin((tick-22)*Math.PI/17.));
	}

	private void move(ServerPlayer p,Vec3 point,float yaw) {
		feet=point;
		p.connection.send(new ClientboundEntityPositionSyncPacket(id,PositionPath.of(feet),yaw,0,yaw,true));
		if (age%8==0) sound(p,SoundEvents.PIG_STEP,.47F,1.4F);
	}

	private void sound(ServerPlayer p,Holder<SoundEvent> event,float volume,float pitch) {
		p.connection.send(new ClientboundSoundPacket(event,SoundSource.NEUTRAL,feet.x,feet.y+.2,feet.z,volume,pitch,p.getRandom().nextLong()));
	}

	private void squeak(ServerPlayer p) {
		SoundEvents.BABY_PIG_SOUND_SET.ambientSound().ifPresent(noise->sound(p,noise,.82F,1.12F));
	}

	private void hearts(ServerPlayer p) {
		SoundEvents.BABY_PIG_SOUND_SET.eatSound().ifPresent(noise->sound(p,noise,.75F,1.0F));
		p.connection.send(new ClientboundLevelParticlesPacket(ParticleTypes.HEART,false,false,
				feet.x,feet.y+.5,feet.z,.16F,.09F,.16F,.015F,3));
	}

	private void hide(ServerPlayer p) {
		if (!p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(id));
	}

	public static void clear(MinecraftServer server) {
		ACTIVE.entrySet().removeIf(e->{
			if (e.getKey().level().getServer()!=server) return false;
			e.getValue().hide(e.getKey());
			return true;
		});
	}
}
