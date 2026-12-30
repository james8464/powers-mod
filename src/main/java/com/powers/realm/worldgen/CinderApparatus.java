package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.CinderCourt.BRASS;
import static com.powers.realm.worldgen.CinderCourt.GRATE;
import static com.powers.realm.worldgen.CinderCourt.INK;
import static com.powers.realm.worldgen.CinderCourt.LIGHT;
import static com.powers.realm.worldgen.CinderCourt.LIP;
import static com.powers.realm.worldgen.CinderCourt.SIDES;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.EXTENDED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

/** Two dormant presses. The return line meets the brass course behind the throne. */
final class CinderApparatus {
	private static final Block STUD=Blocks.CHISELED_COPPER.waxed().unaffected();

	private CinderApparatus() {}

	static void paint(KingdomCanvas c) {
		for (int s:SIDES) {
			int x=10*s;
			if (!c.near(x-2,-72,x+2,-61) && !c.near(-7,-63,7,-61)) continue;
			c.box(2*s,-28,-61,7*s,-28,-61,BRASS);
			c.box(7*s,-28,-61,7*s,-28,-63,BRASS);
			c.box(7*s,-28,-63,x,-28,-63,BRASS);
			c.box(8*s,-28,-64,8*s,-28,-72,BRASS);
			for (int z:new int[]{-61,-63}) c.put(7*s,-28,z,STUD);
			c.put(8*s,-28,-72,STUD);
			if (!c.near(x-2,-67,x+2,-64)) continue;
			cell(c,x,s<0 ? Blocks.STAINED_GLASS.yellow() : Blocks.TINTED_GLASS);
		}
	}

	private static void cell(KingdomCanvas c,int x,Block glass) {
		c.box(x-2,-28,-67,x+2,-28,-64,BRASS);
		c.box(x,-28,-66,x,-28,-65,GRATE);
		c.put(x,-28,-64,STUD);
		c.box(x-1,-27,-64,x+1,-25,-64,glass);
		// Backlight the jaws through a single layer of glass, especially on the dark side.
		c.box(x-2,-27,-67,x+2,-25,-67,INK);
		c.box(x-1,-27,-67,x+1,-25,-67,LIGHT);
		c.box(x,-27,-67,x,-25,-67,STUD);
		c.box(x-2,-24,-67,x+2,-24,-64,LIP);
		c.box(x-1,-24,-66,x+1,-24,-64,BRASS);
		c.put(x,-24,-64,STUD);
		c.box(x,-24,-66,x,-24,-65,GRATE);
		for (int edge:SIDES) {
			int jamb=x+2*edge;
			// An observer on the central stair sees across the inside corner.
			// Raise its indicator above the glass. Keep the outer bank at eye level.
			if (Math.abs(jamb)==8) {
				c.box(jamb,-27,-64,jamb,-25,-64,glass);
				c.put(jamb,-24,-64,Blocks.REDSTONE_LAMP);
				c.put(jamb,-23,-64,LIGHT);
				c.put(jamb,-22,-64,LIP);
			} else {
				c.box(jamb,-27,-64,jamb,-26,-64,Blocks.REDSTONE_LAMP);
				c.put(jamb,-25,-64,LIGHT);
			}
			c.put(jamb,-25,-65,STUD);
			c.box(jamb,-27,-66,jamb,-25,-66,glass);
			// Matched stationary bases and heads. No power source or moving block entities.
			Direction inward=edge<0 ? Direction.EAST : Direction.WEST;
			var base=Blocks.PISTON.defaultBlockState().setValue(FACING,inward).setValue(EXTENDED,true);
			var jaw=Blocks.PISTON_HEAD.defaultBlockState().setValue(FACING,inward);
			for (int y=-27;y<=-26;y++) {
				c.state(jamb,y,-65,base);
				c.state(x+edge,y,-65,jaw);
			}
		}
	}
}
