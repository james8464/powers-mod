package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Three surveyed traces. Terrain, trees, wayfinding and the walking surface use the same points. */
final class BeaconPaths {
	private static final BlockPos[] NORTH, SOUTH, LEAVES;
	static {
		int[] gate={-177,-24,-154,-24,-145,-19,-134,-12,-126,-12,-114,-19,-105,-20,-96,-15,-78,1,-71,4,-65,3,-55,0,-45,0};
		int[] climb={-148,-142,-138,-135,-129,-119,-115,-109,-106,-98,-96,-88,-85,-81,-76,-74,-66,-63,-61,-56,-53};
		NORTH=new BlockPos[133];
		for (int z=-177;z<=-45;z++)
			NORTH[z+177]=new BlockPos(z<=-154?1584:1608+bend(gate,z),65+rises(climb,z),z);
		int[] rear={1635,62,1640,70,1651,88,1663,102,1673,109,1682,112,1692,111,1706,107,1719,105,1732,98,1741,93,1748,92};
		int[] steps={1648,1653,1658,1660,1667,1673,1676,1685,1692,1696,1700,1711,1713,1719,1729,1734,1738,1745};
		SOUTH=new BlockPos[114];
		for (int x=1635;x<=1748;x++)
			SOUTH[x-1635]=new BlockPos(x,86-rises(steps,x),bend(rear,x));
		int[] crown={1661,88,1668,92,1678,99,1686,100,1696,97,1703,98,1715,106,1723,108,1730,107,1744,97,1752,96,1761,101,1768,101,1776,98};
		int[] rise={1662,1666,1668,1672,1675,1677,1680};
		int[] fall={1701,1706,1712,1718,1725,1730,1736,1740,1743,1746,1749,1752,1754,1756,1758,1759,1761,1762,1764,1766,1767,1768,1770,1771,1772,1774,1775};
		LEAVES=new BlockPos[116];
		for (int x=1661;x<=1776;x++)
			LEAVES[x-1661]=new BlockPos(x,84+rises(rise,x)-rises(fall,x),bend(crown,x));
	}

	private BeaconPaths() {}

	static BlockPos trail(int z) { return NORTH[Math.clamp(z+177,0,NORTH.length-1)]; }
	static BlockPos patrol(int x) { return SOUTH[Math.clamp(x-1635,0,SOUTH.length-1)]; }
	static BlockPos bough(int x) { return LEAVES[Math.clamp(x-1661,0,LEAVES.length-1)]; }

	private static int rises(int[] t,int v) {
		int count=0;
		while (count<t.length && v>=t[count]) count++;
		return count;
	}

	// Cubic Hermite interpolation through hand-placed bends. Only evaluated at class load.
	private static int bend(int[] axis,int v) {
		int i=0;
		while (v>axis[i+2]) i+=2;
		int a=axis[i],b=axis[i+1],c=axis[i+2],d=axis[i+3];
		double l=c-a,t=(v-a)/l;
		double left=i==0?0:(d-axis[i-1])/(double)(c-axis[i-2]);
		double right=i+4>=axis.length?0:(axis[i+5]-b)/(double)(axis[i+4]-a);
		return (int)Math.round(b+(d-b)*t*t*(3-2*t)+l*t*(1-t)*(left*(1-t)-right*t));
	}

	static boolean clear(int x,int z) {
		return z>=-184 && z< -45 && Math.abs(trail(z).getX()-x)<=5
				|| z>61 && x>=1633 && x<=1750 && Math.abs(patrol(x).getZ()-z)<=4;
	}

	static void paint(RealmLandscape land) {
		var c=new KingdomCanvas(3,land.minX,land.minZ,land::state);
		if (c.near(1575,-182,1622,-46)) {
			for (int z=Math.max(-157,c.minZ);z<=Math.min(-46,c.minZ+15);z++) {
				var p=trail(z);
				boolean stair=trail(z-1).getY()<p.getY();
				for (int i=-3;i<=3;i++) road(c,p.getX()+i,p.getY(),z,i,stair,Direction.SOUTH);
			}
			if (c.near(1578,-180,1589,-157)) jetty(c);
			lamps(c);
		}
		if (c.near(1635,62,1748,116)) {
			for (int x=Math.max(1635,c.minX);x<=Math.min(1748,c.minX+15);x++) {
				var p=patrol(x);
				boolean stair=patrol(x+1).getY()<p.getY();
				for (int i=-2;i<=2;i++) if (p.getZ()+i>61) road(c,x,p.getY(),p.getZ()+i,i,stair,Direction.WEST);
			}
		}
	}

