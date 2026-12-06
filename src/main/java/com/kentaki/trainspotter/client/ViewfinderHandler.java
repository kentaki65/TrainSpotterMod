package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import net.minecraftforge.client.event.MouseEvent;
import org.lwjgl.input.Mouse;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ViewfinderHandler {
	private static final Minecraft mc = Minecraft.getMinecraft();

	private static final int FRAME_GAP = 40;
	private static final int LINE_WIDTH = 2;

	//AFポイントで中心から枠線までの距離
	private static final int INNER_RADIUS = 10;

	private static final int ROW_MIN = -1;
	private static final int ROW_MAX = 1;

	private static final int COL_MIN = -2;
	private static final int COL_MAX = 2;

	private static int isoIndex = 0;
	private static final int[] ISO = {
		100, 125, 160, 200, 250, 320, 400,
		500, 640, 800, 1000, 1250, 1600, 2000,
		2500, 3200, 4000, 5000, 6400, 8000, 10000,
		12800, 16000, 20000, 25600, 32000, 40000, 51200
	};

	private static int ssIndex = 0;
	private static final String[] SS = {
		"1/8000", "1/6400", "1/5000", "1/4000", "1/3200", "1/2500", "1/2000", "1/1600", "1/1250", "1/1000",
		"1/800", "1/640", "1/500", "1/400", "1/320", "1/250", "1/200", "1/160", "1/125", "1/100",
		"1/80", "1/60", "1/50", "1/40", "1/30", "1/25", "1/20", "1/15", "1/13", "1/10",
		"1/8", "1/6", "1/5", "1/4", "1/3", "1/2.5", "1/2", "1/1.6", "1/1.3", "1",
		"1.3", "1.6", "2", "2.5", "3", "4", "5", "6", "8", "10",
		"13", "15", "20", "25", "30"
	};

	private static int apertureIndex = 0;
	private static final double[] APERTURE = {
		2.8, 3.2, 3.5,
		4.0, 4.5, 5.0,
		5.6, 6.3, 7.1,
		8.0, 9.0, 10.0,
		11.0, 13.0, 14.0,
		16.0, 18.0, 20.0,
		22.0
	};

	private static DriveMode driveMode = DriveMode.SINGLE;

	private static final KeyBinding VIEW_KEY = new KeyBinding(
		"view finder", Keyboard.KEY_C, Tags.MOD_NAME
	);
	private static final KeyBinding TOGGLE_DRIVE_MODE = new KeyBinding(
		"toggle drive mode", Keyboard.KEY_R, Tags.MOD_NAME
	);
	private static final KeyBinding LEFT_KEY = new KeyBinding(
		"move left frame", Keyboard.KEY_LEFT, Tags.MOD_NAME
	);
	private static final KeyBinding RIGHT_KEY = new KeyBinding(
		"move right frame", Keyboard.KEY_RIGHT, Tags.MOD_NAME
	);
	private static final KeyBinding UP_KEY = new KeyBinding(
		"move up frame", Keyboard.KEY_UP, Tags.MOD_NAME
	);
	private static final KeyBinding DOWN_KEY = new KeyBinding(
		"move down frame", Keyboard.KEY_DOWN, Tags.MOD_NAME
	);

	private static int selectCol = 0;
	private static int selectRow = 0;


	public static boolean isActive() {
		return VIEW_KEY.isKeyDown();
	}

	public static boolean isHalfPressed() {
		return isActive() && Mouse.isButtonDown(1);
	}

	public static void keyRegister() {
		ClientRegistry.registerKeyBinding(VIEW_KEY);
		ClientRegistry.registerKeyBinding(LEFT_KEY);
		ClientRegistry.registerKeyBinding(RIGHT_KEY);
		ClientRegistry.registerKeyBinding(UP_KEY);
		ClientRegistry.registerKeyBinding(DOWN_KEY);
		ClientRegistry.registerKeyBinding(TOGGLE_DRIVE_MODE);
	}

	private static int clamp(int val, int min, int max) {
		return Math.max(Math.min(val, max), min);
	}

	private static void drawFrame(int centerWidth, int centerHeight, int rowIndex, int colIndex) {
		//下に行くほどYが大きくなる
		//右に行くほどXが大きくなる
		int color = (rowIndex == selectRow) && (colIndex == selectCol) ? 0xFFFF0000 : 0xFF00FF00;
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

	@SubscribeEvent
	public static void onKeyInput(InputEvent.KeyInputEvent event) {
		if (LEFT_KEY.isPressed() && isActive()) {
			selectCol = clamp(--selectCol, COL_MIN, COL_MAX);
		}

		if (RIGHT_KEY.isPressed() && isActive()) {
			selectCol = clamp(++selectCol, COL_MIN, COL_MAX);
		}

		if (UP_KEY.isPressed() && isActive()) {
			selectRow = clamp(--selectRow, ROW_MIN, ROW_MAX);
		}

		if (DOWN_KEY.isPressed() && isActive()) {
			selectRow = clamp(++selectRow, ROW_MIN, ROW_MAX);
		}

		if(TOGGLE_DRIVE_MODE.isPressed() && isActive()) {
			DriveMode[] all = DriveMode.values();
			driveMode = all[(driveMode.ordinal() + 1) % all.length];
		}
	}

	@SubscribeEvent
	public static void onMouseButton(MouseEvent event) {
		if(isActive() && event.isButtonstate()){
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onWheel(MouseEvent event) {
		int delta = event.getDwheel();
		int dir = Integer.signum(delta);
		if(dir == 0) return;

		if (isActive()) {
			if (GuiScreen.isAltKeyDown()) {
				isoIndex = clamp(isoIndex + dir, 0, ISO.length - 1);
				event.setCanceled(true);
			} else if (GuiScreen.isShiftKeyDown()) {
				ssIndex = clamp(ssIndex + dir, 0, SS.length - 1);
				event.setCanceled(true);
			} else if (GuiScreen.isCtrlKeyDown()) {
				apertureIndex = clamp(apertureIndex + dir, 0, APERTURE.length - 1);
				event.setCanceled(true);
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

		mc.fontRenderer.drawStringWithShadow("ISO " + ISO[isoIndex], centerWidth, height - 30, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("SS " + SS[ssIndex], centerWidth, height - 40, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("F " + APERTURE[apertureIndex], centerWidth, height - 50, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow("AF Drive Mode " + driveMode.getLabel(),  centerWidth, height - 60, 0xFFFFFF);

		if(isHalfPressed()){
			mc.fontRenderer.drawStringWithShadow("AF", centerWidth, 0,  0xFFFFFF);
		}
	}
}
