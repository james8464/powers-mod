package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.realm.TempleRite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import static com.powers.realm.TempleRite.DAIS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static org.junit.jupiter.api.Assertions.*;

/** Walk the finished terrain, including the seam between the wood and the quarry. */
class SevenTempleTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static final BlockPos PAD=new BlockPos(-146,90,-4519);
	private final BlockState[][][] blocks=new BlockState[128][48][45];

	private void generate() {
		// Only one chunk row is needed along the eastern approach.
		for (int x=-208;x<-80;x+=16) for (int z=-4544;z<-4496;z+=16) {
			if (x>-160 && z!=-4528) continue;
			int tx=x,tz=z;
			new RealmLandscape(RealmAtlas.BETWEEN,tx,tz,(a,y,b,state) -> {
				if (a<tx || a>=tx+16 || b<tz || b>=tz+16) fail("Temple wrote outside its chunk");
				if (y>=76 && y<=120) blocks[a+208][b+4544][y-76]=state;
			},Blocks.SEA_LANTERN).paint();
		}
	}

	private BlockState at(BlockPos p) {
		var state=blocks[p.getX()+208][p.getZ()+4544][p.getY()-76];
		return state==null ? Blocks.AIR.defaultBlockState() : state;
	}

	@Test
	void walkFromTheLodgeStepsToAllSevenStations() {
		generate();
		var floor=new BlockPos(ColourKingdom.RED.x()-90,79,ColourKingdom.RED.z()-302);
		assertFalse(at(floor).isAir());
		// Pass south of the oak and turn onto the centre of the trail between flights.
		while (floor.getX()>PAD.getX()) {
			if (floor.getX()==ColourKingdom.RED.x()-104) floor=walk(floor,Direction.NORTH);
			floor=walk(floor,Direction.WEST);
		}
		assertEquals(PAD,floor);
		assertTrue(at(PAD).is(Blocks.LODESTONE));
		floor=walk(walk(PAD,Direction.WEST),Direction.WEST);
		assertNull(step(floor,Direction.WEST),"The closed gate was passable");
		for (int z=-3;z<=3;z++) for (int y=1;y<=7;y++) {
			var panel=PAD.offset(-3,y,z);
			assertTrue(at(panel).is(y==4 && z==0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_STONE),
					"Door cannot open at "+panel);
			blocks[panel.getX()+208][panel.getZ()+4544][panel.getY()-76]=Blocks.AIR.defaultBlockState();
		}
		while (floor.getX()>DAIS.getX()+12) floor=walk(floor,Direction.WEST);
		var reachable=explore(floor);
		station(reachable,DAIS,Blocks.QUARTZ_BLOCK);
		for (var k : ColourKingdom.ALL) station(reachable,TempleRite.feet(k),TempleRite.colour(k));
		checkSanctuary();
	}

	private void station(Set<BlockPos> reachable,BlockPos feet,Block inlay) {
		var floor=feet.below();
		assertTrue(reachable.contains(floor),"Cannot walk onto "+feet);
		assertTrue(at(floor).is(Blocks.SMOOTH_STONE) && at(floor.east()).is(inlay),"Broken station at "+feet);
	}

	private Set<BlockPos> explore(BlockPos floor) {
		var queue=new ArrayDeque<BlockPos>();
		var seen=new HashSet<BlockPos>();
		queue.add(floor);
		while (!queue.isEmpty()) {
			var here=queue.removeFirst();
			if (!seen.add(here)) continue;
			for (var direction : Direction.Plane.HORIZONTAL) {
				var next=step(here,direction);
				if (next!=null && Math.abs(next.getX()-DAIS.getX())<=12 && Math.abs(next.getZ()-DAIS.getZ())<=12)
					queue.addLast(next);
			}
		}
		return seen;
	}

	private BlockPos walk(BlockPos here,Direction dir) {
		var next=step(here,dir);
		assertNotNull(next,"Cannot walk "+dir+" from "+here);
		return next;
	}

	private boolean clear(BlockPos pos) {
		return at(pos).getCollisionShape(EmptyBlockGetter.INSTANCE,pos).isEmpty();
	}

	// Dirt paths sit 1/16 below grade. Slab rims and the first tread of a stair are half steps.
	private BlockPos step(BlockPos here,Direction dir) {
		var next=here.relative(dir);
		if (!clear(next.above())) next=next.above();
		else if (clear(next)) next=next.below();
		if (clear(next) || !clear(next.above()) || !clear(next.above(2))) return null;
		double rise=top(next)-top(here);
		var state=at(next);
		if (state.getBlock() instanceof StairBlock && state.getValue(StairBlock.HALF)==Half.BOTTOM
				&& state.getValue(StairBlock.FACING)==dir) rise-=.5;
		return Math.abs(rise)<=.6 ? next : null;
	}

	private double top(BlockPos floor) {
		return floor.getY()+at(floor).getCollisionShape(EmptyBlockGetter.INSTANCE,floor).max(Direction.Axis.Y);
	}

	private void checkSanctuary() {
		for (int dx=-11;dx<=11;dx++) for (int dz=-11;dz<=11;dz++) {
			boolean covered=false;
			for (int y=28;y>=12;y--) if (at(DAIS.offset(dx,y,dz)).isSolidRender()) {
				covered=true;
				break;
			}
			assertTrue(covered,"Daylight above "+DAIS.offset(dx,0,dz));
		}
		var eyes=new HashSet<Block>();
		for (int y=93;y<=117;y++) for (int dz=-12;dz<=12;dz++) {
			var p=new BlockPos(ColourKingdom.RED.x()-206,y,DAIS.getZ()+dz);
			if (at(p.west()).is(Blocks.PEARLESCENT_FROGLIGHT) && at(p.east()).isAir()) eyes.add(at(p).getBlock());
		}
		assertTrue(eyes.containsAll(Set.of(STAINED_GLASS.red(),STAINED_GLASS.orange(),STAINED_GLASS.yellow(),
				STAINED_GLASS.lime(),STAINED_GLASS.lightBlue(),STAINED_GLASS.blue(),STAINED_GLASS.purple())),
				"Missing backlit colour in the rose window. Found "+eyes);
	}
}
