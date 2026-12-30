package com.powers.realm;

import com.powers.mind.BodyProxyKind;
import com.powers.mind.BodyProxyManager;
import com.powers.mind.MindSessionManager;
import com.powers.player.PlayerPowers;
import com.powers.util.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;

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
		return LoadedChunks.insideWorld(l,new AABB(eye,point).inflate(.01))
				&& l.clip(new ClipContext(eye,point,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,p)).getBlockPos().equals(pos);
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
