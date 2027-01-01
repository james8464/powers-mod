package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** A dry clock house in the white reach. Four courses of brick slip free of their own reflections. */
public final class Meridian {
	public static final BlockPos CENTRE=new BlockPos(992,FLOOR,2056);
	public static final BlockPos LANDING=CENTRE.south(65);
	private static final int EDGE=203;

	private static final class Trim {
		private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
		private static final Block SLATE=Blocks.POLISHED_DEEPSLATE;
		private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
		private static final Block FRAME=Blocks.DARK_OAK_WOOD;
		private static final Block INK=Blocks.DEEPSLATE_TILES;
		private static final Block COPPER=Blocks.CUT_COPPER.waxed().oxidized();
	}

	private Meridian() {}

	public static double reach(double x,double z) {
		double dx=x-CENTRE.getX(),dz=z-CENTRE.getZ();
		if (Math.abs(dx)>=EDGE || Math.abs(dz)>=EDGE) return 0;
		double t=Math.clamp((EDGE-Math.hypot(dx,dz))/65,0,1);
		return t*t*(3-2*t);
	}

	static boolean paint(RealmLandscape land) {
		if (land.realm!=RealmAtlas.BETWEEN) return false;
		int a=land.minX-CENTRE.getX(),b=land.minZ-CENTRE.getZ();
		if (a>=EDGE || b>=EDGE || a+15<=-EDGE || b+15<=-EDGE) return false;
		var c=new KingdomCanvas(1,a,b,(x,y,z,s)->land.state(CENTRE.getX()+x,FLOOR+y,CENTRE.getZ()+z,s));
		for (int x=a;x<a+16;x++) for (int z=b;z<b+16;z++) {
			double r=Math.hypot(x,z);
			if (r>=EDGE) {
				StillSea.column(land,x+CENTRE.getX(),z+CENTRE.getZ(),72);
				continue;
			}
			c.put(x,-96,z,Blocks.BEDROCK);
			int seed=hash(x,z);
			c.put(x,-95,z,r<156 || seed%44>r-156?Blocks.CONCRETE.white():Blocks.CONCRETE.lightBlue());
			int u=Math.abs(x),v=Math.abs(z);
			if (u<=38 && v<=38 || u<=22 && z>=-83 && z< -38) {
				c.box(x,-6,z,x,-4,z,Blocks.POLISHED_TUFF);
				c.box(x,-3,z,x,-1,z,Blocks.BRICKS);
				c.put(x,0,z,z< -38?Blocks.OAK_PLANKS:paving(x,z));
				if (u<=38 && v<=38) roof(c,x,z);
			} else if (u<=6 && z>38 && z<71 && u+z<74) {
				c.box(x,-2,z,x,-1,z,Trim.FRAME);
				c.put(x,0,z,u==0 && z==65?Blocks.LODESTONE:u==6?Trim.BRASS:u==5?Trim.FRAME:
						u==4 && z%5==0?Trim.LIGHT:Math.abs(z-65)+u==2?Trim.COPPER:Blocks.SPRUCE_PLANKS);
				if (u==6 && z%6==0) {
					c.put(x,1,z,Trim.SLATE);
					c.put(x,2,z,Blocks.LANTERN);
				}
			} else c.state(x,0,z,StillMirrorBlock.surface());
			if (r>68 && !WestMill.inside(x,z)) dust(c,x,z,r,seed);
		}
		MeridianAtrium.paint(c);
		MeridianBelfries.paint(c);
		MeridianEngine.paint(c);
		MeridianOffice.paint(c);
		LastOrchard.paint(c);
		WestMill.paint(c);
		for (var side:Dial.values()) side.build(c);
		return true;
	}

	// One tick to the right of each arch as seen from the centre.
	public enum Dial {
		SOUTH(Direction.SOUTH,10), WEST(Direction.WEST,30), EAST(Direction.EAST,45), NORTH(Direction.NORTH,55);

		public final BlockPos bell;
		public final Direction side;
		public final int minutes;

		Dial(Direction side,int minutes) {
			this.side=side;
			this.minutes=minutes;
			bell=CENTRE.relative(side,24).relative(side.getClockWise(),6).above(2);
		}

		private void build(KingdomCanvas c) {
			int x=bell.getX()-CENTRE.getX(),z=bell.getZ()-CENTRE.getZ();
			if (!c.near(x-2,z-2,x+2,z+2)) return;
			var across=side.getClockWise();
			c.put(x,0,z,Trim.LIGHT);
			c.put(x,1,z,Blocks.GOLD_BLOCK);
			c.state(x,2,z,Blocks.BELL.defaultBlockState().setValue(BellBlock.FACING,side.getOpposite()));
			for (int s:new int[]{-1,1}) {
				int u=x+s*across.getStepX(),v=z+s*across.getStepZ();
				c.put(u,0,v,Trim.BRASS);
				c.put(u,1,v,Blocks.CUT_COPPER_SLAB.waxed().weathered());
				c.put(u+side.getStepX(),0,v+side.getStepZ(),Trim.LIGHT);
			}
			int a=x+side.getStepX()*2,b=z+side.getStepZ()*2;
			c.put(a,0,b,Trim.SLATE);
			c.put(a,1,b,Trim.FRAME);
			c.put(a,2,b,Trim.BRASS);
			c.put(a,3,b,Trim.LIGHT);
			c.put(a,4,b,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		}
	}

