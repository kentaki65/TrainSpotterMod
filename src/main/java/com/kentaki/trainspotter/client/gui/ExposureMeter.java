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

//	露出計
//	表示領域を上下2分割する。
//	上半分：目盛り
//	目盛りは左から 3||2||1||中央||1||2||3 の順に配置する。
//	中央には下向きの三角形を配置する。
//	数字と中央の三角形は、表示領域全体の高さの1/2とする。
//	目盛り線は数字の高さの1/2とし、数字の下半分に配置する。
//		±3の外側には、それぞれ対応する符号を配置する。
//	符号の高さは表示領域全体の1/4とする。
//
//	下半分：露出指標
//
//	上側に三角形、下側に四角形を配置する。
//	それぞれの図形の高さは表示領域全体の1/2とする。
//	露出値に応じて横方向に移動する。
//	露出が±3 EVを超えた場合、表示領域の端に方向を示すマークを追加する。

	public void render(double ev) {
		int spacing = 4;
		int METER_WIDTH = 2;

		double clamped = clamp(ev, -3, 3);
		int xEv = centerX + (int) Math.round(clamped * 3 * spacing);

		canvas.fillRect(xEv, METER_WIDTH, RENDER_ROW.BOTTOM_QUARTER, 1);

		for(int i = -9; i <= 9; i++){
			int x = centerX + spacing * i;

			//数字
			if(i % 3 == 0){
				String number = String.valueOf(Math.abs(i / 3));

				if(i == 0) canvas.fillRect(x, METER_WIDTH, RENDER_ROW.TOP_QUARTER, 2);
				else canvas.drawText(x, number, RENDER_ROW.TOP_QUARTER, 2);
			}else{
				canvas.fillRect(x, METER_WIDTH, RENDER_ROW.UPPER_MIDDLE_QUARTER, 1);
			}
		}
	}
}
