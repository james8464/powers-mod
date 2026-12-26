package com.powers.client;

import com.powers.client.animation.CastingHumanoidModel;
import com.powers.client.animation.CastingHumanoidRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Articulated armor on the shared casting skeleton. Each renderer bakes its own mesh once. */
final class RealmFigure extends CastingHumanoidModel {
	private static final int VOID = 0, INK = 1, COAL = 2, IRON = 3, STEEL = 4, SILVER = 5;
	private static final int PEARL = 6, WHITE = 7, LEATHER = 8, BRONZE = 9, OCHRE = 10, GOLD = 11;
	private static final int HONEY = 12, BONE = 13, ENAMEL = 14, LENS = 15;

	private final MantleRenderer.Role role;
	private final ModelPart heart;
	private final ModelPart eclipse;
	private final ModelPart leftCrest;
	private final ModelPart rightCrest;
	private final ModelPart leftDrape;
	private final ModelPart rightDrape;
	private final ModelPart gorget;
	private final ModelPart tabard;
	private final ModelPart[] engraving;

	RealmFigure(MantleRenderer.Role role) {
		super(bake(role));
		this.role = role;
		heart = body.getChild("heart");
		eclipse = body.hasChild("eclipse") ? body.getChild("eclipse") : null;
		gorget = head.getChild("jaw");
		tabard = body.hasChild("tabard") ? body.getChild("tabard") : null;
		engraving = new ModelPart[] {
				body.getChild("left_rib"), body.getChild("right_rib"),
				leftArm.getChild("left_gauntlet"), rightArm.getChild("right_gauntlet"),
				leftLeg.getChild("left_knee"), rightLeg.getChild("right_knee")
		};
		leftCrest = head.getChild("left_crest");
		rightCrest = head.getChild("right_crest");
		leftDrape = body.getChild("left_drape");
		rightDrape = body.getChild("right_drape");
	}

	@Override
	public void setupAnim(CastingHumanoidRenderState state) {
		super.setupAnim(state);
		boolean hollow = role == MantleRenderer.Role.HOLLOW;
		if (hollow && !state.isVisuallySwimming && !state.isFallFlying && !state.isPassenger) {
			body.xRot += .12F;
			head.z -= 1.1F;
			head.y += .55F;
			leftArm.xRot -= .28F;
			rightArm.xRot -= .28F;
		}
		// Cloth moves clear of the leading hip even in reduced-motion mode.
		float stride = Math.min(1.35F, Math.max(Math.abs(leftLeg.xRot), Math.abs(rightLeg.xRot)));
		if (tabard != null) tabard.xRot -= stride;
		leftDrape.xRot += Math.max(0, leftLeg.xRot);
		rightDrape.xRot += Math.max(0, rightLeg.xRot);
		boolean near = state.distanceToCameraSq <= 24 * 24;
		for (ModelPart detail : engraving) detail.visible = near;
		if (state.reducedMotion || !near) return;
		float lift = (float) Math.min(1, Math.abs(state.castingAngles.leftArmX())
				+ Math.abs(state.castingAngles.rightArmX()));
		float breath = (float) Math.sin(state.ageInTicks * .09F + state.figurePhase);
		float breeze = (float) Math.sin(state.ageInTicks * .14F + state.figurePhase);
		float gait = Math.clamp(state.walkAnimationSpeed, 0F, 1F);
		float flutter = .04F * breeze + .08F * gait * (float) Math.sin(state.walkAnimationPos * .7F);
		heart.zRot += .12F * breath + .5F * lift;
		if (eclipse != null) {
			eclipse.zRot -= .21F * breath + .73F * lift;
			eclipse.z -= .4F * lift;
		}
		heart.z -= .15F * (1 + breath) + .4F * lift;
		leftCrest.zRot += .04F * breath + .22F * lift;
		rightCrest.zRot -= .04F * breath + .22F * lift;
		leftDrape.xRot += .08F * gait + .19F * lift + flutter;
		rightDrape.xRot += .08F * gait + .19F * lift - flutter;
		if (hollow) {
			gorget.xRot += .08F * (1 + breath) + .32F * lift;
			head.zRot += .045F * breeze;
		}
	}

