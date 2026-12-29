package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CinderCourtTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	// Only materialise the tiles being walked. Keep the old bedrock seam and solid
	// ground unless the court explicitly cuts through them.
	private final Map<Integer,BlockState[]> tiles=new HashMap<>();

	private BlockState at(int x,int y,int z) {
		int west=((x+8)&~15)-8,north=((z+8)&~15)-8;
		var cells=tiles.computeIfAbsent(west*1024+north,k->{
			var tile=new BlockState[112*256];
			CinderCourt.paint(new KingdomCanvas(2,west,north,(a,h,b,s)->{
				if (a<west || a>=west+16 || b<north || b>=north+16) fail("Crossed a chunk seam");
				if (Math.abs(a)>64 || b< -84 || b>54 || h< -115 || h> -4) fail("Outside court at "+a+", "+h+", "+b);
				tile[(h+115)*256+(a-west)*16+b-north]=s;
			}));
			return tile;
		});
		var s=cells[(y+115)*256+(x-west)*16+z-north];
		if (s!=null) return s;
		return (y< -29 ? Blocks.AIR : y==-29 ? Blocks.BEDROCK : Blocks.STONE).defaultBlockState();
	}

	private void clear(int x,int y,int z) {
		if (!at(x,y,z).isAir()) fail("Obstruction at "+x+", "+y+", "+z+" by "+at(x,y,z));
	}

	private void walk(int x,int y,int z) {
		var shape=at(x,y,z).getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
		if (shape.isEmpty() || shape.max(Direction.Axis.Y)!=1) fail("Lost footing at "+x+", "+y+", "+z);
		clear(x,y+1,z);
		clear(x,y+2,z);
	}

	private void stair(int x,int y,int z,Direction up) {
		var s=at(x,y,z);
		if (!(s.getBlock() instanceof StairBlock) || s.getValue(StairBlock.FACING)!=up
				|| s.getValue(StairBlock.HALF)!=Half.BOTTOM) fail("Bad flight at "+x+", "+y+", "+z+" "+s);
		walk(x,y,z);
		clear(x,y+2,z-up.getStepZ());
	}

	@Test
	void bothProcessionsLeadToTheSameThreeWideBridgeAndTheSeat() {
		for (int z=54;z>=39;z--) for (int x=-2;x<=2;x++) walk(x,-55,z);
		for (int sign:CinderCourt.SIDES) {
			for (int i=0;i<=11;i++) walk(i*sign,-55,41);
			for (int z=40;z>=36;z--) walk(11*sign,-55,z);
			for (int i=0;i<15;i++) for (int x=9;x<=13;x++) stair(sign*x,-54+i,35-i,Direction.NORTH);
			for (int z=20;z>=16;z--) walk(11*sign,-40,z);
			for (int x=11;x>=0;x--) walk(sign*x,-40,16);
		}
		for (int z=16;z>=-41;z--) for (int x=-1;x<=1;x++) walk(x,-40,z);
		for (int z=-32;z<=12;z++) for (int s:CinderCourt.SIDES) clear(s*2,-40,z);
		for (int i=0;i<12;i++) for (int x=-4;x<=4;x++) stair(x,-39+i,-42-i,Direction.NORTH);
		for (int z=-54;z>=-62;z--) for (int x=-2;x<=2;x++) walk(x,-28,z);
		stair(0,-27,-63,Direction.NORTH);
		for (int z=-64;z>=-66;z--) walk(0,-27,z);
		walk(0,-26,-67);
		assertTrue(at(0,-40,-10).is(Blocks.LODESTONE));
		assertTrue(at(0,-28,-61).is(Blocks.NOTE_BLOCK));
		for (int s:CinderCourt.SIDES) assertTrue(at(s,-28,-61).is(Blocks.STAINED_GLASS.orange()));
		assertTrue(at(0,-16,-75).is(CinderCourt.LIGHT));
	}

	@Test
	void eitherSideOfTheSpanHasDeepWaterAndAContinuousReturnThroughAllSixCells() {
		for (int sign:CinderCourt.SIDES) {
			for (int z=-32;z<=12;z++) {
				for (int y=-40;y>=-95;y--) clear(sign*3,y,z);
				for (int y=-96;y>=-100;y--) assertTrue(at(sign*3,y,z).is(Blocks.WATER));
				for (int x=4;x<=15;x++) assertTrue(at(sign*x,-96,z).is(Blocks.WATER));
				walk(sign*16,-96,z);
			}
			for (int x=16;x<=19;x++) walk(sign*x,-96,9);
			for (int i=0;i<42;i++) stair(sign*19,-95+i,8-i,Direction.NORTH);
			for (int x=19;x<=23;x++) walk(sign*x,-54,-34);
			walk(sign*23,-54,-33);
			for (int i=0;i<14;i++) stair(sign*23,-53+i,-32+i,Direction.SOUTH);
			for (int x=23;x<=28;x++) walk(sign*x,-40,-18);
			for (int z=-18;z>=-23;z--) walk(sign*28,-40,z);
			for (int x=28;x<=37;x++) walk(sign*x,-40,-23);
			for (int z=-23;z<=14;z++) walk(sign*37,-40,z);
			for (int z:new int[]{-23,-7,9}) for (int x=37;x<=45;x++) walk(sign*x,-40,z);
			for (int x=37;x>=0;x--) walk(sign*x,-40,14);
		}
	}

	@Test
	void theRealCapitalKeepsItsThroneAndTheTwoMarkersBelowIt() {
		var k=ColourKingdom.YELLOW;
		for (int z:new int[]{-61,-10,54}) {
			BlockState[] column=new BlockState[384];
			new RealmLandscape(RealmAtlas.BETWEEN,k.x()&~15,(k.z()+z)&~15,(a,y,b,state)->{
				if (a==k.x() && b==k.z()+z) column[y+64]=state;
			},Blocks.SEA_LANTERN).paint();
			assertTrue(column[128]!=null && !column[128].isAir());
			int floor=z==-61 ? -28 : z==-10 ? -40 : -55;
			assertEquals(z==-61 ? Blocks.NOTE_BLOCK : z==-10 ? Blocks.LODESTONE : Blocks.GOLD_BLOCK,
					column[floor+128].getBlock());
			boolean sealed=false;
			for (int i=13;i<floor+128;i++) if (column[i]!=null && column[i].is(Blocks.BEDROCK)) sealed=true;
			assertTrue(sealed);
		}
	}
}
