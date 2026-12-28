package com.powers.realm.worldgen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;

import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

/** Fixed, local WorldEdit v3 selections. Read once, without block entities, commands or registry lookups.
 * The palettes fit into one byte per voxel in Sponge's X-Z-Y order. */
final class StoneAtlas {
	private StoneAtlas() {}

	private static final byte[] GRADIENT = read("wash",127,96,1,
			"polished_blackstone_bricks","deepslate_bricks","tuff_bricks","stone_bricks",
			"andesite","polished_andesite","calcite","smooth_quartz");
	private static final byte[] NEEDLES = read("needles",81,81,49,"air","stone");

	private static final byte[] OUTCROP = read("escarpment",111,53,39,"air","stone");
	private static final byte[] LANCET = read("lancets",19,33,7,"air","polished_blackstone_bricks",
			"gilded_blackstone","sea_lantern","cyan_stained_glass","deepslate_tiles",
			"blue_stained_glass","chiseled_deepslate","pearlescent_froglight[axis=y]");

	static boolean shelf(int u,int y,int v) {
		return OUTCROP[(y*39+v)*111+u]!=0;
	}

	static int lancet(int u,int y,int depth) {
		return LANCET[(y*7+depth)*19+u];
	}

	private static final byte[] HOURS = read("hours",35,39,9,"air","tuff_bricks","smooth_sandstone",
			"polished_blackstone_bricks","polished_andesite","dark_oak_wood[axis=y]","chiseled_stone_bricks",
			"stone_bricks","sea_lantern","deepslate_tiles","gilded_blackstone","gold_block");

	static int clock(int x,int y,int depth) {
		return HOURS[(y*9+depth)*35+x];
	}

	private static final byte[] OCELLUS = read("ocellus",41,41,5,
			"air","polished_blackstone_bricks","gilded_blackstone","chiseled_deepslate",
			"polished_blackstone","pearlescent_froglight[axis=y]","red_stained_glass",
			"black_stained_glass","orange_stained_glass","deepslate_tiles","shroomlight");

	static int window(int x,int y,int depth) {
		return OCELLUS[(y*5+depth)*41+x];
	}

	private static byte[] read(String name,int width,int height,int length,String... blocks) {
		try (var input=StoneAtlas.class.getResourceAsStream("/masonry/"+name+".schem")) {
			if(input==null) throw new IOException("Missing selection "+name);
			var tag=NbtIo.readCompressed(input,NbtAccounter.create(2_000_000)).getCompoundOrEmpty("Schematic");
			if(tag.getIntOr("Version",0)!=3 || tag.getIntOr("Width",0)!=width ||
					tag.getIntOr("Length",0)!=length || tag.getIntOr("Height",0)!=height)
				throw new IOException("Unexpected dimensions for "+name);
			var data=tag.getCompoundOrEmpty("Blocks");
			var palette=data.getCompoundOrEmpty("Palette");
			byte[] ids=new byte[128];
			Arrays.fill(ids,(byte)-1);
			for(byte i=0;i<blocks.length;i++) {
				int entry=palette.getIntOr("minecraft:"+blocks[i],-1);
				if(entry<0 || entry>=ids.length || ids[entry]!=-1) throw new IOException("Unexpected "+name+" palette");
				ids[entry]=i;
			}
			byte[] voxels=data.getByteArray("Data").orElseThrow(()->new IOException("No block data"));
			if(voxels.length!=width*height*length) throw new IOException("Broken selection "+name);
			for(int i=0;i<voxels.length;i++) {
				int id=voxels[i];
				if(id<0 || ids[id]<0) throw new IOException("Unknown material in "+name);
				voxels[i]=ids[id];
			}
			return voxels;
		} catch(IOException e) {
			throw new UncheckedIOException("Reading "+name,e);
		}
	}

	static boolean rock(int u,int y,int v) {
		return NEEDLES[(y*49+v)*81+u]!=0;
	}

	// Fold at the edges rather than breaking the wash at the corner of a buttress.
	static int tone(int x,int y,int z) {
		int u=Math.abs(Math.floorMod(x+z+63,252)-126);
		return GRADIENT[Math.clamp(y,0,95)*127+u];
	}
}
