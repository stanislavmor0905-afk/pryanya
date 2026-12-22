package com.pryanya.visual;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class PryanyaVisualClient implements ClientModInitializer {

    public static boolean showWatermark = true;
    public static boolean showEffects = true;
    public static boolean showTargetHud = true;
    public static boolean showArmor = true;
    public static boolean autoSprint = true;

    public static boolean viewModelEnabled = true;
    public static float handX = 0.05f;
    public static float handY = -0.05f;
    public static float handZ = -0.10f;
    public static int swingMode = 1;
    public static final String[] SWING_NAMES = {"Обычный", "Плавный", "Круговой", "Блок-хит"};

    private static KeyMapping menuKey;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("pryanya", "visual")
    );

    private static LivingEntity currentTarget = null;
    private static long lastTargetTime = 0L;
    private static float animatedHealth = 20.0f;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pryanya.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && entity instanceof LivingEntity living) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new PryanyaClickGui());
            }
            if (mc.player != null && autoSprint && mc.options.keyUp.isDown()
                    && !mc.player.isShiftKeyDown() && !mc.player.horizontalCollision
                    && mc.player.getFoodData().getFoodLevel() > 6) {
                mc.player.setSprinting(true);
            }
            if (mc.crosshairPickEntity instanceof LivingEntity living && living.isAlive()) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }
            if (currentTarget != null && (!currentTarget.isAlive() || System.currentTimeMillis() - lastTargetTime > 4000L)) {
                currentTarget = null;
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getDebugOverlay().showDebugScreen()) return;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        if (showWatermark) {
            BlockPos pos = mc.player.blockPosition();
            int totems = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack s = mc.player.getInventory().getItem(i);
                if (s.is(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
            }
            String sub = String.format("FPS %d • %d, %d, %d • Тотемы: %d", mc.getFps(), pos.getX(), pos.getY(), pos.getZ(), totems);
            int w = Math.max(mc.font.width("ПРЯНЯ VISUAL"), mc.font.width(sub)) + 18;
            PryanyaClickGui.box(g, 8, 8, w, 30);
            g.fill(8, 8, 11, 38, 0xFFFFB84D);
            g.drawString(mc.font, "ПРЯНЯ VISUAL", 18, 13, 0xFFFFB84D, true);
            g.drawString(mc.font, sub, 18, 25, 0xFFF7EBDD, true);
        }

        if (showEffects && !mc.player.getActiveEffects().isEmpty()) {
            int y = Math.max(45, sh / 2 - mc.player.getActiveEffects().size() * 10);
            for (MobEffectInstance eff : mc.player.getActiveEffects()) {
                String name = eff.getEffect().value().getDisplayName().getString() + (eff.getAmplifier() > 0 ? " " + (eff.getAmplifier() + 1) : "");
                int sec = Math.max(0, eff.getDuration() / 20);
                String time = eff.isInfiniteDuration() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                int w = mc.font.width(name + "  " + time) + 16;
                int x = sw - w - 8;
                PryanyaClickGui.box(g, x, y, w, 18);
                g.drawString(mc.font, name, x + 6, y + 5, 0xFFF7EBDD, true);
                g.drawString(mc.font, time, x + w - mc.font.width(time) - 6, y + 5, 0xFFFFB84D, true);
                y += 21;
            }
        }

        LivingEntity target = (currentTarget == null && mc.screen instanceof PryanyaClickGui) ? mc.player : currentTarget;
        if (showTargetHud && target != null) {
            int x = sw / 2 + 16, y = sh / 2 + 10, w = 150, h = 42;
            float hp = target.getHealth(), max = Math.max(1f, target.getMaxHealth());
            animatedHealth = Mth.lerp(0.18f, animatedHealth, Mth.clamp(hp, 0f, max));
            PryanyaClickGui.box(g, x, y, w, h);
            g.drawString(mc.font, target.getName().getString(), x + 7, y + 6, 0xFFF7EBDD, true);
            g.drawString(mc.font, String.format("%.1f / %.1f HP", hp, max), x + 7, y + 17, 0xFFB8A28A, true);
            g.fill(x + 7, y + 30, x + w - 7, y + 36, 0xFF2B1B10);
            int fill = (int) ((w - 14) * Mth.clamp(animatedHealth / max, 0f, 1f));
            if (fill > 0) g.fill(x + 7, y + 30, x + 7 + fill, y + 36, 0xFFFFB84D);
        }

        if (showArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
            int off = 0;
            for (EquipmentSlot slot : slots) {
                ItemStack s = mc.player.getItemBySlot(slot);
                if (!s.isEmpty()) {
                    g.renderItem(s, sw / 2 + 96 + off, sh - 22);
                    g.renderItemDecorations(mc.font, s, sw / 2 + 96 + off, sh - 22);
                    off += 18;
                }
            }
        }
    }
}
