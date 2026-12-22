package com.pryanya.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pryanya.visual.PryanyaVisualClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ViewModelMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void onRenderArm(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack matrices, MultiBufferSource buf, int light, CallbackInfo ci) {
        if (!PryanyaVisualClient.viewModelEnabled || stack.isEmpty()) return;
        boolean right = (hand == InteractionHand.MAIN_HAND && player.getMainArm() == HumanoidArm.RIGHT) || (hand == InteractionHand.OFF_HAND && player.getMainArm() == HumanoidArm.LEFT);
        float side = right ? 1.0f : -1.0f;
        matrices.translate(PryanyaVisualClient.handX * side, PryanyaVisualClient.handY, PryanyaVisualClient.handZ);
        if (hand == InteractionHand.MAIN_HAND && swing > 0.0f) {
            float sinSq = Mth.sin(swing * swing * (float) Math.PI);
            float sinSqrt = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
            switch (PryanyaVisualClient.swingMode) {
                case 1 -> { matrices.mulPose(Axis.YP.rotationDegrees(side * -25f * sinSqrt)); matrices.mulPose(Axis.XP.rotationDegrees(-45f * sinSqrt)); }
                case 2 -> matrices.mulPose(Axis.ZP.rotationDegrees(side * swing * 360f));
                case 3 -> { matrices.translate(0f, 0.05f * sinSqrt, 0f); matrices.mulPose(Axis.YP.rotationDegrees(side * -35f * sinSq)); matrices.mulPose(Axis.ZP.rotationDegrees(side * 25f * sinSqrt)); matrices.mulPose(Axis.XP.rotationDegrees(-55f * sinSqrt)); }
            }
        }
    }
}
