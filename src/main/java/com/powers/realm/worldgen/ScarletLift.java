package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The lodge's winding house. The west service ladder stays open if the lift loses power. */
final class ScarletLift {
	private static final Block POST=Blocks.DARK_OAK_LOG, BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block BRASS=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block RAIL=Blocks.POLISHED_DEEPSLATE;
	private static final int[] SIDES={-1,1};

	private ScarletLift() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(-7,-39,7,-24)) return;
		var p=new KingdomLot(c,0,-32,0);
		hillside(p);
		shaft(p);
		bridgehead(p);
		workshop(p);
		car(p,83);
		car(p.at(0,0,2),14);
		// The east face of the continuous spine carries the ladder. Both
		// landings open straight onto the side aisle at x = -3.
		p.box(-5,14,0,-5,84,0,RAIL);
		for(int h=15;h<=83;h++) p.state(-4,h,0,Blocks.LADDER.defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		p.box(-4,84,0,-4,86,0,Blocks.AIR);
		p.put(-5,85,0,Blocks.OCHRE_FROGLIGHT);
		p.put(-4,83,-1,BRASS);
		p.put(-4,83,1,BRASS);
	}

	private static void shaft(KingdomLot p) {
		// Cross-braced guide rails and inspection lights are visible through
		// the grated landings and the glass wall of the ladder well.
		p.box(-4,20,-3,4,82,3,Blocks.AIR);
		for(int s:SIDES) {
			p.box(5*s,20,-4,5*s,82,4,Blocks.DEEPSLATE_BRICKS);
			p.box(-4,20,4*s,4,82,4*s,Blocks.DEEPSLATE_TILES);
			p.box(-3,20,s,-3,82,s,RAIL);
			p.box(-4,20,s,-4,82,s,GRATE);
			p.box(4,20,s,4,82,s,Blocks.IRON_CHAIN);
			p.box(1,20,3*s,1,82,3*s,BRASS);
			p.box(2*s,20,-2,2*s,82,-2,Blocks.IRON_CHAIN);
			p.box(2*s,20,2,2*s,82,2,Blocks.IRON_CHAIN);
		}
		p.box(-3,20,0,-3,82,0,Blocks.GLASS);
		p.box(4,41,0,4,51,0,Blocks.IRON_BLOCK);
		p.box(4,45,-1,4,47,1,RAIL);
		for(int h=22;h<82;h+=8) {
			for(int s:SIDES) {
				p.box(-4,h,4*s,4,h,4*s,RAIL);
				p.put(-4,h,s,Blocks.OCHRE_FROGLIGHT);
				p.put(2*s,h,4*s,BRASS);
				p.put(1,h,3*s,Blocks.OCHRE_FROGLIGHT);
				p.line(1,h+1,4*s,-4,h+6,4*s,Blocks.POLISHED_ANDESITE);
			}
			p.put(5,h,0,Blocks.SEA_LANTERN);
		}
	}

	private static void bridgehead(KingdomLot p) {
		p.box(-6,12,-5,6,19,5,Blocks.TUFF_BRICKS);
		p.box(-5,14,-4,5,18,4,Blocks.AIR);
		p.box(-5,14,-4,5,14,4,Blocks.IRON_BLOCK);
		p.box(-3,13,-7,3,20,-5,RAIL);
		p.box(-1,15,-7,1,18,-4,Blocks.AIR);
		p.box(-1,14,-7,1,14,-3,Blocks.IRON_BLOCK);
		p.box(0,15,-7,0,15,-3,Blocks.CARPET.red());
		p.put(0,19,-6,Blocks.SEA_LANTERN);
		for(int s:SIDES) {
			p.box(2*s,14,-7,2*s,18,-5,Blocks.POLISHED_ANDESITE);
			p.box(2*s,16,-7,2*s,16,-5,Blocks.MANGROVE_PLANKS);
			p.put(2*s,17,-7,BRASS);
			p.put(2*s,17,-5,Blocks.OCHRE_FROGLIGHT);
			p.box(5*s,15,-4,5*s,18,4,Blocks.STONE_BRICKS);
			p.box(4*s,19,-4,4*s,19,4,RAIL);
			for(int v:new int[]{-3,3}) {
				p.hanging(4*s,18,v);
				p.put(4*s,14,v,GRATE);
			}
		}
		p.box(-3,15,4,3,17,4,RAIL);
		p.box(-3,16,4,3,16,4,Blocks.MANGROVE_PLANKS);
		p.put(0,16,4,Blocks.OCHRE_FROGLIGHT);
		p.put(4,15,0,Blocks.SMITHING_TABLE);
		p.put(4,15,1,Blocks.CRAFTING_TABLE);
		p.put(4,16,1,Blocks.LANTERN);
	}

	private static void car(KingdomLot p,int y) {
		p.box(-2,y,-2,2,y,2,GRATE);
		p.box(-1,y,-1,1,y,1,Blocks.IRON_BLOCK);
		p.put(0,y,0,Blocks.LODESTONE);
		p.box(-1,y+1,-1,1,y+3,2,Blocks.AIR);
		for(int s:SIDES) {
			for(int v:SIDES) {
				p.box(2*s,y,2*v,2*s,y+4,2*v,RAIL);
				p.put(2*s,y+3,2*v,BRASS);
			}
			var side=p.at(0,0,s);
			for(int u=-1;u<=1;u++) {
				side.put(u,y+1,2,RAIL);
				side.across(u,y+2,2,Blocks.IRON_BARS);
				side.across(u,y+3,2,Blocks.IRON_BARS);
			}
		}
		p.box(-2,y+4,-2,2,y+4,2,RAIL);
		p.put(0,y+4,0,Blocks.SEA_LANTERN);
		p.box(-1,y+1,-2,1,y+3,-2,Blocks.POLISHED_ANDESITE);
		p.box(0,y+1,-2,0,y+3,-2,Blocks.MANGROVE_PLANKS);
		p.put(0,y+2,-2,BRASS);
		p.put(0,y+4,2,Blocks.OCHRE_FROGLIGHT);
	}

	// The headhouse backs into a low spur. Ease down to the forester’s
	// garden before the rose hedge, with a longer shoulder on the west.
	static double bank(int x,int z,double wild) {
		if (z> -24 || z< -55 || Math.abs(x)>23) return wild;
		int dx=Math.max(0,Math.abs(x)-7),dz=Math.max(0,-39-z);
		double distance=Math.hypot(dx,dz);
		double reach=11+RealmLandscape.noise(x,z,7)*3+(x<0?2:0);
		if (distance>=reach) return wild;
		double edge=89+Math.clamp((-z-34)/5.,0,1);
		double shoulder=Math.min(edge,83+(-24-z));
		double blend=UnionCity.ease(distance/reach);
		return Math.max(wild,shoulder+(wild-shoulder)*blend);
	}

	private static void hillside(KingdomLot p) {
		for(int x=-7;x<=7;x++) for(int v=-7;v<=8;v++) {
			int width=Math.abs(x);
			int crown=89+Math.min(7-width,Math.min(v+8,6-v));
			int rise=RealmLandscape.hash(x+401,v-76);
			if(width<6 && v> -7 && v<5) {
				double hump=3.6-Math.hypot(x+1.8,(v+1.3)*1.15)*.57;
				crown=90+(int)Math.max(0,hump+(rise%4)*.23);
			}
			if(v>=3) {
				int edge=91-v;
				if(width<7) edge+=Math.max(0,4-v)+Math.max(0,5-width)/2;
				crown=Math.min(crown,edge);
				if(v<=5 && width<=6) crown=Math.max(crown,88+(v<5?1:0));
				if(v==8 || v==7 && width<3) crown=83;
				if(v>=6 && width>2 && width<7 && rise%4==0) crown++;
			}
			// Seal the excavation even where the untouched bank falls away.
			p.box(x,77,v,x,crown-2,v,Blocks.STONE);
			p.put(x,crown-1,v,Blocks.DIRT);
			p.put(x,crown,v,Blocks.GRASS_BLOCK);
			p.box(x,crown+1,v,x,96,v,Blocks.AIR);
			if(rise%7==0) p.put(x,crown+1,v,Blocks.SHORT_GRASS);
			else if(rise%17==0) p.put(x,crown+1,v,Blocks.POPPY);
			else if(rise%13==0) p.put(x,crown+1,v,Blocks.FERN);
		}
		for(int s:SIDES) {
			p.put(s*4,84,8,Blocks.AZALEA_LEAVES);
			p.put(s*5,84,8,Blocks.FLOWERING_AZALEA_LEAVES);
			p.put(s*3,84,8,Blocks.POPPY);
		}
		// A little brick vent above the test bench is the only exposed machinery.
		p.box(4,88,-1,4,92,-1,Blocks.BRICKS);
		p.put(4,93,-1,GRATE);
		p.put(4,94,-1,Blocks.RED_NETHER_BRICK_SLAB);
	}

	private static void workshop(KingdomLot p) {
		p.box(-6,82,-6,6,88,4,Blocks.STONE_BRICKS);
		p.box(-5,84,-5,5,87,3,Blocks.AIR);
		p.box(-5,83,-5,5,83,3,Blocks.IRON_BLOCK);
		for(int s:SIDES) {
			p.box(5*s,84,-5,5*s,84,3,Blocks.POLISHED_ANDESITE);
			p.box(4*s,88,-5,4*s,88,3,BEAM);
			for(int v:new int[]{-4,3}) {
				p.box(s*5,84,v,s*5,87,v,POST);
				p.put(s*4,87,v,Blocks.IRON_CHAIN);
				p.hanging(s*4,86,v);
				p.put(s*3,83,v,GRATE);
			}
			p.put(s*3,88,0,Blocks.OCHRE_FROGLIGHT);
			p.box(s,83,3,s,83,6,Blocks.SMOOTH_QUARTZ);
		}
		p.box(-1,84,4,1,86,8,Blocks.AIR);
		p.box(-1,83,4,1,83,7,Blocks.IRON_BLOCK);
		p.box(-1,83,8,1,83,8,Blocks.POLISHED_ANDESITE);
		p.box(-2,87,4,2,87,6,Blocks.SMOOTH_QUARTZ);
		p.put(0,87,5,Blocks.SEA_LANTERN);
		for(int s:SIDES) {
			p.box(s*2,83,4,s*2,86,6,Blocks.SMOOTH_QUARTZ);
			p.box(s*2,84,6,s*2,86,6,Blocks.QUARTZ_PILLAR);
			p.put(s*2,83,6,Blocks.QUARTZ_BRICKS);
			p.put(s*2,87,6,Blocks.CHISELED_QUARTZ_BLOCK);
			p.put(s*2,85,5,Blocks.SEA_LANTERN);
		}
		p.box(0,84,3,0,84,7,Blocks.CARPET.red());
		p.put(0,87,6,BRASS);
		p.box(-3,84,-5,3,84,-5,Blocks.SPRUCE_PLANKS);
		p.box(-3,85,-5,-1,86,-5,Blocks.BOOKSHELF);
		p.put(0,85,-5,Blocks.POTTED_POPPY);
		p.put(1,85,-5,Blocks.LANTERN);
		p.put(3,85,-5,Blocks.GRINDSTONE);
		p.put(-5,84,2,Blocks.CRAFTING_TABLE);
		p.put(-5,85,2,Blocks.LANTERN);
		p.put(-5,84,-2,Blocks.SMITHING_TABLE);
		p.put(-5,85,-2,Blocks.COMPARATOR);
		// A suspended test mass, clear of the low-voltage instruments.
		p.box(4,84,-3,4,84,2,Blocks.DARK_OAK_PLANKS);
		p.put(4,84,-1,Blocks.POLISHED_ANDESITE);
		p.put(4,87,-1,Blocks.IRON_CHAIN);
		p.put(4,86,-1,Blocks.REDSTONE_BLOCK);
		p.put(4,85,-2,Blocks.REPEATER);
		p.put(4,85,0,Blocks.COMPARATOR);
		p.put(4,85,2,Blocks.REDSTONE_TORCH);
		p.put(5,85,2,BRASS);
		p.put(5,86,2,Blocks.COPPER_GRATE.waxed().weathered());
	}
}
