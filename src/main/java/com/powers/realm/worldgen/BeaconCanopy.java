package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.BeaconIsland.bough;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The flooded oaks have grown into one another. Follow their crowns above the south watch. */
final class BeaconCanopy {
	// X, trunk Z, north and south spread. Buttresses take root in the floor of the cove.
	private record Oak(int x,int z,int north,int south) {}
	private static final Oak[] SPAN={
			new Oak(1662,91,2,4), new Oak(1669,88,6,3), new Oak(1676,103,4,7),
			new Oak(1686,93,8,6), new Oak(1694,101,5,6), new Oak(1704,93,7,3),
			new Oak(1712,98,8,6), new Oak(1721,113,4,7), new Oak(1730,111,6,6),
			new Oak(1739,106,4,7), new Oak(1747,100,7,5), new Oak(1755,94,5,4),
			new Oak(1762,105,3,6), new Oak(1768,96,6,3), new Oak(1773,102,3,4)
	};

	private BeaconCanopy() {}

	static void paint(RealmLandscape land) {
		var c=new KingdomCanvas(3,land.minX,land.minZ,land::state);
		if (!c.near(1660,78,1776,119)) return;
		// The fringes grow a little higher than the saddle between two trees.
		for (int x=Math.max(1660,c.minX);x<=Math.min(1776,c.minX+15);x++) {
			var p=bough(x);
			int y=x==1660?83:p.getY();
			for (int z=Math.max(p.getZ()-9,c.minZ);z<=Math.min(p.getZ()+9,c.minZ+15);z++) {
				int j=z-p.getZ(),span=Math.abs(j);
				double bulge=0;
				for (var oak:SPAN) {
					double dx=(oak.x-x)/(oak.x<1760?7.5:5.4);
					if (Math.abs(dx)>=1) continue;
					double width=(j<0?oak.north:oak.south)+1.;
					bulge=Math.max(bulge,1-dx*dx-j*j/(width*width));
				}
				double wind=noise(x+81,z-17,4);
				if (span>1 && (bulge<=0 || bulge+.12*wind<=.05)) continue;
				int top=y+(span<2?0:(int)Math.round(.65*wind+.7*bulge));
				int low=Math.min(y,top)-(int)Math.round(.8+1.75*bulge);
				if (x<=1748 && Math.abs(z-BeaconIsland.patrol(x).getZ())<=3)
					low=Math.max(low,BeaconIsland.patrol(x).getY()+5);
				var leaf=wind>.48?Blocks.AZALEA_LEAVES:wind<-.3?Blocks.DARK_OAK_LEAVES:Blocks.OAK_LEAVES;
				if (low<=top) c.box(x,low,z,x,top,z,leaf);
			}
		}
		for (var oak:SPAN) if (c.near(oak.x-4,oak.z-9,oak.x+4,oak.z+9)) trunk(c,oak);
	}

	private static void trunk(KingdomCanvas c,Oak oak) {
		int x=oak.x,z=oak.z,root=BeaconIsland.surface(x,z);
		var seat=bough(x);
		int high=seat.getY()-1;
		int toward=Integer.signum(seat.getZ()-z);
		var bark=Blocks.DARK_OAK_WOOD;
		c.box(x,root,z,x,high,z,bark);
		int lean=(hash(x,z)&1)==0?-1:1;
		if (high-root>8) {
			c.box(x+lean,BeaconIsland.surface(x+lean,z),z,x+lean,high-5,z,bark);
			c.box(x+lean*2,BeaconIsland.surface(x+lean*2,z),z,x+lean*2,root+1,z,bark);
		}
		int j=z,h=Math.max(root+1,high-3);
		var branch=Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
		while (j!=seat.getZ()) {
			j+=toward;
			c.state(x,h,j,branch);
			if (h<high && Math.abs(j-seat.getZ())<3) c.put(x,++h,j,bark);
		}
		c.box(x,h,j,x,high,j,bark);
		// A broken limb exposed between two leaf fans makes the route legible from below.
		if (x==1676 || x==1694 || x==1712 || x==1739 || x==1762 || x==1773) {
			for (int i=-1;i<=1;i++) c.state(x,seat.getY(),j+i,branch);
		}
	}
}
