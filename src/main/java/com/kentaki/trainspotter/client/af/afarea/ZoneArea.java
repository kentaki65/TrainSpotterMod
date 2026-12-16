package com.kentaki.trainspotter.client.af.afarea;

import com.kentaki.trainspotter.client.af.AFGroup;
import com.kentaki.trainspotter.client.af.AfPoint;

import java.util.ArrayList;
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

		int top = clamp(
			selectedPoint.getRow() - 1,
			minRow, maxRow - (ZONE_ROWS - 1)
		);

		for (AfPoint afPoint : sameGroupPoints) {
			int pointRow = afPoint.getRow();

			if(pointRow >= top && pointRow <= top + ZONE_ROWS - 1) {
				if(afPoint == selectedPoint) continue;

				aroundPoints.add(afPoint);
			}
		}

		return aroundPoints;
	}

	@Override
	public String getLabel() {
		return "Zone";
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
