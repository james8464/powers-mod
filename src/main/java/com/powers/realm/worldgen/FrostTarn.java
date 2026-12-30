package com.powers.realm.worldgen;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BLUE_ICE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.POLISHED_DIORITE;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.WATER;

/** A little hanging valley far below the balcony. Deep enough to catch a failed crossing. */
final class FrostTarn {
	private FrostTarn() {}

	private static double bank(int x,int z) {
		double bend=2.4*Math.sin((z-24)*.24);
		double left=Math.abs(x+bend)+.13*(z-28)-11;
		double ends=Math.max(18-z,z-41.5);
		double cape=Math.abs(x+1)*.57+Math.abs(z-30)*.81-12;
		double lip=Math.max(Math.max(ends,left),cape)+noise(x-42,z+55,6)*2.7+.6*noise(x,z,3);
		// Even a sprint from either edge should have a wide margin at the far end.
		double lee=Math.abs(x)-6.4-1.6*Math.sin(.39*z+x*.13)-noise(x,z,4);
		double mouth=z-41-.9*Math.cos(.55*x)-.7*noise(x+2,z,4);
		double bendEnd=Math.max(19-z,Math.max(lee,mouth));
		double apron=Math.max(Math.abs(x)-5.1,Math.abs(z-30)-10.1);
		return Math.min(lip,Math.min(apron,bendEnd));
	}

	/** A negative result means the whole column, including the water, was painted here. */
	static int shelf(RealmLandscape land,int x,int y,int z,int u,int v,int top) {
		double d=bank(u,v);
		if (v>43 && d>3) return downhill(u,v,top,d);
		if (d>11) return top;
		if (d<=0) {
			int deep=2;
			if (Math.abs(u)>5 || v>28) deep+=Math.clamp((int)(-d*.48+noise(u-74,v,5)*2),0,6);
			int bed=125-deep;
			land.fill(x,z,y,bed-7,DIORITE);
			land.fill(x,z,Math.max(y,bed-6),bed-1,BLUE_ICE);
			land.put(x,bed,z,deep==2?PACKED_ICE:deep>=6?BLUE_ICE:CALCITE);
			land.fill(x,z,bed+1,125,WATER);
			return -1;
		}
		// Do not let cliffs, snow or frost jut across the pool. Every exposed side
		// of a source is backed, including diagonally indented coves and the stair.
		double t=Math.clamp((d-4.5)/6.5,0.,1.);
		int shoulder=Math.max(125,top)+(int)(2*noise(u+13,v,4));
		int height=125+(int)Math.round((shoulder-125)*Math.min(1.,Math.max(0,d-1)/6));
		return Math.max(y,(int)Math.round(height+(top-height)*t));
	}

	// Below the lake, old rock fins break through a sequence of sloping ice fans.
	private static int downhill(int u,int v,int top,double bank) {
		double rock=2.8*noise(u+34,v-17,8)+1.4*noise(u-13,v,4);
		double crest=Math.max(0,1-Math.abs(u+6+(v-47)*.27)/6.);
		double spur=Math.max(0,1-Math.abs(u-5-(v-49)*.44)/4.);
		double spread=Math.clamp(14+rock+6*crest+3*spur,10.,20.);
		double along=Math.clamp((bank-3)/spread,0.,1.);
		double shoulder=Math.clamp((Math.abs(u)-11+rock)/11.,0.,1.);
		double t=along*along*(3-2*along);
		double fold=(rock*3+6*crest+3*spur)*Math.sin(Math.PI*along);
		return top+(int)Math.round(Math.max(0,125-top+fold)*(1-t)*(1-shoulder));
	}

	static void ladder(KingdomCanvas c,KingdomLot p) {
		// A warm, hooded entrance lets a stranded player climb to the east room
		// without a crystal or tools. The rungs are attached before the room opens.
		c.box(10,-43,3,14,-43,21,POLISHED_DIORITE);
		c.box(10,-42,2,14,-38,17,PACKED_ICE);
		c.box(11,-42,3,13,-39,19,AIR);
		c.box(11,-42,18,13,-38,21,AIR);
		c.box(11,-42,4,13,-39,16,AIR);
		for (int z:new int[]{5,10,15,18}) {
			for (int x:new int[]{11,13}) {
				c.box(x,-42,z,x,-39,z,STRIPPED_SPRUCE_WOOD);
				c.put(x,-41,z,OCHRE_FROGLIGHT);
			}
			c.put(12,-39,z,STRIPPED_DARK_OAK_WOOD);
		}
		c.box(11,-42,19,13,-42,21,SPRUCE_SLAB);
		c.box(11,-42,4,13,-39,4,AIR);
		c.box(12,-43,2,13,-1,2,STRIPPED_DARK_OAK_WOOD);
		for (int y=-38;y<=-1;y++) {
			if (y< -17) c.put(11,y,3,PACKED_ICE);
			c.put(13,y,3,y%7==0?SEA_LANTERN:CALCITE);
			c.put(12,y,4,y%5==0?STRIPPED_SPRUCE_WOOD:STAINED_GLASS.lightBlue());
		}
		c.box(11,0,2,13,0,2,SPRUCE_PLANKS);
		for (int y=-42;y<=0;y++)
			c.state(12,y,3,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		c.box(11,1,2,13,3,3,AIR);
		c.box(11,0,3,11,0,3,SPRUCE_PLANKS);
		c.put(13,0,3,SPRUCE_PLANKS);
		c.put(13,1,1,AIR);
		for (int x:new int[]{10,14}) {
			c.box(x,1,2,x,4,2,SPRUCE_WOOD);
			c.put(x,1,3,DARK_OAK_FENCE);
		}
		c.box(11,4,2,13,4,2,DARK_OAK_PLANKS);
		p.hanging(12,3,2);
		c.box(10,0,4,14,0,4,SPRUCE_PLANKS);
		c.box(10,-1,3,14,-1,4,STRIPPED_DARK_OAK_WOOD);
		c.state(12,-1,3,LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
		for (int x=10;x<=14;x++) p.across(x,1,4,SPRUCE_FENCE);
		p.corbel(14,-1,4,DARK_OAK_STAIRS,NORTH);
	}
}
