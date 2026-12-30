package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The fairground gate at the head of Pink Glen. The last three stones of
 * the runner, well inside the mouth, carry the traveller into Violet. */
public final class RoseGate {
	/** World position of the centre stone. Its east and west neighbours are the other two. */
	public static final BlockPos TRIGGER=new BlockPos(-1900,83,873);

	private static final Block FLEECE=Blocks.WOOL.pink();
	private static final Block EDGE=Blocks.WOOL_STAIRS.pink();
	private static final Block BLUSH=Blocks.CONCRETE.pink();
	private static final Block ROSE=Blocks.DYED_TERRACOTTA.pink();
	private static final Block PLUM=Blocks.DYED_TERRACOTTA.purple();
	private static final Block VELVET=Blocks.STRIPPED_CRIMSON_HYPHAE;
	private static final Block SKIN=Blocks.DYED_TERRACOTTA.white();
	private static final Block CREAM=Blocks.WOOL.white();
	private static final Block INK=Blocks.CONCRETE.black();
	private static final Block BROW=Blocks.DYED_TERRACOTTA.brown();
	private static final Block PEARL=Blocks.PEARLESCENT_FROGLIGHT;

	private RoseGate() {}

	public static void paint(KingdomCanvas site) {
		if (!site.near(-15,-52,15,-28)) return;
		var c=new KingdomCanvas(site.index,site.minX,site.minZ+40,(x,y,z,s)->site.state(x,y+19,z-40,s));
		var p=new KingdomLot(c,0,0,0);
		shell(p);
		fleece(p);
		sash(p.at(0,0,1),-1);
		sash(p.at(0,0,3),1);
		if (p.near(-15,3,15,12)) {
			braces(p);
			face(p);
			ear(p,-1);
			ear(p,1);
		}
		walk(p);
	}

