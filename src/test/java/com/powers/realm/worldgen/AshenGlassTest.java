package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.powers.realm.worldgen.AshenGlass.EAST;
import static com.powers.realm.worldgen.AshenGlass.LANDING;
import static com.powers.realm.worldgen.AshenGlass.NORTH;
import static com.powers.realm.worldgen.AshenGlass.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AshenGlassTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static Map<BlockPos,BlockState> draw(int left,int north,int width,int depth) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int x=left;x<left+width;x+=16) for (int z=north;z<north+depth;z+=16) {
			int a=x,b=z;
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,(u,y,v,state)->{
				if (u<a || u>a+15 || v<b || v>b+15) fail("Write outside the owning chunk");
				assertFalse(state.hasBlockEntity());
				assertTrue(state.getFluidState().isEmpty());
				assertNull(cells.put(new BlockPos(u,y,v),state));
			},Blocks.SEA_LANTERN).paint();
		}
		return cells;
	}

	@Test void clearLandingAndThreeInertTargetsWithOpenFishingLanes() {
		var sea=draw(-944,880,112,128);
		assertEquals(new BlockPos(-888,64,1000),LANDING);
		assertTrue(sea.get(LANDING).is(Blocks.LODESTONE));
		var sites=List.of(LANDING,WEST,EAST,NORTH);
		for (int i=0;i<sites.size();i++) {
			var spot=sites.get(i);
			assertEquals(1,AshenGlass.weight(spot.getX()+.5,spot.getZ()+.5));
			for (int dx=-4;dx<=4;dx++) for (int dz=-4;dz<=4;dz++) {
				var floor=new BlockPos(spot.getX()+dx,64,spot.getZ()+dz);
				assertTrue(sea.get(floor).isFaceSturdy(EmptyBlockGetter.INSTANCE,floor,Direction.UP),floor::toString);
				for (int dy=1;dy<=84;dy++) if (!floor.above(dy).equals(spot)) assertNull(sea.get(floor.above(dy)));
			}
			for (int j=0;j<i;j++) lane(sea,spot,sites.get(j));
		}
		beacon(sea,WEST,Direction.EAST,WEST.offset(-6,1,1));
		beacon(sea,EAST,Direction.WEST,EAST.offset(6,1,-1));
		beacon(sea,NORTH,Direction.SOUTH,NORTH.offset(1,1,-6));
		var centre=new BlockPos(-888,66,936);
		var faces=List.of(StillMirrorBlock.furnace(Direction.EAST),StillMirrorBlock.furnace(Direction.WEST),
				StillMirrorBlock.furnace(Direction.NORTH),StillMirrorBlock.furnace(Direction.SOUTH));
		long targets=sea.entrySet().stream().filter(e->e.getKey().getY()==66
				&& e.getKey().distSqr(centre)<=2500 && faces.contains(e.getValue())).count();
		assertEquals(3,targets,"A drifting furnace looks like an extra fishing target");
	}

	private static void beacon(Map<BlockPos,BlockState> sea,BlockPos spot,Direction face,BlockPos plank) {
		assertEquals(66,spot.getY());
		assertTrue(spot.distSqr(new BlockPos(-888,66,936))<=2500);
		assertEquals(StillMirrorBlock.furnace(face),sea.get(spot));
		assertEquals(StillMirrorBlock.fragment(Blocks.OAK_PLANKS),sea.get(plank));
		var fire=spot.relative(face.getOpposite(),5).below();
		assertTrue(sea.get(fire).is(Blocks.SOUL_FIRE));
		assertTrue(sea.get(fire.below()).is(Blocks.SOUL_SOIL));
	}

	private static void lane(Map<BlockPos,BlockState> sea,BlockPos from,BlockPos to) {
		for (int i=0;i<=220;i++) {
			double t=i/220.;
			int x=from.getX()+(int)Math.round((to.getX()-from.getX())*t);
			int z=from.getZ()+(int)Math.round((to.getZ()-from.getZ())*t);
			for (int dx=-1;dx<=1;dx++) for (int dz=-1;dz<=1;dz++) {
				var feet=new BlockPos(x+dx,65,z+dz);
				assertTrue(sea.get(feet.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,feet.below(),Direction.UP));
				for (int h=0;h<5;h++) {
					var p=feet.above(h);
					if (!p.equals(from) && !p.equals(to)) assertNull(sea.get(p),p::toString);
				}
			}
		}
	}

	@Test void theBrokenSheetKeepsWholeBedsAndEchoesAcrossItsFringe() {
		int low=0,high=0,mirrors=0,ash=0,freckles=0,fire=0,beds=0;
		// Long strips pass through each coast and across the landing.
		for (int x=-1104;x<-672;x+=16) for (int z=720;z<1152;z+=16) {
			if (Math.abs(x+888)>16 && Math.abs(z-936)>16 && Math.abs(z-1000)>16) continue;
			var chunk=draw(x,z,16,16);
			for (var entry:chunk.entrySet()) {
				var pos=entry.getKey();
				var state=entry.getValue();
				int y=pos.getY();
				if (y==64 && pos.distSqr(new BlockPos(-888,64,936))<120*120) {
					if (state.equals(StillMirrorBlock.surface())) mirrors++;
					if (state.is(Blocks.CONCRETE.black())) ash++;
					if (state.is(Blocks.BEDROCK)) freckles++;
				}
				if (y<=64) continue;
				if (state.is(Blocks.SOUL_FIRE)) {
					assertTrue(y==65 && chunk.get(pos.below()).is(Blocks.SOUL_SOIL));
					fire++;
					continue;
				}
				assertEquals(StillMirrorBlock.reflection(state),chunk.get(new BlockPos(pos.getX(),129-y,pos.getZ())));
				if (state.is(Blocks.WOOL.red()) || state.is(Blocks.WOOL.white())) {
					var other=state.is(Blocks.WOOL.red())?Blocks.WOOL.white():Blocks.WOOL.red();
					assertTrue(List.of(pos.north(),pos.south(),pos.east(),pos.west()).stream()
							.anyMatch(p->other.defaultBlockState().equals(chunk.get(p))),pos::toString);
					beds++;
				}
				if (pos.distSqr(new BlockPos(-888,y,936))>120*120) continue;
				if (y<=70) low++;
				if (y>100) high++;
			}
		}
		assertTrue(low>high*2 && high>0 && beds>100);
		assertTrue(mirrors>250 && ash>250 && freckles>20 && fire>5);
		assertEquals(0,AshenGlass.weight(StillSea.RETURN_STONE.getX(),StillSea.RETURN_STONE.getZ()));
	}

	@Test void shiftedChunkOriginsDoNotChangeTheClippedRimOrTheFurnace() {
		for (int x:new int[]{-1072,-944,-736}) {
			var around=draw(x,928,32,32);
			draw(x+7,935,16,16).forEach((pos,state)->assertEquals(state,around.get(pos)));
		}
	}
}
