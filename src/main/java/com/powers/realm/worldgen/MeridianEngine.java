package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** A water clock carried between four split piers. The lower dial can be read from beneath the bells. */
public final class MeridianEngine {
	public static final BlockPos SWITCH=Meridian.CENTRE.offset(0,2,8);
	private static final int DECK=33;
	private static final int[] SIDES={-1,1};

	private MeridianEngine() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-19,-19,19,19)) return;
		var p=new KingdomLot(c,0,0,0);
		for (int turn=0;turn<4;turn++) {
			var bay=p.at(0,0,turn);
			if (bay.near(3,3,15,15)) pier(bay.at(9,9,0));
			if (bay.near(-10,6,10,16)) {
				truss(bay);
				if (turn!=0) weight(bay,turn);
			}
		}
		if (c.near(-10,11,10,16)) dial(p);
		if (c.near(-12,-12,12,12)) gallery(c);
		if (c.near(-5,-7,5,6)) {
			crown(p);
			winding(p);
			lift(c);
		}
		if (c.near(-3,5,3,12)) console(c);
	}

	private static void pier(KingdomLot p) {
		p.box(-1,0,-1,1,60,1,Blocks.POLISHED_BLACKSTONE_BRICKS);
		for (int t=0;t<4;t++) {
			var face=p.at(0,0,t);
			face.box(-2,0,2,2,2,2,Blocks.DEEPSLATE_BRICKS);
			face.box(-1,0,3,1,1,3,Blocks.POLISHED_BLACKSTONE);
			face.box(-2,3,2,2,3,2,Blocks.STRIPPED_SPRUCE_WOOD);
			face.box(-1,4,2,1,7,2,Blocks.POLISHED_BLACKSTONE_BRICKS);
			face.put(0,2,3,Blocks.CHISELED_DEEPSLATE);
			face.stair(0,3,3,Blocks.DEEPSLATE_BRICK_STAIRS,NORTH);
			face.put(0,5,2,Trim.STUD);
			face.put(0,6,2,Trim.LAMP);
			face.stair(0,8,2,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
			for (int s:SIDES) {
				face.stair(s,2,3,Blocks.DEEPSLATE_BRICK_STAIRS,NORTH);
				face.box(s,8,1,s,17,1,Blocks.STRIPPED_DARK_OAK_LOG);
				face.put(s,11,1,Trim.STUD);
				face.corbel(s,15,2,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
				face.box(s,16,2,s,22,2,Blocks.POLISHED_BASALT);
				face.put(s,22,2,Blocks.CHISELED_DEEPSLATE);
			}
			face.box(0,8,1,0,18,1,Trim.OLD);
			face.put(0,11,1,Blocks.CHISELED_POLISHED_BLACKSTONE);
			face.put(0,12,1,Trim.LAMP);
			face.box(0,13,2,0,21,2,Blocks.IRON_CHAIN);
			face.put(0,22,2,Trim.STUD);
			face.box(-2,23,2,2,25,2,Blocks.DEEPSLATE_TILES);
			face.box(-2,26,2,2,31,2,Blocks.STRIPPED_SPRUCE_WOOD);
			face.box(-1,26,3,1,26,3,Trim.BRASS);
			face.box(-1,27,3,1,30,3,Blocks.DEEPSLATE_BRICKS);
			face.box(0,28,3,0,29,3,Trim.LAMP);
			face.box(-2,31,3,2,31,3,Trim.OLD);
			face.box(-1,32,2,1,41,2,Blocks.DEEPSLATE_BRICKS);
			face.put(0,36,2,Trim.LAMP);
			face.put(0,37,2,Trim.STUD);
			capital(face);
		}
	}

	private static void capital(KingdomLot p) {
		p.box(-2,42,2,2,59,2,Blocks.DEEPSLATE_TILES);
		p.box(-1,43,3,1,46,3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.box(-2,47,3,2,50,3,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(-3,51,3,3,58,3,Blocks.DEEPSLATE_BRICKS);
		for (int s:SIDES) {
			p.box(s,42,2,s,50,2,Trim.OLD);
			p.corbel(s,42,3,Blocks.DARK_OAK_STAIRS,NORTH);
			p.box(s*2,49,4,s*2,54,4,Blocks.POLISHED_BASALT);
			p.put(s*2,51,4,Trim.STUD);
			p.corbel(s,53,5,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,NORTH);
			p.box(s,54,5,s,56,5,Blocks.GOLD_BLOCK);
			p.put(s,55,5,Trim.LAMP);
		}
		p.box(0,44,3,0,48,3,Trim.BRASS);
		p.corbel(0,48,4,Blocks.SPRUCE_STAIRS,NORTH);
		p.box(-1,49,4,1,53,4,Blocks.POLISHED_BLACKSTONE);
		p.box(0,50,4,0,55,4,Trim.LAMP);
		p.box(-3,54,4,3,57,4,Trim.BRASS);
		p.box(0,54,5,0,56,5,Trim.LAMP);
		p.box(-3,57,5,3,57,5,Trim.STUD);
		p.box(-4,58,4,4,59,5,Blocks.DEEPSLATE_TILES);
		p.box(-4,59,6,4,59,6,Trim.BRASS);
		p.box(-5,60,0,5,60,6,Blocks.POLISHED_BLACKSTONE_BRICKS);
	}

	// Reclaimed spruce joints on the inside, jack blocks and exposed piston faces on the outside.
	private static void truss(KingdomLot p) {
		for (int s:SIDES) {
			p.box(9*s,0,13,9*s,0,16,Trim.OLD);
			p.put(9*s,0,15,Trim.LAMP);
			p.box(s*5,0,8,s*6,0,9,Blocks.CHISELED_DEEPSLATE);
			p.box(s*6,0,10,s*7,0,10,Trim.BRASS);
			p.put(s*6,0,9,Trim.STUD);
			for (int d=0;d<6;d++) {
				int x=s*(7-d), y=17+2*d-d/3;
				p.box(x,y,8,x,y+4,10,Blocks.POLISHED_BLACKSTONE_BRICKS);
				p.box(x,y+1,11,x,y+3,11,Blocks.STRIPPED_SPRUCE_LOG);
				p.workstation(x,y+2,11,Blocks.PISTON);
				p.put(x,y+3,8,d%2==0?Trim.BRASS:Trim.STUD);
				p.corbel(x,y-1,9,Blocks.DEEPSLATE_BRICK_STAIRS,s<0?WEST:EAST);
				p.put(x,y+4,10,Trim.BRASS);
				if (d==1 || d==4) {
					p.box(x,y+2,12,x,y+5,12,Blocks.IRON_CHAIN);
					p.put(x,y+6,12,Trim.STUD);
					p.put(x,y+1,12,Trim.LAMP);
				}
			}
			p.box(5*s,0,12,5*s,0,13,Trim.OLD);
			p.box(6*s,44,9,8*s,46,10,Blocks.POLISHED_BLACKSTONE);
			p.box(5*s,51,9,8*s,53,10,Blocks.STRIPPED_SPRUCE_WOOD);
		}
		p.box(-6,29,9,6,31,10,Blocks.DEEPSLATE_TILES);
		p.box(-5,31,11,5,31,11,Trim.BRASS);
		p.box(-2,28,10,2,29,11,Blocks.STRIPPED_SPRUCE_WOOD);
		p.put(0,28,12,Trim.LAMP);
		p.put(0,29,12,Trim.STUD);
		p.box(-7,56,9,7,57,11,Blocks.POLISHED_BLACKSTONE_BRICKS);
		p.box(-7,58,10,7,59,10,Trim.BRASS);
		p.box(-7,60,9,7,60,12,Blocks.DEEPSLATE_TILES);
	}

	private static void weight(KingdomLot p,int turn) {
		// Three different heights leave the paths of the suspended counterweights legible.
		int y=turn==1?44:turn==2?40:47;
		for (int s:SIDES) {
			p.box(s,54,10,s,55,10,Trim.STUD);
			p.box(s,y+2,10,s,53,10,Blocks.IRON_CHAIN);
			p.workstation(2*s,y,10,Blocks.PISTON);
			p.box(s,y-1,10,s,y+1,10,Trim.BRASS);
		}
		p.box(0,y-2,10,0,y+2,10,Blocks.POLISHED_BLACKSTONE);
		p.put(0,y,11,Trim.LAMP);
		p.put(0,y,9,Trim.STUD);
		p.put(0,y-2,10,Blocks.GOLD_BLOCK);
	}

	// A clock face set into the south capitals. The minute hand sits a block in front of the hour.
	private static void dial(KingdomLot p) {
		for (int x=-9;x<=9;x++) for (int y=-9;y<=9;y++) {
			int d=x*x+y*y;
			if (d>90) continue;
			p.put(x,49+y,11,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.put(x,49+y,12,d<45?Blocks.DEEPSLATE_TILES:d<62?Trim.LAMP:Trim.OLD);
			if (d>=72) p.put(x,49+y,13,Blocks.POLISHED_BLACKSTONE);
			else if (d>=60) p.put(x,49+y,13,Trim.BRASS);
			else if (d>=45) p.put(x,49+y,13,Blocks.STAINED_GLASS.yellow());
		}
		for (int[] tick:new int[][]{{0,7},{4,6},{6,4},{7,0},{6,-4},{4,-6},{0,-7},{-4,-6},{-6,-4},{-7,0},{-6,4},{-4,6}}) {
			int x=tick[0],y=tick[1];
			p.put(x,49+y,13,Blocks.GOLD_BLOCK);
			p.put(x,49+y,14,x*y==0?Trim.LAMP:Trim.STUD);
		}
		p.box(0,49,13,0,49,15,Trim.STUD);
		p.line(0,49,13,-4,51,13,Blocks.GOLD_BLOCK);
		p.line(-1,49,13,-4,50,13,Blocks.GOLD_BLOCK);
		p.line(0,49,14,5,52,14,Blocks.SMOOTH_QUARTZ);
		p.line(1,49,14,5,51,14,Blocks.SMOOTH_QUARTZ);
		p.put(0,49,15,Trim.LAMP);
		p.put(0,55,14,Trim.STUD);
	}

	private static void gallery(KingdomCanvas c) {
		// A double-thick chamfer keeps the diagonal corners closed. The amber floor
		// lights also pick out twelve hours on the underside of the gallery.
		var lip=Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,SlabType.TOP);
		for (int x=Math.max(-12,c.minX);x<=Math.min(12,c.minX+15);x++)
			for (int z=Math.max(-12,c.minZ);z<=Math.min(12,c.minZ+15);z++) {
				int a=Math.abs(x),b=Math.abs(z),d=x*x+z*z;
				if (a+b>17) continue;
				boolean rim=a==12 || b==12 || a+b>=16;
				boolean hour=a==0 && b==8 || a==8 && b==0 || a==4 && b==7 || a==7 && b==4;
				c.put(x,32,z,rim?Trim.OLD:d<=52?Blocks.POLISHED_BLACKSTONE:Blocks.STRIPPED_SPRUCE_WOOD);
				c.put(x,DECK,z,rim?Trim.BRASS:hour?Trim.LAMP:d>=55 && d<73?Trim.OLD:
						a==0 || b==0?Blocks.STRIPPED_OAK_WOOD:Blocks.SPRUCE_PLANKS);
				if (d<=56) c.put(x,31,z,Blocks.DEEPSLATE_TILES);
				else if (d<=75) c.put(x,31,z,hour?Trim.LAMP:Trim.BRASS);
				else if (rim) c.state(x,31,z,lip);
				if (rim && (a<8 || b<8)) {
					boolean post=a==0 || b==0 || a==4 || b==4;
					c.put(x,34,z,post?Blocks.STRIPPED_SPRUCE_WOOD:Blocks.GLASS);
					c.put(x,35,z,post?Trim.STUD:Blocks.GLASS);
					if (post) c.put(x,36,z,Blocks.LANTERN);
				}
			}
		c.line(-2,30,1,-4,30,2,Blocks.GOLD_BLOCK);
		c.line(2,30,1,6,30,3,Blocks.SMOOTH_QUARTZ);
		c.put(-2,30,2,Blocks.GOLD_BLOCK);
		c.put(2,30,2,Blocks.SMOOTH_QUARTZ);
	}

	private static void crown(KingdomLot p) {
		p.box(-1,43,-1,1,60,1,Blocks.POLISHED_BLACKSTONE);
		p.put(0,42,0,Blocks.GOLD_BLOCK);
		p.put(0,41,0,Trim.LAMP);
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-1,45,2,1,60,2,Trim.BRASS);
			f.box(-1,48,2,1,54,2,Blocks.SHROOMLIGHT);
			f.box(-1,48,3,1,54,3,Blocks.STAINED_GLASS.orange());
			f.box(0,49,3,0,53,3,Blocks.GLASS);
			f.box(-2,47,3,2,47,3,Blocks.POLISHED_BLACKSTONE_BRICKS);
			f.box(-2,55,3,2,55,3,Blocks.POLISHED_BLACKSTONE_BRICKS);
			f.box(2,47,2,2,55,2,Blocks.STRIPPED_SPRUCE_LOG);
			f.box(3,47,3,3,60,3,Blocks.IRON_CHAIN);
			f.put(3,47,3,Trim.STUD);
			f.hanging(3,46,3);
			f.workstation(0,44,2,Blocks.PISTON);
			f.put(0,43,1,Trim.STUD);
			f.put(0,44,1,Trim.BRASS);
			f.box(-1,57,3,1,59,3,Trim.STUD);
			// The dome rises above this bearing. Carry the spindle back to the capitals.
			f.box(-5,60,3,5,60,4,Blocks.DEEPSLATE_BRICKS);
			f.box(-4,59,3,4,59,3,Blocks.STRIPPED_SPRUCE_WOOD);
			f.put(3,59,3,Trim.STUD);
			f.put(-3,59,3,Trim.STUD);
		}
	}

	private static void winding(KingdomLot p) {
		// Leave the centres of both long windows clear. Slim vertical rods
		// stand proud of the pistons which clamp the water jacket to the frame.
		for (int s:SIDES) {
			int x=2*s;
			p.box(x,0,-5,x,2,1,Blocks.DEEPSLATE_BRICKS);
			p.box(x,3,-4,x,30,-4,Trim.OLD);
			p.box(x,3,0,x,30,0,Trim.BRASS);
			p.box(x,3,-2,x,30,-2,Blocks.STRIPPED_DARK_OAK_LOG);
			p.box(x,3,1,x,5,1,Blocks.STRIPPED_SPRUCE_LOG);
			p.put(x,5,1,Trim.STUD);
			p.hanging(x,4,2);
			p.put(x,5,2,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(s,4,2,s,5,2,Trim.BRASS);
			p.box(s,1,-6,s,2,-6,Blocks.POLISHED_BLACKSTONE_BRICKS);
			p.put(s,3,-6,Blocks.SOUL_LANTERN);
			p.box(3*s,4,-2,3*s,29,-2,Blocks.IRON_CHAIN);
			for (int y:new int[]{6,14,23,29}) {
				var side=p.at(x,-2,s<0?1:3);
				side.box(-3,y,0,3,y,0,Blocks.DEEPSLATE_BRICKS);
				side.box(-2,y+1,0,2,y+1,0,Trim.STUD);
				side.box(-1,y,1,1,y,1,Blocks.STRIPPED_SPRUCE_WOOD);
				for (int r:SIDES) {
					side.workstation(r*2,y,1,Blocks.PISTON);
					side.put(3*r,y,1,Trim.BRASS);
					side.put(r,y+1,1,Trim.LAMP);
				}
				side.put(0,y,1,Blocks.CHISELED_POLISHED_BLACKSTONE);
				side.corbel(0,y-1,1,Blocks.SPRUCE_STAIRS,NORTH);
			}
			p.box(x,31,-4,x,31,0,Trim.STUD);
		}
		p.put(0,4,2,Trim.LAMP);
		p.put(0,5,2,Blocks.GOLD_BLOCK);
		p.box(-1,0,2,1,0,3,Trim.BRASS);
		p.put(0,0,3,Blocks.OCHRE_FROGLIGHT);
	}

	private static void lift(KingdomCanvas c) {
		for (int z:new int[]{0,-4}) {
			boolean up=z==0;
			Block colour=up?Blocks.STAINED_GLASS.yellow():Blocks.STAINED_GLASS.cyan();
			for (int s:SIDES) {
				c.box(s,1,z,s,DECK,z,Blocks.GLASS);
				c.box(0,1,z+s,0,DECK,z+s,Blocks.GLASS);
				for (int end:SIDES) {
					c.box(s,1,z+end,s,DECK,z+end,colour);
					for (int y:new int[]{1,5,9,15,20,24,29,32})
						c.put(s,y,z+end,y==1 || y==29?Trim.STUD:up?Trim.LAMP:Blocks.SEA_LANTERN);
				}
			}
			for (int y:new int[]{4,10,16,22,28}) {
				c.put(-1,y,z,up?Trim.LAMP:Blocks.SEA_LANTERN);
				c.put(1,y,z,up?Trim.LAMP:Blocks.SEA_LANTERN);
			}
			var facing=up?SOUTH:NORTH;
			int sill=up?1:3;
			var door=(up?Blocks.COPPER_DOOR.waxed().exposed():Blocks.COPPER_DOOR.waxed().weathered())
					.defaultBlockState().setValue(DoorBlock.OPEN,true).setValue(DoorBlock.FACING,facing)
					.setValue(DoorBlock.HINGE,up?DoorHingeSide.LEFT:DoorHingeSide.RIGHT);
			c.state(0,sill,z+facing.getStepZ(),door.setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER));
			c.state(0,sill+1,z+facing.getStepZ(),door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
		}
		var water=Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN,false);
		c.put(0,0,0,Blocks.SOUL_SAND);
		c.put(0,0,1,Trim.STUD);
		for (int y=1;y<=DECK;y++) c.state(0,y,0,water);

		// The dry down tube finishes in a four-deep tank. A sill raises the open
		// copper door to the waterline so a swimmer can coast straight out.
		c.box(0,5,-4,0,DECK,-4,Blocks.AIR);
		c.box(0,1,-4,0,4,-4,Blocks.WATER);
		c.put(0,0,-4,Blocks.SEA_LANTERN);
		c.box(0,0,-5,0,2,-5,Trim.OLD);
		c.put(0,1,-6,Blocks.POLISHED_BLACKSTONE);
		c.stair(0,2,-6,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,SOUTH);
		c.stair(0,1,-7,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,SOUTH);
		c.box(-1,34,-5,1,36,-5,Blocks.STAINED_GLASS.cyan());
		for (int s:SIDES) {
			c.box(s,34,-4,s,36,-4,Blocks.GLASS);
			c.box(s,34,-3,s,36,-3,Trim.OLD);
			c.put(s,35,-3,Blocks.SEA_LANTERN);
		}
		c.box(-1,37,-5,1,37,-3,Blocks.POLISHED_BLACKSTONE_BRICKS);
		c.put(0,37,-3,Blocks.SEA_LANTERN);
		c.put(0,33,-3,Trim.STUD);
		c.put(0,33,-2,Blocks.SEA_LANTERN);
	}

	private static void console(KingdomCanvas c) {
		var p=new KingdomLot(c,0,7,0);
		p.box(-2,0,-2,2,0,2,Blocks.DEEPSLATE_BRICKS);
		p.box(-1,0,-1,1,0,1,Trim.OLD);
		p.put(0,1,0,Blocks.CHISELED_DEEPSLATE);
		p.put(0,2,0,Blocks.GOLD_BLOCK);
		p.put(0,3,0,Blocks.REDSTONE_LAMP);
		p.put(0,4,0,Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
		for (int s:SIDES) {
			p.stair(s,1,0,Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS,s<0?EAST:WEST);
			p.put(2*s,0,3,Trim.STUD);
			p.put(2*s,0,4,Trim.BRASS);
			p.put(2*s,0,5,Trim.LAMP);
			p.put(s,0,2,Trim.BRASS);
		}
		c.state(0,2,8,Blocks.STONE_BUTTON.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
				.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
	}

	private static final class Trim {
		static final Block STUD=Blocks.CHISELED_COPPER.waxed().exposed();
		static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
		static final Block OLD=Blocks.CUT_COPPER.waxed().weathered();
		static final Block LAMP=Blocks.OCHRE_FROGLIGHT;
	}
}
