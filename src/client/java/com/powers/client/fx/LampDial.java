package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.force.LivingForceBlock;
import com.powers.force.LivingForceKind;
import com.powers.network.MagicFxPackets.MagicFxPayload;
import com.powers.realm.LampTrack;
import com.powers.realm.LampTrack.Mark;
import com.powers.realm.worldgen.RealmAtlas;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.powers.realm.LampTrack.point;

/** A single clock shadow for the reader. Nothing changes a block, its light or its collision. */
final class LampDial {
	private static final int BRONZE=0x71371a, GOLD=0xdf9220, INK=0x264453;
	private static LampDial active;
	private static final RenderStateDataKey<Face> DIAL=RenderStateDataKey.create();
	private record Face(List<Tile> tiles,int alpha) {}
	private final ClientLevel level;
	private final List<Tile> tiles;
	private int ticks=LampTrack.DURATION;

	private record Facet(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int rgb) {}
	private record Tile(BlockPos floor,List<Facet> facets) {}

	private LampDial(ClientLevel level,List<Tile> tiles) {
		this.level=level;
		this.tiles=tiles;
	}

	static void read(Minecraft mc,MagicFxPayload cue) {
		if (mc.level==null || mc.player==null || RealmAtlas.of(mc.level)!=RealmAtlas.LIGHT) return;
		var marks=LampTrack.lay(mc.player.getX(),mc.player.getZ(),cue.x(),cue.z());
		var tiles=new ArrayList<Tile>(marks.size());
		for (var m: marks) {
			var floor=BlockPos.containing(m.x(),64,m.z());
			if (onLight(mc.level,floor)) tiles.add(new Tile(floor,carve(m)));
		}
		active=tiles.isEmpty()?null:new LampDial(mc.level,List.copyOf(tiles));
	}

	private static boolean onLight(ClientLevel level,BlockPos floor) {
		return level.hasChunk(floor.getX()>>4,floor.getZ()>>4)
				&& level.getBlockState(floor)==LivingForceBlock.terrain(LivingForceKind.PURE_LIGHT)
				&& level.getBlockState(floor.above()).isAir();
	}

	static void tick(Minecraft mc) {
		if (active!=null && (mc.level!=active.level || mc.player==null || !mc.player.isAlive()
				|| !mc.player.getMainHandItem().is(Items.CLOCK) || --active.ticks<=0)) active=null;
	}

	static void initialize() {
		LevelExtractionEvents.END_EXTRACTION.register(context -> {
			if (RealmAtlas.of(context.level())!=RealmAtlas.LIGHT) return;
			var frame=context.levelState();
			var camera=frame.cameraRenderState;
			if (camera==null || camera.pos==null || camera.isPanoramicMode) return;
			// Without skylight the vanilla band below the white disc goes black when facing south.
			var fog=camera.fogData;
			if (fog!=null && camera.fogType==FogType.NONE && !fog.shouldCreateBossFog && fog.environmentalEnd>=76) {
				fog.color.x=1;
				fog.color.y=.91f;
				fog.color.z=.74f;
			}
			var dial=active;
			if (dial==null || dial.level!=context.level() || camera.pos.y<65 || camera.pos.y>105) return;
			var visible=new ArrayList<Tile>(dial.tiles.size());
			for (var tile:dial.tiles) if (onLight(dial.level,tile.floor)) visible.add(tile);
			if (!visible.isEmpty()) frame.setData(DIAL,new Face(visible,Math.min(226,16*dial.ticks)));
		});
	}

	static void submit(LevelRenderState frame,SubmitNodeCollector submit,Vec3 eye) {
		var dial=frame.getData(DIAL);
		if (dial==null) return;
		submit.submitCustomGeometry(new PoseStack(),RenderTypes.debugQuads(),(ignored,out)->{
			for (var tile:dial.tiles) for (var f:tile.facets) {
				int color=f.rgb | dial.alpha<<24;
				vertex(out,eye,f.a,color);
				vertex(out,eye,f.b,color);
				vertex(out,eye,f.c,color);
				vertex(out,eye,f.d,color);
			}
		});
	}

	private static void vertex(VertexConsumer out,Vec3 eye,Vec3 v,int color) {
		out.addVertex((float)(v.x-eye.x),(float)(v.y-eye.y),(float)(v.z-eye.z)).setColor(color);
	}

	private static List<Facet> carve(Mark m) {
		var faces=new ArrayList<Facet>(8);
		if (m.arrow()) {
			for (int side=-1;side<=1;side+=2) {
				var tip=point(m,.54,0);
				var shoulder=point(m,-.17,side*.38);
				var tail=point(m,-.39,side*.38);
				var notch=point(m,.26,0);
				if (side>0) faces.add(new Facet(tip,shoulder,tail,notch,BRONZE));
				else faces.add(new Facet(tip,notch,tail,shoulder,GOLD));
			}
			diamond(faces,m,-.26,.29,.10,INK);
		} else if (m.hour()==12) {
			diamond(faces,m,0,.89,.55,INK);
			for (int i=-1;i<=1;i+=2) diamond(faces,m,i*1.24,.29,.11,GOLD);
			// The thin hand stands clear of the floor so the destination reads at eye level.
			for (int side=-1;side<=1;side+=2) {
				var foot=point(m,0,0);
				var wing=point(m,0,side*.26).add(0,1.42,0);
				var top=foot.add(0,2.16,0);
				var waist=foot.add(0,1.56,0);
				int tint=side<0?BRONZE:GOLD;
				faces.add(new Facet(foot,wing,top,waist,tint));
				faces.add(new Facet(foot,waist,top,wing,tint));
			}
		} else {
			boolean cardinal=m.hour()%3==0;
			diamond(faces,m,0,cardinal?.61:.32,cardinal?.19:.11,cardinal?INK:BRONZE);
			if (cardinal) diamond(faces,m,-.92,.2,.11,GOLD);
		}
		return List.copyOf(faces);
	}

	private static void diamond(List<Facet> faces, Mark m,double centre,double length,double width,int color) {
		faces.add(new Facet(point(m,centre+length,0),point(m,centre,width),
				point(m,centre-length,0),point(m,centre,-width),color));
	}
}
