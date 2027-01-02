package com.powers.realm.worldgen;

import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.FLOWERING_AZALEA_LEAVES;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.PACKED_ICE;
import static net.minecraft.world.level.block.Blocks.POLISHED_BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.RED_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.TUFF;

/** Stone profiles from the WorldEdit quarry. Local axes run along the face and into the cliff.
 * Each exposure has a different cut, tilt and bedding. Only the road passes use both shoulders. */
final class Coastlines {
	private Coastlines() {}

	private enum Stone {
		IRON(DEEPSLATE, TUFF, ANDESITE, GRANITE, DYED_TERRACOTTA.red(), GRANITE, COARSE_DIRT, MOSS_BLOCK),
		OCHRE(TUFF, GRANITE, TERRACOTTA, DYED_TERRACOTTA.orange(), RED_SANDSTONE, TERRACOTTA, SANDSTONE, GRASS_BLOCK),
		CHALK(TUFF, STONE, ANDESITE, DIORITE, CALCITE, CALCITE, SMOOTH_SANDSTONE, MOSS_BLOCK),
		SHALE(DEEPSLATE_TILES, DEEPSLATE, TUFF, STONE, ANDESITE, STONE, TUFF, MOSS_BLOCK),
		SNOW(BLACKSTONE, DEEPSLATE, BASALT, STONE, ANDESITE, DIORITE, PACKED_ICE, SNOW_BLOCK),
		ASH(BLACKSTONE, BLACKSTONE, SMOOTH_BASALT, POLISHED_BLACKSTONE, OBSIDIAN, DEEPSLATE_TILES, BASALT, BLACKSTONE);

		final Block[] beds;
		Stone(Block... beds) { this.beds=beds; }
	}

	// Sample the same stone face over a shorter vertical run beside a road.
	// Clipping the first eleven columns left a ruler-straight wall beside the moat.
	private static int bank(int x,int z,int full,boolean town) {
		if (!town) return full;
		int u=Math.min(Math.abs(x),Math.abs(z));
		if (u<12) return 0;
		if (u>=44) return full;
		double span=25+5*noise(x,z,21)+2*noise(x,z,7);
		double t=Math.clamp((u-11)/span,0,1);
		return (int)Math.round(full*t*t*(3-2*t));
	}

	// Site centre, half span, half depth, height, yaw, wind shear, exposed half and rock type.
	private record Outcrop(int x,int z,int w,int d,int h,int yaw,int lean,int cut,Stone stone) {
		void paint(KingdomCanvas c,boolean town) {
			int reach=w+d+Math.abs(lean);
			if (!c.near(x-reach,z-reach,x+reach,z+reach)) return;
			double angle=Math.toRadians(yaw), cs=Math.cos(angle), sn=Math.sin(angle);
			for(int a=c.minX;a<c.minX+16;a++) for(int b=c.minZ;b<c.minZ+16;b++) {
				double u=((a-x)*cs+(b-z)*sn)/w;
				double v=((b-z)*cs-(a-x)*sn)/d;
				if(Math.abs(u)>1.25 || Math.abs(v)>1.05) continue;
				int depth=(int)Math.round(24+24*v);
				if(depth<0 || depth>48) continue;
				double fissure=noise(a,b,8)*2.4+noise(a,b,4);
				int shelf=(int)Math.round(fissure*2);
				int rise=bank(a,b,h,town);
				if (rise==0) continue;
				int last=-1;
				for(int dy=rise;dy>=0;dy--) {
					double f=(double)dy/rise;
					double across=u-lean*f/w;
					if(cut!=0) across= cut*(.50+.54*across);
					int col=(int)Math.round(40+across*40+fissure);
					int row=(int)Math.round(f*80);
					if(col<0 || col>80 || !StoneAtlas.rock(col,row,depth)) {
						last=-1;
						continue;
					}
					int y=dy-9+shelf;
					int bed=StoneAtlas.tone(a,(int)(f*82)+shelf,b);
					boolean ledge=last<0 && dy>10 && (stone==Stone.SNOW || stone==Stone.ASH || fissure>-.44);
					c.put(a,y,b,stone.beds[ledge?7:Math.min(6,bed)]);
					if (ledge && stone!=Stone.SNOW && stone!=Stone.ASH && fissure>.95 && dy<rise*.85) {
						c.put(a,y+1,b,dy%4==0?FLOWERING_AZALEA_LEAVES:AZALEA_LEAVES);
					}
					last=dy;
				}
			}
		}
	}

