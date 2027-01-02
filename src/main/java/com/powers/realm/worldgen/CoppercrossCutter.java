package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** The dyers' coaster. Local north is the bowsprit, east the boarding plank. */
final class CoppercrossCutter {
	private static final Block PITCH = Blocks.DARK_OAK_WOOD;
	private static final Block RIB = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block SPAR = Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block DECK = Blocks.SPRUCE_PLANKS;
	private static final Block CANVAS = Blocks.WOOL.white();
	private static final Block HEM = Blocks.PALE_OAK_PLANKS;
	private static final Block SAFFRON = Blocks.WOOL.orange();
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block VERDIGRIS = Blocks.CUT_COPPER.waxed().weathered();
	private static final int[] SIDES = {-1, 1};

	// Half breadth from the stem at -14 to the flat stern at +13.
	private static final int[] BEAM = {0,1,2,2,3,3,4,4,5,5,5,5,5,5, 5,5,5,5,5,5,5,4,4,4,4,4,3,3};

	private CoppercrossCutter() {}

	static void paint(KingdomCanvas c) {
		if (c.near(6,-11,22,2)) landing(c);
		if (!c.near(-6,-17,8,15)) return;
		hull(c);
		if (c.near(-4,-8,4,12)) hold(c);
		if (c.near(-5,-17,5,-8)) beak(c);
		if (c.near(-5,7,5,15)) stern(c);
		if (c.near(-5,-8,8,9)) cargo(c);
		if (c.near(-5,-17,5,13)) rig(c);
	}

	private static void hull(KingdomCanvas c) {
		for (int z=-14; z<=13; z++) {
			int w=BEAM[z+14];
			if (!c.near(-w-1,z,w+1,z)) continue;
			int floor=z<=-10 || z>=7 ? 2 : 1;
			int chine=Math.max(0,w-1);
			int sole=Math.max(0,w-3);
			if (w>=3) c.put(0,-5,z,PITCH);
			if (w>=2) c.box(-sole,-4,z,sole,-4,z,RIB);
			if (w>=1) c.box(-sole-1,-3,z,sole+1,-3,z,Blocks.DARK_OAK_PLANKS);
			c.box(-chine,-2,z,chine,-2,z,z==-6 || z==0 || z==7 ? RIB : DECK);
			c.box(-chine,-1,z,chine,-1,z,PITCH);
			c.box(-w,0,z,w,floor-1,z,SPAR);
			// Cut air only inside the watertight belt. Keep the stem and transom solid.
			if (z>=-8 && z<=8) c.box(1-chine,-1,z,chine-1,floor-1,z,Blocks.AIR);
			if (z>=9 && z<=12) c.box(1-w,0,z,w-1,1,z,Blocks.AIR);
			c.box(-w,floor,z,w,floor,z,DECK);
			if (w==0) continue;
			boolean frame = z==-10 || z==-7 || z==-3 || z==1 || z==6 || z==8 || z==12;
			for (int sign : SIDES) {
				int side=sign*w;
				Direction in=sign<0 ? Direction.EAST : Direction.WEST;
				c.put(side,0,z,frame ? RIB : Blocks.DARK_OAK_PLANKS);
				c.put(side,floor,z,frame ? PITCH : SPAR);
				if (frame) {
					c.box(side+sign,0,z,side+sign,floor,z,RIB);
					c.put(side+sign,floor+1,z,Blocks.SPRUCE_SLAB);
				} else {
					c.state(side+sign,floor,z,Blocks.DARK_OAK_STAIRS.defaultBlockState()
							.setValue(StairBlock.FACING,in).setValue(StairBlock.HALF,Half.TOP));
				}
				if (sign==1 && z>=3 && z<=5) continue;
				c.put(side,floor+1,z,frame ? RIB : Blocks.SPRUCE_SLAB);
			}
		}
	}

