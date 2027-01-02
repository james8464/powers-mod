package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Lift reception, heat exchangers and the inner face of the reactor lock. */
final class FurnaceLock {
	private static final Block IRON=Blocks.IRON_BLOCK, WHITE=Blocks.SMOOTH_QUARTZ;
	private static final Block RIB=Blocks.POLISHED_BLACKSTONE, SKIN=Blocks.CONCRETE.gray();
	private static final Block BOLT=Blocks.CHISELED_POLISHED_BLACKSTONE, WALL=Blocks.POLISHED_BLACKSTONE_BRICKS;
	private static final Block FIN=Blocks.POLISHED_DEEPSLATE, GLASS=Blocks.STAINED_GLASS.red();
	private static final Block COLLAR=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block BRONZE=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block PATINA=Blocks.CUT_COPPER.waxed().weathered();
	private static final int[] SIDES={-1,1};

	private FurnaceLock() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-10,-74,10,-40)) return;
		// All three rooms share the same outer pressure vessel. Close the seams
		// at the two necks even when the approach comes from a different chunk.
		c.box(-10,-5,-74,10,-5,-40,Blocks.DEEPSLATE_TILES);
		c.box(-10,27,-74,10,27,-40,Blocks.DEEPSLATE_TILES);
		for (int s:SIDES) c.box(s*10,-4,-74,s*10,26,-40,WALL);
		c.box(-9,-4,-40,9,26,-40,WALL);
		c.box(-9,-4,-74,9,26,-74,WALL);
		c.box(-9,-4,-73,9,26,-41,Blocks.AIR);
		reception(c);
		exchanger(c);
		bridge(c);
		door(c,-48);
		door(c,-71);
		// Recessed inner reveal, with a white surround visible against the dark pit.
		for (int z=-74;z<=-72;z++) {
			c.box(-5,12,z,5,22,z,z==-73?FIN:RIB);
			c.box(-2,14,z,2,18,z,z==-73?Blocks.SEA_LANTERN:IRON);
			c.box(-1,15,z,1,17,z,Blocks.AIR);
			c.box(-1,14,z,1,14,z,IRON);
		}
	}

	private static void reception(KingdomCanvas c) {
		c.box(-7,13,-47,7,14,-40,IRON);
		c.box(-7,21,-47,7,21,-40,WHITE);
		c.box(-1,15,-40,1,18,-40,Blocks.AIR);
		c.box(-1,19,-40,1,19,-40,IRON);
		c.box(0,14,-47,0,14,-40,WHITE);
		for (int s:SIDES) {
			c.box(s*2,15,-40,s*2,18,-40,IRON);
			c.box(s*7,15,-47,s*7,20,-40,WHITE);
			c.box(s*6,15,-47,s*6,15,-40,FIN);
			c.box(s*6,20,-47,s*6,20,-40,IRON);
			c.box(s*4,14,-47,s*4,14,-40,GRATE);
			for (int z=-47;z<=-41;z+=3) {
				c.box(s*6,15,z,s*6,20,z,Blocks.QUARTZ_PILLAR);
				c.put(s*6,16,z,Blocks.CHISELED_QUARTZ_BLOCK);
				c.box(s*4,20,z,s*5,20,z,IRON);
				c.put(s*3,20,z,COLLAR);
			}
			c.box(s*2,21,-46,s*2,21,-42,Blocks.SEA_LANTERN);
			c.box(s*2,20,-46,s*2,20,-42,Blocks.IRON_TRAPDOOR);
			c.box(s*5,15,-46,s*5,15,-42,RIB);
		}
		// The left bench sorts keys. The right wall exposes the scanner's
		// isolated return circuit through red glass.
		c.put(-5,15,-46,Blocks.CARTOGRAPHY_TABLE);
		c.put(-5,16,-45,Blocks.LANTERN);
		c.put(-5,15,-43,Blocks.SMITHING_TABLE);
		c.put(-5,16,-42,Blocks.POTTED_POPPY);
		c.box(-6,17,-46,-6,18,-45,Blocks.BOOKSHELF);
		for (int z=-43;z<=-42;z++) for (int y=17;y<=18;y++)
			c.state(-6,y,z,Blocks.CHISELED_BOOKSHELF.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		c.stair(-3,15,-43,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.EAST);
		c.stair(-3,15,-45,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.EAST);
		for (int z:new int[]{-46,-45,-43,-42}) {
			c.put(6,16,z,GRATE);
			c.put(6,17,z,GLASS);
			c.put(7,17,z,z==-42?Blocks.SEA_LANTERN:Blocks.OCHRE_FROGLIGHT);
			c.put(6,18,z,COLLAR);
		}
		c.put(5,16,-44,Blocks.LODESTONE);
		c.put(5,16,-45,Blocks.REPEATER);
		c.put(5,16,-43,Blocks.COMPARATOR);
	}

	private static void door(KingdomCanvas c,int z) {
		c.box(-9,-4,z,9,26,z,WALL);
		c.box(-5,14,z,5,21,z,RIB);
		c.box(-4,15,z,4,20,z,SKIN);
		c.box(-2,14,z,2,18,z,RIB);
		c.box(-1,15,z,1,17,z,Blocks.AIR);
		c.box(-1,14,z,1,14,z,IRON);
		c.box(-3,20,z,3,20,z,Blocks.REDSTONE_BLOCK);
		c.put(0,19,z,BOLT);
		for (int s:SIDES) {
			c.put(s*3,16,z,COLLAR);
			c.put(s*3,17,z,z==-48?Blocks.REDSTONE_LAMP:Blocks.OCHRE_FROGLIGHT);
			c.put(s*3,18,z,GRATE);
			c.box(s*5,13,z+1,s*5,19,z+1,FIN);
			c.put(s*5,19,z+1,BOLT);
			c.box(s*4,20,z+1,s*5,20,z+1,RIB);
			c.box(s*2,21,z+1,s*4,21,z+1,RIB);
			c.box(s*3,14,z+1,s*4,14,z+1,IRON);
		}
		c.box(-2,22,z+1,2,22,z+1,WALL);
	}

	private static void exchanger(KingdomCanvas c) {
		// Glass over the glowing channels keeps the sump walkable. A dead
		// return below the south platform lets a fallen operator climb out.
		for (int z=-70;z<=-49;z++) {
			if (!c.near(-9,z,9,z)) continue;
			for (int x=-9;x<=9;x++) {
				int meander=RealmLandscape.hash(x,z);
				int channel=Math.abs(x)-((z+70)/4%2);
				boolean hot=channel>=3 && channel<=6;
				c.put(x,-4,z,hot?Blocks.SHROOMLIGHT:Blocks.SMOOTH_BASALT);
				c.put(x,-3,z,hot?(meander%5==0?GLASS:Blocks.STAINED_GLASS.orange())
						:meander%4==0?Blocks.BLACKSTONE:Blocks.SMOOTH_BASALT);
			}
		}
		for (int s:SIDES) {
			c.box(s*9,-2,-70,s*9,8,-49,Blocks.POLISHED_BASALT);
			c.box(s*9,11,-70,s*9,23,-49,SKIN);
			c.box(s*9,22,-70,s*9,24,-49,RIB);
			c.box(s*9,20,-70,s*9,20,-49,Blocks.OCHRE_FROGLIGHT);
			c.box(s*8,8,-70,s*8,9,-49,GRATE);
			c.box(s*7,10,-70,s*7,10,-49,FIN);
			c.box(s*8,4,-70,s*8,4,-49,Blocks.SHROOMLIGHT);
			c.box(s*7,4,-70,s*7,4,-49,Blocks.STAINED_GLASS.orange());
			for (int z=-68;z<=-50;z+=6) {
				c.box(s*8,-2,z,s*8,22,z,WALL);
				c.box(s*7,12,z,s*7,20,z,RIB);
				c.box(s*6,21,z,s*7,22,z,RIB);
				c.box(s*5,23,z,s*6,24,z,FIN);
				c.box(s*3,25,z,s*5,25,z,RIB);
				c.box(s*7,0,z,s*7,7,z,Blocks.POLISHED_BASALT);
				for (int y:new int[]{1,7,10,13,20,23})
					c.put((y==23?6:7)*s,y,z,y==10?COLLAR:BOLT);
				c.box(-3,26,z,3,26,z,RIB);
				c.box(s*5,11,z,s*7,11,z,GRATE);
				c.box(s*4,12,z,s*6,12,z,FIN);
				c.box(s*3,13,z,s*5,13,z,RIB);
			}
			c.box(s*3,26,-70,s*3,26,-49,Blocks.CUT_COPPER.waxed().exposed());
			for (int z:new int[]{-65,-59,-53}) {
				c.box(s*8,12,z-1,s*8,15,z+1,FIN);
				c.box(s*8,13,z-1,s*8,14,z+1,GRATE);
				c.box(s*9,13,z-1,s*9,14,z+1,Blocks.SHROOMLIGHT);
				c.box(s*3,25,z-1,s*3,25,z+1,COLLAR);
				c.box(s*3,16,z,s*3,24,z,Blocks.IRON_CHAIN);
				c.put(s*3,15,z,COLLAR);
				c.put(s*3,14,z,FIN);
			}
		}
	}

	private static void bridge(KingdomCanvas c) {
		c.box(-2,13,-70,2,13,-49,FIN);
		c.box(-2,14,-70,2,14,-49,WHITE);
		c.box(0,14,-70,0,14,-49,IRON);
		for (int s:SIDES) {
			windingGear(c,s);
			c.box(s*2,15,-70,s*2,15,-49,GLASS);
			c.box(s*2,12,-70,s*2,12,-49,RIB);
			for (int z=-68;z<=-50;z+=6) {
				c.put(s*2,15,z,RIB);
				c.put(s*2,14,z,Blocks.OCHRE_FROGLIGHT);
				c.put(s*2,13,z,COLLAR);
				c.box(-1,14,z,1,14,z,IRON);
			}
		}
		// The widening under the lock leaves a return path outside the rail.
		c.box(-5,13,-70,5,14,-69,IRON);
		c.box(-5,13,-50,5,14,-49,IRON);
		c.box(-5,15,-50,-3,15,-50,GLASS);
		c.box(3,15,-50,5,15,-50,GLASS);
		c.box(-5,15,-69,-3,15,-69,GLASS);
		c.box(3,15,-69,5,15,-69,GLASS);
		c.box(-5,-2,-49,-5,14,-49,FIN);
		c.box(-5,13,-50,-5,15,-50,Blocks.AIR);
		c.put(-2,15,-49,Blocks.AIR);
		for (int y=-2;y<=14;y++) c.state(-5,y,-50,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
	}

	// The two leaves meet at the lit inspection slot. Each leaf has a pin at
	// its fixed end and a tapered girder visible from the maintenance floor.
	private static void windingGear(KingdomCanvas c,int s) {
		if (!c.near(Math.min(s,8*s),-69,Math.max(s,8*s),-49)) return;
		int edge=2*s, cable=3*s;
		for (int t:SIDES) {
			int pivot=-59+8*t;
			c.box(s,10,pivot,6*s,10,pivot,FIN);
			c.box(5*s,9,pivot,7*s,11,pivot,RIB);
			c.put(4*s,10,pivot,COLLAR);
			c.put(cable,10,pivot,BOLT);
			c.box(cable,11,pivot,cable,13,pivot,BRONZE);
			for (int i=0;i<8;i++) {
				int z=pivot-i*t, y=8+i/2;
				c.box(edge,y,z,edge,9+i/2,z,FIN);
				if (i%3==0) {
					c.box(edge,y,z,edge,12,z,RIB);
					c.put(edge,y,z,COLLAR);
				}
				if (i==2 || i==6) {
					c.box(s,11,z,edge,12,z,PATINA);
					c.put(s,13,z,Blocks.OCHRE_FROGLIGHT);
					c.put(s,14,z,GRATE);
				}
			}
			sheave(c,s,-59+3*t);
		}
		c.put(s,13,-59,Blocks.SHROOMLIGHT);
		c.put(s,14,-59,GLASS);
		c.box(cable,13,-60,cable,13,-58,RIB);
		c.put(cable,14,-59,COLLAR);

		// Paired cables pass through the bridge collar to the keel weight.
		// The return hangs one block outboard so the two chains remain distinct.
		c.box(4*s,7,-59,4*s,21,-59,Blocks.IRON_CHAIN);
		c.box(cable,7,-59,cable,12,-59,Blocks.IRON_CHAIN);
		for (int y=3;y<=7;y++) {
			Block metal=y==3 || y==7?PATINA:y==5?COLLAR:RIB;
			c.box(cable,y,-60,4*s,y,-58,metal);
		}
		c.put(cable,5,-59,Blocks.SHROOMLIGHT);
		c.put(edge,5,-59,GRATE);
	}

	private static void sheave(KingdomCanvas c,int s,int z) {
		// A recessed iron spider behind the bronze rim and a wall bearing
		// on the far end of the axle. The shaft centre sits above eye level.
		int face=3*s;
		c.box(5*s,20,z-1,8*s,22,z+1,FIN);
		c.box(4*s,21,z,8*s,21,z,IRON);
		c.box(4*s,19,z,4*s,23,z,RIB);
		c.box(4*s,21,z-2,4*s,21,z+2,RIB);
		for (int u=-3;u<=3;u++) for (int v=-3;v<=3;v++) {
			int r=u*u+v*v;
			if (r<7 || r>11) continue;
			c.put(face,21+v,z+u,r==8?COLLAR:BRONZE);
		}
		c.put(face,21,z,BOLT);
		c.put(2*s,21,z,COLLAR);
		c.put(5*s,19,z,Blocks.OCHRE_FROGLIGHT);
		c.put(5*s,18,z,GRATE);
	}
}
