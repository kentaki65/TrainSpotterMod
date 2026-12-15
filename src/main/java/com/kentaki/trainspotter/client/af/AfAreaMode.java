package com.kentaki.trainspotter.client.af;

import java.util.List;

public interface AfAreaMode {
	String getLavel();

	List<AfPoint> getActivePoints(
		List<AfPoint> allPoints,
		AfPoint selectedPoint
	);
}
