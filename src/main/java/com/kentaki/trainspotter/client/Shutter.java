package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.IntBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentDriveMode;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentSSSeconds;
import static com.kentaki.trainspotter.client.ViewfinderHandler.isActive;
import static com.kentaki.trainspotter.client.af.AutoFocus.canRelease;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class Shutter {
	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

	private static final AtomicInteger PENDING_COUNTER = new AtomicInteger(0);
	private static final int MAX_PENDING_COUNT = 12;

	private static boolean wasDown = false;
	private static boolean shotRequested = false;

	private static boolean capturePending = false;

	private static long lastShotTime = 0;
	private static int shotCount = 0;

	//上限30秒 下限1フレーム
	private static long blackoutUntil = 0;

	private static void shoot() {
		//次フレームにキャプチャーするためのフラグを立て、GUIを隠す
		capturePending = true;
		mc.gameSettings.hideGUI = true;

		shotCount++;
		System.out.println("clicked! shotCount: " + shotCount);
	}

	public static boolean isBufferFull(){
		return PENDING_COUNTER.get() >= MAX_PENDING_COUNT;
	}

	public static int getPendingCount() {
		return MAX_PENDING_COUNT - PENDING_COUNTER.get();
	}

	private static void capture() {
		int displayHeight = mc.displayHeight;
		int displayWidth = mc.displayWidth;
		int size = displayHeight * displayWidth;

		IntBuffer pixels = BufferUtils.createIntBuffer(size);

		mc.getFramebuffer().bindFramebuffer(true);

		GL11.glReadPixels(
			0, 0, displayWidth, displayHeight,
			GL12.GL_BGRA,
			GL11.GL_UNSIGNED_BYTE,
			pixels
		);

		String fileName = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss.SSS").format(new Date()) + ".png";

		PENDING_COUNTER.incrementAndGet();
		saveImage(displayWidth, displayHeight, size, fileName, pixels);
	}

	private static void saveImage(
		int displayWidth, int displayHeight, int size,
		String fileName, IntBuffer pixels
	) {
		EXECUTOR.execute(() -> {
			try {
				int[] raw = new int[size];
				pixels.get(raw);

				//反転させる
				int[] flippedRaw = new int[size];
				for (int i = 0; i < displayHeight; i++) {
					System.arraycopy(
						raw,
						i * displayWidth,
						flippedRaw,
						(displayHeight - i - 1) * displayWidth,
						displayWidth
					);
				}

				BufferedImage image = new BufferedImage(displayWidth, displayHeight, BufferedImage.TYPE_INT_RGB);
				image.setRGB(0, 0, displayWidth, displayHeight, flippedRaw, 0, displayWidth);

				File dir = new File(mc.gameDir, "camera");
				if (!dir.exists()) {
					dir.mkdirs();
				}

				File out = new File(dir, fileName);

				ImageIO.write(image, "png", out);
				System.out.println("Saved: " + out.getAbsolutePath());
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				PENDING_COUNTER.decrementAndGet();
			}
		});
	}

	@SubscribeEvent
	public static void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		boolean shootingFrame = false;

		if (capturePending) {
			capture();

			shootingFrame = true;
			capturePending = false;
			mc.gameSettings.hideGUI = false;

			double ms = getCurrentSSSeconds() * 1000;
			blackoutUntil = (long) (System.currentTimeMillis() + ms);
		}

		long now = System.currentTimeMillis();

		boolean isDown = Mouse.isButtonDown(0);
		boolean isBlackout = now <= blackoutUntil || shootingFrame && canRelease();

		//押した瞬間か
		shotRequested = !wasDown && isDown;

		if(isBlackout){
			mc.entityRenderer.setupOverlayRendering();
			Gui.drawRect(0, 0, mc.displayWidth, mc.displayHeight, 0xFF000000);
		}

		boolean willShoot = getCurrentDriveMode() == DriveMode.SINGLE
			? shotRequested && canRelease()
			: now - lastShotTime >= getCurrentDriveMode().getInterval() && canRelease();

		if (isActive() && isDown && willShoot && !isBufferFull() && !isBlackout) {
			shoot();

			shotRequested = false;
			lastShotTime = now;
		}

		wasDown = isDown;
	}
}
