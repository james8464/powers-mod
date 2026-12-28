package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The armourers' hall. The east hoist feeds the twin hearths, the west gallery issues mail. */
final class EmberwatchForge {
	private static final Block ASH = Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block STONE = Blocks.TUFF_BRICKS;
	private static final Block OAK = Blocks.DARK_OAK_WOOD;
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block IRON = Blocks.POLISHED_ANDESITE;
	private static final Block EMBER = Blocks.SHROOMLIGHT;
	private static final Block RED = Blocks.RED_NETHER_BRICKS;

	private EmberwatchForge() {}

	static void paint(KingdomLot p) {
		paving(p);
		if (p.near(-16,-22,10,3)) {
			KingdomLot hall=p.at(-3,0,0);
			shell(hall);
			trusses(hall);
			gable(hall);
			blast(hall.at(-5,-16,0),33);
			blast(hall.at(5,-16,0),41);
			workfloor(hall);
			rear(hall);
		}
		if (p.near(-23,-14,-13,12)) gallery(p.at(-18,0,0));
		if (p.near(8,-21,22,2)) oreShed(p);
		if (p.near(5,2,22,19)) hoist(p);
		if (p.near(-22,12,-5,21)) wagon(p);
		if (p.near(8,-21,22,9)) gantry(p);
	}

