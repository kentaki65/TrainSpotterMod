package com.kentaki.trainspotter.client.af;

import com.kentaki.trainspotter.client.af.afarea.*;

public class AfSetting {
	private static AfOperation afOperation = AfOperation.ONE_SHOT;
	private static int modeIndex = 0;

	private static final AfAreaMode[] AF_AREA_MODES = new AfAreaMode[]{
		new SinglePointArea(),
		new ExpandCrossArea(),
		new ExpandAroundArea(),
		new ZoneArea(),
		new LargeZoneArea(),
		new AllZoneArea()
	};

	public static void updateAfOperation() {
		AfOperation[] all = AfOperation.values();
		afOperation = all[(afOperation.ordinal() + 1) % all.length];
	}

	public static AfOperation getAfOperation() {
		return afOperation;
	}

	public static AfAreaMode getAreaMode() {
		return AF_AREA_MODES[modeIndex];
	}

	public static void updateAfMode() {
		modeIndex = (modeIndex + 1) % AF_AREA_MODES.length;
	}
}
