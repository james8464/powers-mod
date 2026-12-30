package com.powers.realm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

import static com.powers.realm.worldgen.RealmLandscape.noise;
import static net.minecraft.world.level.block.Blocks.ANDESITE;
import static net.minecraft.world.level.block.Blocks.BASALT;
import static net.minecraft.world.level.block.Blocks.BEDROCK;
import static net.minecraft.world.level.block.Blocks.BLACKSTONE;
import static net.minecraft.world.level.block.Blocks.CLAY;
import static net.minecraft.world.level.block.Blocks.COARSE_DIRT;
import static net.minecraft.world.level.block.Blocks.DIORITE;
import static net.minecraft.world.level.block.Blocks.DIRT;
import static net.minecraft.world.level.block.Blocks.DIRT_PATH;
import static net.minecraft.world.level.block.Blocks.GRANITE;
import static net.minecraft.world.level.block.Blocks.GRASS_BLOCK;
import static net.minecraft.world.level.block.Blocks.GRAVEL;
import static net.minecraft.world.level.block.Blocks.LAVA;
import static net.minecraft.world.level.block.Blocks.MAGMA_BLOCK;
import static net.minecraft.world.level.block.Blocks.MOSS_BLOCK;
import static net.minecraft.world.level.block.Blocks.MUD_BRICK_SLAB;
import static net.minecraft.world.level.block.Blocks.OBSIDIAN;
import static net.minecraft.world.level.block.Blocks.PACKED_MUD;
import static net.minecraft.world.level.block.Blocks.SAND;
import static net.minecraft.world.level.block.Blocks.SANDSTONE;
import static net.minecraft.world.level.block.Blocks.SANDSTONE_SLAB;
import static net.minecraft.world.level.block.Blocks.SHORT_GRASS;
import static net.minecraft.world.level.block.Blocks.SMOOTH_BASALT;
import static net.minecraft.world.level.block.Blocks.STONE;
import static net.minecraft.world.level.block.Blocks.TUFF;
import static net.minecraft.world.level.block.Blocks.WATER;
import static net.minecraft.world.level.block.Blocks.WHITE_TULIP;

/** The mainland facing the signal tower. All heights are the solid block underfoot. */
public final class BeaconCoast {
	public static final BlockPos SHELTER = new BlockPos(1542,68,-424);
	public static final BlockPos BEACH = new BlockPos(1584,65,-326);
	private static final int SEA = 64, CX = 1654, CZ = -474;
	static final int BRIDGE = -419, WEST_END = 1554, EAST_END = 1578;

	private BeaconCoast() {}

	private static double ease(double t) {
		t = Math.clamp(t,0.,1.);
		return t*t*(3-2*t);
	}

	private static double blend(double from, double to, double weight) {
		return from+(to-from)*weight;
	}

	private static double mound(double x, double z) {
		double d = Math.max(0,1-x*x-z*z);
		return d*d;
	}

	// Distance inland. The little spit opposite the tower is deliberately
	// almost flat. Away from it the shore breaks into headlands and coves.
	private static double inland(int u, int v) {
		double a = u + 9*noise(u+76,v-16,42), b = v + 6*noise(v,u-13,38);
		double d = 132-Math.hypot(.71*a,b) + 6*noise(u,v,23) + 2*noise(v+21,u,7);
		d += 15*mound((u+122)/48.,(v-94)/42.) - 21*mound((u-64)/52.,(v-111)/47.);
		d += 14*mound((u-131)/52.,(v-77)/51.) - 26*mound((u+163)/39.,(v+32)/43.);
		d -= 17*mound((u-103)/48.,(v+98)/47.);
		if (v>99) {
			double beach = (1-ease((Math.abs(u+24)-4)/33.))*ease((v-99)/28.);
			d = blend(d,137-v+.08*(u+24),beach);
		}
		return Math.min(d,Math.min(204-Math.abs(u),144-Math.abs(v)));
	}

	// A river fed by a pool in the hills, curving along the west side
	// of the impact. The grassy bay is cut into its right bank.
	private static double river(int u, int v) {
		if (u < -165 || u > 20 || v < -135) return 100;
		double axis = -35 + 18*Math.cos((v+20)*.031) + 5*Math.sin(v*.078) - .72*Math.max(v-42,0);
		double variation = 1.7*noise(v+82,u,13) + .75*noise(u,v-63,5);
		double channel = Math.hypot(u-axis,Math.max(0,-v-85))-7 + variation;
		double source = Math.hypot((u+49)*.78,(v+84)*1.13)-16;
		double cove = Math.hypot((u+61)*.84,(v-61)*1.15)-18;
		double d = Math.min(channel,Math.min(source,cove)+variation);
		if (Math.abs(v-41) < 9 && Math.abs(u+42) < 32)
			d = blend(d,Math.abs(u+42)-7,1-ease((Math.abs(v-41)-1)/8.));
		return d;
	}

