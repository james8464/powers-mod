package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CinderStairTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState[]> tiles=new HashMap<>();

	private BlockState[] paint(BlockPos tile) {
		var cells=new BlockState[66*256];
		int x0=tile.getX(), z0=tile.getZ();
		new RealmLandscape(RealmAtlas.BETWEEN,x0,z0,(x,y,z,state)-> {
			if (x<x0 || x>=x0+16 || z<z0 || z>=z0+16) fail("Clipping failure "+tile);
			if (y>=7 && y<=72) cells[(y-7)*256+(x-x0)*16+z-z0]=state;
		},Blocks.SEA_LANTERN).paint();
		return cells;
	}

	private BlockState at(int x,int h,int z) {
		int a=ColourKingdom.YELLOW.x()+x,b=ColourKingdom.YELLOW.z()+z;
		var cells=tiles.computeIfAbsent(new BlockPos(a&~15,0,b&~15),this::paint);
		var block=cells[(h+57)*256+(a&15)*16+(b&15)];
		return block==null ? Blocks.AIR.defaultBlockState() : block;
	}

	private void walk(int x,int y,int z,Direction uphill) {
		BlockState step=at(x,y,z);
		if (uphill==null ? !step.isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP)
				: !(step.getBlock() instanceof StairBlock) || step.getValue(StairBlock.FACING)!=uphill)
			fail("Expected "+uphill+" tread at "+new BlockPos(x,y,z)+", got "+step);
		for (int i=1;i<=3;i++) if (!at(x,y+i,z).isAir()) fail("Blocked at "+new BlockPos(x,y+i,z));
	}

	@Test
	void walkFromThePalaceToTheCourtInBothDirections() {
		for (int x=0;x<=12;x++) walk(x,0,71,null);
		assertTrue(at(10,1,69).is(Blocks.GOLD_BLOCK));
		assertTrue(at(16,1,68).is(Blocks.DARK_OAK_STAIRS));
		for (int i=0;i<11;i++) for (int z=70;z<=72;z++) walk(13+i,-i,z,Direction.WEST);
		for (int z : new int[]{69,73}) {
			assertTrue(at(19,-2,z).is(Blocks.CHISELED_TUFF_BRICKS),"Unfinished pier at "+z);
			assertTrue(at(20,-2,z).is(Blocks.STONE_BRICKS),"Missing ceiling edge at "+z);
			assertTrue(at(21,-2,z).is(Blocks.TUFF_BRICKS),"Unlined stair cut at "+z);
		}
		assertTrue(at(28,-6,75).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		for (int x=24;x<=27;x++) walk(x,-11,71,null);
		for (int n=1;n<=4;n++) {
			boolean south=n%2==1;
			int x=south ? 27 : 17, dir=south ? 1 : -1;
			for (int i=-2;i<=2;i++) {
				for (int j=6;j<=10;j++) {
					walk(x+i,-11*n,81-j*dir,null);
					walk(x+i,-11*(n+1),81+j*dir,null);
				}
				for (int j=0;j<11;j++)
					walk(x+i,-11*n-j,81+(j-5)*dir,south ? Direction.NORTH : Direction.SOUTH);
			}
			for (int u=17;u<=27;u++) walk(u,-11*(n+1),81+10*dir,null);
		}
		for (int x=0;x<=17;x++) walk(x,-55,71,null);
		for (int z=54;z<=71;z++) for (int x=-2;x<=2;x++) walk(x,-55,z,null);
		for (int y=-54;y<=-46;y++) assertTrue(at(0,y,55).isAir());
		assertTrue(at(0,-55,55).is(Blocks.GOLD_BLOCK));
	}

	@Test
	void eachLandingReachesItsOwnWatchRoomAboveTheSealedShaft() {
		for (int x=27;x<=40;x++) {
			walk(x,-11,71,null);
			walk(x,-33,71,null);
		}
		for (int x=2;x<=17;x++) {
			walk(x,-22,91,null);
			walk(x,-44,91,null);
		}
		assertTrue(at(47,-7,72).is(Blocks.GOLD_BLOCK));
		assertTrue(at(1,-21,91).is(Blocks.LECTERN));
		assertTrue(at(47,-32,68).is(Blocks.WOOL.yellow()));
		assertTrue(at(47,-30,68).is(Blocks.SPRUCE_PLANKS));
		assertTrue(at(45,-31,69).is(Blocks.LADDER));
		assertTrue(at(4,-43,83).is(Blocks.ANVIL));
		for (int x=13;x<=31;x++) for (int z=68;z<=94;z++) {
			assertTrue(at(x,-57,z).is(Blocks.BEDROCK),"Missing foundation");
			assertTrue(!at(x,-29,z).is(Blocks.BEDROCK),"Obsolete seam inside stairwell");
		}
	}
}
