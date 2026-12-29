package com.powers.client;

import com.powers.PowersMod;
import com.powers.entity.KingdomNative;
import com.powers.realm.ColourKingdom;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

import java.util.List;

/** Vanilla wide-player geometry includes the hat, jacket, sleeves and trouser cuffs as children.
 * They inherit the humanoid walk, look and attack poses, with transparent pixels cut out. */
final class KingdomDefenderRenderer<T extends Mob & KingdomNative> extends HumanoidMobRenderer<T,
		KingdomDefenderRenderer.State, HumanoidModel<KingdomDefenderRenderer.State>> {
	private static final List<Identifier> SKINS = ColourKingdom.ALL.stream()
			.map(kingdom -> PowersMod.id("textures/entity/watch/" + kingdom.id() + ".png")).toList();

	KingdomDefenderRenderer(EntityRendererProvider.Context context) {
		super(context, model(context.getModelSet()), .46F);
		addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR,
				context.getModelSet(), HumanoidModel<State>::new), context.getEquipmentRenderer()));
	}

	static HumanoidModel<State> model(EntityModelSet models) {
		return new HumanoidModel<>(models.bakeLayer(ModelLayers.PLAYER), RenderTypes::entityCutout);
	}

	static final class State extends HumanoidRenderState {
		ColourKingdom kingdom = ColourKingdom.RED;

		Identifier skin() {
			return SKINS.get(kingdom.ordinal());
		}
	}

	@Override public State createRenderState() { return new State(); }
	@Override public Identifier getTextureLocation(State state) { return state.skin(); }

	@Override
	public void extractRenderState(T entity, State state, float partial) {
		super.extractRenderState(entity, state, partial);
		state.kingdom = entity.kingdom();
	}
}
