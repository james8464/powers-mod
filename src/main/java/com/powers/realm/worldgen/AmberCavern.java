package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A collapsed quarry under the north lane. All heights in the cut are absolute.
 * The centre of the shaft is (872, -4572), with east towards the harbour. */
final class AmberCavern {
	private static final Block STRAP = Blocks.CUT_COPPER.waxed().weathered();
	private static final Block RIVET = Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block[] ROCK = {Blocks.BLACKSTONE, Blocks.SMOOTH_BASALT, Blocks.DEEPSLATE,
			Blocks.TUFF, Blocks.ANDESITE, Blocks.STONE, Blocks.DIORITE, Blocks.CALCITE};

	private AmberCavern() {}

	static boolean reserved(int x,int z) {
		return x>=-318 && x<=-262 && z>=-388 && z<=-326;
	}

	private static double ease(double n) {
		double t=Math.clamp(n,0,1);
		return t*t*(3-2*t);
	}

	// The avenue and wild country supply different shoulders. Blend each in place
	// so the rear gardens, the old cove and the tall northern ridge stay intact.
	static int rim(int x,int z,int original) {
		x+=288;
		z+=356;
		if (x<=-31 || x>=15 || z<=-32 || z>=31) return original;
		double distance=Math.hypot(x+2,z*.93);
		double edge=ease((31-distance)/11)*ease((15-x)/5)*ease((31-z)/6);
		double ledge=24+.16*(15-z)+noise(x,z,7)*3.6+Quarry.relief(1,x,z)*4;
		double height=original+(ledge-original)*edge;
		if (z>=14) {
			double trail=ease((9-Math.abs(x-8))/7.)*ease((z-14)/4.);
			height+=(12+Math.clamp(31-z,0,12)-height)*trail;
		}
		return (int)Math.round(height);
	}

	static void paint(KingdomCanvas land) {
		if (!land.near(-312,-382,-208,-326)) return;
		var c=new KingdomCanvas(1,land.minX+288,land.minZ+356,
				(x,y,z,state)->land.state(x-288,y-64,z-356,state));
		if (c.near(-24,-24,19,30)) shaft(c);
		if (c.near(6,-26,80,31)) galleries(c);
		if (c.near(-16,-15,15,30)) {
			flights(c);
			furnace(c);
		}
		if (c.near(6,-26,47,25)) service(c);
		if (c.near(7,-6,14,11)) VineDescent.paint(c);
		BrokenSpan.paint(c);
		if (c.near(45,10,80,31)) AmberVault.paint(c);
	}

	// Offset bedding and two undercuts, deeper on the west. The top is open to
	// the sky. Fill the flanks from the same WorldEdit wash as the harbour cliff.
	private static void shaft(KingdomCanvas c) {
		for (int x=Math.max(-24,c.minX);x<=Math.min(17,c.minX+15);x++)
			for (int z=Math.max(-24,c.minZ);z<=Math.min(23,c.minZ+15);z++) {
				double radius=Math.hypot(x+1.7,z*.94);
				if (radius>24) continue;
				double notch=noise(x,z,6)*1.65+noise(x+8,z,3)*.8+Quarry.relief(1,x,z)*1.85;
				double lip=radius-15.6+notch+Math.max(0,x-10)*.9;
				int fault=(int)(noise(x,z,12)*7+noise(x-13,z,4)*2);
				scree(c,x,z,lip,fault);
				int bottom=41+(int)Math.floor(1.25+noise(x,z,4)*1.3+Math.max(0,radius-10)*.45);
				for (int y=bottom-2;y<=86;y++) {
					double cut=lip+(y-85)*.018;
					cut+=(noise(x+z,y,5)*1.9+noise(x-z,y,3)*.72)*Math.min(1,(86-y)/4.);
					int band=y+fault;
					if (band>=58 && band<=61 || band>=73 && band<=74) cut+=1.4;
					if (cut>3.25) continue;
					if (cut<0 && y>bottom) {
						c.put(x,y,z,Blocks.AIR);
						continue;
					}
					int index=StoneAtlas.tone(x+fault,2*band-79,z);
					Block stone=ROCK[index];
					if (band==64 || band==65) stone=noise(x,z,6)>.42 ? Blocks.CALCITE : Blocks.DRIPSTONE_BLOCK;
					if (band>=76 && band<=78) stone=noise(x,z,3)<-.2 ? Blocks.TERRACOTTA : Blocks.RED_SANDSTONE;
					if (y>=79 && band>81) stone=band<=84 ? Blocks.CALCITE :
							noise(x+y,z,4)<-.12 ? Blocks.GRANITE : Blocks.DRIPSTONE_BLOCK;
					if (cut<0 && y==bottom && y>43) stone=Blocks.TUFF;
					c.put(x,y,z,stone);
				}
			}
		// Seepage fans above the dry shelves, out of reach of the fire.
		vines(c,-6,78,-10,11);
		vines(c,10,71,-4,15);
		vines(c,-9,65,5,8);
	}

