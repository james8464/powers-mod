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
import static net.minecraft.world.level.block.Blocks.GLASS;
import static net.minecraft.world.level.block.Blocks.LODESTONE;
import static net.minecraft.world.level.block.Blocks.QUARTZ_BRICKS;
import static net.minecraft.world.level.block.Blocks.SEA_LANTERN;
import static net.minecraft.world.level.block.Blocks.STAINED_GLASS;

/** The ferries meet around the arrival platform. The eighth gate leads back to Heartway. */
final class PrismCourt {
	private static final Block[] BAND = {CONCRETE.red(), CONCRETE.orange(), CONCRETE.yellow(),
			CONCRETE.lime(), CONCRETE.lightBlue(), CONCRETE.blue(), CONCRETE.purple(), QUARTZ_BRICKS};
	private static final Block[] LENS = {STAINED_GLASS.red(), STAINED_GLASS.orange(), STAINED_GLASS.yellow(),
			STAINED_GLASS.lime(), STAINED_GLASS.lightBlue(), STAINED_GLASS.blue(), STAINED_GLASS.purple(), GLASS};

	private PrismCourt() {}

	static void paint(KingdomCanvas c) {
		if (!c.near(-80,-80,80,80)) return;
		HearthVillage.paint(c, BAND);
		court(c,false);
		FoldCellar.paint(c);
	}

	static void refuge(KingdomCanvas c) {
		if (!c.near(-69,-69,69,69)) return;
		HearthVillage.paths(c,BAND,true);
		court(c,true);
	}

	private static void court(KingdomCanvas c,boolean buried) {
		gallery(c);
		FerryArcade.paint(c);
		FerryArches.jewels(c,BAND,LENS);
		if (c.near(-37,-37,37,37)) HubPlatform.paint(c);
		if (!buried) CrystalTreasury.paint(c);
		for (var k : ColourKingdom.ALL) landing(c,k.gateX(),k.gateZ(),BAND[k.ordinal()]);
		landing(c,0,52,BAND[7]);
		HubWood.paint(c,!buried);
		if (!buried) {
			LastFerryman.paint(c);
			LensVault.paint(c);
			LightBench.paint(c);
			PrismBench.paint(c);
		}
		FerryLift.paint(c);
		FerryAqueduct.paint(c);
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
			double angle=(spoke-gate)*41.6;
			int offset=(int)Math.round(angle);
			int u=Math.abs(offset), d=(int)Math.floor(r)-49;
			int spring=vault(u);
			if (u<=8 && (d==5 || d==6)) {
				// Leave two slices for the portal plane where the oblique arches cross chunks.
				portal(c,x,z,hue,Math.abs(x)>Math.abs(z)?Direction.Axis.Z:Direction.Axis.X,spring-2,u==8);
			}
			PrismRelief.carve(c,x,z,offset,d,spring,hue,BAND[hue],LENS[hue]);
			FerryArches.face(c,x,z,u,d,spring-2,BAND[hue]);
		}
	}

	private static int vault(int u) {
		return 24-Math.max(0,u-1)/2-Math.max(0,u-3)-Math.max(0,u-6);
	}

	private static final Block PORTAL=BuiltInRegistries.BLOCK
			.getOptional(Identifier.fromNamespaceAndPath("powers","kingdom_portal")).orElse(Blocks.NETHER_PORTAL);

	static void portal(KingdomCanvas c,int x,int z,int hue,Direction.Axis axis,int top,boolean edge) {
		var state=PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS,axis);
		if (PORTAL instanceof KingdomPortalBlock) state=state.setValue(KingdomPortalBlock.HUE,hue);
		c.put(x,0,z,Blocks.OBSIDIAN);
		for (int y=1;y<=top;y++) {
			if (edge || y==top) c.put(x,y,z,Blocks.OBSIDIAN);
			else c.state(x,y,z,state);
		}
	}

	static void gate(KingdomCanvas c,int x,int z) {
		if (!c.near(x-10,z-5,x+10,z+5)) return;
		HomewardGate.build(c.finished(),x,z);
		for (int u=-5;u<=5;u++) {
			int a=Math.abs(u), top=13-Math.max(0,a-1)-Math.max(0,a-4);
			portal(c,x+u,z+2,c.index,Direction.Axis.X,top,a==5);
		}
	}
}
