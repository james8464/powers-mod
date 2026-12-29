package com.powers.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.powers.PowersItems;
import com.powers.realm.ChamberGifts;
import com.powers.realm.ColourKingdom;
import com.powers.realm.KingdomAnswers;
import com.powers.realm.worldgen.CrystalTreasury;
import com.powers.realm.worldgen.FerryStand;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;

/** Project the actual obtainable item above the glass. No drop, display entity or chunk ticket. */
final class SuspendedCrystal {
	private static final Identifier MIDDLE = Identifier.fromNamespaceAndPath("powers","middleworld");
	private static final RenderStateDataKey<List<View>> VIEW = RenderStateDataKey.create();
	private record View(ItemStackRenderState item, double x, double y, double z, float turn,
			BlockModelRenderState mount,int light) {
		View(ItemStackRenderState item,double x,double y,double z,float turn) {
			this(item,x,y,z,turn,null,0xf000f0);
		}
	}

	private SuspendedCrystal() {}

	static void initialize() {
		LevelExtractionEvents.END_EXTRACTION.register(SuspendedCrystal::extract);
		LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
			var views = ctx.levelState().getData(VIEW);
			if (views == null) return;
			var pose = new PoseStack();
			for (var view:views) {
				pose.pushPose();
				pose.translate(view.x,view.y,view.z);
				pose.rotateDegrees(Axis.YP,view.turn);
				if (view.mount!=null) {
					pose.pushPose();
					pose.translate(-.5F,-.5F,-.5F);
					view.mount.submitWithZOffset(pose,ctx.submitNodeCollector(),view.light,OverlayTexture.NO_OVERLAY,0);
					pose.popPose();
					pose.translate(0,0,.4375F);
					pose.scale(.56F,.56F,.56F);
				} else pose.scale(.86F,.86F,.86F);
				if (view.item!=null) view.item.submit(pose,ctx.submitNodeCollector(),0xf000f0,OverlayTexture.NO_OVERLAY,0);
				pose.popPose();
			}
		});
	}

	private static boolean carries(net.minecraft.world.entity.player.Player viewer,Item stone) {
		if (viewer.getOffhandItem().is(stone)) return true;
		var pack=viewer.getInventory().getNonEquipmentItems();
		for (int i=0;i<pack.size();i++) if (pack.get(i).is(stone)) return true;
		return false;
	}

	private static void extract(LevelExtractionContext ctx) {
		var level = ctx.level();
		if (!MIDDLE.equals(level.dimension().identifier())) return;
		var frame = ctx.levelState();
		var camera = frame.cameraRenderState;
		if (camera == null || camera.pos == null || camera.isPanoramicMode) return;
		var eye = camera.pos;
		if (FerryStand.socket(ColourKingdom.GREEN).distToCenterSqr(eye)<24*24) {
			outdoor(ctx,eye);
			return;
		}
		var desk=CrystalTreasury.DESK;
		if (eye.distanceToSqr(desk.getX()+.5,desk.getY()+1.5,desk.getZ()+.5)<14*14) {
			// Show only what the local viewer currently carries. No shared frames to loot or update.
			var client=Minecraft.getInstance();
			var player=client.player;
			if (player==null || player.isSpectator() || eye.z>=desk.getZ()+2
					|| !level.hasChunk(desk.getX()>>4,desk.getZ()>>4)
					|| !level.getBlockState(desk).is(CrystalTreasury.COUNTER)) return;
			List<View> items=null;
			for (var k:ColourKingdom.ALL) {
				var stone=KingdomAnswers.stone(k);
				if (!carries(player,stone)) continue;
				var pos=CrystalTreasury.socket(k);
				if (!level.hasChunk(pos.getX()>>4,pos.getZ()>>4)
						|| !level.getBlockState(pos).is(CrystalTreasury.lens(k)) || !level.getBlockState(pos.north()).isAir()) continue;
				var item=new ItemStackRenderState();
				client.getItemModelResolver().updateForTopItem(item,stone.getDefaultInstance(),ItemDisplayContext.FIXED,level,null,0);
				if (items==null) items=new ArrayList<>(7);
				items.add(new View(item,pos.getX()+.5-eye.x,pos.getY()+.5-eye.y,pos.getZ()-.05-eye.z,180));
			}
			if (items!=null) frame.setData(VIEW,items);
			return;
		}
		boolean red = eye.x < 0;
		BlockPos p = red ? ChamberGifts.RED : ChamberGifts.ORANGE;
		if (eye.distanceToSqr(p.getX()+.5,p.getY()+2.5,p.getZ()+.5) > 32*32
				|| !level.hasChunk(p.getX()>>4,p.getZ()>>4) || !level.getBlockState(p).is(Blocks.LODESTONE)
				|| !level.getBlockState(p.above()).is(red ? Blocks.STAINED_GLASS.red() : Blocks.STAINED_GLASS.orange())
				|| !level.getBlockState(p.above(2)).isAir()) return;
		var client = Minecraft.getInstance();
		var item = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(item,
				(red ? PowersItems.RED_CRYSTAL : PowersItems.ORANGE_CRYSTAL).getDefaultInstance(),
				ItemDisplayContext.FIXED,level,null,0);
		double t = FxAccessibility.reducedMotion(client) ? 0 : (level.getGameTime()%240) + camera.cameraEntityPartialTicks;
		frame.setData(VIEW,List.of(new View(item,p.getX()+.5-eye.x,p.getY()+2.5-eye.y+.045*Math.sin(t*Math.PI/40),
				p.getZ()+.5-eye.z,(red ? 0 : 90) + 1.5F*(float)t)));
	}

	// Use one vanilla frame model for the whole row. Each visitor resolves only their carried crystals.
	private static void outdoor(LevelExtractionContext ctx,net.minecraft.world.phys.Vec3 eye) {
		var client=Minecraft.getInstance();
		var level=ctx.level();
		var player=client.player;
		if (player==null) return;
		List<View> cases=null;
		BlockModelRenderState frame=null;
		for (var k:ColourKingdom.ALL) {
			var pos=FerryStand.socket(k);
			var face=FerryStand.face(k);
			var front=pos.relative(face);
			double dx=front.getX()+.5-eye.x,dz=front.getZ()+.5-eye.z;
			if (dx*face.getStepX()+dz*face.getStepZ()>.43 || !FerryStand.intact(level,k)
					|| !level.hasChunk(front.getX()>>4,front.getZ()>>4) || !level.getBlockState(front).isAir()) continue;
			if (cases==null) {
				cases=new ArrayList<>(7);
				frame=new BlockModelRenderState();
				new BlockModelResolver(client.getModelManager()).updateForItemFrame(frame,false,false);
			}
			ItemStackRenderState item=null;
			var stone=KingdomAnswers.stone(k);
			if (!player.isSpectator() && carries(player,stone)) {
				item=new ItemStackRenderState();
				client.getItemModelResolver().updateForTopItem(item,stone.getDefaultInstance(),ItemDisplayContext.FIXED,level,null,0);
			}
			int light=net.minecraft.util.LightCoordsUtil.getLightCoords(level,front);
			cases.add(new View(item,dx,front.getY()+.5-eye.y,dz,180-face.toYRot(),frame,light));
		}
		if (cases!=null) ctx.levelState().setData(VIEW,cases);
	}
}
