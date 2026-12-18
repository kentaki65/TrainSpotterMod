package com.kentaki.trainspotter.client.af;

public class AfMeasurement {
	private final AfPoint point;
	private final double depth;

	private AfMeasurement(AfPoint point, double depth) {
		this.point = point;
		this.depth = depth;
	}

	public static AfMeasurement create(AfPoint point, double depth) {
		return new AfMeasurement(point, depth);
	}

	public AfPoint getPoint() {
		return point;
	}

	public double getDepth() {
		return depth;
	}
}
