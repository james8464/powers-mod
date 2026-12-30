package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.powers.realm.worldgen.RealmLandscape.hash;

/** Orange's orchard meeting house. A pair of cross gables lights the long sleeping loft. */
final class CouncilHall {
	private static final int[] SIDES={-1,1};
	private static final Block FRAME=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block TILE=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block PITCH=Blocks.CUT_COPPER_STAIRS.waxed().unaffected();
	private static final Block AMBER=Blocks.STAINED_GLASS.orange();

	private CouncilHall() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		c.box(-15,0,-13,15,0,13,Blocks.DARK_OAK_PLANKS);
		c.box(-14,16,-12,14,16,12,Blocks.OAK_PLANKS);
		for (int s:SIDES) {
			var end=p.at(0,s*13,s<0?2:0);
			var flank=p.at(15*s,0,s<0?1:3);
			wall(end,15,s<0?1:2);
			wall(flank,13,0);
			flank.box(-13,17,0,13,18,0,FRAME);
			gable(end);
		}
		roof(c);
		for (int s:SIDES) dormer(p.at(15*s,0,s<0?1:3));
		porch(c,p);
		chimney(c);
		CouncilRooms.paint(c);
	}

	private static void wall(KingdomLot face,int edge,int entry) {
		if (!face.near(-edge,0,edge,3)) return;
		face.box(-edge,1,0,edge,7,0,Blocks.BRICKS);
		face.box(-edge,8,0,edge,16,0,Blocks.STRIPPED_OAK_WOOD);
		for (int y:new int[]{1,7,8,15,16}) {
			face.box(-edge,y,0,edge,y,0,y==1?Blocks.POLISHED_GRANITE:FRAME);
			face.box(-edge,y,1,edge,y,1,y==1?Blocks.BRICK_SLAB:Blocks.DARK_OAK_SLAB);
		}
		for (int s:SIDES) {
			int[] ribs=edge==15?new int[]{5,10,15}:new int[]{3,8,13};
			for (int a:ribs) {
				int x=a*s;
				face.box(x,1,0,x,16,1,FRAME);
				face.box(x,1,2,x,2,2,Blocks.BRICKS);
				face.stair(x,3,2,Blocks.POLISHED_GRANITE_STAIRS,Direction.NORTH);
				face.box(x,6,2,x,8,2,Blocks.STRIPPED_SPRUCE_WOOD);
				face.corbel(x,5,2,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				face.corbel(x,15,2,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
				if (a!=edge) {
					face.shutter(x,9,2,Blocks.DARK_OAK_TRAPDOOR);
					face.box(x,10,1,x,13,1,Blocks.STRIPPED_SPRUCE_WOOD);
				}
			}
			for (int n=1;n<ribs.length;n++) {
				int mid=ribs[n]*s;
				for (int base:new int[]{2,10}) {
					for (int k=1;k<=4;k++) {
						int x=mid-s*k;
						face.box(x,base,0,x,base+4,0,k==1 || k==4?Blocks.STRIPPED_SPRUCE_WOOD:Blocks.GLASS);
						face.put(x,base+4,0,k==1 || k==4?FRAME:AMBER);
						face.put(x,base-1,1,k==1 || k==4?Blocks.BRICKS:Blocks.SMOOTH_SANDSTONE_SLAB);
						if (k==1 || k==4) {
							for (int y=base;y<base+3;y++) face.shutter(x,y,1,Blocks.SPRUCE_TRAPDOOR);
						} else face.corbel(x,base+4,1,Blocks.OAK_STAIRS,k==2 && s>0 || k==3 && s<0?
								Direction.EAST:Direction.WEST);
					}
				}
				if ((n==1)==(s<0)) {
					planter(face,mid-3*s);
					int side=mid-s;
					face.put(side,8,2,Blocks.FLOWERING_AZALEA_LEAVES);
					face.put(side,7,2,Blocks.AZALEA_LEAVES);
					face.put(side,6,2,Blocks.HANGING_ROOTS);
				}
			}
		}
		int w=entry==0?2:4;
		for (int x=-w;x<=w;x++) {
			int drop=Math.max(0,Math.abs(x)-w+2);
			if (entry!=1) {
				face.box(x,2,0,x,6-drop,0,Blocks.GLASS);
				face.put(x,6-drop,0,Blocks.STAINED_GLASS.yellow());
			}
			face.box(x,9,0,x,14-drop,0,Math.abs(x)==w-1?FRAME:Blocks.GLASS);
			face.put(x,14-drop,0,AMBER);
			face.corbel(x,15-drop,1,Blocks.SPRUCE_STAIRS,x<0?Direction.WEST:Direction.EAST);
		}
	}

	private static void planter(KingdomLot face,int x) {
		face.box(x-1,1,1,x+1,1,1,Blocks.DIRT);
		for (int k=-1;k<=1;k++) {
			face.shutter(x+k,1,2,Blocks.DARK_OAK_TRAPDOOR);
			face.put(x+k,2,1,k==0?Blocks.WHITE_TULIP:k==1?Blocks.ORANGE_TULIP:Blocks.OXEYE_DAISY);
		}
	}

	private static void porch(KingdomCanvas c,KingdomLot p) {
		if (!c.near(-7,-18,7,-13)) return;
		c.box(-5,0,-17,5,0,-14,Blocks.STONE_BRICKS);
		c.box(-3,0,-17,2,0,-13,Blocks.POLISHED_ANDESITE);
		for (int s:SIDES) {
			int x=s<0?-4:3;
			c.box(x,1,-16,x,2,-16,Blocks.BRICKS);
			c.box(x,3,-16,x,5,-16,FRAME);
			c.put(x,1,-15,Blocks.POLISHED_GRANITE);
			p.corbel(x,5,-15,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			p.hanging(x+s,4,-16);
			c.put(x+s,5,-16,FRAME);
			c.box(x,1,-13,x,4,-13,FRAME);
			c.put(x-s,2,-13,AMBER);
			c.put(x-s,3,-13,Blocks.GLASS);
			c.put(x-s,4,-13,AMBER);
			c.box(x-2*s,1,-14,x-2*s,2,-14,Blocks.BRICKS);
			c.stair(x-2*s,3,-14,Blocks.BRICK_STAIRS,Direction.SOUTH);
		}
		for (int x=-1;x<=0;x++) {
			var door=Blocks.ACACIA_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.SOUTH)
					.setValue(DoorBlock.HINGE,x==-1?DoorHingeSide.RIGHT:DoorHingeSide.LEFT);
			c.put(x,1,-14,Blocks.AIR);
			c.state(x,1,-13,door);
			c.state(x,2,-13,door.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER));
			c.put(x,4,-13,Blocks.OCHRE_FROGLIGHT);
			c.put(x,4,-14,Blocks.ACACIA_TRAPDOOR);
		}
		c.box(-2,3,-13,1,3,-13,Blocks.CHISELED_RED_SANDSTONE);
		c.box(-5,5,-16,4,5,-16,FRAME);
		for (int x:new int[]{-4,3}) {
			int in=x<0?1:-1;
			c.put(x,3,-16,Blocks.CUT_COPPER.waxed().exposed());
			p.corbel(x+in,4,-16,Blocks.DARK_OAK_STAIRS,x<0?Direction.WEST:Direction.EAST);
			c.stair(x,3,-17,Blocks.POLISHED_GRANITE_STAIRS,Direction.SOUTH);
			c.box(x,1,-17,x,2,-17,Blocks.POLISHED_GRANITE);
		}
		for (int x=-3;x<=2;x++) {
			c.put(x,5,-16,x==-1 || x==0?Blocks.CHISELED_RED_SANDSTONE:Blocks.STRIPPED_SPRUCE_WOOD);
			if (x==-1 || x==0) p.at(x,-17,2).shutter(0,5,0,Blocks.ACACIA_TRAPDOOR);
		}
		for (int z=-17;z<=-14;z++) {
			int y=6+(z+17)/2;
			for (int x=-6;x<=5;x++) {
				if ((z&1)==1) c.stair(x,y,z,x==-6 || x==5?Blocks.DARK_OAK_STAIRS:PITCH,Direction.SOUTH);
				else c.put(x,y,z,x==-6 || x==5?FRAME:TILE);
			}
		}
		// The timber lintel carries a little cross gable. Copper turns over the two ends of the bargeboard.
		for (int side:SIDES) {
			int x=side<0?-4:3;
			Direction inward=side<0?Direction.EAST:Direction.WEST;
			c.put(x,1,-17,Blocks.CHISELED_RED_SANDSTONE);
			c.put(x,2,-17,Blocks.BRICKS);
			c.put(x,3,-17,Blocks.CUT_COPPER.waxed().exposed());
			c.put(x,4,-17,FRAME);
			c.put(x,5,-17,Blocks.STRIPPED_ACACIA_LOG);
			p.corbel(x-side,5,-17,Blocks.DARK_OAK_STAIRS,inward.getOpposite());
			c.put(x-side,4,-17,Blocks.IRON_CHAIN);
			p.hanging(x-side,3,-17);
			c.put(x+side,5,-17,Blocks.DARK_OAK_SLAB);
			c.put(x+side,6,-17,Blocks.CUT_COPPER.waxed().exposed());
			c.stair(x,6,-17,Blocks.DARK_OAK_STAIRS,inward);
			for (int k=2;k<=3;k++) {
				int r=x-k*side;
				c.put(r,6,-17,k==2?FRAME:Blocks.STRIPPED_ACACIA_WOOD);
				c.stair(r,7,-17,k==2?Blocks.DARK_OAK_STAIRS:PITCH,inward);
				c.put(r,6,-16,FRAME);
			}
			c.put(x-3*side,8,-17,Blocks.DARK_OAK_SLAB);
			c.stair(x-side,6,-17,PITCH,inward);
		}
		c.box(-7,1,-15,-6,1,-14,Blocks.AZALEA_LEAVES);
		c.put(-6,2,-14,Blocks.FLOWERING_AZALEA_LEAVES);
		c.box(-6,6,-16,-6,7,-15,Blocks.AZALEA_LEAVES);
		c.put(-6,5,-16,Blocks.FLOWERING_AZALEA_LEAVES);
		for (int y=3;y<=6;y++) p.at(-6,-17,2).vine(0,y,0);
		for (int y=2;y<=4;y++) p.at(-4,-17,2).vine(0,y,1);
		c.put(5,1,-15,Blocks.OAK_LEAVES);
		c.put(6,1,-15,Blocks.FLOWERING_AZALEA_LEAVES);
	}

	// From the approach the upper lights read as a half sun over a long lintel.
	private static void gable(KingdomLot end) {
		if (!end.near(-15,0,15,2)) return;
		for (int x=-15;x<=15;x++) {
			int a=Math.abs(x),top=height(a)-1;
			end.box(x,17,0,x,top,0,a%5==0?FRAME:Blocks.BIRCH_PLANKS);
			if (a<=8) {
				int cap=21+(int)Math.sqrt(68-a*a);
				for (int y=18;y<=cap;y++) {
					int r=a*a+(y-21)*(y-21);
					Block glass=r<=9?Blocks.STAINED_GLASS.yellow():r>=47?AMBER:Blocks.GLASS;
					end.put(x,y,0,a==0 || y==21 || a==Math.abs(y-21)?FRAME:glass);
				}
				end.put(x,cap+1,1,Blocks.STRIPPED_ACACIA_WOOD);
				end.put(x,17,1,FRAME);
			} else {
				end.put(x,top-1,1,FRAME);
				if (a==11 || a==13) end.box(x,18,0,x,top-2,0,Blocks.GLASS);
			}
		}
		end.box(-1,20,0,1,22,0,AMBER);
		end.put(0,21,0,Blocks.OCHRE_FROGLIGHT);
		end.shutter(0,21,1,Blocks.ACACIA_TRAPDOOR);
	}

	private static int height(int a) {
		return 34-a+(a>12?(a-12)/2:0);
	}

	private static void roof(KingdomCanvas c) {
		for (int x=-18;x<=18;x++) {
			if (!c.near(x,-16,x,16)) continue;
			int a=Math.abs(x),y=height(a);
			Direction pitch=x<0?Direction.EAST:Direction.WEST;
			for (int z=-16;z<=16;z++) {
				int b=Math.abs(z);
				boolean edge=b==16 || b==14 || a==18;
				boolean course=b==15 || a==4 || a==12;
				Block tile=hash(x,z)%17==0?Blocks.CUT_RED_SANDSTONE:TILE;
				c.put(x,y-1,z,edge?FRAME:course?Blocks.ACACIA_PLANKS:Blocks.SPRUCE_PLANKS);
				if (a==0) c.put(x,y,z,FRAME);
				else if (height(a-1)>y) c.stair(x,y,z,edge?Blocks.DARK_OAK_STAIRS:
						course?Blocks.RED_SANDSTONE_STAIRS:PITCH,pitch);
				else c.put(x,y,z,edge?FRAME:tile);
				if (a==0) c.put(x,y+1,z,b>=14?Blocks.CHISELED_RED_SANDSTONE:Blocks.RED_SANDSTONE_SLAB);
				if (b==16 && a<3) c.put(x,y+1,z,FRAME);
			}
			if (a==0) for (int s:SIDES) {
				c.put(0,36,16*s,Blocks.CUT_RED_SANDSTONE);
				c.put(0,37,16*s,Blocks.LANTERN);
			}
		}
	}

	private static void dormer(KingdomLot face) {
		if (!face.near(-7,-5,7,3)) return;
		for (int x=-6;x<=6;x++) {
			int a=Math.abs(x),y=27-a;
			if (a<=5) {
				face.box(x,17,0,x,y-1,0,a==5 || a==0?FRAME:Blocks.STRIPPED_SPRUCE_WOOD);
				if (a>0 && a<5) face.box(x,18,0,x,y-2,0,a==4?AMBER:Blocks.GLASS);
				for (int z=-5;z<0;z++) {
					int slope=height(15+z);
					if (slope<=y) face.box(x,slope-1,z,x,y-1,z,Blocks.AIR);
				}
			}
			for (int z=-5;z<=2;z++) {
				if (z<0 && height(15+z)>y) continue;
				face.put(x,y-1,z,FRAME);
				face.stair(x,y,z,z==2 || a==6?Blocks.DARK_OAK_STAIRS:Blocks.BRICK_STAIRS,
						x<0?Direction.EAST:Direction.WEST);
			}
		}
	}

	private static void chimney(KingdomCanvas c) {
		if (!c.near(-18,-5,-12,5)) return;
		c.box(-17,0,-2,-15,26,2,Blocks.BRICKS);
		for (int y:new int[]{2,8,14,22,27}) c.box(-17,y,-2,-15,y,2,Blocks.POLISHED_GRANITE);
		for (int s:SIDES) {
			// Two masonry flues, with an inset down the middle and stepped buttresses.
			c.box(-18,1,2*s,-18,19,2*s,Blocks.BRICKS);
			c.box(-18,1,3*s,-17,4,3*s,Blocks.POLISHED_GRANITE);
			c.stair(-18,5,3*s,Blocks.BRICK_STAIRS,s<0?Direction.SOUTH:Direction.NORTH);
			c.stair(-18,20,2*s,Blocks.BRICK_STAIRS,Direction.EAST);
			for (int y:new int[]{2,8,14}) {
				c.box(-18,y,s,-18,y,2*s,Blocks.POLISHED_GRANITE);
				c.put(-18,y,0,Blocks.POLISHED_GRANITE_SLAB);
			}
			c.box(-18,22,s,-18,25,s,Blocks.BRICKS);
			c.stair(-18,26,s,Blocks.BRICK_STAIRS,Direction.EAST);
		}
		c.box(-17,27,-1,-15,30,1,Blocks.BRICKS);
		c.box(-18,30,-2,-14,30,2,Blocks.BRICK_SLAB);
		for (int z:new int[]{-1,1}) {
			c.put(-16,31,z,Blocks.CAMPFIRE);
			c.put(-16,32,z,Blocks.IRON_BARS);
			c.put(-16,33,z,Blocks.BRICK_SLAB);
		}
	}
}
