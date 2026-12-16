package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
import java.util.List;

public class ExpandCrossArea implements AfAreaMode {
	private static List<AfPoint> getAroundPoints(
		AfPoint selectedPoint,
		List<AfPoint> allPoints
	) {
		int baseCol = selectedPoint.getCol();
		int baseRow = selectedPoint.getRow();

		List<AfPoint> aroundPoints = new ArrayList<>();

		for (AfPoint point : allPoints) {
			int distance = Math.abs(point.getRow() - baseRow) + Math.abs(point.getCol() - baseCol);

			if (distance == 1) {
				aroundPoints.add(point);
			}
		}

		return aroundPoints;
	}

	@Override
	public String getLabel() {
		return "EXPAND CROSS";
	}

	@Override
	public AfMeasureMode getMeasureMode() {
		return AfMeasureMode.SELECTED_FIRST;
	}

	@Override
	public List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoint
	) {
		List<AfPoint> activePoints = new ArrayList<>();
		activePoints.add(selectedPoint);

		activePoints.addAll(getAroundPoints(selectedPoint, allPoints));
		return activePoints;
	}
}
