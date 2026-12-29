package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The paths meet the two north bridges opposite the watch roads. Only the Blue end
 * cuts into the hill. The red arch at the lodge is deliberately cold. */
final class VaultRoad {
	private VaultRoad() {}

	static boolean reserved(int city,int x,int z) {
		return (city==0 || city==4) && x<=-6 && x>=-123 && z<=-277 && z>=-379;
	}

	static int rise(int city,int u) {
		int h=OuterWards.streetHeight(city,2,294);
		return h+(int)Math.round((10-h)*Math.clamp((u-6)/43.,0,1));
	}

	static boolean terrain(KingdomCanvas c,int x,int z,int wild,int seed) {
		int city=c.index;
		if (!reserved(city,x,z)) return false;
		boolean tomb=city==4;
		int u=-x,d=-z,v=Math.abs(u-70);
		int step=rise(city,u);
		double path=Math.max(Math.abs(d-294)-3,u-73);
		double yard=tomb ? Math.max(v-10,Math.max(294-d,d-310))
				: Math.max(v-28,Math.abs(d-319)-31);
		double lip=Math.min(Math.min(380-d,d-276),Math.min(124-u,u-5));
		double edge=Math.max(0,Math.min(path,yard));
		double cut=1-Math.clamp(edge/Math.min(lip,22),0,1);
		double weather=noise(x,z,9)+.33*noise(x,z,4);
		double target=step+Math.min(edge,5)*weather;
		if (!tomb) target+=EmberWood.bank(70-u,322-d);
		if (tomb && d>308) {
			// A low brow hides the mouth. The wide portion of the hill covers the
			// high stone vault. The spur behind it shelters the narrow light well.
			double walk=Math.max(v-5,Math.max(309-d,d-373));
			double roof=Math.max(v-15,Math.max(325-d,d-355));
			double cover=Math.clamp(1-Math.min(walk,roof)/Math.min(lip,21),0,1);
			double arch=Math.clamp((d-308)/14.,0,1);
			double rear=Math.clamp((371-d)/16.,0,1);
			if (cover>0) {
				double peak=9+13*Math.min(arch,rear)+weather*4;
				double base=Math.max(9,peak);
				double rise=Math.min(1,(d-308)*.35);
				target=10+base*rise;
				cut=cover;
			}
		}
		if (cut<=0) return false;
		int y=(int)Math.round(wild+(target-wild)*cut*cut*(3-2*cut));
		KingdomLandscape.hillside(c,city,x,z,y,seed,false);
		boolean lane=u<=71 && Math.abs(d-294)<=1;
		boolean bend=v<=1 && d>=294 && d<=(tomb ? 308 : 309);
		if (lane || bend) {
			c.put(x,y,z,weather<-.3 ? Blocks.MOSSY_COBBLESTONE : weather>.25 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
			if (rise(city,u+1)>y) c.stair(x,y+1,z,Blocks.COBBLESTONE_STAIRS,Direction.WEST);
		} else {
			c.put(x,y,z,weather<-.51 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK);
			if (!tomb) EmberWood.verge(c,x,y,z,seed,weather);
			else if (seed%6==0) c.put(x,y+1,z,weather>.55 ? Blocks.FERN : Blocks.SHORT_GRASS);
		}
		return true;
	}

	static void paint(KingdomCanvas c) {
		if ((c.index!=0 && c.index!=4) || !c.near(-104,-375,-16,-281)) return;
		int z=c.index==4 ? -340 : -322;
		var site=new KingdomCanvas(c.index,c.minX+70,c.minZ-z,(a,h,b,s)->c.state(a-70,h+10,b+z,s));
		if (c.index==4) {
			NameVault.paint(site);
			tunnel(site);
			gallery(site);
			grove(site);
		} else {
			EmberWood.paint(site);
			EmberLodge.paint(site);
			EmberCrypt.paint(site);
			site.put(0,0,0,Blocks.LODESTONE);
		}
	}

	private static void tunnel(KingdomCanvas c) {
		if (!c.near(-4,15,4,32)) return;
		for (int z=15;z<=31;z++) {
			for (int x=-3;x<=3;x++) {
				boolean rim=Math.abs(x)==3;
				double n=noise(x,z,3);
				c.put(x,0,z,n<-.25 ? Blocks.COBBLESTONE : n>.16 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
				c.box(x,1,z,x,4,z,rim ? Blocks.STONE_BRICKS : Blocks.AIR);
				c.put(x,5,z,n<-.35 ? Blocks.COBBLESTONE : Blocks.CRACKED_STONE_BRICKS);
				if (!rim) continue;
				c.put(x,1,z,n<0 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSSY_STONE_BRICKS);
				if (z%5!=1) continue;
				c.put(x,3,z,Blocks.CHISELED_STONE_BRICKS);
				c.state(x*2/3,3,z,Blocks.WALL_TORCH.defaultBlockState().setValue(
						BlockStateProperties.HORIZONTAL_FACING,x>0 ? Direction.WEST : Direction.EAST));
			}
		}
		for (int s : new int[]{-1,1}) {
			c.box(s*3,1,31,s*3,5,31,Blocks.POLISHED_ANDESITE);
			c.put(s*3,3,31,Blocks.CHISELED_STONE_BRICKS);
			c.state(s*3,3,32,Blocks.WALL_TORCH.defaultBlockState().setValue(
					BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		}
	}

	private static void gallery(KingdomCanvas c) {
		if (!c.near(-4,-31,4,-15)) return;
		for (int z=-15;z>=-30;z--) {
			c.box(-2,1,z,2,4,z,Blocks.AIR);
			for (int x=-3;x<=3;x++) {
				boolean band=(z+31)%4==0;
				var stone=Math.abs(x)==2 ? Blocks.POLISHED_DIORITE : Blocks.SMOOTH_QUARTZ;
				c.put(x,0,z,band && Math.abs(x)!=1 ? Blocks.OCHRE_FROGLIGHT : stone);
				c.put(x,5,z,Math.abs(x)==1 && !band ? Blocks.PEARLESCENT_FROGLIGHT : stone);
				if (Math.abs(x)!=3) continue;
				c.box(x,1,z,x,4,z,band ? Blocks.QUARTZ_PILLAR : Blocks.PEARLESCENT_FROGLIGHT);
				c.put(x,2,z,band ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.GLOWSTONE);
			}
		}
		c.box(-3,0,-31,3,5,-31,Blocks.OBSIDIAN);
		for (int x=-3;x<=3;x++) PrismCourt.portal(c,x,-30,6,Direction.Axis.X,4,Math.abs(x)==3);
		c.put(0,0,-29,Blocks.LODESTONE);
	}

	private static void grove(KingdomCanvas c) {
		if (!c.near(-16,24,16,52)) return;
		c.put(4,1,38,Blocks.SKELETON_SKULL);
		for (int s:new int[]{-1,1}) {
			birch(c,s*7,33+s,8);
			birch(c,s*5,43+s,6);
			birch(c,s*9,39+s,10);
			for (int i=0;i<3;i++) {
				c.put(s*(3+i),0,36-i,Blocks.MOSS_BLOCK);
				c.put(s*(3+i),1,36-i,i==0 ? Blocks.BLUE_ORCHID : Blocks.FERN);
			}
		}
	}

	private static void birch(KingdomCanvas c,int x,int z,int h) {
		c.box(x,0,z,x,h,z,Blocks.BIRCH_LOG);
		for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
			int d=i*i+j*j;
			if (d==0 || d>10 || d>7 && RealmLandscape.hash(x+i,z+j)%2==0) continue;
			c.box(x+i,h-2,z+j,x+i,h+(d<=4 ? 1 : 0),z+j,Blocks.BIRCH_LEAVES);
		}
		c.put(x,h+1,z,Blocks.BIRCH_LEAVES);
		c.put(x,h+2,z,Blocks.BIRCH_LEAVES);
	}
}
