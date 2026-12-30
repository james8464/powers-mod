package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** The old incline follows the eastern shelf and doubles back above the lower cut.
 * Each bend has a three-block level turn. The survey doubles as the grading template. */
final class ScarTrail {
	private ScarTrail() {}

	private record Bend(int x,int z,int y) {}
	private static final Bend[] SURVEY={
			new Bend(69,0,92), new Bend(51,0,80), new Bend(51,-23,63),
			new Bend(32,-23,48), new Bend(32,-12,41), new Bend(16,-12,31),
			new Bend(16,0,30), new Bend(7,0,30)
	};
	private static final int WIDTH=76,DEPTH=36;
	private static final Cut[] CUTS=new Cut[WIDTH*DEPTH];

	private record Cut(int y,Direction rising,int distance) {}

	static {
		for (int j=1;j<SURVEY.length;j++) {
			var a=SURVEY[j-1];
			var b=SURVEY[j];
			int dx=Integer.signum(b.x-a.x), dz=Integer.signum(b.z-a.z);
			int n=Math.abs(b.x-a.x)+Math.abs(b.z-a.z);
			Direction up=dx<0?Direction.EAST:dz<0?Direction.SOUTH:Direction.NORTH;
			for (int i=0;i<=n;i++) {
				int y=mark(i,n,a.y,b.y);
				Direction step=mark(i+1,n,a.y,b.y)<y?up:null;
				for (int x=-5;x<=5;x++) for (int z=-5;z<=5;z++) {
					int d=x*x+z*z;
					if (d>25) continue;
					int at=(a.z+dz*i+z+29)*WIDTH+a.x+dx*i+x;
					if (CUTS[at]==null || CUTS[at].distance>d) CUTS[at]=new Cut(y,step,d);
				}
			}
		}
	}

	private static int mark(int i,int length,int high,int low) {
		return high-Math.clamp(i-2,0,length-4)*(high-low)/(length-4);
	}

	private static Cut cut(int x,int z) {
		return x<0 || x>=WIDTH || z< -29 || z>=DEPTH-29?null:CUTS[(z+29)*WIDTH+x];
	}

	static int grade(int x,int z,int raw) {
		var c=cut(x,z);
		if (c==null) return raw;
		if (c.distance<=2) return c.y;
		double u=(c.distance-2)/23.;
		return c.y+(int)Math.round((raw-c.y)*u*(2-u));
	}

	static boolean paint(KingdomCanvas c,int x,int z,int y,int seed) {
		var t=cut(x,z);
		if (t==null || t.distance>2) return false;
		if (t.rising!=null) {
			c.put(x,y-1,z,Blocks.TUFF);
			var step=x<=32?Blocks.TUFF_STAIRS:z<=-9?Blocks.ANDESITE_STAIRS:Blocks.COBBLESTONE_STAIRS;
			c.stair(x,y,z,step,t.rising);
		} else {
			boolean sleeper=x==60 && Math.abs(z)<=1 || x==34 && z<=-22 || x==31 && z>=-13 && z<=-11;
			c.put(x,y,z,sleeper?Blocks.STRIPPED_SPRUCE_WOOD:seed%5==0?Blocks.ANDESITE:Blocks.PACKED_MUD);
		}
		return true;
	}

	// Faint old seams glint beside the turns. Keep the walking line unoccupied.
	static void markers(KingdomCanvas c) {
		if (!c.near(12,-28,67,3)) return;
		if (c.near(53,-28,64,-18)) iron(c);
		for (int[] t:new int[][]{{65,2},{53,2},{49,-9},{53,-22},{40,-21},{30,-22},{34,-14},{21,-10},{14,-4}}) {
			int x=t[0],z=t[1],y=ScarBasin.surface(x,z);
			c.put(x,y-1,z,Blocks.IRON_ORE);
			c.put(x,y,z,Blocks.OCHRE_FROGLIGHT);
			c.put(x,y+1,z,Blocks.SPRUCE_SLAB);
		}
	}

	// The seam is laid bare by the second turn. It ends below an intact ledge.
	private static final int[] NORTH={-24,-24,-24,-25,-26,-27,-27,-26,-26,-27,-26};
	private static final int[] SOUTH={-22,-22,-21,-21,-20,-19,-20,-20,-21,-22,-23};

	private static void iron(KingdomCanvas c) {
		for (int i=0;i<NORTH.length;i++) {
			int x=53+i;
			for (int z=NORTH[i];z<=SOUTH[i];z++) {
				int border=Math.min(z-NORTH[i],SOUTH[i]-z);
				int height=i==0?3:3+Math.min(3,border)+(i>=4 && i<=7?1:0);
				boolean heel=border==0 && (i==4 || i==7 || i==9);
				int floor=heel?64:63;
				c.put(x,floor,z,heel?Blocks.ANDESITE:i<3?Blocks.PACKED_MUD:Blocks.TUFF);
				c.box(x,floor+1,z,x,63+height,z,Blocks.AIR);
				c.put(x,64+height,z,i<3?Blocks.ANDESITE:z<-22?Blocks.DIORITE:Blocks.GRANITE);
			}
		}
		c.box(56,65,-26,56,66,-26,Blocks.DIORITE);
		c.put(57,66,-27,Blocks.OCHRE_FROGLIGHT);
		c.box(58,65,-28,59,66,-28,Blocks.CALCITE);
		c.put(58,66,-28,Blocks.IRON_ORE);
		c.box(60,65,-27,60,68,-27,Blocks.DIORITE);
		c.box(61,66,-27,61,67,-27,Blocks.IRON_ORE);
		c.put(62,66,-28,Blocks.RAW_IRON_BLOCK);
		c.put(62,67,-28,Blocks.CALCITE);
		c.box(63,67,-25,63,67,-24,Blocks.IRON_ORE);
		c.box(64,64,-26,64,66,-23,Blocks.CALCITE);
		c.put(64,66,-25,Blocks.SHROOMLIGHT);
		c.put(64,65,-25,Blocks.RAW_IRON_BLOCK);
		c.put(64,65,-24,Blocks.IRON_ORE);
		c.put(60,65,-19,Blocks.GLOWSTONE);
	}
}
