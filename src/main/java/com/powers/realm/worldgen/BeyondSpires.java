package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The glacier rises under the house. Local zero is the floor beneath the white table. */
final class BeyondSpires {
	static final int X=8, Y=168, Z=2208;
	private static final Block MILK=Blocks.CALCITE, BLUE=Blocks.PACKED_ICE, HARD=Blocks.BLUE_ICE;
	private static final Block SNOW=Blocks.SNOW_BLOCK, LIP=Blocks.DIORITE_SLAB, SILL=Blocks.POLISHED_DIORITE;
	private static final Block LIGHT=Blocks.SEA_LANTERN, TREAD=Blocks.POLISHED_DIORITE_STAIRS;
	private static final int[] RESTS={14,32,51,70};

	// The two blades of the saddle, the broken thumb, the lee ridge and the split pinnacle.
	// The last pair is seen over the eaves from the foot of the stairs.
	private record Blade(int x,int z,int radius,int length,int height,double skew) {}
	private static final Blade[] CREST={
			new Blade(-21,-84,8,15,16,.32), new Blade(-26,-76,8,12,26,.25),
			new Blade(-34,-73,8,7,13,-.3), new Blade(-37,-57,13,19,22,.47),
			new Blade(-29,-57,6,10,33,-.13), new Blade(-17,-48,11,17,19,.07),
			new Blade(-40,-21,14,23,48,.29), new Blade(-38,-29,7,10,60,.16),
			new Blade(-32,-9,8,14,28,-.34), new Blade(-45,14,9,18,22,.36),
			new Blade(-32,23,15,20,35,-.35), new Blade(-22,24,5,11,26,-.27),
			new Blade(17,-95,8,12,9,-.05), new Blade(20,-71,11,16,31,-.39),
			new Blade(24,-76,6,9,45,-.38), new Blade(34,-66,11,12,18,-.35),
			new Blade(39,-55,12,16,7,.14), new Blade(19,-45,8,14,14,.28),
			new Blade(37,-26,11,19,35,.29), new Blade(32,-20,8,11,40,.31),
			new Blade(40,9,12,26,59,-.26), new Blade(31,18,8,11,51,-.32),
			new Blade(43,8,6,12,77,-.21), new Blade(36,1,5,6,61,-.24),
			new Blade(20,24,7,14,24,-.31), new Blade(12,29,9,14,18,-.24)
	};

	private BeyondSpires() {}

	static boolean skin(RealmLandscape land,int x,int y,int z) {
		int u=x-X,v=z-Z;
		int summit=summit(u,v,y);
		if (v>=13 && Math.abs(u)<34) {
			int shelf=FrostTarn.shelf(land,x,y,z,u,v,summit);
			if (shelf<0) return true;
			summit=shelf;
		}
		if (summit<=y) {
			// A frozen runnel in the valley, only visible in snatches through the crags.
			double rill=Math.abs(u+12+Math.sin(v*.097)*5+noise(u,v,16)*4);
			double drift=noise(u-112,v,9);
			if (v< -17 && rill<2.6+drift) {
				land.put(x,y,z,rill<.85?HARD:BLUE);
				return true;
			}
			land.put(x,y,z,drift<-.64?MILK:SNOW);
			if (drift>-.25 && Math.abs(u)>2) cap(land,x,y,z,drift);
			return true;
		}
		// The thaw cuts follow the long axes of individual ice blades. Keep the stair,
		// the house and the southern tarn out of the burn. No spreading fire or fluid ticks.
		double fissure=thaw(u,v);
		// Ribbons are laid down on the same inclined plane in adjacent columns.
		double fault=1.6*noise(u,v+93,8)+.28*u-.11*v;
		double stone=noise(u-v/3,v+27,7);
		for (int j=y;j<summit;j++) {
			int vein=Math.floorMod(j+(int)Math.floor(fault),17);
			Block rock=vein<=1 && j<152?HARD:vein==2?BLUE:vein==16?Blocks.DIORITE:
					stone<-.38 || j>=155?MILK:stone<.37?BLUE:SNOW;
			if (fissure<1.25 && j>=summit-14) {
				double edge=fissure+noise(u+j,v-j,5)*.46+(summit-j)*.042;
				if (edge<.48) rock=edge<.19?Blocks.SHROOMLIGHT:Blocks.MAGMA_BLOCK;
				else if (edge<1.1) rock=edge<.76?Blocks.POLISHED_BASALT:HARD;
			}
			land.put(x,j,z,rock);
		}
		if (fissure<1.35) {
			land.put(x,summit,z,fissure<.24?Blocks.SHROOMLIGHT:fissure<.56?Blocks.MAGMA_BLOCK:
					fissure<.87?Blocks.BASALT:HARD);
			if (fissure<.56 && hash(x,z)%7==0) land.put(x,summit+1,z,Blocks.CAMPFIRE);
			return true;
		}
		land.put(x,summit,z,SNOW);
		if (summit<163 && (v<15 || Math.abs(u)>24 || summit>125)) cap(land,x,summit,z,stone);
		return true;
	}

