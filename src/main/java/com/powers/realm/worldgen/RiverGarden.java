package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.core.Direction.NORTH;

/** The boatmen keep a reed bed on each bend. Above them, the potters raise
 * young azaleas in the shade beside the ferry stair and the old watch. */
final class RiverGarden {
	private RiverGarden() {}

	static void paint(KingdomCanvas c) {
		if (c.near(306,319,365,391)) banks(c);
		if (c.near(322,289,350,311)) shoulders(c);
		if (c.near(317,256,355,288)) yard(c);
		if (c.near(290,267,300,282)) nursery(c);
	}

	// Each cut starts on a dry lip and goes out into the river. Leave open
	// stretches between them where the current washes the bank down to stone.
	private static void banks(KingdomCanvas c) {
		if (c.near(306,319,332,390)) {
			shore(c,307,320,1,"fm");
			shore(c,307,321,1,"bsl");
			shore(c,307,322,1,"rsw");
			shore(c,307,323,1,"bb");
			shore(c,307,324,1,"mw");
			shore(c,307,325,1,"w");

			shore(c,312,334,1,"m");
			shore(c,313,335,1,"fbw");
			shore(c,314,336,1,"fsl");
			shore(c,315,337,1,"mswl");
			shore(c,316,338,1,"bsw");
			shore(c,317,339,1,"rw");
			shore(c,319,340,1,"b");

			shore(c,328,345,1,"m");
			shore(c,328,346,1,"fmw");
			shore(c,329,347,1,"rsl");
			shore(c,329,348,1,"bsw");
			shore(c,329,349,1,"sw");
			shore(c,329,350,1,"bl");
			shore(c,329,351,1,"w");

			shore(c,327,359,1,"bw");
			shore(c,327,360,1,"rb");
			shore(c,326,361,1,"fbmw");
			shore(c,326,362,1,"mswl");
			shore(c,325,363,1,"sl");
			shore(c,325,364,1,"w");

			shore(c,323,373,1,"f");
			shore(c,323,374,1,"bm");
			shore(c,323,375,1,"rfsw");
			shore(c,323,376,1,"bbswl");
			shore(c,324,377,1,"sw");
			shore(c,324,378,1,"mw");
			shore(c,324,379,1,"w");
			shore(c,324,386,1,"w");
			shore(c,324,387,1,"sl");
			shore(c,324,388,1,"fswl");
			shore(c,325,389,1,"mw");
		}
		if (c.near(341,324,365,391)) {
			shore(c,363,326,-1,"mw");
			shore(c,363,327,-1,"fsl");
			shore(c,362,328,-1,"bsw");
			shore(c,362,329,-1,"rbf");
			shore(c,362,330,-1,"bm");
			shore(c,361,331,-1,"w");

			shore(c,350,340,-1,"bw");
			shore(c,349,341,-1,"b");
			shore(c,349,342,-1,"fbw");
			shore(c,350,343,-1,"rfsl");
			shore(c,350,344,-1,"mmsw");
			shore(c,350,345,-1,"bswl");
			shore(c,350,346,-1,"mw");
			shore(c,349,347,-1,"w");

			shore(c,347,354,-1,"m");
			shore(c,347,355,-1,"mb");
			shore(c,347,356,-1,"rsw");
			shore(c,346,357,-1,"sll");
			shore(c,346,358,-1,"sw");
			shore(c,345,359,-1,"bw");

			shore(c,345,365,-1,"bl");
			shore(c,345,366,-1,"rfw");
			shore(c,345,367,-1,"mmsl");
			shore(c,345,368,-1,"bsw");
			shore(c,345,369,-1,"sw");
			shore(c,345,370,-1,"bl");
			shore(c,345,371,-1,"w");
			shore(c,346,380,-1,"f");
			shore(c,346,381,-1,"rb");
			shore(c,345,382,-1,"bmw");
			shore(c,345,383,-1,"fsl");
			shore(c,345,384,-1,"bsw");
			shore(c,344,385,-1,"w");
		}
	}

