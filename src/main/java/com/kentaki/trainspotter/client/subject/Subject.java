package com.kentaki.trainspotter.client.subject;

import net.minecraft.util.math.Vec3d;

public class Subject {
	private final Vec3d center;
	private final Vec3d halfSize;
	private final float yaw;
	private final Vec3d move;

	Subject(Vec3d center, Vec3d halfSize, float yaw, Vec3d move) {
		this.center = center;
		this.halfSize = halfSize;
		this.yaw = yaw;
		this.move = move;
	}

	public Vec3d getCenter() {
		return center;
	}

	public Vec3d getHalfSize() {
		return halfSize;
	}

	public float getYaw() {
		return yaw;
	}

	public Vec3d getMove() {
		return move;
	}
}
