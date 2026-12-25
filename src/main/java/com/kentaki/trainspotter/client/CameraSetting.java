package com.kentaki.trainspotter.client;

import com.kentaki.trainspotter.client.metering.MeteringMode;

import java.util.Arrays;

import static net.minecraft.util.math.MathHelper.clamp;

public class CameraSetting {
	private static int isoIndex = 0;
	private static final int[] ISO = {
		100, 125, 160, 200, 250, 320, 400, 500,
		640, 800, 1000, 1250, 1600, 2000, 2500, 3200,
		4000, 5000, 6400, 8000, 10000, 12800, 16000
	};

	static void updateISO(int delta) {
		isoIndex = clamp(isoIndex + delta, 0, ISO.length - 1);
	}
	public static int getCurrentIsoValue() {
		return ISO[isoIndex];
	}

	private static int ssIndex = 0;
	private static final String[] SS = {
		"1/8000", "1/6400", "1/5000", "1/4000", "1/3200", "1/2500", "1/2000", "1/1600", "1/1250", "1/1000",
		"1/800", "1/640", "1/500", "1/400", "1/320", "1/250", "1/200", "1/160", "1/125", "1/100",
		"1/80", "1/60", "1/50", "1/40", "1/30", "1/25", "1/20", "1/15", "1/13", "1/10",
		"1/8", "1/6", "1/5", "1/4", "1/3", "1/2.5", "1/2", "1/1.6", "1/1.3", "1",
		"1.3", "1.6", "2", "2.5", "3", "4", "5", "6", "8", "10",
		"13", "15", "20", "25", "30"
	};
	private static final double[] SSSecond = {
		1.0 / 8000, 1.0 / 6400, 1.0 / 5000, 1.0 / 4000, 1.0 / 3200,
		1.0 / 2500, 1.0 / 2000, 1.0 / 1600, 1.0 / 1250, 1.0 / 1000,
		1.0 / 800, 1.0 / 640, 1.0 / 500, 1.0 / 400, 1.0 / 320,
		1.0 / 250, 1.0 / 200, 1.0 / 160, 1.0 / 125, 1.0 / 100,
		1.0 / 80, 1.0 / 60, 1.0 / 50, 1.0 / 40, 1.0 / 30,
		1.0 / 25, 1.0 / 20, 1.0 / 15, 1.0 / 13, 1.0 / 10,
		1.0 / 8, 1.0 / 6, 1.0 / 5, 1.0 / 4, 1.0 / 3,
		1.0 / 2.5, 1.0 / 2, 1.0 / 1.6, 1.0 / 1.3, 1.0,
		1.3, 1.6, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0,
		13.0, 15.0, 20.0, 25.0, 30.0
	};

	static void updateSS(int delta) {
		ssIndex = clamp(ssIndex + delta, 0, SS.length - 1);
	}
	public static String getCurrentSSValue() {
		return SS[ssIndex];
	}
	public static double getCurrentSSSeconds() {
		return SSSecond[ssIndex];
	}
	
	private static int apertureIndex = 0;
	private static final double[] APERTURE = {
		1.0, 1.1, 1.2, 1.4, 1.6, 1.8, 2.0, 2.2, 2.5, 2.8, 3.2, 3.5, 4.0, 4.5, 5.0, 5.6,
		6.3, 7.1, 8.0, 9.0, 10.0, 11.0, 13.0, 14.0, 16.0, 18.0, 20.0, 22.0, 25.0, 29.0, 32.0
	};

	static double[] active = Arrays.stream(APERTURE)
		.filter(f -> f >= LensSpec.MAX_APERTURE && f <= LensSpec.MIN_APERTURE)
		.toArray();

	static void updateAperture(int delta) {
		apertureIndex = clamp(apertureIndex + delta, 0, active.length - 1);
	}

	public static double getCurrentApertureValue() {
		return active[apertureIndex];
	}

	private static DriveMode driveMode = DriveMode.SINGLE;

	static void  updateDriveMode() {
		DriveMode[] all = DriveMode.values();
		driveMode = all[(driveMode.ordinal() + 1) % all.length];
	}

	public static DriveMode getCurrentDriveMode() {
		return driveMode;
	}

	private static double focalLength = 70.0;

	public static double getCurrentFocalLength() {
		return focalLength;
	}

	public static double getVerticalFovDegrees() {
		return Math.toDegrees(2.0 * Math.atan(LensSpec.SENSOR_HEIGHT_MM / (2.0 * focalLength)));
	}

	public static void updateFocalLength(double delta) {
		focalLength *= Math.pow(1.05, delta);
		focalLength = clamp(focalLength, LensSpec.MIN_FOCAL, LensSpec.MAX_FOCAL);
	}

	static MeteringMode meteringMode = MeteringMode.EVALUATIVE;

	public static MeteringMode getCurrentMeteringMode() {
		return meteringMode;
	}

	static void updateMeteringMode() {
		MeteringMode[] all = MeteringMode.values();
		meteringMode = all[(meteringMode.ordinal() + 1) % all.length];
	}
}
