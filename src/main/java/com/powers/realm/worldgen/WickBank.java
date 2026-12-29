package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The keeper's garden rises from the lodge road to a spring beneath an old oak.
 * d is distance north of Emberwatch. Keep the established birches on the west bank. */
final class WickBank {
	private WickBank() {}

	private static double ease(double t) {
		t=Math.clamp(t,0,1);
		return t*t*(3-2*t);
	}

	private static int tread(int d) {
		if (d<=305) return d<=298 ? 7 : d<=301 ? 8 : 9;
		if (d<=340) return 10;
		return d<=343 ? 11 : d<=346 ? 12 : d<=349 ? 13 : 14;
	}

	private static boolean path(int x,int d) {
		// The trail forks at the crest. The longer arm passes behind the fallen trunk.
		if (d>=347 && d<=355 && x>=-31 && x<=-23) return switch (d) {
			case 347 -> x>=-29;
			case 348 -> x==-29 || x==-23;
			case 349,350 -> x==-30 || x==-29 || x==-23;
			case 351 -> x<=-30 || x==-23;
			case 352 -> x==-31 || x==-23;
			case 353 -> x==-31 || x>=-24;
			case 354 -> x<=-29 || x>=-26 && x<=-24;
			default -> x>=-29 && x<=-26;
		};
		return Math.abs(x+29)<=1 && d<=310
				|| x>=-27 && x<=-15 && (d==307 || d==308)
				|| (x==-16 || x==-15) && d>=309 && d<=333
				|| x>=-20 && x<=-17 && (d==332 || d==333)
				|| (x==-20 || x==-19) && d>=334 && d<=351
				|| x>=-22 && x<=-21 && (d==350 || d==351);
	}

	private static int garden(int x,int d) {
		if (d>=347 && d<=355 && x>=-31 && x<=-23) return 14;
		if (d==346 && x>=-28 && x<=-23) return 13;
		if (path(x,d)) return tread(d);
		if (d<306) {
			double side=ease((Math.abs(x+29)-2)/6.);
			double blend=1-ease((d-296)/7.);
			return (int)Math.round(tread(d)+blend*(VaultRoad.rise(0,-x)-7)
					+side*(1-blend)*noise(x,d,5)*1.8);
		}
		if (d<=336) return 10;
		// A hollow for the spring between the two shoulders of the hill.
		double notch=Math.max(0,1-(x+31)*(x+31)/34.);
		double shelf=ease((d-338+noise(x,d,6)*3.4+noise(x,d,3)*1.9-notch*4)/13.);
		double clearing=ease((Math.hypot(x+27,d-352)-4)/5.);
		return (int)Math.round(10+shelf*(4+clearing*(noise(x,d,5)*2.5+noise(x,d,13)*2)));
	}

