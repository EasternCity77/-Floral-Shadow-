package com.floralshadow.client.render;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.entity.BlossomArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

/**
 * 落芳弓花神箭矢实体渲染器。
 */
public class BlossomArrowRenderer extends ArrowRenderer<BlossomArrowEntity, ArrowRenderState> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/entity/projectiles/blossom_arrow.png");

	public BlossomArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ArrowRenderState createRenderState() {
		return new ArrowRenderState();
	}

	@Override
	protected Identifier getTextureLocation(ArrowRenderState state) {
		return TEXTURE;
	}
}
