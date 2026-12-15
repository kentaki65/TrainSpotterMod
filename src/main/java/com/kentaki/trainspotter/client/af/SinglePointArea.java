package com.kentaki.trainspotter.client.af;

import java.util.Collections;
import java.util.List;

public class SinglePointArea implements AfAreaMode{
	@Override
	public String getLavel() {
		return "1-POINT";
	}

	@Override
	public List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoints
	) {
		return Collections.singletonList(selectedPoints);
	}
}
