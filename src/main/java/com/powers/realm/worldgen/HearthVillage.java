package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A roadside settlement built in the eight wedges between the ferries. All heights are relative to the road. */
final class HearthVillage {
	private HearthVillage() {}

	private record House(int x, int z, int turns, int w, int d, int floors, Block wall, Block roof, Block trade) {}

	private static final House[] HOMES = {
			new House(14,-71,0,5,6,2, Blocks.CALCITE, Blocks.BRICK_STAIRS, Blocks.SMOKER),
			new House(71,-15,1,4,7,1, Blocks.MUD_BRICKS, Blocks.DARK_OAK_STAIRS, Blocks.LOOM),
			new House(71,13,1,4,5,2, Blocks.SMOOTH_SANDSTONE, Blocks.SPRUCE_STAIRS, Blocks.BARREL),
			new House(14,71,2,5,6,2, Blocks.CALCITE, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.CARTOGRAPHY_TABLE),
			new House(-13,71,2,4,5,1, Blocks.BRICKS, Blocks.SPRUCE_STAIRS, Blocks.SMOKER),
			new House(-71,14,3,5,6,1, Blocks.STRIPPED_OAK_WOOD, Blocks.DARK_OAK_STAIRS, Blocks.LOOM),
			new House(-71,-14,3,5,6,2, Blocks.SMOOTH_SANDSTONE, Blocks.BRICK_STAIRS, Blocks.FLETCHING_TABLE),
			new House(-14,-71,0,5,5,1, Blocks.CALCITE, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.CRAFTING_TABLE)
	};

	static void paint(KingdomCanvas c, Block[] colours) {
		paths(c,colours);
		for (var house : HOMES) lodge(c,house);
		pen(new KingdomCanvas(c.index,c.minX+9,c.minZ,(x,y,z,state) -> c.state(x-9,y,z,state)));
		folds(c);
		for (int n=0;n<4;n++) {
			var q = new KingdomLot(c,0,0,n);
			// Market stalls face the ring path. Keep both the wheel tracks and the diagonal lane open.
			int axis = (4 + n*2) % 8;
			stall(q.at(6,63,2),colours[hue(axis+7)]);
			stall(q.at(-6,63,2),colours[hue(axis+1)]);
			if (n!=1) orchard(q.at(-19,56,2),n);
		}
		timberline(c);
		FerryYards.paint(c,colours);
	}

	static int hue(int sector) {
		int lane = Math.floorMod(sector, 8);
		return lane==4 ? 7 : lane<4 ? lane : lane-1;
	}

	private static void paths(KingdomCanvas c, Block[] colours) {
		for (int x=c.minX; x<c.minX+16; x++) for (int z=c.minZ; z<c.minZ+16; z++) {
			int ax=Math.abs(x), az=Math.abs(z);
			if (Math.max(ax,az)>80) continue;
			double r=Math.hypot(x,z), bend=RealmLandscape.noise(x,z,6);
			double side=Math.min(Math.min(ax,az),Math.abs(ax-az)*.7071);
			int sector=Math.floorMod((int)Math.round(Math.atan2(x,-z)*4/Math.PI),8);
			int dye=hue(sector);
			int seed=RealmLandscape.hash(x,z);
			if (r<54) {
				// Keep the well square open and let a fine strip of colour trace the garden edge.
				double lip=r-32-bend*1.6;
				double joints=RealmLandscape.noise(x,z,2);
				Block paving=bend>.44 ? Blocks.ANDESITE : bend<-.5 ? Blocks.STONE :
						joints>.27 ? Blocks.COBBLESTONE : Blocks.SMOOTH_STONE;
				if(bend<-.36 && joints<-.05) paving=Blocks.MOSSY_COBBLESTONE;
				if(side<4.6) paving=joints<-.32 ? Blocks.ANDESITE : Blocks.SMOOTH_STONE;
				if (r>29 && side>=4.6 && side<5.7) paving=Blocks.STONE_BRICKS;
				if (Math.abs(lip)<.6 && side>=5.7) paving=colours[dye];
				if (r>=32 && lip>=.6 && side>=5.7 && side<r*.305) {
					roseBed(c,x,z,r,side,dye,seed);
				} else c.put(x,0,z,paving);
				continue;
			}
			int ground=forestHeight(x,z);
			if (ground>0) {
				woodland(c,x,z,seed,ground);
				continue;
			}
			boolean spoke = side < 3.3 + bend && r<72;
			boolean outer = Math.abs(r-61) <= 1.65 + bend;
			if (spoke || outer || Math.abs(side-r*.38)<1.6) {
				Block b = switch (seed%12) {
					case 0,1 -> Blocks.COBBLESTONE;
					case 2 -> Blocks.MOSSY_COBBLESTONE;
					case 3,4 -> Blocks.POLISHED_ANDESITE;
					default -> seed%3==0 ? Blocks.GRAVEL : Blocks.PACKED_MUD;
				};

				if (spoke && side>=2.1 && Math.round(r)%9==0) b=Blocks.SHROOMLIGHT;

				c.put(x,0,z,b);
			} else {
				if (bend>.33) c.put(x,0,z,Blocks.MOSS_BLOCK);
				if (seed%4==0 && side>4) {
					Block grass = switch (seed/7%15) {
						case 0 -> Blocks.POPPY;
						case 1 -> Blocks.OXEYE_DAISY;
						case 2 -> Blocks.CORNFLOWER;
						case 3 -> Blocks.FERN;
						default -> Blocks.SHORT_GRASS;
					};
					c.put(x,1,z,grass);
				}
			}
		}
	}

