package com.kentaki.trainspotter.client;

public enum DriveMode {
	SINGLE("S", 0),
	CONTINUOUS_LOW("Cl", 250), //4コマ/秒
	CONTINUOUS_HIGH("Ch", 125); //8コマ/秒

	private final String label;
	private final int interval;

	DriveMode(String label, int interval){
		this.label = label;
		this.interval = interval;
	}

	public String getLabel() {
		return label;
	}

	public int getInterval() {
		return interval;
	}
}
