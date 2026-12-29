package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A fold through the Hub's chalk ridge, from the old track between the Red and Violet
 * ferries to the Library. The road is in Hub coordinates, the terrace in Library ones. */
final class GreatLibraryBank {
	private GreatLibraryBank() {}

	static final int NORTH=243, RISE=30;
	private static final Block PALE=Blocks.POLISHED_DIORITE, MARBLE=Blocks.SMOOTH_QUARTZ;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();

	private static int path(int north) {
		if (north<84) return -24;
		if (north<98) return -24-(north-84)/6;
		if (north<113) return -26+(north-98)/3;
		return Math.min(0,-21+(north-113)*3/4);
	}

	private static int road(int north) {
		return north<93 ? 0 : north<99 ? 1 : north<111 ? 2 : north<118 ? 3 : north<125 ? 4 : 5;
	}

	private static double ease(double t) {
		double v=Math.clamp(t,0,1);
		return v*v*(3-2*v);
	}

	private static int apron(int x,int z) {
		int front=z+NORTH;
		int deck=Math.max(Math.abs(x),Math.abs(front))-54;
		int stairs=Math.max(Math.abs(x)-20,Math.abs(front-76)-16);
		return Math.min(deck,stairs);
	}

	static double grade(int x,int z,double wild) {
		if (Math.abs(x)>126 || z< -365 || z> -81) return wild;
		int yard=apron(x,z);
		int track=Math.abs(x-path(-z));
		if (yard<=2) return 5;
		if (z>=-160 && track<=4) return road(-z);
		double gap=z>=-160 ? Math.min(yard,track-2) : yard;
		double rough=noise(x+15,z,18)*5.2+noise(x,z,6)*1.65;
		double edge=ease((gap-2)/18.);
		double low=road(-z)+edge*(3.5+rough);
		double weight=ease((gap-13-rough)/44.);
		// Both ends of the cut meet the surrounding hills at their original grade.
		low*=ease((-z-81)/12.);
		return low+(wild-low)*weight;
	}

