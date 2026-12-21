
package com.kentaki.trainspotter.client.af;

import com.kentaki.trainspotter.client.LensSpec;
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
import java.util.*;
import java.util.stream.Collectors;

import static com.kentaki.trainspotter.client.af.AfSelection.getAllAFPoints;
import static com.kentaki.trainspotter.client.af.AfSelection.getSelectedPoint;
import static com.kentaki.trainspotter.client.FinderHandler.isHalfPressed;
import static com.kentaki.trainspotter.client.af.AfSetting.getAfOperation;
import static com.kentaki.trainspotter.client.af.AfSetting.getAreaMode;
import static com.kentaki.trainspotter.client.af.ShaderDepthProbe.*;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class AutoFocus {

	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final int MAX_DISTANCE = 128;
	private static final double FOCUS_TOLERANCE = 0.02;

	private static AfStatus afStatus = AfStatus.IDLE;
	private static AfPoint nearestFocusedPoint = null;
	private static Set<AfPoint> focusedPoints = Collections.emptySet();

	private static double currentLensPos = 0.0;
	private static double targetLensPos = 0.0;
	private static long lastFrame = 0;

	private static final double LENS_SPEED = 2.0;
	private static final double FOCUSED_THRESHOLD = 0.001;
	private static final double MIN_FOCUS_DISTANCE = LensSpec.MIN_FOCUS_DISTANCE;

	private static boolean wasHalfPressed = false;

	enum MeasureResult { SUCCESS, FAILED, PENDING }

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

	private static double toLensPos(double depth){
		return 1.0 / Math.max(MIN_FOCUS_DISTANCE, depth);
	}

	private static void applyTargetLensPos(AfMeasurement measure) {
		targetLensPos = toLensPos(measure.getDepth());
	}

	private static boolean shouldMeasure() {
		if (!isHalfPressed()) return false;

		AfOperation operation = getAfOperation();

		if (operation == AfOperation.ONE_SHOT) {
			return afStatus != AfStatus.FOCUSED;
		}

		return operation == AfOperation.AI_SERVO;
	}

	private static Optional<AfMeasurement> selectedFirst(
		List<AfMeasurement> measurements,
		AfPoint selectedPoint
	) {
		Optional<AfMeasurement> selected = measurements.stream()
			.filter(m -> m.getPoint() == selectedPoint)
			.findFirst();

		return selected.isPresent() ? selected : nearest(measurements);
	}

	private static Optional<AfMeasurement> nearest(List<AfMeasurement> allList){
		return allList.stream().min(Comparator.comparingDouble(AfMeasurement::getDepth));
	}

	private static MeasureResult measure() {
		boolean useShader = isAvailable();
		AfAreaMode areaMode = getAreaMode();
		List<AfPoint> activePoints = areaMode.getActivePoints(getAllAFPoints(), getSelectedPoint());

		if(useShader){
			request(activePoints);
		}

		List<AfMeasurement> measurements = measureAll(activePoints);
		if (measurements.isEmpty()) {
			boolean allRead = activePoints.stream().allMatch(ShaderDepthProbe::hasResult);
			if (useShader && !allRead) return MeasureResult.PENDING;

			return MeasureResult.FAILED;
		}

		AfMeasureMode mode = areaMode.getMeasureMode();
		Optional<AfMeasurement> target;

		if (mode == AfMeasureMode.NEAREST_FIRST) {
			target = nearest(measurements);
		} else {
			target = selectedFirst(measurements, activePoints.get(0));
		}

		if (!target.isPresent()) return MeasureResult.FAILED;

		applyTargetLensPos(target.get());

		nearestFocusedPoint = target.get().getPoint();
		focusedPoints = collectFocusedPoints(measurements, target.get());
		return MeasureResult.SUCCESS;
	}

	private static Optional<AfMeasurement> measureDepth(AfPoint point) {
		if (isAvailable()) return measureDepthByShader(point);
		return measureDepthByRaycast(point);
	}

	private static List<AfMeasurement> measureAll(List<AfPoint> activePoints) {
		List<AfMeasurement> measurements = new ArrayList<>();
		for (AfPoint point : activePoints) {
			measureDepth(point).ifPresent(measurements::add);
		}
		return measurements;
	}

	private static Optional<AfMeasurement> measureDepthByRaycast(AfPoint point) {
		FocusRay ray = FocusRay.create(point);
		RayTraceResult result = raycast(ray);

		if (result == null) return Optional.empty();

		return Optional.of(AfMeasurement.create(point, ray.depthOf(result.hitVec)));
	}

	private static Optional<AfMeasurement> measureDepthByShader(AfPoint point) {
		if(!hasResult(point))	return Optional.empty();
		return getDistance(point).map(v -> AfMeasurement.create(point, v));
	}

	private static Set<AfPoint> collectFocusedPoints(
		List<AfMeasurement> measurements,
		AfMeasurement targetPoint
	) {
		double target = toLensPos(targetPoint.getDepth());

		return measurements.stream()
			.filter(v -> Math.abs(target - toLensPos(v.getDepth())) <= FOCUS_TOLERANCE)
			.map(AfMeasurement::getPoint)
			.collect(Collectors.toSet());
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
			if(isAvailable()) request(Collections.emptyList());

			focusedPoints = Collections.emptySet();
			nearestFocusedPoint = null;
			afStatus = AfStatus.IDLE;
			return;
		}

		if (shouldMeasure()) {
			MeasureResult result = measure();

			switch (result) {
				case SUCCESS:
					moveFocus(dt);
					break;
				case FAILED:
					focusedPoints = Collections.emptySet();
					nearestFocusedPoint = null;
					afStatus = AfStatus.FAILED;
					break;
				case PENDING:
					break;
			}
		}else{
			request(Collections.emptyList());
		}
	}

	public static AfStatus getAfStatus() {
		return afStatus;
	}

	public static double getCurrentLensPos(){
		return currentLensPos;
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

	public static AfPoint getTargetPoint() {
		return nearestFocusedPoint;
	}

	public static Set<AfPoint> getFocusedPoints() {
		return Collections.unmodifiableSet(focusedPoints);
	}
}
