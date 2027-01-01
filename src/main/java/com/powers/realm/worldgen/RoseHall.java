package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** A processional gate below a vaulted dining hall. The two side stairs take the servers
 * up to the musicians' galleries and out onto the battlements without crossing the banquet. */
final class RoseHall {
	private static final Block STONE = Blocks.STONE_BRICKS;
	private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
	private static final Block SLAB = Blocks.STONE_BRICK_SLAB;
	private static final Block CUT = Blocks.CHISELED_STONE_BRICKS;
	private static final Block FOOT = Blocks.TUFF_BRICKS;
	private static final Block GREY = Blocks.POLISHED_ANDESITE;
	private static final Block ROUGH = Blocks.COBBLESTONE;
	private static final Block POST = Blocks.DARK_OAK_LOG;
	private static final Block BEAM = Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block DARK = Blocks.DARK_OAK_PLANKS;
	private static final Block BRACE = Blocks.DARK_OAK_STAIRS;
	private static final Block BOARDS = Blocks.SPRUCE_PLANKS;
	private static final Block LEAD = Blocks.DEEPSLATE_TILES;
	private static final Block ROSE = Blocks.STAINED_GLASS.pink();
	private static final Block BLOOM = Blocks.CARPET.pink();
	private static final int[] SIDES = {-1,1};
	private static final int[] RIBS = {-16,-10,-4,2,8};
	private final KingdomCanvas c;
	private final KingdomLot hall;

	private RoseHall(KingdomCanvas c) {
		this.c=c;
		this.hall=new KingdomLot(c,0,0,0);
	}

	static void paint(KingdomCanvas c) {
		if (c.near(-21,-22,21,22)) new RoseHall(c).build();
	}

	private void build() {
		if (c.near(-21,8,21,22)) {
			gate();
			RoseTowers.paint(hall);
		}
		if (!c.near(-20,-22,20,11)) return;
		c.box(-14,1,-18,14,3,9,FOOT);
		c.box(-14,4,-18,14,4,10,STONE);
		c.box(-13,4,-17,13,4,8,BOARDS);
		for (int z : RIBS) c.box(-13,4,z,13,4,z,BEAM);
		gable(hall.at(0,9,0),true);
		gable(hall.at(0,-18,2),false);
		for (int s : SIDES) {
			if (!c.near(s<0 ? -20 : 7,-19,s<0 ? -7 : 20,10)) continue;
			sideWall(s);
			gallery(s);
		}
		if (c.near(-10,-18,10,9)) vault();
		roof();
		if (c.near(-8,-17,8,9)) feast();
		if (c.near(-20,-19,-12,-10)) belfry();
	}

	/** Draw the curve as a reveal, a contrasting archivolt and stepped shoulders. */
	private void arch(KingdomLot p,int floor,Block core,Block trim,Block stair) {
		for (int x=-5; x<=5; x++) {
			int d=Math.abs(x);
			int h=floor+switch(d) { case 0,1 -> 9; case 2 -> 8; case 3 -> 7; case 4 -> 5; default -> 0; };
			if (d<5) p.box(x,floor+1,-1,x,h,1,Blocks.AIR);
			p.box(x,h+1,-1,x,h+2,0,core);
			p.box(x,h+1,1,x,h+2,1,trim);
			if (d==0) p.put(x,h+1,1,CUT);
			if (d==0 || d==5) continue;
			p.corbel(x,h,1,stair,x<0 ? Direction.WEST : Direction.EAST);
		}
		for (int s : SIDES) {
			p.box(s*5,floor+1,-1,s*5,floor+6,1,core);
			p.box(s*5,floor+5,1,s*5,floor+6,2,trim);
			p.put(s*5,floor+4,2,CUT);
			p.box(s*4,floor+1,0,s*4,floor+4,0,core);
			p.put(s*4,floor+4,1,CUT);
		}
	}

