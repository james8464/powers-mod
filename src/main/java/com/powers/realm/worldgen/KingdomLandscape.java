package com.powers.realm.worldgen;

import com.powers.realm.ColourKingdom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.powers.realm.worldgen.RealmLandscape.FLOOR;
import static com.powers.realm.worldgen.RealmLandscape.hash;
import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BIRCH_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_LEAVES;
import static net.minecraft.world.level.block.Blocks.CHERRY_LOG;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.OAK_LEAVES;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.OAK_LOG;
import static net.minecraft.world.level.block.Blocks.POPPY;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SNOW_BLOCK;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.STONE_BRICKS;
import static net.minecraft.world.level.block.Blocks.WATER;

/** The outer Middleworld is continuous with the old atlas. No player-triggered construction jobs. */
final class KingdomLandscape {
	private static final int RADIUS = 536;
	private KingdomLandscape() {}

	static boolean paint(RealmLandscape land) {
		if (land.realm != RealmAtlas.BETWEEN || land.minZ >= ColourKingdom.GREEN.z()+RADIUS) return false;
		if (contains(land, ColourKingdom.HUB_X, ColourKingdom.HUB_Z)) {
			draw(land, ColourKingdom.HUB_X, ColourKingdom.HUB_Z, null);
			return true;
		}
		for (var k : ColourKingdom.ALL) {
			if (contains(land, k.x(), k.z())) {
				draw(land, k.x(), k.z(), k);
				return true;
			}
		}
		return false;
	}

	private static boolean contains(RealmLandscape land, int x, int z) {
		// All centres are at the same offset inside their chunk.
		return land.minX >= x-RADIUS && land.minX < x+RADIUS && land.minZ >= z-RADIUS && land.minZ < z+RADIUS;
	}