	// The abandoned benches step into the terracotta as the seams rise.
	private static void scree(KingdomCanvas c,int x,int z,double lip,int fault) {
		if (lip<0) {
			c.box(x,87,z,x,165,z,Blocks.AIR);
			return;
		}
		if (lip>7 || z>21 || x>13) return;
		double crack=noise(x-5,z+1,4)+.45*noise(x,z,2);
		int edge=86+(int)Math.max(0,Math.round(1.6*lip+crack*2.3+.21*fault));
		c.box(x,edge+1,z,x,152,z,Blocks.AIR);
		if (lip>3.2) return;
		for (int y=86;y<=edge;y++) {
			int band=y-86+Math.floorDiv(fault,3);
			Block rock=band<=1 ? Blocks.DRIPSTONE_BLOCK : band<=3 ? Blocks.TERRACOTTA : Blocks.RED_SANDSTONE;
			if (crack<-.23) rock=band>2 ? Blocks.GRANITE : Blocks.TUFF;
			else if (crack>.43) rock=band<=2 ? Blocks.SANDSTONE : Blocks.SMOOTH_RED_SANDSTONE;
			c.put(x,y,z,rock);
		}
		int seed=hash(x,z);
		if (crack<-.16 && seed%9<6) {
			c.put(x,edge,z,Blocks.COARSE_DIRT);
			if (seed%9==2) c.put(x,edge+1,z,Blocks.DEAD_BUSH);
		} else if (seed%7<2) {
			c.put(x,edge+1,z,crack>0 ? Blocks.RED_SANDSTONE_SLAB : Blocks.GRANITE_SLAB);
		}
	}

	private static void vines(KingdomCanvas c,int x,int y,int z,int drop) {
		for (int a=-2;a<=2;a++) {
			int length=drop-Math.abs(a)*3+(hash(x+a,z)%3);
			int tip=y-length;
			int reach=10-Math.abs(a), dx=Math.abs(x)>Math.abs(z) ? Integer.signum(x) : 0;
			int dz=dx==0 ? Integer.signum(z) : 0;
			int start=x+a*dz, row=z+a*dx;
			for (int i=0;i<=reach;i++) {
				int h=y+(i+1)/3;
				c.box(start+i*dx,h,row+i*dz,start+i*dx,h+1,row+i*dz,i<2?Blocks.MOSS_BLOCK:Blocks.TUFF);
			}
			for (int h=y-1;h>tip;h--) c.state(start,h,row,Blocks.CAVE_VINES_PLANT.defaultBlockState()
					.setValue(BlockStateProperties.BERRIES,h==y-2 || (h+2*a)%6==0));
			c.state(start,tip,row,Blocks.CAVE_VINES.defaultBlockState()
					.setValue(BlockStateProperties.AGE_25,25).setValue(BlockStateProperties.BERRIES,true));
		}
	}

