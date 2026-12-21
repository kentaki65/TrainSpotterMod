package com.kentaki.trainspotter.client;

import com.kentaki.trainspotter.client.af.AfPoint;
import com.kentaki.trainspotter.client.af.FocusUv;
import com.trainspotter.trainspotter.Tags;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static com.kentaki.trainspotter.client.CalcUtils.calcExposureMultiplier;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentApertureValue;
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

	private static void setVec2(int programId, String name, float value1, float value2){
		int loc = GL20.glGetUniformLocation(programId, name);
		if(loc != -1){
			GL20.glUniform2f(loc, value1, value2);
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

			AfPoint point = getTargetPoint();
			if (point != null) {
				IntBuffer viewport = BufferUtils.createIntBuffer(16);
				GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);

				float aspect = (float) viewport.get(3) / viewport.get(2);
				FocusUv uv = FocusUv.create(point, aspect);

				int x = viewport.get(0) + (int) (uv.getU() * viewport.get(2));
				int y = viewport.get(1) + (int) (uv.getV() * viewport.get(3));

				FloatBuffer depthBuffer = BufferUtils.createFloatBuffer(1);
				GL11.glReadPixels(x, y, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, depthBuffer);

				FloatBuffer projection = BufferUtils.createFloatBuffer(16);
				GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);

				float depth = depthBuffer.get(0);
				float z = depth * 2.0f - 1.0f;
				float dist = Math.abs(projection.get(14) / (z + projection.get(10)));

				System.out.println("depth" + dist + ", raycast" + getFocusDistance());
				
				setVec2(finalId, "camFocusUV", uv.getU(), uv.getV());
			}
		}finally {
			GL20.glUseProgram(prev);
		}
	}

	@SubscribeEvent
	public static void onRenderLast(RenderWorldLastEvent event) {
		apply();
	}
}
