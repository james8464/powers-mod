package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.NorthPass.course;
import static com.powers.realm.worldgen.NorthPass.radius;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A former relay tower. The reading hall occupies the old gun yard to the east. */
final class RedAcademy {
	private static final Block BASE=Blocks.DEEPSLATE_BRICKS;
	private static final Block STONE=Blocks.TUFF_BRICKS;
	private static final Block TRIM=Blocks.POLISHED_TUFF;
	private static final Block BEAM=Blocks.DARK_OAK_WOOD;
	private static final Block WOOD=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block FLOOR=Blocks.SPRUCE_PLANKS;
	private static final Block WINE=Blocks.RED_NETHER_BRICKS;
	private static final Block RED=Blocks.DYED_TERRACOTTA.red();
	private static final Block IVORY=Blocks.CALCITE;
	private static final Block GOLD=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final Block GRILLE=Blocks.COPPER_GRATE.waxed().exposed();

	// The stand-alone terrain tests use a vanilla block registry.
	private static final Block WARD=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","amethyst_ward")).orElse(Blocks.AMETHYST_BLOCK);

	private RedAcademy() {}

	static void verge(KingdomCanvas c,int x,int y,int z) {
		double vein=noise(x,z,5);
		boolean court=x>=38 && x<=87 && z>=-306 && z<=-298;
		if (court) {
			c.put(x,y,z,z==-298||z==-306?TRIM:vein<-.1?Blocks.STONE_BRICKS:Blocks.ANDESITE);
			c.put(x,y+1,z,Blocks.AIR);
			if (z==-298 && x%7==0) {
				c.put(x,y+1,z,Blocks.CHISELED_TUFF_BRICKS);
				c.put(x,y+2,z,Blocks.LANTERN);
			}
			return;
		}
		c.put(x,y,z,vein<-.24?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
		int seed=RealmLandscape.hash(x,z);
		c.put(x,y+1,z,vein>.1 && seed%4==0?Blocks.POPPY:seed%3==0?Blocks.FERN:Blocks.AIR);
	}

	static void build(KingdomLot p) {
		if (p.near(-15,-15,15,15)) {
			tower(p.c);
			for (int turn=0;turn<4;turn++) frontage(p.at(0,0,turn),turn);
			classrooms(p);
			relay(p);
			// Two clear blocks above the last riser before it emerges onto the roof.
			p.box(-3,33,0,-2,34,0,Blocks.AIR);
			p.box(-6,33,1,-2,35,4,Blocks.AIR);
			NorthPass.flights(p.at(-6,1,0),4,WOOD,Blocks.SPRUCE_STAIRS);
		}
		if (p.near(8,-11,34,12)) library(p);
		if (p.near(11,10,31,19)) range(p);
	}

	// The old gun yard is a practice range. Targets power the lamp on their own
	// backstop directly, with stone distance markers leading to the firing line.
	private static void range(KingdomLot p) {
		p.box(13,0,18,30,0,18,BASE);
		for (int x:new int[]{16,22,28}) {
			for (int z=12;z<=18;z+=2) p.put(x,0,z,z==18?GOLD:TRIM);
			p.box(x-1,0,10,x+1,0,11,TRIM);
			p.box(x-1,1,10,x+1,3,10,Blocks.HAY_BLOCK);
			for (int side:CrownLandmarks.SIDES) {
				p.box(x+side,1,11,x+side,3,11,BEAM);
				p.put(x+side,1,11,Blocks.CHISELED_TUFF_BRICKS);
				p.put(x+side,4,11,Blocks.DARK_OAK_SLAB);
			}
			p.put(x,1,11,WOOD);
			p.put(x,2,11,Blocks.TARGET);
			p.put(x,3,11,Blocks.REDSTONE_LAMP);
			p.put(x,4,11,WINE);
			p.put(x,4,10,WINE);
		}
		p.put(12,1,18,Blocks.FLETCHING_TABLE);
		p.put(11,1,18,Blocks.BARREL);
		p.put(11,2,18,Blocks.LANTERN);
	}

	private static void tower(KingdomCanvas c) {
		for (int x=Math.max(-11,c.minX);x<=Math.min(11,c.minX+15);x++)
			for (int z=Math.max(-11,c.minZ);z<=Math.min(11,c.minZ+15);z++) {
				int d=radius(x,z);
				if (d>11) continue;
				c.put(x,0,z,d>=9?TRIM:Blocks.POLISHED_ANDESITE);
				c.put(x,1,z,Blocks.AIR);
				if(d<=8) continue;
				// Damp plinth, patched brickwork and later limewashed classrooms.
				int weather=(int)Math.round(2.7*noise(x+z,x-z,5));
				for(int y=1;y<32;y++) {
					int r=y<=2?11:y<=23?10:9;
					if(d!=r) continue;
					int band=y+weather;
					Block b=band<=3?BASE:band<7?STONE:band<11?Blocks.MUD_BRICKS:
							band<17?Blocks.BRICKS:band<23?Blocks.DYED_TERRACOTTA.white():IVORY;
					if(d==9 && Math.min(Math.abs(x),Math.abs(z))>=4) b=RED;
					c.put(x,y,z,b);
				}
			}
		for(int y=8;y<=32;y+=8) {
			int r=y>=24?9:10;
			course(c,y-1,r-1,r+1,BEAM);
			course(c,y,0,r,FLOOR);
			course(c,y,r-1,r+1,TRIM);
		}
		course(c,30,9,11,BASE);
		course(c,31,10,12,STONE);
		course(c,32,10,13,TRIM);
		course(c,33,13,13,STONE);
		for (int s:CrownLandmarks.SIDES) for (int t:CrownLandmarks.SIDES) {
			c.box(s*8,1,t*8,s*8,15,t*8,TRIM);
			c.box(s*8,15,t*8,s*8,24,t*8,BEAM);
			c.box(s*7,24,t*7,s*7,30,t*7,BEAM);
			c.box(s*9,32,t*9,s*9,35,t*9,BASE);
			c.put(s*9,36,t*9,Blocks.LANTERN);
		}
		c.put(0,0,6,GOLD);
	}

	private static void frontage(KingdomLot p,int turn) {
		if (!p.near(-7,8,7,15)) return;
		for (int s:CrownLandmarks.SIDES) {
			// The corner piers carry the weight of the old armoured walk.
			int x=5*s;
			p.box(x-s,1,10,x+s,3,12,BASE);
			p.box(x,3,10,x,22,11,TRIM);
			p.box(x,4,12,x,7,12,STONE);
			p.box(x,8,11,x,22,11,BEAM);
			p.box(x,10,12,x,20,12,WINE);
			p.put(x,11,12,GOLD);
			p.put(x,19,12,GOLD);
			p.put(x,15,12,LIGHT);
			p.box(x,22,10,x,29,10,BEAM);
			for(int h=0;h<3;h++) p.box(x,27+h,10+h,x,30,10+h,BASE);
			p.put(x,28,11,GRILLE);
			p.box(x,31,12,x,35,13,BASE);
			p.put(x,35,13,GRILLE);
			p.put(x,36,13,Blocks.STONE_BRICK_SLAB);
		}
		for (int n=0;n<4;n++) {
			int y=n*8,z=n==3?9:10;
			if(turn==0 && n==0) {
				p.box(-2,1,9,2,6,12,Blocks.AIR);
				p.box(-3,0,10,3,0,15,TRIM);
				p.box(-3,1,10,3,1,15,Blocks.AIR);
				for(int s:CrownLandmarks.SIDES) {
					p.box(s*3,1,10,s*3,6,12,BASE);
					p.box(s*3,2,13,s*3,5,13,Blocks.CHISELED_TUFF_BRICKS);
					p.put(s*3,4,13,LIGHT);
					p.box(s*2,5,10,s*2,6,12,TRIM);
					p.box(s,6,10,s,6,12,TRIM);
					p.hanging(s*2,4,12);
				}
				p.box(-3,7,11,3,7,13,BEAM);
				p.box(-2,8,11,2,8,13,WINE);
				p.box(-1,9,11,1,9,12,RED);
				p.put(0,9,13,GOLD);
				continue;
			}
			if (turn==3 && n<2) continue;
			for(int i=-1;i<=1;i++) {
				int x=i*2, top=y+(i==0?6:5);
				p.box(x,y+2,z,x,top,z,i==0?Blocks.STAINED_GLASS.red():Blocks.STAINED_GLASS.white());
				p.put(x,y+3,z,Blocks.STAINED_GLASS.orange());
				p.put(x,top,z,Blocks.STAINED_GLASS.yellow());
				p.corbel(x,top+1,z+1,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			}
			p.box(-3,y+1,z+1,3,y+1,z+1,TRIM);
			for(int x:new int[]{-3,-1,1,3}) {
				p.box(x,y+2,z,x,y+5,z,BEAM);
				p.put(x,y+2,z+1,Blocks.CHISELED_TUFF_BRICKS);
			}
		}
		for(int x=-4;x<=4;x++) p.across(x,34,13,Blocks.IRON_BARS);
	}

	private static void classrooms(KingdomLot p) {
		for(int n=0;n<4;n++) {
			int y=n*8;
			p.box(-6,y+7,4,6,y+7,4,BEAM);
			p.box(-6,y+7,-4,6,y+7,-4,BEAM);
			for(int s:CrownLandmarks.SIDES) {
				p.box(s*5,y+1,5,s*5,y+6,5,WOOD);
				p.hanging(s*3,y+6,4);
				p.box(s*3,y+1,-7,s*3,y+3,-7,Blocks.BOOKSHELF);
				p.put(s*3,y+4,-7,Blocks.LANTERN);
				p.put(s*3,y+1,6,Blocks.SPRUCE_STAIRS);
			}
			p.box(-1,y+1,-7,1,y+1,-7,Blocks.SPRUCE_SLAB);
			p.workstation(0,y+1,-6,Blocks.LECTERN);
			p.box(5,y+1,-4,5,y+1,-2,n==3?GRILLE:FLOOR);
			p.workstation(5,y+2,-3,n==0?Blocks.CARTOGRAPHY_TABLE:n==1?Blocks.LOOM:n==2?Blocks.SMITHING_TABLE:Blocks.GRINDSTONE);
			p.put(5,y+2,-4,Blocks.LANTERN);
		}
		// Keep the three passages along the bottom clear for visitors.
		p.box(-1,0,-4,1,0,4,WINE);
		p.box(0,1,-2,0,1,4,Blocks.CARPET.red());
		p.box(-7,1,2,-7,4,4,Blocks.BOOKSHELF);
		p.put(4,1,3,Blocks.BARREL);
		// Benches face the lecturer, with a clear central aisle and sightline
		// through the three high windows.
		for (int side:CrownLandmarks.SIDES) {
			p.box(2*side,1,3,3*side,1,3,WOOD);
			for (int x=2;x<=3;x++) p.stair(x*side,1,4,Blocks.SPRUCE_STAIRS,Direction.SOUTH);
			p.workstation(3*side,2,3,side<0?Blocks.LECTERN:Blocks.CHISELED_BOOKSHELF);
			p.box(side*4,1,-7,side*4,4,-7,BEAM);
			p.box(side*2,1,-7,side*2,3,-7,Blocks.BOOKSHELF);
			p.box(side*2,4,-7,side*3,4,-7,WOOD);
			p.put(side*3,5,-7,Blocks.LANTERN);
			p.put(side*2,3,-6,GRILLE);
			p.box(side*2,1,-6,side*2,2,-6,Blocks.RED_NETHER_BRICKS);
			p.put(side,1,-5,Blocks.DARK_OAK_SLAB);
			p.put(side,1,6,Blocks.CARPET.red());
		}
		p.put(2,2,3,Blocks.CANDLE);
		p.box(-1,0,-6,1,0,-5,BEAM);
		p.put(2,9,4,Blocks.CRAFTING_TABLE);
		p.box(1,17,-1,3,17,1,Blocks.POLISHED_ANDESITE);
		p.put(2,18,0,Blocks.ENCHANTING_TABLE);
		p.box(0,17,-2,4,18,-2,Blocks.BOOKSHELF);
		p.box(4,17,-1,4,18,2,Blocks.BOOKSHELF);
		p.box(0,17,2,3,18,2,Blocks.BOOKSHELF);
		laboratory(p);
		// A working circuit bench in the upper lab. Each lever is mounted
		// directly on its own lamp so it needs no neighbour updates at generation.
		for(int x=0;x<=4;x+=2) {
			p.put(x,25,-2,BEAM);
			p.put(x,26,-2,Blocks.REDSTONE_LAMP);
			p.c.state(x,26,-1,Blocks.LEVER.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
			p.put(x,27,-2,GRILLE);
		}
	}

	// Right of the stair, the old telegraph becomes a live ward demonstration.
	// The six-block passive field ends before the west stair. Stepping off
	// the plate always lets the circuit go dark, even after a disconnect.
	private static void laboratory(KingdomLot p) {
		p.box(-1,24,-5,6,24,6,Blocks.SMOOTH_QUARTZ);
		p.box(-1,24,1,3,24,1,WINE);
		p.box(3,24,2,3,24,4,WINE);
		p.box(4,24,4,6,24,4,GOLD);
		p.put(5,24,4,WARD);
		p.put(5,25,4,Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE);
		p.box(6,25,3,6,28,5,Blocks.STAINED_GLASS.red());
		for (int z:new int[]{3,5}) {
			p.put(5,25,z,Blocks.REDSTONE_LAMP);
			p.box(5,26,z,5,28,z,Blocks.IRON_CHAIN);
			p.box(4,29,z,6,29,z,BASE);
			p.put(4,25,z,Blocks.CHISELED_TUFF_BRICKS);
			p.put(4,26,z,Blocks.STAINED_GLASS.red());
			p.put(4,27,z,Blocks.STAINED_GLASS.red());
			p.put(4,28,z,GRILLE);
		}
		p.box(4,29,4,6,29,4,TRIM);
		p.box(5,30,4,5,31,4,BEAM);
		p.put(5,29,4,LIGHT);
		// A short, insulated bank of repeaters behind the control levers.
		p.box(-1,25,-3,4,25,-3,WOOD);
		for (int x=0;x<=4;x+=2) {
			p.state(x,26,-3,Blocks.REPEATER.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
			p.put(x,26,-4,Blocks.REDSTONE_LAMP);
			p.put(x,25,-4,BASE);
		}
		for (int x:new int[]{1,3}) {
			p.put(x,25,-2,WOOD);
			p.put(x,26,-2,Blocks.SMOOTH_QUARTZ_SLAB);
			p.put(x,27,-2,BEAM);
		}
		p.put(-1,26,-3,Blocks.POTTED_RED_TULIP);
		p.box(0,28,-2,4,28,-2,Blocks.DARK_OAK_SLAB);
		for (int x:new int[]{0,4}) p.box(x,29,-2,x,31,-2,Blocks.IRON_CHAIN);
		p.put(2,28,-2,LIGHT);
		p.box(1,25,6,3,25,6,WOOD);
		p.put(1,26,6,Blocks.BREWING_STAND);
		p.put(2,26,6,Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
		p.put(3,26,6,Blocks.POTTED_RED_TULIP);
	}

	private static void relay(KingdomLot p) {
		// The former power feed is exposed inside its original iron cage.
		// The four supports return inwards above the gallery.
		course(p.c,32,3,6,BASE);
		course(p.c,33,0,4,STONE);
		course(p.c,34,0,3,BASE);
		course(p.c,35,0,2,GRILLE);
		for(int turn=0;turn<4;turn++) {
			var f=p.at(0,0,turn);
			for (int x=-4;x<=4;x++) {
				f.put(x,32,7,GRILLE);
				f.across(x,33,7,Blocks.IRON_BARS);
			}
			f.box(-1,32,8,1,32,12,BASE);
			f.box(0,32,8,0,32,12,GRILLE);
			f.box(0,33,5,0,38,5,BEAM);
			f.box(0,36,6,0,37,6,GOLD);
			for(int k=0;k<=3;k++) {
				f.box(0,38+k*2,5-k,0,39+k*2,5-k,BASE);
				f.put(0,39+k*2,6-k,GRILLE);
			}
			f.box(-1,35,2,1,42,2,Blocks.STAINED_GLASS.red());
			f.box(0,36,2,0,41,2,Blocks.IRON_BARS);
		}
		for (int y=35;y<=43;y++) {
			course(p.c,y,0,1,y%2==0?Blocks.REDSTONE_BLOCK:LIGHT);
			if (y==36||y==41) course(p.c,y,2,3,GOLD);
		}
		course(p.c,43,0,4,BASE);
		course(p.c,44,0,3,WINE);
		course(p.c,45,0,2,WINE);
		p.box(-1,46,-1,1,46,1,BASE);
		p.box(0,47,0,0,50,0,Blocks.IRON_CHAIN);
		p.put(0,51,0,Blocks.LIGHTNING_ROD.waxed().unaffected());
	}

	private static void library(KingdomLot p) {
		p.box(10,0,-7,31,0,7,FLOOR);
		p.box(10,1,-7,31,1,7,Blocks.AIR);
		p.box(10,8,-7,31,8,7,FLOOR);
		// The two storeys share the full height of the east window.
		p.box(16,8,-3,28,8,3,Blocks.AIR);
		p.box(16,8,-4,28,8,-4,BEAM);
		p.box(16,8,4,28,8,4,BEAM);
		for (int s:CrownLandmarks.SIDES) {
			int z=7*s;
			p.box(10,1,z,31,3,z,STONE);
			p.box(10,4,z,31,7,z,Blocks.BRICKS);
			p.box(10,8,z,31,14,z,IVORY);
			p.box(10,7,z,31,8,z,BEAM);
			p.box(10,14,z,31,14,z+s,BEAM);
			for(int a=0;a<4;a++) {
				int x=13+6*a;
				p.box(x,1,z,x,14,z+s,BEAM);
				p.box(x-1,1,z+s,x+1,2,z+2*s,BASE);
				p.box(x,2,z+2*s,x,5,z+2*s,TRIM);
				p.box(x,12,z+2*s,x,14,z+2*s,WOOD);
				p.put(x,11,z+2*s,GOLD);
				p.put(x,6,z+2*s,Blocks.CHISELED_TUFF_BRICKS);
				p.put(x,7,z+2*s,Blocks.LANTERN);
				p.box(x,1,s*6,x,7,s*6,Blocks.BOOKSHELF);
				p.box(x,9,s*6,x,13,s*6,Blocks.BOOKSHELF);
				p.box(x,14,-6,x,14,6,WOOD);
				p.box(x,15,0,x,19,0,BEAM);
				for(int n=0;n<5;n++) p.put(x,15+n,s*(5-n),WOOD);
				if(a==3) continue;
				for (int n=0;n<2;n++) {
					int y=n*8;
					p.box(x+2,y+2,z,x+4,y+5,z,Blocks.STAINED_GLASS.white());
					p.box(x+3,y+2,z,x+3,y+5,z,Blocks.STAINED_GLASS.red());
					p.box(x+2,y+1,z+s,x+4,y+1,z+s,TRIM);
					p.put(x+3,y+5,z,Blocks.STAINED_GLASS.yellow());
					p.box(x+2,y+6,z+s,x+4,y+6,z+s,WINE);
					p.box(x+1,y+2,z+s,x+1,y+5,z+s,RED);
					p.box(x+5,y+2,z+s,x+5,y+5,z+s,RED);
				}
				p.box(x+1,1,s*6,x+1,5,s*6,Blocks.BOOKSHELF);
				p.box(x+5,1,s*6,x+5,5,s*6,Blocks.BOOKSHELF);
				p.box(x+2,1,s*6,x+4,1,s*6,WOOD);
				p.put(x+3,2,s*6,a==1?Blocks.POTTED_POPPY:Blocks.LANTERN);
				p.box(x+2,9,s*6,x+4,9,s*6,Blocks.DARK_OAK_SLAB);
			}
			for(int x=16;x<=28;x++) p.across(x,9,s*4,Blocks.IRON_BARS);
			p.box(16,1,3*s,25,1,3*s,WOOD);
			for(int x=17;x<=25;x+=3) {
				p.stair(x,1,4*s,Blocks.DARK_OAK_STAIRS,s>0?Direction.SOUTH:Direction.NORTH);
				if(x==17||x==23) p.put(x,2,3*s,Blocks.LANTERN);
				else p.workstation(x,2,3*s,Blocks.LECTERN);
			}
			// Railings return along the ends of the opening.
			for(int n=-4;n<=4;n++) p.at(s<0?15:29,n,1).across(0,9,0,Blocks.IRON_BARS);
		}
		for (int x=19;x<=25;x+=6) {
			p.box(x,8,0,x,13,0,Blocks.IRON_CHAIN);
			p.box(x-2,7,0,x+2,7,0,BEAM);
			p.put(x,7,0,GOLD);
			for(int s:CrownLandmarks.SIDES) p.hanging(x+s*2,6,0);
		}
		for(int z=-7;z<=7;z++) {
			int a=Math.abs(z),top=21-a;
			p.box(31,1,z,31,top,z,IVORY);
			p.box(31,1,z,31,3,z,STONE);
			if(a<=4) {
				p.box(31,4,z,31,16-a,z,a%2==0?Blocks.STAINED_GLASS.red():Blocks.STAINED_GLASS.yellow());
				p.box(32,3,z,32,3,z,TRIM);
				if(a%2==1) p.box(32,4,z,32,14-a,z,BEAM);
				p.put(32,17-a,z,BASE);
			} else p.box(32,3,z,32,15,z,a==5?BEAM:RED);
		}
		p.workstation(29,1,0,Blocks.LECTERN);
		p.box(30,1,-4,30,2,4,Blocks.BOOKSHELF);
		for(int z=-9;z<=9;z++) {
			int a=Math.abs(z),h=22-a;
			for(int x=9;x<=33;x++) {
				Block roof=x==33 || x==9?Blocks.DEEPSLATE_TILE_STAIRS:
						a>=7?Blocks.NETHER_BRICK_STAIRS:Blocks.RED_NETHER_BRICK_STAIRS;
				if(a==0) p.put(x,h,z,BASE);
				else p.stair(x,h,z,roof,z<0?Direction.SOUTH:Direction.NORTH);
				p.put(x,h-1,z,x==33?BEAM:WINE);
			}
		}
		for (int x:new int[]{16,28}) for (int s:CrownLandmarks.SIDES) {
			p.box(x-1,15,s*7,x+1,17,s*7,WOOD);
			p.box(x,15,s*7,x,16,s*7,Blocks.STAINED_GLASS.yellow());
			p.put(x,17,s*7,LIGHT);
			for(int dx=-2;dx<=2;dx++) {
				int h=19-Math.abs(dx);
				p.box(x+dx,h,s*8,x+dx,h,s*3,BASE);
				p.put(x+dx,h-1,s*8,BEAM);
			}
		}
		p.box(21,16,-6,22,23,-5,Blocks.BRICKS);
		p.box(20,23,-7,23,23,-4,BASE);
		p.put(21,24,-6,Blocks.CAMPFIRE);
		for(int y:new int[]{0,8}) {
			p.box(8,y,-2,13,y,2,FLOOR);
			p.box(8,y+1,-2,13,y+5,2,Blocks.AIR);
			p.box(8,y+5,-1,13,y+5,1,BEAM);
			for(int s:CrownLandmarks.SIDES) {
				p.box(10,y+1,s*3,11,y+5,s*3,BEAM);
				p.put(11,y+4,s*3,LIGHT);
			}
		}
	}
}