	private static void deck(KingdomCanvas c,int x,int y,int z,int endX,int endZ) {
		c.box(x,y-1,z,endX,y-1,endZ,Blocks.TUFF_BRICKS);
		c.box(x,y,z,endX,y,endZ,Blocks.POLISHED_TUFF);
		c.box(x,y+1,z,endX,y+4,endZ,Blocks.AIR);
	}

	// Three-wide treads, low parapets and lamps by the turns.
	private static void flight(KingdomCanvas c,int x,int y,int z,Direction down,int count) {
		int dx=down.getStepX(),dz=down.getStepZ();
		for (int i=0;i<count;i++,x+=dx,z+=dz,y--) {
			for (int j=-1;j<=1;j++) {
				int a=x-dz*j,b=z+dx*j;
				c.box(a,y+1,b,a,y+4,b,Blocks.AIR);
				c.box(a,y-2,b,a,y-1,b,j==0 ? Blocks.TUFF_BRICKS : Blocks.DEEPSLATE_BRICKS);
				c.stair(a,y,b,y>=70 ? Blocks.STONE_BRICK_STAIRS : Blocks.TUFF_BRICK_STAIRS,down.getOpposite());
			}
			int a=x-2*dz,b=z+2*dx;
			c.box(a,y-2,b,a,y,b,Blocks.TUFF_BRICKS);
			if (i%5==2) c.line(a,y-2,b,x+6*dz,y-5,z-6*dx,Blocks.POLISHED_BASALT);
			if (i==1 || i==count-3) {
				c.put(a,y+1,b,y>68 ? STRAP : Blocks.CHISELED_TUFF_BRICKS);
				c.put(a,y+2,b,Blocks.LANTERN);
			} else {
				c.put(a,y+1,b,i%4==0 ? Blocks.POLISHED_TUFF_WALL : Blocks.TUFF_BRICK_WALL);
				if (count>14 && i==9) c.put(a,y,b,Blocks.OCHRE_FROGLIGHT);
			}
		}
	}

	private static void flights(KingdomCanvas c) {
		// Access from the rear walk of Orange Avenue.
		for (int z=30;z>=19;z--) {
			int y=107-z;
			for (int x=7;x<=9;x++) {
				c.box(x,y-3,z,x,y-1,z,Blocks.STONE_BRICKS);
				c.stair(x,y,z,Blocks.ANDESITE_STAIRS,Direction.NORTH);
				c.box(x,y+1,z,x,103,z,Blocks.AIR);
			}
			for (int x:new int[]{6,10}) {
				c.put(x,y,z,Blocks.POLISHED_ANDESITE);
				if (z==29 || z==21) {
					c.put(x,y+1,z,Blocks.CUT_RED_SANDSTONE);
					c.put(x,y+2,z,Blocks.LANTERN);
				}
			}
		}
		deck(c,5,88,12,10,18);
		deck(c,-14,74,11,-10,14);
		deck(c,-14,55,-13,-9,-9);
		deck(c,4,43,-13,10,-9);
		flight(c,4,88,13,Direction.WEST,14);
		flight(c,-12,74,10,Direction.NORTH,19);
		flight(c,-8,55,-11,Direction.EAST,12);
		// The headframe is anchored to the eastern cheek, above the first landing.
		for (int z:new int[]{12,17}) {
			c.box(11,83,z,11,96,z,Blocks.STRIPPED_SPRUCE_WOOD);
			c.box(11,85,z,11,89,z,Blocks.CHISELED_TUFF_BRICKS);
			c.box(4,96,z,12,96,z,Blocks.DARK_OAK_WOOD);
			c.line(7,95,z,10,92,z,Blocks.SPRUCE_WOOD);
			c.put(4,95,z,STRAP);
		}
		c.box(4,96,8,4,96,17,Blocks.DARK_OAK_WOOD);
		hoist(c);
	}

