package com.kentaki.trainspotter.client.render.finder;

import javax.annotation.Nullable;

public class ViewRect {

	private final double topLeftX;
	private final double topLeftY;
	private final double width;
	private final double height;

	private final double topBarHeight;
	private final double bottomBarHeight;

	private ViewRect(
		double topLeftX, double topLeftY,
		double width, double height,
		double topBarHeight, double bottomBarHeight
	) {
		this.topLeftX = topLeftX;
		this.topLeftY = topLeftY;
		this.width = width;
		this.height = height;
		this.topBarHeight = topBarHeight;
		this.bottomBarHeight = bottomBarHeight;
	}

	@Nullable
	public static ViewRect create(
		double screenWidth,
		double screenHeight,
		double topBarHeight,
		double bottomBarHeight
	) {
		double fh = screenHeight - topBarHeight - bottomBarHeight;
		double fw = fh * screenWidth / screenHeight;
		if (fh == 0) return null;

		double x = (screenWidth - fw) / 2;
		double y = topBarHeight;

		return new ViewRect(x, y, fw, fh, topBarHeight, bottomBarHeight);
	}

	public double getTopLeftX() {
		return topLeftX;
	}

	public double getTopLeftY() {
		return topLeftY;
	}

	public double getWidth() {
		return width;
	}

	public double getHeight() {
		return height;
	}

	public double getCenterX() {
		return topLeftX + width / 2;
	}

	public double getCenterY() {
		return topLeftY + height / 2;
	}

	public double getHalfHeight() {
		return height / 2;
	}

	public double getHalfWidth() {
		return width / 2;
	}

	public double getRight() {
		return topLeftX + width;
	}

	public double getBottom() {
		return topLeftY + height;
	}

	@Override
	public String toString() {
		return "ViewRect [topLeftX=" + topLeftX + ", topLeftY=" + topLeftY  + ", width=" + width + ", height=" + height + "]";
	}

	public double getTopBarHeight() {
		return topBarHeight;
	}

	public double getBottomBarHeight() {
		return bottomBarHeight;
	}
}
