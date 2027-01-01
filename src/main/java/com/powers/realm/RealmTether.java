package com.powers.realm;

import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.power.travel.SafeDestinationResolver;
import com.powers.power.travel.TravelKind;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.UUID;

/** Command visitors have no tether. Crystal visitors must keep the same live session and physical body. */
record RealmTether(UUID session,UUID body) {
	static RealmTether capture(ServerPlayer player) {
		var id=player.getUUID();
		return new RealmTether(MindSessionManager.activeFor(id).map(MindSessionManager.Session::id).orElse(null),
				BodyProxyManager.bodyIdForOwner(id));
	}

	static boolean visible(ServerPlayer p,BlockPos pos) {
		var l=p.level();
		var eye=p.getEyePosition();
		var shape=l.getBlockState(pos).getShape(l,pos);
		if (shape.isEmpty()) return false;
		var point=shape.bounds().getCenter().add(pos.getX(),pos.getY(),pos.getZ());
		if (!LoadedChunks.insideWorld(l,new AABB(eye,point).inflate(.01))) return false;
		if (l.clip(new ClipContext(eye,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos))
			return true;
		// A ray to the centre of a floor tile can enter the adjoining floor first,
		// especially at crouch height. Check the exposed top without bypassing cover.
		if (eye.y<=pos.getY()+1 || !l.getBlockState(pos).isCollisionShapeFullBlock(l,pos)) return false;
		var top=Vec3.atBottomCenterOf(pos).add(0,.999,0);
		return l.clip(new ClipContext(eye,top,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos);
	}

	static Vec3 landing(ServerPlayer player,BlockPos center,Block marker) {
		var level=player.level();
		if (!LoadedChunks.contains(level,center)
				|| !level.getBlockState(center).is(marker)
				|| !OrangeInquiry.siteAllowed(player,center)) return null;
		// Only step aside for a companion. An obstructed or warded marker closes the route.
		for (int dx:new int[]{0,-1,1}) {
			var feet=center.offset(dx,1,0);
			var at=Vec3.atBottomCenterOf(feet);
			if (!LoadedChunks.contains(level,feet) || !OrangeInquiry.siteAllowed(player,feet)
					|| !OrangeInquiry.siteAllowed(player,feet.below())
					|| !SafeDestinationResolver.validate(player,level,at,TravelKind.CRYSTAL).allowed()) {
				if (dx==0) return null;
				continue;
			}
			var box=player.getBoundingBox().move(at.subtract(player.position())).inflate(.08);
			// A second arrival can resolve on the same tick, before the first player's
			// section is visible to a chunk entity query.
			boolean occupied=false;
			for (var other:level.getServer().getPlayerList().getPlayers()) {
				if (other!=player && other.level()==level && other.isAlive() && !other.isSpectator()
						&& other.getBoundingBox().intersects(box)) {
					occupied=true;
					break;
				}
			}
			if (!occupied && level.getEntities(player,box,e->e.isAlive() && !e.isSpectator() && e.isPickable()).isEmpty()) return at;
		}
		return null;
	}

	boolean matches(ServerPlayer player) {
		var id=player.getUUID();
		if (!Objects.equals(body,BodyProxyManager.bodyIdForOwner(id))) return false;
		var active=MindSessionManager.activeFor(id).orElse(null);
		var saved=PlayerPowers.get(player).mindBody();
		if (session==null) return active==null && body==null && saved==null;
		return active!=null && session.equals(active.id()) && active.kind()==MindSessionManager.Kind.REALM
				&& body!=null && saved!=null && saved.proxyKind()==BodyProxyKind.REALM;
	}
}
