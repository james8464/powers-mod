package com.powers.realm.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The west grain lane meets the watch road below the orchard. */
final class UnionCommons {
	private static final Block POST=Blocks.DARK_OAK_LOG, OAK=Blocks.STRIPPED_OAK_WOOD, BEAM=Blocks.SPRUCE_WOOD;
	private static final Block CUT=Blocks.POLISHED_TUFF, VALVE=Blocks.CHISELED_COPPER.waxed().exposed();
	private static final int[] SIDES={-1,1};
	private static final int[][] LANES={
			{-7,116,-18,116,-26,115,-32,114,-37,110,-42,108,-47,108,-47,111},
			{-47,108,-54,107,-60,106,-63,108,-65,114,-67,116},
			{-30,114,-29,119,-32,123,-39,124,-46,127,-49,126,-54,122},
			{-31,119,-37,119,-39,117},
			{-29,118,-27,123,-27,127,-24,130,-18,130},
			{-47,108,-47,104},
			{37,123,43,123,46,121,49,121},
			{39,123,43,125,46,127,47,124},
			{57,115,57,119,56,122,56,124}
	};

	private UnionCommons() {}

	static void paint(KingdomCanvas c) {
		boolean west=c.near(-75,104,-7,137), east=c.near(37,115,70,137);
		if (!west && !east) return;
		lanes(c,west);
		var p=new KingdomLot(c,0,0,0);
		if (west) {
			bank(c,-74,-66,0);
			bank(c,-62,-52,0);
			bank(c,-43,-31,1);
			bank(c,-28,-16,1);
			crop(p.at(-69,109,0),4,4,Blocks.WHEAT);
			crop(p.at(-59,118,0),4,4,Blocks.WHEAT);
			crop(p.at(-21,108,0),4,4,Blocks.CARROTS);
			crop(p.at(-21,123,0),4,4,Blocks.WHEAT);
			crop(p.at(-34,129,0),4,3,Blocks.WHEAT);
			orchard(p);
			yard(p);
			UnionCommonsMill.paint(p.at(-47,117,2));
		} else {
			bank(c,38,51,1);
			bank(c,57,66,0);
			crop(p.at(61,119,0),3,3,Blocks.BEETROOTS);
			press(p.at(51,121,1));
			fruit(p.at(40,118,3),6);
			fruit(p.at(40,128,1),5);
			eastYard(p);
		}
	}

	private static void lanes(KingdomCanvas c,boolean west) {
		for (int x=Math.max(c.minX,west ? -75 : 37);x<=Math.min(c.minX+15,west ? -7 : 70);x++) {
			for (int z=Math.max(c.minZ,west ? 104 : 115);z<=Math.min(c.minZ+15,137);z++) {
				if (x*x+z*z>=138*138 || west && x> -16 && Math.abs(z-116)>1) continue;
				double d=100;
				for (int[] road:LANES) {
					if ((road[0]<0)!=west) continue;
					for (int i=2;i<road.length;i+=2) {
						int a=road[i-2],b=road[i-1],dx=road[i]-a,dz=road[i+1]-b;
						double t=Math.clamp(((x-a)*dx+(z-b)*dz)/(double)(dx*dx+dz*dz),0.,1.);
						double u=x-(a+dx*t),v=z-(b+dz*t);
						d=Math.min(d,u*u+v*v);
					}
				}
				double grit=noise(x,z,3);
				if (d<3.2+grit) {
					Block core=grit>.31 ? Blocks.GRAVEL : grit<-.38 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD;
					c.put(x,0,z,hash(x,z)%8==0 ? Blocks.ANDESITE : core);
				}
			}
		}
	}

