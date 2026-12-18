package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
import java.util.List;

public class AllZoneArea implements AfAreaMode{

	@Override
	public String getLabel() {
		return "AUTO";
	}

	@Override
	public boolean showsBrackets(){
		return true;
	}

	@Override
	public AfMeasureMode getMeasureMode() {
		return AfMeasureMode.NEAREST_FIRST;
	}

	@Override
	public List<AfPoint> getActivePoints(List<AfPoint> allPoints, AfPoint selectedPoint) {
		List<AfPoint> activePoints = new ArrayList<>();
		activePoints.add(selectedPoint);

		activePoints.addAll(allPoints);
		return activePoints;
	}
}
