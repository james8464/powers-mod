package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KingdomStreetTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<Long, Block[]> tiles = new HashMap<>();

	@Test
	void allApproachesReachTheirWatchAndBothTradeCounters() {
		for (var kingdom : ColourKingdom.ALL) {
			Block work = switch (kingdom) {
				case RED -> Blocks.GRINDSTONE;
				case ORANGE -> Blocks.LOOM;
				case YELLOW -> Blocks.COMPOSTER;
				case GREEN -> Blocks.FLETCHING_TABLE;
				case BLUE -> Blocks.BARREL;
				case INDIGO -> Blocks.CARTOGRAPHY_TABLE;
				case VIOLET -> Blocks.BREWING_STAND;
			};
			for (int side=0; side<4; side++) {
				for (int d=86; d<=240; d++) {
					for (int u=-2; u<=2; u++) clear(kingdom,side,u,d);
				}
				for (int u=3; u<=6; u++) {
					clear(kingdom,side,-u,124);
					clear(kingdom,side,u,135);
					clear(kingdom,side,u,201);
					if (u<=5) clear(kingdom,side,u,218);
				}
				assertSame(work,block(kingdom,side,-7,1,124));
				assertSame(work,block(kingdom,side,7,1,201));
			}
			tiles.clear();
		}
	}

	private void clear(ColourKingdom kingdom, int side, int x, int z) {
		Block floor = block(kingdom,side,x,0,z);
		if (floor==null || !floor.defaultBlockState().isSolidRender()) fail("Floor " + kingdom+" "+side+" "+x+","+z);
		for (int y=1; y<=2; y++) {
			Block above = block(kingdom,side,x,y,z);
			if (above!=null && !above.defaultBlockState().isAir() && !(above instanceof net.minecraft.world.level.block.NetherPortalBlock))
				fail(kingdom+" "+side+" "+x+","+z+" blocked by "+above);
		}
	}

	private Block block(ColourKingdom kingdom, int side, int x, int y, int z) {
		for (int n=0; n<side; n++) {
			int prev=x;
			x=-z;
			z=prev;
		}
		int wx=kingdom.x()+x, wz=kingdom.z()+z;
		int west=wx & ~15, north=wz & ~15;
		long tile = ((long)west << 32) | (north & 0xffffffffL);
		var blocks = tiles.computeIfAbsent(tile, ignored -> {
			Block[] data = new Block[768];
			new RealmLandscape(RealmAtlas.BETWEEN,west,north,(u,v,w,state) -> {
				int layer = v-RealmLandscape.FLOOR;
				if (layer>=0 && layer<3) data[layer*256+(u-west)*16+w-north]=state.getBlock();
			}, Blocks.SEA_LANTERN).paint();
			return data;
		});
		return blocks[y*256+(wx-west)*16+wz-north];
	}
}
