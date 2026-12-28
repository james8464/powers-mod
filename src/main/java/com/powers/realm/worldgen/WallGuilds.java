package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BRICKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_PLANKS;
import static net.minecraft.world.level.block.Blocks.CHERRY_SLAB;
import static net.minecraft.world.level.block.Blocks.COAL_BLOCK;
import static net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;
import static net.minecraft.world.level.block.Blocks.CUT_COPPER;
import static net.minecraft.world.level.block.Blocks.CUT_RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.CUT_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_SLAB;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_BRICKS;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILE_SLAB;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.IRON_BARS;
import static net.minecraft.world.level.block.Blocks.IRON_CHAIN;
import static net.minecraft.world.level.block.Blocks.LADDER;
import static net.minecraft.world.level.block.Blocks.LANTERN;
import static net.minecraft.world.level.block.Blocks.NETHER_BRICKS;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.POTTED_FERN;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.QUARTZ_SLAB;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD;
import static net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD;
import static net.minecraft.world.level.block.Blocks.TUFF_BRICKS;
import static net.minecraft.world.level.block.Blocks.WOOL;

/** Each town built one civic landmark over the south walk. The open arcades below
 * still lead to the stairs, posterns and both gate towers. Coordinates use the wall centre. */
final class WallGuilds {
	private static final Block BRASS = CUT_COPPER.waxed().exposed();
	private static final Block PATINA = CUT_COPPER.waxed().weathered();
	private static final Block LEAD = DEEPSLATE_TILES;
	private static final int[] SIDES = {-1, 1};

	private WallGuilds() {}

	static void paint(KingdomLot wall, int side) {
		// Intermittent spans rather than a continuous roof. Keep the other flank open for sentries.
		switch (side) {
			case 0 -> {
				if (wall.near(-69,218,-27,240)) {
					var p=wall.at(-48,229,0);
					gallery(p, 3, false);
					loftAccess(p);
					switch (p.c.index) {
						case 0 -> furnace(p);
						case 1 -> bell(p);
						case 2 -> mill(p);
						case 3 -> WallOak.paint(p);
						case 4 -> WallBeacon.paint(p);
						case 5 -> meridian(p);
						case 6 -> pavilion(p);
					}
					GuildLofts.furnish(p);
				}
				porch(wall,51,2);
				porch(wall,-185,3);
			}
			case 1 -> {
				porch(wall,-118,4);
				porch(wall,46,3);
				porch(wall,194,2);
			}
			case 2 -> {
				porch(wall,116,3);
				porch(wall,-45,2);
			}
			case 3 -> {
				porch(wall,-182,2);
				porch(wall,54,2);
				porch(wall,-109,3);
			}
		}
	}

	private static void porch(KingdomLot wall,int x,int bays) {
		int half=5*bays;
		if (!wall.near(x-half-2,220,x+half+2,239)) return;
		KingdomLot p=wall.at(x,229,0);
		gallery(p,bays,true);
		var m=HouseStyle.of(p);
		// Long galleries are pitched across the wall, with open wind scoops at either
		// end. Short stations turn their ridge towards the town and overlook the moat.
		int city=p.c.index;
		boolean high=city==0 || city==5 || city==4 && x<0;
		for (int z=-7;z<=7;z++) {
			int rise=7-Math.abs(z), top=20+(high ? rise : rise/2);
			p.box(-half-1,top,z,half+1,top,z,rise==7 ? m.post() : m.roof());
			if (high && z!=0) {
				for (int u=-half-1;u<=half+1;u++)
					p.stair(u,top+1,z,m.tile(),z<0 ? Direction.SOUTH : Direction.NORTH);
			} else if (rise%2==1) p.box(-half-1,top+1,z,half+1,top+1,z,m.ridge());
			for (int s:SIDES) {
				p.box(s*half,19,z,s*half,top-1,z,Math.abs(z)<=2 ? m.post() : m.upper());
				p.put(s*(half+1),top,z,m.post());
				if (Math.abs(z)==1) p.box(s*half,20,z,s*half,top-1,z,p.c.glass);
			}
		}
		int centre=x<0 ? half-5 : 5-half;
		if (bays==2 || city==4 || city==5) signalBay(p.at(centre,0,0),m,high ? 29 : 25);
		else if (bays>2) {
			for (int u=-half+5;u<half;u+=10) {
				for (int d=-2;d<=2;d++) {
					int y=23-Math.abs(d);
					p.box(u+d,19,6,u+d,y,6,Math.abs(d)==1 ? p.c.glass : m.post());
					p.box(u+d,y,4,u+d,y,7,m.post());
					for (int z=4;z<=7;z++) p.stair(u+d,y+1,z,m.tile(),d<0 ? Direction.EAST : Direction.WEST);
				}
			}
		}
		if (bays>2 || x<0) GuardQuarters.hoarding(p,bays);
		if (p.c.index==3 || p.c.index==6) {
			for (int pos=-half+1;pos<half;pos+=10) {
				p.box(pos,19,7,pos+5,20,7,AZALEA_LEAVES);
				p.box(pos+1,18,8,pos+3,20,8,FLOWERING_AZALEA_LEAVES);
				p.box(pos+1,14,8,pos+1,17,8,OAK_LEAVES);
				p.box(pos+4,16,7,pos+5,18,7,AZALEA_LEAVES);
			}
		}
	}

