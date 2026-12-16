package com.kentaki.trainspotter.client;
import com.kentaki.trainspotter.client.af.AfPoint;
import com.kentaki.trainspotter.client.af.AfStatus;
import com.kentaki.trainspotter.client.gui.ExposureMeter;
import com.kentaki.trainspotter.client.gui.MeterCanvas;
import com.kentaki.trainspotter.client.gui.ViewRect;
import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.Shutter.getPendingCount;
import static com.kentaki.trainspotter.client.Shutter.isBufferFull;
import static com.kentaki.trainspotter.client.af.AfSelection.*;
import static com.kentaki.trainspotter.client.ViewfinderHandler.*;
import static com.kentaki.trainspotter.client.af.AfSetting.getAreaMode;
import static com.kentaki.trainspotter.client.af.AutoFocus.getAfStatus;
import static com.kentaki.trainspotter.client.gui.FinderCapture.pasteTexture;

import com.kentaki.trainspotter.client.gui.MeterCanvas.RENDER_ROW;


@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ViewfinderRenderer {
	private static final int LINE_WIDTH = 1;

	//AFポイントで中心から枠線までの距離
	private static final int INNER_RADIUS_UNFOCUSED = 2;
	private static final int INNER_RADIUS_FOCUSED = 6;

	//下に行くほどYが大きくなる
	//右に行くほどXが大きくなる
	private static void drawFrame(int centerWidth, int centerHeight, int radius) {
		int color = 0xFF000000;

		//上辺
		Gui.drawRect(
			centerWidth - radius,
			centerHeight - radius,
			centerWidth + radius,
			centerHeight - radius + LINE_WIDTH,
			color
		);

		//底辺
		Gui.drawRect(
			centerWidth - radius,
			centerHeight + radius,
			centerWidth + radius,
			centerHeight + radius - LINE_WIDTH,
			color
		);

		//左
		Gui.drawRect(
			centerWidth - radius,
			centerHeight - radius,
			centerWidth - radius + LINE_WIDTH,
			centerHeight + radius,
			color
		);

		//右
		Gui.drawRect(
			centerWidth + radius - LINE_WIDTH,
			centerHeight - radius,
			centerWidth + radius,
			centerHeight + radius,
			color
		);
	}

	private static void drawGrids(ViewRect rect) {
		int splitX = 6;
		int splitY = 4;
		int lineWidth = 1;

		double dtX = rect.getWidth() / splitX;
		double dtY = rect.getHeight() / splitY;

		int left = (int) rect.getTopLeftX();
		int top = (int) rect.getTopLeftY();
		int right = (int) rect.getRight();
		int bottom = (int) rect.getBottom();

		// 縦線
		for (int i = 1; i < splitX; i++) {
			int x = (int) (left + dtX * i);
			Gui.drawRect(x, top, x + lineWidth, bottom, 0xFF000000);
		}

		// 横線
		for (int i = 1; i < splitY; i++) {
			int y = (int) (top + dtY * i);
			Gui.drawRect(left, y, right, y + lineWidth, 0xFF000000);
		}
	}
	private static void drawAfPoints(ViewRect rect) {
		List<AfPoint> allAFPoints = getAllAFPoints();
		List<AfPoint> activePoints = getAreaMode().getActivePoints(allAFPoints, getSelectedPoint());

		for(AfPoint point : allAFPoints) {
			int radius = activePoints.contains(point) ? INNER_RADIUS_FOCUSED : INNER_RADIUS_UNFOCUSED;

			drawFrame(
				(int) (rect.getCenterX() + point.getShiftX() * rect.getHeight() / 2.0),
				(int) (rect.getCenterY() + point.getShiftY() * rect.getHeight() / 2.0),
				radius
			);
		}
	}
	private static void drawInfoBar(ViewRect rect) {
		int fontHeight = 12;

		int baseY = (int) ((rect.getTopLeftY() + rect.getHeight() + (40 - fontHeight) / 2.0));
		int x = (int) (rect.getTopLeftX() + rect.getWidth());

		MeterCanvas canvas = new MeterCanvas(baseY, fontHeight);

		AfStatus afstate = getAfStatus();
		String afstr = (afstate == AfStatus.FAILED || afstate == AfStatus.IDLE) ? "" : afstate == AfStatus.FOCUSING ? "◯" : afstate == AfStatus.FOCUSED ? "●" : "";

		canvas.drawText(
			(int) Math.round(x * 0.30),
			isBufferFull() ? "buSY" : getCurrentSSValue(),
			RENDER_ROW.TOP_QUARTER, 4
		);

		canvas.drawText(
			(int) Math.round(x * 0.45),
			String.valueOf(getCurrentApertureValue()),
			RENDER_ROW.TOP_QUARTER, 4
		);

		canvas.drawText(
			(int) Math.round(x * 0.78),
			"ISO",
			RENDER_ROW.TOP_QUARTER, 2, false
		);

		canvas.drawText(
			(int) Math.round(x * 0.85),
			String.valueOf(getCurrentIsoValue()),
			RENDER_ROW.TOP_QUARTER, 4
		);

		canvas.drawText(
			(int) Math.round(x * 0.95),
			"[" + getPendingCount() + "]",
			RENDER_ROW.TOP_QUARTER, 4
		);

		canvas.drawText(
			x, afstr, RENDER_ROW.TOP_QUARTER,
			4, false
		);

		new ExposureMeter((int) Math.round(x * 0.62), canvas).render(0);
	}

	@SubscribeEvent
	public static void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
		if (!isActive()) return;

		switch (event.getType()) {
			case HOTBAR:
			case HEALTH:
			case FOOD:
			case ARMOR:
			case EXPERIENCE:
			case AIR:
				event.setCanceled(true);
				break;

			default:
				break;
		}
	}

	@SubscribeEvent
	public static void onRenderHand(RenderHandEvent event) {
		if (!isActive()) return;

		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
		if (!isActive() || event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

		ScaledResolution scale = event.getResolution();

		int width = scale.getScaledWidth();
		int height = scale.getScaledHeight();

		ViewRect rect = ViewRect.create(width, height, 20, 40);
		if(rect == null) return;

		//ファインダーを貼る
		pasteTexture(rect);

		//グリッドを書く
		//drawGrids(rect);

		//col = 横(x) row = 縦(y)
		drawAfPoints(rect);

		//下のバーを書く
		drawInfoBar(rect);
	}
}
