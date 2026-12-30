package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SeaVault.BONE;
import static com.powers.realm.worldgen.SeaVault.COPPER;
import static com.powers.realm.worldgen.SeaVault.DARK;
import static com.powers.realm.worldgen.SeaVault.GOLD;
import static com.powers.realm.worldgen.SeaVault.GRATE;
import static com.powers.realm.worldgen.SeaVault.LIGHT;
import static com.powers.realm.worldgen.SeaVault.SEA;
import static com.powers.realm.worldgen.SeaVault.SEAL;
import static com.powers.realm.worldgen.SeaVault.SIDES;
import static com.powers.realm.worldgen.SeaVault.TIDE;
import static com.powers.realm.worldgen.SeaVault.WHITE;

/** Only the walks match. Each of the four keepers had a different duty. */
final class SeaOratory {
	private SeaOratory() {}

	private static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block PURPLE=Blocks.DYED_TERRACOTTA.purple();
	private static final Block CORD=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block ECRU=Blocks.POLISHED_CALCITE;
	private static final Block DARK_PLANK=Blocks.DARK_OAK_PLANKS;

	static void paint(KingdomLot corner,int turn) {
		var p=corner.at(29,29,0);
		if (!p.near(-9,-9,9,9)) return;
		// A pair of floor lamps at the end of the diagonal inlaid walk.
		for (int s:SIDES) {
			int x=-4+s*3,z=-4-s*3;
			p.put(x,27,z,Blocks.POLISHED_TUFF);
			p.put(x,28,z,SEAL);
			p.put(x,29,z,LIGHT);
			p.put(x,30,z,Blocks.DARK_PRISMARINE_SLAB);
		}
		switch (turn) {
			case 0 -> charts(p);
			case 1 -> bell(p);
			case 2 -> basin(p);
			default -> boat(p);
		}
	}