	private static void signalBay(KingdomLot p,HouseStyle m,int h) {
		for (int turn=0;turn<4;turn++) {
			var wall=p.at(0,0,turn);
			wall.box(-3,20,3,3,h,3,m.lower());
			wall.box(-3,h,3,3,h+1,3,m.post());
			wall.box(-3,20,3,-3,h+5,3,m.post());
			wall.box(3,20,3,3,h+5,3,m.post());
			wall.box(-1,21,3,1,h-1,3,p.c.glass);
			wall.box(-3,h+5,3,3,h+5,3,m.timber());
			wall.box(-4,h+6,4,4,h+6,4,m.post());
			for (int i=-2;i<=2;i++) wall.across(i,h+2,3,IRON_BARS);
			for (int i=-4;i<=4;i++) wall.stair(i,h+7,4,m.tile(),Direction.NORTH);
		}
		p.box(-2,h+1,-2,2,h+1,2,m.timber());
		p.box(-1,h+2,-1,1,h+2,1,m.post());
		p.box(-1,h+3,-1,1,h+4,1,p.c.lamp);
		p.box(0,h+5,0,0,h+6,0,IRON_CHAIN);
		for (int i=3;i>=0;i--) {
			p.box(-i,h+10-i,-i,i,h+10-i,i,m.roof());
			p.box(-i,h+11-i,-i,i,h+11-i,i,m.ridge());
		}
	}

	private static void gallery(KingdomLot p,int bays,boolean open) {
		var m=HouseStyle.of(p);
		int half=5*bays;
		for (int x=-half;x<=half;x++) {
			int offset=(x+half)%10, pier=Math.min(offset,10-offset);
			// The inner columns sit clear of stair heads. The projecting brackets face the water.
			for (int s:SIDES) {
				int z=s>0?5:-4;
				p.box(x,19,z,x,19,6*s,m.post());
				if (pier==0) {
					p.box(x,13,z,x,18,z,m.post());
					if(s>0) p.box(x,13,z+s,x,15,z+s,m.foot());
					p.corbel(x,18,z+s,m.stair(),s==1?Direction.NORTH:Direction.SOUTH);
					p.put(x,19,7*s,m.timber());
				} else if (pier<=2) {
					p.box(x,16+pier,z,x,18,z,m.timber());
					p.corbel(x,15+pier,z,m.stair(),offset<5?Direction.WEST:Direction.EAST);
				}
			}
			if (pier==0) {
				p.box(x,9,6,x,12,7,m.foot());
				p.corbel(x,8,6,m.stair(),Direction.NORTH);
				p.put(x,11,8,m.slab());
			} else if (pier==5) {
				p.box(x,17,5,x,18,5,IRON_CHAIN);
				p.hanging(x,16,5);
			}
			if (!open) p.box(x,20,-6,x,20,6,m.timber());
			else if (pier==0) p.box(x,19,-5,x,19,5,m.timber());
		}
	}

	// A ladder inset at the inner edge keeps traffic off the stair landing.
	private static void loftAccess(KingdomLot p) {
		var m=HouseStyle.of(p);
		p.box(-13,13,-5,-13,20,-5,m.post());
		for (int y=13;y<=20;y++) p.workstation(-13,y,-4,LADDER);
		for (int s:SIDES) {
			p.box(s*15,21,-6,s*15,21,6,m.foot());
			for (int z : new int[]{-6,0,6}) p.put(s*15,22,z,m.slab());
		}
		if (p.c.index!=0 && p.c.index!=2) {
			p.box(10,21,3,12,21,4,m.timber());
			p.put(11,22,3,CRAFTING_TABLE);
			p.put(12,22,4,p.c.index==3 || p.c.index==6 ? POTTED_FERN : LANTERN);
			p.stair(10,21,2,m.stair(),Direction.NORTH);
		}
	}

