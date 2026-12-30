package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Sections through the two cleft piers. The eastern shoulder broke off above the second collar. */
final class RiftSpires {
	private record Cut(int y,int x,int z,int width,int depth) {}
	private static final Cut[] INTACT={
			new Cut(12,14,-3,6,6),new Cut(18,14,-3,5,5),new Cut(22,15,-2,5,5),
			new Cut(29,16,-2,4,4),new Cut(33,18,-2,5,5),new Cut(40,18,-2,4,4),
			new Cut(47,15,-3,4,4),new Cut(52,11,-2,4,3),new Cut(55,9,-2,3,3),
			new Cut(58,5,-1,2,3),new Cut(61,4,-1,2,2),new Cut(65,6,-1,1,1),new Cut(67,5,-1,0,0)};
	private static final Cut[] BROKEN={
			new Cut(12,14,-3,6,6),new Cut(19,14,-3,5,5),new Cut(26,16,-2,5,4),
			new Cut(32,18,-3,5,4),new Cut(36,17,-3,4,5),new Cut(42,18,-2,4,4),
			new Cut(48,14,-3,4,3),new Cut(51,12,-4,4,3),new Cut(54,13,-4,3,2),
			new Cut(57,11,-4,1,1),new Cut(59,11,-4,0,0)};
	private static final Cut[] SPUR={
			new Cut(15,17,-6,2,2),new Cut(19,19,-7,3,3),new Cut(26,22,-9,2,3),
			new Cut(33,23,-8,2,2),new Cut(40,26,-8,2,2),new Cut(45,26,-9,1,2),
			new Cut(48,27,-9,0,0)};
	private static final Cut[] HORN={
			new Cut(40,18,-4,2,3),new Cut(46,17,-5,3,3),new Cut(54,19,-6,3,3),
			new Cut(61,18,-6,2,2),new Cut(68,16,-6,1,2),new Cut(73,17,-6,1,1),
			new Cut(77,16,-6,0,0)};
	private static final Cut[] SPLINTER={
			new Cut(37,18,-1,3,2),new Cut(42,21,-2,3,2),new Cut(49,22,-3,2,2),
			new Cut(56,25,-3,2,2),new Cut(62,26,-4,2,1),new Cut(68,25,-3,0,0)};

	private RiftSpires() {}

	static void paint(KingdomCanvas c,boolean west) {
		stone(c,west?INTACT:BROKEN,true);
		stone(c,SPUR,false);
		stone(c,west?HORN:SPLINTER,false);
		var p=new KingdomLot(c,0,0,0);
		foot(p);
		// The light outer hoops are bolted to darker girders at the back of the stone.
		brace(p,Blocks.POLISHED_DEEPSLATE,14,14,-8,19,22,-10,22,31,-10,25,35,-9);
		brace(p,Blocks.IRON_BLOCK,13,22,-6,16,27,-7,16,34,-7,19,40,-7,17,45,-6);
		brace(p,Blocks.DIORITE,16,47,-4,13,52,-5,14,62,-6,15,65,-6);
		if (west) {
			brace(p,Blocks.OBSIDIAN,13,47,-2,12,51,-4,9,55,-4,9,61,-5,8,64,-5);
			brace(p,Blocks.POLISHED_DEEPSLATE,20,50,-6,22,58,-6,21,65,-6,19,67,-6);
			brace(p,Blocks.CRYING_OBSIDIAN,16,61,-4,17,64,-4,17,68,-5);
		} else {
			brace(p,Blocks.DEEPSLATE,14,46,-1,9,49,0,6,53,0,7,55,0);
			brace(p,Blocks.OBSIDIAN,18,45,-3,17,53,-4,18,56,-4,18,61,-4);
			brace(p,Blocks.CRYING_OBSIDIAN,16,50,0,14,53,0,12,53,0);
			brace(p,Blocks.STONE,22,52,-3,21,57,-5,22,63,-6,21,66,-6);
			brace(p,Blocks.DIORITE,25,59,-3,28,62,-3,29,66,-3);
		}
		hoop(p,west);
	}

	private static int lerp(int start,int end,double t) {
		return start+(int)Math.round((end-start)*t);
	}

	// The dark seam is continuous through the stratum changes. Cut the two shoulders
	// back at different angles, so sunlight catches a thin edge at the fault.
	private static void stone(KingdomCanvas c,Cut[] sections,boolean primary) {
		for (int i=1;i<sections.length;i++) {
			var a=sections[i-1];
			var b=sections[i];
			for (int y=a.y;y<b.y+(i==sections.length-1?1:0);y++) {
				double t=(double)(y-a.y)/(b.y-a.y);
				int cx=lerp(a.x,b.x,t),cz=lerp(a.z,b.z,t);
				int w=lerp(a.width,b.width,t),d=lerp(a.depth,b.depth,t);
				if (!c.near(cx-w,cz-d-1,cx+w,cz+d+1)) continue;
				int seam=w<2?0:Math.floorMod(y/3+cx/4,5)-2;
				for (int x=Math.max(cx-w,c.minX);x<=Math.min(cx+w,c.minX+15);x++) {
					int u=x-cx,grain=RealmLandscape.hash(x,y/3);
					int radius=Math.max(0,d-Math.max(0,Math.abs(u)-w/2));
					int back=cz-radius,front=cz+radius;
					if (radius>1 && grain%6==0) front--;
					if (radius>1 && u==seam) front++;
					if (radius>2 && grain%7==0) back++;
					for (int z=Math.max(back,c.minZ);z<=Math.min(front,c.minZ+15);z++) {
						boolean edge=z==front || z==back || Math.abs(u)==w;
						Block skin;
						if (primary && (u==seam || u==seam-1 && y<32) || !primary && u==0)
							skin=edge && (y%8<=1 || y>=50 && y%3==1)?Blocks.CRYING_OBSIDIAN:Blocks.OBSIDIAN;
						else if (u==-w && primary) skin=grain%4==0?Blocks.OBSIDIAN:Blocks.POLISHED_BLACKSTONE;
						else if (u>=w-1 && y>19 && (y+cx)/6%3!=0) skin=grain%4==0?Blocks.CALCITE:Blocks.DIORITE;
						else if (u>0 || !primary && y>40) skin=grain%3==1?Blocks.ANDESITE:Blocks.STONE;
						else skin=grain%5==0?Blocks.TUFF:Blocks.DEEPSLATE;
						c.put(x,y,z,skin);
					}
				}
			}
		}
	}

