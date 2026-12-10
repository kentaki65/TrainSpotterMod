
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
	private static double focusDistance = Double.POSITIVE_INFINITY;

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

	@Nullable
	private static RayTraceResult measure(){
		AfPoint selectedPoint = getSelectedPoint();
		FocusRay ray = FocusRay.create(selectedPoint);

		RayTraceResult result = raycast(ray);

		if(result == null) {
			afStatus = AfStatus.FAILED;
			return null;
		}

		afStatus = AfStatus.FOCUSED;
		focusDistance = ray.depthOf(result.hitVec);

		return result;
	}

	@SubscribeEvent
	public static void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase == TickEvent.Phase.START) return;

		boolean isPressed = isHalfPressed();
		boolean justReleased = wasHalfPressed && !isPressed;

		wasHalfPressed = isPressed;

		if(shouldMeasure()) {
			RayTraceResult result = measure();
			if (result == null) return;
		};

		if(justReleased) {
			afStatus = AfStatus.IDLE;
		}
	}

	public static AfStatus getAfStatus() {
		return afStatus;
	}

	public static double getFocusDistance() {
		return focusDistance;
	}
}