	// The armourers' upper forge. The two stacks have unequal caps and independent flues.
	private static void furnace(KingdomLot p) {
		hall(p,14,6,20,29);
		for (int k=0;k<2;k++) {
			int x=k==0?-8:2, top=k==0?59:48;
			for (int h=21;h<=top;h++) {
				int r=h<33 || h==top-3 ? 3:2;
				Block b=h>=top-2 ? POLISHED_BLACKSTONE_BRICKS :
						h%8==1 || h==top-3 ? DEEPSLATE_BRICKS : h>=top-8 ? NETHER_BRICKS : BRICKS;
				p.box(x-r,h,-r,x+r,h,r,b);
			}
			p.box(x-1,top-4,-1,x+1,top,1,AIR);
			// A flared soot course above the retaining hoops.
			for(int turn=0;turn<4;turn++) {
				var stack=p.at(x,0,turn);
				stack.box(-2,top-1,3,2,top-1,3,POLISHED_BLACKSTONE_BRICKS);
				stack.box(-2,top,3,2,top,3,DEEPSLATE_TILE_SLAB);
				for(int y=38;y<top-4;y+=7) {
					stack.box(-2,y,3,2,y,3,DEEPSLATE_TILE_SLAB);
					stack.put(0,y,3,BRASS);
					stack.put(0,y+1,3,IRON_CHAIN);
				}
			}
			for(int s:SIDES) {
				p.box(x+s*3,26,2,x+s*3,34,3,TUFF_BRICKS);
				p.box(x+s,24,6,x+s,28,6,POLISHED_BLACKSTONE_BRICKS);
				p.box(x+s,23,7,x+s,25,7,IRON_BARS);
			}
			p.box(x,24,6,x,27,6,SHROOMLIGHT);
			p.box(x-2,23,7,x+2,23,7,DEEPSLATE_TILE_SLAB);
			p.box(x-2,29,7,x+2,29,7,DEEPSLATE_TILE_SLAB);
		}
		p.box(11,21,5,11,40,5,DARK_OAK_LOG);
		p.box(10,38,4,12,38,6,BRASS);
		p.box(11,40,5,11,43,5,DARK_OAK_LOG);
		p.line(11,43,5,17,40,5,DARK_OAK_WOOD);
		p.line(11,43,5,6,40,5,DARK_OAK_WOOD);
		p.put(11,44,5,LANTERN);
		p.box(6,39,5,18,40,5,STRIPPED_SPRUCE_WOOD);
		p.line(11,34,5,16,39,5,DARK_OAK_WOOD);
		p.box(17,26,5,17,38,5,IRON_CHAIN);
		p.box(16,24,4,18,25,6,COAL_BLOCK);
		p.box(16,23,4,18,23,6,DARK_OAK_SLAB);
	}

	private static void hall(KingdomLot p,int w,int d,int floor,int wall) {
		var m=HouseStyle.of(p);
		for (int s:SIDES) {
			p.box(-w,floor+1,d*s,w,wall,d*s,m.upper());
			for (int x=-w;x<=w;x++) {
				int a=(x+w)%7;
				if (a==0 || x==w) p.box(x,floor+1,d*s,x,wall,d*s,m.post());
				else if (a>=2 && a<=4) for (int y=floor+3;y<=wall-2;y++) p.across(x,y,d*s,m.transom());
				if (a==0 || x==w) p.corbel(x,wall-1,(d+1)*s,m.stair(),s>0?Direction.NORTH:Direction.SOUTH);
			}
			p.box(-w,floor+1,d*s,w,floor+1,d*s,m.lower());
			p.box(-w,wall,(d+1)*s,w,wall,(d+1)*s,m.post());
			p.box(w*s,floor+1,-d,w*s,wall,d,m.lower());
			for(int z=-d;z<=d;z++) p.box(w*s,wall,z,w*s,wall+d-Math.abs(z),z,m.upper());
		}
		for (int z=-d-1;z<=d+1;z++) {
			int h=wall+d+1-Math.abs(z);
			p.box(-w-1,h,z,w+1,h,z,m.roof());
			p.box(-w-1,h+1,z,w+1,h+1,z,m.ridge());
			for(int s:SIDES) p.put(s*(w+1),h-1,z,m.post());
		}
		// The city-facing doors meet a gallery cantilevered beyond the outer beam.
		p.box(-1,floor+1,-d,1,floor+4,-d,AIR);
		GuildLofts.balcony(p,d);
	}