	private static void draw(RealmLandscape land, int cx, int cz, ColourKingdom k) {
		var c = new KingdomCanvas(k == null ? 2 : k.ordinal(), land.minX-cx, land.minZ-cz,
				(x,y,z,state) -> land.state(cx+x, FLOOR+y, cz+z, state));
		boolean hub = k == null;
		var town = !hub && c.near(-240,-240,240,240) ? new int[256] : null;
		for (int x=c.minX; x<c.minX+16; x++) for (int z=c.minZ; z<c.minZ+16; z++) {
			int r = Math.max(Math.abs(x),Math.abs(z));
			int cross = Math.min(Math.abs(x),Math.abs(z));
			int seed = hash(x+cx,z+cz);
			if (r <= (hub ? 81 : 240)) {
				Block turf = hub ? GRASS_BLOCK : streetGround(c,x,z,seed);
				int height = hub ? 0 : StreetCut.level(c.index,x,z);
				if (town != null) town[index(x,z)] = height;
				column(c,x,z,height,turf);
			} else if (!hub && c.index==4 && bay(x,z)>0) {
				int y=-3-(int)Math.min(10,bay(x,z));
				column(c,x,z,y,y< -9?GRAVEL:Blocks.SANDSTONE);
				c.box(x,y+1,z,x,-2,z,WATER);
			} else if (!hub && r <= 276) {
				double bank = noise(x+cx,z+cz,18)*3.4+noise(x,z,6);
				int y = r < 245+bank || r>=271+bank ? 0 : -4-(int)Math.min(6,Math.abs(4*bank));
				if (c.index==3 && CanopyRiver.undercroft(c,x,z,y,seed)) continue;
				column(c,x,z,y,y < 0 ? GRAVEL : c.base);
				if (y < 0) c.box(x,y+1,z,x,-2,z,WATER);
			} else {
				double hills = ridgeHeight(cx,cz,hub,x,z);
				double blend = Math.clamp((r-408)/58.0,0,1);
				int y = (int)Math.round(hills*(1-blend) + (blend == 0 ? 0 : blend*(land.height(cx+x,cz+z)-FLOOR)));
				double grade=hub ? 1 : OuterWards.grade(x,z);
				if(grade<1) y=OuterWards.shoulder(c.index,x,z,y,grade);
				if (!hub) y=WatchRoad.grade(c.index,x,z,y);
				if (!hub && c.index==6 && (IrisfallMeadow.terrain(c,x,z,y,seed) || IrisfallHouse.terrain(c,x,z,y,seed))) continue;
				if (!hub && c.index==2 && (SunspireMeadow.terrain(c,x,z,y,seed) || Sunrefuge.terrain(c,x,z,y,seed))) continue;
				if (!hub && c.index==5 && IndigoGlade.terrain(c,x,z,y,seed)) continue;
				if (!hub && c.index==3 && (FloodQuay.terrain(c,x,z,y,seed) || CanopyRiver.terrain(c,x,z,y,seed))) continue;
				if (!hub && c.index==2 && (WinterBank.terrain(c,x,z,y,seed) || Larkspur.terrain(c,x,z,y,seed) || YellowCamp.terrain(c,x,z,y,seed))) continue;
				if (!hub && c.index==0 && GateRidge.terrain(c,x,z,y,seed)) continue;
				if (!hub && c.index==0 && (AlpineMill.terrain(c,x,z,y,seed) || AlpineBowl.terrain(c,x,z,y,seed))) continue;
				if (!hub && c.index==0 && WickBank.terrain(c,x,z,y,seed)) continue;
				if (!hub && VaultRoad.terrain(c,x,z,y,seed)) continue;
				if (!hub && c.index==1) {
					if (OrangeGallery.terrain(c,x,z,y,seed) || CoppercrossMine.terrain(c,x,z,y,seed)
							|| HoneyHill.terrain(c,x,z,y,seed) || GlassWood.terrain(c,x,z,y,seed) || OrangeCouncil.terrain(c,x,z,y,seed)
							|| CopperGarden.terrain(c,x,z,y,seed) || OrangeAvenue.terrain(c,x,z,y,seed)
							|| CopperHarbour.terrain(c,x,z,y,seed)) continue;
					y=AmberCavern.rim(x,z,y);
				}
				if (!hub && r>500 && cross<16) {
					// Join the last paving directly to the natural ground at the boundary.
					// Only the verges take the full variation of the surrounding hillside.
					// Local coordinates range from -RADIUS through RADIUS-1.
					int edge=x==-r || z==-r ? RADIUS+1 : RADIUS;
					int endX=Math.abs(x)==r ? Integer.signum(x)*edge : x;
					int endZ=Math.abs(z)==r ? Integer.signum(z)*edge : z;
					int end=land.height(cx+endX,cz+endZ)-FLOOR;
					int start=OuterWards.surface(c.index,x,z);
					double path=start+(end-start)*(r-500.0)/(edge-500);
					double t=Math.max(0,(cross-3)/13.0);
					y=(int)Math.round(path+(y-path)*t*t*(3-2*t));
				}
				if (!hub && cross<=5 && r<=500) {
					column(c,x,z,y,OuterWards.road(c,x,z,cross,r,seed));
					if(cross<2) OuterWards.steps(c,x,z,y,r);
				}
				else if (!hub && c.index==4 && y<=2 && bay(x,z)>-12)
					column(c,x,z,y,seed%12==0 ? GRAVEL : Blocks.SANDSTONE);
				else if(grade==0) column(c,x,z,y,streetGround(c,x,z,seed));
				else hillside(c,hub?7:c.index,x,z,y,seed,cross>12 && (r<407 || grade<1));
				if(!hub) CombeBanks.trail(c,x,y,z,r,seed);
			}
		}
		if (hub) PrismCourt.paint(c.finished());
		else if (town != null) {
			short[] used=new short[16];
			var streets = new KingdomCanvas(c.index,c.minX,c.minZ,(x,y,z,state) -> {
				int cell=index(x,z);
				if(y>=-1 && y<=4) used[x-c.minX]|=(short)(1<<(z-c.minZ));
				land.state(cx+x, FLOOR+y+town[cell], cz+z, state);
			});
			KingdomStreets.paint(streets.finished());
			verges(c,town,used,cx,cz);
			CrownLandmarks.paint(c.finished());
			PrismCourt.gate(c,0,ColourKingdom.RETURN_Z);
			KingdomGardens.plant(c);
		}
		if (!hub) for (int side=0;side<4;side++) {
			var road=new KingdomLot(c,0,0,side);
			if (road.near(-11,241,11,276)) {
				bridge(road);
				if (c.index==6) IrisfallBridge.paint(road);
				else KingdomBridgeCraft.paint(road);
			}
		}
		woodland(c,hub,cx,cz,land);
		if (hub) {
			GreatLibraryBank.coast(c);
			SkyFerry.paint(c);
			GreatLibraryBank.paint(c);
			WatchmakerCottage.paint(c.finished());
		} else {
			if (c.index==2) SunspireMeadow.coast(c);
			else Coastlines.town(c,false);
			if (c.index==6) {
				IrisfallMarket.paint(c);
				IrisfallHouse.paint(c);
				IrisfallMeadow.paint(c);
			}
			if (c.index==4) Tidefleet.paint(c);
			OuterWards.paint(c);
			WatchRoad.paint(c);
			if (c.index==3) { CanopyRiver.paint(c); FloodQuay.paint(c); }
			if (c.index==5) {
				IndigoGlade.paint(c);
				IndigoSpire.paint(c);
			}
			if (c.index==2) {
				SunspireRiver.paint(c);
				SunspireMeadow.plant(c);
				SunspireArch.paint(c);
				CinderCourt.paint(c);
				WinterBank.paint(c);
				LarkspurCommon.paint(c);
				Larkspur.paint(c);
				LarkspurKeep.paint(c);
				YellowCamp.paint(c);
				Sunrefuge.paint(c);
				BirchHollow.paint(c);
				SnowCellar.paint(c);
				SecondPulseHall.paint(c);
				CinderStair.paint(c);
				SunHall.paint(c);
			}
			if (c.index==1) {
				CopperHarbour.paint(c);
				OrangeAvenue.paint(c);
				OrangeCouncil.paint(c);
				CopperGarden.paint(c);
				GlassWood.paint(c);
				GlassHouse.paint(c);
				AmberCavern.paint(c);
				OrangeGallery.paint(c);
				HoneyHill.paint(c);
				CoppercrossMine.paint(c);
			}
			VaultRoad.paint(c);
			if (c.index==0) {
				WickBank.paint(c);
				WickHouse.paint(c);
				GateRidge.paint(c);
				SevenTemple.paint(c);
				AlpineBowl.paint(c);
				AlpineMill.paint(c);
				AlpineObservatory.paint(c);
				RosePavilion.paint(c);
				AlpineHomes.paint(c);
				AlpineMarket.paint(c);
			}
		}
	}

