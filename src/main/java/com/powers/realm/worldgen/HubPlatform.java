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
		FerryStand.paint(c);
		if (!c.near(-8,-8,8,8)) return;
		landing(c);
		canopy(c);
	}

	private static void compass(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)),b=Math.min(Math.abs(x),Math.abs(z));
			if (a<=7) continue;
			double r=Math.hypot(x,z);
			if (r>=38) continue; // The stone reveals of the gates begin here.
			int sector=(int)Math.round(Math.atan2(x,-z)*4/Math.PI);
			int hue=HearthVillage.hue(sector);
			double edge=(sector&1)==0?b:(a-b)*.7071;
			if (a>=12 && a<=19 && b>=5 && b<=10 && flowerbed(c,x,z,a,b,hue)) continue;
			double ring=Math.abs(r-22);
			double leaf=Math.abs(r-14)+edge*1.6;
			Block ink=null;
			if (ring<1.5) ink=ring<.54?Blocks.POLISHED_TUFF:Blocks.STONE_BRICKS;
			if (ring<.64 && edge>5) ink=BRASS;
			if (edge<1.3 && r<24) ink=edge<.5?DYE[hue]:Blocks.POLISHED_ANDESITE;
			if (leaf<=4.4) ink=leaf>=3.55?Blocks.POLISHED_TUFF:leaf>2.7?BRASS:DYE[hue];
			if (r>=24 && r<28 && Math.abs(28-r-edge)<.57) ink=edge>=2.4?BRASS:DYE[hue];
			if (ink!=null) c.put(x,0,z,ink);
			else if (r<14 || edge<4.6) c.put(x,0,z,r<19?Blocks.STONE_BRICKS:paver(x,z,r,edge));
		}
		if (c.near(-17,-18,15,15)) for (var repair:REPAIRS) repair.lay(c);
		for (var k:ColourKingdom.ALL) c.put(k.markerX(),0,k.markerZ(),BRASS);
	}

	// Older cobbled patches show through the flagstones, with cracked joints around
	// the breaks. Damp crosses the repairs from the grass. Keep both tracks level.
	private static Block paver(int x,int z,double r,double edge) {
		double wear=RealmLandscape.noise(x+29,z-53,2);
		boolean damp=RealmLandscape.noise(x+7,z-9,3)+edge*.145>.71;
		if (wear<-.83 && edge>2.1 && r>24) return damp?Blocks.MOSSY_COBBLESTONE_SLAB:Blocks.COBBLESTONE_SLAB;
		if (damp) return wear<-.21?Blocks.MOSSY_COBBLESTONE:Blocks.MOSSY_STONE_BRICKS;
		return wear<-.21?Blocks.COBBLESTONE:wear<-.13?Blocks.CRACKED_STONE_BRICKS:Blocks.STONE_BRICKS;
	}

	// Three timber repairs bridge old drains. The boards sit half a step below the
	// oak sleepers. Leave a full course of paving between each dip and the landing.
	private static final Repair[] REPAIRS={
			new Repair(-7,-12,"m  cc","M---s","cooos#","mos--","  cm"),
			new Repair(9,2,   "cc","|s#m","|o|Mm","so|","m|c"," m"),
			new Repair(2,9,   "   mmc"," #o--m","c|oosM"," |c","  m"),
			// Water collects beneath the western planters and follows the edge of the lane.
			new Repair(-14,-7,"  mMm","   mc","   c","  ##cc","    uc"),
			new Repair(-17,2, " m","mMmc"," Mccc"),
			new Repair(11,-6, "M","m","ccc"," cm"),
			new Repair(-6,9,  "  c","cu","mM","  m","   m"),
			// Broken courses under the noses of the beds. The low stones are set
			// back from both the raised oak and the coloured procession lines.
			new Repair(-3,-18,"cm","uc"," k"),
			new Repair(3,-15, " m","mM","cm","cc","u","cc"," k"),
			new Repair(13,-12," k","cMm","cc"," k"),
			new Repair(-15,8, "  mk"," mm","Mcc"," c"),
			new Repair(10,13, " c","mcc","Mm")
	};

	private record Repair(int x,int z,String... rows) {
		void lay(KingdomCanvas c) {
			for (int j=0;j<rows.length;j++) {
				int v=z+j;
				if (v<c.minZ || v>=c.minZ+16) continue;
				for (int i=0;i<rows[j].length();i++) {
					char tile=rows[j].charAt(i);
					int u=x+i;
					if (tile==' ' || u<c.minX || u>=c.minX+16) continue;
					if (tile=='-' || tile=='|') {
						c.state(u,0,v,Blocks.DARK_OAK_LOG.defaultBlockState().setValue(
								BlockStateProperties.AXIS,tile=='-'?Direction.Axis.X:Direction.Axis.Z));
						continue;
					}
					if (tile=='#') c.put(u,-1,v,Blocks.POLISHED_BLACKSTONE);
					c.put(u,0,v,switch (tile) {
						case 'm' -> Blocks.MOSSY_STONE_BRICKS;
						case 'M' -> Blocks.MOSSY_COBBLESTONE;
						case 'c' -> Blocks.COBBLESTONE;
						case 'k' -> Blocks.CRACKED_STONE_BRICKS;
						case 'u' -> Blocks.COBBLESTONE_SLAB;
						case 'o' -> Blocks.OAK_SLAB;
						case 's' -> Blocks.SPRUCE_SLAB;
						case '#' -> Blocks.COPPER_GRATE.waxed().exposed();
						default -> throw new IllegalArgumentException("Unknown paving mark "+tile);
					});
				}
			}
		}
	}

	// The raised oak follows the turf out to the copper ring. Its inner nose lies
	// flush so the old sunken boards never lead straight into a block-high step.
	private static final String[] BEDS={"OO    ","O.O   ","O..O  ","O...O ","O...O ","O....O","O..OO ","OOO   "};

	private static boolean flowerbed(KingdomCanvas c,int x,int z,int a,int b,int hue) {
		char cell=BEDS[a-12].charAt(b-5);
		if (cell==' ') return false;
		if (cell=='O') {
			if (a==12 || a==19) c.state(x,0,z,Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(
					BlockStateProperties.AXIS,Math.abs(x)==a?Direction.Axis.Z:Direction.Axis.X));
			else c.put(x,0,z,Blocks.OAK_PLANKS);
			c.put(x,1,z,a==12?Blocks.AIR:Blocks.OAK_SLAB);
			c.put(x,2,z,Blocks.AIR);
		} else {
			int seed=RealmLandscape.hash(x,z);
			c.put(x,0,z,seed%3==1?Blocks.MOSS_BLOCK:Blocks.GRASS_BLOCK);
			if (a==14 && b==6 || seed%7==2) {
				c.put(x,1,z,Blocks.TALL_GRASS);
				c.state(x,2,z,Blocks.TALL_GRASS.defaultBlockState().setValue(
						BlockStateProperties.DOUBLE_BLOCK_HALF,DoubleBlockHalf.UPPER));
			} else {
				c.put(x,1,z,seed%3==0?Blocks.SHORT_GRASS:seed%5==0?Blocks.OXEYE_DAISY:FLOWERS[hue]);
				c.put(x,2,z,Blocks.AIR);
			}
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
