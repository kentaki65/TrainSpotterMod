package com.kentaki.trainspotter.client;

public class AfPoint {
	private final int row;
	private final int col;

	AfPoint(int row, int col) {
		this.row = row;
		this.col = col;
	}

	int getRow() {
		return row;
	}
	int getCol() {
		return col;
	}

	@Override
	public String toString() {
		return "AfPoint [row=" + row + ", col=" + col + "]";
	}
}
