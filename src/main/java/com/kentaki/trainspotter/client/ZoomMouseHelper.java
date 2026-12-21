package com.kentaki.trainspotter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MouseHelper;

import static com.kentaki.trainspotter.client.CameraSetting.getVerticalFovDegrees;
import static com.kentaki.trainspotter.client.FinderHandler.isActive;

public class ZoomMouseHelper extends MouseHelper {
	private static final Minecraft mc = Minecraft.getMinecraft();

	private double fractionX;
	private double fractionY;

	@Override
	public void mouseXYChange() {
		super.mouseXYChange();
		if(!isActive()) return;

		double scale = Math.tan(Math.toRadians(getVerticalFovDegrees()) / 2.0) / Math.tan(Math.toRadians(mc.gameSettings.fovSetting) / 2.0);

		fractionX += deltaX * scale;
		fractionY += deltaY * scale;

		int integerPartX = (int) fractionX;
		int integerPartY = (int) fractionY;

		deltaX = integerPartX;
		deltaY = integerPartY;

		fractionX -= integerPartX;
		fractionY -= integerPartY;
	}
}
