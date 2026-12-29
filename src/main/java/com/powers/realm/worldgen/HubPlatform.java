package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The ferry landing. The rays in the paving point at real doors.
 * Seven copper receipts can be read. The eighth stone points home. */
final class HubPlatform {
	private static final Block WOOD=Blocks.STRIPPED_DARK_OAK_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block GOLD=Blocks.GOLD_BLOCK;
	private static final Block TILE=Blocks.SMOOTH_QUARTZ;
	private static final Block[] DYE={Blocks.DYED_TERRACOTTA.red(),Blocks.DYED_TERRACOTTA.orange(),
			Blocks.DYED_TERRACOTTA.yellow(),Blocks.DYED_TERRACOTTA.lime(),Blocks.DYED_TERRACOTTA.lightBlue(),
			Blocks.DYED_TERRACOTTA.blue(),Blocks.DYED_TERRACOTTA.purple(),Blocks.CALCITE};
	private static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.magenta(),Blocks.GLASS};
	private HubPlatform() {}

	private static void compass(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double r=Math.hypot(x,z);
			if (r<9 || r>29) continue;
			int sector=(int)Math.round(Math.atan2(x,-z)*4/Math.PI);
			int hue=HearthVillage.hue(sector);
			double edge=(sector&1)==0?Math.min(Math.abs(x),Math.abs(z)):Math.abs(Math.abs(x)-Math.abs(z))*.7071;
			double ring=Math.abs(r-22);
			double leaf=Math.abs(r-14)+edge*1.6;
			Block ink=null;
			if (ring<1.5) ink=ring<.54?Blocks.POLISHED_TUFF:Blocks.STONE_BRICKS;
			if (ring<.64 && edge>5) ink=BRASS;
			if (edge<1.3 && r<24) ink=edge<.5?DYE[hue]:Blocks.POLISHED_ANDESITE;
			if (leaf<=4.4) ink=leaf>=3.55?Blocks.POLISHED_TUFF:leaf>2.7?BRASS:DYE[hue];
			if (r>=24 && r<28 && Math.abs(28-r-edge)<.57) ink=edge>=2.4?BRASS:DYE[hue];
			if (ink!=null) c.put(x,0,z,ink);
		}
		for (var k:ColourKingdom.ALL) c.put(k.markerX(),0,k.markerZ(),BRASS);
	}

	static void paint(KingdomCanvas c) {
		compass(c);
		if (!c.near(-11,-11,11,11)) return;
		// The central nine by nine is reserved for travelling parties.
		c.box(-6,1,-6,6,2,6,Blocks.STONE_BRICKS);
		for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)), b=Math.min(Math.abs(x),Math.abs(z));
			int hue=HearthVillage.hue((int)Math.round(Math.atan2(x,-z)*4/Math.PI));
			Block floor=a==0 ? Blocks.LODESTONE : a==1 ? (b==0 ? GOLD : Blocks.OCHRE_FROGLIGHT)
					: a==2 ? Blocks.CHISELED_QUARTZ_BLOCK : a==5 ? BRASS : a==6 ? Blocks.STONE_BRICKS : a==4 ? Blocks.POLISHED_DIORITE : TILE;
			if (a>=3 && (b==0 || a==b)) {
				floor=a==3 ? GLASS[hue] : a==5 ? GOLD : DYE[hue];
				if (a==3) c.put(x,2,z,Blocks.OCHRE_FROGLIGHT);
			}
			c.put(x,3,z,floor);
		}
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			approach(p);
			canopy(p,n);
		}
	}

	private static void approach(KingdomLot p) {
		for (int r=7;r<=9;r++) {
			int y=10-r;
			if (y>1) p.box(-r,1,r,r,y-1,r,Blocks.STONE_BRICKS);
			for (int i=-r+1;i<r;i++) {
				int w=Math.abs(i);
				p.stair(i,y,r,w==3 || w==r-1 ? Blocks.STONE_BRICK_STAIRS : Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			}
			p.put(r,y,r,r==8 ? Blocks.CHISELED_STONE_BRICKS : Blocks.ANDESITE);
		}
		for (int side:new int[]{-1,1}) {
			int post=side*5;
			p.box(post,1,7,post,4,8,Blocks.STONE_BRICKS);
			p.put(post,4,8,Blocks.CHISELED_STONE_BRICKS);
			p.box(post,5,8,post,6,8,Blocks.COBBLESTONE_WALL);
			p.box(post,7,8,post,10,8,Blocks.STRIPPED_SPRUCE_LOG);
			p.put(post,7,8,Blocks.CHISELED_COPPER.waxed().exposed());
			p.stair(post,5,7,Blocks.STONE_BRICK_STAIRS,Direction.SOUTH);
			p.box(post,1,9,post,3,9,Blocks.MOSSY_STONE_BRICKS);
			p.stair(post,4,9,Blocks.COBBLESTONE_STAIRS,Direction.NORTH);
			p.box(post,1,10,post,2,10,Blocks.STONE_BRICKS);
			p.put(post,3,10,Blocks.LANTERN);
			for (int i=4;i<=6;i++) for (int j=9;j<=11;j++) {
				if (i==5 && j<11 || i==6 && j==9) continue;
				int x=i*side;
				p.put(x,0,j,Blocks.MOSS_BLOCK);
				if (j==11) p.put(x,1,j,i==5 ? Blocks.AZALEA : i==4 ? Blocks.OXEYE_DAISY : Blocks.DANDELION);
				else p.box(x,1,j,x,i==4 && j==9 ? 3 : 2,j,i==6 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
			}
		}
	}

	// Four open trusses frame the ferry and leave the entire beam column clear.
	private static void canopy(KingdomLot p,int side) {
		int hue=HearthVillage.hue(4+2*side);
		p.box(-8,11,8,8,11,8,WOOD);
		p.box(-8,11,9,8,11,9,Blocks.SMOOTH_QUARTZ_SLAB);
		for (int s:new int[]{-1,1}) {
			p.corbel(4*s,10,8,Blocks.SPRUCE_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.corbel(6*s,10,8,Blocks.SPRUCE_STAIRS,s>0 ? Direction.WEST : Direction.EAST);
			p.corbel(3*s,11,7,Blocks.DARK_OAK_STAIRS,s>0 ? Direction.EAST : Direction.WEST);
			p.put(4*s,11,7,BRASS);
			p.put(5*s,10,9,BRASS);
			p.hanging(5*s,9,9);
		}
		for (int i=-9;i<=9;i++) {
			int w=Math.abs(i);
			p.box(i,12,8,i,12,9,Blocks.SPRUCE_PLANKS);
			p.stair(i,12,10,Blocks.SMOOTH_QUARTZ_STAIRS,Direction.NORTH);
			p.stair(i,13,9,Blocks.DARK_OAK_STAIRS,Direction.NORTH);
			// Keep the northern lintel low. The six o’clock mark is just above it.
			if (side==2 && w<=4) {
				p.put(i,13,9,Blocks.DARK_OAK_SLAB);
				if (w<=1) {
					p.put(i,12,9,Blocks.OCHRE_FROGLIGHT);
					p.put(i,12,10,GLASS[hue]);
				}
				continue;
			}
			p.put(i,13,8,WOOD);
			if (w<=3) {
				p.box(i,12,9,i,15-w,9,WOOD);
				if (w<=1) {
					p.box(i,12,9,i,14-w,9,Blocks.OCHRE_FROGLIGHT);
					p.box(i,12,10,i,14-w,10,GLASS[hue]);
				}
				if (w==0) {
					p.put(0,16,9,BRASS);
					p.put(0,16,10,Blocks.SMOOTH_QUARTZ_SLAB);
				} else {
					var face=i>0 ? Direction.WEST : Direction.EAST;
					p.stair(i,16-w,9,Blocks.DARK_OAK_STAIRS,face);
					p.stair(i,16-w,10,Blocks.SMOOTH_QUARTZ_STAIRS,face);
				}
			}
		}
		p.put(0,11,8,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(9,12,9,BRASS);
		p.put(9,11,9,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(9,10,9,Blocks.IRON_CHAIN);
		p.hanging(9,9,9);
		p.put(9,13,9,WOOD);
		p.put(9,14,9,Blocks.DARK_OAK_FENCE);
		p.put(9,15,9,Blocks.LANTERN);
		p.put(10,12,10,TILE);
	}
}