	// Coppercross marks opening time with a single high brass bell.
	private static void bell(KingdomLot p) {
		lanternTower(p,6,42,SMOOTH_SANDSTONE,CUT_RED_SANDSTONE);
		for(int s:SIDES) {
			p.box(5*s,43,-5,5*s,55,-4,CUT_SANDSTONE);
			p.box(5*s,43,4,5*s,55,5,CUT_SANDSTONE);
			p.box(4*s,43,4,4*s,55,5,SMOOTH_SANDSTONE);
			for (int i=1;i<=3;i++) p.box(i*s,55-i,4,i*s,55,5,CUT_SANDSTONE);
			p.box(-5,55,s*5,5,56,s*5,QUARTZ_BRICKS);
		}
		p.box(-5,54,-1,5,55,1,DARK_OAK_WOOD);
		p.box(0,51,0,0,53,0,IRON_CHAIN);
		for(int y=46;y<=50;y++) disk(p,y,y==46?3:y==50?1:2,y==46?BRASS:GOLD_BLOCK);
		p.put(0,45,0,DARK_OAK_WOOD);
		for(int turn=0;turn<4;turn++) {
			var roof=p.at(0,0,turn);
			roof.box(-4,55,5,4,56,5,QUARTZ_BRICKS);
			roof.box(-5,56,6,5,56,6,BRASS);
			for(int sign:SIDES) {
				roof.box(sign*5,44,5,sign*5,47,6,CUT_RED_SANDSTONE);
				roof.box(sign*4,53,5,sign*5,54,6,CUT_SANDSTONE);
				roof.box(sign*3,54,5,sign*4,55,6,SMOOTH_SANDSTONE);
				roof.put(sign*5,47,6,OCHRE_FROGLIGHT);
			}
		}
		for (int h=0;h<=10;h++) disk(p,57+h,switch(h) {
			case 0 -> 9; case 1,2 -> 7; case 3,4 -> 6; case 5 -> 5; case 6 -> 4; default -> 2;
		},h==0 || h==7 ? CUT_SANDSTONE : h>7 ? PATINA : BRASS);
		for(int h=58;h<=64;h++) {
			int r=switch(h){case 58,59 -> 7; case 60,61 -> 6; case 62 -> 5; case 63 -> 4; default -> 2;};
			for(int s:SIDES) {
				p.put(s*r,h,0,PATINA);
				p.put(0,h,s*r,PATINA);
			}
		}
		p.box(0,68,0,0,71,0,CUT_COPPER.waxed().unaffected());
		p.put(0,72,0,OCHRE_FROGLIGHT);
		p.put(0,73,0,QUARTZ_SLAB);
	}

	private static void lanternTower(KingdomLot p,int radius,int top,Block light,Block dark) {
		for(int x=-radius-2;x<=radius+2;x++) for(int z=-radius-2;z<=radius+2;z++) {
			if (!p.near(x,z,x,z)) continue;
			int r=Math.max(Math.abs(x),Math.abs(z)), cut=Math.abs(x)+Math.abs(z);
			if (cut>2*radius+1) continue;
			if (r<=radius && cut<=2*radius-2) {
				if (r==radius || cut==2*radius-2) {
					p.box(x,21,z,x,top,z,Math.min(Math.abs(x),Math.abs(z))==radius-2?dark:light);
					if (Math.min(Math.abs(x),Math.abs(z))<=1) for(int y=24;y<=top-3;y+=8)
						p.box(x,y,z,x,y+4,z,STAINED_GLASS.orange());
				}
				if (r<=radius) p.put(x,top,z,dark);
			}
			if (r<=radius+1) {
				p.put(x,top+1,z,light);
				p.put(x,top+2,z,dark);
				if (r==radius+1 || cut==2*radius+1) p.put(x,top+3,z,BRASS);
			}
			if (r==radius+2 || cut==2*radius+1) p.put(x,top,z,dark);
		}
	}

	static void disk(KingdomLot p,int y,int r,Block b) {
		for (int x=-r;x<=r;x++) {
			int w=CrownLandmarks.chord(r,x);
			p.box(x,y,-w,x,y,w,b);
		}
	}

