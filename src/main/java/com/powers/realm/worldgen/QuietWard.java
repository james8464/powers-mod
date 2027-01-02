package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** A closed theatre. The pulse travels under the floor and up the recording wall. */
final class QuietWard {
	private static final Block SHELL=Blocks.DEEPSLATE_TILES, STEEL=Blocks.POLISHED_ANDESITE;
	private static final Block RIM=Blocks.POLISHED_BLACKSTONE, WHITE=Blocks.SMOOTH_QUARTZ;
	private static final Block SEAL=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GRATE=Blocks.COPPER_GRATE.waxed().exposed();
	private static final Block PIPE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIGHT=Blocks.SEA_LANTERN, HOT=Blocks.OCHRE_FROGLIGHT;
	private static final Block RED=Blocks.STAINED_GLASS.red(), CLEAR=Blocks.GLASS;
	private static final int[] SIDES={-1,1};

	private QuietWard() {}

	static void paint(KingdomCanvas c) {
		if(!c.near(43,-65,81,-24)) return;
		var p=new KingdomLot(c,64,-44,0);
		// Clip the curved shoulders before emitting the shell, including the vault above the tank.
		for(int x=Math.max(-20,c.minX-64);x<=Math.min(17,c.minX-49);x++)
			for(int z=Math.max(-20,c.minZ+44);z<=Math.min(20,c.minZ+59);z++) {
				int edge=Math.max(Math.max(Math.abs(x+2)+2,Math.abs(z)),Math.abs(x+2)+Math.abs(z)-12);
				if(edge>20) continue;
				if(edge==20) {
					p.box(x,-16,z,x,1,z,SHELL);
					p.box(x,-12,z,x,-10,z,STEEL);
					p.box(x,-6,z,x,-2,z,Blocks.QUARTZ_BRICKS);
					p.put(x,-5,z,Blocks.CONCRETE.orange());
					p.put(x,-4,z,HOT);
					continue;
				}
				int r=(int)Math.round(Math.hypot(x,z));
				int roof=2-Math.max(0,(r-6)/3);
				p.box(x,roof,z,x,2,z,SHELL);
				p.box(x,-15,z,x,roof-1,z,Blocks.AIR);
				p.put(x,-16,z,r<=5?CLEAR:r==6?SEAL:r==7||r==11?RIM:r<=10?WHITE:STEEL);
				if(r<=5) {
					p.box(x,-21,z,x,-17,z,Blocks.AIR);
					p.put(x,-22,z,r==4?HOT:SHELL);
				}
				if(r==6) p.box(x,-22,z,x,-17,z,RIM);
				if(r==7||r==11) p.put(x,roof,z,r==7?LIGHT:PIPE);
			}
		for(int s:SIDES) gallery(p,s);
		recordingWall(p);
		entrance(p);
		if(p.near(-8,-8,8,8)) vessel(p);
	}

