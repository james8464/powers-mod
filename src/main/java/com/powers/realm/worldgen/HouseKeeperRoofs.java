package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Seven south-road landmarks. Each roof projects over the part of the workshop that needs
 * shelter, leaving light for the stair and a view of the gate from the gallery. */
final class HouseKeeperRoofs {
	private HouseKeeperRoofs() {}

	static void paint(KingdomLot p,HouseStyle m) {
		if (!p.near(-6,-7,6,10)) return;
		p.box(-6,12,-7,6,12,7,m.post());
		p.box(-5,12,-6,5,12,6,p.c.timber);
		switch(p.c.index) {
			case 0 -> fireWatch(p,m);
			case 1 -> silk(p,m);
			case 2 -> skep(p,m);
			case 3 -> oak(p,m);
			case 4 -> sail(p,m);
			case 5 -> moon(p,m);
			case 6 -> dovecote(p,m);
		}
	}

	// The rake turns a corner where the pitched roof meets the old watch shaft.
	private static void fireWatch(KingdomLot p,HouseStyle m) {
		var tile=HouseTiles.field(m);
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x+2);
			int h=Math.max(12,19-a-a/2);
			p.box(x,12,6,x,h,6,m.upper());
			p.box(x,12,-6,x,h,-6,m.upper());
			p.box(x,h-1,-7,x,h,8,m.roof());
			p.box(x,h-1,8,x,h,8,m.post());
			for (int z=-7;z<=8;z++) {
				if (a==0) p.put(x,h+1,z,m.ridge());
				else p.stair(x,h+1,z,z==8 ? m.stair() : tile.course(0,h-12,z,2).stair(),
						x< -2 ? Direction.EAST : Direction.WEST);
			}
		}
		HouseTiles.eyebrow(p.at(5,-2,3),12,m,0,true);
		p.box(3,12,-6,4,16,-5,Blocks.BRICKS);
		p.box(3,17,-6,4,17,-5,m.foot());
		p.box(3,18,-6,3,19,-6,Blocks.BRICK_WALL);
		p.put(4,18,-5,Blocks.BRICK_WALL);
		p.box(-2,12,7,-2,18,7,m.post());
		p.box(-5,12,7,1,12,7,m.post());
		for(int x=-3;x<=-1;x+=2) {
			p.box(x,13,7,x,15,7,Blocks.OCHRE_FROGLIGHT);
			p.box(x,13,8,x,15,8,Blocks.IRON_BARS);
			p.put(x,12,8,m.timber());
			p.put(x,16,8,m.post());
		}
		p.box(-4,7,8,-4,12,8,m.post());
		p.box(-5,11,8,1,11,8,m.post());
		p.corbel(-3,10,8,m.stair(),Direction.WEST);
		p.hanging(-1,10,8);
		var t=p.at(3,6,0);
		for(int turn=0;turn<4;turn++) {
			var f=t.at(0,0,turn);
			f.box(-2,7,2,2,18,2,Blocks.BRICKS);
			f.box(-2,7,2,-2,18,2,m.post());
			f.box(-1,11,2,1,11,2,Blocks.POLISHED_GRANITE);
			f.box(-1,8,2,1,10,2,Blocks.STAINED_GLASS.orange());
			if (turn!=1) f.box(-1,7,3,1,7,3,m.timber());
			f.box(-1,11,3,1,11,3,m.post());
			for(int x=-1;x<=1;x++) f.stair(x,12,3,Blocks.BRICK_STAIRS,Direction.NORTH);
			for(int x=-1;x<=1;x+=2) {
				f.corbel(x,10,3,m.stair(),x==-1?Direction.WEST:Direction.EAST);
				if (turn!=1) f.box(2*x,7,3,2*x,12,3,m.post());
				f.put(x,13,2,Blocks.GRANITE);
				f.put(x,16,2,Blocks.GRANITE);
				f.shutter(x,15,3,m.screen());
			}
			f.put(0,13,3,Blocks.CHISELED_STONE_BRICKS);
			f.put(0,17,3,Blocks.POLISHED_BLACKSTONE);
			f.box(0,14,2,0,16,2,Blocks.IRON_BARS);
			f.box(-2,18,3,2,18,3,m.post());
			f.box(-2,19,3,2,19,3,m.foot());
			for(int x=-2;x<=2;x+=2) {
				f.corbel(x,17,3,m.stair(),Direction.NORTH);
				f.put(x,20,3,m.slab());
			}
		}
		t.box(-1,8,-1,1,9,1,Blocks.OCHRE_FROGLIGHT);
		t.box(0,14,0,0,16,0,Blocks.SHROOMLIGHT);
		t.box(-2,19,-2,2,19,2,m.foot());
		t.box(-1,20,-1,1,20,1,Blocks.POLISHED_BLACKSTONE);
		t.box(-1,21,-1,1,21,1,Blocks.SHROOMLIGHT);
		t.box(0,22,-1,0,22,0,Blocks.OCHRE_FROGLIGHT);
		t.put(0,23,-1,p.c.glass);
		for(int s:CrownLandmarks.SIDES) {
			t.box(2*s,20,0,2*s,21,0,Blocks.POLISHED_BLACKSTONE_WALL);
			t.put(0,21,2*s,Blocks.STAINED_GLASS.orange());
		}
		p.box(5,1,8,5,5,8,m.foot());
		p.box(5,4,9,5,6,9,m.post());
		p.corbel(4,4,9,m.stair(),Direction.EAST);
	}

	// The cloth hangs from two unequal masts. A row of pierced sandstone
	// parapets hides the drying trays and catches the shadow of the sail.
	private static void silk(KingdomLot p,HouseStyle m) {
		for(int turn=0;turn<4;turn++) {
			var edge=p.at(0,0,turn);
			int a=(turn&1)==0?5:6,b=11-a;
			edge.box(-a,13,b,a,13,b,m.timber());
			for (int x=-a;x<=a;x++) {
				edge.stair(x,13,b+1,m.tile(),Direction.NORTH);
				if((x+a)%2==0) edge.put(x,14,b,Blocks.CHISELED_SANDSTONE);
			}
		}
		p.box(-4,13,4,-4,21,4,m.post());
		p.box(3,13,-3,3,24,-3,m.post());
		p.box(3,13,4,3,20,4,m.post());
		p.box(-4,13,-3,-4,19,-3,m.post());
		for(int x=-5;x<=4;x++) {
			for(int z=-4;z<=5;z++) {
				int sag=(x+5)*(4-x)/10+(z+4)*(5-z)/10;
				int h=20+(x-z+1)/4-sag;
				Block dye=x<=-3 || z==5 ? p.cloth() : x==0 || x==3 ?
						Blocks.WOOL.yellow() : Blocks.WOOL.white();
				p.box(x,h-1,z,x,h,z,dye);
			}
		}
		p.box(3,22,-3,5,23,-3,p.cloth());
		p.put(6,22,-3,Blocks.WOOL.yellow());
		p.box(-4,18,4,3,18,4,m.timber());
		p.box(-3,13,2,2,13,3,Blocks.WOOL.white());
		p.box(-4,14,3,-3,15,3,p.cloth());
		p.box(2,14,2,3,14,3,Blocks.WOOL.yellow());
		p.box(-4,15,-3,3,15,-3,m.timber());
		p.box(0,13,-3,2,14,-3,p.cloth());
		p.box(2,13,-3,2,14,-3,Blocks.WOOL.red());
		p.box(4,10,8,4,11,8,m.post());
		p.hanging(-3,17,4);
		p.hanging(2,17,4);
		for (int x=-5;x<=5;x++) {
			p.box(x,12,7,x,12,9,m.roof());
			p.stair(x,12,10,m.tile(),Direction.NORTH);
			if (Math.abs(x)>2) p.box(x,10,8,x,11,8,m.timber());
		}
		for (int s:CrownLandmarks.SIDES) {
			p.box(5*s,7,8,5*s,11,8,m.post());
			p.box(4*s,8,8,4*s,9,8,m.upper());
			p.put(3*s,9,8,Blocks.CHISELED_SANDSTONE);
			p.corbel(2*s,10,8,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
		}
		p.put(0,11,8,Blocks.IRON_CHAIN);
		p.hanging(0,10,8);
	}

	private static void skep(KingdomLot p,HouseStyle m) {
		// Long folded roof over the bee benches with a run of small flight holes.
		for(int z=-7;z<=9;z++) {
			int h=17-(Math.abs(z)+1)/2;
			for(int x=-6;x<=6;x++) {
				boolean rib=x==-6 || x==6 || x==-2 || x==4;
				if(Math.abs(x)==5 && Math.abs(z)<=6) p.box(x,12,z,x,h,z,m.upper());
				p.put(x,h,z,rib ? m.post() : Blocks.HAY_BLOCK);
				if(z==0 || z%2==0) p.put(x,h+1,z,rib?m.slab():Blocks.OAK_SLAB);
				else p.stair(x,h+1,z,rib ? m.stair() : Blocks.OAK_STAIRS,z<0 ? Direction.SOUTH : Direction.NORTH);
			}
		}
		p.box(-5,12,8,5,12,8,m.post());
		for(int s:CrownLandmarks.SIDES) {
			var face=p.at(5*s,0,-s);
			face.box(-3,12,1,3,12,1,m.timber());
			face.box(-2,15,1,2,15,1,m.post());
			face.box(-2,13,0,2,14,0,Blocks.HONEYCOMB_BLOCK);
			for(int x=-2;x<=2;x++) {
				if(x%2==0) face.box(x,13,1,x,14,1,m.post());
				else face.shutter(x,13,1,m.screen());
			}
			face.put(0,16,1,Blocks.OCHRE_FROGLIGHT);
		}
		for(int s:CrownLandmarks.SIDES) {
			p.box(4*s,7,8,4*s,11,8,m.post());
			p.corbel(3*s,10,8,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.box(4*s,11,7,4*s,11,9,m.post());
			p.hanging(4*s,10,9);
		}
		// The square drum tapers into a straw cap at the corner of the attic.
		var t=p.at(-3,3,0);
		for(int turn=0;turn<4;turn++) {
			var f=t.at(0,0,turn);
			f.box(-2,14,2,2,18,2,m.timber());
			f.box(-2,18,2,2,18,2,m.post());
			f.box(-1,17,2,1,17,2,Blocks.HONEYCOMB_BLOCK);
			for(int x=-1;x<=1;x++) f.shutter(x,17,3,Blocks.OAK_TRAPDOOR);
			for(int k=0;k<=2;k++) {
				f.box(k-2,19+k,2-k,2-k,19+k,2-k,Blocks.HAY_BLOCK);
				f.box(k-2,19+k,3-k,2-k,19+k,3-k,m.slab());
			}
		}
		t.put(0,22,0,Blocks.OAK_FENCE);
		t.put(0,23,0,Blocks.OAK_FENCE);
		t.box(1,23,0,2,23,0,p.cloth());
	}

	private static void oak(KingdomLot p,HouseStyle m) {
		for(int x=-6;x<=6;x++) for(int z=-7;z<=8;z++) {
			int edge=Math.min(6-Math.abs(x),Math.min(7+z,8-z));
			int h=12+Math.max(0,edge-1);
			boolean joist=x==-3 || x==1 || x==5;
			p.box(x,h,z,x,h+1,z,edge==0 || joist ? m.post() : edge<3 ? m.roof() : Blocks.MOSS_BLOCK);
			p.put(x,h+2,z,joist ? m.slab() : edge<2 ? m.ridge() : Blocks.MOSS_CARPET);
		}
		p.box(-5,1,8,-4,8,9,Blocks.OAK_WOOD);
		p.box(-6,0,8,-6,3,9,Blocks.OAK_WOOD);
		p.box(-5,1,10,-5,2,10,Blocks.OAK_WOOD);
		p.box(-6,1,9,-6,2,10,Blocks.AZALEA_LEAVES);
		p.box(-5,5,9,-3,6,9,Blocks.OAK_WOOD);
		p.box(-3,6,9,0,6,9,Blocks.AZALEA_LEAVES);
		p.box(-2,5,9,-1,5,9,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-2,4,9,Blocks.IRON_CHAIN);
		p.hanging(-2,3,9);
		p.box(3,5,8,5,5,8,Blocks.OAK_WOOD);
		p.box(3,5,9,5,5,9,Blocks.OAK_LEAVES);
		p.box(5,3,9,5,4,9,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-5,7,7,-4,14,8,Blocks.OAK_WOOD);
		p.box(-4,13,5,-3,19,7,Blocks.OAK_WOOD);
		p.box(-3,18,4,-2,21,6,Blocks.OAK_WOOD);
		p.box(-4,9,8,-2,10,8,Blocks.OAK_WOOD);
		p.box(-2,10,8,2,11,8,Blocks.OAK_WOOD);
		p.box(2,11,7,5,12,8,Blocks.OAK_WOOD);
		foliage(p,-4,15,6,2);
		foliage(p,-2,20,4,4);
		foliage(p,2,19,3,3);
		foliage(p,4,13,8,2);
		p.box(-4,8,9,-3,14,9,Blocks.AZALEA_LEAVES);
		p.box(-3,10,9,-2,12,9,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(5,8,8,5,12,8,Blocks.OAK_WOOD);
		p.box(3,7,8,4,7,8,Blocks.MOSS_BLOCK);
		p.put(3,8,8,Blocks.FERN);
		p.put(4,8,8,Blocks.AZALEA);
		p.put(1,9,8,Blocks.IRON_CHAIN);
		p.hanging(1,8,8);
	}

	private static void foliage(KingdomLot p,int a,int b,int c,int r) {
		if(!p.near(a-r,c-r,a+r,c+r)) return;
		for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) {
			int d=x*x+z*z;
			if(d>r*r+1) continue;
			int fall=d<=r ? 1 : d<r*r-1 ? 0 : -1;
			p.put(a+x,b+fall,c+z,Blocks.OAK_LEAVES);
			p.put(a+x,b+fall+1,c+z,Blocks.AZALEA_LEAVES);
			if(x*z==r-1 || x-z==r+1) p.put(a+x,b+fall+2,c+z,Blocks.FLOWERING_AZALEA_LEAVES);
		}
	}

	// Copper fish scales slope down to the roll-up boat door. The white bowsprit
	// and blue pennant let the ferryman pick out his shed from the water.
	private static void sail(KingdomLot p,HouseStyle m) {
		for(int x=-6;x<=6;x++) {
			int rise=Math.min(9,Math.min((6+x)*2,6-x));
			int h=12+rise;
			p.box(x,12,-6,x,h,-6,m.upper());
			p.box(x,12,6,x,h,6,m.upper());
			p.box(x,h-1,-7,x,h,8,m.roof());
			p.box(x,h-1,8,x,h,8,m.timber());
			for(int z=-7;z<=8;z++) {
				if(x==-2) p.put(x,h+1,z,m.ridge());
				else p.stair(x,h+1,z,x>1 && z<1 ? Blocks.CUT_COPPER_STAIRS.waxed().weathered() : m.tile(),
						x< -2 ? Direction.EAST : Direction.WEST);
			}
		}
		// The loft gets its light from the water side. A long cross-gable breaks
		// the copper plane and frames three lights behind a projecting sill.
		var water=p.at(5,-1,3);
		for (int x=-4;x<=4;x++) {
			int h=20-Math.abs(x);
			water.box(x,13,-2,x,h-1,0,m.upper());
			water.box(x,h-1,-4,x,h,1,m.post());
			for(int z=-4;z<=1;z++) {
				if (x==0) water.put(x,h+1,z,m.ridge());
				else water.stair(x,h+1,z,m.tile(),x<0 ? Direction.EAST : Direction.WEST);
			}
			if (Math.abs(x)%2==0) water.box(x,13,0,x,h-1,0,m.post());
			else {
				water.box(x,14,-1,x,h-2,-1,p.c.lamp);
				water.box(x,14,0,x,h-2,0,p.c.glass);
				water.put(x,13,1,m.timber());
				water.shutter(x,14,1,m.screen());
			}
		}
		p.box(-2,12,7,-2,20,7,m.post());
		for(int x=-4;x<=3;x++) {
			int h=x<=-2 ? 13+(x+4)*2 : 17-x-2;
			p.box(x,13,7,x,h,7,x< -2?p.cloth():Blocks.WOOL.white());
			p.put(x,12,8,m.post());
		}
		p.box(-2,13,8,-2,18,8,m.post());
		p.box(-2,19,8,-1,19,8,p.cloth());
		p.put(0,18,8,p.cloth());
		for(int s:CrownLandmarks.SIDES) {
			p.box(5*s,1,9,5*s,12,9,m.post());
			p.box(5*s,1,9,5*s,2,9,m.foot());
			p.box(5*s,11,7,5*s,11,9,m.post());
			p.corbel(4*s,5,9,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
			p.put(4*s,8,8,Blocks.LANTERN);
		}
		p.box(-5,6,9,5,6,9,m.post());
		p.box(-5,11,9,5,11,9,m.post());
		for(int x=-4;x<=4;x++) {
			if(Math.abs(x)==1 || x==0) continue;
			p.put(x,10,9,Math.abs(x)==3 ? p.cloth() : Blocks.WOOL.white());
			if(Math.abs(x)==3) p.put(x,9,9,p.cloth());
		}
		for(int x=-5;x<=5;x++) p.stair(x,12,9,m.tile(),Direction.NORTH);
	}

	private static void moon(KingdomLot p,HouseStyle m) {
		// The dial has three planes. Recessed blue glass is dark against a lit
		// crescent, while the copper hand and rim project in front of both.
		for(int x=-6;x<=6;x++) {
			int h=12+(6-Math.abs(x))*2;
			p.box(x,12,-6,x,h,-6,m.lower());
			p.box(x,12,6,x,h,7,m.lower());
			p.box(x,h-1,-7,x,h,8,m.roof());
			p.box(x,h-1,8,x,h+1,8,m.post());
			for(int z=-7;z<=8;z++) p.put(x,h+1,z,m.ridge());
		}
		for(int s:CrownLandmarks.SIDES) {
			var side=p.at(5*s,s,-s);
			for(int bay=-1;bay<=1;bay+=2) {
				var light=side.at(3*bay,0,0);
				for(int x=-2;x<=2;x++) {
					int h=21-2*Math.abs(x);
					light.box(x,13,-2,x,h,0,m.post());
					light.box(x,h-1,-4,x,h,1,m.roof());
					light.put(x,h+1,1,m.slab());
					if(Math.abs(x)<2) {
						light.box(x,15,-1,x,h-2,-1,p.c.lamp);
						light.box(x,15,0,x,h-2,0,p.c.glass);
						light.put(x,14,1,Blocks.CHISELED_TUFF_BRICKS);
					}
					if(x==0) light.box(x,15,1,x,18,1,Blocks.IRON_BARS);
					if(Math.abs(x)==2) light.box(x,12,1,x,16,1,m.foot());
				}
				light.put(0,20,1,Blocks.CHISELED_COPPER.waxed().exposed());
			}
		}
		for(int x=-4;x<=4;x++) for(int dy=-4;dy<=4;dy++) {
			int r=x*x+dy*dy;
			if(r>18) continue;
			boolean silver=r<=10 && (x-1)*(x-1)+(dy-1)*(dy-1)>6;
			p.put(x,15+dy,8,silver ? Blocks.SEA_LANTERN : m.foot());
			p.put(x,15+dy,9,r>11 ? m.timber() : silver ? Blocks.GLASS : p.c.glass);
			if (r>=14) p.put(x,15+dy,10,x*dy==0 ? Blocks.CHISELED_COPPER.waxed().exposed() : m.post());
		}
		p.box(0,15,10,0,17,10,Blocks.CUT_COPPER.waxed().exposed());
		p.put(0,15,10,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(1,15,10,Blocks.CUT_COPPER.waxed().exposed());
		for(int s:CrownLandmarks.SIDES) {
			p.box(5*s,1,8,5*s,14,8,m.foot());
			p.box(5*s,1,9,5*s,9,9,Blocks.POLISHED_TUFF_WALL);
			p.put(5*s,10,9,Blocks.CHISELED_TUFF_BRICKS);
			p.put(5*s,15,8,m.slab());
			p.box(4*s,8,8,4*s,11,8,m.post());
			p.box(2*s,9,8,2*s,10,8,m.post());
			p.corbel(3*s,10,8,m.stair(),s<0 ? Direction.WEST : Direction.EAST);
		}
		p.box(0,9,9,0,10,9,Blocks.IRON_CHAIN);
		p.hanging(0,8,9);
	}

	private static void dovecote(KingdomLot p,HouseStyle m) {
		for(int x=-6;x<=6;x++) for(int z=-7;z<=9;z++) {
			int edge=Math.min(6-Math.abs(x),Math.min(7+z,9-z));
			int tip=Math.max(0,Math.abs(x)+Math.abs(z-1)-12);
			int h=12+Math.max(0,edge-1)+tip;
			p.put(x,h,z,m.post());
			p.put(x,h+1,z,edge==0 ? Blocks.CHERRY_SLAB : m.ridge());
		}
		HouseTiles.eyebrow(p.at(5,-3,3),12,m,6,false);
		p.box(-5,12,-4,-4,16,-3,m.post());
		p.box(-5,17,-4,-4,17,-3,m.roof());
		p.box(-5,18,-4,-4,18,-3,m.ridge());
		p.box(-5,15,-4,-4,15,-4,Blocks.CHERRY_PLANKS);
		var wing=p.at(2,4,0);
		for(int turn=0;turn<4;turn++) {
			var side=wing.at(0,0,turn);
			side.box(-2,13,2,2,20,2,m.upper());
			side.box(-2,13,2,-2,20,2,m.post());
			for(int h=16;h<=18;h+=2) {
				side.box(-1,h,2,1,h,2,m.post());
				side.box(-1,h-1,3,1,h-1,3,Blocks.CHERRY_SLAB);
				side.put(0,h,2,m.upper());
			}
			side.box(-3,20,3,3,20,3,m.post());
			side.box(-4,21,4,4,21,4,m.ridge());
			for(int k=0;k<=3;k++) {
				side.box(k-3,21+k,3-k,3-k,21+k,3-k,m.roof());
				side.box(k-3,22+k,3-k,3-k,22+k,3-k,m.ridge());
			}
		}
		p.box(-5,8,8,-5,13,8,m.post());
		p.box(-5,11,8,5,11,8,Blocks.STRIPPED_MANGROVE_WOOD);
		for(int x=-4;x<=4;x+=2) {
			p.put(x,10,8,Blocks.CHERRY_SLAB);
			p.put(x,9,8,Blocks.PEARLESCENT_FROGLIGHT);
			p.topSlab(x,8,8,Blocks.CHERRY_SLAB);
		}
		p.box(-6,6,9,-3,6,9,Blocks.CHERRY_LEAVES);
		p.box(-6,4,9,-6,5,9,Blocks.CHERRY_LEAVES);
		p.box(-6,5,8,-5,6,8,Blocks.AZALEA_LEAVES);
	}
}
