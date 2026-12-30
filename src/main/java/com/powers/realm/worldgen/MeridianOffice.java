package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

import static net.minecraft.core.Direction.EAST;
import static net.minecraft.core.Direction.NORTH;
import static net.minecraft.core.Direction.SOUTH;
import static net.minecraft.core.Direction.WEST;

/** The surveyor's rooms. Twin gables behind the great clock share a shadowed cross passage. */
public final class MeridianOffice {
	public static final BlockPos DESK=Meridian.CENTRE.offset(0,1,-56);
	private static final Block BRICK=Blocks.BRICKS, ROSE=Blocks.POLISHED_GRANITE;
	private static final Block RED=Blocks.GRANITE, PLINTH=Blocks.POLISHED_TUFF;
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD, INK=Blocks.DARK_OAK_WOOD;
	private static final Block OAK=Blocks.STRIPPED_OAK_WOOD, SUN=Blocks.OCHRE_FROGLIGHT;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().unaffected();
	private static final Block CAP=Blocks.CHISELED_COPPER.waxed().unaffected();
	private static final Block RUST=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block VERDIGRIS=Blocks.CUT_COPPER.waxed().weathered();
	private static final Block PLATE=Blocks.CUT_COPPER_SLAB.waxed().exposed();
	private static final Block AMBER=Blocks.STAINED_GLASS.orange(), HONEY=Blocks.STAINED_GLASS.yellow();
	private static final int[] SIDES={-1,1};
	private static final int[] BENTS={-44,-49,-55,-61,-64};

