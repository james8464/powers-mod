package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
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
		for (int n=0; n<4; n++) {
			var p=new KingdomLot(c,0,0,n);
			if (!p.near(-11,9,11,12)) continue;
			for (int s : new int[]{-1,1}) {
				for (int a=5;a<=9;a++) {
					int x=s*a;
					p.put(x,0,11,Blocks.MOSS_BLOCK);
					p.put(x,1,11,a==6 ? Blocks.DANDELION : a==8 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES);
					p.put(x,2,10,Blocks.OAK_LEAVES);
				}
				p.put(10*s,2,10,Blocks.STONE_BRICKS);
				p.put(10*s,3,10,Blocks.LANTERN);
			}
		}
		if (c.near(-11,-11,11,11)) {
			for (int x=-10;x<=10;x++) for (int z=-10;z<=10;z++) {
				int r=Math.max(Math.abs(x),Math.abs(z));
				int h=Math.min(3,11-r);
				c.box(x,1,z,x,h,z,r<=7 ? Blocks.STONE_BRICKS : Blocks.COBBLESTONE);
				if (r<=8 || Math.min(Math.abs(x),Math.abs(z))>3) continue;
				var face = Math.abs(x)>Math.abs(z) ? x>0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST
						: z>0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH;
				c.stair(x,h,z,Blocks.STONE_BRICK_STAIRS,face);
			}
			well(new KingdomCanvas(2,c.minX,c.minZ,(x,y,z,state) -> c.state(x,y+3,z,state)));
		}
		for (var k : ColourKingdom.ALL) landing(c,k.gateX(),k.gateZ(),BAND[k.ordinal()]);
		landing(c,0,52,BAND[7]);
		c.put(0,0,16,LODESTONE);
	}

	private static void landing(KingdomCanvas c,int x,int z,Block colour) {
		if (!c.near(x-5,z-5,x+5,z+5)) return;
		for (int i=-5;i<=5;i++) for (int j=-5;j<=5;j++) {
			int r=i*i+j*j;
			if (r<=25) c.put(x+i,0,z+j,r==0 ? LODESTONE : r<=2 ? SEA_LANTERN : r>=17 ? colour : Blocks.SMOOTH_STONE);
		}
	}

	// Polar distance gives a rounded enclosure with the same headroom on diagonal and axial routes.
	private static void gallery(KingdomCanvas c) {
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			double radius = Math.hypot(x,z);
			if (radius<44 || radius>58) continue;
			double spoke = Math.atan2(x,-z)*4/Math.PI;
			int gate=(int)Math.round(spoke);
			int hue=HearthVillage.hue(gate);
			int u=(int)Math.round(Math.abs(spoke-gate)*41.6);
			int depth=(int)Math.floor(radius-49);
			int seed=RealmLandscape.hash(x,z);
			int jamb=Math.abs(u-12);
			int arch=22-Math.max(0,u-2)/2-Math.max(0,u-5);
			boolean doorway=u<9;
			int spring = doorway ? arch : u>=17 ? 14-(21-u)*(21-u)/3 : 1;
			int face = jamb<=1 ? -3 : jamb<=2 ? -2 : u==9 || u==16 ? -1 : 0;
			int parapet = jamb<=2 ? 34 : u<=9 ? 31 : 28;
			if (depth<face) {
				if (!doorway && u<17 && depth>=face-2 && seed%3!=0) {
					c.put(x,0,z,Blocks.MOSS_BLOCK);
					c.box(x,1,z,x,1+seed%3,z,seed%7==1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
				}
				continue;
			}
			if (depth>7) continue;
			if (doorway && depth>=6) {
				c.box(x,1,z,x,arch,z,depth==6 ? LENS[hue] : BAND[hue]);
				if (depth==6) c.put(x,0,z,SEA_LANTERN);
				if (u==8) c.box(x,1,z,x,arch,z,SEA_LANTERN);
				if (depth==7) c.box(x,arch-1,z,x,arch,z,SEA_LANTERN);
			}
			for (int y=spring;y<=parapet;y++) {
				Block stone = stone(seed,y);
				if (depth==face || depth==7) {
					int crest=Math.abs(y-26)+u;
					if (y==spring || y==spring+2 || y==parapet-2 || y==4) stone=Blocks.POLISHED_ANDESITE;
					if (u<=3 && crest<=3) stone=crest==3 ? Blocks.CHISELED_STONE_BRICKS : crest==0 ? SEA_LANTERN : BAND[hue];
					if (jamb<=2 && (jamb+Math.abs(y-10)<=2 || jamb+Math.abs(y-22)<=2))
						stone=jamb==0 && y%12==10 ? SEA_LANTERN : BAND[hue];
					if (jamb==0 && y>=13 && y<=19) stone=Blocks.CHISELED_STONE_BRICKS;
				}
				if (y==parapet && jamb!=0 && u%4<2 && (depth==face || depth>=6)) continue;
				c.put(x,y,z,stone);
			}
			if (depth==face && u>=9 && u<17 && (jamb==2 || seed%5==0)) {
				for (int y=parapet-4-seed%10;y<parapet-3;y++) {
					if (y<spring) continue;
					c.put(x,y,z,y%5==0 ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES);
				}
			}
			if (jamb==0 && depth==face) c.put(x,parapet+1,z,Blocks.LANTERN);
		}
	}

	private static Block stone(int seed,int y) {
		return switch ((seed/4+7*y)%23) {
			case 0 -> Blocks.CRACKED_STONE_BRICKS;
			case 2,8,10 -> Blocks.COBBLESTONE;
			case 4,5 -> y<11 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS;
			case 12,13,14,15 -> Blocks.ANDESITE;
			default -> Blocks.STONE_BRICKS;
		};
	}

	/** The communal well is open on four sides. The seven panes of the lantern are backlit at night. */
	private static void well(KingdomCanvas c) {
		for (int x=-6;x<=6;x++) for (int z=-6;z<=6;z++) {
			int r=x*x+z*z;
			if (r>35) continue;
			c.put(x,0,z,r<8?PRISMARINE_BRICKS:Blocks.MOSSY_STONE_BRICKS);
			if (r<=9) {
				c.put(x,-1,z,r==0?SEA_LANTERN:PRISMARINE_BRICKS);
				c.put(x,0,z,Blocks.WATER);
			} else if (r<18) {
				c.put(x,1,z,Math.min(Math.abs(x),Math.abs(z))<=1 ? Blocks.STONE_BRICK_SLAB : Blocks.STONE_BRICKS);
			}
		}
		for (int n=0;n<4;n++) {
			var p=new KingdomLot(c,0,0,n);
			p.box(4,1,4,4,7,4,Blocks.DARK_OAK_LOG);
			p.box(4,1,4,4,2,4,Blocks.CHISELED_STONE_BRICKS);
			p.box(-5,7,4,5,7,4,Blocks.STRIPPED_SPRUCE_WOOD);
			p.box(4,6,5,4,7,5,Blocks.DARK_OAK_WOOD);
			p.box(4,5,4,4,5,4,Blocks.SHROOMLIGHT);
			p.stair(-3,6,4,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.WEST);
			p.stair(3,6,4,Blocks.SPRUCE_STAIRS,net.minecraft.core.Direction.EAST);
			for (int u=-3;u<=3;u++) {
				p.put(u,7,4,SEA_LANTERN);
				p.put(u,7,5,LENS[u+3]);
				p.put(u,6,5,Blocks.POLISHED_ANDESITE);
			}
			p.box(4,1,5,4,1,5,Blocks.BARREL);
			p.put(4,2,5,Blocks.LANTERN);
			p.put(-4,1,5,Blocks.WATER_CAULDRON);
			p.box(3,1,9,5,1,9,Blocks.DARK_OAK_SLAB);
			p.put(6,1,9,Blocks.COBBLESTONE);
			p.put(6,2,9,Blocks.LANTERN);
			for (int reach=6;reach>=1;reach--) {
				int y=14-reach;
				for (int i=-reach;i<=reach;i++) {
					if (Math.abs(i)==reach) p.put(i,y,reach,Blocks.DARK_OAK_WOOD);
					else p.stair(i,y,reach,reach==6?Blocks.DARK_OAK_STAIRS:Blocks.SPRUCE_STAIRS,
							net.minecraft.core.Direction.NORTH);
				}
			}
		}
		c.box(-4,6,0,4,6,0,Blocks.DARK_OAK_WOOD);
		c.box(0,4,0,0,5,0,Blocks.IRON_CHAIN);
		c.put(0,3,0,Blocks.CAULDRON);
		c.box(0,13,0,0,15,0,Blocks.DARK_OAK_LOG);
		c.put(0,16,0,Blocks.LANTERN);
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
		// Recess the crest above the walking plane. Even the diagonal gates have a full open doorway.
		for (int u=-4;u<=4;u++) {
			int i=x+u*dz, j=z-u*dx;
			for (int y=5;y<14;y++) {
				int d=Math.abs(u)+Math.abs(y-9);
				if (d==3 || d==2 || d==0) {
					Block b=d==0 ? SEA_LANTERN : d==3 ? colour : lens;
					c.put(i,y,j,b);
					if (dx*dz!=0) c.put(i+dx,y,j,b);
				}
			}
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
