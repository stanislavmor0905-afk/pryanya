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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.Collection;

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

    public static final int BG_MAIN = 0xEE140C07;
    public static final int BG_SIDEBAR = 0xFF1C110A;
    public static final int BG_CARD = 0xFF24160D;
    public static final int BG_CARD_HOVER = 0xFF332013;
    public static final int ACCENT_GOLD = 0xFFFFB84D;
    public static final int ACCENT_CARAMEL = 0xFFD97724;
    public static final int TEXT_LIGHT = 0xFFF7EBDD;
    public static final int TEXT_MUTED = 0xFFB8A28A;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pryanya.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && entity instanceof LivingEntity living) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PryanyaClickGui());
                }
            }

            if (client.player != null) {
                if (autoSprint
                        && client.options.keyUp.isDown()
                        && !client.player.isShiftKeyDown()
                        && !client.player.horizontalCollision
                        && client.player.getFoodData().getFoodLevel() > 6) {
                    client.player.setSprinting(true);
                }
            }

            if (client.crosshairPickEntity instanceof LivingEntity living && living.isAlive()) {
                currentTarget = living;
                lastTargetTime = System.currentTimeMillis();
            }

            if (currentTarget != null) {
                if (!currentTarget.isAlive() || System.currentTimeMillis() - lastTargetTime > 4000L) {
                    currentTarget = null;
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderAllHud);
    }

    private void renderAllHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }

        if (showWatermark) renderWatermarkAndStats(g, mc);
        if (showEffects) renderEffectsHud(g, mc);
        if (showTargetHud) renderTargetHud(g, mc);
        if (showArmor) renderArmorHud(g, mc);
    }

    private void renderWatermarkAndStats(GuiGraphics g, Minecraft mc) {
        int fps = mc.getFps();
        BlockPos pos = mc.player.blockPosition();
        int totems = countTotems(mc);

        String brand = "ПРЯНЯ VISUAL";
        String sub = String.format("FPS %d  •  %d, %d, %d  •  Тотемы: %d",
                fps, pos.getX(), pos.getY(), pos.getZ(), totems);

        int pad = 7;
        int x = 8;
        int y = 8;
        int w = Math.max(mc.font.width(brand), mc.font.width(sub)) + pad * 2 + 4;
        int h = 30;

        drawStyledBox(g, x, y, w, h);
        g.fill(x, y, x + 3, y + h, ACCENT_GOLD);

        g.drawString(mc.font, brand, x + pad + 3, y + 5, ACCENT_GOLD, true);
        g.drawString(mc.font, sub, x + pad + 3, y + 17, TEXT_LIGHT, true);
    }

    private void renderEffectsHud(GuiGraphics g, Minecraft mc) {
        Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
        if (effects.isEmpty()) return;

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();
        int y = Math.max(45, screenH / 2 - (effects.size() * 20) / 2);

        for (MobEffectInstance effect : effects) {
            String name = effect.getEffect().value().getDisplayName().getString();
            int amp = effect.getAmplifier();
            String level = amp > 0 ? " " + toRoman(amp + 1) : "";
            int ticks = effect.getDuration();
            String time = effect.isInfiniteDuration() ? "∞" : formatDuration(ticks);

            String leftText = name + level;
            int w = mc.font.width(leftText + "  " + time) + 16;
            int h = 18;
            int x = screenW - w - 8;

            drawStyledBox(g, x, y, w, h);
            g.fill(x + w - 2, y, x + w, y + h, ACCENT_CARAMEL);

            g.drawString(mc.font, leftText, x + 6, y + 5, TEXT_LIGHT, true);
            int timeW = mc.font.width(time);
            g.drawString(mc.font, time, x + w - timeW - 7, y + 5, ACCENT_GOLD, true);

            y += h + 3;
        }
    }

    private void renderTargetHud(GuiGraphics g, Minecraft mc) {
        LivingEntity target = currentTarget;
        if (target == null && mc.screen instanceof PryanyaClickGui) {
            target = mc.player;
        }
        if (target == null) return;

        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        int w = 152;
        int h = 42;
        int x = screenW / 2 + 16;
        int y = screenH / 2 + 10;

        float hp = target.getHealth();
        float maxHp = Math.max(1.0f, target.getMaxHealth());
        float absorb = target.getAbsorptionAmount();

        animatedHealth = Mth.lerp(0.18f, animatedHealth, Mth.clamp(hp, 0.0f, maxHp));
        float pct = Mth.clamp(animatedHealth / maxHp, 0.0f, 1.0f);

        drawStyledBox(g, x, y, w, h);

        String name = target.getName().getString();
        if (mc.font.width(name) > w - 14) {
            name = mc.font.plainSubstrByWidth(name, w - 20) + "..";
        }

        String hpText = absorb > 0
                ? String.format("%.1f + %.1f HP", hp, absorb)
                : String.format("%.1f / %.1f HP", hp, maxHp);

        g.drawString(mc.font, name, x + 7, y + 6, TEXT_LIGHT, true);
        g.drawString(mc.font, hpText, x + 7, y + 17, TEXT_MUTED, true);

        int barX = x + 7;
        int barY = y + 30;
        int barW = w - 14;
        int barH = 6;

        g.fill(barX, barY, barX + barW, barY + barH, 0xFF2B1B10);
        int fillW = (int) (barW * pct);
        int barColor = pct > 0.5f ? ACCENT_GOLD : (pct > 0.25f ? 0xFFE67E22 : 0xFFE74C3C);
        if (fillW > 0) {
            g.fill(barX, barY, barX + fillW, barY + barH, barColor);
        }
    }

    private void renderArmorHud(GuiGraphics g, Minecraft mc) {
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        int x = screenW / 2 + 96;
        int y = screenH - 22;

        int offset = 0;
        for (ItemStack stack : mc.player.getInventory().armor) {
            if (!stack.isEmpty()) {
                g.renderItem(stack, x + offset, y);
                g.renderItemDecorations(mc.font, stack, x + offset, y);
                offset += 18;
            }
        }
    }

    public static void drawStyledBox(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG_MAIN);
        g.fill(x, y, x + w, y + 1, ACCENT_CARAMEL);
        g.fill(x, y + h - 1, x + w, y + h, ACCENT_CARAMEL);
        g.fill(x, y, x + 1, y + h, ACCENT_CARAMEL);
        g.fill(x + w - 1, y, x + w, y + h, ACCENT_CARAMEL);
    }

    private static int countTotems(Minecraft mc) {
        int count = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        return count;
    }

    private static String formatDuration(int ticks) {
        int totalSec = Math.max(0, ticks / 20);
        return String.format("%d:%02d", totalSec / 60, totalSec % 60);
    }

    private static String toRoman(int num) {
        return switch (num) {
            case 1 -> "I";