	// Only untouched turf takes ground cover. Doorsteps, canal banks and all paved cells stay bare.
	private static void verges(KingdomCanvas c,int[] town,short[] used,int cx,int cz) {
		int[] plots=null;
		for (int x=c.minX;x<c.minX+16;x++) for (int z=c.minZ;z<c.minZ+16;z++) {
			int d=Math.min(Math.abs(x),Math.abs(z)), r=Math.max(Math.abs(x),Math.abs(z));
			int cell=index(x,z);
			if (d<24 || r<87 || r>=217 || (used[x-c.minX]&(1<<(z-c.minZ)))!=0) continue;
			if(plots==null) plots=PlotClearance.survey(c,false,used);
			int clearance=PlotClearance.distance(plots,x-c.minX,z-c.minZ);
			int seed=hash(x+cx,z+cz);
			InnerTerraces.verge(c,x,z,town[cell],seed,streetGround(c,x,z,seed),clearance);
		}
	}

	private static int index(int x, int z) {
		return (x & 15) * 16 + (z & 15);
	}

	// Each pair of houses sits on a level shelf. Change grade only in the gaps between lots.
	static int terrace(int colour, int x, int z) {
		return InnerTerraces.height(colour,x,z);
	}

	private static double bay(int x,int z) {
		if (x<0 || x>264 || z<195 || z>461) return -64;
		if (x>=48 && x<=156 && z>=288 && z<=320) return 10;
		double lip=16*noise(x,z,29)+5*noise(x,z,9);
		return Math.min(Math.min(z-244,405-z),Math.min(x-31,192-x)-lip*.79);
	}

