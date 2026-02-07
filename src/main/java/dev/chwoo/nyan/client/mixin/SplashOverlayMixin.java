package dev.chwoo.nyan.client.mixin;

import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer; //class_1921
import net.minecraft.util.Identifier; //class_2960
import net.minecraft.client.MinecraftClient; //class_310
import net.minecraft.client.gui.DrawContext; //class_332
import net.minecraft.util.math.MathHelper; //class_3532
import net.minecraft.client.gui.screen.SplashOverlay; //class_425
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({SplashOverlay.class})
@Environment(EnvType.CLIENT)
public class SplashOverlayMixin {
	@Shadow
	private float progress;
	@Shadow
	@Final
	private static final IntSupplier BRAND_ARGB = () -> {
		return ((Boolean) net.minecraft.client.MinecraftClient.getInstance().options.getMonochromeLogo().getValue()).booleanValue() ? -16777216 : -16764058;
	};
	@Unique
	int[] colors = {16580608, 16619776, 16645376, 3407104, 39166, 6697981};
	@Unique
	int[][] config = {new int[]{2, 10, 1}, new int[]{5, 20, 2}, new int[]{3, 10, 1}, new int[]{2, 10, 1}, new int[]{2, 8, 1}};

	/**
	 * @author EnderPhantomWing
	 * @reason decompile
	 */
	@Overwrite
	private void renderProgressBar(net.minecraft.client.gui.DrawContext drawContext, int minX, int minY, int maxX, int maxY, float opacity) {
		int startX;
		int scale = ((Integer) net.minecraft.client.MinecraftClient.getInstance().options.getGuiScale().getValue()).intValue();
		if (scale > 4) {
			scale = 0;
		}
		int[] conf = this.config[scale];
		int totH = conf[0] * this.colors.length;
		int minY2 = minY - (totH / 2);
		int progX = net.minecraft.util.math.MathHelper.ceil((maxX - minX) * this.progress);
		int alpha = Math.round(opacity * 255.0f);
		int colH = conf[0];
		int width = conf[1];
		int shiftH = conf[2];
		int time = (int) (System.currentTimeMillis() % 1000000);
		int offset = (time / 15) % width;
		for (int i = 0; i <= (progX / width) + 1.0d && (startX = Math.max(minX, (minX + (width * i)) - offset)) < progX + minX; i++) {
			int endX = Math.min((minX + (width * (i + 1))) - offset, minX + progX);
			int shiftHFlag = ((time / (15 * width)) + (i % 2)) % 2;
			for (int col = 0; col < this.colors.length; col++) {
				int startY = minY2 + (colH * col) + (shiftH * shiftHFlag);
				int endY = minY2 + (colH * (col + 1)) + (shiftH * shiftHFlag);
				int k = (alpha << 24) | this.colors[col];
				drawContext.fill(startX, startY, endX, endY, k);
			}
		}
		int sprite = (time / 50) % 6;
		int imgH = (int) (totH * 1.3d);
		int imgW = (int) (imgH * 1.6d);
		int tail = (int) Math.ceil(imgW * 0.2022d);
		drawContext.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTexturedOverlay, net.minecraft.util.Identifier.of("nyan", "textures/sprites/" + sprite + ".png"), (minX + progX) - tail, minY2 - (imgH / 10), 0.0f, 0.0f, imgW, imgH, imgW, imgH, imgW, imgH, (alpha << 24) | 16777215);
	}
}