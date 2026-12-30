package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AlpineMillTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Relative to the round turret. Rebuild across the real Red chunk seams.
	private final Map<Integer,BlockState[]> chunks=new HashMap<>();

	private static BlockState[] build(int west,int north) {
		var out=new BlockState[84*256];
		var c=new KingdomCanvas(0,west,north,(x,y,z,s)->{
			if (x<west || x>=west+16 || z<north || z>=north+16) fail("Escaped chunk");
			if (z< -292 || z> -155 || (z< -253 ? x< -393 || x> -313 : x< -417 || x> -307))
				fail("Outside holding at "+x+", "+z);
			if (y>=0) out[256*y+16*(x-west)+z-north]=s;
		});
		for (int x=west;x<west+16;x++) for (int z=north;z<north+16;z++) {
			boolean field=x>=-417 && x<=-307 && z>=-253 && z<=-155;
			boolean handled=AlpineMill.terrain(c,x,z,0,RealmLandscape.hash(x,z));
			if (field!=handled) fail("Field reservation at "+x+", "+z);
			if (x>=-393 && x<=-313 && z>=-292 && z<=-254) c.put(x,32,z,Blocks.GRASS_BLOCK);
		}
		AlpineMill.paint(c);
		return out;
	}

	private BlockState at(int u,int h,int v) {
		int x=u-353,z=v-273,y=h+32;
		int west=((x+8)&~15)-8,north=((z+8)&~15)-8;
		var chunk=chunks.computeIfAbsent(1024*west+north,k->build(west,north));
		var state=chunk[256*y+16*(x-west)+z-north];
		return state==null ? Blocks.AIR.defaultBlockState():state;
	}

	private void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Obstruction at "+x+", "+y+", "+z+" by "+at(x,y,z));
	}

	private void walk(int x,int y,int z) {
		var shape=at(x,y,z).getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("No floor at "+x+", "+y+", "+z);
		clear(x,y+1,z);
		clear(x,y+2,z);
	}

	private void tread(int x,int y,int z,Direction up) {
		var stair=at(x,y,z);
		if (!(stair.getBlock() instanceof StairBlock) || stair.getValue(StairBlock.FACING)!=up
				|| stair.getValue(StairBlock.HALF)!=Half.BOTTOM) fail("Bad stair at "+x+", "+y+", "+z);
		walk(x,y,z);
		clear(x-up.getStepX(),y+2,z-up.getStepZ());
	}

	@Test
	void bothRoadsMeetAtTheStairTowerAndReachTheBakeRoomAndLofts() {
		for (int x=40;x>=-27;x--) walk(x,0,0);
		for (int z=0;z<=19;z++) for (int x=-1;x<=2;x++) walk(x,0,z);
		for (int z=0;z>=-11;z--) walk(20,0,z);
		for (int z=0;z>=-4;z--) walk(5,0,z);
		for (int z=-4;z>=-5;z--) for (int i=0;i<9;i++) tread(4-i,i+1,z,Direction.WEST);
		for (int z=-4;z<=0;z++) walk(-5,9,z);
		for (int z=0;z<=7;z++) walk(-27,0,z);
		assertTrue(at(-27,1,8).is(Blocks.LECTERN));
		assertEquals(Direction.NORTH,at(-27,1,8).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(-28,1,-9).is(Blocks.FURNACE));
		assertTrue(at(-27,1,-9).is(Blocks.SMOKER));
		for (int x=-29;x<=-25;x+=2) {
			assertTrue(at(x,4,-9).is(Blocks.BARREL));
			assertEquals(Direction.SOUTH,at(x,4,-9).getValue(BlockStateProperties.FACING));
		}
		for (int y:new int[]{0,8,16}) {
			for (int x=-32;x<=-23;x++) walk(x,y,-1);
			for (int z=-1;z>=-3;z--) walk(-23,y,z);
			for (int z=-3;z>=-4;z--) for (int i=0;i<8;i++) tread(-24-i,y+1+i,z,Direction.WEST);
			for (int z=-3;z<=-1;z++) walk(-32,y+8,z);
		}
		for (int sign:new int[]{-1,1}) {
			assertTrue(at(-27+12*sign,28,13).is(Blocks.WOOL.red()));
			assertTrue(at(-27,28+12*sign,13).is(Blocks.WOOL.red()));
			assertTrue(at(-27+9*sign,28+3*sign,14).is(AlpineMill.COPPER));
			assertTrue(at(-27-3*sign,28+9*sign,14).is(AlpineMill.COPPER));
		}
	}

	@Test
	void cartsCanReachTheRegistryScalesAndStorehouseWithoutMovingStock() {
		for (int x=-15;x<=40;x++) for (int z=-2;z<=2;z++) walk(x,0,z);
		for (int z=0;z<=19;z++) walk(-2,0,z);
		for (int x=19;x<=21;x++) {
			for (int z=-11;z<0;z++) walk(x,0,z);
			for (int z=1;z<=9;z++) walk(x+1,0,z);
		}
		assertTrue(at(-3,1,-3).is(Blocks.LECTERN));
		assertEquals(Direction.SOUTH,at(-3,1,-3).getValue(BlockStateProperties.HORIZONTAL_FACING));
		assertTrue(at(-5,1,3).is(Blocks.CRAFTING_TABLE));
		assertTrue(at(4,1,3).is(Blocks.SMITHING_TABLE));
		for (int x:new int[]{3,5}) {
			assertTrue(at(x,3,3).is(Blocks.IRON_TRAPDOOR) && at(x,3,3).getValue(BlockStateProperties.HALF)==Half.TOP);
			assertTrue(at(x,4,3).is(Blocks.IRON_CHAIN));
			assertTrue(at(x,5,3).is(AlpineMill.BEAM));
		}
		for (int y=6;y<=7;y++) assertTrue(at(4,y,3).is(Blocks.IRON_CHAIN));
		assertTrue(at(4,8,3).is(AlpineMill.DARK));
		assertTrue(at(26,4,-16).is(Blocks.HAY_BLOCK));
		for (int y=5;y<=7;y++) assertTrue(at(26,y,-16).is(Blocks.IRON_CHAIN));
		assertTrue(at(28,1,-12).is(Blocks.LECTERN));
		walk(27,0,-12);
		walk(-5,9,0);
		assertTrue(at(-6,10,0).is(Blocks.LECTERN));
		for (int x=-5;x<=4;x++) walk(x,9,-1);
	}

	@Test
	void aFourWideRisingPathLeavesTheGalleryBetweenWorkingFields() {
		int prev=0;
		for (int d=1;d<=82;d++) {
			int centre=AlpineHarvest.lane(d),y=AlpineHarvest.grade(d)-32;
			assertTrue(Math.abs(centre-prev)<=1);
			for (int u=centre-1;u<=centre+2;u++) {
				if (y>AlpineHarvest.grade(d-1)-32) tread(u,y,19+d,Direction.SOUTH);
				else walk(u,y,19+d);
			}
			prev=centre;
		}
		int wheat=0,stubble=0;
		for (int u=-49;u<=27;u++) for (int d=7;d<=48;d++) {
			var crop=at(u,1,d+19);
			if (crop.is(Blocks.SHORT_DRY_GRASS)) stubble++;
			if (!crop.is(Blocks.WHEAT)) continue;
			assertTrue(at(u,0,d+19).is(Blocks.FARMLAND));
			var source=at(u-Math.floorMod(u,7)+3,0,d-d%7+22);
			assertTrue(source.is(Blocks.OAK_SLAB) && source.getValue(BlockStateProperties.WATERLOGGED));
			wheat++;
		}
		assertTrue(wheat>500 && stubble>300,"Wheat "+wheat+" stubble "+stubble);
		for (int u:new int[]{6,24}) {
			int v=u==6?92:93;
			int y=0;
			while (y<32 && !at(u,y,v).is(Blocks.SPRUCE_LOG)) y++;
			assertTrue(y<32 && at(u,y-1,v).is(Blocks.ROOTED_DIRT),"Unrooted pine at "+u+", "+v);
			while (y<48 && at(u,y,v).is(Blocks.SPRUCE_LOG)) y++;
			assertTrue(at(u,y,v).is(Blocks.SPRUCE_LEAVES) && at(u,y+1,v).is(Blocks.SPRUCE_LEAVES));
			for (int dx=-1;dx<=1;dx++) assertFalse(at(u+dx,y,v).is(Blocks.SPRUCE_WOOD));
		}
	}

	@Test
	void edgesReturnExactlyToTheAlpineBowl() {
		for (int d=1;d<=99;d++) {
			int y=-(Math.max(0,d-5)+2)/5;
			for (int x:new int[]{-64,46}) {
				assertFalse(at(x,y,19+d).isAir());
				clear(x,y+2,19+d);
			}
		}
	}
}
