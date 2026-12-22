package com.pryanya.visual;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public class PryanyaVisualClient implements ClientModInitializer {

    private static boolean enabled = true;
    private static KeyMapping toggleKey;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            ResourceLocation.fromNamespaceAndPath("pryanya", "visual")
    );

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pryanya.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("§6[Пряня] §fВизуал: " + (enabled ? "§aВКЛ" : "§cВЫКЛ")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (!enabled || client.player == null || client.getDebugOverlay().showDebugScreen()) {
            return;
        }

        int fps = client.getFps();
        BlockPos pos = client.player.blockPosition();

        String title = "ПРЯНЯ VISUAL";
        String stats = String.format("FPS: %d  |  XYZ: %d, %d, %d", fps, pos.getX(), pos.getY(), pos.getZ());

        int padding = 6;
        int x = 8;
        int y = 8;
        int titleWidth = client.font.width(title);
        int statsWidth = client.font.width(stats);
        int boxWidth = Math.max(titleWidth, statsWidth) + padding * 2;
        int boxHeight = 28;

        int bgColor = 0xAA1E120A;
        int borderColor = 0xFFFFB84D;
        int titleColor = 0xFFFFB84D;
        int textColor = 0xFFF5E6D3;

        graphics.fill(x, y, x + boxWidth, y + boxHeight, bgColor);
        graphics.fill(x, y, x + boxWidth, y + 1, borderColor);
        graphics.fill(x, y + boxHeight - 1, x + boxWidth, y + boxHeight, borderColor);
        graphics.fill(x, y, x + 1, y + boxHeight, borderColor);
        graphics.fill(x + boxWidth - 1, y, x + boxWidth, y + boxHeight, borderColor);

        graphics.drawString(client.font, title, x + padding, y + 5, titleColor, true);
        graphics.drawString(client.font, stats, x + padding, y + 16, textColor, true);
    }
}
