package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

/** The fusion bench stands west of Heartway. The white line across the
 * square still runs between the charging floor and the receiving stone. */
public final class PrismBench {
	private static final int X=-8, Z=27;
	public static final BlockPos PAD=new BlockPos(ColourKingdom.HUB_X+X,RealmLandscape.FLOOR,ColourKingdom.HUB_Z+Z);
	public static final BlockPos LEVER=PAD.south().above();
	public static final BlockPos ARRIVAL=PAD.offset(1,0,7);
	public static final BlockPos PISTON=ARRIVAL.west().above();

	private PrismBench() {}

	/** Read north to south, left to right when facing the chests. */
	public static BlockPos chest(ColourKingdom k) {
		return PAD.offset(3,2,2*k.ordinal()-3);
	}

	public static BlockPos socket(ColourKingdom k) {
		return chest(k).below(2);
	}

	// West edge follows the village lane. The last four courses fit between
	// the old waiting seat and the nine-block-wide south road.
	private static final String[] PAVING={
			"   mck",
			" mckbS",
			"QqqqQt",
			"qGGGqS",
			"qGGGqt",
			"qGGGqS",
			"QqqqQt",
			"     S",
			"     t",
			"  kmcS",
			"  bqbt",
			"  IQIS",
			"  bqbt",
			"  mkbS",
			"   cmt"
	};

	static void paint(KingdomCanvas hub) {
		if (!hub.near(X-2,Z-4,X+3,Z+10)) return;
		var c=new KingdomCanvas(hub.index,hub.minX-X,hub.minZ-Z,(x,y,z,s)->hub.state(X+x,y,Z+z,s));
		for (int z=-4;z<=10;z++) for (int x=-2;x<=3;x++) {
			char mark=PAVING[z+4].charAt(x+2);
			if (mark==' ') continue;
			c.box(x,1,z,x,2,z,Blocks.AIR);
			Block floor=switch (mark) {
				case 'I' -> Blocks.IRON_BLOCK;
				case 'G' -> Blocks.GOLD_BLOCK;
				case 'Q' -> Blocks.CHISELED_QUARTZ_BLOCK;
				case 'q' -> Blocks.SMOOTH_QUARTZ;
				case 'b' -> Blocks.CUT_COPPER.waxed().exposed();
				case 'm' -> Blocks.MOSSY_STONE_BRICKS;
				case 'c' -> Blocks.COBBLESTONE;
				case 'k' -> Blocks.CRACKED_STONE_BRICKS;
				case 't' -> Blocks.CHISELED_STONE_BRICKS;
				case 'S' -> FerryStand.wool(ColourKingdom.ALL.get((z+3)/2));
				default -> throw new IllegalArgumentException("Unknown fusion bench tile "+mark);
			};
			c.put(x,0,z,floor);
		}
		rack(c);
		// Metal treads flank the gold and stop at the four carved corners.
		for (int z=-2;z<=2;z++) {
			c.put(-2,0,z,Math.abs(z)==2?Blocks.CHISELED_QUARTZ_BLOCK:Blocks.IRON_BLOCK);
			c.put(2,0,z,Math.abs(z)==2?Blocks.CHISELED_QUARTZ_BLOCK:Blocks.IRON_BLOCK);
		}
		// A short native pulse extends both jaws on each side of the visitor.
		// The aisle through the middle and the four corners remain separate.
		for (int s:new int[]{-1,1}) {
			int row=s*2;
			c.put(0,1,row,Blocks.IRON_BLOCK);
			c.state(0,2,row,Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR));
			var jaw=Blocks.PISTON.defaultBlockState()
					.setValue(BlockStateProperties.FACING,s<0?Direction.SOUTH:Direction.NORTH);
			for (int x:new int[]{-1,1}) {
				c.state(x,1,row,jaw);
				c.state(x,2,row,jaw);
			}
		}
		c.state(0,1,1,Blocks.LEVER.defaultBlockState()
				.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		c.state(0,1,7,Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.UP));
	}

	private static void rack(KingdomCanvas c) {
		// Leave a full block above each lid and a whole bay between chests.
		// A pale rod holds the chest at eye level without a moving piston.
		var single=Blocks.CHEST.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST)
				.setValue(BlockStateProperties.CHEST_TYPE,ChestType.SINGLE);
		for (var k:ColourKingdom.ALL) {
			int z=chest(k).getZ()-PAD.getZ();
			c.put(3,1,z,Blocks.BIRCH_FENCE);
			c.state(3,2,z,single);
		}

		// The centre span is one course higher. Two surviving patches of
		// moss follow the grain over the short oak lintels at either end.
		var oak=Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		var stud=Blocks.CHISELED_COPPER.waxed().exposed();
		for (int z:new int[]{-4,0,6,10}) {
			c.put(3,1,z,Blocks.MOSSY_COBBLESTONE_WALL);
			c.put(3,2,z,Blocks.STRIPPED_SPRUCE_WOOD);
			c.put(3,3,z,stud);
			c.put(3,4,z,Blocks.DARK_OAK_WOOD);
		}
		for (int z=-3;z<=9;z++) {
			if (z==0 || z==6) continue;
			c.state(3,z>0 && z<6?5:4,z,oak);
		}
		c.stair(3,5,0,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
		c.stair(3,5,6,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		c.put(3,4,3,Blocks.PEARLESCENT_FROGLIGHT);
		for (int z:new int[]{-2,8})
			c.state(3,3,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.box(3,5,-4,3,5,-3,Blocks.MOSS_CARPET);
		c.put(3,5,9,Blocks.MOSS_CARPET);
		c.put(3,5,10,Blocks.MOSS_CARPET);
		c.put(3,1,-2,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(3,1,8,Blocks.MOSSY_STONE_BRICK_SLAB);
		// Make the seven colours legible at eye level even if several
		// players are standing over the wool in the paving.
		var eave=Blocks.DARK_OAK_SLAB.defaultBlockState();
		for (int z=-4;z<=10;z++) {
			int y=z>=0 && z<=6 ? 5 : 4;
			if ((z&1)!=0) {
				var k=ColourKingdom.ALL.get((z+3)/2);
				c.put(2,y,z,FerryStand.wool(k));
				c.put(2,y+1,z,Blocks.CUT_COPPER_SLAB.waxed().exposed());
			} else {
				c.state(2,y,z,eave);
				if (z==0 || z==6) c.put(2,y-1,z,stud);
			}
		}
		for (int z:new int[]{-4,10}) {
			c.put(2,3,z,Blocks.SPRUCE_FENCE);
			c.state(2,2,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
	}
}
