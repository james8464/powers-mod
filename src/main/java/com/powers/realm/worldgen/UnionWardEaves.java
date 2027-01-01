package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.CHALK;
import static com.powers.realm.worldgen.UnionWardTimber.COPPER;
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.STEP;
import static com.powers.realm.worldgen.UnionWardTimber.TRIM;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

final class UnionWardEaves {
	static final Block APRICOT=Blocks.DYED_TERRACOTTA.orange(), GOLD=Blocks.CONCRETE.yellow();
	static final Block LACQUER=Blocks.CONCRETE.red();
	static final Block GLAZE=Blocks.CUT_COPPER_STAIRS.waxed().weathered();

	private UnionWardEaves() {}

	// A shuttered eyebrow over one or two window bays. Start at the face of the
	// dormer. Close the cheeks under its rake where it meets the old steep roof.
	static void dormer(KingdomLot p,int y,Block plaster,Block tile,boolean paired) {
		int w=paired?3:2,peak=y+4+w;
		for (int s:BOTH) {
			p.box(s*w,y,-3,s*w,y+3,0,plaster);
			p.box(s*w,y,0,s*w,y+3,0,POST);
			p.shutter(s*w,y+1,1,Blocks.SPRUCE_TRAPDOOR);
			p.shutter(s*w,y+2,1,Blocks.SPRUCE_TRAPDOOR);
			p.corbel(s*w,y-1,1,TRIM,NORTH);
			p.box(s*w,y,1,s*w,y,1,COPPER);
		}
		p.box(1-w,y,-1,w-1,y,0,BEAM);
		p.box(1-w,y+1,0,w-1,y+2,0,Blocks.GLASS);
		p.box(1-w,y+1,-1,w-1,y+2,-1,Blocks.AIR);
		p.box(1-w,y,-2,w-1,y+3,-2,BEAM);
		p.put(0,y+2,-2,Blocks.OCHRE_FROGLIGHT);
		p.box(1-w,y,1,w-1,y,1,LIP);
		if (paired) p.box(0,y+1,0,0,y+2,0,BEAM);
		else p.put(0,y+2,0,Blocks.STAINED_GLASS.yellow());
		p.box(-w,y+3,0,w,y+3,0,BEAM);
		for (int d=0;d<=w+1;d++) {
			int h=peak-d;
			if (d<w && h>=y+5) p.box(-d,y+4,0,d,h-1,0,plaster);
			if (d==0) {
				p.box(0,h-1,-4,0,h,1,BEAM);
				p.box(0,h+1,-3,0,h+1,1,LIP);
				p.put(0,h,1,COPPER);
			} else for (int s:BOTH) {
				int x=s*d;
				p.box(x,h-1,-4,x,h-1,1,BEAM);
				for (int z=-4;z<=1;z++) p.stair(x,h,z,z==1 || d>w?TRIM:tile,s<0?EAST:WEST);
			}
		}
		p.put(0,y+4,1,paired?OAK:BEAM);
		if (paired) {
			p.put(0,y+5,1,COPPER);
			p.box(-1,y+3,1,1,y+3,1,BEAM);
			p.corbel(-1,y+4,1,STEP,WEST);
			p.corbel(1,y+4,1,STEP,EAST);
		}
	}

	// The braces sit proud of the limewash. Keep the jogs half a step apart
	// so the low sun picks up the frame even from the other side of a lane.
	static void cross(KingdomLot p,int y,Block paint) {
		p.box(-2,y,0,2,y+4,0,paint);
		p.box(-2,y-1,1,2,y-1,1,BEAM);
		p.box(-2,y+5,1,2,y+5,1,BEAM);
		for (int s:BOTH) {
			p.box(s*3,y-1,0,s*3,y+5,0,POST);
			p.box(s*3,y-1,1,s*3,y+5,1,BEAM);
			p.stair(2*s,y,1,TRIM,s<0?EAST:WEST);
			p.stair(s,y+1,1,STEP,s<0?EAST:WEST);
			p.corbel(s,y+3,1,STEP,s<0?EAST:WEST);
			p.corbel(2*s,y+4,1,TRIM,s<0?EAST:WEST);
		}
		p.put(0,y+2,1,POST);
		p.shutter(0,y+2,2,Blocks.SPRUCE_TRAPDOOR);
	}

	static void brace(KingdomLot p,int y) {
		p.box(0,y,1,0,y+2,1,POST);
		p.put(0,y,1,COPPER);
		p.corbel(-1,y+2,1,STEP,EAST);
		p.corbel(1,y+2,1,STEP,WEST);
		p.put(0,y+3,1,BEAM);
		p.shutter(0,y+3,2,Blocks.SPRUCE_TRAPDOOR);
	}

	static void clerestory(KingdomLot p,int h,int length,Block infill,Block tile) {
		p.box(-1,h-2,-length,1,h-1,length,BEAM);
		for (int s:BOTH) {
			p.box(s,h,-length,s,h+1,length,infill);
			p.box(s,h+2,-length,s,h+2,length,OAK);
			for (int z=-length;z<=length;z+=2) p.box(s,h,z,s,h+2,z,POST);
			p.box(0,h,s*length,0,h+2,s*length,CHALK);
			for (int z=-length-1;z<=length+1;z++) {
				p.stair(s*2,h+2,z,TRIM,s<0?EAST:WEST);
				p.stair(s,h+3,z,tile,s<0?EAST:WEST);
			}
			p.put(0,h+1,s*(length+1),COPPER);
		}
		p.box(0,h,-length+1,0,h+1,length-1,Blocks.OCHRE_FROGLIGHT);
		p.box(0,h+2,-length,0,h+2,length,BEAM);
		p.box(0,h+3,-length-1,0,h+3,length+1,BEAM);
		p.box(0,h+4,-length-1,0,h+4,length+1,LIP);
	}
}
