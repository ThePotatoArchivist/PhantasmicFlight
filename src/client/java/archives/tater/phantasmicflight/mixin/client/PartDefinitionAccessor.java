package archives.tater.phantasmicflight.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import net.minecraft.client.model.geom.builders.PartDefinition;

@Mixin(PartDefinition.class)
public interface PartDefinitionAccessor {
    @Accessor("children")
    Map<String, PartDefinition> phantasmicflight$getChildren();
}