	// Two axle blocks carry the return chain over the boom. The brake drum
	// at the rear of the deck and the ore cradle hang from opposite ends.
	private static void hoist(KingdomCanvas c) {
		var drum=Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		for (int z:new int[]{9,16}) {
			for (int x=3;x<=5;x++) c.state(x,97,z,drum);
			for (int x:new int[]{3,5}) {
				c.put(x,96,z,STRAP);
				c.put(x,97,z,Blocks.CHISELED_COPPER.waxed().exposed());
			}
		}
		for (int z=9;z<=16;z++) c.state(4,98,z,Blocks.IRON_CHAIN.defaultBlockState()
				.setValue(BlockStateProperties.AXIS,Direction.Axis.Z));
		c.box(4,86,8,4,97,8,Blocks.IRON_CHAIN);
		c.box(4,91,17,4,97,17,Blocks.IRON_CHAIN);
		c.box(4,88,16,5,89,18,Blocks.SPRUCE_PLANKS);
		for (int x=3;x<=5;x++) c.state(x,90,17,drum);
		c.put(3,89,17,Blocks.DARK_OAK_WOOD);
		c.put(5,91,17,Blocks.GRINDSTONE);
		c.put(6,89,17,Blocks.BARREL);
		c.put(6,90,17,Blocks.LANTERN);
		c.put(10,89,15,Blocks.STONECUTTER);
		c.put(10,89,16,Blocks.RAW_COPPER_BLOCK);
		c.put(4,96,17,STRAP);
		c.put(4,96,8,STRAP);
		c.box(3,85,8,5,85,8,RIVET);
		for (int x:new int[]{3,5}) c.box(x,82,8,x,84,8,Blocks.IRON_CHAIN);
		c.box(3,81,7,5,81,9,Blocks.COPPER_GRATE.waxed().exposed());
		c.put(4,82,8,Blocks.RAW_COPPER_BLOCK);
		c.put(4,80,8,Blocks.OCHRE_FROGLIGHT);
	}

	private static void furnace(KingdomCanvas c) {
		// Even the containment ring and bottom are inside one chunk. No fluid
		// edge can open into the void or a previously explored neighbouring tile.
		c.box(-7,38,-3,6,40,11,Blocks.BLACKSTONE);
		for (int x=-6;x<=5;x++) for (int z=-2;z<=10;z++) {
			boolean lava=Math.hypot(x+.4,(z-4)*.86)<5.86+noise(x,z,3)*.8;
			c.put(x,40,z,lava ? Blocks.LAVA : Blocks.BASALT);
			c.box(x,41,z,x,46,z,Blocks.AIR);
		}
		// The dry causeway and basalt teeth face south across three short jumps.
		deck(c,3,43,-9,6,-3);
		deck(c,-2,43,-5,6,-3);
		deck(c,-3,43,11,9,13);
		for (int i=0;i<3;i++) {
			int x=i==1 ? 1 : -1, z=i*4;
			c.box(x,39,z,x+1,43,z+1,Blocks.OBSIDIAN);
			c.put(x,42,z,Blocks.CRYING_OBSIDIAN);
			c.put(i==1?x:x+1,43,z+1,Blocks.CRYING_OBSIDIAN);
		}
		// Low steps to both banks for a missed jump.
		for (int x:new int[]{-7,6}) {
			c.box(x,41,-2,x,46,10,Blocks.AIR);
			c.box(x,41,1,x,41,8,Blocks.POLISHED_BLACKSTONE);
			c.stair(x,42,9,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.SOUTH);
			c.stair(x,43,10,Blocks.POLISHED_BLACKSTONE_STAIRS,Direction.SOUTH);
		}
		deck(c,-7,43,11,-4,13);
	}

	private static double cut(int x,int z,int a,int b,int endX,int endZ) {
		return Math.hypot(x-Math.clamp(x,a,endX),z-Math.clamp(z,b,endZ));
	}

