package com.powers.realm.worldgen;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import static com.powers.realm.worldgen.RiverWorks.YARD;
import static com.powers.realm.worldgen.RiverWorks.lane;
import static com.powers.realm.worldgen.RiverWorks.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RiverWorksTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> chunks=new HashMap<>();

	private BlockState at(int x,int y,int z) {
		int a=(YARD.getX()+x)&~15,b=(YARD.getZ()+z)&~15;
		var cells=chunks.computeIfAbsent(((long)a<<32)|(b&0xffffffffL),key->{
			var tile=new BlockState[256*200];
			new RealmLandscape(RealmAtlas.BETWEEN,a,b,StoneFinish.dress(RealmAtlas.BETWEEN,(i,h,j,state)->{
				if ((i&~15)!=a || (j&~15)!=b) fail("Outside river tile");
				if (h>=0 && h<200) tile[h*256+(j-b)*16+i-a]=state;
			}),Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var state=cells[y*256+(YARD.getZ()+z-b)*16+YARD.getX()+x-a];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void walk(int x,int y,int z,Direction up) {
		var pos=new BlockPos(x,y,z);
		assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),
				()->"No support "+pos+" "+at(x,y,z));
		if (up!=null) {
			var step=at(x,y+1,z);
			assertTrue(step.getBlock() instanceof StairBlock && step.getValue(StairBlock.FACING)==up
					&& step.getValue(StairBlock.HALF)==Half.BOTTOM,()->"Missing tread above "+pos+" "+step);
		}
		for (int i=up==null?1:2;i<=3;i++) {
			var state=at(x,y+i,z);
			if (!state.getCollisionShape(EmptyBlockGetter.INSTANCE,pos.above(i)).isEmpty() || !state.getFluidState().isEmpty())
				fail("Blocked at "+pos.above(i)+" "+state);
		}
	}

	private static int path(int z) {
		return z>=65 && z<=103?RiverFootway.deck(z):RiverWorks.track(z);
	}

	@Test void fromTheReturnStoneToTheTentsAndUpToTheArch() {
		assertEquals(new BlockPos(-6496,94,-2930),RiverWorks.LANDING);
		assertTrue(at(8,94,142).is(Blocks.LODESTONE));
		int stairs=0;
		for (int z=-57;z<=144;z++) {
			if (z>-32 && z<32) continue;
			int y=path(z);
			assertTrue(Math.abs(y-path(z-1))<=1 && Math.abs(lane(z)-lane(z-1))<=1);
			Direction facing=path(z-1)>y?Direction.NORTH:path(z+1)>y?Direction.SOUTH:null;
			if (facing!=null) stairs++;
			for (int x=-2;x<=2;x++) walk(lane(z)+x,y,z,facing);
		}
		assertEquals(30,stairs);
	}

	@Test void lookoutHasCoverAndAClearWayBackDown() {
		assertEquals(new BlockPos(-6530,98,-3032),RiverWorks.COVER);
		assertTrue(at(-26,98,40).is(Blocks.MOSSY_STONE_BRICKS));
		for (int x=-26;x<=-3;x++) for (int z=45;z<=47;z++)
			walk(x,86+(-x-2)/2,z,x%2!=0?Direction.WEST:null);
		for (int x=-27;x<=-25;x++) for (int z=39;z<=44;z++) walk(x,98,z,null);
		assertTrue(at(-26,99,38).is(Blocks.MOSSY_COBBLESTONE_SLAB));
	}

	@Test void clearWaterAndNoPierAcrossTheMiddleBay() {
		for (int x=-16;x<=-2;x++) for (int z=82;z<=86;z++) {
			assertTrue(at(x,78,z).is(Blocks.WATER));
			for (int y=79;y<82;y++) assertTrue(at(x,y,z).isAir());
		}
		for (int x=-37;x<=37;x++) for (int z=-111;z<=-57;z++) assertEquals(92,surface(x,z));
		for (int x=-60;x<=60;x++) for (int z=-32;z<=32;z++) assertEquals(86,surface(x,z));
	}

	@Test void oldSkylineAndNewRockBridgeStaySeparate() {
		assertTrue(at(-68,132,-146).isAir());
		assertFalse(at(-68,157,-146).isAir());
		assertTrue(at(-68,190,-146).isAir());
		var old=ScarBasin.CENTRE;
		assertFalse(RiverWorks.woodland(old.getX(),old.getZ()));
		assertFalse(RiverWorks.paint(new RealmLandscape(RealmAtlas.BETWEEN,old.getX(),old.getZ(),
				(x,y,z,state)->fail("Altered old crater"),Blocks.SEA_LANTERN)));
	}
}
