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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Exercise the lanes after the south gate, both bridge passes and the riverbank are complete. */
class SwordGateTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState[]> tiles=new HashMap<>();

	private BlockState[] tile(BlockPos origin) {
		int a=origin.getX(), b=origin.getZ();
		var states=new BlockState[72*256];
		var painter=StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			if (x<a || x>=a+16 || z<b || z>=b+16) fail("Escaped chunk at "+origin);
			if (y>=62 && y<134) states[(y-62)*256+(x-a)*16+z-b]=state;
		});
		new RealmLandscape(RealmAtlas.BETWEEN,a,b,painter,Blocks.SEA_LANTERN).paint();
		return states;
	}

	private BlockState at(int x,int h,int z) {
		int a=x+ColourKingdom.YELLOW.x(), b=z+ColourKingdom.YELLOW.z();
		var states=tiles.computeIfAbsent(new BlockPos(a&~15,0,b&~15),this::tile);
		var state=states[(h+2)*256+(a&15)*16+(b&15)];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	private void walk(int x,int y,int z) {
		if(!at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP)
				|| !at(x,y+1,z).isAir() || !at(x,y+2,z).isAir())
			fail("Broken path at "+new BlockPos(x,y,z));
	}

	@Test
	void bellHasFourApproachesAndBothSignsCanBeReachedWithoutJumping() {
		assertTrue(at(5,0,251).is(Blocks.GOLD_BLOCK) && at(5,1,251).is(Blocks.BELL));
		for (int s:new int[]{-1,1}) {
			walk(5+s,0,251);
			walk(5,0,251+s);
			for(int z=240;z<=276;z++) walk(4*s,0,z);
			for(int x=12;x<=14;x++) for(int z=224;z<=241;z++) walk(s*x,0,z);
			assertTrue(at(s*13,0,236).is(Blocks.CHISELED_STONE_BRICKS));
			for(int z=240;z<=269;z++) walk(s*8,0,z);
			for(int x=6;x<=9;x++) walk(s*x,0,251);
			for(int z:new int[]{252,265})
				assertTrue(at(s*8,10,z).isSolidRender() && at(s*8,11,z).is(Blocks.STONE_BRICK_SLAB));
			assertTrue(at(s*16,-2,258).is(Blocks.WATER));
		}
		for(int x=-13;x<=13;x++) walk(x,0,240);
		// A player leaving the southern end of the bridge can see the blade over the road.
		for(int z=241;z<=276;z++) for(int y=3;y<=44;y++)
			assertTrue(at(0,y,z).isAir(),"Centre hidden at "+y+", "+z);
		assertTrue(at(0,12,236).is(Blocks.GOLD_BLOCK));
		assertTrue(at(0,43,240).is(Blocks.OCHRE_FROGLIGHT));
		assertTrue(at(0,67,235).is(Blocks.GOLD_BLOCK));
		for (int x=-24;x<=24;x++) walk(x,12,229);
	}

	@Test
	void campTrailDescendsToBothTentsAndTheFieldKitchen() {
		for(int x=-6;x>=-12;x--) walk(x,2,291);
		for(int x:new int[]{-13,-25}) {
			int z=x==-13?291:295, y=x==-13?2:1;
			assertTrue(at(x,y,z).is(Blocks.COBBLESTONE_STAIRS));
			assertEquals(Direction.EAST,at(x,y,z).getValue(StairBlock.FACING));
			assertTrue(at(x,y+1,z).isAir() && at(x,y+2,z).isAir());
		}
		for(int x=-14;x>=-17;x--) walk(x,1,292);
		walk(-14,1,291);
		walk(-17,1,293);
		for(int x=-18;x>=-24;x--) walk(x,1,294);
		walk(-18,1,293);
		walk(-24,1,295);
		for(int z=284;z<=294;z++) walk(-20,1,z);
		for(int z=292;z<=304;z++) walk(-16,1,z);
		for(int x=-26;x>=-29;x--) walk(x,0,295);
		assertTrue(at(-19,2,282).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(-17,2,305).is(Blocks.WATER_CAULDRON));
		assertTrue(at(-30,1,296).is(Blocks.SMOKER));
	}
}
