package com.kentaki.trainspotter.client.gui;

import com.trainspotter.trainspotter.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.shader.Framebuffer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public class FinderCapture {
	private static final Minecraft mc = Minecraft.getMinecraft();
	private static final int TOP_BAR_HEIGHT = 20;
	private static final int BOTTOM_BAR_HEIGHT = 40;

	public static int finderTextureId = -1;
	public static int lastWidth = -1;
	public static int lastHeight = -1;

	private static void copyTexture() {
		Framebuffer framebuffer = mc.getFramebuffer();
		int displayWidth = mc.displayWidth;
		int displayHeight = mc.displayHeight;

		if (finderTextureId == -1 || lastWidth != displayWidth || lastHeight != displayHeight) {
			if (finderTextureId != -1) {
				GL11.glDeleteTextures(finderTextureId);
			}

			int textureId = GL11.glGenTextures();

			GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);

			GL11.glTexImage2D(
				GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA,
				displayWidth, displayHeight,
				0, GL11.GL_RGBA,
				GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null
			);

			lastWidth = displayWidth;
			lastHeight = displayHeight;
			finderTextureId =  textureId;
		}

		framebuffer.bindFramebuffer(true);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, finderTextureId);
		GL11.glCopyTexSubImage2D(
			GL11.GL_TEXTURE_2D,
			0, 0, 0,
			0, 0, displayWidth, displayHeight
		);
	}

	public static void pasteTexture(ViewRect rect) {
		copyTexture();

		ScaledResolution scale = new ScaledResolution(mc);

		int width = scale.getScaledWidth();
		int height = scale.getScaledHeight();

		double fw = rect.getWidth();
		double fh = rect.getHeight();
		double fx = rect.getTopLeftX();
		double fy = rect.getTopLeftY();

		GlStateManager.disableDepth();
		GlStateManager.depthMask(false);
		GlStateManager.matrixMode(GL11.GL_PROJECTION);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.ortho(0.0D, width, height, 0.0D, 1000.0D, 3000.0D);
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.translate(0.0F, 0.0F, -2000.0F);

		GlStateManager.disableLighting();
		GlStateManager.enableTexture2D();
		GlStateManager.disableAlpha();
		GlStateManager.disableBlend();
		Gui.drawRect(mc.displayWidth, mc.displayHeight, 0, 0, 0xFF000000);
		GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
		GlStateManager.bindTexture(finderTextureId);

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder bufferbuilder = tessellator.getBuffer();

		bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
		bufferbuilder.pos(fx, fy + fh, 0).tex(0, 0).endVertex();
		bufferbuilder.pos(fx + fw, fy + fh, 0).tex(1, 0).endVertex();
		bufferbuilder.pos(fx + fw, fy, 0).tex(1, 1).endVertex();
		bufferbuilder.pos(fx, fy, 0).tex(0, 1).endVertex();
		tessellator.draw();

		GlStateManager.enableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.enableTexture2D();
		GlStateManager.matrixMode(GL11.GL_PROJECTION);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(GL11.GL_MODELVIEW);
		GlStateManager.popMatrix();
		GlStateManager.depthMask(true);
		GlStateManager.enableDepth();
	}
}
