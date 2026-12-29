package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The orange fish exchange. Boats unload at the north piles. The south stair
 * separates the public gallery from the salt store and fish pens below. */
final class HarbourHall {
	private HarbourHall() {}

	private static final Block POST=Blocks.STRIPPED_ACACIA_WOOD;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block TAR=Blocks.DARK_OAK_WOOD;
	private static final Block PLANK=Blocks.SPRUCE_PLANKS;
	private static final Block CAP=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block RING=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block NET=Blocks.COPPER_GRATE.waxed().weathered();
	private static final Block BRINE=Blocks.DARK_PRISMARINE;
	private static final Block TILE=Blocks.CUT_COPPER_STAIRS.waxed().weathered();
	private static final Block SALT=Blocks.CUT_COPPER_STAIRS.waxed().oxidized();
	private static final Block FOLD=Blocks.CUT_COPPER_SLAB.waxed().weathered();
	private static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	static void paint(KingdomCanvas c) {
		if(!c.near(-16,-11,16,11)) return;
		var p=new KingdomLot(c,0,0,0);
		wharf(p);
		landing(p);
		for(int k=0;k<4;k++) {
			var face=p.at(0,-2,k);
			if((k&1)==0) shutters(face,k==0);
			else gable(face,k==1);
		}
		rafters(p);
		roofLantern(p);
		vent(p.at(9,-2,0),2);
		vent(p.at(-5,-2,2),3);
		// Leave the principal rafter visible in the north window reveal.
		p.line(-6,14,-7,-6,19,-2,POST);
		p.line(-6,14,-5,-6,16,-2,TAR);
		fishSign(p);
		auction(p);
		smokehouse(p);
		hoist(p);
	}

	private static void wharf(KingdomLot p) {
		p.box(-14,1,-10,14,1,6,Blocks.AIR);
		p.box(-14,0,-10,14,0,-5,PLANK);
		p.box(-14,0,-10,14,0,-10,TAR);
		p.box(-14,0,-5,14,0,-5,BEAM);
		for(int x=-12;x<=12;x+=3) p.box(x,0,-9,x,0,-6,BEAM);
		for(int s:SIDES) {
			p.box(13*s,-2,-10,13*s,-1,-5,TAR);
			for(int x:new int[]{3,6,12}) {
				int u=x*s;
				p.box(u,-9,-7,u,5,-7,TAR);
				p.box(u,0,5,u,5,5,POST);
				p.box(u,1,-7,u,5,-7,POST);
				for(int z:new int[]{-7,5}) {
					p.put(u,1,z,BRINE);
					p.put(u,2,z,RING);
					p.corbel(u+1,4,z,Blocks.ACACIA_STAIRS,Direction.WEST);
					p.corbel(u-1,4,z,Blocks.ACACIA_STAIRS,Direction.EAST);
				}
				p.box(u,5,-8,u,5,6,TAR);
			}
			for(int x:new int[]{4,13}) {
				p.box(s*x,-9,-10,s*x,1,-10,Blocks.DARK_OAK_LOG);
				p.put(s*x,2,-10,x==13?Blocks.LANTERN:Blocks.SPRUCE_SLAB);
			}
			p.box(12*s,1,-1,12*s,5,-1,POST);
			p.put(12*s,1,-1,Blocks.TUFF_BRICKS);
			p.put(12*s,2,-1,RING);
			p.box(3*s,4,-2,3*s,4,0,BEAM);
			p.hanging(3*s,3,-1);
			p.hanging(6*s,4,-6);
		}
		for (int z:new int[]{-7,-1,5}) p.box(-13,5,z,13,5,z,BEAM);
		// Leave the slip down the middle open, including a straight path to the water.
		for(int x=-2;x<=2;x++) for(int z=-4;z<=6;z++)
			p.put(x,0,z,Math.abs(x)==2 ? Blocks.TUFF_BRICKS : z%3==0?Blocks.COBBLESTONE:Blocks.ANDESITE);
		p.box(-12,0,-4,-4,0,4,Blocks.POLISHED_TUFF);
		p.box(-12,1,-4,-12,2,3,BRINE);
		p.box(-11,1,-4,-5,1,-4,BEAM);
		p.box(-11,1,3,-4,1,3,BEAM);
		for(int x=-11;x<=-4;x++) p.across(x,2,3,Blocks.SPRUCE_FENCE);
		p.box(-4,1,-4,-4,1,-2,BEAM);
		p.put(-4,1,2,BEAM);
		for(int x:new int[]{-11,-8,-5}) {
			p.put(x,2,-4,Blocks.WATER_CAULDRON);
			p.put(x,1,1,Blocks.BARREL);
		}
		p.box(-11,1,-3,-10,1,-2,Blocks.PACKED_ICE);
		p.workstation(-10,1,-8,Blocks.CHEST);
		p.box(-12,1,-8,-11,1,-8,Blocks.BARREL);
		p.put(-12,2,-8,Blocks.LANTERN);
		p.box(5,0,-4,12,0,4,PLANK);
		p.box(10,1,-4,11,2,0,Blocks.DRIED_KELP_BLOCK);
		p.box(7,1,2,10,1,3,Blocks.BARREL);
		p.put(10,2,3,Blocks.LANTERN);
		p.put(6,1,-4,Blocks.CRAFTING_TABLE);
		p.box(7,1,-4,8,1,-3,Blocks.BARREL);
		p.put(8,2,-4,NET);
	}

