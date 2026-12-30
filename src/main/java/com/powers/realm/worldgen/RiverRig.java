package com.powers.realm.worldgen;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RiverYard.BEAM;
import static com.powers.realm.worldgen.RiverYard.BOTH;
import static com.powers.realm.worldgen.RiverYard.BRASS;
import static com.powers.realm.worldgen.RiverYard.INK;
import static com.powers.realm.worldgen.RiverYard.LEAD;
import static com.powers.realm.worldgen.RiverYard.POST;
import static com.powers.realm.worldgen.RiverYard.SHOE;
import static com.powers.realm.worldgen.RiverYard.STUD;
import static com.powers.realm.worldgen.RiverYard.casework;
import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** West bank loading gear and the shaded workshops at the edge of the clearing. */
final class RiverRig {
	private static final Block TAR=Blocks.DARK_OAK_WOOD;
	private static final Block LINE=Blocks.IRON_CHAIN;
	private static final Block STRUT=Blocks.STRIPPED_DARK_OAK_WOOD;
	private RiverRig() {}

	static void paint(KingdomCanvas c) {
		if (c.near(-48,-6,-14,11)) derrick(c);
		if (c.near(-48,13,-29,30)) forge(new KingdomLot(c,-39,21,3));
		if (c.near(-48,-27,-30,-10)) timber(new KingdomLot(c,-39,-19,0));
		if (c.near(26,0,47,20)) masons(c);

		// Red bells hang over the masons' benches. The thin brown parasols
		// on the opposite side keep sawdust out of the smith's yard.
		mushroom(c,37,16,20,10,8,true);
		mushroom(c,46,24,11,5,4,true);
		mushroom(c,30,3,12,6,5,false);
		mushroom(c,46,-13,17,8,7,true);
		mushroom(c,-46,-24,17,11,8,false);
		mushroom(c,-22,-20,12,6,5,true);
		mushroom(c,-48,-9,10,5,4,false);
	}

