package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** An old saltwater intake below the eastern bank. Both ledges lead to the stair. */
public final class BeaconSewer {
	public static final BlockPos MOUTH=new BlockPos(1784,62,32);
	public static final BlockPos EXIT=new BlockPos(1646,86,42);
	private static final int[] ARCHES={1686,1696,1707,1718,1730,1742,1752,1762,1773,1781};

	private BeaconSewer() {}

	/** Running west from the landing at X1672 into the laboratory. */
	public static BlockPos stair(int x) { return new BlockPos(x,64+Math.clamp(1672-x,0,22),42); }

	static void paint(RealmLandscape land) {
		if (land.minX>1792 || land.minX+15<1645 || land.minZ>46 || land.minZ+15<24) return;
		var c=new KingdomCanvas(3,land.minX,land.minZ,land::state);
		if (c.near(1784,24,1792,40)) canopy(c);
		if (c.near(1672,28,1784,46)) cistern(c);
		if (c.near(1650,38,1671,46)) stairwell(c);
		if (c.near(1645,39,1654,45)) gallery(c);
	}

	private static void canopy(KingdomCanvas c) {
		// A hollowed-out turf shelf remains above the intake. The roots hang
		// over the water but do not fill the two-block dive under the lintel.
		for (int z=25;z<=40;z++) {
			int span=switch (z) {
				case 25,40 -> 2;
				case 26,27,36,39 -> 5;
				case 28,35 -> 6;
				case 37,38 -> 8;
				case 29,30 -> 4;
				default -> 3;
			};
			for (int dx=1;dx<=span;dx++) {
				int x=1784+dx;
				int top=dx<=2?69:68;
				boolean pier=z<=27 && dx<=3 || z>=37 && z<=39 && dx<=span-1;
				if (pier) {
					int stone=BeaconIsland.surface(x,z);
					c.box(x,stone,z,x,63,z,Blocks.TUFF);
					c.box(x,64,z,x,66,z,dx<=3?Blocks.MOSSY_COBBLESTONE:Blocks.ANDESITE);
				}
				c.box(x,67,z,x,top-1,z,Blocks.ROOTED_DIRT);
				c.put(x,top,z,dx<span?Blocks.MOSS_BLOCK:Blocks.AZALEA_LEAVES);
				int seed=hash(x,z);
				if (!pier && seed%4==0) c.put(x,66,z,Blocks.HANGING_ROOTS);
				if (seed%3==0) c.put(x,top+1,z,dx==span?Blocks.OAK_LEAVES:Blocks.FERN);
			}
		}
		c.box(1784,69,26,1788,69,26,Blocks.OAK_WOOD);
		c.box(1788,68,26,1788,69,28,Blocks.OAK_LEAVES);
		c.box(1789,67,37,1791,68,38,Blocks.AZALEA_LEAVES);
	}

	private static boolean rib(int x) {
		for (int at:ARCHES) if (x==at) return true;
		return false;
	}

