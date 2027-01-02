package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.BIRCH_LOG;
import static net.minecraft.world.level.block.Blocks.CAVE_VINES;
import static net.minecraft.world.level.block.Blocks.CAVE_VINES_PLANT;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;

/** Old trees lean over the inside of each bend. The lowest live branches leave room for a boat. */
final class CanopyWood {
	private CanopyWood() {}

	private static final int[][] EDGE={
			{305,320,15},{310,330,11},{318,336,14},{323,345,9},{322,351,13},{316,354,17},
			{320,361,12},{320,367,16},{315,374,12},{319,378,10},{321,385,9},{317,390,14},
			{322,397,8},{312,397,12},{309,407,15},{308,416,12},{310,430,9},{316,436,15},
			{327,444,10},{336,446,14},{345,445,12},{352,440,10},{359,434,12},{363,421,18},
			{365,414,11},{362,405,10},{358,396,13},{354,391,15},{348,384,10},{350,378,13},
			{352,367,15},{349,361,13},{350,357,14},{353,350,10},{354,346,15},{359,339,11},
			{362,332,13},{368,324,12},{362,296,13},{314,298,14},{326,297,10},{346,294,9}
	};

	static void paint(KingdomCanvas c) {
		for (var a:EDGE) if (!FloodQuay.reserved(a[0],a[1]) && c.near(a[0]-8,a[1]-8,a[0]+8,a[1]+8)) oak(c,a[0],a[1],a[2],true);
		int minX=Math.max(218,c.minX-7), minZ=Math.max(192,c.minZ-7);
		for (int i=minX/8;i<=(c.minX+22)/8;i++) for (int j=minZ/8;j<=(c.minZ+22)/8;j++) {
			int s=hash(i+952,j);
			int x=i*8+1+s%6,z=j*8+1+s/11%6;
			if (FloodQuay.reserved(x,z) || x<225 || x>404 || z>457 || z<202 || !c.near(x-7,z-7,x+7,z+7)) continue;
			if (Math.max(x,z)<=276 || z<293 && x>=246 && x<=363 && z>238) continue;
			if (z>=293 && z<336 && (x>=306 && x<=367 || x>=255 && x<306 && z<301)
					|| z>=336 && z<=392 && Math.abs(x-336)<19) continue;
			if (Math.hypot(x-336,z-416)<30 || s%23==0) continue;
			oak(c,x,z,7+s/31%10,false);
		}
	}

	private static int grade(int x,int z) {
		if (z>405 || x>=259 && x<=385 && z>=253) return CanopyRiver.surface(x,z,0);
		var k=com.powers.realm.ColourKingdom.GREEN;
		int wild=(int)Math.round(KingdomLandscape.ridgeHeight(k.x(),k.z(),false,x,z));
		return CanopyRiver.surface(x,z,wild);
	}

	private static void oak(KingdomCanvas c,int x,int z,int span,boolean old) {
		int base=grade(x,z);
		if (base<3 || base>42) return;
		int s=hash(z,x), h=base+span;
		Block log=old?(span>=13?DARK_OAK_LOG:OAK_LOG):s%7==0?BIRCH_LOG:OAK_LOG;
		Block leaves=log==BIRCH_LOG?BIRCH_LEAVES:log==DARK_OAK_LOG?DARK_OAK_LEAVES:OAK_LEAVES;
		c.box(x,base,z,x,h,z,log);
		for (int n=0;n<4;n++) {
			int dx=n==1?1:n==3?-1:0, dz=n==0?1:n==2?-1:0;
			int ground=grade(x+dx,z+dz);
			if (old && ground>=1 && ground<base+4) {
				int top=base+1+(s>>(n+4))%3;
				if (ground<=top) c.box(x+dx,ground,z+dz,x+dx,top,z+dz,log);
			}
			int y=h-2-(s>>(3*n))%3;
			int length=old && (n==1 && x<336 || n==3 && x>336)?4:2;
			Block limb=log==BIRCH_LOG?net.minecraft.world.level.block.Blocks.BIRCH_WOOD
					:log==DARK_OAK_LOG?net.minecraft.world.level.block.Blocks.DARK_OAK_WOOD:net.minecraft.world.level.block.Blocks.OAK_WOOD;
			c.box(x,y,z,x+length*dx,y,z+length*dz,limb);
			int a=x+dx*length,b=z+dz*length;
			c.box(a,y,b,a,y+1,b,limb);
			head(c,a,y+1,b,2+s/17%2,leaves,s+n);
			if (old && (s>>n)%3==0 && z>335) {
				int drop=Math.min(y-7,1+(s>>n)%5);
				for (int i=1;i<=drop && y-i>=7;i++) {
					int u=a-dz,v=b+dx;
					if (i==1) c.put(u,y,v,leaves);
					c.state(u,y-i,v,(i==drop?CAVE_VINES:CAVE_VINES_PLANT).defaultBlockState().setValue(BlockStateProperties.BERRIES,i==drop));
				}
			}
		}
		head(c,x,h+1,z,old?4:3,leaves,s);
	}

	private static void head(KingdomCanvas c,int x,int y,int z,int r,Block leaf,int seed) {
		if (!c.near(x-r,z-r,x+r,z+r)) return;
		for (int a=Math.max(c.minX,x-r);a<=Math.min(c.minX+15,x+r);a++) {
			for (int b=Math.max(c.minZ,z-r);b<=Math.min(c.minZ+15,z+r);b++) {
				int d=(a-x)*(a-x)+(b-z)*(b-z);
				if (d>r*r+1 || d>r*r-2 && hash(a+seed,b)%3==0) continue;
				int bottom=d<=1?y:y-1;
				int top=d<r*r/2?y+1:y;
				c.box(a,bottom,b,a,top,b,leaf);
			}
		}
	}
}
