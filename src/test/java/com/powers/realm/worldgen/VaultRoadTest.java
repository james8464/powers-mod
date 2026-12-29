package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.realm.VaultWake;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VaultRoadTest {
	static {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private final Map<BlockPos,BlockState> blocks=new HashMap<>();

	private void visit(ColourKingdom k) {
		int z0=k==ColourKingdom.BLUE ? -340 : -322;
		int margin=k==ColourKingdom.RED ? 16 : 0;
		for (int dx=-88-margin;dx<=-56+margin;dx+=16) for(int dz=-376;dz<=-296;dz+=16) {
			int tx=k.x()+dx,tz=k.z()+dz;
			new RealmLandscape(RealmAtlas.BETWEEN,tx,tz,(x,y,z,b)->{
				if (x<tx || z<tz || x>=tx+16 || z>=tz+16) fail("Vault outside owning chunk");
				if (y<71 || y>98) return;
				var p=new BlockPos(x-k.x()+70,y-74,z-k.z()-z0);
				if(b.isAir()) blocks.remove(p);
				else blocks.put(p,b);
			},Blocks.SEA_LANTERN).paint();
		}
	}

	private BlockState at(int x,int y,int z) {
		return blocks.getOrDefault(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
	}

	private void clear(int x,int z) {
		assertFalse(at(x,0,z).isAir(),"Missing floor "+x+" "+z);
		for(int y=1;y<=2;y++) assertTrue(at(x,y,z).isAir(),x+" "+y+" "+z+" "+at(x,y,z));
	}

	@Test
	void theBurialChamberHasASolidRoofAndTwoPassableAisles() {
		visit(ColourKingdom.BLUE);
		assertEquals(new BlockPos(-1214,77,-2252),VaultWake.SEAL);
		assertTrue(at(0,3,0).is(Blocks.LAPIS_BLOCK));
		assertTrue(at(0,9,0).is(Blocks.SMOOTH_STONE));
		for(int z=6;z<=46;z++) clear(0,z);
		for(int z=-29;z<=-6;z++) clear(0,z);
		for(int x:new int[]{-5,5}) for(int z=-6;z<=6;z++) clear(x,z);
		for(int x=-9;x<=9;x++) for(int z=-9;z<=9;z++) {
			boolean covered=false;
			for(int y=16;y<=24;y++) if(!at(x,y,z).isAir()) covered=true;
			assertTrue(covered,"Daylight above "+x+" "+z);
		}
		assertTrue(at(0,0,-29).is(Blocks.LODESTONE));
		assertTrue(at(0,1,-31).is(Blocks.OBSIDIAN));
		for(int i=-2;i<=2;i++)
			assertTrue(at(i,1,-30).getBlock() instanceof net.minecraft.world.level.block.NetherPortalBlock);
	}

	@Test
	void aTravellerCanExitTheColdArchOnFoot() {
		visit(ColourKingdom.RED);
		assertTrue(at(0,0,0).is(Blocks.LODESTONE));
		assertTrue(at(2,2,-3).is(Blocks.REDSTONE_BLOCK));
		for(int z=-3;z<=28;z++) clear(0,z);
		for(int s:new int[]{-1,1}) {
			var door=at(s,1,7);
			assertTrue(door.is(Blocks.DARK_OAK_DOOR) && door.getValue(DoorBlock.OPEN),"Closed or missing door at "+s);
			assertEquals(DoubleBlockHalf.LOWER,door.getValue(DoorBlock.HALF));
			assertEquals(door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER),at(s,2,7));
			assertTrue(at(s,3,7).is(Blocks.DARK_OAK_STAIRS));
			assertTrue(at(3*s,2,7).is(Blocks.DARK_OAK_LOG));
			for(int y=2;y<=4;y++) assertTrue(at(4*s,y,7).is(Blocks.STAINED_GLASS.red()));
		}
		assertTrue(at(-11,3,-4).is(Blocks.RED_MUSHROOM_BLOCK));
		assertTrue(at(11,1,-2).is(Blocks.SMOKER));
		woodland();
	}

	private void woodland() {
		int birches=0, oaks=0, grass=0;
		for(var entry:blocks.entrySet()) {
			var p=entry.getKey();
			if(Math.abs(p.getX())>28 || p.getZ()<-28 || p.getZ()>34) continue;
			var b=entry.getValue();
			boolean birch=b.is(Blocks.BIRCH_LOG), oak=b.is(Blocks.OAK_LOG);
			if(!birch && !oak && !b.is(Blocks.TALL_GRASS)) continue;
			var below=blocks.get(p.below());
			boolean turf=below!=null && (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.MOSS_BLOCK));
			if(birch || oak) {
				if(turf && birch) birches++;
				if(turf && oak) oaks++;
			} else if(b.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.LOWER) {
				assertTrue(turf,"Unsupported grass at "+p);
				assertEquals(b.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER),blocks.get(p.above()));
				grass++;
			}
		}
		assertEquals(26,birches+oaks,"Every timber stem should meet the bank");
		assertTrue(birches>8 && oaks>6 && grass>10);
		// The rear oak grows west of the chunk boundary and overhangs the next chunk.
		assertTrue(at(-3,15,-24).is(Blocks.OAK_LOG) && at(-2,16,-24).is(Blocks.OAK_LEAVES));
		for(int x=-1;x<=1;x++) for(int z=14;z<=28;z++) clear(x,z);
		for(int x=3;x<20;x+=4) for(int z=19;z<=20;z++) {
			assertTrue(at(-x,1+x/4,z).is(z==19 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS));
			assertTrue(at(-x,2+x/4,z).isAir() && at(-x,3+x/4,z).isAir());
		}
		assertTrue(at(13,0,19).is(Blocks.WATER) && at(13,1,19).is(Blocks.WATER));
		assertTrue(at(11,2,20).is(Blocks.LILY_PAD) && at(11,1,20).is(Blocks.WATER));
	}
}
