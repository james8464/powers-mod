package com.powers.realm.worldgen;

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
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Walk the completed south gallery from its ladder, including the last turn
 * under a roof. Coordinates are relative to the civic building, not the city. */
class GuildLoftsTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void sevenTradesCanBeReachedWithoutBreakingTheWalls() {
		for (int city=0;city<7;city++) {
			var rooms=draw(city);
			var reachable=walk(rooms,new BlockPos(-13,20,-4));
			var ladder=new BlockPos(-13,20,-4);
			assertTrue(rooms.get(ladder).is(Blocks.LADDER) && open(rooms,ladder.above())
					&& open(rooms,ladder.above(2)),city+" upper ladder exit");
			var purpose=switch (city) {
				case 0 -> Blocks.BLAST_FURNACE;
				case 1 -> Blocks.BELL;
				case 2 -> Blocks.GRINDSTONE;
				case 3 -> Blocks.BREWING_STAND;
				case 4 -> Blocks.CARTOGRAPHY_TABLE;
				case 5 -> Blocks.SMITHING_TABLE;
				default -> Blocks.LOOM;
			};
			assertTrue(rooms.entrySet().stream().anyMatch(e -> e.getValue().is(purpose)
					&& reachable.stream().anyMatch(step -> step.above().distSqr(e.getKey())<=5)),purpose.toString());
			if (city==0 || city==2 || city==5)
				assertTrue(reachable.contains(new BlockPos(0,20,-8)),city+" city gallery");
			int destination=switch (city) {
				case 1 -> 44;
				case 2 -> 34;
				case 3 -> 31;
				case 4 -> 56;
				case 6 -> 42;
				default -> 20;
			};
			assertTrue(reachable.stream().anyMatch(step -> step.getY()==destination),city+" upper room");
			if(city==1) for (int x : new int[]{-1,1}) {
				assertTrue(rooms.get(new BlockPos(x,22,0)).is(Blocks.NOTE_BLOCK));
				var above=rooms.get(new BlockPos(x,23,0));
				assertTrue(above==null || above.isAir(), "Bell rope muted the keyboard");
			}
			if(city==4) assertTrue(reachable.contains(new BlockPos(0,56,6)),"Beacon catwalk");
			if(city==6) assertTrue(reachable.contains(new BlockPos(-4,31,1)),"Silk pattern library");
		}
	}

	@Test
	void towerCoursesLeaveFifteenGlazedLightsAndTheWestEntrance() {
		var rooms=draw(4);
		int[] radii={8,7,7,6};
		for (int row=0;row<radii.length;row++) for (var facing:Direction.Plane.HORIZONTAL) {
			if (row==0 && facing==Direction.WEST) continue;
			BlockPos sill=new BlockPos(0,24+row*8,0).relative(facing,radii[row]);
			for (int i=1;i<=3;i++) {
				var pane=sill.above(i);
				assertTrue(rooms.get(pane).is(Blocks.STAINED_GLASS.lightBlue()),pane.toString());
				assertTrue(rooms.get(pane.relative(facing.getOpposite())).is(Blocks.SEA_LANTERN),pane.toString());
			}
			assertTrue(rooms.get(sill.above(4)).is(Blocks.DARK_PRISMARINE));
			assertTrue(rooms.get(sill.relative(facing)).is(Blocks.QUARTZ_SLAB));
		}
		assertTrue(open(rooms,new BlockPos(-8,24,0)));
	}

	@Test
	void everyCloisterHasItsOwnProfileAndAnAccessibleClassroom() {
		int[][] styles={{110,133},{131,141,159},{158,162,166,170,179,183,191},{187,193,208,212,215,220}};
		for (int city=3;city<=6;city++) {
			var profiles=new HashSet<BitSet>();
			for(int style:styles[city-3]) {
				var room=new HashMap<BlockPos,BlockState>();
				var profile=new BitSet();
				for (int x=-32;x<=16;x+=16) for (int z=-32;z<=16;z+=16) {
					var canvas=new KingdomCanvas(city,x,z,(u,h,v,state)->{
						if (u>=-12 && u<=12 && v>=12 && v<=20 && h>=0 && h<=11)
							room.put(new BlockPos(u,h,v),state);
						if (Math.abs(u)<=14 && v>=-9 && h>=3)
							profile.set((h*32+v+9)*29+u+14,!state.isAir());
					});
					// Rotate back into gallery space so a rotated clone cannot pass.
					KingdomBuildings.cloister(new KingdomLot(canvas.finished(),0,0,-1-style%3),style);
				}
				var reached=walk(room,new BlockPos(0,0,13));
				for(int i=1;i<=7;i++) for(int z=17;z<=18;z++)
					assertTrue(reached.contains(new BlockPos(-10+i,i,z)),style+" stair "+i+" lane "+z);
				assertTrue(reached.contains(new BlockPos(0,7,17)),style+" gallery landing");
				assertTrue(profiles.add(profile),style+" repeats an earlier cloister");
			}
		}
	}

	@Test
	void eachMillAndMarketReadsDifferentlyEvenWithoutColour() {
		var sails=new HashSet<BitSet>();
		for(int style:new int[]{67,73,87,100,122}) {
			var profile=new BitSet();
			int city=style==122 ? 3 : 2;
			for(int x=-32;x<=16;x+=16) {
				var canvas=new KingdomCanvas(city,x,0,(u,h,v,state)->{
					if(v==5 && !state.isAir()) profile.set(h*48+24+u);
				});
				MillYards.lot(city,style).mill(new KingdomLot(canvas,0,0,0),style);
			}
			assertTrue(sails.add(profile),style+" repeats a sail plan");
		}
		var gates=new HashSet<BitSet>();
		for(int city=0;city<7;city++) {
			var profile=new BitSet();
			for(int x=-16;x<=0;x+=16) {
				var c=new KingdomCanvas(city,x,0,(u,h,v,state)->{
					if(v>=2 && !state.isAir()) profile.set(h*17+8+u);
					if(Math.abs(u)<=2 && h<=4) assertTrue(state.isAir(),"Blocked cart lane");
				});
				var front=new KingdomLot(c,0,0,0);
				MarketEntrance.build(front,HouseStyle.of(front),city*31);
			}
			assertTrue(gates.add(profile),city+" repeats a market gate");
		}
	}

	private static Map<BlockPos,BlockState> draw(int city) {
		var room=new HashMap<BlockPos,BlockState>();
		for (int x=-80;x<=-32;x+=16) for (int z=208;z<=240;z+=16) {
			var canvas=new KingdomCanvas(city,x,z,(u,h,v,state)->{
				int a=u+48,b=v-229;
				if (Math.abs(a)<=18 && Math.abs(b)<=11 && h>=20 && h<=60)
					room.put(new BlockPos(a,h,b),state);
			});
			KingdomRamparts.build(new KingdomLot(canvas.finished(),0,0,0),0);
		}
		return room;
	}

	private static Set<BlockPos> walk(Map<BlockPos,BlockState> rooms,BlockPos entrance) {
		Set<BlockPos> reached=new HashSet<>();
		var queue=new ArrayDeque<BlockPos>();
		queue.add(entrance);
		while(!queue.isEmpty()) {
			var pos=queue.removeFirst();
			if(!reached.add(pos)) continue;
			for (var dir:Direction.Plane.HORIZONTAL) {
				var next=pos.relative(dir);
				var rise=rooms.get(next.above());
				if(rise!=null && rise.getBlock() instanceof StairBlock
						&& rise.getValue(StairBlock.HALF)==Half.BOTTOM && rise.getValue(StairBlock.FACING)==dir) {
					next=next.above();
				} else {
					var floor=rooms.get(next);
					if (floor==null || !floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)) continue;
				}
				if (open(rooms,next.above()) && open(rooms,next.above(2))) queue.add(next);
			}
		}
		return reached;
	}

	private static boolean open(Map<BlockPos,BlockState> rooms,BlockPos pos) {
		var state=rooms.get(pos);
		return state==null || state.isAir();
	}
}
