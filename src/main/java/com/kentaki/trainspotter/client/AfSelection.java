package com.kentaki.trainspotter.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AfSelection {
	private static final List<AfPoint> AF_POINTS = new ArrayList<>();
	private static final String[] AF_POINT_LAYOUT = {
		"####.#####.####",
		"####.#####.####",
		"####.#####.####",
		"####.#####.####",
		"####.#####.####"
	};

	private static AfPoint selectedPoint;

	static {
		for (int rowIndex = 0; rowIndex < AF_POINT_LAYOUT.length; rowIndex++) {
			for (int colIndex = 0; colIndex < AF_POINT_LAYOUT[rowIndex].length(); colIndex++) {
				if (AF_POINT_LAYOUT[rowIndex].charAt(colIndex) == '#') {
					int row = rowIndex - AF_POINT_LAYOUT.length / 2;
					int col = colIndex - AF_POINT_LAYOUT[rowIndex].length() / 2;

					AF_POINTS.add(new AfPoint(row, col));
				}
			}
		}

		selectedPoint = AF_POINTS.get(0);
	}

	static List<AfPoint> getAFPoints() {
		return Collections.unmodifiableList(AF_POINTS);
	}

	static void movePoint( int rowDelta, int colDelta) {
		int baseCol = selectedPoint.getCol();
		int baseRow = selectedPoint.getRow();

		AfPoint best = null;
		int bestDist = Integer.MAX_VALUE;

		for (AfPoint point : AF_POINTS) {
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

		if (best != null) {
			selectedPoint = best;
		}
	}

	static boolean isSelected(AfPoint point) {
		return point == selectedPoint;
	}
}
