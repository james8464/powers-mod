package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Blocks;

/** West of the lists the armoury connects to the old keep on the diagonal, above the firing line. */
final class KeepGallery extends CastleStone {
	private static final Block TILE = Blocks.RED_NETHER_BRICKS;
	private static final Block BEAM = Blocks.STRIPPED_SPRUCE_WOOD;

	KeepGallery(KingdomCanvas c) { super(c); }

	@Override void build() {
		belfry();
		if (c.near(-64,19,-32,52)) passage();
		if (c.near(47,35,77,65)) falconry();
		if (c.near(-18,-78,18,-42)) bellStages();
	}

	private void passage() {
		// Each slice overlaps its neighbour. Five unobstructed blocks between the parapets.
		for (int i=5;i<=25;i++) {
			int x=-33-i, z=20+i;
			c.box(x-3,28,z,x+3,28,z,Blocks.SPRUCE_PLANKS);
			c.box(x-3,29,z,x+3,34,z,Blocks.AIR);
			if (i<7 || i>23) continue;
			int spring=25-(i-15)*(i-15)/7;
			c.box(x-5,spring,z,x+5,27,z,STONE);
			c.box(x-4,27,z,x+4,27,z,TILE);
			for (int s : SIDES) {
				int u=x+5*s;
				c.box(u-s,28,z,u,29,z,BEAM);
				c.box(u,spring,z,u,spring+1,z,PALE);
				c.box(u,34,z,u,35,z,OAK);
				if ((i-7)%4==0) {
					c.box(u-s,29,z,u,34,z,OAK);
					c.put(u+s,28,z,OAK);
					c.put(u+s,29,z,Blocks.LANTERN);
					c.box(u,30,z,u,33,z,BEAM);
				} else c.put(u,30,z,Blocks.SPRUCE_SLAB);
			}
			for (int a=-6;a<=6;a++) {
				int roof=40-Math.abs(a);
				c.box(x+a,roof,z,x+a,roof+1,z,Math.abs(a)==6 || a==0 ? OAK : TILE);
			}
		}
		// Projecting box window and the hanging guild sign.
		c.box(-47,27,33,-40,28,38,BEAM);
		c.box(-45,29,34,-41,33,37,PALE);
		c.box(-44,30,35,-42,32,37,c.glass);
		c.box(-44,29,34,-42,33,35,Blocks.AIR);
		for (int y=0;y<=3;y++) c.box(-46+y,34+y,33,-40-y,34+y,38-y,TILE);
		c.box(-44,25,38,-42,27,38,OAK);
		c.box(-44,18,38,-42,24,38,Blocks.WOOL.red());
		c.put(-43,21,38,c.trim);
	}

