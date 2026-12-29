package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Violet's council library. Joinery is dark plum, pages and work surfaces are pale birch. */
final class HouseOfNames {
	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block PINK=Blocks.STRIPPED_CHERRY_WOOD;
	private static final Block TILE=Blocks.DYED_TERRACOTTA.purple();
	private static final Block INK=Blocks.DEEPSLATE_TILES;
	private static final Block PEARL=Blocks.PEARLESCENT_FROGLIGHT;
	private HouseOfNames() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-25,-19,25,19)) return;
		c.box(-10,1,-11,10,1,15,Blocks.AIR);
		c.box(-10,0,-11,10,0,11,Blocks.SPRUCE_PLANKS);
		for(int s:new int[]{-1,1}) {
			// The copyists sit under the windows. The west wing is a bindery,
			// the east has a narrow staircase to the catalogue balcony.
			int off=s<0 ? -4:2;
			int x=s*15;
			var wing=new KingdomLot(c,x,off,0);
			wing.box(-6,1,-7,6,1,7,Blocks.AIR);
			wing.box(-6,0,-7,6,0,7,Blocks.DARK_OAK_PLANKS);
			for(int k=0;k<4;k++) {
				var w=wing.at(0,0,k);
				int r=k%2==0 ? 7 : 6;
				w.box(-6,1,r,6,8,r,Blocks.CALCITE);
				w.box(-6,1,r,6,2,r,Blocks.TUFF_BRICKS);
				for(int u=-6;u<=6;u+=3) {
					w.box(u,1,r,u,9,r,OAK);
					if(u>=6) continue;
					w.box(u+1,3,r,u+2,6,r,Blocks.STAINED_GLASS.magenta());
					w.box(u+1,2,r+1,u+2,2,r+1,Blocks.DARK_OAK_SLAB);
				}
				w.box(-6,8,r,6,8,r,OAK);
			}
			roof(wing,7,9,9,false);
			for(int k:new int[]{0,2}) {
				var face=wing.at(0,0,k);
				gable(face,7,7,9,false);
				face.box(-2,1,8,2,1,8,Blocks.POLISHED_TUFF);
				face.box(-2,2,8,2,2,8,Blocks.MOSS_BLOCK);
				face.box(-2,3,8,2,3,8,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			// A timber arch joins the side room to the great hall.
			c.box(9*s,1,off-2,10*s,6,off+2,Blocks.AIR);
			for(int z:new int[]{-10,-5,0,5,10}) {
				c.box(9*s,1,z,9*s,14,z,OAK);
				c.box(10*s,1,z,10*s,2,z,Blocks.TUFF_BRICKS);
				c.line(9*s,10,z,s,18,z,PINK);
				c.line(9*s,11,z,s,19,z,OAK);
				c.box(s,15,z,s,19,z,OAK);
				if(z==10) continue;
				c.box(9*s,8,z+1,9*s,13,z+4,Blocks.STAINED_GLASS.purple());
				c.box(9*s,12,z+2,9*s,13,z+3,Blocks.STAINED_GLASS.pink());
				c.box(9*s,14,z+1,9*s,14,z+4,OAK);
			}
			for(int z=-9;z<=9;z++) {
				if(Math.abs(z-off)<=2) {
					c.box(9*s,1,z,10*s,6,z,Blocks.AIR);
				} else {
					c.box(9*s,1,z,9*s,7,z,OAK);
					if(z%5!=0)c.box(8*s,1,z,8*s,6,z,Blocks.BOOKSHELF);
				}
			}
			c.box(s*9,7,-10,s*9,7,10,OAK);
		}
		var p=new KingdomLot(c,0,0,0);
		for(int k:new int[]{0,2}) {
			var f=p.at(0,0,k);
			f.box(-9,1,10,9,14,10,OAK);
			for(int s:new int[]{-1,1}) {
				f.box(3*s,2,10,7*s,12,10,Blocks.STAINED_GLASS.purple());
				f.box(4*s,4,10,6*s,10,10,Blocks.STAINED_GLASS.magenta());
				for(int x:new int[]{3,7,9}) {
					f.box(s*x,0,11,s*x,3,11,Blocks.POLISHED_TUFF);
					f.box(s*x,4,11,s*x,14,11,OAK);
					f.box(s*x,12,12,s*x,14,12,PINK);
				}
				f.line(s*3,8,11,s*7,12,11,OAK);
				f.line(s*3,12,11,s*7,8,11,OAK);
				f.put(s*5,10,11,PEARL);
				f.box(3*s,1,12,7*s,1,12,Blocks.MOSS_BLOCK);
				f.box(3*s,2,12,7*s,2,12,Blocks.FLOWERING_AZALEA_LEAVES);
			}
			gable(f,10,10,14,true);
		}
		p.box(-2,1,10,2,7,10,Blocks.AIR);
		p.box(-3,0,10,3,0,15,Blocks.DARK_OAK_PLANKS);
		p.box(-2,0,10,2,0,15,Blocks.BIRCH_PLANKS);
		for(int s:new int[]{-1,1}) {
			p.box(s*3,1,14,s*3,8,14,OAK);
			p.line(s*3,6,14,s,8,14,PINK);
			p.put(2*s,7,13,OAK);
			p.hanging(2*s,6,13);
		}
		p.box(-3,8,14,3,8,14,OAK);
		roof(p.at(0,13,0),4,3,9,false);
		roof(p,11,13,14,true);
		readingRoom(p);
		tree(c,-15,13);
	}

	// Dark edging follows the lifted corners. Three courses of slate at the eaves.
	private static void roof(KingdomLot p,int w,int depth,int h,boolean steep) {
		if(!p.near(-w-1,-depth-1,w+1,depth+1))return;
		for(int z=-depth;z<=depth;z++) {
			boolean end=Math.abs(z)==depth;
			for(int x=-w;x<=w;x++) {
				int d=w-Math.abs(x);
				int y=h+d+(steep?Math.max(0,d-6):0);
				if(end && d<3) y+=3-d;
				Block cap=end || d<2 || x==0 ? INK : d<4 ? Blocks.DYED_TERRACOTTA.blue() : TILE;
				p.box(x,y-1,z,x,y,z,cap);
				if(x!=0) p.stair(x,y+1,z,end ? Blocks.DEEPSLATE_TILE_STAIRS:Blocks.DARK_OAK_STAIRS,
						x<0?Direction.EAST:Direction.WEST);
				else {
					p.put(0,y+1,z,Blocks.DEEPSLATE_TILE_SLAB);
					if(end) p.box(0,y+1,z,0,y+4,z,OAK);
				}
			}
		}
	}

	private static void gable(KingdomLot p,int w,int z,int h,boolean tall) {
		for(int x=1-w;x<w;x++) {
			int d=w-Math.abs(x);
			int y=h+d+(tall?Math.max(0,d-5):0);
			p.box(x,h,z,x,y,z,x%3==0 ? OAK:PINK);
			p.put(x,y,z+1,OAK);
			if(tall && Math.abs(x)<=4) {
				int edge=4-Math.abs(x);
				p.box(x,h+5-edge,z+1,x,h+5+edge,z+1,Blocks.STAINED_GLASS.pink());
				p.put(x,h+5-edge,z+2,INK);
				p.put(x,h+5+edge,z+2,INK);
				p.put(x,h+5,z,PEARL);
			}
		}
		p.box(1-w,h,z+1,w-1,h,z+1,OAK);
	}

	private static void readingRoom(KingdomLot p) {
		p.box(-7,1,-9,7,11,-9,Blocks.BOOKSHELF);
		p.box(-7,8,-8,7,8,-5,Blocks.DARK_OAK_PLANKS);
		p.box(-7,8,-5,7,8,-4,Blocks.DARK_OAK_PLANKS);
		for(int z=-5;z<=0;z++) p.box(5,8,z,9,8,z,OAK);
		p.box(5,8,0,16,8,3,OAK);
		// Stair opening in the east room with a continuous walk back to the books.
		p.box(8,9,0,10,11,3,Blocks.AIR);
		p.box(11,8,2,17,8,6,OAK);
		NorthPass.flights(p.at(14,1,0),1,OAK,Blocks.DARK_OAK_STAIRS);
		for(int x=-7;x<=4;x++) {
			p.put(x,9,-4,Blocks.DARK_OAK_PLANKS);
			if(x%3==0) p.put(x,10,-4,Blocks.LANTERN);
		}
		for(int x:new int[]{-5,3}) for(int y=1;y<=8;y++)
			p.c.state(x,y,-8,Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		for(int x:new int[]{-7,-1,7}) {
			p.box(x,1,-9,x,11,-9,OAK);
			p.box(x,1,-5,x,7,-5,OAK);
			p.corbel(x,7,-4,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.put(x,5,-5,PEARL);
		}
		// Cut a run of brackets into the balcony fascia. Ladder openings meet the deck flush.
		for(int x=-7;x<=7;x++) {
			p.put(x,8,-4,PINK);
			if (x%3==0) p.hanging(x,7,-4);
			p.put(x,7,-9,OAK);
		}
		for(int s:new int[]{-1,1}) {
			p.box(5*s,0,-3,5*s,0,9,PINK);
			p.box(4*s,0,-3,4*s,0,9,OAK);
			for(int z:new int[]{-7,6}) {
				p.box(s*6,1,z,s*7,1,z,Blocks.SPRUCE_PLANKS);
				p.put(s*6,2,z,Blocks.POTTED_ALLIUM);
			}
			for(int x:new int[]{12,19}) {
				int z=s<0 ? -4 : 7;
				p.box(x,1,z,x,5,z,Blocks.BOOKSHELF);
				p.put(x,6,z,Blocks.LANTERN);
			}
		}
		p.box(-1,20,0,1,20,0,OAK);
		p.box(0,13,0,0,19,0,Blocks.IRON_CHAIN);
		p.box(-2,13,0,2,13,0,OAK);
		p.box(0,13,-2,0,13,2,OAK);
		for(int s:new int[]{-1,1}) {
			p.hanging(2*s,12,0);
			p.hanging(0,12,2*s);
			p.box(-3,1,2*s,3,1,2*s,Blocks.BIRCH_PLANKS);
			for(int x:new int[]{-2,0,2}) p.stair(x,1,3*s,Blocks.DARK_OAK_STAIRS,s>0?Direction.SOUTH:Direction.NORTH);
			p.put(-3*s,2,2*s,Blocks.LANTERN);
			p.box(-19,1,-4+4*s,-13,1,-4+4*s,Blocks.SPRUCE_PLANKS);
			p.workstation(-17,2,-4+4*s,Blocks.CARTOGRAPHY_TABLE);
			p.put(-15,2,-4+4*s,Blocks.LANTERN);
			p.box(-19,1,-6+4*s,-19,5,-5+4*s,Blocks.BOOKSHELF);
		}
		p.workstation(0,1,0,Blocks.LECTERN);
	}

	private static void tree(KingdomCanvas c,int x,int z) {
		c.box(x,1,z,x,7,z,Blocks.CHERRY_LOG);
		for(int i:new int[]{-4,0,4}) {
			c.line(x,5,z,x+i,9-Math.abs(i)/2,z+2,Blocks.CHERRY_WOOD);
			for(int a=-4;a<=4;a++) for(int b=-3;b<=3;b++) {
				int d=a*a+b*b;
				if(d>15+RealmLandscape.hash(a+i,b)%6) continue;
				int h=10-d/7-Math.abs(i)/2;
				c.box(x+i+a,h,z+b+2,x+i+a,h+2,z+b+2,Blocks.CHERRY_LEAVES);
			}
		}
	}
}
