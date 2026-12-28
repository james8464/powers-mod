package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BARREL;
import static net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.COBBLESTONE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.HAY_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OXEYE_DAISY;
import static net.minecraft.world.level.block.Blocks.POLISHED_TUFF;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;
import static net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;

/** Four outlying boroughs, each reached along an old pass through the ridge.
 * Each pair of letters is a close on either side of the cross street. A dash
 * leaves the orchard downs unbuilt. The blue fleet still owns the south inlet. */
public final class OuterWards {
	private OuterWards() {}

	private static final String[][] PLAN={
			{"FRHBHARM","BAFHHG--","RHFAMRHF","HG--FARB"},
			{"DMHBAB--","MAMHDGBH","HD--MGBH","BDHGDMAH"},
			{"WGBWHAHM","AM--GWHB","BGHMWGWG","WMBHAG--"},
			{"GHCGGA--","GBWGCHGM","AG--GHGW","BGHCGAHG"},
			{"GHDM-D-H","MDAHGD--","AD--DMBC","HGDBCAHD"},
			{"COACHGMB","BG--HCOB","OHMCCH--","HMAOGOBC"},
			{"HBCOAG--","CGMHHAGB","OM--GHBA","GAHCBOCG"}
	};

	// At high water Tidehaven's east quay begins beyond the end of the bay.
	private static final int[] CLOCK_SIDE={0,1,3,2,1,3,2};
	private static final int[] CROSS={445,451,440,435,446,441,448};

	// The old road crests the pass, descends to a row of cottages, then climbs the
	// market steps. The bell and the two fronts on each block sit on unbroken plinths.
	private static final int[][] MARKET={
			{8,3,-2,6},{4,7,1,5},{-2,6,8,4},{7,-1,5,3},{2,-3,4,1},{6,1,7,-2},{3,7,5,0}
	};

	public static int streetHeight(int city,int side,int distance) {
		int centre=CROSS[(city+side*2)%7];
		int middle=MARKET[city][side];
		int direction=(side+city)%3==1 ? -1 : 1;
		int low=middle-direction*6;
		int end=middle+direction*5;
		if(city==4 && side==0) low=0;
		if(distance<380) {
			int crest=city==4 && side==0 ? 3 : 8+(city*5+side*7)%10;
			return distance<330 ? ramp(0,crest,distance-279,51) : ramp(crest,low,distance-330,50);
		}
		if(distance<centre) return ramp(low,middle,distance-centre+22,13);
		return ramp(middle,end,distance-centre-9,13);
	}

	static int surface(int city,int x,int z) {
		int r=Math.max(Math.abs(x),Math.abs(z)),u=Math.min(Math.abs(x),Math.abs(z));
		int side=Math.abs(x)>Math.abs(z) ? x<0 ? 1 : 3 : z<0 ? 2 : 0;
		int sign=Integer.signum(switch(side) { case 0 -> x; case 1 -> z; case 2 -> -x; default -> -z; });
		int main=streetHeight(city,side,r);
		if(u<=27) return main;
		int water=MARKET[city][side];
		if(u>=30 && u<=146 && r>=431 && r<=437 && Math.abs(u-60)>2 && Math.abs(u-118)>2 && Math.abs(u-89)>3) return water;
		int rise=(side+city+sign*2)%3==0 ? -1 : 1;
		int bank=water+sign*rise*(2+(city+side)%3);
		int far=water-sign*rise*(3+(city+side+1)%4);
		int high=ramp(bank,water-sign*rise*3,u-83,12);
		int low=ramp(far,water+sign*rise*5,u-83,12);
		// Four steps down to the burn, then eight out. Keep the running water and its bridges level.
		high=Math.clamp(high,water-4,water+4);
		int shelf=r<=434 ? ramp(high,water,r-430,4) : ramp(water,low,r-442,8);
		// Round the berm between the last shop and the side street. The middle
		// three cells stay as the direct stair, with rougher grass on the shoulders.
		if(u>26 && u<37 && Math.abs(r-440)>5) {
			double shoulder=Math.min(Math.abs(u-31),Math.min(u-26,37-u));
			return ramp(main,shelf,u-26,11)+(int)Math.round(shoulder*.61*noise(x+city*43,z,7));
		}
		return ramp(main,shelf,u-26,11);
	}

	private static int ramp(int from,int to,int position,int length) {
		if(position<=0) return from;
		if(position>=length) return to;
		return from+(int)Math.round((to-from)*position/(double)length);
	}

	/** Break the straight skyline where foundations give way to open hillside.
	 * The passing lane and every building footprint retain their surveyed height. */
	static int shoulder(int city,int x,int z,int wild,double grade) {
		if(grade>=1) return wild;
		int h=surface(city,x,z);
		if(grade<=0) return h;
		double cover=4*grade*(1-grade);
		double gully=noise(x+city*39,z,24), ledge=noise(x,z-city*11,11);
		double fold=13*Quarry.relief(city,x,z)+4*gully+1.9*ledge+noise(x,z,4);
		double t=grade+cover*.14*gully;
		return (int)Math.round(h+t*(wild-h)+cover*(fold+2));
	}

