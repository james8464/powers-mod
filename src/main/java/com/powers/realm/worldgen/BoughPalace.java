package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BOOKSHELF;
import static net.minecraft.world.level.block.Blocks.CARTOGRAPHY_TABLE;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE_STAIRS;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.LOOM;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMITHING_TABLE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** The archive occupies the trunk. Above it, three chambers and the wardens' houses share the forks. */
final class BoughPalace extends CrownLandmarks {
	private static final Block BEAM = STRIPPED_SPRUCE_WOOD;
	private static final Block FRAME = DARK_OAK_WOOD;
	private static final int CROSSING = 22;

	BoughPalace(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-68, -17, 68, 46)) return;
		porch();
		hall(0,36,-11,32,20,false);
		hall(0,57,-11,29,16,false);
		hall(0,78,-11,26,12,true);
		hall(-51,36,11,33,10,false);
		hall(-51,57,12,32,9,true);
		hall(51,36,12,32,10,true);
		for (int side : SIDES) {
			bridge(side,36,20,41);
			bridge(side,57,16,42);
		}
		// The east bridge ends in an open belvedere lifted above the house's ridge.
		lookout();
		flight(15,-1);
		flight(36,1);
		flight(57,-1);
	}

	private void porch() {
		if (!c.near(-26,-11,26,41)) return;
		for (int s : SIDES) {
			int x = s*18;
			c.box(x-3,0,25,x+3,3,31,STONE_BRICKS);
			c.box(x-2,4,26,x+2,34,30,FRAME);
			for (int i : SIDES) {
				c.box(x+2*i,4,30,x+2*i,32,30,BEAM);
				c.box(x+2*i,4,26,x+2*i,32,26,BEAM);
			}
			for (int y : new int[]{4,14,25,33}) {
				c.box(x-3,y,25,x+3,y,31,c.base);
				c.box(x-2,y,31,x+2,y,31,CHISELED_STONE_BRICKS);
				c.put(x,y,31,c.lamp);
			}
			for (int z : new int[]{15,25,34}) {
				c.box(x,32,z,x,34,z,BEAM);
				c.line(x,22,28,x,34,z,FRAME);
				c.line(x,23,28,x,35,z,FRAME);
			}
			c.box(8*s,15,17,15*s,15,24,c.timber);
			c.box(9*s,16,15,13*s,21,25,AIR);
			c.box(6*s,15,15,12*s,15,17,c.timber);
		}
		arch(0,16,28,16,false,FRAME);
		arch(0,16,30,16,false,BEAM);
		c.box(-19,34,11,19,35,34,FRAME);
		c.box(-19,35,34,19,35,34,c.trim);
		c.box(-5,32,32,5,34,33,SPRUCE_PLANKS);
		c.box(-3,31,33,3,32,33,c.roof);
		c.put(0,32,33,c.lamp);
		for (int s : SIDES) {
			for (int z : new int[]{19,25,31}) {
				for (int i=1;i<=15;i++) {
					int h=32-i*i/19;
					c.box(i*s,h,z,i*s,34,z,FRAME);
					c.put(i*s,h-1,z,BEAM);
				}
			}
			c.box(15*s,22,14,15*s,23,25,BEAM);
			light(7*s,32,31,6);
		}
		for (int s : SIDES) {
			// Flower boxes follow the ascending stair cheek and the buttress carved out of the trunk.
			for (int i=0;i<15;i++) {
				int z=26+i, y=15-i;
				c.box(15*s,y-1,z,16*s,y,z,BEAM);
				c.put(15*s,y+1,z,i%3==0 ? FLOWERING_AZALEA_LEAVES : AZALEA_LEAVES);
				c.put(16*s,y+1,z,i%4==0 ? LANTERN : DARK_OAK_SLAB);
				if (i%4==0) c.box(16*s,1,z,16*s,y,z,FRAME);
			}
			for (int x=15; x<=21; x++) {
				int d=Math.abs(18-x);
				c.box(x*s,1,32,x*s,10-2*d,32,CHISELED_STONE_BRICKS);
				c.box(x*s,11-2*d,32,x*s,13-2*d,32,BEAM);
				c.put(x*s,14-2*d,32,c.roof);
				c.put(x*s,12-2*d,33,d==0 ? c.lamp : SPRUCE_SLAB);
			}
			for (int y : new int[]{15,26}) {
				c.box(15*s,y,31,21*s,y,33,FRAME);
				for (int i=-2;i<=2;i++) {
					int x=(18+i)*s, low=y-Math.floorMod(4*i+y,7);
					c.box(x,low,34,x,y+1,34,AZALEA_LEAVES);
					c.put(x,y+1,33,FLOWERING_AZALEA_LEAVES);
					if (i%2==0) c.put(x,low-1,34,SHROOMLIGHT);
				}
			}
		}
	}

	private void hall(int x, int y, int north, int south, int w, boolean gable) {
		if (!c.near(x-w-5,north-4,x+w+5,south+7)) return;
		int h = gable ? 12 : 15;
		int front = south+5;
		// A continuous deck with a narrower underside and deep beams visible between the corbels.
		c.box(x-w-2,y-2,north,x+w+2,y-2,front-2,FRAME);
		c.box(x-w-4,y-1,north-1,x+w+4,y-1,front,BEAM);
		c.box(x-w-4,y,north-1,x+w+4,y,front,c.timber);
		c.box(x-w-4,y+1,north-1,x+w+4,y+h,front,AIR);
		c.box(x-w,y+h,north,x+w,y+h,south,SPRUCE_PLANKS);
		for (int u=-w;u<=w;u++) {
			int i=x+u;
			bay(i,y,north,h,u,w,0,-1);
			bay(i,y,south,h,u,w,0,1);
			if (Math.abs(u)%5==0 || Math.abs(u)==w) {
				c.box(i,y-2,north,i,y-2,front,FRAME);
				c.box(i,y+h-1,north,i,y+h-1,south,FRAME);
				for (int dz=0;dz<=5;dz++) {
					int foot=y-6+dz*4/5;
					c.box(i,foot,south-1+dz,i,foot+2,south-1+dz,BEAM);
				}
			}
		}
		for (int side : SIDES) {
			int wall = x+side*w;
			for (int z=north+1;z<south;z++) bay(wall,y,z,h,z-CROSSING,99,side,0);
			for (int z=north;z<=south;z+=5) {
				c.box(wall+side,y-2,z,wall+side*4,y-2,z,FRAME);
				for (int k=0;k<5;k++) c.box(wall+side*k,y-6+k,z,wall+side*k,y-5+k,z,BEAM);
			}
			c.box(wall+4*side,y+1,north-1,wall+4*side,y+1,front,DARK_OAK_SLAB);
			c.box(wall,y+1,north-1,wall+4*side,y+1,north-1,BEAM);
		}
		if (!gable) {
			// Rest the next floor on stepped green eaves.
			for (int j=0;j<4;j++) {
				int d=4-j;
				c.box(x-w-d,y+h+j,north-1,x+w+d,y+h+j,south+d,j==0 ? FRAME : c.roof);
			}
		} else roof(x,y+h,north,south,w);
		door(x,y,south);
		if (x==0 && y==36) roseWindow(y+10,south);
		balcony(x,y,front,w+4);
		furnish(x,y,north,south,w,h);
	}

	// Small panes sit behind a structural grid, with a deep sill and a timber counter inside.
	private void bay(int x,int y,int z,int h,int u,int width,int dx,int dz) {
		boolean beam = Math.abs(u)==width || u%5==0;
		c.box(x,y+1,z,x,y+h-1,z,beam ? BEAM : c.glass);
		if (beam) {
			c.box(x+dx,y+1,z+dz,x+dx,y+h,z+dz,FRAME);
			for (int i : new int[]{1,h-2}) c.put(x+dx,y+i,z+dz,i==1 ? c.base : c.trim);
			return;
		}
		c.box(x,y+1,z,x,y+2,z,Math.floorMod(x+z,5)==0 ? c.base : STONE_BRICKS);
		c.put(x,y+3,z,c.timber);
		c.put(x+dx,y+3,z+dz,SPRUCE_SLAB);
		c.put(x-dx,y+1,z-dz,SPRUCE_PLANKS);
		HallGlass.leaf(c,x,y,z,u);
		c.put(x,y+h-1,z,FRAME);
		if (Math.floorMod(u,5)==1 || Math.floorMod(u,5)==4)
			c.box(x,y+h-3,z,x,y+h-2,z,STRIPPED_OAK_WOOD);
		if (Math.floorMod(u,10)==2) {
			c.put(x,y+8,z,c.lamp);
			c.put(x+dx,y+h,z+dz,FRAME);
			light(x+dx*2,y+h,z+dz*2,4);
		}
	}

	// Light from the archive shines through four leaves in the carved oak roundel.
	private void roseWindow(int y,int z) {
		for (int u=-5;u<=5;u++) for (int v=-4;v<=4;v++) {
			int d=u*u+v*v;
			if (d>23) continue;
			boolean petal = (Math.abs(u)-2)*(Math.abs(u)-2)+(Math.abs(v)-2)*(Math.abs(v)-2)<=1;
			Block glass = d<=1 ? STAINED_GLASS.yellow() : petal ? STAINED_GLASS.lime() : c.glass;
			c.put(u,y+v,z,d<=1 || petal ? OCHRE_FROGLIGHT : glass);
			c.put(u,y+v,z+1,d>=16 ? c.trim : d>1 && (u==0 || v==0) ? FRAME : glass);
		}
	}

	private void door(int x,int y,int z) {
		c.box(x-2,y+1,z-1,x+2,y+5,z+1,AIR);
		c.box(x-2,y+4,z,x+2,y+5,z,c.glass);
		c.box(x-3,y+6,z,x+3,y+6,z+2,FRAME);
		for (int s : SIDES) {
			c.box(x+2*s,y+1,z,x+2*s,y+5,z+1,BEAM);
			c.box(x+s,y+1,z,x+s,y+3,z,c.timber);
			c.put(x+s,y+2,z+1,LANTERN);
			c.put(x+s,y+1,z+1,STONE_BRICKS);
			c.put(x+s,y+4,z+1,c.lamp);
		}
		c.put(x,y+3,z,FRAME);
		var lower = SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH);
		c.state(x,y+1,z,lower);
		c.state(x,y+2,z,lower.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
	}

	private void balcony(int x,int y,int front,int width) {
		int offset=x<0 ? -3 : x>0 ? 6 : y==36 ? 11 : -8;
		for (int i=-width;i<=width;i++) {
			int u=x+i, d=Math.abs(i-offset);
			c.put(u,y,front,FRAME);
			if (Math.abs(i)==width || i%8==0) {
				c.box(u,y+1,front,u,y+2,front,BEAM);
				c.put(u,y+3,front,Math.abs(i)==width ? LANTERN : DARK_OAK_SLAB);
			} else {
				c.put(u,y+1,front,SPRUCE_PLANKS);
				c.put(u,y+2,front,SPRUCE_SLAB);
			}
			// One large flowering creeper grows from the planter instead of a regular
			// fringe. It thins out at the tips, exposing the carved ends of the joists.
			if (d<=5) {
				int seed=RealmLandscape.hash(u,y);
				int drop=Math.max(0,7-d-seed%4);
				c.box(u,y-drop,front+1,u,y+2,front+1,OAK_LEAVES);
				c.box(u,y+1,front,u,y+3-d/3,front,d<3 ? FLOWERING_AZALEA_LEAVES : AZALEA_LEAVES);
				if (d==1) c.put(u,y-drop-1,front+1,SHROOMLIGHT);
			}
		}
	}

	private void light(int x,int y,int z,int drop) {
		c.put(x,y,z,FRAME);
		c.box(x,y-drop+1,z,x,y-1,z,IRON_CHAIN);
		c.state(x,y-drop,z,LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private void furnish(int x,int y,int north,int south,int w,int h) {
		int z=south-5;
		c.box(x-w+2,y,north+2,x+w-2,y,north+2,FRAME);
		c.box(x-4,y,z-2,x+4,y,z+1,c.trim);
		c.box(x-3,y+1,z-1,x+3,y+1,z,SPRUCE_PLANKS);
		c.put(x,y+2,z,LANTERN);
		for (int s : SIDES) {
			int i=x+s*(w-2);
			c.box(i,y+1,north+2,i,y+5,north+6,BOOKSHELF);
			c.box(i,y+1,south-8,i,y+1,south-3,c.timber);
			c.put(i,y+1,south-5,s>0 ? CARTOGRAPHY_TABLE : CRAFTING_TABLE);
			c.put(i,y+2,south-3,LANTERN);
			c.put(x+s*3,y+1,z,x==0 ? CARTOGRAPHY_TABLE : x>0 ? SMITHING_TABLE : LOOM);
			if (x==0 && y<78) {
				// The stairs are staggered across the middle. Keep clear of their landings.
				int aisle=(w-4)*s;
				for (int j=2;j<=south-14;j+=6) {
					c.box(aisle-1,y+1,j-1,aisle+1,y+1,j+1,BEAM);
					if (y==36) {
						c.box(aisle,y+2,j,aisle,y+5,j,FRAME);
						c.box(aisle-1,y+6,j-1,aisle+1,y+7,j+1,AZALEA_LEAVES);
						c.put(aisle,y+5,j+1,SHROOMLIGHT);
						c.put(aisle,y+8,j,FLOWERING_AZALEA_LEAVES);
					} else {
						c.box(aisle,y+2,j-1,aisle,y+4,j+1,BOOKSHELF);
						c.put(aisle,y+5,j,LANTERN);
					}
				}
			} else if (x!=0 && s>0) {
				for (int u=-3;u<=3;u++) {
					int row=north+3;
					if (x<0) {
						c.put(x+u,y+1,row,SPRUCE_PLANKS);
						c.box(x+u,y+2,row,x+u,y+2+Math.floorMod(u+y,3),row,
								u<0 ? Blocks.WOOL.green() : u==0 ? Blocks.WOOL.white() : Blocks.WOOL.lime());
					} else {
						c.box(x+u,y+1,row,x+u,y+2,row,STONE_BRICKS);
						c.put(x+u,y+3,row,u%2==0 ? Blocks.FLETCHING_TABLE : LANTERN);
					}
				}
			}
			for (int j=-2;j<=2;j+=2)
				c.stair(x+j,y+1,z-3*s,s>0 ? DARK_OAK_STAIRS : SPRUCE_STAIRS,s>0 ? Direction.NORTH : Direction.SOUTH);
			light(x+s*4,y+h,z,4);
		}
	}

	private void roof(int x,int y,int north,int south,int width) {
		int span=width+3;
		for (int i=-span;i<=span;i++) {
			int u=x+i, d=Math.abs(i);
			int rise=span-d+Math.max(0,5-d);
			if (x>0) rise=Math.min(8,rise);
			int crest=y+rise;
			if (d<=width) {
				for (int z : new int[]{north,south}) {
					c.box(u,y,z,u,crest,z,d==0 || d%5==0 ? FRAME : BEAM);
					if (d<=4 && rise>=7) {
						c.box(u,y+1,z,u,y+6-d,z,d==0 || d==4 ? c.trim : c.glass);
						if (d==2) c.put(u,y+2,z,c.lamp);
					}
				}
			}
			c.box(u,crest-1,north-2,u,crest,south+3,c.roof);
			for (int z=north-2;z<=south+3;z++) {
				if (z==north-2 || z==south+3 || (z-north)%9==0) {
					c.box(u,crest-1,z,u,crest+1,z,z==south+3 ? FRAME : BEAM);
				} else if (i!=0 && (x<=0 || rise<8)) {
					c.stair(u,crest+1,z,DARK_PRISMARINE_STAIRS,i<0 ? Direction.EAST : Direction.WEST);
				}
			}
			c.put(u,crest,south+4,c.trim);
			if (d%5==0) light(u,crest-1,south+3,2);
		}
		if (x<=0) {
			int crest=y+span+5;
			for (int z : new int[]{north-2,south+3}) {
				c.box(x,crest,z,x,crest+5,z,FRAME);
				c.put(x,crest+6,z,c.lamp);
				c.put(x,crest+7,z,END_ROD);
			}
		}
	}

	private void bridge(int side,int y,int start,int end) {
		if (!c.near(Math.min(side*start,side*end)-1,18,Math.max(side*start,side*end)+1,26)) return;
		for (int i=start-1;i<=end+1;i++) {
			int x=side*i, inset=Math.min(i-start,end-i);
			c.box(x,y,19,x,y,25,c.timber);
			c.box(x,y+1,20,x,y+5,24,AIR);
			for (int s : SIDES) {
				int z=CROSSING+3*s;
				c.put(x,y-1,z,FRAME);
				if (inset<1) {
					c.box(x,y+1,z,x,y+6,z,BEAM);
					c.box(x,y+6,z,x,y+6,CROSSING,FRAME);
				} else {
					c.box(x,y+1,z,x,y+5,z,AIR);
					c.put(x,y+1,z,DARK_OAK_PLANKS);
					c.put(x,y+2,z,SPRUCE_SLAB);
					if (inset<=7) c.box(x,y-9+inset,z,x,y-2,z,BEAM);
					if (inset%5==1) {
						c.box(x,y+1,z,x,y+3,z,FRAME);
						c.put(x,y+4,z,LANTERN);
						c.box(x,y-1,19,x,y-1,25,FRAME);
					}
				}
			}
		}
	}

	private void lookout() {
		if (!c.near(40,13,62,31)) return;
		c.box(42,56,14,60,56,30,FRAME);
		c.box(42,57,14,60,57,30,c.timber);
		c.box(42,58,14,60,68,30,AIR);
		for (int s : SIDES) {
			c.box(42,58,22+8*s,60,58,22+8*s,BEAM);
			c.box(51+s*9,58,14,51+s*9,58,30,BEAM);
			for (int i : SIDES) {
				int x=51+7*s, z=22+6*i;
				c.box(x,50,z,x,65,z,FRAME);
				c.put(x,61,z,c.lamp);
				c.box(x-1,65,z-1,x+1,65,z+1,BEAM);
			}
		}
		c.box(41,66,13,61,66,31,FRAME);
		for (int i=0;i<=11;i++) {
			int a=Math.max(1,11-i), b=Math.max(1,9-i);
			c.box(51-a,67+i,22-b,51+a,67+i,22+b,i==0 ? FRAME : c.roof);
			for (int s : SIDES) for (int t : SIDES) {
				c.box(51+s*a,67+i,22+t*b,51+s*a,68+i,22+t*b,BEAM);
			}
		}
		c.box(51,79,22,51,83,22,FRAME);
		c.put(51,84,22,OCHRE_FROGLIGHT);
		c.box(42,58,20,43,62,24,AIR);
		c.box(49,58,20,53,58,21,c.timber);
		c.put(51,58,21,CARTOGRAPHY_TABLE);
		light(51,66,21,4);
	}

	// Alternate sides so every flight opens onto a landing beside the next one.
	private void flight(int level,int direction) {
		if (!c.near(-11,-9,11,18)) return;
		int x=-7*direction;
		int start=direction<0 ? 15 : -6;
		if (level==15) {
			c.box(-11,15,16,11,15,18,c.timber);
			c.box(-11,16,16,11,21,18,AIR);
			c.box(-8,16,18,8,16,18,BEAM);
		}
		for (int i=1;i<=21;i++) {
			int y=level+i, z=start+direction*i;
			c.box(x-2,y+1,z,x+2,y+5,z,AIR);
			c.box(x-2,y-1,z,x+2,y-1,z,FRAME);
			for (int j=-2;j<=2;j++) c.stair(x+j,y,z,SPRUCE_STAIRS,direction>0 ? Direction.SOUTH : Direction.NORTH);
			for (int side : SIDES) {
				c.box(x+side*3,y-1,z,x+side*3,y+1,z,BEAM);
				if (i%5==0) c.put(x+side*3,y+2,z,LANTERN);
			}
		}
		int end=start+direction*22;
		c.box(-10,level+21,end,10,level+21,end+direction*2,c.timber);
		c.box(-10,level+22,end,10,level+26,end+direction*2,AIR);
	}
}
