package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.lang.reflect.Field;

import static com.kentaki.trainspotter.client.metering.CalcExposure.calcExposureMultiplier;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentApertureValue;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentFocalLength;
import static com.kentaki.trainspotter.client.FinderHandler.isActive;
import static com.kentaki.trainspotter.client.af.AutoFocus.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ShaderUniformBridge {
	private static Field programFinalField;
	private static Field idField;

	private enum Status { UNTRIED, READY, UNAVAILABLE }
	private static Status status = Status.UNTRIED;

	private static void init() {
		try {
			Class<?> shaderClass = Class.forName("net.optifine.shaders.Shaders");

			Field progFinalField = shaderClass.getDeclaredField("ProgramFinal");
			progFinalField.setAccessible(true);
			programFinalField = progFinalField;

			Object programFinal = progFinalField.get(null);
			if (programFinal == null) return;

			Field id = programFinal.getClass().getDeclaredField("id");
			id.setAccessible(true);

			idField = id;
			status = Status.READY;
		} catch (ClassNotFoundException | NoSuchFieldException | IllegalAccessException e) {
			status = Status.UNAVAILABLE;
			if(e instanceof NoSuchFieldException) e.printStackTrace();
		}
	}

	public static boolean isShaderActive(){
			return status == Status.READY && getFinalId() != 0;
	}

	private static int getFinalId() {
		try {
			Object program = programFinalField.get(null);
			return idField.getInt(program);
		} catch (IllegalAccessException e) {
			status = Status.UNAVAILABLE;
			return 0;
		}
	}

	private static void setFloat(int programId, String name, float value){
		int loc = GL20.glGetUniformLocation(programId, name);
		if(loc != -1){
			GL20.glUniform1f(loc, value);
		}
	}

	private static void apply() {
		if (status == Status.UNTRIED) init();
		if (status != Status.READY) return;

		int finalId = getFinalId();
		if(finalId == 0) return;

		int prev = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		GL20.glUseProgram(finalId);

		try{
			int locCamActive = GL20.glGetUniformLocation(finalId, "camActive");
			if(locCamActive != -1) GL20.glUniform1i(locCamActive, isActive() ? 1 : 0);

			setFloat(finalId, "camExposure", calcExposureMultiplier());
			setFloat(finalId, "camAperture", (float) getCurrentApertureValue());

			double lensPos = getCurrentLensPos();
			double distance = 1.0 / Math.max(lensPos, 1.0 / 10000.0);
			setFloat(finalId, "camFocusDistance", (float) (distance));

			double focalLength = getCurrentFocalLength();
			setFloat(finalId, "camFocalLength", (float) (focalLength / 1000.0));
		}finally {
			GL20.glUseProgram(prev);
		}
	}

	@SubscribeEvent
	public static void onRenderLast(RenderWorldLastEvent event) {
		apply();
	}
}
