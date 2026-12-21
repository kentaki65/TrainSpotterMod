package com.kentaki.trainspotter.client;

import static com.kentaki.trainspotter.client.CameraSetting.*;

public class CalcUtils {
	static final double DEFAULT_APERTURE = 5.6;
	static final double DEFAULT_SHUTTER_SPEED = 1.0 / 250;
	static final double DEFAULT_ISO = 100;

	private static double log2(Number x){
		return Math.log(x.doubleValue()) / Math.log(2);
	}

	static double calcEV(double aperture, double seconds, double iso){
		return log2(Math.pow(2, aperture) / seconds) - log2(iso / 100.0);
	}

	public static float calcExposureMultiplier(){
		int iso = getCurrentIsoValue();
		double shutterSpeed = getCurrentSSSeconds();
		double aperture = getCurrentApertureValue();

		double defaultEV = calcEV(DEFAULT_APERTURE, DEFAULT_SHUTTER_SPEED, DEFAULT_ISO);
		double settingEV = calcEV(aperture, shutterSpeed, iso);

		return (float) Math.pow(2, defaultEV - settingEV);
	}
}
