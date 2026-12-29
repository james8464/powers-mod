package com.powers.realm.worldgen;

import net.minecraft.core.Direction;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LIGHTNING_ROD;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** A timber cap over the shaft. The last flight comes up through a cut in the southern eave. */
final class IndigoCrown {
	private IndigoCrown() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-13,-13,13,13)) return;
		for (int x=-12;x<=12;x++) for (int z=-12;z<=12;z++) {
			int r=Math.max(Math.abs(x),Math.abs(z)),d=Math.abs(x)+Math.abs(z);
			if (r<=4 || d>18) continue;
			if (r==5) c.put(x,160,z,QUARTZ_BLOCK);
			else c.put(x,160,z,r==12 || d==18 ? DARK_OAK_PLANKS : SPRUCE_PLANKS);
			if (r>=10 && d>=15) c.put(x,159,z,STRIPPED_DARK_OAK_WOOD);
		}
		for (int turn=0;turn<4;turn++) {
			var p=new KingdomLot(c,0,0,turn);
			timber(p,turn);
			roof(p);
		}
		c.box(-4,158,10,4,160,10,AIR);
		c.box(4,161,6,6,164,11,AIR);
		c.box(0,181,0,0,189,0,DARK_OAK_LOG);
		c.box(-1,184,-1,1,184,1,DEEPSLATE_TILES);
		c.put(0,160,7,LODESTONE);
		c.put(0,190,0,LIGHTNING_ROD.waxed().oxidized());
	}

	private static void timber(KingdomLot p,int turn) {
		for (int s:new int[]{-1,1}) {
			int u=6*s;
			p.box(u,161,8,u,168,8,DARK_OAK_LOG);
			p.box(8*s,161,7,8*s,165,7,SPRUCE_WOOD);
			p.box(7*s,161,7,7*s,168,7,DARK_OAK_LOG);
			p.box(u,167,5,u,167,9,STRIPPED_SPRUCE_WOOD);
			p.box(3*s,157,8,3*s,159,11,STRIPPED_DARK_OAK_WOOD);
			if (turn==0) p.box(3*s,156,10,3*s,159,11,AIR);
			p.corbel(u,159,10,DARK_OAK_STAIRS,Direction.NORTH);
			p.box(2*s,161,9,2*s,166,9,STRIPPED_SPRUCE_WOOD);
			p.corbel(s,165,9,SPRUCE_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			if (turn!=0 || s<0) {
				p.box(4*s,161,9,5*s,166,9,SPRUCE_PLANKS);
				p.box(3*s,161,9,3*s,162,9,DARK_OAK_PLANKS);
				p.box(3*s,165,9,3*s,166,9,DARK_OAK_PLANKS);
			}
		}
		p.box(-6,166,9,6,166,9,DARK_OAK_LOG);
		p.box(-5,168,5,5,168,5,DARK_OAK_LOG);
		p.box(0,167,5,0,167,5,IRON_CHAIN);
		p.hanging(0,166,5);
		p.box(-1,161,10,1,161,10,SPRUCE_SLAB);
		if (turn==0) p.box(-1,161,10,1,161,10,AIR);
		for (int u:new int[]{-4,-3,2}) {
			int bottom=161+(turn+u+4)%6;
			p.put(u,167,6,OAK_LEAVES);
			for (int y=bottom;y<168;y++) p.at(u,5,2).vine(0,y,0);
		}
	}

	private static void roof(KingdomLot p) {
		for (int z=13;z>=1;z--) {
			int rise=13-z,y=164+rise+Math.max(0,rise-5);
			int width=Math.min(z,19-z-rise/2);
			for (int u=-width;u<=width;u++) {
				boolean seam=Math.abs(u)==width || u==0;
				p.box(u,y-1,z,u,y,z,seam ? DARK_OAK_PLANKS : SPRUCE_PLANKS);
				p.stair(u,y+1,z,seam ? DARK_OAK_STAIRS : SPRUCE_STAIRS,Direction.NORTH);
				if (z==13) p.corbel(u,y-2,z,DARK_OAK_STAIRS,Direction.NORTH);
			}
			for (int i=width+1;i<z;i++) {
				int v=width+z-i;
				p.box(i,y-1,v,i,y+1,v,SPRUCE_PLANKS);
				p.box(-i,y-1,v,-i,y+1,v,SPRUCE_PLANKS);
			}
		}
	}
}