	// The path follows the shelf on the west lip, then turns towards the
	// beacon. Interpolate once, so a chunk only looks up the current row.
	private record Bend(int x, int y, int z) {}
	private static final Bend[] TRAIL = trail();

	private static Bend[] trail() {
		Bend[] turns = {
			new Bend(1638,82,-548), new Bend(1625,83,-531), new Bend(1616,86,-516),
			new Bend(1607,84,-496), new Bend(1604,80,-474), new Bend(1600,74,-455),
			new Bend(1591,69,-435), new Bend(1590,68,-419), new Bend(1586,68,-405),
			new Bend(1591,71,-390), new Bend(1600,70,-375), new Bend(1597,68,-355),
			new Bend(1586,66,-337), new Bend(BEACH.getX(),BEACH.getY(),BEACH.getZ())
		};
		var rows = new Bend[turns[turns.length-1].z-turns[0].z+1];
		for (int i=1; i<turns.length; i++) {
			var a = turns[i-1];
			var b = turns[i];
			for (int z=a.z; z<=b.z; z++) {
				double t = (z-a.z)/(double)(b.z-a.z);
				int x = (int)Math.round(blend(a.x,b.x,blend(t,ease(t),.55)));
				rows[z-turns[0].z] = new Bend(x,(int)Math.round(blend(a.y,b.y,t)),z);
			}
		}
		return rows;
	}

	private static Bend bend(int z) {
		return TRAIL[Math.clamp(z-TRAIL[0].z,0,TRAIL.length-1)];
	}

	static BlockPos trailAt(int z) {
		var r = bend(z);
		return new BlockPos(r.x,r.y,r.z);
	}

	private record Site(int y, Block skin, Block subsoil, boolean water) {
		Site(int y, Block skin, Block subsoil) { this(y,skin,subsoil,false); }
	}

	// From the sandy shore to the turf above the bluffs. Surface colours
	// follow the wet ground and wind, rather than a per-block lottery.
	private static Site terrain(int x, int z) {
		int u = x-1608, v = z+460;
		if (Math.abs(u)>220 || Math.abs(v)>160) return null;
		// The packed earth at the end of the trail is a full-height landing, including its corners.
		if (Math.abs(z-BEACH.getZ())<=1 && Math.abs(x-BEACH.getX())<=1) return new Site(BEACH.getY(),PACKED_MUD,DIRT);
		double shore = inland(u,v);
		if (shore <= -16) return null;
		int bed = BeaconIsland.seabed(x,z);
		if (shore <= 0) {
			int y = Math.max(bed,(int)Math.floor(SEA+shore*.87));
			return y <= bed ? null : new Site(y,SAND,SANDSTONE,y<SEA);
		}

		double fold = noise(u-58,v+65,42), line = noise(u+14,v,17), tuft = noise(u,v+31,6);
		double swale = 74 + fold*5 + line*2.1 + tuft*.6;
		swale += 19*mound((u+122+.22*v)/65,(v+29)/83.) + 16*mound((u-118)/69.,(v+3)/94.);
		swale += 13*mound((u+8)/94.,(v+106)/40.) + 9*mound((u-71)/56.,(v-76)/38.);
		swale -= 6*mound((u+18)/77.,(v-83)/49.);
		double bank = river(u,v);
		double strand = SEA+Math.min(4,shore*.29);
		double h = blend(strand,swale,ease((shore-4)/28.));
		if (bank<29) {
			double floor = SEA + Math.clamp(bank*.58,-8.,5.);
			h = Math.min(h,blend(floor,h,ease((bank-3)/26.)));
		}

		var row = bend(z);
		double track = Math.hypot(x-row.x,z-row.z);
		int dx = x-CX, dz = z-CZ;
		double radius = Math.hypot(dx,dz);
		if (radius<68) {
			double edge = impact(dx,dz);
			if (edge<60 && track>2.5) {
				var scar = crater(x,z,dx,dz,edge,h);
				if (track>9) return scar;
				h = scar.y;
			}
		}

		// The small cliff is sharply cut at the door, but breaks down in
		// short turf steps on both sides. Keep the full cave roof intact.
		int side = Math.abs(x-SHELTER.getX());
		if (side < 48 && z >= -492 && z <= -407) {
			int front = z-SHELTER.getZ();
			double rise = 87 + 4*line + 2*tuft + 4*mound((x-1533)/21.,(z+437)/23.);
			double shoulder = ease((46-side)/28.)*ease((z+492)/32.);
			shoulder *= 1-ease((x-1560)/5.)*(1-ease((bank+1)/6.));
			double face = 1-ease(front/(1+13*ease((side-4)/12.)));
			face *= 1-ease((x-1544)/9.)*ease(front/3.);
			h = blend(h,Math.max(h,rise),shoulder*face);
			if (front>0) {
				double apron = (1-ease((side-4)/8.))*(1-ease((front-6)/7.));
				h = blend(h,68,apron);
			}
		}
		if (track < 9) h = blend(row.y,h,ease((track-2)/7.));
		// West landing, bridge span and east landing. The water remains
		// navigable between the stone feet of the abutments.
		double spur = Math.hypot(Math.max(0,Math.max(1542-x,x-1590)),z-BRIDGE);
		if (spur < 5 && (x<=WEST_END || x>=EAST_END))
			h = blend(h,68,1-ease((spur-1)/4.));
		int y = (int)Math.round(h);
		if (track < 2.16 + tuft*.62 || spur < 1.66 + tuft*.48 && (x<=WEST_END || x>=EAST_END)) {
			Block worn = tuft > .56 ? COARSE_DIRT : line > .48 ? PACKED_MUD : DIRT_PATH;
			return new Site(y,worn,DIRT);
		}
		if (y < SEA) return new Site(y,bank<0 && tuft<.29 ? CLAY : GRAVEL,STONE,true);
		if (shore < 5+.9*line && y <= 66) return new Site(y,SAND,SANDSTONE);
		if (bank < 1.5 && y <= 65 && line<.32) return new Site(y,tuft<0 ? GRAVEL : COARSE_DIRT,DIRT);
		if (y > 82 && line + .45*tuft > .67) return new Site(y,STONE,ANDESITE);
		return new Site(y,GRASS_BLOCK,DIRT);
	}

