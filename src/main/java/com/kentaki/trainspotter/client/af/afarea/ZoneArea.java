package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AFGroup;
import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

import static net.minecraft.util.math.MathHelper.clamp;

public class ZoneArea implements AfAreaMode {
	private static final int ZONE_ROWS = 3;

	private static List<AfPoint> getZonePoints(
		AfPoint selectedPoint,
		List<AfPoint> allPoints
	) {
		List<AfPoint> aroundPoints = new ArrayList<>();
		AFGroup group = selectedPoint.getGroup();

		List<AfPoint> sameGroupPoints = allPoints.stream()
			.filter(afPoint -> afPoint.getGroup() == group)
			.collect(Collectors.toList());

		IntSummaryStatistics statistics = sameGroupPoints.stream()
			.mapToInt(AfPoint::getRow)
			.summaryStatistics();

		int maxRow = statistics.getMax();
		int minRow = statistics.getMin();

		int top = getClamped(selectedPoint, minRow, maxRow);

		for (AfPoint afPoint : sameGroupPoints) {
			int pointRow = afPoint.getRow();

			if(pointRow >= top && pointRow <= top + ZONE_ROWS - 1) {
				if(afPoint == selectedPoint) continue;

				aroundPoints.add(afPoint);
			}
		}

		return aroundPoints;
	}

	public static int getClamped(AfPoint selectedPoint, int minRow, int maxRow) {
		return clamp(
			selectedPoint.getRow() - 1,
			minRow, maxRow - (ZONE_ROWS - 1)
		);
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
		} else if (rowDelta != 0) {
			AFGroup group = selectedPoint.getGroup();

			List<AfPoint> groupPoints = allPoints.stream()
				.filter(v -> v.getGroup() == group)
				.collect(Collectors.toList());

			IntSummaryStatistics statsRow = groupPoints.stream()
				.mapToInt(AfPoint::getRow)
				.summaryStatistics();

			int min = statsRow.getMin();
			int max = statsRow.getMax();

			int top = getClamped(selectedPoint, min, max);
			int zoneIndex = top - min;

			int zoneCount = (max - min + 1) - ZONE_ROWS + 1;
			int nextIndex = clamp(zoneIndex + rowDelta, 0, zoneCount - 1);

			if (zoneCount == nextIndex) {
				return selectedPoint;
			}

			int representRow = min + ZONE_ROWS / 2 + nextIndex;

			return groupPoints.stream()
				.filter(v -> v.getRow() == representRow)
				.min(Comparator.comparingInt(
					v -> Math.abs(v.getCol() - selectedPoint.getCol())
				))
				.orElse(selectedPoint);
		}

		return selectedPoint;
	}

	@Override
	public String getLabel() {
		return "Zone";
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

		activePoints.addAll(getZonePoints(selectedPoint, allPoints));
		return activePoints;
	}
}
