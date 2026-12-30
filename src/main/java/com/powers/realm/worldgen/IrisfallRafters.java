package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.IrisfallHouse.BARK;
import static com.powers.realm.worldgen.IrisfallHouse.MILK;
import static com.powers.realm.worldgen.IrisfallHouse.OAK;
import static com.powers.realm.worldgen.IrisfallHouse.PEARL;
import static com.powers.realm.worldgen.IrisfallHouse.PINK;
import static com.powers.realm.worldgen.IrisfallHouse.PLUM;
import static com.powers.realm.worldgen.IrisfallHouse.SIDES;

/** Two paired hammerbeams carry the long roof. Glass replaces the boards
 * directly over the table. The smaller porch roof dips beneath the gable. */
final class IrisfallRafters {
	private static final int[] RISE={20,19,18,17,15,13,11,10,9,8,7,6,6};
	private static final Block TILE=Blocks.PURPUR_BLOCK;
	private static final Block COPING=Blocks.PURPUR_STAIRS;

	private IrisfallRafters() {}

	static int height(int x) { return RISE[x]; }

	static void roof(KingdomLot p) {
		for (int x=-12;x<=12;x++) {
			int a=Math.abs(x), h=height(a), foot=a==12 ? h-1 : height(a+1)-1;
			if (!p.near(x,-13,x,13)) continue;
			Direction slope=x<0 ? Direction.EAST : Direction.WEST;
			Block lining=a>=10 ? BARK : a==8 || a==3 ? PLUM : a==6 || a<3 ? PINK : MILK;
			p.box(x,foot,-12,x,h-1,12,lining);
			for (int z=-12;z<=12;z++) {
				int b=Math.abs(z);
				if (a<=2 && b<=4) {
					// The light well has a narrow band of rose glass on each curb.
					p.box(x,foot,z,x,h,z,a==2 ? Blocks.STAINED_GLASS.pink() : Blocks.GLASS);
				} else if (a==0) {
					p.put(0,h,z,PLUM);
					p.put(0,h+1,z,Blocks.CHERRY_SLAB);
				} else {
					boolean edge=b>=11 || a==11 || a==3;
					boolean seam=b==5 || b==10;
					p.stair(x,h,z,edge ? Blocks.CHERRY_STAIRS : seam ? Blocks.CRIMSON_STAIRS : COPING,slope);
					if (h-foot==3) p.put(x,h-1,z,edge ? PINK : seam ? PLUM : TILE);
				}
			}
			if (a<=8) for (int z:new int[]{-5,5}) {
				p.box(x,foot-1,z,x,h-1,z,OAK);
				if (a>=3 && a<=6) p.corbel(x,foot-2,z,Blocks.DARK_OAK_STAIRS,slope.getOpposite());
				if (a==3) p.put(x,foot-1,z,PINK);
			}
			for (int s:SIDES) {
				if (a==12) continue;
				p.box(x,foot-1,12*s,x,h-1,12*s,BARK);
				p.box(x,foot,13*s,x,h-1,13*s,PLUM);
				if (a>0) p.stair(x,h,13*s,COPING,slope);
				if (a==3 || a==8) p.put(x,foot-1,13*s,Blocks.CHISELED_QUARTZ_BLOCK);
			}
		}
		for (int s:SIDES) {
			p.box(12*s,5,-12,12*s,5,12,OAK);
			for (int z=-10;z<=10;z+=5) {
				p.box(10*s,5,z,12*s,5,z,BARK);
				p.corbel(11*s,4,z,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
				p.put(12*s,4,z,Blocks.CHERRY_FENCE);
				p.hanging(12*s,3,z);
			}
			// Taper the two ridge ends by one scale at a time.
			var f=p.at(0,0,s<0?2:0);
			f.box(0,18,10,0,21,13,BARK);
			f.box(0,21,8,0,21,11,PINK);
			f.stair(0,22,11,COPING,Direction.SOUTH);
			f.box(0,22,12,0,22,13,TILE);
			f.put(0,23,13,Blocks.PURPUR_SLAB);
			f.put(0,20,14,Blocks.CHERRY_TRAPDOOR);
			f.put(0,19,13,PEARL);
			f.box(0,15,11,0,18,12,BARK);
			for (int j:SIDES) {
				f.box(2*j,12,11,2*j,15,11,OAK);
				f.box(j,13,11,j,15,11,PINK);
				f.put(j,14,12,Blocks.CHERRY_TRAPDOOR);
				f.corbel(2*j,14,12,Blocks.CRIMSON_STAIRS,j<0?Direction.WEST:Direction.EAST);
			}
			f.put(0,14,11,PEARL);
			f.put(0,14,12,Blocks.STAINED_GLASS.pink());
		}
		// Exposed ribs across the light well. The centre panes stay clear.
		for (int z:new int[]{-4,0,4}) {
			p.put(0,21,z,Blocks.CHERRY_SLAB);
			for (int s:SIDES) {
				p.stair(s,20,z,Blocks.CHERRY_STAIRS,s<0 ? Direction.EAST : Direction.WEST);
				p.stair(2*s,19,z,COPING,s<0 ? Direction.EAST : Direction.WEST);
			}
		}
		for (int z:new int[]{-5,5}) brace(p.at(0,z,0));
	}

	private static void brace(KingdomLot p) {
		for (int s:SIDES) {
			p.box(8*s,1,0,8*s,7,0,OAK);
			p.box(8*s,1,0,8*s,2,0,Blocks.POLISHED_TUFF);
			p.put(8*s,3,0,Blocks.CHISELED_TUFF_BRICKS);
			p.box(5*s,7,0,8*s,7,0,BARK);
			p.box(5*s,7,0,5*s,11,0,PLUM);
			p.line(7*s,4,0,5*s,6,0,OAK);
			p.line(7*s,5,0,5*s,7,0,OAK);
			p.line(4*s,9,0,2*s,11,0,OAK);
			p.line(4*s,10,0,2*s,12,0,OAK);
			p.put(5*s,7,1,PINK);
			p.put(5*s,7,-1,PINK);
			p.box(2*s,12,0,2*s,15,0,PINK);
			p.box(2*s,14,0,3*s,14,0,BARK);
		}
		p.box(-4,11,0,4,11,0,BARK);
		p.box(0,12,0,0,17,0,PLUM);
		p.put(0,11,0,Blocks.CHISELED_QUARTZ_BLOCK);
	}

	static void porch(KingdomLot p) {
		p.box(-5,-2,11,5,-1,13,Blocks.TUFF_BRICKS);
		p.box(-5,0,11,5,0,13,Blocks.POLISHED_ANDESITE);
		p.box(-2,0,10,2,0,12,Blocks.DARK_OAK_PLANKS);
		p.box(-1,0,10,1,0,12,Blocks.CHERRY_PLANKS);
		p.put(0,0,13,Blocks.CHISELED_STONE_BRICKS);
		for (int s:SIDES) {
			int x=4*s;
			p.box(x-1,1,12,x+1,1,13,Blocks.TUFF_BRICKS);
			p.box(x,2,12,x,5,13,OAK);
			p.put(x,2,13,Blocks.CHISELED_STONE_BRICKS);
			p.box(x,6,11,x,6,14,BARK);
			p.put(x+s,2,13,Blocks.MOSS_BLOCK);
			p.put(x+s,3,13,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(3*s,2,13,Blocks.LANTERN);
			p.line(4*s,4,13,2*s,6,13,BARK);
			p.corbel(s*3,4,13,Blocks.DARK_OAK_STAIRS,s<0 ? Direction.WEST : Direction.EAST);
			p.box(6*s,-1,12,9*s,0,12,Blocks.STONE_BRICKS);
			p.box(6*s,1,12,9*s,1,12,Blocks.MOSS_BLOCK);
			p.put(s*6,2,12,Blocks.WHITE_TULIP);
			p.put(s*7,2,12,Blocks.ALLIUM);
			p.put(s*8,2,12,Blocks.AZALEA_LEAVES);
			p.put(s*9,2,12,Blocks.FLOWERING_AZALEA_LEAVES);
			for (int i=6;i<=9;i++) p.shutter(s*i,1,13,Blocks.CHERRY_TRAPDOOR);
		}
		p.box(-3,6,13,3,6,13,OAK);
		p.box(-2,5,12,2,5,12,PINK);
		p.put(0,5,13,Blocks.COBBLESTONE);
		p.put(0,6,13,Blocks.CHISELED_STONE_BRICKS);
		p.hanging(0,4,13);
		for (int x=-5;x<=5;x++) {
			int a=Math.abs(x), h=12-a-(a>1 ? 1 : 0);
			Direction in=x<0 ? Direction.EAST : Direction.WEST;
			p.box(x,h-2,11,x,h-1,14,OAK);
			if (h>=8) p.box(x,7,13,x,h-1,13,a==0 ? PINK : PLUM);
			if (a==0) {
				p.box(0,h,11,0,h,14,TILE);
				p.box(0,h+1,12,0,h+1,14,Blocks.CHERRY_SLAB);
			} else for (int z=11;z<=14;z++) p.stair(x,h,z,z==14 ? Blocks.CHERRY_STAIRS : COPING,in);
		}
		for (int s:SIDES) {
			p.box(s,7,13,s,8,13,Blocks.STAINED_GLASS.pink());
			p.put(2*s,7,13,Blocks.PURPUR_PILLAR);
			p.put(s,9,13,PINK);
		}
		p.put(0,8,13,PEARL);
		p.put(0,8,14,Blocks.CHISELED_QUARTZ_BLOCK);
	}

	static void oriel(KingdomLot p) {
		for (int x=-4;x<=4;x++) {
			int h=12-Math.abs(x);
			p.box(x,h-2,-1,x,h-1,5,OAK);
			if (x==0) {
				p.box(x,h,-1,x,h,5,TILE);
				p.box(x,h+1,1,x,h+1,5,Blocks.CHERRY_SLAB);
			} else for (int z=-1;z<=5;z++)
				p.stair(x,h,z,z==5 ? Blocks.CHERRY_STAIRS : COPING,x<0 ? Direction.EAST : Direction.WEST);
			if (h>=9) p.box(x,8,4,x,h-1,4,x==0 ? Blocks.STAINED_GLASS.pink() : PINK);
		}
		p.box(0,8,4,0,10,4,Blocks.STAINED_GLASS.white());
		p.put(0,9,5,PLUM);
		p.put(0,9,4,PEARL);
	}
}
