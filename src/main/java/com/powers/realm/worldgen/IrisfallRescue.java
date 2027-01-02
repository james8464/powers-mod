package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The watch lowers a line from the south lip. The striped fly marks the dressing station. */
final class IrisfallRescue {
	private static final Block SPAR=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BAND=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block CAP=Blocks.CUT_COPPER.waxed().weathered();

	private IrisfallRescue() {}

	static void paint(KingdomCanvas c) {
		if (c.index!=6 || !c.near(138,368,157,396)) return;
		if (c.near(138,380,147,392)) winch(c);
		if (c.near(142,368,144,392)) jib(c);
		if (c.near(148,383,157,396)) shelter(c);
	}

	private static void winch(KingdomCanvas c) {
		c.box(139,23,380,147,26,390,Blocks.AIR);
		c.box(139,22,380,147,22,390,Blocks.POLISHED_TUFF);
		c.box(140,22,381,146,22,389,Blocks.SPRUCE_PLANKS);
		for (int side:new int[]{-1,1}) {
			int x=143+side*2;
			c.box(x,22,381,x,22,389,Blocks.DARK_OAK_WOOD);
			for (int z:new int[]{381,387}) {
				c.put(x,23,z,Blocks.CHISELED_TUFF_BRICKS);
				c.line(x,24,z,x,30,384,SPAR);
			}
			c.box(x,23,384,x,32,384,SPAR);
			for (int y:new int[]{23,25,30,32}) c.put(x,y,384,BAND);
			c.put(x,33,384,CAP);
			c.put(x,34,384,Blocks.LANTERN);
			c.state(x+side,25,384,Blocks.GRINDSTONE.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
					.setValue(BlockStateProperties.HORIZONTAL_FACING,side<0?Direction.WEST:Direction.EAST));
			c.box(x,23,389,x,24,389,Blocks.DARK_OAK_FENCE);
			c.put(x,25,389,Blocks.LANTERN);
		}
		// Rope drum on a transverse pin, between the two trestles.
		for(int x=142;x<=144;x++)
			c.state(x,25,384,Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
		c.box(143,26,384,143,31,384,Blocks.IRON_CHAIN);
		c.box(141,32,384,145,32,384,SPAR);
		c.put(146,23,382,Blocks.CHISELED_TUFF_BRICKS);
		c.put(146,24,382,Blocks.BELL);
		c.put(139,23,381,Blocks.CARTOGRAPHY_TABLE);
		c.put(138,23,381,Blocks.BARREL);
		c.put(138,24,381,Blocks.LANTERN);
	}

	private static void jib(KingdomCanvas c) {
		c.box(143,33,368,143,33,391,SPAR);
		c.box(143,34,369,143,34,390,Blocks.DARK_OAK_SLAB);
		c.line(143,32,378,143,28,383,SPAR);
		c.box(142,28,383,144,28,383,SPAR);
		for (int x:new int[]{142,144}) c.put(x,28,384,SPAR);
		for (int z:new int[]{368,374,379,384,390}) c.put(143,33,z,BAND);
		c.box(143,34,384,143,39,384,SPAR);
		c.put(143,39,384,BAND);
		c.put(143,40,384,Blocks.LANTERN);
		stay(c,383,369);
		stay(c,385,390);
		// The rear stone basket balances the forward pulley.
		c.box(142,30,389,144,31,391,Blocks.TUFF_BRICKS);
		for (int x:new int[]{142,144}) {
			c.box(x,32,390,x,33,390,BAND);
			c.put(x,33,368,CAP);
			c.put(x,32,368,BAND);
		}
		c.put(143,32,368,Blocks.DARK_OAK_WOOD);
		c.box(143,17,368,143,31,368,Blocks.IRON_CHAIN);
	}

	private static void stay(KingdomCanvas c,int start,int end) {
		var link=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		int step=Integer.signum(end-start),last=38;
		for (int z=start;z!=end+step;z+=step) {
			int y=38-4*(z-start)/(end-start);
			if (y!=last) {
				c.put(143,last,z,BAND);
				c.put(143,y,z,BAND);
			} else c.state(143,y,z,link);
			last=y;
		}
	}

	private static void shelter(KingdomCanvas c) {
		c.box(148,23,383,157,31,396,Blocks.AIR);
		c.box(148,22,385,156,22,395,SPAR);
		c.box(149,22,386,155,22,394,Blocks.BIRCH_PLANKS);
		c.box(151,22,384,153,22,393,Blocks.CHERRY_PLANKS);
		for (int z:new int[]{385,395}) {
			c.box(148,26,z,156,26,z,SPAR);
			for (int x:new int[]{148,156}) {
				c.box(x,23,z,x,26,z,SPAR);
				c.put(x,23,z,BAND);
				c.put(x,27,z,CAP);
			}
			c.state(152,25,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
		for (int z=384;z<=396;z++) {
			for (int x=148;x<=156;x++) {
				int rise=4-Math.abs(x-152);
				Block cloth=z==385 || z==395 ? Blocks.WOOL.purple()
						: z==386 || z==394 ? Blocks.WOOL.magenta() : Blocks.WOOL.white();
				c.put(x,27+rise/2,z,cloth);
				if (rise%2==1) c.put(x,28+rise/2,z,Blocks.CARPET.white());
			}
		}
		c.box(152,28,383,152,28,396,SPAR);
		c.put(152,28,383,BAND);
		c.state(152,27,383,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.box(149,23,395,155,25,395,Blocks.WOOL.white());
		c.box(151,24,395,153,24,395,Blocks.WOOL.purple());
		c.box(152,23,395,152,25,395,Blocks.WOOL.purple());
		for (int x:new int[]{149,155}) {
			c.box(x,23,388,x,23,390,Blocks.SPRUCE_PLANKS);
			c.box(x,24,388,x,24,389,Blocks.CARPET.pink());
			c.put(x,24,390,Blocks.CARPET.white());
			c.put(x,23,391,Blocks.BARREL);
			c.put(x,24,391,x==149 ? Blocks.LANTERN : Blocks.POTTED_ALLIUM);
		}
		c.state(150,23,394,Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON,3));
		c.put(154,23,394,Blocks.CRAFTING_TABLE);
		c.put(154,24,394,Blocks.BREWING_STAND);
		c.put(157,23,385,Blocks.BARREL);
		c.put(157,24,385,Blocks.POTTED_FERN);
	}
}