	private MeridianOffice() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-22,-83,22,-39)) return;
		var p=new KingdomLot(c,0,0,0);
		if (c.near(-20,-68,20,-39)) {
			parquet(p);
			hall(p);
			skylight(c);
			chandelier(p.at(0,-48,0));
			dial(p);
			desk(p);
			registry(p);
		}
		if (c.near(-17,-83,17,-64)) {
			apartment(p);
			study(p);
			bedroom(p);
		}
	}

	private static void parquet(KingdomLot p) {
		for (int x=p.c.minX;x<p.c.minX+16;x++) for (int z=p.c.minZ;z<p.c.minZ+16;z++) {
			int a=Math.abs(x),b=Math.abs(z+54);
			if (a>17 || b>11 && (a>7 || z> -39 || z< -43)) continue;
			int edge=Math.min(17-a,11-b);
			Block floor=edge==0 || a==7 && z> -43?PLINTH:
					edge==1 || a==7 || a==12?BEAM:a>7?Blocks.OAK_PLANKS:Blocks.SPRUCE_PLANKS;
			if (a==6 || a<6 && z==-61) floor=INK;
			if (a<=6 && (z==-45 || z==-61 || z==-52)) floor=a==6 || a==3?CAP:BEAM;
			if (a<=5 && z>=-51) {
				int r=x*x+(z+48)*(z+48);
				if (r<=10) floor=r==0?CAP:r>=8?BRASS:x==0 || z==-48?OAK:INK;
				else if (a==4) floor=OAK;
			}
			p.put(x,0,z,floor);
		}
	}

	private static void hall(KingdomLot p) {
		for (int z:new int[]{-43,-65}) {
			p.box(-17,1,z,17,16,z,BRICK);
			for (int y:new int[]{1,2,6,13,16}) p.box(-17,y,z,17,y,z,y==1?PLINTH:y==6?BEAM:ROSE);
			for (int s:SIDES) for (int u:new int[]{6,9,13,16}) {
				p.box(u*s,1,z,u*s,15,z,u==6?INK:BEAM);
				p.put(u*s,6,z,CAP);
				p.put(u*s,13,z,BRASS);
			}
		}
		p.box(-5,1,-43,5,12,-43,Blocks.AIR);
		p.box(-7,13,-43,7,14,-39,BEAM);
		for (int s:SIDES) {
			p.box(s*6,1,-43,s*7,12,-39,ROSE);
			p.box(6*s,2,-42,6*s,10,-40,BRICK);
			p.box(6*s,4,-41,6*s,8,-41,SUN);
			p.box(6*s,1,-43,6*s,12,-43,INK);
			p.put(s*6,10,-43,CAP);
			p.box(s*17,1,-65,s*17,16,-43,BRICK);
			p.box(s*17,1,-64,s*17,1,-44,PLINTH);
			for (int z:new int[]{-46,-52,-58,-63}) lancet(p.at(17*s,z,s<0?1:3));
			lancet(p.at(11*s,-43,0));
			for (int z:new int[]{-43,-49,-55,-61,-65}) {
				p.box(s*16,1,z,s*18,15,z,BEAM);
				p.box(s*18,1,z,s*19,3,z,RED);
				p.box(s*18,4,z,s*18,5,z,ROSE);
				p.put(s*19,4,z,Blocks.POLISHED_GRANITE_SLAB);
				p.put(s*18,6,z,CAP);
				p.put(s*18,12,z,RUST);
				p.corbel(s*19,13,z,Blocks.DARK_OAK_STAIRS,s<0?EAST:WEST);
			}
		}
		for (int z:BENTS) {
			p.box(-16,13,z,16,13,z,INK);
			p.box(-16,14,z,16,14,z,OAK);
			for (int s:SIDES) {
				p.box(14*s,1,z,14*s,12,z,BEAM);
				p.box(13*s,1,z,15*s,2,z,ROSE);
				p.put(14*s,3,z,BRASS);
				p.box(13*s,11,z,15*s,12,z,BEAM);
				for (int j=0;j<4;j++) {
					p.put(s*(13-j),9+j,z,OAK);
					p.corbel(s*(13-j),8+j,z,Blocks.SPRUCE_STAIRS,s<0?WEST:EAST);
				}
				if (z>=-61) {
					p.box(s*9,8,z,s*9,12,z,Blocks.IRON_CHAIN);
					p.hanging(s*9,7,z);
				}
			}
		}
	}

	private static void lancet(KingdomLot f) {
		for (int x=-1;x<=1;x++) {
			int height=x==0?13:12;
			for (int y=3;y<=height;y++) f.put(x,y,0,y==8 || y==12?BRASS:
					x==0 && y==9 || y==4?AMBER:y==3 || x==0 && y==11?HONEY:Blocks.GLASS);
			f.put(x,2,1,ROSE);
			f.corbel(x,height+1,1,Blocks.BRICK_STAIRS,NORTH);
		}
		for (int s:SIDES) {
			f.put(2*s,2,1,RED);
			f.box(2*s,3,1,2*s,11,1,Blocks.BRICK_WALL);
			f.put(2*s,12,1,ROSE);
		}
		f.put(0,3,1,CAP);
		f.put(0,14,1,BRASS);
		f.put(0,15,1,PLATE);
	}

	// The outer four pitches drain away from a raised lantern. The timber
	// underside shows between the ties, with a strip of evening light above the map.
	private static void skylight(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.abs(x),b=Math.abs(z+54);
			int dx=20-a,dz=14-b,d=Math.min(dx,dz);
			if (d<0) continue;
			if (a<=7 && b<=4) {
				boolean rib=a==7 || x==0 || x%4==0 || b==4;
				c.put(x,23,z,rib?INK:HONEY);
				int cap=25+(4-b)/2;
				c.box(x,24,z,x,cap-1,z,rib?BEAM:Blocks.GLASS);
				c.put(x,cap,z,rib?BRASS:Blocks.STAINED_GLASS.yellow());
				if (b==0) c.put(x,cap+1,z,PLATE);
				continue;
			}
			int h=14+Math.min(d,9);
			Block tile=d<=1 || dx==dz?VERDIGRIS:d==2 || d==8?BRASS:d>6?RUST:Blocks.DARK_OAK_PLANKS;
			if (d>0) c.put(x,h-1,z,dx==dz?INK:Blocks.OAK_PLANKS);
			if (d==0) c.put(x,h,z,PLATE);
			else if (d>=9 || d==2 || dx==dz) c.put(x,h,z,tile);
			else c.stair(x,h,z,d<3 || d>6?Blocks.CUT_COPPER_STAIRS.waxed().exposed():Blocks.DARK_OAK_STAIRS,
					dx<dz?x<0?EAST:WEST:z< -54?SOUTH:NORTH);
		}
		for (int z:new int[]{-48,-55,-60}) {
			c.box(-9,15,z,9,15,z,OAK);
			for (int s:SIDES) c.box(s*9,15,z,s*9,21,z,BEAM);
			for (int s:SIDES) for (int i=0;i<=6;i++) {
				int x=(8-i)*s;
				c.box(x,15+i,z,x,16+i,z,BEAM);
			}
		}
	}

	private static void chandelier(KingdomLot p) {
		for (int i=0;i<4;i++) {
			var arm=p.at(0,0,i);
			arm.box(0,10,1,0,10,3,BRASS);
			arm.put(1,10,3,PLATE);
			arm.put(2,10,2,CAP);
			arm.put(2,10,1,PLATE);
			arm.put(2,10,3,BRASS);
			arm.hanging(0,9,3);
			arm.hanging(2,9,2);
			if ((i&1)==1) arm.box(0,11,3,0,14,3,Blocks.IRON_CHAIN);
		}
		p.box(0,10,0,0,12,0,INK);
		p.put(0,9,0,SUN);
		p.put(0,8,0,PLATE);
	}

	private static void dial(KingdomLot p) {
		p.box(-8,1,-64,8,12,-64,INK);
		p.box(-8,1,-63,8,1,-63,ROSE);
		p.box(-5,2,-64,5,11,-64,BEAM);
		for (int s:SIDES) {
			int h=s<0?7:8;
			var gear=p.at(7*s,-63,0);
			for (int x=-3;x<=3;x++) for (int i=-3;i<=3;i++) {
				int r=x*x+i*i;
				if (r>10 || r==5) continue;
				gear.put(x,h+i,0,r==0?CAP:r==1?INK:r==2?SUN:r==4?BRASS:r==8?RUST:VERDIGRIS);
			}
			gear.put(0,h,1,RUST);
			gear.put(0,h,2,CAP);
			int drop=s<0?4:2;
			p.box(s*4,drop+1,-63,s*4,7,-63,Blocks.IRON_CHAIN);
			p.put(s*4,drop,-63,BRASS);
			p.box(s*7,1,-62,s*7,3,-62,ROSE);
			p.put(s*7,2,-62,Blocks.REDSTONE_LAMP);
			p.c.state(s*7,2,-61,Blocks.LEVER.defaultBlockState()
					.setValue(BlockStateProperties.ATTACH_FACE,AttachFace.WALL)
					.setValue(BlockStateProperties.HORIZONTAL_FACING,SOUTH));
			p.put(7*s,4,-62,PLATE);
		}
		for (int x=-5;x<=5;x++) for (int v=-5;v<=5;v++) {
			int r=x*x+v*v;
			if (r>29) continue;
			boolean hour=x==0 || v==0 || Math.abs(x)==Math.abs(v);
			p.put(x,10+v,-63,r>=23?RUST:r>=16 && hour?INK:Blocks.SMOOTH_SANDSTONE);
			if (r>=23) p.put(x,10+v,-62,hour?SUN:r>=26?BRASS:CAP);
		}
		// The short hand is still climbing to ten. The train behind it drives
		// the two unequal weights and a bob swinging out of the vertical.
		p.box(0,11,-62,0,14,-62,INK);
		p.box(-2,11,-62,-1,11,-62,INK);
		p.put(-1,10,-62,INK);
		p.put(-2,12,-62,INK);
		p.put(0,10,-62,CAP);
		p.put(0,10,-61,BRASS);
		p.put(0,5,-63,BRASS);
		p.box(0,4,-63,1,4,-63,BRASS);
		p.put(1,3,-63,Blocks.GOLD_BLOCK);
		p.put(1,3,-62,CAP);
		p.put(1,2,-63,PLATE);
	}

	private static void desk(KingdomLot p) {
		p.box(-5,1,-56,5,1,-56,INK);
		p.put(0,1,-56,Blocks.CARTOGRAPHY_TABLE);
		for (int s:SIDES) {
			p.put(s,1,-56,BEAM);
			p.put(2*s,1,-56,Blocks.BOOKSHELF);
			p.workstation(s*4,1,-56,Blocks.BARREL);
			p.put(s*4,2,-56,Blocks.LANTERN);
			p.put(s*5,1,-56,BRASS);
			p.box(5*s,1,-59,5*s,1,-57,BEAM);
			p.put(5*s,2,-59,s<0?Blocks.POTTED_ORANGE_TULIP:Blocks.BOOKSHELF);
			p.put(s,1,-58,Blocks.DARK_OAK_SLAB);
			p.put(s,1,-59,BEAM);
			p.stair(3*s,1,-53,Blocks.SPRUCE_STAIRS,SOUTH);
			p.put(3*s,1,-52,Blocks.SPRUCE_SLAB);
		}
		p.put(-2,2,-56,Blocks.CARPET.red());
		p.put(-3,2,-56,Blocks.FLOWER_POT);
		p.put(2,2,-56,Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
		p.at(5,-57,1).workstation(0,2,0,Blocks.LECTERN);
		p.stair(0,1,-58,Blocks.DARK_OAK_STAIRS,NORTH);
		p.box(0,1,-59,0,2,-59,Blocks.WOOL.red());
		p.put(0,3,-59,Blocks.DARK_OAK_SLAB);
	}

	private static final Block[] LEDGERS={Blocks.WOOL.red(),Blocks.WOOL.orange(),Blocks.WOOL.yellow(),
			Blocks.WOOL.green(),Blocks.WOOL.lightBlue(),Blocks.WOOL.blue(),Blocks.WOOL.purple()};

	private static void registry(KingdomLot p) {
		// One ledger chest and a colour tab for each route. The shallow
		// catalogue on the other side faces the travellers' writing benches.
		for (int i=0;i<7;i++) {
			int z=-59+2*i;
			var shelf=p.at(-13,z,3);
			shelf.box(-1,1,0,1,5,0,BEAM);
			shelf.workstation(0,1,0,Blocks.BARREL);
			shelf.box(0,2,0,0,4,0,Blocks.BOOKSHELF);
			shelf.put(0,5,0,LEDGERS[i]);
			shelf.put(0,6,0,Blocks.SPRUCE_SLAB);
			if (i%3==0) shelf.workstation(0,1,1,Blocks.LECTERN);
		}
		for (int z:new int[]{-58,-52,-47}) {
			var seat=p.at(13,z,1);
			seat.box(-1,1,0,1,1,0,Blocks.OAK_PLANKS);
			seat.box(-1,2,0,-1,3,0,Blocks.BOOKSHELF);
			seat.put(1,2,0,Blocks.LANTERN);
			seat.stair(0,1,2,Blocks.SPRUCE_STAIRS,SOUTH);
			seat.workstation(0,3,0,Blocks.BIRCH_SHELF);
		}
		for (int s:SIDES) {
			var station=p.at(9*s,-44,2);
			station.box(-1,1,0,1,1,0,BEAM);
			station.put(-1,2,0,Blocks.LANTERN);
			station.put(1,2,0,Blocks.POTTED_FERN);
			station.workstation(0,1,0,s<0?Blocks.CRAFTING_TABLE:Blocks.SMITHING_TABLE);
		}
	}

	private static void apartment(KingdomLot p) {
		p.box(-15,0,-81,15,0,-66,Blocks.SPRUCE_PLANKS);
		p.box(-15,1,-81,15,8,-81,BRICK);
		p.box(0,1,-81,0,8,-66,BEAM);
		p.box(0,1,-75,0,3,-73,Blocks.AIR);
		p.box(0,0,-75,0,0,-73,OAK);
		for (int s:SIDES) {
			int mid=s*8;
			p.box(s*15,1,-81,s*15,8,-66,BRICK);
			p.box(mid-6,0,-80,mid+6,0,-67,Blocks.OAK_PLANKS);
			p.box(mid-7,1,-81,mid+7,1,-81,ROSE);
			p.box(mid-7,8,-81,mid+7,8,-81,BEAM);
			p.box(s*15,1,-81,s*15,1,-66,ROSE);
			p.box(s*15,8,-81,s*15,8,-66,BEAM);
			for (int z:new int[]{-81,-76,-71,-66}) {
				p.box(s*15,1,z,s*15,8,z,INK);
				p.box(mid-6,7,z,mid+6,7,z,OAK);
				p.box(mid,8,z,mid,15,z,BEAM);
				p.put(15*s,4,z,CAP);
				if (z==-76 || z==-71) {
					p.box(mid,5,z,mid,6,z,Blocks.IRON_CHAIN);
					p.hanging(mid,4,z);
				}
			}
			for (int z:new int[]{-79,-74,-69}) window(p.at(15*s,z,s<0?1:3));
			for (int side:SIDES) window(p.at(mid+side*4,-81,2));
			p.box(11*s-1,1,-65,11*s+1,4,-65,INK);
			p.put(11*s,3,-65,HONEY);
			WardenHouse.door(p.c,11*s,1,-65,Blocks.SPRUCE_DOOR,NORTH,s<0?DoorHingeSide.LEFT:DoorHingeSide.RIGHT);
			p.put(11*s,0,-65,BEAM);
			p.put(11*s,4,-64,CAP);
			p.corbel(11*s,5,-64,Blocks.DARK_OAK_STAIRS,NORTH);
			for (int u=-8;u<=8;u++) {
				int h=16-Math.abs(u),x=mid+u;
				if (h>=10) p.box(x,9,-81,x,h-1,-81,u==0?INK:BRICK);
				if (Math.abs(u)==1) p.box(x,10,-81,x,12,-81,AMBER);
				for (int z=-83;z<=-66;z++) {
					p.put(x,h-1,z,z<=-82?BEAM:Blocks.OAK_PLANKS);
					if (u==0 || Math.abs(u)==8) p.put(x,h,z,u==0?BRASS:VERDIGRIS);
					else p.stair(x,h,z,z<=-82?Blocks.CUT_COPPER_STAIRS.waxed().exposed():Blocks.SPRUCE_STAIRS,
							u<0?EAST:WEST);
				}
			}
			p.put(mid,17,-83,CAP);
			p.put(mid,13,-82,BRASS);
			p.box(mid,10,-82,mid,12,-82,Blocks.DARK_OAK_FENCE);
			p.hanging(mid,9,-82);
		}
	}

	private static void window(KingdomLot f) {
		for (int u=-1;u<=1;u++) {
			f.put(u,2,0,BEAM);
			f.box(u,3,0,u,5,0,Blocks.GLASS);
			f.put(u,6,0,u==0?AMBER:HONEY);
			f.put(u,2,1,Blocks.POLISHED_GRANITE_SLAB);
			f.corbel(u,7,1,Blocks.BRICK_STAIRS,NORTH);
		}
	}

	private static void study(KingdomLot p) {
		// The same first four tabs identify the volumes beside the reading stand.
		p.box(-9,1,-80,-6,4,-80,Blocks.BOOKSHELF);
		p.box(-10,5,-80,-5,5,-80,BEAM);
		for (int x=-9;x<=-6;x++) p.put(x,4,-80,LEDGERS[x+9]);
		p.workstation(-7,1,-78,Blocks.LECTERN);
		p.put(-6,1,-78,Blocks.BOOKSHELF);
		p.put(-6,2,-78,Blocks.LANTERN);
		p.box(-14,1,-75,-14,1,-71,BEAM);
		p.at(-14,-75,3).workstation(0,1,0,Blocks.BARREL);
		p.put(-14,2,-75,Blocks.POTTED_RED_TULIP);
		p.put(-14,2,-72,Blocks.LANTERN);
		p.stair(-12,1,-73,Blocks.OAK_STAIRS,EAST);
		p.box(-9,1,-69,-6,1,-69,Blocks.SPRUCE_SLAB);
		for (int x=-9;x<=-6;x++) p.stair(x,1,-67,Blocks.DARK_OAK_STAIRS,SOUTH);
		p.box(-9,1,-66,-6,2,-66,Blocks.WOOL.red());
		p.put(-5,1,-67,Blocks.OAK_PLANKS);
		p.put(-5,2,-67,Blocks.LANTERN);
		p.box(-1,1,-70,-1,4,-66,Blocks.BOOKSHELF);
		p.box(-1,1,-80,-1,4,-77,Blocks.BOOKSHELF);
		p.box(-2,1,-70,-2,2,-70,BEAM);
		p.put(-2,3,-70,Blocks.POTTED_FERN);
		p.put(-3,1,-78,Blocks.CRAFTING_TABLE);
	}

	private static void bedroom(KingdomLot p) {
		// Four-poster bed with a heavy valance. Leave space beside both pillows.
		for (int x=7;x<=8;x++) {
			var bed=Blocks.BED.red().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,NORTH);
			p.c.state(x,1,-79,bed.setValue(BlockStateProperties.BED_PART,BedPart.HEAD));
			p.c.state(x,1,-78,bed.setValue(BlockStateProperties.BED_PART,BedPart.FOOT));
		}
		p.box(6,1,-80,9,3,-80,INK);
		p.box(7,2,-80,8,2,-80,Blocks.WOOL.red());
		for (int x:new int[]{6,9}) {
			p.box(x,1,-77,x,4,-77,Blocks.DARK_OAK_FENCE);
			p.box(x,4,-80,x,4,-77,BEAM);
			p.put(x,1,-79,Blocks.OAK_PLANKS);
			p.put(x,2,-79,x==6?Blocks.LANTERN:Blocks.POTTED_WHITE_TULIP);
			p.put(x,3,-77,BRASS);
		}
		p.box(7,4,-80,8,4,-78,Blocks.WOOL.red());
		p.box(7,4,-77,8,4,-77,INK);
		p.box(6,1,-76,9,1,-75,Blocks.CARPET.red());
		p.box(7,1,-76,8,1,-76,Blocks.CARPET.orange());
		p.box(14,1,-80,14,1,-77,OAK);
		p.put(14,2,-78,Blocks.WATER_CAULDRON);
		p.put(14,2,-80,Blocks.LANTERN);
		p.at(14,-77,1).workstation(0,1,0,Blocks.BARREL);
		p.box(1,1,-70,1,4,-66,INK);
		for (int z=-69;z<=-67;z++) {
			p.at(1,z,3).workstation(0,1,0,Blocks.BARREL);
			p.at(1,z,3).shutter(0,2,1,Blocks.SPRUCE_TRAPDOOR);
			p.at(1,z,3).shutter(0,3,1,Blocks.SPRUCE_TRAPDOOR);
		}
		p.box(5,1,-67,8,1,-67,Blocks.BOOKSHELF);
		p.put(5,2,-67,Blocks.POTTED_AZURE_BLUET);
		p.put(8,2,-67,Blocks.LANTERN);
		p.stair(13,1,-71,Blocks.SPRUCE_STAIRS,EAST);
		p.put(13,1,-70,OAK);
		p.put(13,2,-70,Blocks.FLOWER_POT);
	}
}