	private static ModelPart bake(MantleRenderer.Role role) {
		var mesh = new MeshDefinition();
		var root = mesh.getRoot();
		boolean hollow = role == MantleRenderer.Role.HOLLOW;
		boolean vessel = role == MantleRenderer.Role.VESSEL;
		boolean herald = role == MantleRenderer.Role.SUN || role == MantleRenderer.Role.NIGHT;
		boolean bright = role == MantleRenderer.Role.SUN || role == MantleRenderer.Role.SENTINEL;

		var face = box(bright ? ENAMEL : VOID, -3.7F, -7.5F, -3.7F, 7.4F, 7.3F, 7.3F);
		if (vessel) add(face, BONE, -2.6F, -3.44F, -3.86F, 5.2F, 2.6F, 7.74F);
		var head = root.addOrReplaceChild("head", face, PartPose.ZERO);
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		var jaw = box(bright ? BRONZE : COAL, -2.65F, -.2F, -2.8F, 5.3F, 1.45F, 3.5F);
		if (hollow) {
			for (int i = -2; i <= 2; i++) {
				add(jaw, i % 2 == 0 ? SILVER : IRON, i * .91F - .24F, -1.2F, -2.97F, .48F, 1.24F, .7F);
			}
		} else {
			add(jaw, bright ? GOLD : STEEL, -.51F, -2.48F, -3F, 1.02F, 3.6F, .8F);
		}
		head.addOrReplaceChild("jaw", jaw, PartPose.offset(0, -1.46F, -1.55F));
		// The cut-out sunstone on the Vessel hints at its missing half.
		if (bright || vessel) {
			var seal = box(GOLD, -1, -1, -.31F, 2, 2, .62F);
			add(seal, vessel ? VOID : LENS, -.61F, -.61F, -.46F, 1.22F, 1.22F, .47F);
			head.addOrReplaceChild("sunstone", seal,
					PartPose.offsetAndRotation(0, -6.24F, -4.31F, 0, 0, .7854F));
		}
		if (herald) {
			var diadem = box(bright ? OCHRE : STEEL, -1.25F, -1.35F, -.35F, 2.5F, 1.75F, .7F);
			add(diadem, bright ? PEARL : COAL, -.71F, -2.85F, -.34F, 1.42F, 2.11F, .55F);
			head.addOrReplaceChild("diadem", diadem, PartPose.offset(0, -7.48F, -3.72F));
		}
		var torso = box(bright ? LEATHER : INK, -3.72F, .1F, -1.95F, 7.44F, 11.9F, 3.9F);
		add(torso, bright ? BRONZE : IRON, -4.07F, 9.75F, -2.18F, 8.14F, 1.6F, 4.36F);
		add(torso, bright ? GOLD : SILVER, -1, 9.48F, -2.4F, 2, 2, .62F);
		var body = root.addOrReplaceChild("body", torso, PartPose.ZERO);
		var core = box(bright || vessel ? GOLD : STEEL, -1.6F, -1.6F, -.4F, 3.2F, 3.2F, .8F);
		add(core, VOID, -1.2F, -1.2F, -.52F, 2.4F, 2.4F, .27F);
		add(core, vessel ? HONEY : bright ? LENS : WHITE, -.81F, -.81F, -.73F, 1.62F, 1.62F, .5F);
		body.addOrReplaceChild("heart", core,
				PartPose.offsetAndRotation(0, 3.65F, -3.43F, 0, 0, .7854F));
		if (herald || vessel) {
			var tabard = box(bright ? BONE : VOID, -1.72F, 0, -.22F, 3.44F, 6.1F, .44F);
			add(tabard, vessel ? GOLD : bright ? OCHRE : IRON, -.48F, .07F, -.4F, .96F, 7.35F, .82F);
			add(tabard, bright || vessel ? HONEY : STEEL, -1.8F, 5.21F, -.54F, 3.6F, .79F, 1.08F);
			body.addOrReplaceChild("tabard", tabard, PartPose.offsetAndRotation(0, 11.28F, -2.23F, -.14F, 0, 0));
		}
		if (vessel) {
			// A broken setting counter-rotates around the exposed heart during casting.
			var setting = box(PEARL, -2.72F, -2.77F, -.25F, 5.44F, .52F, .5F);
			add(setting, GOLD, -2.77F, -2.27F, -.25F, .52F, 5.04F, .5F);
			add(setting, PEARL, -2.27F, 2.25F, -.25F, 5.04F, .52F, .5F);
			add(setting, GOLD, 2.25F, -2.27F, -.25F, .52F, 3.12F, .5F);
			body.addOrReplaceChild("eclipse", setting, PartPose.offset(0, 3.65F, -3.51F));
		}
		for (int side = -1; side <= 1; side += 2) {
			var half = new Half(side, bright, herald, hollow, vessel);
			half.mask(head);
			half.chest(body);
			half.limbs(root);
		}
		return LayerDefinition.create(mesh, 256, 128).bakeRoot();
	}

	private record Half(int s, boolean light, boolean herald, boolean hollow, boolean vessel) {
		private String prefix() {
			return s > 0 ? "left_" : "right_";
		}

		private int plate() {
			return vessel ? VOID : light ? herald ? GOLD : BONE : hollow ? INK : COAL;
		}

