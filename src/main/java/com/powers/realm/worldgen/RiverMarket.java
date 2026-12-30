package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Two households on either side of the ferry walk. The bridge meets both
 * at floor Y68, two blocks above the river. Piles are sunk into the clay. */
final class RiverMarket {
	static final Block OAK=Blocks.STRIPPED_OAK_LOG;
	static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	static final Block FIR=Blocks.STRIPPED_SPRUCE_WOOD;
	static final Block BAND=Blocks.CHISELED_COPPER.waxed().weathered();
	static final Block GLASS=Blocks.STAINED_GLASS_PANE.lime();
	static final int[] SIDES={-1,1};
	private RiverMarket() {}

	static void paint(KingdomCanvas c) {
		if (c.near(311,304,329,324)) RiverFisher.paint(lot(c,320));
		if (c.near(343,304,361,324)) RiverStores.paint(lot(c,352));
	}

	private static KingdomLot lot(KingdomCanvas c,int x) {
		var tile=new KingdomCanvas(c.index,c.minX-x,c.minZ-313,
				(u,y,v,state)->c.state(x+u,y+4,v+313,state));
		return new KingdomLot(tile,0,0,0);
	}

	static void pile(KingdomLot p,int x,int z,int top) {
		p.box(x,-9,z,x,top,z,OAK);
		p.put(x,-3,z,Blocks.OAK_LOG);
		if (top>=1) p.put(x,0,z,BAND);
	}

	// The pale stone flags sit flush with the timber. Do not leave a half
	// step where the rough stone walk meets either of the shop counters.
	static void bridge(KingdomLot p,int side) {
		p.box(4*side,0,-1,9*side,0,1,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			p.box(5*side,-1,s,9*side,-1,s,BEAM);
			pile(p,8*side,2*s,1);
			p.put(8*side,2,2*s,s<0?Blocks.SMOOTH_SANDSTONE_SLAB:Blocks.LANTERN);
			p.box(8*side,0,2*s,9*side,0,2*s,FIR);
			p.put(9*side,0,s,Blocks.SMOOTH_SANDSTONE);
		}
		p.put(9*side,0,0,Blocks.ANDESITE);
		p.put(7*side,0,0,Blocks.STRIPPED_OAK_WOOD);
	}

	/** A pale, half-depth lip against the water. */
	static void lip(KingdomLot p,int x,int y,int z) {
		p.c.state(x,y,z,Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState()
				.setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP));
	}

	static void sill(KingdomLot face,int x,int y,int z,Block pot) {
		face.put(x,y,z,Blocks.BIRCH_PLANKS);
		face.shutter(x,y,z+1,Blocks.SPRUCE_TRAPDOOR);
		face.put(x,y+1,z,pot);
	}

	static void vine(KingdomLot face,int x,int top,int z,int bottom) {
		face.put(x,top,z,Blocks.OAK_LEAVES);
		face.put(x,top+1,z,Blocks.AZALEA_LEAVES);
		for (int y=bottom;y<top;y++) face.vine(x,y,z);
	}
}