	private static void road(KingdomCanvas c,int x,int y,int z,int i,boolean stair,Direction face) {
		if (!c.near(x,z,x,z)) return;
		boolean main=face==Direction.SOUTH;
		int seed=hash(x,z),side=Math.abs(i);
		if (side==(main?3:2) && (seed%4==0 || BeaconIsland.surface(x,z)!=y)) return;
		if (stair && (side<2 || seed%3!=0)) {
			Block stone=seed%7<2?Blocks.MOSSY_COBBLESTONE_STAIRS:
					main && seed%7>4?Blocks.ANDESITE_STAIRS:Blocks.COBBLESTONE_STAIRS;
			c.stair(x,y,z,stone,face);
			return;
		}
		double wear=noise(x+33,z,6)+.34*noise(x,z-1,3);
		Block paving=wear>.55?(seed%3==0?Blocks.COBBLESTONE:Blocks.ANDESITE):
				wear<-.52?Blocks.ROOTED_DIRT:seed%7<2?Blocks.COARSE_DIRT:Blocks.DIRT_PATH;
		if (side>=2 && seed%3==0) paving=Blocks.GRASS_BLOCK;
		else if (!main && seed%4==1) paving=Blocks.PODZOL;
		c.put(x,y,z,paving);
	}

	// Low lamps along exposed bends. The tall brackets carry light beneath the oak crowns.
	private static final int[] LIGHTS={-153,4, -141,-4, -128,3, -116,-4, -104,-3,
			-93,-4, -80,4, -69,3, -58,-4, -49,4};

	private static void lamps(KingdomCanvas c) {
		for (int i=0;i<LIGHTS.length;i+=2) {
			int z=LIGHTS[i],offset=LIGHTS[i+1],in=offset<0?1:-1;
			int x=trail(z).getX()+offset;
			if (!c.near(x-2,z,x+2,z)) continue;
			int y=BeaconIsland.surface(x,z);
			c.put(x,y,z,Blocks.COBBLESTONE);
			c.put(x,y+1,z,Blocks.MOSSY_COBBLESTONE_WALL);
			if (Math.abs(offset)==3 || z==-153 || z==-58) {
				c.put(x,y+2,z,Blocks.DARK_OAK_FENCE);
				c.put(x,y+3,z,Blocks.LANTERN);
			} else {
				c.box(x,y+2,z,x,y+4,z,Blocks.STRIPPED_SPRUCE_LOG);
				var arm=Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()
						.setValue(BlockStateProperties.AXIS,Direction.Axis.X);
				for (int j=0;j<=2;j++) c.state(x+j*in,y+5,z,arm);
				c.put(x,y+6,z,Blocks.SPRUCE_SLAB);
				c.state(x+2*in,y+4,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
			}
		}
	}

	private static void jetty(KingdomCanvas c) {
		// A broad hammerhead with a lower boarding edge on the western side.
		c.box(1582,65,-179,1586,65,-157,Blocks.DARK_OAK_PLANKS);
		c.box(1579,65,-179,1588,65,-174,Blocks.DARK_OAK_PLANKS);
		c.box(1581,65,-162,1587,65,-158,Blocks.DARK_OAK_PLANKS);
		var beam=Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		for (int z:new int[]{-179,-174,-168,-162,-158}) {
			int left=z<=-174?1579:z>=-162?1581:1582;
			int right=z<=-174?1588:z>=-162?1587:1586;
			for (int x=left;x<=right;x++) c.state(x,65,z,beam);
			for (int x:new int[]{left,right}) {
				c.box(x,BeaconIsland.surface(x,z),z,x,66,z,Blocks.DARK_OAK_LOG);
				if (z==-179 || z==-162 && x==right) {
					c.put(x,67,z,Blocks.SPRUCE_FENCE);
					c.put(x,68,z,Blocks.LANTERN);
				} else c.put(x,67,z,Blocks.SPRUCE_SLAB);
			}
		}
		for (int z=-172;z<=-165;z++) {
			c.put(1580,64,z,Blocks.DARK_OAK_PLANKS);
			c.stair(1581,65,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
		}
		c.box(1580,BeaconIsland.surface(1580,-172),-172,1580,64,-172,Blocks.DARK_OAK_LOG);
		c.box(1580,BeaconIsland.surface(1580,-165),-165,1580,64,-165,Blocks.DARK_OAK_LOG);
		// A bollard and a pair of supply barrels leave the central lookout open.
		c.put(1587,66,-176,Blocks.BARREL);
		c.put(1587,66,-175,Blocks.BARREL);
		c.put(1587,67,-175,Blocks.LANTERN);
		c.put(1580,66,-175,Blocks.SPRUCE_FENCE);
		c.put(1580,67,-175,Blocks.DARK_OAK_SLAB);
	}
}