	private void gate() {
		c.box(-4,0,13,4,0,22,GREY);
		c.box(-2,0,15,2,0,22,Blocks.SMOOTH_STONE);
		c.box(-4,1,14,4,4,22,Blocks.AIR);
		c.box(-19,1,15,19,12,17,STONE);
		c.box(-19,1,17,19,2,17,FOOT);
		for (int s : SIDES) {
			for (int x : new int[]{8,14}) {
				KingdomLot p=hall.at(x*s,17,0);
				p.box(-2,3,0,2,9,0,ROUGH);
				p.box(-1,3,0,1,10,0,STONE);
				p.box(0,5,0,0,8,0,ROSE);
				p.put(0,4,1,SLAB);
				p.put(0,10,1,CUT);
				for (int j : SIDES) {
					p.corbel(j*2,8,1,STEP,j<0 ? Direction.WEST : Direction.EAST);
					p.corbel(j,9,1,STEP,j<0 ? Direction.WEST : Direction.EAST);
				}
			}
			for (int u : new int[]{6,11,17,19}) {
				int x=u*s;
				c.box(x,1,18,x,11,18,STONE);
				c.box(x,1,19,x,3,19,FOOT);
				c.stair(x,4,19,STEP,Direction.NORTH);
				c.box(x,5,19,x,6,19,Blocks.ANDESITE_WALL);
				c.put(x,7,19,CUT);
				c.stair(x,8,19,STEP,Direction.NORTH);
				hall.corbel(x,11,19,STEP,Direction.NORTH);
			}
			// Lanterns and clipped hedging flank the opening. Leave the bridge side unobstructed.
			c.box(s*5,0,20,s*18,0,21,Blocks.GRASS_BLOCK);
			c.box(s*6,1,20,s*17,1,20,Blocks.OAK_LEAVES);
			for (int n : new int[]{6,10,14,17}) c.put(n*s,2,20,Blocks.AZALEA_LEAVES);
			for (int n : new int[]{7,8,13,16}) {
				var flower=Blocks.LILAC.defaultBlockState();
				c.state(s*n,1,21,flower);
				c.state(s*n,2,21,flower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			}
			c.box(s*5,1,20,s*5,2,20,STONE);
			c.put(s*5,3,20,Blocks.LANTERN);
			c.box(s*10,11,9,s*14,12,15,STONE);
			for (int x : new int[]{10,14}) {
				c.box(s*x,13,10,s*x,13,15,STONE);
				c.box(s*x,1,10,s*x,10,10,STONE);
				for (int z : new int[]{11,14}) hall.corbel(s*x,10,z,STEP,z==11 ? Direction.NORTH : Direction.SOUTH);
			}
			c.box(s*5,1,10,s*9,3,13,FOOT);
			c.box(s*5,4,10,s*9,4,13,STONE);
			c.box(s*6,5,12,s*8,5,12,Blocks.AZALEA_LEAVES);
			c.put(s*5,5,12,CUT);
			c.put(s*5,6,12,Blocks.LANTERN);
		}
		c.box(-19,12,18,19,12,18,STONE);
		c.box(-19,13,18,19,13,18,GREY);
		c.box(-10,13,15,10,13,15,STONE);
		for (int x=-19; x<=19; x++) {
			hall.corbel(x,11,18,STEP,Direction.NORTH);
			if (Math.floorMod(x+1,4)<2) {
				c.put(x,14,18,STONE);
				c.put(x,15,18,SLAB);
			}
		}
		arch(hall.at(0,17,0),0,POST,DARK,BRACE);
		c.box(-3,1,15,3,7,15,Blocks.AIR);
		c.box(-1,8,15,1,9,15,Blocks.AIR);
		for (int s : SIDES) {
			c.box(s*5,1,15,s*5,6,16,POST);
			c.box(s*4,1,15,s*4,5,16,DARK);
			c.box(s*4,2,15,s*4,2,17,BEAM);
			c.box(s*5,8,18,s*5,10,18,Blocks.IRON_CHAIN);
			hall.hanging(s*5,7,18);
		}
		for (int i=1; i<=4; i++) {
			int z=15-i;
			if (i>1) c.box(-4,1,z,4,i-1,z,STONE);
			for (int x=-4; x<=4; x++) c.stair(x,i,z,STEP,Direction.NORTH);
		}
	}

	/** Radial leadwork is set into the end wall, backed by open air, never solid stone. */
	private void gable(KingdomLot p,boolean front) {
		if (!p.near(-14,-1,14,2)) return;
		for (int x=-14; x<=14; x++) {
			int rise=32-Math.max(0,Math.abs(x)-1);
			p.box(x,5,0,x,rise,0,STONE);
			if (Math.abs(x)>=10) p.box(x,7,0,x,18,0,ROUGH);
			p.put(x,rise,1,SLAB);
			p.put(x,rise-1,1,STONE);
		}
		for (int s : SIDES) {
			for (int u : new int[]{6,9,14}) {
				int x=u*s;
				p.box(x,1,1,x,30-u,1,STONE);
				p.box(x,1,2,x,6,2,FOOT);
				p.stair(x,7,2,STEP,Direction.NORTH);
				p.box(x,8,2,x,12,2,Blocks.ANDESITE_WALL);
				p.put(x,13,2,CUT);
				p.stair(x,14,2,STEP,Direction.NORTH);
				p.put(x,31-u,1,SLAB);
			}
			for (int u : new int[]{7,8,11,12}) p.box(u*s,14,0,u*s,18,0,ROSE);
			if (front) {
				p.box(11*s,13,0,13*s,16,1,Blocks.AIR);
				p.box(11*s,12,0,13*s,12,1,STONE);
				p.corbel(11*s,16,0,STEP,s<0 ? Direction.EAST : Direction.WEST);
			} else {
				p.box(2*s,8,0,4*s,16,0,ROSE);
				p.box(3*s,8,0,3*s,15,0,Blocks.STAINED_GLASS.white());
			}
		}
		if (front) arch(p,4,BEAM,STONE,STEP);
		int centre=front ? 22 : 21;
		for (int x=-6; x<=6; x++) for (int h=-6; h<=6; h++) {
			int r=x*x+h*h;
			if (r>40) continue;
			boolean spoke=x==0 || h==0 || Math.abs(x)==Math.abs(h);
			Block petal=r<3 ? c.lamp : r>29 ? STONE : spoke ? GREY : r<14 ? Blocks.STAINED_GLASS.white() : ROSE;
			p.put(x,h+centre,0,petal);
			if (r>29 || spoke && r>2) p.put(x,h+centre,1,r>29 ? STONE : Blocks.POLISHED_ANDESITE);
		}
	}

	private void sideWall(int s) {
		var p=hall.at(14*s,0,s<0 ? 1 : 3);
		p.box(18*s,1,0,-9*s,20,0,STONE);
		p.box(18*s,1,0,-9*s,4,0,FOOT);
		for (int z : RIBS) {
			int u=-s*z;
			p.box(u-1,1,1,u+1,6,2,FOOT);
			p.box(u,6,1,u,22,1,STONE);
			p.box(u,6,2,u,15,2,STONE);
			p.stair(u,16,2,STEP,Direction.NORTH);
			p.box(u,7,3,u,9,3,Blocks.ANDESITE_WALL);
			p.put(u,10,3,CUT);
			p.stair(u,11,3,STEP,Direction.NORTH);
			for (int i : SIDES) p.stair(u+i,7,2,STEP,i==1 ? Direction.WEST : Direction.EAST);
			if (z==8) continue;
			int mid=u-3*s;
			p.box(mid-2,5,0,mid+2,19,0,ROUGH);
			for (int i=-1; i<=1; i++) {
				p.box(mid+i,7,0,mid+i,10,0,Blocks.STAINED_GLASS.white());
				p.box(mid+i,14,0,mid+i,19-Math.abs(i),0,i==0 ? ROSE : Blocks.STAINED_GLASS.white());
				p.put(mid+i,13,1,SLAB);
				p.put(mid+i,6,1,SLAB);
			}
			for (int i : SIDES) p.corbel(mid+i,19,1,STEP,i==1 ? Direction.EAST : Direction.WEST);
		}
	}

	private void gallery(int s) {
		c.box(9*s,12,-17,13*s,12,8,BOARDS);
		c.box(8*s,12,-17,8*s,12,8,BEAM);
		c.box(10*s,12,-2,11*s,12,1,Blocks.AIR);
		for (int i=1; i<=8; i++) {
			int z=6-i;
			for (int u=10; u<=11; u++) {
				c.put(u*s,i+3,z,BEAM);
				c.stair(u*s,i+4,z,Blocks.OAK_STAIRS,Direction.NORTH);
			}
			c.box(9*s,i+4,z,9*s,i+5,z,DARK);
			c.box(12*s,i+4,z,12*s,i+5,z,DARK);
		}
		c.box(12*s,13,-2,12*s,13,1,DARK);
		for (int z=-16; z<=8; z++) {
			if ((z+16)%6==0) {
				c.box(9*s,11,z,13*s,11,z,BEAM);
				c.box(9*s,12,z,9*s,13,z,POST);
				c.put(9*s,14,z,Blocks.LANTERN);
			} else hall.at(8*s,z,1).across(0,13,0,Blocks.DARK_OAK_FENCE);
		}
		c.box(s*13,13,-15,13*s,14,-12,Blocks.BOOKSHELF);
		c.put(s*13,15,-14,Blocks.LANTERN);
		for (int z : new int[]{-13,-11,-8,-6})
			c.stair(11*s,13,z,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
		c.put(10*s,13,-9,Blocks.NOTE_BLOCK);
		c.put(10*s,14,-9,Blocks.POTTED_AZURE_BLUET);
		c.box(12*s,5,-15,13*s,5,-5,BOARDS);
		for (int z : new int[]{-15,-11,-6}) {
			hall.at(12*s,z,s<0 ? 3 : 1).workstation(0,5,0,Blocks.BARREL);
			c.put(12*s,6,z,z==-11 ? Blocks.CAKE : Blocks.LANTERN);
		}
		c.put(12*s,5,-8,Blocks.WATER_CAULDRON);
	}

	private void vault() {
		for (int z : RIBS) {
			for (int s : SIDES) {
				int x=8*s;
				c.box(x,5,z-1,x,18,z+1,STONE);
				c.box(x,5,z,9*s,18,z,STONE);
				c.box(7*s,5,z,7*s,6,z,STONE);
				c.box(7*s,7,z,7*s,15,z,Blocks.ANDESITE_WALL);
				c.put(7*s,16,z,CUT);
				c.box(7*s,17,z,9*s,17,z,STONE);
				for (int i=1; i<=7; i++) {
					int h=switch (i) { case 7 -> 18; case 6 -> 21; case 5 -> 23; case 4 -> 24; case 3 -> 25; default -> 26; };
					c.box(s*i,h,z,s*i,32-i,z,STONE);
					hall.corbel(s*i,h-1,z,STEP,s<0 ? Direction.WEST : Direction.EAST);
				}
				if (z==8) continue;
				for (int i=1; i<=5; i++) {
					if (i!=3) hall.corbel(x,16,z+i,STEP,i<3 ? Direction.NORTH : Direction.SOUTH);
					c.box(x,17,z+i,x,18,z+i,STONE);
				}
			}
			c.box(0,26,z,0,32,z,STONE);
			c.put(0,25,z,CUT);
		}
		c.box(0,29,-17,0,30,8,BEAM);
		for (int z : new int[]{-13,-7,-1,5}) chandelier(z);
	}

	private void chandelier(int z) {
		c.box(0,16,z,0,28,z,Blocks.IRON_CHAIN);
		c.put(0,15,z,Blocks.PEARLESCENT_FROGLIGHT);
		var pendant=Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING,Direction.DOWN);
		for (int s : SIDES) {
			c.box(s,15,z,2*s,15,z,ROSE);
			c.box(0,15,z+s,0,15,z+2*s,ROSE);
			c.put(s,15,z+1,ROSE);
			c.put(s,15,z-1,ROSE);
			c.put(s*2,14,z,ROSE);
			c.put(0,14,z+s*2,ROSE);
			c.state(s*2,13,z,pendant);
			c.state(0,13,z+2*s,pendant);
		}
		c.put(0,14,z,ROSE);
		c.state(0,13,z,pendant);
		c.state(0,12,z,pendant);
	}

	private void roof() {
		for (int x=-16; x<=16; x++) {
			if (!c.near(x,-20,x,10)) continue;
			int d=Math.abs(x), h=34-d;
			c.box(x,h-1,-19,x,h-1,9,d>14 ? BEAM : Blocks.DARK_OAK_PLANKS);
			if (d==0) c.box(x,h,-20,x,h,10,LEAD);
			else for (int z=-20; z<=10; z++) {
				boolean cap=z < -18 || z>=9;
				c.stair(x,h,z,cap ? STEP : Blocks.DEEPSLATE_TILE_STAIRS,x<0 ? Direction.EAST : Direction.WEST);
			}
			if (d<=9) for (int z : new int[]{-17,-5,7}) c.put(x,h+1,z,Blocks.DEEPSLATE_TILE_SLAB);
		}
		for (int z : new int[]{-19,9}) {
			c.box(0,34,z,0,36,z,STONE);
			c.put(0,37,z,Blocks.ANDESITE_WALL);
			c.put(0,38,z,Blocks.LANTERN);
		}
		// Projecting choir lights sit between the lead seams, clear of the kitchen flues.
		for (int s : SIDES) for (int z : new int[]{-9,2}) {
			KingdomLot light=hall.at(s*9,z,s<0 ? 1 : 3);
			for (int x=-2;x<=2;x++) {
				int h=30-Math.abs(x);
				light.box(x,25,0,x,h-1,0,Math.abs(x)==2 ? POST : DARK);
				for (int j=0;j<h-25;j++) {
					light.box(x,25+j,-j,x,h-1,-j,DARK);
					if (x!=0) light.stair(x,h,-j,Blocks.DEEPSLATE_TILE_STAIRS,x<0 ? Direction.EAST : Direction.WEST);
					else light.put(x,h,-j,LEAD);
				}
				if (x!=0) light.stair(x,h,1,BRACE,x<0 ? Direction.EAST : Direction.WEST);
				else light.put(x,h,1,BEAM);
			}
			light.box(-1,26,0,1,27,0,ROSE);
			light.put(0,27,0,Blocks.SEA_LANTERN);
			light.put(0,28,0,CUT);
			light.box(-2,25,1,2,25,1,Blocks.DARK_OAK_SLAB);
		}
		// Tall chimney over the working ovens, paired flues, with a lip of stone below the coping.
		c.box(12,5,-14,13,25,-12,ROUGH);
		for (int z : new int[]{-14,-13,-12})
			hall.at(12,z,1).workstation(0,5,0,z==-13 ? Blocks.SMOKER : Blocks.FURNACE);
		for (int h : new int[]{22,25}) c.box(11,h,-15,14,h,-11,STONE);
		for (int z : new int[]{-14,-12}) c.box(12,26,z,13,27,z,Blocks.BRICKS);
	}

	private void feast() {
		for (int x=-1; x<=1; x++) for (int z=-12; z<=8; z++)
			c.put(x,5,z,Math.abs(x)==1 && z%4==0 ? Blocks.CARPET.white() : BLOOM);
		for (int s : SIDES) {
			int x=4*s;
			for (int z=-11; z<=1; z++) {
				if (z==-5 || z==-4) continue;
				c.put(x,5,z,Blocks.STRIPPED_OAK_WOOD);
				if (z%2!=0) {
					c.stair(3*s,5,z,BRACE,s<0 ? Direction.EAST : Direction.WEST);
					c.stair(5*s,5,z,BRACE,s>0 ? Direction.EAST : Direction.WEST);
					c.put(x,6,z,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
				} else c.put(x,6,z,z==-10 || z==0 ? Blocks.CAKE : z==-6 ? Blocks.POTTED_PINK_TULIP : Blocks.LANTERN);
			}
			c.box(3*s,5,5,5*s,5,5,DARK);
			c.put(s*4,6,5,Blocks.POTTED_PINK_TULIP);
			c.put(s*5,6,5,Blocks.LANTERN);
		}
		c.box(-6,5,-17,6,5,-14,DARK);
		for (int x=-5; x<=5; x++) c.stair(x,5,-13,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		c.box(-4,6,-15,4,6,-15,BOARDS);
		for (int x : new int[]{-4,-2,0,2,4}) {
			c.stair(x,6,-16,BRACE,Direction.NORTH);
			c.put(x,7,-15,x==0 ? Blocks.CAKE : Blocks.POTTED_OXEYE_DAISY);
		}
		for (int x : new int[]{-5,5}) c.put(x,6,-16,Blocks.LANTERN);
	}

	private void belfry() {
		// The west lookout interrupts the long slope, its stone base shared with the north buttress.
		c.box(-19,1,-17,-14,23,-12,STONE);
		for (int y : new int[]{5,12,19}) {
			c.box(-19,y,-15,-19,y+3,-14,ROUGH);
			c.box(-17,y,-12,-16,y+3,-12,ROSE);
		}
		for (int y : new int[]{23,31}) {
			c.box(-20,y,-18,-13,y,-11,STONE);
			c.box(-19,y+1,-17,-14,y+1,-12,GREY);
		}
		for (int x : new int[]{-19,-14}) for (int z : new int[]{-17,-12}) {
			c.box(x,24,z,x,30,z,STONE);
			c.put(x,30,z,CUT);
		}
		c.box(-19,30,-15,-14,30,-15,BEAM);
		c.box(-17,27,-15,-16,29,-14,Blocks.CHISELED_COPPER.waxed().exposed());
		c.box(-18,26,-16,-15,26,-13,Blocks.CUT_COPPER.waxed().exposed());
		c.box(-17,24,-15,-17,25,-15,Blocks.IRON_CHAIN);
		for (int h=0; h<4; h++) {
			int r=3-h;
			c.box(-17-r,32+h,-15-r,-16+r,32+h,-14+r,LEAD);
		}
		c.box(-17,36,-15,-16,36,-14,Blocks.DEEPSLATE_TILE_SLAB);
	}
}
