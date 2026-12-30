package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.WEST;

/** The eastern stair lands on a saddle between two projecting spurs of the hill. */
public final class SunrefugeCourt {
	public static final BlockPos THRONE=Sunrefuge.COURT.west(8).above(3);
	static final int[] SIDES={-1,1};
	private static final int[] BROW={14,14,14,14,17,18,19,18,17,16,16,16,16,16,17,18,19,20,19,18,17,16,15};
	private static final int[] HEEL={-16,-16,-16,-16,-16,-16,-16,-16,-16,-16,-16,-16,-17,-17,-18,-19,-18,-17,-16,-15,-14,-13,-12};

	private SunrefugeCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-22,-19,22,26)) return;
		ledge(c);
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-22,10,22,26)) approach(p);
		if (c.near(-18,3,18,15)) forecourt(p);
		if (c.near(-17,-14,17,11)) {
			SunrefugeHall.paint(p);
			SunrefugeRooms.paint(p);
		}
	}

	// A stepped wall follows the surviving rock. Leave the two sheltered
	// troughs between spurs a little damper than the exposed courses.
	private static void ledge(KingdomCanvas c) {
		for (int x=Math.max(-22,c.minX);x<=Math.min(22,c.minX+15);x++) {
			int a=Math.abs(x);
			for (int z=Math.max(HEEL[a],c.minZ);z<=Math.min(BROW[a],c.minZ+15);z++) {
				int edge=Math.min(BROW[a]-z,z-HEEL[a]);
				int side=side(z);
				if (a>side) continue;
				int low=ground(x,z);
				boolean rib=a==6 || a==17 || a==15 && z<0 || z==-6 || z==4;
				for (int y=low;y<0;y++) {
					Block b=edge>1 && side-a>1?Blocks.STONE:course(x,y,z,rib);
					c.put(x,y,z,b);
				}
				int seed=RealmLandscape.hash(x,z);
				if (edge==0 || a==side) {
					c.put(x,0,z,Blocks.POLISHED_ANDESITE);
					if (z>0 && a<4) continue;
					c.put(x,1,z,rib?Blocks.CHISELED_STONE_BRICKS:course(x,-1,z,false));
					if (rib) {
						c.put(x,2,z,Blocks.POLISHED_ANDESITE);
						c.put(x,3,z,Blocks.STONE_BRICK_SLAB);
					} else if (seed%5!=0) c.put(x,2,z,Blocks.COBBLESTONE_SLAB);
				} else if (a<=3 || a>=16 || z<=-13 || z>=13) {
					boolean rubbed=a<=2 && z>=7;
					c.put(x,0,z,rubbed && seed%4!=0?Blocks.ANDESITE:
							seed%9==0?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS);
				} else if (z>5 || z< -11)
					c.put(x,0,z,seed%13<2?Blocks.ROOTED_DIRT:Blocks.GRASS_BLOCK);
			}
		}
	}

	private static int side(int z) {
		if (z<=-10 || z>=13) return 22;
		return switch (z) {
			case -9,-5,3,5,12 -> 20;
			case -6,4 -> 21;
			default -> 19;
		};
	}

	private static int ground(int x,int z) {
		return -Math.clamp(z-14,0,10)-Math.clamp(Math.abs(x)-15,0,6);
	}

	private static Block course(int x,int y,int z,boolean rib) {
		if (y==-2) return Blocks.POLISHED_ANDESITE;
		int grain=RealmLandscape.hash(x+y*2,z-y);
		if (rib && y>=-6) return grain%5==0?Blocks.ANDESITE:Blocks.STONE_BRICKS;
		int seam=y+Math.floorMod(x+z,5);
		if (seam< -3) return grain%4==0?Blocks.TUFF:Blocks.COBBLESTONE;
		if (seam<=-1) return grain%3==0?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE;
		return grain%11==0?Blocks.CRACKED_STONE_BRICKS:grain%7==0?Blocks.MOSSY_STONE_BRICKS:Blocks.STONE_BRICKS;
	}

	private static void approach(KingdomLot p) {
		for (int z=15;z<=26;z++) {
			int floor=ground(0,z);
			for (int x=-2;x<=2;x++) {
				p.put(x,floor,z,Math.abs(x)==2?Blocks.STONE_BRICKS:
						z>24 && (x==-1 || z==26 && x==0)?Blocks.STONE:Blocks.ANDESITE);
				if (z<=24) p.stair(x,floor+1,z,tread(x,z),NORTH);
			}
			for (int s:SIDES) {
				int x=s*3;
				p.box(x,floor,z,x,floor+1,z,Blocks.STONE_BRICKS);
				if (z<=24) p.stair(x,floor+2,z,Blocks.COBBLESTONE_STAIRS,NORTH);
			}
		}
		for (int s:SIDES) {
			for (int z:new int[]{16,21,25}) {
				int x=s*3,y=ground(0,z);
				p.box(x,y+1,z,x,y+2,z,Blocks.POLISHED_ANDESITE);
				p.put(x,y+3,z,Blocks.CHISELED_STONE_BRICKS);
				p.box(x,y+4,z,x,y+5,z,Blocks.STRIPPED_SPRUCE_WOOD);
				p.workstation(x,y+5,z+1,z==21?Blocks.WALL_BANNER.white():Blocks.WALL_BANNER.yellow());
				p.put(x,y+6,z,Blocks.LANTERN);
			}
			// Cutwater noses, arched rain scuppers, and the stepped foot of each spur.
			for (int x:new int[]{6,17}) {
				int z=BROW[x];
				for (int i=1;i<=3;i++) {
					int a=x*s,low=ground(a,z+i),top=2-i*2;
					p.box(a,low,z+i,a,top-1,z+i,i==3?Blocks.MOSSY_COBBLESTONE:Blocks.TUFF_BRICKS);
					p.stair(a,top,z+i,i==1?Blocks.POLISHED_ANDESITE_STAIRS:Blocks.STONE_BRICK_STAIRS,NORTH);
					if (i==1) p.put(a,-2,z+i,Blocks.CHISELED_STONE_BRICKS);
				}
				p.put(x*s,3,z,Blocks.STRIPPED_DARK_OAK_WOOD);
				p.put(x*s,4,z,Blocks.LANTERN);
				p.workstation(x*s,3,z+1,Blocks.WALL_BANNER.yellow());
			}
			for (int x:new int[]{9,13}) {
				p.box(x*s,-3,17,x*s,1,17,Blocks.COBBLESTONE);
				p.stair(x*s,2,17,Blocks.STONE_BRICK_STAIRS,NORTH);
				p.put(x*s,-1,17,Blocks.MOSSY_COBBLESTONE);
			}
			p.box(10*s,-1,17,12*s,0,17,Blocks.STONE_BRICKS);
			p.put(11*s,-1,17,Blocks.CHISELED_TUFF_BRICKS);
			p.box(10*s,-3,17,12*s,-3,17,Blocks.MOSSY_COBBLESTONE);
			p.across(11*s,-2,17,Blocks.IRON_BARS);
			p.corbel(10*s,-2,17,Blocks.STONE_BRICK_STAIRS,s<0?EAST:WEST);
			p.corbel(12*s,-2,17,Blocks.STONE_BRICK_STAIRS,s<0?WEST:EAST);
			p.put(11*s,0,17,Blocks.OCHRE_FROGLIGHT);
			p.put(11*s,0,18,Blocks.COPPER_GRATE.waxed().exposed());
			p.box(10*s,1,17,12*s,1,17,Blocks.POLISHED_ANDESITE_SLAB);
			p.put(11*s,1,17,Blocks.CHISELED_STONE_BRICKS);
			p.put(11*s,2,17,Blocks.STONE_BRICK_SLAB);
			bank(p,s);
			// Sheltered side of the stone spur. Ivy takes root behind the cap.
			int x=(s<0?14:8)*s;
			p.box(x,1,17,x,2,17,Blocks.OAK_LEAVES);
			p.box(x,-2,18,x,1,18,Blocks.OAK_LEAVES);
			p.box(x+s,0,18,x+s,1,18,Blocks.AZALEA_LEAVES);
			p.box(x+s,-2,19,x+s,0,19,Blocks.OAK_LEAVES);
			p.put(x+s,-3,19,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(x-s,1,17,Blocks.AZALEA_LEAVES);
		}
	}

	// The smoothest wear drifts toward the kitchen side. Pale replacements
	// and a few older mossy blocks survive under the sheltered edges.
	private static final String[] RISERS={"baapb","maabb","masab","baasm","bpasm",
			"bspab","bsabb","maacb","mcabb","baacm"};

	private static Block tread(int x,int z) {
		return switch (RISERS[z-15].charAt(x+2)) {
			case 'm' -> Blocks.MOSSY_STONE_BRICK_STAIRS;
			case 's' -> Blocks.STONE_STAIRS;
			case 'b' -> Blocks.STONE_BRICK_STAIRS;
			case 'p' -> Blocks.POLISHED_ANDESITE_STAIRS;
			case 'c' -> Blocks.COBBLESTONE_STAIRS;
			default -> Blocks.ANDESITE_STAIRS;
		};
	}

	// From the stair cheek outward. The sunny bank is cut for the daisies,
	// the shady one is terraced with fern and azalea below a stone drain.
	private static final String[] SUNNY={
			".....fg.wy...",
			"g..gmfffyyw..",
			"fw..cc===wgw.",
			"yy..wygg=cchh",
			"cc.hwywwwgghh",
			"gwhhcc===.hgg",
			"wwgff..g.=ccf",
			"=cf.gyywwff..",
			"..g..gc=.g..."};
	private static final String[] SHADE={
			".....mgfgh...",
			"h..hmmfg.hh..",
			"g..hhcc=gff..",
			"hf.hhwgf=cc..",
			"fg.ffwfgghhf.",
			"c=fhf.fmh.hhh",
			"g.wcc=ffmmhfg",
			"gff.gwcc==cff",
			".g..gff..g.g."};

	private static void bank(KingdomLot p,int s) {
		var rows=s<0?SUNNY:SHADE;
		for (int row=0;row<rows.length;row++) {
			int z=18+row;
			for (int i=0;i<rows[row].length();i++) {
				char mark=rows[row].charAt(i);
				int x=(4+i)*s,base=ground(x,z);
				if (mark=='.' || z<=BROW[4+i] || i==2 && z<=22) continue;
				if (mark=='c' || mark=='=') {
					p.put(x,base,z,Blocks.MOSSY_COBBLESTONE);
					p.put(x,base+1,z,mark=='c'?Blocks.COBBLESTONE:Blocks.MOSSY_STONE_BRICKS);
					p.put(x,base+2,z,mark=='c'?Blocks.STONE_BRICK_SLAB:Blocks.MOSSY_COBBLESTONE_SLAB);
					continue;
				}
				boolean lifted=i<12 && (row==1 || row==4 || row==7 && i<5);
				int y=base+(lifted?1:0);
				if (lifted) p.put(x,base,z,Blocks.ANDESITE);
				p.put(x,y,z,mark=='m' || mark=='f'?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
				Block plant=switch (mark) {
					case 'h' -> Blocks.AZALEA_LEAVES;
					case 'f' -> Blocks.FERN;
					case 'w' -> Blocks.OXEYE_DAISY;
					case 'y' -> Blocks.DANDELION;
					case 'm' -> Blocks.MOSS_CARPET;
					default -> Blocks.SHORT_GRASS;
				};
				p.put(x,y+1,z,plant);
			}
		}
		for (int x:new int[]{5,15}) {
			int a=x*s,z=(s<0)==(x==5)?24:23,y=ground(a,z);
			p.box(a,y,z,a,y+1,z,Blocks.MOSSY_COBBLESTONE);
			p.put(a,y+2,z,Blocks.STRIPPED_OAK_LOG);
			p.put(a,y+3,z,Blocks.LANTERN);
		}
		for (int a=16;a<=21;a++) {
			int x=s*a,z=BROW[a]+1;
			if (a==17) z+=3;
			int low=ground(x,z),cap=low+(a<=18?3:2);
			p.box(x,low,z,x,cap-1,z,Blocks.MOSSY_COBBLESTONE);
			p.stair(x,cap,z,Blocks.COBBLESTONE_STAIRS,NORTH);
			p.box(x,ground(x,z+1),z+1,x,low+1,z+1,Blocks.MOSS_BLOCK);
			p.put(x,low+2,z+1,a==18 || a==19?Blocks.OAK_LEAVES:Blocks.FERN);
		}
	}

	private static void forecourt(KingdomLot p) {
		for (int s:SIDES) {
			// A walk around the two long benches from the stair to the side rooms.
			for (int i=4;i<=15;i++)
				p.box(i*s,0,10,i*s,0,11,i%4==0?Blocks.POLISHED_ANDESITE:Blocks.ANDESITE);
			p.box(s*12,0,4,s*13,0,10,Blocks.ANDESITE);
			for (int x=6;x<=9;x++) {
				p.put(x*s,0,13,Blocks.STONE_BRICKS);
				if (x==6 || x==9) {
					p.put(x*s,1,13,Blocks.STRIPPED_OAK_LOG);
					p.put(x*s,2,13,x==6?Blocks.LANTERN:Blocks.POTTED_DANDELION);
				} else p.stair(x*s,1,13,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.SOUTH);
			}
			p.box(s*6,0,12,s*9,0,12,Blocks.COARSE_DIRT);
			p.box(s*10,0,13,s*12,0,14,Blocks.ROOTED_DIRT);
			p.put(11*s,1,13,Blocks.DANDELION);
			p.put(12*s,1,13,Blocks.OXEYE_DAISY);
			p.put(10*s,1,14,Blocks.FERN);
			p.put(12*s,1,14,Blocks.AZALEA);
		}
		p.box(-15,0,5,-14,0,8,Blocks.COARSE_DIRT);
		p.put(-15,1,6,Blocks.COMPOSTER);
		p.put(-15,1,7,Blocks.BARREL);
		p.put(-15,2,7,Blocks.POTTED_FERN);
		p.box(-9,1,9,-7,1,9,Blocks.MOSSY_COBBLESTONE_SLAB);
		p.box(-9,1,8,-7,1,8,Blocks.MOSS_BLOCK);
		p.put(-9,2,8,Blocks.AZALEA);
		p.put(-8,2,8,Blocks.OXEYE_DAISY);
		p.put(-7,2,8,Blocks.DANDELION);
		p.box(14,0,6,15,0,9,Blocks.PODZOL);
		p.box(15,1,7,15,2,8,Blocks.AZALEA_LEAVES);
		p.put(14,1,8,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(14,1,9,Blocks.SHORT_GRASS);
		p.put(15,1,6,Blocks.FERN);
	}
}
