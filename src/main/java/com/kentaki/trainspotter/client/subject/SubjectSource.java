package com.kentaki.trainspotter.client.subject;

import net.minecraft.entity.Entity;

public interface SubjectSource {
		boolean matches(Entity entity);
		Subject create(Entity entity, double partialTicks);
}
