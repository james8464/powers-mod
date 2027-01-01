package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.UnionWardTimber.BEAM;
import static com.powers.realm.worldgen.UnionWardTimber.BOTH;
import static com.powers.realm.worldgen.UnionWardTimber.CUT;
import static com.powers.realm.worldgen.UnionWardTimber.LIP;
import static com.powers.realm.worldgen.UnionWardTimber.OAK;
import static com.powers.realm.worldgen.UnionWardTimber.POST;
import static com.powers.realm.worldgen.UnionWardTimber.SILL;
import static com.powers.realm.worldgen.UnionWardTimber.SLAB;

/** The well serves the high street. Behind it, the handcarts take a second route
 * through the drying yard, past the old pear trees and down to the gleaners' plots. */
final class UnionWardYards {
	private static final int[][] TREES={
			{-112,23,7,3},{-112,35,9,1},{-84,38,6,2},{-66,40,7,1},{-34,37,5,3},
			{-105,48,6,2},{-87,46,7,1},{-56,68,7,0},{-20,58,6,1},{-16,75,7,3},
			{-93,80,9,1},{-100,80,6,2},{-84,87,6,0},{-82,95,7,1},{-56,97,6,3},
			{-43,92,6,1},{-37,92,7,0},{-30,91,5,2},{-24,89,6,1},{-26,98,7,3},{-18,94,8,0}
	};
	private static final int[][] POSTS={
			{-65,14,3},{-58,33,1},{-80,40,0},{-104,46,2},{-72,43,0},
			{-50,49,1},{-64,51,3},{-43,41,0},{-25,49,2},{-15,42,0},
			{-57,57,1},{-80,75,1},{-60,82,0},{-31,81,0},{-20,69,3}
	};

	private UnionWardYards() {}

	static void paint(KingdomCanvas c) {
		var p=new KingdomLot(c,0,0,0);
		for (int[] t:TREES) if (c.near(t[0]-4,t[1]-4,t[0]+4,t[1]+4))
			pear(p.at(t[0],t[1],t[3]),t[2]);
		for (int[] b:POSTS) if (c.near(b[0]-2,b[1]-2,b[0]+2,b[1]+2))
			lamp(p.at(b[0],b[1],b[2]));
		if (c.near(-116,10,-13,41)) verge(p);
		if (c.near(-116,42,-13,78)) yards(p);
		if (c.near(-98,76,-13,103)) orchard(p);
		if (c.near(-70,87,-55,100)) field(c);
	}

	private static final String[] BOWER={
			"...11....","..13221..",".1234431.","12355542.",".23444321",".132231..","..11.1..."
	};