	private static void shore(KingdomCanvas c,int x,int z,int side,String row) {
		if (!c.near(x-4,z,x+4,z)) return;
		for (int i=0;i<row.length();i++,x+=side) {
			if (!c.near(x,z,x,z)) continue;
			int ground=CanopyRiver.surface(x,z,0);
			if (ground<1) c.box(x,ground,z,x,1,z,Blocks.CLAY);
			else c.put(x,1,z,Blocks.CLAY);
			if (ground>=2) c.box(x,3,z,x,ground+1,z,Blocks.AIR);
			char mark=row.charAt(i);
			Block base=switch (mark) {
				case 'r','b' -> Blocks.ANDESITE;
				case 'l' -> Blocks.WATER;
				case 'w' -> Blocks.SEAGRASS;
				case 's' -> Blocks.GRASS_BLOCK;
				default -> Blocks.MOSS_BLOCK;
			};
			c.put(x,2,z,base);
			switch (mark) {
				case 's' -> c.box(x,3,z,x,Math.floorMod(z,3)+3,z,Blocks.SUGAR_CANE);
				case 'l' -> c.put(x,3,z,Blocks.LILY_PAD);
				case 'f' -> c.put(x,3,z,Blocks.FERN);
				case 'm' -> c.put(x,3,z,Blocks.MOSS_CARPET);
				case 'b' -> c.put(x,3,z,Blocks.MOSSY_COBBLESTONE_SLAB);
				case 'r' -> c.put(x,3,z,Blocks.MOSSY_COBBLESTONE);
			}
		}
	}

	private static void shoulders(KingdomCanvas c) {
		// The lower stone toe wraps around the narrow spit to the first lamps.
		bed(c,331,3,310,"bfm");
		bed(c,339,3,310,"fm");
		bed(c,331,4,309,"mf");
		bed(c,340,4,309,"bh");
		bed(c,330,5,308,"bch");
		bed(c,340,6,308,"hlb");
		bed(c,330,6,307,"hfma");
		bed(c,339,6,307,"fhf");
		bed(c,330,7,306,"hAf");
		bed(c,339,7,306,"m.hb");
		bed(c,331,8,305,"clb");
		bed(c,339,8,305,"b.ch");
		bed(c,330,9,304,"bfh");
		bed(c,340,9,304,"hh");
		bed(c,342,8,304,"b");

		// A fork of the old western oak holds two nursery terraces together.
		bed(c,324,5,303,"lfh");
		bed(c,325,6,302,"hr");
		bed(c,324,7,301,"al");
		bed(c,325,8,300,"hhf");
		bed(c,323,10,299,"fh");
		bed(c,324,12,298,"br");
		bed(c,322,15,297,"mh");
		bed(c,327,8,303,"br");
		bed(c,329,10,303,"hhfmc");
		bed(c,328,10,302,"ah");
		bed(c,330,11,302,"rbb");
		bed(c,328,11,301,"hof");
		bed(c,329,12,300,"oohf");
		bed(c,328,13,299,"oh");
		bed(c,327,14,298,"o");
		bed(c,330,15,298,"mfh");
		bed(c,329,16,297,"fah");
		bed(c,328,16,296,"bmfh");
		bed(c,331,17,295,"brl");
		bed(c,330,18,294,"ahc");
		bed(c,328,19,293,"hfmm");
		bed(c,330,20,291,"fc");
		// The east side has an older, deeper pocket of white flowers.
		bed(c,345,5,303,"rbh");
		bed(c,345,7,302,"hf");
		bed(c,345,9,301,"ahm");
		bed(c,345,10,300,"mh");
		bed(c,345,11,299,"la");
		bed(c,344,13,298,"ff");
		bed(c,345,13,297,"hm");
		bed(c,339,9,303,"hfr");
		bed(c,341,10,302,"ffhm");
		bed(c,340,12,301,"almh");
		bed(c,339,12,300,"fcl");
		bed(c,341,14,299,"brbf");
		bed(c,340,15,298,"lhm");
		bed(c,339,16,297,"mflo");
		bed(c,342,16,296,"hoo");
		bed(c,344,16,295,"oo");
		bed(c,340,17,295,"mff");
		bed(c,340,18,294,"ahh");
		bed(c,339,19,293,"llmh");
		bed(c,341,19,292,"fh");
		bed(c,340,20,290,"mhfc");
	}

