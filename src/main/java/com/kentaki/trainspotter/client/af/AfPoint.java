package com.kentaki.trainspotter.client.af;

public class AfPoint {
	private final int row;
	private final int col;
	private final double shiftX;
	private final double shiftY;

	private final AFGroup group;

	AfPoint(int row, int col, double shiftX, double shiftY, AFGroup group) {
		this.row = row;
		this.col = col;
		this.shiftX = shiftX;
		this.shiftY = shiftY;
		this.group = group;
	}

	public int getRow() {
		return row;
	}
	public int getCol() {
		return col;
	}

	public AFGroup getGroup() {
		return group;
	}

	public double getShiftX() {
		return shiftX;
	}

	public double getShiftY() {
		return shiftY;
	}

	@Override
	public String toString() {
		return "AfPoint [row=" + row + ", col=" + col + "]";
	}
}
