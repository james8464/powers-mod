package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Volcanic shelves in the lake around the vault. The city supplies a bed
 * at -10 with ten blocks of water over it. Never excavate that water. */
final class SeaGarden {
	private static final int BED=-10;
	private static final Block INK=Blocks.OBSIDIAN;
	private static final Block BASALT=Blocks.SMOOTH_BASALT;
	private static final Block SHELL=Blocks.CALCITE;
	private static final Block DEEP=Blocks.DARK_PRISMARINE;
	private static final Block SEA=Blocks.PRISMARINE;
	private static final Block SAND=Blocks.SANDSTONE;
	private static final Block DARK=Blocks.BLACKSTONE;

	// Tilt is the eastward displacement of the north end. The long seams
	// between the four large colonies stay well below the sailing depth.
	private record Shelf(int x,int z,int width,int length,int crest,int tilt) {
		int top(int u,int v,double swell) {
			if (Math.abs(u-x)>width+Math.abs(tilt) || Math.abs(v-z)>length) return BED;
			double a=(v-z)/(double)length,b=(u-x+a*tilt)/width;
			double ridge=Math.max(Math.max(Math.abs(a),Math.abs(b)),.73*(Math.abs(a)+Math.abs(b)));
			return Math.min(crest,BED+(int)Math.round((crest-BED)*(1-ridge*ridge)+swell));
		}
	}

	private static final Shelf[] SHELVES={
			// Broken fan of lava on the west side of the southern tongue.
			new Shelf(-66,82,13,9,2,-5), new Shelf(-73,76,8,7,0,-4),
			new Shelf(-58,91,12,6,-3,-7), new Shelf(-49,93,5,6,-1,0),
			new Shelf(-86,73,7,9,-5,-2), new Shelf(-39,102,9,6,-6,-4),
			new Shelf(-32,111,6,4,-8,3), new Shelf(-42,82,4,3,-7,2),
			// Two banks. Leave the channel through the arch open.
			new Shelf(55,83,9,10,1,1), new Shelf(48,91,6,9,-2,5),
			new Shelf(79,76,9,8,2,4), new Shelf(85,69,6,10,-3,3),
			new Shelf(79,87,7,4,-5,-4), new Shelf(62,91,5,5,-6,-3),
			new Shelf(33,95,10,4,-7,0), new Shelf(38,107,11,5,-5,3),
			new Shelf(58,106,8,4,-7,-3), new Shelf(73,92,4,3,-7,1),
			// Fracture under the blue spires, with a second, lower ledge.
			new Shelf(-94,-57,8,13,3,4), new Shelf(-92,-43,9,8,0,-2),
			new Shelf(-100,-67,5,8,-3,-4), new Shelf(-87,-66,6,8,-1,3),
			new Shelf(-105,-43,8,5,-6,-2), new Shelf(-86,-32,5,8,-5,2),
			new Shelf(-98,-25,7,6,-7,-2), new Shelf(-75,-71,4,7,-6,-2),
			// Three pale shoulders with a black point beside the cups.
			new Shelf(77,-69,12,10,1,4), new Shelf(89,-67,8,9,0,2),
			new Shelf(69,-75,7,11,-3,-4), new Shelf(95,-60,4,7,-2,1),
			new Shelf(76,-58,6,4,-6,0), new Shelf(97,-50,7,6,-6,4),
			new Shelf(57,-78,4,8,-7,2), new Shelf(82,-88,7,5,-6,-3),
			// Sheared fins of volcanic glass break the water between the branches.
			new Shelf(-82,75,4,4,6,-1), new Shelf(-79,77,3,4,3,-2),
			new Shelf(-51,90,4,3,4,2), new Shelf(-47,91,2,2,2,0),
			new Shelf(47,87,3,4,4,2), new Shelf(50,85,3,2,2,1),
			new Shelf(84,74,4,4,5,-2), new Shelf(88,71,3,3,3,-2),
			new Shelf(-101,-61,3,4,7,-1), new Shelf(-104,-66,3,4,3,1),
			new Shelf(-88,-39,3,5,4,-2), new Shelf(-91,-36,2,3,2,-1),
			new Shelf(68,-74,4,3,3,1), new Shelf(70,-78,3,3,5,0),
			new Shelf(91,-64,4,3,4,-2), new Shelf(95,-63,2,3,2,-2),
			// Submerged outliers. Two long steps of obsidian face the city.
			new Shelf(104,26,8,13,-6,5), new Shelf(98,40,7,10,-4,5),
			new Shelf(113,13,4,9,-7,-2), new Shelf(108,-24,6,14,-5,-5),
			new Shelf(90,-31,5,9,-7,-1), new Shelf(116,-10,4,7,-8,-2),
			new Shelf(-91,39,6,13,-6,-6), new Shelf(-100,35,10,6,-4,-7),
			new Shelf(-109,19,7,9,-7,2), new Shelf(-112,-10,8,10,-6,0),
			new Shelf(-61,-91,10,5,-5,-3), new Shelf(-48,-97,12,6,-7,-4),
			new Shelf(-31,-104,7,4,-6,-2), new Shelf(-18,-107,8,5,-4,-4),
			new Shelf(10,-114,13,6,-7,4), new Shelf(20,-108,8,7,-4,5),
			new Shelf(31,-99,8,5,-5,-1), new Shelf(46,-94,10,4,-7,5)
	};

