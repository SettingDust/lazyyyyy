package settingdust.lazyyyyy.neoforge.mixin.render.kubejs;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.neoforge.render.HighlightFrames;
import settingdust.lazyyyyy.neoforge.render.RenderOptimizations;

@Pseudo
@Mixin(targets = "dev.latvian.mods.kubejs.client.highlight.HighlightRenderer", remap = false)
abstract class KubeHighlightMixin {
    @Shadow @Final public Long2IntMap highlightedBlocks;
    @Shadow @Final public Reference2IntMap<Entity> highlightedEntities;
    @Unique private final HighlightFrames lazyyyyy$frames = new HighlightFrames();

    @Inject(method = {"loadPostChains", "resizePostChains"}, at = @At("HEAD"))
    private void lazyyyyy$invalidate(CallbackInfo ci) {
        lazyyyyy$frames.invalidate();
    }

    @Unique private boolean lazyyyyy$active(Minecraft mc) {
        return mc.screen != null || !highlightedBlocks.isEmpty() || !highlightedEntities.isEmpty();
    }

    @Inject(method = "clearBuffers", at = @At("HEAD"), cancellable = true)
    private void lazyyyyy$begin(Minecraft mc, CallbackInfo ci) {
        if (!RenderOptimizations.KUBEJS) return;
        // worldRender still restores the main framebuffer after this callback.
        if (lazyyyyy$frames.skipClear(lazyyyyy$active(mc))) ci.cancel();
    }

    @Inject(method = {"renderAfterEntities", "screen"}, at = @At("HEAD"))
    private void lazyyyyy$beforeDraw(CallbackInfo ci) {
        // The selection or screen may have changed after AFTER_SKY.
        if (RenderOptimizations.KUBEJS && lazyyyyy$active(Minecraft.getInstance())) lazyyyyy$frames.invalidate();
    }

    @Inject(method = "updateDepth", at = @At("HEAD"), cancellable = true)
    private void lazyyyyy$depth(Minecraft mc, CallbackInfo ci) {
        if (lazyyyyy$frames.skipDepth() && !lazyyyyy$active(mc)) ci.cancel();
    }
}
