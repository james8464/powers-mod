package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.PEARLESCENT_FROGLIGHT;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SHROOMLIGHT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.VERDANT_FROGLIGHT;

/** The galleries cut through seven faults. Each vein follows the roof, then
 * breaks away in slanted prisms. The long cuts run across the view from below. */
final class BuriedJewels {
	private record Gem(Block shade,Block body,Block glass,Block edge,Block heart) {}
	private record Lode(Gem gem,int[] joint,Spar... crystals) {}

	// Root X,Z in the roof. Then point X,Y,Z, bearing of the broad face,
	// half-width, half-depth and length of the terminal bevel.
	private static final Lode[] LODES={
			// A single red needle crosses the fork of two much shorter teeth.
			new Lode(new Gem(DYED_TERRACOTTA.red(),CONCRETE.red(),STAINED_GLASS.red(),STAINED_GLASS.pink(),SHROOMLIGHT),
					new int[]{-29,-57,-24,-47,-14,-41,-9,-34,-2,-29,-4,-19,2,-14},
					new Spar(-15,-41,-14,52,-37,-34,4,3,10),
					new Spar(-3,-27, 6,59,-19,-10,3,2,8),
					new Spar(-9,-35, 7,33,-29,-20,6,4,17)),
			// Amber grows in thin, tightly fanned sheets against a high recess.
			new Lode(new Gem(DYED_TERRACOTTA.orange(),CONCRETE.orange(),STAINED_GLASS.orange(),STAINED_GLASS.yellow(),SHROOMLIGHT),
					new int[]{10,-23,16,-31,25,-35,26,-40,35,-46,42,-51},
					new Spar(32,-44,39,54,-37,46,3,2,6),
					new Spar(18,-32,26,54,-15,17,4,2,13),
					new Spar(22,-35,19,47,-23,38,3,3,10),
					new Spar(26,-39,36,44,-19,51,5,3,16)),
			// The yellow spear has a deep keel and a broken barb on the left.
			new Lode(new Gem(DYED_TERRACOTTA.yellow(),CONCRETE.yellow(),STAINED_GLASS.yellow(),STAINED_GLASS.white(),OCHRE_FROGLIGHT),
					new int[]{61,-24,47,-17,43,-7,35,-5,30,1,18,3},
					new Spar(45,-14,47,50,-3,69,3,2,7),
					new Spar(36,-5,23,54,-4,98,4,3,12),
					new Spar(43,-8,32,32, 8,82,5,5,18)),
			// Forking green vein, with a small upright tooth on the far lip.
			new Lode(new Gem(DYED_TERRACOTTA.green(),CONCRETE.green(),STAINED_GLASS.green(),STAINED_GLASS.lime(),VERDANT_FROGLIGHT),
					new int[]{48,14,35,26,28,29,21,39,20,48,5,60},
					new Spar(20,43,20,51,47,161,3,2,8),
					new Spar(22,35, 6,58,28,135,3,3,11),
					new Spar(35,26,24,47,21,117,4,3,10),
					new Spar(28,31,13,38,34,150,6,4,14)),
			// Blue splits over the old ford. Two splinters point to Nightglass.
			new Lode(new Gem(DYED_TERRACOTTA.cyan(),CONCRETE.lightBlue(),STAINED_GLASS.lightBlue(),STAINED_GLASS.cyan(),SEA_LANTERN),
					new int[]{-7,63,-14,51,-11,40,-19,35,-23,28,-35,22,-42,14},
					new Spar(-12,49,-9,55,41,201,3,3,6),
					new Spar(-24,32,-37,46,23,223,4,3,14),
					new Spar(-17,37,-27,32,20,217,6,4,19)),
			new Lode(new Gem(DYED_TERRACOTTA.blue(),CONCRETE.blue(),STAINED_GLASS.blue(),STAINED_GLASS.lightBlue(),SEA_LANTERN),
					new int[]{-62,0,-50,3,-44,12,-36,14,-33,18},
					new Spar(-47,9,-37,43,-7,247,4,3,11),
					new Spar(-40,13,-31,54,1,267,3,2,9)),
			// The violet branch splits sideways. No amethyst near the living court.
			new Lode(new Gem(DYED_TERRACOTTA.purple(),CONCRETE.purple(),STAINED_GLASS.purple(),STAINED_GLASS.magenta(),PEARLESCENT_FROGLIGHT),
					new int[]{-57,-17,-48,-21,-37,-19,-32,-24,-26,-24,-21,-18,-16,-19},
					new Spar(-46,-20,-50,53,-31,-41,3,2,10),
					new Spar(-26,-22,-14,62,-17,-20,3,3,9),
					new Spar(-34,-25,-21,42,-31,-59,5,3,15),
					new Spar(-31,-21,-22,35,-12,-37,5,4,11))
	};

