
package com.kentaki.trainspotter.client.render.font;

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

		Minecraft mc = Minecraft.getMinecraft();

		float currentX = x;

		// TTFの高さを7単位に正規化
		float fontScale = 7.0f / font.getFontHeight();

		GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
		GlStateManager.enableBlend();

		for (char c : text.toCharArray()) {

			FontTexture.Glyph glyph = font.getGlyph(c);

			if (glyph == null) {
				// 標準フォントも7単位に合わせる
				GlStateManager.pushMatrix();

				GlStateManager.translate(currentX, y, 0);

				mc.fontRenderer.drawString(
					String.valueOf(c),
					0,
					0,
					0xFFFFFFFF
				);

				GlStateManager.popMatrix();

				currentX += mc.fontRenderer.getStringWidth(String.valueOf(c));

				continue;
			}

			Minecraft.getMinecraft().getTextureManager().bindTexture(font.getTextureLocation());

			float u0 = (float) glyph.x / font.getTextureWidth();
			float v0 = (float) glyph.y / font.getTextureHeight();
			float u1 = (float) (glyph.x + glyph.width) / font.getTextureWidth();
			float v1 = (float) (glyph.y + glyph.height) / font.getTextureHeight();

			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();

			buffer.begin(7, DefaultVertexFormats.POSITION_TEX);

			buffer.pos(
				currentX,
				y + glyph.height * fontScale,
				0
			).tex(u0, v1).endVertex();

			buffer.pos(
				currentX + glyph.width * fontScale,
				y + glyph.height * fontScale,
				0
			).tex(u1, v1).endVertex();

			buffer.pos(
				currentX + glyph.width * fontScale,
				y,
				0
			).tex(u1, v0).endVertex();

			buffer.pos(
				currentX,
				y,
				0
			).tex(u0, v0).endVertex();

			tessellator.draw();

			currentX += glyph.advance * fontScale;
		}
	}

	public float getStringWidth(String text) {

		Minecraft mc = Minecraft.getMinecraft();

		float width = 0;
		float fontScale = 7.0f / font.getFontHeight();

		for (char c : text.toCharArray()) {

			FontTexture.Glyph glyph = font.getGlyph(c);

			if (glyph != null) {
				width += glyph.advance * fontScale;
			} else {
				width += mc.fontRenderer.getStringWidth(
					String.valueOf(c)
				);
			}
		}

		return width;
	}

	public int getFontHeight() {
		return 7;
	}
}
