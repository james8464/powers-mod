package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.StairsShape;

/** The ferry landing. Seven copper receipts can be read. The eighth spoke points home. */
final class HubPlatform {
	private static final Block BEAM=Blocks.STRIPPED_SPRUCE_WOOD;
	private static final Block BRASS=Blocks.CUT_COPPER.waxed().exposed();
	private static final Block[] DYE={Blocks.DYED_TERRACOTTA.red(),Blocks.DYED_TERRACOTTA.orange(),
			Blocks.DYED_TERRACOTTA.yellow(),Blocks.DYED_TERRACOTTA.lime(),Blocks.DYED_TERRACOTTA.lightBlue(),
			Blocks.DYED_TERRACOTTA.blue(),Blocks.DYED_TERRACOTTA.purple(),Blocks.CALCITE};
	private static final Block[] GLASS={Blocks.STAINED_GLASS.red(),Blocks.STAINED_GLASS.orange(),
			Blocks.STAINED_GLASS.yellow(),Blocks.STAINED_GLASS.lime(),Blocks.STAINED_GLASS.lightBlue(),
			Blocks.STAINED_GLASS.blue(),Blocks.STAINED_GLASS.magenta(),Blocks.GLASS};
	private static final Block[] FLOWERS={Blocks.POPPY,Blocks.ORANGE_TULIP,Blocks.DANDELION,Blocks.LILY_OF_THE_VALLEY,
			Blocks.BLUE_ORCHID,Blocks.CORNFLOWER,Blocks.ALLIUM,Blocks.OXEYE_DAISY};
	private static final int[] SIDES={-1,1};
	private HubPlatform() {}

	static void paint(KingdomCanvas c) {
		compass(c);
		if (!c.near(-8,-8,8,8)) return;
		landing(c);
		canopy(c);
	}

