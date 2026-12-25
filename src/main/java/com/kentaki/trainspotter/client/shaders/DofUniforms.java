package com.kentaki.trainspotter.client.shaders;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentApertureValue;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentFocalLength;
import static com.kentaki.trainspotter.client.FinderHandler.isActive;
import static com.kentaki.trainspotter.client.af.AutoFocus.getCurrentLensPos;

public class DofUniforms {
	static void upload(ShaderProgram program) {
		program.setInt("camActive", isActive() ? 1 : 0);
		program.setFloat("camAperture", (float) getCurrentApertureValue());

		double lensPos = getCurrentLensPos();
		double distance = 1.0 / Math.max(lensPos, 1.0 / 10000.0);
		program.setFloat("camFocusDistance", (float) (distance));

		double focalLength = getCurrentFocalLength();
		program.setFloat("camFocalLength", (float) (focalLength / 1000.0));
	}
}