	private static void cistern(KingdomCanvas c) {
		// Chebyshev distance around both corners preserves the dry ledge
		// from each outer pier, around the turn and onto the west landing.
		for (int x=Math.max(c.minX,1672);x<=Math.min(c.minX+15,1784);x++) {
			for (int z=Math.max(c.minZ,28);z<=Math.min(c.minZ+15,46);z++) {
				int intake=Math.max(Math.abs(z-32),1681-x);
				int elbow=Math.max(Math.abs(x-1681),Math.max(32-z,z-42));
				int landing=Math.max(Math.abs(z-42),x-1681);
				int side=Math.min(intake,Math.min(elbow,landing));
				if (side>4) continue;
				boolean wet=x>=1681 && Math.abs(z-32)<=2 || Math.abs(x-1681)<=2 && z>=32 && z<=42;
				boolean arch=rib(x) || x<=1685 && z==37;
				double stain=noise(x+z,z,5);
				Block stone=stain<-.17?Blocks.MOSSY_STONE_BRICKS:Blocks.STONE_BRICKS;
				Block rough=stain>.22?Blocks.COBBLESTONE:Blocks.MOSSY_COBBLESTONE;
				if (side==4) {
					c.box(x,62,z,x,64,z,arch?Blocks.POLISHED_TUFF:stone);
					c.put(x,65,z,arch?Blocks.CUT_COPPER.waxed().weathered():stone);
					c.box(x,66,z,x,68,z,arch?Blocks.STONE_BRICKS:rough);
					continue;
				}
				if (wet) {
					c.put(x,62,z,arch?Blocks.POLISHED_TUFF:stone);
					c.box(x,63,z,x,64,z,Blocks.WATER);
				} else {
					c.box(x,62,z,x,63,z,stone);
					c.put(x,64,z,arch?Blocks.POLISHED_TUFF:side==3?stone:Blocks.STONE_BRICKS);
				}
				if (x>=1783) {
					c.box(x,65,z,x,67,z,rough);
					if (!wet) c.put(x,64,z,Blocks.MOSSY_COBBLESTONE);
					continue;
				}
				int vault=side>=2 || arch?68:69;
				c.box(x,65,z,x,vault-1,z,Blocks.AIR);
				c.put(x,vault,z,arch?Blocks.STONE_BRICKS:rough);
				if (side==2 && arch) c.put(x,67,z,Blocks.POLISHED_TUFF);
			}
		}
		// Vanilla wall torches fasten just below each stone rib. A bare
		// ceiling can't support a torch, and both side walks stay clear.
		for (int x:ARCHES) {
			torch(c,x-1,67,30,Direction.WEST);
			torch(c,x+1,67,34,Direction.EAST);
		}
		c.put(1681,68,42,Blocks.CUT_COPPER.waxed().exposed());
		c.state(1681,67,42,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
	}

	private static void torch(KingdomCanvas c,int x,int y,int z,Direction face) {
		c.state(x,y,z,Blocks.WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,face));
	}

	private static void stairwell(KingdomCanvas c) {
		for (int x=Math.max(1650,c.minX);x<=Math.min(1671,c.minX+15);x++) {
			int y=stair(x).getY();
			for (int i=-3;i<=3;i++) {
				int z=42+i,side=Math.abs(i);
				if (side==3) {
					c.box(x,y-1,z,x,Math.min(y+4,85),z,Blocks.STONE_BRICKS);
					if (y<85) c.put(x,y+1,z,x%6==0?Blocks.CUT_COPPER.waxed().weathered():Blocks.MOSSY_STONE_BRICKS);
					continue;
				}
				c.put(x,y-1,z,Blocks.STONE_BRICKS);
				c.stair(x,y,z,side==2?Blocks.POLISHED_TUFF_STAIRS:Blocks.STONE_BRICK_STAIRS,Direction.WEST);
				if (y<86) c.box(x,y+1,z,x,Math.min(86,y+3),z,Blocks.AIR);
				if (y<=81) c.put(x,y+4,z,x%6==0?Blocks.POLISHED_TUFF:Blocks.MOSSY_COBBLESTONE);
			}
			if (x==1656 || x==1662 || x==1668) {
				torch(c,x,y+3,40,Direction.SOUTH);
				torch(c,x,y+3,44,Direction.NORTH);
			}
		}
	}

	private static void gallery(KingdomCanvas c) {
		c.box(1645,86,39,1649,86,45,Blocks.POLISHED_TUFF);
		c.box(1645,86,40,1649,86,44,Blocks.STONE_BRICKS);
		c.put(1646,86,42,Blocks.CHISELED_STONE_BRICKS);
		for (int z:new int[]{40,44}) c.put(1647,86,z,Blocks.CUT_COPPER.waxed().exposed());
		var bars=Blocks.COPPER_BARS.waxed().exposed().defaultBlockState();
		var rail=bars.setValue(BlockStateProperties.EAST,true).setValue(BlockStateProperties.WEST,true);
		for (int z:new int[]{39,45}) {
			for (int x=1650;x<=1654;x++) {
				boolean post=x==1650 || x==1654;
				c.put(x,86,z,post?Blocks.CUT_COPPER.waxed().exposed():Blocks.POLISHED_TUFF);
				c.state(x,87,z,post?Blocks.CHISELED_TUFF_BRICKS.defaultBlockState():rail);
				if (x==1650) c.put(x,88,z,Blocks.LANTERN);
			}
		}
		rail=bars.setValue(BlockStateProperties.NORTH,true).setValue(BlockStateProperties.SOUTH,true);
		for (int z=40;z<=44;z++) {
			c.put(1654,86,z,Blocks.POLISHED_TUFF);
			c.state(1654,87,z,rail);
		}
	}
}
