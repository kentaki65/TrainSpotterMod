package com.kentaki.trainspotter.client.af;

public class AfPoint {
	private final int row;
	private final int col;
	private final double shiftX;
	private final double shiftY;

	private final AFGroup type;

	AfPoint(int row, int col, double shiftX, double shiftY, AFGroup type) {
		this.row = row;
		this.col = col;
		this.shiftX = shiftX;
		this.shiftY = shiftY;
		this.type = type;
	}

	int getRow() {
		return row;
	}
	int getCol() {
		return col;
	}

	AFGroup getGroup() {
		return type;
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
