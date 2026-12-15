package vn.borya.addon.mixin;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds a brief stretch gesture after the addon triggers Borya's synchronized hand swing. */
@Mixin(targets = "net.donila.friend.client.BoryaModel", remap = false)
public abstract class BoryaModelMixin {

    @Inject(method = "setAngles(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false, require = 0)
    private void boryaAddon$afterSetAngles(
            WalkerEntity entity,
            float limbAngle,
            float limbDistance,
            float animationProgress,
            float headYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        if (!((Object) this instanceof BipedEntityModel<?> model)) return;

        // Swing progress is synchronized by LivingEntity#swingHand on the server.
        float swing = entity.getHandSwingProgress(1.0F);
        if (swing <= 0.0F) return;

        // Smoothly raise both arms, gently open them outward, and tilt the torso.
        float wave = (float) Math.sin(swing * Math.PI);
        float amount = wave * 0.85F;
        model.rightArm.pitch -= amount;
        model.leftArm.pitch -= amount;
        model.rightArm.roll -= amount * 0.45F;
        model.leftArm.roll += amount * 0.45F;
        model.body.pitch -= amount * 0.10F;
        model.head.pitch -= amount * 0.06F;
    }
}

