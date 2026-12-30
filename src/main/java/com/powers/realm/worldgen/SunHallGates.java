package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.SunHall.ASH;
import static com.powers.realm.worldgen.SunHall.BOSS;
import static com.powers.realm.worldgen.SunHall.BOTH;
import static com.powers.realm.worldgen.SunHall.BRASS;
import static com.powers.realm.worldgen.SunHall.DARK;
import static com.powers.realm.worldgen.SunHall.EDGE;
import static com.powers.realm.worldgen.SunHall.FLUTE;
import static com.powers.realm.worldgen.SunHall.GOLD;
import static com.powers.realm.worldgen.SunHall.LIGHT;
import static com.powers.realm.worldgen.SunHall.SEAL;
import static com.powers.realm.worldgen.SunHall.SILL;
import static com.powers.realm.worldgen.SunHall.SILVER;
import static com.powers.realm.worldgen.SunHall.STEP;
import static com.powers.realm.worldgen.SunHall.WHITE;

/** City coordinates. Stay above the old cistern until the public stair
 * clears its north wall. The clerks' stair hugs the west side of the vault. */
final class SunHallGates {
	private SunHallGates() {}

	static void paint(KingdomCanvas city) {
		var p=new KingdomLot(city,0,0,0);
		if (city.near(7,-101,17,-54)) procession(p.at(12,0,0));
		if (city.near(-76,-116,-48,-31)) clerks(p);
	}

	private static void procession(KingdomLot p) {
		// The east lancet doubles as a passage under the old sill.
		p.box(-2,1,-76,2,5,-55,Blocks.AIR);
		p.box(-1,6,-60,1,6,-56,Blocks.AIR);
		for (int i=-2;i<=2;i++)
			p.box(i,0,-76,i,0,-55,i==0 ? Blocks.CUT_SANDSTONE : Blocks.POLISHED_DIORITE);
		for (int z:new int[]{-56,-60,-70,-77}) {
			for (int s:BOTH) {
				p.box(3*s,1,z,3*s,5,z,FLUTE);
				p.box(3*s,1,z,3*s,2,z,ASH);
				p.put(3*s,5,z,BOSS);
				p.corbel(2*s,5,z,STEP,s<0 ? Direction.WEST : Direction.EAST);
				p.put(2*s,6,z,WHITE);
				p.corbel(s,6,z,STEP,s<0 ? Direction.WEST : Direction.EAST);
			}
			p.box(-3,7,z,3,7,z,WHITE);
			p.put(0,7,z,LIGHT);
			p.put(0,7,z+1,GOLD);
			p.put(0,0,z,BOSS);
		}
		p.box(-3,7,-77,3,7,-70,SILL);
		for (int i=-4;i<=4;i++) {
			int y=8+(4-Math.abs(i))/2;
			p.box(i,8,-78,i,y,-69,Blocks.SMOOTH_SANDSTONE);
			p.box(i,y+1,-78,i,y+1,-69,i==0 ? BRASS : Blocks.SANDSTONE_SLAB);
		}
		p.box(0,5,-74,0,6,-74,Blocks.IRON_CHAIN);
		p.hanging(0,4,-74);
		for (int s:BOTH) {
			p.box(s*3,0,-76,s*3,1,-71,ASH);
			p.box(s*3,2,-76,s*3,2,-71,WHITE);
			p.box(s*4,0,-76,s*4,1,-71,Blocks.OAK_LEAVES);
			p.put(s*4,2,-73,Blocks.FLOWERING_AZALEA_LEAVES);
		}
		for (int i=0;i<24;i++) {
			int z=-77-i,h=-Math.min(i,20);
			if (z< -81) p.box(-4,h-1,z,4,h-1,z,SILL);
			for (int x=-2;x<=2;x++) {
				if (i<20) p.stair(x,h,z,x==0 ? Blocks.SANDSTONE_STAIRS : Math.abs(x)==1 ?
						Blocks.POLISHED_DIORITE_STAIRS : STEP,Direction.SOUTH);
				else p.put(x,h,z,x==0 ? BOSS : WHITE);
			}
			int roof=h+7;
			p.box(-2,h+1,z,2,roof-1,z,Blocks.AIR);
			p.box(-3,roof,z,3,roof,z,DARK);
			p.put(0,roof,z,i%4==2 ? LIGHT : BOSS);
			if (i>0 && i<=7) {
				p.box(-3,roof+1,z,3,roof+1,z,Blocks.SMOOTH_SANDSTONE);
				for (int x=-3;x<=3;x++)
					p.stair(x,roof+2,z,x==0 ? Blocks.POLISHED_BLACKSTONE_STAIRS : Blocks.SANDSTONE_STAIRS,Direction.SOUTH);
			}
			for (int s:BOTH) {
				p.box(3*s,h,z,3*s,roof-1,z,i%5==0 ? FLUTE : ASH);
				p.put(3*s,h+1,z,SILL);
				p.put(3*s,h+4,z,i%5==2 ? LIGHT : i%5==0 ? GOLD : BRASS);
				if (i%5==0) p.corbel(2*s,h+6,z,STEP,s<0 ? Direction.WEST : Direction.EAST);
			}
		}
	}

