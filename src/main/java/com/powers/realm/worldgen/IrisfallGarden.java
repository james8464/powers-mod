package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A scholar's retreat. The moon gate frames the arched crossing; the veranda looks across
 * the shallows to the two springs, with a separate path along the bank to the lanterns. */
final class IrisfallGarden {
	private static final Block OAK=Blocks.DARK_OAK_WOOD, CEDAR=Blocks.STRIPPED_MANGROVE_WOOD;
	private static final Block PLANK=Blocks.SPRUCE_PLANKS, PINK=Blocks.CHERRY_PLANKS;
	private static final Block TILE=Blocks.DEEPSLATE_TILES, RIDGE=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block IVORY=Blocks.SMOOTH_SANDSTONE, PLASTER=Blocks.CALCITE;
	private static final Block STONE=Blocks.TUFF_BRICKS, MOSS=Blocks.MOSS_BLOCK;
	private static final Block PETAL=Blocks.CHERRY_LEAVES, GLOW=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};
	// Watercourse centre and half-width, from the high spring to the hidden outflow.
	private static final int[][] BROOK={{14,-10,4},{13,-4,6},{10,1,7},{3,5,4},{-4,6,3},{-11,4,5},{-15,7,5},{-17,13,2}};

	private IrisfallGarden() {}

	static void paint(KingdomLot p) {
		if (!p.near(-23,-23,23,23)) return;
		bank(p);
		for (int i=0;i<4;i++) wall(p.at(0,0,i),i==0);
		moonGate(p);
		springs(p);
		blossom(p.at(-15,13,0),11);
		blossom(p.at(14,12,2),9);
		blossom(p.at(14,-15,1),21);
		blossom(p.at(-15,-15,3),23);
		bridge(p);
		pavilion(p.at(-7,-10,0));
		stoneLamp(p.at(-10,12,0),1);
		stoneLamp(p.at(8,11,0),1);
		stoneLamp(p.at(18,6,0),1);
		stoneLamp(p.at(-17,-1,0),2);
		if (p.near(7,2,16,11)) paperHouse(p);
	}

	/** Signed distance to the nearest sloping bank. Changes of width form the two pools. */
	private static double waterline(int x,int z) {
		double edge=100;
		for (int i=1;i<BROOK.length;i++) {
			int[] a=BROOK[i-1], b=BROOK[i];
			int u=b[0]-a[0], v=b[1]-a[1];
			double f=Math.clamp(((x-a[0])*u+(z-a[1])*v)/(double)(u*u+v*v),0,1);
			double dx=x-a[0]-f*u, dz=z-a[1]-f*v;
			edge=Math.min(edge,Math.sqrt(dx*dx+dz*dz)-a[2]-(b[2]-a[2])*f);
		}
		return edge+noise(x,z,4)*1.1;
	}

	private static void bank(KingdomLot p) {
		for (int x=-21;x<=21;x++) {
			if (!p.near(x,-21,x,23)) continue;
			for (int z=-21;z<=23;z++) {
				if (!p.near(x,z,x,z)) continue;
				int seed=hash(x,z);
				// The garden path remains level from the street through the foot of the bridge.
				boolean path=z>=14 && Math.abs(x)<4 || Math.abs(x)<18 && Math.abs(z-16-(int)Math.round(1.3*Math.sin(x*.4)))<=1;
				if (path) {
					p.put(x,0,z,seed%8<2 ? Blocks.GRAVEL : seed%7==0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.ANDESITE);
					continue;
				}
				if (z>21) continue;
				double edge=waterline(x,z);
				if (edge<0) {
					int bed=Math.max(-5,(int)Math.floor(edge*.68)-1);
					p.put(x,bed,z,seed%3==0?Blocks.GRAVEL:edge<-3 ? Blocks.PRISMARINE : Blocks.CLAY);
					p.box(x,bed+1,z,x,0,z,Blocks.WATER);
					if (edge> -2 && seed%11==0) p.put(x,1,z,Blocks.LILY_PAD);
					if (seed%71==0 && bed<=-3) p.put(x,bed,z,Blocks.SEA_LANTERN);
					continue;
				}
				double hill=Math.max(0,Math.min(1,(-z+3)/10.0))*3.3;
				double crag=Math.max(0,1-Math.hypot((x-13)*.8,z+16)/9.5)*10;
				int h=(int)Math.max(0,Math.min(edge*.84,hill+crag+noise(x,z,5)*1.8+seed%4*.35));
				if (h>0) p.box(x,0,z,x,h-1,z,h>4 ? Blocks.TUFF : Blocks.DIRT);
				boolean rock=h>4 && seed%4>0 || edge<1.2;
				p.put(x,h,z,rock ? cliff(seed) : seed%5<3 ? MOSS : Blocks.GRASS_BLOCK);
				if (rock && seed%3==0) p.put(x,h+1,z,Blocks.MOSS_CARPET);
				if (!rock && seed%3==1) p.put(x,h+1,z,plant(seed/3));
				if (edge>1 && edge<3 && seed%9==3 && Math.abs(x)>4)
					p.box(x,h+1,z,x,h+1+seed%2,z,seed%4==1 ? Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			}
		}
	}

	private static Block cliff(int seed) {
		return switch (seed%6) {
			case 0 -> Blocks.MOSSY_COBBLESTONE;
			case 1 -> Blocks.ANDESITE;
			case 2 -> Blocks.COBBLESTONE;
			default -> Blocks.TUFF;
		};
	}

	private static Block plant(int seed) {
		return switch (seed%11) {
			case 0 -> Blocks.PINK_TULIP;
			case 1 -> Blocks.LILY_OF_THE_VALLEY;
			case 2 -> Blocks.ALLIUM;
			case 3 -> Blocks.FLOWERING_AZALEA;
			case 4,5,6 -> Blocks.FERN;
			default -> Blocks.SHORT_GRASS;
		};
	}

	private static void springs(KingdomLot p) {
		if (!p.near(4,-20,21,6)) return;
		for (int x=6;x<=20;x++) {
			int rise=(int)Math.round(11-Math.abs(x-14)*.85+noise(x,1,4)*3);
			for (int z=-17;z<=-10;z++) {
				int h=rise-Math.abs(z+14)/2;
				p.box(x,1,z,x,h,z,cliff(hash(x,z)));
				p.put(x,h+1,z,MOSS);
				if (hash(x,z)%2==0) p.put(x,h+2,z,Blocks.AZALEA_LEAVES);
			}
		}
		// Three spurs hide the joins between the splays. Each waterfall has only one source per column.
		spout(p,14,-9,11,3);
		spout(p,9,-6,6,1);
		boulder(p,18,-6,3,6);
		boulder(p,6,-5,2,3);
		boulder(p,11,-7,1,4);
		boulder(p,15,-4,1,2);
		boulder(p,17,2,2,1);
		for (int x=7;x<=17;x+=3) {
			int z=1-(x-8)/2;
			p.box(x,-3,z,x,0,z,cliff(hash(x,z)));
			p.put(x,1,z,Blocks.MOSSY_STONE_BRICK_SLAB);
		}
	}

	private static void spout(KingdomLot p,int x,int z,int h,int width) {
		for (int i=-1;i<=width;i++) {
			int u=x+i;
			p.box(u,1,z-3,u,h+1,z-1,cliff(hash(u,z)));
			if (i==-1 || i==width) {
				p.box(u,1,z,u,h+1,z,Blocks.MOSSY_COBBLESTONE);
				p.put(u,h+2,z,Blocks.AZALEA_LEAVES);
			} else {
				p.box(u,-2,z,u,0,z,Blocks.WATER);
				for (int y=1;y<h;y++) p.fallingWater(u,y,z);
				p.put(u,h,z,Blocks.WATER);
				p.put(u,h,z+1,cliff(hash(x,i)));
				p.put(u,h+1,z+1,MOSS);
				p.box(u,h+1,z,u,h+2,z,Blocks.AIR);
			}
		}
	}

	private static void boulder(KingdomLot p,int x,int z,int r,int h) {
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int d=i*i+j*j, seed=hash(x+i,z+j);
			if (d>r*r || seed%7==0 && d!=0) continue;
			int top=Math.max(0,h-d/2-seed%2);
			p.box(x+i,-2,z+j,x+i,top,z+j,cliff(seed));
			if (seed%3!=2) p.put(x+i,top+1,z+j,Blocks.MOSS_CARPET);
		}
	}

	private static void wall(KingdomLot p,boolean street) {
		if (!p.near(-22,20,22,23)) return;
		for (int x=-22;x<=22;x++) {
			if (street && Math.abs(x)<=6) continue;
			int y=(Math.abs(x)>=19 ? 7:6);
			boolean stud=Math.floorMod(x+4,8)==0 || Math.abs(x)==22;
			p.box(x,0,22,x,2,22,hash(x,y)%3==0 ? Blocks.MOSSY_STONE_BRICKS : STONE);
			p.box(x,3,22,x,y,22,stud ? OAK : IVORY);
			p.box(x,y,21,x,y,23,TILE);
			p.put(x,y+1,22,RIDGE);
			if (stud) {
				p.box(x,1,21,x,y,21,OAK);
				p.put(x,2,23,STONE);
				p.put(x,3,23,Blocks.LANTERN);
			} else if (Math.abs(x)%8<=1) {
				p.put(x,3,22,Blocks.STAINED_GLASS.pink());
				p.put(x,4,22,Blocks.STAINED_GLASS.purple());
				p.put(x,5,22,PINK);
				p.put(x,2,21,Blocks.DARK_OAK_SLAB);
			}
		}
	}

	private static void moonGate(KingdomLot p) {
		if (!p.near(-8,19,8,23)) return;
		for (int x=-8;x<=8;x++) {
			int d=Math.abs(x), h=11+Math.max(0,d-6);
			if (d<=6) for (int y=1;y<=10;y++) {
				int radius=x*x+(y-5)*(y-5);
				if (radius<20 || d<=2 && y==1) continue;
				p.box(x,y,21,x,y,22,radius<31 ? CEDAR : d==6 ? OAK : PLASTER);
			}
			p.box(x,h-1,19,x,h-1,23,TILE);
			p.box(x,h,20,x,h,22,TILE);
			p.put(x,h+1,21,RIDGE);
			p.stair(x,h,23,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
			if (d<5) p.put(x,9,23,d==0 || d==4 ? CEDAR : PINK);
			if (d==5 || d==7) {
				p.box(x,6,23,x,7,23,Blocks.IRON_CHAIN);
				p.put(x,5,23,GLOW);
				p.put(x,4,23,Blocks.CHERRY_SLAB);
				p.box(x,8,19,x,9,23,OAK);
				p.box(x,1,20,x,8,20,d==7 ? OAK:CEDAR);
				p.put(x,7,19,GLOW);
				p.put(x,6,19,Blocks.DARK_OAK_SLAB);
			}
		}
	}

	/** A timber arch sprung from two submerged piers; the higher landing meets the tea deck. */
	private static void bridge(KingdomLot p) {
		if (!p.near(-4,-2,4,16)) return;
		int[] rise={4,4,4,4,5,5,5,5,5,4,4,3,3,2,1,0};
		for (int i=0;i<rise.length;i++) {
			int z=i-1, h=rise[i];
			int arch=Math.max(-2,3-(z-5)*(z-5)/8);
			for (int x=-3;x<=3;x++) {
				if (Math.abs(x)==3) {
					p.box(x,arch,z,x,h,z,Math.abs(z-5)%4==0 ? OAK : CEDAR);
					p.put(x,h+1,z,Blocks.MANGROVE_SLAB);
					p.put(x,h+2,z,CEDAR);
					if (i%5==0 || i==8) {
						p.box(x,h,z,x,h+3,z,OAK);
						p.put(x,h+4,z,i%5==0?GLOW:PINK);
						p.put(x,h+5,z,Blocks.DEEPSLATE_TILE_SLAB);
					}
					continue;
				}
				p.box(x,h+1,z,x,h+3,z,Blocks.AIR);
				p.put(x,h-1,z,OAK);
				if (i+1<rise.length && rise[i+1]<h) p.stair(x,h,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				else if (i>0 && rise[i-1]<h) p.stair(x,h,z,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
				else p.put(x,h,z,PLANK);
			}
		}
		for (int s : SIDES) {
			p.box(-3,-2,6+s*7,3,s==1?-1:2,6+s*7,STONE);
			p.box(-3,s==1?0:3,6+s*7,3,s==1?0:3,6+s*7,OAK);
		}
	}

	private static void stoneLamp(KingdomLot p,int floor) {
		if (!p.near(-1,-1,1,1)) return;
		p.box(0,-1,0,0,floor,0,STONE);
		p.put(0,floor+1,0,Blocks.POLISHED_TUFF_WALL);
		p.put(0,floor+2,0,Blocks.CHISELED_STONE_BRICKS);
		p.put(0,floor+3,0,GLOW);
		p.box(-1,floor+4,0,1,floor+4,0,Blocks.DEEPSLATE_TILE_SLAB);
		p.box(0,floor+4,-1,0,floor+4,1,Blocks.DEEPSLATE_TILE_SLAB);
		p.put(0,floor+4,0,TILE);
		p.put(0,floor+5,0,Blocks.POLISHED_BLACKSTONE_WALL);
	}

	/** Low branch, crooked leader, split high crown and one limb trailing toward the pool. */
	private static void blossom(KingdomLot p,int h) {
		if (!p.near(-8,-8,8,8)) return;
		Block bark=Blocks.CHERRY_WOOD;
		int fork=h-5;
		p.box(-1,0,0,0,fork,1,bark);
		p.line(-1,fork-1,0,2,h,0,bark);
		p.line(0,fork-1,0,3,h,0,bark);
		p.line(1,fork+2,0,0,h+4,-2,bark);
		p.line(1,fork+1,0,-5,h,1,bark);
		p.line(0,fork,1,-3,h+2,3,bark);
		p.line(0,fork-1,0,4,h-2,-4,bark);
		p.line(2,h,0,5,h+2,3,bark);
		p.line(2,h,0,4,h+2,-1,bark);
		for (int i=0;i<4;i++) {
			KingdomLot branch=p.at(0,0,i);
			branch.line(0,Math.max(2,h-8),0,3,0,1,bark);
		}
		spray(p,-5,h,1,3,true);
		spray(p,-2,h+2,3,4,false);
		spray(p,4,h-2,-4,3,true);
		spray(p,1,h+5,-2,4,false);
		spray(p,4,h+2,2,4,false);
		spray(p,5,h+1,-2,3,false);
	}

	private static void spray(KingdomLot p,int x,int y,int z,int r,boolean trail) {
		if (!p.near(x-r,z-r,x+r,z+r)) return;
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int seed=hash(x+i+13*y,z+j), lift=r*r-i*i-j*j+seed%6-2;
			if (lift<0) continue;
			int top=y+(int)Math.sqrt(lift)*2/3+seed%2;
			int low=y-(seed/3)%2-(trail && lift<6 ? seed%4 : 0);
			if (Math.abs(i)+Math.abs(j)<=1) low=y+1;
			p.box(x+i,low,z+j,x+i,Math.max(top,low),z+j,PETAL);
			if (trail && seed%5==0 && lift>=5) p.put(x+i,low-1,z+j,Blocks.FLOWERING_AZALEA_LEAVES);
			if (trail && seed%19==0) {
				p.put(x+i,low-1,z+j,Blocks.IRON_CHAIN);
				p.put(x+i,low-2,z+j,GLOW);
				p.put(x+i,low-3,z+j,Blocks.DARK_OAK_SLAB);
			}
		}
	}

	private static void pavilion(KingdomLot p) {
		if (!p.near(-14,-11,14,11)) return;
		// The rear half rests on stone. The front half projects over the water on piles.
		p.box(-10,0,-8,10,3,-4,STONE);
		p.box(-10,4,-8,10,4,9,PLANK);
		p.box(-10,5,-8,10,10,8,Blocks.AIR);
		for (int x=-10;x<=10;x+=5) {
			p.box(x,3,-4,x,3,9,OAK);
			for (int z : new int[]{0,5,8}) {
				p.box(x,-3,z,x,2,z,Blocks.MOSSY_STONE_BRICKS);
				p.put(x,3,z,CEDAR);
			}
		}
		for (int x : new int[]{-9,-3,3,9}) for (int z : new int[]{-7,0,7}) {
			p.box(x,4,z,x,12,z,CEDAR);
			p.put(x,5,z,Blocks.CHISELED_TUFF_BRICKS);
			p.put(x,10,z,OAK);
			p.box(x-1,11,z,x+1,11,z,OAK);
			p.box(x,11,z-1,x,11,z+1,OAK);
			p.box(x-2,12,z,x+2,12,z,PINK);
			p.box(x,12,z-2,x,12,z+2,PINK);
			p.put(x,12,z,OAK);
		}
		for (int x=-10;x<=10;x++) {
			p.put(x,4,9,OAK);
			if (x>=4) continue;
			p.put(x,5,9,x%3==0 ? OAK:Blocks.MANGROVE_SLAB);
			p.put(x,6,9,CEDAR);
			if (x%3==0) p.put(x,7,9,Blocks.MANGROVE_SLAB);
		}
		for (int s : SIDES) {
			p.box(10*s,5,-7,10*s,5,8,Blocks.MANGROVE_SLAB);
			p.box(10*s,6,-7,10*s,6,8,CEDAR);
			p.box(9*s,12,-10,9*s,12,10,OAK);
			p.box(-12,12,7*s,12,12,7*s,OAK);
			for (int i=-6;i<=4;i++) {
				p.box(9*s,5,i,9*s,6,i,OAK);
				if (i<0) p.box(9*s,7,i,9*s,10,i,i%2==0 ? PINK:Blocks.STAINED_GLASS.white());
			}
			for (int x : new int[]{-9,-3,3,9}) {
				p.line(x,9,7*s,x,12,10*s,OAK);
				p.box(x,9,10*s,x,11,10*s,Blocks.IRON_CHAIN);
				p.put(x,8,10*s,GLOW);
				p.put(x,7,10*s,Blocks.DARK_OAK_SLAB);
			}
		}
		teaRoom(p);
		roof(p,13,10,12);
		// Slatted roof lantern, open at its ends under the second tier.
		p.box(-6,16,-3,6,16,3,OAK);
		for (int s : SIDES) for (int i=-6;i<=6;i++) {
			p.box(i,17,3*s,i,19,3*s,i%3==0?CEDAR:Blocks.STAINED_GLASS.pink());
			if (i%3==1) p.put(i,18,s*2,GLOW);
		}
		roof(p,9,6,20);
	}

	/** Hip roof. Lift the corner tips independently of the long sag between the corner rafters. */
	private static void roof(KingdomLot p,int w,int d,int base) {
		for (int x=-w;x<=w;x++) {
			if (!p.near(x,-d,x,d)) continue;
			for (int z=-d;z<=d;z++) {
				int i=w-Math.abs(x), j=d-Math.abs(z), course=Math.min(i,j);
				int tip=Math.max(0,3-(i+j)/2);
				int y=base+course/2+Math.max(0,course-5)/2+tip;
				Block tile=i==j || course==d ? RIDGE : course%3==0 ? TILE:Blocks.DEEPSLATE_BRICKS;
				p.put(x,y-1,z,course==0?OAK:PLANK);
				p.put(x,y,z,tile);
				if (i==j || course==d) p.put(x,y+1,z,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
				else if (course%2==1) p.put(x,y+1,z,Blocks.DEEPSLATE_TILE_SLAB);
				if (i+j==0) {
					p.put(x,y+1,z,RIDGE);
					p.put(x,y+2,z,Blocks.POLISHED_BLACKSTONE_WALL);
				}
			}
		}
	}

	private static void teaRoom(KingdomLot p) {
		for (int x=-8;x<=8;x++) {
			p.box(x,5,-7,x,11,-7,x%3==0 ? OAK:IVORY);
			for (int h=-3;h<=3;h++) {
				int d=x*x+h*h;
				if (d<=10) p.put(x,8+h,-7,d>=7 ? CEDAR : x==0 || h==0 ? PINK:Blocks.STAINED_GLASS.magenta());
			}
			p.put(x,4,5,OAK);
		}
		for (int x=-7;x<=7;x++) for (int z=-5;z<=4;z++)
			p.put(x,4,z,x%5==0 || z%4==0 ? OAK : Blocks.BAMBOO_MOSAIC);
		p.box(-4,5,-1,1,5,0,Blocks.DARK_OAK_SLAB);
		for (int x : new int[]{-4,-2,0}) {
			p.put(x,5,2,Blocks.CARPET.purple());
			p.put(x,5,-3,Blocks.CARPET.pink());
		}
		p.put(-3,5,0,OAK);
		p.put(-3,6,0,Blocks.FLOWER_POT);
		p.put(1,5,-1,PLANK);
		p.put(1,6,-1,Blocks.POTTED_PINK_TULIP);
		p.box(-8,5,-6,-5,5,-6,PLANK);
		p.put(-8,6,-6,Blocks.POTTED_BAMBOO);
		p.put(-6,6,-6,Blocks.BREWING_STAND);
		p.put(-5,5,-6,Blocks.BARREL);
		p.box(4,5,-6,8,8,-6,Blocks.BOOKSHELF);
		p.box(5,5,-4,7,5,-4,PLANK);
		p.workstation(6,5,-4,Blocks.LECTERN);
		p.put(7,6,-4,Blocks.LANTERN);
		p.stair(6,5,-2,Blocks.CHERRY_STAIRS,Direction.SOUTH);
	}

	// The paper stock comes from the same stream as the lantern garden. The wet
	// sheets hang on split bamboo rails above the deck. The west end faces the bridge.
	private static void paperHouse(KingdomLot p) {
		p.box(8,1,3,15,1,9,PLANK);
		p.box(8,2,4,15,5,9,Blocks.AIR);
		for(int x:new int[]{8,15}) {
			for(int z:new int[]{4,9}) {
				p.box(x,-3,z,x,6,z,OAK);
				p.put(x,2,z,CEDAR);
				p.line(x,4,z,x+(x==8 ? 2 : -2),6,z,CEDAR);
			}
			p.box(x,6,3,x,6,10,CEDAR);
			p.box(x,4,10,x,5,10,Blocks.IRON_CHAIN);
			p.put(x,3,10,GLOW);
			p.put(x,2,10,Blocks.CHERRY_SLAB);
		}
		for(int z=2;z<=10;z++) {
			int h=7+Math.max(0,3-Math.abs(z-6));
			p.box(7,h-1,z,16,h-1,z,OAK);
			for(int x=7;x<=16;x++) {
				if(z==6) p.put(x,h,z,RIDGE);
				else p.stair(x,h,z,Blocks.DEEPSLATE_TILE_STAIRS,z<6 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		p.box(8,6,4,15,6,4,Blocks.BAMBOO_BLOCK);
		for(int x=9;x<15;x++) {
			if(x==11 || x==14) continue;
			p.box(x,4,4,x,5,4,x==13 ? Blocks.WOOL.pink() : Blocks.WOOL.white());
			p.shutter(x,5,5,Blocks.BAMBOO_TRAPDOOR);
		}
		p.box(9,2,5,10,2,5,Blocks.WATER_CAULDRON);
		p.box(12,2,5,14,2,6,PINK);
		p.box(12,3,5,13,3,6,Blocks.CARPET.white());
		p.workstation(14,2,7,Blocks.BARREL);
		for(int x=9;x<=12;x++) p.stair(x,1,10,Blocks.SPRUCE_STAIRS,Direction.NORTH);
	}
}
