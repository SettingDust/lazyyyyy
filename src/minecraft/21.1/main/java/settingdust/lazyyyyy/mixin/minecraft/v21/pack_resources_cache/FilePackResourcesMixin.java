package settingdust.lazyyyyy.mixin.minecraft.v21.pack_resources_cache;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static settingdust.lazyyyyy.minecraft.pack_resources_cache.ZipPackViewKt.openZipPackView;

@Mixin(FilePackResources.class)
public abstract class FilePackResourcesMixin {
    @Unique
    private PackView lazyyyyy$view;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void lazyyyyy$initView(PackLocationInfo location, FilePackResources.SharedZipFileAccess zip,
                                   String prefix, CallbackInfo ci) {
        try {
            lazyyyyy$view = openZipPackView(zip, zip.file.toPath(), prefix);
        } catch (IllegalArgumentException ignored) {
            // Let the original pack handle nonstandard prefixes.
        }
    }

    @Inject(method = "close", remap = false, at = @At("HEAD"))
    private void lazyyyyy$closeView(CallbackInfo ci) {
        if (lazyyyyy$view != null) lazyyyyy$view.close();
    }

    @WrapMethod(method = "getNamespaces")
    private Set<String> lazyyyyy$namespaces(PackType type, Operation<Set<String>> original) {
        if (lazyyyyy$view == null) return original.call(type);
        try {
            var names = new HashSet<>(lazyyyyy$view.children(type.getDirectory()));
            names.removeIf(name -> !ResourceLocation.isValidNamespace(name));
            return names;
        } catch (IOException ignored) {
            return original.call(type);
        }
    }

    @WrapMethod(method = "getResource(Ljava/lang/String;)Lnet/minecraft/server/packs/resources/IoSupplier;")
    private IoSupplier<InputStream> lazyyyyy$resource(String path, Operation<IoSupplier<InputStream>> original) {
        PackView view = lazyyyyy$view;
        if (view == null) return original.call(path);
        try {
            return view.contains(path) ? () -> view.read(path) : null;
        } catch (IOException | IllegalArgumentException ignored) {
            return original.call(path);
        }
    }

    @WrapMethod(method = "listResources")
    private void lazyyyyy$list(PackType type, String namespace, String prefix,
                               PackResources.ResourceOutput output, Operation<Void> original) {
        PackView view = lazyyyyy$view;
        if (view == null) {
            original.call(type, namespace, prefix, output);
            return;
        }
        String root = type.getDirectory() + "/" + namespace;
        List<String> files;
        try {
            files = view.files(prefix.isEmpty() ? root : root + "/" + prefix);
        } catch (IOException | IllegalArgumentException ignored) {
            original.call(type, namespace, prefix, output);
            return;
        }
        for (String file : files) {
            String path = prefix.isEmpty() ? file : prefix + "/" + file;
            ResourceLocation id = ResourceLocation.tryBuild(namespace, path);
            if (id != null) output.accept(id, () -> view.read(root + "/" + path));
        }
    }
}
