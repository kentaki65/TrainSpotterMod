package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import net.minecraftforge.client.event.MouseEvent;
import org.lwjgl.input.Mouse;

import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.AfSelection.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ViewfinderHandler {
	private static final KeyBinding VIEW_KEY = new KeyBinding(
		"view finder", Keyboard.KEY_C, Tags.MOD_NAME
	);
	private static final KeyBinding TOGGLE_DRIVE_MODE_KEY = new KeyBinding(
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
		ClientRegistry.registerKeyBinding(TOGGLE_DRIVE_MODE_KEY);
	}

	@SubscribeEvent
	public static void onKeyInput(InputEvent.KeyInputEvent event) {
		if (LEFT_KEY.isPressed() && isActive()) {
			setSelectCol(-1);
		}

		if (RIGHT_KEY.isPressed() && isActive()) {
			setSelectCol(+1);
		}

		if (UP_KEY.isPressed() && isActive()) {
			setSelectRow(-1);
		}

		if (DOWN_KEY.isPressed() && isActive()) {
			setSelectRow(+1);
		}

		if(TOGGLE_DRIVE_MODE_KEY.isPressed() && isActive()) {
			updateDriveMode();
		}
	}

	@SubscribeEvent
	public static void onMouseButton(MouseEvent event) {
		if(!isActive() || !event.isButtonstate()) return;

		event.setCanceled(true);

		if(event.getButton() == 0) {
			System.out.println("clicked left");
		}
	}

	@SubscribeEvent
	public static void onWheel(MouseEvent event) {
		int delta = event.getDwheel();
		int dir = Integer.signum(delta);
		if(dir == 0) return;

		if (isActive()) {
			if (GuiScreen.isAltKeyDown()) {
				updateISO(dir);
				event.setCanceled(true);
			} else if (GuiScreen.isShiftKeyDown()) {
				updateSS(dir);
				event.setCanceled(true);
			} else if (GuiScreen.isCtrlKeyDown()) {
				updateAperture(dir);
				event.setCanceled(true);
			}
		}
	}
}
