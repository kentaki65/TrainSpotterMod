package com.kentaki.trainspotter.client.shaders;

import com.trainspotter.trainspotter.Tags;

import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ShaderUniformBridge {
	@SubscribeEvent
	public static void onRenderLast(RenderWorldLastEvent event) {
		CameraMotion.update();
		int prev = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);

		try {
			int compositeId = OptiFinePrograms.getCompositeProgramId();
			if(compositeId != 0){
				ShaderProgram program = new ShaderProgram(compositeId);
				program.use();
				DofUniforms.upload(program);
			}

			int finalId = OptiFinePrograms.getFinalProgramId();
			if (finalId != 0){
				ShaderProgram program = new ShaderProgram(finalId);
				program.use();
				PanningUniforms.upload(program);
			}
		} finally {
			GL20.glUseProgram(prev);
		}
	}
}
