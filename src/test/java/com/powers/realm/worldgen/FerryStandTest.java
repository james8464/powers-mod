package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class FerryStandTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void draw(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Ferry court escaped its chunk");
			if (y>=64 && y<=70) cells.put(new BlockPos(x,y,z),state);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return cells.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos feet) {
		assertTrue(at(feet.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,feet.below(),Direction.UP),feet::toString);
		assertTrue(at(feet).isAir() && at(feet.above()).isAir(),feet::toString);
	}

	private void step(int x,int z,Direction up) {
		var p=new BlockPos(x,65,z);
		assertTrue(at(p).is(Blocks.STONE_BRICK_STAIRS),p::toString);
		assertEquals(up,at(p).getValue(StairBlock.FACING));
		assertTrue(at(p.above()).isAir() && at(p.above(2)).isAir());
	}

	@Test
	void allSevenFacesLookIntoTheYardAndTheLaneContinuesToTheStalls() {
		for (int cx:new int[]{0,16}) for (int cz:new int[]{-3104,-3088}) draw(cx,cz);
		var colours=new HashSet<BlockState>();
		var eye=new Vec3(19.5,66.62,-3083.5);
		for (var k:ColourKingdom.ALL) {
			var p=FerryStand.socket(k);
			assertTrue(at(p).is(FerryStand.wool(k)) && colours.add(at(p)),k.id());
			assertTrue(at(p.below()).is(Blocks.COBBLESTONE_WALL));
			assertTrue(at(p.above()).is(Blocks.SMOOTH_STONE_SLAB));
			assertEquals(SlabType.BOTTOM,at(p.above()).getValue(BlockStateProperties.SLAB_TYPE));
			var face=FerryStand.face(k);
			walk(p.relative(face).below());
			walk(p.relative(face,2).below());
			var target=Vec3.atCenterOf(p).relative(face,.51);
			for (int i=0;i<=128;i++) {
				var sight=BlockPos.containing(eye.lerp(target,i/128.0));
				assertTrue(at(sight).isAir(),()->k+" blocked at "+sight);
			}
		}
		for (int x=17;x<=21;x++) {
			walk(new BlockPos(x,65,-3087));
			step(x,-3088,Direction.NORTH);
		}
		for (int z=-3089;z>=-3092;z--) walk(new BlockPos(20,66,z));
		step(20,-3093,Direction.SOUTH);
		walk(new BlockPos(20,65,-3094));
		// Orange’s trader, Red’s road and the adjoining station retain their own space.
		walk(new BlockPos(22,65,-3088));
		for (int z=-3088;z>=-3093;z--) walk(new BlockPos(12,65,z));
		assertTrue(at(new BlockPos(19,65,-3098)).is(Blocks.SPRUCE_STAIRS));
		assertTrue(at(new BlockPos(26,65,-3096)).is(Blocks.CHISELED_TUFF_BRICKS));
	}
}
