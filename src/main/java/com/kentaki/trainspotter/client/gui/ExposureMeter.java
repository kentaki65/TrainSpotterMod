package com.kentaki.trainspotter.client.gui;

import net.minecraft.client.Minecraft;
import com.kentaki.trainspotter.client.gui.MeterCanvas.RENDER_ROW;

import static net.minecraft.util.math.MathHelper.clamp;

public class ExposureMeter {
	private static final Minecraft mc = Minecraft.getMinecraft();
	private final MeterCanvas canvas;
	private final int centerX;

	public ExposureMeter(int centerX,  MeterCanvas canvas) {
		this.centerX = centerX;
		this.canvas = canvas;
	}

	public void render(double ev) {
		int spacing = 4;
		int METER_WIDTH = 2;

		double clamped = clamp(ev, -3, 3);
		int xEv = centerX + (int) Math.round(clamped * 3 * spacing);

		canvas.fillRect(xEv, METER_WIDTH, RENDER_ROW.BOTTOM_QUARTER, 1);

		for(int i = -9; i <= 9; i++){
			int x = centerX + spacing * i;

			if(i % 3 == 0){
				String number = String.valueOf(Math.abs(i / 3));

				if(i == 0) canvas.fillRect(x, METER_WIDTH, RENDER_ROW.TOP_QUARTER, 2);
				else canvas.drawText(x, number, RENDER_ROW.TOP_QUARTER, 2, false);
			}else{
				canvas.fillRect(x, METER_WIDTH, RENDER_ROW.UPPER_MIDDLE_QUARTER, 1);
			}
		}
	}
}
