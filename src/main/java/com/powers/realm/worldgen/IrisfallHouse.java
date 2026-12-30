package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The meeting house on the east shoulder of the south pass. The porch looks
 * out over a lower orchard, eight blocks below the meeting floor. */
public final class IrisfallHouse {
	private static final int X=60, Y=34, Z=338;
	private static final BlockPos CENTRE=new BlockPos(ColourKingdom.VIOLET.x()+X,RealmLandscape.FLOOR+Y,
			ColourKingdom.VIOLET.z()+Z);
	/** Top landing, facing north along the aisle. */
	public static final BlockPos ENTRY=CENTRE.south(13);
	/** The lectern itself, facing south. */
	public static final BlockPos LECTERN=CENTRE.offset(0,1,-8);
	/** Inlaid garden stone with a pink tulip just east. */
	public static final BlockPos GARDEN=CENTRE.offset(14,-8,22);

	static final Block OAK=Blocks.STRIPPED_DARK_OAK_WOOD;
	static final Block BARK=Blocks.DARK_OAK_WOOD;
	static final Block PLUM=Blocks.STRIPPED_CRIMSON_HYPHAE;
	static final Block PINK=Blocks.STRIPPED_CHERRY_WOOD;
	static final Block MILK=Blocks.STRIPPED_PALE_OAK_WOOD;
	static final Block PEARL=Blocks.PEARLESCENT_FROGLIGHT;
	static final int[] SIDES={-1,1};

	private IrisfallHouse() {}

	// Five flights with broad landings. Street height at Z362..364 is 1.
	static int road(int x) {
		return 1+Math.clamp(x-10,0,6)+Math.clamp(x-21,0,6)+Math.clamp(x-31,0,6)
				+Math.clamp(x-41,0,5)+Math.clamp(x-50,0,2);
	}

	static int walk(int z) {
		return Y-Math.clamp(z-Z-14,0,4)-Math.clamp(z-Z-20,0,4);
	}

	static boolean reserved(int x,int z) {
		return x>=6 && x<=98 && (z>=348 && z<=378 || x>=34 && z>=317 && z<348);
	}

	private static double bench(double from,int to,int distance,int feather) {
		double t=Math.clamp(distance/(double)feather,0,1);
		return to+(from-to)*t*t*(3-2*t);
	}

	// Feather each tread back into the surveyed ridge. Preserve the chalk
	// shelf at its foot and the outlying borough's first row to the south.
	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (c.index!=6 || !reserved(x,z)) return false;
		int u=x-X,v=z-Z;
		int house=Math.max(Math.abs(u)-15,Math.abs(v)-13);
		// The gravel turn meets the top landing at u=5. Keep that seam clear of wild grass.
		int orchard=Math.max(Math.max(5-u,u-28),Math.abs(v-23)-7);
		int avenue=Math.max(Math.abs(v-25)-3,x-X-1);
		int porch=Math.max(Math.abs(u)-4,Math.max(v-27,10-v));
		if (house>=8 && orchard>=8 && avenue>=9 && porch>=7) return false;
		double h=bench(wild,Y-1,house,8);
		h=bench(h,Y-8,orchard,8);
		h=bench(h,road(x),avenue,9);
		h=bench(h,walk(z),porch,7);
		int y=(int)Math.round(h);
		KingdomLandscape.hillside(c,6,x,z,y,seed,false);
		double wet=noise(x,z,6);
		c.put(x,y-1,z,Blocks.DIRT);
		c.put(x,y,z,wet<-.2 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
		if (house>0 && orchard>0 && avenue>0 && porch>0 && seed%6==0)
			c.put(x,y+1,z,wet>.32 ? Blocks.OXEYE_DAISY : wet<-.33 ? Blocks.FERN : Blocks.SHORT_GRASS);
		return true;
	}

	static void paint(KingdomCanvas site) {
		if (site.index!=6 || !site.near(6,324,90,370)) return;
		if (site.near(6,357,56,369)) IrisfallOrchard.avenue(new KingdomLot(site,0,0,0));
		var c=new KingdomCanvas(6,site.minX-X,site.minZ-Z,(x,y,z,s)->site.state(X+x,Y+y,Z+z,s));
		var p=new KingdomLot(c,0,0,0);
		if (p.near(-6,13,30,32)) IrisfallOrchard.garden(p);
		if (!p.near(-15,-14,15,14)) return;
		foundation(p);
		for (int s:SIDES) {
			side(p.at(9*s,0,s<0 ? 1 : 3));
			gable(p.at(0,10*s,s<0 ? 2 : 0),s>0);
		}
		IrisfallRafters.roof(p);
		readingBay(p.at(-9,3,1));
		hearth(p.at(9,3,3));
		IrisfallRafters.porch(p);
		IrisfallOrchard.pottingBench(p);
		IrisfallChamber.paint(p);
		IrisfallLoft.paint(p);
	}