	private static Block paving(int x,int z) {
		int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
		if (a>30) return b<5?Blocks.POLISHED_GRANITE:b==5?Trim.BRASS:Trim.SLATE;
		int ring=(int)Math.round(Math.hypot(x,z));
		if (ring==22 || ring==26) return ring==22?Trim.BRASS:Trim.FRAME;
		if (ring>22 && ring<26) {
			int arc=(int)Math.round(Math.atan2(x,z)*60/Math.PI);
			if (arc%10==0) return ring==24?Trim.LIGHT:Trim.BRASS;
			if (arc%2==0 && ring==25) return Blocks.POLISHED_ANDESITE;
			return Trim.INK;
		}
		if (b==5) return Trim.FRAME;
		if (b==4 && a>16) return a%4==0?Trim.LIGHT:Trim.COPPER;
		if (b<5) return (a+b)%7==0?Blocks.STRIPPED_OAK_WOOD:Blocks.OAK_PLANKS;
		if (a==b) return a%5==0?Trim.LIGHT:Trim.BRASS;
		return a>26?Blocks.POLISHED_GRANITE:Blocks.SPRUCE_PLANKS;
	}

	// The tiled hips crest at four compass ribs. A glass drum hangs over the lift head.
	private static void roof(KingdomCanvas c,int x,int z) {
		int u=Math.abs(x),v=Math.abs(z),a=Math.max(u,v),b=Math.min(u,v);
		double r=Math.hypot(u,v);
		int pitch=61+(38-a)*2/3;
		boolean rib=a==b || b==0 || b==9 || b==18;
		if (r<10) {
			int h=r>8?88:90-(int)(r*.35);
			c.put(x,h,z,r>8?Trim.BRASS:rib?Trim.FRAME:Blocks.STAINED_GLASS.yellow());
			if (r>8) {
				c.box(x,77,z,x,78,z,Trim.FRAME);
				c.box(x,79,z,x,86,z,rib?Trim.BRASS:Blocks.STAINED_GLASS.orange());
				c.put(x,87,z,Trim.INK);
				c.put(x,76,z,(u+v)%4==0?Trim.LIGHT:Blocks.CHISELED_STONE_BRICKS);
			}
		} else {
			c.put(x,pitch,z,rib || a%9==0?Trim.FRAME:Blocks.SPRUCE_PLANKS);
			c.put(x,pitch+1,z,rib?Trim.BRASS:a>=31?Trim.COPPER:a>=23?Blocks.CUT_COPPER.waxed().weathered():Trim.BRASS);
			if (rib) c.put(x,pitch+2,z,Trim.SLATE);
			if (a==b || b==9 || b==18) c.put(x,pitch-1,z,Trim.FRAME);
			if (a==29 || a==20) c.put(x,pitch-1,z,b%4==0?Trim.LIGHT:Trim.BRASS);
			if (a==38) c.put(x,62,z,b%6==0?Trim.BRASS:Trim.SLATE);
		}
	}

	// Part of the old brick vault stays in courses. From each axial
	// approach the clock and the two closest vanes have clear sky behind them.
	private static void dust(KingdomCanvas c,int x,int z,double r,int seed) {
		if (r>=184) return;
		int u=Math.abs(x),v=Math.abs(z);
		if (u<32 && z<0 && z>=-98) return;
		double gap=Math.min(u,v)/r;
		if (gap<.17 || gap<.34 && seed%17>0) return;
		double fold=noise(x+10,z,24),fissure=noise(x,z,8);
		double band=r<122?r-(92+13*fold+7*z/r):r-(150-16*fold+10*x/r);
		int offset=(int)Math.round(band);
		double height=(r<122?52+29*x/r:61-32*z/r)+14*fold+7*fissure;
		if (Math.abs(offset)<=2 && gap>.39 && fissure>.21 && fold>-.36) {
			int course=(int)Math.round(height-.6*fissure);
			boolean seam=(x-z)%9==0;
			c.put(x,course,z,offset==2?Trim.BRASS:seam?Blocks.POLISHED_GRANITE:Blocks.BRICKS);
			if (offset==-2 && seed%6!=0) {
				c.put(x,course+1,z,Blocks.BRICKS);
				c.put(x,course+2,z,Blocks.BRICK_SLAB);
			} else if (offset==1 && seam) c.put(x,course-1,z,Trim.LIGHT);
			return;
		}
		double strength=1-Math.abs(band)/23;
		if (strength<=0 || seed%100>22*strength || fissure<-.55) return;
		int h=(int)height+seed/151%19-8;
		if (r<100 && x>0) h=Math.max(h,30);
		Block block=switch (seed/17%12) {
			case 0,1,2,3 -> Blocks.BRICKS;
			case 4,5 -> Blocks.POLISHED_GRANITE;
			case 6 -> Blocks.TERRACOTTA;
			case 7 -> Trim.BRASS;
			default -> Blocks.GRANITE;
		};
		c.put(x,h,z,block);
		if (seed%5==0) c.put(x,h+1,z,Blocks.BRICK_SLAB);
	}
}
