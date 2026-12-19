package com.yarox.optimized.mixin;

import com.yarox.optimized.Yaroxoptimized;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void yaroxoptimized$applyDistanceCull(
            E entity,
            Frustum culler,
            double cameraX,
            double cameraY,
            double cameraZ,
            float partialTicks,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (Yaroxoptimized.shouldCullEntity(entity, cameraX, cameraY, cameraZ)) {
            cir.setReturnValue(false);
        }
    }
}
