package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A two-deck pilot station, its galley and a real stair inside the lighthouse. */
final class SkyHarbour {
	private static final Block POST=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block JADE=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block LIGHT=Blocks.OCHRE_FROGLIGHT;
	private static final int[] SIDES={-1,1};

	private SkyHarbour() {}

	static void paint(KingdomCanvas c) {
		lanternRoom(new KingdomLot(c,18,-18,0));
		var pilot=new KingdomLot(c,-10,-14,0);
		if (pilot.near(-12,-9,12,11)) {
			cabin(pilot,10,7,111);
			chartRoom(pilot);
		}
		var galley=new KingdomLot(c,33,-9,0);
		if (galley.near(-7,-6,7,7)) {
			cabin(galley,5,4,106);
			galley(galley);
		}
		derrick(new KingdomLot(c,-25,-13,0));
		bunting(c);
		deck(c);
	}

	static void rail(KingdomCanvas c,int x,int y,int z,boolean along,boolean diagonal,boolean left) {
		var fence=Blocks.DARK_OAK_FENCE.defaultBlockState()
				.setValue(BlockStateProperties.EAST,along)
				.setValue(BlockStateProperties.WEST,along)
				.setValue(BlockStateProperties.NORTH,!along || diagonal && left)
				.setValue(BlockStateProperties.SOUTH,!along || diagonal && !left);
		c.state(x,y,z,fence);
	}

	private static void lanternRoom(KingdomLot p) {
		if (!p.near(-11,-11,11,13)) return;
		// Cut the door through the plinth, and the central stair through both solid collars.
		p.box(-1,101,3,1,104,10,Blocks.AIR);
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			if (x*x+z*z>20) continue;
			p.box(x,101,z,x,137,z,Blocks.AIR);
			p.put(x,100,z,Blocks.POLISHED_TUFF);
			if (z<3 || x>1) p.put(x,136,z,Blocks.SPRUCE_PLANKS);
		}
		for (int sign:SIDES) {
			int x=sign*2;
			p.box(x,101,10,x,105,11,Blocks.POLISHED_TUFF);
			p.box(x,102,11,x,104,11,Blocks.CHISELED_TUFF_BRICKS);
			p.put(x,106,11,BRASS);
			p.box(x,105,10,x,105,12,POST);
			p.hanging(x,104,12);
			p.corbel(sign,104,11,Blocks.DEEPSLATE_BRICK_STAIRS,sign<0?Direction.WEST:Direction.EAST);
		}
		p.box(-2,105,10,2,105,11,BRASS);
		for (int x=-3;x<=3;x++) p.stair(x,106,11,Blocks.DEEPSLATE_TILE_STAIRS,Direction.NORTH);
		p.put(0,105,11,Blocks.CHISELED_COPPER.waxed().exposed());
		p.box(-1,101,-1,1,135,1,POST);
		for (int i=0;i<9;i++) {
			var f=p.at(0,0,-i);
			int y=100+i*4;
			// Four treads and a flat turn. The shaft is clear to the ceiling, even
			// where the upper flight crosses the first one.
			f.box(-3,y,3,-2,y,3,Blocks.SPRUCE_PLANKS);
			f.put(0,y+3,1,LIGHT);
			for (int j=0;j<4;j++) {
				f.stair(j-1,y+j+1,3,Blocks.SPRUCE_STAIRS,Direction.EAST);
				f.corbel(j-1,y+j,3,Blocks.DARK_OAK_STAIRS,Direction.WEST);
				f.put(j-1,y+j+1,2,POST);
				f.put(j-1,y+j+2,2,Blocks.SPRUCE_SLAB);
			}
			f.box(3,y+4,2,3,y+4,3,Blocks.SPRUCE_PLANKS);
		}
		// Light chamber exits through the east jamb onto the outer gallery.
		p.box(3,137,-1,7,140,1,Blocks.AIR);
		p.box(6,137,-1,7,137,1,BRASS);
		p.box(3,136,-1,5,136,1,Blocks.SPRUCE_PLANKS);
		for (int z=-1;z<=1;z++) p.stair(5,137,z,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.EAST);
		p.box(0,136,0,0,137,0,Blocks.CHISELED_COPPER.waxed().exposed());
		for (int i=0;i<4;i++) {
			var f=p.at(0,0,i);
			f.box(-1,138,8,1,138,8,Blocks.DARK_PRISMARINE);
			f.put(0,139,8,Blocks.LANTERN);
			f.box(-1,134,6,1,135,7,Blocks.CUT_COPPER.waxed().weathered());
			f.put(0,135,8,LIGHT);
			for (int x=-2;x<=2;x++) f.stair(x,136,9,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
			f.box(-1,119,7,1,119,8,POST);
			f.put(0,118,8,LIGHT);
			f.box(-1,118,7,-1,119,7,BRASS);
			f.box(1,118,7,1,119,7,BRASS);
		}
	}

