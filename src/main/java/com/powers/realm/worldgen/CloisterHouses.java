package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Ten public courts share the same four ways in. Their residents use the gallery
 * above the arcade to teach the craft demonstrated in the open quadrangle. */
enum CloisterHouses {
	NURSERY(Blocks.BREWING_STAND,Blocks.POTTED_FERN),
	PRESS(Blocks.COMPOSTER,Blocks.POTTED_OAK_SAPLING),
	BOAT(Blocks.CARTOGRAPHY_TABLE,Blocks.POTTED_BAMBOO),
	LOCK(Blocks.BARREL,Blocks.LANTERN),
	MERIDIAN(Blocks.CARTOGRAPHY_TABLE,Blocks.SOUL_LANTERN),
	LENS(Blocks.GRINDSTONE,Blocks.SOUL_LANTERN),
	MOON(Blocks.LECTERN,Blocks.POTTED_BLUE_ORCHID),
	WEAVERS(Blocks.LOOM,Blocks.POTTED_ALLIUM),
	KITE(Blocks.FLETCHING_TABLE,Blocks.POTTED_PINK_TULIP),
	TEA(Blocks.BREWING_STAND,Blocks.CAKE);

	private final Block bench,sample;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();

	CloisterHouses(Block bench,Block sample) {
		this.bench=bench;
		this.sample=sample;
	}

	static CloisterHouses school(int city,int style) {
		// Addresses count from the southern streets, with 11 slots per side.
		int address=style-31*city;
		return switch(city) {
			case 3 -> address==17 ? NURSERY : PRESS;
			case 4 -> switch (address) { case 7 -> BOAT; case 17 -> LOCK; default -> MERIDIAN; };
			case 5 -> switch (address) {
				case 3,24 -> MERIDIAN;
				case 7,15 -> LENS;
				case 11,28 -> MOON;
				default -> KITE;
			};
			default -> switch (address) { case 1,26 -> WEAVERS; case 7,29 -> KITE; default -> TEA; };
		};
	}

	void furnish(KingdomLot p,int style) {
		var m=HouseStyle.of(p);
		// The stair always climbs behind the reading benches on the left.
		if(p.near(-10,12,10,20)) gallery(p,m);
		int side=switch(style-31*p.c.index) {
			case 1,3,7,11,34,35 -> 1;
			default -> -1;
		};
		if (p.near(-14,11,14,21)) turret(p.at(side*9,16,0),m);
		if (p.near(-11,-11,11,11)) {
			for (int i=0;i<4;i++) garden(p.at(0,0,i),i,style,side);
			var feature=p.at(0,0,side<0 ? 2 : 0);
			switch(this) {
				case NURSERY -> glassHouse(feature,m);
				case PRESS -> press(feature,m);
				case BOAT -> wherry(feature);
				case LOCK -> lock(feature,m);
				case MERIDIAN, LENS, MOON -> instrument(feature,m);
				case KITE, WEAVERS -> loom(feature,m);
				case TEA -> tea(feature,m);
			}
		}
	}

	private void gallery(KingdomLot p,HouseStyle m) {
		p.box(-10,7,12,10,7,20,p.c.timber);
		p.box(-9,8,13,9,12,19,Blocks.AIR);
		p.box(-10,1,17,-10,4,18,Blocks.AIR);
		for (int i=1;i<=7;i++) {
			for (int z=17;z<=18;z++) {
				p.box(i-10,i+1,z,i-10,i+3,z,Blocks.AIR);
				p.stair(i-10,i,z,m.stair(),Direction.EAST);
				if(i>1) p.corbel(i-10,i-1,z,m.stair(),Direction.WEST);
			}
		}
		for(int i=-9;i<=-3;i++) p.across(i,8,16,Blocks.SPRUCE_FENCE);
		p.box(-9,8,13,-5,8,13,m.timber());
		p.workstation(-7,9,13,bench);
		p.put(-5,9,13,sample);
		p.box(3,8,14,8,8,15,m.timber());
		p.workstation(4,9,15,Blocks.LECTERN);
		p.put(7,9,15,sample);
		p.box(8,8,17,9,11,19,Blocks.BOOKSHELF);
		p.box(1,8,19,5,8,19,m.timber());
		p.workstation(2,9,19,bench);
		p.workstation(5,9,19,Blocks.BARREL);
		for(int x:new int[]{-6,0,6}) {
			p.box(x,13,12,x,13,20,m.post());
			p.box(x,11,16,x,12,16,Blocks.IRON_CHAIN);
			p.hanging(x,10,16);
			for(int d:CrownLandmarks.SIDES) p.corbel(x,12,16+d*3,m.stair(),d<0 ? Direction.NORTH : Direction.SOUTH);
		}
		for (int i=3;i<=6;i++) p.stair(i,8,16,m.stair(),Direction.SOUTH);
	}

