package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class LensVaultTest {
	private static final Map<BlockPos,BlockState> CELLS=new HashMap<>();

	@BeforeAll
	static void terrain() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (int cx=-16;cx<=16;cx+=16) for (int cz=-3120;cz<=-3104;cz+=16) draw(cx,cz);
	}

	private static void draw(int cx,int cz) {
		new RealmLandscape(RealmAtlas.BETWEEN,cx,cz,StoneFinish.dress(RealmAtlas.BETWEEN,(x,y,z,state)->{
			if (x<cx || x>=cx+16 || z<cz || z>=cz+16) fail("Vault escaped chunk");
			if (y>=53 && y<=68) CELLS.put(new BlockPos(x,y,z),state);
		}),Blocks.SEA_LANTERN).paint();
	}

	private BlockState at(BlockPos p) {
		return CELLS.getOrDefault(p,Blocks.AIR.defaultBlockState());
	}

	private void walk(int x,int y,int z) {
		var p=new BlockPos(x,y,z);
		assertTrue(at(p.below()).isFaceSturdy(EmptyBlockGetter.INSTANCE,p.below(),Direction.UP),p::toString);
		assertTrue(at(p).isAir() && at(p.above()).isAir(),p::toString);
	}

	@Test
	void theLaneBehindThePublicCasesStillLeadsToBothFlights() {
		for (int x=14;x<=20;x++) walk(x,65,-3094);
		for (var k:ColourKingdom.ALL) assertTrue(at(FerryStand.socket(k)).is(FerryStand.wool(k)),k.id());
		assertTrue(at(new BlockPos(20,65,-3093)).is(Blocks.STONE_BRICK_STAIRS));
		assertTrue(at(new BlockPos(19,65,-3098)).is(Blocks.SPRUCE_STAIRS));
		for (int x=14;x<=15;x++) {
			for (int i=0;i<10;i++) {
				var p=new BlockPos(x,64-i,-3095-i);
				assertTrue(at(p).is(Blocks.STONE_BRICK_STAIRS),p::toString);
				assertEquals(Direction.SOUTH,at(p).getValue(StairBlock.FACING));
				for (int n=1;n<=3;n++) assertTrue(at(p.above(n)).isAir(),p::toString);
			}
			for (int z=-3105;z>=-3111;z--) walk(x,55,z);
		}
	}

	@Test
	void everyColourHasARodAndAVisibleProjectionAboveTheCap() {
		var desk=LensVault.DESK;
		assertEquals(new BlockPos(15,54,-3108),desk);
		assertTrue(at(desk).is(LensVault.COUNTER) && at(desk.below()).is(Blocks.GOLD_BLOCK));
		var eye=Vec3.atBottomCenterOf(desk.above()).add(0,1.62,0);
		for (var k:ColourKingdom.ALL) {
			var p=LensVault.socket(k);
			assertEquals(new BlockPos(6+3*k.ordinal(),56,-3112),p);
			assertTrue(at(p.below()).is(Blocks.COBBLESTONE_WALL) && at(p).is(FerryStand.wool(k)),k.id());
			assertTrue(at(p.above()).is(Blocks.SMOOTH_STONE_SLAB));
			assertEquals(SlabType.BOTTOM,at(p.above()).getValue(BlockStateProperties.SLAB_TYPE));
			assertTrue(at(p.above(2)).isAir() && at(p.above(3)).isAir());
			assertTrue(at(p.above(4)).is(Blocks.END_ROD) && !at(p.above(5)).isAir());
			assertEquals(Direction.DOWN,at(p.above(4)).getValue(BlockStateProperties.FACING));
			var image=Vec3.atCenterOf(p.above(2));
			for (int i=0;i<=128;i++) {
				var sight=BlockPos.containing(eye.lerp(image,i/128.));
				assertTrue(at(sight).isAir(),()->k+" obscured at "+sight);
			}
		}
		for (int x=6;x<=24;x++) walk(x,55,-3111);
	}

	@Test
	void theCopperTrailTurnsBehindTheBooksAndEndsAtAnOpenableChest() {
		for (int x=15;x>=4;x--) walk(x,55,-3108);
		walk(4,55,-3109);
		for (int x=4;x>=-1;x--) walk(x,55,-3110);
		var chest=LensVault.CHEST;
		assertEquals(new BlockPos(-2,55,-3110),chest);
		assertTrue(at(chest).is(Blocks.ENDER_CHEST) && at(chest).hasBlockEntity());
		assertTrue(at(chest.above()).isAir());
		assertEquals(Direction.EAST,at(chest).getValue(BlockStateProperties.HORIZONTAL_FACING));
	}
}
