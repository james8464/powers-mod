package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class KingdomBridgeCraftTest {
	private static final int WIDTH=23, LENGTH=36;
	private final BlockState[] cells=new BlockState[WIDTH*LENGTH*15];
	private String site;

	@BeforeAll static void boot() {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
	}

	private static int index(int u,int y,int z) {
		return ((y+2)*LENGTH+z-241)*WIDTH+u+11;
	}

	// Read the actual atlas, including all coast, gate and drawbridge
	// passes after the common arches. Rotate each road back to +Z.
	private void capture(ColourKingdom k,Direction out) {
		java.util.Arrays.fill(cells,null);
		site=k.capital()+" "+out;
		int dx=out.getStepX(),dz=out.getStepZ();
		int cx=k.x()+258*dx,cz=k.z()+258*dz;
		int w=dx==0?11:18,h=dz==0?11:18;
		for (int a=(cx-w)&~15;a<=cx+w;a+=16) for (int b=(cz-h)&~15;b<=cz+h;b+=16) {
			var tile=new RealmLandscape(RealmAtlas.BETWEEN,a,b,(x,height,z,state)->{
				int y=height-RealmLandscape.FLOOR;
				if (y< -2 || y>12) return;
				int u=(x-cx)*dz-(z-cz)*dx;
				int v=258+(x-cx)*dx+(z-cz)*dz;
				if (Math.abs(u)<=11 && v>=241 && v<=276) cells[index(u,y,v)]=state;
			},Blocks.SEA_LANTERN);
			assertTrue(KingdomLandscape.paint(tile));
		}
	}

	private BlockState at(int u,int y,int z) {
		var state=cells[index(u,y,z)];
		return state==null?Blocks.AIR.defaultBlockState():state;
	}

	private void expect(int u,int y,int z,Block b) {
		if (!at(u,y,z).is(b)) fail(site+" "+new BlockPos(u,y,z)+": expected "+b+", found "+at(u,y,z));
	}

	@Test void everyFinishedApproachKeepsItsArchWaterAndGateSightlines() {
		for (var k:ColourKingdom.ALL) {
			for (var dir:Direction.Plane.HORIZONTAL) {
				capture(k,dir);
				boolean sword=k==ColourKingdom.YELLOW && dir==Direction.SOUTH;
				for (int z=241;z<=276;z++) for (int x=-4;x<=4;x++) {
					if (!at(x,0,z).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,Direction.UP))
						fail(site+" missing deck "+x+", "+z);
					for (int y=1;y<=(Math.abs(x)<=2?12:3);y++) expect(x,y,z,Blocks.AIR);
				}
				for (int x=-4;x<=4;x++) {
					expect(x,-2,251,Blocks.WATER);
					expect(x,-2,265,Blocks.WATER);
				}
				if (sword) {
					expect(0,0,250,Blocks.OAK_PLANKS);
					expect(5,0,251,Blocks.GOLD_BLOCK);
					expect(5,1,251,Blocks.BELL);
				} else {
					expect(0,0,258,switch (k) {
						case RED -> Blocks.CUT_COPPER.waxed().exposed();
						case ORANGE,YELLOW -> Blocks.OCHRE_FROGLIGHT;
						case GREEN -> Blocks.STRIPPED_OAK_WOOD;
						case BLUE -> Blocks.CUT_COPPER.waxed().weathered();
						case INDIGO -> Blocks.SEA_LANTERN;
						case VIOLET -> Blocks.STRIPPED_CRIMSON_HYPHAE;
						default -> throw new AssertionError(k);
					});
					attachments();
				}
				for (int s:CrownLandmarks.SIDES) {
					switch (k) {
						case RED -> expect(s*9,2,258,Blocks.CHISELED_COPPER.waxed().exposed());
						case ORANGE -> expect(s*9,3,258,Blocks.CHISELED_SANDSTONE);
						case YELLOW -> expect(s*9,4,258,Blocks.CHISELED_COPPER.waxed().exposed());
						case GREEN -> expect(s*7,6,258,Blocks.LANTERN);
						case BLUE -> expect(s*8,5,258,Blocks.LANTERN);
						case INDIGO -> expect(s*9,5,258,Blocks.STAINED_GLASS.blue());
						case VIOLET -> expect(s*7,3,258,Blocks.LANTERN);
						default -> throw new AssertionError(k);
					}
				}
			}
		}
	}

	private void attachments() {
		for (int x=-11;x<=11;x++) for (int z=241;z<=276;z++) for (int y=1;y<=9;y++) {
			var b=at(x,y,z);
			if (b.hasProperty(BlockStateProperties.PERSISTENT))
				assertTrue(b.getValue(BlockStateProperties.PERSISTENT),site+" deciduous lantern");
			if (!(b.is(Blocks.LANTERN) || b.is(Blocks.SOUL_LANTERN))) continue;
			boolean hanging=b.getValue(BlockStateProperties.HANGING);
			var support=at(x,y+(hanging?1:-1),z);
			if (!support.is(Blocks.IRON_CHAIN) && !support.isFaceSturdy(EmptyBlockGetter.INSTANCE,
					BlockPos.ZERO,hanging?Direction.DOWN:Direction.UP))
				fail(site+" unsupported lamp "+new BlockPos(x,y,z)+" on "+support);
		}
	}

	@Test void noSpillBeyondTheMasonryOrIntoViolet() {
		for (int i=0;i<=6;i++) for (int a=-32;a<=16;a+=16) for (int b=224;b<=288;b+=16) {
			int index=i;
			var tile=new KingdomCanvas(i,a,b,(x,y,z,state)->{
				if (index==6 || y< -1 || y>9 || Math.abs(x)>11 || z<241 || z>276)
					fail("Outside bridge "+index+" at "+new BlockPos(x,y,z));
				if (Math.abs(x)<=4 && y>0) fail("Covered cart lane "+new BlockPos(x,y,z));
			});
			KingdomBridgeCraft.paint(new KingdomLot(tile,0,0,0));
		}
	}
}
