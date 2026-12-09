package settingdust.lazyyyyy.mixin.minecraft.v21.pack_resources_cache;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.BuiltInMetadata;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.minecraft.pack_resources_cache.CacheSharing;
import settingdust.lazyyyyy.minecraft.pack_resources_cache.PackCacheKt;
import settingdust.lazyyyyy.minecraft.pack_resources_cache.PackView;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mixin(VanillaPackResources.class)
public abstract class VanillaPackResourcesMixin {
    @WrapOperation(
            method = "listResources",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/FileUtil;decomposePath(Ljava/lang/String;)Lcom/mojang/serialization/DataResult;"))
    private DataResult<List<String>> lazyyyyy$listPrefix(
            String prefix,
            Operation<DataResult<List<String>>> original) {
        return prefix.isEmpty() ? DataResult.success(List.of()) : original.call(prefix);
    }

    @Unique
    private final Map<PackType, List<PackView>> lazyyyyy$views = new EnumMap<>(PackType.class);

    @Inject(method = "<init>", at = @At("RETURN"))
    private void lazyyyyy$open(
            PackLocationInfo info, BuiltInMetadata metadata, Set<String> namespaces,
            List<Path> roots, Map<PackType, List<Path>> pathsForType, CallbackInfo ci) {
        pathsForType.forEach((type, paths) -> lazyyyyy$views.put(
                type, paths.stream()
                        .map(path -> PackCacheKt.openDirectoryPackView(path, "", CacheSharing.ByRoot)).toList()));
    }

    @WrapMethod(method = "getResource(Lnet/minecraft/server/packs/PackType;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private IoSupplier<InputStream> lazyyyyy$get(
            PackType type,
            ResourceLocation id,
            Operation<IoSupplier<InputStream>> original) {
        try {
            String path = id.getNamespace() + "/" + id.getPath();
            for (PackView view : lazyyyyy$views.getOrDefault(type, List.of())) {
                if (view.isFile(path)) return () -> view.read(path);
            }
            return null;
        } catch (IOException | IllegalArgumentException failure) {
            return original.call(type, id);
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void lazyyyyy$close(CallbackInfo ci) {
        lazyyyyy$views.values().forEach(stack -> stack.forEach(PackView::close));
    }
}
