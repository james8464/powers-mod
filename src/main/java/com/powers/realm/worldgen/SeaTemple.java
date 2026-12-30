package com.powers.realm.worldgen;

import com.powers.StillMirrorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CALCITE;
import static net.minecraft.world.level.block.Blocks.CONCRETE;
import static net.minecraft.world.level.block.Blocks.DARK_PRISMARINE;
import static net.minecraft.world.level.block.Blocks.DEEPSLATE;
import static net.minecraft.world.level.block.Blocks.DYED_TERRACOTTA;
import static net.minecraft.world.level.block.Blocks.END_STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.LAPIS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.POLISHED_BASALT;
import static net.minecraft.world.level.block.Blocks.PRISMARINE;
import static net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS;
import static net.minecraft.world.level.block.Blocks.PURPUR_BLOCK;
import static net.minecraft.world.level.block.Blocks.SAND;
import static net.minecraft.world.level.block.Blocks.SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.WATER;

/** A flooded caldera in the eastern sea. The four walks meet directly over the eye in the floor. */
public final class SeaTemple {
	private static final int X=3160,Z=8,RIM=304;
	public static final BlockPos CHEST=new BlockPos(X,96,Z);

	private SeaTemple() {}

	public static double weight(double x,double z) {
		double u=x-X-.5,v=z-Z-.5;
		if (Math.abs(u)>=RIM || Math.abs(v)>=RIM) return 0;
		double t=Math.clamp((RIM-Math.sqrt(u*u+v*v))/60,0,1);
		return t*t*(3-2*t);
	}

	static boolean paint(RealmLandscape land) {
		int x0=land.minX-X,z0=land.minZ-Z;
		if (land.realm!=RealmAtlas.BETWEEN || x0>RIM || x0+15<-RIM || z0>RIM || z0+15<-RIM) return false;
		int dx=Math.clamp(0,x0,x0+15),dz=Math.clamp(0,z0,z0+15);
		if (dx*dx+dz*dz>RIM*RIM) return false;
		for (int x=x0;x<x0+16;x++) for (int z=z0;z<z0+16;z++) {
			column(land,x,z);
		}
		if (x0>144 || x0+15<-144 || z0>191 || z0+15<-144) return true;
		var c=new KingdomCanvas(3,x0,z0,(x,y,z,s)->land.state(x+X,y+64,z+Z,s));
		SeaVault.paint(c);
		CrownOfGlass.paint(c);
		SeaGarden.paint(c);
		SeaCavern.paint(c);
		ReefLanding.paint(c);
		SeaCascade.paint(c);
		return true;
	}

	private static void column(RealmLandscape l,int a,int b) {
		int x=X+a,z=Z+b,r2=a*a+b*b;
		if (r2>=246*246) {
			// Fade back to the reflection plane in complete 2x2 objects.
			int i=a&~1,j=b&~1;
			double r=Math.sqrt(i*i+j*j);
			if (r>=RIM || r>=256 && hash(i+37,j)<Integer.MAX_VALUE*(r-256)/48) {
				StillSea.column(l,x,z,48);
				return;
			}
			l.put(x,-32,z,BEDROCK);
			l.put(x,-31,z,CONCRETE.lightBlue());
			if (r<250) l.fill(x,z,49,63,STAINED_GLASS.lightBlue());
			l.state(x,64,z,StillMirrorBlock.surface());
			return;
		}
		l.put(x,-32,z,BEDROCK);
		if (r2<194*194) {
			l.fill(x,z,-31,51,STONE);
			l.fill(x,z,52,53,SANDSTONE);
			l.put(x,54,z,floor(a,b,r2));
			l.fill(x,z,55,64,WATER);
		} else headland(l,x,z,a,b,Math.sqrt(r2));
	}

