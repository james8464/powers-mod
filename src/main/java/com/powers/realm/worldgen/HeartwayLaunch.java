package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.ColourKingdom.LAUNCH_FLOOR_Y;
import static com.powers.realm.ColourKingdom.LAUNCH_X;
import static com.powers.realm.ColourKingdom.LAUNCH_Z;

/** An east-facing sunrise in the paving behind the reading garden. Leave the sky above the stone open. */
final class HeartwayLaunch {
	private HeartwayLaunch() {}

	static void paint(RealmLandscape land) {
		int left = land.minX - LAUNCH_X, north = land.minZ - LAUNCH_Z;
		if (left > 4 || left + 15 < -9 || north > 4 || north + 15 < -4) return;
		var c = new KingdomCanvas(1, left, north, (x,y,z,state) ->
				land.state(LAUNCH_X+x, LAUNCH_FLOOR_Y+y, LAUNCH_Z+z, state));
		var bronze = Blocks.CUT_COPPER.waxed().exposed();
		var amber = Blocks.STAINED_GLASS.orange();
		// Branch from the edge of the south avenue. Two shallow flights face the rising sun.
		for (int x=-9; x<=-5; x++) {
			c.box(x,-2,-1,x,-2,1,Blocks.SMOOTH_QUARTZ);
			c.put(x,-2,0,x==-6 ? Blocks.OCHRE_FROGLIGHT : bronze);
			for (int side : new int[]{-2,2}) c.put(x,-2,side,Blocks.DARK_PRISMARINE);
		}
		for (int z=-1; z<=1; z++) {
			c.stair(-4,-1,z,Blocks.STONE_BRICK_STAIRS,Direction.EAST);
			c.stair(-3,0,z,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.EAST);
		}
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int a=Math.abs(x), b=Math.abs(z);
			if (a+b>5) continue;
			c.put(x,-1,z,a+b<=2 ? Blocks.OCHRE_FROGLIGHT : Blocks.TUFF_BRICKS);
			if (x==-3 && b<=1) continue;
			var tile = a+b==0 ? Blocks.LODESTONE : a+b==1 ? Blocks.GOLD_BLOCK
					: a+b==2 ? amber : a==3 || b==3 ? bronze : Blocks.SMOOTH_QUARTZ;
			c.put(x,0,z,tile);
		}
		// Low lamp cheeks frame the steps. The longer amber rays pick out the eastern edge.
		for (int s : new int[]{-1,1}) {
			c.put(-4,-1,2*s,Blocks.POLISHED_TUFF);
			c.put(-4,0,2*s,Blocks.STONE_BRICK_SLAB);
			c.put(-3,0,2*s,Blocks.CHISELED_STONE_BRICKS);
			c.put(-3,1,2*s,Blocks.LANTERN);
			c.put(2,-1,2*s,Blocks.OCHRE_FROGLIGHT);
			c.put(2,0,2*s,amber);
			c.put(3,1,2*s,Blocks.LANTERN);
			c.stair(1,-1,4*s,Blocks.STONE_BRICK_STAIRS,s>0 ? Direction.NORTH : Direction.SOUTH);
			c.stair(1,0,3*s,Blocks.SMOOTH_QUARTZ_STAIRS,s>0 ? Direction.NORTH : Direction.SOUTH);
		}
		c.stair(4,-1,0,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
		c.stair(3,0,0,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.WEST);
	}
}
