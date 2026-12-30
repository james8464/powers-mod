package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
	private static final int[] SIDES={-1,1};
	private HubPlatform() {}

	static void paint(KingdomCanvas c) {
		compass(c);
		FerryStand.paint(c);
		if (!c.near(-9,-9,9,9)) return;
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
			if (HubVerge.paint(c,x,z,a,b,r,hue)) continue;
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
		for (var repair:REPAIRS) repair.lay(c);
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
			new Repair(10,13, " c","mcc","Mm"),

			// Sunspire. The ends of two gold borders turn in towards the arch.
			// The bed of the older street shows through behind the southern one.
			new Repair(29,-3,"mMPkyyya","   aFayF","     c F"),
			new Repair(28,1, "  ck   a"," cagc ayF","agGmkyyya"),
			// Red and Heartway. Broken flagstones along the stand and a broad
			// fan of washed gravel under the bank opposite the prism bench.
			new Repair(-3,-36," Pa","Ggcak","kgc"," c"),
			new Repair(1,-32," am"," cP","cgG"," a"),
			new Repair(-3,32," k","kg"," agc","  k"),
			new Repair(1,29, "  P"," Mg","cgg"," aG"," cm"),
			// A cart rut skirts the fallen oak. Short runs of new ashlar
			// continue across the old cobbles on the opposite side.
			new Repair(-33,1, "     k","  kgga","mPcgc"),
			new Repair(-36,-3," a","FFac"," FF"),
			// Each oblique road has its own patches. Leave the brass chevrons
			// intact and keep the missing flagstones outside both tracks.
			new Repair(22,-24,"aF","cga"," gc"),
			new Repair(22,-21,"  cm"," cgG","mPm"),
			new Repair(19,21,"  k"," cgg","mGa","P"),
			new Repair(25,20,"mP"," ac"," gc","  g"),
			new Repair(-26,18,"   a","  ag","  gc"," ag","mM"),
			new Repair(-25,24,"  Fa","  gga","   am"),
			new Repair(-24,-27,"  m"," cG"," agk","gac"),
			new Repair(-26,-21," Pmc"," mcg","  M")
	};

	private record Repair(int x,int z,String... rows) {
		void lay(KingdomCanvas c) {
			if (x>=c.minX+16 || z>=c.minZ+16 || z+rows.length<=c.minZ) return;
			for (int j=0;j<rows.length;j++) {
				int v=z+j;
				if (v<c.minZ || v>=c.minZ+16) continue;
				int end=Math.min(rows[j].length(),c.minX+16-x);
				for (int i=Math.max(0,c.minX-x);i<end;i++) {
					char tile=rows[j].charAt(i);
					int u=x+i;
					if (tile==' ') continue;
					if (tile=='-' || tile=='|') {
						c.state(u,0,v,Blocks.DARK_OAK_LOG.defaultBlockState().setValue(
								BlockStateProperties.AXIS,tile=='-'?Direction.Axis.X:Direction.Axis.Z));
						continue;
					}
					if (tile=='#') c.put(u,-1,v,Blocks.POLISHED_BLACKSTONE);
					if (tile=='g') c.put(u,-1,v,Blocks.ANDESITE);
					c.put(u,0,v,switch (tile) {
						case 'm' -> Blocks.MOSSY_STONE_BRICKS;
						case 'M' -> Blocks.MOSSY_COBBLESTONE;
						case 'c' -> Blocks.COBBLESTONE;
						case 'k' -> Blocks.CRACKED_STONE_BRICKS;
						case 'a' -> Blocks.ANDESITE;
						case 'F' -> Blocks.POLISHED_ANDESITE;
						case 'g' -> Blocks.GRAVEL;
						case 'G' -> Blocks.STONE_BRICK_SLAB;
						case 'P' -> Blocks.PALE_MOSS_BLOCK;
						case 'y' -> Blocks.WOOL.yellow();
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
			if (a<=2) c.put(x,2,z,Blocks.STONE_BRICKS);
			if (a<=1) {
				c.put(x,3,z,a==0?Blocks.LODESTONE:b==0?Blocks.POLISHED_ANDESITE:Blocks.CHISELED_STONE_BRICKS);
				continue;
			}
			Direction up=ax>az?(x>0?Direction.WEST:Direction.EAST):(z>0?Direction.NORTH:Direction.SOUTH);
			var tread=(a==2?Blocks.POLISHED_ANDESITE_STAIRS:Blocks.STONE_BRICK_STAIRS)
					.defaultBlockState().setValue(StairBlock.FACING,up);
			if (a==b) tread=tread.setValue(StairBlock.SHAPE,x*z>0?StairsShape.OUTER_LEFT:StairsShape.OUTER_RIGHT);
			c.state(x,5-a,z,tread);
		}
	}

	// The old oak rafters show through below the new dark fascia. Copper shoes
	// take the rain at each hip. One scarf on the east face still has a fresh plate.
	private static void eaves(KingdomLot p,int side) {
		var iron=Blocks.DARK_OAK_WOOD;
		for (int u=-6;u<=6;u++) {
			int a=Math.abs(u);
			p.put(u,8,8,a==6 ? Blocks.CUT_COPPER_SLAB.waxed().exposed() : Blocks.DARK_OAK_SLAB);
			p.put(u,8,7,a==4 ? iron : a==6 ? BRASS : Blocks.STRIPPED_OAK_WOOD);
			if (a==4 || a==0) {
				p.box(u,8,5,u,8,6,iron);
				p.put(u,8,8,side==3 && u==4 ? BRASS : iron);
				p.shutter(u,8,9,Blocks.SPRUCE_TRAPDOOR);
				if (a==4) p.corbel(u,7,5,Blocks.DARK_OAK_STAIRS,Direction.SOUTH);
			} else if (a==3 || a==5) p.corbel(u,7,7,Blocks.DARK_OAK_STAIRS,(u>0)==(a==3) ? Direction.EAST : Direction.WEST);
			else if (a==1) p.corbel(u,7,6,Blocks.OAK_STAIRS,u>0 ? Direction.WEST : Direction.EAST);
			if (a<=2) {
				p.put(u,9,6,a==2 ? Blocks.DARK_OAK_SLAB : Blocks.OAK_SLAB);
				p.put(u,9,5,a==2 ? iron : Blocks.OAK_PLANKS);
			}
		}
		p.corbel(0,7,7,Blocks.SPRUCE_STAIRS,Direction.NORTH);
		p.put(0,8,7,Blocks.CHISELED_COPPER.waxed().exposed());
		p.put(7,8,7,iron);
		p.put(7,9,7,Blocks.CUT_COPPER_SLAB.waxed().weathered());
		p.put(6,9,6,Blocks.CUT_COPPER_SLAB.waxed().exposed());
		p.put(5,9,5,BRASS);
		p.put(4,10,4,Blocks.DARK_OAK_SLAB);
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
		for (int n=0;n<4;n++) eaves(new KingdomLot(c,0,0,n),n);
		var ring=new KingdomLot(c,0,0,0);
		for (int x:SIDES) for (int z:SIDES) {
			int post=3*x, end=2*z;
			c.put(post,10,end,BRASS);
			c.put(post,9,end,Blocks.IRON_CHAIN);
			ring.hanging(post,8,end);
		}
	}
}
