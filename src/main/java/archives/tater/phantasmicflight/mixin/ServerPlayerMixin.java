package archives.tater.phantasmicflight.mixin;

import archives.tater.phantasmicflight.PhantasmicFlight;
import archives.tater.phantasmicflight.PhantasmicFlightAttachments;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {

    public ServerPlayerMixin(Level level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @ModifyExpressionValue(
            method = "startSleepInBed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z")
    )
    private boolean allowInsomniaOmen(boolean original) {
        return original || PhantasmicFlight.hasInsomniaOrOmen(this);
    }

    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    private void tickAttachments(CallbackInfo ci) {
        PhantasmicFlightAttachments.tickAttachments((ServerPlayer) (Player) this);
    }
}
