package com.pryanya.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class PryanyaVisualClient implements ClientModInitializer {

    private static boolean enabled = true;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pryanya.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.pryanya.visual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("§6[Пряня] §fВизуал: " + (enabled ? "§aВКЛ" : "§cВЫКЛ")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!enabled || client.player == null || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        int fps = client.getCurrentFps();
        BlockPos pos = client.player.getBlockPos();

        String title = "ПРЯНЯ VISUAL";
        String stats = String.format("FPS: %d  |  XYZ: %d, %d, %d", fps, pos.getX(), pos.getY(), pos.getZ());

        int padding = 6;
        int x = 8;
        int y = 8;
        int titleWidth = client.textRenderer.getWidth(title);
        int statsWidth = client.textRenderer.getWidth(stats);
        int boxWidth = Math.max(titleWidth, statsWidth) + padding * 2;
        int boxHeight = 28;

        int bgColor = 0xAA1E120A;
        int borderColor = 0xFFFFB84D;
        int titleColor = 0xFFFFB84D;
        int textColor = 0xFFF5E6D3;

        context.fill(x, y, x + boxWidth, y + boxHeight, bgColor);
        context.fill(x, y, x + boxWidth, y + 1, borderColor);
        context.fill(x, y + boxHeight - 1, x + boxWidth, y + boxHeight, borderColor);
        context.fill(x, y, x + 1, y + boxHeight, borderColor);
        context.fill(x + boxWidth - 1, y, x + boxWidth, y + boxHeight, borderColor);

        context.drawTextWithShadow(client.textRenderer, title, x + padding, y + 5, titleColor);
        context.drawTextWithShadow(client.textRenderer, stats, x + padding, y + 16, textColor);
    }
}