	private static void foot(KingdomLot p) {
		for (int x:new int[]{9,16,19}) {
			int z=x==16?5:4;
			p.box(x-1,12,z-1,x+1,15,z,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.box(x,16,z-2,x,22,z,Blocks.POLISHED_BASALT);
			p.box(x-1,16,z-1,x+1,17,z-1,Blocks.CHISELED_DEEPSLATE);
			p.box(x,22,z-2,x,23,z,Blocks.IRON_BLOCK);
			p.put(x,18,z,Blocks.CHISELED_POLISHED_BLACKSTONE);
			p.put(x,14,z,Blocks.RED_NETHER_BRICKS);
			p.put(x,15,z,Blocks.IRON_BLOCK);
			p.box(x,16,z+1,x,21,z+1,Blocks.IRON_BARS);
			p.put(x,22,z+1,Blocks.POLISHED_DEEPSLATE);
		}
		p.box(9,23,3,19,23,4,Blocks.POLISHED_DEEPSLATE);
		p.box(10,22,3,15,22,4,Blocks.IRON_BLOCK);
		p.box(11,14,3,14,20,3,Blocks.OBSIDIAN);
		p.box(12,16,3,13,19,3,Blocks.CRYING_OBSIDIAN);
		p.box(11,14,4,14,14,4,Blocks.IRON_BLOCK);
		for (int y=15;y<=21;y++) for (int x=11;x<=14;x++) p.across(x,y,4,Blocks.IRON_BARS);
		for (int x:new int[]{9,16,19}) {
			int rim=x==9?12:x==16?17:21;
			brace(p,Blocks.CHISELED_DEEPSLATE,x,24,4,rim,30,3,rim,35,2);
		}
		p.box(17,13,0,20,13,3,Blocks.POLISHED_BLACKSTONE_SLAB);
	}

	// One gold rim has been riveted back onto the high fork. The short eastern
	// length is still in the hoist, attached only at its foot.
	private static void hoop(KingdomLot p,boolean west) {
		brace(p,Blocks.GOLD_BLOCK,6,23,-5,8,25,-3,10,26,0,13,28,3,20,32,4,24,36,4,28,42,4,30,49,4,30,54,4);
		brace(p,Blocks.IRON_BLOCK,8,25,-3,12,24,-3);
		brace(p,Blocks.DEEPSLATE_BRICKS,21,35,3,24,38,3,26,39,2);
		for (int x:new int[]{20,24,28}) {
			int y=x==20?32:x==24?36:42;
			p.box(x,y,-8,x,y,3,Blocks.POLISHED_DEEPSLATE);
			p.put(x,y,4,Blocks.CHISELED_COPPER.waxed().unaffected());
			p.put(x,y,5,Blocks.RAW_GOLD_BLOCK);
			p.box(x,y-1,2,x,y+1,2,Blocks.IRON_BLOCK);
		}
		if (west) {
			brace(p,Blocks.GOLD_BLOCK,30,54,4,28,59,4,25,62,3,20,65,1,16,65,-4);
			var chain=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
			for (int z=-5;z<=3;z++) p.c.state(28,59,z,chain);
			p.box(19,59,-6,28,59,-6,Blocks.POLISHED_DEEPSLATE);
			p.put(28,59,4,Blocks.IRON_BLOCK);
		} else {
			p.put(30,55,4,Blocks.IRON_BLOCK);
			p.box(30,56,4,30,59,4,Blocks.IRON_CHAIN);
		}
	}

	// Each section shares a full face with its neighbour, even on a diagonal.
	static void brace(KingdomLot p,Block b,int... points) {
		for (int i=3;i<points.length;i+=3) {
			int x=points[i-3],y=points[i-2],z=points[i-1];
			int dx=points[i]-x,dy=points[i+1]-y,dz=points[i+2]-z;
			int n=Math.max(Math.abs(dx),Math.max(Math.abs(dy),Math.abs(dz)));
			for (int j=1;j<=n;j++) {
				double t=(double)j/n;
				int u=lerp(points[i-3],points[i],t),v=lerp(points[i-2],points[i+1],t),w=lerp(points[i-1],points[i+2],t);
				p.put(x,y,z,b);
				if (u!=x) p.put(u,y,z,b);
				if (v!=y) p.put(u,v,z,b);
				p.put(u,v,w,b);
				x=u;y=v;z=w;
			}
		}
	}
}
