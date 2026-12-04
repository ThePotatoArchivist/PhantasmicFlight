package archives.tater.phantasmicflight.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

@Mixin(LayerDefinition.class)
public interface LayerDefinitionAccessor {
    @Accessor
    MeshDefinition getMesh();
}
