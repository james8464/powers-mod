package com.powers.client;

import com.powers.PowersMod;
import com.powers.entity.KingdomDefender;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** The same hammered metal as the realm figures. A watch can be identified by its helm even in silhouette. */
final class KingdomDefenderRenderer extends MobRenderer<KingdomDefender, KingdomDefenderRenderer.State,
		KingdomDefenderRenderer.Model> {
	private static final Identifier METAL = PowersMod.id("textures/entity/realm_metals.png");

	KingdomDefenderRenderer(EntityRendererProvider.Context context) {
		super(context, new Model(), .46F);
	}

	static final class State extends HumanoidRenderState {
		int kingdom;
		int tint;
	}

	@Override public State createRenderState() { return new State(); }
	@Override public Identifier getTextureLocation(State state) { return METAL; }
	@Override protected int getModelTint(State state) { return state.tint; }

	@Override
	public void extractRenderState(KingdomDefender entity, State state, float partial) {
		super.extractRenderState(entity, state, partial);
		HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partial, itemModelResolver);
		state.kingdom = entity.kingdom().ordinal();
		state.tint = 0xFF000000 | entity.kingdom().colour();
	}

	static final class Model extends HumanoidModel<State> {
		private final ModelPart[] crests = new ModelPart[7];

		Model() {
			super(bake());
			for (int i = 0; i < crests.length; i++) crests[i] = head.getChild("crest_" + i);
		}

		@Override public void setupAnim(State state) {
			super.setupAnim(state);
			for (int i = 0; i < crests.length; i++) crests[i].visible = state.kingdom == i;
		}

		private static ModelPart bake() {
			var mesh = new MeshDefinition();
			var root = mesh.getRoot();
			var helm = plate(3, -3.89F, -7.8F, -3.85F, 7.78F, 7.8F, 7.7F);
			add(helm, 6, -4.1F, -8.1F, -4.12F, 8.2F, 3.3F, 8.24F);
			add(helm, 0, -3.84F, -4.78F, -4.02F, 7.68F, 2.1F, .3F);
			add(helm, 5, -3.3F, -2.7F, -4.12F, 6.6F, 2.8F, .6F);
			add(helm, 7, -.44F, -6.1F, -4.33F, .88F, 4.9F, .4F);
			for (int s : new int[]{-1, 1}) {
				add(helm, 7, s * 1.9F - .94F, -4.3F, -4.08F, 1.88F, .87F, .3F);
				add(helm, 4, s * 3.66F - .51F, -4.7F, -4.15F, 1.02F, 4.85F, 5.5F);
			}
			var head = root.addOrReplaceChild("head", helm, PartPose.ZERO);
			head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

			// Red plume, orange hammer bar, yellow rays, green antlers, blue fins, indigo veil, violet crown.
			var crest = new CubeListBuilder[7];
			for (int i = 0; i < crest.length; i++) crest[i] = CubeListBuilder.create();
			add(crest[0], 5, -1, -10, -3.4F, 2, 2, 8);
			add(crest[0], 7, -.65F, -11, -.5F, 1.3F, 2, 6);
			add(crest[1], 5, -5, -8.85F, -4.4F, 10, 1.6F, 2);
			add(crest[2], 7, -.52F, -11.6F, -3.5F, 1.04F, 4, 1);
			add(crest[5], 2, -4, -6.5F, 3.81F, 8, 8, .6F);
			add(crest[6], 6, -4.2F, -8.8F, -4.22F, 8.4F, 1.55F, 8.44F);
			add(crest[6], 7, -.88F, -10.3F, -4.3F, 1.76F, 2, 1);
			for (int s : new int[]{-1, 1}) {
				add(crest[1], 7, s * 4.7F - 1, -9.6F, -4.6F, 2, 3, 3);
				add(crest[2], 7, s * 2.5F - .5F, -10.4F, -3.6F, 1, 3, 1);
				add(crest[3], 4, s * 4.1F - .62F, -10.3F, -.8F, 1.24F, 5, 1.6F);
				add(crest[3], 6, s * 5.1F - 1, -10, -.75F, 2, 1, 1.5F);
				add(crest[3], 7, s * 5.8F - .5F, -11.65F, -.5F, 1, 2.1F, 1);
				add(crest[4], 6, s * 4.08F - .58F, -7.35F, -1, 1.16F, 3, 6);
				add(crest[4], 7, s * 4.2F - .5F, -8.75F, 2, 1, 2, 5);
				add(crest[5], 6, s * 4.1F - .6F, -6, -2, 1.2F, 8, 1.3F);
				add(crest[6], 6, s * 3.75F - .64F, -10.85F, -4.25F, 1.28F, 3, 1.28F);
			}
			for (int i = 0; i < crest.length; i++) head.addOrReplaceChild("crest_" + i, crest[i], PartPose.ZERO);

			var chest = plate(2, -3.86F, 0, -1.95F, 7.72F, 12, 3.9F);
			add(chest, 5, -4, .2F, -2.18F, 8, 6, 4.36F);
			add(chest, 6, -3.88F, 6.1F, -2.08F, 7.76F, 1, 4.16F);
			add(chest, 4, -4, 9.4F, -2.2F, 8, 1.4F, 4.4F);
			add(chest, 7, -1, 9.1F, -2.4F, 2, 2, .44F);
			var body = root.addOrReplaceChild("body", chest, PartPose.ZERO);
			var brooch = plate(1, -1.47F, -1.47F, -.22F, 2.94F, 2.94F, .44F);
			add(brooch, 7, -.98F, -.98F, -.41F, 1.96F, 1.96F, .45F);
			body.addOrReplaceChild("seal", brooch, PartPose.offsetAndRotation(0, 3.4F, -2.3F, 0, 0, .7854F));
			for (int s : new int[]{-1, 1}) {
				String side = s == 1 ? "left_" : "right_";
				var arm = plate(2, s - 1.8F, -2, -1.8F, 3.6F, 12, 3.6F);
				add(arm, 6, s - 2, -2.42F, -2.15F, 4, 3.5F, 4.3F);
				add(arm, 4, s - 2, 4.6F, -2, 4, 4.25F, 4);
				add(arm, 7, s - 2.04F, 4.7F, -2.04F, 4.08F, .74F, 4.08F);
				root.addOrReplaceChild(side + "arm", arm, PartPose.offset(s * 5, 2, 0));
				var leg = plate(2, -1.82F, 0, -1.84F, 3.64F, 12, 3.68F);
				add(leg, 5, -1.94F, 5, -2.05F, 3.88F, 6.9F, 4.1F);
				add(leg, 3, -1.95F, 10.68F, -2.44F, 3.9F, 1.32F, 4.52F);
				add(leg, 6, -1.65F, 0, -2.24F, 3.3F, 4.4F, .5F);
				root.addOrReplaceChild(side + "leg", leg, PartPose.offset(s * 2, 12, 0));
			}
			return LayerDefinition.create(mesh, 256, 128).bakeRoot();
		}

		private static CubeListBuilder plate(int metal, float x, float y, float z, float w, float h, float d) {
			var builder = CubeListBuilder.create();
			add(builder, metal, x, y, z, w, h, d);
			return builder;
		}

		private static void add(CubeListBuilder builder, int metal, float x, float y, float z, float w, float h, float d) {
			builder.texOffs(4 + 64 * (metal % 4), 4 + 32 * (metal / 4)).addBox(x, y, z, w, h, d);
		}
	}
}
