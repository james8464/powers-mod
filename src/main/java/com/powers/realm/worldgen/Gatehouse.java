package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A roofed guard chamber spans the two towers. Both the approach and the way out carry
 * a carved arch, with the raised portcullis set back inside the stonework. */
final class Gatehouse {
	private Gatehouse() {}

	static void paint(KingdomLot p) {
		Block stone=KingdomRamparts.stone(p);
		var m=HouseStyle.of(p);
		for (int x=-10; x<=10; x++) {
			int spring=11-Math.max(0,Math.abs(x)-3);
			p.box(x,spring,-5,x,11,5,stone);
			p.box(x,12,-6,x,12,6,p.c.timber);
			if (Math.abs(x)>=7) p.box(x,1,-5,x,spring,5,p.c.base);
			if (Math.abs(x)<7) {
				p.box(x,spring-1,3,x,spring,3,m.post());
				if (x%2==0) p.box(x,spring-3,3,x,spring-2,3,Blocks.IRON_BARS);
			}
		}
		for (int side=0; side<=2; side+=2) {
			KingdomLot face=p.at(0,0,side);
			arch(face,stone,m);
			guardroom(face,stone,m);
		}
		for (int s=-1; s<=1; s+=2) {
			p.box(6*s,1,-3,6*s,6,-3,m.post());
			p.box(6*s,1,3,6*s,6,3,m.post());
			p.box(6*s,6,-3,6*s,6,3,m.post());
			p.box(5*s,6,-2,5*s,6,2,m.timber());
			p.hanging(5*s,5,0);
			p.box(3*s,13,3,6*s,13,3,m.timber());
			p.put(6*s,14,3,Blocks.LANTERN);
			p.workstation(3*s,13,3,s<0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.FLETCHING_TABLE);
			p.stair(4*s,13,2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.box(4*s,19,-5,4*s,19,5,m.post());
			p.box(4*s,20,0,4*s,29,0,m.post());
		}
		for (int z=-8; z<=8; z++) {
			int rise=8-Math.abs(z);
			p.box(-10,21+rise,z,10,21+rise,z,m.roof());
			for (int x=-10; x<=10; x++) {
				if (z==0) p.put(x,30,0,m.ridge());
				else p.stair(x,22+rise,z,x%5==0 ? m.stair() : m.tile(),z<0 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		p.box(-8,20,-4,8,20,4,p.c.timber);
		p.box(-2,20,0,2,20,0,p.c.lamp);
	}

	private static void arch(KingdomLot p, Block stone, HouseStyle m) {
		for (int x=-9; x<=9; x++) {
			int a=Math.abs(x);
			int spring=11-Math.max(0,a-3);
			if (a>=7) {
				p.box(x,1,6,x,spring,6,stone);
				p.box(x,1,7,x,3,7,p.c.base);
				if (a>=8) p.box(x,1,8,x,2,8,p.c.base);
				p.box(x,4,7,x,5,7,m.foot());
			}
			p.box(x,spring,6,x,11,6,p.c.wall);
			p.box(x,spring,6,x,spring+1,7,stone);
			if (a>3) {
				Direction slope=x<0 ? Direction.WEST : Direction.EAST;
				p.corbel(x,spring-1,6,Blocks.TUFF_BRICK_STAIRS,slope);
				p.corbel(x,spring,7,Blocks.POLISHED_TUFF_STAIRS,slope);
			}
			p.put(x,spring+2,7,m.foot());
			if (a%3==0) {
				p.corbel(x,11,7,m.stair(),Direction.NORTH);
				p.put(x,12,7,m.post());
			}
		}
		for (int s=-1; s<=1; s+=2) {
			p.box(7*s,6,6,9*s,6,7,p.c.base);
			p.put(7*s,5,8,Blocks.CHISELED_TUFF_BRICKS);
			p.box(8*s,7,7,8*s,11,7,stone);
			p.put(8*s,9,8,m.timber());
			p.put(8*s,8,8,Blocks.IRON_CHAIN);
			p.hanging(8*s,7,8);
		}
		p.box(-1,11,7,1,12,7,m.post());
		p.put(0,10,7,Blocks.CHISELED_TUFF_BRICKS);
		p.put(0,10,6,p.c.lamp);
	}

	private static void guardroom(KingdomLot p, Block stone, HouseStyle m) {
		p.box(-10,13,5,10,20,5,stone);
		p.box(-10,13,6,10,13,6,p.c.base);
		p.box(-10,20,6,10,21,6,m.post());
		for (int s=-1; s<=1; s+=2) {
			p.box(5*s,14,5,7*s,18,5,p.c.glass);
			for (int a=5; a<=7; a++) {
				p.box(a*s,14,6,a*s,17,6,Blocks.IRON_BARS);
				p.corbel(a*s,19,6,m.stair(),Direction.NORTH);
			}
			p.box(4*s,13,6,4*s,20,6,m.post());
			p.box(8*s,13,6,8*s,20,6,m.post());
			p.box(4*s,20,7,8*s,20,7,m.timber());
			p.box(5*s,19,7,7*s,19,7,p.cloth());
			p.box(6*s,13,7,6*s,13,7,m.slab());
			p.put(6*s,18,7,p.cloth());
			p.put(6*s,17,7,p.c.trim);
			p.put(6*s,16,7,p.cloth());
			p.box(8*s,13,7,8*s,15,7,stone);
			p.put(8*s,19,8,m.post());
			p.put(8*s,18,8,Blocks.IRON_CHAIN);
			p.hanging(8*s,17,8);
		}
		// A steep timber cross-gable shelters a recessed, backlit city device.
		for (int x=-4; x<=4; x++) {
			int h=26-Math.abs(x);
			p.box(x,20,4,x,h,7,m.upper());
			p.box(x,h,4,x,h,8,m.post());
			if (x!=0) for (int z=4; z<=8; z++)
				p.stair(x,h+1,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			else p.box(x,h+1,4,x,h+1,8,m.ridge());
			// The wall watch faces each traveller with the same seal as the throne.
			if (Math.abs(x)==4) {
				p.box(x,14,7,x,22,7,m.post());
				continue;
			}
			p.box(x,14,7,x,22,7,m.post());
			for (int i=0;i<7;i++) {
				boolean device=RoyalDais.seal(p.c.index,x+3,i);
				p.put(x,21-i,7,device ? Blocks.SMOOTH_SANDSTONE : p.c.accent);
			}
			p.put(x,14,8,m.slab());
		}
		for (int s:CrownLandmarks.SIDES) {
			p.put(s*4,14,8,Blocks.LANTERN);
			p.put(s*4,13,8,m.post());
		}
	}
}