	private static void landing(KingdomLot p) {
		p.box(-13,6,-8,13,6,6,BEAM);
		p.box(-11,6,-6,11,6,2,Blocks.OAK_PLANKS);
		p.box(-12,6,3,12,6,5,PLANK);
		// Three planks wide. The last tread sits in the gallery itself.
		p.box(-11,6,6,-7,6,6,Blocks.AIR);
		p.box(-12,1,7,12,1,11,Blocks.AIR);
		p.box(-12,0,7,-6,0,11,Blocks.COBBLESTONE);
		p.box(-5,0,9,2,0,11,Blocks.ANDESITE);
		for (int h=1;h<=6;h++) {
			int z=11-h;
			for(int x=-10;x<=-8;x++) p.stair(x,h,z,Blocks.ACACIA_STAIRS,Direction.NORTH);
			p.box(-10,h-1,z,-8,h-1,z,BEAM);
			for(int s:SIDES) {
				int x=-9+s*2;
				p.box(x,h-1,z,x,h,z,TAR);
				p.stair(x,h+1,z,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				if (h==1 || h==4) p.box(x,0,z,x,h,z,POST);
			}
		}
		for(int x=-12;x<=12;x++) {
			if(x>=-11 && x<=-7) continue;
			p.across(x,7,6,Blocks.SPRUCE_FENCE);
		}
		for (int s:SIDES) {
			p.box(s*12,7,6,s*12,8,6,POST);
			p.put(s*12,9,6,Blocks.LANTERN);
			for(int z=4;z<=5;z++) p.at(s*12,z,1).across(0,7,0,Blocks.SPRUCE_FENCE);
			p.box(s*3,7,6,s*3,12,6,POST);
			p.put(s*3,8,6,RING);
			p.corbel(s*2,11,6,Blocks.ACACIA_STAIRS,s>0?Direction.EAST:Direction.WEST);
		}
		p.box(5,7,5,7,7,5,BEAM);
		p.put(5,8,5,Blocks.POTTED_ORANGE_TULIP);
		p.put(7,8,5,Blocks.LANTERN);
		p.put(11,7,4,Blocks.BARREL);
		p.put(11,8,4,NET);
	}

	// Frame each stone panel individually. A dark salt line along the footing
	// gives way to the blue stone around the glazing and pale stone overhead.
	private static void panel(KingdomLot f,int x,int extent,int z) {
		for(int u=-extent;u<=extent;u++) {
			for(int y=7;y<=12;y++) {
				double wash=RealmLandscape.noise(x+u,y,3);
				Block wall=y==7 ? BRINE : y==8 || wash>.19 && y<11 ? Blocks.PRISMARINE :
						wash<-.17?Blocks.TUFF_BRICKS:y==12?Blocks.STONE_BRICKS:Blocks.ANDESITE;
				f.put(x+u,y,z,wall);
			}
		}
		for(int u=1-extent;u<extent;u++) {
			for(int y=9;y<=11;y++) f.across(x+u,y,z,y==11?Blocks.STAINED_GLASS_PANE.yellow():Blocks.GLASS_PANE);
			f.put(x+u,9,z+1,Blocks.SPRUCE_SLAB);
			f.put(x+u,12,z+1,Blocks.ACACIA_SLAB);
		}
		for(int s:SIDES) for(int y=9;y<=11;y++)
			f.shutter(x+s*extent,y,z+1,Blocks.ACACIA_TRAPDOOR);
	}

	private static void shutters(KingdomLot f,boolean front) {
		for(int x=-12;x<=12;x+=6) {
			f.box(x,7,5,x,13,5,POST);
			f.put(x,12,6,RING);
		}
		for(int x=-9;x<=9;x+=6) {
			boolean door=front ? x==-9 || x==3 : x==-9;
			if(!door) panel(f,x,2,5);
			else {
				f.box(x-1,7,5,x+1,11,5,Blocks.AIR);
				for (int s:SIDES) {
					f.box(x+s*2,7,5,x+s*2,12,5,BEAM);
					f.corbel(x+s,11,5,Blocks.SPRUCE_STAIRS,s>0?Direction.EAST:Direction.WEST);
				}
				f.box(x-1,12,5,x+1,12,5,POST);
				f.put(x,12,6,LAMP);
			}
		}
		f.box(-13,13,5,13,13,5,TAR);
	}

	private static void gable(KingdomLot f,boolean west) {
		panel(f,-2,1,12);
		panel(f,2,1,12);
		for(int x:new int[]{-5,-4,0,4,5}) f.box(x,7,12,x,13,12,Math.abs(x)==4?BRINE:POST);
		f.box(-6,13,12,6,13,12,TAR);
		for(int x=-5;x<=5;x++) {
			int a=Math.abs(x);
			f.box(x,14,12,x,19-a,12,Blocks.SMOOTH_SANDSTONE);
			f.put(x,19-a,13,BEAM);
			if(a<=2) f.box(x,14,12,x,17-a,12,a==0?POST:west?NET:Blocks.STAINED_GLASS.orange());
		}
		f.box(-3,13,13,3,13,13,POST);
		f.put(0,16,13,RING);
		f.put(0,15,13,LAMP);
		for(int s:SIDES) {
			f.box(s*4,12,13,s*4,14,13,BEAM);
			f.box(s*5,11,13,s*5,13,13,TAR);
			f.hanging(s*5,10,13);
		}
	}

	private static void rafters(KingdomLot p) {
		for(int x=-12;x<=12;x+=6) {
			p.box(x,13,-8,x,13,4,BEAM);
			p.box(x,14,-2,x,19,-2,TAR);
			for (int s:SIDES) {
				p.line(x,14,-2+s*5,x,19,-2,POST);
				p.line(x,14,-2+s*3,x,16,-2,TAR);
			}
			if(Math.abs(x)<12) {
				p.box(x,11,-2,x,12,-2,Blocks.IRON_CHAIN);
				p.hanging(x,10,-2);
			}
		}
		for(int x=-15;x<=15;x++) for(int z=-10;z<=6;z++) {
			int d=Math.abs(z+2),a=Math.abs(x);
			int y=21-d;
			boolean rim=a==15;
			// Salt gathers on the lower courses and against the standing seams.
			boolean seam=a==12 || x==-8 || x==3;
			Block trim=rim || d==8 ? Blocks.DARK_OAK_STAIRS : seam ? Blocks.DARK_PRISMARINE_STAIRS
					: d>=6 || a>=13 && d>=3 || x>=8 && z< -2 ? SALT : TILE;
			p.put(x,y-1,z,rim || d==8 ? TAR : seam ? BEAM : PLANK);
			if(d==0) {
				p.put(x,y,z,BRINE);
				p.put(x,y+1,z,rim || seam ? RING : FOLD);
			} else p.stair(x,y,z,trim,z< -2 ? Direction.SOUTH:Direction.NORTH);
		}
		for(int s:SIDES) {
			p.box(s*14,21,-2,s*14,22,-2,CAP);
			p.put(s*14,23,-2,Blocks.LIGHTNING_ROD.waxed().unaffected());
			for (int z : new int[]{-10,6}) {
				p.put(s*12,12,z,RING);
				p.corbel(s*12,11,z,z>0 ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS,
						z>0 ? Direction.NORTH : Direction.SOUTH);
				p.put(s*13,12,z,BEAM);
			}
		}
	}

	// A raised strip of glass over the weighing tables. Keep the old trusses
	// visible from below and leave the smokehouse's patch of ridge alone.
	private static void roofLantern(KingdomLot p) {
		if (!p.near(-9,-5,3,1)) return;
		p.box(-8,20,-4,2,22,0,Blocks.AIR);
		p.box(-7,19,-3,1,19,-1,Blocks.AIR);
		for (int x : new int[]{-6,0}) {
			p.box(x,19,-2,x,23,-2,TAR);
			p.box(x,23,-4,x,23,0,BEAM);
			for (int s : SIDES) p.corbel(x,22,-2+s,Blocks.SPRUCE_STAIRS,s<0 ? Direction.SOUTH : Direction.NORTH);
		}
		for (int s : SIDES) {
			int z=-2+s*2;
			p.box(-8,20,z,2,20,z,BEAM);
			p.box(-8,23,z,2,23,z,TAR);
			for (int x=-8;x<=2;x++) {
				boolean post=x==-8 || x==-3 || x==2;
				if (post) p.box(x,21,z,x,22,z,POST);
				else {
					p.across(x,21,z,Blocks.GLASS_PANE);
					p.across(x,22,z,Blocks.STAINED_GLASS_PANE.yellow());
				}
				p.put(x,20,z+s,post ? RING : FOLD);
				if (post) p.corbel(x,19,z+s,Blocks.SPRUCE_STAIRS,s<0 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		for (int x : new int[]{-8,2}) {
			for (int z=-3;z<=-1;z++) {
				p.put(x,20,z,BEAM);
				p.box(x,21,z,x,23,z,z==-2 ? LAMP : NET);
				p.put(x,24,z,BRINE);
			}
			p.put(x,25,-2,CAP);
		}
		for (int x=-9;x<=3;x++) for (int z=-5;z<=1;z++) {
			int d=Math.abs(z+2),y=26-d;
			boolean edge=x==-9 || x==3;
			if (d<3) p.put(x,y-1,z,edge ? BEAM : TAR);
			if (d==0) {
				p.put(x,y,z,BRINE);
				p.put(x,y+1,z,edge ? CAP : Blocks.DARK_PRISMARINE_SLAB);
			} else p.stair(x,y,z,edge || d==3 ? Blocks.DARK_PRISMARINE_STAIRS : TILE,
					z< -2 ? Direction.SOUTH : Direction.NORTH);
		}
		p.put(-9,28,-2,Blocks.LIGHTNING_ROD.waxed().unaffected());
		p.put(3,28,-2,Blocks.LANTERN);
	}

	// Broad intake above the ice tables, smaller louvred vent above the smokehouse.
	private static void vent(KingdomLot f,int half) {
		int ridge=16+half;
		f.box(-half,14,7,half,14,7,BEAM);
		for (int x=-half-1;x<=half+1;x++) {
			int a=Math.abs(x),y=ridge-a;
			if (a<=half) {
				f.box(x,15,7,x,y-1,7,a==half ? POST : BRINE);
				if (a<half) f.box(x,15,7,x,y-2,7,NET);
				f.put(x,14,8,a==half ? RING : FOLD);
			}
			for (int z=21-y;z<=8;z++) {
				if (z<7 && a==half) f.box(x,14,z,x,y-1,z,BEAM);
				if (z<7 && a<half && z>21-y) f.box(x,14,z,x,y-2,z,Blocks.AIR);
				f.put(x,y-1,z,z==8 ? TAR : BEAM);
				if (x==0) f.put(0,y,z,CAP);
				else f.stair(x,y,z,z==8 ? Blocks.DARK_PRISMARINE_STAIRS : SALT,
						x<0 ? Direction.EAST : Direction.WEST);
			}
		}
		f.put(0,15,6,LAMP);
		for (int x=-half+1;x<half;x++) f.put(x,16,8,Blocks.SPRUCE_SLAB);
		f.put(0,13,8,TAR);
		f.hanging(0,12,8);
	}

	// A lamp for an eye, bleached oak belly and a forked tail identify the trade from the quay.
	private static void fishSign(KingdomLot p) {
		p.box(-4,12,5,4,12,7,TAR);
		for(int x=-5;x<=5;x++) {
			int y=19-Math.abs(x);
			p.box(x,13,6,x,y-1,6,BRINE);
			for(int z=2+Math.abs(x);z<=8;z++) {
				p.put(x,y-1,z,z==8?TAR:BEAM);
				if(x==0) p.put(0,y,z,CAP);
				else p.stair(x,y,z,z==8?Blocks.DARK_OAK_STAIRS:Blocks.ACACIA_STAIRS,x>0?Direction.WEST:Direction.EAST);
			}
		}
		p.box(-3,14,7,2,14,7,Blocks.BIRCH_PLANKS);
		p.box(-2,15,7,0,15,7,Blocks.BIRCH_PLANKS);
		p.box(-2,13,7,0,13,7,Blocks.BIRCH_PLANKS);
		p.put(-2,14,7,LAMP);
		p.put(3,15,7,Blocks.BIRCH_PLANKS);
		p.put(3,13,7,Blocks.BIRCH_PLANKS);
		p.hanging(0,11,7);
	}


	private static void auction(KingdomLot p) {
		// The weighmaster works opposite the ice tables. Leave the centre open
		// from the stair door through to the receiving hatch over the water.
		p.workstation(-6,7,1,Blocks.LECTERN);
		p.box(-5,7,1,-2,7,1,BEAM);
		p.workstation(-5,8,1,Blocks.CARTOGRAPHY_TABLE);
		p.put(-4,8,1,Blocks.CANDLE);
		p.put(-2,8,1,Blocks.POTTED_FERN);
		p.stair(-4,7,0,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
		for(int x:new int[]{-9,-4,3}) {
			p.box(x-1,7,-5,x+1,7,-4,BEAM);
			p.box(x-1,8,-5,x,8,-5,Blocks.PACKED_ICE);
			p.put(x+1,8,-5,Blocks.WATER_CAULDRON);
			p.put(x,8,-4,Blocks.SPRUCE_PRESSURE_PLATE);
			p.put(x-1,7,-4,POST);
			p.put(x+1,7,-4,POST);
		}
		p.box(-11,7,-3,-11,7,1,Blocks.BARREL);
		p.workstation(-11,8,0,Blocks.CRAFTING_TABLE);
		p.put(-11,8,1,Blocks.LANTERN);
		p.box(-11,10,-3,-11,10,1,Blocks.SPRUCE_SLAB);
		p.box(-9,6,-2,9,6,-2,POST);
		p.box(5,7,1,9,7,1,BEAM);
		p.put(5,8,1,Blocks.LANTERN);
		p.put(8,8,1,Blocks.WATER_CAULDRON);
		p.at(7,1,2).workstation(0,8,0,Blocks.STONECUTTER);
		for(int x=6;x<=9;x++) p.shutter(x,7,2,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void smokehouse(KingdomLot p) {
		// The brick flue passes through the north slope, behind the sawtooth ridge.
		p.box(9,10,-5,11,11,-5,Blocks.TUFF_BRICKS);
		p.box(9,7,-4,11,10,-4,Blocks.BRICKS);
		p.workstation(10,7,-4,Blocks.SMOKER);
		p.workstation(9,7,-4,Blocks.FURNACE);
		p.put(11,7,-4,Blocks.BARREL);
		p.box(9,9,-3,11,9,-3,Blocks.BRICK_SLAB);
		p.box(9,11,-5,10,23,-4,Blocks.BRICKS);
		for(int y:new int[]{12,18,22}) p.box(9,y,-5,10,y,-4,Blocks.TUFF_BRICKS);
		p.box(9,24,-5,10,24,-4,Blocks.BRICK_SLAB);
		p.put(10,24,-5,Blocks.CAMPFIRE);
		p.box(11,7,-2,11,9,0,Blocks.DRIED_KELP_BLOCK);
		p.box(10,7,0,10,8,1,Blocks.BARREL);
		p.put(10,9,1,Blocks.LANTERN);
	}

	private static void hoist(KingdomLot p) {
		// The caged sling at the north hatch hangs off the
		// end of the jib, beyond the gangway, clear of both levels.
		p.box(7,6,-9,11,6,-8,PLANK);
		for(int x:new int[]{7,11}) {
			p.box(x,5,-9,x,5,-7,TAR);
			p.box(x,7,-9,x,11,-9,POST);
			p.put(x,8,-9,RING);
		}
		p.box(7,11,-9,11,11,-9,TAR);
		p.box(9,11,-11,9,11,-6,BEAM);
		p.put(9,11,-11,RING);
		p.box(9,4,-11,9,10,-11,Blocks.IRON_CHAIN);
		p.put(9,3,-11,NET);
		p.put(9,2,-11,Blocks.BARREL);
		p.box(6,1,-9,7,1,-8,Blocks.BARREL);
		p.put(7,2,-8,Blocks.LANTERN);
	}
}