	// Each row shares a level. 'o' is an exposed root and 'r' or 'b' the broken retaining lip.
	private static void bed(KingdomCanvas c,int x,int y,int z,String row) {
		if (!c.near(x,z,x+row.length()-1,z)) return;
		for (int i=0;i<row.length();i++,x++) {
			char mark=row.charAt(i);
			if (mark=='.' || !c.near(x,z,x,z)) continue;
			int ground=CanopyRiver.surface(x,z,0);
			if (ground>=y) c.box(x,y+1,z,x,ground+1,z,Blocks.AIR);
			if (ground<y-2) c.box(x,ground,z,x,y-2,z,Blocks.TUFF);
			boolean rock=mark=='b' || mark=='r';
			c.put(x,y-1,z,rock || y<11?Blocks.MOSSY_COBBLESTONE:Blocks.ROOTED_DIRT);
			c.put(x,y,z,rock?Blocks.MOSSY_STONE_BRICKS:mark=='o'?Blocks.OAK_WOOD:Blocks.MOSS_BLOCK);
			if (mark=='A') c.put(x,y+2,z,Blocks.FLOWERING_AZALEA_LEAVES);
			Block plant=switch (mark) {
				case 'r' -> Blocks.MOSS_CARPET;
				case 'b' -> Blocks.MOSSY_STONE_BRICK_SLAB;
				case 'h','A' -> Blocks.AZALEA_LEAVES;
				case 'a' -> Blocks.FLOWERING_AZALEA_LEAVES;
				case 'f' -> Blocks.FERN;
				case 'c' -> Blocks.CORNFLOWER;
				case 'l' -> Blocks.OXEYE_DAISY;
				case 'm' -> Blocks.MOSS_CARPET;
				default -> Blocks.AIR;
			};
			c.put(x,y+1,z,plant);
		}
	}

