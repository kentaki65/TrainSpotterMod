package com.kentaki.trainspotter.client.af;

import com.trainspotter.trainspotter.Tags;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.*;

import static com.kentaki.trainspotter.client.shaders.OptiFinePrograms.isShaderActive;
import static net.minecraft.util.math.MathHelper.clamp;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class ShaderDepthProbe {
	private static final IntBuffer VIEWPORT_BUFFER = BufferUtils.createIntBuffer(16);
	private static final FloatBuffer DEPTH_BUFFER = BufferUtils.createFloatBuffer(1);
	private static final FloatBuffer PROJECTION_BUFFER = BufferUtils.createFloatBuffer(16);

	private static Set<AfPoint> requested = Collections.emptySet();
	private static Map<AfPoint, Optional<Float>> results = Collections.emptyMap();

	public static void request(Collection<AfPoint> points){
		requested = new HashSet<>(points);
	}

	public static boolean hasResult(AfPoint point){
		return results.containsKey(point);
	}

	public static boolean isAvailable(){
		return isShaderActive();
	}

	public static Optional<Float> getDistance(AfPoint point){
		Optional<Float> value = results.get(point);
		if(value == null){
			return Optional.empty();
		}else {
			return value;
		}
	}

	@SubscribeEvent
	public static void onRenderLast(RenderWorldLastEvent event){
		if(!isAvailable()){
			results = Collections.emptyMap();
			return;
		}

		if(requested.isEmpty()){
			results = Collections.emptyMap();
			return;
		}

		GL11.glGetInteger(GL11.GL_VIEWPORT, VIEWPORT_BUFFER);

		int vx = VIEWPORT_BUFFER.get(0);
		int vy = VIEWPORT_BUFFER.get(1);
		int width = VIEWPORT_BUFFER.get(2);
		int height = VIEWPORT_BUFFER.get(3);

		float aspect = (float) height / width;

		GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, PROJECTION_BUFFER);

		float m10 = PROJECTION_BUFFER.get(10);
		float m14 = PROJECTION_BUFFER.get(14);

		Map<AfPoint, Optional<Float>> newResults = new HashMap<>();

		for(AfPoint point : requested){
			FocusUv uv = FocusUv.create(point, aspect);

			int x = vx + (int) (uv.getU() * width);
			int y = vy + (int) (uv.getV() * height);

			int px = clamp(x, vx, vx + width - 1);
			int py = clamp(y, vy, vy + height - 1);

			GL11.glReadPixels(px, py, 1, 1, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, DEPTH_BUFFER);

			float depth = DEPTH_BUFFER.get(0);
			float z = depth * 2.0f - 1.0f;
			float dist = Math.abs(m14 / (z + m10));

			Optional<Float> result;
			if(depth >= 1.0f){
				result = Optional.empty();
			}else{
				result = Optional.of(dist);
			}

			newResults.put(point, result);
		}

		results = newResults;
	}
}
