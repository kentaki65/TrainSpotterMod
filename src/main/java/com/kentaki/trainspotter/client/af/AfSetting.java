package com.kentaki.trainspotter.client.af;

import java.util.List;

import static com.kentaki.trainspotter.client.af.AfSelection.getAllAFPoints;
import static com.kentaki.trainspotter.client.af.AfSelection.getSelectedPoint;

public class AfSetting {
	private static AfOperation afOperation = AfOperation.ONE_SHOT;
	private static int modeIndex = 0;

	private static final AfAreaMode[] AF_AREA_MODES = new AfAreaMode[]{
		new SinglePointArea(),
		new ExpandCrossArea()
	};

	public static void updateAfOperation() {
		AfOperation[] all = AfOperation.values();
		afOperation = all[(afOperation.ordinal() + 1) % all.length];
	}

	public static AfOperation getAfOperation() {
		return afOperation;
	}

	public static AfAreaMode getAFPoints() {
		return AF_AREA_MODES[getModeIndex()];
	}

	public static int getModeIndex() {
		return modeIndex;
	}

	public static void updateAfMode() {
		modeIndex = (modeIndex + 1) % AF_AREA_MODES.length;
	}
}
