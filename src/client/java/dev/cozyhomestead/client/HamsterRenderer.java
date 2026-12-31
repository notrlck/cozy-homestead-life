package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.pet.hamster.HamsterVariant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Map;

public class HamsterRenderer extends MobRenderer<HamsterEntity, HamsterRenderState, HamsterModel> {
	private static final Map<HamsterVariant, Identifier> TEXTURES = new EnumMap<>(HamsterVariant.class);

	static {
		for (HamsterVariant variant : HamsterVariant.values()) {
			TEXTURES.put(variant, HomesteadConstants.id("textures/entity/hamster/" + variant.getSerializedName() + ".png"));
		}
	}

	public HamsterRenderer(EntityRendererProvider.Context context) {
		super(context, new HamsterModel(context.bakeLayer(HamsterModel.LAYER_LOCATION)), 0.22f);
	}

	@Override
	public HamsterRenderState createRenderState() {
		return new HamsterRenderState();
	}

	@Override
	public void extractRenderState(HamsterEntity entity, HamsterRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.variant = entity.getVariant();
		state.sitting = entity.isOrderedToSit();
	}

	@Override
	public Identifier getTextureLocation(HamsterRenderState state) {
		return TEXTURES.getOrDefault(state.variant, TEXTURES.get(HamsterVariant.GOLDEN));
	}
}
