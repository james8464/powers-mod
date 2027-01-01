package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.UnionWall.ASH;
import static com.powers.realm.worldgen.UnionWall.BEAM;
import static com.powers.realm.worldgen.UnionWall.CAP;
import static com.powers.realm.worldgen.UnionWall.CLOTH;
import static com.powers.realm.worldgen.UnionWall.FIELD;
import static com.powers.realm.worldgen.UnionWall.GLASS;
import static com.powers.realm.worldgen.UnionWall.GOLD;
import static com.powers.realm.worldgen.UnionWall.GREY;
import static com.powers.realm.worldgen.UnionWall.IRON;
import static com.powers.realm.worldgen.UnionWall.KEY;
import static com.powers.realm.worldgen.UnionWall.LIGHT;
import static com.powers.realm.worldgen.UnionWall.LIP;
import static com.powers.realm.worldgen.UnionWall.OAK;
import static com.powers.realm.worldgen.UnionWall.RIB;
import static com.powers.realm.worldgen.UnionWall.SEAM;
import static com.powers.realm.worldgen.UnionWall.SIDES;
import static com.powers.realm.worldgen.UnionWall.SILVER;
import static com.powers.realm.worldgen.UnionWall.STUD;
import static com.powers.realm.worldgen.UnionWall.TEAL;
import static com.powers.realm.worldgen.UnionWall.TOE;
import static com.powers.realm.worldgen.UnionWall.Watch;

/** Octagonal watch houses. The diagonal gates in their upper storeys follow the wall itself. */
final class UnionWallTower {
	private UnionWallTower() {}