	// Jib rises in five pitches, supported directly over the axle. Two
	// hoist falls hang from the projecting nose, one either side of the load.
	private static void derrick(KingdomCanvas c) {
		var rig=new KingdomLot(c,0,0,0);
		c.box(-42,0,-4,-28,0,8,Blocks.COBBLESTONE);
		c.box(-40,0,-2,-30,0,6,Blocks.SPRUCE_PLANKS);
		for (int s:BOTH) {
			int z=2+3*s;
			c.box(-41,1,z,-29,1,z,INK);
			c.put(-41,2,z,STUD);
			c.put(-29,2,z,STUD);
			c.box(-36,2,z,-35,14,z,POST);
			c.box(-36,3,z,-35,3,z,BRASS);
			c.box(-36,10,z,-35,10,z,BRASS);
			for (int t:BOTH) for (int i=0;i<=4;i++) {
				int x=(t<0?-40:-31)-t*i;
				c.box(x,2+2*i,z,x,4+2*i,z,STRUT);
				c.put(x,3+2*i,z+s,BEAM);
			}
			c.box(-36,11,z,-35,13,z,POST);
			c.put(-35,12,z+s,STUD);
			c.state(-35,12,z+2*s,Blocks.IRON_TRAPDOOR.defaultBlockState()
					.setValue(BlockStateProperties.HORIZONTAL_FACING,s<0?NORTH:SOUTH).setValue(BlockStateProperties.OPEN,true));
			c.box(-38,14,z,-32,14,z,TAR);
			rig.corbel(-38,13,z,Blocks.DARK_OAK_STAIRS,EAST);
			rig.corbel(-32,13,z,Blocks.DARK_OAK_STAIRS,WEST);
			c.box(-35,1,z,-35,2,z,LEAD);
			c.put(-35,2,z+s,Blocks.SOUL_LANTERN);
			c.put(-35,1,z+s,SHOE);
		}
		c.box(-36,12,-1,-35,12,5,BEAM);
		c.box(-36,14,-1,-35,14,5,TAR);
		c.box(-36,15,-1,-35,15,5,BRASS);
		// Counterweight. The heel is carried between the two ash beams.
		c.box(-46,12,1,-38,12,3,TAR);
		c.box(-46,13,1,-39,13,3,Blocks.SPRUCE_SLAB);
		c.box(-45,7,1,-42,10,3,Blocks.COBBLED_DEEPSLATE);
		c.box(-45,8,1,-42,9,3,Blocks.OBSIDIAN);
		c.box(-46,6,0,-41,6,4,BEAM);
		for (int z:new int[]{0,4}) for (int x:new int[]{-45,-42}) {
			c.box(x,7,z,x,12,z,LINE);
			c.put(x,12,z,STUD);
		}
		for (int x=-40;x<=-16;x++) {
			int h=13+(x+40)/4;
			boolean tie=(x+40)%4==0;
			for (int z=1;z<=3;z++) {
				c.box(x,h,z,x,h+1,z,z==2?BEAM:TAR);
				c.put(x,h+2,z,tie?BRASS:Blocks.SPRUCE_SLAB);
			}
			if (tie) {
				c.box(x,h,0,x,h+1,0,BEAM);
				c.box(x,h,4,x,h+1,4,BEAM);
			}
		}
		// Lean the mast into the load, then run a narrow iron stay to the nose.
		for (int i=0;i<6;i++) {
			int x=-36+i/2;
			c.box(x,16+2*i,2,x,18+2*i,2,STRUT);
			c.put(x,17+2*i,1,i%2==1?STUD:BEAM);
		}
		c.box(-35,28,1,-33,28,3,TAR);
		c.put(-34,29,2,Blocks.SOUL_LANTERN);
		stay(c,-33,28,-18,21);
		stay(c,-35,28,-45,13);
		c.box(-18,19,2,-18,21,2,TAR);
		for (int z:new int[]{1,3}) {
			c.box(-17,9,z,-17,17,z,LINE);
			c.put(-17,17,z,STUD);
			c.box(-19,5,z,-15,5,z,BEAM);
		}
		c.box(-19,5,2,-15,5,2,BEAM);
		c.box(-18,6,1,-16,7,3,Blocks.OBSIDIAN);
		c.box(-18,8,1,-16,8,3,STRUT);
		for (int x:new int[]{-18,-16}) for (int z:new int[]{0,4}) {
			c.box(x,5,z,x,8,z,LINE);
			c.put(x,5,z,STUD);
			c.put(x,8,z,STUD);
		}
		wheel(new KingdomLot(c,-35,6,0));
		casework(c,-29,8,2,2);
		c.put(-31,1,8,Blocks.BARREL);
		c.put(-31,2,8,Blocks.LANTERN);
		c.put(-32,1,9,Blocks.CRAFTING_TABLE);
	}

	private static void stay(KingdomCanvas c,int x,int y,int end,int low) {
		int span=Math.abs(end-x),step=Integer.signum(end-x);
		var chain=LINE.defaultBlockState().setValue(BlockStateProperties.AXIS,Axis.X);
		int previous=y;
		for (int i=1;i<=span;i++) {
			int h=y-(y-low)*i/span,u=x+step*i;
			c.state(u,previous,2,chain);
			if (previous>h) c.box(u,h,2,u,previous-1,2,LINE);
			previous=h;
		}
	}

