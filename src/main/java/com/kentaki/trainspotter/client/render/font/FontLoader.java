
package com.kentaki.trainspotter.client.render.font;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class FontLoader {

	private static final int TEXTURE_WIDTH = 512;
	private static final int TEXTURE_HEIGHT = 128;

	public static FontTexture load(String path, float size) throws Exception {

		Minecraft mc = Minecraft.getMinecraft();

		InputStream stream = mc.getResourceManager()
			.getResource(new ResourceLocation("trainspotter", path))
			.getInputStream();

		Font font;

		try {
			font = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(size);
		} finally {
			stream.close();
		}

		BufferedImage image = new BufferedImage(
			TEXTURE_WIDTH,
			TEXTURE_HEIGHT,
			BufferedImage.TYPE_INT_ARGB
		);

		Graphics2D g = image.createGraphics();

		g.setFont(font);
		g.setColor(java.awt.Color.WHITE);

		g.setRenderingHint(
			RenderingHints.KEY_ANTIALIASING,
			RenderingHints.VALUE_ANTIALIAS_ON
		);

		g.setRenderingHint(
			RenderingHints.KEY_TEXT_ANTIALIASING,
			RenderingHints.VALUE_TEXT_ANTIALIAS_ON
		);

		java.awt.FontMetrics metrics = g.getFontMetrics();

		String characters = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

		Map<Character, FontTexture.Glyph> glyphs = new HashMap<>();

		int x = 1;
		int y = 1;

		for (char c : characters.toCharArray()) {

			int width = metrics.charWidth(c);
			int height = metrics.getHeight();

			if (x + width + 2 >= TEXTURE_WIDTH) {
				x = 1;
				y += height + 2;
			}

			if (x + width + 2 >= TEXTURE_WIDTH) {
				throw new IllegalStateException("Font texture is too small");
			}

			if (y + height + 2 >= TEXTURE_HEIGHT) {
				throw new IllegalStateException("Font texture is too small");
			}

			g.drawString(
				String.valueOf(c),
				x,
				y + metrics.getAscent()
			);

			glyphs.put(c, new FontTexture.Glyph(
				x, y, width, height, width
			));

			x += width + 2;
		}

		g.dispose();

		DynamicTexture texture = new DynamicTexture(image);

		ResourceLocation location = mc.getTextureManager()
			.getDynamicTextureLocation("trainspotter_font", texture);

		return new FontTexture(
			location,
			glyphs,
			TEXTURE_WIDTH,
			TEXTURE_HEIGHT,
			metrics.getHeight()
		);
	}
}