	private static void yard(KingdomCanvas c) {
		// A turn off the low road to a shaded, south-facing seat. The outer
		// post still carries a hanging lamp and the inner one is overgrown.
		c.box(321,20,275,321,20,278,Blocks.DIRT_PATH);
		c.box(320,20,278,320,20,282,Blocks.DIRT_PATH);
		c.put(321,20,278,Blocks.ANDESITE);
		c.box(321,20,282,324,20,282,Blocks.GRAVEL);
		c.put(322,20,283,Blocks.DIRT_PATH);
		c.put(324,20,283,Blocks.ROOTED_DIRT);
		bed(c,318,20,276,"lf");
		bed(c,322,20,277,"fahb");
		bed(c,323,21,278,"mhfc");
		bed(c,318,20,279,"cf");
		bed(c,322,21,279,"ahlhf");
		bed(c,321,20,280,"hAhhf");
		bed(c,326,20,280,"hl");
		bed(c,326,20,281,"fb");
		for (int x=321;x<=325;x++) {
			if (x==321 || x==325) c.box(x,20,281,x,24,281,Blocks.DARK_OAK_LOG);
			else c.stair(x,21,281,Blocks.SPRUCE_STAIRS,NORTH);
			c.put(x,25,281,Blocks.STRIPPED_SPRUCE_WOOD);
			c.put(x,25,282,Blocks.SPRUCE_SLAB);
			if (x!=324) c.put(x,26,281,x==322?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
		}
		c.state(321,24,282,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		c.box(325,23,282,325,25,282,Blocks.AZALEA_LEAVES);
		c.put(326,24,281,Blocks.FLOWERING_AZALEA_LEAVES);
		bed(c,318,20,284,"mah");
		bed(c,319,20,285,"hcb");
		bed(c,325,20,285,"rfhl");
		bed(c,326,20,286,"hAfhm");
		bed(c,327,20,287,"b.hcf");
		bed(c,331,20,285,"mf");
		bed(c,332,20,284,"cl");

		// A shallow clay-lined pool off the old root on the far side of the stairs.
		for (int z=281;z<=285;z++) {
			int first=switch (z) {case 281 -> 346; case 282,285 -> 344; default -> 343;};
			int last=switch (z) {case 281,284 -> 348; case 285 -> 346; default -> 349;};
			for (int x=first;x<=last;x++) {
				c.put(x,19,z,Blocks.CLAY);
				c.put(x,20,z,(z==282 && x==348 || z==284 && x==344)?Blocks.SEAGRASS:Blocks.WATER);
			}
		}
		c.put(346,21,281,Blocks.LILY_PAD);
		c.put(347,21,282,Blocks.LILY_PAD);
		c.put(343,21,284,Blocks.LILY_PAD);
		bed(c,343,20,280,"rahhfb");
		bed(c,343,20,281,"blf");
		bed(c,349,21,281,"bAh");
		bed(c,350,21,282,"hf");
		bed(c,350,20,283,"rhcf");
		bed(c,349,20,284,"brl");
		bed(c,347,20,285,"fhf");
		bed(c,344,20,286,"lhrb");
		bed(c,342,20,287,"bm");
		bed(c,340,20,284,"cb");
		c.put(342,20,282,Blocks.ROOTED_DIRT);
		c.put(342,20,283,Blocks.STRIPPED_OAK_WOOD);
		c.put(342,21,283,Blocks.WATER_CAULDRON);
		c.put(341,20,282,Blocks.DIRT_PATH);
		c.put(340,20,282,Blocks.GRAVEL);
		c.put(340,20,281,Blocks.DIRT_PATH);
		c.put(339,20,281,Blocks.ANDESITE);

		// Small drifts at the back of the watch blend the bare cut into the trees.
		bed(c,319,20,267,"fhh");
		bed(c,320,21,266,"hahl");
		bed(c,322,21,265,"rmfh");
		bed(c,325,20,266,"lf");
		bed(c,327,20,262,"brhm");
		bed(c,329,20,261,"fch");
		bed(c,350,20,259,"hhm");
		bed(c,351,21,260,"ahf");
		bed(c,353,20,261,"ch");
	}

	private static void nursery(KingdomCanvas c) {
		// Young cuttings waiting for the ferry. Keep the soil and pots off the through road.
		bed(c,293,16,267,"blfh");
		bed(c,294,16,268,"hahhc");
		bed(c,296,16,269,"mfl");
		bed(c,291,16,270,"fh");
		bed(c,295,16,270,"bl");
		c.box(294,16,277,298,16,277,Blocks.ROOTED_DIRT);
		c.put(296,16,276,Blocks.DIRT_PATH);
		c.put(297,16,276,Blocks.GRAVEL);
		c.box(295,17,278,298,17,278,Blocks.STRIPPED_SPRUCE_WOOD);
		c.put(294,17,278,Blocks.COMPOSTER);
		c.put(295,18,278,Blocks.POTTED_OAK_SAPLING);
		c.put(297,18,278,Blocks.POTTED_FERN);
		c.put(298,18,278,Blocks.LANTERN);
		bed(c,295,16,279,"lfha");
		bed(c,299,17,278,"lh");
		bed(c,299,17,279,"Ah");
		bed(c,296,16,280,"lhbr");
		bed(c,296,16,281,"ff");
	}
}