	private static final Outcrop[][] CITIES = {
		{new Outcrop(-89,313,68,32,135,-26,-4,1,Stone.IRON),
		 new Outcrop(-145,298,46,43,90,14,6,-1,Stone.SHALE),new Outcrop(319,-8,78,49,154,92,10,0,Stone.IRON)},
		{new Outcrop(-6,321,107,47,159,7,8,0,Stone.OCHRE),
		 new Outcrop(-130,311,50,31,103,-9,-9,-1,Stone.OCHRE), new Outcrop(327,157,73,31,94,90,5,1,Stone.OCHRE)},
		{new Outcrop(126,323,97,43,123,-7,9,0,Stone.CHALK),new Outcrop(-284,-195,55,22,113,66,12,1,Stone.CHALK)},
		{new Outcrop(-315,39,87,42,148,68,17,0,Stone.SHALE), new Outcrop(58,296,36,35,105,-24,8,1,Stone.SHALE),
		 new Outcrop(105,311,37,42,152,36,-4,-1,Stone.SHALE)},
		{new Outcrop(-115,316,84,41,105,-20,-10,0,Stone.CHALK),new Outcrop(-208,287,35,19,67,12,3,-1,Stone.CHALK)},
		{new Outcrop(14,331,129,57,195,-18,-7,0,Stone.SNOW),new Outcrop(-138,306,66,32,164,-7,18,-1,Stone.SNOW),
		 new Outcrop(114,311,55,34,179,-20,-9,1,Stone.SNOW)},
		{new Outcrop(-71,301,42,34,100,-27,-9,1,Stone.SHALE),new Outcrop(92,-311,78,43,144,12,14,0,Stone.CHALK)},
		{new Outcrop(-83,-128,68,34,139,-18,-10,0,Stone.SHALE),new Outcrop(-119,-39,43,20,90,69,4,-1,Stone.SHALE),
		 new Outcrop(114,21,47,29,87,83,-12,1,Stone.CHALK)}
	};
	// Each lower shelf meets a different shoulder of the old spires. Some show
	// the weathered back, others the splayed front and the hollow under the lip.
	private record Shelf(int x,int z,int angle,int width,int depth,int height,int cant,Stone stone) {
		void build(KingdomCanvas c,boolean town) {
			int reach=width+depth;
			if (!c.near(x-reach,z-reach,x+reach,z+reach)) return;
			double co=Math.cos(Math.toRadians(angle)), si=Math.sin(Math.toRadians(angle));
			for(int i=c.minX;i<c.minX+16;i++) for(int k=c.minZ;k<c.minZ+16;k++) {
				double side=((i-x)*co+(k-z)*si)/width;
				double face=((k-z)*co-(i-x)*si)/depth;
				if(Math.abs(side)>1.1 || Math.abs(face)>1.2) continue;
				double fault=noise(i,k,13)*3.1 + noise(i,k,4);
				int u=(int)Math.round(55+side*55+fault*.75);
				int v=(int)Math.round(19+face*19+fault*.63);
				if(u<0 || u>110 || v<0 || v>38) continue;
				int base=(int)Math.round(side*cant+fault*1.4)-7;
				int rise=bank(i,k,height,town);
				if (town && c.index==6 && z==286) {
					// Taper the south face into the meadow before sampling the stone relief.
					double cut=Math.max(Math.max(99-i,i-193),299-k)+fault*.65;
					rise=(int)Math.round(rise*Math.clamp(cut/22.,0,1));
				}
				if (rise==0) continue;
				boolean top=true;
				for(int y=rise;y>=0;y--) {
					int h=y*52/rise;
					if(!StoneAtlas.shelf(u,h,v)) {
						top=true;
						continue;
					}
					int band=StoneAtlas.tone(i,h*3/2+base+9,k);
					boolean ledge=top && h>6 && (stone==Stone.SNOW || fault>-.35);
					c.put(i,y+base,k,stone.beds[ledge ? 7 : Math.min(6,band)]);
					if(ledge && stone!=Stone.SNOW && fault>1.4 && face>0) {
						c.put(i,y+base+1,k,h%7==1 ? FLOWERING_AZALEA_LEAVES : AZALEA_LEAVES);
					}
					top=false;
				}
			}
		}
	}

