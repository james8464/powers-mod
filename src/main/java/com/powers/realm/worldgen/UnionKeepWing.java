package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static com.powers.realm.worldgen.UnionKeep.BEAM;
import static com.powers.realm.worldgen.UnionKeep.CAP;
import static com.powers.realm.worldgen.UnionKeep.COLOURS;
import static com.powers.realm.worldgen.UnionKeep.GLASS;
import static com.powers.realm.worldgen.UnionKeep.GOLD;
import static com.powers.realm.worldgen.UnionKeep.GREY;
import static com.powers.realm.worldgen.UnionKeep.HEWN;
import static com.powers.realm.worldgen.UnionKeep.JADE;
import static com.powers.realm.worldgen.UnionKeep.KNEE;
import static com.powers.realm.worldgen.UnionKeep.LAMP;
import static com.powers.realm.worldgen.UnionKeep.PEARL;
import static com.powers.realm.worldgen.UnionKeep.RIB;
import static com.powers.realm.worldgen.UnionKeep.SIDES;
import static com.powers.realm.worldgen.UnionKeep.STONE;
import static com.powers.realm.worldgen.UnionKeep.STUD;
import static com.powers.realm.worldgen.UnionKeep.WASH;
import static com.powers.realm.worldgen.UnionKeep.WHITE;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** Paired open-well flights. The two north landings enter the oak chambers,
 * while the south half-landing overlooks the nave. */
final class UnionKeepWing {
	private UnionKeepWing() {}

	static void paint(KingdomLot p,int s) {
		if (p.near(20*s,-89,38*s,-42)) {
			p.box(21*s,0,-87,38*s,0,-42,STONE);
			p.box(22*s,0,-86,37*s,0,-43,PEARL);
			p.box(21*s,1,-42,38*s,51,-42,PEARL);
			p.box(21*s,1,-87,38*s,51,-87,PEARL);
			p.box(38*s,1,-86,38*s,51,-43,PEARL);
			p.box(20*s,51,-86,37*s,51,-64,BEAM);
			p.box(21*s,52,-87,38*s,52,-42,PEARL);
			if (p.near(20*s,-65,37*s,-42)) stairs(p,s);
			if (p.near(21*s,-87,37*s,-64)) rooms(p,s);
		}
		if (p.near(20*s,-42,38*s,-36)) front(p.at(29*s,-42,0),s);
		if (p.near(38*s,-87,42*s,-42)) {
			var face=p.at(38*s,0,s<0?1:3);
			for (int z:new int[]{-48,-59,-70,-81}) window(face.at(-s*z,0,0));
		}
		if (p.near(21*s,-92,38*s,-87)) {
			window(p.at(26*s,-87,2));
			window(p.at(34*s,-87,2));
		}
		if (p.near(20*s,-90,40*s,-63)) roof(p,s);
		if (p.near(25*s,-63,38*s,-42)) parapet(p,s);
	}

