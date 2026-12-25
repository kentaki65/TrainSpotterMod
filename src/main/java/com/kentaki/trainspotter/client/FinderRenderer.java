package com.kentaki.trainspotter.client;

import com.kentaki.trainspotter.client.af.AfPoint;
import com.kentaki.trainspotter.client.af.AfStatus;
import com.kentaki.trainspotter.client.af.afarea.AfAreaMode;
import com.kentaki.trainspotter.client.af.afarea.AfMeasureMode;
import com.kentaki.trainspotter.client.af.afarea.AllZoneArea;
import com.kentaki.trainspotter.client.render.ExposureMeter;
import com.kentaki.trainspotter.client.render.MeterCanvas;
import com.kentaki.trainspotter.client.render.ViewRect;
import com.kentaki.trainspotter.client.metering.CalcExposure;
import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.kentaki.trainspotter.client.af.AfSetting.getAfOperation;
import static com.kentaki.trainspotter.client.metering.CalcExposure.getCurrentEv;
import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.Shutter.getPendingCount;
import static com.kentaki.trainspotter.client.Shutter.isBufferFull;
import static com.kentaki.trainspotter.client.af.AfSelection.*;
import static com.kentaki.trainspotter.client.FinderHandler.*;
import static com.kentaki.trainspotter.client.af.AfSetting.getAreaMode;
import static com.kentaki.trainspotter.client.af.AutoFocus.*;
import static com.kentaki.trainspotter.client.render.FinderCapture.copyTexture;
import static com.kentaki.trainspotter.client.render.FinderCapture.pasteTexture;
import static org.lwjgl.opengl.GL11.GL_LINE_SMOOTH;

