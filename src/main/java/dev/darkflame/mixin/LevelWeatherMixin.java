package dev.darkflame.mixin;

import dev.darkflame.atmosphere.Atmosphere;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelWeatherMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void darkflame$rain(float delta, CallbackInfoReturnable<Float> info) {
        int weather = Atmosphere.settings.weather;
        // Only the client's copy of the world; a singleplayer server is left alone.
        if (weather != 0 && darkflame$applies()) info.setReturnValue(weather == 1 ? 0f : 1f);
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void darkflame$thunder(float delta, CallbackInfoReturnable<Float> info) {
        int weather = Atmosphere.settings.weather;
        if (weather != 0 && darkflame$applies()) info.setReturnValue(weather == 3 ? 1f : 0f);
    }

    private boolean darkflame$applies() {
        Level level = (Level) (Object) this;
        return level instanceof ClientLevel && level.canHaveWeather();
    }
}
