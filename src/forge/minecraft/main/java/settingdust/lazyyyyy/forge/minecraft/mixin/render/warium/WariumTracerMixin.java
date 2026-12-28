package settingdust.lazyyyyy.forge.minecraft.mixin.render.warium;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.mcreator.crustychunks.procedures.ProjectilesTracersProcedure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.forgelike.minecraft.WariumTracers;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;

@RequiresMinecraft(MinecraftVersion.V1_20_1)
@RequiresMod("crusty_chunks")
@Mixin(value = ProjectilesTracersProcedure.class, remap = false)
abstract class WariumTracerMixin {
    @Unique
    private static final WariumTracers lazyyyyy$candidates =
        new WariumTracers(name -> new ResourceLocation("crusty_chunks", name));

    // Forge uses SRG names in production and Mojang names in development.
    @ModifyExpressionValue(
        method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;D)V",
        at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;m_104735_()Ljava/lang/Iterable;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;")
        },
        require = 0, allow = 1)
    private static Iterable<Entity> lazyyyyy$filterTracers(Iterable<Entity> entities) {
        return Iterables.filter(entities, lazyyyyy$candidates);
    }
}
