package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** Two paths from the west road. The broad stair goes straight to the show,
 * while the carters' lane passes under the bridge to the workshop yard. */
public final class OrangeGallery {
	private static final int X=-341,Z=54,H=20;
	private static final BlockPos FLOOR=new BlockPos(ColourKingdom.ORANGE.x()+X,64+H,ColourKingdom.ORANGE.z()+Z);
	public static final BlockPos ROSE=FLOOR.offset(-6,1,-25);
	public static final BlockPos LECTERN=FLOOR.offset(-5,1,-16);
	public static final BlockPos BOOKSHELF=FLOOR.offset(-6,2,-17);

	private OrangeGallery() {}

	static boolean reserved(int x,int z) {
		return x>=-375 && x<=-277 && z>=6 && z<=96;
	}

	private static double ease(double t) {
		t=Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static int flight(int d,int start,int count) {
		return Math.clamp(d-start+1,0,count);
	}

	static int stair(int z) {
		return -12+flight(z,-44,4)+flight(z,-38,4)+flight(z,-32,4);
	}

	static int lane(int z) {
		return -14+flight(z,-40,3);
	}

	static int yard(int x) {
		return -11+flight(x,33,5)+flight(x,40,6);
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		if (!reserved(x,z)) return false;
		int a=x-X,b=z-Z;
		int hall=Math.max(Math.max(-17-a,a-18),Math.max(-29-b,b-21));
		int shop=Math.max(Math.abs(a-46)-8,Math.abs(b)-12);
		int stair=Math.max(Math.abs(a)-5,b+27);
		int cut=Math.max(Math.abs(a-29)-3,b-18);
		int court=Math.max(Math.max(29-a,a-50),Math.abs(b-16)-3);
		int bridge=Math.max(Math.max(15-a,a-39),Math.abs(b)-5);
		int lip=Math.min(Math.min(hall,shop),Math.min(bridge,Math.min(stair,Math.min(cut,court))));
		if (lip>=16) return false;
		double edge=Math.min(Math.min(a+35,65-a),Math.min(b+49,43-b));
		double blend=ease(lip/Math.min(edge,16));
		if (blend>=1) return false;
		double bed=noise(x+15,z,8),grit=noise(x,z,4);
		// Exposed ochre banks fall towards a narrow, level cutting.
		double shelf=stair(b)-1;
		double shoulder=Math.abs(a-29)+bed*1.8+grit*.7;
		double slope=ease((shoulder-3)/6.);
		shelf=lane(b)-1+(shelf-lane(b)+1)*slope;
		double ramp=ease((b-10)/4.)*ease((a-29)/3.);
		shelf+=(yard(a)-1-shelf)*ramp;
		shelf+=(bed*4+grit)*4*blend*(1-blend);
		int y=H+(int)Math.round(shelf+(wild-H-shelf)*blend);
		boolean main=a>=-3 && a<=4 && b<=-20;
		boolean under=Math.abs(a-29)<=2 && b<=18;
		boolean bend=a>31 && a<50 && b>=14 && b<=18;
		boolean turn=a>=46 && a<=48 && b>=10 && b<14;
		if (main) y=H+stair(b);
		if (under) y=H+lane(b);
		if (bend || turn) y=H+yard(a);
		KingdomLandscape.hillside(c,1,x,z,y,seed,false);
		if (main || under || bend || turn) {
			boolean rise=main ? stair(b)>stair(b-1) : under ? lane(b)>lane(b-1) : bend && yard(a)>yard(a-1);
			boolean rim=main && (a==-3 || a==4);
			Block road=main ? rim ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE
					: grit>.15 ? Blocks.ANDESITE : seed%7==0 ? Blocks.COBBLESTONE : Blocks.GRAVEL;
			if (main && (a==-2 || a==3)) road=OchreHall.STUD;
			if (rise) c.stair(x,y,z,!main ? Blocks.STONE_BRICK_STAIRS : rim ? Blocks.SANDSTONE_STAIRS
					: a==-2 || a==3 ? Blocks.SMOOTH_RED_SANDSTONE_STAIRS : Blocks.SMOOTH_SANDSTONE_STAIRS,
					bend ? Direction.EAST : Direction.SOUTH);
			else c.put(x,y,z,road);
		} else if (lip>1 && bed>.15 && y<26 && blend<.88) {
			c.put(x,y,z,grit>.05 ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT);
			if (seed%6==0) c.put(x,y+1,z,grit>.05 ? Blocks.SHORT_GRASS : Blocks.DEAD_BUSH);
		}
		return true;
	}

	static void paint(KingdomCanvas c) {
		if (!c.near(X-18,Z-46,X+56,Z+23)) return;
		var local=new KingdomCanvas(c.index,c.minX-X,c.minZ-Z,(a,h,b,state)->c.state(X+a,H+h,Z+b,state));
		if (local.near(-18,-46,19,-19)) garden(local);
		if (local.near(-18,-23,19,23)) {
			OchreHall.paint(local);
			SunsetMural.paint(local);
		}
		if (local.near(15,-29,56,19)) PaintersWalk.paint(local);
	}

	private static void garden(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		for (int s:new int[]{-1,1}) {
			int x=s<0 ? -4 : 5;
			for (int z=-45;z<=-29;z++) {
				int y=stair(z);
				c.box(x,y-2,z,x,y,z,Blocks.CUT_SANDSTONE);
				if (z==-45 || z==-39 || z==-33 || z==-29) {
					c.put(x,y+1,z,Blocks.CHISELED_SANDSTONE);
					c.put(x,y+2,z,Blocks.LANTERN);
				} else c.put(x,y+1,z,Blocks.SANDSTONE_SLAB);
			}
			for (int z:new int[]{-45,-39,-33}) {
				int y=stair(z);
				int edge=x+(s<0 && z==-39 ? 5 : 4)*s;
				c.box(x+s,y-3,z,edge,y+1,z+5,Blocks.TERRACOTTA);
				c.box(x+s,y,z,edge,y+1,z,Blocks.CUT_RED_SANDSTONE);
				c.box(x+s,y+2,z+1,edge-s,y+2,z+4,Blocks.GRASS_BLOCK);
				c.box(edge,y+1,z,edge,y+2,z+5,Blocks.CUT_SANDSTONE);
				c.box(x+s,y+2,z,edge,y+2,z,Blocks.SANDSTONE_SLAB);
				c.box(edge,y+3,z+1,edge,y+3,z+5,Blocks.AZALEA_LEAVES);
				c.box(x+s,y+3,z+4,edge-s,y+4,z+5,Blocks.ACACIA_LEAVES);
				c.put(edge-s,y+4,z+4,Blocks.FLOWERING_AZALEA_LEAVES);
				c.put(x+s,y+3,z+1,Blocks.ORANGE_TULIP);
				c.put(x+2*s,y+3,z+2,z==-39 ? Blocks.LILAC : Blocks.ALLIUM);
				if (z==-39) c.state(x+2*s,y+4,z+2,Blocks.LILAC.defaultBlockState()
						.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
				if ((z==-39)==(s>0)) {
					c.box(edge-s,y+3,z+3,edge-s,y+7,z+3,Blocks.ACACIA_LOG);
					c.box(edge-2*s,y+7,z+2,edge+2*s,y+8,z+5,Blocks.ACACIA_LEAVES);
					c.box(edge-s,y+8,z+3,edge+s,y+9,z+4,Blocks.ACACIA_LEAVES);
					c.box(edge,y+6,z+1,edge+s,y+7,z+2,Blocks.ACACIA_LEAVES);
				}
			}
			int end=s<0 ? -14 : 11;
			c.box(x,-1,-28,end,0,-21,Blocks.CUT_SANDSTONE);
			c.box(x+s,0,-27,end-s,0,-22,Blocks.GRASS_BLOCK);
			c.box(end-s,1,-27,end-s,1,-22,Blocks.AZALEA_LEAVES);
			c.box(x+2*s,1,-22,end-s,1,-22,Blocks.ACACIA_LEAVES);
			c.box(end-2*s,1,-23,end-s,2,-22,Blocks.FLOWERING_AZALEA_LEAVES);
			for (int i=1;i<5;i++) c.put(x+i*s,1,-27,i==3 ? Blocks.ALLIUM : Blocks.ORANGE_TULIP);
			p.stair(x,1,-28,Blocks.SANDSTONE_STAIRS,Direction.SOUTH);
			p.put(x,1,-21,Blocks.FLOWER_POT);
		}
		c.box(-11,1,-25,-10,1,-25,Blocks.DARK_OAK_SLAB);
		p.stair(-12,1,-25,Blocks.ACACIA_STAIRS,Direction.WEST);
		p.stair(-9,1,-25,Blocks.ACACIA_STAIRS,Direction.EAST);
		c.put(8,0,-25,Blocks.CHISELED_SANDSTONE);
		c.put(8,1,-25,Blocks.WATER_CAULDRON);
		c.put(-6,-1,-25,Blocks.CHISELED_COPPER.waxed().weathered());
		var rose=Blocks.ROSE_BUSH.defaultBlockState();
		c.state(-6,1,-25,rose);
		c.state(-6,2,-25,rose.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
	}
}
