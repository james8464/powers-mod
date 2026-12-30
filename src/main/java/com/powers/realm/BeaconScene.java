package com.powers.realm;

import com.powers.PowersEntities;
import com.powers.entity.KingdomCitizen;
import com.powers.realm.worldgen.RealmAtlas;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;

/** Only the visitor's connection sees a patrol, its prisoners, or a lever move. */
final class BeaconScene {
	static final List<Lane> LANES=List.of(new Lane(1586,-12,44,true,96),
			new Lane(1586,-12,42,false,486),new Lane(1572,-17,49,false,32));
	private static final BlockPos[] CAPTIVES={new BlockPos(1608,94,8),new BlockPos(1564,87,1)};
	private final Image[] guards={new Image(),new Image(),new Image()}, friends={new Image(),new Image()};
	private final ArrayDeque<Vec3> trail=new ArrayDeque<>();
	private final double[] releasedAt=new double[2];
	private double walked;
	private BlockPos lever;
	private int clicked;

	/** Walk at 2.5 blocks per second. Turn over one second at each end, including the head. */
	record Lane(int x,int z,int length,boolean east,int phase) {
		Watch at(int tick) {
			int leg=length*8+20;
			int t=(tick+phase)%(2*leg);
			boolean back=t>=leg;
			int step=t%leg;
			double progress=Math.min(length,step/8.);
			if (back) progress=length-progress;
			double turn=Math.max(0,step-length*8)*Math.PI/20;
			double yaw=(east?-90:0)+(back?180:0)+90*(1-Math.cos(turn));
			return new Watch(new Vec3(x+.5+(east?progress:0),87,z+.5+(east?0:progress)),(float)yaw);
		}
	}

	record Watch(Vec3 point,float yaw) {
		boolean notices(Vec3 pos,int light,boolean sprinting) {
			double x=pos.x-point.x,z=pos.z-point.z,d=x*x+z*z;
			if (d>14*14 || Math.abs(point.y-pos.y)>3 || light<5 && !(sprinting && d<=36)) return false;
			double angle=Math.toRadians(yaw);
			return d<=4 || z*Math.cos(angle)-x*Math.sin(angle)>=.45*Math.sqrt(d);
		}

