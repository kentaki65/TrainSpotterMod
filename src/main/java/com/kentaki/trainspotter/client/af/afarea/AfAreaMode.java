package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.List;

public interface AfAreaMode {
	String getLabel();

	AfMeasureMode getMeasureMode();
	
	List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoint
	);
}