	private static double impact(int a, int b) {
		double x = a+.16*b, z = b-.08*a;
		double rim = Math.hypot(.93*x,1.06*z) + 3.1*noise(a+43,b,11) + 1.2*noise(a,b-15,4);
		// The north face is nearly intact. A section of the south rim
		// sheared off and slid towards the hot floor.
		return rim + 6*mound((a+9)/21.,(b-30)/15.) - 5*mound((a-32)/14.,(b+8)/22.);
	}

	private static Site crater(int x, int z, int a, int b, double r, double original) {
		double split = noise(a+39,b-52,5), grain = noise(a-7,b+52,13);
		double fault = Math.abs(a + .46*b - 4 + 2*split);
		if (a>0) fault = Math.min(fault,Math.abs(b-.26*a-2+1.3*split));
		if (a<0 && b<0) fault = Math.min(fault,Math.abs(b-.47*a+2*grain));
		double hot = Math.hypot((a+8)*.72,b-2-.18*a)-5.3;
		hot = Math.min(hot,Math.hypot((a-14)*1.24,(b+6)*.62)-4.1);
		hot = Math.min(hot,Math.hypot((a+2)*1.4,(b-13)*.76)-3.1);
		hot = Math.min(hot,Math.hypot((a+16)*.62,b+3-.47*(a+16))-1.72);
		hot = Math.min(hot,Math.hypot((a-21)*.61,b-6-.31*(a-21))-1.17);
		hot += 1.4*split+grain+.94*noise(a+7,b,3);
		hot = Math.max(hot,1.84-Math.hypot(a+10,b+1));
		if (hot<=0) return new Site(52,LAVA,OBSIDIAN);

		// Two narrow benches interrupt the fall line. Weathering follows
		// the ledges, while three intersecting faults break their outline.
		double h = 53.2 + 4*ease((r-11)/10.) + 6*ease((r-21)/5.)
				+ 7*ease((r-29)/3.) + 6*ease((r-34)/3.) + 9*ease((r-39)/6.);
		h += (3*grain+1.1*split)*ease(r/21.) + 4*mound((a-11)/33.,(b+33)/21.);
		h -= 12*mound((a+12)/19.,(b-34)/23.);
		h -= (1-ease(fault/2.7))*Math.min(7,r*.23);
		h = blend(h,original,ease((r-46)/14.));

		// A rock brow for the mine entrance, and a slumped fan of scree below.
		if (x>=1653 && x<=1683 && z>=-526 && z<=-495) {
			double width = 1-ease((Math.abs(x-1666)-5)/8.);
			if (z<=-508) h = blend(h,Math.max(h,81+grain*4),width*ease((z+526)/9.));
			else h = blend(h,64-Math.floor((z+507)*.44),width*ease((-495-z)/7.));
		}
		int y = Math.max(52,(int)Math.round(h));
		if (r>45 && y<SEA) return new Site(y,GRAVEL,STONE,true);
		if (hot<2.3) return new Site(Math.min(y,53),hot<.73 ? OBSIDIAN : split>.14 ? MAGMA_BLOCK : BASALT,BLACKSTONE);
		if (fault<1.25 && r<47) return new Site(y,r<20 && split<.3 ? MAGMA_BLOCK : SMOOTH_BASALT,BLACKSTONE);
		if (r<17+grain*4) return new Site(y,split<-.13 ? BLACKSTONE : SMOOTH_BASALT,BASALT);
		if (r<25+split*3) return new Site(y,grain>0 ? TUFF : ANDESITE,TUFF);
		double turf = r+4*grain+2*split;
		if (turf>54) return new Site(y,GRASS_BLOCK,DIRT);
		if (turf>49) return new Site(y,grain<-.08 ? COARSE_DIRT : MOSS_BLOCK,DIRT);
		if (turf>35 && grain>.42 && fault>2) return new Site(y,MOSS_BLOCK,ANDESITE);
		Block band = stone(x,y,z,grain);
		return new Site(y,r<30 && split<.14 ? GRAVEL : band,band);
	}