	static double ridgeHeight(int cx,int cz,boolean hub,int x,int z) {
		int r = Math.max(Math.abs(x),Math.abs(z)), cross = Math.min(Math.abs(x),Math.abs(z));
		double n = noise(cx+x,cz+z,38);
		double rise = Math.clamp((r-(hub?81:276))/(hub?24.0:43.0),0,1);
		if (!hub) rise *= Math.clamp((cross-8)/27.0,0,1);
		double ridge = hub ? Math.hypot(x,z)-127 : r-348;
		double flank = noise(cx+x,cz+z,109);
		double shelf = noise(cx+x,cz+z,19);
		double crag = Math.clamp(.54+flank+.23*shelf,.08,1.25);
		double drift = (ridge-n*34-flank*18)/(hub ? 52 : 65);
		double ridgeWeight = Math.max(0,1-drift*drift);
		double rock = (13 + n*16 + shelf*8 + noise(cx+x,cz+z,6)*3
				+ ridgeWeight*(13+crag*33))*rise;
		// Ease the hills down to the waterline. Use the same grade for trees and ground.
		if (!hub && cx==ColourKingdom.BLUE.x() && cz==ColourKingdom.BLUE.z()) {
			double coast=Math.clamp(-bay(x,z)/47.0,0,1);
			rock*=coast*coast*(3-2*coast);
		}
		double height=Math.max(0,rock + Math.sin(rock*.76)*Math.min(1.65,crag*1.9));
		return hub ? GreatLibraryBank.grade(x,z,height) : height;
	}

	// Continue the same bedding through exposed cuts. Soil gathers on the
	// shallower terraces and only the northern icefields develop a snow line.
	static void hillside(KingdomCanvas c,int i,int x,int z,int y,int seed,boolean wild) {
		int fault=(int)(noise(x,z,26)*10+noise(x,z,7)*4);
		int line=(i==1 ? 14 : i==3 ? 46 : 31)+fault;
		c.put(x,-29,z,BEDROCK);
		c.box(x,-28,z,x,y-10,z,STONE);
		for(int h=y-9;h<y;h++) c.put(x,h,z,Coastlines.bed(i,x,z,h,fault));
		if (i==7 && z<=-90 && z>=-182 && LibraryHeath.cap(c,x,y,z)) return;
		if (y>line) {
			c.put(x,y,z,i==5 && y>48+fault ? SNOW_BLOCK : Coastlines.bed(i,x,z,y,fault));
			return;
		}
		Block grass=i==1 && y>7 ? Blocks.COARSE_DIRT : i==3 && fault>0 ? MOSS_BLOCK : GRASS_BLOCK;
		c.put(x,y-1,z,DIRT);
		c.put(x,y,z,grass);
		if (wild && seed%11==1 && grass!=Blocks.COARSE_DIRT)
			c.put(x,y+1,z,seed%29<3 ? POPPY : SHORT_GRASS);
	}

	private static Block streetGround(KingdomCanvas c,int x,int z,int seed) {
		double weather = noise(x,z,11) + noise(x,z,4)*.32;
		if (Math.max(Math.abs(x),Math.abs(z))>86 && Math.min(Math.abs(x),Math.abs(z))>24
				&& Math.max(Math.abs(x),Math.abs(z))<217) {
			int h=terrace(c.index,x,z);
			if (h<=-4 && weather<.22) return c.index==4 ? Blocks.CLAY : MOSS_BLOCK;
			if (h>=6 && weather>.51) return c.index==1 || c.index==2 ? Blocks.SANDSTONE :
					c.index==3 || c.index==6 ? Blocks.ROOTED_DIRT : Blocks.ANDESITE;
		}
		if (weather > -.32) return c.index == 3 && weather>.48 ? MOSS_BLOCK : GRASS_BLOCK;
		return switch (c.index) {
			case 1 -> seed%7 == 0 ? DIRT : Blocks.COARSE_DIRT;
			case 2 -> weather < -.66 ? Blocks.SANDSTONE : Blocks.DIRT;
			case 3,6 -> MOSS_BLOCK;
			case 4 -> seed%4==0 ? GRAVEL : Blocks.SAND;
			case 5 -> weather < -.67 ? Blocks.ANDESITE : GRASS_BLOCK;
			default -> seed%8==0 ? Blocks.MOSSY_COBBLESTONE : MOSS_BLOCK;
		};
	}

