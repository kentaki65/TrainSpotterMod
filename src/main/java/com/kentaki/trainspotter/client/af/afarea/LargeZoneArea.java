package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AFGroup;
import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LargeZoneArea implements AfAreaMode{

	@Override
	public String getLabel() {
		return "Large Zone";
	}

	@Override
	public AfMeasureMode getMeasureMode() {
		return AfMeasureMode.NEAREST_FIRST;
	}

	@Override
	public List<AfPoint> getActivePoints(List<AfPoint> allPoints, AfPoint selectedPoint) {
		List<AfPoint> activePoints = new ArrayList<>();
		activePoints.add(selectedPoint);

		AFGroup group = selectedPoint.getGroup();

		activePoints.addAll(
			allPoints.stream()
				.filter(afPoint -> afPoint.getGroup() == group && afPoint != selectedPoint)
				.collect(Collectors.toList())
		);

		return activePoints;
	}
}
