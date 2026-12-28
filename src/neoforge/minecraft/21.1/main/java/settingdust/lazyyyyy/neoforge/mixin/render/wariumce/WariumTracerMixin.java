package settingdust.lazyyyyy.neoforge.mixin.render.wariumce;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.wariumce.procedures.ProjectilesTracersProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import settingdust.lazyyyyy.neoforge.render.RenderOptimizations;
import settingdust.lazyyyyy.neoforge.render.TracerCandidates;

@RequiresMinecraft(MinecraftVersion.V1_21)
@RequiresMod("wariumce")
@Mixin(value = ProjectilesTracersProcedure.class, remap = false)
abstract class WariumTracerMixin {
    @ModifyExpressionValue(
        method = "execute(Lnet/neoforged/bus/api/Event;Lnet/minecraft/world/level/LevelAccessor;D)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"),
        require = 0, allow = 1)
    private static Iterable<Entity> lazyyyyy$filterTracers(Iterable<Entity> entities) {
        if (!RenderOptimizations.WARIUM) return entities;
        return Iterables.filter(entities, TracerCandidates::matches);
    }
}