	// The east tower was raised in timber after the last siege. The ladder comes out at the back.
	private void falconry() {
		int x=62,z=50;

		for (int s : SIDES) for (int t : SIDES) {
			c.box(x+6*s,37,z+6*t,x+6*s,50,z+6*t,OAK);
			c.box(x+8*s,37,z+3*t,x+8*s,49,z+3*t,BEAM);
			c.box(x+3*s,37,z+8*t,x+3*s,49,z+8*t,BEAM);
			brace(x+6*s,40,z+6*t,x+10*s,45,z+6*t,OAK);
			brace(x+6*s,40,z+6*t,x+6*s,45,z+10*t,OAK);
			c.put(x+6*s,38,z+5*t,OAK);
			c.put(x+6*s,39,z+5*t,Blocks.LANTERN);
		}
		course(x,45,z,0,11,BEAM);
		course(x,46,z,8,11,OAK);
		for (int y=47;y<=54;y++) {
			course(x,y,z,8,9,PALE);
			if (y==53) course(x,y,z,9,10,BEAM);
		}
		for (int s : SIDES) {
			for (int d=-3;d<=3;d+=3) {
				c.box(x+d,48,z+8*s,x+d,52,z+9*s,c.glass);
				c.box(x+8*s,48,z+d,x+9*s,52,z+d,c.glass);
				c.put(x+d,47,z+10*s,Blocks.SPRUCE_SLAB);
				c.put(x+10*s,47,z+d,Blocks.SPRUCE_SLAB);
			}
			c.box(x+5*s,47,z-5,x+5*s,54,z+5*s,OAK);
			c.box(x-5,47,z+5*s,x+5,54,z+5*s,OAK);
		}
		// The circular roof rises from a projecting timber eave.
		course(x,55,z,0,11,OAK);
		var ladder=Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,Direction.SOUTH);
		c.box(x,37,z-5,x,53,z-5,OAK);
		for (int y=37;y<=45;y++) c.state(x,y,z-4,ladder);
		c.box(x-1,46,z-4,x+1,49,z-2,Blocks.AIR);
		c.box(x-4,46,z-4,x-4,46,z+4,BEAM);
		c.put(x-4,46,z+1,Blocks.FLETCHING_TABLE);
		c.put(x-4,47,z+3,Blocks.LANTERN);
		c.box(x+4,46,z-4,x+4,46,z+4,BEAM);
		for (int d=-3;d<=3;d+=3) {
			c.put(x+4,47,z+d,Blocks.SPRUCE_FENCE);
			c.box(x+4,48,z+d-1,x+4,48,z+d+1,Blocks.SPRUCE_SLAB);
		}
		spire(x,56,z,12,25,TILE);
		pennon(x,81,z,Blocks.WOOL.red());
	}

	/** The bell shaft precedes the projecting stages so their beams key into its masonry. */
	private void belfry() {
		if (!c.near(-19,-77,19,-43)) return;
		for (int s : SIDES) {
			c.box(-13,1,-60+13*s,13,83,-60+14*s,PALE);
			c.box(13*s,1,-74,14*s,83,-46,PALE);
			for (int h=14; h<=80; h+=16) {
				lancet(0,h,-60+13*s,false,3,12,c.glass,STONE);
				lancet(13*s,h,-60,true,3,12,c.glass,STONE);
			}
			for (int t : SIDES) {
				int x=13*s, z=-60+13*t;
				c.box(x-2,1,z-2,x+2,88,z+2,STONE);
				spire(x,88,z,4,14,BladeKeep.ROOF);
			}
		}
		c.box(-4,1,-54,4,10,-45,Blocks.AIR);
		arch(0,8,-46,5,false,STONE);
		for (int s : SIDES) {
			c.box(10*s,1,-69,11*s,6,-51,Blocks.BOOKSHELF);
			bench(s*7,-60,Blocks.CARTOGRAPHY_TABLE);
		}
		chandelier(0,82,-60,65);
		battlements(0,83,-60,15,PALE);
		for (int x=-10;x<=10;x+=5) for (int s : SIDES) {
			c.box(x-1,84,-60+s*10,x+1,95,-60+s*10,OAK);
			c.box(s*10,84,-60+x-1,s*10,95,-60+x+1,OAK);
		}
		c.box(-11,95,-71,11,96,-49,OAK);
		c.box(-3,87,-63,3,91,-57,c.trim);
		c.box(-4,86,-64,4,87,-56,Blocks.RAW_GOLD_BLOCK);
		c.box(0,91,-60,0,95,-60,Blocks.IRON_CHAIN);
		spire(0,97,-60,16,26,BladeKeep.ROOF);
		pennon(0,123,-60,Blocks.WOOL.red());
	}

	private void bellStages() {
		for (int side=0;side<4;side++) {
			var p=new KingdomLot(c,0,-60,side);
			for (int y=10;y<=74;y+=16) {
				p.box(-11,y,14,11,y,15,Blocks.STONE_BRICKS);
				p.box(-11,y+1,15,11,y+1,15,Blocks.POLISHED_ANDESITE_SLAB);
				for (int s : SIDES) {
					p.box(s*6,y+1,14,s*7,y+15,15,BEAM);
					p.box(s*8,y-3,15,s*10,y,16,Blocks.COBBLESTONE);
					p.box(s*5,y+6,16,s*7,y+11,16,TILE);
					p.put(s*6,y+7,16,c.trim);
					p.put(s*6,y+12,16,Blocks.LANTERN);
					p.line(s*6,y+6,15,s*2,y+13,15,OAK);
				}
			}
		}
	}
}
