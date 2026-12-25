package com.kentaki.trainspotter.client;

import com.kentaki.trainspotter.client.af.AfPoint;
import com.kentaki.trainspotter.client.af.afarea.AfAreaMode;
import com.kentaki.trainspotter.client.render.font.FontLoader;
import com.kentaki.trainspotter.client.render.font.FontRenderer;
import com.kentaki.trainspotter.client.render.font.FontTexture;
import com.kentaki.trainspotter.client.render.gui.PhotoViewer;
import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import net.minecraftforge.client.event.MouseEvent;
import org.lwjgl.input.Mouse;

import java.util.List;

import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.af.AfSelection.*;
import static com.kentaki.trainspotter.client.af.AfSetting.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class FinderHandler {
	public static FontRenderer font;
	private static final Minecraft mc = Minecraft.getMinecraft();

	private static final KeyBinding VIEW_KEY = new KeyBinding("view finder", Keyboard.KEY_C, Tags.MOD_NAME);
	private static final KeyBinding TOGGLE_DRIVE_MODE_KEY = new KeyBinding("toggle drive mode", Keyboard.KEY_R, Tags.MOD_NAME);
	private static final KeyBinding TOGGLE_AFOPERATION_MODE_KEY = new KeyBinding("toggle af operation mode", Keyboard.KEY_G, Tags.MOD_NAME);
	private static final KeyBinding TOGGLE_AF_MODE_KEY = new KeyBinding("toggle af mode mode", Keyboard.KEY_H, Tags.MOD_NAME);
	private static final KeyBinding TOGGLE_METERING_MODE_KEY = new KeyBinding("toggle metering mode", Keyboard.KEY_P, Tags.MOD_NAME);
	private static final KeyBinding LEFT_KEY = new KeyBinding("move left frame", Keyboard.KEY_LEFT, Tags.MOD_NAME);
	private static final KeyBinding RIGHT_KEY = new KeyBinding("move right frame", Keyboard.KEY_RIGHT, Tags.MOD_NAME);
	private static final KeyBinding UP_KEY = new KeyBinding("move up frame", Keyboard.KEY_UP, Tags.MOD_NAME);
	private static final KeyBinding DOWN_KEY = new KeyBinding("move down frame", Keyboard.KEY_DOWN, Tags.MOD_NAME);

	static final SoundEvent SHUTTER_SOUND = new SoundEvent(new ResourceLocation("trainspotter", "camera.shutter")).setRegistryName(Tags.MOD_ID, "camera.shutter");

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
		ClientRegistry.registerKeyBinding(TOGGLE_AFOPERATION_MODE_KEY);
		ClientRegistry.registerKeyBinding(TOGGLE_AF_MODE_KEY);
		ClientRegistry.registerKeyBinding(TOGGLE_METERING_MODE_KEY);

		ClientRegistry.registerKeyBinding(PhotoViewer.OPEN_VIEWER);
	}

	public static void fontInit() throws Exception {
		FontTexture texture = FontLoader.load("fonts/7seg.ttf", 24F);

		font = new FontRenderer(texture);
	}

	@SubscribeEvent
	public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
		event.getRegistry().register(SHUTTER_SOUND);
	}

	@SubscribeEvent
	public static void onKeyInput(InputEvent.KeyInputEvent event) {
		AfAreaMode areaMode = getAreaMode();

		AfPoint selectedPoint = getSelectedPoint();
		List<AfPoint> allPoints = getAllAFPoints();

		if (LEFT_KEY.isPressed() && isActive()) {
			AfPoint point = areaMode.movePoint(selectedPoint, allPoints, 0, -1);
			setSelectedPoint(point);
		}

		if (RIGHT_KEY.isPressed() && isActive()) {
			AfPoint point = areaMode.movePoint(selectedPoint, allPoints, 0, 1);
			setSelectedPoint(point);
		}

		if (UP_KEY.isPressed() && isActive()) {
			AfPoint point = areaMode.movePoint(selectedPoint, allPoints, -1, 0);
			setSelectedPoint(point);
		}

		if (DOWN_KEY.isPressed() && isActive()) {
			AfPoint point = areaMode.movePoint(selectedPoint, allPoints, 1, 0);
			setSelectedPoint(point);
		}

		if (TOGGLE_DRIVE_MODE_KEY.isPressed() && isActive()) {
			updateDriveMode();
		}

		if (TOGGLE_AFOPERATION_MODE_KEY.isPressed() && isActive()) {
			updateAfOperation();
		}

		if (TOGGLE_AF_MODE_KEY.isPressed() && isActive()) {
			updateAfMode();
		}

		if(TOGGLE_METERING_MODE_KEY.isPressed() && isActive()) {
			updateMeteringMode();
		}
	}

	@SubscribeEvent
	public static void onMouseButton(MouseEvent event) {
		if (!isActive() || !event.isButtonstate()) return;

		event.setCanceled(true);

		if (event.getButton() == 0) {
			System.out.println("clicked left");
		}
	}

	@SubscribeEvent
	public static void onWheel(MouseEvent event) {
		int delta = event.getDwheel();
		int dir = Integer.signum(delta);
		if (dir == 0) return;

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
			} else {
				updateFocalLength(dir);
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public static void onFovChanged(EntityViewRenderEvent.FOVModifier event) {
		if (!isActive()) return;

		float vertialFov = (float) getVerticalFovDegrees();
		event.setFOV(vertialFov);
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent event) {
		if (!(mc.mouseHelper instanceof ZoomMouseHelper)) {
			mc.mouseHelper = new ZoomMouseHelper();
		}
	}
}
