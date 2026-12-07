package com.kentaki.trainspotter.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static net.minecraft.util.math.MathHelper.clamp;

public class AfSelection {
	private static final List<AfPoint> AF_POINTS = new ArrayList<>();
	private static final String[] AF_POINT_LAYOUT = {
		"#############",
		"#############",
		"#############",
		"#############",
		"#############"
	};

	static {
		for(int rowIndex = 0; rowIndex < AF_POINT_LAYOUT.length; rowIndex++){
			for(int colIndex = 0; colIndex < AF_POINT_LAYOUT[rowIndex].length(); colIndex++){
				if(AF_POINT_LAYOUT[rowIndex].charAt(colIndex) == '#'){
					int row = rowIndex - AF_POINT_LAYOUT.length / 2;
					int col = colIndex - AF_POINT_LAYOUT[rowIndex].length() / 2;

					AF_POINTS.add(new AfPoint(row, col));
				}
			}
		}

		System.out.println("AF_POINTS size: " + AF_POINTS.size());
		System.out.println("AF_POINTS: " + AF_POINTS.get(0));
	}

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
	static List<AfPoint> getAFPoints() {
		return Collections.unmodifiableList(AF_POINTS);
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
