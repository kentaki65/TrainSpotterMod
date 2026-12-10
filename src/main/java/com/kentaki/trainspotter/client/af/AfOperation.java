package com.kentaki.trainspotter.client.af;

public enum AfOperation {
	ONE_SHOT("ONE SHOT"),
	AI_SERVO("AI SERVO"),
	AI_FOCUS("AI FOCUS");

	private final String label;

	private AfOperation(String label) {
		this.label = label;
	}
	public String getLabel() {
		return label;
	}
}
