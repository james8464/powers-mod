package com.powers.realm.worldgen;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.WEST;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.ANDESITE_SLAB;
import static net.minecraft.world.level.block.Blocks.COAL_ORE;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.COPPER_ORE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.GLOW_LICHEN;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.GRANITE_STAIRS;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.IRON_ORE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.MOSS_CARPET;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.ROOTED_DIRT;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_SLAB;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.STONE_SLAB;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** The timber bridge, ruined settlement, mine entrance and oak above the beach. */
final class CoastRemains {
	private CoastRemains() {}

	// The stream is seven clear blocks wide under the central span. Paired
	// struts die into the stringers outside the boat lane.
	static void crossing(KingdomCanvas c) {
		var west = new KingdomLot(c,0,BeaconCoast.BRIDGE,0);
		for (int x=BeaconCoast.WEST_END; x<=BeaconCoast.EAST_END; x++) {
			boolean tie = x==BeaconCoast.WEST_END || x==1561 || x==1571 || x==BeaconCoast.EAST_END;
			west.box(x,68,-1,x,68,1,x==1562 || x==1573 ? OAK_PLANKS : SPRUCE_PLANKS);
			for (int side : new int[]{-1,1}) {
				int rail = 2*side;
				west.put(x,68,rail,DARK_OAK_PLANKS);
				if (!tie) {
					west.across(x,69,rail,SPRUCE_FENCE);
					continue;
				}
				boolean bank = x==BeaconCoast.WEST_END || x==BeaconCoast.EAST_END;
				west.box(x,bank ? 65 : 61,rail,x,65,rail,bank ? COBBLESTONE : MOSSY_COBBLESTONE);
				west.box(x,66,rail,x,69,rail,SPRUCE_WOOD);
				west.put(x,70,rail,bank ? STONE_SLAB : DARK_OAK_SLAB);
				if (!bank) {
					west.corbel(x-1,66,rail,SPRUCE_STAIRS,EAST);
					west.corbel(x+1,66,rail,SPRUCE_STAIRS,WEST);
				}
			}
			if (tie) west.box(x,67,-1,x,67,1,STRIPPED_SPRUCE_WOOD);
		}
		for (int z : new int[]{BeaconCoast.BRIDGE-2,BeaconCoast.BRIDGE+2}) {
			beam(c,BeaconCoast.WEST_END+1,BeaconCoast.EAST_END-1,67,z);
			for (int x : new int[]{BeaconCoast.WEST_END+1,BeaconCoast.EAST_END-1}) {
				c.put(x,66,z,ANDESITE);
				c.put(x,65,z,COBBLESTONE);
			}
		}
	}