	private static void cabin(KingdomLot p,int w,int d,int eave) {
		for (int i=0;i<4;i++) {
			int a=i%2==0?w:d;
			var f=p.at(0,0,i).at(0,i%2==0?d:w,0);
			for (int x=-a;x<=a;x++) {
				int end=eave+(i%2==0?0:d-Math.abs(x));
				boolean post=Math.abs(x)==a || x%5==0;
				f.box(x,101,0,x,end,0,post?POST:Blocks.CALCITE);
				f.put(x,101,0,Blocks.TUFF_BRICKS);
				f.put(x,102,0,post?BRASS:Blocks.STRIPPED_SPRUCE_WOOD);
				for (int y=103;y+1<eave;y+=5) {
					if (post) {
						f.corbel(x,y+1,1,Blocks.SPRUCE_STAIRS,Direction.NORTH);
						continue;
					}
					if (Math.abs(x)%5>=2 && Math.abs(x)%5<=3) {
						f.across(x,y,0,Blocks.GLASS_PANE);
						f.across(x,y+1,0,Blocks.STAINED_GLASS_PANE.yellow());
						f.put(x,y-1,1,Blocks.SPRUCE_SLAB);
					} else f.shutter(x,y,1,Blocks.DARK_OAK_TRAPDOOR);
				}
				if (eave>106) f.put(x,106,0,POST);
				f.put(x,eave,0,POST);
			}
		}
		for (int z=-d-1;z<=d+1;z++) {
			int y=eave+d+1-Math.abs(z);
			for (int x=-w-1;x<=w+1;x++) {
				boolean rib=Math.abs(x)>w || x%5==0;
				p.put(x,y-1,z,rib?POST:Blocks.SPRUCE_PLANKS);
				if (z==0) p.put(x,y,z,BRASS);
				else p.stair(x,y,z,rib?Blocks.DEEPSLATE_TILE_STAIRS:Blocks.DARK_PRISMARINE_STAIRS,
						z<0?Direction.SOUTH:Direction.NORTH);
			}
		}
		p.box(-1,101,d,1,104,d,Blocks.AIR);
		p.box(-3,105,d,3,105,d+1,POST);
		for (int x=-3;x<=3;x++) p.stair(x,105,d+2,Blocks.CUT_COPPER_STAIRS.waxed().weathered(),Direction.NORTH);
		for (int s:SIDES) {
			p.box(2*s,101,d+2,2*s,104,d+2,Blocks.SPRUCE_LOG);
			p.put(2*s,101,d+2,Blocks.TUFF_BRICKS);
			p.hanging(s,104,d+1);
		}
		p.box(-1,101,1,1,101,d-1,Blocks.CARPET.cyan());
	}

