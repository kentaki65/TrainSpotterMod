package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.List;

public interface AfAreaMode {
	String getLabel();

	default boolean showsBrackets() { return false; }

	default AfPoint movePoint(
		AfPoint selectedPoint,
		List<AfPoint> allPoints,
		int rowDelta, int colDelta
	) {
		int baseCol = selectedPoint.getCol();
		int baseRow = selectedPoint.getRow();

		AfPoint best = null;
		int bestDist = Integer.MAX_VALUE;

		for (AfPoint point : allPoints) {
			int dist;

			if (colDelta != 0) {
				if (point.getRow() != baseRow) continue;
				dist = (point.getCol() - baseCol) * colDelta;

			} else if (rowDelta != 0) {
				if (point.getCol() != baseCol) continue;
				dist = (point.getRow() - baseRow) * rowDelta;

			} else {
				continue;
			}

			if (dist <= 0) continue;

			if (dist < bestDist) {
				bestDist = dist;
				best = point;
			}
		}

		return best != null ? best : selectedPoint;
	}

	AfMeasureMode getMeasureMode();

	List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoint
	);
}
