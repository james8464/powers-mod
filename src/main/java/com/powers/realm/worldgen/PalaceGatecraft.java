package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The guild's work at the entrance, from the device over the arch down to the
 * fittings beside the pedestrian lane. The five blocks either side stay open. */
final class PalaceGatecraft extends CrownWing {
	private static final Block COPPER = Blocks.CHISELED_COPPER.waxed().exposed();
	private static final Block GILT = Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block INK = Blocks.POLISHED_BLACKSTONE;

	PalaceGatecraft(KingdomCanvas c) { super(c); }

	@Override void build() {
		if (!c.near(-22,28,22,65)) return;
		switch (c.index) {
			case 0 -> portcullis();
			case 1 -> balance();
			case 2 -> tollBell();
			case 3 -> hart();
			case 4 -> swan();
			case 5 -> clockwork();
			case 6 -> carp();
		}
	}

	// A raised grille runs in two oak channels under the projecting guard room.
	// Its counterweighted drums and the ends of the lifting axle face the street.
	private void portcullis() {
		for (int x=-7;x<=7;x++) {
			int a=Math.abs(x);
			if ((a&1)==1) {
				int low=a==7 ? 17 : 20;
				c.box(x,low,30,x,29,30,OAK);
				c.put(x,low-1,30,Blocks.POLISHED_BLACKSTONE_WALL);
				c.put(x,low-2,30,Blocks.IRON_BARS);
			}
			for (int y:new int[]{21,25,28}) {
				c.put(x,y,30,PINE);
				if ((a&1)==1) c.put(x,y,31,y==25 ? BRASS : INK);
			}
		}
		for (int s:SIDES) {
			int x=s*9;
			c.box(x-s,1,29,x,27,31,OAK);
			for (int y:new int[]{2,7,15,23}) {
				c.box(x-s, y,29,x+s,y,32,INK);
				c.put(x-s,y,33,COPPER);
			}
			c.box(s*5,24,32,s*12,25,32,OAK);
			c.box(x,24,33,x,25,35,PINE);
			for (int i=-3;i<=3;i++) for (int j=-3;j<=3;j++) {
				int r=i*i+j*j;
				if (r<=12 && (r>=5 || i==0 || j==0))
					c.put(x+i,25+j,35,r>=5 ? BRASS : PINE);
			}
			for (int n=-2;n<=2;n++) {
				c.put(x,25+n,36,INK);
				c.put(x+n,25,36,INK);
			}
			c.put(x,25,36,COPPER);
			c.put(x,25,37,GOLD);
			c.box(x+3*s,13,35,x+3*s,24,35,Blocks.IRON_CHAIN);
			c.box(x+3*s,10,35,x+3*s,13,35,Blocks.POLISHED_BASALT);
			c.put(x+3*s,11,36,GILT);
			// Fletchers leave the shoulder rest and bow stock beside the winch.
			var stand=new KingdomLot(c,x,36,0);
			stand.box(-1,1,0,1,1,0,Blocks.STRIPPED_SPRUCE_WOOD);
			stand.workstation(s,1,0,Blocks.FLETCHING_TABLE);
			stand.put(-s,2,0,Blocks.LANTERN);
			stand.shutter(0,1,1,Blocks.SPRUCE_TRAPDOOR);
		}
	}

