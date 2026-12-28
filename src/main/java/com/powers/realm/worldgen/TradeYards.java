package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Machinery and outbuildings belonging to the trade on each plot. */
final class TradeYards {
	private TradeYards() {}

	static void kiln(KingdomLot p,int style) {
		var m=HouseStyle.of(p);
		int height=22+Math.floorMod(style*7+p.c.index,11);
		for(int h=1;h<=height;h++) {
			int radius=h<=7 ? 6 : Math.max(2,6-(h-7)/2);
			int neck=h>14 ? (style%2==0 ? 1 : -1) : 0;
			int span=h<=7 ? 2 : 1;
			boolean ring=h==3 || h==8 || h==14 || h==height-2;
			int r=radius+(ring ? 1 : 0);
			for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) {
				if(Math.abs(x)+Math.abs(z)>2*r-span || h>9 && Math.max(Math.abs(x),Math.abs(z))<2) continue;
				double wear=RealmLandscape.noise(x+h/2,z+style,4);
				Block brick=h<4 || h>height-4 ? Blocks.DEEPSLATE_BRICKS :
						weathered(h,wear) ? Blocks.MUD_BRICKS : Blocks.BRICKS;
				p.put(x+neck,h,z,ring ? Blocks.POLISHED_BLACKSTONE_BRICKS : brick);
			}
		}
		int flue=style%2==0 ? 1 : -1;
		p.box(flue-1,10,-1,flue+1,10,1,Blocks.SHROOMLIGHT);
		for(int s:new int[]{-1,1}) {
			p.box(5*s,1,5,5*s,8,7,m.foot());
			for(int y=4;y<=7;y++) p.put(5*s,y,7,p.c.trim);
			p.box(7*s,1,-4,8*s,2,0,Blocks.COAL_BLOCK);
			p.put(7*s,3,-2,Blocks.RAW_IRON_BLOCK);
			p.line(6*s,9,6,3*s,14,3,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.corbel(4*s,7,8,m.stair(),Direction.NORTH);
			p.box(4*s,8,7,4*s,8,9,m.post());
			p.hanging(4*s,7,9);
			for(int i=0;i<=5;i++) {
				int y=11-i/2;
				p.box(i*s,y,4,i*s,y,9,m.roof());
				p.stair(i*s,y,10,m.tile(),Direction.NORTH);
				p.put(i*s,y-1,9,m.post());
			}
		}
		p.box(-3,1,5,3,5,6,Blocks.BLACKSTONE);
		p.box(-2,1,6,2,3,6,Blocks.SHROOMLIGHT);
		p.box(-1,4,6,1,4,6,Blocks.SHROOMLIGHT);
		p.box(-2,1,7,2,4,7,Blocks.COPPER_GRATE.waxed().weathered());
		p.box(-6,7,7,6,7,8,m.timber());
		p.box(-2,0,8,2,0,10,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.put(3,1,9,Blocks.CAULDRON);
		p.put(-3,1,9,Blocks.ANVIL);
	}

	private static boolean weathered(int h,double wear) {
		return wear>.39 || h<8 && wear>0;
	}

	static void nursery(KingdomLot p,int seed) {
		var m=HouseStyle.of(p);
		for(int s:new int[]{-1,1}) {
			for(int x=1;x<=10;x++) {
				int y=11-x/2;
				p.put(s*x,y,8,m.roof());
				p.put(s*x,y-1,8,m.post());
				p.stair(s*x,y,-8,m.tile(),Direction.SOUTH);
				p.put(s*x,y-1,-8,m.timber());
				if(x==6 || x==9) {
					p.box(s*x,1,8,s*x,y-2,8,m.post());
					p.corbel(s*x,y-2,9,m.stair(),Direction.NORTH);
				}
			}
			p.box(9*s,5,-8,9*s,5,8,m.timber());
			p.box(10*s,5,-7,10*s,5,7,m.ridge());
			for(int z=-5;z<=5;z+=5) {
				p.box(s*9,1,z,s*9,5,z,m.post());
				p.box(s*10,1,z,s*10,3,z,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			p.box(2*s,1,8,2*s,6,8,m.post());
			p.box(3*s,1,8,5*s,1,8,m.timber());
			p.put(4*s,2,8,HouseFront.pot(p.c.index));
			p.put(5*s,2,8,Blocks.LANTERN);
			p.line(1*s,11,0,3*s,10,0,m.post());
		}
		p.box(0,11,-8,0,11,8,m.post());
		p.box(-2,6,7,2,6,8,m.timber());
		p.box(0,7,7,0,10,8,p.c.glass);
		p.put(0,8,8,p.c.lamp);
		if(seed%2==0) {
			p.box(-1,3,-6,-1,6,-6,Blocks.IRON_CHAIN);
			p.box(-1,7,-6,-1,10,-6,m.post());
			p.box(-1,10,-5,1,11,-3,m.foot());
			p.box(-1,12,-5,1,13,-3,Blocks.GLASS);
			p.box(-1,14,-5,1,14,-3,m.ridge());
			p.put(0,12,-4,p.c.lamp);
		}
	}

	static void course(KingdomLot p,int seed) {
		var m=HouseStyle.of(p);
		for(int z=-18;z<=18;z++) {
			p.put(0,1,z,Blocks.SPRUCE_FENCE);
			if(z%6==0) {
				p.box(0,1,z,0,2,z,m.post());
				p.put(0,3,z,Blocks.LANTERN);
			}
			for(int s:new int[]{-1,1}) {
				int track=4+(int)Math.round(RealmLandscape.noise(seed,z,6));
				p.put(track*s,0,z,z%4==0 ? Blocks.PACKED_MUD : Blocks.DIRT_PATH);
				if(z%8==0) {
					p.box(12*s,9,z,12*s,14,z,m.post());
					p.box(12*s,14,z,12*s,15,z+2,s==1 ? p.cloth() : Blocks.WOOL.white());
					p.put(12*s,13,z+2,p.c.accent);
				}
			}
		}
		for(int s:new int[]{-1,1}) {
			var end=p.at(0,0,s==1 ? 0 : 2);
			for(int x=2;x<=9;x++) {
				int rise=Math.abs(6-x);
				end.put(x,10-rise,20,p.c.roof);
				end.put(x,9-rise,20,m.post());
				if(x==2 || x==9) end.box(x,1,20,x,9-rise,20,m.post());
			}
			end.box(3,6,20,8,6,20,m.post());
			end.hanging(5,5,20);
			end.put(9,1,19,Blocks.BARREL);
			end.put(10,1,19,Blocks.HAY_BLOCK);
		}
	}

	static void mooring(KingdomLot p,int style) {
		var m=HouseStyle.of(p);
		int width=style%2==0 ? 4 : 5;
		for(int s:new int[]{-1,1}) {
			p.box(width*s,1,18,width*s,5,18,m.post());
			p.box(5*s,1,20,5*s,7,20,m.post());
			p.line(5*s,6,20,2*s,9,20,m.post());
			for(int x=1;x<=6;x++) {
				int y=12-x/2;
				p.box(x*s,y,17,x*s,y,21,m.roof());
				p.stair(x*s,y,22,m.tile(),Direction.NORTH);
				p.put(x*s,y-1,21,m.timber());
			}
			p.box(width*s,6,18,width*s,9,18,Blocks.IRON_CHAIN);
		}
		p.box(0,12,17,0,12,22,m.post());
		p.box(-6,8,20,6,8,20,m.timber());
		p.box(-4,6,18,4,6,18,m.timber());
		p.hanging(0,5,18);
		p.box(-5,1,19,5,1,19,m.foot());
		p.box(-3,2,19,3,2,19,Blocks.COPPER_GRATE.waxed().weathered());
		p.box(-3,2,20,3,2,20,m.post());
		p.box(6,1,14,7,1,17,Blocks.BARREL);
		p.put(6,2,16,Blocks.LANTERN);
	}
}
