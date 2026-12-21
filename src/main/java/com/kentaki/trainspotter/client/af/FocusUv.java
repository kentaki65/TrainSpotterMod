package com.kentaki.trainspotter.client.af;

public class FocusUv {
	private final float u;
	private final float v;

	private FocusUv(float u, float v) {
		this.u = u;
		this.v = v;
	}

	public static FocusUv create(AfPoint point, float aspect) {
		float u = (float) (0.5 + point.getShiftX() * 0.5 * aspect);
		float v = (float) (0.5 - point.getShiftY() * 0.5);

		return new FocusUv(u, v);
	}

	public float getU() {
		return u;
	}

	public float getV() {
		return v;
	}
}