	private static void clerks(KingdomLot p) {
		// Reach the west reading aisle without disturbing the librarian's
		// bench at X -70. All of the door trim fits below the old chandelier.
		if (p.c.near(-75,-40,-54,-31)) {
			var threshold=p.at(-57,-35,3);
			for (int s:BOTH) {
				threshold.box(2*s,1,0,2*s,4,0,Blocks.BOOKSHELF);
				threshold.put(s*2,5,0,SEAL);
				threshold.put(s*2,1,1,Blocks.STRIPPED_SPRUCE_WOOD);
				threshold.put(s*2,2,1,Blocks.LANTERN);
			}
			threshold.box(-1,5,0,1,5,0,BRASS);
			threshold.put(0,5,0,LIGHT);
			for (int i=0;i<11;i++) {
				int x=-58-i;
				p.box(x,-i-1,-37,x,-i-1,-33,SILL);
				p.box(x,-i+1,-36,x,-i+4,-34,Blocks.AIR);
				for (int z=-36;z<=-34;z++) p.stair(x,-i,z,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
				if (i>=6) p.box(x,-i+5,-36,x,-i+5,-34,i==8 ? LIGHT : DARK);
				for (int s:BOTH) {
					int z=-35+s*2;
					p.box(x,-i,z,x,Math.min(1,-i+5),z,ASH);
					p.put(x,Math.min(1,-i+5),z,i==4 ? LIGHT : WHITE);
				}
			}
		}
		// Three flights with long, lit landings. The second landing was
		// widened for a record store and a small desk for inspecting writs.
		if (p.c.near(-76,-116,-67,-31)) {
			for (int n=32;n<=116;n++) {
				int h=-11;
				boolean tread=false;
				for (int start=40;start<=84;start+=22) {
					if (n>=start && n<start+13) tread=true;
					h-=Math.clamp(n-start,0,13);
				}
				passage(p,-71,h,-n,tread,n%7==0);
			}
			p.box(-72,-10,-36,-69,-7,-34,Blocks.AIR);
			p.box(-73,-11,-36,-69,-11,-34,SILVER);
			p.box(-73,-10,-32,-69,-6,-32,ASH);
			p.box(-75,-38,-82,-73,-37,-77,DARK);
			for (int n:new int[]{77,82}) p.box(-75,-36,-n,-74,-32,-n,BEAM);
			p.box(-75,-36,-82,-75,-32,-77,Blocks.BOOKSHELF);
			p.box(-74,-36,-81,-73,-32,-78,Blocks.AIR);
			p.box(-75,-31,-82,-73,-31,-77,BEAM);
			p.at(-74,-80,3).workstation(0,-36,0,Blocks.LECTERN);
			p.put(-74,-36,-79,BEAM);
			p.put(-74,-35,-79,Blocks.LANTERN);
			p.box(-74,-49,-116,-68,-43,-116,ASH);
		}
		if (p.c.near(-72,-116,-49,-110)) {
			var east=p.at(0,-113,3);
			for (int x=-71;x<=-49;x++) passage(east,0,-50,x,false,x%5==0);
			p.box(-72,-49,-114,-69,-46,-112,Blocks.AIR);
			p.box(-72,-49,-111,-70,-46,-110,Blocks.AIR);
		}
	}

	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;

	private static void passage(KingdomLot p,int x,int y,int z,boolean stair,boolean lit) {
		p.box(x-2,y-1,z,x+2,y-1,z,ASH);
		p.box(x-2,y,z,x+2,y+5,z,SILL);
		p.box(x-1,y+1,z,x+1,y+4,z,Blocks.AIR);
		for (int i=-1;i<=1;i++) {
			if (stair) p.stair(x+i,y,z,i==0 ? Blocks.SANDSTONE_STAIRS : STEP,Direction.SOUTH);
			else p.put(x+i,y,z,i==0 ? Blocks.CUT_SANDSTONE : SILVER);
		}
		if (lit) {
			p.put(x,y+5,z,LIGHT);
			for (int s:BOTH) p.put(x+s*2,y+2,z,BOSS);
		}
	}
}
