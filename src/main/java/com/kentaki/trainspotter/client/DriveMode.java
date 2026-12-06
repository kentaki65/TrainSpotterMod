package com.kentaki.trainspotter.client;

public enum DriveMode {
	SINGLE("S", 0),
	CONTINUOUS_LOW("H", 333), //3コマ/秒
	CONTINUOUS_HIGH("H+", 100), //10コマ/秒
	SILENT_CONTINUOUS("SH", 250); //サイレント連射 4コマ/秒
	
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
