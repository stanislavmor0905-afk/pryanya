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
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PryanyaVisualClient implements ClientModInitializer {

    public static boolean showTargetHud = true;
    public static boolean showStaffList = true;
    public static boolean showArmor = true;
    public static boolean showWatermark = true;
    public static boolean showEffects = true;
    public static boolean showKeystrokes = true;
    public static int themeIndex = 0;

    public static boolean autoSprint = true;
    public static boolean fullBright = true;

    public static boolean viewModelEnabled = true;
    public static float handX = 0.05f;
    public static float handY = -0.05f;
    public static float handZ = -0.10f;
    public static int swingMode = 1;
    public static final String[] SWING_NAMES = {"Обычный", "Плавный", "Круговой", "Блок-хит"};
    public static final String[] THEME_NAMES = {"Карамель", "Неон", "Рубин", "Лёд"};
    public static final int[] THEME_ACCENT = {0xFFFFB84D, 0xFF00FFAA, 0xFFFF4D6D, 0xFF5CE1E6};
    public static final int[] THEME_BORDER = {0xFFD97724, 0xFF00B87A, 0xFFC9184A, 0xFF0096C7};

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

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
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
            if (mc.player != null) {
                if (autoSprint && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()
                        && !mc.player.horizontalCollision && mc.player.getFoodData().getFoodLevel() > 6) {
                    mc.player.setSprinting(true);
                }
                if (fullBright && mc.options.gamma().get() < 10.0) mc.options.gamma().set(15.0);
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
        int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
        int acc = THEME_ACCENT[themeIndex];

        if (showWatermark) {
            int totems = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack s = mc.player.getInventory().getItem(i);
                if (s.is(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
            }
            String sub = String.format("FPS %d • %d, %d, %d • Тотемы: %d", mc.getFps(), mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), totems);
            int w = Math.max(mc.font.width("ПРЯНЯ VISUAL"), mc.font.width(sub)) + 18;
            PryanyaClickGui.box(g, 8, 8, w, 30);
            g.fill(8, 8, 11, 38, acc);
            g.drawString(mc.font, "ПРЯНЯ VISUAL", 18, 13, acc, true);
            g.drawString(mc.font, sub, 18, 25, 0xFFF7EBDD, true);
        }

        if (showStaffList) {
            List<String> staff = getStaffList(mc);
            if (!staff.isEmpty() || mc.screen instanceof PryanyaClickGui) {
                int sy = showWatermark ? 44 : 8, rows = Math.max(1, staff.size());
                PryanyaClickGui.box(g, 8, sy, 135, 18 + rows * 12);
                g.drawString(mc.font, "STAFF LIST (" + staff.size() + ")", 14, sy + 4, acc, true);
                if (staff.isEmpty()) g.drawString(mc.font, "Персонал не найден", 14, sy + 16, 0xFFB8A28A, false);
                for (int i = 0; i < staff.size(); i++) g.drawString(mc.font, "• " + staff.get(i), 14, sy + 16 + i * 12, 0xFFF7EBDD, true);
            }
        }

        if (showEffects && !mc.player.getActiveEffects().isEmpty()) {
            int y = Math.max(45, sh / 2 - mc.player.getActiveEffects().size() * 10);
            for (MobEffectInstance eff : mc.player.getActiveEffects()) {
                String name = eff.getEffect().value().getDisplayName().getString() + (eff.getAmplifier() > 0 ? " " + (eff.getAmplifier() + 1) : "");
                String time = eff.isInfiniteDuration() ? "∞" : String.format("%d:%02d", Math.max(0, eff.getDuration() / 20) / 60, Math.max(0, eff.getDuration() / 20) % 60);
                int w = mc.font.width(name + "  " + time) + 16, x = sw - w - 8;
                PryanyaClickGui.box(g, x, y, w, 18);
                g.drawString(mc.font, name, x + 6, y + 5, 0xFFF7EBDD, true);
                g.drawString(mc.font, time, x + w - mc.font.width(time) - 6, y + 5, acc, true);
                y += 21;
            }
        }

        LivingEntity target = (currentTarget == null && mc.screen instanceof PryanyaClickGui) ? mc.player : currentTarget;
        if (showTargetHud && target != null) {
            int x = sw / 2 + 16, y = sh / 2 + 10, w = 155, h = 44;
            float hp = target.getHealth(), max = Math.max(1f, target.getMaxHealth()), dist = mc.player.distanceTo(target);
            animatedHealth = Mth.lerp(0.18f, animatedHealth, Mth.clamp(hp, 0f, max));
            PryanyaClickGui.box(g, x, y, w, h);
            String status = hp <= mc.player.getHealth() ? "§aWIN" : "§cLOSE";
            g.drawString(mc.font, target.getName().getString(), x + 7, y + 6, 0xFFF7EBDD, true);
            g.drawString(mc.font, status, x + w - mc.font.width(status) - 7, y + 6, acc, true);
            g.drawString(mc.font, String.format("%.1f HP • %.1fm", hp, dist), x + 7, y + 18, 0xFFB8A28A, true);
            g.fill(x + 7, y + 32, x + w - 7, y + 38, 0xFF2B1B10);
            int fill = (int) ((w - 14) * Mth.clamp(animatedHealth / max, 0f, 1f));
            if (fill > 0) g.fill(x + 7, y + 32, x + 7 + fill, y + 38, acc);
        }

        if (showKeystrokes) {
            int kx = 8, ky = sh - 54;
            drawKey(g, mc, kx + 22, ky, 20, 20, "W", mc.options.keyUp.isDown(), acc);
            drawKey(g, mc, kx, ky + 22, 20, 20, "A", mc.options.keyLeft.isDown(), acc);
            drawKey(g, mc, kx + 22, ky + 22, 20, 20, "S", mc.options.keyDown.isDown(), acc);
            drawKey(g, mc, kx + 44, ky + 22, 20, 20, "D", mc.options.keyRight.isDown(), acc);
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

    private void drawKey(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String txt, boolean down, int acc) {
        PryanyaClickGui.box(g, x, y, w, h);
        if (down) g.fill(x + 1, y + 1, x + w - 1, y + h - 1, acc);
        g.drawCenteredString(mc.font, txt, x + w / 2, y + 6, down ? 0xFF140C07 : 0xFFF7EBDD);
    }

    private List<String> getStaffList(Minecraft mc) {
        List<String> list = new ArrayList<>();
        if (mc.getConnection() == null) return list;
        String[] tags = {"helper", "moder", "admin", "staff", "curator", "owner", "модер", "админ", "хелпер", "стафф"};
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
            String full = info.getTabListDisplayName() != null ? info.getTabListDisplayName().getString() : info.getProfile().name();
            String low = full.toLowerCase(Locale.ROOT);
            for (String tag : tags) {
                if (low.contains(tag)) { list.add(full); break; }
            }
        }
        return list;
    }
}
