package com.kentaki.trainspotter.client;

import com.trainspotter.trainspotter.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Mouse;

import static com.kentaki.trainspotter.client.CameraSetting.getCurrentDriveMode;
import static com.kentaki.trainspotter.client.ViewfinderHandler.isActive;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class Shutter {
	private static boolean wasDown = false;
	private static long lastShotTime = 0;
	private static int shotCount = 0;


	private static void shoot(){
		shotCount++;
		System.out.println("clicked! shotCount: " + shotCount );
	}

	@SubscribeEvent
	public static void onRenderTick(TickEvent.RenderTickEvent event){
		if(event.phase != TickEvent.Phase.END) return;

		boolean isDown = Mouse.isButtonDown(0);
		long now = System.currentTimeMillis();

		boolean willShoot = getCurrentDriveMode() == DriveMode.SINGLE
			? isDown && !wasDown
			: now - lastShotTime >= getCurrentDriveMode().getInterval();

		if(isActive() && isDown) {
			if(willShoot) {
				shoot();
				lastShotTime = now;
			}
		}

		wasDown = isDown;
	}
}