		// A crouching silhouette is low enough for one solid block to shelter it.
		boolean sees(ServerPlayer p,int light) {
			if (!notices(p.position(),light,p.isSprinting())) return false;
			var from=point.add(0,1.5,0);
			var to=p.position().add(0,Math.min(p.getEyeHeight(),p.isShiftKeyDown()?.5:1.35),0);
			return LoadedChunks.insideWorld(p.level(),new AABB(from,to).inflate(.01))
					&& p.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p))
						.getType()==HitResult.Type.MISS;
		}
	}

	Vec3 scan(ServerPlayer p,int age,boolean draw) {
		var level=p.level();
		int light=Math.max(level.getBrightness(LightLayer.BLOCK,p.blockPosition()),
				level.getBrightness(LightLayer.BLOCK,p.blockPosition().above()));
		Vec3 sight=null;
		for (int i=0;i<guards.length;i++) {
			var watch=LANES.get(i).at(age);
			if (!near(p,watch.point)) {
				if (draw) guards[i].hide(p);
				continue;
			}
			boolean saw=!p.isInvisible() && watch.sees(p,light);
			if (saw && sight==null) sight=watch.point;
			if (draw) {
				float gaze=saw?(float)Math.toDegrees(Math.atan2(watch.point.x-p.getX(),p.getZ()-watch.point.z)):watch.yaw;
				if ((age+4*i)%20==0 && watch.point.distanceToSqr(p.position())<100
						&& !watch.point.equals(guards[i].at))
					BeaconRescue.sound(p,watch.point,SoundEvents.WARDEN_STEP,.93F);
				guards[i].show(p,watch.point,watch.yaw,gaze,false);
			}
		}
		return sight;
	}

	private static boolean near(ServerPlayer p,Vec3 point) {
		return p.position().distanceToSqr(point)<=26*26 && LoadedChunks.contains(p.level(),BlockPos.containing(point));
	}

	// Record the walk instead of steering an entity. Each friend takes the same corners
	// and stops a little behind the player, even when the player stops for cover.
	void follow(ServerPlayer p,int freed) {
		if (freed>0) {
			var feet=p.position();
			if (trail.isEmpty()) trail.addFirst(feet);
			else if (trail.getFirst().distanceToSqr(feet)>=.04) {
				walked+=feet.distanceTo(trail.getFirst());
				trail.addFirst(feet);
				if (trail.size()>24) trail.removeLast();
			}
		}
		for (int i=0;i<friends.length;i++) {
			if (i>=freed) {
				var cell=Vec3.atBottomCenterOf(CAPTIVES[i]);
				if (near(p,cell)) friends[i].show(p,cell,i==0?180:-90,i==0?180:-90,true);
				else friends[i].hide(p);
			} else {
				var step=behind(i);
				if (step!=null && near(p,step.point)) friends[i].show(p,step.point,step.yaw,step.yaw,true);
				else friends[i].hide(p);
			}
		}
	}

	private Watch behind(int i) {
		double left=1.8*(i+1);
		if (walked-releasedAt[i]<left) return null;
		var front=trail.getFirst();
		for (var back:trail) {
			double span=back.distanceTo(front);
			if (span>=left) return new Watch(front.lerp(back,left/span),
					(float)Math.toDegrees(Math.atan2(back.x-front.x,front.z-back.z)));
			left-=span;
			front=back;
		}
		return null;
	}

	boolean together(ServerPlayer p) {
		for (var actor:friends) if (actor.at==null || p.position().distanceToSqr(actor.at)>25) return false;
		return true;
	}

	void release(ServerPlayer p,int index) {
		friends[index].hide(p);
		releasedAt[index]=walked;
	}

	// Wait one tick for vanilla's interaction acknowledgement, then animate only
	// this observer's switch. Re-read the real block in case a builder changed it.
	void click(ServerPlayer p,BlockPos pos,int age) {
		reset(p);
		lever=pos;
		clicked=age;
	}

	void switches(ServerPlayer p,int age) {
		if (lever==null) return;
		if (age-clicked>=12) reset(p);
		else if (age-clicked==1 && LoadedChunks.contains(p.level(),lever)) {
			var state=p.level().getBlockState(lever);
			if (state.is(Blocks.LEVER))
				p.connection.send(new ClientboundBlockUpdatePacket(lever,state.cycle(BlockStateProperties.POWERED)));
		}
	}

	private void reset(ServerPlayer p) {
		if (lever!=null && !p.hasDisconnected() && RealmAtlas.of(p.level())==RealmAtlas.BETWEEN && LoadedChunks.contains(p.level(),lever))
			p.connection.send(new ClientboundBlockUpdatePacket(p.level(),lever));
		lever=null;
	}

	void dismiss(ServerPlayer p) {
		reset(p);
		for (var actor:guards) actor.hide(p);
		for (var actor:friends) actor.hide(p);
	}

	private static final class Image {
		private int id;
		private Vec3 at;
		private float facing,gaze;

		void show(ServerPlayer p,Vec3 next,float yaw,float head,boolean citizen) {
			if (at==null) {
				id=p.level().getNextEntityId();
				var type=citizen?PowersEntities.KINGDOM_CITIZEN:PowersEntities.DARKNESS_CREATURE;
				p.connection.send(new ClientboundAddEntityPacket(id,UUID.randomUUID(),next.x,next.y,next.z,
						0,yaw,type,0,Vec3.ZERO,head));
				if (citizen) {
					var image=new KingdomCitizen(PowersEntities.KINGDOM_CITIZEN,p.level());
					image.settle(ColourKingdom.ORANGE,BlockPos.containing(next),false);
					p.connection.send(new ClientboundSetEntityDataPacket(id,image.getEntityData().getNonDefaultValues()));
				}
			} else if (!next.equals(at) || yaw!=facing || head!=gaze)
				p.connection.send(new ClientboundEntityPositionSyncPacket(id,PositionPath.of(next),yaw,0,head,true));
			at=next;
			facing=yaw;
			gaze=head;
		}

		void hide(ServerPlayer p) {
			if (at!=null && !p.hasDisconnected()) p.connection.send(new ClientboundRemoveEntitiesPacket(id));
			at=null;
		}
	}
}
