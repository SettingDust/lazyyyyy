package settingdust.lazyyyyy.mixin.minecraft.v21.pack_resources_cache;

import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.lazyyyyy.minecraft.pack_resources_cache.PackView;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

import static settingdust.lazyyyyy.minecraft.pack_resources_cache.PackCacheKt.openZipPackView;

@Mixin(FilePackResources.class)
public abstract class FilePackResourcesMixin {
    @Unique
    private PackView lazyyyyy$view;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void lazyyyyy$initView(
            PackLocationInfo location,
            FilePackResources.SharedZipFileAccess zip,
            String prefix,
            CallbackInfo ci) {
        lazyyyyy$view = openZipPackView(zip.file.toPath(), prefix);
    }

    @Inject(method = "close", remap = false, at = @At("HEAD"))
    private void lazyyyyy$closeView(CallbackInfo ci) {
        if (lazyyyyy$view != null) lazyyyyy$view.close();
    }

    @WrapMethod(method = "getNamespaces")
    private Set<String> lazyyyyy$namespaces(PackType type, Operation<Set<String>> original) throws IOException {
        if (lazyyyyy$view == null) return original.call(type);
        return Sets.filter(lazyyyyy$view.childDirectories(type.getDirectory()), ResourceLocation::isValidNamespace);
    }

    @WrapMethod(method = "getResource(Ljava/lang/String;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private IoSupplier<InputStream> lazyyyyy$resource(String path, Operation<IoSupplier<InputStream>> original) {
        PackView view = lazyyyyy$view;
        if (view == null) return original.call(path);
        try {
            return view.isFile(path) ? () -> view.read(path) : null;
        } catch (IOException | IllegalArgumentException ignored) {
            return original.call(path);
        }
    }

    // Vanilla appends a slash to the already slash-terminated namespace for an empty prefix.
    @WrapOperation(
            method = "listResources",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;startsWith(Ljava/lang/String;)Z", remap = false),
            require = 1)
    private boolean lazyyyyy$matchesEntryPrefix(
            String entry,
            String entryPrefix,
            Operation<Boolean> original,
            PackType type,
            String namespace,
            String prefix) {
        String match = prefix.isEmpty() ? entryPrefix.substring(0, entryPrefix.length() - 1) : entryPrefix;
        return original.call(entry, match);
    }
}
