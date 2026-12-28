package settingdust.lazyyyyy.forge.minecraft.mixin.lazy_entity_renderers.block_entities.compat.structurize;

import com.ldtteam.structurize.client.TagSubstitutionRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.lazyyyyy.forge.minecraft.StructurizeRenderer;
import settingdust.lazyyyyy.minecraft.RequiresMod;

@RequiresMod("structurize")
@Mixin(value = TagSubstitutionRenderer.class, remap = false)
abstract class TagSubstitutionRendererMixin {
    @Shadow private static TagSubstitutionRenderer INSTANCE;

    static {
        StructurizeRenderer.setBeforeReload(() -> INSTANCE = null);
    }

    @Unique
    private static final ResourceLocation lazyyyyy$tagSubstitution = new ResourceLocation("structurize", "tagsubstitution");

    // The block renderer constructor sets INSTANCE before the original getter reads it.
    @Inject(method = "getInstance()Lcom/ldtteam/structurize/client/TagSubstitutionRenderer;",
            at = @At("HEAD"), require = 0, allow = 1)
    private static void lazyyyyy$ensureRenderer(CallbackInfoReturnable<?> cir) {
        if (INSTANCE != null) return;
        var dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        var renderers = ((BlockEntityRenderDispatcherAccessor) dispatcher).lazyyyyy$blockEntityRenderers();
        renderers.get(BuiltInRegistries.BLOCK_ENTITY_TYPE.get(lazyyyyy$tagSubstitution));
    }
}