	// Keep the open stone square, loading stalls, paths and both kinds of door at grade.
	// The low beds occupy the gaps between the stalls and the old rose wall.
	private static void roseBed(KingdomCanvas c,int x,int z,double r,double side,int hue,int seed) {
		double relief=Quarry.relief(7,x,z);
		double drift=RealmLandscape.noise(x,z,4);
		boolean back=r>38 && side>7.4 && side<r*.285;
		int rise=back && r<41 && r>39.4-.9*relief && drift>-.35?1:0;
		Block soil=relief<-.18 || drift>.23 ? Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK;
		c.put(x,0,z,rise>0?Blocks.MOSSY_COBBLESTONE:soil);
		if (rise>0)c.put(x,rise,z,soil);
		if(back && r<41 && drift+.35*relief>.24) {
			c.put(x,rise+1,z,seed%5==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			if(rise==1 && drift>.54)c.put(x,3,z,Blocks.OAK_LEAVES);
		} else if (seed%4!=0) {
			Block flower=switch(hue) {
				case 0 -> Blocks.POPPY;
				case 1 -> Blocks.ORANGE_TULIP;
				case 2 -> Blocks.DANDELION;
				case 3 -> Blocks.LILY_OF_THE_VALLEY;
				case 4 -> Blocks.BLUE_ORCHID;
				case 5 -> Blocks.CORNFLOWER;
				case 6 -> Blocks.ALLIUM;
				default -> Blocks.OXEYE_DAISY;
			};
			c.put(x,rise+1,z,drift<-.14 && seed%5!=1?flower:
					relief>.16 && seed%6==0?Blocks.AZURE_BLUET:Blocks.SHORT_GRASS);
		}
	}

	// The village forest rises in four tapered shoulders behind the outer ring.
	// The orchard, shelter, fishing jetty, cottage doorsteps and diagonal tracks stay flat.
	private static int forestHeight(int x,int z) {
		int a=Math.abs(x), b=Math.abs(z), d=Math.min(a,b), r=Math.max(a,b);
		if (r<=55 || d<=30 || r>=80) return 0;
		int road=Math.min(80-r,Math.min(d-30,r-55));
		road=Math.min(road,Math.abs(a-b)-4);
		if (road<=0)return 0;
		double fold=Quarry.relief(7,x,z);
		double crest=1-Math.abs(r-68-5*fold)/15;
		double shoulder=crest*(8+5.8*fold)+RealmLandscape.noise(x+13,z,8)*2;
		return Math.clamp((int)Math.round(shoulder),0,road);
	}

	private static void woodland(KingdomCanvas c,int x,int z,int seed,int h) {
		double fold=Quarry.relief(7,x,z);
		boolean rock=h>=4 && fold>.2;
		c.box(x,0,z,x,h-1,z,rock?Blocks.TUFF:h>3?Blocks.STONE:Blocks.DIRT);
		if(rock) {
			c.put(x,h,z,fold>.45?Blocks.ANDESITE:Blocks.MOSSY_COBBLESTONE);
			if (seed%3==1)c.put(x,h+1,z,Blocks.ANDESITE_SLAB);
		} else {
			c.put(x,h-1,z,Blocks.DIRT);
			c.put(x,h,z,fold<-.16?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (seed%4==0)c.put(x,h+1,z,fold<-.16?Blocks.FERN:Blocks.SHORT_GRASS);
			else if (fold<-.3 && seed%3==1)c.put(x,h+1,z,Blocks.AZALEA_LEAVES);
		}
	}

	private static void stall(KingdomLot p, Block shade) {
		if (!p.near(-2,-2,2,2)) return;
		p.box(-2,0,-2,2,0,2,Blocks.SPRUCE_PLANKS);
		p.box(-2,1,-2,2,3,2,Blocks.AIR);
		for (int i=-2;i<=2;i+=4) {
			p.box(i,1,-2,i,5,-2,Blocks.DARK_OAK_LOG);
			p.box(i,1,2,i,4,2,Blocks.DARK_OAK_LOG);
			p.put(i,2,1,Blocks.BARREL);
			p.put(i,1,1,Blocks.BARREL);
		}
		for (int i=-2;i<=2;i++) {
			Block stripe = i%2==0 ? shade : Blocks.WOOL.white();
			p.box(i,5,-2,i,5,0,stripe);
			p.box(i,4,1,i,4,2,stripe);
			if (i%2==0) p.put(i,3,2,stripe);
		}
		p.box(-1,1,-2,1,1,-2,Blocks.BOOKSHELF);
		p.box(-1,1,2,1,1,2,Blocks.DARK_OAK_PLANKS);
		p.put(0,2,-2,Blocks.LANTERN);
		p.put(-1,2,2,Blocks.PUMPKIN);
		p.put(1,2,2,Blocks.POTTED_POPPY);
	}

	// The gables project a block beyond the limewashed walls. The taller buildings have a usable gallery.
	private static void lodge(KingdomCanvas c, House h) {
		var p=new KingdomLot(c,h.x,h.z,h.turns);
		int w=h.w, d=h.d, top=h.floors*5;
		if (!p.near(-w-2,-d-2,w+2,d+9)) return;
		p.box(-w-1,1,-d-1,w+1,1,d+1,Blocks.AIR);
		p.box(-w,0,-d,w,0,d,Blocks.COBBLESTONE);
		p.box(-w+1,0,-d+1,w-1,0,d-1,Blocks.SPRUCE_PLANKS);
		p.box(-1,0,d,1,0,d+8,Blocks.PACKED_MUD);
		p.box(-1,1,d,1,2,d+8,Blocks.AIR);
		for (int f=0;f<h.floors;f++) {
			int y=5*f;
			if (f>0) p.box(-w+1,y,-d+1,w-1,y,d-1,Blocks.OAK_PLANKS);
			for (int turn=0; turn<4; turn++) {
				int span=turn%2==0?w:d;
				var front=p.at(0,0,turn).at(0,turn%2==0?d:w,0);
				front.box(-span,y+1,0,span,y+4,0,h.wall);
				if (f==0) front.box(-span,1,0,span,1,0,Blocks.MOSSY_COBBLESTONE);
				front.box(-span,y+5,0,span,y+5,0,Blocks.DARK_OAK_WOOD);
				for (int s=-1;s<=1;s+=2) {
					front.box(s*span,y+1,0,s*span,y+4,0,Blocks.SPRUCE_LOG);
					front.box(s*2,y+1,0,s*2,y+4,0,Blocks.STRIPPED_DARK_OAK_LOG);
					front.box(s*3,y+2,0,(span-1)*s,y+3,0,Blocks.STAINED_GLASS.yellow());
					front.box(s*3,y+1,1,(span-1)*s,y+1,1,Blocks.SPRUCE_SLAB);
					front.stair(s*2,y+4,1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					if (f==0) front.put(s*span,1,1,Blocks.TUFF_BRICKS);
				}
				if (turn!=0 || f!=0) {
					front.box(-1,y+2,0,1,y+3,0,Blocks.GLASS);
					front.box(0,y+1,0,0,y+4,0,Blocks.STRIPPED_DARK_OAK_LOG);
				}
			}
		}
		p.box(-1,1,d,1,3,d,Blocks.AIR);
		p.box(-2,4,d+1,2,4,d+2,Blocks.SPRUCE_SLAB);
		for (int s=-1;s<=1;s+=2) {
			p.box(2*s,1,d+2,2*s,3,d+2,Blocks.OAK_LOG);
			p.put(3*s,1,d+2,Blocks.COBBLESTONE);
			p.put(3*s,2,d+2,Blocks.LANTERN);
			p.box(w*s,1,d+2,w*s,1,d+3,Blocks.AZALEA_LEAVES);
			p.put(w*s,2,d+2,Blocks.FLOWERING_AZALEA_LEAVES);
			for (int z=-d;z<=d;z+=3) p.stair((w+1)*s,top,z,Blocks.SPRUCE_STAIRS,
					s>0?Direction.WEST:Direction.EAST);
		}
		for (int i=-w-1;i<=w+1;i++) {
			int y=top+w+2-Math.abs(i);
			if (Math.abs(i)<w) for (int z : new int[]{-d,d}) {
				p.box(i,top+1,z,i,y-1,z,i==0 ? Blocks.SPRUCE_LOG : h.wall);
				if (Math.abs(i)==1) p.put(i,top+2,z,Blocks.SHROOMLIGHT);
				p.put(i,y-1,z,Blocks.DARK_OAK_WOOD);
			}
			if (i==0) p.box(0,y,-d-2,0,y,d+2,Blocks.DARK_OAK_WOOD);
			else for (int z=-d-1;z<=d+1;z++) p.stair(i,y,z,Math.abs(z)>d ? Blocks.DARK_OAK_STAIRS : h.roof,
					i>0?Direction.WEST:Direction.EAST);
		}
		interior(p,h);
	}

	private static void interior(KingdomLot p, House h) {
		int w=h.w, d=h.d, y=h.floors*5+w+2;
		p.box(-w+1,1,-d+1,-w+1,y,-d+2,Blocks.BRICKS);
		p.box(-w+1,y+1,-d+1,-w+1,y+1,-d+2,Blocks.STONE_BRICK_SLAB);
		p.put(-w+1,1,-d+2,Blocks.FURNACE);
		p.put(-w+1,2,-d+2,Blocks.SHROOMLIGHT);
		p.workstation(0,1,-d+1,h.trade);
		p.box(1,1,-d+1,w-1,1,-d+1,Blocks.BARREL);
		p.put(2,2,-d+1,Blocks.BARREL);
		p.put(1,2,-d+1,Blocks.LANTERN);
		p.box(-1,1,0,1,1,0,Blocks.DARK_OAK_PLANKS);
		p.put(0,2,0,Blocks.LANTERN);
		p.put(1,2,0,Blocks.POTTED_FERN);
		for (int s=-1;s<=1;s+=2) {
			p.stair(s,1,1,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.stair(s,1,-1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.box(3*s,3,-d+1,3*s,3,-d+1,Blocks.SHROOMLIGHT);
		}
		if (h.floors==1) return;
		for (int i=0;i<5;i++) {
			p.box(w-1,5,3-i,w-1,5,3-i,Blocks.AIR);
			p.stair(w-1,i+1,3-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			if (i!=0) p.box(w-1,1,3-i,w-1,i,3-i,Blocks.BOOKSHELF);
		}
		p.box(-w+1,6,0,-w+1,7,d-2,Blocks.BOOKSHELF);
		p.box(-2,6,d-1,1,6,d-1,Blocks.SPRUCE_PLANKS);
		p.put(-2,7,d-1,Blocks.LANTERN);
		for (int x=-1;x<=1;x+=2) {
			p.put(x,6,-d+1,Blocks.WOOL.white());
			p.box(x,6,-d+2,x,6,-d+3,Blocks.WOOL.red());
		}
	}

	private static void pen(KingdomCanvas c) {
		if (c.near(-62,13,-49,28)) {
			for (int x=-61;x<=-50;x++) for (int z=14;z<=27;z++) {
				boolean end=x==-61 || x==-50, rail=z==14 || z==27;
				c.put(x,0,z,Blocks.GRASS_BLOCK);
				if (end || rail) {
					var fence=Blocks.OAK_FENCE.defaultBlockState()
							.setValue(BlockStateProperties.NORTH,end && z>14)
							.setValue(BlockStateProperties.SOUTH,end && z<27)
							.setValue(BlockStateProperties.WEST,rail && x>-61)
							.setValue(BlockStateProperties.EAST,rail && x<-50);
					c.state(x,1,z,fence);
				} else c.put(x,1,z,RealmLandscape.hash(x,z)%7==0?Blocks.SHORT_GRASS:Blocks.AIR);
			}
			c.state(-50,1,19,Blocks.OAK_FENCE_GATE.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
			c.box(-60,1,24,-58,1,26,Blocks.HAY_BLOCK);
			c.box(-60,2,25,-59,2,26,Blocks.HAY_BLOCK);
			c.put(-60,1,16,Blocks.WATER_CAULDRON);
			c.put(-60,1,17,Blocks.WATER_CAULDRON);
			for (int z=23;z<=27;z+=4) for (int x=-61;x<=-56;x+=5)
				c.box(x,1,z,x,4,z,Blocks.DARK_OAK_LOG);
			c.box(-62,5,22,-55,5,28,Blocks.SPRUCE_SLAB);
		}
		}
	private static void folds(KingdomCanvas c) {
		if (c.near(12,50,28,63)) {
			for (int x=13;x<=27;x++) for (int z=51;z<=62;z++) {
				boolean edge=x==13 || x==27 || z==51 || z==62;
				if (edge || z==56 || z==57) {
					c.put(x,0,z,edge ? Blocks.SPRUCE_LOG : Blocks.COARSE_DIRT);
					c.put(x,1,z,Blocks.AIR);
				} else if (x==16 || x==23) {
					c.put(x,0,z,Blocks.WATER);
					c.put(x,1,z,Blocks.AIR);
				} else {
					c.state(x,0,z,Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7));
					Block crop=x<=19 ? Blocks.WHEAT : z<56 ? Blocks.CARROTS : Blocks.POTATOES;
					c.state(x,1,z,crop.defaultBlockState().setValue(BlockStateProperties.AGE_7,5+RealmLandscape.hash(x,z)%3));
				}
			}
			c.put(13,1,52,Blocks.COMPOSTER);
			c.box(25,1,62,27,1,62,Blocks.PUMPKIN);
		}
		if (!c.near(48,-32,65,-10)) return;
		// Spring pool with a low wood jetty, barrels and a rack of drying kelp.
		for (int x=49;x<=65;x++) for (int z=-32;z<=-10;z++) {
			double r=Math.hypot(x-57,(z+21)*.69)+RealmLandscape.noise(x,z,4);
			if (r>7.3) continue;
			c.put(x,-1,z,Blocks.GRAVEL);
			c.put(x,0,z,r>6.4 ? Blocks.MOSS_BLOCK : Blocks.WATER);
			int seed=RealmLandscape.hash(x,z);
			c.put(x,1,z,seed%9==0 ? r>6.4 ? Blocks.FERN : Blocks.LILY_PAD : Blocks.AIR);
		}
		c.box(48,1,-23,55,1,-21,Blocks.SPRUCE_SLAB);
		for (int z : new int[]{-24,-20}) {
			c.box(55,0,z,55,2,z,Blocks.DARK_OAK_LOG);
			c.put(55,3,z,Blocks.LANTERN);
			c.put(49,1,z,Blocks.BARREL);
			c.put(50,1,z,Blocks.DRIED_KELP_BLOCK);
		}
	}

	private static void orchard(KingdomLot p, int n) {
		if (!p.near(-9,-8,9,8)) return;
		p.box(-8,0,-7,8,0,7,Blocks.GRASS_BLOCK);
		for (int x=-8;x<=8;x++) {
			if (Math.abs(x)>1) p.put(x,1,7,Blocks.AZALEA_LEAVES);
			p.put(x,1,-7,Blocks.OAK_LEAVES);
		}
		p.box(-1,0,-6,1,0,7,Blocks.COARSE_DIRT);
		p.box(-1,1,-6,1,1,7,Blocks.AIR);
		for (int x : new int[]{-5,5}) for (int z : new int[]{-4,3}) {
			tree(p.at(x,z,0),17+x+z+n,3,false);
			p.put(x+2,1,z,n==0 ? Blocks.MELON : Blocks.BEEHIVE);
		}
	}

	private static void timberline(KingdomCanvas c) {
		// Every tree is chosen by trunk position, including those whose branches enter from a neighbouring tile.
		for (int i=-9;i<=9;i++) for (int j=-9;j<=9;j++) {
			int seed=RealmLandscape.hash(i,j);
			int x=8*i+seed%6-3, z=8*j+(seed/8)%6-3;
			int r=Math.max(Math.abs(x),Math.abs(z));
			if (r<58 || seed%6==0 || !c.near(x-5,z-5,x+5,z+5)) continue;
			if (r<67 && (Math.abs(x)<5 || Math.abs(z)<5 || Math.abs(Math.abs(x)-Math.abs(z))<4)) continue;
			if (Math.min(Math.abs(x),Math.abs(z))<=28) continue;
			tree(new KingdomLot(c,x,z,0),seed,3+seed%3,seed%4!=0,forestHeight(x,z));
		}
		for (int n=0;n<4;n++) {
			int a=n==0?1:n==2?-1:0,b=n==1?1:n==3?-1:0;
			tree(new KingdomLot(c,-34*a-56*b,-34*b+56*a,n),n+7,4,true,
					forestHeight(-34*a-56*b,-34*b+56*a));
			var p = new KingdomLot(c,0,0,n);
			tree(p.at(44,55,0),n+11,4,false);
			tree(p.at(55,42,0),n+15,4,true);
		}
	}

	private static void tree(KingdomLot p, int seed, int r, boolean pine) {
		tree(p,seed,r,pine,0);
	}

	private static void tree(KingdomLot p,int seed,int r,boolean pine,int ground) {
		if (!p.near(-r,-r,r,r)) return;
		int h=(pine?9:5)+seed%5+ground;
		Block leaf=pine ? Blocks.SPRUCE_LEAVES : switch (seed%5) {
			case 0 -> Blocks.FLOWERING_AZALEA_LEAVES;
			case 1 -> Blocks.BIRCH_LEAVES;
			default -> Blocks.OAK_LEAVES;
		};
		for (int x=-r;x<=r;x++) for (int z=-r;z<=r;z++) {
			int d=x*x+z*z;
			if (d>r*r+1) continue;
			int wobble=RealmLandscape.hash(x+seed,z)%3;
			if (pine) {
				for (int y=ground+4;y<=h+3;y++) {
					int w=Math.max(0,r-(y-ground-4)*r/(h-ground-1)-y%3/2);
					if (d<=w*w+wobble/2) p.put(x,y,z,leaf);
				}
			} else {
				int height=(int)Math.sqrt(r*r+1-d);
				p.box(x,h-1-height/2,z,x,h+height+wobble/2,z,leaf);
			}
		}
		Block trunk=pine?Blocks.SPRUCE_LOG:seed%5==1?Blocks.BIRCH_LOG:Blocks.OAK_LOG;
		p.box(0,ground+1,0,0,h,0,trunk);
		if (!pine) for (int side=0;side<4;side++)
			p.at(0,0,side).line(0,h-3,0,2,h+side%2-1,0,trunk);
		if(ground==0) p.put(1,1,0,seed%2==0 ? Blocks.FERN : Blocks.AZALEA);
	}
}
