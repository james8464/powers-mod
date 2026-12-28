package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The west race empties over a stone weir into a low channel beneath the undershot wheel.
 * Its axle runs into the timber barn. The sacks come out through the east loading door. */
final class ElderboughMill {
	private static final Block FRAME = Blocks.DARK_OAK_WOOD;
	private static final Block BRACE = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block TREAD = Blocks.SPRUCE_PLANKS;
	private static final Block PALE = Blocks.SMOOTH_SANDSTONE;
	private static final Block IRON = Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block COPPER = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block TILE = Blocks.DARK_PRISMARINE;
	private static final Block STONE = Blocks.STONE_BRICKS;
	private static final Block MOSS = Blocks.MOSSY_COBBLESTONE;
	private static final int[] SIDES = {-1,1};
	// The buckets extend one block past both rims. All offsets run around the drive shaft.
	private static final int[][] PADDLES = {
			{0,8},{3,7},{6,6},{7,3},{8,0},{7,-3},{6,-6},{3,-7},
			{0,-8},{-3,-7},{-6,-6},{-7,-3},{-8,0},{-7,3},{-6,6},{-3,7}
	};
	private final KingdomLot p;

	private ElderboughMill(KingdomLot p) { this.p=p; }

	static void paint(KingdomLot p) {
		if (!p.near(-23,-23,23,23)) return;
		var mill=new ElderboughMill(p);
		mill.millrace();
		mill.bank();
		mill.terrace();
		mill.barn(-8,-16,2,9,17);
		mill.barn(10,-13,7,8,20);
		mill.join();
		mill.lanternTower();
		mill.loadingBay();
		mill.wheel();
		mill.grindstones();
		mill.loft();
		if (p.near(-16,13,5,23)) mill.packBridge();
	}

	private void millrace() {
		if (!p.near(-23,-23,5,23)) return;
		// A stone-lined leat above the lower channel. Its outer walls contain the source blocks.
		p.box(-23,0,-22,-17,3,10,STONE);
		p.box(-22,1,-21,-19,2,8,Blocks.WATER);
		for (int v=-21;v<=9;v++) {
			for (int x : new int[]{-23,-18}) {
				Block top=v%3==0 ? MOSS : Blocks.MOSSY_STONE_BRICKS;
				p.put(x,3,v,top);
				if (v%5==0) p.put(x,4,v,Blocks.AZALEA_LEAVES);
			}
			p.box(-22,3,v,-19,3,v,Blocks.AIR);
		}
		// Spring mouth in the bank under a low arch.
		p.box(-23,3,-22,-17,6,-20,MOSS);
		p.box(-22,3,-21,-19,4,-20,Blocks.AIR);
		p.box(-22,5,-20,-19,5,-20,BRACE);
		p.box(-22,7,-22,-18,7,-20,Blocks.MOSS_BLOCK);
		p.box(-21,8,-22,-19,8,-21,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-18,0,4,-16,3,8,Blocks.AIR);
		p.box(-18,0,4,-17,1,8,STONE);
		p.box(-18,2,4,-16,2,8,Blocks.WATER);
		p.box(-16,0,4,-16,1,8,Blocks.WATER);
		for (int v : new int[]{3,9}) {
			p.box(-18,0,v,-16,3,v,MOSS);
			p.box(-18,1,v,-18,6,v,FRAME);
			p.put(-18,7,v,Blocks.LANTERN);
		}
		p.box(-18,6,3,-18,6,9,FRAME);
		for (int v : new int[]{4,8}) p.box(-18,4,v,-18,5,v,Blocks.IRON_CHAIN);
		p.box(-18,3,4,-18,3,8,BRACE);
		// The race broadens around the wheel, then turns under the pack bridge.
		p.box(-16,-3,4,1,-3,9,Blocks.GRAVEL);
		p.box(-16,-2,4,1,-1,9,Blocks.WATER);
		p.box(-15,0,4,1,0,9,Blocks.AIR);
		p.put(-16,0,9,MOSS);
		for (int z=9;z<=23;z++) {
			int centre=z<13 ? -3 : z<18 ? -5 : -6+(z-18)/2;
			int width=z<12 ? 4 : z<19 ? 3 : 4;
			for (int dx=-width-1;dx<=width+1;dx++) {
				int x=centre+dx;
				int seed=RealmLandscape.hash(x,z);
				if (Math.abs(dx)<=width) {
					p.put(x,-3,z,seed%5==0 ? Blocks.CLAY : Blocks.GRAVEL);
					p.box(x,-2,z,x,-1,z,Blocks.WATER);
					p.put(x,0,z,Blocks.AIR);
					if (z>18 && seed%11==0) p.put(x,0,z,Blocks.LILY_PAD);
				} else {
					p.put(x,0,z,seed%2==0 ? MOSS : Blocks.MOSS_BLOCK);
					if (seed%4==0) p.put(x,1,z,Blocks.FERN);
				}
			}
		}
	}

