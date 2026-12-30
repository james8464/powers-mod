package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** A roadside settlement built in the eight wedges between the ferries. All heights are relative to the road. */
final class HearthVillage {
	private HearthVillage() {}

	static void paint(KingdomCanvas c, Block[] colours) {
		paths(c,colours);
		pen(new KingdomCanvas(c.index,c.minX+9,c.minZ-9,(x,y,z,state) -> c.state(x-9,y,z+9,state)));
		folds(c);
		for (int n=0;n<4;n++) {
			var q = new KingdomLot(c,0,0,n);
			// Market stalls face the ring path. Keep both the wheel tracks and the diagonal lane open.
			int axis = (4 + n*2) % 8;
			stall(q.at(6,63,2),hue(axis-1),colours[hue(axis-1)]);
			stall(q.at(-6,63,2),hue(axis),colours[hue(axis)]);
			if (n!=1) orchard(q.at(-19,56,2),n);
		}
		timberline(c);
		FerryLodges.paint(c);
		orangeFold(c);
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
				if (side>=5.7 && Math.abs(r-32-bend*1.6)<.6) c.put(x,0,z,colours[dye]);
				else square(c,x,z,r,side,bend,dye,seed);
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

	// The wheel tracks stay nine blocks wide. Between them a mown path leads past the
	// benches to each of the smaller village arches. The brass compass crosses it at r=22.
	private static void square(KingdomCanvas c,int x,int z,double r,double side,double bend,int dye,int seed) {
		// The seven fixed pitches in KingdomDefenderPosts.ENVOYS need a full block
		// and air, including where their old street is now a flowering verge.
		if (z==-23 && (x==-5 || x==-14) || z==23 && (x==14 || x==-13)
				|| x==14 && z==-24 || x==24 && z==-15 || x==-24 && z==14) {
			c.put(x,0,z,Blocks.POLISHED_ANDESITE);
			return;
		}
		double wear=RealmLandscape.noise(x,z,3);
		if (side>=4.6) {
			double drift=RealmLandscape.noise(x+17,z-29,7);
			if (r<20.5 && r>=16+2*drift && side>=5.15+.6*bend) {
				roseBed(c,x,z,r,side,dye,seed);
				return;
			}
			if (r>=24) {
				// Distance across the bisector of this 45-degree wedge. Splay the
				// worn strip out to the width of the arch as it passes the stalls.
				int a=Math.abs(x), b=Math.abs(z);
				double across=Math.abs(Math.max(a,b)*.38268343-Math.min(a,b)*.92387953+.55*bend);
				double flare=Math.clamp((r-36)/10,0,1);
				double lane=1.35+flare*1.7+.32*wear;
				double margin=Math.min(side-5.55-drift-wear*.6-flare*2.2,r-25.4-2.6*bend-.45*wear);
				if (margin>=0 && across>lane) {
					roseBed(c,x,z,r,side,dye,seed);
					return;
				}
				if (margin>=0 && r<32) {
					c.put(x,0,z,wear>.42 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK);
					return;
				}
				if (margin<0 && margin> -1.1 && across>lane && r<43 && bend>-.25) {
					// Surviving runs of old oak edging, broken where the meadow has spread.
					if (wear>.24) c.put(x,0,z,Blocks.OAK_PLANKS);
					else joint(c,x,z,Blocks.OAK_SLAB,r<38 && wear<-.32);
					return;
				}
			}
		}

		boolean wet=side>=3 && bend<-.24;
		if (side>=4.6 && r>=24 && r<44 && Math.abs(wear)>.39) {
			Block slab=wear<0 ? Blocks.COBBLESTONE_SLAB : wet ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB;
			joint(c,x,z,slab,r<38 && bend<-.44 && wear<-.5);
			return;
		}
		Block stone=wet ? wear>.12 ? Blocks.MOSSY_STONE_BRICKS : Blocks.MOSSY_COBBLESTONE
				: bend>.45 ? Blocks.STONE : wear<-.35 ? Blocks.ANDESITE
				: wear>.34 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE;
		c.put(x,0,z,stone);
	}

	// The occasional sunken joint is a half-step down off the traffic lanes.
	private static void joint(KingdomCanvas c,int x,int z,Block slab,boolean low) {
		c.state(x,0,z,slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,
				low ? SlabType.BOTTOM : SlabType.TOP));
	}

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
		} else if (seed%5<3) {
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
			double driftRed=RealmLandscape.noise(x-11,z+7,4);
			Block plant=driftRed>.34 && seed%3!=1 ? Blocks.POPPY
					: drift<-.16 && seed%3!=2 ? flower
					: relief>.12 && seed%4==0 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS;
			c.put(x,rise+1,z,plant);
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

	private static void stall(KingdomLot p, int colour, Block shade) {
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
		FerryLodges.counter(p,colour);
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
	// Kept on the level shoulder north of the Orange sail loft. Sink the
	// trough and bedding so neither makes a step over the birch rails.
	private static void orangeFold(KingdomCanvas c) {
		if (!c.near(65,-30,78,-21)) return;
		c.box(72,1,-30,78,2,-25,Blocks.AIR);
		for (int x=72;x<=78;x++) for (int z=-30;z<=-25;z++) {
			int seed=RealmLandscape.hash(x,z);
			boolean end=x==72 || x==78,rail=z==-30 || z==-25;
			c.put(x,0,z,end || rail ? Blocks.GRASS_BLOCK : seed%4==0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT);
			if (end || rail) c.state(x,1,z,Blocks.BIRCH_FENCE.defaultBlockState()
					.setValue(BlockStateProperties.NORTH,end && z>-30)
					.setValue(BlockStateProperties.SOUTH,end && z<-25)
					.setValue(BlockStateProperties.WEST,rail && x>72)
					.setValue(BlockStateProperties.EAST,rail && x<78));
		}
		c.state(75,1,-25,Blocks.BIRCH_FENCE_GATE.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		c.box(73,0,-29,74,0,-29,Blocks.HAY_BLOCK);
		c.put(75,0,-29,Blocks.WATER_CAULDRON);
		c.put(76,0,-27,Blocks.PACKED_MUD);
		c.put(77,0,-27,Blocks.MUD);
		for (int x:new int[]{72,78}) for (int z:new int[]{-30,-28})
			c.box(x,2,z,x,3,z,Blocks.BIRCH_FENCE);
		c.box(72,4,-30,78,4,-28,Blocks.SPRUCE_SLAB);
		c.box(72,4,-30,78,4,-30,Blocks.SPRUCE_PLANKS);
		c.box(74,4,-28,76,4,-28,Blocks.WOOL.orange());
		c.put(74,2,-25,Blocks.LANTERN);
		for (int x=65;x<=76;x++) for (int z=x<74?-22:-24;z<=-21;z++) {
			c.put(x,1,z,Blocks.AIR);
			c.put(x,0,z,RealmLandscape.hash(x,z)%5==0?Blocks.GRAVEL:Blocks.PACKED_MUD);
		}
		c.put(72,1,-24,Blocks.BARREL);
		c.put(72,2,-24,Blocks.POTTED_ORANGE_TULIP);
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
			p.put(x,1,7,Blocks.AZALEA_LEAVES);
			p.put(x,1,-7,Blocks.OAK_LEAVES);
		}
		// Keep the long view of the lodge entrance open between the two hedges.
		p.box(-6,0,-7,-4,0,7,Blocks.COARSE_DIRT);
		p.box(-6,1,-7,-4,1,7,Blocks.AIR);
		for (int x : new int[]{-1,5}) for (int z : new int[]{-2,3}) {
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
			if (x>=67 && z>=-35 && z<=-20) continue;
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
