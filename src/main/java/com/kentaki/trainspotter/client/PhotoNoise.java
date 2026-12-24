package com.kentaki.trainspotter.client;
import java.util.concurrent.ThreadLocalRandom;

public class PhotoNoise {
	private static final float[] NOISE_TABLE = new float[65536];

	static {
		java.util.Random random = new java.util.Random(12345L);

		for (int i = 0; i < NOISE_TABLE.length; i++) {
			NOISE_TABLE[i] = (float) random.nextGaussian();
		}
	}

	private static int clamp(int value) {
		return Math.max(0, Math.min(255, value));
	}

	static void apply(int[] data, int iso) {
		double sigma = 1.5 * Math.sqrt(iso / 100.0);
		double colorSigma = sigma * 0.3;

		ThreadLocalRandom random = ThreadLocalRandom.current();

		for (int i = 0; i < data.length; i++) {
			int color = data[i];

			int r = (color >> 16) & 0xFF;
			int g = (color >> 8) & 0xFF;
			int b = color & 0xFF;

			// 輝度ノイズ
			float luminanceNoise = NOISE_TABLE[random.nextInt() & 0xFFFF] * (float) sigma;

			// 色ノイズ
			float noiseR = NOISE_TABLE[random.nextInt() & 0xFFFF] * (float) colorSigma;
			float noiseG = NOISE_TABLE[random.nextInt() & 0xFFFF] * (float) colorSigma;
			float noiseB = NOISE_TABLE[random.nextInt() & 0xFFFF] * (float) colorSigma;

			r = clamp((int) (r + luminanceNoise + noiseR + 0.5f));
			g = clamp((int) (g + luminanceNoise + noiseG + 0.5f));
			b = clamp((int) (b + luminanceNoise + noiseB + 0.5f));

			data[i] = (r << 16) | (g << 8) | b;
		}
	}
}
