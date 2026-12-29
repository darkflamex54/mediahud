package dev.darkflame.mixin;

import dev.darkflame.atmosphere.Atmosphere;
import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientClockManager.class)
public class ClientClockManagerMixin {
    @Inject(method = "getTotalTicks", at = @At("RETURN"), cancellable = true)
    private void darkflame$time(Holder<WorldClock> clock, CallbackInfoReturnable<Long> info) {
        int time = Atmosphere.settings.time;
        if (time < 0 || !clock.is(WorldClocks.OVERWORLD)) return;
        // Keep the server's day number so the moon phase stays right.
        info.setReturnValue(Math.floorDiv(info.getReturnValueJ(), 24000L) * 24000L + time);
    }
}
