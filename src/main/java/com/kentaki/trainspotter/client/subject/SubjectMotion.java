package com.kentaki.trainspotter.client.subject;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentSSSeconds;
import static com.kentaki.trainspotter.client.RtmAccessor.isTrain;

public class SubjectMotion {
	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final List<SubjectSource> SOURCES = Arrays.asList(
		new TrainSubjectSource(),
		new MinecartSubjectSource()
	);

	public static final int MAX_FORMATION = 15;

	public static Vec3d getMotion(Entity entity) {
		double shutterSpeed = getCurrentSSSeconds();

		return new Vec3d(
			(entity.posX - entity.lastTickPosX) * 20.0 * shutterSpeed,
			(entity.posY - entity.lastTickPosY) * 20.0 * shutterSpeed,
			(entity.posZ - entity.lastTickPosZ) * 20.0 * shutterSpeed
		);
	}

	static SubjectSource getSouces(Entity entity) {
		return SOURCES.stream()
			.filter(source -> source.matches(entity))
			.findFirst()
			.orElse(null);
	}

	public static List<Subject> getSubjects(double partialTicks) {
		EntityPlayerSP player = mc.player;
		if (player == null || mc.world == null) return Collections.emptyList();

		return  mc.world.loadedEntityList.stream()
			.filter(v -> v instanceof EntityMinecart || isTrain(v))
			.sorted(Comparator.comparingDouble(e -> e.getDistance(player)))
			.limit(MAX_FORMATION)
			.map(v -> getSouces(v).create(v, partialTicks))
			.collect(Collectors.toList());
	}
}