	// A lantern, a roof vent or an open belvedere projects above one end of the roof.
	private void turret(KingdomLot p,HouseStyle m) {
		boolean vent=this==TEA || this==PRESS || this==BOAT;
		boolean high=this==KITE || this==MERIDIAN || this==NURSERY;
		int h=vent ? 20 : high ? 27 : 23;
		int w=vent ? 2 : 3;
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			face.box(-w,14,w,w,18,w,m.lower());
			face.box(-w,18,w,w,18,w,m.timber());
			face.box(-w,14,w,-w,h,w,m.post());
			face.box(w,14,w,w,h,w,m.post());
			face.box(-w,h,w,w,h,w,m.post());
			face.box(-w-1,h+1,w+1,w+1,h+1,w+1,m.post());
			if (!vent) {
				face.box(1-w,19,w,w-1,h-1,w,p.c.glass);
				face.box(0,19,w,0,h-1,w,m.post());
				face.box(-w,19,w+1,w,19,w+1,m.slab());
				face.corbel(0,h-1,w+1,m.stair(),Direction.NORTH);
			}
			for (int u=-w-1;u<=w+1;u++) face.stair(u,h+2,w+1,m.tile(),Direction.NORTH);
		}
		p.box(0,18,0,0,h-1,0,p.c.lamp);
		for (int r=w;r>=0;r--) {
			int y=h+2+(w-r)*(high ? 2 : 1);
			p.box(-r,y,-r,r,y+(high ? 1 : 0),r,m.roof());
			p.box(-r,y+(high ? 2 : 1),-r,r,y+(high ? 2 : 1),r,m.ridge());
		}
		int top=h+3+(high ? 1 : 0)+w*(high ? 2 : 1);
		p.put(0,top,0,BRASS);
		p.put(0,top+1,0,Blocks.LANTERN);
	}

	private void garden(KingdomLot p,int corner,int style,int side) {
		for (int x=5;x<=10;x++) for(int z=5;z<=10;z++) {
			int r=(x-8)*(x-8)+(z-8)*(z-8);
			if (r>9) continue;
			p.put(x,0,z,r>5 ? HouseStyle.of(p).foot() : Blocks.MOSS_BLOCK);
			if(r==5) p.put(x,1,z,KingdomGardens.flower(p.c.index));
		}
		if(corner==0 || corner==2+side) KingdomCourts.tree(p,8,8,style+corner,3);
		else {
			var bench=p.at(8,8,2);
			VillageFronts.bench(bench);
			bench.put(2,1,0,Blocks.STRIPPED_SPRUCE_WOOD);
			bench.put(2,2,0,Blocks.LANTERN);
		}
	}

	private void glassHouse(KingdomLot p,HouseStyle m) {
		for(int side:CrownLandmarks.SIDES) {
			p.box(3*side,1,-4,3*side,1,4,m.foot());
			p.box(3*side,2,-3,3*side,2,3,Blocks.MOSS_BLOCK);
			for(int z=-3;z<=3;z++) p.put(3*side,3,z,z%2==0 ? Blocks.AZALEA : Blocks.FLOWERING_AZALEA);
			for(int z : new int[]{-4,0,4}) p.box(4*side,1,z,4*side,7,z,m.post());
			p.box(4*side,7,-5,4*side,7,5,m.post());
		}
		for(int x=-4;x<=4;x++) {
			int y=11-Math.abs(x);
			p.box(x,y,-5,x,y,5,x==0 ? m.post() : Blocks.GLASS);
			for(int z : new int[]{-4,0,4}) p.put(x,y,z,m.post());
		}
		p.box(0,7,0,0,10,0,Blocks.IRON_CHAIN);
		p.hanging(0,6,0);
	}

	private void press(KingdomLot p,HouseStyle m) {
		p.box(-4,1,-2,4,1,2,m.timber());
		for(int side:CrownLandmarks.SIDES) {
			p.box(4*side,2,0,4*side,8,0,m.post());
			p.box(3*side,2,-2,3*side,2,2,Blocks.WATER_CAULDRON);
		}
		p.box(-4,8,0,4,8,0,m.post());
		p.box(0,4,0,0,9,0,Blocks.STRIPPED_SPRUCE_LOG);
		p.box(-2,2,-2,2,2,2,Blocks.MOSS_BLOCK);
		p.box(-2,4,-2,2,4,2,m.timber());
		p.box(-3,6,0,3,6,0,m.timber());
		p.put(0,6,1,BRASS);
		p.workstation(0,2,2,bench);
	}

	// A repaired ferry pulled clear of the water on two trestles.
	private static void wherry(KingdomLot p) {
		for(int side:CrownLandmarks.SIDES) {
			p.box(side*3,1,-2,side*3,1,2,Blocks.STRIPPED_OAK_WOOD);
			for (int x=-5;x<=5;x++) {
				int edge=Math.abs(x),z=edge>3 ? 1 : 2;
				int y=edge>3 ? 4 : 3;
				p.box(x,2,0,x,2,z*side,Blocks.DARK_OAK_PLANKS);
				p.box(x,3,side*z,x,y,side*z,Blocks.SPRUCE_PLANKS);
				p.put(x,y+1,z*side,Blocks.SPRUCE_SLAB);
			}
			p.box(5*side,3,0,5*side,5,0,Blocks.DARK_OAK_WOOD);
		}
		p.box(1,3,0,1,13,0,Blocks.DARK_OAK_WOOD);
		p.box(-3,11,0,3,11,0,Blocks.STRIPPED_SPRUCE_WOOD);
		for(int i=0;i<=4;i++) p.box(-3+i,6+i,0,-3+i,10,0,i==3 ? p.cloth() : Blocks.WOOL.white());
		p.put(5,6,0,Blocks.LANTERN);
		p.workstation(-4,3,0,Blocks.BARREL);
	}

	private static void lock(KingdomLot p,HouseStyle m) {
		for(int d:CrownLandmarks.SIDES) {
			p.box(3*d,1,-5,3*d,3,5,Blocks.PRISMARINE_BRICKS);
			p.box(3*d,4,-5,3*d,4,5,m.slab());
			p.box(-2,1,d*5,2,3,d*5,Blocks.DARK_OAK_WOOD);
			p.box(3*d,4,0,3*d,8,0,m.post());
			p.box(2*d,3,0,2*d,8,0,Blocks.IRON_CHAIN);
		}
		p.box(-2,1,-4,2,1,-1,Blocks.WATER);
		p.box(-2,1,1,2,2,4,Blocks.WATER);
		p.box(-2,1,0,2,4,0,m.timber());
		p.box(-3,8,0,3,8,0,m.post());
		p.put(0,8,1,BRASS);
		p.box(3,5,-3,3,5,-1,Blocks.SPRUCE_PLANKS);
		p.put(3,6,-2,Blocks.LANTERN);
	}

	private void instrument(KingdomLot p,HouseStyle m) {
		int radius=this==LENS ? 4 : 5;
		int y=radius+2;
		for (int side:CrownLandmarks.SIDES) {
			p.box(radius*side,1,-1,radius*side,y,1,m.foot());
			p.box(radius*side,1,0,radius*side,y,0,m.post());
			p.put(radius*side,y,1,BRASS);
		}
		for (int x=-radius;x<=radius;x++) for(int i=-radius;i<=radius;i++) {
			int r=x*x+i*i;
			if(r>radius*(radius+1)) continue;
			if (r>radius*(radius-1)) {
				p.put(x,y+i,0,BRASS);
				if(x*i==0) p.put(x,y+i,1,p.c.lamp);
			} else if (this==LENS) {
				p.put(x,y+i,0,r<=4 ? Blocks.STAINED_GLASS.lightBlue() : p.c.glass);
				if(r<=4) p.put(x,y+i,-1,Blocks.GLASS);
			} else if (this==MERIDIAN) {
				if(x==0 || i==0 || Math.abs(x)==Math.abs(i)) p.put(x,y+i,0,m.post());
			} else if((x-2)*(x-2)+i*i>15) {
				p.put(x,y+i,0,Blocks.CALCITE);
			}
		}
		if(this==MERIDIAN) {
			p.line(-3,y-2,1,4,y+3,1,BRASS);
			p.put(4,y+3,1,Blocks.OCHRE_FROGLIGHT);
		}
		p.box(-2,1,3,2,1,3,m.timber());
		p.workstation(0,2,3,bench);
		p.put(2,2,3,sample);
	}

	private void loom(KingdomLot p,HouseStyle m) {
		if(this==KITE) {
			p.box(0,1,0,0,16,0,m.post());
			p.line(-5,12,0,5,12,0,m.timber());
			for (int i=-4;i<=4;i++) {
				int top=16-Math.abs(i),low=6+Math.abs(i)*3/2;
				p.box(i,low,1,i,top,1,i==0 || Math.abs(i)==3 ? Blocks.WOOL.white() : p.cloth());
			}
			p.box(0,4,1,0,5,1,Blocks.IRON_CHAIN);
			p.hanging(0,3,1);
		} else {
			for(int d:CrownLandmarks.SIDES) {
				p.box(4*d,1,0,4*d,8,0,m.post());
				p.box(4*d,8,-2,4*d,8,2,m.timber());
				p.hanging(d*4,7,2);
			}
			p.box(-5,8,0,5,8,0,m.post());
			for(int x=-3;x<=3;x++) {
				p.box(x,3,0,x,7,0,x%2==0 ? Blocks.WOOL.white() : p.cloth());
				p.put(x,4+Math.abs(x),1,Blocks.WOOL.pink());
			}
			p.box(-4,2,0,4,2,0,m.timber());
		}
		p.box(-3,1,2,3,1,2,m.timber());
		p.workstation(-2,2,2,bench);
		p.put(2,2,2,sample);
	}

	private static void tea(KingdomLot p,HouseStyle m) {
		for(int s:CrownLandmarks.SIDES) {
			for(int d:CrownLandmarks.SIDES) {
				p.box(3*s,1,3*d,3*s,6,3*d,m.post());
				p.box(3*s,6,d*3,3*s,6,d*4,m.timber());
				p.hanging(3*s,5,4*d);
			}
			p.box(3*s,6,-3,3*s,6,3,m.post());
			p.box(-3,6,3*s,3,6,3*s,m.post());
			for(int i=-1;i<=1;i++) p.stair(i,1,s*2,m.stair(),s<0 ? Direction.NORTH : Direction.SOUTH);
		}
		for (int r=5;r>=0;r--) {
			int y=r==5 ? 7 : 11-r;
			p.box(-r,y,-r,r,y,r,m.roof());
			p.box(-r,y+1,-r,r,y+1,r,r==5 ? Blocks.CHERRY_SLAB : m.ridge());
		}
		p.box(-2,1,0,2,1,0,m.timber());
		p.put(-1,2,0,Blocks.FLOWER_POT);
		p.put(0,2,0,Blocks.CAKE);
		p.put(1,2,0,Blocks.FLOWER_POT);
	}
}