	// Octagonal sections stack around the nave. The western shoulder of
	// the fleece hangs low while the eastern one rises past the eyebrow.
	private static void shell(KingdomLot p) {
		for (int x=-10;x<=10;x++) {
			int a=Math.abs(x),cut=Math.max(0,a-6);
			int bottom=a<=8?0:a==9?2:5;
			int top=20-Math.max(0,a-5)+(x>3?1:0);
			p.box(x,bottom,-10+cut,x,top,6-cut,FLEECE);
			p.box(x,bottom,-10+cut,x,Math.max(5,bottom),6-cut,BLUSH);
			if (a<=7) p.box(x,6,6,x,17,7,SKIN);
		}
		for (int s:new int[]{-1,1}) {
			p.box(6*s,0,-8,9*s,1,7,Blocks.CRIMSON_PLANKS);
			p.box(7*s,2,-7,9*s,3,7,VELVET);
			p.box(8*s,0,-6,10*s,0,5,PLUM);
			p.box(9*s,1,-6,10*s,1,5,Blocks.PURPUR_BLOCK);
			p.box(10*s,2,-6,10*s,2,5,Blocks.PURPUR_SLAB);
			p.box(6*s,0,6,8*s,1,9,PLUM);
			p.box(6*s,2,6,8*s,2,9,ROSE);
			p.box(6*s,3,5,8*s,6,8,BLUSH);
			p.stair(8*s,3,9,EDGE,Direction.NORTH);
			p.box(7*s,1,9,7*s,2,9,Blocks.CHERRY_PLANKS);
			p.put(7*s,1,9,PEARL);
			p.corbel(7*s,3,9,Blocks.CHERRY_STAIRS,Direction.NORTH);
			p.box(6*s,0,10,8*s,0,10,Blocks.CHERRY_PLANKS);
			for (int z:new int[]{-5,3}) {
				p.box(9*s,2,z-1,10*s,5,z+1,ROSE);
				p.box(10*s,2,z,10*s,4,z,Blocks.STRIPPED_CHERRY_WOOD);
				p.put(10*s,3,z,PEARL);
				p.put(11*s,2,z,Blocks.CHERRY_SLAB);
				p.corbel(11*s,4,z,Blocks.CHERRY_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
		}
	}

	// A lock is a rolled ribbon: shadow, broad body and a half-turn in relief.
	// Local positive Z points out of the fleece. No per-block colour noise.
	private static void lock(KingdomLot p,int x,int y,int z,int r,int curl) {
		if (!p.near(x-r,z-3,x+r,z+1)) return;
		for (int j=-r;j<=r;j++) {
			int d=r-Math.abs(j),w=r-(d==0?2:d==1?1:0);
			p.box(x-w,y+j,z-3,x+w,y+j,z-1,j<0?BLUSH:FLEECE);
			if (d>0) p.box(x-w+1,y+j,z,x+w-1,y+j,z,FLEECE);
		}
		p.box(x-1,y+1,z+1,x+1,y+1,z+1,FLEECE);
		p.box(x-curl,y-1,z+1,x-curl,y,z+1,FLEECE);
		p.put(x,y-1,z,BLUSH);
		p.put(x,y,z+1,Blocks.WOOL_SLAB.pink());
		p.stair(x-curl,y+1,z+1,EDGE,curl<0?Direction.WEST:Direction.EAST);
		p.stair(x+curl,y+1,z+1,EDGE,Direction.NORTH);
		p.corbel(x-curl,y-1,z+1,EDGE,Direction.NORTH);
		if (r>=4) {
			p.box(x+2*curl,y-1,z,x+2*curl,y+1,z,BLUSH);
			p.put(x+curl,y-1,z,BLUSH);
			p.put(x+curl,y+2,z,Blocks.WOOL_SLAB.pink());
			p.put(x-curl,y+2,z,Blocks.WOOL_SLAB.pink());
		}
	}

	private static void fleece(KingdomLot p) {
		// Cheeks and the sideburn that sweeps underneath the dropped ear.
		lock(p,-8,6,7,3,-1);
		lock(p,-9,10,6,3,1);
		lock(p,8,6,7,3,1);
		lock(p,9,10,6,3,-1);
		var west=p.at(0,0,1);
		var east=p.at(0,0,3);
		lock(west,-4,7,11,3,1);
		lock(west,1,8,13,4,-1);
		lock(west,-5,13,11,4,-1);
		lock(west,0,15,12,4,1);
		lock(west,4,18,10,3,-1);
		lock(east,4,8,11,4,-1);
		lock(east,-2,8,12,3,1);
		lock(east,5,14,12,3,1);
		lock(east,0,14,13,4,-1);
		lock(east,-4,18,10,4,1);
		var back=p.at(0,0,2);
		lock(back,-6,10,10,4,1);
		lock(back,1,11,11,4,-1);
		lock(back,7,11,9,3,-1);
		lock(back,5,17,10,4,1);
		lock(back,-3,17,11,5,-1);
		// Ridgeline. Leave a little valley between the last two tufts.
		lock(west,-3,17,9,4,-1);
		lock(east,1,19,8,4,-1);
		lock(p,1,20,0,5,1);
		lock(p,-5,19,4,4,-1);
		lock(p,5,20,4,4,1);
		lock(p,-7,17,7,3,1);
		lock(p,7,19,7,3,-1);
		lock(p,3,20,8,4,1);
		lock(p,-2,19,8,4,-1);
		p.stair(-1,25,-2,EDGE,Direction.EAST);
		p.box(0,25,-2,1,25,-1,FLEECE);
		p.box(8,18,-1,9,18,-1,FLEECE);
		p.put(0,26,-2,Blocks.WOOL_SLAB.pink());
		p.box(-5,23,2,-4,23,3,FLEECE);
		p.put(-4,24,3,Blocks.WOOL_SLAB.pink());
		p.box(3,24,6,4,24,7,FLEECE);
		p.stair(5,24,6,EDGE,Direction.WEST);
	}

	// Pleated pennants hung between the feet of the two side lanterns.
	private static void sash(KingdomLot p,int center) {
		if (!p.near(center-4,10,center+4,12)) return;
		p.box(center-3,2,10,center+3,4,10,VELVET);
		p.box(center-3,1,10,center+3,1,10,Blocks.CRIMSON_PLANKS);
		for (int s:new int[]{-1,1}) {
			p.box(center+3*s,3,11,center+3*s,4,11,PLUM);
			p.box(center+2*s,2,11,center+2*s,3,11,PLUM);
			p.put(center+3*s,2,11,Blocks.CHERRY_SLAB);
			p.box(center+s,2,11,center+s,3,11,ROSE);
			p.put(center+2*s,1,11,Blocks.CHERRY_SLAB);
			p.corbel(center+s,1,11,Blocks.CHERRY_STAIRS,Direction.NORTH);
		}
		p.box(center,1,11,center,3,11,Blocks.STRIPPED_CHERRY_WOOD);
		p.put(center,2,11,Blocks.GOLD_BLOCK);
		p.stair(center,1,12,Blocks.CHERRY_STAIRS,Direction.NORTH);
	}

	// Two dark braces splay towards the grass. Carry the line of the
	// stonework into the threshold behind them.
	private static void braces(KingdomLot p) {
		for (int s:new int[]{-1,1}) {
			Direction up=s<0?Direction.EAST:Direction.WEST;
			p.box(8*s,0,6,12*s,0,10,Blocks.POLISHED_DEEPSLATE);
			p.box(9*s,1,6,11*s,1,9,Blocks.DEEPSLATE_BRICKS);
			p.box(10*s,1,10,11*s,1,10,Blocks.DEEPSLATE_BRICK_SLAB);
			p.stair(12*s,1,8,Blocks.DEEPSLATE_BRICK_STAIRS,up);
			for (int i=0;i<=3;i++) {
				int x=(10-i)*s;
				p.box(x,1+i,6,x,2+i,9,Blocks.DEEPSLATE_BRICKS);
				p.put(x,2+i,9,i==2?Blocks.CHISELED_DEEPSLATE:Blocks.POLISHED_DEEPSLATE);
				p.stair(x+s,2+i,9,Blocks.DEEPSLATE_BRICK_STAIRS,up);
				p.stair(x+s,2+i,8,Blocks.DEEPSLATE_BRICK_STAIRS,up);
				p.stair(x+s,2+i,7,Blocks.DEEPSLATE_BRICK_STAIRS,up);
			}
			p.put(7*s,5,9,Blocks.GOLD_BLOCK);
			p.put(7*s,6,9,Blocks.WOOL_SLAB.pink());
		}
	}

	private static void face(KingdomLot p) {
		for (int s:new int[]{-1,1}) {
			int y=s<0?11:12;
			// Two deep brown eyes under a raised and a resting brow.
			p.box(4*s,y,8,7*s,y+2,8,CREAM);
			p.box(5*s,y,8,6*s,y+2,8,INK);
			p.put(5*s,y+2,8,PEARL);
			p.put(6*s,y,8,BROW);
			p.put(4*s,y,8,SKIN);
			p.put(7*s,y+2,8,BROW);
			p.box(5*s,y-2,8,7*s,y-2,8,FLEECE);
			p.put(7*s,y-1,8,BLUSH);
			p.put(8*s,y-2,8,Blocks.WOOL_SLAB.pink());
			p.box(4*s,y+4,8,6*s,y+4,8,BROW);
			p.stair(7*s,y+4,8,Blocks.WOOL_STAIRS.brown(),s<0?Direction.EAST:Direction.WEST);
			p.corbel(3*s,y+4,8,Blocks.WOOL_STAIRS.brown(),s<0?Direction.WEST:Direction.EAST);
		}
		p.box(5,8,8,6,9,8,FLEECE);
		p.put(5,8,8,BLUSH);
		p.put(5,17,8,Blocks.WOOL_SLAB.brown());
		p.put(4,17,8,Blocks.WOOL_SLAB.brown());
		// A split wool muzzle hangs forward of the upper lip.
		p.box(-3,7,8,3,11,9,CREAM);
		p.box(-2,12,8,2,12,8,CREAM);
		p.box(-2,8,10,2,10,10,CREAM);
		for (int s:new int[]{-1,1}) {
			p.box(4*s,8,8,4*s,10,9,CREAM);
			p.corbel(4*s,7,9,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			p.stair(4*s,11,9,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			p.stair(3*s,10,10,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			p.corbel(3*s,8,10,Blocks.WOOL_STAIRS.white(),s<0?Direction.EAST:Direction.WEST);
			p.box(s,7,10,2*s,7,10,CREAM);
		}
		p.box(-2,11,10,2,11,10,FLEECE);
		p.box(-1,10,10,1,10,10,ROSE);
		p.put(0,10,10,BLUSH);
		p.put(0,9,10,ROSE);
		p.put(0,8,10,BROW);
		p.put(0,7,10,VELVET);
		p.stair(-2,11,10,EDGE,Direction.EAST);
		p.stair(2,11,10,EDGE,Direction.WEST);
	}

	private static void ear(KingdomLot p,int s) {
		// The bell weighs down just one ear. Roll the other one up at the tip.
		for (int i=0;i<=6;i++) {
			int x=s*(9+i),h=s<0?(i<2?14:i<4?13:i<6?12:11):(i<2?15:i<5?16:17);
			int r=i==6?1:i<2?1:2;
			int z=i==0?6:i<=2?7:i<6?8:7;
			p.box(x,h-r,z-3,x,h+r,z,BLUSH);
			p.box(x,h-r+1,z-1,x,h+r-1,z,ROSE);
			p.put(x,h,z,VELVET);
			p.put(x,h+r,z,FLEECE);
			if (i>1 && i<6) {
				p.put(x,h+r,z+1,FLEECE);
				p.stair(x,h+r+1,z,EDGE,Direction.NORTH);
				p.corbel(x,h-r,z+1,EDGE,Direction.NORTH);
			}
		}
		p.box(-14,9,8,-14,11,8,Blocks.GOLD_BLOCK);
		p.box(-14,9,9,-14,10,9,Blocks.GOLD_BLOCK);
		p.put(-14,8,8,Blocks.CHERRY_FENCE);
		p.put(-14,7,8,Blocks.OCHRE_FROGLIGHT);
		p.box(-15,6,8,-13,6,8,Blocks.HONEYCOMB_BLOCK);
		p.put(-14,6,9,Blocks.GOLD_BLOCK);
		p.put(-14,5,8,Blocks.STRIPPED_DARK_OAK_WOOD);
		p.stair(-15,7,8,Blocks.WOOL_STAIRS.yellow(),Direction.EAST);
		p.stair(-13,7,8,Blocks.WOOL_STAIRS.yellow(),Direction.WEST);
		p.corbel(-14,5,9,Blocks.WOOL_STAIRS.orange(),Direction.NORTH);
	}

	// Nested folds in a gradual change of colour. The lintel sits
	// high, even at the narrowest point, so the far jewel stays visible.
	private static void walk(KingdomLot p) {
		for (int z=-8;z<=8;z++) {
			int w=z<=-4 || z>=5?5:4;
			int h=z<=-4?8:z<=0?7:6;
			boolean rib=z==-4 || z==0 || z==4;
			Block soffit=z<=-5?Blocks.CONCRETE.purple():z<0?PLUM:z<6?VELVET:ROSE;
			Block moulding=z<=-5?Blocks.PURPUR_BLOCK:z<0?Blocks.CRIMSON_PLANKS:ROSE;
			Block stair=z<=-5?Blocks.PURPUR_STAIRS:Blocks.CRIMSON_STAIRS;
			for (int x=-w;x<=w;x++) {
				int d=w-Math.abs(x),y=h+(d>1 && z<6?1:0);
				p.box(x,1,z,x,y,z,Blocks.AIR);
				p.put(x,y+1,z,rib?moulding:soffit);
				p.put(x,0,z,runner(z,x,w));
			}
			for (int s:new int[]{-1,1}) {
				int x=(w+1)*s;
				p.box(x,1,z,x,h+1,z,rib?moulding:soffit);
				p.put(x,1,z,z<0?PLUM:VELVET);
				p.corbel(w*s,h,z,stair,s<0?Direction.WEST:Direction.EAST);
				if (rib) {
					p.put(x,3,z,PEARL);
					p.put(x,4,z,z<=-5?Blocks.PURPUR_PILLAR:VELVET);
					p.put(x,2,z,Blocks.STRIPPED_CHERRY_WOOD);
					p.stair(w*s,1,z,stair,s<0?Direction.WEST:Direction.EAST);
					p.corbel(w*s,5,z,stair,s<0?Direction.WEST:Direction.EAST);
					p.corbel(x,h+1,z,stair,Direction.NORTH);
				}
			}
		}
		// Blunt and soft, in the middle of a high domed ceiling.
		p.box(-1,7,1,1,7,3,ROSE);
		p.put(0,6,2,BLUSH);
		p.corbel(0,6,3,EDGE,Direction.NORTH);
		p.corbel(0,6,1,EDGE,Direction.SOUTH);
		// The lips turn up at each corner. The runner curls out onto grass.
		p.box(-4,7,8,4,7,8,VELVET);
		for (int s:new int[]{-1,1}) {
			p.box(5*s,7,7,6*s,7,8,VELVET);
			p.box(6*s,1,9,6*s,6,9,ROSE);
			p.corbel(6*s,7,9,EDGE,Direction.NORTH);
			p.box(3*s,0,9,5*s,0,10,BLUSH);
			p.box(3*s,0,11,4*s,0,11,FLEECE);
			p.put(5*s,0,11,Blocks.CHERRY_PLANKS);
			p.put(3*s,0,12,Blocks.CHERRY_PLANKS);
		}
		p.box(-2,0,9,2,0,12,FLEECE);
		p.box(-1,0,10,1,0,10,BLUSH);
		p.put(0,0,11,BLUSH);
		p.put(0,0,9,BLUSH);
		p.put(0,0,10,Blocks.GLAZED_TERRACOTTA.pink());
		threshold(p);
	}

	private static Block runner(int z,int x,int w) {
		if (Math.abs(x)==w) return z<0?Blocks.PURPUR_PILLAR:Blocks.STRIPPED_CHERRY_WOOD;
		if (z< -4) return Blocks.DYED_TERRACOTTA.purple();
		if (z<1) return Blocks.DYED_TERRACOTTA.magenta();
		if (z<6) return x==0 && z>2?BLUSH:ROSE;
		return Math.abs(x)==w-1?BLUSH:FLEECE;
	}

	private static void threshold(KingdomLot p) {
		p.box(-1,0,-7,1,0,-7,Blocks.CHISELED_POLISHED_BLACKSTONE);
		p.box(-1,0,-8,1,0,-8,Blocks.POLISHED_BLACKSTONE);
		// A recessed, cold violet lens when the traveller has yet to make
		// an offering. Keep the bright field plane itself completely clear.
		p.box(-5,1,-9,5,9,-9,PLUM);
		p.box(-5,1,-8,5,9,-7,Blocks.DEEPSLATE_BRICKS);
		for (int y=1;y<=7;y++) {
			int w=Math.min(3,4-Math.abs(y-4));
			p.box(-w,y,-8,w,y,-7,Blocks.AIR);
			for (int x=-w;x<=w;x++) {
				int d=Math.abs(x)+Math.abs(y-4);
				p.put(x,y,-10,d==0?PEARL:d==1?Blocks.WOOL.magenta():Blocks.CONCRETE.purple());
				p.put(x,y,-9,d<=1?Blocks.STAINED_GLASS.magenta():Blocks.STAINED_GLASS.purple());
			}
			for (int s:new int[]{-1,1}) {
				p.put((w+1)*s,y,-8,y==4?PEARL:BLUSH);
				p.put((w+1)*s,y,-7,FLEECE);
				if (w<3) p.put((w+2)*s,y,-7,BLUSH);
			}
		}
		p.box(-1,8,-7,1,8,-7,FLEECE);
		p.put(0,8,-7,PEARL);
		for (int s:new int[]{-1,1}) {
			for (int i=0;i<2;i++) {
				int x=(5-i)*s;
				p.box(x,1+i,-6,x,2+i,-6,Blocks.DEEPSLATE_BRICKS);
				p.stair(x,3+i,-6,Blocks.DEEPSLATE_BRICK_STAIRS,s<0?Direction.EAST:Direction.WEST);
			}
			p.box(4*s,1,-5,5*s,1,-5,Blocks.DEEPSLATE_BRICK_SLAB);
		}
		// The back of the jewel is pinned like a brooch to a pleated collar.
		p.box(-6,0,-10,6,1,-10,PLUM);
		p.box(-5,1,-11,5,2,-11,VELVET);
		p.box(-4,3,-11,4,4,-11,ROSE);
		p.box(-3,5,-11,3,5,-11,BLUSH);
		p.box(-2,6,-11,2,7,-11,FLEECE);
		for (int s:new int[]{-1,1}) {
			p.box(4*s,1,-11,4*s,3,-11,Blocks.STRIPPED_CHERRY_WOOD);
			p.stair(4*s,4,-11,Blocks.CHERRY_STAIRS,Direction.SOUTH);
			p.box(s,2,-12,s,3,-12,Blocks.GOLD_BLOCK);
		}
		p.box(0,2,-12,0,3,-12,PEARL);
		p.stair(0,4,-12,Blocks.WOOL_STAIRS.yellow(),Direction.SOUTH);
		p.corbel(0,1,-12,Blocks.WOOL_STAIRS.yellow(),Direction.SOUTH);
	}
}
