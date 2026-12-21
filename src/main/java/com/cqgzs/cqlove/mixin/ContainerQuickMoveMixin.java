package com.cqgzs.cqlove.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 容器「Shift + 左键长按划过」快速移动：
 * 原版只有 Shift + 左键「单击」把光标下的物品 quickMove 到对面（背包↔容器）。
 * 这里扩展为：按住 Shift + 左键不放，鼠标划过哪些有物品的槽位，就逐个执行 quickMove，
 * 一次长按可移动多个物品。
 *
 * <p>通过 mixin 注入 {@code extractContents}（26.1.2 的容器渲染入口）尾部，
 * 此时 {@code hoveredSlot} 已按当前鼠标位置更新。对同一槽位做 120ms 节流，
 * 防止目标已满时每帧狂发包。</p>
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerQuickMoveMixin {

    @Shadow
    protected Slot hoveredSlot;

    @Shadow
    protected abstract void slotClicked(Slot slot, int slotId, int buttonNum, ContainerInput containerInput);

    private int cqlove$lastSlot = -1;
    private long cqlove$lastTime = 0L;

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void cqlove$dragQuickMove(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a,
                                      CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen == null) {
            return;
        }
        Window window = mc.getWindow();
        long handle = window.handle();
        boolean shift = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean leftDown = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (!shift || !leftDown) {
            cqlove$lastSlot = -1;
            return;
        }

        Slot slot = this.hoveredSlot;
        if (slot == null || !slot.hasItem()) {
            return;
        }

        int idx = slot.index;
        long now = System.currentTimeMillis();
        // 同一槽位节流：换槽立即触发，同槽 120ms 内不重复，避免目标满时刷屏发包
        if (idx == cqlove$lastSlot && now - cqlove$lastTime < 120L) {
            return;
        }
        cqlove$lastSlot = idx;
        cqlove$lastTime = now;
        // 与原版 Shift + 单击完全一致：button=0, QUICK_MOVE
        this.slotClicked(slot, idx, 0, ContainerInput.QUICK_MOVE);
    }
}
