package com.kentaki.trainspotter.client.metering;

public enum MeteringMode {
	EVALUATIVE("評価", 0),
	PARTIAL("部分", 0.065),
	SPOT("スポット", 0.025),
	CENTER_WEIGHTED("中央重点", 0);

	private final String label;
	private final double areaFraction;

	MeteringMode(String label, double areaFraction) {
		this.label = label;
		this.areaFraction = areaFraction;
	}

	public double weight(double dx, double dy, double aspect) {
		double d = Math.hypot(dx, dy);
		switch (this) {
			case SPOT:
			case PARTIAL:
				double r = Math.sqrt(areaFraction * aspect / Math.PI);
				return d <= r ? 1.0 : 0.0;
			case CENTER_WEIGHTED: {
				double sigma = 0.35;
				return Math.exp(-(d / sigma) * (d / sigma));
			}
			default: {
				double sigma = 0.65;
				return Math.exp(-(d / sigma) * (d / sigma));
			}
		}
	}

	public String getLabel() {
		return label;
	}
}
