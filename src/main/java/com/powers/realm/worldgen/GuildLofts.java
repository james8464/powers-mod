package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The south wall's ladder opens at (-13,20,-4). Each guild has a different job
 * above the patrol walk. The rooms look down over the city on the north side. */
final class GuildLofts {
	private static final Block BRASS = Blocks.CUT_COPPER.waxed().exposed();
	private static final Block INLAY = Blocks.CHISELED_COPPER.waxed().exposed();

	private GuildLofts() {}

	static void furnish(KingdomLot p) {
		if (p.c.index==1 || p.c.index==3 || p.c.index==4 || p.c.index==6) deck(p);
		switch (p.c.index) {
			case 0 -> armoury(p);
			case 1 -> chimes(p);
			case 2 -> flourMill(p);
			case 3 -> lookout(p);
			case 4 -> lightKeeper(p);
			case 5 -> dialRoom(p);
			case 6 -> silkSchool(p);
		}
	}

	// Frame the open ends of each deck. The western path leads from the ladder
	// to a trade counter. Keep the sight line from the ladder to the door clear.
	private static void deck(KingdomLot p) {
		var m=HouseStyle.of(p);
		for(int d:CrownLandmarks.SIDES) {
			for(int side:CrownLandmarks.SIDES) {
				if(p.c.index==3 && d<0 && side<0) continue;
				for(int x=9;x<=14;x++) {
					if(p.c.index==6 && x<=12) continue;
					p.across(side*x,21,d*6,p.c.index==1 ? Blocks.IRON_BARS : Blocks.SPRUCE_FENCE);
				}
				p.box(15*side,19,d*6,15*side,22,d*6,m.post());
				p.put(15*side,23,d*6,Blocks.LANTERN);
				p.box(15*side,24,d*6,15*side,24,d*6,m.slab());
			}
		}
		if(p.c.index==6) return; // The pavilion extends right up to the ladder.
		p.box(-14,21,1,-10,21,2,m.timber());
		p.box(-14,22,2,-14,25,2,m.post());
		p.box(-10,22,2,-10,25,2,m.post());
		p.box(-14,25,2,-10,25,2,m.post());
		p.box(-14,25,0,-14,25,2,m.post());
		p.hanging(-14,24,0);
		p.box(-14,26,1,-10,26,3,m.roof());
		p.box(-14,26,0,-10,26,0,m.ridge());
		p.workstation(-12,22,1,switch(p.c.index) {
			case 1 -> Blocks.BELL;
			case 3 -> Blocks.BREWING_STAND;
			default -> Blocks.CARTOGRAPHY_TABLE;
		});
		p.workstation(-13,22,1,Blocks.BARREL);
		p.put(-10,22,1,HouseFront.pot(p.c.index));
		if(p.c.index==3) {
			p.box(-14,26,3,-12,27,3,Blocks.FLOWERING_AZALEA_LEAVES);
			p.box(-9,21,-2,-8,21,1,Blocks.MOSS_BLOCK);
			p.box(-8,22,-1,-8,23,1,Blocks.AZALEA_LEAVES);
			p.put(-9,22,-1,Blocks.POTTED_FERN);
		}
	}

