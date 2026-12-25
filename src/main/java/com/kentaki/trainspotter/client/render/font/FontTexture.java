
package com.kentaki.trainspotter.client.render.font;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;

public class FontTexture {
	public static class Glyph {
		public final int x;
		public final int y;
		public final int width;
		public final int height;
		public final int advance;

		public Glyph(int x, int y, int width, int height, int advance) {
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
			this.advance = advance;
		}
	}

	private final ResourceLocation textureLocation;
	private final Map<Character, Glyph> glyphs;
	private final int textureWidth;
	private final int textureHeight;
	private final int fontHeight;

	public FontTexture(
		ResourceLocation textureLocation,
		Map<Character, Glyph> glyphs,
		int textureWidth,
		int textureHeight,
		int fontHeight
	) {
		this.textureLocation = textureLocation;
		this.glyphs = new HashMap<>(glyphs);
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		this.fontHeight = fontHeight;
	}

	public ResourceLocation getTextureLocation() {
		return textureLocation;
	}

	public Glyph getGlyph(char c) {
		return glyphs.get(c);
	}

	public int getTextureWidth() {
		return textureWidth;
	}

	public int getTextureHeight() {
		return textureHeight;
	}

	public int getFontHeight() {
		return fontHeight;
	}
}
