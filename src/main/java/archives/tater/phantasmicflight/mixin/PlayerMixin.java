package archives.tater.phantasmicflight.mixin;

import archives.tater.phantasmicflight.PhantasmicFlight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @ModifyReturnValue(
            method = "wantsToStopRiding",
            at = @At("RETURN")
    )
    private boolean preventDismountPhantom(boolean original) {
        return original && !(getVehicle() instanceof Phantom);
    }

    @ModifyExpressionValue(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z")
    )
    private boolean allowInsomniaOmen(boolean original) {
        return original || PhantasmicFlight.hasInsomniaOrOmen(this);
    }
}
