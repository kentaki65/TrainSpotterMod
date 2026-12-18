
package com.kentaki.trainspotter.client.af;

import com.kentaki.trainspotter.client.af.afarea.AfAreaMode;
import com.kentaki.trainspotter.client.af.afarea.AfMeasureMode;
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
import java.util.Optional;

import static com.kentaki.trainspotter.client.af.AfSelection.getAllAFPoints;
import static com.kentaki.trainspotter.client.af.AfSelection.getSelectedPoint;
import static com.kentaki.trainspotter.client.ViewfinderHandler.isHalfPressed;
import static com.kentaki.trainspotter.client.af.AfSetting.getAfOperation;
import static com.kentaki.trainspotter.client.af.AfSetting.getAreaMode;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class AutoFocus {

	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final int MAX_DISTANCE = 128;

	private static AfStatus afStatus = AfStatus.IDLE;
	private static AfPoint focusedPoint = null;

	private static double currentLensPos = 0.0;
	private static double targetLensPos = 0.0;
	private static long lastFrame = 0;

	private static final double LENS_SPEED = 2.0;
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

	private static void applyTargetLensPos(AfMeasurement measure) {
		focusedPoint = measure.getPoint();
		targetLensPos = 1.0 / Math.max(MIN_FOCUS_DISTANCE, measure.getDepth());
	}

	private static boolean shouldMeasure() {
		if (!isHalfPressed()) return false;

		AfOperation operation = getAfOperation();

		if (operation == AfOperation.ONE_SHOT) {
			return afStatus != AfStatus.FOCUSED;
		}

		return operation == AfOperation.AI_SERVO;
	}

	private static Optional<AfMeasurement> measureNearest(List<AfPoint> activePoints) {
		double minDistance = Double.POSITIVE_INFINITY;
		AfMeasurement minPoint = null;

		for (AfPoint point : activePoints) {
			Optional<AfMeasurement> measuredDistance = measureDepth(point);
			if(!measuredDistance.isPresent()) continue;

			double depth = measuredDistance.get().getDepth();

			if (depth < minDistance) {
				minDistance = depth;
				minPoint = AfMeasurement.create(point, depth);
			}
		}

		if (minPoint == null) {
			return Optional.empty();
		}

		return Optional.of(minPoint);
	}

	private static Optional<AfMeasurement> measureDepth(AfPoint point) {
		FocusRay ray = FocusRay.create(point);
		RayTraceResult result = raycast(ray);

		if (result == null) return Optional.empty();

		return Optional.of(AfMeasurement.create(point, ray.depthOf(result.hitVec)));
	}

	private static boolean measure() {
		AfAreaMode areaMode = getAreaMode();

		List<AfPoint> activePoints = areaMode.getActivePoints(getAllAFPoints(), getSelectedPoint());
		AfMeasureMode afMeasureMode = areaMode.getMeasureMode();

		if (afMeasureMode == AfMeasureMode.NEAREST_FIRST) {
			Optional<AfMeasurement> measure = measureNearest(activePoints);
			if (!measure.isPresent()) return false;

			applyTargetLensPos(measure.get());
			return true;
		}

		AfPoint selectedPoint = activePoints.get(0);
		Optional<AfMeasurement> selectedDepth = measureDepth(selectedPoint);

		if (selectedDepth.isPresent()) {
			applyTargetLensPos(selectedDepth.get());
			return true;
		}

		Optional<AfMeasurement> nearestDepth = measureNearest(activePoints.subList(1, activePoints.size()));
		if (nearestDepth.isPresent()) {
			applyTargetLensPos(nearestDepth.get());
			return true;
		}

		return false;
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
			focusedPoint = null;
			afStatus = AfStatus.IDLE;
			return;
		}

		if (shouldMeasure()) {
			boolean result = measure();
			if (result) {
				moveFocus(dt);
			} else {
				focusedPoint = null;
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

	public static AfPoint getFocusedPoint() {
		return focusedPoint;
	}
}
