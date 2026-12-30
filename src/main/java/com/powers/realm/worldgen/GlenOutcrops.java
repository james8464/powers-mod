package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.PinkGlen.surface;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The scar above the spring, the windward crags and the damp flanks
 * of Pink Glen. Positions here are measured from the sheep meadow. */
final class GlenOutcrops {
	private static final Block GREY=Blocks.ANDESITE;
	private static final Block DARK=Blocks.TUFF;
	private static final Block WET=Blocks.MOSSY_COBBLESTONE;
	private static final Block GREEN=Blocks.MOSS_BLOCK;
	private static final Block PINE=Blocks.SPRUCE_WOOD;
	private static final Block TIPS=Blocks.SPRUCE_LEAVES;

	private GlenOutcrops() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-80,-80,80,80)) return;
		int a=Math.max(0,Math.max(c.minX,-15-c.minX));
		int b=Math.max(0,Math.max(c.minZ,-15-c.minZ));
		if (a*a+b*b>82*82) return;
		faces(c);
		if (c.near(-69,-49,-18,-21)) spring(c);
		if (c.near(-34,-78,50,-38)) crown(c);
		if (c.near(43,-47,76,51)) sunrise(c);
		if (c.near(-76,-37,-46,42)) sunset(c);
		if (c.near(-47,34,48,74)) saddle(c);
	}

	// Soil stays on the shoulders. Remove the cap of dirt only where a
	// vertical face exposes it. Follow the local pitch of the strata down
	// to the foot of that face, with a steeper dip on the western side.
	private static void faces(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int r=x*x+z*z;
			if (r>80*80 || r<36*36) continue;
			int top=surface(x,z);
			if (top<26) {
				if (top>=16 && r>53*53 && r<73*73) talus(c,x,z,top);
				continue;
			}
			int low=Math.min(Math.min(surface(x+1,z),surface(x-1,z)),
					Math.min(surface(x,z+1),surface(x,z-1)));
			if (top-low<2) continue;
			boolean spray=x>=-39 && x<=-23 && z>=-38 && z<=-22;
			double soil=noise(x-2,z+193,5);
			boolean rim=r<73*73 && (soil>-.22 || top-low>8);
			int start=Math.max(low+1,spray?26:15);
			if (rim) c.put(x,top+1,z,Blocks.AIR);
			if (start<=top) seam(c,x,z,start,rim?top:top-1,rim && soil>.28);
		}
	}

	// On the floor below a fault the nearer blocks are coarse; small,
	// greener fragments have rolled out into the light. Follow the fold
	// along its local radius, never through the spring or the birch stand.
	private static void talus(KingdomCanvas c,int x,int z,int floor) {
		// The oldest oak leans over the south-west cut.
		if (x>=-48 && x<=-42 && z>=31 && z<=39) return;
		int outwardX=Integer.signum(x),outwardZ=Integer.signum(z);
		int rise=0;
		for (int d=1;d<=6;d++) {
			int edge=Math.max(surface(x+d*outwardX,z),surface(x,z+d*outwardZ));
			if (edge>=27) rise=Math.max(rise,Math.min(15,edge-floor)-2*d);
		}
		if (rise<1) return;
		double cleft=noise(x+202,z-3,7);
		int ledge=(int)Math.round(rise*(.61+cleft*.45)+noise(x,z-101,3)*2);
		if (ledge<3) return;
		// Leave the first two grazing steps untouched: a line of little
		// stones here turns even a five-block cliff into a staircase.
		int tip=Math.max(24,floor+ledge);
		seam(c,x,z,floor+1,tip,cleft<.1);
	}

	private static void seam(KingdomCanvas c,int x,int z,int bottom,int top,boolean green) {
		double shear=noise(x+43,z-117,5);
		double rain=noise(x-309,z+89,8);
		int line=(int)Math.round(30+shear*2+rain*4+(x<0?.33*x+.17*z:-.21*x+.12*z));
		if (x< -25) line+=16;
		else if (x>28) line+=10;
		for (int y=bottom;y<=top;y++) {
			int depth=top-y,band=y-line;
			Block rock=band< -4?DARK:band<0?GREY:band<5?Blocks.STONE:band<7?GREY:Blocks.STONE;
			if (band==0 && shear<.28 && x>0) rock=Blocks.DIORITE;
			if (depth<3 && rain<-.18) rock=GREY;
			if (band>5 && depth<5 && shear>.28) rock=DARK;
			if (band>9 && band<13 && shear<-.29) rock=GREY;
			if (band==1 && shear<-.21) rock=Blocks.COBBLESTONE;
			if (rain>.33 && depth<4 && shear>.06) rock=depth==0?GREEN:WET;
			if (green && depth<=1) rock=depth==0?GREEN:WET;
			c.put(x,y,z,rock);
		}
	}

	// Two hand-drawn profiles for each fractured slab. Read the digits
	// along the crest. The lip sets projection, the skyline sets height.
	// An underside above grade lets a sheet hang clear of the next one.
	private static void slab(KingdomCanvas c,int x,int z,Direction face,int base,int underside,
			String lip,String skyline) {
		int nx=face.getStepX(),nz=face.getStepZ();
		int end=lip.length()-1;
		int u=x+nz*end,v=z-nx*end;
		if (!c.near(Math.min(x,u)-9,Math.min(z,v)-9,Math.max(x,u)+9,Math.max(z,v)+9)) return;
		for (int i=0;i<=end;i++) {
			int w=lip.charAt(i)-'0',high=base+skyline.charAt(i)-'0';
			for (int j=0;j<=w;j++) {
				int a=x+nz*i+nx*j,b=z-nx*i+nz*j;
				if (!c.near(a,b,a,b)) continue;
				int h=surface(a,b);
				int outer=w-j;
				int drop=outer==0?2:outer<=2?1:0;
				if (underside==0 && outer<3) {
					double split=.5+.23*noise(a+431,b,5);
					drop=Math.max(drop,(int)Math.round((high-h)*split*(3-outer)/3));
				}
				int top=Math.max(24,high-drop);
				if (top<=h) continue;
				int low=underside==0?h+1:Math.max(h+1,underside+(outer==0?2:outer==1?1:0));
				if (a>=-39 && a<=-23 && b>=-38 && b<=-22) low=Math.max(low,26);
				if (low>top) continue;
				boolean damp=outer>0 && noise(a-87,b+633,5)>.04 || high<26 && outer==0;
				seam(c,a,b,low,top,damp);
			}
		}
	}

	private static void spring(KingdomCanvas c) {
		// Broken nose on the west. A much thinner shelf casts the shadow
		// across the falls. No new block reaches the stream or its source.
		slab(c,-60,-39,Direction.SOUTH,22,0,"135667965554321","024555678766422");
		slab(c,-57,-42,Direction.SOUTH,33,28,"1234765666554321","0123444668886431");
		slab(c,-48,-38,Direction.SOUTH,31,26,"3456789987543433","1245788754446522");
		slab(c,-44,-41,Direction.SOUTH,41,36,"12456687654332","22333565233310");
		slab(c,-33,-35,Direction.SOUTH,29,26,"23566656631","43232235443");
		slab(c,-30,-40,Direction.SOUTH,34,31,"334556321","653233421");
		slab(c,-22,-35,Direction.SOUTH,22,0,"25674","14554");
		// A dark fissure and exposed roots above the outflow.
		c.box(-40,30,-31,-40,35,-31,DARK);
		c.box(-40,33,-30,-40,36,-30,WET);
		c.box(-39,35,-30,-39,37,-30,Blocks.ROOTED_DIRT);
		c.box(-39,36,-29,-38,37,-29,Blocks.AZALEA_LEAVES);
		c.put(-38,36,-28,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(-38,36,-29,Blocks.ROOTED_DIRT);
		c.put(-38,35,-29,Blocks.HANGING_ROOTS);
		moss(c,-40,33,-29,5);
		moss(c,-39,35,-29,3);
		moss(c,-38,35,-28,2);
		c.box(-31,30,-30,-30,31,-30,WET);
		c.box(-31,31,-29,-29,31,-29,GREEN);
		moss(c,-31,30,-29,4);
		moss(c,-30,30,-29,2);
		moss(c,-29,30,-29,3);
		c.put(-29,32,-29,Blocks.FERN);
		c.put(-32,30,-29,Blocks.AZALEA_LEAVES);
		c.put(-32,31,-29,GREEN);
		boulder(c,-47,-28,0);
		boulder(c,-43,-26,1);
		pine(c,-43,-38,49,0,9);
	}

	private static void crown(KingdomCanvas c) {
		// A cleft behind the arch. The thin pale blade on the right
		// projects in front of the darker massif and catches the sunrise.
		slab(c,-21,-68,Direction.SOUTH,27,0,"14567874332365421","12477766212334421");
		slab(c,-18,-71,Direction.SOUTH,40,32,"22455676665332","23477997544531");
		slab(c,-13,-72,Direction.SOUTH,48,40,"256754331","033565411");
		slab(c,-2,-71,Direction.SOUTH,30,0,"45665423456675423","77652213445666521");
		slab(c,4,-72,Direction.SOUTH,39,32,"234566653343212","024556755544311");
		slab(c,19,-69,Direction.SOUTH,32,0,"2367655443654321","0334699866665210");
		slab(c,28,-64,Direction.SOUTH,26,0,"22344566231","45324478531");
		slab(c,38,-59,Direction.WEST,25,0,"2355433135","1236786641");
		boulder(c,31,-51,2);
		pine(c,24,-64,39,3,7);
	}

	private static void sunrise(KingdomCanvas c) {
		slab(c,49,-45,Direction.WEST,23,0,"24321345676532","03543456887531");
		slab(c,61,-35,Direction.WEST,27,0,"245566879866653","222456765443211");
		slab(c,65,-27,Direction.WEST,36,27,"344679986432","223445687531");
		slab(c,65,-18,Direction.WEST,24,0,"344548986445654334566421","023555655523335665554433");
		slab(c,67,-16,Direction.WEST,33,27,"234565887766321","335888643322112");
		slab(c,65,4,Direction.WEST,24,0,"45675684343321","66555432334421");
		slab(c,65,16,Direction.WEST,26,0,"2334668654311","0136778542110");
		slab(c,58,25,Direction.WEST,24,0,"24568565443","33455676744");
		slab(c,47,36,Direction.WEST,27,0,"133454241","244533211");
		boulder(c,54,-15,0);
		boulder(c,55,18,1);
		boulder(c,49,30,3);
		pine(c,58,-22,41,1,10);
		pine(c,54,29,33,1,6);
		if (c.near(56,-10,68,4)) eastHollow(c);
		// A split vein of pale stone across the upper face. Thin ledges
		// catch the wet soil shed by a spruce growing out of the fissure.
		slab(c,66,-6,Direction.WEST,34,30,"23445554443543312","45322234455566544");
		slab(c,67,1,Direction.WEST,31,27,"3356675321","1233544412");
		c.box(60,31,4,62,32,6,WET);
		c.box(60,33,4,62,33,5,GREEN);
		c.box(59,32,3,60,32,5,Blocks.AZALEA_LEAVES);
		c.put(59,31,3,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(60,34,4,Blocks.FERN);
		moss(c,60,30,6,4);
		moss(c,60,30,5,2);
		moss(c,59,31,4,3);
	}

	private static void sunset(KingdomCanvas c) {
		slab(c,-64,-22,Direction.EAST,25,0,"25444467655442","22478885544420");
		slab(c,-69,-8,Direction.EAST,22,0,"455678988664211","455464456788531");
		slab(c,-66,12,Direction.EAST,24,0,"44665779777556633221","23456687655344432211");
		slab(c,-61,25,Direction.EAST,23,0,"244776654554221","122356688665332");
		slab(c,-54,33,Direction.EAST,21,0,"325685553221","124568876442");
		boulder(c,-55,1,0);
		boulder(c,-51,25,1);
		pine(c,-56,20,28,0,7);
		c.box(-61,27,12,-59,27,14,GREY);
		c.box(-61,28,12,-59,28,14,GREEN);
		c.box(-59,27,13,-58,27,15,Blocks.AZALEA_LEAVES);
		c.put(-60,29,13,Blocks.FLOWERING_AZALEA);
		c.put(-59,29,14,Blocks.FERN);
		moss(c,-58,26,14,3);
		moss(c,-58,26,15,2);
		if (c.near(-66,2,-56,12)) westHollow(c);
	}

	private static void saddle(KingdomCanvas c) {
		slab(c,-28,56,Direction.NORTH,23,0,"254467542113654","125699875444331");
		slab(c,-12,66,Direction.NORTH,26,0,"35676655653","01367777531");
		slab(c,15,68,Direction.NORTH,24,0,"14565579877445566545321","02235566876444676654331");
		slab(c,35,56,Direction.NORTH,24,0,"333465678642","112344455432");
		slab(c,43,49,Direction.NORTH,26,0,"323457543","134454431");
		boulder(c,31,45,3);
		boulder(c,18,54,0);
		boulder(c,-10,56,3);
	}

	// A dry apron opens into a damp chamber beneath the eastern horn.
	// Preserve an unbroken wall behind the recess. None of the moss is
	// climbable, and there is no new liquid source to flood the meadow.
	private static void eastHollow(KingdomCanvas c) {
		c.box(60,20,-4,67,20,1,DARK);
		c.box(61,21,-4,67,23,1,Blocks.AIR);
		c.box(59,21,-3,62,23,1,Blocks.AIR);
		c.box(62,24,-3,66,25,0,Blocks.AIR);
		c.box(59,20,-2,63,20,0,GREEN);
		c.box(64,20,-2,66,20,-1,Blocks.CLAY);
		c.box(66,21,-4,67,21,-3,WET);
		c.box(67,21,-1,67,23,1,DARK);
		c.box(67,23,-3,67,24,-2,WET);
		c.box(63,21,-4,65,21,-4,Blocks.MOSSY_COBBLESTONE_SLAB);
		c.put(62,21,-4,GREEN);
		c.put(62,22,-4,Blocks.FERN);
		c.put(65,21,1,WET);
		c.put(66,21,1,GREEN);
		c.put(66,22,1,Blocks.FERN);
		c.box(61,24,-4,61,25,1,GREY);
		c.box(60,24,-3,60,25,0,WET);
		c.box(59,25,-2,59,25,0,Blocks.AZALEA_LEAVES);
		c.put(59,24,-2,Blocks.FLOWERING_AZALEA_LEAVES);
		c.put(60,25,-4,GREEN);
		c.put(60,26,-4,Blocks.FERN);
		c.box(61,24,-3,61,27,-3,Blocks.ROOTED_DIRT);
		c.box(61,26,-3,63,26,-3,Blocks.SPRUCE_WOOD);
		c.put(61,23,-3,Blocks.HANGING_ROOTS);
		moss(c,60,23,0,2);
		moss(c,60,23,-1,1);
		moss(c,63,25,-3,3);
		moss(c,64,25,-3,2);
		moss(c,66,25,-1,1);
		c.state(67,22,-2,Blocks.GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.EAST,true));
		c.state(66,22,0,Blocks.GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.EAST,true));
	}

	private static void westHollow(KingdomCanvas c) {
		// Shallow split in a pile of fallen rock. The short surviving
		// shaft of a snapped tree is caught between two halves.
		c.box(-65,19,4,-59,19,9,DARK);
		c.box(-64,20,5,-57,22,7,Blocks.AIR);
		c.box(-62,20,4,-59,23,8,Blocks.AIR);
		c.box(-64,20,8,-63,21,9,WET);
		c.box(-65,20,5,-65,22,7,GREY);
		c.box(-62,19,5,-59,19,6,GREEN);
		c.box(-60,24,4,-58,25,7,GREY);
		c.box(-58,24,5,-57,24,6,DARK);
		c.box(-58,23,4,-58,23,6,WET);
		c.box(-64,23,6,-62,24,6,DARK);
		c.put(-62,23,6,Blocks.HANGING_ROOTS);
		c.put(-64,19,7,GREEN);
		c.put(-64,20,7,Blocks.FERN);
		c.box(-60,20,8,-60,22,8,PINE);
		c.box(-60,21,8,-59,21,8,PINE);
		c.box(-59,22,8,-59,24,8,PINE);
		c.box(-59,24,8,-58,24,8,PINE);
		c.put(-58,25,8,Blocks.SPRUCE_LOG);
		c.put(-59,20,8,Blocks.HANGING_ROOTS);
		c.box(-60,23,8,-60,24,8,Blocks.ROOTED_DIRT);
		c.put(-59,22,9,GREEN);
		c.put(-59,23,9,Blocks.FERN);
		moss(c,-58,22,4,2);
		moss(c,-58,22,5,1);
		moss(c,-60,23,7,2);
	}

	private static void moss(KingdomCanvas c,int x,int y,int z,int length) {
		if (!c.near(x,z,x,z)) return;
		c.put(x,y+1,z,Blocks.ROOTED_DIRT);
		for (int i=0;i<length;i++)
			c.state(x,y-i,z,Blocks.PALE_HANGING_MOSS.defaultBlockState()
					.setValue(BlockStateProperties.TIP,i==length-1));
	}

	private static void boulder(KingdomCanvas c,int x,int z,int turn) {
		if (!c.near(x-3,z-3,x+3,z+3)) return;
		int y=surface(x,z);
		var p=new KingdomLot(c,x,z,turn);
		p.box(-1,y-1,0,1,y+1,1,DARK);
		p.box(-1,y,-1,1,y+2,0,GREY);
		p.box(-1,y+2,1,0,y+2,1,WET);
		p.put(-1,y+3,0,GREEN);
		p.put(-1,y+4,0,Blocks.FERN);
		p.stair(0,y+3,0,Blocks.ANDESITE_STAIRS,Direction.WEST);
		p.box(2,y-1,0,2,y,0,Blocks.COBBLESTONE);
		p.put(2,y+1,0,Blocks.TUFF_SLAB);
		p.box(-1,y-1,2,-1,y,2,DARK);
		p.put(-1,y+1,2,Blocks.MOSSY_COBBLESTONE_SLAB);
	}

	// A broken root grips the crest. Two elbows throw the leader and
	// the longest living sprays to leeward. Keep a gap between tiers.
	private static void pine(KingdomCanvas c,int x,int z,int y,int turn,int height) {
		if (!c.near(x-7,z-7,x+7,z+7)) return;
		var p=new KingdomLot(c,x,z,turn);
		int h=y+height;
		p.box(-1,y,0,1,y,0,Blocks.ROOTED_DIRT);
		p.box(0,y-1,0,0,y+2,0,PINE);
		p.box(-1,y,1,0,y+1,1,PINE);
		p.box(-1,y-1,2,-1,y+1,2,PINE);
		p.put(-1,y-2,2,Blocks.HANGING_ROOTS);
		p.put(1,y,1,GREEN);
		p.put(1,y+1,1,Blocks.FERN);
		p.box(1,y+2,0,1,h-2,0,PINE);
		p.box(2,h-2,0,2,h+1,0,PINE);
		p.box(1,h-2,1,3,h-2,1,PINE);
		p.box(1,h-1,-1,1,h,-1,PINE);
		p.box(2,h-1,1,4,h-1,2,TIPS);
		p.box(4,h-2,1,5,h-2,2,TIPS);
		p.put(5,h-1,2,TIPS);
		p.put(3,h-1,3,TIPS);
		p.box(-1,h,-1,1,h,0,TIPS);
		p.box(0,h-1,-2,1,h-1,-1,TIPS);
		p.put(-1,h-1,-1,TIPS);
		p.box(2,h+1,-1,3,h+2,1,TIPS);
		p.box(3,h+1,1,4,h+2,1,TIPS);
		p.put(4,h+1,0,TIPS);
		p.put(3,h+3,0,TIPS);
		p.put(1,h+1,0,TIPS);
		if (height>7) {
			p.box(1,y+4,1,2,y+4,1,PINE);
			p.box(2,y+4,2,2,y+4,3,PINE);
			p.box(1,y+4,3,1,y+4,4,TIPS);
			p.box(2,y+5,2,4,y+5,4,TIPS);
			p.box(3,y+4,4,5,y+4,4,TIPS);
			p.put(5,y+4,3,TIPS);
			p.put(4,y+3,4,TIPS);
			p.box(-1,y+3,0,0,y+3,0,PINE);
			p.put(-1,y+4,0,PINE);
			p.box(-2,y+4,-1,-2,y+4,1,TIPS);
			p.put(-3,y+4,1,TIPS);
			p.box(-2,y+5,-1,-1,y+5,0,TIPS);
		}
	}
}