	private static void compass(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
			if (a<=7) continue;
			double r=Math.hypot(x,z);
			if (r>29) continue;
			int sector=(int)Math.round(Math.atan2(x,-z)*4/Math.PI);
			int hue=HearthVillage.hue(sector);
			double edge=(sector&1)==0?b:(a-b)*.7071;
			if (a>=12 && a<=18 && b>=5 && b<=9 && flowerbed(c,x,z,a,b,hue)) continue;
			double ring=Math.abs(r-22);
			double leaf=Math.abs(r-14)+edge*1.6;
			Block ink=null;
			if (ring<1.5) ink=ring<.54?Blocks.POLISHED_TUFF:Blocks.STONE_BRICKS;
			if (ring<.64 && edge>5) ink=BRASS;
			if (edge<1.3 && r<24) ink=edge<.5?DYE[hue]:Blocks.POLISHED_ANDESITE;
			if (leaf<=4.4) ink=leaf>=3.55?Blocks.POLISHED_TUFF:leaf>2.7?BRASS:DYE[hue];
			if (r>=24 && r<28 && Math.abs(28-r-edge)<.57) ink=edge>=2.4?BRASS:DYE[hue];
			if (ink!=null) c.put(x,0,z,ink);
			else if (r<15) {
				double wear=RealmLandscape.noise(x-13,z+2,4)+.23*RealmLandscape.noise(z,x,2);
				c.put(x,0,z,wear<-.44?Blocks.MOSSY_COBBLESTONE:wear<-.15?Blocks.COBBLESTONE:
						wear<.16?Blocks.ANDESITE:wear<.45?Blocks.STONE:Blocks.STONE_BRICKS);
			}
		}
		// Worn flags sit half a block low. Keep the spoke centres and the immediate step-off level.
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			if ((n&1)==0) {
				p.put(3,0,10,Blocks.COBBLESTONE_SLAB);
				p.put(4,0,10,Blocks.MOSSY_COBBLESTONE_SLAB);
				p.put(-7,0,10,Blocks.STONE_SLAB);
				if (n==0) p.put(-7,0,11,Blocks.ANDESITE_SLAB);
			} else {
				p.put(-4,0,13,Blocks.STONE_BRICK_SLAB);
				p.put(4,0,9,Blocks.MOSSY_COBBLESTONE_SLAB);
				if (n==3) p.put(-4,0,14,Blocks.STONE_SLAB);
			}
		}
		for (var k:ColourKingdom.ALL) c.put(k.markerX(),0,k.markerZ(),BRASS);
	}

	// Flowering turf inside flush oak edging, in the wedge between a straight and diagonal street.
	private static final String[] BEDS={"OO   ","O.O  ","O..O ","O...O","O...O"," O..O","  OOO"};

	private static boolean flowerbed(KingdomCanvas c,int x,int z,int a,int b,int hue) {
		char cell=BEDS[a-12].charAt(b-5);
		if (cell==' ') return false;
		if (cell=='O') {
			c.put(x,0,z,a==12 || a==18?Blocks.STRIPPED_OAK_LOG:Blocks.OAK_PLANKS);
			c.put(x,1,z,Blocks.AIR);
		} else {
			int seed=RealmLandscape.hash(x,z);
			c.put(x,0,z,seed%3==1?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (a==14 && b==6 || seed%7==2) {
				c.put(x,1,z,Blocks.TALL_GRASS);
				c.state(x,2,z,Blocks.TALL_GRASS.defaultBlockState().setValue(
						BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			} else c.put(x,1,z,seed%3==0?Blocks.SHORT_GRASS:seed%5==0?Blocks.OXEYE_DAISY:FLOWERS[hue]);
		}
		return true;
	}

	private static void landing(KingdomCanvas c) {
		// The oak sill meets the court in one half step. Only the nine arrival stones rise to Y67.
		for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
			int ax=Math.abs(x),az=Math.abs(z),a=Math.max(ax,az),b=Math.min(ax,az);
			Block tile=a==7 ? Blocks.OAK_SLAB : a==6 ? Blocks.OAK_PLANKS : Blocks.SMOOTH_QUARTZ;
			if (a==5 && (b==0 || a==b)) {
				tile=GLASS[HearthVillage.hue((int)Math.round(Math.atan2(x,-z)*4/Math.PI))];
				c.put(x,0,z,Blocks.OCHRE_FROGLIGHT);
			}
			c.put(x,1,z,tile);
			if (a>3) continue;
			if (a<=2) c.put(x,2,z,Blocks.POLISHED_DEEPSLATE);
			if (a<=1) {
				c.put(x,3,z,a==0?Blocks.LODESTONE:b==0?Blocks.POLISHED_BLACKSTONE:Blocks.POLISHED_DEEPSLATE);
				continue;
			}
			Direction up=ax>az?(x>0?Direction.WEST:Direction.EAST):(z>0?Direction.NORTH:Direction.SOUTH);
			var tread=(a==2?Blocks.POLISHED_BLACKSTONE_STAIRS:Blocks.POLISHED_DEEPSLATE_STAIRS)
					.defaultBlockState().setValue(StairBlock.FACING,up);
			if (a==b) tread=tread.setValue(StairBlock.SHAPE,x*z>0?StairsShape.OUTER_LEFT:StairsShape.OUTER_RIGHT);
			c.state(x,5-a,z,tread);
		}
	}

	private static void canopy(KingdomCanvas c) {
		// The lower ring takes the roof load. Cantilever the last course over the oak step.
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			p.box(-6,8,6,6,8,6,BEAM);
			for (int sign:SIDES) {
				int x=4*sign;
				p.put(x,2,6,Blocks.CHISELED_STONE_BRICKS);
				p.box(x,3,6,x,7,6,Blocks.COBBLESTONE_WALL);
				p.put(x,3,6,Blocks.MOSSY_COBBLESTONE_WALL);
				if ((n==0 || n==3)==(sign>0)) p.put(x,5,6,Blocks.MOSSY_COBBLESTONE_WALL);
				p.corbel(3*sign,7,6,Blocks.SPRUCE_STAIRS,sign>0?Direction.EAST:Direction.WEST);
				p.corbel(5*sign,7,6,Blocks.SPRUCE_STAIRS,sign>0?Direction.WEST:Direction.EAST);
				p.corbel(x,7,7,Blocks.OAK_STAIRS,Direction.NORTH);
			}
		}
		for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
			if (a>7 && b>6 || a<3) continue;
			// The oculus opens a further two rows north so all nine arrivals can see the dial.
			if (z>=-4 && z<=-3 && Math.abs(x)<=3) continue;
			int y=8+(8-a)/2;
			if (a==4) c.put(x,9,z,BEAM);
			if ((a&1)==0) c.put(x,y,z,Blocks.SPRUCE_SLAB);
			else c.put(x,y,z,b==a || a==3 || a==7 && b==4 ? BEAM : Blocks.SPRUCE_PLANKS);
		}
		var ring=new KingdomLot(c,0,0,0);
		for (int x:SIDES) for (int z:SIDES) {
			int post=3*x, end=2*z;
			c.put(post,10,end,BRASS);
			c.put(post,9,end,Blocks.IRON_CHAIN);
			ring.hanging(post,8,end);
		}
	}
}