	// The cartographer kept a model of the central vault and its approaches
	// in a long table of glass. Each tiny arched walk uses a pair of steps.
	private static void charts(KingdomLot p) {
		mapRoom(p);
		p.box(-6,27,5,3,27,5,DARK);
		p.box(-6,28,5,3,31,5,Blocks.BOOKSHELF);
		p.box(-6,32,5,3,32,5,OAK);
		for (int x:new int[]{-6,-3,1,3}) {
			p.box(x,27,5,x,32,5,OAK);
			p.corbel(x,32,4,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.put(x,33,5,Blocks.DARK_OAK_SLAB);
		}
		p.box(-5,27,4,-4,27,4,Blocks.SPRUCE_PLANKS);
		p.put(-4,28,4,Blocks.POTTED_FERN);
		p.box(-2,29,5,0,30,5,Blocks.POLISHED_CALCITE);
		p.put(-1,29,5,SEAL);
		p.workstation(2,27,4,Blocks.CARTOGRAPHY_TABLE);
		p.put(0,32,4,OAK);
		p.hanging(0,31,4);
		p.box(-5,27,6,-3,30,6,Blocks.STONE_BRICKS);

		p.box(-3,27,-1,3,27,1,OAK);
		p.box(-1,27,-3,1,27,3,OAK);
		p.box(-1,27,-1,1,27,1,LIGHT);
		p.box(-1,28,-1,1,28,1,TIDE);
		p.put(0,29,0,Blocks.PRISMARINE_WALL);
		p.put(0,30,0,Blocks.PRISMARINE_BRICK_SLAB);
		for (int angle=0;angle<4;angle++) {
			var face=p.at(0,0,angle);
			face.put(0,28,2,Blocks.POLISHED_CALCITE_SLAB);
			face.put(0,28,3,Blocks.DARK_PRISMARINE_SLAB);
			face.put(1,27,3,SEAL);
			face.put(-1,27,3,SEAL);
		}
	}

	// A worn indigo rug fits round the four arms of the city model. A
	// reading desk returns along its west side, under the old library loft.
	private static void mapRoom(KingdomLot p) {
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int u=Math.abs(x),v=Math.abs(z),d=u+v;
			if (d>6) continue;
			Block dye=d==6 ? Blocks.WOOL.lightGray() : u==4 || v==4 ? Blocks.WOOL.cyan()
					: u==3 || v==3 ? Blocks.WOOL.gray() : Blocks.WOOL.blue();
			p.put(x,26,z,dye);
		}
		p.box(-6,27,0,-6,32,0,OAK);
		p.box(-6,27,1,-6,27,4,DARK_PLANK);
		p.box(-6,28,1,-6,31,4,Blocks.BOOKSHELF);
		p.box(-6,29,1,-6,29,4,CORD);
		p.box(-6,32,0,-6,32,4,OAK);
		p.box(-5,27,0,-5,27,3,Blocks.SPRUCE_PLANKS);
		p.at(-5,1,3).workstation(0,27,0,Blocks.LECTERN);
		p.put(-5,28,3,Blocks.FLOWER_POT);
		p.put(-5,28,0,Blocks.LANTERN);
		p.box(-5,32,0,-5,32,3,Blocks.DARK_OAK_SLAB);
		p.shutter(-6,31,1,Blocks.DARK_OAK_TRAPDOOR);
		p.box(-5,33,4,3,33,5,Blocks.SPRUCE_SLAB);
		p.box(-5,33,3,2,33,3,Blocks.DARK_OAK_SLAB);
		p.box(-5,32,3,2,32,3,CORD);
		p.box(-6,33,0,-6,33,4,Blocks.SPRUCE_SLAB);
		for (int x:new int[]{-5,2}) p.corbel(x,31,3,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		p.put(2,30,3,Blocks.IRON_CHAIN);
		p.hanging(2,29,3);
		p.box(4,27,3,4,30,4,Blocks.BOOKSHELF);
		p.box(4,27,5,4,31,5,OAK);
		p.box(4,31,3,4,31,4,OAK);
		p.box(4,32,3,4,32,4,Blocks.SPRUCE_SLAB);
		p.put(5,27,3,CORD);
		p.put(5,28,3,Blocks.LANTERN);
	}

	private static void bell(KingdomLot p) {
		for (int s:SIDES) {
			int x=5*s;
			p.box(x-1,27,1,x+1,27,3,Blocks.STONE_BRICKS);
			p.box(x,28,2,x,38,2,BONE);
			p.box(x,28,1,x,37,1,DARK);
			p.put(x,30,1,LIGHT);
			p.put(x,31,1,SEAL);
			p.corbel(x-s,36,2,Blocks.POLISHED_CALCITE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.box(x-1,37,1,x+1,38,3,SEA);
			p.box(2*s,34,2,2*s,36,2,Blocks.IRON_CHAIN);
		}
		p.box(-6,37,2,6,38,2,DARK);
		p.box(-4,38,1,4,38,1,COPPER);
		p.put(0,38,1,SEAL);
		p.box(-3,27,2,3,27,2,Blocks.POLISHED_TUFF);
		for (int x=-3;x<=3;x++) for (int y=-3;y<=3;y++) {
			int rr=x*x+y*y;
			if (rr<=11) p.put(x,32+y,2,rr<=1 ? GOLD : rr<=6 ? COPPER : DARK);
		}
		p.box(-1,27,-1,1,27,-1,SEA);
		p.put(0,27,-1,DARK);
		p.put(0,28,-1,Blocks.BELL);
		p.put(0,26,-3,SEAL);
		choir(p);
	}

	// Two short, inward-facing choir stalls leave the old brass strike
	// mark and the aisle free. The broken west row ends at a score stand.
	private static void choir(KingdomLot p) {
		for (int s:SIDES) {
			var q=p.at(5*s,-3,s<0 ? 3 : 1);
			int reach=s<0 ? 1 : 2;
			for (int i=-reach;i<=reach;i++) {
				q.put(i,26,0,DARK_PLANK);
				q.put(i,26,1,Blocks.WOOL.red());
				q.put(i,26,2,Blocks.DYED_TERRACOTTA.red());
				q.stair(i,27,0,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				q.put(i,27,-1,DARK_PLANK);
				q.put(i,28,-1,Blocks.DARK_OAK_SLAB);
			}
			for (int i:new int[]{-reach,reach}) {
				q.put(i,27,0,OAK);
				q.put(i,28,0,Blocks.DARK_OAK_SLAB);
				q.put(i,28,-1,SEAL);
				q.put(i,29,-1,Blocks.POLISHED_TUFF_SLAB);
			}
			// Short lengths of the copper sounding pipes project above the
			// tall wooden case beside the gong.
			for (int i=0;i<3;i++) {
				int x=(4+i)*s;
				p.box(x,27,4,x,30,4,OAK);
				p.at(x,4,2).shutter(0,28,1,Blocks.SPRUCE_TRAPDOOR);
				p.box(x,31,4,x,34-i,4,i==0 ? COPPER : SEA);
				p.put(x,33-i,4,SEAL);
				p.box(x,31,3,x,33-i,3,Blocks.POLISHED_CALCITE_WALL);
				p.put(x,34-i,3,Blocks.POLISHED_TUFF_SLAB);
			}
			p.put(s*7,27,2,Blocks.SPRUCE_PLANKS);
			p.put(s*7,28,2,Blocks.LANTERN);
		}
		p.at(-4,-1,2).workstation(0,27,0,Blocks.LECTERN);
		for (int z=-6;z<=-1;z++) {
			for (int s:SIDES) p.put(s,26,z,z==-3 ? SEAL : DARK);
			if (z!=-3) p.put(0,26,z,Blocks.DYED_TERRACOTTA.red());
		}
	}

	private static void basin(KingdomLot p) {
		for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
			int rr=x*x+z*z;
			if (rr>27) continue;
			if (rr>=20) p.put(x,26,z,DARK);
			if (rr<=12) p.put(x,26,z,rr==0 ? LIGHT : Blocks.POLISHED_CALCITE);
		}
		p.put(0,27,0,GRATE);
		p.put(0,28,0,Blocks.WATER_CAULDRON);
		for (int angle=0;angle<4;angle++) {
			var q=p.at(0,0,angle);
			q.stair(0,27,1,Blocks.POLISHED_CALCITE_STAIRS,Direction.NORTH);
			q.put(1,27,1,Blocks.POLISHED_CALCITE_SLAB);
			q.put(0,26,3,SEAL);
		}
		p.box(-5,27,6,1,28,6,Blocks.MOSSY_STONE_BRICKS);
		p.box(-5,29,6,-5,34,6,BONE);
		p.box(-3,29,6,-3,30,6,BONE);
		p.box(-1,29,6,-1,31,6,BONE);
		p.put(-5,35,6,SEA);
		p.put(-5,36,6,Blocks.PRISMARINE_BRICK_SLAB);
		p.put(-3,31,6,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.box(-1,32,6,0,32,6,Blocks.PRISMARINE);
		p.put(-1,33,6,LIGHT);
		p.put(-1,34,6,Blocks.OAK_LEAVES);
		p.box(-7,27,4,-6,28,5,Blocks.MOSSY_COBBLESTONE);
		p.box(-6,29,5,-5,29,5,Blocks.AZALEA_LEAVES);
		p.put(-3,27,4,Blocks.DEAD_HORN_CORAL_BLOCK);
		p.box(2,27,3,4,27,3,BONE);
		p.put(4,27,4,Blocks.MOSSY_STONE_BRICK_STAIRS);
		baptistery(p);
	}

	private static void baptistery(KingdomLot p) {
		// Only half the window remains in its socket. One narrow lancet
		// still has its ochre sun, caught above the dark green water.
		p.box(-3,31,6,-3,34,6,BONE);
		p.box(-5,34,6,-3,34,6,SEA);
		p.put(-4,35,6,WHITE);
		p.put(-4,36,6,Blocks.POLISHED_CALCITE_SLAB);
		p.put(-3,35,6,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.across(-4,29,6,Blocks.STAINED_GLASS_PANE.cyan());
		p.across(-4,30,6,Blocks.STAINED_GLASS_PANE.lightBlue());
		p.across(-4,31,6,Blocks.STAINED_GLASS_PANE.yellow());
		p.across(-4,32,6,Blocks.STAINED_GLASS_PANE.lightBlue());
		p.across(-4,33,6,Blocks.STAINED_GLASS_PANE.cyan());
		p.across(-2,29,6,Blocks.STAINED_GLASS_PANE.blue());
		p.across(-2,30,6,Blocks.STAINED_GLASS_PANE.cyan());
		p.box(-5,28,5,-1,28,5,Blocks.MOSSY_STONE_BRICK_SLAB);
		p.box(-5,27,5,-1,27,5,Blocks.MOSSY_STONE_BRICKS);
		p.put(-5,28,5,Blocks.MOSSY_STONE_BRICKS);
		p.put(-5,29,5,Blocks.OAK_LEAVES);
		p.put(-2,28,5,Blocks.MOSS_BLOCK);
		p.put(-2,29,5,Blocks.POTTED_FERN);
		p.box(-2,27,4,1,27,4,Blocks.POLISHED_CALCITE_SLAB);
		// A stone linen bench around the return with a folded towel
		// beside a narrow drain.
		p.box(6,27,-4,6,27,1,DARK);
		p.box(6,28,-2,6,28,0,Blocks.POLISHED_CALCITE_SLAB);
		p.put(6,28,-3,Blocks.WOOL.white());
		p.put(6,29,-3,Blocks.CARPET.lightBlue());
		p.put(6,28,-4,Blocks.LANTERN);
		p.box(7,27,-4,7,28,1,Blocks.MOSSY_STONE_BRICKS);
		p.box(7,29,-4,7,29,1,Blocks.PRISMARINE_SLAB);
		p.put(6,28,1,Blocks.POTTED_AZURE_BLUET);
		p.box(5,26,-2,5,26,1,GRATE);
		p.box(5,25,-2,5,25,1,DARK);
		p.put(5,25,0,LIGHT);
	}

	// A votive fishing boat on two slips, with a patch in its sail and a
	// little green running light. The broken stern lies below the gallery.
	private static void boat(KingdomLot p) {
		for (int s:SIDES) {
			p.box(3*s,27,-2,3*s,27,2,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(-4,28,s,4,28,s,OAK);
			p.box(-4,29,s,4,29,s,Blocks.SPRUCE_SLAB);
			p.stair(s*4,29,s,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.box(s*5,29,-1,s*5,29,1,OAK);
			p.put(s*5,28,0,OAK);
			p.put(s*6,29,0,Blocks.SPRUCE_PLANKS);
			p.put(s*6,30,0,Blocks.DARK_OAK_SLAB);
		}
		p.box(-4,28,0,4,28,0,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(-5,30,0,Blocks.LANTERN);
		p.put(5,30,0,Blocks.COPPER_LANTERN.waxed().weathered());
		p.box(1,29,0,1,37,0,Blocks.SPRUCE_LOG);
		p.box(-3,36,0,4,36,0,OAK);
		p.put(1,38,0,SEAL);
		for (int x=-3;x<=4;x++) {
			int base=x==-3 || x==4 ? 33 : x<-1 || x==3 ? 32 : 31;
			for (int y=base;y<36;y++) {
				Block cloth=y==base ? PURPLE : x==-2 && y==34 ? Blocks.WOOL.lightGray() : Blocks.WOOL.white();
				p.put(x,y,1,cloth);
			}
			p.put(x,36,1,Blocks.SPRUCE_SLAB);
		}
		p.box(-4,27,3,-3,27,3,Blocks.BARREL);
		p.put(-4,28,3,Blocks.DEAD_BRAIN_CORAL_BLOCK);
		p.put(-3,28,3,Blocks.LANTERN);
		sailLoft(p);
	}

	private static void sailLoft(KingdomLot p) {
		// Two sets of trestles straddle a glazed channel. The light under
		// the model is at floor level, leaving the sail in silhouette.
		for (int x=-6;x<=6;x++) {
			int radius=Math.abs(x)>4 ? 1 : 2;
			p.box(x,26,-radius,x,26,radius,Blocks.SPRUCE_PLANKS);
			p.box(x,26,-radius+1,x,26,radius-1,TIDE);
			p.put(x,25,0,Math.abs(x)==4 ? LIGHT : DARK);
			for (int s:SIDES) {
				p.put(x,26,s*radius,x%3==0 ? SEAL : CORD);
				if (Math.abs(x)==3 && (s<0 || x>0)) p.put(x,27,3*s,Blocks.DARK_OAK_SLAB);
			}
		}
		p.stair(5,27,-3,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		p.put(5,27,-2,OAK);
		p.stair(5,28,-2,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		// The sailmaker works behind the stern, with a spare spar and
		// purple and white fabric under a low weathered canopy.
		p.box(-7,27,6,-1,27,6,OAK);
		p.box(-7,28,6,-1,29,6,Blocks.SPRUCE_PLANKS);
		for (int x:new int[]{-7,-1}) {
			p.box(x,27,5,x,31,5,OAK);
			p.box(x,30,6,x,31,6,OAK);
			p.corbel(x,30,4,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
		}
		p.box(-6,27,5,-2,27,5,CORD);
		p.at(-5,5,2).workstation(0,27,0,Blocks.LOOM);
		p.put(-4,28,5,Blocks.WOOL.white());
		p.put(-4,29,5,Blocks.CARPET.purple());
		p.put(-3,28,5,Blocks.CARPET.white());
		p.put(-2,28,5,Blocks.FLOWER_POT);
		p.box(-6,31,5,-2,31,6,Blocks.SPRUCE_PLANKS);
		p.box(-7,31,4,-1,31,4,Blocks.DARK_OAK_SLAB);
		p.box(-7,32,6,-1,32,6,Blocks.DARK_OAK_SLAB);
		p.hanging(-6,30,5);
	}
}
