package com.kentaki.trainspotter.client.shaders;

import com.kentaki.trainspotter.client.subject.Subject;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;

import java.util.List;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentSSSeconds;
import static com.kentaki.trainspotter.client.FinderHandler.isActive;
import static com.kentaki.trainspotter.client.Shutter.isCapturePending;
import static com.kentaki.trainspotter.client.metering.CalcExposure.calcExposureMultiplier;
import static com.kentaki.trainspotter.client.subject.SubjectMotion.getSubjects;

public class PanningUniforms {
	private static final Minecraft mc = Minecraft.getMinecraft();

	static void upload(ShaderProgram program){
		program.setInt("camActive", isActive() ? 1 : 0);
		program.setFloat("camExposure", calcExposureMultiplier());

		EntityPlayer player = mc.player;
		
		if (player != null) {
			float yaw = (float) Math.toRadians(player.rotationYaw);
			float pitch = (float) Math.toRadians(player.rotationPitch);

			program.setFloat("camYaw", yaw);
			program.setFloat("camPitch", pitch);
		}
		boolean isPending = isCapturePending();
		program.setInt("camShooting", isPending ? 1 : 0);

		double shutterSpeed = getCurrentSSSeconds();
		float yawSpeed = (float) (Math.toRadians(CameraMotion.getYawSpeed()) * shutterSpeed);
		float pitchSpeed = (float) (Math.toRadians(CameraMotion.getPitchSpeed()) * shutterSpeed);

		program.setFloat2("camBlurRotation", yawSpeed, pitchSpeed);

		uploadSubject(program);
	}

	private static void uploadSubject(ShaderProgram program){
		double partialTicks = mc.getRenderPartialTicks();
		List<Subject> subjects = getSubjects(partialTicks);

		program.setInt("camSubjectCount", subjects.size());

		for (int i = 0; i < subjects.size(); i++) {
			Subject subject = subjects.get(i);

			Vec3d center = subject.getCenter();
			Vec3d halfSize = subject.getHalfSize();
			Vec3d move = subject.getMove();
			float yaw = subject.getYaw();

			program.setFloat3("camSubjectCenter[" + i + "]", (float) center.x, (float) center.y, (float) center.z);
			program.setFloat3("camSubjectHalfSize[" + i + "]", (float) halfSize.x, (float) halfSize.y, (float) halfSize.z);
			program.setFloat3("camSubjectMove[" + i + "]", (float) move.x, (float) move.y, (float) move.z);

			program.setFloat("camSubjectYaw[" + i + "]", yaw);
		}
	}
}
