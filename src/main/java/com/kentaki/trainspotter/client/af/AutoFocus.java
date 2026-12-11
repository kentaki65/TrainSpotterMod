
package com.kentaki.trainspotter.client.af;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;
import java.util.List;

import static com.kentaki.trainspotter.client.af.AfSelection.getSelectedPoint;
import static com.kentaki.trainspotter.client.ViewfinderHandler.isHalfPressed;
import static com.kentaki.trainspotter.client.af.AfSetting.getAfOperation;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class AutoFocus {

	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final int MAX_DISTANCE = 128;

	private static AfStatus afStatus = AfStatus.IDLE;

	private static double currentLensPos = 0.0;
	private static double targetLensPos = 0.0;
	private static long lastFrame = 0;

	private static final double LENS_SPEED = 3.0;
	private static final double FOCUSED_THRESHOLD = 0.001;
	private static final double MIN_FOCUS_DISTANCE = 0.5;

	private static boolean wasHalfPressed = false;

	@Nullable
	public static RayTraceResult raycast(FocusRay ray) {
		if (mc.world == null || ray == null) return null;

		Vec3d startPos = ray.getStartPos();
		Vec3d endPos = ray.pointAt(MAX_DISTANCE);

		Entity originEntity = mc.getRenderViewEntity();
		if (originEntity == null) return null;

		RayTraceResult blockResult = mc.world.rayTraceBlocks(startPos, endPos);

		endPos = blockResult != null
			? blockResult.hitVec
			: endPos;

		double bestDistance = blockResult != null
			? startPos.distanceTo(blockResult.hitVec)
			: MAX_DISTANCE;

		RayTraceResult bestResult = blockResult;

		AxisAlignedBB searchBox = new AxisAlignedBB(startPos, endPos).grow(1.0);

		List<Entity> entities = mc.world.getEntitiesInAABBexcluding(originEntity, searchBox, e -> e != null && e.canBeCollidedWith());

		for (Entity entity : entities) {
			AxisAlignedBB box = entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize());
			if (box.contains(startPos)) continue;

			RayTraceResult intercept = box.calculateIntercept(startPos, endPos);
			if (intercept == null) continue;

			double distance = startPos.distanceTo(intercept.hitVec);

			if (distance < bestDistance) {
				bestDistance = distance;
				bestResult = new RayTraceResult(entity, intercept.hitVec);
			}
		}

		return bestResult;
	}

	private static boolean shouldMeasure() {
		if (!isHalfPressed()) return false;

		AfOperation operation = getAfOperation();

		if (operation == AfOperation.ONE_SHOT) {
			return afStatus != AfStatus.FOCUSED;
		}

		return operation == AfOperation.AI_SERVO;
	}

	private static boolean measure() {
		AfPoint selectedPoint = getSelectedPoint();
		FocusRay ray = FocusRay.create(selectedPoint);

		RayTraceResult result = raycast(ray);

		if (result == null) {
			afStatus = AfStatus.FAILED;
			return false;
		}

		targetLensPos = 1.0 / Math.max(MIN_FOCUS_DISTANCE, ray.depthOf(result.hitVec));
		return true;
	}

	private static void moveFocus(double dt) {
		double step = LENS_SPEED * dt;
		double diff = targetLensPos - currentLensPos;

		currentLensPos += Math.max(-step, Math.min(step, diff));

		afStatus = Math.abs(targetLensPos - currentLensPos) > FOCUSED_THRESHOLD
			? AfStatus.FOCUSING
			: AfStatus.FOCUSED;
	}

	@SubscribeEvent
	public static void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase == TickEvent.Phase.START) return;

		long now = System.currentTimeMillis();
		double dt = Math.min(lastFrame == 0 ? 0 : (now - lastFrame) / 1000.0, 0.1);

		boolean isPressed = isHalfPressed();
		boolean justReleased = wasHalfPressed && !isPressed;

		wasHalfPressed = isPressed;
		lastFrame = now;

		if (justReleased) {
			afStatus = AfStatus.IDLE;
			return;
		}

		if (shouldMeasure()) {
			boolean result = measure();
			if(result){
				afStatus = AfStatus.FOCUSING;
				moveFocus(dt);
			}else{
				afStatus = AfStatus.FAILED;
			}
		}
	}

	public static AfStatus getAfStatus() {
		return afStatus;
	}

	public static double getFocusDistance() {
		return currentLensPos > 0
			? 1.0 / currentLensPos
			: Double.POSITIVE_INFINITY;
	}

	public static boolean canRelease() {
		if (afStatus == AfStatus.IDLE) {
			return true;
		}

		if (!isHalfPressed()) {
			return false;
		}

		AfOperation operation = getAfOperation();

		if (operation == AfOperation.AI_SERVO) {
			return true;
		}

		if (operation == AfOperation.ONE_SHOT) {
			return afStatus == AfStatus.FOCUSED;
		}

		return false;
	}
}
