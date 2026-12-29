package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.powers.KingdomPortalBlock;
import com.powers.PowersBlocks;
import com.powers.PowersMod;
import com.powers.realm.ColourKingdom;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadTransform;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelSubmitContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static com.powers.realm.ColourKingdom.HUB_X;
import static com.powers.realm.ColourKingdom.HUB_Z;

/** The original animated model stays in the terrain mesh as a faint veil.
 * Only an approaching traveller draws the rising colour. No world writes or remeshing. */
final class HubPortalWake {
	private static final Arch[] ARCHES = arches();
	private static volatile boolean middle;
	private static int cursor;

	private HubPortalWake() {}

	static void initialize() {
		ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, bake) ->
				bake.state().is(PowersBlocks.KINGDOM_PORTAL) ? new Veil(model) : model));
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
			middle = level != null && level.dimension().identifier().equals(PowersMod.id("middleworld"));
			cursor = 0;
			for (var arch : ARCHES) arch.reset();
		});
		ClientTickEvents.END_LEVEL_TICK.register(HubPortalWake::tick);
		LevelRenderEvents.COLLECT_SUBMITS.register(HubPortalWake::draw);
	}

	// Called by terrain workers. Never read live entities, chunks or camera state here.
	private static final class Veil extends WrapperBlockStateModel {
		private static final QuadTransform HAZE = quad -> {
			for (int i=0; i<4; i++) quad.color(i, (quad.color(i) & 0xffffff) | 0x0d000000);
			return true;
		};

		Veil(BlockStateModel original) { super(original); }

		@Override public Object createGeometryKey(BlockAndTintGetter view, BlockPos pos, BlockState state, RandomSource random) {
			return middle && panel(pos.getX(),pos.getY(),pos.getZ(),state.getValue(KingdomPortalBlock.HUE))
					? null : super.createGeometryKey(view,pos,state,random);
		}

		@Override public void emitQuads(QuadEmitter out, BlockAndTintGetter view, BlockPos pos, BlockState state,
				RandomSource random, Predicate<Direction> cull) {
			boolean veil = middle && panel(pos.getX(), pos.getY(), pos.getZ(), state.getValue(KingdomPortalBlock.HUE));
			if (veil) out.pushTransform(HAZE);
			try {
				super.emitQuads(out,view,pos,state,random,cull);
			} finally {
				if (veil) out.popTransform();
			}
		}
	}

	// PrismCourt's two concentric slices include the stair-stepped diagonal portals.
	private static boolean ring(int x,int z) {
		int r = x*x + z*z;
		return r >= 54*54 && r < 56*56;
	}

	static boolean panel(int x,int y,int z,int hue) {
		var a = ARCHES[hue];
		return y>=65 && y<=85 && Math.abs(x-a.x)<=8 && Math.abs(z-a.z)<=8 && ring(x-HUB_X,z-HUB_Z);
	}

	private static Arch[] arches() {
		Arch[] arches = new Arch[8];
		for (var city : ColourKingdom.ALL) arches[city.ordinal()] = new Arch(city.gateX(),city.gateZ(),city.id());
		arches[7] = new Arch(0,52,"white");
		return arches;
	}

	// Unroll each side of the arch along its own tangent. At a stair corner the block
	// normal changes, but the two faces must share an atlas edge and the same tiny lift.
	static List<Face> strips(int dx,int dz) {
		var faces=new ArrayList<Face>();
		for (int u=dx-8;u<=dx+8;u++) for (int v=dz-8;v<=dz+8;v++) {
			if (!ring(u,v)) continue;
			for (Direction side:Direction.Plane.HORIZONTAL) {
				int nx=side.getStepX(),nz=side.getStepZ();
				if (ring(u+nx,v+nz)) continue;
				int outward=Integer.signum(nx*dx+nz*dz);
				int sx=outward*Integer.signum(dx),sz=outward*Integer.signum(dz);
				// U runs from this corner to (x0+nz, z0-nx), one strip even at a bend.
				int x0=u+(1+nx-nz)/2,z0=v+(1+nz+nx)/2;
				faces.add(new Face(HUB_X+u,HUB_Z+v,nx,nz,sx,sz,x0*sz-z0*sx,Math.abs(u*dz-v*dx)*.007f));
			}
		}
		return faces;
	}

	private static final class Arch {
		final int x,z;
		final Identifier ebb,flood;
		final List<Face> faces;
		int linger;
		float last,fill;
		int[] mask;

		Arch(int dx,int dz,String colour) {
			x=HUB_X+dx;
			z=HUB_Z+dz;
			ebb=PowersMod.id("block/kingdom_portal_"+colour+"_ebb");
			flood=PowersMod.id("block/kingdom_portal_"+colour+"_flood");
			faces=strips(dx,dz);
		}

		void reset() { linger=0; last=fill=0; mask=null; }

		// A brief veil of coloured dust as the last traveller leaves. Sample only real portal cells.
		void dissolve(ClientLevel level,int hue) {
			var client=Minecraft.getInstance();
			if (FxAccessibility.reducedMotion(client)) return;
			int colour=hue==7?0xfff3d9:ColourKingdom.ALL.get(hue).colour();
			var dust=new DustParticleOptions(colour,1.15f);
			var random=RandomSource.create(level.getGameTime()+hue);
			for (int n=(int)(64*FxAccessibility.effectScale(client));n>0;n--) {
				int i=random.nextInt(mask.length);
				int bits=mask[i];
				if (bits==0) continue;
				for (int j=random.nextInt(Integer.bitCount(bits));j>0;j--) bits&=bits-1;
				var f=faces.get(i);
				double t=random.nextDouble()-.5;
				level.addParticle(dust,f.x+.5+f.nx*.55-t*f.nz,65+Integer.numberOfTrailingZeros(bits)+random.nextDouble(),
						f.z+.5+f.nz*.55+t*f.nx,f.nx*.03,.015,f.nz*.03);
			}
		}

		// Read only loaded, outward-facing columns at an awake doorway. The submit callback
		// owns an immutable snapshot, so it never queries a departed level or a live chunk.
		int[] capture(ClientLevel level,int hue) {
			int[] bits = new int[faces.size()];
			var pos = new BlockPos.MutableBlockPos();
			for (int i=0;i<bits.length;i++) {
				var f=faces.get(i);
				if (i>0 && f.x==faces.get(i-1).x && f.z==faces.get(i-1).z) {
					bits[i]=bits[i-1];
					continue;
				}
				if (!level.hasChunk(f.x>>4,f.z>>4)) continue;
				var chunk=level.getChunkAt(pos.set(f.x,65,f.z));
				for (int y=65;y<=85;y++) {
					var state=chunk.getBlockState(pos.setY(y));
					if (state.is(PowersBlocks.KINGDOM_PORTAL) && state.getValue(KingdomPortalBlock.HUE)==hue)
						bits[i]|=1<<(y-65);
				}
			}
			return bits;
		}
	}

	private static void tick(ClientLevel level) {
		if (!middle) return;
		var self = Minecraft.getInstance().player;
		if (self==null || Math.abs(self.getX()-HUB_X)>224 || Math.abs(self.getZ()-HUB_Z)>224) {
			for (var a:ARCHES) if (a.mask!=null) a.reset();
			return;
		}
		// Always include the local runner. Rotate the rest on crowded servers.
		approach(self);
		var players=level.players();
		for (int i=0;i<Math.min(64,players.size());i++) {
			if (cursor>=players.size()) cursor=0;
			var p=players.get(cursor++);
			if (p!=self && !p.isInvisibleTo(self)) approach(p);
		}
		for (int i=0;i<ARCHES.length;i++) {
			var a=ARCHES[i];
			a.last=a.fill;
			a.fill=Math.clamp(a.fill+(a.linger>0 ? .10f : -.075f),0f,1f);
			if (a.linger>0) a.linger--;
			if (a.last>=.5f && a.fill<.5f && a.mask!=null) a.dissolve(level,i);
			if (a.fill==0 && a.last==0) a.mask=null;
			else if (a.mask==null || (level.getGameTime()+i)%4==0) a.mask=a.capture(level,i);
		}
	}

	private static void approach(Player p) {
		if (!p.isAlive() || p.isSpectator()) return;
		int hue=nearby(p.getX(),p.getY(),p.getZ());
		if (hue>=0) ARCHES[hue].linger=8;
	}

	static int nearby(double x,double y,double z) {
		if (y<63 || y>69) return -1;
		for (int i=0;i<ARCHES.length;i++) {
			double dx=x-ARCHES[i].x-.5,dz=z-ARCHES[i].z-.5;
			if (dx*dx+dz*dz<=12*12) return i;
		}
		return -1;
	}

	private static void draw(LevelSubmitContext context) {
		if (!middle) return;
		var client=Minecraft.getInstance();
		var eye=context.levelState().cameraRenderState.pos;
		for (var a:ARCHES) {
			int[] bits=a.mask;
			if (bits==null || eye.distanceToSqr(a.x,72,a.z)>144*144) continue;
			var atlas=client.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
			var ebb=atlas.getSprite(a.ebb);
			var flood=atlas.getSprite(a.flood);
			float t=client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			float fill=a.last+(a.fill-a.last)*t;
			boolean still=FxAccessibility.reducedMotion(client);
			context.submitNodeCollector().submitCustomGeometry(new PoseStack(), RenderTypes.translucentMovingBlock(), (pose,out) -> {
				for (int i=0;i<bits.length;i++) if (bits[i]!=0)
					a.faces.get(i).draw(out,eye,bits[i],fill,still,ebb,flood);
			});
		}
	}

	// Each strip rides just outside the faint model. Keep complete cells in their
	// original shape and soften only the front of the rising tide.
	record Face(int x,int z,int nx,int nz,int sx,int sz,int column,float delay) {
		void draw(VertexConsumer out,Vec3 eye,int bits,float fill,boolean still,TextureAtlasSprite ebb,TextureAtlasSprite flood) {
			double cx=x+.5-eye.x+nx*.5+sx*.002,cz=z+.5-eye.z+nz*.5+sz*.002;
			if (cx*nx+cz*nz>=0) return;
			float x0=(float)(cx-nz*.5),x1=(float)(cx+nz*.5),z0=(float)(cz+nx*.5),z1=(float)(cz-nx*.5);
			for (int y=0;bits!=0;y++,bits>>>=1) {
				if ((bits&1)==0) continue;
				float rise=fill*26-delay-y;
				if (!still && rise<=0) break;
				int low=colour(still ? fill : rise*.5f), high=colour(still ? fill : (rise-1)*.5f);
				var s=(((column>>2)^(y>>2))&1)==0 ? ebb : flood;
				float du=(s.getU1()-s.getU0())*.25f, dv=(s.getV1()-s.getV0())*.25f;
				float u=s.getU0()+du*(column&3), v=s.getV1()-dv*(y&3);
				float b=(float)(65+y-eye.y);
				vertex(out,x0,b,z0,low,u,v);
				vertex(out,x1,b,z1,low,u+du,v);
				vertex(out,x1,b+1,z1,high,u+du,v-dv);
				vertex(out,x0,b+1,z0,high,u,v-dv);
			}
		}

		private static int colour(float opacity) {
			return ((int)(204*Math.clamp(opacity,0f,1f))<<24)|0xffffff;
		}

		private void vertex(VertexConsumer out,float x,float y,float z,int argb,float u,float v) {
			out.addVertex(x,y,z).setColor(argb).setUv(u,v).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(nx,0,nz);
		}
	}
}
