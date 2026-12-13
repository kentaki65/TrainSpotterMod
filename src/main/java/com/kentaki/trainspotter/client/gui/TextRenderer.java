package com.kentaki.trainspotter.client.gui;

import net.minecraft.client.Minecraft;

public class TextRenderer {
	private static final Minecraft mc = Minecraft.getMinecraft();

	private final double centerX;
	private final double centerY;

	public TextRenderer(double centerX, double centerY) {
		this.centerX = centerX;
		this.centerY = centerY;
	}

	public TextRenderer(double ratioX, double centerY, ViewRect rect){
		double left = rect.getTopLeftX();
		double width = rect.getWidth();

		this.centerX = left + width * ratioX;
		this.centerY = centerY;
	}

	public void draw(String text){
		int textWidth = mc.fontRenderer.getStringWidth(text);
		mc.fontRenderer.drawStringWithShadow(
			text, (float) (centerX - textWidth / 2.0), (float) centerY, 0xFFFFFF
		);
	}
}