		private int border() {
			return vessel ? GOLD : light ? herald ? HONEY : OCHRE : hollow ? IRON : STEEL;
		}

		private void mask(PartDefinition head) {
			var mask = box(plate(), -1.97F, -7.99F, -4.12F, 3.94F, 2.84F, 8.22F);
			// Side discs carry the eye color around the temples, including in profile.
			add(mask, border(), s * 2.02F - .44F, -5.84F, -1.72F, .88F, 3.45F, 3.44F);
			add(mask, light ? LENS : SILVER, s * 2.47F - .2F, -4.96F, -.81F, .4F, 1.62F, 1.62F);
			add(mask, vessel ? BONE : plate(), s * 1.43F - .62F, -5.25F, -4.03F, 1.24F, 4.47F, 7.9F);
			add(mask, border(), s * 1.45F - .64F, -2.1F, -4.18F, 1.28F, .54F, 7.88F);
			add(mask, plate(), -1.85F, -5.84F, 3.21F, 3.7F, 5.74F, .81F);
			add(mask, border(), -.51F, -7.69F, 3.97F, 1.02F, 6.76F, .26F);
			head.addOrReplaceChild(prefix() + "temple", mask, PartPose.offset(s * 2F, 0, 0));
			var eye = box(VOID, -1.64F, -.8F, -.23F, 3.28F, 1.6F, .55F);
			add(eye, vessel ? HONEY : light ? LENS : WHITE, -1.3F, -.44F, -.34F, 2.6F, .88F, .29F);
			add(eye, border(), -1.81F, -1.17F, -.42F, 3.62F, .59F, .83F);
			head.addOrReplaceChild(prefix() + "eye", eye,
					PartPose.offsetAndRotation(s * 1.82F, -4.27F, -4.09F, 0, 0, -s * (hollow ? .36F : .19F)));
			CubeListBuilder crest;
			if (light) {
				crest = box(border(), -.5F, -3.2F, -1.35F, 1, 4.5F, 2.7F);
				for (int j = 0; j < (herald ? 3 : 2); j++) {
					float h = (herald ? 6.7F : 4.6F) - 1.37F * j;
					add(crest, j == 1 ? GOLD : PEARL, -.38F, -h, -.9F + j * 1.18F, .76F, h - 1, 1.06F);
				}
			} else {
				crest = box(plate(), -.86F, -3, -1.01F, 1.72F, 4, 2.02F);
				float length = herald ? 4.3F : vessel ? 3.3F : 2.4F;
				add(crest, border(), -.89F, -2.82F, -1.08F, 1.78F, .6F, 2.16F);
				add(crest, vessel ? PEARL : COAL, -.53F, -length - 2.8F, -.59F, 1.06F, length, 1.18F);
				add(crest, SILVER, -.31F, -length - 3.36F, -.35F, .62F, .7F, .7F);
			}
			head.addOrReplaceChild(prefix() + "crest", crest,
					PartPose.offsetAndRotation(s * 3.82F, -5.38F, 0, hollow ? -1.04F : -.51F, 0, s * (herald ? .44F : .29F)));
		}

		private void chest(PartDefinition body) {
			var mail = box(plate(), -1.99F, .04F, -2.41F, 3.98F, 5.22F, 4.89F);
			add(mail, border(), -2F, .44F, -2.67F, 4F, 1.01F, 5.34F);
			for (int i = 0; i < 3; i++) {
				float w = 3.83F - i * .34F;
				add(mail, vessel && i == 1 ? BONE : i == 0 ? border() : plate(), -w / 2, 5.22F + 1.47F * i, -2.28F, w, 1.17F, 4.54F);
			}
			if (vessel) {
				var sash = box(BONE, -1.7F, -.49F, -.24F, 3.4F, .98F, .48F);
				add(sash, HONEY, -1.71F, .48F, -.25F, 3.42F, .38F, .5F);
				body.addOrReplaceChild(prefix() + "sash", sash,
						PartPose.offsetAndRotation(s * 2.32F, 7.7F, -2.69F, 0, 0, -s * .72F));
			}
			if (herald && !light) {
				add(mail, VOID, s * 1.34F - .33F, .2F, -2.49F, .66F, 8.74F, 5.06F);
			}
			body.addOrReplaceChild(prefix() + "mail", mail, PartPose.offset(s * 2F, 0, 0));
			var rib = box(border(), -1.93F, -.56F, -.35F, 3.86F, 1.12F, .7F);
			add(rib, vessel || light ? WHITE : COAL, -1.93F, -.36F, -.5F, 3.86F, .52F, .5F);
			body.addOrReplaceChild(prefix() + "rib", rib,
					PartPose.offsetAndRotation(s * 2.16F, 3.42F, -2.73F, 0, 0, -s * .47F));
			float h = hollow ? (s > 0 ? 9 : 13) : herald ? 17 : 11;
			var drape = box(vessel || light ? PEARL : INK, -1.62F, 0, 0, 3.24F, h, .58F);
			add(drape, border(), s * 1.29F - .27F, 0, -.11F, .54F, h, .8F);
			add(drape, border(), -1.64F, h - 1.82F, -.15F, 3.28F, .86F, .92F);
			body.addOrReplaceChild(prefix() + "drape", drape,
					PartPose.offsetAndRotation(s * 1.88F, 4.1F, 2.56F, .16F, 0, -s * .096F));
		}

