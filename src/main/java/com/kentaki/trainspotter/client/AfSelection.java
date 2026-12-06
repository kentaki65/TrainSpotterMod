package com.kentaki.trainspotter.client;

import static net.minecraft.util.math.MathHelper.clamp;

public class AfSelection {
	private static int selectCol = 0;
	private static int selectRow = 0;

	static final int ROW_MIN = -1;
	static final int ROW_MAX = 1;

	static final int COL_MIN = -2;
	static final int COL_MAX = 2;

	static int getSelectCol() {
		return selectCol;
	}
	static int getSelectRow() {
		return selectRow;
	}

	static void setSelectCol(int delta) {
		selectCol = clamp(getSelectCol() + delta, COL_MIN, COL_MAX);
	}
	static void setSelectRow(int delta) {
		selectRow = clamp(getSelectRow() + delta, ROW_MIN, ROW_MAX);
	}

	static boolean isSelected(int row, int col) {
		return getSelectCol() == col && getSelectRow() == row;
	}
}
