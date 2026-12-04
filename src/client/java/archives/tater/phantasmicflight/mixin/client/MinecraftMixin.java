package archives.tater.phantasmicflight.mixin.client;

import archives.tater.phantasmicflight.PhantasmicFlightClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(
            method = "handleKeybinds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;setCameraType(Lnet/minecraft/client/CameraType;)V")
    )
    private void clearSavedPerspective(CallbackInfo ci) {
        PhantasmicFlightClient.clearPerspective();
    }
}
