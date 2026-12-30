package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.AIR;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.DRIPSTONE_BLOCK;
import static net.minecraft.world.level.block.Blocks.LAVA;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** Slag has cooled over three active vents. Each stepped course is wider at
 * the foot than at its head. Clear amber keeps the molten cores visible. */
final class FurnaceFalls {
	private record Shelf(int top,int left,int right,int split) {}
	private static final int PLAIN=10;
	private static final Shelf[] WEST={
			new Shelf(61,-5,4,0),new Shelf(65,-5,3,0),new Shelf(68,-4,3,0),
			new Shelf(69,-4,2,0),new Shelf(77,-3,2,0),new Shelf(85,-3,3,PLAIN),
			new Shelf(88,-2,3,PLAIN),new Shelf(90,-3,3,PLAIN),new Shelf(109,-2,2,PLAIN),
			new Shelf(120,-2,1,PLAIN),new Shelf(123,-2,0,PLAIN)
	};
	private static final Shelf[] SPIRE={
			new Shelf(63,-2,2,PLAIN),new Shelf(65,-1,2,PLAIN),new Shelf(89,-1,1,PLAIN),
			new Shelf(91,-1,2,PLAIN),new Shelf(92,-1,2,PLAIN),new Shelf(118,0,2,PLAIN),
			new Shelf(134,0,1,PLAIN)
	};
	private static final Shelf[] FAN={
			new Shelf(58,-4,5,2),new Shelf(60,-4,5,2),new Shelf(62,-4,4,2),
			new Shelf(64,-3,4,2),new Shelf(66,-3,3,PLAIN),new Shelf(67,-2,3,PLAIN),
			new Shelf(68,-1,3,PLAIN),new Shelf(70,-1,2,PLAIN),new Shelf(77,-1,1,PLAIN),
			new Shelf(79,-1,1,PLAIN),new Shelf(88,-2,0,PLAIN)
	};
	private FurnaceFalls() {}

	static void paint(KingdomCanvas c) {
		vent(c,-48,-19,WEST);
		vent(c,48,-27,SPIRE);
		vent(c,51,3,FAN);
		// The ribs growing out of the lower shore are offset from the three
		// bright faces. Leave a cone of open water on each side of the stair.
		spur(c,-32,26,15,1);
		spur(c,-59,7,23,-1);
		spur(c,30,29,8,1);
		spur(c,37,-1,13,-1);
		spur(c,12,16,5,1);
		spur(c,-17,2,6,1);
		spur(c,56,22,20,-1);
		spur(c,-14,43,10,-1);
	}

