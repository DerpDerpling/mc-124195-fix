package derp.mc124195fix.client.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightArm;

    @Shadow
    private HumanoidArm getAttackArm(LivingEntity entity) {
        throw new AssertionError();
    }

    @Inject(method = "setupAttackAnimation", at = @At("TAIL"))
    private void fixLeftHandSwing(LivingEntity entity, float ageInTicks, CallbackInfo ci) {
        float attackTime = ((HumanoidModel<?>) (Object) this).attackTime;

        if (attackTime <= 0.0F || getAttackArm(entity) != HumanoidArm.LEFT) {
            return;
        }

        // MC-124195: Correct the mirrored X rotation.
        leftArm.xRot -= body.yRot;
        rightArm.xRot -= body.yRot;

        // MC-124195: Reverse the attacking arm's Z rotation.
        leftArm.zRot += Mth.sin(attackTime * (float) Math.PI) * 0.8F;
    }
}