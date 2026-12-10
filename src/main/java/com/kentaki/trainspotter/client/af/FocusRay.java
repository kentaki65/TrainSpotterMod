package com.kentaki.trainspotter.client.af;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;

public class FocusRay {
	private static final Minecraft  mc = Minecraft.getMinecraft();

	private final Vec3d startPos;
	private final Vec3d direction;
	private final Vec3d fowardDir;

	private FocusRay(Vec3d startPos, Vec3d direction, Vec3d fowardDir) {
		this.startPos = startPos;
		this.direction = direction;
		this.fowardDir = fowardDir;
	}

	public static FocusRay create(AfPoint point) {
		float partialTicks = mc.getRenderPartialTicks();
		Entity entity = mc.getRenderViewEntity();
		if(entity == null) return null;

		Vec3d forwardDir = entity.getLook(partialTicks);
		Vec3d dir = computeDirection(forwardDir, point);
		Vec3d camPos = computeStartPos(entity, partialTicks);

		return new FocusRay(camPos, dir, forwardDir);
	}

	private static Vec3d computeStartPos(Entity entity, float partialTicks) {
		return entity.getPositionEyes(partialTicks);
	}

	private static Vec3d computeDirection(Vec3d forwardVec, AfPoint point){
		double x = point.getShiftX();
		double y = point.getShiftY();

		float fov = mc.gameSettings.fovSetting;
		double t = Math.tan(Math.toRadians(fov / 2));

		Vec3d rightAxis = forwardVec.crossProduct(new Vec3d(0, 1, 0)).normalize();
		Vec3d upAxis = rightAxis.crossProduct(forwardVec);

		Vec3d rightOffset = rightAxis.scale(t * x);
		Vec3d upOffset = upAxis.scale(t * (-y));

		return forwardVec.add(rightOffset).add(upOffset).normalize();
	}

	public Vec3d getStartPos() {
		return startPos;
	}
	public Vec3d getDirection() {
		return direction;
	}
	public Vec3d getFowardDir() {
		return fowardDir;
	}

	public Vec3d pointAt(int maxDistance) {
		return startPos.add(direction.normalize().scale(maxDistance));
	}

	public double depthOf(Vec3d hitPos) {
		return hitPos.subtract(startPos).dotProduct(fowardDir);
	}
}
