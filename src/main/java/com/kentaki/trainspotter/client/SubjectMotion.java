package com.kentaki.trainspotter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentSSSeconds;
import static com.kentaki.trainspotter.client.RtmAccessor.getTrainDistance;
import static com.kentaki.trainspotter.client.RtmAccessor.isTrain;

public class SubjectMotion {
	private static final Minecraft mc = Minecraft.getMinecraft();
	public static final int MAX_FORMATION = 15;

	private static Entity chooseEntity() {
		EntityPlayerSP player = mc.player;

		if (player == null || mc.world == null) return null;

		double bestDistance = Double.MAX_VALUE;
		Entity bestEntity = null;

		for (Entity entity : mc.world.loadedEntityList) {
			if (!(entity instanceof EntityMinecart) && !isTrain(entity)) continue;
			double distance = player.getDistanceSq(entity);

			if (distance < bestDistance) {
				bestDistance = distance;
				bestEntity = entity;
			}
		}

		return bestEntity;
	}

	private static Subject fromTrain(Entity entity, double partialTicks) {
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

	private static Subject fromMinecart(Entity entity, double partialTicks) {
		AxisAlignedBB box = getBox(entity, partialTicks);

		return new Subject(
			new Vec3d((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2),
			new Vec3d((box.maxX - box.minX) / 2, (box.maxY - box.minY) / 2, (box.maxZ - box.minZ) / 2),
			0,
			getMotion(entity)
		);
	}

	private static Vec3d getMotion(Entity entity) {
		double shutterSpeed = getCurrentSSSeconds();

		return new Vec3d(
			(entity.posX - entity.lastTickPosX) * 20.0 * shutterSpeed,
			(entity.posY - entity.lastTickPosY) * 20.0 * shutterSpeed,
			(entity.posZ - entity.lastTickPosZ) * 20.0 * shutterSpeed
		);
	}

	private static AxisAlignedBB getBox(Entity entity, double partialTicks) {
		double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
		double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
		double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;

		double offsetX = x - entity.posX;
		double offsetY = y - entity.posY;
		double offsetZ = z - entity.posZ;

		RenderManager rm = mc.getRenderManager();

		return entity.getEntityBoundingBox().grow(0.5).offset(
			offsetX - rm.viewerPosX,
			offsetY - rm.viewerPosY,
			offsetZ - rm.viewerPosZ
		);
	}

	static Subject getSubject(double partialTicks){
		Entity entity = chooseEntity();
		if (entity == null) return null;

		return getSubject(entity, partialTicks);
	}

	static Subject getSubject(Entity entity, double partialTicks) {
		if (isTrain(entity)) {
			return fromTrain(entity, partialTicks);
		} else {
			return fromMinecart(entity, partialTicks);
		}
	}

	static List<Subject> getSubjects(double partialTicks) {
		EntityPlayerSP player = mc.player;
		if (player == null || mc.world == null) return null;

		return  mc.world.loadedEntityList.stream()
			.filter(v -> v instanceof EntityMinecart || isTrain(v))
			.sorted(Comparator.comparingDouble(e -> e.getDistance(player)))
			.limit(MAX_FORMATION)
			.map(v -> getSubject(v, partialTicks))
			.collect(Collectors.toList());
	}
}