	// An asymmetric pair of scale pans suspended from a beam through the
	// scalloped canopy. One holds metal ingots, the other the mint's weights.
	private void balance() {
		c.box(0,15,36,0,21,39,BRASS);
		for (int x=-10;x<=10;x++) {
			int h=17+Math.floorDiv(x+3,7);
			c.box(x,h,39,x,h+1,40,x%5==0 ? GILT : OAK);
			c.put(x,h+1,41,x%5==0 ? COPPER : BRASS);
			bracket(x,h-1,40,Blocks.CUT_COPPER_STAIRS.waxed().exposed(),Direction.NORTH);
		}
		oval(GILT,0,17,41,2,2,1);
		for(int s:SIDES) {
			c.put(2*s,17,42,COPPER);
			c.put(0,17+2*s,42,COPPER);
		}
		c.put(0,17,43,c.lamp);
		for (int s:SIDES) {
			int x=9*s, y=s<0 ? 9 : 11;
			for (int t:SIDES) {
				c.box(x+t*2,y+1,40,x+t*2,16,40,Blocks.IRON_CHAIN);
				c.box(x+t*2,16,40,x,16,40,BRASS);
				c.put(x+t*2,y+1,41,COPPER);
			}
			course(x,y,40,0,2,BRASS);
			course(x,y+1,40,2,2,Blocks.CUT_COPPER_SLAB.waxed().unaffected());
			c.box(x-1,y+1,40,x+1,y+1,40,s<0 ? Blocks.RAW_COPPER_BLOCK : GOLD);
			if (s<0) c.put(x,y+2,40,Blocks.RAW_COPPER_BLOCK);
			c.put(x,y-1,40,c.lamp);
			c.put(x,y-2,40,Blocks.CHISELED_RED_SANDSTONE);
			// A short marble till facing the crossing stones, away from the water.
			var till=new KingdomLot(c,10*s,44,s<0?3:1);
			till.box(-1,1,0,1,1,0,HONEY);
			till.workstation(0,1,0,Blocks.BARREL);
			till.put(1,2,0,Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
			till.put(-1,2,0,Blocks.POTTED_ORANGE_TULIP);
			till.shutter(0,1,1,Blocks.ACACIA_TRAPDOOR);
		}
	}

	// The mouth stays hollow. Walk underneath to see the clapper hanging
	// below the lip. Small bells on the piers can be rung from the street.
	private void tollBell() {
		c.box(-5,23,43,5,24,44,OAK);
		for (int s:SIDES) {
			c.box(5*s,23,40,5*s,24,46,BRASS);
			c.put(5*s,23,47,COPPER);
			c.box(8*s,1,48,10*s,1,49,HONEY);
			c.box(9*s,2,48,10*s,3,48,Blocks.CHISELED_SANDSTONE);
			new KingdomLot(c,8*s,49,0).workstation(0,2,0,Blocks.BELL);
			c.put(10*s,2,49,Blocks.POTTED_DANDELION);
			c.put(9*s,4,48,Blocks.SANDSTONE_SLAB);
		}
		c.box(-2,21,42,2,23,44,BRASS);
		for (int y=13;y<=21;y++) {
			int r=switch (y) { case 13 -> 5; case 14,15 -> 4; case 21 -> 2; default -> 3; };
			course(0,y,43,r-1,r,y==14 || y==19 ? GOLD : y==16 || y==17 ? GILT : BRASS);
			c.put(0,y,43,Blocks.IRON_CHAIN);
		}
		for(int s:SIDES) for(int i=-2;i<=2;i++) {
			bracket(i,12,43+5*s,Blocks.CUT_COPPER_STAIRS.waxed().unaffected(),s<0 ? Direction.SOUTH : Direction.NORTH);
			bracket(s*5,12,43+i,Blocks.CUT_COPPER_STAIRS.waxed().unaffected(),s<0 ? Direction.EAST : Direction.WEST);
		}
		c.put(0,17,46,c.lamp);
		c.put(0,18,46,COPPER);
		oval(INK,0,12,43,1,2,1);
		c.put(0,11,45,GOLD);
	}

	// A split antler hewn from the same crooked oak as the two reading
	// rooms. The tines and the spotted cheeks are different on each side.
	private void hart() {
		oval(OAK,0,26,44,4,5,3);
		oval(PINE,0,27,47,3,4,2);
		oval(ASH,0,24,49,2,2,2);
		c.box(-1,24,51,1,25,51,INK);
		c.put(0,23,51,Blocks.DARK_OAK_SLAB);
		for (int s:SIDES) {
			taper(ASH,2*s,29,46,1,4*s,32,46,1);
			taper(ASH,4*s,32,46,1,9*s,34,44,1);
			taper(ASH,9*s,34,44,1,11*s,s<0 ? 39 : 37,44,1);
			brace(s*4,32,46,s*3,36,46,ASH);
			brace(s*7,33,45,s*7,38,45,ASH);
			c.box(s*7,37,45,s*8,37,45,ASH);
			if (s>0) c.box(6,37,45,7,39,45,ASH);
			taper(OAK,s*3,27,46,1,s*7,29,46,1);
			c.box(s*4,28,47,s*6,28,47,ASH);
			c.put(2*s,27,49,INK);
			c.put(2*s,27,50,Blocks.VERDANT_FROGLIGHT);
			c.put(2*s,28,49,ASH);
			c.put(3*s,26,48,ASH);
			if(s<0) c.put(-3,28,48,ASH);
			// A trough in the shade of each antler. The rim is continuous.
			int x=s*9;
			c.box(x-2,1,49,x+2,1,51,Blocks.MOSSY_STONE_BRICKS);
			c.box(x-1,1,50,x+1,1,50,Blocks.WATER);
			for (int j:SIDES) {
				c.put(x+2*j,2,50,Blocks.MOSS_BLOCK);
				c.put(x+2*j,3,50,j==s ? Blocks.FLOWERING_AZALEA : Blocks.LILY_OF_THE_VALLEY);
				c.put(x+j,2,51,Blocks.MOSS_CARPET);
			}
		}
	}

	// The swan is a figurehead, projecting from the end of the keel. Its
	// two swept wings turn back to meet the strakes on either side.
	private void swan() {
		oval(IVORY,0,21,54,3,3,4);
		taper(IVORY,0,22,56,2,0,26,58,1);
		taper(IVORY,0,26,58,1,0,29,56,1);
		oval(IVORY,0,30,57,2,2,2);
		c.box(-1,29,59,1,30,60,GILT);
		c.stair(0,30,61,Blocks.RED_SANDSTONE_STAIRS,Direction.NORTH);
		c.put(0,29,61,Blocks.RED_SANDSTONE_SLAB);
		c.box(-1,25,59,1,25,59,BRASS);
		c.put(0,24,59,Blocks.SEA_LANTERN);
		bracket(0,23,59,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
		for (int side:SIDES) c.box(side*2,25,56,side*2,25,59,BRASS);
		for (int s:SIDES) {
			c.put(2*s,30,58,INK);
			c.put(s,30,59,INK);
			for (int i=0;i<9;i++) {
				int x=(2+i)*s,z=55-i/2,y=21+i*i/11;
				c.box(x,y-1,z-3,x,y+1,z,IVORY);
				c.box(x,y+1,z-3,x,y+2,z-2,Blocks.QUARTZ_PILLAR);
				c.put(x,y,z+1,i%3==0 ? Blocks.SEA_LANTERN : Blocks.QUARTZ_BRICKS);
				bracket(x,y-1,z+1,Blocks.QUARTZ_STAIRS,Direction.NORTH);
				bracket(x,y-2,z,Blocks.PRISMARINE_BRICK_STAIRS,Direction.NORTH);
				if ((i&1)==0) c.box(x,y+3,z-3,x,y+3,z-2,Blocks.QUARTZ_SLAB);
			}
			// Mooring bitts. The chain hangs slack between a pair of bronze caps.
			int x=8*s;
			for (int z:new int[]{51,57}) {
				c.box(x-1,1,z-1,x+1,1,z+1,DARK);
				c.box(x,2,z,x,4,z,OAK);
				c.put(x,3,z,COPPER);
				c.put(x,5,z,Blocks.SEA_LANTERN);
				c.put(x,6,z,Blocks.DARK_PRISMARINE_SLAB);
				for (int t:SIDES) c.put(x+t,4,z,Blocks.SPRUCE_SLAB);
			}
			var chain=Blocks.IRON_CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.Z);
			for (int i=-2;i<=2;i++) {
				if (Math.abs(i)==2) c.box(x,2,54+i,x,3,54+i,Blocks.POLISHED_BLACKSTONE_WALL);
				else c.state(x,2,54+i,chain);
			}
		}
		lamp(0,18,56,3);
	}

	// Offset brass escapements, with a narrow gap between each spoke.
	// The staff runs back through the case to the visible pendulum.
	private void clockwork() {
		for (int s:SIDES) {
			int x=15*s,h=s<0 ? 31 : 28;
			c.box(x,h,47,x,h,52,BRASS);
			for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
				int d=i*i+j*j;
				boolean spoke=s<0 ? i==0 || j==0 : Math.abs(i)==Math.abs(j);
				if (d>=13 && d<=25 && (i*j!=0 || d==16)) {
					c.put(x+i,h+j,51,COPPER);
					c.put(x+i,h+j,52,GILT);
				} else if (spoke && d<13) {
					c.put(x+i,h+j,51,BRASS);
					if (s>0 && i!=0) c.put(x+i-Integer.signum(i),h+j,51,BRASS);
				} else if (d>=25 && d<=32 && (i==0 || j==0 || Math.abs(i)==Math.abs(j))) {
					c.box(x+i,h+j,51,x+i,h+j,52,BRASS);
					if (i!=0 && j!=0) c.put(x+i-Integer.signum(i),h+j,51,BRASS);
				}
			}
			oval(INK,x,h,52,1,1,1);
			c.put(x,h,54,c.lamp);
			c.put(x,h+1,53,GOLD);
			// The compass needle can be bound to the milestone the gate points to.
			int u=s*14,z=s<0 ? 59 : 61;
			c.box(u-1,1,z+4,u+1,1,z+4,BLACK);
			c.put(u,2,z+4,Blocks.LODESTONE);
			c.put(u-s,2,z+4,Blocks.SNOW);
			c.put(u+s,2,z+4,Blocks.LANTERN);
			bracket(u,3,z+3,Blocks.DEEPSLATE_BRICK_STAIRS,Direction.NORTH);
		}
	}

