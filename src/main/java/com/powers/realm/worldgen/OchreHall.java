package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A cut-stone plinth with a birch frame. The roof is complete over the
 * two ends, with the middle bays open above the painters' staging. */
final class OchreHall {
	static final Block POST=Blocks.STRIPPED_BIRCH_LOG;
	static final Block BEAM=Blocks.STRIPPED_DARK_OAK_WOOD;
	static final Block OCHRE=Blocks.STRIPPED_ACACIA_WOOD;
	static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block ASHLAR=Blocks.CUT_SANDSTONE;
	private static final Block EAVE=Blocks.CUT_COPPER_STAIRS.waxed().weathered();
	private static final int[] SIDES={-1,1};

	private OchreHall() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		p.box(-14,-2,-18,15,-1,18,ASHLAR);
		p.box(-14,0,-18,15,0,18,Blocks.DARK_OAK_PLANKS);
		for (int s:SIDES) {
			int o=s<0 ? 0 : 1;
			for (int x:new int[]{3,10,13}) p.box(o+s*x,0,-17,o+s*x,0,17,BEAM);
			for (int z:new int[]{-12,-4,4,12}) p.box(-13,0,z,14,0,z,BEAM);
			wall(p.at(o+14*s,0,s<0 ? 1 : 3),s>0);
			gable(p,s);
			roof(p,o,s);
			p.box(o+10*s,8,-17,o+13*s,8,17,Blocks.DARK_OAK_PLANKS);
			for (int z=-16;z<=16;z+=4) {
				int x=o+10*s;
				p.corbel(x,7,z,Blocks.DARK_OAK_STAIRS,s<0 ? WEST : EAST);
				p.box(x+s,7,z,x+3*s,7,z,BEAM);
				if (z%8==0) {
					p.put(x+s,6,z,Blocks.IRON_CHAIN);
					p.hanging(x+s,5,z);
				}
			}
			for (int z:new int[]{-16,-8,8,16}) {
				int x=o+10*s;
				p.box(x,1,z,x,2,z,ASHLAR);
				p.box(x,3,z,x,7,z,POST);
				p.box(x,9,z,x,17,z,POST);
				p.put(x,9,z,STUD);
				p.put(x,18,z,STUD);
				p.box(x-s,19,z,x+s,19,z,BEAM);
				p.line(x+s,17,z,x+3*s,15,z,BEAM);
			}
		}
		// A shallow bay projects from the west balcony.
		p.box(-16,7,3,-14,8,9,BEAM);
		p.box(-16,9,3,-16,9,9,ASHLAR);
		for (int z:new int[]{3,9}) {
			p.box(-16,9,z,-14,9,z,ASHLAR);
			p.box(-16,10,z,-16,13,z,POST);
			p.stair(-16,6,z,Blocks.DARK_OAK_STAIRS,EAST);
			p.line(-16,7,z,-14,5,z,BEAM);
		}
		p.box(-15,9,5,-14,11,7,Blocks.AIR);
		p.box(-15,12,5,-15,12,7,BEAM);
		p.box(-16,13,3,-14,13,9,BEAM);
		p.put(-16,10,8,Blocks.LANTERN);
		entry(c,p);
	}

	private static void wall(KingdomLot p,boolean gate) {
		p.box(-18,0,0,18,1,0,ASHLAR);
		p.box(-18,2,0,18,15,0,Blocks.ACACIA_PLANKS);
		for (int x=-18;x<=18;x+=6) {
			if (gate && x==0) continue;
			p.box(x,0,1,x,1,1,Blocks.CHISELED_SANDSTONE);
			p.box(x,2,1,x,13,1,POST);
			p.box(x,2,0,x,15,0,OCHRE);
			for (int y:new int[]{3,8,13}) p.put(x,y,1,STUD);
			for (int s:SIDES) p.corbel(x+s,13,1,Blocks.ACACIA_STAIRS,s<0 ? EAST : WEST);
		}
		for (int y:new int[]{2,7,14}) p.box(-18,y,0,18,y,0,BEAM);
		for (int x=-15;x<=15;x+=6) {
			if (!gate || Math.abs(x)>3) {
				p.box(x-1,3,0,x+1,5,0,Blocks.STAINED_GLASS.yellow());
				p.box(x-1,2,1,x+1,2,1,Blocks.SMOOTH_SANDSTONE_SLAB);
				for (int s:SIDES) for (int y=3;y<=5;y++) p.shutter(x+2*s,y,1,Blocks.ACACIA_TRAPDOOR);
				p.put(x,6,0,Blocks.STAINED_GLASS.orange());
			}
			p.box(x-1,10,0,x+1,12,0,Blocks.GLASS);
			p.box(x,10,0,x,12,0,Blocks.STAINED_GLASS.orange());
			p.put(x,13,0,Blocks.STAINED_GLASS.yellow());
			p.box(x-2,9,1,x+2,9,1,Blocks.BIRCH_SLAB);
		}
		if (gate) {
			p.box(-2,1,0,2,5,0,Blocks.AIR);
			p.box(-1,6,0,1,6,0,Blocks.AIR);
			for (int s:SIDES) {
				p.box(s*3,0,1,s*3,6,1,POST);
				p.corbel(s*2,5,1,Blocks.BIRCH_STAIRS,s>0 ? EAST : WEST);
				p.put(s*3,5,1,STUD);
			}
			p.box(-4,7,1,4,7,2,BEAM);
			for (int x=-4;x<=4;x++) p.stair(x,7,3,EAVE,NORTH);
		}
	}

	private static void gable(KingdomLot p,int s) {
		int z=s*18;
		p.box(-14,0,z,15,1,z,ASHLAR);
		p.box(-14,2,z,15,14,z,Blocks.ACACIA_PLANKS);
		for (int x=-14;x<=15;x++) {
			int a=x<=0 ? -x : x-1,top=25-(a*2)/3;
			p.box(x,15,z,x,top,z,OCHRE);
			p.put(x,top,z+s,BEAM);
			if (a==3 || a==9 || a==13) {
				p.box(x,1,z+s,x,3,z+s,ASHLAR);
				p.box(x,4,z+s,x,top-1,z+s,POST);
				for (int y:new int[]{3,8,14}) p.put(x,y,z+s,STUD);
			}
			if (a>=5 && a<=7 || a==11) {
				p.box(x,3,z,x,6,z,Blocks.STAINED_GLASS.orange());
				p.box(x,10,z,x,13,z,Blocks.STAINED_GLASS.yellow());
				p.put(x,2,z+s,Blocks.SANDSTONE_SLAB);
			}
			p.put(x,8,z,BEAM);
			p.put(x,14,z,BEAM);
			int r=2*a;
			for (int y=13;y<=23;y++) {
				int d=r+2*Math.abs(y-18);
				if (d<=10) p.put(x,y,z,d==10 ? BEAM : d>=8 ? Blocks.STAINED_GLASS.red()
						: d>=4 ? Blocks.STAINED_GLASS.orange() : Blocks.STAINED_GLASS.yellow());
			}
		}
	}

	private static void roof(KingdomLot p,int o,int s) {
		for (int i=0;i<=17;i++) {
			int x=o+s*i,y=26-(i*2)/3;
			for (int z=-20;z<=20;z++) {
				if (i<8 && Math.abs(z)<13) continue;
				int end=Math.abs(z);
				boolean trim=i==17 || end==20 || end==13 && i<=8;
				if (i==0 || i%3==1) p.put(x,y,z,trim ? BEAM : Blocks.CUT_COPPER.waxed().exposed());
				else p.stair(x,y,z,trim ? EAVE : Blocks.ACACIA_STAIRS,s<0 ? EAST : WEST);
				boolean spar=end==20 || end==13 || i==8 || i==17 || end==8 || z==0;
				p.put(x,y-1,z,spar ? BEAM : Blocks.ACACIA_PLANKS);
			}
		}
	}

	private static void entry(KingdomCanvas c,KingdomLot p) {
		p.box(-4,0,-20,5,0,-19,ASHLAR);
		for (int i=0;i<=1;i++) {
			var state=Blocks.ACACIA_DOOR.defaultBlockState().setValue(DoorBlock.OPEN,true)
					.setValue(DoorBlock.FACING,SOUTH).setValue(DoorBlock.HINGE,i==0 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
			c.state(i,1,-18,state);
			c.state(i,2,-18,state.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
			int s=i==0 ? -1 : 1;
			p.box(i+s,1,-18,i+s,4,-18,POST);
			p.put(i,3,-18,BEAM);
			p.box(i,4,-18,i,6,-18,Blocks.STAINED_GLASS.orange());
			p.box(i+3*s,1,-21,i+3*s,5,-21,POST);
			p.put(i+3*s,1,-21,Blocks.CHISELED_SANDSTONE);
			p.put(i+3*s,5,-21,STUD);
			p.box(i+3*s,6,-21,i+3*s,6,-19,BEAM);
			p.corbel(i+2*s,5,-21,Blocks.BIRCH_STAIRS,s<0 ? WEST : EAST);
			p.hanging(i+s,5,-21);
			for (int j=0;j<=4;j++) {
				int x=i+s*j,y=10-j;
				p.box(x,6,-21,x,6,-18,BEAM);
				if (y>7) p.box(x,7,-21,x,y-1,-19,OCHRE);
				for (int z=-22;z<=-19;z++)
					p.stair(x,y,z,z==-22 ? EAVE : Blocks.ACACIA_STAIRS,s<0 ? EAST : WEST);
			}
		}
	}
}