	private static void entrance(KingdomLot p) {
		p.box(-21,-16,-3,-18,-10,3,RIM);
		p.box(-21,-15,-1,-18,-12,1,Blocks.AIR);
		p.box(-21,-16,-1,-8,-16,1,WHITE);
		p.box(-21,-11,-1,-18,-11,1,LIGHT);
		for(int s:SIDES) {
			p.box(-19,-15,s*2,-19,-11,s*2,SEAL);
			p.box(-18,-15,s*2,-18,-12,s*2,Blocks.QUARTZ_PILLAR);
			p.box(-18,-16,s*2,-7,-16,s*2,GRATE);
			p.box(-18,-17,s*2,-7,-17,s*2,RED);
			p.box(-18,-18,s*2,-7,-18,s*2,HOT);
			for(int x=-17;x<=-9;x+=4) {
				p.box(x,-15,s*6,x,-12,s*6,PIPE);
				for(int j=0;j<3;j++) {
					p.put(x,-11+j,s*(6-j),PIPE);
					p.corbel(x,-11+j,s*(5-j),Blocks.POLISHED_BLACKSTONE_STAIRS,s<0?Direction.NORTH:Direction.SOUTH);
				}
				p.box(x,-9,0,x,-9,s*3,SEAL);
				p.put(x,-10,s*2,LIGHT);
				p.put(x,-11,s*2,Blocks.IRON_TRAPDOOR);
			}
			p.put(-6,-15,s,SEAL);
			p.stair(-6,-15,s*2,Blocks.POLISHED_BLACKSTONE_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
		}
		p.put(-6,-15,0,Blocks.LODESTONE);
	}

	private static void gallery(KingdomLot p,int s) {
		if(!p.near(-18,Math.min(9*s,20*s),14,Math.max(9*s,20*s))) return;
		p.box(-6,-9,10*s,12,-9,16*s,WHITE);
		p.box(-6,-9,10*s,12,-9,10*s,SEAL);
		p.box(-6,-9,15*s,12,-9,15*s,GRATE);
		for(int x=-6;x<=8;x++) p.across(x,-8,10*s,Blocks.STAINED_GLASS_PANE.lightGray());
		for(int j=0;j<7;j++) {
			int x=j-13, y=j-15;
			p.box(x,-16,11*s,x,y-1,15*s,SHELL);
			for(int v=12;v<=14;v++) p.stair(x,y,s*v,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.EAST);
			for(int v=11;v<=15;v+=4) {
				p.put(x,y,s*v,j%3==0?LIGHT:STEEL);
				p.put(x,y+1,s*v,Blocks.POLISHED_BLACKSTONE_SLAB);
			}
		}
		for(int x=-5;x<=10;x+=5) {
			p.box(x,-15,16*s,x,-10,16*s,Blocks.QUARTZ_PILLAR);
			for(int j=1;j<=4;j++) {
				p.put(x,-14+j,(16-j)*s,STEEL);
				p.corbel(x,-14+j,(15-j)*s,Blocks.POLISHED_ANDESITE_STAIRS,s<0?Direction.NORTH:Direction.SOUTH);
			}
			p.box(x,-10,10*s,x,-10,16*s,RIM);
			p.put(x,-10,11*s,LIGHT);
			p.box(x,-8,17*s,x,-3,17*s,STEEL);
			p.box(x,-3,14*s,x,-3,17*s,SEAL);
			p.box(x,-3,12*s,x,-3,13*s,LIGHT);
			p.box(x,-4,12*s,x,-4,13*s,GRATE);
		}
		// Each side has a different job. Cold storage is across from the pharmacopoeia.
		for(int x=-4;x<=8;x+=5) {
			p.box(x,-15,16*s,x+2,-15,17*s,WHITE);
			p.box(x,-14,17*s,x+2,-11,17*s,s<0?Blocks.STAINED_GLASS.lightBlue():Blocks.BOOKSHELF);
			p.box(x,-14,18*s,x+2,-11,18*s,LIGHT);
			p.put(x+1,-14,16*s,s<0?Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE:Blocks.FLOWER_POT);
		}
		p.box(-4,-8,16*s,7,-8,16*s,RIM);
		p.put(-4,-7,16*s,s<0?Blocks.COMPARATOR:Blocks.POTTED_FERN);
		p.put(2,-8,16*s,s<0?Blocks.CARTOGRAPHY_TABLE:Blocks.CRAFTING_TABLE);
		p.put(6,-7,16*s,s<0?Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE:Blocks.POTTED_POPPY);
	}

	private static void recordingWall(KingdomLot p) {
		if(!p.near(9,-14,16,14)) return;
		p.box(9,-9,-11,12,-9,11,WHITE);
		p.box(9,-9,-10,9,-9,10,SEAL);
		var rail=p.at(9,0,1);
		for(int z=-10;z<=10;z++) rail.across(z,-8,0,Blocks.STAINED_GLASS_PANE.lightGray());
		p.box(14,-8,-10,15,-2,10,RIM);
		int[] pulse={0,0,1,0,0,0,-1,3,-2,0,0,1,1,0,0,0,1,0,0};
		int prev=0;
		for(int i=0;i<pulse.length;i++) {
			int z=i-9;
			p.box(14,prev-6,z,14,pulse[i]-6,z,HOT);
			p.box(13,prev-6,z,13,pulse[i]-6,z,RED);
			prev=pulse[i];
		}
		for(int s:SIDES) {
			p.box(12,-15,s*8,12,-10,s*8,PIPE);
			p.box(10,-10,s*8,13,-10,s*8,SEAL);
			p.box(10,-10,s,10,-10,s*6,LIGHT);
			p.box(10,-11,s,10,-11,s*6,GRATE);
		}
	}

	private static void vessel(KingdomLot p) {
		for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
			int d=Math.max(Math.max(Math.abs(x),Math.abs(z)),Math.abs(x)+Math.abs(z)-2);
			if(d>5) continue;
			p.put(x,-21,z,d==5?STEEL:d==3?RED:RIM);
			p.put(x,-20,z,d==4?GRATE:d<3?HOT:SEAL);
			if(d<3) p.box(x,-19,z,x,-17,z,RED);
			p.put(x,0,z,d==5?STEEL:d==4?SEAL:RIM);
			p.put(x,1,z,SHELL);
			if(d==5) continue;
			p.put(x,-2,z,d==4?SEAL:HOT);
			p.put(x,-1,z,RIM);
			p.put(x,-13,z,d==4?SEAL:LIGHT);
			p.put(x,-14,z,d==4?RIM:GRATE);
			if(d==4) p.box(x,-12,z,x,-3,z,Math.abs(x)==Math.abs(z)?RED:CLEAR);
		}
		for(int turn=0;turn<4;turn++) {
			var face=p.at(0,0,turn);
			for(int s:SIDES) {
				face.box(s*2,-13,5,s*2,-1,5,Blocks.IRON_CHAIN);
				face.box(s*2,-4,5,s*2,-2,5,PIPE);
				face.put(s*2,-12,5,SEAL);
				face.put(s*2,-11,5,HOT);
			}
			face.box(0,-12,5,0,-11,5,RIM);
			face.put(0,-10,5,RED);
		}
		// Split intake valves feed a tapering, luminous core. Clear glass preserves the silhouette.
		for(int s:SIDES) {
			p.box(0,-6,2*s,0,-3,2*s,RED);
			p.put(0,-6,s,HOT);
			p.put(0,-6,2*s,Blocks.REDSTONE_BLOCK);
			p.box(-1,-8,2*s,1,-7,2*s,RED);
			p.put(0,-9,s,Blocks.REDSTONE_BLOCK);
		}
		p.box(-1,-8,-1,1,-7,1,RED);
		p.box(0,-8,-1,0,-7,1,HOT);
		p.box(0,-10,0,0,-9,0,Blocks.SHROOMLIGHT);
		p.box(0,-12,0,0,-11,0,RED);
	}
}
