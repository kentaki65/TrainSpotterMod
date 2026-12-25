package com.kentaki.trainspotter.client.subject;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;

import static com.kentaki.trainspotter.client.subject.SubjectMotion.getMotion;

public class MinecartSubjectSource implements SubjectSource {
	private static final Minecraft mc = Minecraft.getMinecraft();

	@Override
	public boolean matches(Entity entity) {
		return entity instanceof EntityMinecart;
	}

	@Override
	public Subject create(Entity entity, double partialTicks) {
		AxisAlignedBB box = getBox(entity, partialTicks);

		return new Subject(
			new Vec3d((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2),
			new Vec3d((box.maxX - box.minX) / 2, (box.maxY - box.minY) / 2, (box.maxZ - box.minZ) / 2),
			0,
			getMotion(entity)
		);
	}

	static AxisAlignedBB getBox(Entity entity, double partialTicks) {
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
}
