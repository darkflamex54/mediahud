package dev.darkside.mixin;

import dev.darkside.size.PlayerSize;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void darkside$size(Avatar entity, AvatarRenderState state, float delta, CallbackInfo info) {
        float factor = PlayerSize.factor();
        // Your own player only.
        if (factor == 1f || entity != Minecraft.getInstance().player) return;
        state.scale *= factor;
        state.shadowRadius *= factor;
    }
}
