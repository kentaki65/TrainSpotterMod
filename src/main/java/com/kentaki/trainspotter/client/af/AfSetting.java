package com.kentaki.trainspotter.client.af;

public class AfSetting {
	private static AfOperation afOperation = AfOperation.ONE_SHOT;

	public static void updateAfOperation() {
		AfOperation[] all = AfOperation.values();
		afOperation = all[(afOperation.ordinal() + 1) % all.length];
	}

	public static AfOperation getAfOperation() {
		return afOperation;
	}
}