	/** A viewing platform under the long halls. The original north doors led
	 * straight out over the wall. The ticket desk faces back towards the street. */
	static void balcony(KingdomLot p, int d) {
		var m = HouseStyle.of(p);
		var front = p.at(0,-d,2);
		front.box(-11,20,1,11,20,3,p.c.timber);
		for (int i=-12;i<=12;i++) {
			int reach = Math.abs(i)<=4 ? 5 : 3;
			boolean pier = i%4==0;
			if (reach>3) front.box(i,20,4,i,20,5,m.timber());
			if (pier) {
				front.box(i,19,0,i,19,reach,m.post());
				front.line(i,17,-1,i,19,3,m.post());
				front.box(i,20,reach,i,21,reach,m.foot());
				front.put(i,22,reach,Math.abs(i)==4 ? Blocks.LANTERN : m.slab());
			} else {
				front.across(i,21,reach,Blocks.DARK_OAK_FENCE);
			}
		}
		for (int side : CrownLandmarks.SIDES) {
			front.box(side*4,21,3,side*4,21,4,m.foot());
			front.box(side*12,20,1,side*12,20,3,m.post());
			front.box(side*12,21,1,side*12,21,2,m.foot());
			front.box(side*3,21,1,side*3,25,1,m.post());
			front.box(side*3,25,1,side*3,25,3,m.post());
			front.corbel(side*3,24,2,m.stair(),Direction.NORTH);
			front.hanging(side*3,24,3);
		}
		for (int i=-4;i<=4;i++) {
			int h=26+(4-Math.abs(i))/2;
			front.box(i,h,0,i,h,3,m.roof());
			front.put(i,h+1,3,m.ridge());
			front.put(i,h-1,3,m.post());
		}
		front.box(-3,21,4,-1,21,4,m.timber());
		front.workstation(-2,22,4,Blocks.LECTERN);
		front.put(-3,22,4,HouseFront.pot(p.c.index));
	}

	/** Five treads between each pair of square landings. Carry the outer ends
	 * on posts and light the return against the shaft. Keep the whole diagonal
	 * clear where the stairs emerge through the floors. */
	private static void wind(KingdomLot p,int top,Block step,Block post) {
		for (int turn=0,y=20;y<top;turn++,y+=5) {
			var r=p.at(0,0,turn);
			int rise=Math.min(5,top-y);
			r.box(-3,y+1,-3,-3,y+4,-3,Blocks.AIR);
			r.put(-3,y,-3,post);
			r.box(-2,y+1,-2,-2,y+4,-2,post);
			for (int i=1;i<=rise;i++) {
				int x=i-3;
				r.box(x,y+i+1,-3,x,y+i+3,-3,Blocks.AIR);
				r.stair(x,y+i,-3,step,Direction.EAST);
				if(y+i>21) r.corbel(x,y+i-1,-3,step,Direction.WEST);
				if (x>-2) r.put(x,y+i+1,-2,x==0 ? p.c.lamp : post);
			}
			int end=rise-2;
			r.put(end,y+rise,-3,post);
			r.box(end,y+rise+1,-3,end,y+rise+3,-3,Blocks.AIR);
		}
	}

	private static void entrance(KingdomLot p,int x) {
		var m=HouseStyle.of(p);
		p.box(x,21,-1,-3,24,1,Blocks.AIR);
		p.box(x,20,-1,-3,20,1,p.c.timber);
		for (int side : CrownLandmarks.SIDES) {
			p.box(x-1,21,2*side,x-1,25,2*side,m.post());
			p.box(x-3,25,2*side,x,25,2*side,m.timber());
			p.hanging(x-3,24,2*side);
			p.corbel(x-2,24,2*side,m.stair(),Direction.EAST);
		}
		p.box(x-3,26,-2,x,26,2,m.roof());
		p.box(x-3,27,-2,x,27,2,m.ridge());
		p.box(x-1,25,-2,x-1,25,2,m.post());
	}