	// A pearl, sixteen flukes, four long arrowheads. Local gaps expose the older blue tile.
	static Block floor(int a,int b,int rr) {
		int x=Math.abs(a),z=Math.abs(b),u=Math.min(x,z),v=Math.max(x,z);
		if (rr<10) return rr<=2 ? SEA_LANTERN : END_STONE_BRICKS;
		if (rr<36) return rr<17 ? DARK_PRISMARINE : LAPIS_BLOCK;
		if (rr<45) return SEA_LANTERN;
		if (rr<450) {
			if (u==0 || u==v) return v==9 || v==18 ? SEA_LANTERN : END_STONE_BRICKS;
			if (v-2*u==0 || v-2*u==1) return v==12 ? SEA_LANTERN : PRISMARINE_BRICKS;
			return v+u<22 ? LAPIS_BLOCK : v-u<=4 ? DYED_TERRACOTTA.purple() : DARK_PRISMARINE;
		}
		if (rr<528) return rr<484 ? PRISMARINE_BRICKS : END_STONE_BRICKS;
		if (rr<5184) {
			if (u==0) return v%8==0 ? SEA_LANTERN : LAPIS_BLOCK;
			if (u==1 || u+v==46 || u+v==47) return END_STONE_BRICKS;
			if (v<66 && u<=10 && u*2+v<68 && u+v>=48) {
				if (u*2+v>=66) return SEA_LANTERN;
				if (u*2+v>=63 || u==2) return PRISMARINE_BRICKS;
				return u*2+v>=60 ? PURPUR_BLOCK : DYED_TERRACOTTA.purple();
			}
			int diamond=Math.abs(u+v-71)+Math.abs(v-u-29);
			if (diamond<24) {
				if (diamond<=2) return SEA_LANTERN;
				if (diamond<=6 || diamond>=20) return END_STONE_BRICKS;
				return diamond<=12 ? DYED_TERRACOTTA.purple() : LAPIS_BLOCK;
			}
			if (u==v && v%8==4) return SEA_LANTERN;
			if (u==v || v-u==2) return PRISMARINE_BRICKS;
			if (v-u<8 || u+v<=42 && u<8) return LAPIS_BLOCK;
			if (rr>=4700) return rr<4840 ? DARK_PRISMARINE : rr<5010 ? PRISMARINE : END_STONE_BRICKS;
			return u+v<=46 ? PRISMARINE : DARK_PRISMARINE;
		}
		double cut=noise(a+42,b,16)*4+noise(a,b-12,6);
		if (rr<6400+cut*160) return rr<5530 ? PRISMARINE_BRICKS : cut>0 ? PRISMARINE : DARK_PRISMARINE;
		if (u<4 && v<149) return u==0 && v%9==0 ? SEA_LANTERN : u==3 ? PRISMARINE : SAND;
		return cut>2 ? TUFF : cut>1.5 ? GRAVEL : cut< -2 ? SANDSTONE : SAND;
	}

	// Tilted bands on the inner rim. The gates between the high rock fins give open views across the sea.
	private static void headland(RealmLandscape l,int x,int z,int a,int b,double distance) {
		double bend=7*noise(a,b-37,32)+2*noise(a+34,b,9);
		double step=distance-214-bend;
		double swell=Math.clamp((distance-194)/10,0,1);
		double shelf=Math.max(0,1-Math.abs(step)/19);
		double ridge=Math.max(0,1-Math.abs(step)/7);
		double row=47*noise(a-41,b+87,57)+13*noise(a,b,24);
		double crack=5*noise(a+10,b-50,6);
		int y=54+(int)(swell*shelf*(15+row*.35+crack)+ridge*Math.max(0,row+crack));
		if (distance>228) y=Math.max(y,54+(int)(11*Math.min(1,(distance-228)/14)));
		l.fill(x,z,-31,51,STONE);
		if (y<=59) {
			l.fill(x,z,52,y-1,SANDSTONE);
			l.put(x,y,z,bend>4 ? GRAVEL : SAND);
		} else {
			double slope=(a-.51*b)*.16+bend*.48;
			for (int j=52;j<=y;j++) {
				int layer=Math.floorMod(j+(int)slope,24);
				Block rock=layer<3 ? TUFF : layer<9 ? SMOOTH_BASALT : layer<=10 ? POLISHED_BASALT
						: layer<17 ? DEEPSLATE : layer<=22 ? OBSIDIAN : BLACKSTONE;
				if (y<=65 && j>=y-1) rock=bend>1 ? GRAVEL : SANDSTONE;
				if (y>81 && layer==23 && j>=y-3) rock=CALCITE;
				l.put(x,j,z,rock);
			}
		}
		if (y<64) l.fill(x,z,y+1,64,WATER);
	}
}