	private static void wheel(KingdomLot p) {
		// The axle extends from the foot of the braced frame to the hand drum.
		p.box(0,5,-7,0,5,2,BEAM);
		p.put(0,5,3,STUD);
		for (int s:BOTH) {
			p.box(3*s,4,2,3*s,6,2,TAR);
			p.box(-1,5+s*3,2,1,5+s*3,2,TAR);
			p.box(s,5,2,s*2,5,2,Blocks.STRIPPED_OAK_WOOD);
			p.box(0,5+s,2,0,5+2*s,2,Blocks.STRIPPED_OAK_WOOD);
			p.stair(2*s,3,2,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.corbel(2*s,7,2,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			p.put(s*2,5,3,Blocks.OAK_FENCE);
			p.box(-2,5+2*s,1,2,5+2*s,1,BEAM);
		}
		p.box(-2,1,2,2,1,2,INK);
		p.put(0,1,3,Blocks.POLISHED_BLACKSTONE_SLAB);
	}

	private static void forge(KingdomLot p) {
		p.box(-6,0,-7,6,0,7,Blocks.COBBLESTONE);
		p.box(-5,0,-5,5,0,5,Blocks.STONE_BRICKS);
		p.box(-5,1,-6,5,2,-6,INK);
		for (int v:new int[]{-6,0,6}) {
			for (int s:BOTH) {
				p.box(s*5,1,v,s*5,2,v,LEAD);
				p.box(s*5,3,v,s*5,6,v,POST);
				p.put(s*5,6,v,BRASS);
				p.corbel(s*4,5,v,Blocks.DARK_OAK_STAIRS,s<0?WEST:EAST);
				p.put(s*4,4,v,TAR);
			}
			p.box(-5,6,v,5,6,v,BEAM);
			p.box(0,7,v,0,10,v,POST);
			for (int s:BOTH) for (int i=1;i<=3;i++)
				p.box(s*i,10-i,v,s*i,11-i,v,BEAM);
		}
		// Slate repairs stop short of the old nether tiles on the windward side.
		for (int v=-7;v<=7;v++) for (int u=-7;u<=7;u++) {
			int a=Math.abs(u),h=12-a+(a>=5?1:0);
			boolean trim=Math.abs(v)==7||a==7;
			boolean changed=u< -2 && v>=-3 && v<=2;
			if (a==0) {
				p.put(u,h-1,v,TAR);
				p.put(u,h,v,Blocks.NETHER_BRICKS);
				p.put(u,h+1,v,Blocks.NETHER_BRICK_SLAB);
			} else {
				p.put(u,h-1,v,trim?TAR:Blocks.SPRUCE_PLANKS);
				p.stair(u,h,v,trim?Blocks.DARK_OAK_STAIRS:changed?Blocks.DEEPSLATE_TILE_STAIRS:
						Blocks.RED_NETHER_BRICK_STAIRS,u<0?EAST:WEST);
			}
		}
		// A pair of working furnaces under one flue. Warm light sits behind
		// a grate at the back of the hearth, clear of the work floor.
		p.box(-4,1,-6,0,4,-4,INK);
		p.box(-3,5,-6,-1,6,-4,Blocks.BRICKS);
		p.box(-3,7,-6,-2,14,-5,Blocks.BRICKS);
		p.box(-3,11,-6,-2,11,-5,INK);
		p.box(-3,15,-6,-2,15,-5,LEAD);
		p.put(-3,16,-6,Blocks.BRICK_WALL);
		p.put(-2,16,-5,Blocks.BRICK_WALL);
		p.workstation(-3,1,-4,Blocks.BLAST_FURNACE);
		p.workstation(-2,1,-4,Blocks.FURNACE);
		p.put(-3,2,-5,Blocks.SHROOMLIGHT);
		p.put(-2,2,-5,Blocks.SHROOMLIGHT);
		p.box(-3,2,-4,-2,2,-4,Blocks.COPPER_GRATE.waxed().exposed());
		p.box(-4,3,-4,0,3,-4,BRASS);
		p.put(-4,1,-2,Blocks.WATER_CAULDRON);
		p.workstation(2,1,-5,Blocks.SMITHING_TABLE);
		p.workstation(3,1,-5,Blocks.CRAFTING_TABLE);
		p.box(4,1,-5,4,2,-5,Blocks.BARREL);
		p.put(2,1,1,Blocks.STRIPPED_OAK_WOOD);
		p.put(2,2,1,Blocks.ANVIL);
		p.workstation(3,1,3,Blocks.GRINDSTONE);
		p.put(-3,1,4,Blocks.BARREL);
		p.put(-3,2,4,Blocks.LANTERN);
		p.put(-2,1,4,Blocks.CHEST);
		p.box(-5,1,-3,-5,1,-1,Blocks.COBBLED_DEEPSLATE);
		for (int u:new int[]{-2,2}) {
			p.put(u,5,6,LINE);
			p.hanging(u,4,6);
		}
	}

	private static void timber(KingdomLot p) {
		p.box(-6,0,-3,5,0,5,Blocks.PODZOL);
		p.box(-4,1,4,-4,2,4,POST);
		p.box(3,1,4,3,2,4,POST);
		p.box(-5,2,4,4,2,4,Blocks.STRIPPED_OAK_WOOD);
		p.put(2,3,4,Blocks.CRAFTING_TABLE);
		p.workstation(-2,1,3,Blocks.BARREL);
		p.put(-3,1,3,Blocks.CHEST);
		p.workstation(1,1,3,Blocks.STONECUTTER);
		p.box(-4,1,-2,2,1,0,Blocks.SPRUCE_WOOD);
		p.box(-4,2,-1,1,2,0,Blocks.STRIPPED_OAK_WOOD);
		p.box(-1,3,-1,1,3,0,Blocks.OAK_WOOD);
		p.workstation(4,1,-3,Blocks.CRAFTING_TABLE);
		p.put(4,1,-2,Blocks.BARREL);
		p.put(4,2,-2,Blocks.LANTERN);
		p.put(4,1,-1,Blocks.CHEST);
	}

	private static void masons(KingdomCanvas c) {
		c.box(28,0,7,42,0,14,Blocks.PACKED_MUD);
		c.box(29,1,10,32,1,10,BEAM);
		c.put(29,2,10,Blocks.LANTERN);
		c.put(31,1,10,Blocks.CRAFTING_TABLE);
		c.put(32,1,10,Blocks.STONECUTTER);
		c.put(33,1,10,Blocks.BARREL);
		c.put(33,2,10,Blocks.BARREL);
		c.put(32,1,12,Blocks.CHEST);
		c.box(39,1,9,40,1,14,Blocks.COBBLED_DEEPSLATE);
		c.box(39,2,11,40,2,13,Blocks.POLISHED_BLACKSTONE);
		c.put(39,3,12,Blocks.CHISELED_POLISHED_BLACKSTONE);
		c.put(38,1,9,Blocks.STONECUTTER);
		for (int i=0;i<=3;i++) {
			c.put(41+i,1,5,Blocks.POLISHED_BASALT);
			c.put(41+i,2,5,Blocks.POLISHED_BASALT);
			c.put(42+i,1,6,Blocks.SMOOTH_BASALT);
		}
		casework(c,44,11,2,1);
		casework(c,34,4,1,2);
	}

	// Each gill follows the same cap height on either side of a chunk boundary.
	private static void mushroom(KingdomCanvas c,int x,int z,int high,int w,int d,boolean red) {
		if (!c.near(x-w-1,z-d-1,x+w+1,z+d+1)) return;
		int lean=red?2:-1;
		for (int u=Math.max(-w,c.minX-x);u<=Math.min(w,c.minX+15-x);u++)
			for (int v=Math.max(-d,c.minZ-z);v<=Math.min(d,c.minZ+15-z);v++) {
				double a=u/(double)w,b=v/(double)d,r=a*a+b*b+.045*Math.sin(u*2.+v);
				if (r>1 || u>1 && v< -2 && u+v==1 && r>.63) continue;
				int seed=hash(x+u,z+v),y=high-(int)Math.round((red?4.7:2.2)*r);
				boolean gill=Math.abs(a)<.08 || Math.abs(b)<.06 || Math.abs(Math.abs(a)-Math.abs(b))<.065;
				Block skin=red?Blocks.RED_MUSHROOM_BLOCK:Blocks.BROWN_MUSHROOM_BLOCK;
				c.put(x+u,y-2,z+v,gill?Blocks.MUSHROOM_STEM:Blocks.SMOOTH_SANDSTONE);
				c.put(x+u,y-1,z+v,r>.78?skin:Blocks.MUSHROOM_STEM);
				c.put(x+u,y,z+v,red && seed%17==0?Blocks.CALCITE:skin);
				if (r>.75 && seed%8==0) c.put(x+u,y-3,z+v,skin);
			}
		for (int i=0;i<=Math.abs(lean);i++) {
			int u=x+(i-Math.abs(lean))*Integer.signum(lean);
			int lo=i==0?1:high/2+i*2-3,hi=i==Math.abs(lean)?high-2:high/2+i*2;
			c.box(u,lo,z,u,hi,z,Blocks.MUSHROOM_STEM);
			if (high>=15) c.box(u,lo,z+1,u,hi,z+1,Blocks.MUSHROOM_STEM);
		}
		c.box(x-1,high-4,z-1,x+1,high-3,z+1,Blocks.MUSHROOM_STEM);
		if (high>=15) {
			c.put(x,high-3,z-3,Blocks.SHROOMLIGHT);
			c.box(x,high-6,z-3,x,high-4,z-3,LINE);
			RiverYard.soul(c,x,high-7,z-3);
		}
	}
}