	// Intermittent stone revetment with turf growing over the older sections.
	private static void bank(KingdomCanvas c,int a,int b,int hedge) {
		for (int x=Math.max(c.minX,a);x<=Math.min(c.minX+15,b);x++) {
			int z=(int)Math.sqrt(138*138-1-x*x);
			if (z<115 || z>137 || x>=-38 && x<=-30 && z<=132 || x>=58 && x<=64 && z<=122) continue;
			c.put(x,0,z,x%4==0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
			if (x==a || x==b || x%9==0) {
				c.put(x,1,z,CUT);
				c.put(x,2,z,x==a ? Blocks.LANTERN : Blocks.POLISHED_TUFF_SLAB);
			} else if (hedge>0) {
				c.put(x,1,z,Blocks.MOSS_BLOCK);
				c.put(x,2,z,x%5==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
			} else c.put(x,1,z,Blocks.MOSSY_COBBLESTONE_SLAB);
		}
	}

	private static void crop(KingdomLot p,int w,int d,Block crop) {
		if (!p.near(-w,-d,w,d)) return;
		var moist=Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE,7);
		for (int x=-w;x<=w;x++) for (int z=-d;z<=d;z++) {
			if (x==0 && z==0) {
				p.put(0,0,0,Blocks.WATER);
				p.put(0,1,0,Blocks.SPRUCE_SLAB);
			} else if (Math.abs(x)==w && Math.abs(z)==d && (x+z>0 || crop!=Blocks.WHEAT)) {
				p.put(x,0,z,Blocks.COARSE_DIRT);
				p.put(x,1,z,crop==Blocks.WHEAT ? Blocks.CORNFLOWER : Blocks.AZURE_BLUET);
			} else {
				p.state(x,0,z,moist);
				// Vanilla crops in this skyless realm need real block light above the leaves.
				if (Math.abs(x)==2 && Math.abs(z)==2) p.put(x,2,z,Blocks.LIGHT);
				int age=x== -w && z>0 || hash(x-w,z+d)%13==0 ? 6 : 7;
				p.state(x,1,z,crop==Blocks.BEETROOTS
						? crop.defaultBlockState().setValue(BlockStateProperties.AGE_3,3)
						: crop.defaultBlockState().setValue(BlockStateProperties.AGE_7,age));
			}
		}
	}

	private static void orchard(KingdomLot p) {
		fruit(p.at(-30,107,2),6);
		fruit(p.at(-58,110,0),5);
		fruit(p.at(-21,132,0),6);
		p.box(-28,1,106,-28,1,111,Blocks.AZALEA_LEAVES);
		p.put(-28,2,108,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-27,1,110,Blocks.POPPY);
		p.put(-27,1,111,Blocks.OXEYE_DAISY);
		p.box(-16,1,119,-16,1,127,Blocks.OAK_LEAVES);
		p.put(-16,2,123,Blocks.AZALEA_LEAVES);
		p.put(-16,2,124,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(-17,1,118,Blocks.COMPOSTER);
		p.put(-16,1,118,Blocks.BARREL);
		p.put(-16,2,118,Blocks.LANTERN);
		p.put(-26,1,111,Blocks.BARREL);
		p.put(-26,2,111,Blocks.PUMPKIN);
		p.put(-24,1,113,Blocks.MELON);
		p.put(-23,1,113,Blocks.PUMPKIN);
	}

	private static void fruit(KingdomLot p,int h) {
		if (!p.near(-3,-3,3,3)) return;
		p.put(0,0,0,Blocks.ROOTED_DIRT);
		p.box(0,1,0,0,h,0,Blocks.JUNGLE_LOG);
		p.box(1,3,0,1,h-1,0,Blocks.JUNGLE_LOG);
		p.box(-1,h-2,0,-1,h,-1,Blocks.JUNGLE_LOG);
		p.put(-2,h,-1,Blocks.JUNGLE_LOG);
		for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) {
			int left=(x+1)*(x+1)+(z+1)*(z+1),right=(x-1)*(x-1)+z*z;
			if (left<6) p.box(x,h,z,x,h+1,z,Blocks.OAK_LEAVES);
			if (right<6) p.box(x,h-1,z,x,h,z,Blocks.AZALEA_LEAVES);
			if (left<2) p.put(x,h+2,z,Blocks.OAK_LEAVES);
		}
		p.put(-2,h,-2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,h-1,1,Blocks.FLOWERING_AZALEA_LEAVES);
		var pod=Blocks.COCOA.defaultBlockState().setValue(BlockStateProperties.AGE_2,2);
		p.state(1,3,1,pod.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
		p.state(-1,2,0,pod.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
		p.state(0,3,-1,pod.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
		p.put(2,1,1,Blocks.FERN);
		p.put(-2,1,-1,Blocks.OXEYE_DAISY);
	}

	private static void yard(KingdomLot p) {
		p.put(-66,1,104,Blocks.COMPOSTER);
		p.put(-65,1,104,Blocks.HAY_BLOCK);
		p.put(-64,1,113,Blocks.BARREL);
		p.put(-64,2,113,Blocks.LANTERN);
		p.box(-73,1,104,-68,1,104,Blocks.OAK_LEAVES);
		p.put(-71,2,104,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(-60,1,112,-59,1,113,Blocks.HAY_BLOCK);
		p.put(-59,2,113,Blocks.HAY_BLOCK);
		p.put(-58,1,113,Blocks.COMPOSTER);
		p.box(-61,1,113,-61,3,113,POST);
		p.box(-61,3,112,-61,3,113,BEAM);
		p.hanging(-61,2,112);
		p.box(-42,1,125,-40,1,125,Blocks.BARREL);
		p.put(-42,2,125,Blocks.FLOWER_POT);
		p.put(-41,2,125,Blocks.HAY_BLOCK);
		p.put(-40,2,125,Blocks.LANTERN);
		// A field cart below the loading beam, its shafts pointing to the high road.
		p.box(-36,1,107,-33,1,109,Blocks.SPRUCE_SLAB);
		for (int s:SIDES) {
			p.put(-35,1,108+2*s,BEAM);
			p.box(-36,2,108+s,-33,2,108+s,Blocks.SPRUCE_SLAB);
			p.box(-32,1,108+s,-31,1,108+s,Blocks.OAK_FENCE);
		}
		p.put(-36,2,108,Blocks.HAY_BLOCK);
		p.put(-35,2,108,Blocks.HAY_BLOCK);
		p.put(-36,3,108,Blocks.HAY_BLOCK);
		p.put(-33,2,108,Blocks.BARREL);
		p.put(-32,1,106,Blocks.BARREL);
		p.put(-31,1,106,Blocks.PUMPKIN);
	}

	private static void press(KingdomLot p) {
		if (!p.near(-4,-5,4,5)) return;
		p.box(-4,0,-4,4,0,4,Blocks.PACKED_MUD);
		p.box(-3,0,-3,3,0,3,Blocks.SPRUCE_PLANKS);
		for (int s:SIDES) {
			p.box(s*3,1,-3,s*3,1,3,CUT);
			p.box(s*3,2,-3,s*3,2,2,Blocks.SPRUCE_SLAB);
			p.box(s*3,5,-4,s*3,5,4,BEAM);
			for (int v:new int[]{-3,0,3}) {
				p.box(s*3,1,v,s*3,5,v,POST);
				p.put(s*3,2,v,VALVE);
				p.corbel(s*2,4,v,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			}
			p.put(s*3,5,5,BEAM);
			p.hanging(s*3,4,5);
			p.box(s,6,-3,2*s,6,-3,OAK);
			p.box(s*2,1,-2,s*2,5,-2,POST);
			p.put(s*2,1,-1,Blocks.BARREL);
		}
		// The wheel turns a vertical press screw over a granite trough.
		p.box(-2,5,-2,2,5,-2,OAK);
		p.box(0,2,-2,0,6,-2,Blocks.SPRUCE_FENCE);
		p.box(-1,3,-2,1,3,-2,OAK);
		p.put(0,3,-2,VALVE);
		p.box(-1,1,-2,1,1,-2,Blocks.POLISHED_GRANITE);
		p.put(0,1,-1,Blocks.WATER_CAULDRON);
		p.workstation(-2,1,2,Blocks.GRINDSTONE);
		p.put(2,1,2,Blocks.CRAFTING_TABLE);
		p.put(2,2,2,Blocks.LANTERN);
		for (int v=-5;v<=5;v++) {
			p.put(0,9,v,POST);
			p.put(0,8,v,OAK);
			for (int s:SIDES) for (int x=1;x<=4;x++) {
				int y=9-x;
				p.stair(x*s,y,v,Math.abs(v)==5 ? Blocks.DARK_OAK_STAIRS : Blocks.BRICK_STAIRS,
						s>0 ? Direction.WEST : Direction.EAST);
				if (x<4) p.put(x*s,y-1,v,Math.abs(v)==5 ? BEAM : Blocks.BRICKS);
			}
		}
		p.box(-3,5,3,3,5,3,BEAM);
		p.box(0,5,3,0,7,3,POST);
		p.put(0,5,4,Blocks.HONEYCOMB_BLOCK);
		p.put(0,5,5,Blocks.SPRUCE_TRAPDOOR);
	}

	private static void eastYard(KingdomLot p) {
		p.box(47,1,116,48,1,116,Blocks.HAY_BLOCK);
		p.put(48,2,116,Blocks.HAY_BLOCK);
		p.put(47,1,117,Blocks.BARREL);
		p.put(45,1,117,Blocks.BARREL);
		p.put(45,2,117,Blocks.POTTED_DANDELION);
		p.box(43,1,118,43,1,120,Blocks.AZALEA_LEAVES);
		p.put(43,2,118,Blocks.FLOWERING_AZALEA_LEAVES);
		p.box(64,1,115,68,1,115,Blocks.AZALEA_LEAVES);
		p.put(66,2,115,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(65,1,117,Blocks.COMPOSTER);
		p.box(65,1,118,66,1,118,Blocks.PUMPKIN);
		p.put(65,2,118,Blocks.MELON);
		p.put(65,1,119,Blocks.BARREL);
		p.put(65,2,119,Blocks.LANTERN);
		p.box(42,1,128,45,1,128,Blocks.SPRUCE_PLANKS);
		p.put(42,2,128,Blocks.LANTERN);
		p.put(43,2,128,Blocks.MELON);
		p.put(44,2,128,Blocks.PUMPKIN);
		p.put(45,2,128,Blocks.MELON);
	}
}