	private static void paving(KingdomLot p) {
		for (int z=-22; z<=22; z++) for (int x=-22; x<=22; x++) {
			if (!p.near(x,z,x,z)) continue;
			int mix=RealmLandscape.hash(x,z);
			if (z>13 && Math.abs(x)>7 && mix%3==0) continue;
			Block b=switch (mix%9) {
				case 0 -> Blocks.ANDESITE;
				case 1,2 -> Blocks.COBBLESTONE;
				case 3 -> Blocks.GRAVEL;
				default -> Blocks.STONE;
			};
			if (z<1 && x>=-14 && x<=8) b=(x+3)%5==0 ? ASH : IRON;
			if (z>=0 && (x==-4 || x==0)) b=mix%3==0 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
			if ((z>0 && x==4) || (z==5 && x>=4)) b=Blocks.COPPER_GRATE.waxed().exposed();
			p.put(x,0,z,b);
		}
		// The landing joins the yard at z=22 to the first road course at z=24.
		p.box(-3,0,23,3,0,23,Blocks.STONE_BRICKS);
		p.put(-3,0,23,p.c.base);
		p.put(3,0,23,p.c.base);
		// Recessed drain, lined below the grating.
		p.box(4,-1,1,4,-1,22,ASH);
		p.box(4,-1,5,22,-1,5,ASH);
		// Wheel ruts turn towards the unloading bay. The low bollards protect
		// stacked billets from the iron wheels as the carts swing in.
		for(int z=14;z<=22;z++) {
			int bend=(22-z)*(22-z)/9;
			for(int x:new int[]{-4,0}) p.put(x-bend,0,z,z%4==1 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
		}
		for(int s:CrownLandmarks.SIDES) {
			for(int x:new int[]{6,11,18}) {
				p.box(x*s,0,21,x*s,1,21,ASH);
				p.put(x*s,2,21,BRASS);
				p.put(x*s,3,21,x==6 ? Blocks.LANTERN : Blocks.POLISHED_BLACKSTONE_SLAB);
			}
			for(int x=7;x<18;x++) {
				if (x==11 || x==13 || x==14) continue;
				p.put(x*s,0,21,STONE);
				p.across(x*s,1,21,Blocks.IRON_BARS);
			}
		}
		p.box(-19,1,16,-17,1,19,Blocks.SPRUCE_PLANKS);
		p.box(-18,2,16,-17,2,19,Blocks.COAL_BLOCK);
		p.workstation(-19,2,17,Blocks.BARREL);
	}

	// A high strip of hot glass above the back lane, split around the two blast flues.
	private static void rear(KingdomLot p) {
		for(int u=-10;u<=10;u++) {
			int a=Math.abs(u);
			p.box(u,1,-21,u,2,-21,ASH);
			p.stair(u,3,-21,Blocks.POLISHED_DEEPSLATE_STAIRS,Direction.SOUTH);
			p.box(u,10,-21,u,11,-21,OAK);
			if(a==0 || a==5 || a==10) {
				p.box(u,3,-21,u,12,-21,Blocks.POLISHED_BASALT);
				p.put(u,9,-21,BRASS);
				p.box(u,1,-22,u,4,-22,Blocks.DEEPSLATE_BRICKS);
				p.stair(u,5,-22,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.SOUTH);
				p.corbel(u,10,-22,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
				p.hanging(u,9,-22);
			} else {
				p.box(u,5,-20,u,8,-20,Blocks.STAINED_GLASS.orange());
				p.put(u,7,-20,Blocks.STAINED_GLASS.red());
				p.put(u,4,-21,Blocks.POLISHED_ANDESITE);
				p.put(u,9,-21,Blocks.DARK_OAK_SLAB);
				if(a%5==1 || a%5==4) p.box(u,5,-21,u,8,-21,Blocks.IRON_BARS);
			}
		}
	}

	private static void shell(KingdomLot p) {
		p.box(-11,1,-20,11,11,-20,STONE);
		p.box(-11,1,0,11,11,0,Blocks.STONE_BRICKS);
		p.box(-11,1,0,11,2,0,STONE);
		p.box(-11,11,0,11,12,0,OAK);
		for (int s=-1; s<=1; s+=2) {
			p.box(11*s,1,-19,11*s,10,-1,STONE);
			for (int z=-20; z<=0; z+=5) {
				p.box(11*s,1,z,11*s,12,z,Blocks.POLISHED_BASALT);
				p.box(12*s,1,z,12*s,3,z,ASH);
				p.box(12*s,4,z,12*s,9,z,Blocks.STONE_BRICKS);
				p.put(12*s,10,z,BRASS);
				if (z==0) break;
				p.box(11*s,4,z+1,11*s,8,z+4,Blocks.STAINED_GLASS.orange());
				p.box(11*s,6,z+1,11*s,6,z+4,Blocks.IRON_BARS);
				p.box(11*s,9,z+1,11*s,9,z+4,OAK);
			}
			for (int a=5; a<=11; a+=6) {
				p.box(a*s,1,0,a*s,11,1,OAK);
				p.box(a*s,1,1,a*s,3,2,ASH);
				p.put(a*s,4,2,Blocks.CHISELED_TUFF_BRICKS);
				p.box(a*s,5,2,a*s,8,2,Blocks.POLISHED_BASALT);
				p.stair(a*s,9,2,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.NORTH);
				p.put(a*s,10,1,BRASS);
			}
			p.box(7*s,3,0,9*s,8,0,Blocks.STAINED_GLASS.red());
			p.box(8*s,3,0,8*s,9,0,Blocks.STAINED_GLASS.orange());
			p.box(6*s,2,1,10*s,2,1,IRON);
			p.box(6*s,9,1,10*s,9,1,OAK);
			p.box(8*s,6,1,8*s,8,1,Blocks.IRON_CHAIN);
			p.put(8*s,5,1,EMBER);
			p.box(7*s,10,1,9*s,13,1,Blocks.WOOL.red());
			p.put(8*s,10,1,Blocks.WOOL.yellow());
			p.put(8*s,9,1,Blocks.WOOL.red());
		}
		// Wide loading arch with a stepped reveal and iron keystone.
		for (int x=-4; x<=4; x++) {
			int h=9-Math.max(0,Math.abs(x)-2);
			p.box(x,1,0,x,h,0,Blocks.AIR);
			p.box(x,h+1,0,x,h+1,1,x==0 ? BRASS : ASH);
			p.put(x,h+2,1,IRON);
		}
		p.box(11,1,-9,11,5,-6,Blocks.AIR);
		p.box(-11,1,-9,-11,5,-6,Blocks.AIR);
	}

	private static void trusses(KingdomLot p) {
		for (int z=-20; z<=0; z+=5) {
			p.box(-11,11,z,11,11,z,OAK);
			p.box(0,12,z,0,23,z,OAK);
			for (int s=-1; s<=1; s+=2) {
				p.line(11*s,11,z,0,22,z,OAK);
				p.line(11*s,7,z,7*s,11,z,OAK);
				p.line(5*s,11,z,0,16,z,OAK);
				p.put(6*s,11,z,BRASS);
			}
			if (z==-5 || z==-10) {
				p.box(0,8,z,0,10,z,Blocks.IRON_CHAIN);
				p.box(-3,7,z,3,7,z,Blocks.POLISHED_BLACKSTONE);
				for (int x=-3; x<=3; x+=3) {
					p.put(x,6,z,EMBER);
					p.put(x,5,z,Blocks.IRON_TRAPDOOR);
				}
			}
		}
	}

	private static void gable(KingdomLot p) {
		for (int x=-13; x<=13; x++) {
			int h=24-Math.abs(x);
			if (h>=12) {
				p.box(x,12,-20,x,h,-20,Blocks.BRICKS);
				p.box(x,12,0,x,h,0,Math.abs(x)<=6 ? Blocks.STAINED_GLASS.orange() : Blocks.BRICKS);
				p.put(x,12,1,OAK);
				p.put(x,h,1,OAK);
				if (Math.abs(x)==7) p.box(x,12,1,x,h,1,OAK);
			}
			if (!p.near(x,-22,x,2)) continue;
			p.box(x,h,-22,x,h,2,RED);
			for (int z=-22; z<=2; z++) {
				boolean rib=z%6==2 || (z+22)%6==0;
				if (x==0) {
					p.put(0,h+1,z,ASH);
					p.put(0,h+2,z,rib ? BRASS : Blocks.DEEPSLATE_TILE_SLAB);
				} else {
					if (rib) p.put(x,h,z,ASH);
					Block stair=rib ? Blocks.DEEPSLATE_TILE_STAIRS : Blocks.RED_NETHER_BRICK_STAIRS;
					p.stair(x,h+1,z,stair,x>0 ? Direction.WEST : Direction.EAST);
				}
			}
		}
		// The anvil is a silhouette in the lit gable window, horn to the left.
		p.box(-3,13,1,3,13,1,BRASS);
		p.box(-2,14,1,2,14,1,ASH);
		p.box(-1,15,1,1,16,1,ASH);
		p.box(-3,17,1,2,17,1,ASH);
		p.box(-5,18,1,3,18,1,ASH);
		p.box(-5,19,1,3,19,1,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.box(-2,14,-1,2,15,-1,EMBER);
		p.box(-1,17,-1,1,17,-1,EMBER);
	}

	private static void blast(KingdomLot p, int top) {
		if (!p.near(-4,-4,4,6)) return;
		// The firebox uses contained lava. The working furnaces and firemouth are accessible at floor level.
		p.box(-3,1,-3,3,7,3,Blocks.BRICKS);
		p.box(-3,1,3,3,1,4,ASH);
		p.box(-2,2,2,2,4,3,Blocks.AIR);
		p.box(-1,2,1,1,3,1,EMBER);
		p.put(0,4,1,EMBER);
		p.put(0,2,2,Blocks.LAVA_CAULDRON);
		p.box(-1,5,3,1,5,3,ASH);
		p.box(-3,6,4,3,6,4,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		for (int s=-1; s<=1; s+=2) {
			p.box(3*s,2,4,3*s,5,4,Blocks.POLISHED_BASALT);
			p.put(2*s,4,3,ASH);
			p.put(2*s,3,3,Blocks.IRON_BARS);
			p.workstation(2*s,1,4,Blocks.BLAST_FURNACE);
			p.workstation(3*s,1,4,Blocks.BLAST_FURNACE);
			p.put(3*s,2,5,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.put(3*s,1,5,ASH);
			p.box(3*s,3,5,3*s,4,5,Blocks.IRON_CHAIN);
			p.put(3*s,5,5,BRASS);
		}
		// Broad battered lower stack, tapered flue, inspection bands and a recessed smoking pot.
		for (int r=3; r>=1; r--) {
			int base=r==3 ? 7 : r==2 ? 11 : 20;
			int end=r==3 ? 10 : r==2 ? 19 : top;
			p.box(-r,base,-r,r,end,r,Blocks.BRICKS);
			p.box(-r,base,-r,r,base,r,ASH);
			for (int a=-1; a<=1; a+=2) for (int b=-1; b<=1; b+=2)
				p.box(a*r,base,b*r,a*r,end,b*r,r==1 ? Blocks.POLISHED_BASALT : STONE);
		}
		for (int y=22; y<top-2; y+=6) {
			p.box(-1,y,-1,1,y,1,ASH);
			p.put(0,y,1,BRASS);
			p.put(0,y,-1,BRASS);
		}
		p.box(-2,top-2,-2,2,top-2,2,ASH);
		p.box(-1,top-1,-1,1,top-1,1,BRASS);
		p.box(-2,top,-2,2,top,2,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		p.put(0,top-1,0,Blocks.CAMPFIRE);
		p.put(0,top,0,Blocks.AIR);
	}

	private static void workfloor(KingdomLot p) {
		for (int s=-1; s<=1; s+=2) {
			p.box(5*s,1,-8,8*s,1,-7,Blocks.DARK_OAK_PLANKS);
			p.put(5*s,1,-7,Blocks.SMITHING_TABLE);
			p.put(8*s,2,-8,Blocks.LANTERN);
			p.put(6*s,1,-5,Blocks.ANVIL);
			p.put(5*s,1,-5,Blocks.WATER_CAULDRON);
			p.workstation(7*s,1,-5,Blocks.GRINDSTONE);
			p.box(8*s,1,-3,10*s,1,-2,Blocks.SPRUCE_PLANKS);
			p.put(9*s,2,-3,Blocks.RAW_IRON_BLOCK);
			p.put(10*s,2,-2,Blocks.CRAFTING_TABLE);
		}
	}

	private static void gallery(KingdomLot p) {
		// The clerks' stair rises behind the harness display, with a landing onto the covered loft.
		p.box(-4,1,-13,4,8,-13,STONE);
		for(int u:new int[]{-4,0,4}) {
			p.box(u,1,-14,u,11,-14,OAK);
			p.put(u,6,-14,BRASS);
		}
		for(int u:new int[]{-2,2}) {
			p.box(u-1,3,-13,u+1,5,-13,Blocks.STAINED_GLASS.red());
			p.box(u-1,2,-14,u+1,2,-14,ASH);
			p.put(u,3,-14,Blocks.LANTERN);
		}
		p.box(-4,1,-13,-4,7,9,STONE);
		p.box(-3,6,-12,3,6,9,Blocks.SPRUCE_PLANKS);
		for (int z=-11; z<=9; z+=5) {
			for (int s=-1; s<=1; s+=2) {
				p.box(3*s,1,z,3*s,13,z,OAK);
				p.put(3*s,6,z,BRASS);
			}
			p.box(-3,12,z,3,12,z,OAK);
			p.put(0,11,z,Blocks.IRON_CHAIN);
			p.put(0,10,z,EMBER);
			p.box(-4,3,z-1,-4,5,z+1,Blocks.STAINED_GLASS.red());
		}
		for (int x=-5; x<=5; x++) {
			int y=17-Math.abs(x);
			p.box(x,y,-14,x,y,11,OAK);
			for (int z=-14; z<=11; z++)
				p.stair(x,y+1,z,z%5==1 ? Blocks.DARK_OAK_STAIRS : Blocks.RED_NETHER_BRICK_STAIRS,
						x<0 ? Direction.EAST : Direction.WEST);
		}
		p.box(-2,6,-10,-1,6,-5,Blocks.AIR);
		for (int i=0; i<6; i++) for (int x=-2; x<=-1; x++) p.stair(x,1+i,-5-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.box(-3,7,-12,-3,9,8,Blocks.BOOKSHELF);
		p.box(3,7,-10,3,7,8,Blocks.DARK_OAK_SLAB);
		p.box(-2,7,9,2,7,9,Blocks.DARK_OAK_PLANKS);
		p.put(0,8,9,Blocks.LANTERN);
		p.box(1,1,-2,2,1,1,Blocks.DARK_OAK_PLANKS);
		p.put(2,2,0,Blocks.LANTERN);
		p.put(2,1,1,Blocks.SMITHING_TABLE);
		p.box(-3,1,5,3,1,9,ASH);
		p.box(-3,2,5,3,9,5,Blocks.WOOL.red());
		p.box(-2,6,6,2,6,9,Blocks.AIR);
		// Full harness with separate boots, flared pauldrons and visor, mounted under the porch.
		for (int s=-1; s<=1; s+=2) {
			p.box(s,2,7,s,3,7,IRON);
			p.stair(s,2,8,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.NORTH);
			p.box(2*s,4,7,2*s,6,7,Blocks.POLISHED_BLACKSTONE);
			p.put(2*s,7,7,BRASS);
			p.put(2*s,4,8,Blocks.IRON_BLOCK);
		}
		p.box(-1,4,7,1,6,7,Blocks.IRON_BLOCK);
		p.put(0,4,8,BRASS);
		p.box(-1,7,7,1,8,7,IRON);
		p.box(-1,7,8,1,7,8,ASH);
		p.put(0,9,7,RED);
	}

	private static void oreShed(KingdomLot p) {
		for (int z=-20; z<=1; z+=7) {
			p.box(21,1,z,21,7,z,OAK);
			p.box(11,1,z,11,10,z,OAK);
			p.line(11,5,z,15,9,z,OAK);
			p.line(21,4,z,18,7,z,OAK);
		}
		for (int x=10; x<=22; x++) {
			int h=10-(x-10)/3;
			p.box(x,h,-21,x,h,2,Blocks.SPRUCE_PLANKS);
			p.box(x,h+1,-21,x,h+1,2,x%3==0 ? Blocks.DARK_OAK_SLAB : Blocks.BRICK_SLAB);
		}
		for (int z=-19; z<-8; z++) {
			for (int x=14; x<=20; x++) {
				int h=1+Math.max(0,4-(Math.abs(17-x)+Math.abs(-14-z))/2);
				p.box(x,1,z,x,h,z,z<-14 ? Blocks.COAL_BLOCK : Blocks.DEEPSLATE_COAL_ORE);
			}
		}
		p.box(13,1,-19,13,2,-10,Blocks.SPRUCE_PLANKS);
		p.box(13,1,-9,20,2,-9,Blocks.SPRUCE_PLANKS);
		p.box(17,1,-4,20,2,-2,Blocks.RAW_IRON_BLOCK);
		p.put(18,3,-3,Blocks.LANTERN);
	}

	private static void hoist(KingdomLot p) {
		// Braced jib and counterweight. The treadwheel drives a sling over the unloading bay.
		for (int z=8; z<=12; z+=4) {
			p.box(14,1,z,16,2,z,ASH);
			p.box(15,3,z,15,19,z,OAK);
			p.line(15,6,z,19,2,z,OAK);
			p.line(15,5,z,18,2,z,OAK);
			p.box(19,1,z,19,2,z,STONE);
		}
		p.box(15,17,8,15,18,12,OAK);
		p.box(5,15,10,21,16,10,OAK);
		p.line(15,7,10,7,15,10,Blocks.STRIPPED_SPRUCE_WOOD);
		p.line(15,8,10,8,15,10,OAK);
		p.line(15,19,10,5,16,10,Blocks.DARK_OAK_WOOD);
		p.box(15,6,10,15,19,10,OAK);
		p.box(19,13,9,21,15,11,STONE);
		p.box(19,14,9,21,14,11,BRASS);
		for (int x=5; x<=9; x+=4) {
			p.put(x,15,10,BRASS);
			p.box(x,5,10,x,14,10,Blocks.IRON_CHAIN);
			p.box(x,4,9,x,4,11,OAK);
		}
		p.box(5,3,9,9,3,11,Blocks.SPRUCE_PLANKS);
		p.box(6,4,10,8,4,10,Blocks.IRON_BLOCK);
		p.put(7,5,10,Blocks.RAW_IRON_BLOCK);
		p.box(15,7,8,15,7,14,Blocks.POLISHED_BASALT);
		for (int x=-5; x<=5; x++) for (int y=-5; y<=5; y++) {
			int r=x*x+y*y;
			if (r>=20 && r<=29) p.box(15+x,7+y,13,15+x,7+y,14,OAK);
			else if (r<20 && (x==0 || y==0 || Math.abs(x)==Math.abs(y)))
				p.put(15+x,7+y,13,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		p.put(15,7,14,BRASS);
		p.put(15,7,15,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(11,1,17,18,1,19,Blocks.SPRUCE_PLANKS);
		p.box(12,2,17,17,2,18,IRON);
		p.box(13,3,17,15,3,18,Blocks.IRON_BLOCK);
		p.box(14,2,17,14,3,18,BRASS);
	}

	private static void wagon(KingdomLot p) {
		p.box(-15,2,15,-9,2,18,Blocks.SPRUCE_PLANKS);
		for (int z=14; z<=19; z+=5) for (int x=-14; x<=-10; x+=4) {
			p.box(x,1,z,x,3,z,OAK);
			p.box(x-1,2,z,x+1,2,z,OAK);
			p.put(x,2,z,BRASS);
		}
		p.box(-14,3,15,-10,3,18,Blocks.IRON_ORE);
		p.box(-13,4,16,-11,4,17,Blocks.RAW_IRON_BLOCK);
		p.box(-9,2,15,-5,2,15,OAK);
		p.box(-9,2,18,-5,2,18,OAK);
		p.put(-6,1,15,Blocks.DARK_OAK_FENCE);
		p.put(-6,1,18,Blocks.DARK_OAK_FENCE);
	}

	// Rail from the ore bunkers to the crane. Two sash windows above the scales
	// let the keeper see the line and give the furnacemen a way to vent the shed.
	private static void gantry(KingdomLot p) {
		for (int z=-21;z<=3;z++) {
			int pitch=StoneAtlas.tone(15,35,z);
			p.stair(22,7,z,pitch<3 ? Blocks.GRANITE_STAIRS : Blocks.BRICK_STAIRS,Direction.WEST);
			p.box(10,11,z,12,11,z,OAK);
			p.box(11,12,z,11,14,z,Math.floorMod(z+20,7)==0 ? OAK : Blocks.STAINED_GLASS.orange());
			p.stair(10,15,z,Blocks.DEEPSLATE_TILE_STAIRS,Direction.EAST);
			for (int x=11;x<=15;x++) {
				int h=16-(x-10)/2;
				p.put(x,h-1,z,RED);
				p.put(x,h,z,x%2==0 ? Blocks.RED_NETHER_BRICK_SLAB : RED);
			}
			if ((z+20)%7==0) {
				p.box(15,9,z,15,13,z,OAK);
				p.box(11,11,z,15,11,z,OAK);
				p.line(11,14,z,15,10,z,IRON);
				p.box(12,7,z,12,9,z,Blocks.IRON_CHAIN);
				p.hanging(12,6,z);
			}
		}
		for(int z=-19;z<=8;z++) {
			p.box(11,0,z,13,0,z,z%2==0 ? Blocks.STRIPPED_SPRUCE_WOOD : ASH);
			p.put(12,1,z,Blocks.RAIL);
		}
		p.box(11,1,9,13,1,9,OAK);
		p.box(11,2,9,13,2,9,Blocks.POLISHED_BLACKSTONE_SLAB);
		p.box(11,2,-6,13,2,-3,IRON);
		for(int x:new int[]{11,13}) {
			p.box(x,3,-6,x,3,-3,Blocks.IRON_BARS);
			p.put(x,1,-3,Blocks.POLISHED_BLACKSTONE);
			p.put(x,1,-6,Blocks.POLISHED_BLACKSTONE);
		}
		p.box(12,3,-6,12,3,-3,Blocks.RAW_IRON_BLOCK);
		p.put(12,4,-4,Blocks.IRON_ORE);
		p.box(17,1,3,20,1,4,Blocks.SPRUCE_PLANKS);
		p.workstation(17,2,3,Blocks.GRINDSTONE);
		p.put(19,2,3,Blocks.ANVIL);
		p.put(20,2,3,Blocks.LANTERN);
		p.box(20,1,5,21,1,6,Blocks.WATER_CAULDRON);
	}
}