	private static void beam(KingdomCanvas c,int from,int to,int y,int z) {
		var log = SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.X);
		for (int x=from; x<=to; x++) c.state(x,y,z,log);
	}

	private static final int[] SEAM = {0,0,0,0,-1,-1,-1,0,1,2,3,4,5,5,6,6,6};
	private static final int[] BORE = {5,5,4,4,3,3,3,2,2,2,2,3,3,3,3,2,1};
	private static final int[] ROOF = {7,7,6,6,6,5,4,4,4,4,5,5,6,6,5,4,3};

	// A section of a mine, torn open at the back of the crater. The clean
	// floor runs into an older, descending drift with a kink and a blind end.
	static void mine(KingdomCanvas c) {
		for (int i=0; i<SEAM.length; i++) {
			int z = -508-i, y = 64-i/3;
			for (int j=-BORE[i]; j<=BORE[i]; j++) {
				int x = 1665+SEAM[i]+j;
				int lip = Math.abs(j)-BORE[i];
				int ceiling = y+ROOF[i] - (lip==0 ? 2 : lip==-1 ? 1 : 0);
				if (j>1 && i<=4) ceiling--;
				c.box(x,y+1,z,x,ceiling,z,AIR);
				c.put(x,y,z,lip==0 ? GRANITE : j>0 && i<6 ? GRAVEL : ANDESITE);
				c.put(x,ceiling+1,z,j<=-2 ? GRANITE : TUFF);
			}
		}
		// First pit prop, with the right end shorn off. The free ends of
		// two other beams are still embedded above the collapsed gallery.
		c.box(1662,65,-509,1662,69,-509,SPRUCE_WOOD);
		c.box(1668,65,-509,1668,66,-509,STRIPPED_SPRUCE_LOG);
		beam(c,1662,1666,70,-509);
		c.box(1666,68,-509,1666,69,-509,IRON_CHAIN);
		for (int x : new int[]{1659,1664,1671}) {
			int y = x==1664 ? 75 : 73;
			int end = x==1671 ? -505 : -506;
			var snapped = SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.Z);
			for (int z=-508; z<=end; z++) c.state(x,y,z,snapped);
			if (x==1671) c.box(x,y-2,-506,x,y-1,-506,IRON_CHAIN);
		}
		c.box(1664,63,-516,1664,66,-516,DARK_OAK_WOOD);
		c.box(1668,63,-516,1668,66,-516,DARK_OAK_WOOD);
		beam(c,1664,1668,66,-516);
		c.box(1670,65,-507,1670,65,-505,STRIPPED_SPRUCE_WOOD);
		c.stair(1669,65,-506,GRANITE_STAIRS,EAST);
		c.put(1669,65,-507,GRANITE);
		c.put(1660,65,-507,ANDESITE);
		c.box(1659,66,-507,1659,67,-507,GRANITE);
		c.put(1659,65,-507,TUFF);
		c.put(1659,65,-506,GRAVEL);
		c.put(1658,68,-506,ANDESITE_SLAB);
		c.box(1672,68,-508,1674,69,-508,GRANITE);
		c.put(1672,68,-508,IRON_ORE);
		c.put(1673,69,-508,IRON_ORE);
		c.put(1674,69,-508,IRON_ORE);
		c.box(1660,72,-508,1662,72,-508,COAL_ORE);
		c.put(1661,73,-508,COAL_ORE);
		c.put(1660,71,-508,COAL_ORE);
		c.put(1666,62,-521,COPPER_ORE);
		c.put(1666,62,-520,COPPER_ORE);
		c.put(1667,61,-521,COPPER_ORE);
		c.box(1670,60,-524,1672,61,-524,DEEPSLATE);
		c.put(1671,60,-524,TUFF);
		c.put(1671,62,-524,IRON_ORE);
		c.state(1665,69,-512,GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.UP,true));
		c.state(1670,66,-520,GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.UP,true));
	}

	static void remains(KingdomCanvas c) {
		// A tattered survey pennant. The free edge doubled over the crosspiece
		// and tore away, leaving one long tongue of orange below the fold.
		var p = new KingdomLot(c,1642,-517,0);
		p.box(0,87,0,0,89,0,SPRUCE_LOG);
		p.box(0,90,0,0,95,0,DARK_OAK_FENCE);
		p.put(0,96,0,SPRUCE_SLAB);
		p.put(-1,88,0,MOSSY_COBBLESTONE_SLAB);
		p.put(0,88,1,ANDESITE_SLAB);
		p.box(1,94,0,4,95,0,WOOL.white());
		p.box(1,93,0,3,93,0,WOOL.orange());
		p.put(1,92,0,WOOL.orange());
		p.box(4,94,1,6,94,1,WOOL.white());
		p.put(5,95,1,WOOL.white());
		p.box(4,92,1,5,93,1,WOOL.orange());
		p.put(5,91,1,WOOL.orange());
		p.put(7,94,1,WOOL.orange());

		// The old seam is exposed again on the two opposing shelves.
		c.box(1621,69,-486,1621,71,-486,IRON_ORE);
		c.put(1622,67,-486,IRON_ORE);
		c.put(1621,69,-485,IRON_ORE);
		c.box(1682,71,-451,1682,73,-451,COPPER_ORE);
		c.put(1683,72,-451,COPPER_ORE);
		c.put(1682,71,-450,COPPER_ORE);

		// A wind-broken fork on the west lip still carries a few leaves.
		c.box(1613,75,-481,1613,80,-481,DARK_OAK_WOOD);
		c.box(1613,79,-481,1615,79,-481,DARK_OAK_WOOD);
		c.box(1615,80,-481,1615,81,-481,OAK_LOG);
		c.box(1613,80,-483,1613,80,-481,DARK_OAK_WOOD);
		c.put(1613,81,-483,DARK_OAK_WOOD);
		c.box(1612,81,-483,1612,82,-483,OAK_LOG);
		c.box(1611,83,-484,1613,83,-482,OAK_LEAVES);
		c.put(1611,83,-482,AIR);
		c.put(1614,83,-483,OAK_LEAVES);
		c.put(1614,82,-483,OAK_LEAVES);
		c.box(1612,84,-483,1613,84,-483,OAK_LEAVES);
		c.box(1613,75,-480,1613,77,-480,DARK_OAK_WOOD);
		c.put(1612,78,-481,DARK_OAK_WOOD);

		// A sapling was ripped out with its root ball; the taller trunk
		// on the far shelf snapped against the rock and now lies across it.
		c.box(1630,83,-433,1630,85,-433,OAK_WOOD);
		c.put(1630,86,-433,STRIPPED_OAK_LOG);
		c.box(1630,83,-434,1631,84,-434,ROOTED_DIRT);
		c.put(1630,85,-434,MOSS_CARPET);
		c.box(1628,84,-433,1629,84,-433,OAK_WOOD);
		c.box(1687,85,-440,1687,90,-440,DARK_OAK_WOOD);
		c.box(1686,88,-440,1686,88,-439,DARK_OAK_WOOD);
		c.put(1686,89,-439,OAK_LOG);
		c.put(1687,91,-440,STRIPPED_OAK_LOG);
		c.box(1688,85,-440,1688,87,-440,OAK_WOOD);
		for (int x=1689; x<=1694; x++) {
			c.state(x,86,-440,OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.X));
		}
		c.box(1691,86,-442,1691,86,-441,OAK_WOOD);
		c.put(1691,87,-442,OAK_LOG);
	}

	// The only full tree on the headland. Its long lower limb points to
	// the crossing. Each row is a slice of the crown, not a circular blob.
	private static final String[] CROWN = {
		"...11....",
		".123211..",
		"12344321.",
		".23444321",
		"123454431",
		".1234432.",
		".1123221.",
		"...11.1.."
	};
	private static final String[] SPRAY = {
		"..11...",
		"122321.",
		".233321",
		"1234321",
		"..2311.",
		".111..."
	};

	private static void leaf(KingdomLot p,int x,int y,int z,String[] shape) {
		for (int j=0; j<shape.length; j++) for (int i=0; i<shape[j].length(); i++) {
			int depth = shape[j].charAt(i)-'0';
			if (depth<=0) continue;
			int u = x+i-shape[j].length()/2, v = z+j-shape.length/2;
			p.box(u,y-depth/2,v,u,y+(depth-1)/2,v,OAK_LEAVES);
		}
	}

	static void oak(KingdomCanvas c) {
		var p = new KingdomLot(c,1625,-364,0);
		leaf(p.at(0,0,3),0,80,-1,CROWN);
		leaf(p,-4,76,-1,SPRAY);
		leaf(p.at(0,0,2),-5,77,-1,SPRAY);
		leaf(p,-1,78,-4,SPRAY);
		leaf(p.at(0,0,1),4,76,0,SPRAY);
		leaf(p,2,79,1,SPRAY);
		p.box(0,67,0,0,75,0,OAK_WOOD);
		p.box(1,67,0,1,73,0,OAK_WOOD);
		p.box(0,67,1,0,71,1,OAK_WOOD);
		p.box(-1,74,0,-1,79,0,OAK_WOOD);
		p.box(-3,74,0,-1,74,0,OAK_WOOD);
		p.box(-3,74,-1,-3,75,-1,OAK_WOOD);
		p.put(-4,75,-1,OAK_WOOD);
		p.box(1,73,0,3,73,0,OAK_WOOD);
		p.box(3,73,1,3,75,1,OAK_WOOD);
		p.box(3,75,1,5,75,1,OAK_WOOD);
		p.put(5,76,1,OAK_WOOD);
		p.box(-1,75,-3,-1,75,0,OAK_WOOD);
		p.box(-1,75,-4,-1,77,-4,OAK_WOOD);
		p.box(0,73,1,0,73,3,OAK_WOOD);
		p.box(0,73,4,0,75,4,OAK_WOOD);
		p.box(-1,67,0,-1,70,0,OAK_WOOD);
		p.box(-2,67,0,-2,68,0,OAK_WOOD);
		p.box(-3,67,0,-2,67,1,ROOTED_DIRT);
		p.box(1,67,-1,1,69,-1,OAK_WOOD);
		p.box(2,67,-1,2,68,-1,OAK_WOOD);
		p.box(0,67,2,0,68,2,OAK_WOOD);
		p.put(0,69,2,MOSS_CARPET);
	}
}
