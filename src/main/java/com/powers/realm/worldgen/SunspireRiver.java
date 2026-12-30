package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The south moat has eaten through a buttress. A plank crossing keeps the wall walk
 * in service while the masons work from a small landing below it. */
final class SunspireRiver {
	private SunspireRiver() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-11,237,11,276)) bridge(c);
		if (c.near(-110,240,110,276)) banks(c);
		if (c.near(27,218,54,252)) {
			breach(c);
			rebuild(c);
		}
		SwordGate.paint(c);
		SwordMarch.paint(c);
	}

	private static void banks(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) {
			int u=Math.abs(x);
			if (u<12 || u>110) continue;
			double bend=3.7*RealmLandscape.noise(x,18,19);
			for (int z=Math.max(240,c.minZ);z<=Math.min(276,c.minZ+15);z++) {
				if (z>252 && z<264) continue;
				int grain=RealmLandscape.hash(x,z);
				double ledge=RealmLandscape.noise(x,z,4);
				boolean inner=z<260;
				double margin=(inner ? 245-z : z-271)+bend+1.65*ledge;
				double slope=inner ? 1.0-(x-54)*(x-54)/196.0-(z-241)*(z-241)/81.0 : 0;
				if (margin< -2 && slope<=0) {
					// Keep the three-block-deep pool at the foot of each shelf.
					c.box(x,-4,z,x,-2,z,Blocks.WATER);
					c.box(x,-1,z,x,0,z,Blocks.AIR);
					continue;
				}
				int top=slope>0 ? (int)Math.round(4*slope+ledge) : margin< -1 ? -2 : margin<.5 ? -1 : 0;
				if (!inner && z>=275) top=0;
				boolean rock=inner && top<=0 && (ledge<.38 || margin<.5);
				c.box(x,-10,z,x,-3,z,Blocks.STONE);
				c.box(x,-2,z,x,top,z,rock ? Blocks.ANDESITE : Blocks.DIRT);
				Block cap=top<0 ? grain%4==1 ? Blocks.COBBLESTONE : Blocks.GRAVEL
						: rock ? grain%3==0 ? Blocks.TUFF : Blocks.STONE : Blocks.GRASS_BLOCK;
				c.put(x,top,z,cap);
				if (top<0) c.box(x,top+1,z,x,0,z,Blocks.AIR);
				if (cap==Blocks.GRASS_BLOCK && grain%4==1)
					c.put(x,top+1,z,grain%13==0 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS);
			}
		}
	}

	private static void bridge(KingdomCanvas c) {
		// Reuse the two submerged arches, cutwaters and the wider lamp bays.
		for (int z=Math.max(c.minZ,237);z<=Math.min(c.minZ+15,276);z++) {
			int middle=Math.abs(z-258);
			boolean joint=z==238 || z==244 || z==251 || z==258 || z==265 || z==272 || z==276;
			for (int x=-6;x<=6;x++) {
				int lane=Math.abs(x);
				if (joint) c.state(x,0,z,Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
						.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
				else if (lane==3 || lane==6) c.state(x,0,z,Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
						.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
				else c.put(x,0,z,lane<3 ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS);
			}
			if (z<241) continue;
			int width=middle<=1 ? 10 : middle<=2 ? 9 : middle==3 ? 8 : 7;
			for (int s : CrownLandmarks.SIDES) {
				int outer=s*width;
				c.box(7*s,0,z,outer,0,z,Blocks.DARK_OAK_PLANKS);
				if (middle==0 || middle==14) continue;
				c.box(7*s,1,z,outer,2,z,Blocks.AIR);
				if (middle%7==0 || middle==2 || middle==4 || z==241 || z==276) {
					c.put(outer,1,z,Blocks.STRIPPED_DARK_OAK_LOG);
					c.put(outer,2,z,Blocks.SPRUCE_SLAB);
				} else {
					var rail=new KingdomLot(c,outer,z,1);
					rail.across(0,1,0,Blocks.DARK_OAK_FENCE);
				}
				if (middle>=2 && middle<=4) {
					c.put(outer+s,1,z,Blocks.SPRUCE_WOOD);
					c.put(outer+s,2,z,Blocks.SPRUCE_SLAB);
					c.put(outer+s,0,z,Blocks.POLISHED_ANDESITE);
				}
			}
		}
		// The chains of the former lifting span still run to its two heel posts.
		for (int s : CrownLandmarks.SIDES) {
			var p=new KingdomLot(c,s*6,238,0);
			p.box(0,1,0,0,7,0,Blocks.STRIPPED_DARK_OAK_LOG);
			p.box(0,1,1,0,2,1,Blocks.SPRUCE_WOOD);
			p.stair(0,3,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.box(0,7,-1,0,7,2,Blocks.DARK_OAK_WOOD);
			p.corbel(0,6,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.put(0,8,0,Blocks.DARK_OAK_SLAB);
			p.hanging(0,6,2);
			p.box(0,6,3,0,7,3,Blocks.IRON_CHAIN);
			for (int i=0;i<5;i++) p.box(0,5-i,4+i,0,6-i,4+i,Blocks.IRON_CHAIN);
			p.put(0,1,9,Blocks.CHISELED_STONE_BRICKS);
		}
	}

	private static void breach(KingdomCanvas c) {
		c.box(29,1,221,35,17,238,Blocks.AIR);
		for (int z=Math.max(c.minZ,223);z<=Math.min(c.minZ+15,252);z++) {
			int centre=32+Math.clamp((z-229)/2,0,10);
			int left=centre-(z>=245 ? 4 : z>=235 ? 3 : 2);
			int right=z<=233 ? 34 : centre+(z>=248 ? 4 : z>=240 ? 3 : 2);
			if (z<=239) {
				for (int x : new int[]{left-2,left-1,right+1,right+2}) {
					c.box(x,-4,z,x,-1,z,z%4==1 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF_BRICKS);
					c.put(x,0,z,z%3==0 ? Blocks.POLISHED_ANDESITE : Blocks.CRACKED_STONE_BRICKS);
				}
			}
			for (int x=left;x<=right;x++) {
				c.box(x,-11,z,x,-6,z,Blocks.STONE);
				c.put(x,-5,z,(x+2*z)%5==0 ? Blocks.CLAY : Blocks.GRAVEL);
				c.box(x,-4,z,x,-2,z,Blocks.WATER);
				c.box(x,-1,z,x,2,z,Blocks.AIR);
			}
			if (z>=235 && z<=250) outcrop(c,right+1,z);
		}
		// Stone steps climb two blocks from the waterline to the foot of the wall stair.
		for (int x=30;x<=34;x++) {
			c.box(x,-4,222,x,-2,222,Blocks.STONE_BRICKS);
			c.stair(x,-1,222,Blocks.MOSSY_STONE_BRICK_STAIRS,Direction.NORTH);
			c.box(x,0,222,x,2,222,Blocks.AIR);
			c.stair(x,0,221,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			c.box(x,0,219,x,0,220,Blocks.POLISHED_ANDESITE);
		}
		c.box(35,0,219,36,0,221,Blocks.STONE_BRICKS);
		for (int x : new int[]{29,35}) {
			c.box(x,0,222,x,1,222,Blocks.POLISHED_ANDESITE);
			c.put(x,2,222,Blocks.LANTERN);
		}
	}

	// A low grassy lip on the outside bend. Its inner face shows fresh rock above
	// the old water stain. The last few shelves taper below the moat.
	private static void outcrop(KingdomCanvas c,int edge,int z) {
		int height=switch (z) {
			case 235,247 -> 1;
			case 236,237,246 -> 2;
			case 238,245 -> 3;
			case 239,240,244 -> 4;
			case 241,242,243 -> 5;
			case 248 -> 0;
			default -> -1;
		};
		int width=Math.min(9,Math.min(z-233,252-z));
		for (int i=0;i<width;i++) {
			int x=edge+i;
			int top=height-Math.max(0,i-2)-(i==0 && z%3!=1 ? 1 : 0);
			if (top< -1 || !c.near(x,z,x,z)) continue;
			int grain=RealmLandscape.hash(x,z);
			c.box(x,-11,z,x,-2,z,Blocks.STONE);
			c.put(x,-1,z,grain%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF);
			if (top<0) continue;
			if (top>0) c.box(x,0,z,x,top-1,z,grain%3==0 ? Blocks.ANDESITE : Blocks.STONE);
			if (top>1 && i>0) c.put(x,top-1,z,Blocks.DIRT);
			boolean grass=top>0 && (i>0 || grain%4!=0);
			c.put(x,top,z,grass ? Blocks.GRASS_BLOCK : Blocks.ANDESITE);
			if (grass && grain%3==0) c.put(x,top+1,z,grain%9==0 ? Blocks.DANDELION : Blocks.SHORT_GRASS);
		}
	}

	private static void rebuild(KingdomCanvas c) {
		// Broken ends of the two galleries, with the patrol walk temporarily narrowed.
		for (int x : new int[]{29,35}) {
			int out=x==29 ? 28 : 36;
			for (int z=225;z<=233;z++) {
				int h=3+RealmLandscape.hash(x,z)%4;
				c.box(x,1,z,x,h,z,Blocks.STONE_BRICKS);
				c.put(x,h+1,z,Blocks.CRACKED_STONE_BRICKS);
				if (z<227 || z>230) c.put(out,13,z,Blocks.SPRUCE_FENCE);
			}
			c.box(out,8,227,out,11,230,Blocks.SPRUCE_WOOD);
			c.box(x,8,228,x,11,229,Blocks.STRIPPED_SPRUCE_WOOD);
			c.put(x,10,230,Blocks.IRON_CHAIN);
			c.put(x,11,230,Blocks.DARK_OAK_WOOD);
		}
		c.box(29,12,227,35,12,230,Blocks.SPRUCE_PLANKS);
		var p=new KingdomLot(c,32,229,0);
		for (int z : new int[]{-3,2}) {
			p.box(-3,11,z,3,12,z,Blocks.DARK_OAK_WOOD);
			for (int x=-3;x<=3;x++) p.across(x,13,z,Blocks.SPRUCE_FENCE);
			for (int x : new int[]{-3,3}) {
				p.box(x,12,z,x,13,z,Blocks.STRIPPED_DARK_OAK_LOG);
				p.put(x,14,z,Blocks.LANTERN);
			}
		}
		// Drain-side scaffold. Reach the walk from the top of the bamboo stack.
		c.box(27,1,235,27,13,235,Blocks.STRIPPED_SPRUCE_LOG);
		c.box(27,12,232,29,12,235,Blocks.SPRUCE_PLANKS);
		c.box(28,13,231,28,16,235,Blocks.AIR);
		c.box(27,6,234,29,6,235,Blocks.SPRUCE_PLANKS);
		c.put(27,7,234,Blocks.BARREL);
		c.put(27,8,234,Blocks.LANTERN);
		var scaffold=Blocks.SCAFFOLDING.defaultBlockState().setValue(ScaffoldingBlock.DISTANCE,0);
		for (int y=1;y<=12;y++) c.state(28,y,236,scaffold);
		c.box(27,0,236,29,0,238,Blocks.OAK_PLANKS);
		c.put(27,1,237,Blocks.STONECUTTER);
		c.put(27,1,238,Blocks.BARREL);
		c.put(27,2,238,Blocks.LANTERN);
	}
}