	// The chalk shelf is a separate pass over the hills. Lower its lip into the
	// grassy bank without ever letting an overhang close the road or the stairs.
	static void coast(KingdomCanvas c) {
		if (!c.near(-112,-272,102,-81)) {
			Coastlines.town(c,true);
			return;
		}
		// Follow the natural bedding along the ravine instead of cutting each
		// exposure on the same diagonal. Sample once per column, even on tall faces.
		int[] lip=new int[256];
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=Math.min(apron(x,z)-8,Math.abs(x-path(-z))-12);
			double fault=5.4*noise(x+37,z,12)+2.6*noise(x,z-6,5);
			double rise=(d+fault)*1.36+Math.max(0,d-25)*1.4;
			lip[(x&15)*16+(z&15)]=d<=0 ? -30 : (int)Math.round(rise);
		}
		Coastlines.town(new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,state)->{
			int top=lip[(x&15)*16+(z&15)];
			if (y>top) return;
			if (y>=2 && y>=top-2) {
				int seed=hash(x,z);
				boolean moss=noise(x,y+z,6)>-.32;
				if (y==top && moss) {
					c.put(x,y,z,seed%3==0 ? Blocks.GRASS_BLOCK : Blocks.MOSS_BLOCK);
					if (y>7 && seed%6==1) c.put(x,y+1,z,Blocks.AZALEA_LEAVES);
				} else if (moss && y==top-1) c.put(x,y,z,Blocks.ROOTED_DIRT);
				else c.put(x,y,z,seed%5==1 ? Blocks.COBBLESTONE : Blocks.ANDESITE);
			} else c.state(x,y,z,state);
		}),true);
	}

	static boolean reserved(int x,int z) {
		return z< -80 && (apron(x,z)<=8 || z>=-160 && Math.abs(x-path(-z))<=10);
	}

	static void paint(KingdomCanvas hub) {
		if (!hub.near(-55,-NORTH-55,55,-56)) return;
		if (hub.near(-35,-155,17,-56)) approach(hub);
		if (hub.near(-42,-147,17,-89)) groves(hub);
		if (!hub.near(-55,-NORTH-55,55,91-NORTH)) return;
		var c=new KingdomCanvas(hub.index,hub.minX,hub.minZ+NORTH,
				(x,y,z,state)-> hub.state(x,y+RISE,z-NORTH,state));
		if (c.near(-54,-54,54,54)) {
			GreatUndercroft.paint(c);
			terrace(c);
		}
		if (c.near(-17,55,17,91)) stair(c);
		if (c.near(-51,-41,51,41)) GreatLibrary.paint(c);
	}

	private static void groves(KingdomCanvas c) {
		// Paired crowns sit just inside the rock lip. Lean away from the trail
		// so the arched windows stay in view as the reader rounds the corner.
		tree(c,-16,-104,1,8);
		tree(c,-12,-115,1,13);
		tree(c,-4,-126,1,9);
		tree(c,-34,-110,-1,9);
		tree(c,-25,-118,-1,12);
		tree(c,9,-141,1,8);
	}

	private static void tree(KingdomCanvas c,int x,int z,int lean,int height) {
		if (!c.near(x-6,z-5,x+6,z+5)) return;
		int base=(int)Math.round(grade(x,z,0));
		Block leaves=height>10 ? Blocks.OAK_LEAVES : Blocks.BIRCH_LEAVES;
		Block bark=height>10 ? Blocks.OAK_WOOD : Blocks.BIRCH_WOOD;
		int top=base+height;
		for (int branch=-1;branch<=1;branch++) {
			int bx=x+(branch==0 ? 0 : 3*lean), bz=z+branch*2, by=top-Math.abs(branch)*2;
			for (int u=-3;u<=3;u++) for (int v=-3;v<=3;v++) {
				int r=u*u+v*v;
				if (r>11-hash(x+u,z+v)%4) continue;
				c.box(bx+u,by-1,bz+v,bx+u,by+(r<6 ? 2 : 0),bz+v,leaves);
			}
			c.line(x,top-5,z,bx,by,bz,bark);
		}
		c.put(x,base,z,Blocks.ROOTED_DIRT);
		c.box(x,base+1,z,x,top,z,bark);
		for (int s : CrownLandmarks.SIDES) {
			c.put(x,base,z+s,Blocks.ROOTED_DIRT);
			c.put(x+lean,base,z+s,Blocks.ROOTED_DIRT);
			c.put(x,base+1,z+s,Blocks.AZALEA_LEAVES);
			c.put(x+lean,base+1,z+s,Blocks.MOSS_BLOCK);
		}
	}

	private static void approach(KingdomCanvas c) {
		for (int z=Math.max(-155,c.minZ);z<=Math.min(-56,c.minZ+15);z++) {
			int n=-z, h=road(n), centre=path(n);
			int width=n<77 ? 1 : n<130 ? 2 : n<145 ? 3 : 4+(n-145)/2;
			boolean rise=h>road(n-1);
			for (int x=c.minX;x<c.minX+16;x++) {
				int d=Math.abs(x-centre), grain=hash(x+23,z);
				if (d>width+1 || d>width && grain%3!=0) continue;
				c.box(x,h+1,z,x,h+3,z,Blocks.AIR);
				if (rise) {
					c.stair(x,h,z,d<=1 ? Blocks.POLISHED_ANDESITE_STAIRS : Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				} else {
					boolean formal=n>=145;
					Block cap=formal ? d==width ? PALE : d==4 ? Blocks.SMOOTH_STONE : Blocks.STONE_BRICKS
							: d==0 && n%11==0 ? Blocks.SMOOTH_STONE : grain%6==0 ? Blocks.COBBLESTONE
							: d<width && grain%3!=0 ? Blocks.PACKED_MUD : Blocks.GRAVEL;
					c.put(x,h,z,cap);
				}
			}
		}
		for (int n : new int[]{60,81,102,121,139}) {
			int s=n==60 || n==102 || n==139 ? -1 : 1;
			int x=path(n)+4*s, y=road(n);
			c.put(x,y,-n,Blocks.POLISHED_ANDESITE);
			c.put(x,y+1,-n,Blocks.CHISELED_STONE_BRICKS);
			c.box(x,y+2,-n,x,y+4,-n,Blocks.DARK_OAK_FENCE);
			c.put(x,y+5,-n,Blocks.OCHRE_FROGLIGHT);
			for (int i=0;i<4;i++) new KingdomLot(c,x,-n,i).shutter(0,y+5,1,Blocks.SPRUCE_TRAPDOOR);
			c.put(x,y+6,-n,Blocks.DARK_OAK_SLAB);
		}
	}

	// Three flights broaden towards the meadow. Each landing has room to stop and
	// see the book windows below without stepping out of the procession.
	private static void stair(KingdomCanvas c) {
		for (int z=Math.max(c.minZ,55);z<=Math.min(c.minZ+15,88);z++) {
			int width=z<63 ? 7 : z<75 ? 8 : 9;
			int fall=Math.clamp(z-55,0,8)+Math.clamp(z-67,0,8)+Math.clamp(z-79,0,9);
			boolean flight=z<63 || z>=67 && z<75 || z>=79 && z<88;
			int y=-fall;
			for (int x=-width;x<=width;x++) {
				if (!c.near(x,z,x,z)) continue;
				int d=Math.abs(x);
				if (y> -25) c.box(x,-25,z,x,y-1,z,Blocks.STONE_BRICKS);
				if (flight) c.stair(x,y,z,d==4 ? Blocks.QUARTZ_STAIRS : d==width ?
						Blocks.POLISHED_ANDESITE_STAIRS : Blocks.POLISHED_DIORITE_STAIRS,Direction.NORTH);
				else c.put(x,y,z,d==4 ? MARBLE : d==width ? Blocks.POLISHED_ANDESITE : PALE);
			}
			for (int s : CrownLandmarks.SIDES) {
				int x=(width+1)*s;
				c.box(x,-25,z,x,y,z,Blocks.POLISHED_ANDESITE);
				c.put(x,y+1,z,Blocks.QUARTZ_BRICKS);
				if (flight) c.stair(x,y+2,z,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				if (!flight || z==55) c.put(x,y+2,z,Blocks.QUARTZ_SLAB);
				if (z==55 || z==65 || z==77 || z==88) {
					c.put(x,y+2,z,BRASS);
					c.put(x,y+3,z,Blocks.OCHRE_FROGLIGHT);
					c.put(x,y+4,z,Blocks.QUARTZ_SLAB);
				}
			}
		}
		for (int s : CrownLandmarks.SIDES) {
			for (int z=55;z<=88;z++) for (int a=12;a<=17;a++) {
				int x=s*a;
				c.put(x,-25,z,a==15 ? Blocks.SMOOTH_STONE : a>=14 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
				c.put(x,-24,z,Blocks.AIR);
				if (a==17 && (z==63 || z==80)) {
					c.put(x,-24,z,Blocks.CHISELED_QUARTZ_BLOCK);
					c.put(x,-23,z,Blocks.LANTERN);
				}
			}
		}
		// Fork before the newel posts. Both bookbinder doors can be reached on level paving.
		c.box(-17,-25,88,17,-25,91,Blocks.POLISHED_ANDESITE);
		c.box(-15,-25,90,15,-25,90,Blocks.SMOOTH_STONE);
		c.box(-17,-24,89,17,-24,91,Blocks.AIR);
	}

	private static void terrace(KingdomCanvas c) {
		c.box(-54,0,-54,54,0,54,MARBLE);
		for (int face=0;face<4;face++) {
			var p=new KingdomLot(c,0,0,face);
			if (!p.near(-54,42,54,54)) continue;
			p.box(-52,0,52,52,0,52,PALE);
			p.box(-43,0,43,43,0,43,Blocks.QUARTZ_BRICKS);
			for (int u=-53;u<=53;u++) {
				if (face==0 && Math.abs(u)<=7) continue;
				if (u%9==0) {
					p.box(u,1,54,u,2,54,Blocks.QUARTZ_PILLAR);
					p.put(u,3,54,Blocks.LANTERN);
				} else p.across(u,1,54,Blocks.IRON_BARS);
			}
			p.box(54,1,54,54,2,54,Blocks.QUARTZ_BRICKS);
			p.put(54,3,54,Blocks.QUARTZ_SLAB);
		}
		if (c.near(-40,-52,40,-42)) readingGarden(c);
		if (!c.near(-51,42,51,53)) return;
		for (int s : CrownLandmarks.SIDES) {
			c.box(s*4,0,42,s*4,0,54,Blocks.POLISHED_ANDESITE);
			for (int a=10;a<=35;a++) {
				int cut=Math.max(0,3-Math.min(a-10,35-a));
				int near=44+cut,far=51-cut;
				for (int z=near;z<=far;z++) {
					int x=s*a;
					if (z==near || z==far || a==10 || a==35) {
						c.put(x,1,z,Blocks.QUARTZ_SLAB);
						continue;
					}
					c.put(x,0,z,Blocks.GRASS_BLOCK);
					int seed=hash(a,z);
					if (z==47 || z==48 && seed%3!=0) {
						var rose=Blocks.ROSE_BUSH.defaultBlockState();
						c.state(x,1,z,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
						c.state(x,2,z,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
					} else c.put(x,1,z,seed%4==1 ? Blocks.RED_TULIP : Blocks.POPPY);
				}
			}
		}
		GreatUndercroft.memorial(new KingdomLot(c,46,46,0));
	}

	// Benches on the quiet north side of the terrace look out across the ridge.
	private static void readingGarden(KingdomCanvas c) {
		for (int s : CrownLandmarks.SIDES) {
			var p=new KingdomLot(c,22*s,-47,2);
			if (!p.near(-17,-4,17,4)) continue;
			p.box(-16,0,-1,16,0,1,PALE);
			for (int u : new int[]{-11,0,11}) {
				p.box(u-4,1,-3,u+4,1,-3,Blocks.QUARTZ_SLAB);
				p.box(u-3,1,-2,u+3,1,-2,Blocks.AZALEA_LEAVES);
				for (int i=-2;i<=2;i++) {
					p.stair(u+i,1,-1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
					if (i%2==0) p.put(u+i,2,-2,Blocks.FLOWERING_AZALEA_LEAVES);
				}
				for (int i : CrownLandmarks.SIDES) {
					p.put(u+3*i,1,-1,Blocks.STRIPPED_DARK_OAK_LOG);
					p.put(u+3*i,2,-1,Blocks.LANTERN);
				}
			}
			p.box(-1,1,3,1,1,3,Blocks.DARK_OAK_PLANKS);
			p.at(0,3,2).workstation(0,1,0,Blocks.LECTERN);
			p.put(s,2,3,Blocks.POTTED_POPPY);
		}
	}
}
