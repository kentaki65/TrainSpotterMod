package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.Collections;
import java.util.List;

public class SinglePointArea implements AfAreaMode {
	@Override
	public String getLabel() {
		return "1-POINT";
	}

	@Override
	public AfMeasureMode getMeasureMode() {
		return AfMeasureMode.SELECTED_FIRST;
	}

	@Override
	public List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoints
	) {
		return Collections.singletonList(selectedPoints);
	}
}
