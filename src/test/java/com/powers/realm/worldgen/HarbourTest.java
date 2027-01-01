package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.realm.HarbourOrders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HarbourTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final BlockState[] tiles=new BlockState[224*112*80];
	private static int index(int x,int y,int z) {
		return ((x+216)*112+z+376)*80+y;
	}

	private BlockState at(int x,int y,int z) {
		if (x< -216 || x>7 || z< -376 || z> -265 || y<0 || y>=80) return Blocks.AIR.defaultBlockState();
		var value=tiles[index(x,y,z)];
		return value==null ? Blocks.AIR.defaultBlockState() : value;
	}

	private BlockState at(BlockPos p) { return at(p.getX(),p.getY(),p.getZ()); }

	@Test
	void walkFromTheNorthPassToTheAuctionTheIslandTheFeastAndTheCutter() {
		var k=ColourKingdom.ORANGE;
		var lamps=new HashSet<BlockPos>();
		for(int a=-216;a<8;a+=16) for(int b=-376;b< -264;b+=16) {
			int tx=k.x()+a,tz=k.z()+b;
			new RealmLandscape(RealmAtlas.BETWEEN,tx,tz,(x,y,z,state)->{
				if (x<tx || x>=tx+16 || z<tz || z>=tz+16) fail("Neighbouring chunk write");
				if (y<64 || y>=144) return;
				tiles[index(x-k.x(),y-64,z-k.z())]=state;
				if (state.is(Blocks.LANTERN)) lamps.add(new BlockPos(x-k.x(),y-64,z-k.z()));
			},Blocks.SEA_LANTERN).paint();
		}
		var loose=lamps.stream().filter(pos -> {
			if(!at(pos).is(Blocks.LANTERN)) return false;
			var face=at(pos).getValue(BlockStateProperties.HANGING) ? Direction.DOWN : Direction.UP;
			var bearing=pos.relative(face.getOpposite());
			return !at(bearing).isFaceSturdy(EmptyBlockGetter.INSTANCE,bearing,face,SupportType.CENTER);
		}).toList();
		var seen=flood();
		assertAll(
				()->assertTrue(loose.isEmpty(),"Loose lamps "+loose),
				()->check(seen,-17,6,-283,"Guard stall"),
				()->check(seen,-50,47,-313,"Signal deck"),
				()->check(seen,-41,31,-355,"Banquet"),
				()->check(seen,-41,39,-339,"Battlements"),
				()->check(seen,-25,69,-337,"East lookout"),
				()->check(seen,-57,59,-337,"West lookout"),
				()->check(seen,-114,11,-320,"Auction stairs"),
				()->check(seen,-105,11,-326,"Auction floor"),
				()->check(seen,-105,5,-333,"Fish wharf"),
				()->check(seen,-132,5,-294,"Baker’s bell"),
				()->check(seen,-136,11,-304,"Baker’s loft"),
				()->check(seen,-151,5,-331,"Jetty"),
				()->check(seen,-159,6,-334,"Cutter delivery"),
				()->check(seen,-161,3,-330,"Hold"),
				()->check(seen,-161,4,-325,"Chart room"),
				()->check(seen,-201,6,-340,"Tulip court"),
				()->assertTrue(at(-152,6,-343).is(Blocks.DARK_OAK_LOG)),
				()->assertTrue(at(-152,6,-326).is(Blocks.DARK_OAK_LOG)),
				()->assertTrue(at(-169,4,-334).is(Blocks.WATER)),
				()->assertTrue(at(-105,4,-333).is(Blocks.WATER)),
				()->assertTrue(at(-201,4,-315).is(Blocks.WATER)));
		// Follow the water through both fascia boards. A clear centre alone
		// would miss an overhanging brace at either end of the crossing.
		for (int x=-209;x<=-193;x++) for (int z=-317;z<=-313;z++) {
			var surface=new BlockPos(x,4,z);
			assertTrue(at(surface).is(Blocks.WATER),()->"Dry channel at "+surface);
			for (int h=1;h<=3;h++) assertTrue(at(surface.above(h)).isAir(),
					()->"Obstruction above "+surface);
		}
		for (int x=-107;x<=-103;x++) for (int z=-318;z<=-300;z++)
			assertTrue(seen.contains(new BlockPos(x,5,z)),"Blocked fish lane at "+x+" "+z);
		for (var job: HarbourOrders.Job.values()) {
			if(job==HarbourOrders.Job.HONEY) continue;
			var p=job.pos.offset(-k.x(),-64,-k.z());
			assertTrue(at(p).is(job.block),job.toString());
			assertTrue(seen.stream().anyMatch(q->q.above().distSqr(p)<=4),job+" behind an obstruction");
		}
		for(int x=-162;x<=-160;x++) for(int z=-343;z<=-327;z++)
			assertFalse(at(x,4,z).is(Blocks.WATER),"Flooded hold");
	}

	@Test
	void thePassCannotLeaveASliceOfTheOldRidgeBetweenLots() {
		for (int x=-80;x<=-24;x+=16) for (int z=-352;z<=-304;z+=16) {
			var heights=new int[256];
			var c=new KingdomCanvas(1,x,z,(u,y,d,b)->{
				int i=(u&15)*16+(d&15);
				if (!b.isAir()) heights[i]=Math.max(y,heights[i]);
			});
			for (int u=x;u<x+16;u++) for (int d=z;d<z+16;d++) {
				if (u> -27 || d> -293) continue;
				assertTrue(CopperHarbour.terrain(c,u,d,76,0),u+" "+d);
				int y=heights[(u&15)*16+(d&15)];
				assertTrue(y<=30,"Old ridge left at "+u+" "+y+" "+d);
			}
		}
	}

	private void check(Set<BlockPos> seen,int x,int y,int z,String name) {
		var p=new BlockPos(x,y,z);
		assertTrue(seen.contains(p),()->name+" unreachable "+p+" "+at(p)+" under "+at(p.above())
				+" nearest "+seen.stream().min(java.util.Comparator.comparingDouble(p::distSqr)).orElseThrow());
	}

	private Set<BlockPos> flood() {
		var queue=new ArrayDeque<BlockPos>();
		var seen=new HashSet<BlockPos>();
		queue.add(new BlockPos(-5,OuterWards.streetHeight(1,2,285),-285));
		while (!queue.isEmpty()) {
			var p=queue.removeFirst();
			if (!seen.add(p)) continue;
			for (var dir:Direction.Plane.HORIZONTAL) {
				var next=p.relative(dir);
				if (stair(next.above(),dir)) next=next.above();
				else if (stair(p,dir.getOpposite())) next=next.below();
				var floor=at(next);
				if (!floor.isFaceSturdy(EmptyBlockGetter.INSTANCE,next,Direction.UP)
						&& !stair(next,dir) && !stair(next,dir.getOpposite())) continue;
				if (open(next.above()) && open(next.above(2))) queue.add(next);
			}
		}
		return seen;
	}

	private boolean stair(BlockPos p,Direction dir) {
		var s=at(p);
		return s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF)==Half.BOTTOM
				&& s.getValue(StairBlock.FACING)==dir;
	}

	private boolean open(BlockPos p) {
		var s=at(p);
		return s.isAir() || s.is(Blocks.SPRUCE_DOOR) || s.is(Blocks.CARPET.pink())
				|| s.is(Blocks.CARPET.orange()) || s.getCollisionShape(EmptyBlockGetter.INSTANCE,p).isEmpty();
	}
}