	private static void chartRoom(KingdomLot p) {
		p.box(-9,106,-6,9,106,6,Blocks.SPRUCE_PLANKS);
		for (int x=-5;x<=5;x+=5) {
			p.box(x,105,-6,x,105,6,POST);
			p.box(x,111,-6,x,111,6,POST);
			p.hanging(x,104,0);
			p.hanging(x,110,0);
		}
		for (int i=0;i<6;i++) {
			p.box(-9,106,4-i,-8,106,4-i,Blocks.AIR);
			for (int x=-9;x<=-8;x++) {
				p.stair(x,101+i,4-i,Blocks.SPRUCE_STAIRS,Direction.NORTH);
				if (i>0) p.box(x,101,4-i,x,100+i,4-i,Blocks.BOOKSHELF);
			}
		}
		p.box(-7,107,-1,-7,107,4,POST);
		p.box(-6,101,-6,7,102,-6,Blocks.BOOKSHELF);
		p.box(-4,101,-3,4,101,0,Blocks.DARK_OAK_PLANKS);
		for (int x=-4;x<=4;x++) for (int z=-3;z<=0;z++) {
			int t=(x+z+2)*(x+z+2);
			p.put(x,102,z,t<2?Blocks.CARPET.lightBlue():t<=5?Blocks.CARPET.yellow():Blocks.CARPET.green());
		}
		p.put(2,102,-2,Blocks.CARTOGRAPHY_TABLE);
		p.put(-3,102,0,Blocks.LANTERN);
		for (int z=-4;z<=4;z+=2) {
			p.box(7,101,z,9,101,z,Blocks.BARREL);
			p.put(9,102,z,Blocks.BARREL);
			p.box(5,107,z,8,107,z,Blocks.WOOL.cyan());
			p.put(9,107,z,Blocks.WOOL.white());
			p.box(5,109,z,8,109,z,Blocks.SPRUCE_SLAB);
		}
		p.box(-5,107,-6,3,107,-5,Blocks.DARK_OAK_PLANKS);
		p.put(-5,108,-6,Blocks.LANTERN);
		p.workstation(1,107,-5,Blocks.LECTERN);
		p.box(-3,107,4,3,107,5,Blocks.BOOKSHELF);
		p.box(-6,101,1,-5,120,2,Blocks.BRICKS);
		p.box(-6,121,1,-5,121,2,Blocks.STONE_BRICK_SLAB);
		p.workstation(-5,101,2,Blocks.FURNACE);
	}

	private static void galley(KingdomLot p) {
		p.box(-4,101,-3,-3,113,-2,Blocks.BRICKS);
		p.workstation(-3,101,-2,Blocks.SMOKER);
		p.workstation(-4,101,-2,Blocks.FURNACE);
		p.box(-4,114,-3,-3,114,-2,Blocks.BRICK_SLAB);
		p.box(-2,101,-3,4,101,-3,Blocks.BARREL);
		p.put(2,102,-3,Blocks.CAKE);
		p.box(2,101,-1,4,101,1,Blocks.SPRUCE_PLANKS);
		p.put(2,102,1,Blocks.LANTERN);
		p.put(4,101,-1,Blocks.WATER_CAULDRON);
		p.box(-4,101,1,-2,101,1,Blocks.BARREL);
		p.put(-3,102,1,Blocks.POTTED_FERN);
	}

	private static void derrick(KingdomLot p) {
		p.box(-1,101,0,1,102,1,Blocks.TUFF_BRICKS);
		p.box(0,103,0,0,113,0,POST);
		p.box(0,112,-6,0,112,3,Blocks.STRIPPED_SPRUCE_WOOD);
		p.line(0,107,0,0,111,-4,POST);
		p.box(0,104,-6,0,111,-6,Blocks.IRON_CHAIN);
		p.box(-1,103,-7,1,103,-5,Blocks.BARREL);
		p.box(0,110,3,0,111,3,BRASS);
		p.box(-2,101,4,1,101,6,Blocks.BARREL);
		p.put(-2,102,5,Blocks.LANTERN);
	}

