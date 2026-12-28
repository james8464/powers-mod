package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import com.powers.KingdomPortalBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.END_ROD;
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.GOLD_BLOCK;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The ferries meet around the covered well. The eighth gate leads back to Heartway. */
final class PrismCourt {
	private static final Block[] BAND = {CONCRETE.red(), CONCRETE.orange(), CONCRETE.yellow(),
			CONCRETE.lime(), CONCRETE.lightBlue(), CONCRETE.blue(), CONCRETE.purple(), QUARTZ_BRICKS};
	private static final Block[] LENS = {STAINED_GLASS.red(), STAINED_GLASS.orange(), STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(), STAINED_GLASS.lightBlue(), STAINED_GLASS.blue(), STAINED_GLASS.purple(), GLASS};

	private PrismCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-80,-80,80,80)) return;
		HearthVillage.paint(c, BAND);
		gallery(c);
		if (c.near(-10,-10,10,10)) well(c);
		for (var k : ColourKingdom.ALL) landing(c,k.gateX(),k.gateZ(),BAND[k.ordinal()]);
		landing(c,0,52,BAND[7]);
		c.put(0,0,16,LODESTONE);
	}

	private static void landing(KingdomCanvas c,int x,int z,Block colour) {
		if (!c.near(x-5,z-5,x+5,z+5)) return;
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int r=i*i+j*j;
			if (r>25) continue;
			int a=Math.max(Math.abs(i),Math.abs(j)), b=Math.min(Math.abs(i),Math.abs(j));
			Block inlay=r==0 ? LODESTONE : r<=2 ? SEA_LANTERN : a==b ? Blocks.CHISELED_STONE_BRICKS
					: b==0 ? METAL : r>=20 ? SHADE : r>=13 ? colour : Blocks.SMOOTH_STONE;
			c.put(x+i,0,z+j,inlay);
		}
	}

	private static final Block SHADE=Blocks.DEEPSLATE_BRICKS;
	private static final Block METAL=Blocks.CUT_COPPER.waxed().exposed();

	// Each section is sampled in polar coordinates. The thin inner band, deep reveal and
	// backlit lens follow the same curve even where an oblique doorway crosses four chunks.
	private static void gallery(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double r=Math.hypot(x,z);
			if (r<38 || r>=58) continue;
			double spoke=Math.atan2(x,-z)*4/Math.PI;
			int gate=(int)Math.round(spoke);
			int hue=HearthVillage.hue(gate);
			int offset=(int)Math.round((spoke-gate)*41.6);
			int u=Math.abs(offset), d=(int)Math.floor(r)-49;
			int spring=vault(u);
			if (u<=8 && (d==5 || d==6)) {
				// Leave two slices for the portal plane where the oblique arches cross chunks.
				portal(c,x,z,hue,Math.abs(x)>Math.abs(z)?Direction.Axis.Z:Direction.Axis.X,spring-2,u==8);
			}
			PrismRelief.carve(c,x,z,offset,d,spring,hue,BAND[hue],LENS[hue]);
		}
	}

	private static int vault(int u) {
		return 24-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
	}

	private static final Block PORTAL=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","kingdom_portal")).orElse(Blocks.NETHER_PORTAL);

	private static void portal(KingdomCanvas c,int x,int z,int hue,Direction.Axis axis,int top,boolean edge) {
		var state=PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS,axis);
		if (PORTAL instanceof KingdomPortalBlock) state=state.setValue(KingdomPortalBlock.HUE,hue);
		c.put(x,0,z,Blocks.OBSIDIAN);
		for (int y=1;y<=top;y++) {
			if (edge || y==top) c.put(x,y,z,Blocks.OBSIDIAN);
			else c.state(x,y,z,state);
		}
	}

	// A low water house. A working draw chain hangs from the spindle inside the timber truss.
	private static void well(KingdomCanvas c) {
		for(int x=-9;x<=9;x++) for(int z=-9;z<=9;z++) {
			int a=Math.max(Math.abs(x),Math.abs(z)), b=Math.min(Math.abs(x),Math.abs(z));
			if (a+b>13) continue;
			if(a<=6 && a+b<=10) {
				c.box(x,1,z,x,2,z,Blocks.STONE_BRICKS);
				c.put(x,2,z,b==0 || b==a ? Blocks.COBBLESTONE : Blocks.ANDESITE);
				if(a<=2) {
					c.put(x,0,z,a==0 ? SEA_LANTERN : PRISMARINE_BRICKS);
					c.box(x,1,z,x,2,z,Blocks.WATER);
				} else if(a==3) {
					c.put(x,3,z,b==3 ? Blocks.CHISELED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
					if(b<3) c.put(x,4,z,Blocks.STONE_BRICK_SLAB);
				}
			} else if(b>2) {
				int seed=RealmLandscape.hash(x,z);
				c.put(x,0,z,Blocks.MOSS_BLOCK);
				c.put(x,1,z,a<8 ? Blocks.AZALEA_LEAVES : seed%3==0 ? Blocks.DANDELION : Blocks.SHORT_GRASS);
				if(a<8 && b>3) c.put(x,2,z,seed%4==0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
			}
		}
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			for (int i=-2;i<=2;i++) {
				p.stair(i,1,7,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				p.stair(i,2,6,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			}
			p.box(3,1,6,3,2,7,Blocks.MOSSY_STONE_BRICKS);
			p.put(3,3,6,Blocks.LANTERN);
			p.stair(-3,2,7,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.box(3,4,3,3,8,3,Blocks.STRIPPED_SPRUCE_LOG);
			p.box(3,3,4,3,4,4,Blocks.ANDESITE);
			p.box(4,3,3,4,4,3,Blocks.ANDESITE);
			p.stair(3,5,4,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
			p.stair(4,5,3,Blocks.STONE_BRICK_STAIRS,Direction.WEST);
			p.box(-4,9,3,4,9,3,Blocks.DARK_OAK_WOOD);
			p.corbel(2,8,3,Blocks.SPRUCE_STAIRS,Direction.EAST);
			p.corbel(-2,8,3,Blocks.SPRUCE_STAIRS,Direction.WEST);
			p.hanging(0,8,3);
			for (int i=-5;i<=5;i++) {
				p.put(i,9,5,Blocks.STONE_BRICK_SLAB);
				p.stair(i,10,5,Blocks.STONE_BRICK_STAIRS,Direction.NORTH);
				p.put(i,9,4,Blocks.STRIPPED_SPRUCE_WOOD);
				if(Math.abs(i)<=3) {
					p.put(i,10,4,SEA_LANTERN);
					p.put(i,10,5,LENS[i+3]);
				}
			}
			for (int r=4;r>=1;r--) for(int j=-r;j<=r;j++) {
				p.put(j,14-r,r,Blocks.SPRUCE_PLANKS);
				if(Math.abs(j)==r) p.put(j,15-r,r,Blocks.DARK_OAK_WOOD);
				else p.stair(j,15-r,r,Blocks.SPRUCE_STAIRS,Direction.NORTH);
			}
		}
		c.box(-3,8,0,3,8,0,Blocks.DARK_OAK_WOOD);
		c.box(0,5,0,0,7,0,Blocks.IRON_CHAIN);
		c.put(0,4,0,Blocks.CAULDRON);
		c.box(-1,15,-1,1,15,1,Blocks.DARK_OAK_WOOD);
		c.put(0,16,0,METAL);
		c.put(0,17,0,END_ROD);
	}

	static void gate(KingdomCanvas c,int x,int z,int dx,int dz,Block colour,Block lens) {
		if (!c.near(x-13,z-13,x+13,z+13)) return;
		// Seven clear blocks across the threshold. Keep this plane open for passage and sight.
		for (int u=-9;u<=9;u++) {
			int a=Math.abs(u), px=x+u*dz, pz=z-u*dx;
			int top=16-Math.max(0,a-1) - Math.max(0,a-4);
			for (int v=-2;v<=2;v++) {
				int i=px+v*dx, j=pz+v*dz;
				int base=a<5 ? top-3 : 1;
				for (int y=base;y<=top;y++) {
					Block block = Math.abs(v)==2 ? (a==6 || y==top ? colour : QUARTZ_BRICKS)
							: a==5 || y==base ? GOLD_BLOCK : POLISHED_BLACKSTONE;
					if (a>=7 && a<9 && y>3 && y<top-1) block = v==0 ? SEA_LANTERN : lens;
					if (a>7 && y>2 && Math.abs(v)>1) continue;
					c.put(i,y,j,block);
					if (dx*dz!=0) c.put(i+dx,y,j,block);
				}
			}
			if (a==6) {
				c.box(px-1,top,pz-1,px+1,top+4,pz+1,colour);
				c.put(px,top+5,pz,SEA_LANTERN);
				c.put(px,top+6,pz,END_ROD);
			}
		}
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int d=i*i+j*j;
			if (d<=25) c.put(x+i,0,z+j,d==0 ? LODESTONE : d>=16 ? colour : d<=4 ? SEA_LANTERN : QUARTZ_BRICKS);
		}
		for (int u=-5;u<=5;u++) {
			int a=Math.abs(u), top=13-Math.max(0,a-1)-Math.max(0,a-4);
			portal(c,x+u*dz+2*dx,z-u*dx+2*dz,c.index,dz!=0?Direction.Axis.X:Direction.Axis.Z,top,a==5);
		}
		for (int side : new int[]{-1,1}) {
			int i=x+side*7*dz-3*dx,j=z-side*7*dx-3*dz;
			c.box(i-1,1,j-1,i+1,2,j+1,POLISHED_BLACKSTONE);
			c.box(i,3,j,i,7,j,Blocks.QUARTZ_PILLAR);
			c.put(i,4,j,GOLD_BLOCK);
			c.put(i,8,j,SEA_LANTERN);
			c.put(i,9,j,colour);
			c.put(i,10,j,END_ROD);
			for (int u=2;u<5;u++) {
				int ax=x+side*u*dz-dx,az=z-side*u*dx-dz;
				c.box(ax,12-u,az,ax,14-u,az,lens);
			}
		}
		c.box(x-1,16,z-1,x+1,18,z+1,lens);
		c.put(x,17,z,SEA_LANTERN);
		c.put(x,19,z,GOLD_BLOCK);
	}
}
