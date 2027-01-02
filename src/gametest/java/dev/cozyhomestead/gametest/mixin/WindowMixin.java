package dev.cozyhomestead.gametest.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Opens test games on a portrait monitor, if there is one, and never in front of what the developer is doing. */
@Mixin(Window.class)
public abstract class WindowMixin {
	private static final int TITLE_BAR = 40;

	@Shadow
	public abstract long handle();

	@Inject(method = "createGlfwWindow", at = @At(value = "INVOKE", target = "Lorg/lwjgl/glfw/GLFW;glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", remap = false))
	private static void cozyhomestead$openInBackground(CallbackInfoReturnable<Long> info) {
		GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED, GLFW.GLFW_FALSE);
	}

	/** The constructor itself centers the window on the primary monitor. */
	@Inject(method = "<init>", at = @At("RETURN"))
	private void cozyhomestead$moveToPortraitMonitor(CallbackInfo info) {
		PointerBuffer monitors = GLFW.glfwGetMonitors();
		for (int i = 0; monitors != null && i < monitors.limit(); i++) {
			GLFWVidMode mode = GLFW.glfwGetVideoMode(monitors.get(i));
			if (mode != null && mode.height() > mode.width()) {
				int[] x = new int[1];
				int[] y = new int[1];
				GLFW.glfwGetMonitorPos(monitors.get(i), x, y);
				// Parallel games are stacked below each other
				int slot = Integer.getInteger("smoke.slot", 0);
				GLFW.glfwSetWindowPos(handle(), x[0] + TITLE_BAR, y[0] + TITLE_BAR + slot * (mode.height() - TITLE_BAR) / 4);
				return;
			}
		}
	}
}