	private static void deck(KingdomCanvas c) {
		// The north bank carries a tender on two chocks. Its mast comes down for stowage.
		if (c.near(-22,-30,-3,-23)) {
			var boat=new KingdomLot(c,-12,-27,0);
			for (int x=-8;x<=8;x++) {
				int a=Math.abs(x), width=a<5?2:a<7?1:0;
				boat.put(x,101,0,Blocks.DARK_OAK_WOOD);
				for (int s:SIDES) {
					boat.put(x,101,s*width,Blocks.SPRUCE_PLANKS);
					boat.stair(x,102,s*width,Blocks.DARK_OAK_STAIRS,s<0?Direction.NORTH:Direction.SOUTH);
					if (a==4) boat.box(x,101,0,x,101,s*3,POST);
					if (a==3 || x==0) boat.put(x,102,s,Blocks.OAK_SLAB);
				}
				if (width==0) boat.put(x,103,0,x<0?BRASS:POST);
				if (width==2 && a!=4) for (int s:SIDES) boat.put(x,101,s,Blocks.SPRUCE_PLANKS);
			}
			boat.box(-6,102,3,6,102,3,Blocks.STRIPPED_SPRUCE_WOOD);
			boat.box(6,101,2,6,101,3,Blocks.BARREL);
			boat.box(-6,101,2,-6,101,3,Blocks.BARREL);
			boat.put(-8,104,0,Blocks.LANTERN);
		}
		// Compass inlaid flush with the planks. Amber points north towards the Red door.
		for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++) {
			int a=Math.abs(x),b=Math.abs(z);
			if (a+b>6) continue;
			Block stone=a+b==6 || a==4 || b==4 ? BRASS : a==b?Blocks.DARK_OAK_PLANKS:
					x==0 && z<0?Blocks.GOLD_BLOCK:x==0 || z==0?JADE:Blocks.STRIPPED_SPRUCE_WOOD;
			c.put(5+x,100,z-5,a+b==0?Blocks.LODESTONE:stone);
		}
		c.box(-20,101,-4,-18,101,-3,Blocks.BARREL);
		c.put(-20,102,-3,Blocks.LANTERN);
		c.box(-17,101,-4,-17,102,-3,Blocks.HAY_BLOCK);
		c.box(-16,101,-4,-16,101,-3,Blocks.HAY_BLOCK);
		c.box(23,101,-5,26,101,-3,Blocks.STRIPPED_SPRUCE_WOOD);
		c.box(25,102,-5,26,102,-3,Blocks.BARREL);
		c.put(25,103,-4,Blocks.LANTERN);
		new KingdomLot(c,23,-4,3).workstation(0,102,0,Blocks.GRINDSTONE);
		c.box(25,101,-27,28,101,-26,Blocks.BARREL);
		c.box(26,102,-27,27,102,-26,Blocks.BARREL);
	}

	private static void bunting(KingdomCanvas c) {
		// Level spans use a continuous chain, anchored between two spars over the dock.
		for (int x:new int[]{-26,34}) {
			c.box(x,101,-3,x,117,-3,Blocks.SPRUCE_LOG);
			c.put(x,118,-3,BRASS);
			c.put(x,119,-3,Blocks.LANTERN);
		}
		var span=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X);
		for (int x=-25;x<34;x++) c.state(x,116,-3,span);
		Block[] dyes={Blocks.WOOL.red(),Blocks.WOOL.orange(),Blocks.WOOL.yellow(),Blocks.WOOL.lime(),
				Blocks.WOOL.lightBlue(),Blocks.WOOL.blue(),Blocks.WOOL.purple()};
		for (int i=0;i<7;i++) {
			int x=i*8-20;
			c.box(x-1,114,-3,x+1,115,-3,dyes[i]);
			c.put(x,113,-3,dyes[i]);
			c.box(x+4,113,-3,x+4,115,-3,Blocks.IRON_CHAIN);
			c.state(x+4,112,-3,Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
		}
	}
}
