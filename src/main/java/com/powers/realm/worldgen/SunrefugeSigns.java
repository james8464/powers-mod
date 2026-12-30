package com.powers.realm.worldgen;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** These are vanilla signs. The text is written once, during generation, alongside the post. */
final class SunrefugeSigns {
	private SunrefugeSigns() {}

	private record Board(int x,int h,int z,Direction face,String first,String second) {
		BlockPos position() { return Sunrefuge.FORK.offset(x,h,z); }
	}
	private static final List<Board> SIGNS=List.of(
			new Board(-1,4,-3,Direction.SOUTH,"King's Castle","<-----"),
			new Board(1,3,-3,Direction.SOUTH,"Town Square","----->"),
			new Board(-1,4,-5,Direction.NORTH,"King's Castle","----->"),
			new Board(1,3,-5,Direction.NORTH,"Town Square","<-----"),
			new Board(3,2,-11,Direction.SOUTH,"Night watch","Ring for aid"),
			new Board(5,-7,2,Direction.NORTH,"Market stairs","<-----"),
			new Board(2,-7,-7,Direction.SOUTH,"Bell stairs","<-----"));

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		p.put(0,0,-4,Blocks.COBBLESTONE);
		p.put(0,1,-4,Blocks.STONE_BRICK_WALL);
		p.box(0,2,-4,0,5,-4,Blocks.OAK_FENCE);
		p.put(0,6,-4,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,7,-4,Blocks.SPRUCE_SLAB);
		p.across(0,4,-4,Blocks.OAK_FENCE);
		p.across(0,3,-4,Blocks.OAK_FENCE);
		p.put(-1,5,-4,Blocks.SPRUCE_SLAB);
		p.put(1,4,-4,Blocks.SPRUCE_SLAB);
		p.corbel(-1,6,-4,Blocks.DARK_OAK_STAIRS,Direction.EAST);
		p.corbel(1,6,-4,Blocks.DARK_OAK_STAIRS,Direction.WEST);
		p.box(0,6,-3,0,6,-2,Blocks.STRIPPED_SPRUCE_WOOD);
		p.hanging(0,5,-2);
		for (var board:SIGNS) {
			c.put(board.x-board.face.getStepX(),board.h,board.z-board.face.getStepZ(),Blocks.OAK_PLANKS);
			c.state(board.x,board.h,board.z,Blocks.BIRCH_WALL_SIGN.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,board.face));
		}
	}

	static boolean inscribe(CompoundTag tag,BlockState state,int x,int y,int z) {
		if (!state.is(Blocks.BIRCH_WALL_SIGN)) return false;
		for (var board:SIGNS) {
			var pos=board.position();
			if (pos.getX()!=x || pos.getY()!=y || pos.getZ()!=z || state.getValue(BlockStateProperties.HORIZONTAL_FACING)!=board.face) continue;
			List<Component> lines=List.of(Component.empty(),Component.literal(board.first),Component.literal(board.second),Component.empty());
			tag.putString("id","minecraft:sign");
			tag.putBoolean("is_waxed",true);
			tag.store("front_text",SignText.CODEC,new SignText(lines,lines,DyeColor.BLACK,false));
			return true;
		}
		return false;
	}
}