import com.kentaki.trainspotter.client.render.MeterCanvas.RENDER_ROW;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class FinderRenderer {
	private static final Minecraft mc = Minecraft.getMinecraft();

	private static final int LINE_WIDTH = 1;
	private static final int BRACKET_WIDTH = 2;

	//AFポイントで中心から枠線までの距離
	private static final int INNER_RADIUS_UNFOCUSED = 2;
	private static final int INNER_RADIUS_FOCUSED = 6;

	//下に行くほどYが大きくなる
	//右に行くほどXが大きくなる
	private static void drawFrame(int centerWidth, int centerHeight, int radius) {
		int color = 0xFF000000;

		//上辺
		Gui.drawRect(centerWidth - radius, centerHeight - radius, centerWidth + radius, centerHeight - radius + LINE_WIDTH, color);

		//底辺
		Gui.drawRect(centerWidth - radius, centerHeight + radius, centerWidth + radius, centerHeight + radius - LINE_WIDTH, color);

		//左
		Gui.drawRect(centerWidth - radius, centerHeight - radius, centerWidth - radius + LINE_WIDTH, centerHeight + radius, color);

		//右
		Gui.drawRect(centerWidth + radius - LINE_WIDTH, centerHeight - radius, centerWidth + radius, centerHeight + radius, color);
	}

	public enum Direction {
		UP, DOWN, LEFT, RIGHT
	}

	private static void drawBracket(int x, int top, int height, Direction direction) {
		int width = 5;
		int angle = 3;

		GlStateManager.disableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.color(0, 0, 0, 1);
		GL11.glLineWidth(BRACKET_WIDTH);
		GL11.glEnable(GL_LINE_SMOOTH);

		GL11.glBegin(GL11.GL_LINES);

		switch (direction) {
			case LEFT:
				GL11.glVertex2f(x + width, top);
				GL11.glVertex2f(x + angle, top + angle);

				GL11.glVertex2f(x + angle, top + angle);
				GL11.glVertex2f(x + angle, top + height - angle);

				GL11.glVertex2f(x + angle, top + height - angle);
				GL11.glVertex2f(x + width, top + height);
				break;

			case RIGHT:
				GL11.glVertex2f(x, top);
				GL11.glVertex2f(x + width - angle, top + angle);

				GL11.glVertex2f(x + width - angle, top + angle);
				GL11.glVertex2f(x + width - angle, top + height - angle);

				GL11.glVertex2f(x + width - angle, top + height - angle);
				GL11.glVertex2f(x, top + height);
				break;

			default:
				break;
		}

		GL11.glEnd();

		GL11.glLineWidth(1.0f);
		GL11.glDisable(GL_LINE_SMOOTH);
		GlStateManager.color(1, 1, 1, 1);
		GlStateManager.disableBlend();
		GlStateManager.enableTexture2D();
	}

	private static int getInnerRadius(AfPoint point) {
		AfStatus afStatus = getAfStatus();
		Set<AfPoint> focused = getFocusedPoints();
		AfMeasureMode measureMode = getAreaMode().getMeasureMode();

		return (focused.contains(point) && afStatus == AfStatus.FOCUSED) || (getSelectedPoint() == point && measureMode == AfMeasureMode.SELECTED_FIRST) ? INNER_RADIUS_FOCUSED : INNER_RADIUS_UNFOCUSED;
	}

	private static int screenX(ViewRect rect, AfPoint point) {
		return (int) (rect.getCenterX() + point.getShiftX() * rect.getHeight() / 2.0);
	}

	private static int screenY(ViewRect rect, AfPoint point) {
		return (int) (rect.getCenterY() + point.getShiftY() * rect.getHeight() / 2.0);
	}

	private static void drawZoneBrackets(ViewRect rect) {
		AfAreaMode areaMode = getAreaMode();
		if (!areaMode.showsBrackets()) return;

		boolean isAllZone = areaMode instanceof AllZoneArea;
		AfPoint selectedPoint = getSelectedPoint();
		List<AfPoint> activePoints = areaMode.getActivePoints(getAllAFPoints(), selectedPoint);

		List<AfPoint> selectedZonePoints = activePoints.stream().filter(m -> isAllZone || m.getGroup() == selectedPoint.getGroup()).collect(Collectors.toList());

		IntSummaryStatistics statsX = selectedZonePoints.stream().mapToInt(v -> screenX(rect, v)).summaryStatistics();

		IntSummaryStatistics statsY = selectedZonePoints.stream().mapToInt(v -> screenY(rect, v)).summaryStatistics();

		int left = statsX.getMin() - INNER_RADIUS_FOCUSED;
		int right = statsX.getMax() + INNER_RADIUS_FOCUSED;
		int top = statsY.getMin() - INNER_RADIUS_FOCUSED;
		int bottom = statsY.getMax() + INNER_RADIUS_FOCUSED;
		int margin = 3;

		drawBracket(left - margin - 5, top - margin, bottom - top + margin * 2, Direction.LEFT);

		drawBracket(right + margin, top - margin, bottom - top + margin * 2, Direction.RIGHT);
	}

	private static void drawAfPoints(ViewRect rect) {
		List<AfPoint> allAFPoints = getAllAFPoints();

		for (AfPoint point : allAFPoints) {
			int radius = getInnerRadius(point);
			drawFrame(screenX(rect, point), screenY(rect, point), radius);
		}
	}

	private static void drawInfoBar(ViewRect rect) {
		int fontHeight = 12;

		int baseY = (int) ((rect.getTopLeftY() + rect.getHeight() + (40 - fontHeight) / 2.0));
		int x = (int) (rect.getTopLeftX() + rect.getWidth());

		MeterCanvas meterCanvas = new MeterCanvas(baseY, fontHeight);

		AfStatus afstate = getAfStatus();
		String afstr = (afstate == AfStatus.FAILED || afstate == AfStatus.IDLE) ? "" : afstate == AfStatus.FOCUSING ? "◯" : afstate == AfStatus.FOCUSED ? "●" : "";

		meterCanvas.drawText((int) Math.round(x * 0.30), isBufferFull() ? "buSY" : getCurrentSSValue(), RENDER_ROW.TOP_QUARTER, 4);
		meterCanvas.drawText((int) Math.round(x * 0.45), String.valueOf(getCurrentApertureValue()), RENDER_ROW.TOP_QUARTER, 4);
		meterCanvas.drawText((int) Math.round(x * 0.78), "ISO", RENDER_ROW.TOP_QUARTER, 2, false);
		meterCanvas.drawText((int) Math.round(x * 0.85), String.valueOf(getCurrentIsoValue()), RENDER_ROW.TOP_QUARTER, 4);
		meterCanvas.drawText((int) Math.round(x * 0.95), "[" + getPendingCount() + "]", RENDER_ROW.TOP_QUARTER, 4);
		meterCanvas.drawText(x, afstr, RENDER_ROW.TOP_QUARTER, 4, false);


		double ev = getCurrentEv();
		new ExposureMeter((int) Math.round(x * 0.62), meterCanvas).render(ev);
	}

	private static void drawModeLine(ViewRect rect) {
		String[] modeStrings = {
			"METER: " + getCurrentMeteringMode().getLabel(),
			"AF AREA: " + getAreaMode().getLabel(),
			"DRIVE: " + getCurrentDriveMode().getLabel(),
			"AF MODE: " + getAfOperation().getLabel(),
		};
		int totalWidth = 0;
		int spacing = 12;

		for (String s : modeStrings) {
			totalWidth += mc.fontRenderer.getStringWidth(s);
		}
		totalWidth += spacing * (modeStrings.length - 1);

		int x = (int) ((rect.getTopLeftX() + rect.getRight() - totalWidth) / 2);
		int y = (int) Math.round(rect.getBottom() - 20);

		for (String s : modeStrings) {
			mc.fontRenderer.drawStringWithShadow(s, x, y, 0xFFFFFF);
			x += mc.fontRenderer.getStringWidth(s) + spacing;
		}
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
		if (rect == null) return;

		//ファインダーを貼る
		int textureId = copyTexture();
		CalcExposure.update(textureId);

		pasteTexture(textureId, rect);

		//col = 横(x) row = 縦(y)
		drawAfPoints(rect);

		//ブランケットを描画する
		drawZoneBrackets(rect);

		//下のバーを書く
		drawInfoBar(rect);

		drawModeLine(rect);
	}
}