	private static void mill(KingdomLot p) {
		hall(p,14,5,20,27);
		lanternTower(p,5,39,SMOOTH_SANDSTONE,STRIPPED_OAK_WOOD);
		for (int h=0;h<10;h++) disk(p,h+42,Math.max(1,8-h),h<2?DARK_OAK_WOOD:BRICKS);
		// The four tapered canvas sails trail the spars. Their tips clear the parapet.
		for(int blade=0;blade<4;blade++) for(int i=1;i<=18;i++) {
			int a=i*2/5;
			for(int j=0;j<=(i<5?0:i<10?2:4);j++) {
				int x=a-j, y=i;
				for(int turn=0;turn<blade;turn++) {
					int swap=x;
					x=-y;
					y=swap;
				}
				p.put(x,39+y,9,j==0 ? DARK_OAK_WOOD : i==18 || i==9 ? STRIPPED_OAK_WOOD : WOOL.white());
				if(j==0) p.put(x,39+y,8,STRIPPED_SPRUCE_WOOD);
				if(j>0 && (i==6 || i==12 || i==16)) p.put(x,39+y,10,STRIPPED_OAK_WOOD);
				if(j==4) p.put(x,39+y,9,i>=16 ? WOOL.yellow() : CUT_SANDSTONE);
			}
		}
		p.box(-1,38,5,1,40,10,DARK_OAK_WOOD);
		p.put(0,39,11,BRASS);
	}

	private static void meridian(KingdomLot p) {
		hall(p,14,6,20,30);
		for(int s:SIDES) {
			p.box(s*10,30,-3,s*12,48,3,POLISHED_DEEPSLATE);
			p.box(s*11,34,4,s*11,44,4,POLISHED_ANDESITE);
			p.box(s*10,45,-4,s*12,46,4,BRASS);
			p.line(s*10,44,3,s*5,39,3,STRIPPED_SPRUCE_WOOD);
		}
		// The brass dial leans slightly towards the water. A gold sun rides the blue ring.
		for(int x=-15;x<=15;x++) for(int y=-15;y<=15;y++) {
			int r=x*x+y*y, z=2+y/5;
			if(r>=151 && r<=225) {
				p.box(x,49+y,z-2,x,49+y,z+1,r<170 || r>196 ? BRASS : DARK_PRISMARINE);
				if (x*y==0 || Math.abs(x)==Math.abs(y)) p.put(x,49+y,z+2,SEA_LANTERN);
			} else if(r<151 && (Math.abs(x)<=1 || Math.abs(y)<=1 || Math.abs(x)==Math.abs(y)))
				p.box(x,49+y,z-1,x,49+y,z,STRIPPED_DARK_OAK_WOOD);
			if(r<16) p.box(x,49+y,z-3,x,49+y,z+3,r<9 ? SEA_LANTERN : GOLD_BLOCK);
		}
		p.line(-6,45,5,10,56,5,BRASS);
		p.box(8,55,5,10,57,6,GOLD_BLOCK);
	}

	private static void pavilion(KingdomLot p) {
		for(int tier=0;tier<3;tier++) {
			int y=20+11*tier,w=12-3*tier,d=6-tier;
			for(int x=-w;x<=w;x++) for(int z=-d;z<=d;z++) {
				int a=Math.abs(x),b=Math.abs(z);
				p.put(x,y,z,DARK_OAK_PLANKS);
				if(a!=w && b!=d) continue;
				Block fill=x%3==0 || a==w && z%2==0 ? DARK_OAK_WOOD : STAINED_GLASS.pink();
				p.box(x,y+1,z,x,y+6,z,fill);
				p.put(x,y+1,z,CHERRY_PLANKS);
				p.put(x,y+6,z,STRIPPED_CHERRY_WOOD);
			}
			for(int x=-w-3;x<=w+3;x++) for(int z=-d-3;z<=d+3;z++) {
				int a=Math.abs(x),b=Math.abs(z),edge=Math.min(w+3-a,d+3-b);
				int lift=Math.max(0,a-w)+Math.max(0,b-d);
				int h=y+6+lift/2+Math.max(0,edge-2);
				// The upturned skirt wraps around the next storey. Leave its rooms hollow.
				if(tier<2 && a<w-3 && b<d-1 && h>=y+10) continue;
				p.box(x,h-1,z,x,h,z,edge==0?DARK_OAK_PLANKS:LEAD);
				p.put(x,h+1,z,edge==0 ? CHERRY_SLAB:DEEPSLATE_TILE_SLAB);
			}
			for(int s:SIDES) {
				p.box(w*s,y+4,d+1,w*s,y+6,d+1,IRON_CHAIN);
				p.hanging(w*s,y+3,d+1);
				p.box(w*s,y+1,d+1,w*s,y+2,d+1,FLOWERING_AZALEA_LEAVES);
			}
		}
		p.box(0,53,0,0,60,0,DARK_OAK_WOOD);
		p.box(-2,56,-2,2,56,2,CHERRY_SLAB);
		p.put(0,61,0,GOLD_BLOCK);
	}
}