	private static final Shelf[][] SHELVES={
		{new Shelf(112,298,167,95,29,58,5,Stone.IRON), new Shelf(-262,-134,-72,104,22,48,-6,Stone.SHALE)},
		{new Shelf(96,301,194,87,36,79,9,Stone.OCHRE), new Shelf(-231,296,147,103,38,65,7,Stone.OCHRE)},
		{new Shelf(-137,281,187,119,29,62,-8,Stone.CHALK), new Shelf(281,-113,83,72,33,47,2,Stone.OCHRE)},
		{new Shelf(-124,287,-172,117,34,86,5,Stone.SHALE), new Shelf(191,298,175,82,26,51,2,Stone.SHALE)},
		{new Shelf(206,322,96,83,31,67,6,Stone.CHALK), new Shelf(52,381,189,91,26,47,-3,Stone.SHALE),
		 new Shelf(-37,304,145,56,29,53,7,Stone.CHALK)},
		{new Shelf(-95,286,165,78,31,87,-9,Stone.SNOW), new Shelf(197,305,212,96,52,122,5,Stone.SNOW)},
		{new Shelf(106,286,185,107,39,88,8,Stone.CHALK), new Shelf(-212,266,201,77,24,41,1,Stone.SHALE)},
		{new Shelf(47,-125,-6,71,30,63,-5,Stone.CHALK), new Shelf(-77,121,201,83,35,77,6,Stone.SHALE)}
	};

	private static final Stone[] ROCKS={Stone.IRON,Stone.OCHRE,Stone.CHALK,Stone.SHALE,
			Stone.CHALK,Stone.SNOW,Stone.SHALE,Stone.CHALK};

	static Block bed(int i,int x,int z,int y,int fault) {
		return ROCKS[i].beds[Math.min(i==5 ? 7 : 6,StoneAtlas.tone(x,y+fault,z))];
	}

	private static final Outcrop[] REACHES = {
		new Outcrop(-227,-148,72,36,114,12,5,0,Stone.SHALE),new Outcrop(-249,-216,49,27,162,26,-4,1,Stone.SHALE),
		new Outcrop(346,179,80,36,139,30,-6,0,Stone.CHALK)
	};

	static void town(KingdomCanvas c,boolean hub) {
		if(!hub && c.minX>=-216 && c.minZ>=-216 && c.minX<=200 && c.minZ<=200) return;
		int radius=hub?82:239;
		KingdomCanvas edge=new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,s)->{
			if(Math.max(Math.abs(x),Math.abs(z))<radius) return;
			if(!hub && c.index==3 && CanopyRiver.reserved(x,z)) return;
			if(!hub && Math.max(Math.abs(x),Math.abs(z))>=380 && OuterWards.grade(x,z)==0) return;
			if(!hub && Math.max(Math.abs(x),Math.abs(z))<273 && y<0) return;
			c.state(x,y,z,s);
		});
		for(Shelf shelf:SHELVES[hub?7:c.index]) shelf.build(edge,!hub);
		for(Outcrop outcrop:CITIES[hub?7:c.index]) outcrop.paint(edge,!hub);
	}

	static void reach(RealmLandscape land) {
		if(land.minX>464 || land.minX< -364 || land.minZ< -325 || land.minZ>310) return;
		if (land.minZ<0 ? land.minX> -104 : land.minX<208) return;
		byte[] clearance=new byte[256];
		var edge=new KingdomCanvas(0,land.minX,land.minZ,(x,y,z,state)->{
			int i=(x & 15)*16+(z & 15);
			if (clearance[i]==0) clearance[i]=(byte)(land.clearance(x,z)>2 ? 1 : -1);
			if(clearance[i]>0 && y>-10) land.state(x,y+64,z,state);
		});
		for(Outcrop outcrop:REACHES) outcrop.paint(edge,false);
	}
}
