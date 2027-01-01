package com.powers.realm.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VioletLodgeTest {
	private static final Map<BlockPos,BlockState> HUB=new HashMap<>();

	@BeforeAll
	static void render() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// Aligned to real Hub chunks, including the east stall and the grove.
		for (int a=-24;a<=-8;a+=16) for (int b=-88;b<=-72;b+=16) {
			PrismCourt.paint(new KingdomCanvas(2,a,b,(x,y,z,state)->{
				if (y>=0 && y<=20) HUB.put(new BlockPos(x+14,y,z+71),state);
			}).finished());
		}
	}

	@Test
	void theClerkAndTheFerrymanTellDifferentStoriesAcrossAChunkBoundary() {
		var factory=RealmChunkWriterTest.factory();
		for (var pos:new BlockPos[]{new BlockPos(-7,65,-3134),new BlockPos(-6,65,-3139)}) {
			var at=new ChunkPos(pos.getX()>>4,pos.getZ()>>4);
			var chunk=RealmChunkWriterTest.chunk(factory,at);
			try (var writer=new RealmChunkWriter(chunk)) {
				new RealmLandscape(RealmAtlas.BETWEEN,at.getMinBlockX(),at.getMinBlockZ(),writer,Blocks.SEA_LANTERN).paint();
			}
			var state=chunk.getBlockState(pos);
			assertTrue(state.is(Blocks.LECTERN) && state.getValue(LecternBlock.HAS_BOOK));
			var tag=chunk.getBlockEntityNbt(pos);
			assertNotNull(tag);
			assertEquals("minecraft:lectern",tag.getStringOr("id",""));
			assertEquals(0,tag.getIntOr("Page",-1));
			var stack=tag.getCompoundOrEmpty("Book");
			assertEquals("minecraft:written_book",stack.getStringOr("id",""));
			assertEquals(1,stack.getIntOr("count",0));
			var copy=stack.getCompoundOrEmpty("components")
					.read("minecraft:written_book_content",WrittenBookContent.CODEC).orElseThrow();
			assertEquals(pos.getX()==-7 ? "The Ferry Roll" : "Between Bells",copy.title().raw());
			assertEquals(4,copy.pages().size());
			assertTrue(copy.resolved());
			assertTrue(copy.pages().getLast().raw().getString().contains(pos.getX()==-7 ? "map table" : "empty hand"));
			assertFalse(LodgeBooks.inscribe(new CompoundTag(),state,pos.getX()+1,65,pos.getZ()));
			assertFalse(LodgeBooks.inscribe(new CompoundTag(),state.setValue(LecternBlock.HAS_BOOK,false),
					pos.getX(),65,pos.getZ()));
		}
	}

	@Test
	void crossTheRoadThenTakeFiveStepsUpToTheSouthLookout() {
		for (int x=-6;x<=5;x++) for (int z=7;z<=9;z++)
			for (int h=1;h<=3;h++) assertTrue(at(x,h,z).isAir(),new BlockPos(x,h,z)::toString);
		for (int z=9;z>=4;z--) stand(0,0,z);
		for (int x=1;x<=4;x++) stand(x,0,4);
		for (int i=0;i<5;i++) {
			var step=at(4,i+1,3-i);
			assertTrue(step.is(Blocks.OAK_STAIRS));
			assertEquals(Direction.NORTH,step.getValue(BlockStateProperties.HORIZONTAL_FACING));
			clear(4,i+1,3-i);
		}
		for (int x=4;x>=0;x--) stand(x,5,-2);
		for (int z=-1;z<=8;z++) stand(0,5,z);
		stand(1,5,7);
		stand(2,5,8);
		for (int x=-4;x<=4;x++) assertFalse(at(x,6,9).isAir());
		assertEquals(new BlockPos(-4,70,-3126),VioletLodge.POST);
		assertTrue(at(2,6,9).is(Blocks.CHISELED_COPPER.waxed().exposed()));
		assertTrue(at(2,7,9).is(Blocks.LANTERN));
		assertTrue(at(6,1,6).is(Blocks.DARK_OAK_LOG));
		assertTrue(at(6,1,10).is(Blocks.DARK_OAK_LOG));
	}

	@Test
	void workshopBelowTheBedroomAndOpenFlueBehindTheGrate() {
		assertTrue(at(-1,1,1).is(FerryTrades.bench(6)));
		assertTrue(at(0,1,-4).is(FerryTrades.bench(6)));
		assertTrue(at(3,2,0).is(FerryTrades.good(6)));
		assertTrue(at(-2,1,-4).is(Blocks.CARTOGRAPHY_TABLE));
		assertTrue(at(1,1,-4).is(Blocks.CHEST));
		assertTrue(at(1,2,-4).isAir());
		assertTrue(at(-1,6,-4).is(Blocks.BED.orange()));
		assertEquals(BedPart.HEAD,at(-1,6,-4).getValue(BlockStateProperties.BED_PART));
		assertEquals(BedPart.FOOT,at(-1,6,-3).getValue(BlockStateProperties.BED_PART));
		for (int x:new int[]{-2,0}) assertTrue(at(x,7,-4).is(Blocks.POTTED_ORANGE_TULIP));
		for (int x=-4;x<=2;x++) for (int y=7;y<=8;y++) assertTrue(at(x,y,-5).is(Blocks.GLASS_PANE));
		assertTrue(at(-4,1,3).is(Blocks.IRON_BARS));
		assertTrue(at(-5,1,3).is(Blocks.CAMPFIRE));
		assertTrue(at(-5,1,3).getValue(BlockStateProperties.SIGNAL_FIRE));
		for (int h=2;h<=18;h++) assertTrue(at(-5,h,3).isAir());
	}

	@Test
	void porchBeamsRestOnThePiersAndTheShuttersFoldClear() {
		for (int s:new int[]{-1,1}) {
			int x=3*s;
			assertTrue(at(x,1,6).is(Blocks.CHISELED_STONE_BRICKS));
			for (int y=2;y<=3;y++) assertTrue(at(x,y,6).is(Blocks.OAK_LOG));
			assertTrue(at(x,4,6).is(Blocks.CHISELED_COPPER.waxed().exposed()));
			for (int z=7;z<=9;z++) {
				var beam=at(x,4,z);
				assertTrue(beam.is(Blocks.DARK_OAK_LOG));
				assertEquals(Direction.Axis.Z,beam.getValue(BlockStateProperties.AXIS));
			}
			var shutter=at(x-1,7,-6);
			assertTrue(shutter.is(Blocks.OAK_TRAPDOOR));
			assertTrue(shutter.getValue(BlockStateProperties.OPEN));
			assertEquals(s<0?Direction.EAST:Direction.WEST,shutter.getValue(BlockStateProperties.HORIZONTAL_FACING));
		}
		for (int x=-3;x<=1;x++) for (int y=7;y<=8;y++) assertTrue(at(x,y,-6).isAir());
		assertTrue(at(0,4,9).isAir());
	}

	@Test
	void movingTheChunkSeamsDoesNotCutOffTheDormerOrBalcony() {
		assertEquals(cottage(0),cottage(7));
	}

	private static Map<BlockPos,BlockState> cottage(int shift) {
		var copy=new HashMap<BlockPos,BlockState>();
		for (int a=-24-shift;a<=-8;a+=16) for (int b=-88-shift;b<=-61;b+=16) {
			var tile=new KingdomCanvas(2,a,b,(x,y,z,state)->{
				assertTrue(x>=-21 && x<=-8 && z>=-78 && z<=-61);
				assertTrue(x<-8 || z<-65,"Overlap with market");
				copy.put(new BlockPos(x,y,z),state);
			});
			VioletLodge.paint(tile,-14,-71);
		}
		return copy;
	}

	private static BlockState at(int x,int h,int z) {
		return HUB.getOrDefault(new BlockPos(x,h,z),Blocks.AIR.defaultBlockState());
	}

	private static void stand(int x,int h,int z) {
		var pos=new BlockPos(x,h,z);
		assertTrue(at(x,h,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,pos,Direction.UP),pos::toString);
		clear(x,h,z);
	}

	private static void clear(int x,int h,int z) {
		var foot=at(x,h+1,z);
		assertTrue(foot.isAir() || foot.is(Blocks.CARPET.purple()),new BlockPos(x,h+1,z)::toString);
		assertTrue(at(x,h+2,z).isAir(),new BlockPos(x,h+2,z)::toString);
	}
}