	// Two adits meet at the bell passage. The maintenance walk wraps around
	// the north wall of the pit, wide enough to carry an injured climber out.
	private static void galleries(KingdomCanvas c) {
		for (int x=Math.max(6,c.minX);x<=Math.min(80,c.minX+15);x++)
			for (int z=Math.max(-26,c.minZ);z<=Math.min(31,c.minZ+15);z++) {
				double cut=Math.min(cut(x,z,9,-21,9,-11),cut(x,z,9,-21,25,-21));
				cut=Math.min(cut,Math.min(cut(x,z,25,-21,25,21),cut(x,z,9,11,25,11)));
				cut=Math.min(cut,cut(x,z,25,21,70,21));
				double wall=cut-3.1+noise(x,z,4)*.96;
				double window=Math.hypot((x-58)*.66,z-21);
				double vault=Math.min(window-9.25,Math.hypot(x-70,z-21)-7.2);
				double deep=-Math.min(wall,vault+.64*noise(x,z,5));
				if (x<9 && z>=-4 && z<11) continue;
				int floor=x<=10?43:x==11?44:45;
				if (deep<=0) {
					if (deep>=-1.7 && x>11) seam(c,x,z);
					continue;
				}
				int height=(int)Math.round(3+deep*1.47+noise(x+7,z,4)*1.27);
				int top=Math.min(58,floor+Math.clamp(height,3,16));
				c.box(x,floor+1,z,x,top,z,Blocks.AIR);
				c.put(x,floor-1,z,Blocks.DEEPSLATE);
				int tone=StoneAtlas.tone(x,36+(int)(noise(x,z,5)*19),z);
				double wet=noise(x,z,4)+.22*noise(x,z,2);
				Block tread=wet<-.42 ? Blocks.ANDESITE : wet>.47 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS;
				c.put(x,floor,z,cut<1.6 ? tread : ROCK[tone]);
				c.put(x,top+1,z,top<56 ? Blocks.TUFF : Blocks.DIORITE);
				if (wall>-1 && vault>-.8 && hash(x,z)%3==0)
					c.put(x,top,z,wet>.3 ? Blocks.DEEPSLATE : Blocks.ANDESITE);
				if (wall>-.65 && vault>.2 && cut>=2.2 && x>13 && hash(x,z)%4==0)
					c.put(x,floor+1,z,wet>.2 ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.TUFF_SLAB);
			}
	}

	// The galleries were cut through an iron-stained copper vein. Its height
	// drifts past the supports, with intact ore only in deeper pockets.
	private static void seam(KingdomCanvas c,int x,int z) {
		int y=47+(int)Math.round(noise(x,z,6)*1.8);
		double wet=noise(x+8,z+3,4);
		c.box(x,45,z,x,y,z,wet<-.38 ? Blocks.DEEPSLATE : Blocks.TUFF);
		c.put(x,y+1,z,wet>.64 ? Blocks.COPPER_ORE : wet>.14 ? Blocks.GRANITE : Blocks.ANDESITE);
		c.put(x,y+2,z,wet>.52 ? Blocks.GRANITE : Blocks.TUFF);
		if (wet>.38) c.put(x,y+3,z,Blocks.ANDESITE);
	}

