package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.lang.reflect.Field;
import java.util.List;

import static com.kentaki.trainspotter.client.CameraSetting.*;
import static com.kentaki.trainspotter.client.CameraSetting.getCurrentSSSeconds;
import static com.kentaki.trainspotter.client.Shutter.isCapturePending;
import static com.kentaki.trainspotter.client.SubjectMotion.*;
import static com.kentaki.trainspotter.client.metering.CalcExposure.calcExposureMultiplier;
import static com.kentaki.trainspotter.client.FinderHandler.isActive;
import static com.kentaki.trainspotter.client.af.AutoFocus.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ShaderUniformBridge {
	private static Field programFinalField;
	private static Field programCompositeField;
	private static Field idField;
	private static final Minecraft mc = Minecraft.getMinecraft();

	private enum Status { UNTRIED, READY, UNAVAILABLE }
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
			if(e instanceof NoSuchFieldException) e.printStackTrace();
		}
	}

	public static boolean isShaderActive(){
			return status == Status.READY
				&& getFinalId(programFinalField) != 0
				&& getFinalId(programCompositeField) != 0;
	}


	private static int getFinalId(Field programField) {
		try {
			Object program = programField.get(null);
			return idField.getInt(program);
		} catch (IllegalAccessException e) {
			status = Status.UNAVAILABLE;
			return 0;
		}
	}

	private static void setInt(int programId, String name, int value){
		int loc = GL20.glGetUniformLocation(programId, name);
		if(loc != -1){
			GL20.glUniform1i(loc, value);
		}
	}

	private static void setFloat(int programId, String name, float value){
		int loc = GL20.glGetUniformLocation(programId, name);
		if(loc != -1){
			GL20.glUniform1f(loc, value);
		}
	}

	private static void setFloat3(int programId, String name, float value1, float value2, float value3){
		int loc = GL20.glGetUniformLocation(programId, name);
		if(loc != -1){
			GL20.glUniform3f(loc, value1, value2, value3);
		}
	}

	private static void applyComposite(){
		int finalId = getFinalId(programCompositeField);
		if(finalId == 0) return;

		int prev = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		GL20.glUseProgram(finalId);

		try{
			setInt(finalId, "camActive", isActive() ? 1 : 0);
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

	private static void applyFinal(){
		int finalId = getFinalId(programFinalField);
		if(finalId == 0) return;

		int prev = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		GL20.glUseProgram(finalId);

		try{
			setInt(finalId, "camActive", isActive() ? 1 : 0);
			setFloat(finalId, "camExposure", calcExposureMultiplier());

			EntityPlayer player = mc.player;
			if(player != null){
				float yaw = (float) Math.toRadians(player.rotationYaw);
				float pitch = (float) Math.toRadians(player.rotationPitch);

				setFloat(finalId, "camYaw", yaw);
				setFloat(finalId, "camPitch", pitch);
			}
			boolean isPending = isCapturePending();
			setInt(finalId, "camShooting", isPending ? 1 : 0);

			double shutterSpeed = getCurrentSSSeconds();
			float yawSpeed = (float) (Math.toRadians(CameraMotion.getYawSpeed()) * shutterSpeed);
			float pitchSpeed = (float) (Math.toRadians(CameraMotion.getPitchSpeed()) * shutterSpeed);

			int locCamBlurRotation =  GL20.glGetUniformLocation(finalId, "camBlurRotation");
			if(locCamBlurRotation != -1) GL20.glUniform2f(locCamBlurRotation, yawSpeed,  pitchSpeed);

			double partialTicks = mc.getRenderPartialTicks();
			List<Subject> subjects = getSubjects(partialTicks);

			if(subjects != null) {
				setInt(finalId, "camSubjectCount", subjects.size());

				for(int i = 0; i < subjects.size()	; i++) {
					Subject subject = subjects.get(i);

					Vec3d center = subject.getCenter();
					Vec3d halfSize = subject.getHalfSize();
					Vec3d move = subject.getMove();
					float yaw = subject.getYaw();

					setFloat3(finalId, "camSubjectCenter[" + i + "]", (float) center.x, (float) center.y, (float) center.z);
					setFloat3(finalId, "camSubjectHalfSize[" + i + "]", (float) halfSize.x,(float) halfSize.y, (float) halfSize.z);
					setFloat3(finalId, "camSubjectMove[" + i + "]", (float) move.x, (float) move.y, (float) move.z);

					setFloat(finalId, "camSubjectYaw[" + i + "]", yaw);
				}
			}else{
				setInt(finalId, "camSubjectCount", 0);
			}
		}finally {
			GL20.glUseProgram(prev);
		}
	}

	private static void apply() {
		if (status == Status.UNTRIED) init();
		if (status != Status.READY) return;

		applyComposite();
		applyFinal();
	}

	@SubscribeEvent
	public static void onRenderLast(RenderWorldLastEvent event) {
		CameraMotion.update();
		apply();
	}
}
