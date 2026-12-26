package com.kentaki.trainspotter.client.render.gui;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class PhotoViewer extends GuiScreen {
	//finderHandlerのほうで初期化
	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
	public static final KeyBinding OPEN_VIEWER = new KeyBinding("open photo viewer", Keyboard.KEY_M, Tags.MOD_NAME);

	private List<File> files = new ArrayList<>();

	private boolean loading = false;
	private boolean loaded = false;

	private int index = -1;
	private int imageWidth;
	private int imageHeight;
	private int requestId;
	private String shotText;

	private static final ResourceLocation location = new ResourceLocation(Tags.MOD_ID, "photo_viewer");

	private void release() {
		if (loaded) {
			mc.getTextureManager().deleteTexture(location);
			loaded = false;
		}
	}

	private File getInfoFile(File photo){
		String base = photo.getName().substring(0, photo.getName().lastIndexOf('.'));
		return new File(photo.getParentFile(), base + ".properties");
	}

	private String readShotText(File photo) {
		if (!photo.exists()) return null;

		Properties prop = new Properties();
		File propFile = getInfoFile(photo);
		String ss, aperture, iso, focalLength;

		try {
			try (InputStream in = Files.newInputStream(propFile.toPath())) {
				prop.load(in);
				ss = prop.getProperty("ss", "-");
				aperture = prop.getProperty("aperture", "-");
				iso = prop.getProperty("iso", "-");
				focalLength = prop.getProperty("focal_length", "-");

				//丸める
				focalLength = String.valueOf(Math.round(Double.parseDouble(focalLength)));
			}

			return ss + "  F" + aperture + "  ISO" + iso + "  " + focalLength + "mm";
		} catch (IOException | NumberFormatException e) {
			e.printStackTrace();
			return null;
		}
	}

	private void loadPhoto() {
		release();
		requestId++;

		int prevRequestId = requestId;

		loading = true;
		shotText = null;

		File photo = files.get(index);

		EXECUTOR.execute(() -> {
			try {
				BufferedImage image = ImageIO.read(photo);
				if (image == null) {
					loading = false;
					return;
				}

				String text = readShotText(photo);

				mc.addScheduledTask(() -> {
					if (prevRequestId != requestId) {
						loading = false;
						return;
					}

					loading = false;
					shotText = text;

					imageWidth = image.getWidth();
					imageHeight = image.getHeight();

					loaded = mc.getTextureManager().loadTexture(location, new DynamicTexture(image));
				});
			} catch (IOException e) {
				loading = false;
				e.printStackTrace();
			}
		});
	}

	@SubscribeEvent
	public static void onKeyTyped(InputEvent.KeyInputEvent event) {
		if (OPEN_VIEWER.isPressed()) {
			mc.displayGuiScreen(new PhotoViewer());
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		if (keyCode == Keyboard.KEY_LEFT && index > 0) {
			index--;
			loadPhoto();
		} else if (keyCode == Keyboard.KEY_RIGHT && index < files.size() - 1) {
			index++;
			loadPhoto();
		} else if (keyCode == Keyboard.KEY_DELETE && !files.isEmpty()) {
			GuiYesNo confirmGui = new GuiYesNo(this, "画像を削除しますか?", files.get(index).getName(), index);
			mc.displayGuiScreen(confirmGui);
		} else {
			super.keyTyped(typedChar, keyCode);
		}
	}

	@Override
	public void confirmClicked(boolean result, int id) {
		if (result) {
			File file = files.get(id);

			if (file.delete()) {
				files.remove(id);
				getInfoFile(file).delete();

				if (files.isEmpty()) {
					release();
				} else {
					if (index >= files.size()) {
						index = files.size() - 1;
					}
				}
			}
		}

		mc.displayGuiScreen(this);
	}

	@Override
	public void initGui() {
		File dir = new File(mc.gameDir, "camera");
		if (!dir.exists()) return;

		release();

		List<File> photos = Arrays.stream(dir.listFiles()).filter(v -> v.getName().endsWith(".png") || v.getName().endsWith(".jpg")).sorted(Comparator.comparing(File::getName)).collect(Collectors.toList());

		if (photos.isEmpty()) return;

		if (index == -1 || index >= photos.size()) {
			index = photos.size() - 1;
		}

		files = photos;
		loadPhoto();
	}

	private void drawIndex(int x, int y, int w) {
		String text = index + 1 + "/" + files.size();

		int padding = 5;
		int textWidth = fontRenderer.getStringWidth(text);
		int textHeight = fontRenderer.FONT_HEIGHT;

		int bgWidth = textWidth + padding * 2;
		int bgHeight = textHeight + padding * 2;

		int bgX = x + w - bgWidth - 8;
		int bgY = y + 8;

		drawRect(bgX, bgY, bgX + bgWidth, bgY + bgHeight, 0x99000000);
		drawString(fontRenderer, text, bgX + padding, bgY + padding, 0xFFFFFF);
	}

	private void drawPictureInfos(int x, int y, int w, int h) {
		String info = shotText;
		if(info == null) {
			info = "情報がありません";
		}

		int padding = 8;
		drawString(fontRenderer, info, x + padding, y + h - fontRenderer.FONT_HEIGHT - padding, 0xFFFFFF);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();

		float scale = Math.min((float) this.width / imageWidth, (float) this.height / imageHeight) * 0.9F;

		int w = (int) (imageWidth * scale);
		int h = (int) (imageHeight * scale);

		int x = (int) ((this.width - w) / 2.0);
		int y = (int) ((this.height - h) / 2.0);

		if (loading) {
			drawRect(x, y, x + w, y + h, 0xFF000000);
			drawCenteredString(fontRenderer, "読み込み中", x + w / 2, y + h / 2, 0xFFFFFF);
			return;
		}

		if (!loaded) {
			drawRect(x, y, x + w, y + h, 0xFF000000);
			drawCenteredString(fontRenderer, "画像がありません", x + w / 2, y + h / 2, 0xFFFFFF);
			return;
		}

		GlStateManager.color(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(location);
		drawModalRectWithCustomSizedTexture(x, y, 0, 0, w, h, w, h);

		drawIndex(x, y, w);
		drawPictureInfos(x, y, w, h);
	}

	@Override
	public void onGuiClosed() {
		requestId++;
		release();
	}
}
