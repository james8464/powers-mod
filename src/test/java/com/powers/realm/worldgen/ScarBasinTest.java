package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.powers.realm.worldgen.ScarBasin.CENTRE;
import static com.powers.realm.worldgen.ScarBasin.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ScarBasinTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(int x,int y,int z) {
		int a=(CENTRE.getX()+x)&~15,b=(CENTRE.getZ()+z)&~15;
		var cells=chunks.computeIfAbsent(((long)a<<32)|(b&0xffffffffL),key->{
			var tile=new BlockState[256*192];
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(i,h,j,state)->{
				if ((i&~15)!=a || (j&~15)!=b) fail("Cross-chunk scar");
				if (h>=0 && h<192) tile[h*256+(j-b)*16+i-a]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=cells[y*256+(CENTRE.getZ()+z-b)*16+CENTRE.getX()+x-a];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void clear(int x,int y,int z) {
		for (int i=1;i<=3;i++) if (!at(x,y+i,z).isAir()) fail("Blocked at "+new BlockPos(x,y+i,z));
	}

	private void landing(int x,int y,int z) {
		var pos=new BlockPos(x,y,z);
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
		clear(x,y,z);
	}

	@Test
	void allThreeLanesReachTheBasinUnderTheBrokenCourt() {
		int[][] route={{71,0},{51,0},{51,-23},{32,-23},{32,-12},{16,-12},{16,0},{0,0}};
		for (int lane=-1;lane<=1;lane++) {
			int steps=0;
			for (int i=1;i<route.length;i++) {
				int[] a=route[i-1],b=route[i];
				int dx=Integer.signum(b[0]-a[0]),dz=Integer.signum(b[1]-a[1]);
				for (int j=0;j<Math.abs(a[0]-b[0])+Math.abs(a[1]-b[1]);j++) {
					int x=a[0]+j*dx+lane*dz,z=a[1]+j*dz+lane*dx;
					int h=surface(x,z),next=surface(x+dx,z+dz);
					if (h==next) {
						landing(x,h,z);
						continue;
					}
					assertEquals(h-1,next);
					var stair=at(x,h,z);
					assertTrue(stair.getBlock() instanceof StairBlock,()->"Missing tread "+new BlockPos(x,h,z));
					assertEquals(Half.BOTTOM,stair.getValue(StairBlock.HALF));
					var up=stair.getValue(StairBlock.FACING);
					assertEquals(-dx,up.getStepX());
					assertEquals(-dz,up.getStepZ());
					clear(x,h,z);
					steps++;
				}
			}
			assertEquals(62,steps);
			landing(0,30,lane);
		}
		for (int x=51;x<=63;x++) landing(x,63,-23);
		assertTrue(at(64,65,-24).is(Blocks.IRON_ORE));
		assertTrue(at(64,66,-25).is(Blocks.SHROOMLIGHT));
	}

	@Test
	void theSouthwestRockslideOffersAnUnbrokenScramble() {
		int previous=92;
		for (int x=-56;x<=0;x++) {
			for (int z=Math.min(42,Math.round((1-x)*.75F));z>=Math.round(-x*.75F);z--) {
				int y=surface(x,z);
				assertTrue(previous>=y && previous-y<=1);
				landing(x,y,z);
				previous=y;
			}
		}
		assertEquals(30,previous);
	}

	@Test
	void theHotFaceCoolsToAWalkableLedgeAndTornRootsStayAttached() {
		assertTrue(at(7,48,-52).is(Blocks.MAGMA_BLOCK));
		assertTrue(at(7,49,-52).is(Blocks.DYED_TERRACOTTA.orange()));
		landing(7,49,-52);
		assertTrue(at(7,47,-51).is(Blocks.SHROOMLIGHT));
		landing(7,47,-51);
		assertTrue(at(-38,41,9).is(Blocks.COPPER_ORE));
		assertTrue(at(-15,72,-46).is(Blocks.IRON_ORE));
		assertTrue(at(-36,86,-44).is(Blocks.HANGING_ROOTS));
		assertTrue(at(-36,87,-44).is(Blocks.ROOTED_DIRT));
		assertTrue(at(-36,87,-45).isSolidRender());
		assertTrue(at(-24,73,-43).is(Blocks.DARK_OAK_LOG));
		assertEquals(Direction.Axis.X,at(-24,73,-43).getValue(BlockStateProperties.AXIS));
	}

	@Test
	void ventsAreBuriedAndTheUpperForestReachesTheNativeHills() {
		for (int[] marker:new int[][]{{-28,8},{-138,-49}}) {
			int x=marker[0],z=marker[1],h=surface(x,z);
			assertTrue(at(x,h-1,z).is(Blocks.CAMPFIRE));
			assertTrue(at(x,h,z).is(Blocks.COPPER_GRATE.waxed().exposed()));
			for (var dir:Direction.Plane.HORIZONTAL)
				assertTrue(at(x+dir.getStepX(),h-1,z+dir.getStepZ()).isSolidRender());
		}
		int crown=surface(115,-12)+35;
		assertTrue(at(115,crown,-12).is(Blocks.SPRUCE_LEAVES)
				&& at(115,crown,-12).getValue(BlockStateProperties.PERSISTENT));
		var nativeLand=new RealmLandscape(RealmAtlas.BETWEEN,0,0,(x,y,z,state)->{},Blocks.SEA_LANTERN);
		for (int x:new int[]{-224,-223,223,224}) {
			int y=nativeLand.height(CENTRE.getX()+x,CENTRE.getZ());
			assertTrue(!at(x,y,0).isAir() && at(x,y+2,0).isAir());
		}
	}

	@Test
	void theWholePlazaIsLevelBeforeBuildingAndOnlyTheRemoteSiteIsReplaced() {
		for (int i=-112;i<112;i+=16) for (int j=-112;j<112;j+=16) {
			int wx=i+CENTRE.getX(),wz=j+CENTRE.getZ();
			assertTrue(ScarBasin.paint(new RealmLandscape(RealmAtlas.BETWEEN,wx,wz,(x,y,z,state)->{
				int dx=x-CENTRE.getX(),dz=z-CENTRE.getZ(),d=dx*dx+dz*dz;
				if (state.is(Blocks.MAGMA_BLOCK)) assertTrue(y<surface(dx,dz));
				if (d>=70*70 && d<=105*105 && y>92) fail("Occupied plot "+new BlockPos(dx,y,dz));
			},Blocks.SEA_LANTERN)));
		}
		for (int x=-105;x<=105;x++) for (int z=-105;z<=105;z++) {
			int d=x*x+z*z;
			if (d>=70*70 && d<=105*105) assertEquals(92,surface(x,z));
		}
		var hub=new RealmLandscape(RealmAtlas.BETWEEN,0,-3072,(x,y,z,state)->fail("Altered Hub"),Blocks.SEA_LANTERN);
		assertTrue(!ScarBasin.paint(hub));
	}
}
