package com.powers.realm.worldgen;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The seven civic seals are vanilla loom patterns. Only the council uses the embroidered version. */
final class UnionColours {
	private static final Block[] FLAGS={Blocks.WALL_BANNER.red(),Blocks.WALL_BANNER.orange(),
			Blocks.WALL_BANNER.yellow(),Blocks.WALL_BANNER.lime(),Blocks.WALL_BANNER.cyan(),
			Blocks.WALL_BANNER.purple(),Blocks.WALL_BANNER.pink()};
	private static final String[] SEALS={"triangles_bottom","straight_cross","circle","triangle_top","flow","rhombus","flower"};

	private UnionColours() {}

	static Block flag(int index) {
		return FLAGS[index];
	}

	static boolean sew(CompoundTag tag,BlockState state,int x,int y,int z) {
		if (!(state.getBlock() instanceof WallBannerBlock) || y!=UnionCity.CENTRE.getY()+6
				|| Math.abs(x-UnionCity.CENTRE.getX())>6 || z<2026 || z>2029) return false;
		for (int i=0;i<FLAGS.length;i++) if (state.is(FLAGS[i])) {
			var layers=new ListTag();
			layers.add(layer("gradient_up",i==2?"orange":"black"));
			layers.add(layer(SEALS[i],"white"));
			layers.add(layer("stripe_top","yellow"));
			tag.putString("id","minecraft:banner");
			tag.put("patterns",layers);
			return true;
		}
		return false;
	}

	private static CompoundTag layer(String pattern,String color) {
		var layer=new CompoundTag();
		layer.putString("pattern","minecraft:"+pattern);
		layer.putString("color",color);
		return layer;
	}
}
