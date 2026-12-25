package com.kentaki.trainspotter.client.subject;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

import static com.kentaki.trainspotter.client.RtmAccessor.getTrainDistance;
import static com.kentaki.trainspotter.client.RtmAccessor.isTrain;
import static com.kentaki.trainspotter.client.subject.SubjectMotion.getMotion;

public class TrainSubjectSource implements SubjectSource {
	private static final Minecraft mc = Minecraft.getMinecraft();

	@Override
	public boolean matches(Entity entity) {
		return isTrain(entity);
	}

	@Override
	public Subject create(Entity entity, double partialTicks) {
		float trainDistance = getTrainDistance(entity);
		double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
		double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
		double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
		float yaw = -(float) Math.toRadians(entity.rotationYaw);

		RenderManager rm = mc.getRenderManager();

		Vec3d center = new Vec3d(x - rm.viewerPosX, y - rm.viewerPosY + 2.0, z - rm.viewerPosZ);
		Vec3d halfSize = new Vec3d(3.0, 3.5, trainDistance + 1);
		Vec3d move = getMotion(entity);

		return new Subject(center, halfSize, yaw, move);
	}
}