	private static void stairs(KingdomLot p,int s) {
		for (int h:new int[]{13,26,39}) {
			int lo=h==26?-46:-63;
			p.box(21*s,h,lo,37*s,h,lo+3,Blocks.OAK_PLANKS);
			for (int x:new int[]{21,28,36}) p.box(x*s,h,lo,x*s,h,lo+3,HEWN);
			int edge=h==26?-46:-60;
			for (int x=21;x<=37;x++) if (Math.abs(x-24)>1 && Math.abs(x-32)>1) {
				p.put(x*s,h+1,edge,x%4==0?CAP:BEAM);
				if (x==28) p.put(x*s,h+2,edge,Blocks.LANTERN);
			}
		}
		for (int splay:new int[]{22,26,30,34}) for (int z:new int[]{-47,-53,-59}) {
			p.box(splay*s,1,z,splay*s,51,z,BEAM);
			for (int h:new int[]{3,12,25,38,49}) p.put(splay*s,h,z,STUD);
		}
		for (int h=0;h<52;h+=13) {
			boolean north=h%26==0;
			int x=north?24:32;
			for (int i=1;i<=13;i++) {
				int z=north?-46-i:-60+i,y=h+i;
				for (int a=x-1;a<=x+1;a++) {
					p.corbel(a*s,y-1,z,Blocks.DARK_OAK_STAIRS,north?SOUTH:NORTH);
					p.stair(a*s,y,z,Blocks.OAK_STAIRS,north?NORTH:SOUTH);
				}
				for (int rail:new int[]{x-2,x+2}) {
					p.put(rail*s,y,z,HEWN);
					if (i==1 || i==7 || i==13) {
						p.put(rail*s,y+1,z,CAP);
						if (i==7) p.put(rail*s,y+2,z,Blocks.LANTERN);
					} else p.at(rail*s,z,1).across(0,1+y,0,Blocks.DARK_OAK_FENCE);
				}
			}
		}
		// The last four treads emerge through the paving. Leave three clear
		// blocks overhead at the top of the covered run.
		p.box(31*s,52,-50,33*s,52,-48,Blocks.AIR);
		p.box(30*s,53,-51,34*s,53,-51,STONE);
		for (int x:new int[]{30,34}) {
			p.box(s*x,53,-50,s*x,53,-47,STONE);
			p.put(s*x,54,-51,Blocks.LANTERN);
		}
		for (int h:new int[]{14,40}) {
			p.box(s*21,h-1,-64,s*37,h-1,-64,HEWN);
			for (int x=21;x<=37;x++) {
				p.box(s*x,h,-64,s*x,h+10,-64,(x-22)%4==0?BEAM:Blocks.OAK_PLANKS);
				for (int y=2;y<=10;y+=4) p.put(s*x,h+y,-64,HEWN);
			}
			p.box(27*s,h+3,-64,28*s,h+5,-64,GLASS[s<0?2:4]);
			for (int x:new int[]{26,29}) {
				p.box(x*s,h,-64,x*s,h+5,-64,BEAM);
				p.put(x*s,h+2,-63,CAP);
				p.put(x*s,h+3,-63,Blocks.LANTERN);
			}
			int left=s<0?-28:27;
			WardenHouse.door(p.c,left,h,-64,Blocks.DARK_OAK_DOOR,SOUTH,DoorHingeSide.LEFT);
			WardenHouse.door(p.c,left+1,h,-64,Blocks.DARK_OAK_DOOR,SOUTH,DoorHingeSide.RIGHT);
		}
		p.box(21*s,1,-64,37*s,12,-64,PEARL);
		p.box(21*s,25,-64,37*s,38,-64,PEARL);
		p.box(24*s,27,-64,33*s,35,-64,Blocks.STAINED_GLASS.lightGray());
		for (int x:new int[]{24,27,30,33}) p.box(x*s,27,-64,x*s,35,-64,BEAM);
		p.box(21*s,51,-63,37*s,51,-52,STONE);
		p.box(21*s,51,-50,29*s,51,-43,STONE);
		p.box(35*s,51,-50,37*s,51,-43,STONE);
		p.box(21*s,51,-46,37*s,51,-43,STONE);
		for (int z:new int[]{-49,-57}) {
			p.box(28*s,6,z,28*s,51,z,Blocks.IRON_CHAIN);
			for (int h:new int[]{6,19,32,45}) {
				p.put(28*s,h,z,LAMP);
				p.put(28*s,h+1,z,STUD);
			}
		}
	}