	private void bank() {
		if (!p.near(-23,8,4,23)) return;
		for (int x=-23;x<=-10;x++) for (int z=11;z<=23;z++) {
			if (z>=14 && z<=17) continue;
			int seed=RealmLandscape.hash(x,z);
			int h=Math.max(0,2-(Math.abs(x+19)+Math.abs(z-11))/4);
			p.box(x,0,z,x,h,z,seed%5==0 ? MOSS : Blocks.MOSS_BLOCK);
			if (seed%3==1) p.put(x,h+1,z,seed%5==1 ? Blocks.OXEYE_DAISY : Blocks.FERN);
		}
		for (int x=-16;x<=4;x++) {
			int d=Math.abs(x+6), h=d<=6 ? 1 : 0;
			for (int z=14;z<=17;z++) {
				p.put(x,h,z,Blocks.OAK_PLANKS);
				if (d==7) p.stair(x,1,z,Blocks.SPRUCE_STAIRS,x>0 ? Direction.WEST : Direction.EAST);
				if ((z==14 || z==17) && d<=6) {
					p.put(x,h+1,z,Blocks.DARK_OAK_SLAB);
					if (d==5) {
						p.box(x,-2,z,x,3,z,FRAME);
						p.put(x,4,z,Blocks.LANTERN);
					}
				}
			}
			if (d<=5) p.put(x,0,15,BRACE);
		}
		// An old willow leans out from the bend in the watercourse.
		p.box(-21,1,19,-20,7,20,FRAME);
		p.line(-20,5,19,-16,11,18,FRAME);
		p.line(-21,5,19,-22,9,17,FRAME);
		for (int x=-23;x<=-13;x++) for (int z=14;z<=22;z++) {
			int d=(x+18)*(x+18)+(z-18)*(z-18);
			int seed=RealmLandscape.hash(x,z);
			if (d>22+seed%5) continue;
			int h=10+(25-d)/5;
			p.box(x,9-seed%3,z,x,h,z,seed%7==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
			if (d>=14 && seed%4==0) p.box(x,3+seed%3,z,x,8,z,Blocks.AZALEA_LEAVES);
		}
	}

	private void terrace() {
		for (int x=-17;x<=21;x++) {
			if (!p.near(x,-20,x,23)) continue;
			int front=x<=1 ? 3 : x<=13 ? 10 : 11+(x-14)/4;
			for (int z=-19;z<=front;z++) {
				if (!p.near(x,z,x,z)) continue;
				int seed=RealmLandscape.hash(x,z);
				Block stone=seed%7==0 ? MOSS : seed%5==0 ? Blocks.ANDESITE : STONE;
				p.box(x,0,z,x,2,z,stone);
				p.put(x,3,z,z==front ? Blocks.POLISHED_TUFF : seed%4==0 ? Blocks.COBBLESTONE : STONE);
			}
			if (x<2) continue;
			for (int z=front+1;z<=23;z++) {
				int seed=RealmLandscape.hash(x,z);
				if (x<=12) {
					p.put(x,0,z,seed%5==0 ? Blocks.COARSE_DIRT : seed%3==0 ? Blocks.ANDESITE : Blocks.GRAVEL);
				} else {
					int h=z<16 ? 2 : z<20 ? 1 : 0;
					p.box(x,0,z,x,h,z,z==15 || z==19 ? MOSS : Blocks.GRASS_BLOCK);
					if (seed%4==0) p.put(x,h+1,z,seed%5==0 ? Blocks.POPPY : Blocks.SHORT_GRASS);
				}
			}
		}
		for (int i=0;i<3;i++) {
			int z=13-i;
			p.box(6,0,z,12,i,z,STONE);
			for (int x=6;x<=12;x++) p.stair(x,i+1,z,Blocks.POLISHED_TUFF_STAIRS,Direction.NORTH);
			for (int x : new int[]{5,13}) p.box(x,0,z,x,i+2,z,MOSS);
		}
		for (int x : new int[]{5,13}) p.put(x,3,13,Blocks.LANTERN);
		// Two long hay ricks are kept dry under a sloping lean-to above the road.
		for (int x=15;x<=21;x++) {
			p.box(x,3,13,x,4+(x%4)/2,14,Blocks.HAY_BLOCK);
			p.box(x,4,11,x,5,12,Blocks.HAY_BLOCK);
			for (int z=10;z<=16;z++) p.stair(x,9-(z-10)/2,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		for (int x : new int[]{15,21}) {
			p.box(x,3,15,x,7,15,FRAME);
			p.box(x,3,11,x,8,11,FRAME);
			p.line(x,5,15,x,8,12,BRACE);
		}
	}

	private void barn(int centre,int back,int front,int w,int eaves) {
		if (!p.near(centre-w-3,back-3,centre+w+3,front+4)) return;
		p.box(centre-w,3,back,centre+w,3,front,TREAD);
		p.box(centre-w,11,back,centre+w,11,front,Blocks.OAK_PLANKS);
		for (int side : SIDES) {
			int x=centre+side*w;
			for (int v=back;v<=front;v++) {
				boolean post=(front-v)%5==0 || v==back;
				p.box(x,4,v,x,10,v,post ? FRAME : STONE);
				p.box(x,11,v,x,eaves,v,post ? FRAME : PALE);
				if (post) p.box(x+side,4,v,x+side,eaves,v,BRACE);
				else if ((front-v)%5<4) {
					p.box(x,6,v,x,8,v,p.c.glass);
					p.box(x,13,v,x,15,v,Blocks.STAINED_GLASS.lime());
					p.put(x+side,12,v,Blocks.DARK_OAK_SLAB);
				}
			}
		}
		for (int v : new int[]{back,front}) {
			int out=v==front ? 1 : -1;
			for (int i=-w;i<=w;i++) {
				int x=centre+i, d=Math.abs(i);
				boolean post=d%4==0 || d==w;
				int crest=eaves+w-d+Math.max(0,4-d);
				p.box(x,4,v,x,10,v,post ? FRAME : STONE);
				p.box(x,11,v,x,crest,v,post ? BRACE : PALE);
				if (post) {
					p.box(x,4,v+out,x,eaves,v+out,FRAME);
					p.box(x,5,v+out,x,6,v+out,Blocks.CHISELED_TUFF);
				} else {
					p.box(x,6,v,x,8,v,p.c.glass);
					p.box(x,13,v,x,15,v,Blocks.STAINED_GLASS.lime());
					p.put(x,5,v+out,Blocks.STONE_BRICK_SLAB);
					p.put(x,12,v+out,Blocks.SPRUCE_SLAB);
					if (d<=3) p.box(x,eaves+2,v,x,eaves+6-d,v,p.c.glass);
					else p.put(x,eaves+(w-d)/2,v+out,FRAME);
				}
				p.box(x,10,v+out,x,11,v+out,FRAME);
				p.put(x,eaves,v+out,FRAME);
				p.put(x,eaves+1,v+out,BRACE);
			}
			for (int s : SIDES) {
				p.line(centre+s*2,eaves+6,v+out,centre+s*w,eaves,v+out,FRAME);
				p.line(centre+s*2,eaves+5,v+out,centre+s*w,eaves-1,v+out,BRACE);
			}
			p.box(centre-1,eaves+7,v+out,centre+1,eaves+8,v+out,TILE);
			p.put(centre,eaves+7,v+out,p.c.lamp);
		}
		roof(centre,back,front,w,eaves);
	}

	private void roof(int x,int back,int front,int w,int eaves) {
		for (int i=-w-2;i<=w+2;i++) {
			int d=Math.abs(i), crest=eaves+w-d+Math.max(0,4-d);
			for (int v=back-2;v<=front+2;v++) {
				int u=x+i;
				boolean rib=v==front+2 || v==back-2 || (v-back)%8==0;
				p.box(u,crest-1,v,u,crest,v,rib ? FRAME : TILE);
				if (d==0 || rib) p.put(u,crest+1,v,d==0 ? COPPER : BRACE);
				else p.stair(u,crest+1,v,Blocks.DARK_PRISMARINE_STAIRS,i<0 ? Direction.EAST : Direction.WEST);
				if (rib && d<=w) p.box(u,eaves-1,v,u,eaves,v,FRAME);
				if (d==w+2 && rib) {
					p.put(u,crest-2,v,BRACE);
					p.put(u,crest-3,v,p.c.lamp);
				}
			}
			p.put(x+i,crest,front+3,COPPER);
			if (i%3==0) p.put(x+i,crest-1,front+3,Blocks.SPRUCE_SLAB);
		}
		for (int v : new int[]{back-2,front+2}) {
			int y=eaves+w+4;
			p.box(x,y,v,x,y+4,v,FRAME);
			p.put(x,y+5,v,p.c.lamp);
			p.put(x,y+6,v,Blocks.END_ROD);
		}
	}

	private void join() {
		// The axle crosses the front wall below the gap connecting both lofts.
		p.box(0,4,-8,3,9,-4,Blocks.AIR);
		p.box(0,12,-8,3,16,-4,Blocks.AIR);
		p.box(0,3,-8,3,3,-4,TREAD);
		p.box(0,11,-8,3,11,-4,TREAD);
	}

	private void lanternTower() {
		if (!p.near(-19,-17,-5,-3)) return;
		int x=-12,z=-10;
		p.box(x-3,16,z-3,x+3,30,z+3,STONE);
		for (int s : SIDES) {
			p.box(x-4,20,z+4*s,x+4,34,z+4*s,FRAME);
			p.box(x+4*s,20,z-4,x+4*s,34,z+4,FRAME);
			for (int t : SIDES) {
				p.box(x+4*s,32,z+4*t,x+4*s,37,z+4*t,BRACE);
				p.put(x+4*s,35,z+4*t,p.c.lamp);
			}
		}
		p.box(x-5,30,z-5,x+5,31,z+5,COPPER);
		p.box(x-3,32,z-3,x+3,32,z+3,TREAD);
		p.box(x-4,33,z-4,x+4,34,z+4,Blocks.AIR);
		p.box(x-1,33,z-1,x+1,36,z+1,Blocks.OCHRE_FROGLIGHT);
		for (int s : SIDES) for (int t : SIDES) p.box(x+3*s,32,z+3*t,x+3*s,37,z+3*t,FRAME);
		for (int i=0;i<=9;i++) {
			int r=6-(i+1)/2;
			p.box(x-r,37+i,z-r,x+r,37+i,z+r,i%3==0 ? COPPER : TILE);
		}
		p.box(x,47,z,x,50,z,BRACE);
		p.put(x,51,z,Blocks.END_ROD);
	}

	private void loadingBay() {
		if (!p.near(2,6,16,15)) return;
		p.box(7,4,6,11,9,9,Blocks.AIR);
		p.box(8,12,6,10,16,9,Blocks.AIR);
		for (int x=4;x<=14;x++) {
			p.box(x,11,8,x,11,11,TREAD);
			if (x<8 || x>10) {
				p.put(x,12,11,FRAME);
				p.put(x,13,11,Blocks.SPRUCE_SLAB);
			}
			p.box(x,17,8,x,17,11,FRAME);
			for (int z=9;z<=12;z++) p.stair(x,21-(z-9),z,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
		for (int x : new int[]{5,13}) {
			p.box(x,4,10,x,17,10,FRAME);
			p.box(x,4,9,x,5,10,STONE);
			p.box(x,10,8,x,10,11,BRACE);
			p.put(x,8,11,p.c.lamp);
			p.line(x,7,10,9,11,10,BRACE);
			p.line(x,8,10,9,12,10,FRAME);
			p.put(x,14,11,Blocks.LANTERN);
		}
		p.box(9,16,8,9,16,14,FRAME);
		p.line(9,16,14,9,20,8,BRACE);
		p.box(9,12,14,9,15,14,Blocks.IRON_CHAIN);
		p.box(8,10,13,10,11,15,Blocks.HAY_BLOCK);
		p.box(8,9,13,10,9,15,Blocks.DARK_OAK_SLAB);
		p.workstation(7,12,9,Blocks.GRINDSTONE);
		p.put(6,12,10,Blocks.HAY_BLOCK);
		p.workstation(12,4,9,Blocks.BARREL);
		p.workstation(13,4,9,Blocks.BARREL);
	}

	private void wheel() {
		if (!p.near(-16,-9,2,11)) return;
		// Two laminated rims sandwich the paddles, with a diagonal oak spider on each face.
		for (int z : new int[]{4,8}) {
			for (int[] arm : PADDLES) {
				int dx=arm[0], dy=arm[1];
				if (dx%2==0 && dy%2==0) {
					p.line(-7,7,z,-7+dx,7+dy,z,BRACE);
					if (dx*dy!=0) p.line(-7+Integer.signum(dx),7,z,-7+dx,7+dy-Integer.signum(dy),z,TREAD);
				}
				p.box(-7+dx,7+dy,4,-7+dx,7+dy,8,TREAD);
			}
			for (int dx=-8;dx<=8;dx++) for (int dy=-8;dy<=8;dy++) {
				int r=dx*dx+dy*dy;
				int x=-7+dx,y=7+dy;
				if (r>=38 && r<=61) p.put(x,y,z,FRAME);
				if (r>=50 && r<=61) p.put(x,y,z,r%3==0 ? COPPER : BRACE);
				if (r<=5) p.put(x,y,z,IRON);
			}
		}
		p.box(-7,7,-9,-7,7,10,FRAME);
		p.put(-7,7,10,COPPER);
		for (int s : SIDES) {
			int x=-7+s*3;
			p.box(x-1,-3,10,x+1,1,10,MOSS);
			p.line(x,1,10,-7+s,6,10,FRAME);
			p.line(x,2,10,-7+s,7,10,BRACE);
			p.put(-7+s,7,10,IRON);
		}
		p.box(-9,6,10,-5,6,10,FRAME);
		p.put(-7,7,11,Blocks.CHISELED_TUFF);
	}

	private void grindstones() {
		if (!p.near(-17,-15,0,2)) return;
		// The smaller vertical gear meets a crown wheel below the upstairs grindstone.
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int r=i*i+j*j;
			if (r>10) continue;
			p.put(-7+i,7+j,-6,r>=7 ? FRAME : BRACE);
			p.put(-7+i,9,-10+j,r>=7 ? FRAME : TREAD);
			if (r<=5) {
				p.put(-7+i,12,-10+j,r==0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.POLISHED_TUFF);
				p.put(-7+i,13,-10+j,r==0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.POLISHED_ANDESITE_SLAB);
			}
		}
		p.box(-7,3,-10,-7,12,-10,FRAME);
		p.workstation(-7,14,-10,Blocks.GRINDSTONE);
		for (int x : new int[]{-14,-2}) {
			p.box(x,4,-13,x,4,-9,BRACE);
			p.workstation(x,4,-11,Blocks.CRAFTING_TABLE);
			p.put(x,5,-13,Blocks.LANTERN);
			p.box(x,12,-13,x,13,-9,Blocks.HAY_BLOCK);
		}
		p.box(-7,3,-9,-7,6,-9,BRACE);
		p.box(-16,4,-5,-14,6,-2,Blocks.HAY_BLOCK);
		p.workstation(-12,4,-4,Blocks.BARREL);
	}

	private void loft() {
		if (!p.near(2,-13,18,7)) return;
		for (int x : new int[]{4,16}) {
			p.box(x,4,-11,x,9,-11,FRAME);
			p.box(x,4,4,x,9,4,FRAME);
			p.box(x,10,-11,x,10,4,BRACE);
			p.put(x,9,-4,p.c.lamp);
			p.box(x,12,-10,x,14,-8,Blocks.HAY_BLOCK);
			p.workstation(x,12,-7,Blocks.BARREL);
		}
		p.box(6,4,-11,12,4,-11,TREAD);
		p.put(7,4,-11,Blocks.CRAFTING_TABLE);
		p.put(10,5,-11,Blocks.LANTERN);
		p.box(4,4,-1,6,4,2,Blocks.WOOL.white());
		p.box(4,5,-1,5,5,1,Blocks.WOOL.white());
		p.workstation(6,4,3,Blocks.BARREL);
		// Stair up to the granary with a full landing at both ends.
		p.box(13,4,-8,15,15,1,Blocks.AIR);
		p.box(13,11,-10,15,11,-8,TREAD);
		for (int i=1;i<=8;i++) {
			int z=1-i;
			p.box(13,2+i,z,15,2+i,z,BRACE);
			p.box(12,3+i,z,12,4+i,z,FRAME);
			for (int x=13;x<=15;x++) p.stair(x,3+i,z,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		p.box(11,12,-6,11,12,0,BRACE);
		p.box(6,12,0,7,12,4,TREAD);
		p.workstation(6,12,1,Blocks.LOOM);
		p.put(7,13,4,Blocks.LANTERN);
	}

	// The shelter occupies the west landing only, leaving a view of the wheel.
	// The road turns east over the tailrace to reach the flour store.
	private void packBridge() {
		for(int x:new int[]{-15,-11}) {
			for(int z:new int[]{14,17}) {
				p.box(x,-2,z,x,6,z,FRAME);
				p.put(x,2,z,COPPER);
				int dx=x==-11 ? -1 : 1;
				p.line(x,4,z,x+dx*2,6,z,BRACE);
			}
			p.box(x,6,14,x,6,17,BRACE);
			p.put(x,5,15,Blocks.IRON_CHAIN);
			p.hanging(x,4,15);
		}
		for(int z=13;z<=18;z++) {
			int h=7+Math.min(z-13,18-z);
			p.box(-16,h-1,z,-10,h-1,z,FRAME);
			for(int x=-16;x<=-10;x++) {
				if(z==15 || z==16) p.put(x,h,z,COPPER);
				else p.stair(x,h,z,Blocks.DARK_PRISMARINE_STAIRS,z<15 ? Direction.SOUTH : Direction.NORTH);
				if(z==18 && x< -12) p.put(x,h+1,z,x==-14 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.MOSS_BLOCK);
			}
		}
		p.box(-3,0,20,5,0,23,TREAD);
		p.box(2,0,18,5,0,19,TREAD);
		p.box(-3,0,20,1,0,20,BRACE);
		for(int x=-2;x<=0;x++) p.across(x,1,20,Blocks.SPRUCE_FENCE);
		for(int x:new int[]{-3,1}) {
			p.box(x,-3,20,x,2,20,FRAME);
			p.put(x,3,20,Blocks.LANTERN);
		}
	}
}
