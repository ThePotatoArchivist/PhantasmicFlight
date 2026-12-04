package archives.tater.phantasmicflight.mixin;

import archives.tater.phantasmicflight.PhantasmicFlight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AbstractBedBlock;

@Mixin(AbstractBedBlock.class)
public class BedBlockMixin {
    @ModifyExpressionValue(
            method = "useWithoutItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;destroyOnUse()Z")
    )
    private boolean allowInsomniaOmen(boolean original, @Local(argsOnly = true, name = "player") Player player) {
        return original && !PhantasmicFlight.hasInsomniaOrOmen(player);
    }
}