	private static void rooms(KingdomLot p,int s) {
		for (int y:new int[]{13,39,50}) {
			p.box(21*s,y,-86,37*s,y,-65,Blocks.OAK_PLANKS);
			for (int z=-66;z>=-86;z-=5) {
				p.box(21*s,y-1,z,37*s,y-1,z,HEWN);
				for (int x:new int[]{22,28,35}) {
					p.box(x*s,y-1,-86,x*s,y-1,-65,BEAM);
					p.put(x*s,y-1,z,LAMP);
				}
			}
		}
		// A row of seven desks, and a stonecutters' bench below the archive.
		for (int i=0;i<7;i++) {
			int z=-68-2*i;
			p.box(34*s,1,z,36*s,1,z,HEWN);
			p.put(35*s,2,z,COLOURS[s<0?i:6-i]);
			p.stair(32*s,1,z,Blocks.SPRUCE_STAIRS,s<0?EAST:WEST);
		}
		p.box(23*s,1,-84,30*s,1,-84,BEAM);
		p.put(24*s,1,-84,s<0?Blocks.STONECUTTER:Blocks.CARTOGRAPHY_TABLE);
		p.put(26*s,1,-84,Blocks.CRAFTING_TABLE);
		p.put(29*s,2,-84,Blocks.LANTERN);
		p.box(21*s,1,-72,21*s,5,-67,Blocks.BOOKSHELF);
		for (int x:new int[]{22,36}) {
			p.box(x*s,14,-85,x*s,37,-85,BEAM);
			p.box(x*s,14,-66,x*s,37,-66,BEAM);
			for (int z:new int[]{-81,-75,-69}) {
				p.box(x*s,14,z-1,x*s,19,z+1,s<0?Blocks.BOOKSHELF:Blocks.STRIPPED_OAK_WOOD);
				p.box(x*s,20,z-1,x*s,20,z+1,HEWN);
				p.put(x*s,21,z,Blocks.LANTERN);
			}
		}
		// A faceted canopy over the reading table. The sleeves of the four
		// chains are visible in the clerestory from the half-landing.
		p.box(27*s,14,-81,31*s,14,-73,HEWN);
		p.box(28*s,14,-80,30*s,14,-74,Blocks.OAK_PLANKS);
		for (int x:new int[]{27,31}) for (int z:new int[]{-80,-74}) {
			p.box(x*s,23,z,x*s,38,z,Blocks.IRON_CHAIN);
			p.put(x*s,26,z,GOLD);
			p.put(x*s,15,z,Blocks.LANTERN);
			p.put(x*s,23,z,LAMP);
			p.hanging(x*s,22,z);
		}
		for (int x:new int[]{27,31}) p.box(x*s,24,-80,x*s,24,-74,BEAM);
		for (int z:new int[]{-80,-74}) p.box(27*s,24,z,31*s,24,z,BEAM);
		for (int z=-80;z<=-74;z+=2) {
			p.stair(25*s,14,z,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.stair(33*s,14,z,Blocks.DARK_OAK_STAIRS,s<0?WEST:EAST);
		}
		p.workstation(29*s,15,-79,Blocks.LECTERN);
		p.put(28*s,15,-75,s<0?Blocks.POTTED_FERN:Blocks.POTTED_POPPY);
		p.box(22*s,40,-80,22*s,43,-72,Blocks.BOOKSHELF);
		p.box(27*s,40,-84,31*s,40,-84,HEWN);
		p.put(29*s,41,-84,s<0?Blocks.POTTED_OAK_SAPLING:Blocks.POTTED_DANDELION);
		p.put(31*s,41,-84,Blocks.LANTERN);
		for (int z:new int[]{-81,-76,-71}) {
			p.box(34*s,40,z,36*s,40,z,BEAM);
			p.put(36*s,41,z,Blocks.LANTERN);
			p.stair(34*s,40,z+1,Blocks.SPRUCE_STAIRS,SOUTH);
			p.put(35*s,40,z,s<0?Blocks.LOOM:Blocks.FLETCHING_TABLE);
		}
	}

	private static void window(KingdomLot f) {
		for (int x:new int[]{-4,4}) {
			f.box(x,1,1,x,48,2,RIB);
			f.box(x,1,1,x,5,3,GREY);
			f.stair(x,6,3,KNEE,NORTH);
			for (int h:new int[]{7,13,26,39,48}) f.put(x,h,2,CAP);
			f.corbel(x,47,3,KNEE,NORTH);
		}
		for (int h:new int[]{0,13,26,39}) {
			f.box(-3,h+2,1,3,h+2,1,STONE);
			f.box(-4,h+12,1,4,h+12,1,WHITE);
			for (int x=-2;x<=2;x++) {
				int top=h+10-Math.abs(x);
				f.box(x,h+3,0,x,top,0,x==0?RIB:Blocks.STAINED_GLASS.lightBlue());
				f.put(x,top+1,1,WHITE);
				if (x!=0) f.corbel(x,top,1,KNEE,x<0?WEST:EAST);
			}
			f.put(0,h+2,2,STUD);
		}
	}

	private static void front(KingdomLot f,int s) {
		window(f);
		for (int x:SIDES) {
			f.box(7*x,1,1,7*x,44,3,PEARL);
			f.box(7*x,2,4,7*x,35,4,RIB);
			f.box(7*x,1,3,7*x,4,5,STONE);
			f.stair(7*x,5,5,KNEE,NORTH);
			f.box(7*x,36,4,7*x,42,4,HEWN);
			f.put(7*x,43,4,LAMP);
			f.stair(7*x,44,4,KNEE,NORTH);
			f.corbel(7*x,45,2,KNEE,NORTH);
			f.put(7*x,46,2,CAP);
			f.stair(7*x,47,2,KNEE,NORTH);
		}
		for (int x:new int[]{-6,6}) {
			f.box(x,8,1,x,22,1,GLASS[s<0?4:1]);
			f.box(x,8,0,x,22,0,WHITE);
			f.put(x,14,0,LAMP);
			f.put(x,24,1,STUD);
			f.put(x,23,1,CAP);
		}
	}

	private static void parapet(KingdomLot p,int s) {
		for (int z=-63;z<=-42;z++) {
			p.put(38*s,53,z,STONE);
			if ((z+42)%5==0) p.put(38*s,54,z,Blocks.LANTERN);
		}
		p.box(25*s,53,-42,38*s,53,-42,STONE);
	}

	private static void roof(KingdomLot p,int s) {
		for (int x=20;x<=39;x++) for (int z=-88;z<=-64;z++) {
			int d=Math.min(Math.min(x-20,39-x),Math.min(-64-z,z+88));
			int y=53+d;
			boolean edge=d==x-20 || d==39-x;
			Block b=d==0||d==4?GOLD:d<4?JADE:WASH;
			p.put(x*s,y,z,edge && (z==-74 || z==-79)?GREY:b);
			if (d>0) p.put(x*s,y-1,z,STONE);
			if (d==0) p.put(x*s,52,z,BEAM);
		}
		p.box(29*s,63,-79,30*s,63,-74,WHITE);
		for (int z:new int[]{-79,-74}) {
			p.put(29*s,64,z,LAMP);
			p.put(30*s,64,z,CAP);
		}
	}
}
