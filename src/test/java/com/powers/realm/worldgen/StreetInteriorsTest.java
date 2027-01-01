package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class StreetInteriorsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void allSevenTradesOpenOnTheAvenueAndHaveAnAccessibleLoft() {
		for (var k:ColourKingdom.ALL) {
			var room=new HashMap<BlockPos,BlockState>();
			for(int x=-24;x<=-4;x+=16) for(int z=88;z<=108;z+=16) {
				new RealmLandscape(RealmAtlas.BETWEEN,k.x()+x,k.z()+z,(a,y,b,s)->{
					int u=101+k.z()-b, v=a-k.x()+16;
					if (Math.abs(u)<=7 && v>=-8 && v<=12 && y>=64)
						room.put(new BlockPos(u,y-64,v),s);
				},Blocks.SEA_LANTERN).paint();
			}
			for(int v=1;v<=12;v++) clear(room,0,0,v);
			for(int v=1;v<=6;v++) clear(room,0,6,v);
			for(int u=-4;u<=-3;u++) {
				clear(room,u,0,4);
				for(int y=1;y<=6;y++) {
					assertTrue(room.get(new BlockPos(u,y,4-y)).is(Blocks.SPRUCE_STAIRS),k.id());
					clear(room,u,y,4-y);
				}
				clear(room,u,6,-3);
			}
			var fixture=switch(k) {
				case RED -> Blocks.ANVIL;
				case ORANGE -> Blocks.LOOM;
				case YELLOW -> Blocks.HONEYCOMB_BLOCK;
				case GREEN -> Blocks.POTTED_FERN;
				case BLUE -> Blocks.CARTOGRAPHY_TABLE;
				case INDIGO -> Blocks.CHISELED_COPPER.waxed().exposed();
				case VIOLET -> Blocks.LECTERN;
			};
			assertTrue(room.entrySet().stream().anyMatch(e -> e.getKey().getY()<6 && e.getValue().is(fixture)),k.id());
			assertTrue(room.entrySet().stream().anyMatch(e -> e.getKey().getY()>6 && e.getValue().is(Blocks.CARPET.white())),k.id());
		}
	}

	@Test
	void theEastBankProvidesSevenDistinctRoofsWalkInShopsAndLivingQuarters() {
		var silhouettes=new HashSet<String>();
		var routes=new HashSet<Set<BlockPos>>();
		for (var k:ColourKingdom.ALL) {
			var room=new HashMap<BlockPos,BlockState>();
			for (int x=-8;x<=23;x+=16) for (int z=88;z<=114;z+=16) {
				new RealmLandscape(RealmAtlas.BETWEEN,k.x()+x,k.z()+z,(a,y,b,s)->{
					int u=b-k.z()-108, v=k.x()+16-a;
					if (Math.abs(u)<=6 && v>=-7 && v<=13 && y>=64)
						room.put(new BlockPos(u,y-64,v),s);
				},Blocks.SEA_LANTERN).paint();
			}
			for (int v=1;v<=13;v++) clear(room,0,0,v);
			for (int u=-1;u<=1;u++) clear(room,u,0,13);
			var stair=switch(k) {
				case RED -> Blocks.POLISHED_ANDESITE_STAIRS;
				case ORANGE -> Blocks.SMOOTH_SANDSTONE_STAIRS;
				case YELLOW -> Blocks.OAK_STAIRS;
				case GREEN -> Blocks.MOSSY_STONE_BRICK_STAIRS;
				case BLUE -> Blocks.WARPED_STAIRS;
				case INDIGO -> Blocks.POLISHED_BLACKSTONE_STAIRS;
				case VIOLET -> Blocks.CHERRY_STAIRS;
			};
			assertTrue(routes.add(walkShop(room,stair,k)),"Repeated stair route in "+k.id());
			var trade=switch(k) {
				case RED -> Blocks.BELL;
				case ORANGE -> Blocks.CLAY;
				case YELLOW -> Blocks.SMOKER;
				case GREEN -> Blocks.BREWING_STAND;
				case BLUE -> Blocks.CARTOGRAPHY_TABLE;
				case INDIGO -> Blocks.BLAST_FURNACE;
				case VIOLET -> Blocks.POTTED_BAMBOO;
			};
			assertTrue(room.entrySet().stream().anyMatch(e->e.getValue().is(trade) && e.getKey().getY()<5),k.id());
			assertTrue(room.entrySet().stream().anyMatch(e->e.getValue().is(Blocks.CARPET.white())
					&& e.getKey().getY()==8),k.id());
			// Compare upper outlines without considering the block palette.
			int[] roof=new int[13];
			room.forEach((pos,block)->{
				int column=pos.getX()+6;
				if (!block.isAir()) roof[column]=Math.max(roof[column],pos.getY());
			});
			assertTrue(silhouettes.add(java.util.Arrays.toString(roof)),k.id());
		}
	}

	// Ascend in the direction of each stair, allowing a turn across a solid
	// landing. Every riser in both lanes and the upstairs gallery must
	// be reachable from the public entrance without jumping or breaking blocks.
	private static Set<BlockPos> walkShop(Map<BlockPos,BlockState> room,Block stair,ColourKingdom kingdom) {
		String city=kingdom.id();
		var treads=new HashSet<BlockPos>();
		room.forEach((pos,state)->{
			if (Math.abs(pos.getX())<=4 && Math.abs(pos.getZ())<=5 && pos.getY()<=6
					&& state.is(stair) && state.getValue(BlockStateProperties.HALF)==Half.BOTTOM)
				treads.add(pos);
		});
		assertEquals(12,treads.size(),city);
		var reached=new HashSet<BlockPos>();
		var visit=new ArrayDeque<BlockPos>();
		visit.add(new BlockPos(0,0,5));
		while (!visit.isEmpty()) {
			var here=visit.remove();
			if (!reached.add(here)) continue;
			for (var dir:Direction.Plane.HORIZONTAL) {
				var next=here.relative(dir);
				if(Math.abs(next.getX())>4 || Math.abs(next.getZ())>5) continue;
				if(treads.contains(next.above())) {
					next=next.above();
					// The map keys are in shop coordinates, but the actual block
					// states retain their world facing. East frontage turns once.
					if(room.get(next).getValue(BlockStateProperties.HORIZONTAL_FACING)!=dir.getClockWise()) continue;
				} else {
					var floor=room.get(next);
					if(floor==null || !floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)) continue;
				}
				if (open(room,next.above()) && open(room,next.above(2))) visit.add(next);
			}
		}
		for(var tread:treads) assertTrue(reached.contains(tread),city+" inaccessible stair "+tread);
		assertTrue(reached.contains(new BlockPos(0,6,4)),city+" inaccessible loft");
		if (kingdom==ColourKingdom.YELLOW) {
			for(int x=-3;x<=-2;x++) {
				assertTrue(room.get(new BlockPos(x,1,-3)).is(Blocks.SMOKER));
				assertTrue(reached.contains(new BlockPos(x,0,-2)),"The kiln loading aisle is blocked");
			}
			assertTrue(room.get(new BlockPos(-1,1,2)).is(Blocks.CRAFTING_TABLE));
			assertTrue(reached.contains(new BlockPos(0,0,2)),"The malt bench is blocked");
		}
		if (kingdom==ColourKingdom.BLUE) {
			assertTrue(room.get(new BlockPos(0,3,-4)).is(Blocks.LODESTONE));
			assertTrue(reached.contains(new BlockPos(0,0,-3)),"The compass station is blocked");
			assertTrue(reached.contains(new BlockPos(-1,0,2)),"The chart desk is blocked");
		}
		if (kingdom==ColourKingdom.INDIGO) {
			assertTrue(room.get(new BlockPos(1,1,-3)).is(Blocks.SMITHING_TABLE));
			assertTrue(reached.contains(new BlockPos(1,0,-2)),"The glassworker's bench is blocked");
			assertTrue(reached.contains(new BlockPos(1,0,1)),"The grinding wheel is blocked");
		}
		if (kingdom==ColourKingdom.VIOLET) {
			for (int z : new int[]{-2,3}) assertTrue(reached.contains(new BlockPos(0,0,z)),"Tea service blocked");
			assertTrue(reached.contains(new BlockPos(3,0,4)),"The tea cabinet obstructs the stair");
			assertTrue(reached.contains(new BlockPos(2,0,-3)),"The brewer cannot reach the stove");
			assertTrue(room.get(new BlockPos(2,1,-4)).is(Blocks.SMOKER));
			assertTrue(room.get(new BlockPos(2,2,-4)).is(Blocks.BREWING_STAND));
			assertEquals(3,room.get(new BlockPos(0,1,-4)).getValue(BlockStateProperties.LEVEL_CAULDRON));
			assertTrue(reached.contains(new BlockPos(-2,6,-3)),"The keeper cannot read the ledger");
			assertTrue(room.get(new BlockPos(-2,7,-4)).is(Blocks.LECTERN));
			assertTrue(room.get(new BlockPos(-2,7,-4)).getValue(LecternBlock.HAS_BOOK));
			assertEquals(Direction.WEST,room.get(new BlockPos(-2,7,-4)).getValue(BlockStateProperties.HORIZONTAL_FACING));
			assertTrue(reached.contains(new BlockPos(3,6,4)),"Drying rack cut off");
			for (var cap : Set.of(new BlockPos(-3,3,-2),new BlockPos(-3,3,3),
					new BlockPos(2,9,-3),new BlockPos(-3,9,4),new BlockPos(-3,3,9),
					new BlockPos(3,3,9),new BlockPos(-5,8,9),new BlockPos(5,8,9))) {
				assertTrue(room.get(cap).is(Blocks.CHERRY_SLAB),cap.toString());
				assertEquals(SlabType.TOP,room.get(cap).getValue(BlockStateProperties.SLAB_TYPE));
				assertTrue(room.get(cap.above()).getLightEmission()>0,cap.toString());
			}
		}
		return treads;
	}

	private static boolean open(Map<BlockPos,BlockState> room,BlockPos pos) {
		var state=room.get(pos);
		return state==null || state.isAir();
	}

	@Test
	void courtsHaveWalkInFrontagesAndDistinctShapesBeforeApplyingTheKingdomPalette() {
		var workshops=new HashSet<BitSet>();
		for (int city=0;city<7;city++) {
			var layouts=new HashSet<BitSet>();
			for (int side=0;side<4;side++) for (boolean east:new boolean[]{false,true}) {
				var room=new HashMap<BlockPos,BlockState>();
				for(int x=-16;x<=0;x+=16) for(int z=-16;z<=0;z+=16) {
					var canvas=new KingdomCanvas(city,x,z,(u,h,v,b)->room.put(new BlockPos(u,h,v),b));
					HouseYards.paint(new KingdomLot(canvas,0,0,0),side,east);
				}
				for (int z=3;z<=5;z++) clear(room,0,0,z);
				var volume=new BitSet();
				room.forEach((pos,state)->{
					int x=pos.getX(),z=pos.getZ();
					assertTrue(Math.abs(x)<=5 && Math.abs(z)<=5);
					if (pos.getY()>0 && !state.isAir()) volume.set((pos.getY()*11+z+5)*11+x+5);
				});
				assertTrue(layouts.add(volume),"Duplicate court in city "+city);
				if(side==0 && east) assertTrue(workshops.add(volume),"Duplicate workshop in city "+city);
			}
		}
	}

	@Test
	void watchRoomsKeepTheWallPassageAndStairLandingsClear() {
		for (int city=0;city<7;city++) for(int r:new int[]{7,8,9}) {
			var writes=new HashSet<BlockPos>();
			for(int x=-16;x<=0;x+=16) for (int z=-16;z<=0;z+=16) {
				var canvas=new KingdomCanvas(city,x,z,(a,b,c,s)->{
					if (!s.isAir()) writes.add(new BlockPos(a,b,c));
				});
				GuardQuarters.fit(new KingdomLot(canvas,0,0,0),r,city);
			}
			assertTrue(writes.stream().noneMatch(v->v.getY()>=13 && v.getY()<=15 && Math.abs(v.getZ())<=1));
			assertTrue(writes.stream().noneMatch(v->Math.abs(v.getX())<=3 && Math.abs(v.getZ())<=4));
		}
	}

	private static void clear(Map<BlockPos,BlockState> room,int x,int y,int z) {
		var pos=new BlockPos(x,y,z);
		var floor=room.get(pos);
		assertNotNull(floor,pos.toString());
		if(!floor.is(Blocks.SPRUCE_STAIRS)) assertTrue(floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos.toString());
		for(int h=1;h<=2;h++) {
			var above=room.get(pos.above(h));
			if (above!=null && !above.isAir()) fail("Blocked by "+above+" at "+pos.above(h));
		}
	}
}