	/** Iron flows from the two furnaces, through a common drain, to the drop hammer. */
	private static void armoury(KingdomLot p) {
		for (int x : new int[]{-8,2}) {
			var forge=p.at(x,0,2);
			for (int i=-2;i<=2;i++) {
				forge.box(i,21,3,i,26,3,Math.abs(i)==2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.BRICKS);
				if(Math.abs(i)<2) {
					forge.workstation(i,21,3,Blocks.BLAST_FURNACE);
					forge.put(i,22,3,Blocks.SHROOMLIGHT);
					forge.shutter(i,22,4,Blocks.IRON_TRAPDOOR);
				}
				forge.put(i,24,4,Blocks.POLISHED_BLACKSTONE_SLAB);
			}
			forge.box(0,20,4,0,20,5,Blocks.COPPER_GRATE.waxed().exposed());
			forge.box(0,19,4,0,19,5,Blocks.SHROOMLIGHT);
			for (int i : CrownLandmarks.SIDES) {
				forge.box(3*i,34,2,3*i,42,2,Blocks.POLISHED_BLACKSTONE_BRICKS);
				forge.box(3*i,35,3,3*i,41,3,Blocks.IRON_CHAIN);
				forge.put(3*i,42,3,BRASS);
				forge.put(3*i,34,3,BRASS);
			}
		}
		p.box(-8,20,-5,10,20,-5,Blocks.COPPER_GRATE.waxed().weathered());
		p.box(-8,19,-5,10,19,-5,Blocks.BRICKS);
		p.box(7,21,-2,11,21,2,Blocks.POLISHED_BLACKSTONE);
		p.box(8,21,2,10,21,2,Blocks.WATER_CAULDRON);
		p.put(9,22,0,Blocks.ANVIL);
		p.box(7,22,0,7,27,0,Blocks.DARK_OAK_WOOD);
		p.box(11,22,0,11,27,0,Blocks.DARK_OAK_WOOD);
		p.box(7,27,0,11,27,0,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(9,25,0,9,26,0,Blocks.IRON_CHAIN);
		p.box(8,24,0,10,24,0,Blocks.POLISHED_DEEPSLATE);
		p.put(9,24,-1,INLAY);
		p.workstation(8,22,-2,Blocks.GRINDSTONE);
		p.workstation(10,22,-2,Blocks.SMITHING_TABLE);
		for(int s:CrownLandmarks.SIDES) {
			p.box(s*12,24,-4,s*12,28,-4,Blocks.DARK_OAK_WOOD);
			p.box(s*12,27,-4,s*12,27,4,Blocks.DARK_OAK_WOOD);
			p.corbel(s*12,26,-3,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			p.box(s*12,25,-2,s*12,26,-2,Blocks.IRON_CHAIN);
			p.hanging(s*12,24,-2);
			p.box(s*12,21,-4,s*12,23,-4,Blocks.POLISHED_BLACKSTONE_BRICKS);
		}
		p.box(8,28,-1,10,28,1,Blocks.DARK_OAK_WOOD);
		p.hanging(10,27,-1);
	}

	/** Three bell pulls descend independently to the playing desk. */
	private static void chimes(KingdomLot p) {
		entrance(p,-6);
		for (int i=-1;i<=1;i++) {
			// Leave the note blocks free to ring below the hanging chimes.
			p.box(i,i==0 ? 23 : 25,0,i,43,0,Blocks.IRON_CHAIN);
			if (i!=0) p.put(i,24,0,BRASS);
			p.put(i,21,0,Blocks.CUT_SANDSTONE);
			p.workstation(i,22,0,i==0 ? Blocks.BELL : Blocks.NOTE_BLOCK);
			p.put(i,44,0,BRASS);
		}
		p.box(-2,44,-2,2,44,2,Blocks.CUT_SANDSTONE);
		for (int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			f.box(-4,44,3,4,44,5,Blocks.CUT_SANDSTONE);
			for(int x=-4;x<=4;x++) f.across(x,45,5,Blocks.IRON_BARS);
			for (int y : new int[]{27,35}) {
				f.box(-2,y+3,7,2,y+3,7,BRASS);
				f.box(-2,y-4,7,2,y-4,7,Blocks.CUT_SANDSTONE_SLAB);
				for (int d : CrownLandmarks.SIDES) {
					f.box(2*d,y-3,7,2*d,y+2,7,Blocks.CUT_RED_SANDSTONE);
					f.corbel(d,y+2,7,Blocks.SMOOTH_SANDSTONE_STAIRS,d<0 ? Direction.WEST : Direction.EAST);
				}
				f.put(0,y+4,7,INLAY);
				f.box(-1,y+5,7,1,y+5,7,Blocks.SMOOTH_SANDSTONE_SLAB);
			}
		}
		// Fold the ringers' practice seats into the eastern reveal. Inlay the
		// floor around the pulls, leaving the western entrance and stair clear.
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int r=Math.abs(x)+Math.abs(z);
			if(r==2 || r==3) p.put(x,20,z,r==2 ? Blocks.CUT_RED_SANDSTONE : Blocks.CHISELED_SANDSTONE);
		}
		for (int side:CrownLandmarks.SIDES) {
			p.box(4,21,3*side,4,25,3*side,Blocks.STRIPPED_ACACIA_WOOD);
			p.hanging(4,24,side*2);
			p.box(4,25,2*side,4,25,3*side,BRASS);
			p.stair(5,21,side,Blocks.ACACIA_STAIRS,Direction.EAST);
			p.workstation(side*2,21,5,Blocks.BOOKSHELF);
			p.put(side*2,22,5,Blocks.LANTERN);
		}
		p.workstation(5,21,0,Blocks.LECTERN);
		// The north lintel and west door share the lower window course.
		p.box(-8,21,-1,-6,24,1,Blocks.AIR);
		wind(p,44,Blocks.SMOOTH_SANDSTONE_STAIRS,Blocks.CUT_RED_SANDSTONE);
	}

	private static void flourMill(KingdomLot p) {
		p.box(-5,21,-1,5,25,1,Blocks.AIR);
		p.box(-1,21,-5,1,24,-5,Blocks.AIR);
		p.box(-3,34,-3,3,34,3,Blocks.SPRUCE_PLANKS);
		p.box(-3,27,-3,3,33,3,Blocks.AIR);
		p.box(0,21,0,0,39,0,Blocks.DARK_OAK_LOG);
		for(int h:new int[]{24,36}) {
			p.box(-1,h,-1,1,h,1,Blocks.STRIPPED_OAK_WOOD);
			for (int side:CrownLandmarks.SIDES) {
				p.box(side,h+1,-1,side,h+1,1,Blocks.SPRUCE_SLAB);
				p.put(0,h+1,side,Blocks.SPRUCE_SLAB);
			}
		}
		p.put(0,22,-1,INLAY);
		p.box(-11,21,1,-8,21,3,Blocks.SPRUCE_PLANKS);
		p.workstation(-9,22,2,Blocks.GRINDSTONE);
		p.workstation(-11,22,2,Blocks.COMPOSTER);
		p.box(7,21,-3,10,22,-2,Blocks.HAY_BLOCK);
		p.box(9,23,-3,10,23,-3,Blocks.HAY_BLOCK);
		p.workstation(11,21,-2,Blocks.BARREL);
		p.put(11,22,-2,Blocks.LANTERN);
		p.box(6,26,0,12,26,0,Blocks.DARK_OAK_WOOD);
		p.box(7,24,0,7,25,0,Blocks.IRON_CHAIN);
		p.workstation(7,23,0,Blocks.BARREL);
		// Flour spills across the boards from the sack hoist to a little bake oven.
		// The west ladder comes up at (-13,-4). Exit along the two window bays.
		p.box(-12,20,-4,-6,20,4,Blocks.SPRUCE_PLANKS);
		p.box(-13,21,-2,-12,23,0,Blocks.BRICKS);
		p.box(-13,24,-2,-13,31,-1,Blocks.BRICKS);
		p.at(-12,-1,3).workstation(0,22,0,Blocks.SMOKER);
		p.box(-12,24,-2,-12,24,0,Blocks.BRICK_SLAB);
		p.box(-13,21,1,-13,22,3,Blocks.BARREL);
		p.box(-11,21,4,-8,22,4,Blocks.HAY_BLOCK);
		p.box(-12,26,-4,-12,26,4,Blocks.DARK_OAK_WOOD);
		p.box(-8,26,-4,-8,26,4,Blocks.DARK_OAK_WOOD);
		p.box(-12,21,3,-12,25,3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.hanging(-12,25,1);
		p.hanging(-8,25,-2);
		p.put(-10,22,2,Blocks.POTTED_CORNFLOWER);
		p.box(-10,21,-1,-8,21,-1,Blocks.CARPET.white());
		p.workstation(2,35,1,Blocks.GRINDSTONE);
		wind(p,34,Blocks.OAK_STAIRS,Blocks.STRIPPED_OAK_WOOD);
	}

	/** A two-wide branch climbs from the landing to a crooked watch house.
	 * The wide pane faces the city. A bench wraps around the tree on the east. */
	private static void lookout(KingdomLot p) {
		p.box(-13,20,-8,-11,20,-5,Blocks.SPRUCE_PLANKS);
		p.box(-13,21,-8,-13,21,-6,Blocks.AZALEA_LEAVES);
		p.line(-10,18,-5,-13,20,-7,Blocks.DARK_OAK_WOOD);
		p.line(-7,25,0,-6,25,-7,Blocks.OAK_WOOD);
		p.line(-7,24,0,-6,24,-7,Blocks.DARK_OAK_WOOD);
		for (int i=1;i<=11;i++) {
			int x=i-11,y=20+i;
			p.box(x,y+1,-7,x,y+4,-6,Blocks.AIR);
			for (int z=-7;z<=-6;z++) {
				p.stair(x,y,z,Blocks.SPRUCE_STAIRS,Direction.EAST);
				p.corbel(x,y-1,z,Blocks.DARK_OAK_STAIRS,Direction.WEST);
			}
			p.box(x,y-1,-8,x,y,-8,Blocks.DARK_OAK_WOOD);
			p.put(x,y+1,-8,i%4==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
		}
		p.box(1,31,-9,11,31,-2,Blocks.SPRUCE_PLANKS);
		p.box(1,32,-9,11,36,-2,Blocks.AIR);
		for (int i=1;i<=11;i+=5) {
			p.box(i,31,-9,i,36,-9,Blocks.OAK_WOOD);
			p.box(i,31,-2,i,36,-2,Blocks.OAK_WOOD);
			p.box(i,36,-9,i,36,-2,Blocks.OAK_WOOD);
			p.line(i,30,-2,1,27,0,Blocks.DARK_OAK_WOOD);
			p.line(i,30,-2,i,30,-9,Blocks.DARK_OAK_WOOD);
			p.line(i,27,-2,i,30,-5,Blocks.DARK_OAK_WOOD);
			p.hanging(i,35,-4);
		}
		for (int x=2;x<11;x++) {
			if (x==6) continue;
			p.put(x,32,-9,Blocks.SPRUCE_PLANKS);
			for (int h=33;h<=35;h++) p.across(x,h,-9,h==35 ? Blocks.STAINED_GLASS_PANE.yellow() : Blocks.GLASS_PANE);
			p.shutter(x,32,-10,Blocks.SPRUCE_TRAPDOOR);
		}
		for (int x=0;x<=12;x++) {
			int h=37+(6-Math.abs(6-x))/2;
			p.box(x,h,-10,x,h,-1,Blocks.DARK_PRISMARINE);
			if (x%2!=0) p.box(x,h+1,-10,x,h+1,-1,Blocks.DARK_PRISMARINE_SLAB);
			p.put(x,h-1,-10,Blocks.SPRUCE_WOOD);
		}
		p.box(3,32,-3,8,32,-3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(10,32,-7,11,32,-3,Blocks.MOSS_BLOCK);
		p.box(11,33,-7,11,33,-3,Blocks.AZALEA_LEAVES);
		// Field notes, fern cuttings and drying racks on the window seat.
		p.box(4,32,-8,9,32,-8,Blocks.STRIPPED_OAK_WOOD);
		p.workstation(5,33,-8,Blocks.LECTERN);
		p.put(7,33,-8,Blocks.POTTED_FERN);
		p.put(8,33,-8,Blocks.POTTED_BAMBOO);
		p.put(9,33,-8,Blocks.LANTERN);
		p.box(8,32,-6,9,32,-6,Blocks.CARPET.lime());
		p.box(7,36,-7,10,36,-7,Blocks.SPRUCE_WOOD);
		p.box(8,35,-7,10,35,-7,Blocks.AZALEA_LEAVES);
		p.stair(9,32,-5,Blocks.SPRUCE_STAIRS,Direction.EAST);
		p.workstation(4,33,-3,Blocks.BREWING_STAND);
		p.put(7,33,-3,Blocks.POTTED_FERN);
		p.put(10,33,-4,Blocks.FLOWERING_AZALEA);
		p.put(10,33,-6,Blocks.AZALEA);
		p.box(3,36,-10,6,37,-10,Blocks.AZALEA_LEAVES);
		p.box(3,35,-11,4,36,-11,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	private static void lightKeeper(KingdomLot p) {
		entrance(p,-8);
		WallBeacon.chartDesk(p);
		p.box(0,21,0,0,54,0,Blocks.IRON_CHAIN);
		p.box(-1,21,-1,1,21,1,Blocks.DARK_PRISMARINE);
		p.put(0,22,0,Blocks.LODESTONE);
		for (int y=26;y<=52;y+=10) {
			p.box(-1,y,-1,1,y,1,Blocks.COPPER_GRATE.waxed().oxidized());
			p.put(0,y,0,Blocks.SEA_LANTERN);
		}
		// The upper galleries carry sea-facing glass and two doors onto a catwalk.
		for (int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			for (int i=-3;i<=3;i++) face.across(i,57,7,Blocks.IRON_BARS);
			for (int i=4;i<=5;i++) {
				face.put(i,57,6,BRASS);
				face.put(i,57,7,Blocks.DARK_PRISMARINE);
			}
			face.box(6,57,4,6,57,5,BRASS);
			face.put(6,57,6,Blocks.DARK_PRISMARINE);
			face.put(6,58,6,Blocks.LANTERN);
			face.box(4,56,7,6,56,7,Blocks.PRISMARINE_BRICKS);
			face.box(6,56,4,7,56,6,Blocks.PRISMARINE_BRICKS);
			// Offset the south door from the last flight. A centred exit opens into the stairwell.
			if (turn==0) face.box(1,57,4,2,60,5,Blocks.AIR);
			if (turn==2) face.box(0,57,4,0,60,5,Blocks.AIR);
			face.box(-1,61,5,1,61,5,BRASS);
			face.put(0,62,5,INLAY);
			face.box(0,63,5,0,65,5,Blocks.IRON_CHAIN);
			face.box(3,55,5,3,55,6,Blocks.DARK_PRISMARINE);
			face.corbel(3,54,5,Blocks.DARK_PRISMARINE_STAIRS,Direction.NORTH);
		}
		wind(p,56,Blocks.WARPED_STAIRS,Blocks.DARK_PRISMARINE);
	}

	/** The axle comes down from the brass dial. Its two weights are at different
	 * heights. Glass lets cartographers see the pendulum from the tracing bench. */
	private static void dialRoom(KingdomLot p) {
		p.box(0,23,2,0,47,2,Blocks.IRON_CHAIN);
		p.box(-1,22,1,1,24,3,BRASS);
		p.put(0,23,1,Blocks.SEA_LANTERN);
		for (int s:CrownLandmarks.SIDES) {
			p.box(4*s,21,0,4*s,28,0,Blocks.POLISHED_DEEPSLATE);
			p.box(s*4,28,0,s*4,28,4,Blocks.POLISHED_DEEPSLATE);
			int h=s>0 ? 22 : 25;
			p.box(s*4,h+2,4,s*4,27,4,Blocks.IRON_CHAIN);
			p.box(s*4,h,4,s*4,h+1,4,BRASS);
			for (int x=1;x<=3;x++) {
				p.across(s*x,21,0,Blocks.STAINED_GLASS_PANE.lightBlue());
				p.across(s*x,22,0,Blocks.GLASS_PANE);
				p.across(s*x,23,0,Blocks.GLASS_PANE);
				p.across(s*x,24,0,Blocks.STAINED_GLASS_PANE.blue());
			}
			p.box(4*s,25,0,4*s,25,-2,BRASS);
			p.hanging(4*s,24,-2);
			p.box(7*s,21,-1,10*s,21,1,Blocks.DARK_OAK_PLANKS);
			p.box(7*s,22,0,10*s,22,0,Blocks.CARPET.white());
			p.workstation(9*s,21,-1,s<0 ? Blocks.CARTOGRAPHY_TABLE : Blocks.SMITHING_TABLE);
			p.workstation(10*s,22,1,s<0 ? Blocks.LECTERN : Blocks.GRINDSTONE);
			p.box(13*s,21,-1,13*s,25,4,Blocks.BOOKSHELF);
		}
		p.box(0,21,0,0,25,0,Blocks.POLISHED_DEEPSLATE);
		p.box(-4,25,0,4,25,0,Blocks.POLISHED_DEEPSLATE);
		p.box(-4,28,2,4,28,2,Blocks.POLISHED_DEEPSLATE);
		p.put(0,25,0,INLAY);
	}

	private static void silkSchool(KingdomLot p) {
		p.box(-12,21,-4,-12,24,-2,Blocks.AIR);
		p.box(-12,25,-4,-12,25,-2,Blocks.CHERRY_PLANKS);
		for (int s:CrownLandmarks.SIDES) {
			p.box(8*s,21,0,8*s,25,0,Blocks.STRIPPED_CHERRY_WOOD);
			p.box(5*s,21,0,5*s,25,0,Blocks.STRIPPED_CHERRY_WOOD);
			p.box(5*s,25,0,8*s,25,0,Blocks.DARK_OAK_WOOD);
			p.box(6*s,22,0,7*s,24,0,s==1 ? Blocks.WOOL.pink() : p.cloth());
			p.put(6*s,23,0,Blocks.WOOL.white());
			p.workstation(6*s,21,0,Blocks.LOOM);
			p.box(s*5,32,-2,s*7,34,-2,Blocks.BOOKSHELF);
			p.box(5*s,32,2,7*s,32,2,Blocks.CHERRY_PLANKS);
			p.put(6*s,33,2,s==1 ? Blocks.POTTED_BAMBOO : Blocks.LANTERN);
			p.box(5*s,43,-2,5*s,43,2,Blocks.CHERRY_PLANKS);
			p.workstation(5*s,44,0,s==1 ? Blocks.LECTERN : Blocks.POTTED_ALLIUM);
		}
		p.box(-11,21,-5,-5,21,-5,Blocks.CHERRY_PLANKS);
		p.workstation(-9,22,-5,Blocks.LOOM);
		p.put(-7,22,-5,Blocks.CARPET.white());
		p.put(-6,22,-5,Blocks.CARPET.magenta());
		p.put(-5,22,-5,Blocks.LANTERN);
		p.box(-11,20,-3,-3,20,-3,Blocks.STRIPPED_CHERRY_WOOD);
		p.box(-11,20,-2,-5,20,-2,Blocks.CHERRY_PLANKS);
		p.box(0,21,0,0,47,0,Blocks.STRIPPED_CHERRY_WOOD);
		for (int h=25;h<=47;h+=11) {
			p.box(-1,h,0,1,h,0,Blocks.CHERRY_PLANKS);
			p.box(-1,h-1,0,1,h-1,0,Blocks.PEARLESCENT_FROGLIGHT);
			p.box(-1,h-2,0,1,h-2,0,Blocks.CHERRY_SLAB);
		}
		wind(p,42,Blocks.CHERRY_STAIRS,Blocks.DARK_OAK_WOOD);
	}
}
