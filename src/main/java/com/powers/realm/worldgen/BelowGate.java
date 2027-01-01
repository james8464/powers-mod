package com.powers.realm.worldgen;

import com.powers.KingdomPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;

/** The old gate lies below the street. The stair turns west where it meets the flooded seam. */
public final class BelowGate {
	public static final BlockPos KEY=new BlockPos(150,68,-60);
	public static final BlockPos LANDING=new BlockPos(150,68,-54);
	private static final Block FIELD=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","kingdom_portal")).orElse(Blocks.NETHER_PORTAL);
	private static final Block ROUGH=Blocks.COBBLESTONE, PALE=Blocks.DIORITE, DARK=Blocks.TUFF;
	private static final Block MOSS=Blocks.MOSSY_COBBLESTONE, CUT=Blocks.STONE_BRICKS, LAMP=Blocks.PEARLESCENT_FROGLIGHT;
	// West and east faces of the seam, from the narrow rear cleft to the stair.
	private static final int[][] FACES={
			{-72,147,154},{-69,140,160},{-65,138,164},{-62,133,163},{-58,130,169},
			{-55,132,172},{-52,136,171},{-49,134,178},{-46,137,181},{-42,143,180},
			{-39,152,178},{-37,158,177},{-35,166,176}
	};

	private BelowGate() {}

	static void paint(KingdomCanvas c) {
		if (c.near(130,-72,181,-35)) {
			chamber(c);
			if (c.near(143,-64,157,-52)) gate(c);
		}
		if (c.near(169,-34,175,-4)) steps(c);
	}

	private static void steps(KingdomCanvas c) {
		for (int i=0;i<=30;i++) {
			int z=-4-i;
			if (!c.near(169,z,175,z)) continue;
			boolean flight=i>0 && i<30;
			int y=97-Math.min(i,29);
			int ceiling=i<10?103:y+7;
			for (int x=169;x<=175;x++) {
				if (x==169 || x==175) {
					int top=i<10?97:ceiling;
					c.box(x,y,z,x,top,z,i%6==1?CUT:ROUGH);
					if (i%6==1) {
						c.put(x,y+2,z,LAMP);
						c.put(x,y+3,z,Blocks.CHISELED_STONE_BRICKS);
					}
					if (i==1 || i==9) {
						c.put(x,98,z,Blocks.CHISELED_STONE_BRICKS);
						c.put(x,99,z,Blocks.LANTERN);
					} else if (i<10) c.put(x,98,z,i==0?Blocks.STONE_BRICK_SLAB:Blocks.COBBLESTONE_WALL);
					if (i==10) c.box(x,ceiling,z,x,98,z,CUT);
					continue;
				}
				c.put(x,y,z,ROUGH);
				c.box(x,y+1,z,x,ceiling,z,Blocks.AIR);
				if (flight) c.stair(x,y+1,z,hash(x,z)%7==0?Blocks.MOSSY_COBBLESTONE_STAIRS:
						Blocks.COBBLESTONE_STAIRS,Direction.SOUTH);
				if (i>=10) {
					int h=ceiling-(Math.abs(x-172)==2?1:0);
					c.put(x,h,z,i%6==1?CUT:hash(x,z)%4==0?PALE:ROUGH);
					if (i==10) {
						c.box(x,h,z,x,97,z,CUT);
						c.put(x,98,z,Blocks.STONE_BRICK_SLAB);
						c.put(x,h,z,x==172?LAMP:MOSS);
						c.put(x,97,z,x==172?Blocks.CHISELED_STONE_BRICKS:ROUGH);
					}
					if (x==172 && i%6==1) c.put(x,h,z,LAMP);
				}
			}
		}
	}

