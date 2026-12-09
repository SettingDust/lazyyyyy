package settingdust.lazyyyyy.mixin.minecraft.v21.pack_resources_cache;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(PathPackResources.class)
public abstract class PathPackResourcesMixin {
    @WrapOperation(
            method = "listResources",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/FileUtil;decomposePath(Ljava/lang/String;)Lcom/mojang/serialization/DataResult;"))
    private DataResult<List<String>> lazyyyyy$listPrefix(String prefix, Operation<DataResult<List<String>>> original) {
        return prefix.isEmpty() ? DataResult.success(List.of()) : original.call(prefix);
    }

    @Unique
    private PackView lazyyyyy$view;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void lazyyyyy$open(PackLocationInfo info, Path root, CallbackInfo ci) {
        lazyyyyy$view = PackCacheKt.openDirectoryPackView(root, "", CacheSharing.ByRoot);
    }

    @WrapMethod(method = "getResource(Lnet/minecraft/server/packs/PackType;Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private IoSupplier<InputStream> lazyyyyy$get(
            PackType type,
            ResourceLocation id,
            Operation<IoSupplier<InputStream>> original) {
        try {
            String path = type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath();
            return lazyyyyy$view.isFile(path) ? () -> lazyyyyy$view.read(path) : null;
        } catch (IOException | IllegalArgumentException failure) {
            return original.call(type, id);
        }
    }

    @WrapMethod(method = "getNamespaces")
    private Set<String> lazyyyyy$names(PackType type, Operation<Set<String>> original) {
        try {
            var names = new HashSet<>(lazyyyyy$view.childDirectories(type.getDirectory()));
            names.removeIf(name -> !ResourceLocation.isValidNamespace(name));
            return names;
        } catch (IOException failure) {
            return original.call(type);
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void lazyyyyy$close(CallbackInfo ci) {
        lazyyyyy$view.close();
    }
}