	private static double thaw(int u,int v) {
		if (Math.abs(u)<10 || v> -27 || v< -101) return 10;
		double line=u<0 ? -25+7*Math.sin((v+76)*.09) : 23+5*Math.sin((v+68)*.14);
		double vein=Math.abs(u-line+noise(u,v,6)*2.7);
		double spur=Math.abs(Math.abs(u)-35-(v+54)*.41+noise(v,u,4));
		if (v>=-77 && v<=-34) vein=Math.min(vein,spur);
		return vein*.54;
	}

	private static void cap(RealmLandscape land,int x,int y,int z,double drift) {
		int n=Math.clamp((int)(3+drift*3)+(hash(x,z)&1),1,7);
		land.state(x,y+1,z,Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS,n));
	}

	private static int summit(int u,int v,int y) {
		double high=0;
		for (var b:CREST) {
			int d=v-b.z;
			if (Math.abs(d)>b.length) continue;
			double a=Math.abs(u-b.x-b.skew*d)/b.radius,c=Math.abs((double)d)/b.length;
			double distance=Math.max(Math.max(a,c),.71*a+.68*c);
			if (distance>=1) continue;
			double blade=(1-distance)*(1-.44*distance)*Math.min(1,.896+.9*distance);
			high=Math.max(high,b.height*blade);
		}
		if (high>0) high+=1.2*noise(u,v,4)+.42*noise(u+54,v,2);
		// The stair footings are growths of the glacier. Each has a different
		// prevailing wind and a line of smaller, sharply inclined splinters.
		high=Math.max(high,buttress(u,v,-95,-1,17,11,6));
		high=Math.max(high,buttress(u,v,-77,1,31,13,10));
		high=Math.max(high,buttress(u,v,-58,-1,43,15,11));
		high=Math.max(high,buttress(u,v,-39,1,49,17,12));
		int result=Math.min(182,y+(int)Math.round(high));
		if (Math.abs(u)<=5 && v<=-23) result=Math.min(result,walk(v+110)+Y-3);
		if (Math.abs(u)>37 || v< -51 || v>37) return result;
		double seam=noise(u-v/4,v,7)+.3*noise(u,v-4,3);
		double a=Math.abs(u+v*.15), b=Math.abs(v*.95);
		double lateral=Math.max(0,1-Math.abs(v+.6*u-4)/13.);
		a-=lateral*(u<0?7:3.5);
		double radius=Math.max(Math.max(.93*a,b),.71*a+.73*b)+seam*2.5;
		double ridge=Math.clamp((30-radius)/17,0.,1.);
		int crown=y+(int)Math.round((165-y)*ridge*ridge*(3-2*ridge));
		if (Math.abs(u)<=9 && Math.abs(v)<=10) crown=165;
		if (Math.abs(u)<=5 && v<=-23) crown=Math.min(crown,walk(v+110)+Y-3);
		// The snow on the southern cornice has sheared away below the studio windows.
		if (v>=12 && u>=-6-(v-12) && u<=2+(v-12))
			crown=Math.min(crown,159-(v-12)*2);
		return Math.max(crown,result);
	}

	private static double buttress(int u,int v,int axis,int side,int h,int wide,int longFace) {
		int d=v-axis;
		if (Math.abs(d)>longFace+3 || Math.abs(u)>wide+9) return 0;
		double t=u*side;
		double arch=1-Math.max(0,Math.abs(d)-1.5)/longFace;
		double shoulder=1-Math.max(0,Math.abs(t-1.5)-4)/(wide*(t<0?.59:1));
		double horn=1-Math.abs(t-8+d*.33)/3.5-Math.abs(d+1)/5.;
		double rock=Math.max(arch*arch*shoulder,horn*.77);
		return rock<=0?0:Math.max(0,h*rock-2.2+noise(u,v,4)*2.2);
	}

	static void paint(RealmLandscape land) {
		var c=new KingdomCanvas(4,land.minX-X,land.minZ-Z,(x,y,z,state)->land.state(X+x,Y+y,Z+z,state));
		if (c.near(-9,-110,9,-22)) climb(c);
		if (c.near(-14,-11,14,11)) FrostStudio.paint(c);
		FrostHouse.paint(c);
		// The anchor shafts pass through the two shoulders, clear of the stair and house.
		tether(c,-37,-57,-1);
		tether(c,34,-66,1);
	}

	private static void tether(KingdomCanvas c,int x,int z,int side) {
		if (!c.near(x-6,z-5,x+6,z+5)) return;
		int crown=side<0?-34:-42;
		for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) {
			int r=Math.abs(a)+Math.abs(b);
			if (r>4) continue;
			c.box(x+a,-99,z+b,x+a,crown-r,z+b,r>=3?Blocks.DEEPSLATE_BRICKS:Blocks.POLISHED_BLACKSTONE);
			c.put(x+a,crown-r,z+b,r==3?Blocks.CHISELED_COPPER.waxed().weathered():Blocks.POLISHED_BASALT);
		}
		// Alternate the planes of successive links. Their end bars pass through
		// the neighbouring opening. Continue above the highest normal sight line.
		for (int i=0;i<33;i++) {
			int centre=crown+3+6*i;
			for (int h=-4;h<=4;h++) for (int k=-2;k<=2;k++) {
				int edge=Math.abs(k)+Math.abs(h);
				if (edge>5 || Math.abs(k)<2 && edge<4 || centre+h>151) continue;
				boolean along=i%2==0;
				int y=centre+h;
				int drift=side*Math.clamp((y-crown)/54,0,3);
				int u=x+drift+(along?k:0),v=z+(along?0:k);
				var metal=Math.abs(h)==4?Blocks.POLISHED_TUFF:k<0?Blocks.DEEPSLATE_TILES:Blocks.POLISHED_BLACKSTONE;
				c.put(u,y,v,metal);
				if (y>crown && (y-crown)%54==0) c.put(u-side,y,v,metal);
			}
		}
	}

	static int walk(int step) {
		int rise=step;
		for (int at:RESTS) rise-=Math.clamp(step-at+1,0,3);
		return Math.min(rise,74)-74;
	}

	private static void climb(KingdomCanvas c) {
		for (int v=Math.max(-110,c.minZ);v<=Math.min(-23,c.minZ+15);v++) {
			int step=v+110, y=walk(step);
			boolean slope=step>0 && walk(step-1)<y;
			int pier=distance(step);
			int radius=pier<=1?4:pier<=3?3:2;
			for (int u=Math.max(-radius,c.minX);u<=Math.min(radius,c.minX+15);u++) {
				int soil=BeyondMeadow.ground(X+u,Z+v);
				int floor=summit(u,v,soil)-Y;
				if (step==0 && Math.abs(u)<=1) floor=soil-Y;
				int stone=Math.max(floor-1, y-4-Math.max(0,10-pier)*Math.max(0,10-pier)/6);
				if (pier<=1) stone=floor-1;
				if (stone<y) {
					c.box(u,stone,v,u,y-1,v,Math.abs(u)==radius?MILK:BLUE);
					if (pier==0 && step>5 && Math.abs(u)==radius) c.box(u,stone,v,u,y-2,v,BLUE);
					if (pier>=3 && Math.abs(u)==radius && stone>floor+1) {
						int drip=Math.min(stone-floor-1,hash(u,v)%8);
						c.box(u,stone-drip,v,u,stone,v,drip>=5?BLUE:MILK);
						c.put(u,stone-1-drip,v,Blocks.STAINED_GLASS.lightBlue());
					}
				}
				if (Math.abs(u)<radius) {
					c.box(u,y+1,v,u,Math.max(y+4,Math.max(floor,soil-Y)+2),v,Blocks.AIR);
					if (slope) c.stair(u,y,v,Math.abs(u)==1?Blocks.DIORITE_STAIRS:TREAD,Direction.SOUTH);
					else c.put(u,y,v,pier==0 && u!=0?MILK:SILL);
				} else {
					c.put(u,y,v,pier<=1?SILL:MILK);
					c.put(u,y+1,v,pier==0?LIGHT:pier<=1?SNOW:Blocks.SMOOTH_QUARTZ_SLAB);
					if (pier==0) c.put(u,y+2,v,Blocks.SMOOTH_QUARTZ_SLAB);
				}
			}
		}
	}

	private static int distance(int step) {
		int nearest=Math.min(step,87-step);
		for (int at:RESTS) nearest=Math.min(nearest,Math.abs(step-at-1));
		return nearest;
	}
}
