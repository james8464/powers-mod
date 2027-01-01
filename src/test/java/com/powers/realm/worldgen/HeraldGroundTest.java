package com.powers.realm.worldgen;

import com.powers.realm.RealmKind;
import com.powers.realm.RealmLandmarkType;
import com.powers.realm.RealmLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeraldGroundTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	@Test void encountersHaveStableFootingCoverAndFourClearExitsAcrossChunkEdges() {
		for (var kind : RealmKind.values()) {
			var realm = kind == RealmKind.DARK ? RealmAtlas.DARK : RealmAtlas.LIGHT;
			var site = RealmLayout.sites(kind).stream()
					.filter(s -> s.landmarkType() == RealmLandmarkType.HERALD_COURT).findFirst().orElseThrow();
			var center = new BlockPos(site.x(),64,site.z());
			var blocks = draw(realm,0);
			assertEquals(blocks,draw(realm,7), "Clipped a rib or a stair at a chunk seam");
			assertFalse(blocks.containsKey(center), "Keep the original force floor at the spawn");
			for (int u=-18;u<=18;u++) for (int v=-18;v<=18;v++) {
				if (Math.min(Math.abs(u),Math.abs(v))>1 && u*u+v*v>49) continue;
				for (int y=1;y<=4;y++) assertNull(blocks.get(center.offset(u,y,v)), "Obstructed approach or summon");
			}
			for (int[] rib : new int[][]{{-13,-5},{13,5},{11,-10},{-10,10}}) {
				for (int y=1;y<=3;y++) assertNotNull(blocks.get(center.offset(rib[0],y,rib[1])));
			}
			for (int i : new int[]{-4,4}) for (int z=3;z<=10;z++) {
				assertTrue(blocks.get(center.offset(i,-1,z)).getLightEmission()>0);
				assertTrue(blocks.get(center.offset(i,0,z)).is(kind==RealmKind.DARK
						? Blocks.STAINED_GLASS.cyan() : Blocks.STAINED_GLASS.orange()));
			}
		}
	}

	private static Map<BlockPos,BlockState> draw(RealmAtlas realm,int shift) {
		Map<BlockPos,BlockState> blocks = new HashMap<>();
		for (int i=-32+shift;i<64;i+=16) for (int j=-64+shift;j<16;j+=16) {
			int x=i,z=j;
			var land = new RealmLandscape(realm,x,z,(a,b,c,state)->{
				assertTrue(a>=x && a<x+16 && c>=z && c<z+16);
				blocks.put(new BlockPos(a,b,c),state);
			},Blocks.SEA_LANTERN);
			HeraldGround.paint(land,Blocks.COAL_BLOCK.defaultBlockState());
		}
		return blocks;
	}
}