	private static void chamber(KingdomCanvas c) {
		int k=1;
		for (int z=Math.max(c.minZ,-72);z<=Math.min(c.minZ+15,-35);z++) {
			while (FACES[k][0]<z) k++;
			int[] a=FACES[k-1],b=FACES[k];
			double t=(z-a[0])/(double)(b[0]-a[0]);
			int west=a[1]+(int)Math.round(t*(b[1]-a[1]));
			int east=a[2]+(int)Math.round(t*(b[2]-a[2]));
			for (int x=Math.max(c.minX,west);x<=Math.min(c.minX+15,east);x++) {
				int d=Math.min(Math.min(x-west,east-x),Math.min(z+72,-35-z));
				boolean entry=x>=169 && x<=175 && z>=-40;
				boolean walk=entry || x>=145 && x<=155 && z>=-64 && z<=-48 ||
						x>=150 && x<=174 && Math.abs(z+50-(x-150)*.5)<=3;
				int n=hash(x,z);
				double fault=noise(x,z,6),chip=noise(z,x,3);
				int floor=68+(walk?0:Math.max(0,(int)Math.round(4.5-d+2*fault+chip)));
				int roof=Math.min(88,74+Math.min(12,2*d)+(int)Math.round(3*fault+2*chip));
				if (walk) roof=Math.max(entry?75:81,roof);
				if (d==0 && !entry) floor=roof;
				for (int y=68;y<=floor;y++) c.put(x,y,z,vein(x,y,z,fault));
				if (roof>floor+1) c.box(x,floor+1,z,x,roof-1,z,Blocks.AIR);
				for (int y=roof;y<=Math.min(89,roof+1);y++) c.put(x,y,z,vein(x,y,z,fault));
				if (roof-floor<5) continue;
				if (walk) {
					if (n%5!=0) c.put(x,68,z,n%11==0?Blocks.CRACKED_STONE_BRICKS:n%3==0?ROUGH:CUT);
				} else if (pool(x,z)) {
					c.put(x,67,z,n%5==0?LAMP:Blocks.CLAY);
					c.put(x,68,z,Blocks.WATER);
				} else if (fault>.26 && n%3!=0) {
					c.put(x,floor,z,Blocks.MOSS_BLOCK);
					if (n%5==0) c.put(x,floor+1,z,Blocks.FERN);
				}
				if (seam(x,z)) {
					// Light wells end in pale crystal below the foundations of the street.
					c.box(x,roof-1,z,x,88,z,Blocks.AIR);
					c.put(x,89,z,LAMP);
					if (n%3!=0) c.put(x,roof,z,LAMP);
				} else if (!walk && fault>.12 && n%5==0 && roof-floor>=10) {
					vine(c,x,roof,z,3+n%Math.min(7,roof-floor-6));
				} else if (n%29==0 && roof-floor>8) c.put(x,roof-1,z,Blocks.HANGING_ROOTS);
			}
		}
	}

	private static Block vein(int x,int y,int z,double fault) {
		double seam=y+.41*x-.24*z+fault*3;
		if (seam>149 && seam<152 || seam>158 && seam<160) return PALE;
		if (seam<141) return DARK;
		return hash(x-y,z+y)%5==0?Blocks.ANDESITE:ROUGH;
	}

	private static boolean pool(int x,int z) {
		int dx=x-163,dz=z+54;
		return dx*dx+2*dz*dz<21;
	}

	private static boolean seam(int x,int z) {
		return z>=-60 && z<=-56 && x==141+(z+60)/2 ||
				z>=-55 && z<=-50 && x==162-(z+55)/3 ||
				z>=-45 && z<=-42 && x==156+(z+45)/2;
	}

	private static void vine(KingdomCanvas c,int x,int y,int z,int length) {
		c.put(x,y,z,Blocks.MOSS_BLOCK);
		for (int i=1;i<length;i++) c.state(x,y-i,z,Blocks.CAVE_VINES_PLANT.defaultBlockState()
				.setValue(BlockStateProperties.BERRIES,i%5==3));
		c.state(x,y-length,z,Blocks.CAVE_VINES.defaultBlockState()
				.setValue(BlockStateProperties.AGE_25,25).setValue(BlockStateProperties.BERRIES,true));
	}

	private static void gate(KingdomCanvas c) {
		var p=new KingdomLot(c,KEY.getX(),KEY.getZ()-1,0);
		var field=FIELD.defaultBlockState().setValue(NetherPortalBlock.AXIS,Direction.Axis.X);
		if (FIELD instanceof KingdomPortalBlock) field=field.setValue(KingdomPortalBlock.HUE,0);
		for (int x=-3;x<=3;x++) {
			boolean rim=Math.abs(x)==3;
			p.put(x,68,0,ROUGH);
			if (Math.abs(x)<=1) p.put(x,68,1,Blocks.CHISELED_STONE_BRICKS);
			for (int y=69;y<=75;y++) {
				if (rim) p.put(x,y,0,ROUGH);
				else p.state(x,y,0,field);
			}
			p.put(x,76,0,rim?Blocks.REDSTONE_BLOCK:ROUGH);
		}
		for (int sign:new int[]{-1,1}) {
			int x=4*sign;
			p.box(x,68,-1,x,74,0,MOSS);
			p.box(x,68,1,x,71,1,CUT);
			p.put(x,72,1,Blocks.CHISELED_STONE_BRICKS);
			p.stair(x,73,1,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			p.box(x,69,2,x,70,2,ROUGH);
			p.stair(x,71,2,Blocks.MOSSY_COBBLESTONE_STAIRS,Direction.NORTH);
			p.put(x,75,0,Blocks.COBBLESTONE_SLAB);
			p.put(2*sign,68,7,LAMP);
			p.put(3*sign,68,7,CUT);
			p.box(5*sign,69,-1,6*sign,70,0,PALE);
			p.put(5*sign,71,0,Blocks.MOSS_BLOCK);
		}
		c.put(LANDING.getX(),LANDING.getY(),LANDING.getZ(),Blocks.LODESTONE);
	}
}