	private static void hold(KingdomCanvas c) {
		// The companionway faces aft. Two full blocks of headroom continue from the
		// bottom tread, around the mast step and over the rise into the chart room.
		c.box(-2,0,1,-1,1,4,Blocks.AIR);
		for (int x=-2;x<=-1;x++) for (int i=0;i<3;i++)
			c.stair(x,1-i,1+i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		for (int x : new int[]{-3,0}) c.box(x,2,1,x,2,4,Blocks.DARK_OAK_SLAB);
		c.box(-2,2,5,-1,2,5,Blocks.DARK_OAK_SLAB);
		c.box(0,-1,-2,0,1,-2,RIB);
		for (int s : SIDES) {
			for (int z : new int[]{-5,0,5}) {
				c.put(4*s,0,z,Blocks.OCHRE_FROGLIGHT);
				c.put(5*s,0,z,Blocks.STAINED_GLASS.yellow());
			}
			c.box(3*s,-1,-3,3*s,0,-3,RIB);
			c.box(2*s,-1,-6,2*s,-1,-4,Blocks.HAY_BLOCK);
			c.put(2*s,0,-5,Blocks.HAY_BLOCK);
			c.box(s,-1,8,s,1,8,RIB);
			c.box(2*s,-1,8,3*s,1,8,DECK);
			c.box(2*s,-1,7,2*s,1,7,RIB);
			c.box(3*s,1,9,3*s,1,10,Blocks.STAINED_GLASS.yellow());
			c.box(4*s,1,9,4*s,1,10,Blocks.STAINED_GLASS.yellow());
		}
		c.stair(0,-1,8,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.box(2,-1,1,3,-1,4,DECK);
		for (int z=1;z<=4;z++) barrel(c,2,0,z,Direction.WEST);
		barrel(c,-3,-1,5,Direction.EAST);
		barrel(c,-3,0,5,Direction.EAST);
		c.put(0,0,-7,Blocks.OCHRE_FROGLIGHT);
		c.box(0,0,9,0,0,11,Blocks.CARPET.orange());
		c.put(-2,0,11,Blocks.CARTOGRAPHY_TABLE);
		c.put(-2,1,11,Blocks.LANTERN);
		c.stair(-2,0,10,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		c.put(2,0,11,Blocks.BOOKSHELF);
		c.put(2,1,11,Blocks.POTTED_ORANGE_TULIP);
		barrel(c,2,0,10,Direction.WEST);
	}

	private static void beak(KingdomCanvas c) {
		c.box(0,-1,-14,0,3,-14,PITCH);
		c.box(0,3,-15,0,3,-12,SPAR);
		c.box(0,4,-17,0,4,-15,RIB);
		c.put(0,4,-14,BRASS);
		c.put(0,4,-17,VERDIGRIS);
		c.stair(0,2,-15,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		for (int s : SIDES) {
			c.stair(s,2,-9,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			c.box(2*s,3,-11,2*s,3,-10,PITCH);
			c.put(2*s,4,-11,Blocks.LANTERN);
			c.put(s,3,-13,BRASS);
			c.stair(s,3,-12,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		}
		// Windlass and the anchor cable going over the port cheek.
		c.put(0,3,-10,RIB);
		c.put(0,4,-10,Blocks.SPRUCE_SLAB);
		c.put(-4,2,-10,VERDIGRIS);
		c.box(-4,0,-10,-4,1,-10,Blocks.IRON_CHAIN);
		c.put(-4,-1,-10,Blocks.POLISHED_DEEPSLATE);
	}

	private static void stern(KingdomCanvas c) {
		c.box(-3,0,13,3,0,13,RIB);
		c.box(-2,1,13,2,1,13,Blocks.STAINED_GLASS.orange());
		c.box(-2,2,13,2,2,13,SPAR);
		c.box(-2,3,13,2,3,13,Blocks.DARK_OAK_SLAB);
		c.box(0,-4,14,0,2,14,PITCH);
		c.box(0,-3,15,0,-1,15,SPAR);
		c.put(0,1,14,BRASS);
		for (int s : SIDES) {
			c.box(3*s,1,13,3*s,3,13,RIB);
			c.put(3*s,4,13,Blocks.LANTERN);
			c.put(s,1,13,SPAR);
			c.put(s,2,14,VERDIGRIS);
			c.put(2*s,2,14,Blocks.DARK_OAK_SLAB);
			c.stair(3*s,3,11,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			c.stair(3*s,3,12,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
		}
		for (int x=-1;x<=1;x++) c.stair(x,2,7,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		// The rim of the wheel stands clear of the grating. Stand at z=11 looking north.
		c.box(0,3,10,0,5,10,SPAR);
		c.box(-1,4,10,1,4,10,SPAR);
		for (int s : SIDES) {
			c.stair(s,3,10,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			c.put(s,5,10,Blocks.DARK_OAK_SLAB);
		}
		c.put(0,4,10,BRASS);
		c.state(0,4,11,Blocks.DARK_OAK_BUTTON.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
	}

	private static void cargo(KingdomCanvas c) {
		// A wide trestle between the quay and the starboard gap.
		for (int z=3;z<=5;z++) {
			c.box(5,1,z,7,1,z,DECK);
			c.stair(8,1,z,Blocks.SPRUCE_STAIRS,Direction.WEST);
		}
		for (int z : new int[]{3,5}) {
			c.box(6,0,z,8,0,z,RIB);
			c.put(7,2,z,Blocks.DARK_OAK_FENCE);
			c.put(7,3,z,Blocks.LANTERN);
		}
		for (int z : new int[]{-8,9}) {
			c.put(4,2,z,PITCH);
			c.put(5,1,z,RIB);
			for (int x=6;x<=8;x++) c.state(x,1,z,Blocks.IRON_CHAIN.defaultBlockState()
					.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		}
		for (int z=-7;z<=-5;z++) barrel(c,-3,2,z,Direction.EAST);
		barrel(c,-3,3,-6,Direction.EAST);
		barrel(c,-2,2,-5,Direction.SOUTH);
		c.box(2,2,-6,3,2,-4,Blocks.HAY_BLOCK);
		c.box(3,3,-6,3,3,-5,Blocks.HAY_BLOCK);
		c.put(2,3,-6,Blocks.CARPET.orange());
		c.put(2,3,-5,Blocks.CARPET.yellow());
		c.box(-4,2,4,-3,2,5,Blocks.STRIPPED_OAK_WOOD);
		c.put(-4,3,4,Blocks.HONEYCOMB_BLOCK);
		c.put(-3,3,4,Blocks.SPRUCE_TRAPDOOR);
		barrel(c,3,2,1,Direction.WEST);
		c.put(3,3,1,Blocks.LANTERN);
	}

	// The pier itself is stamped later at x=9..12. Leave two clear lanes
	// beneath the suspended load, even when the auction is crowded.
	private static void landing(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		p.box(13,0,-10,21,0,1,DECK);
		for(int z:new int[]{-10,-5,1}) {
			p.box(13,-1,z,21,-1,z,PITCH);
			p.box(13,0,z,21,0,z,SPAR);
			for(int x:new int[]{14,21}) {
				p.box(x,-10,z,x,1,z,PITCH);
				p.put(x,2,z,BRASS);
				p.put(x,3,z,Blocks.SPRUCE_SLAB);
			}
		}
		for(int x=15;x<=20;x++) {
			p.across(x,1,-10,Blocks.DARK_OAK_FENCE);
			p.across(x,1,1,Blocks.DARK_OAK_FENCE);
		}
		var rail=p.at(21,0,1);
		for(int z=-9;z<=0;z++) if(z!=-5) rail.across(z,1,0,Blocks.DARK_OAK_FENCE);
		// A second load has already been sorted by colour at the end of the pier.
		p.box(17,1,-9,19,1,-7,Blocks.STRIPPED_OAK_WOOD);
		p.box(17,2,-9,19,2,-8,SAFFRON);
		p.box(18,2,-9,18,2,-8,CANVAS);
		p.box(17,3,-9,18,3,-8,Blocks.SPRUCE_TRAPDOOR);
		barrel(c,19,2,-7,Direction.SOUTH);
		barrel(c,16,1,-9,Direction.WEST);
		barrel(c,16,2,-9,Direction.WEST);
		p.put(16,3,-9,Blocks.LANTERN);
		p.box(13,1,-9,14,1,-8,Blocks.HAY_BLOCK);
		p.put(13,2,-9,Blocks.HAY_BLOCK);
		p.workstation(15,1,-9,Blocks.CRAFTING_TABLE);
		tally(p);
		derrick(c,p);
	}

	private static void tally(KingdomLot p) {
		// Clerk's canopy. The west side opens towards the sling and the east
		// wall keeps the dye samples above the spray.
		for(int z:new int[]{-4,0}) {
			p.box(17,1,z,17,4,z,SPAR);
			p.box(20,1,z,20,5,z,RIB);
			p.box(16,4,z,20,4,z,PITCH);
			p.corbel(18,3,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			p.corbel(19,3,z,Blocks.DARK_OAK_STAIRS,Direction.EAST);
			p.put(16,4,z,VERDIGRIS);
		}
		for(int z=-5;z<=1;z++) {
			Block cloth=z%2==0 ? CANVAS : SAFFRON;
			p.box(16,5,z,18,5,z,cloth);
			p.box(18,6,z,21,6,z,cloth);
			p.put(21,5,z,SPAR);
			if(z%2!=0) p.put(16,4,z,cloth);
		}
		p.box(20,1,-3,20,4,-1,Blocks.DARK_OAK_PLANKS);
		p.box(20,5,-3,20,5,-1,SPAR);
		p.box(20,3,-3,20,3,-1,Blocks.BOOKSHELF);
		p.box(19,1,-3,19,1,-1,DECK);
		p.workstation(19,1,-2,Blocks.CARTOGRAPHY_TABLE);
		p.put(19,2,-3,Blocks.LANTERN);
		p.put(19,2,-1,Blocks.POTTED_ORANGE_TULIP);
		p.stair(18,1,-2,Blocks.SPRUCE_STAIRS,Direction.WEST);
		p.put(17,1,0,VERDIGRIS);
		p.hanging(16,3,0);
	}

	private static void derrick(KingdomCanvas c,KingdomLot p) {
		// The signal lamp is the backing block for the stevedore's switch.
		p.box(14,1,-5,14,12,-5,RIB);
		p.put(14,2,-5,Blocks.REDSTONE_LAMP);
		c.state(14,2,-4,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		for(int z:new int[]{-6,-4}) {
			p.put(14,1,z,PITCH);
			p.put(14,4,z,BRASS);
			p.box(14,9,z,14,11,z,SPAR);
			p.put(14,10,z,VERDIGRIS);
			p.put(8,10,z,BRASS);
		}
		p.box(13,1,-5,13,3,-5,PITCH);
		p.box(15,1,-5,15,3,-5,PITCH);
		p.workstation(15,4,-5,Blocks.GRINDSTONE);
		p.box(7,10,-5,18,10,-5,SPAR);
		p.box(17,8,-5,18,9,-5,Blocks.POLISHED_DEEPSLATE);
		p.box(17,10,-5,18,10,-5,PITCH);
		p.box(13,6,-5,13,7,-5,RIB);
		p.box(12,7,-5,12,8,-5,RIB);
		p.box(11,8,-5,11,9,-5,RIB);
		p.put(10,9,-5,RIB);
		p.put(14,12,-5,BRASS);
		p.put(14,13,-5,Blocks.LANTERN);
		for(int x=8;x<=14;x++) c.state(x,11,-5,Blocks.IRON_CHAIN.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		p.put(14,11,-5,VERDIGRIS);
		p.box(8,9,-5,8,11,-5,PITCH);
		p.box(8,7,-5,8,8,-5,Blocks.IRON_CHAIN);
		// Orange cloth is lashed to a pallet above the gap between ship and pier.
		p.box(7,3,-6,9,3,-4,DECK);
		p.box(7,4,-6,9,4,-4,SAFFRON);
		p.box(7,5,-6,9,5,-4,CANVAS);
		p.box(7,6,-5,9,6,-5,RIB);
		p.box(8,6,-6,8,6,-4,RIB);
		for(int s:SIDES) {
			p.box(8+s,3,-5,8+s,5,-5,SPAR);
			p.box(8,3,-5+s,8,5,-5+s,SPAR);
		}
		p.put(8,6,-5,VERDIGRIS);
	}

	private static void barrel(KingdomCanvas c,int x,int y,int z,Direction face) {
		c.state(x,y,z,Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING,face));
	}

	private static void rig(KingdomCanvas c) {
		// One high mast, two shrouds and a forestay. Put the stays down first so
		// the canvas never acquires black specks where it passes over a line.
		stay(c,0,5,-17,22);
		for (int s : SIDES) stay(c,5*s,3,-2,16);
		c.box(0,2,-2,0,25,-2,SPAR);
		for (int y : new int[]{2,5,8,16,21}) c.put(0,y,-2,RIB);
		for (int s : SIDES) {
			c.stair(s,2,-2,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			c.put(5*s,2,-2,RIB);
			c.put(5*s,3,-2,BRASS);
			c.put(s,16,-2,Blocks.SPRUCE_SLAB);
		}
		c.box(0,7,-1,0,7,0,RIB);
		c.box(0,8,-1,0,8,12,SPAR);
		c.put(0,8,-1,BRASS);
		c.put(0,8,11,RIB);
		c.put(0,3,12,RIB);
		c.box(0,4,12,0,7,12,Blocks.IRON_CHAIN);
		c.put(0,8,12,VERDIGRIS);
		c.put(0,17,-2,BRASS);
		c.put(0,24,-2,BRASS);
		c.put(0,25,-2,Blocks.LANTERN);
		if (c.near(-3,-1,1,11)) mainsail(c);
		if (c.near(0,-15,2,-5)) jib(c);
		// Forked pilot pennant with one white stitch at the hoist.
		c.box(0,23,-1,0,24,1,SAFFRON);
		c.put(0,23,0,CANVAS);
		c.box(-1,23,1,-1,24,3,SAFFRON);
		c.box(-1,24,4,-1,24,5,SAFFRON);
		c.put(-1,22,3,SAFFRON);
		c.put(-1,22,4,SAFFRON);
	}

	// Shallow rising gaff. The sewn-in mark is a four-point compass in the dyers' colours.
	private static final int[] HEAD = {17,17,18,18,18,19,19,19,20,20,21,21};
	private static final int[] BELLY = {0,1,1,2,2,3,3,3,2,2,1,0};
	private static final String[] MARK = {"..o..", "..y..", "oyoyo", "..y..", "..o.."};

	private static void mainsail(KingdomCanvas c) {
		for (int i=0;i<HEAD.length;i++) {
			int z=i-1, head=HEAD[i];
			boolean tied=i==1 || i==5 || i==9;
			c.put(0,head,z,SPAR);
			if (i>0 && head>HEAD[i-1]) c.put(0,head-1,z,RIB);
			int last=0;
			// Three little bundles of cloth are gathered along the boom between the reef bands.
			c.put(0,9,z,tied ? Blocks.STRIPPED_OAK_WOOD : CANVAS);
			if (tied) c.put(0,8,z,RIB);
			else if (i>1) c.put(-1,9,z,Blocks.PALE_OAK_SLAB);
			for (int y=10;y<head;y++) {
				int depth=Math.min(BELLY[i],Math.min(y-9,head-y));
				Block cloth = i==0 || i==11 || y==head-1 ? HEM : CANVAS;
				if (y>=12 && y<=16 && z>=3 && z<=7) {
					char stitch=MARK[16-y].charAt(z-3);
					if (stitch=='o') cloth=SAFFRON;
					if (stitch=='y') cloth=Blocks.WOOL.yellow();
				}
				// A return at each fold keeps the two sides of the sail joined in profile.
				c.box(-last,y,z,-depth,y,z,cloth);
				last=depth;
			}
		}
		c.put(0,21,11,RIB);
		c.put(0,21,10,BRASS);
		// A short peak halyard runs above the pitched edge.
		for (int z=-1;z<=10;z++) c.state(0,22,z,Blocks.IRON_CHAIN.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
		c.put(0,22,10,RIB);
	}

	// Triangular headsail with the clew pulled up. The cut foot leaves daylight above the foredeck.
	private static final int[] FOOT = {6,6,7,7,8,8,9,10,11,13,15};
	private static final int[] LUFF = {7,8,9,10,11,12,14,15,16,17,18};

	private static void jib(KingdomCanvas c) {
		for (int i=0;i<FOOT.length;i++) {
			int z=i-15;
			for (int y=FOOT[i];y<=LUFF[i];y++) {
				boolean drawing=i>=3 && i<=8 && y>FOOT[i] && y<LUFF[i];
				c.put(drawing ? 2 : 1,y,z,y==FOOT[i] ? HEM : CANVAS);
				if (drawing && (y==FOOT[i]+1 || y==LUFF[i]-1 || i==3 || i==8)) c.put(1,y,z,CANVAS);
			}
		}
		c.put(1,6,-15,SAFFRON);
		c.put(1,6,-16,SPAR);
		c.put(1,5,-16,SPAR);
		c.put(1,5,-17,RIB);
	}

	// A vertical run with a connected pair at each change of column. Independent of chunk order.
	private static void stay(KingdomCanvas c,int x,int y,int z,int top) {
		int lastX=x, lastZ=z;
		for (int h=y;h<=top;h++) {
			double t=(double)(h-y)/(top-y);
			int nextX=(int)Math.round(x*(1-t)), nextZ=z+(int)Math.round((-2-z)*t);
			if (lastX==nextX && lastZ==nextZ) c.put(nextX,h,nextZ,Blocks.IRON_BARS);
			else {
				var bar=Blocks.IRON_BARS.defaultBlockState();
				var facing=nextZ>lastZ ? BlockStateProperties.SOUTH
						: nextX>lastX ? BlockStateProperties.EAST : BlockStateProperties.WEST;
				var back=nextZ>lastZ ? BlockStateProperties.NORTH
						: nextX>lastX ? BlockStateProperties.WEST : BlockStateProperties.EAST;
				c.state(lastX,h,lastZ,bar.setValue(facing,true));
				c.state(nextX,h,nextZ,bar.setValue(back,true));
			}
			lastX=nextX;
			lastZ=nextZ;
		}
	}
}
