package settingdust.lazyyyyy.forge.minecraft.mixin.redundant_list_resources;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.resource.DelegatingPackResources;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Mixin(DelegatingPackResources.class)
public class DelegatingPackResourcesMixin {
    @Shadow(remap = false)
    @Final
    private Map<String, List<PackResources>> namespacesAssets;

    @Shadow(remap = false)
    @Final
    private Map<String, List<PackResources>> namespacesData;

    @Redirect(
            method = "listResources",
            at = @At(
                    value = "FIELD",
                    remap = false,
                    target = "Lnet/minecraftforge/resource/DelegatingPackResources;delegates:Ljava/util/List;",
                    opcode = Opcodes.GETFIELD)
    )
    private List<PackResources> lazyyyyyy$avoidRedundantListResources(
            DelegatingPackResources instance,
            PackType type,
            String resourceNamespace
    ) {
        var namespaces = type == PackType.CLIENT_RESOURCES
                ? namespacesAssets
                : namespacesData;
        var list = namespaces.get(resourceNamespace);
        return list == null ? Collections.emptyList() : list;
    }
}