	static double grade(int x,int z) {
		int r=Math.max(Math.abs(x),Math.abs(z)),u=Math.min(Math.abs(x),Math.abs(z));
		if(r<277 || r>534 || u>186) return 1;
		// The approach cuts into the pass on a narrower bench than the settlement.
		int end=Math.max(0,r-500);
		int rise=Math.max(0,380-r);
		if(r<=500 && u<=8) return 0;
		if(r<380) {
			double apron=Math.clamp((u-8)/23.,0,1);
			return Math.min(apron*apron*(3-2*apron), Math.clamp(Math.max(rise/50.,(u-146)/40.),0,1));
		}
		double cut=Math.max(Math.max(end/34.,rise/50.),(u-146)/40.);
		if(cut<=0 || cut>=1) return Math.clamp(cut,0,1);
		return cut*cut*(3-2*cut);
	}

	static void steps(KingdomCanvas c,int x,int z,int y,int r) {
		int side=Math.abs(x)>Math.abs(z) ? x<0 ? 1 : 3 : z<0 ? 2 : 0;
		Direction outward=switch(side) {
			case 0 -> Direction.SOUTH;
			case 1 -> Direction.WEST;
			case 2 -> Direction.NORTH;
			default -> Direction.EAST;
		};
		boolean up=streetHeight(c.index,side,r+1)>y;
		if(!up && streetHeight(c.index,side,r-1)<=y) return;
		Block stair=switch(c.index) {
			case 1,2 -> Blocks.SANDSTONE_STAIRS;
			case 4 -> Blocks.PRISMARINE_BRICK_STAIRS;
			default -> Blocks.STONE_BRICK_STAIRS;
		};
		c.stair(x,y+1,z,stair,up ? outward : outward.getOpposite());
	}

	static Block road(KingdomCanvas c,int x,int z,int u,int r,int seed) {
		if (u==5) return r%11==0 ? CHISELED_STONE_BRICKS : c.base;
		if (r<367) return u==3 && seed%5!=1 ? COARSE_DIRT : GRAVEL;
		double rut=noise(x,z,6);
		if (u==4) return rut>.1 ? ANDESITE : COBBLESTONE;
		if (u==2 && rut<.3) return c.index==1 || c.index==2 ? CUT_SANDSTONE : ANDESITE;
		return rut<-.35 ? COBBLESTONE : rut>.3 ? STONE_BRICKS : STONE;
	}

