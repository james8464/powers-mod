package com.powers.realm.worldgen;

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

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static com.powers.realm.worldgen.CinderBank.BASE;
import static com.powers.realm.worldgen.CinderBank.WATER;
import static com.powers.realm.worldgen.CinderBank.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CinderBankTest {
	static {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private final Map<Long,BlockState[]> tiles=new HashMap<>();

	private BlockState at(int x,int y,int z) {
		int a=BASE.getX()+x,b=BASE.getZ()+z;
		var cells=tiles.computeIfAbsent(((long)(a>>4)<<32)|((b>>4)&0xffffffffL),key->{
			var tile=new BlockState[256*64];
			new RealmLandscape(RealmAtlas.BETWEEN,a&~15,b&~15,(i,h,j,s)->{
				if ((a>>4)!=(i>>4) || (b>>4)!=(j>>4)) fail("Crossed chunk boundary");
				if (h>1 && s.is(Blocks.BEDROCK)) fail("Bedrock at "+new BlockPos(i,h,j));
				if (h>=72 && h<136) tile[(h-72)*256+(j&15)*16+(i&15)]=s;
			},Blocks.SEA_LANTERN).paint();
			return tile;
		});
		var value=cells[(y+12)*256+(b&15)*16+(a&15)];
		return value==null?Blocks.AIR.defaultBlockState():value;
	}

	@Test
	void walkFromLandingDownToFordThenUpToTerminal() {
		assertEquals(new BlockPos(-7384,89,-2957),CinderBank.LANDING);
		assertTrue(at(0,5,115).is(Blocks.LODESTONE));
		int steps=0;
		for (int z=117;z>=61;z--) {
			int y=surface(0,z);
			Direction up=surface(0,z+1)>y?Direction.SOUTH:surface(0,z-1)>y?Direction.NORTH:null;
			if (up!=null) steps++;
			for (int x=-3;x<=3;x++) {
				var pos=new BlockPos(x,y,z);
				assertTrue(at(x,y,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
				if (up!=null) {
					var stair=at(x,y+1,z);
					assertTrue(stair.getBlock() instanceof StairBlock,pos::toString);
					assertEquals(up,stair.getValue(StairBlock.FACING));
					assertEquals(Half.BOTTOM,stair.getValue(StairBlock.HALF));
				}
				for (int k=up==null?1:2;k<=8;k++) assertTrue(at(x,y+k,z).isAir(),pos::toString);
			}
		}
		assertEquals(11,steps);
		for (int x=-55;x<=55;x++) for (int z=-47;z<=61;z++) assertEquals(0,surface(x,z));
	}

	@Test
	void springIsContinuousAndStopsShortOfTheAsh() {
		var open=new ArrayDeque<BlockPos>();
		var lake=new HashSet<BlockPos>();
		open.add(new BlockPos(-32,WATER,76));
		while (!open.isEmpty()) {
			var p=open.removeFirst();
			if (!lake.add(p)) continue;
			assertTrue(p.getX()>=-122 && p.getX()<=-12 && p.getZ()>=62 && p.getZ()<130,p::toString);
			assertTrue(at(p.getX(),WATER,p.getZ()).is(Blocks.WATER),p::toString);
			for (var dir:Direction.Plane.HORIZONTAL) {
				var q=p.relative(dir);
				var cap=at(q.getX(),WATER,q.getZ());
				if (cap.is(Blocks.WATER)) open.add(q);
				else assertTrue(cap.isFaceSturdy(EmptyBlockGetter.INSTANCE,q,dir.getOpposite()),q::toString);
			}
		}
		assertTrue(lake.size()>930 && lake.contains(new BlockPos(-99,WATER,96)));
	}

	private static Map<BlockPos,BlockState> grove(int left,int back) {
		var cells=new HashMap<BlockPos,BlockState>();
		for (int x=left;x<=113;x+=16) for (int z=back;z<=121;z+=16) {
			int u=x,v=z;
			CinderWood.paint(new KingdomCanvas(5,u,v,(a,h,b,s)->{
				if (a<u || a>=u+16 || b<v || b>=v+16) fail("Tree crossed chunk border");
				if (Math.abs(a)<=55 && b>=-47 && b<=61) fail("Tree in terminal");
				if (Math.abs(a)<=4 && b>=62 && b<=119) fail("Tree on street");
				if (a>=-77 && a<=113 && b>=-55 && b<=121) cells.put(new BlockPos(a,h,b),s);
			}));
		}
		return cells;
	}

	@Test
	void charAndBirchStayRootedAcrossChunkEdges() {
		var limbs=grove(-80,-64);
		assertEquals(limbs,grove(-84,-56));
		assertTrue(limbs.get(new BlockPos(13,surface(13,98)+1,98)).is(Blocks.BASALT));
		assertTrue(limbs.get(new BlockPos(-13,surface(-13,103)+1,103)).is(Blocks.BIRCH_LOG));
	}
}
