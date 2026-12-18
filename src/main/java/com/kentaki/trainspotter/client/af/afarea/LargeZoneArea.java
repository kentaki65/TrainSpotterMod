package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AFGroup;
import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class LargeZoneArea implements AfAreaMode {

	@Override
	public String getLabel() {
		return "Large Zone";
	}

	@Override
	public AfMeasureMode getMeasureMode() {
		return AfMeasureMode.NEAREST_FIRST;
	}

	@Override
	public boolean showsBrackets() {
		return true;
	}

	@Override
	public AfPoint movePoint(
		AfPoint selectedPoint,
		List<AfPoint> allPoints,
		int rowDelta, int colDelta
	) {
		if (colDelta != 0) {
			int index = selectedPoint.getGroup().ordinal() + colDelta;
			if (index < 0 || index >= AFGroup.values().length) {
				return selectedPoint;
			}

			AFGroup nextGroup = AFGroup.values()[index];
			List<AfPoint> nextPoints = allPoints.stream()
				.filter(v -> v.getGroup() == nextGroup)
				.filter(v -> v.getRow() == selectedPoint.getRow())
				.collect(Collectors.toList());

			if (colDelta > 0) {
				return nextPoints.stream()
					.min(Comparator.comparingInt(AfPoint::getCol))
					.orElse(selectedPoint);
			} else {
				return nextPoints.stream()
					.max(Comparator.comparingInt(AfPoint::getCol))
					.orElse(selectedPoint);
			}
		}

		return selectedPoint;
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
