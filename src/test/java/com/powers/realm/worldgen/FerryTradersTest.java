package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FerryTradersTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private record Pitch(int x,int z,int turn) {
		BlockPos at(int u,int y,int v) {
			for (int i=0;i<turn;i++) {
				int first=u;
				u=-v;
				v=first;
			}
			return new BlockPos(x+u,y,z+v);
		}
	}

	private static final Pitch[] PITCHES={
			new Pitch(6,-63,0),new Pitch(63,-6,1),new Pitch(63,6,1),new Pitch(6,63,2),
			new Pitch(-63,6,3),new Pitch(-63,-6,3),new Pitch(-6,-63,0),new Pitch(-6,63,2)
	};

	private static Map<BlockPos,BlockState> isolated(int shift) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int i=0;i<PITCHES.length;i++) {
			Pitch p=PITCHES[i];
			for (int x=p.x-16+shift;x<=p.x+2;x+=16) for (int z=p.z-16+shift;z<=p.z+2;z+=16) {
				int a=x,b=z;
				var tile=new KingdomCanvas(2,a,b,(u,y,v,s)->{
					if (u<a || u>=a+16 || v<b || v>=b+16) fail("Crossed a chunk boundary");
					if (Math.abs(u-p.x)>2 || Math.abs(v-p.z)>2 || y<0 || y>8) fail("Left the pitch");
					cells.put(new BlockPos(u,y,v),s);
				});
				FerryTraders.stall(new KingdomLot(tile,p.x,p.z,p.turn),i,Blocks.GOLD_BLOCK);
			}
		}
		return cells;
	}

	@Test
	void seamsThroughEveryPitchKeepTheEightDifferentRoofs() {
		var art=isolated(5);
		assertEquals(art,isolated(0));
		assertEquals(art,isolated(2));
		var roofs=new HashSet<String>();
		for (var p:PITCHES) {
			var shape=new StringBuilder();
			int stripes=0;
			for (int u=-2;u<=2;u++) for (int v=-2;v<=2;v++) {
				int height=0;
				for (int y=4;y<=8;y++) {
					var s=art.get(p.at(u,y,v));
					if (s==null || s.isAir()) continue;
					if (s.is(Blocks.GOLD_BLOCK)) stripes++;
					height=y;
				}
				shape.append(height);
			}
			assertTrue(stripes>=3,p::toString);
			assertTrue(roofs.add(shape.toString()),p::toString);
		}
	}

	private final Map<BlockPos,BlockState> hub=new HashMap<>();
	private final HashSet<BlockPos> loaded=new HashSet<>();

	private BlockState at(BlockPos p) {
		int a=((p.getX()+HUB_X)&~15),b=((p.getZ()+HUB_Z)&~15);
		if (loaded.add(new BlockPos(a,0,b))) {
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,y,z,s)->{
				if (y>=64 && y<=72) hub.put(new BlockPos(x-HUB_X,y-64,z-HUB_Z),s);
			},Blocks.SEA_LANTERN).paint();
		}
		return hub.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos floor) {
		assertFalse(at(floor).isAir(),floor::toString);
		for (int y=1;y<=2;y++) {
			var p=floor.above(y);
			assertTrue(at(p).getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty(),p::toString);
			assertTrue(at(p).getFluidState().isEmpty(),p::toString);
		}
	}

	@Test
	void ringCustomersAndPortersReachEveryCounterInTheFinishedHub() {
		for (int i=0;i<PITCHES.length;i++) {
			var pitch=PITCHES[i];
			assertTrue(at(pitch.at(-1,1,2)).is(FerryTrades.bench(i)),pitch::toString);
			assertTrue(at(pitch.at(1,2,2)).is(FerryTrades.good(i)),pitch::toString);
			for (int x=-2;x<=2;x++) walk(pitch.at(x,0,0));
			for (int x=-1;x<=1;x++) walk(pitch.at(x,0,3));
			for (int z=-1;z<=1;z++) walk(pitch.at(0,0,z));
		}
		assertFalse(at(PITCHES[4].at(1,2,2)).getValue(BlockStateProperties.WATERLOGGED));
		assertTrue(at(PITCHES[7].at(0,2,2)).is(Blocks.BELL));
		assertTrue(at(PITCHES[6].at(-2,1,-2)).is(Blocks.DARK_OAK_LOG));
		assertTrue(at(PITCHES[6].at(-2,1,2)).is(Blocks.DARK_OAK_LOG));
	}
}