	private static int height(int x,int d,int wild) {
		double h=garden(x,d);
		// At the west retaining wall the roots belong to Ember Wood. Ease the other
		// slopes back to the main pass without flattening the road or the next ward.
		if (x<-41) {
			double west=VaultRoad.rise(0,-x)+EmberWood.bank(x+70,322-d);
			west+=(wild-west)*ease((d-350)/15.);
			h+=(west-h)*(-41-x)/3.;
		}
		double edge=Math.max((x+14)/8.,(d-356)/15.);
		return (int)Math.round(h+(wild-h)*ease(edge));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (x<-43 || x>-7 || z<-370 || z>-296) return false;
		int d=-z,y=height(x,d,wild);
		KingdomLandscape.hillside(c,0,x,z,y,seed,false);
		if (path(x,d)) {
			boolean stair=tread(d+1)>y;
			if (stair) {
				c.put(x,y,z,Blocks.COBBLESTONE);
				c.stair(x,y+1,z,seed%3==0 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			} else if (d<=310) {
				c.put(x,y,z,seed%7==0 ? Blocks.MOSSY_COBBLESTONE : seed%4==0 ? Blocks.ANDESITE : Blocks.COBBLESTONE);
			} else c.put(x,y,z,seed%6==0 ? Blocks.GRAVEL : seed%5==0 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
			return true;
		}
		if (x>=-41 && x<=-17 && d>=310 && d<=330) return true;
		if (d>=335 && d<=345 && x>=-37 && x<=-22 && spring(c,x,d,y,seed)) return true;
		double moss=noise(x,z,5)+.38*noise(x,z,2);
		if (x<-41 && d>=309 && d<=331) {
			c.box(x,10,z,x,y,z,moss<-.25 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			if (moss<-.32) c.put(x,y+1,z,seed%3==0 ? Blocks.FERN : Blocks.AZALEA_LEAVES);
		} else if (d>=343 && d<351 && x<-21 && (moss>.29 || x<-37 && moss>-.2)) {
			c.put(x,y-1,z,seed%3==0 ? Blocks.TUFF : Blocks.MOSSY_COBBLESTONE);
			c.put(x,y,z,Blocks.MOSS_BLOCK);
			if (seed%3==0) c.put(x,y+1,z,moss>.46 ? Blocks.AZALEA_LEAVES : Blocks.FERN);
		} else if (d>351 && moss<-.45) {
			c.put(x,y,z,seed%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE);
		} else {
			c.put(x,y,z,moss>.36 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if (seed%7<2 && (d<349 || Math.abs(x+27)>4))
				c.put(x,y+1,z,moss<-.38 ? Blocks.FERN : d>331 && moss>.35 ? Blocks.POPPY : Blocks.SHORT_GRASS);
		}
		return true;
	}

	// Low shelves meet the water rather than forming a raised ring around it.
	// w = submerged weed, L = lily. The three s clumps root beside permanent water.
	private static final String[] SHORE={
			".....b~bfg......",
			"..mfpw~w~~~fp...",
			".bgs~~~~~~w~m...",
			".pw~~~~~~~L~~sg.",
			".m~~~~~~~ww~mm..",
			"..~~w~~~~~~~wwp.",
			"..sw~L~~~~~~~m..",
			"..pw~~L~~~~~mm..",
			"...mgw~~~wwpbg..",
			"....pp~wmpp.....",
			".....gmp........"
	};

	private static boolean spring(KingdomCanvas c,int x,int d,int y,int seed) {
		char mark=SHORE[345-d].charAt(x+37);
		if (mark=='.') return false;
		c.box(x,10,-d,x,y,-d,Blocks.AIR);
		if (mark=='~' || mark=='w' || mark=='L') {
			int bed=mark=='w' ? 8 : Math.abs(x+30)+Math.abs(d-340)<=3 ? 6 : 7;
			c.put(x,bed,-d,seed%3==0 ? Blocks.CLAY : Blocks.GRAVEL);
			c.box(x,bed+1,-d,x,9,-d,Blocks.WATER);
			if (mark=='L') c.put(x,10,-d,Blocks.LILY_PAD);
			if (mark=='w') c.put(x,9,-d,Blocks.SEAGRASS);
			return true;
		}
		c.put(x,9,-d,mark=='p' ? Blocks.GRAVEL : mark=='s' ? Blocks.GRASS_BLOCK : Blocks.MOSS_BLOCK);
		switch (mark) {
			case 'p' -> c.state(x,10,-d,Blocks.STONE_BUTTON.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
					.setValue(BlockStateProperties.HORIZONTAL_FACING,seed%2==0 ? Direction.NORTH : Direction.WEST));
			case 'f' -> c.put(x,10,-d,Blocks.FERN);
			case 'm' -> c.put(x,10,-d,Blocks.MOSS_CARPET);
			case 's' -> c.box(x,10,-d,x,x==-34 ? 11 : 10,-d,Blocks.SUGAR_CANE);
			case 'g' -> c.put(x,10,-d,Blocks.SHORT_GRASS);
			case 'b' -> c.put(x,10,-d,Blocks.MOSSY_COBBLESTONE_SLAB);
		}
		return true;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(-43,-360,-10,-296)) return;
		if (c.near(-40,-309,-17,-296)) front(c);
		birch(c,-14,325,8);
		if (c.near(-41,-360,-12,-332)) {
			headwater(c);
			landing(c);
			oak(c);
			birch(c,-39,349,8);
			birch(c,-36,354,11);
			birch(c,-23,355,9);
			birch(c,-15,344,8);
			birch(c,-16,337,10);
			lookout(c);
		}
	}

	private static void headwater(KingdomCanvas c) {
		// A single recessed source drops into the deep channel between two outcrops.
		for (int x=-32;x<=-30;x++) {
			c.box(x,10,-347,x,12,-347,Blocks.TUFF);
			if (x==-31) continue;
			c.box(x,10,-346,x,12,-345,Blocks.MOSSY_COBBLESTONE);
			c.put(x,13,-346,x==-32 ? Blocks.AZALEA_LEAVES : Blocks.MOSS_CARPET);
			c.put(x,13,-345,Blocks.TUFF_SLAB);
		}
		c.put(-31,11,-346,Blocks.STONE);
		c.put(-31,12,-346,Blocks.WATER);
		c.put(-31,13,-346,Blocks.AIR);
		c.put(-30,14,-346,Blocks.AIR);
		for (int y=10;y<=12;y++) c.state(-31,y,-345,Blocks.WATER.defaultBlockState()
				.setValue(BlockStateProperties.LEVEL,8));
		c.put(-33,11,-346,Blocks.TUFF);
		c.put(-33,12,-346,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(-34,11,-345,Blocks.AZALEA_LEAVES);
		c.put(-29,12,-346,Blocks.MOSS_BLOCK);
		c.put(-29,13,-346,Blocks.FERN);
	}

	private static void landing(KingdomCanvas c) {
		// Flat stones from the glasshouse to the path, keeping the grass between them.
		for (int x=-27;x<=-21;x++) {
			int z=x==-27 || x==-26 ? -332 : -333;
			c.put(x,10,z,x%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COARSE_DIRT);
			c.put(x,11,z,Blocks.AIR);
		}
		c.put(-26,10,-333,Blocks.ANDESITE);
		c.put(-26,11,-333,Blocks.AIR);
		// The boatwright keeps a flower from the front garden on the end post.
		for (int x=-26;x<=-22;x++) for (int z=-340;z<=-339;z++) {
			c.put(x,10,z,x==-23 ? Blocks.OAK_SLAB : Blocks.SPRUCE_SLAB);
			c.put(x,11,z,Blocks.AIR);
		}
		c.box(-26,8,-340,-26,10,-340,Blocks.OAK_LOG);
		c.put(-26,11,-340,Blocks.POTTED_POPPY);
		c.box(-23,9,-339,-23,10,-339,Blocks.OAK_LOG);
		c.put(-23,11,-339,Blocks.CARPET.red());
		for (int z=-340;z<=-339;z++) {
			c.put(-21,10,z,Blocks.COARSE_DIRT);
			c.put(-21,11,z,Blocks.AIR);
		}
	}

	private static void front(KingdomCanvas c) {
		// Two threshold lights, then a break in the garden wall for the side walk.
		for (int x : new int[]{-31,-27}) {
			c.put(x,8,-297,Blocks.MOSSY_STONE_BRICKS);
			c.put(x,9,-297,Blocks.CHISELED_STONE_BRICKS);
			c.put(x,10,-297,Blocks.LANTERN);
		}
		for (int x=-39;x<=-19;x++) {
			if (x>=-31 && x<=-27) continue;
			int y=garden(x,304);
			c.put(x,y+1,-304,x%3==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
			boolean cap=x==-32 || x==-26 || x==-39 || x==-19;
			c.put(x,y+2,-304,cap ? Blocks.STONE_BRICK_SLAB : Blocks.OAK_LEAVES);
			if (x==-36 || x==-21) c.put(x,y+3,-304,Blocks.OAK_LEAVES);
		}
		rose(c,-34,307);
		rose(c,-25,306);
		rose(c,-22,302);
		for (int x : new int[]{-38,-36,-35,-24,-21,-20}) {
			int d=x<-30 ? 306+(x&1) : 301+(x&1);
			c.put(x,garden(x,d)+1,-d,Blocks.POPPY);
		}
	}

	private static void rose(KingdomCanvas c,int x,int d) {
		int y=garden(x,d);
		var rose=Blocks.ROSE_BUSH.defaultBlockState();
		c.put(x,y,-d,Blocks.GRASS_BLOCK);
		c.state(x,y+1,-d,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.LOWER));
		c.state(x,y+2,-d,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}

	private static void lookout(KingdomCanvas c) {
		// Two half steps from the dirt path to a stone flush with the inner landing.
		c.box(-28,14,-352,-24,14,-348,Blocks.ANDESITE);
		c.box(-28,15,-352,-24,15,-348,Blocks.POLISHED_ANDESITE_SLAB);
		c.box(-27,15,-351,-25,15,-349,Blocks.POLISHED_ANDESITE);
		c.put(-26,15,-350,Blocks.LODESTONE);
		// A fallen trunk on the crest leaves the view south open.
		var seat=Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		for (int x=-30;x<=-26;x++) c.state(x,15,-353,seat);
		c.put(-30,16,-353,Blocks.MOSS_CARPET);
		c.put(-25,15,-353,Blocks.OAK_LOG);
		c.put(-25,16,-353,Blocks.LANTERN);
		c.put(-22,11,-334,Blocks.MOSSY_COBBLESTONE);
		c.put(-22,12,-334,Blocks.LANTERN);
	}

	private static void birch(KingdomCanvas c,int x,int d,int h) {
		if (!c.near(x-2,-d-2,x+2,-d+2)) return;
		int y=garden(x,d);
		crown(c,x,y+h,-d,2,Blocks.BIRCH_LEAVES);
		c.put(x,y,-d,Blocks.GRASS_BLOCK);
		c.box(x,y+1,-d,x,y+h,-d,Blocks.BIRCH_LOG);
	}

	private static void oak(KingdomCanvas c) {
		if (!c.near(-41,-346,-29,-334)) return;
		// The heavy limb reaches over the shallow end. Smaller boughs lean back uphill.
		crown(c,-37,21,-340,3,Blocks.OAK_LEAVES);
		crown(c,-36,19,-343,3,Blocks.OAK_LEAVES);
		crown(c,-39,18,-338,2,Blocks.OAK_LEAVES);
		crown(c,-34,19,-338,3,Blocks.OAK_LEAVES);
		crown(c,-32,17,-339,2,Blocks.OAK_LEAVES);
		c.box(-37,11,-340,-37,21,-340,Blocks.OAK_LOG);
		c.box(-38,11,-340,-38,14,-340,Blocks.OAK_WOOD);
		c.box(-37,16,-340,-34,16,-340,Blocks.OAK_WOOD);
		c.box(-34,16,-340,-34,16,-339,Blocks.OAK_WOOD);
		c.box(-34,17,-339,-32,17,-339,Blocks.OAK_WOOD);
		c.box(-34,17,-339,-34,19,-339,Blocks.OAK_LOG);
		c.box(-37,18,-343,-37,18,-340,Blocks.OAK_WOOD);
		c.box(-39,17,-340,-37,17,-340,Blocks.OAK_WOOD);
		c.box(-39,17,-340,-39,17,-338,Blocks.OAK_WOOD);
		c.box(-32,15,-339,-32,16,-339,Blocks.IRON_CHAIN);
		c.state(-32,14,-339,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int r,Block leaf) {
		for (int i=-r;i<=r;i++) for (int j=-r;j<=r;j++) {
			int distance=i*i+j*j, curl=hash(x+i,z+j);
			if (distance>r*r+1 || distance>=r*r-1 && curl%5==0) continue;
			int drop=distance<=1 ? 2 : curl%2;
			int cap=distance<=1 ? 2 : distance<r*r-2 ? 1 : 0;
			c.box(x+i,y-drop,z+j,x+i,y+cap,z+j,leaf);
		}
	}
}
