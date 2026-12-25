package com.kentaki.trainspotter.client.shaders;

import net.minecraft.client.Minecraft;

import java.lang.reflect.Field;

public class OptiFinePrograms {
	private static Field programFinalField;
	private static Field programCompositeField;
	private static Field idField;

	private enum Status {UNTRIED, READY, UNAVAILABLE}

	private static Status status = Status.UNTRIED;

	private static void init() {
		try {
			Class<?> shaderClass = Class.forName("net.optifine.shaders.Shaders");

			Field progFinalField = shaderClass.getDeclaredField("ProgramFinal");
			Field progCompositeField = shaderClass.getDeclaredField("ProgramComposite");

			progCompositeField.setAccessible(true);
			progFinalField.setAccessible(true);

			programCompositeField = progCompositeField;
			programFinalField = progFinalField;

			Object programFinal = progFinalField.get(null);
			if (programFinal == null) return;

			Field id = programFinal.getClass().getDeclaredField("id");
			id.setAccessible(true);

			idField = id;
			status = Status.READY;
		} catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
			status = Status.UNAVAILABLE;
			if (e instanceof NoSuchFieldException) e.printStackTrace();
		}
	}

	private static void ensureInit(){
		if(status == Status.UNTRIED) init();
	}

	public static boolean isShaderActive() {
		ensureInit();

		return status == Status.READY
			&& getProgramId(programFinalField) != 0
			&& getProgramId(programCompositeField) != 0;
	}

	private static int getProgramId(Field programField) {
		if(status != Status.READY) return 0;

		try {
			Object program = programField.get(null);
			return idField.getInt(program);
		} catch (IllegalAccessException e) {
			status =Status.UNAVAILABLE;
			return 0;
		}
	}

	public static int getFinalProgramId() {
		ensureInit();
		return getProgramId(programFinalField);
	}

	public static int getCompositeProgramId() {
		ensureInit();
		return getProgramId(programCompositeField);
	}
}