		private void limbs(PartDefinition root) {
			float x = s;
			var arm = box(light ? BRONZE : INK, x - 1.83F, -1.8F, -1.84F, 3.66F, 11.8F, 3.68F);
			add(arm, plate(), x - 2.02F, 4, -2.09F, 4.04F, 4.44F, 4.18F);
			var gauntlet = box(border(), x - 2.13F, 4.11F, -2.19F, 4.26F, .8F, 4.38F);
			add(gauntlet, border(), x - 2.08F, 7.88F, -2.14F, 4.16F, .62F, 4.28F);
			add(gauntlet, light ? LENS : SILVER, x * 2.92F - .28F, 5.32F, -.43F, .56F, 2.05F, .86F);
			float breadth = herald ? 5.36F : 4.6F;
			add(arm, plate(), x * 1.47F - breadth / 2, -2.5F, -2.54F, breadth, 4.12F, 5.08F);
			add(arm, border(), x * 1.47F - breadth / 2 - .07F, .93F, -2.65F, breadth + .14F, .76F, 5.3F);
			add(arm, vessel ? BONE : light ? HONEY : STEEL, x * 1.55F - .5F, -1.92F, -2.71F, 1, 2.92F, 5.42F);
			if (!light) {
				for (int j = -1; j <= 1; j++) {
					add(gauntlet, vessel ? j == 0 ? GOLD : PEARL : j == 0 ? SILVER : STEEL, x + j * 1.24F - .31F, 9.2F, -1.97F, .62F, 2.68F - Math.abs(j) * .7F, 1.21F);
				}
			}
			var shoulder = root.addOrReplaceChild(prefix() + "arm", arm, PartPose.offset(5 * s, 2, 0));
			shoulder.addOrReplaceChild(prefix() + "gauntlet", gauntlet, PartPose.ZERO);
			if (herald || hollow) {
				// Layered flight feathers for the sun, hooked spines on a hollow.
				var fin = box(border(), -.6F, -2.74F, -1.56F, 1.2F, 4.44F, 3.12F);
				if (light) {
					add(fin, WHITE, -.38F, -6.03F, -.82F, .76F, 5.07F, 1.42F);
					add(fin, GOLD, -.41F, -4.21F, .81F, .82F, 4.12F, 1.01F);
				} else {
					add(fin, COAL, -.46F, -4.48F, -.73F, .92F, 4.59F, 1.46F);
					if (herald) add(fin, SILVER, -.26F, -5.64F, -.36F, .52F, 1.38F, .72F);
				}
				shoulder.addOrReplaceChild(prefix() + "fin", fin, PartPose.offsetAndRotation(3.12F * s,
						-1.52F, .63F, hollow ? -1.15F : -.36F, 0, (hollow ? .79F : .52F) * s));
			}
			var leg = box(light ? LEATHER : INK, -1.87F, 0, -1.88F, 3.74F, 12, 3.76F);
			add(leg, plate(), -1.95F, 4.75F, -2.14F, 3.9F, 7.18F, 4.25F);
			var knee = box(vessel ? BONE : border(), -1.98F, 4.48F, -2.29F, 3.96F, .89F, 4.56F);
			add(leg, border(), -1.99F, 10.57F, -2.63F, 3.98F, 1.43F, 4.93F);
			add(knee, light ? HONEY : COAL, -.62F, 4.98F, -2.45F, 1.24F, 4.55F, .48F);
			root.addOrReplaceChild(prefix() + "leg", leg, PartPose.offset(2 * s, 12, 0))
					.addOrReplaceChild(prefix() + "knee", knee, PartPose.ZERO);
		}
	}

	private static CubeListBuilder box(int material, float x, float y, float z, float w, float h, float d) {
		var builder = CubeListBuilder.create();
		add(builder, material, x, y, z, w, h, d);
		return builder;
	}

	private static void add(CubeListBuilder builder, int material, float x, float y, float z, float w, float h, float d) {
		builder.texOffs(4 + 64 * (material % 4), 4 + 32 * (material / 4)).addBox(x, y, z, w, h, d);
	}
}
