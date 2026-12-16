package com.kentaki.trainspotter.client.af;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AfSelection {
	//px / 120

	//SIDE 18px
	private static final double FRAME_SPACING_SIDE = 0.17;

	//CENTER
	private static final double FRAME_COL_SPACING_CENTER = 0.16;
	private static final double FRAME_ROW_SPACING_CENTER = 0.19;

	private static final List<AfPoint> AF_POINTS = new ArrayList<>();
	private static final String[] AF_POINT_LAYOUT = {
		"SSSS.CCCCC.SSSS",
		"SSSS.CCCCC.SSSS",
		"SSSS.CCCCC.SSSS",
		"SSSS.CCCCC.SSSS",
		"SSSS.CCCCC.SSSS"
	};

	private static AfPoint selectedPoint;

	static {
		for (int rowIndex = 0; rowIndex < AF_POINT_LAYOUT.length; rowIndex++) {
			int groupIndex = 0;

			for (int colIndex = 0; colIndex < AF_POINT_LAYOUT[rowIndex].length(); colIndex++) {
				int row = rowIndex - AF_POINT_LAYOUT.length / 2;
				int col = colIndex - AF_POINT_LAYOUT[rowIndex].length() / 2;
				char symbol = AF_POINT_LAYOUT[rowIndex].charAt(colIndex);

				double shiftX;
				double shiftY;

				if(symbol == '.'){
					groupIndex++;
				}

				AFGroup group = AFGroup.values()[groupIndex];

				if(symbol == 'C'){ //Center
					shiftX = col * FRAME_COL_SPACING_CENTER;
					shiftY = row * FRAME_ROW_SPACING_CENTER;

					AF_POINTS.add(new AfPoint(row, col, shiftX, shiftY, group));
				}else if(symbol == 'S'){ //Side
					shiftX = col * FRAME_SPACING_SIDE;
					shiftY = row * FRAME_SPACING_SIDE;

					AF_POINTS.add(new AfPoint(row, col, shiftX, shiftY, group));
				}
			}
		}

		selectedPoint = getCenterPoint();
	}

	public static List<AfPoint> getAllAFPoints() {
		return Collections.unmodifiableList(AF_POINTS);
	}

	private static AfPoint getCenterPoint(){
		int rowCenter = (AF_POINT_LAYOUT.length - 1) / 2;
		int colCenter = AF_POINT_LAYOUT[rowCenter].length() / 2;
		
		return AF_POINTS.get(colCenter);
	};

	public static void movePoint( int rowDelta, int colDelta) {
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

	public static AfPoint getSelectedPoint() {
		return selectedPoint;
	}
	public static boolean isSelected(AfPoint point) {
		return point == selectedPoint;
	}
}
