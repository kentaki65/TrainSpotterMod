
package com.kentaki.trainspotter.client.gui.font;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public class FontRenderer {
	private final FontTexture font;

	public FontRenderer(FontTexture font) {
		this.font = font;
	}

	public void drawString(String text, float x, float y) {

		Minecraft.getMinecraft().getTextureManager()
			.bindTexture(font.getTextureLocation());

		GlStateManager.enableTexture2D();
		GlStateManager.enableBlend();

		GlStateManager.tryBlendFuncSeparate(
			GlStateManager.SourceFactor.SRC_ALPHA,
			GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
			GlStateManager.SourceFactor.ONE,
			GlStateManager.DestFactor.ZERO
		);

		GlStateManager.color(1F, 1F, 1F, 1F);

		float currentX = x;

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		for (char c : text.toCharArray()) {

			FontTexture.Glyph glyph = font.getGlyph(c);

			if (glyph == null) {
				currentX += font.getFontHeight() / 2F;
				continue;
			}

			float u0 = (float) glyph.x / font.getTextureWidth();
			float v0 = (float) glyph.y / font.getTextureHeight();
			float u1 = (float) (glyph.x + glyph.width) / font.getTextureWidth();
			float v1 = (float) (glyph.y + glyph.height) / font.getTextureHeight();

			buffer.begin(7, DefaultVertexFormats.POSITION_TEX);

			buffer.pos(currentX, y + glyph.height, 0).tex(u0, v1).endVertex();
			buffer.pos(currentX + glyph.width, y + glyph.height, 0).tex(u1, v1).endVertex();
			buffer.pos(currentX + glyph.width, y, 0).tex(u1, v0).endVertex();
			buffer.pos(currentX, y, 0).tex(u0, v0).endVertex();

			tessellator.draw();

			currentX += glyph.advance;
		}

		GlStateManager.disableBlend();
	}

	public int getFontHeight() {
		return font.getFontHeight();
	}
}