	private static void service(KingdomCanvas c) {
		for (int z:new int[]{-21,11}) {
			for (int x=10;x<=11;x++) {
				c.box(x,44+x-10,z-1,x,48,z+1,Blocks.AIR);
				for (int b=z-1;b<=z+1;b++) c.stair(x,44+x-10,b,Blocks.TUFF_BRICK_STAIRS,Direction.EAST);
			}
		}
		// A pair of copper pipes, with one broken length. The small supply cache
		// and bench sit in the elbow of the dry gallery, clear of the walking line.
		c.box(25,46,-24,29,50,-18,Blocks.AIR);
		c.box(25,45,-24,29,45,-18,Blocks.TUFF_BRICKS);
		c.box(28,46,-21,28,46,-19,Blocks.SPRUCE_SLAB);
		for (int z=-21;z<=-19;z++) c.state(29,46,z,Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST).setValue(BlockStateProperties.OPEN,true));
		c.put(28,46,-23,Blocks.BARREL);
		c.put(28,47,-23,Blocks.LANTERN);
		c.put(27,46,-23,Blocks.CRAFTING_TABLE);
		for (int z=-17;z<=7;z++) {
			c.put(23,47,z,(z+17)%6==0 ? RIVET : STRAP);
			if (z< -9 || z> -6) c.put(23,48,z,Blocks.COPPER_GRATE.waxed().weathered());
		}
		for (int z:new int[]{-15,-4,6,16}) {
			c.box(23,44,z,23,49,z,Blocks.TUFF_BRICKS);
			c.box(24,49,z,27,49,z,Blocks.POLISHED_TUFF);
			c.box(27,44,z,27,48,z,Blocks.CHISELED_TUFF_BRICKS);
			c.box(24,46,z,26,48,z,Blocks.AIR);
			c.put(27,46,z,Blocks.CUT_RED_SANDSTONE);
			c.put(27,49,z,STRAP);
			if (z==-4 || z==16) c.put(25,49,z,Blocks.OCHRE_FROGLIGHT);
			else c.state(24,48,z,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
		for (int x:new int[]{12,19,31,38,45}) {
			int z=x<25 ? 11 : 21;
			boolean wood=x<25;
			int roof=x==19 || x==38 ? 49 : 50;
			for (int side:new int[]{-1,1}) {
				int b=z+side*2;
				c.box(x,45,b,x,roof-1,b,wood ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.DEEPSLATE_BRICKS);
				c.put(x,46,b,wood ? Blocks.POLISHED_ANDESITE : Blocks.CHISELED_DEEPSLATE);
				c.put(x,roof-1,b,x==45 ? RIVET : STRAP);
				var brace=wood ? Blocks.SPRUCE_STAIRS : Blocks.DEEPSLATE_BRICK_STAIRS;
				c.state(x,roof-1,z+side,brace.defaultBlockState()
						.setValue(BlockStateProperties.HORIZONTAL_FACING,side<0 ? Direction.NORTH : Direction.SOUTH)
						.setValue(BlockStateProperties.HALF,Half.TOP));
			}
			c.box(x,roof,z-2,x,roof,z+2,wood ? Blocks.DARK_OAK_WOOD : Blocks.TUFF_BRICKS);
			c.box(x,46,z,x,roof-1,z,Blocks.AIR);
			if (x==38) c.put(x,roof,z,Blocks.OCHRE_FROGLIGHT);
			else if (x==12 || x==31) c.state(x,roof-1,z,Blocks.LANTERN.defaultBlockState()
					.setValue(BlockStateProperties.HANGING,true));
		}
		// Haulage equipment left at the bend. The signal keeper has a view
		// through both gates while tending the pair of pressure plates.
		c.box(8,47,-17,8,49,-17,Blocks.TUFF);
		c.put(8,46,-17,Blocks.OCHRE_FROGLIGHT);
		c.put(15,46,-22,Blocks.POLISHED_TUFF);
		c.put(15,47,-22,Blocks.LANTERN);
		c.box(26,46,22,27,46,22,Blocks.DARK_OAK_WOOD);
		c.put(26,47,22,Blocks.LANTERN);
		c.put(27,47,22,Blocks.GRINDSTONE);
		c.put(28,46,22,Blocks.BARREL);
		for (int x=31;x<=45;x++) {
			c.put(x,45,19,Blocks.POLISHED_DEEPSLATE);
			if (x==31 || x==38 || x==45) continue;
			c.put(x,47,19,x==34 || x==41 ? RIVET : Blocks.COPPER_GRATE.waxed().weathered());
			c.put(x,46,19,x==34 || x==41 ? STRAP : Blocks.POLISHED_BLACKSTONE_WALL);
		}
		// A stone plate strongly powers the block beneath it and lights the two
		// adjacent lamps. No explosives, movers or clock circuits in the mine.
		for (int x:new int[]{34,41}) {
			c.put(x,45,21,RIVET);
			c.put(x,46,21,Blocks.STONE_PRESSURE_PLATE);
			for (int z:new int[]{20,22}) c.put(x,45,z,Blocks.REDSTONE_LAMP);
		}
	}
}