	private SeaGarden() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-134,-134,134,134)) return;
		int[] bed=null;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int rr=x*x+z*z;
			if (rr<74*74 || rr>134*134 || z>=0 && Math.abs(x)<=17) continue;
			if (bed==null) bed=new int[256];
			double drift=RealmLandscape.noise(x+771,z-288,8);
			int y=BED;
			for (var s:SHELVES) y=Math.max(y,s.top(x,z,drift));
			bed[(x-c.minX)*16+z-c.minZ]=y-BED+1;
			if (y>BED) rock(c,x,z,y,drift);
			else shoal(c,x,z,Math.sqrt(rr),drift);
		}
		if (bed==null) return;
		for (Pool p:POOLS) if (c.near(p.x-4,p.z-4,p.x+4,p.z+4)) p.plant(c,bed);
		SeaCoral.paint(c);
	}

	private static void rock(KingdomCanvas c,int x,int z,int top,double drift) {
		c.box(x,BED,z,x,top,z,INK);
		// Cooled edges run below an irregular black glass lip. The band
		// of old shells is thinner on the steeper side of each shelf.
		if (top>-8) c.put(x,top-1,z,drift<-.3?DARK:BASALT);
		Block skin=top>=0?INK:top<=-8?SEA:drift>.16?DARK:BASALT;
		if (top==-5 || top==-4 && drift<-.4) skin=drift<0?SHELL:Blocks.DEAD_BRAIN_CORAL_BLOCK;
		if (top==-7 && drift>0) skin=DEEP;
		c.put(x,top,z,skin);
		if (top==-1 && drift<-.42) wet(c,x,0,z,Blocks.BLACKSTONE_SLAB);
		if (top>=2 && drift>.15) c.put(x,top+1,z,Blocks.BLACKSTONE_SLAB);
		if (top>=5) c.put(x,top-2,z,Blocks.CRYING_OBSIDIAN);
	}

	// Fragmentary streamers of a pale old pavement and the torn dark
	// edge of the lake, seen through the water from the high gallery.
	private static void shoal(KingdomCanvas c,int x,int z,double r,double drift) {
		if (r<79 || r>131) return;
		double bank=RealmLandscape.noise(x-918,z+415,22);
		double depth=r+6*bank+2*drift;
		Block t;
		if (depth>=119 && depth<126) {
			if (drift<-.32) return;
			t=depth<120?DEEP:depth>124?BASALT:drift>.15?INK:DARK;
		} else if (depth>=86 && depth<=93 && bank<.38) {
			int line=(int)depth;
			t=switch (line) {
				case 86,92,93 -> DEEP;
				case 87,91 -> drift<0?SEA:SAND;
				case 89 -> drift>.33?SHELL:Blocks.CUT_SANDSTONE;
				default -> drift<-.25?Blocks.DEAD_HORN_CORAL_BLOCK:SAND;
			};
		} else if (depth>96 && depth<118 && drift>.41) t=bank>0?SEA:SAND;
		else return;
		c.put(x,BED,z,t);
	}

	private static void wet(KingdomCanvas c,int x,int y,int z,Block block) {
		c.state(x,y,z,block.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true));
	}

	// The little gardens sit on the sloping sill. Rotating the plan also
	// rotates the edge of the broken stair under the coral fans.
	private record Pool(int x,int z,int turn,String[] plan,Block colony,Block fan,Block flower) {
		void plant(KingdomCanvas c,int[] bed) {
			int dx=turn==0?1:turn==2?-1:0, dz=turn==1?1:turn==3?-1:0;
			Direction up=switch (turn) {case 0->Direction.NORTH; case 1->Direction.EAST;
				case 2->Direction.SOUTH; default->Direction.WEST;};
			for (int row=0;row<plan.length;row++) for (int col=0;col<plan[row].length();col++) {
				char glyph=plan[row].charAt(col);
				if (glyph=='.') continue;
				int u=col-plan[row].length()/2,v=row-plan.length/2;
				int a=x+dx*u-dz*v,b=z+dz*u+dx*v;
				if (!c.near(a,b,a,b)) continue;
				int h=bed[(a-c.minX)*16+b-c.minZ];
				if (h==0) continue;
				int y=BED+h;
				if (y>=0) continue;
				switch (glyph) {
					case 'g' -> {
						c.put(a,y-1,b,SEA);
						c.put(a,y,b,Blocks.SEAGRASS);
					}
					case 'k' -> {
						int end=Math.min(-2,y+3+(row&1));
						if (end<=y) continue;
						c.put(a,y-1,b,SAND);
						c.box(a,y,b,a,end-1,b,Blocks.KELP_PLANT);
						c.state(a,end,b,Blocks.KELP.defaultBlockState().setValue(BlockStateProperties.AGE_25,25));
					}
					case 'f','c' -> {
						c.put(a,y-1,b,colony);
						wet(c,a,y,b,glyph=='f'?fan:flower);
					}
					case '2','3','4' -> {
						c.put(a,y-1,b,DEEP);
						c.state(a,y,b,Blocks.SEA_PICKLE.defaultBlockState()
								.setValue(BlockStateProperties.WATERLOGGED,true)
								.setValue(BlockStateProperties.PICKLES,glyph-'0'));
					}
					case '-' -> wet(c,a,y,b,Blocks.PRISMARINE_SLAB);
					case '=' -> c.state(a,y,b,Blocks.BLACKSTONE_STAIRS.defaultBlockState()
							.setValue(BlockStateProperties.HORIZONTAL_FACING,up)
							.setValue(BlockStateProperties.WATERLOGGED,true));
					default -> throw new IllegalArgumentException("Unknown tidepool cell");
				}
			}
		}
	}

	private static final String[] SPUR={"...g...",".gg..k.","..f2cg.",".ffc--.","g.=.f..","..g...."};
	private static final String[] CRACK={"k...g..","kk.g.g.",".g.ccf.",".-3fc..","..g.g.."};
	private static final String[] STEP={"..c....",".-.ff..","..c4c-.","..==.g.",".g...gk","....k.."};
	private static final String[] GRASS={"..gk....",".kgg..g.",".g.kggc.","..g.2cf.","...g...."};

	private static Pool lilac(int x,int z,int turn,String[] plan) {
		return new Pool(x,z,turn,plan,Blocks.BUBBLE_CORAL_BLOCK,Blocks.BUBBLE_CORAL_FAN,Blocks.BUBBLE_CORAL);
	}

	private static Pool pink(int x,int z,int turn,String[] plan) {
		return new Pool(x,z,turn,plan,Blocks.BRAIN_CORAL_BLOCK,Blocks.BRAIN_CORAL_FAN,Blocks.BRAIN_CORAL);
	}

	private static Pool blue(int x,int z,int turn,String[] plan) {
		return new Pool(x,z,turn,plan,Blocks.TUBE_CORAL_BLOCK,Blocks.TUBE_CORAL_FAN,Blocks.TUBE_CORAL);
	}

	private static Pool gold(int x,int z,int turn,String[] plan) {
		return new Pool(x,z,turn,plan,Blocks.HORN_CORAL_BLOCK,Blocks.HORN_CORAL_FAN,Blocks.HORN_CORAL);
	}

	private static final Pool[] POOLS={
			lilac(-39,101,0,SPUR),pink(-32,112,3,CRACK),blue(-52,93,1,STEP),
			lilac(-59,78,2,GRASS),gold(-76,83,0,CRACK),lilac(-86,72,2,STEP),
			gold(-43,83,3,GRASS),pink(-91,39,3,STEP),gold(-104,35,2,SPUR),
			blue(-110,21,3,GRASS),lilac(-110,-13,1,CRACK),pink(-98,-26,0,GRASS),
			blue(-106,-44,1,STEP),gold(-86,-34,2,SPUR),lilac(-82,-60,3,CRACK),
			blue(-100,-68,2,GRASS),blue(-75,-71,1,SPUR),pink(-61,-91,2,STEP),
			lilac(-50,-96,1,GRASS),gold(-30,-104,2,SPUR),blue(-15,-108,1,CRACK),
			lilac(11,-115,2,GRASS),gold(21,-108,3,STEP),pink(31,-98,0,CRACK),
			blue(46,-94,1,GRASS),gold(58,-79,3,SPUR),pink(81,-87,2,STEP),
			gold(76,-58,3,GRASS),blue(97,-50,3,CRACK),gold(91,-31,0,STEP),
			lilac(108,-20,1,GRASS),pink(115,-8,1,SPUR),blue(113,13,3,STEP),
			blue(100,29,1,CRACK),lilac(97,43,0,GRASS),pink(88,67,3,STEP),
			gold(80,87,1,SPUR),pink(73,94,0,STEP),blue(50,91,3,CRACK),
			lilac(34,96,1,GRASS),gold(39,106,0,STEP),pink(58,106,2,GRASS)
	};
}