	// Cloth carp fly from the ends of the bridge. The fins are sewn onto
	// the outer face. Each windsock billows at a different height.
	private void carp() {
		for (int s:SIDES) {
			int x=s*18,h=s<0 ? 28 : 24;
			Block silk=s<0 ? Blocks.WOOL.magenta() : Blocks.WOOL.pink();
			Block binding=s<0 ? Blocks.WOOL.pink() : Blocks.WOOL.purple();
			c.box(x-1,1,49,x+1,2,51,MORTAR);
			c.box(x,3,50,x,h+4,50,OAK);
			for (int y:new int[]{5,16,h-1,h+2}) {
				c.box(x-1,y,50,x+1,y,50,Blocks.STRIPPED_CHERRY_WOOD);
				c.put(x,y,51,BRASS);
			}
			c.put(x,h+5,50,GOLD);
			c.box(x,h,50,x-2*s,h,51,PINE);
			brace(x,10,50,x-5*s,15,50,OAK);
			c.box(x-5*s,14,47,x-5*s,15,50,OAK);
			for (int i=0;i<=11;i++) {
				int u=x-(i+2)*s,y=h-i/4,z=i<4 || i>=9 ? 51 : 52;
				int w=i<2 ? 1 : i<=5 ? 2 : i<=9 ? 1 : 2;
				for (int j=-w;j<=w;j++) {
					if (i>=10 && Math.abs(j)<i-9) continue;
					Block dye=i==0 || i==4 || i>=10 ? binding : i==2 && j==0 ? INK :
							i==2 || j==-2 ? Blocks.WOOL.white() : silk;
					c.box(u,y+j,z-1,u,y+j,z,dye);
					if (i==6 && j>=0 || i==7 && j==0) c.put(u,y+j,z+1,binding);
					if (i==5 && j==2 || i==6 && j==1) c.put(u,y+j+1,z,binding);
				}
			}
			// Lacquered trays under the carp. A short bench faces the crossing.
			var tray=new KingdomLot(c,x-2*s,54,s<0 ? 3 : 1);
			tray.box(-1,1,0,1,1,0,Blocks.MANGROVE_PLANKS);
			tray.put(-1,2,0,Blocks.FLOWER_POT);
			tray.put(0,2,0,s<0 ? Blocks.POTTED_ALLIUM : Blocks.CAKE);
			tray.put(1,2,0,Blocks.LANTERN);
			tray.stair(0,1,-2,Blocks.CHERRY_STAIRS,Direction.NORTH);
		}
	}
}