	private static void pear(KingdomLot p,int h) {
		// The heavier limbs shelter the seats and the drayways. Blossoms hang on the outside tips.
		p.put(0,0,0,Blocks.ROOTED_DIRT);
		p.put(1,0,0,Blocks.PODZOL);
		p.put(-1,0,1,Blocks.COARSE_DIRT);
		p.put(1,1,0,Blocks.SHORT_GRASS);
		p.box(0,1,0,0,h-1,0,Blocks.OAK_LOG);
		p.box(-1,h-2,0,-1,h,0,Blocks.OAK_WOOD);
		p.box(0,h-1,1,1,h-1,1,Blocks.OAK_WOOD);
		p.box(1,h,1,2,h,1,Blocks.OAK_WOOD);
		p.box(-1,h,-1,-1,h,-2,Blocks.OAK_WOOD);
		for (int u=-4;u<=4;u++) for (int v=-3;v<=3;v++) {
			int n=BOWER[v+3].charAt(u+4)-'0';
			if (n<1) continue;
			int high=h+1+n/2+(v<0 && u<1?1:0);
			int low=high-n+1;
			p.box(u,low,v,u,high,v,n>=4?Blocks.OAK_LEAVES:Blocks.AZALEA_LEAVES);
		}
		p.box(-2,h+4,-1,-1,h+4,0,Blocks.OAK_LEAVES);
		p.put(-3,h,0,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(2,h,2,Blocks.FLOWERING_AZALEA_LEAVES);
		p.put(3,h,1,Blocks.AZALEA_LEAVES);
	}

	private static void lamp(KingdomLot p) {
		p.put(0,1,0,CUT);
		p.box(0,2,0,0,4,0,Blocks.SPRUCE_FENCE);
		p.box(0,5,0,0,5,1,BEAM);
		p.put(0,6,0,LIP);
		p.hanging(0,4,1);
	}

	private static void verge(KingdomLot p) {
		p.box(-114,0,26,-109,0,32,Blocks.COARSE_DIRT);
		p.box(-114,1,28,-113,2,31,Blocks.SPRUCE_WOOD);
		p.box(-113,1,30,-112,1,31,Blocks.OAK_LOG);
		p.put(-113,3,29,Blocks.LANTERN);
		p.put(-110,1,27,Blocks.COMPOSTER);
		p.put(-110,1,26,Blocks.PUMPKIN);
		hedge(p.at(-105,37,0),5);
		hedge(p.at(-93,40,0),5);
		hedge(p.at(-81,35,0),3);
		p.box(-95,0,35,-91,0,39,Blocks.COARSE_DIRT);
		p.box(-94,1,39,-92,1,39,Blocks.OAK_STAIRS);
		p.put(-74,1,36,Blocks.BARREL);
		p.put(-74,2,36,Blocks.FLOWER_POT);
		p.put(-72,1,36,Blocks.LOOM);
		p.box(-72,1,37,-70,1,37,Blocks.WOOL.red());
		p.put(-71,2,37,Blocks.WOOL.orange());
		p.box(-67,0,17,-66,0,27,Blocks.PACKED_MUD);
		p.box(-67,1,17,-67,2,21,Blocks.OAK_LEAVES);
		p.put(-66,1,22,Blocks.COMPOSTER);
		// The herb seller keeps a paved loop all the way around the cold frame.
		p.box(-29,0,32,-24,0,38,Blocks.COARSE_DIRT);
		p.box(-28,0,34,-25,0,37,Blocks.MOSS_BLOCK);
		for (int x=-28;x<=-25;x++) {
			p.put(x,1,34,x%2==0?Blocks.OXEYE_DAISY:Blocks.AZURE_BLUET);
			p.put(x,1,36,x%2==0?Blocks.ALLIUM:Blocks.POPPY);
		}
		p.put(-24,1,35,Blocks.WATER_CAULDRON);
		p.put(-24,1,36,Blocks.COMPOSTER);
		hedge(p.at(-16,39,0),4);
		p.put(-26,1,14,Blocks.MELON);
		p.put(-25,1,14,Blocks.PUMPKIN);
	}

	private static void hedge(KingdomLot p,int n) {
		for (int x=0;x<n;x++) {
			p.put(x,0,0,Blocks.MOSS_BLOCK);
			p.put(x,1,0,x%3==0?Blocks.FLOWERING_AZALEA_LEAVES:Blocks.AZALEA_LEAVES);
			if (x==1) p.put(x,2,0,Blocks.OAK_LEAVES);
		}
		p.put(n-1,0,1,Blocks.GRASS_BLOCK);
		p.put(n-1,1,1,Blocks.POPPY);
	}

	private static void yards(KingdomLot p) {
		// The stone yard and its outlying sharpening wheel.
		p.box(-109,0,53,-107,0,64,Blocks.COARSE_DIRT);
		p.box(-109,1,54,-107,1,56,SILL);
		p.put(-108,2,55,Blocks.RAW_IRON_BLOCK);
		p.put(-108,1,59,Blocks.STONECUTTER);
		p.put(-108,1,62,Blocks.WATER_CAULDRON);
		p.put(-108,1,63,Blocks.BARREL);
		p.put(-108,2,63,Blocks.LANTERN);
		p.put(-109,1,66,Blocks.GRAVEL);
		p.box(-101,0,47,-98,0,49,Blocks.PACKED_MUD);
		p.put(-100,1,48,Blocks.ANVIL);
		p.workstation(-99,1,48,Blocks.GRINDSTONE);
		hedge(p.at(-93,49,0),5);
		hedge(p.at(-79,53,0),4);
		hedge(p.at(-52,54,0),6);
		p.box(-63,0,58,-62,0,68,Blocks.COARSE_DIRT);
		p.box(-63,1,60,-63,1,64,Blocks.OAK_WOOD);
		p.box(-63,2,62,-63,2,64,Blocks.SPRUCE_WOOD);
		p.put(-63,3,63,Blocks.LANTERN);
		p.put(-62,1,67,Blocks.OAK_LOG);
		p.put(-61,1,67,Blocks.BARREL);
		p.box(-33,0,51,-26,0,54,Blocks.COARSE_DIRT);
		p.box(-31,1,52,-28,1,52,OAK);
		p.put(-28,2,52,Blocks.POTTED_POPPY);
		p.put(-31,2,52,Blocks.LANTERN);
		p.box(-29,1,53,-28,1,53,Blocks.SPRUCE_STAIRS);
		hedge(p.at(-23,61,3),5);
		p.put(-36,1,75,Blocks.MELON);
		p.put(-35,1,75,Blocks.PUMPKIN);
		p.put(-35,1,74,Blocks.PUMPKIN);
		p.put(-34,1,75,Blocks.COMPOSTER);
		p.put(-74,1,50,Blocks.BARREL);
		p.put(-74,2,50,Blocks.POTTED_FERN);
	}

	private static void orchard(KingdomLot p) {
		// Low dry-stone walls leave a gap at the fruit stall.
		p.box(-49,0,91,-47,0,94,Blocks.COARSE_DIRT);
		p.box(-51,0,92,-48,0,94,Blocks.PACKED_MUD);
		for (int x=-42;x<=-20;x++) {
			int z=x< -36?88:x< -26?87:86;
			if (x==-35 || x==-34 || x==-28 || x==-27) continue;
			p.put(x,1,z,x%4==0?Blocks.MOSSY_COBBLESTONE:Blocks.COBBLESTONE_SLAB);
			p.put(x,0,z+1,Blocks.PODZOL);
			if (x%3==0) p.put(x,1,z+1,Blocks.SHORT_GRASS);
		}
		for (int[] bush:new int[][]{{-51,96},{-43,100},{-37,100},{-26,94},{-73,86},{-88,80}})
			hedge(p.at(bush[0],bush[1],0),3);
		for (int[] basket:new int[][]{{-40,94},{-34,90},{-28,97},{-23,91},{-85,89},{-91,83}}) {
			int x=basket[0],z=basket[1];
			p.put(x,1,z,Blocks.BARREL);
			p.put(x+1,1,z,Blocks.PUMPKIN);
			p.put(x,2,z,Blocks.LANTERN);
		}
		var booth=p.at(-49,89,2);
		booth.box(-4,0,-2,4,0,2,Blocks.PACKED_MUD);
		for (int s:BOTH) {
			booth.box(s*3,1,-1,s*3,4,-1,POST);
			booth.box(s*3,4,-1,s*3,4,2,BEAM);
			booth.hanging(s*3,3,2);
		}
		for (int i=-4;i<=4;i++) {
			var cloth=i%3==0?Blocks.WOOL.red():Blocks.WOOL.white();
			booth.box(i,5,-2,i,5,1,cloth);
			booth.box(i,4,2,i,5,2,cloth);
		}
		booth.box(-2,1,1,2,1,1,BEAM);
		booth.put(-2,2,1,Blocks.MELON);
		booth.put(0,2,1,Blocks.CAKE);
		booth.put(1,2,1,Blocks.FLOWER_POT);
		booth.put(2,2,1,Blocks.PUMPKIN);
		booth.put(-2,1,-1,Blocks.BARREL);
		// A narrow timber barrow on the way back to the smith.
		var cart=p.at(-90,78,0);
		cart.box(-1,1,-2,1,1,1,Blocks.SPRUCE_PLANKS);
		for (int s:BOTH) {
			cart.put(s*2,1,0,Blocks.STRIPPED_DARK_OAK_WOOD);
			cart.box(s,2,-2,s,2,1,SLAB);
			cart.box(s,1,2,s,1,3,Blocks.OAK_FENCE);
		}
		cart.put(0,2,-1,Blocks.HAY_BLOCK);
		cart.put(0,2,0,Blocks.BARREL);
	}

	private static void field(KingdomCanvas c) {
		// The field fits within four blocks of the covered spring.
		var earth=Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE,7);
		var wheat=Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AGE_7,7);
		c.box(-68,-1,89,-60,-1,97,Blocks.DIRT);
		for (int x=-68;x<=-60;x++) for (int z=89;z<=97;z++) {
			int d=Math.max(Math.abs(x+64),Math.abs(z-93));
			if (d==0) {
				c.put(x,0,z,Blocks.WATER);
				c.put(x,1,z,Blocks.OAK_SLAB);
			} else {
				c.state(x,0,z,earth);
				c.state(x,1,z,wheat);
			}
		}
		for (int s:BOTH) {
			var f=new KingdomLot(c,-64,93,s<0?2:0);
			for (int x=-4;x<=4;x++) {
				if (Math.abs(x)>1) f.across(x,1,5,Blocks.SPRUCE_FENCE);
				f.at(-5,0,1).across(x,1,0,Blocks.SPRUCE_FENCE);
			}
			for (int x:new int[]{-5,-2,2,5}) f.put(x,1,5,POST);
			f.put(-2,2,5,Blocks.LANTERN);
		}
		c.box(-69,1,99,-67,1,99,Blocks.HAY_BLOCK);
		c.put(-68,2,99,Blocks.HAY_BLOCK);
	}
}