	private static void vent(KingdomCanvas c,int x,int z,Shelf[] spill) {
		if (!c.near(x-11,z-18,x+11,z+14)) return;
		var p=new KingdomLot(c,x,z,0);
		int crest=spill[spill.length-1].top;
		// Embed the shoulders in the back wall. Stripes of iron-rich clinker
		// dive below the surface on one side and emerge above the vent on the other.
		for (int u=-11;u<=11;u++) {
			int d=Math.abs(u);
			if (!p.near(u,-18,u,14)) continue;
			int depth=-2-Math.max(0,d-5);
			int cap=crest+6-Math.max(0,d-3)*2+hash(x+u,z)%5;
			p.box(u,57,-18,u,cap,depth,d<=4 ? BLACKSTONE : BASALT);
			for (int y=67;y<cap-4;y+=17) {
				int v=y+Math.floorDiv(u,2);
				p.box(u,v,-18,u,v+2,depth,SMOOTH_BASALT);
				p.put(u,v+3,depth,DRIPSTONE_BLOCK);
			}
			if (d>=7) {
				int tooth=cap-hash(z,u)%14;
				p.box(u,57,depth,u,tooth,depth+3+(u&1),d%3==1 ? BLACKSTONE : POLISHED_BASALT);
				p.box(u,57,depth,u,64+hash(x+2*u,z)%12,depth+10,SMOOTH_BASALT);
			}
		}
		p.box(-6,crest+1,-2,6,crest+3,1,BLACKSTONE);
		p.box(-3,crest+1,2,2,crest+2,2,BASALT);
		p.box(-3,crest+1,3,-1,crest+1,3,SMOOTH_BASALT);
		// The lip moves back one block at each shelf. Solid rock backs every
		// step, including the lower foot of a widening or divided stream.
		int lo=58;
		for (int i=0;i<spill.length;i++) {
			int lip=spill.length-i-1;
			var band=spill[i];
			p.box(-6,lo,-2,6,band.top,lip+1,BLACKSTONE);
			p.box(band.left,lo,lip,band.right,band.top,lip,LAVA);
			for (int u=-6;u<=6;u++) {
				if (u==band.split) {
					p.box(u,lo,lip,u,band.top,lip+1,OBSIDIAN);
					p.put(u,band.top,lip+1,MAGMA_BLOCK);
				} else if (u>=band.left && u<=band.right) {
					Block lens=u==band.left || u==band.right ? STAINED_GLASS.orange() : STAINED_GLASS.yellow();
					p.box(u,lo,lip+1,u,band.top,lip+1,lens);
				} else {
					int distance=Math.max(band.left-u,u-band.right);
					// Roll the translucent skin around the inner corner. A solid
					// jamb here hides the narrow stream from halfway up the stair.
					if (x>0 ? u<band.left : u>band.right) {
						p.box(u,lo,lip,u,band.top,lip+1,distance==1 ? STAINED_GLASS.orange() : AIR);
						if (distance==2 && (i&1)==1) p.put(u,lo,lip-1,MAGMA_BLOCK);
						continue;
					}
					int front=lip+1+(distance>1 ? (u&1)+1 : 0);
					p.box(u,lo,lip+1,u,band.top,front,distance==1 ? OBSIDIAN : u%2==0 ? BASALT : SMOOTH_BASALT);
					if (distance==1 && band.top-lo>1) p.put(u,lo,front,MAGMA_BLOCK);
					if (distance==2 && u<4 && (i&3)==1) p.put(u,band.top,front,DRIPSTONE_BLOCK);
				}
			}
			lo=band.top+1;
		}
		// A fractured fan of clinker. Strips of molten stone reach the lake
		// between the channels, never crossing an unsupported cell.
		for (int u=-6;u<=6;u++) for (int v=spill.length+1;v<=14;v++) {
			var foot=spill[0];
			int d=Math.max(foot.left-u,u-foot.right);
			if (d<=0 && u!=foot.split) {
				p.put(u,57,v,LAVA);
				p.box(u,58,v,u,60,v,AIR);
			} else if (v<14 && hash(x+u,z+v)%4!=0) {
				p.put(u,57,v,d==1 ? MAGMA_BLOCK : OBSIDIAN);
			}
		}
	}

	private static void spur(KingdomCanvas c,int x,int z,int height,int lean) {
		if (!c.near(x-6,z-5,x+6,z+5)) return;
		for (int dx=-6;dx<=6;dx++) for (int dz=-5;dz<=5;dz++) {
			double d=Math.abs(dx+.41*dz)+Math.abs(dz*.83);
			double face=1-d/6+noise(x+dx,z+dz,3)*.21;
			if (face<=.08) continue;
			int h=57+(int)Math.round(face*face*height);
			var b=dyke(dx,dz,d,lean);
			c.box(x+dx,57,z+dz,x+dx,h,z+dz,b);
			if (h>60 && ((dx+dz)&1)==1) c.put(x+dx,h,z+dz,SMOOTH_BASALT);
		}
	}

	private static Block dyke(int x,int z,double edge,int lean) {
		if (edge>4 && Math.abs(x-z)%3==1) return MAGMA_BLOCK;
		if (x*lean>2) return BLACKSTONE;
		return Math.floorMod(x+2*z,5)<2 ? POLISHED_BASALT : BASALT;
	}
}
