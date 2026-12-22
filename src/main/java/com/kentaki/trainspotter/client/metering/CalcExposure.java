package com.kentaki.trainspotter.client.metering;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;

import static com.kentaki.trainspotter.client.CameraSetting.*;

public class CalcExposure {
	static final double DEFAULT_APERTURE = 5.6;
	static final double DEFAULT_SHUTTER_SPEED = 1.0 / 250;
	static final double DEFAULT_ISO = 100;

	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final ByteBuffer buffer = BufferUtils.createByteBuffer(128 * 128 * 4);

	private static int counter = 0;
	private static double targetEv;
	private static double currentEv;

	private static double log2(Number x) {
		return Math.log(x.doubleValue()) / Math.log(2);
	}

	private static double toLinear(double srgb) {
		if (srgb <= 0.04045) return srgb / 12.92;
		return Math.pow((srgb + 0.055) / 1.055, 2.4);
	}

	static double calcEV(double aperture, double seconds, double iso) {
		return log2(Math.pow(aperture, 2) / seconds) - log2(iso / 100.0);
	}

	public static float calcExposureMultiplier() {
		int iso = getCurrentIsoValue();
		double shutterSpeed = getCurrentSSSeconds();
		double aperture = getCurrentApertureValue();

		double defaultEV = calcEV(DEFAULT_APERTURE, DEFAULT_SHUTTER_SPEED, DEFAULT_ISO);
		double settingEV = calcEV(aperture, shutterSpeed, iso);

		return (float) Math.pow(2, defaultEV - settingEV);
	}

	public static double calcExposure(int textureId) {
		GlStateManager.bindTexture(textureId);
		GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);

		int level = Math.max(0, (int) Math.floor(log2(Math.min(mc.displayWidth, mc.displayHeight))) - 5);

		int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, level, GL11.GL_TEXTURE_WIDTH);
		int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, level, GL11.GL_TEXTURE_HEIGHT);

		GL11.glGetTexImage(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

		double totalWeight = 0;
		double totalLuminance = 0;

		double aspect = mc.displayWidth / (double) mc.displayHeight;
		MeteringMode mode = getCurrentMeteringMode();
		
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int base = (y * w + x) * 4;
				int r = buffer.get(base) & 0xFF;
				int g = buffer.get(base + 1) & 0xFF;
				int b = buffer.get(base + 2) & 0xFF;

				double linearR = toLinear(r / 255.0);
				double linearG = toLinear(g / 255.0);
				double linearB = toLinear(b / 255.0);

				double luminance = 0.2126 * linearR + 0.7152 * linearG + 0.0722 * linearB;

				double nx = (x + 0.5) / w - 0.5;
				double ny = (y + 0.5) / h - 0.5;

				double dx = nx * aspect;
				double dy = ny;

				double weight = mode.weight(dx, dy, aspect);

				totalWeight += weight;
				totalLuminance += luminance * weight;
			}
		}

		double averageLuminance = totalWeight > 1e-6
			? totalLuminance / totalWeight
			: currentEv;

		return log2(Math.max(1e-6, averageLuminance) / 0.18);
	}

	public static void update(int textureId) {
		counter++;
		if (counter % 4 == 0) targetEv = calcExposure(textureId);
		currentEv += (targetEv - currentEv) * 0.2;
	}

	public static double getCurrentEv() {
		return currentEv;
	}
}
