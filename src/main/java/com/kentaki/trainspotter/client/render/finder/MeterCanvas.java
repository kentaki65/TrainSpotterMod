package com.kentaki.trainspotter.client.render.finder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

import static com.kentaki.trainspotter.client.FinderHandler.font;

public class MeterCanvas {
	public enum RENDER_ROW {
		TOP_QUARTER(0),
		UPPER_MIDDLE_QUARTER(1),
		LOWER_MIDDLE_QUARTER(2),
		BOTTOM_QUARTER(3);

		private final int index;

		RENDER_ROW(int topHeight) {
			this.index = topHeight;
		}
		public int getIndex() {
			return index;
		}
	}

	private static final Minecraft mc = Minecraft.getMinecraft();

	private final int topHeight;
	private final int perRowHeight;

	public MeterCanvas(int topHeight, int height){
		this.topHeight = topHeight;
		this.perRowHeight = height / 4;
	}

	private int getY(RENDER_ROW pos){
		return topHeight + pos.getIndex() * perRowHeight;
	}
	public void fillRect(int x, int width, RENDER_ROW startRow, int rowCount){
		int left = x - width / 2;
		int top = getY(startRow);

		Gui.drawRect(
			left,
			top,
			left + width,
			top + rowCount * perRowHeight,
			0xFFFFFFFF
		);
	}
	public void drawText(int x, String text, RENDER_ROW startRow, int rowCount){
		drawText(x, text, startRow, rowCount, true);
	}

	public void drawText(int x, String text, RENDER_ROW startRow, int rowCount, boolean useFont) {
		int drawHeight = rowCount * perRowHeight;
		float scale = drawHeight / 7.0f;

		float textWidth = useFont
			? font.getStringWidth(text)
			: mc.fontRenderer.getStringWidth(text);

		float left = x - (textWidth - 1) * scale / 2;
		float top = getY(startRow);

		GlStateManager.pushMatrix();
		GlStateManager.translate(left, top, 0);
		GlStateManager.scale(scale, scale, 1);

		if(useFont) {
			font.drawString(text, 0, 0);
		}else{
			mc.fontRenderer.drawString(text, 0, 0, 0xFFFFFFFF);
		}

		GlStateManager.popMatrix();
	}
}