	private BuriedJewels() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-68,-64,68,68)) return;
		var vault=new Roof(c);
		for (var l:LODES) {
			int[] path=l.joint;
			for (int i=2;i<path.length;i+=2)
				vault.seam(path[i-2],path[i-1],path[i],path[i+1],l.gem);
		}
		for (var l:LODES) for (var crystal:l.crystals) crystal.paint(vault,l.gem);
	}

	// Cache the actual stone contact for columns shared by several prongs.
	private static final class Roof {
		final KingdomCanvas c;
		final int[] heights=new int[256];

		Roof(KingdomCanvas c) { this.c=c; }

		int at(int x,int z) {
			int i=(x-c.minX)*16+z-c.minZ;
			if (heights[i]==0) heights[i]=BuriedVault.roof(x,z);
			return heights[i];
		}

		void seam(int ax,int az,int bx,int bz,Gem g) {
			int a=Math.max(c.minX,Math.min(ax,bx)-4),b=Math.min(c.minX+15,Math.max(ax,bx)+4);
			int d=Math.max(c.minZ,Math.min(az,bz)-4),e=Math.min(c.minZ+15,Math.max(az,bz)+4);
			if (a>b || d>e) return;
			int dx=bx-ax,dz=bz-az;
			for (int x=a;x<=b;x++) for (int z=d;z<=e;z++) {
				double t=Math.clamp(((x-ax)*dx+(z-az)*dz)/(double)(dx*dx+dz*dz),0,1);
				double u=x-ax-t*dx,v=z-az-t*dz;
				double in=2.6-Math.sqrt(u*u+v*v)+RealmLandscape.noise(x,z,3)*1.4;
				if (in<=0) continue;
				int roof=at(x,z);
				int n=RealmLandscape.hash(x+ax,z+bz);
				int drop=(int)Math.floor(in*.95)+(n%7==0?1:0);
				Block rock=in<.6 ? ANDESITE : in<1.5 ? TUFF : n%3==0 ? DEEPSLATE:SMOOTH_BASALT;
				c.box(x,roof-drop,z,x,roof+1,z,rock);
				if (in>1.6) c.put(x,roof-drop,z,in>2.4?g.body:g.shade);
				if (in>2.1 && n%6==0) {
					c.put(x,roof-drop,z,g.glass);
					c.put(x,roof-drop+1,z,g.heart);
				}
			}
		}
	}

	private record Spar(int x,int z,int tipX,int tipY,int tipZ,int turn,int wide,int deep,int bevel) {
		void paint(Roof vault,Gem gem) {
			var c=vault.c;
			int pad=wide+deep;
			int left=Math.max(c.minX,Math.min(x,tipX)-pad),right=Math.min(c.minX+15,Math.max(x,tipX)+pad);
			int back=Math.max(c.minZ,Math.min(z,tipZ)-pad),front=Math.min(c.minZ+15,Math.max(z,tipZ)+pad);
			if (left>right || back>front) return;
			double a=Math.toRadians(turn),cos=Math.cos(a),sin=Math.sin(a);
			int height=BuriedVault.roof(x,z)-tipY;
			// A skewed octagon. Each pair of opposed facets has a different cut.
			// The back is mostly opaque, the face towards the shaft transmits light.
			for (int u=left;u<=right;u++) for (int v=back;v<=front;v++) {
				int roof=vault.at(u,v);
				int chip=RealmLandscape.hash(u,v)%4;
				for (int y=tipY;y<=roof+1;y++) {
					int dy=y-tipY;
					double t=Math.min(1,dy/(double)height);
					double dx=u-tipX-t*(x-tipX),dz=v-tipZ-t*(z-tipZ);
					double span=.1+.9*Math.min(1,dy/(double)bevel);
					// Keep a full voxel of depth above the point. A steep axis
					// can otherwise jump diagonally at the end of a thin sheet.
					if (dy>0) span=Math.max(span,1.0/deep);
					double across=(dx*cos+dz*sin)/(wide*span);
					if (Math.abs(across)>1) continue;
					double depth=(dz*cos-dx*sin)/(deep*span);
					if (Math.abs(depth)>1 || Math.abs(across+depth)>1.45 || Math.abs(across-depth)>1.28) continue;
					Block cut=facet(gem,dy,t,across,depth,roof-y-chip,Math.abs(dx)<=.53 && Math.abs(dz)<=.53);
					c.put(u,y,v,cut);
				}
			}
		}

		private Block facet(Gem g,int dy,double t,double u,double v,int mantle,boolean spine) {
			if (mantle<=1 && (Math.abs(u)>.65 || v<-.28)) return mantle<0 ? DEEPSLATE:TUFF;
			if (mantle<=0 && v>.73 && u<0) return CALCITE;
			// A narrow light source behind the coloured face and another flash
			// where the inclined break at the tip cuts through the central vein.
			if (spine && (dy>=2 && dy<=bevel || t>.53 && t<.75)) return g.heart;
			if (dy<=1) return g.glass;
			if (v<-.38 || v<.08 && u<-.38) return g.shade;
			if (u>.58 || u<-.7 || v<-.06 && Math.abs(u)>.22) return g.body;
			if (v>.22 && u<-.27+t*.19 && u>-.55 || dy<bevel && u>.34) return g.edge;
			return g.glass;
		}
	}
}