	private static void column(KingdomCanvas c, int x, int z, int y, Block cap) {
		c.put(x,-29,z,BEDROCK);
		c.box(x,-28,z,x,y-4,z,STONE);
		c.box(x,y-3,z,x,y-1,z,cap == GRASS_BLOCK ? DIRT : c.base);
		c.put(x,y,z,cap);
	}

	/** Two arches carry the carts across the moat. The central pier divides the current
	 * and projects beyond the parapets to form a pair of lamp bays. */
	private static void bridge(KingdomLot p) {
		var c=p.c;
		Block stone=KingdomRamparts.stone(p);
		boolean timber=c.index==3 || c.index==4 || c.index==6;
		Block paving=timber ? Blocks.SPRUCE_PLANKS : c.index==1 || c.index==2 ?
				Blocks.SMOOTH_SANDSTONE : c.index==5 ? Blocks.POLISHED_TUFF : Blocks.ANDESITE;
		for (int z=241;z<=276;z++) {
			if (!p.near(-11,z-1,11,z+1)) continue;
			int mid=Math.abs(258-z), span=Math.min(mid,Math.abs(mid-14));
			int arch=span==0 ? 10 : span==1 ? 8 : span==2 ? 5 : span==3 ? 3 : span<6 ? 2 : 1;
			int width=mid<=1 ? 10 : mid<=2 ? 9 : mid==3 ? 8 : 7;
			p.box(-7,-arch,z,7,-1,z,stone);
			p.box(-6,0,z,6,0,z,paving);
			for (int s:CrownLandmarks.SIDES) {
				p.put(5*s,0,z,timber ? Blocks.DARK_OAK_PLANKS : stone);
				p.put(6*s,0,z,c.base);
				p.box(7*s,-arch,z,7*s,0,z,c.base);
				p.put(7*s,-arch,z,stone);
				if (width>7) {
					p.box(8*s,mid<=1 ? -10 : -arch,z,s*width,0,z,c.base);
					p.put(s*width,0,z,stone);
				}
				int x=width*s;
				if (span==0) {
					p.box(x,1,z,x,2,z,Blocks.CHISELED_TUFF_BRICKS);
					p.box(x,3,z,x,mid==0 ? 7 : 5,z,Blocks.DARK_OAK_FENCE);
					int head=mid==0 ? 8 : 6;
					p.put(x,head,z,c.lamp);
					for (int i=0;i<4;i++) p.at(x,z,i).shutter(0,head,1,Blocks.OAK_TRAPDOOR);
					p.put(x,head+1,z,timber ? Blocks.DARK_OAK_SLAB : Blocks.DEEPSLATE_TILE_SLAB);
				} else if (span==1 || width!=7 || mid==4 || span>=6) {
					p.put(x,1,z,stone);
					p.put(x,2,z,Blocks.POLISHED_TUFF_SLAB);
					if (mid>=2 && mid<=4) p.put(x+s,1,z,stone);
				} else p.at(x,z,1).across(0,1,0,Blocks.IRON_BARS);
			}
		}
	}