	private static void foundation(KingdomLot p) {
		p.box(-10,-2,-11,10,-1,11,Blocks.TUFF_BRICKS);
		p.box(-10,0,-11,10,0,11,Blocks.POLISHED_TUFF);
		p.box(-9,0,-10,9,0,10,Blocks.DARK_OAK_PLANKS);
		p.box(-8,0,-9,8,0,9,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			p.box(5*s,0,-9,5*s,0,9,OAK);
			p.box(6*s,0,-9,6*s,0,9,Blocks.BIRCH_PLANKS);
			p.box(-5,0,6*s,5,0,6*s,OAK);
			p.box(-4,0,7*s,4,0,7*s,Blocks.CHERRY_PLANKS);
			p.box(-4,0,8*s,4,0,8*s,Blocks.DARK_OAK_PLANKS);
			for (int z=-10;z<=10;z+=5) {
				p.box(10*s,-1,z,10*s,1,z,Blocks.STONE_BRICKS);
				p.put(10*s,2,z,Blocks.CHISELED_STONE_BRICKS);
				p.box(10*s,3,z,10*s,6,z,BARK);
			}
		}
	}

	// Fanlights, deep window seats and braced posts between the roof ribs.
	private static void side(KingdomLot p) {
		p.box(-10,1,0,10,7,0,OAK);
		for (int i=-10;i<10;i+=5) {
			var bay=p.at(i,0,0);
			bay.box(1,1,0,4,2,0,PLUM);
			bay.box(1,3,0,4,5,0,Blocks.STAINED_GLASS.pink());
			bay.box(2,6,0,3,6,0,Blocks.STAINED_GLASS.magenta());
			bay.box(1,6,1,4,6,1,PINK);
			bay.box(1,1,1,4,1,1,Blocks.STONE_BRICKS);
			bay.box(1,2,1,4,2,1,Blocks.MOSS_BLOCK);
			bay.put(1,3,1,Blocks.FLOWERING_AZALEA_LEAVES);
			bay.put(2,3,1,i%2==0 ? Blocks.ALLIUM : Blocks.WHITE_TULIP);
			bay.put(3,3,1,Blocks.PINK_TULIP);
			bay.put(4,3,1,Blocks.AZALEA_LEAVES);
			for (int x=1;x<5;x++) bay.shutter(x,2,2,Blocks.CHERRY_TRAPDOOR);
			bay.corbel(1,5,1,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			bay.corbel(4,5,1,Blocks.DARK_OAK_STAIRS,Direction.EAST);
			bay.box(0,1,-1,0,7,-1,BARK);
			bay.box(1,2,-1,4,2,-1,Blocks.PALE_OAK_SLAB);
		}
	}

	private static void gable(KingdomLot p,boolean front) {
		p.box(-9,1,0,9,6,0,OAK);
		for (int x=-9;x<=9;x++) {
			int a=Math.abs(x), height=IrisfallRafters.height(a);
			Block b=a>=7 ? PLUM : a>=5 ? PINK : MILK;
			p.box(x,7,0,x,height-1,0,b);
			if (a==0 || a==5 || a==9) p.box(x,1,0,x,height-1,0,OAK);
		}
		p.box(-9,7,1,9,7,1,BARK);
		for (int s:SIDES) {
			p.box(3*s,1,1,3*s,12,1,OAK);
			p.box(8*s,1,1,8*s,7,1,BARK);
			p.box(5*s,1,0,7*s,6,0,Blocks.STAINED_GLASS.pink());
			p.box(6*s,2,0,6*s,5,0,Blocks.STAINED_GLASS.white());
			p.box(5*s,1,1,7*s,1,1,Blocks.STONE_BRICKS);
			p.box(5*s,2,1,7*s,2,1,Blocks.DARK_OAK_SLAB);
			p.box(5*s,6,1,7*s,6,1,PINK);
			for (int x:new int[]{4,8}) {
				p.box(x*s,-1,1,x*s,1,1,Blocks.TUFF_BRICKS);
				p.put(x*s,2,1,Blocks.CHISELED_TUFF_BRICKS);
				p.box(x*s,3,1,x*s,7,1,OAK);
				p.hanging(x*s,4,2);
				p.put(x*s,5,2,Blocks.DARK_OAK_PLANKS);
			}
			p.line(8*s,7,1,3*s,12,1,BARK);
			p.line(8*s,8,1,3*s,13,1,BARK);
			p.box(s,8,0,s*2,13,0,Blocks.STAINED_GLASS.pink());
			p.box(s,12,0,s,15,0,Blocks.STAINED_GLASS.magenta());
			p.line(3*s,12,1,0,15,1,OAK);
			p.box(s*4,8,0,s*5,9,0,Blocks.STAINED_GLASS.purple());
			p.put(s*4,10,0,Blocks.STAINED_GLASS.magenta());
		}
		p.box(0,8,0,0,14,0,Blocks.STAINED_GLASS.white());
		p.box(0,15,1,0,18,1,BARK);
		p.put(0,15,1,Blocks.CHISELED_QUARTZ_BLOCK);
		if (front) {
			p.box(-2,1,0,2,5,0,Blocks.AIR);
			p.box(-2,6,0,2,6,0,PINK);
			p.corbel(-2,5,0,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			p.corbel(2,5,0,Blocks.DARK_OAK_STAIRS,Direction.EAST);
		}
	}

	// A projecting west oriel, just wide enough for two readers.
	private static void readingBay(KingdomLot p) {
		p.box(-2,1,-1,2,5,1,Blocks.AIR);
		p.box(-3,-2,1,3,0,4,Blocks.TUFF_BRICKS);
		p.box(-3,1,1,3,2,4,PLUM);
		p.box(-2,1,-1,2,2,3,Blocks.AIR);
		p.box(-3,3,1,3,6,4,Blocks.STAINED_GLASS.pink());
		p.box(-2,3,1,2,6,3,Blocks.AIR);
		p.box(-3,7,1,3,7,4,OAK);
		for (int s:SIDES) {
			p.box(s*3,1,4,s*3,7,4,BARK);
			p.box(s*3,1,1,s*3,7,1,OAK);
			p.box(s,3,4,s,6,4,MILK);
			p.box(s*3,3,2,s*3,5,2,Blocks.STAINED_GLASS.white());
			p.stair(s,1,3,Blocks.CHERRY_STAIRS,Direction.SOUTH);
			p.put(s*2,1,3,Blocks.BOOKSHELF);
			p.put(s*2,2,3,s<0 ? Blocks.POTTED_ALLIUM : Blocks.LANTERN);
		}
		p.put(0,1,3,Blocks.CHERRY_SLAB);
		p.put(0,3,4,Blocks.STAINED_GLASS.white());
		IrisfallRafters.oriel(p);
	}

	private static void hearth(KingdomLot p) {
		p.box(-2,-2,0,2,7,3,Blocks.TUFF_BRICKS);
		p.box(-2,1,-1,2,5,-1,Blocks.AIR);
		p.box(-1,1,0,1,2,0,Blocks.SHROOMLIGHT);
		p.box(-1,1,-1,1,2,-1,Blocks.COPPER_GRATE.waxed().unaffected());
		p.box(-2,3,-1,2,3,-1,OAK);
		p.put(-1,4,-1,Blocks.POTTED_PINK_TULIP);
		p.put(2,4,-1,Blocks.LANTERN);
		p.put(0,4,0,Blocks.CHISELED_TUFF_BRICKS);
		p.box(-1,6,1,1,16,3,Blocks.STONE_BRICKS);
		p.box(-1,7,1,1,8,3,Blocks.MOSSY_STONE_BRICKS);
		for (int s:SIDES) {
			p.box(s,9,2,s,14,2,Blocks.POLISHED_ANDESITE);
			p.box(s*2,4,3,s*2,7,3,Blocks.COBBLESTONE_WALL);
			p.stair(s*2,8,3,Blocks.STONE_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			p.put(s,17,2,Blocks.BRICK_WALL);
		}
		p.box(-1,15,1,1,15,3,Blocks.TUFF_BRICKS);
		p.box(-1,16,1,1,16,3,Blocks.POLISHED_TUFF);
		p.put(0,17,2,Blocks.STONE_BRICK_SLAB);
	}
}