	static void paint(KingdomCanvas c,int cx,int cz,int turn,Watch type,int company) {
		var p=new KingdomLot(c,cx,cz,turn);
		int r=type.radius;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int dx=Math.abs(x-cx),dz=Math.abs(z-cz),a=Math.max(dx,dz),b=Math.min(dx,dz);
			int edge=Math.max(a-r,a+b-r-r/2);
			if (a>r+1 || edge>2) continue;
			shaft(c,x,z,edge,a,b,r,company);
			int rr=x*x+z*z;
			if (rr>=153*153 && rr<=159*159) {
				// Each bay meets the crown of the rampart at a different angle.
				c.put(x,24,z,a==r ? SILVER : Blocks.SMOOTH_STONE);
				c.box(x,25,z,x,29,z,Blocks.AIR);
			}
		}
		for (int face=0;face<4;face++) lancet(p.at(0,0,face),r,company);
		if (type==Watch.GATE || type==Watch.KEEP) entry(p,r);
		rooms(p,r,company,type);
		crown(p,type,company);
	}

	private static void shaft(KingdomCanvas c,int x,int z,int edge,int a,int b,int r,int company) {
		if (edge<0) {
			c.box(x,1,z,x,29,z,Blocks.AIR);
			c.put(x,0,z,Blocks.STONE_BRICKS);
			for (int y=8;y<=32;y+=8) c.put(x,y,z,edge== -1 ? BEAM : Blocks.SPRUCE_PLANKS);
			c.put(x,40,z,Blocks.OAK_PLANKS);
			return;
		}
		if (edge==0) {
			c.box(x,0,z,x,2,z,TOE);
			c.box(x,3,z,x,6,z,ASH);
			c.box(x,7,z,x,9,z,Blocks.STONE_BRICKS);
			c.box(x,10,z,x,39,z,FIELD);
			c.put(x,8,z,GREY);
			c.put(x,16,z,SILVER);
			c.put(x,23,z,SEAM);
			c.put(x,30,z,GREY);
			c.put(x,32,z,BEAM);
			c.put(x,40,z,IRON);
			if (a<r && a-b<=1) {
				for (int h=0;h<40;h+=8) {
					c.put(x,h+2,z,sill(h));
					c.box(x,h+3,z,x,h+5,z,h>=24 ? GLASS[company] : Blocks.STAINED_GLASS.yellow());
					c.put(x,h+6,z,h>=24 ? KEY : sill(h));
				}
			}
			return;
		}
		c.box(x,0,z,x,3,z,TOE);
		c.put(x,4,z,Blocks.POLISHED_TUFF_SLAB);
		boolean jamb=b==r/2 || a==r && b==r/2+1;
		if (jamb) {
			c.box(x,4,z,x,7,z,ASH);
			c.box(x,8,z,x,22,z,SILVER);
			c.put(x,8,z,GREY);
			c.put(x,9,z,LIP);
			c.box(x,23,z,x,30,z,RIB);
			c.put(x,23,z,KEY);
			c.box(x,33,z,x,38,z,BEAM);
		}
		if (edge==1 || jamb) {
			c.put(x,25,z,SILVER);
			c.put(x,22,z,GREY);
			c.put(x,23,z,SILVER);
			c.put(x,24,z,LIP);
			c.box(x,31,z,x,32,z,b==2 ? STUD : LIP);
			c.box(x,39,z,x,40,z,BEAM);
		}
	}

	private static Block sill(int h) {
		return h<8 ? TOE : SILVER;
	}

	private static void lancet(KingdomLot p,int r,int company) {
		if (!p.near(-5,r-1,5,r+2)) return;
		for (int h=0;h<40;h+=8) {
			if (h==24) continue;
			boolean high=h==32;
			Block jamb=high ? BEAM : h==0 ? GREY : SILVER;
			int width=high ? 2 : 1;
			for (int x=-width;x<=width;x++) {
				int tip=h+6-Math.abs(x);
				p.box(x,h+2,r,x,tip,r,high && x!=0 ? Blocks.STAINED_GLASS.yellow() : GLASS[company]);
				p.put(x,tip+1,r,jamb);
				if (x==0) p.put(x,h+5,r-1,LIGHT);
			}
			p.box(-width,h+1,r+1,width,h+1,r+1,jamb);
			if (high) p.put(0,h+1,r+1,STUD);
			for (int s:SIDES) {
				int x=(width+1)*s;
				p.box(x,h+1,r+1,x,h+5,r+1,jamb);
				p.corbel(width*s,h+5,r+1,high ? Blocks.DARK_OAK_STAIRS : Blocks.QUARTZ_STAIRS,
						s>0 ? Direction.EAST : Direction.WEST);
				p.stair(x,h+6,r+1,high ? Blocks.DARK_OAK_STAIRS : Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
			}
			p.put(0,h+7,r+1,high ? GOLD : KEY);
		}
		for (int s:SIDES) {
			int x=s*(r/2);
			p.box(x,10,r+1,x,21,r+1,RIB);
			p.put(x,10,r+1,KEY);
			p.put(x,20,r+1,STUD);
			if (r<9) {
				p.corbel(x,31,r+2,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				p.put(x,32,r+2,CAP);
			}
		}
	}

	private static void entry(KingdomLot p,int r) {
		var d=p.at(0,0,2);
		d.box(-2,0,r-1,2,0,r+2,SILVER);
		d.box(-1,1,r-1,1,4,r+1,Blocks.AIR);
		d.box(-2,5,r+1,2,5,r+1,BEAM);
		d.put(0,5,r+1,STUD);
		for (int s:SIDES) {
			d.box(2*s,1,r+1,2*s,4,r+1,BEAM);
			d.put(2*s,1,r+1,GREY);
			d.put(2*s,5,r+2,OAK);
			d.hanging(2*s,4,r+2);
		}
	}

	private static void rooms(KingdomLot p,int r,int company,Watch type) {
		int well=r-3;
		// A continuous ladder with a landing on the north side of its well at each storey.
		for (int h=0;h<=32;h+=8) {
			p.box(-3,h+7,0,3,h+7,0,BEAM);
			p.put(0,h+6,0,Blocks.IRON_CHAIN);
			p.hanging(0,h+5,0);
			for (int s:SIDES) {
				p.box(s,h+1,well,s,h+1,well+1,Blocks.SPRUCE_PLANKS);
				p.put(s,h+2,well,Blocks.SPRUCE_FENCE);
			}
		}
		p.box(0,1,well+1,0,32,well+1,BEAM);
		var ladder=Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH);
		for (int y=1;y<=32;y++) p.state(0,y,well,ladder);
		int desk=r-2;
		p.box(-desk,1,-2,-desk,1,2,OAK);
		p.put(-desk,2,-1,Blocks.LANTERN);
		p.workstation(-desk,1,0,switch (company) {
			case 0 -> Blocks.SMITHING_TABLE;
			case 1 -> Blocks.LOOM;
			case 2 -> Blocks.STONECUTTER;
			case 3 -> Blocks.CARTOGRAPHY_TABLE;
			case 4 -> Blocks.SMOKER;
			case 5 -> Blocks.BLAST_FURNACE;
			default -> Blocks.FLETCHING_TABLE;
		});
		p.put(-desk,2,2,Blocks.POTTED_AZURE_BLUET);
		p.put(desk,1,0,Blocks.CRAFTING_TABLE);
		p.workstation(desk,1,1,Blocks.BARREL);
		p.workstation(desk,2,1,Blocks.BARREL);
		p.put(desk,1,2,Blocks.HAY_BLOCK);
		p.workstation(desk,1,-1,type==Watch.LANTERN ? Blocks.COMPOSTER : Blocks.GRINDSTONE);
		if (type==Watch.LANTERN) {
			p.box(-2,9,-desk,2,9,-desk,OAK);
			p.put(-2,10,-desk,Blocks.POTTED_FERN);
			p.workstation(0,9,-desk,Blocks.LOOM);
			p.put(1,10,-desk,CLOTH[company]);
			p.put(2,10,-desk,Blocks.WOOL.white());
			p.put(2,11,-desk,CLOTH[company]);
		} else if (type==Watch.NEEDLE) {
			for (int side:SIDES) {
				p.put(2*side,9,-desk,Blocks.TARGET);
				p.workstation(2*side,10,-desk,Blocks.BARREL);
			}
			p.workstation(0,9,-desk,Blocks.FLETCHING_TABLE);
		} else {
			p.box(-2,9,-desk,2,10,-desk,Blocks.BOOKSHELF);
			p.workstation(0,9,-desk+1,Blocks.LECTERN);
		}
		p.stair(2,9,0,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.box(-1,9,-1,0,9,0,Blocks.SPRUCE_SLAB);
		p.put(-1,9,-1,Blocks.CARTOGRAPHY_TABLE);
		p.put(-1,10,-1,Blocks.LANTERN);
		for (int s:SIDES) {
			p.box(3*s,17,-2,3*s,17,1,Blocks.SPRUCE_PLANKS);
			p.box(3*s,18,-1,3*s,18,1,Blocks.CARPET.white());
			p.put(3*s,18,-2,type==Watch.GATE ? Blocks.CARPET.yellow() : Blocks.CARPET.cyan());
			p.put(4*s,17,-2,Blocks.BARREL);
			p.put(4*s,18,-2,Blocks.LANTERN);
		}
		p.box(-2,33,-desk,2,33,-desk,BEAM);
		p.put(0,33,-desk,Blocks.CARTOGRAPHY_TABLE);
		p.put(-2,34,-desk,Blocks.LANTERN);
		p.put(2,34,-desk,Blocks.FLOWER_POT);
		p.stair(0,33,2-desk,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		if (type==Watch.GATE || type==Watch.KEEP) {
			p.box(-2,33,0,2,33,0,type==Watch.GATE ? Blocks.CARPET.red() : Blocks.CARPET.blue());
			p.put(desk,33,0,Blocks.BARREL);
			p.workstation(desk,34,0,Blocks.BELL);
		}
	}

	private static final int[] HIGH={10,10,9,8,8,7,7,6,6,6,5,5,5,4,4,4,3,3,3,2,2,1};
	private static final int[] POINT={10,9,8,7,6,6,5,5,5,4,4,3,3,2,2,1};
	private static final int[] HELM={9,8,7,6,6,5,4};
	private static final int[] BELL={6,5,5,4,3,3,2,1};

	private static void crown(KingdomLot p,Watch type,int company) {
		if (type==Watch.KEEP) {
			// An open, cross-braced belfry stands behind a scalloped fighting crown.
			for (int turn=0;turn<4;turn++) {
				var w=p.at(0,0,turn);
				w.box(-4,41,8,4,41,8,LIP);
				for (int i=-4;i<=4;i+=2) {
					w.put(i,42,8,FIELD);
					w.put(i,43,8,CAP);
				}
				w.box(-3,48,3,3,48,3,BEAM);
				w.box(3,41,3,3,48,3,BEAM);
				w.put(3,42,3,STUD);
				w.corbel(2,47,3,Blocks.DARK_OAK_STAIRS,Direction.EAST);
				w.corbel(-2,47,3,Blocks.DARK_OAK_STAIRS,Direction.WEST);
				w.box(4,41,4,4,45,4,RIB);
				w.put(4,46,4,KEY);
				w.put(4,47,4,Blocks.LANTERN);
			}
			p.box(-3,48,0,3,48,0,BEAM);
			p.box(0,46,0,0,47,0,Blocks.IRON_CHAIN);
			p.box(-1,44,-1,1,45,1,GOLD);
			p.box(-2,43,-1,2,43,1,STUD);
			p.box(-1,43,-2,1,43,2,STUD);
			p.put(0,42,0,LIGHT);
			roof(p,49,BELL,company);
			beacon(p,57,company);
		} else if (type==Watch.LANTERN) {
			roof(p,41,HELM,company);
			p.box(-1,48,-1,1,50,1,LIGHT);
			for (int turn=0;turn<4;turn++) {
				var w=p.at(0,0,turn);
				w.box(-1,48,2,1,50,2,GLASS[company]);
				w.box(2,48,2,2,50,2,BEAM);
				w.box(-2,51,2,2,51,2,TEAL);
				w.stair(0,51,3,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
			}
			p.box(-1,51,-1,1,52,1,SEAM);
			p.put(0,53,0,GOLD);
			p.put(0,54,0,Blocks.LANTERN);
		} else {
			int[] profile=type==Watch.GATE ? HIGH : POINT;
			roof(p,41,profile,company);
			for (int turn=0;turn<4;turn++) {
				var w=p.at(0,0,turn);
				int corner=type==Watch.GATE ? 6 : 5;
				var fin=w.at(corner,corner,0);
				fin.box(0,38,0,0,47,0,RIB);
				fin.put(0,47,0,STUD);
				fin.box(0,48,0,0,49,0,Blocks.DEEPSLATE_TILE_WALL);
				fin.put(0,50,0,Blocks.LANTERN);
				fin.put(0,43,1,KEY);
				fin.put(1,43,0,KEY);
			}
			beacon(p,41+profile.length,company);
		}
	}

	private static void roof(KingdomLot p,int base,int[] profile,int hue) {
		for (int i=0;i<profile.length;i++) {
			int r=profile[i], next=i+1<profile.length ? profile[i+1] : 0;
			int y=base+i;
			for (int x=-r;x<=r;x++) {
				int half=Math.min(r,r+r/2-Math.abs(x));
				if (!p.near(x,-half,x,half)) continue;
				for (int z=-half;z<=half;z++) {
					int a=Math.max(Math.abs(x),Math.abs(z)), b=Math.min(Math.abs(x),Math.abs(z));
					if (a<r && a<=next && a+b<r+r/2 && a+b<=next+next/2 && i>0) continue;
					boolean seam=b==0 || b==r/2 && a==r;
					Block tile=seam ? SEAM : a<r && a+b<r+r/2 ? IRON : TEAL;
					if (i==0) tile=seam ? STUD : IRON;
					if (i==profile.length-2) tile=GOLD;
					p.put(x,y,z,tile);
				}
			}
		}
		// The small dormer lights cast a narrow line of colour down the central roof seam.
		if (profile.length<12) return;
		for (int t=0;t<4;t++) {
			var w=p.at(0,0,t);
			int edge=profile[2];
			w.box(-1,base+2,edge,1,base+2,edge,BEAM);
			w.box(0,base+3,edge-1,0,base+4,edge-1,LIGHT);
			w.box(0,base+3,edge,0,base+4,edge,GLASS[hue]);
			for (int s:SIDES) {
				w.box(s,base+3,edge,s,base+4,edge,BEAM);
				w.stair(s,base+5,edge,Blocks.DEEPSLATE_TILE_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			}
			w.box(0,base+5,edge-2,0,base+5,edge,IRON);
			w.put(0,base+6,edge,Blocks.DEEPSLATE_TILE_SLAB);
		}
	}

	private static void beacon(KingdomLot p,int y,int company) {
		p.box(0,y,0,0,y+3,0,Blocks.DARK_OAK_FENCE);
		p.put(0,y+4,0,Blocks.LANTERN);
		p.box(1,y+1,0,1,y+3,0,CLOTH[company]);
		p.box(2,y+1,0,2,y+3,0,Blocks.WOOL.white());
		p.box(2,y+1,1,3,y+3,1,CLOTH[company]);
		p.box(4,y,1,4,y+2,1,CLOTH[company]);
		p.put(5,y+2,1,CLOTH[company]);
		p.put(5,y,1,CLOTH[company]);
	}
}
