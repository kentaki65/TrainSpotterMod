package com.kentaki.trainspotter.client.shaders;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import net.minecraft.util.math.MathHelper;

import java.util.ArrayDeque;

public class CameraMotion {
	private static boolean isFirst = true;
	private static double prevTime = 0;
	private static float prevYaw = 0;
	private static float prevPitch = 0;
	private static final ArrayDeque<Sample> queue = new ArrayDeque<>();

	private static final class Sample {
		private final double diffTime;
		private final double recordedAt;
		private final float dYaw;
		private final float dPitch;

		Sample(double diffTime, double recordedAt, float yaw, float pitch) {
			this.diffTime = diffTime;
			this.recordedAt = recordedAt;
			this.dYaw = yaw;
			this.dPitch = pitch;
		}
	}

	private static void savePrev(double now, float yaw, float pitch) {
		prevTime = now;
		prevYaw = yaw;
		prevPitch = pitch;
	}

	public static void update() {
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.player;

		if (player == null) {
			isFirst = true;
			queue.clear();
			return;
		}

		double now = System.nanoTime() / 1_000_000_000.0;
		float yaw = player.rotationYaw;
		float pitch = player.rotationPitch;

		if (isFirst) {
			isFirst = false;
			savePrev(now, yaw, pitch);
			return;
		}

		double diffTime = now - prevTime;
		float diffYaw = MathHelper.wrapDegrees(yaw - prevYaw);
		float diffPitch = pitch - prevPitch;

		if (diffTime > 0.25){
			savePrev(now, yaw, pitch);
			queue.clear();
			return;
		}

		queue.add(new Sample(diffTime, now, diffYaw, diffPitch));
		savePrev(now, yaw, pitch);

		Sample first = queue.peekFirst();
		while (first != null && now - first.recordedAt > 0.1) {
			queue.pollFirst();
			first = queue.peekFirst();
		}
	}

	public static double getYawSpeed(){
		double totalYaw = 0;
		double totalTime = 0;

		for (Sample sample : queue) {
			totalYaw += sample.dYaw;
			totalTime += sample.diffTime;
		}

		if(totalTime <= 0){
			return 0;
		}

		return totalYaw / totalTime;
	}

	public static double getPitchSpeed(){
		double totalPitch = 0;
		double totalTime = 0;

		for (Sample sample : queue) {
			totalPitch += sample.dPitch;
			totalTime += sample.diffTime;
		}

		if(totalTime <= 0){
			return 0;
		}

		return totalPitch / totalTime;
	}
}
