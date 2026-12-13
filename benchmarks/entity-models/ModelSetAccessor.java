package settingdust.lazyyyyy.mixin.minecraft.v21.lazy_entity_renderers.async;

import java.util.Map;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityModelSet.class)
public interface ModelSetAccessor {
    @Accessor("roots") Map<ModelLayerLocation, LayerDefinition> lazyyyyy$roots();
    @Accessor("roots") void lazyyyyy$roots(Map<ModelLayerLocation, LayerDefinition> roots);
}
