package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CrystalTreasuryTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> cells=new HashMap<>();

	private void paint(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,s)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Treasury escaped its chunk");
			if (y>=64 && y<=74) cells.put(new BlockPos(x,y,z),s);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos pos) {
		return cells.getOrDefault(pos,Blocks.AIR.defaultBlockState());
	}

	private void walk(BlockPos feet) {
		assertTrue(at(feet.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,feet.below(),Direction.UP),feet::toString);
		assertTrue(at(feet).isAir() && at(feet.above()).isAir(),feet::toString);
	}

	private void sightline(BlockPos lens) {
		// Stand in the middle of the through lane. Both low sockets must clear the desk ornaments.
		var eye=Vec3.atBottomCenterOf(CrystalTreasury.DESK.north(4)).add(0,1.62,0);
		for (double edge:new double[]{-.33,0,.33}) {
			var target=Vec3.atCenterOf(lens).add(edge,0,-.55);
			for (int i=1;i<64;i++) {
				var point=BlockPos.containing(eye.lerp(target,i/64.0));
				if (point.equals(lens)) break;
				assertTrue(at(point).isAir(),()->lens+" hidden by "+at(point)+" at "+point);
			}
		}
	}

	@Test
	void theSevenLensesMeetAcrossFourChunksAndTheLaneStillRunsThrough() {
		for (int x=-32;x<=-16;x+=16) for (int z=-3088;z<=-3072;z+=16) paint(x,z);
		var desk=CrystalTreasury.DESK;
		assertEquals(new BlockPos(-18,65,-3072),desk);
		assertTrue(at(desk).is(CrystalTreasury.COUNTER) && at(desk.below()).is(Blocks.GOLD_BLOCK));
		walk(desk.north());
		var chest=CrystalTreasury.CHEST;
		assertTrue(at(chest).is(Blocks.ENDER_CHEST) && at(chest.above()).isAir());
		assertEquals(Direction.SOUTH,at(chest).getValue(BlockStateProperties.HORIZONTAL_FACING));
		walk(chest.south());
		var glass=new HashSet<BlockState>();
		for (var k:ColourKingdom.ALL) {
			var pos=CrystalTreasury.socket(k);
			assertEquals(-15-k.ordinal(),pos.getX());
			assertEquals(-3070,pos.getZ());
			assertTrue(at(pos).is(CrystalTreasury.lens(k)) && at(pos.below()).is(CrystalTreasury.COUNTER),k.id());
			assertTrue(at(pos.north()).isAir() && at(pos.south()).is(Blocks.OCHRE_FROGLIGHT),k.id());
			assertTrue(glass.add(at(pos)),k.id());
			sightline(pos);
		}
		for (int x=-4;x<=4;x++) {
			int centre=x>=2?-2:x<=-2?-4:-3;
			for (int step=-1;step<=1;step++) walk(desk.offset(x,0,centre+step));
			if (Math.abs(x)==4) assertTrue(at(desk.offset(x,1,1)).is(Blocks.GLASS_PANE));
		}
		// The neighbouring Violet station's reading stool, counter and bookcase.
		assertTrue(at(desk.offset(-5,0,-8)).is(Blocks.CHERRY_SLAB));
		assertTrue(at(desk.offset(-6,0,-8)).is(Blocks.CHERRY_PLANKS));
		assertTrue(at(desk.offset(-7,3,-8)).is(Blocks.BOOKSHELF));
		// The nearby Indigo compass and the living trading post retain their original footing.
		var indigo=new BlockPos(ColourKingdom.HUB_X-14,64,ColourKingdom.HUB_Z);
		assertTrue(at(indigo).is(Blocks.CUT_COPPER.waxed().exposed()));
		walk(indigo.above());
		walk(new BlockPos(ColourKingdom.HUB_X-14,65,ColourKingdom.HUB_Z-23));
	}
}
