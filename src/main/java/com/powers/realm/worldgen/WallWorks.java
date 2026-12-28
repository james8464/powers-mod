package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Repair stages and overhanging hoardings on the moat side of the curtain. */
final class WallWorks {
	private WallWorks() {}

	static void fit(KingdomLot wall,int side) {
		int repair= switch((side+wall.c.index)%4) {
			case 0 -> 101;
			case 1 -> -194;
			case 2 -> -116;
			default -> 189;
		};
		if(wall.near(repair-9,232,repair+9,238)) scaffold(wall.at(repair,229,0),side);
		int shelter=repair<0 ? 126 : -134;
		if(wall.near(shelter-11,232,shelter+11,238)) hoarding(wall.at(shelter,229,0));
	}

	private static void scaffold(KingdomLot p,int side) {
		for(int u=-8;u<=8;u+=4) {
			p.box(u,1,7,u,18,7,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(u,1,6,u,3,8,p.c.base);
			p.box(u,8,5,u,9,7,Blocks.SPRUCE_WOOD);
			p.box(u,15,5,u,15,7,Blocks.SPRUCE_WOOD);
			if(u<8) {
				p.line(u,4,7,u+4,8,7,Blocks.STRIPPED_OAK_WOOD);
				p.line(u+4,10,7,u,14,7,Blocks.STRIPPED_OAK_WOOD);
			}
		}
		for(int h:new int[]{6,12,17}) {
			for(int x=-8;x<=8;x++) {
				p.box(x,h,5,x,h,7,Blocks.SPRUCE_PLANKS);
				if(Math.abs(x)>1) p.across(x,h+1,7,Blocks.SPRUCE_FENCE);
			}
		}
		p.box(-7,18,5,-5,18,6,Blocks.BRICKS);
		p.put(-6,19,6,Blocks.BARREL);
		p.put(7,13,6,Blocks.CRAFTING_TABLE);
		p.put(6,13,6,Blocks.LANTERN);
		p.put(4,7,6,Blocks.STONECUTTER);
		p.box(-1,17,5,0,21,5,Blocks.DARK_OAK_WOOD);
		p.box(0,21,3,0,21,9,Blocks.DARK_OAK_WOOD);
		p.line(0,17,5,0,21,8,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(0,side+9,9,0,20,9,Blocks.IRON_CHAIN);
		p.box(-1,side+7,8,1,side+8,9,Blocks.STRIPPED_OAK_WOOD);
		p.box(0,side+7,8,0,side+8,9,Blocks.DARK_OAK_WOOD);
	}

	private static void hoarding(KingdomLot p) {
		var m=HouseStyle.of(p);
		p.box(-10,12,5,10,12,8,m.timber());
		p.box(-9,13,5,9,16,7,Blocks.AIR);
		p.box(-10,13,8,10,14,8,m.post());
		for(int x=-10;x<=10;x++) {
			int pitch=Math.max(0,4-Math.abs(x));
			p.box(x,18,5,x,18,6,m.roof());
			p.box(x,17,7,x,17,8,m.roof());
			p.stair(x,17,9,m.tile(),Direction.NORTH);
			p.put(x,16,8,m.timber());
			if(x%4==0) {
				p.box(x,12,8,x,17,8,m.post());
				p.line(x,8,4,x,12,8,m.post());
				p.corbel(x,11,7,m.stair(),Direction.NORTH);
				p.hanging(x,16,7);
				p.put(x,17,7,m.post());
			} else if(Math.abs(x)%2!=0) p.put(x,15,8,m.upper());
			else p.put(x,15,8,Blocks.IRON_BARS);
			if(pitch>0) {
				p.box(x,17,7,x,17+pitch,8,m.upper());
				p.box(x,18+pitch,5,x,18+pitch,9,m.roof());
				p.put(x,17+pitch,9,m.post());
			}
		}
		p.box(0,18,8,0,20,8,p.cloth());
		p.put(0,19,9,p.c.accent);
		for(int s:new int[]{-1,1}) {
			p.box(10*s,13,5,10*s,17,8,m.post());
			p.put(9*s,13,7,Blocks.BARREL);
			p.put(9*s,14,7,Blocks.LANTERN);
		}
	}
}
