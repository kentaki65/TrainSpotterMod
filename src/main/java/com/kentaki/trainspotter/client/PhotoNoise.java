package com.kentaki.trainspotter.client;

import java.awt.image.BufferedImage;
import java.util.concurrent.ThreadLocalRandom;

public class PhotoNoise {
	private static int clamp(int value) {
		return Math.max(0, Math.min(255, value));
	}

	static void apply(BufferedImage image, int iso){
		int w =  image.getWidth();
		int h =  image.getHeight();

		double sigma = 1.5 * Math.sqrt(iso / 100.0);
		double colorSigma = sigma * 0.3;

		ThreadLocalRandom random = ThreadLocalRandom.current();
		int[] colors = image.getRGB(0, 0, w, h, null, 0, w);

		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int index = y * w + x;
				int color = colors[index];

				int a = (color >> 24) & 0xFF;
				int r = (color >> 16) & 0xFF;
				int g = (color >> 8) & 0xFF;
				int b = color & 0xFF;

				double luminanceNoise = random.nextGaussian() * sigma;

				double noiseR = random.nextGaussian() * colorSigma;
				double noiseG = random.nextGaussian() * colorSigma;
				double noiseB = random.nextGaussian() * colorSigma;

				r = clamp((int) Math.round(r + luminanceNoise + noiseR));
				g = clamp((int) Math.round(g + luminanceNoise + noiseG));
				b = clamp((int) Math.round(b + luminanceNoise + noiseB));

				colors[index] = (a << 24) | (r << 16) | (g << 8) | b;
			}
		}

		image.setRGB(0, 0, w, h, colors, 0, w);
	}
}
