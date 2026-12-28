package settingdust.lazyyyyy.neoforge.mixin.render.stellarview;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.povstalec.stellarview.client.render.space_objects.TexturedObjectRenderer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.neoforge.render.StellarVisibility;

@RequiresMinecraft(MinecraftVersion.V1_21)
@RequiresMod("stellarview")
@Mixin(value = TexturedObjectRenderer.class, remap = false)
abstract class StellarQuadMixin {
    @Inject(method = "renderOnSphere", require = 0, allow = 1, cancellable = true,
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/Tesselator;begin(Lcom/mojang/blaze3d/vertex/VertexFormat$Mode;Lcom/mojang/blaze3d/vertex/VertexFormat;)Lcom/mojang/blaze3d/vertex/BufferBuilder;"))
    private static void lazyyyyy$skipHidden(CallbackInfo ci, @Local(argsOnly = true, index = 7) Matrix4f vertex,
            @Local(index = 18) Vector3f a, @Local(index = 19) Vector3f b,
            @Local(index = 20) Vector3f c, @Local(index = 21) Vector3f d) {
        if (StellarVisibility.skip(vertex, a, b, c, d)) {
            // Preserve the original blend reset. No buffer has been opened yet.
            RenderSystem.defaultBlendFunc();
            ci.cancel();
        }
    }
}
