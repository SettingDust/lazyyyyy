package settingdust.lazyyyyy.forge.minecraft.mixin.geckolib.animations;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import settingdust.lazyyyyy.bootstrap.util.MinecraftVersion;
import settingdust.lazyyyyy.minecraft.LazyResourceMap;
import settingdust.lazyyyyy.minecraft.RequiresMinecraft;
import settingdust.lazyyyyy.minecraft.RequiresMod;
import software.bernie.geckolib.GeckoLib;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.util.JsonUtil;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

@RequiresMinecraft(MinecraftVersion.V1_20_1)
@RequiresMod("geckolib")
@Mixin(value = GeckoLibCache.class, remap = false)
abstract class GeckoLibCacheMixin {
    @Shadow
    private static <T> CompletableFuture<Void> loadResources(Executor executor, ResourceManager manager,
            String path, Function<ResourceLocation, T> loader, BiConsumer<ResourceLocation, T> sink) {
        throw new AssertionError();
    }

    // The reload-local staging map is private until lambda$reload$0 publishes it.
    @Redirect(method = "reload", at = @At(value = "INVOKE", target =
            "Lsoftware/bernie/geckolib/cache/GeckoLibCache;loadAnimations(Ljava/util/concurrent/Executor;Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/function/BiConsumer;)Ljava/util/concurrent/CompletableFuture;"))
    private static CompletableFuture<Void> lazyyyyy$stageAnimations(Executor executor, ResourceManager manager,
            BiConsumer<ResourceLocation, BakedAnimations> originalSink,
            @Local(ordinal = 0) Map<ResourceLocation, Supplier<BakedAnimations>> staging) {
        return GeckoLibCacheMixin.<Supplier<BakedAnimations>>loadResources(executor, manager, "animations", id -> {
            final String json;
            try {
                json = FileLoader.getFileContents(id, manager);
            } catch (Exception ex) {
                throw new GeckoLibException(id, "Error loading animation file", ex);
            }
            // Only the immutable source and id survive preparation, never the pack or its stream.
            return () -> {
                try {
                    JsonObject root = GsonHelper.fromJson(JsonUtil.GEO_GSON, json, JsonObject.class);
                    return JsonUtil.GEO_GSON.fromJson(GsonHelper.getAsJsonObject(root, "animations"), BakedAnimations.class);
                } catch (Exception ex) {
                    GeckoLib.LOGGER.error("Failed to load {}", id, new GeckoLibException(id, "Error loading animation file", ex));
                    return null;
                }
            };
        }, staging::put);
    }

    @ModifyVariable(method = "lambda$reload$0(Ljava/util/Map;Ljava/util/Map;Ljava/lang/Void;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Map<?, ?> lazyyyyy$publishAnimations(Map<ResourceLocation, Supplier<BakedAnimations>> staging) {
        return new LazyResourceMap<>(staging);
    }
}
