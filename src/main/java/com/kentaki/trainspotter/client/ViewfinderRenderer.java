package com.kentaki.trainspotter.client;

import net.minecraft.client.gui.Gui;

import static com.kentaki.trainspotter.client.AfSelection.getSelectCol;
import static com.kentaki.trainspotter.client.AfSelection.getSelectRow;

public class ViewfinderRenderer {
	static final int FRAME_GAP = 40;
	static final int LINE_WIDTH = 2;

	//AFポイントで中心から枠線までの距離
	static final int INNER_RADIUS = 10;

	//下に行くほどYが大きくなる
	//右に行くほどXが大きくなる
	static void drawFrame(int centerWidth, int centerHeight, int rowIndex, int colIndex) {
		int color = (rowIndex == getSelectRow()) && (colIndex == getSelectCol()) ? 0xFFFF0000 : 0xFF00FF00;
		//上辺
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight - INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight - INNER_RADIUS + LINE_WIDTH,
			color
		);

		//底辺
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight + INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight + INNER_RADIUS - LINE_WIDTH,
			color
		);

		//左
		Gui.drawRect(
			centerWidth - INNER_RADIUS,
			centerHeight - INNER_RADIUS,
			centerWidth - INNER_RADIUS + LINE_WIDTH,
			centerHeight + INNER_RADIUS,
			color
		);

		//右
		Gui.drawRect(
			centerWidth + INNER_RADIUS - LINE_WIDTH,
			centerHeight - INNER_RADIUS,
			centerWidth + INNER_RADIUS,
			centerHeight + INNER_RADIUS,
			color
		);
	}
}
