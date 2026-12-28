package com.powers.realm.worldgen;

import java.util.concurrent.atomic.AtomicReferenceArray;

/** A survey of the fixed blueprints, independent of the world and its chunk load order.
 * Each tile takes 32 bytes of bits. Surveying a neighbour never asks Minecraft for a chunk. */
final class PlotClearance {
	private PlotClearance() {}

	private static final int EDGE=68;
	private static final AtomicReferenceArray<short[]> PLOTS=new AtomicReferenceArray<>(7*EDGE*EDGE);

	static int[] survey(KingdomCanvas c,boolean outer,short[] own) {
		int[] rows=new int[32];
		if(aligned(c.minX,c.minZ)) PLOTS.compareAndSet(key(c.index,c.minX,c.minZ),null,own);
		for(int a=-1;a<=1;a++) for(int b=-1;b<=1;b++) {
			int x=c.minX+a*16,z=c.minZ+b*16;
			short[] tile=a==0 && b==0 ? own : footprint(c.index,x,z,outer);
			for(int i=Math.max(0,-8-a*16);i<Math.min(16,24-a*16);i++) {
				int bits=tile[i]&0xffff;
				rows[i+8+a*16]|=b==-1 ? bits>>>8 : bits<<(8+b*16);
			}
		}
		return rows;
	}

	private static boolean aligned(int x,int z) {
		return ((x+8 | z+8)&15)==0 && Math.max(Math.abs(x),Math.abs(z))<=520;
	}

	private static int key(int city,int x,int z) {
		return (city*EDGE+(x+536)/16)*EDGE+(z+536)/16;
	}

	private static short[] footprint(int city,int x,int z,boolean outer) {
		int index=key(city,x,z);
		short[] existing=aligned(x,z) ? PLOTS.get(index) : null;
		if(existing!=null) return existing;
		short[] bits=new short[16];
		var survey=new KingdomCanvas(city,x,z,(a,y,b,state)->{
			if(y>=-1 && y<=4) bits[a-x]|=(short)(1<<(b-z));
		});
		if(outer) OuterWards.layout(survey);
		else KingdomStreets.paint(survey);
		if(aligned(x,z)) PLOTS.compareAndSet(index,null,bits);
		return bits;
	}

	// Coordinates are relative to the current chunk. The halo covers six blocks in every direction.
	static int distance(int[] rows,int x,int z) {
		int i=x+8;
		int strip=rows[i];
		int mask=1<<(z+8);
		if((strip&mask)!=0) return 0;
		for(int r=1;r<=6;r++) {
			strip|=rows[i-r]|rows[i+r];
			mask|=(mask<<1)|(mask>>>1);
			if((strip&mask)!=0) return r;
		}
		return 7;
	}
}