	private static Block stone(int x,int y,int z,double vein) {
		double bed = y + .17*(x-CX) + .27*(z-CZ) + vein*4;
		if (bed>57 && bed<64 || bed>76 && bed<80.5) return GRANITE;
		if (bed>66 && bed<67.5) return DIORITE;
		if (bed<52 || vein<-.42) return TUFF;
		return vein>.23 ? ANDESITE : STONE;
	}

	static boolean shore(RealmLandscape land,int x,int z) {
		var site = terrain(x,z);
		if (site == null) return false;
		int y = site.y;
		land.put(x,-32,z,BEDROCK);
		if (!site.water && site.subsoil != SANDSTONE && site.subsoil != DIRT) {
			land.fill(x,z,-31,y-11,STONE);
			double seam = noise(x-CX-7,z-CZ+52,13);
			for (int h=y-10; h<y-1; h++) land.put(x,h,z,stone(x,h,z,seam));
			land.put(x,y-1,z,site.subsoil);
		} else {
			land.fill(x,z,-31,y-3,STONE);
			land.fill(x,z,y-2,y-1,site.subsoil);
		}
		// A low riser on the downhill side lets walkers follow the track
		// without jumping. Keep the worn, irregular shoulders uncovered.
		if (site.skin == DIRT_PATH || site.skin == COARSE_DIRT || site.skin == PACKED_MUD) {
			var row = bend(z);
			if (z == row.z && Math.abs(x-row.x)<=1 && (bend(z-1).y>y || bend(z+1).y>y)) {
				land.put(x,y,z,PACKED_MUD);
				land.put(x,y+1,z,z < -435 ? MUD_BRICK_SLAB : SANDSTONE_SLAB);
				return true;
			}
		}
		land.put(x,y,z,site.skin);
		if (site.water) land.fill(x,z,y+1,SEA,WATER);
		if (site.skin == GRASS_BLOCK) meadow(land,x,y,z);
		return true;
	}

	private static void meadow(RealmLandscape land,int x,int y,int z) {
		if (x>=1524 && x<=1560 && z>=-460 && z<=-417) return;
		double drift = noise(x+73,z,11) + .6*noise(x,z-44,4);
		if (drift > .73 && noise(x+z,z-x,3) > -.32) land.put(x,y+1,z,SHORT_GRASS);
	}

	static void paint(RealmLandscape land) {
		if (land.minX+15 < 1388 || land.minX > 1828 || land.minZ+15 < -620 || land.minZ > -300) return;
		var c = new KingdomCanvas(4,land.minX,land.minZ,land::state);
		if (c.near(WEST_END,-421,EAST_END,-417)) CoastRemains.crossing(c);
		BeaconShelter.paint(land);
		if (c.near(1655,-526,1682,-496)) CoastRemains.mine(c);
		if (c.near(1608,-531,1713,-417)) CoastRemains.remains(c);
		if (c.near(1614,-376,1636,-352)) CoastRemains.oak(c);
		flowers(c);
	}

	private static final int[][] TULIPS = {
		{1579,-346},{1580,-347},{1603,-360},{1614,-366},{1615,-364},
		{1594,-383},{1593,-384},{1580,-402},{1598,-410},{1599,-411},
		{1532,-417},{1533,-416},{1549,-416},{1492,-408},{1641,-378}
	};

	private static void flowers(KingdomCanvas c) {
		for (var point : TULIPS) {
			int x=point[0], z=point[1];
			if (!c.near(x,z,x,z)) continue;
			var site=terrain(x,z);
			if (site!=null && site.skin==GRASS_BLOCK) c.put(x,site.y+1,z,WHITE_TULIP);
		}
	}
}
