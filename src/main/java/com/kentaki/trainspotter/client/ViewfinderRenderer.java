package com.kentaki.trainspotter.client;
import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import static com.kentaki.trainspotter.client.AfSelection.*;
import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.Shutter.isBufferFull;
import static com.kentaki.trainspotter.client.ViewfinderHandler.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ViewfinderRenderer {
	private static final Minecraft mc = Minecraft.getMinecraft();

	private static final int FRAME_GAP = 40;
	private static final int LINE_WIDTH = 2;

	//AFポイントで中心から枠線までの距離
	private static final int INNER_RADIUS = 10;

	//下に行くほどYが大きくなる
	//右に行くほどXが大きくなる
	private static void drawFrame(int centerWidth, int centerHeight, int rowIndex, int colIndex) {
		int color = isSelected(rowIndex, colIndex) ? 0xFFFF0000 : 0xFF00FF00;
		//上辺
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight - INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight - INNER_RADIUS + LINE_WIDTH,
			color
		);

		//底辺
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight + INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight + INNER_RADIUS - LINE_WIDTH,
			color
		);

		//左
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight - INNER_RADIUS,
			centerWidth - INNER_RADIUS + LINE_WIDTH,
			centerHeight + INNER_RADIUS,
			color
		);

		//右
		Gui.drawRect(
			centerWidth + INNER_RADIUS - LINE_WIDTH,
			centerHeight - INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight + INNER_RADIUS,
			color
		);
	}
	private static void drawAfPoints(int centerWidth, int centerHeight) {
		for (int rowIndex = ROW_MIN; rowIndex <= ROW_MAX; rowIndex++) {
			for (int colIndex = COL_MIN; colIndex <= COL_MAX; colIndex++) {
				int rowOffset = FRAME_GAP * rowIndex;
				int colOffset = FRAME_GAP * colIndex;

				drawFrame(
					centerWidth + colOffset,
					centerHeight + rowOffset,
					rowIndex,
					colIndex
				);
			}
		}
	}

	@SubscribeEvent
	public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
		if (!isActive() || event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

		ScaledResolution scale = event.getResolution();

		int width = scale.getScaledWidth();
		int height = scale.getScaledHeight();

		int centerWidth = width / 2;
		int centerHeight = height / 2;

		//col = 横(x)
		//row = 縦(y)
		drawAfPoints(centerWidth, centerHeight);

		mc.fontRenderer.drawStringWithShadow("ISO " + getCurrentIsoValue(), centerWidth, height - 30, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("SS " + getCurrentSSValue(), centerWidth, height - 40, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("F " + getCurrentApertureValue(), centerWidth, height - 50, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("AF Drive Mode " + getCurrentDriveMode().getLabel(), centerWidth, height - 60, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow(isBufferFull() ? "Busy" : "",  centerWidth, height - 80, 0xFFFFFF);

		if (isHalfPressed()) {
			mc.fontRenderer.drawStringWithShadow("AF", centerWidth, 0, 0xFFFFFF);
		}
	}
}
