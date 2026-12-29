package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.ColourKingdom.*;
import static org.junit.jupiter.api.Assertions.*;

/** Inspect final block states after every layer of the real Middleworld painter has run. */
class KingdomTerrainTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private record Tile(int x, int z) {
		Block[] paint() {
			var blocks = new Block[256*3];
			new RealmLandscape(RealmAtlas.BETWEEN,x,z,(wx,y,wz,state) -> {
				if (wx < x || wx >= x+16 || wz < z || wz >= z+16) fail("Painter crossed tile at " + this);
				if (y >= 64 && y <= 66) blocks[(y-64)*256+(wx-x)*16+wz-z] = state.getBlock();
			}, Blocks.SEA_LANTERN).paint();
			return blocks;
		}
	}

	private final Map<Tile,Block[]> tiles = new HashMap<>();

	private Block walk(int x, int z) {
		var tile = new Tile(x & ~15, z & ~15);
		Block[] blocks = tiles.computeIfAbsent(tile,Tile::paint);
		int index = (x & 15)*16 + (z & 15);
		var floor = blocks[index];
		if (floor == null || !floor.defaultBlockState().isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP))
			fail("Unsafe floor at " + x + ", " + z);
		for (int i = 1; i <= 2; i++) {
			Block obstacle = blocks[index+256*i];
			if (obstacle != null && !obstacle.defaultBlockState().isAir() && !(obstacle instanceof net.minecraft.world.level.block.NetherPortalBlock))
				fail("No standing room at " + x + ", " + z + " because of " + obstacle);
		}
		return floor;
	}

	private void pad(int x, int z) {
		assertSame(Blocks.LODESTONE,walk(x,z));
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) walk(x+dx,z+dz);
	}

	@Test
	void terracesKeepRoofsLevelAndRoadsClimbable() {
		for (var k : ALL) {
			int i = k.ordinal();
			for (int x=-217;x<=217;x++) for (int z=-217;z<=217;z++) {
				int h = KingdomLandscape.terrace(i,x,z);
				if (Math.min(Math.abs(x),Math.abs(z))<=24 || Math.max(Math.abs(x),Math.abs(z))<=86)
					assertEquals(0,h);
				assertTrue(Math.abs(h-KingdomLandscape.terrace(i,x+1,z))<=1);
				assertTrue(Math.abs(h-KingdomLandscape.terrace(i,x,z+1))<=1);
			}
			for (int x : new int[]{-187,-123,-48,48,123,187})
				for (int z : new int[]{-187,-123,-48,48,123,187}) {
					int h=KingdomLandscape.terrace(i,x,z);
					for(int u=-21;u<=21;u++) for(int v=-21;v<=21;v++)
						assertEquals(h,KingdomLandscape.terrace(i,x+u,z+v));
				}
		}
	}

	@Test
	void sevenSpokesAndTheWhiteRoadHaveClearApproachesAndNineUsableLandingCells() {
		assertNotSame(Blocks.LODESTONE,walk(HUB_X,HUB_Z+16));
		pad(HUB_X,HUB_Z+52);
		for (int z = 10; z <= 52; z++) walk(HUB_X,HUB_Z+z);
		for (var k : ALL) {
			pad(HUB_X+k.gateX(),HUB_Z+k.gateZ());
			int dx = Integer.signum(k.gateX()), dz = Integer.signum(k.gateZ());
			int distance = Math.max(Math.abs(k.gateX()),Math.abs(k.gateZ()));
			for (int i = 12; i <= distance; i++) {
				walk(HUB_X+i*dx,HUB_Z+i*dz);
				if (dx*dz != 0 && i < distance) walk(HUB_X+(i+1)*dx,HUB_Z+i*dz);
			}
		}
	}

	@Test
	void everyCityPortalOpensOntoAnUnbrokenWalkFromPalaceToMoatBridge() {
		for (var k : ALL) {
			pad(k.x(),k.z()+RETURN_Z);
			for (int z = 82; z <= 276; z++) for (int x = -2; x <= 2; x++) walk(k.x()+x,k.z()+z);
		}
	}
}