	private static void woodland(KingdomCanvas c,boolean hub,int cx,int cz,RealmLandscape land) {
		for (int i=Math.floorDiv(c.minX-16,12);i*12<c.minX+24;i++) {
			for (int j=Math.floorDiv(c.minZ-16,12);j*12<c.minZ+24;j++) {
				int seed=hash(i+cx,j+cz);
				int x=i*12+seed%9, z=j*12+(seed/11)%9;
				int r=Math.max(Math.abs(x),Math.abs(z));
				if (!c.near(x-7,z-7,x+7,z+7) || Math.min(Math.abs(x),Math.abs(z))<17
						|| r<(hub ? 90 : 285) || r>(hub ? 191 : 525)) continue;
				double grade=hub ? 1 : OuterWards.grade(x,z);
				if (hub && GreatLibraryBank.reserved(x,z)) continue;
				if (!hub && c.index==6 && (IrisfallHouse.reserved(x,z) || IrisfallMeadow.reserved(x,z))) continue;
				if (!hub && (WatchRoad.reserved(c.index,x,z) || VaultRoad.reserved(c.index,x,z))) continue;
				if (!hub && c.index==3 && (CanopyRiver.reserved(x,z) || FloodQuay.reserved(x,z))) continue;
				if (!hub && c.index==5 && IndigoGlade.reserved(x,z)) continue;
				if (!hub && c.index==2 && (WinterBank.reserved(x,z) || Larkspur.reserved(x,z) || YellowCamp.reserved(x,z) || BirchHollow.reserved(x,z) || Sunrefuge.reserved(x,z))) continue;
				if (!hub && c.index==2 && SunspireMeadow.reserved(x,z)) continue;
				if (!hub && c.index==0 && GateRidge.reserved(x,z)) continue;
				if (!hub && c.index==0 && AlpineBowl.reserved(x,z)) continue;
				if (!hub && c.index==1 && (CopperHarbour.reserved(x,z) || OrangeAvenue.reserved(x,z) || OrangeCouncil.reserved(x,z) || CopperGarden.reserved(x,z) || GlassWood.reserved(x,z)
						|| OrangeGallery.reserved(x,z) || CoppercrossMine.reserved(x,z)
						|| HoneyHill.reserved(x,z) || AmberCavern.reserved(x,z))) continue;
				if(!hub && (grade<.16 || r>=407 && grade==1)) continue;
				if (!hub && c.index==4 && bay(x,z)>-6 && z>244) continue;
				boolean dry=!hub && c.index==1;
				if (noise(cx+x,cz+z,29)<(dry ? .27:-.55) || seed%8==0) continue;
				double blend=Math.clamp((r-408)/58.,0,1);
				double high=blend==1 ? 0 : ridgeHeight(cx,cz,hub,x,z);
				int y=(int)Math.round(high*(1-blend)+(blend==0 ? 0 : blend*(land.height(cx+x,cz+z)-FLOOR)));
				if(grade<1) y=OuterWards.shoulder(c.index,x,z,y,grade);
				if (y>(dry ? 16:38)) continue;
				boolean pine=!hub && c.index==5;
				boolean blossom=!hub && c.index==6 && seed%4!=0;
				Block wood=pine ? Blocks.SPRUCE_LOG : dry ? Blocks.ACACIA_LOG : blossom ? CHERRY_LOG : OAK_LOG;
				Block leaf=pine ? Blocks.SPRUCE_LEAVES : dry ? Blocks.ACACIA_LEAVES : blossom ? CHERRY_LEAVES
						: seed%5==0 ? BIRCH_LEAVES : OAK_LEAVES;
				int h=y+6+(seed>>6)%(pine ? 10 : dry ? 3 : 7);
				if (pine) {
					for (int a=0;a<5;a++) crown(c,x,h+1-a*2,z,1+a/2,1,leaf);
				} else {
					for (int a=0;a<3;a++) {
						double angle=seed*.01+a*2.1;
						int bx=x+(int)Math.round(Math.cos(angle)*(2+a));
						int bz=z+(int)Math.round(Math.sin(angle)*(2+a));
						int by=h-(dry ? a/2 : a);
						crown(c,bx,by,bz,3,dry ? 1:2,leaf);
						c.line(x,by-3,z,bx,by,bz,wood);
					}
					crown(c,x,h+1,z,2,dry ? 1:2,leaf);
				}
				c.box(x,y+1,z,x,h,z,wood);
			}
		}
	}

	private static void crown(KingdomCanvas c,int x,int y,int z,int w,int h,Block leaves) {
		if (!c.near(x-w,z-w,x+w,z+w)) return;
		for(int a=-w;a<=w;a++) for(int b=-w;b<=w;b++) {
			int r=a*a+b*b;
			if (r>w*w+1-(hash(x+a,z+b)%3)) continue;
			int thickness=r<=w*w/2 ? h : h-1;
			c.box(x+a,y-thickness,z+b,x+a,y+thickness,z+b,leaves);
		}
	}
}
