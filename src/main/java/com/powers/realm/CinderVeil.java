package com.powers.realm;

import com.powers.realm.worldgen.CinderBank;
import com.powers.realm.worldgen.CinderBreach;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Private layers for the west drip, the sealed arch, and the east drip, in rod order. */
final class CinderVeil {
	private static final Vec3 GATE=Vec3.atBottomCenterOf(CinderBank.BASE).add(0,0,-27.55);
	private static final BlockPos[] RODS={CinderBreach.WEST,CinderBreach.CENTRE,CinderBreach.EAST};
	private final ServerPlayer player;
	private final GlassFigures[] layers=new GlassFigures[3];
	private final int[] bolts=new int[3], life=new int[3];

	CinderVeil(ServerPlayer player) { this.player=player; }

	void show(int mask) {
		if (player.hasDisconnected()) mask=7;
		for (int i=0;i<layers.length;i++) {
			boolean visible=(mask & (1<<i))==0;
			if (visible==(layers[i]!=null)) continue;
			if (visible) {
				layers[i]=new GlassFigures(player);
				if (i==1) seal(layers[i]);
				else drip(layers[i],i-1);
			} else {
				layers[i].clear();
				layers[i]=null;
			}
		}
	}

	// Match the actual cut in CinderRim. Merge neighbouring columns of equal height.
	private static int half(int x) { return (int)(Math.sqrt(625-x*x)/.91); }

	private static void seal(GlassFigures g) {
		int band=0;
		for (int x=0;x<25;) {
			int h=half(x),end=x;
			while (end<24 && half(end+1)==h) end++;
			// Bury edges inside the stone. Offset neighbouring faces to avoid flicker.
			float outer=end+1.32F,inner=x-.52F,height=h*2+1.5F;
			double y=36.75-h,z=.025*(band++%2);
			g.piece(GATE.add(-outer,y,z),Blocks.CONCRETE.black(),x==0?2*outer:outer-inner,height,1.5F);
			if (x>0) g.piece(GATE.add(inner,y,z),Blocks.CONCRETE.black(),outer-inner,height,1.5F);
			x=end+1;
		}
	}

	// Two uneven seams hang from the shoulders, tapering towards the outer rods.
	private static void drip(GlassFigures g,int s) {
		stain(g,s,17.2,43,1.5F,15,0);
		stain(g,s,16.35,s<0?34:31,1.1F,s<0?12:15,1);
		stain(g,s,15.35,29,s<0?1.3F:1.9F,7,2);
		stain(g,s,14.6,s<0?23:20,.87F,s<0?10:11,3);
		stain(g,s,14.1,s<0?15.4:16,.45F,s<0?10:6,4);
	}

	private static void stain(GlassFigures g,int s,double x,double y,float w,float h,int fold) {
		g.piece(GATE.add(s*x-w*.5,y,1.56+.04*fold),Blocks.CONCRETE.black(),w,h,.24F);
	}

	void strike(BlockPos rod) {
		if (player.hasDisconnected()) return;
		for (int i=0;i<RODS.length;i++) if (RODS[i].equals(rod)) {
			remove(i);
			Vec3 at=Vec3.atBottomCenterOf(rod.above());
			bolts[i]=player.level().getNextEntityId();
			life[i]=8;
			// The vanilla client supplies thunder and impact for this bolt.
			player.connection.send(new ClientboundAddEntityPacket(bolts[i],UUID.randomUUID(),at.x,at.y,at.z,
					0,0,EntityTypes.LIGHTNING_BOLT,0,Vec3.ZERO,0));
			return;
		}
	}

	void tick() {
		for (int i=0;i<life.length;i++) {
			if (life[i]==1) remove(i);
			else if (life[i]>1) life[i]--;
		}
	}

	private void remove(int i) {
		if (life[i]==0) return;
		if (!player.hasDisconnected()) player.connection.send(new ClientboundRemoveEntitiesPacket(bolts[i]));
		life[i]=0;
	}

	void clear() {
		show(7);
		for (int i=0;i<life.length;i++) remove(i);
	}
}