	static void paint(KingdomCanvas c) {
		if(c.minX>=-360 && c.minX<=344 && c.minZ>=-360 && c.minZ<=344) return;
		if(!c.near(-148,-501,148,501) && !c.near(-501,-148,501,148)) return;
		int[] heights=new int[256];
		for(int x=c.minX;x<c.minX+16;x++) for(int z=c.minZ;z<c.minZ+16;z++) {
			heights[(x&15)*16+(z&15)]=surface(c.index,x,z);
		}
		short[] used=new short[16];
		var buildings=new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,state)->{
			if(y>=-1 && y<=4) used[x-c.minX]|=(short)(1<<(z-c.minZ));
			c.state(x,y+heights[(x&15)*16+(z&15)],z,state);
		});
		layout(buildings.finished());
		CombeBanks.sculpt(c,heights,used);
	}

	static void layout(KingdomCanvas finished) {
		var c=finished;
		for(int side=0;side<4;side++) {
			var p=new KingdomLot(finished,0,0,side);
			if(!p.near(-147,375,147,501)) continue;
			int plan=c.index*4+side;
			int crossroads=CROSS[(c.index+side*2)%7];
			boolean clock=side==CLOCK_SIDE[c.index];
			for(int sign : new int[]{-1,1}) {
				boolean quay=c.index==4 && side==0 && sign==1;
				String letters=PLAN[c.index][side];
				int first=quay ? 411 : 383;
				int turn=sign==1 ? 1 : 3;

				serviceRoads(p,sign,first,crossroads,letters);
				BoroughGreen.gardens(p,sign,first,crossroads,plan*11+sign+3);
				for(int lot=0;lot<4;lot++) {
					int plot=lot+(sign==1?4:0);
					int x=(lot<2 ? 60 : 118)*sign;
					int z=lot%2==0 ? first+24 : 473;
					char kind=letters.charAt(plot);
					if(!p.near(x-25,z-25,x+25,z+25)) continue;
					if(kind=='-') {
						if(!quay) downs(p.at(x,z,turn),plan);
					} else {
						int face=lot<2 || kind=='M' ? turn : lot==2 ? 0 : 2;
						KingdomStreets.district(p.at(x,z,face),kind,plan*9+plot+3);
					}
				}
				frontage(p,sign,turn,plan,quay,clock,crossroads);
			}
			if(clock && p.near(-24,crossroads-9,24,crossroads+9))
				HoursGate.build(p.at(0,crossroads,0));
		}
	}

	private static void serviceRoads(KingdomLot p,int sign,int first,int crossing,String plan) {
		int n=sign==1 ? 4 : 0;
		int length=plan.charAt(n+2)=='-' ? 83 : 138;
		// The cross street bends to meet the hour gate, then follows the row of trades.
		for(int a=6;a<=length;a++) {
			int x=a*sign;
			if(!p.near(x,first-1,x,499)) continue;
			int lane=440+(crossing-440)*Math.max(0,36-a)/30;
			if(first>400) lane=Math.max(443,lane);
			for(int v=-2;v<=2;v++) p.put(x,0,lane+v,Math.abs(v)==2 ? p.c.base : BoroughGreen.paving(x,lane+v,p.c.index));
			if(a<=33) {
				for(int z=first;z<=495;z++) {
					if(!p.near(x,z,x,z) || Math.abs(z-lane)<=2) continue;
					if(a<=10) p.put(x,0,z,a==10 ? p.c.base : BoroughGreen.paving(x,z,p.c.index));
					if(a>=28 && a<=32) p.put(x,0,z,a==28 || a==32 ? COBBLESTONE : GRAVEL);
				}
			}
			if(a>=87 && a<=92) p.box(x,0,first,x,0,496,a==87 || a==92 ? p.c.base : GRAVEL);
			if(a>=34 && a<=length-4) {
				p.box(x,0,first-1,x,0,first+1,GRAVEL);
				p.box(x,0,496,x,0,497,COARSE_DIRT);
			}
		}
	}

	private static void frontage(KingdomLot p,int sign,int turn,int plan,boolean quay,boolean clock,int crossing) {
		int start=quay ? 412 : 383;
		if (!p.near(5*sign,start,29*sign,500)) return;
		int seed=plan*5+sign+2;
		int[] widths=sign==1 ? new int[]{7,5,6,6,8} : new int[]{5,7,7,8,5};
		int next=start;
		int gap=22;
		for(int i=0;i<widths.length;i++) {
			int w=widths[(i+seed)%widths.length];
			int z=next+w+2;
			if(z+w+2>=crossing-gap) z=Math.max(z,crossing+gap+w+2);
			if(z+w+2>=499) break;
			int depth=6+(seed+i)%3;
			int floor=1+(seed+2*i+(i==2 ? 1 : 0))%3;
			int x=sign*(depth+10+(i+seed)%2);
			if (i==1 && seed%4==0) {
				KingdomCourts.tree(p,x,z,seed,5);
				KingdomCourts.stall(p.at(10*sign,z,turn),seed);
			} else {
				KingdomBuildings.house(p.at(x,z,turn),w,depth,floor,seed+i*7);
				BoroughGreen.doorstep(p.at(sign*7,z,turn),w,seed+i);
			}
			next=z+w+2;
			if (next+1<crossing-gap || next>crossing+gap) {
				p.box(6*sign,0,next,29*sign,0,next+1,COARSE_DIRT);
				post(p.at(7*sign,next,turn));
			}
		}
		if(!clock) {
			var stall=p.at(14*sign,crossing-4,turn);
			if((plan+sign*2)%3==0) KingdomCourts.stall(stall,seed);
			else post(p.at(8*sign,crossing-4,turn));
		}
	}

	private static void post(KingdomLot p) {
		p.put(0,1,0,POLISHED_TUFF);
		p.box(0,2,0,0,5,0,DARK_OAK_FENCE);
		p.box(0,6,0,0,6,2,STRIPPED_SPRUCE_WOOD);
		p.corbel(0,5,1,SPRUCE_STAIRS,Direction.NORTH);
		p.put(0,7,0,p.c.roof);
		p.put(0,6,2,p.c.trim);
		p.hanging(0,5,2);
	}

	private static void downs(KingdomLot p,int seed) {
		// Split rail hay meadows. An open stile links the verge and the fruit trees.
		for(int n=0;n<4;n++) {
			var f=p.at(0,0,n);
			if(!f.near(-21,18,21,21)) continue;
			for(int u=-20;u<=20;u++) {
				if(n==0 && Math.abs(u)<2) continue;
				if(u%5==0) f.box(u,1,20,u,2,20,STRIPPED_OAK_LOG);
				else f.across(u,1,20,SPRUCE_FENCE);
			}
		}
		for(int a=-19;a<=19;a++) for(int b=-19;b<=19;b++) {
			if(!p.near(a,b,a,b)) continue;
			double windrow=noise(a+seed,b,8);
			p.put(a,0,b,windrow<-.5 ? MOSS_BLOCK : GRASS_BLOCK);
			if(windrow>.12) p.put(a,1,b,windrow>.68 ? OXEYE_DAISY : SHORT_GRASS);
		}
		KingdomCourts.tree(p,-11,-9,seed,6);
		KingdomCourts.tree(p,12,6,seed+1,5);
		p.box(-10,1,10,-6,2,12,HAY_BLOCK);
		p.box(-9,3,11,-7,3,11,HAY_BLOCK);
		p.put(-5,1,11,BARREL);
	}
}
