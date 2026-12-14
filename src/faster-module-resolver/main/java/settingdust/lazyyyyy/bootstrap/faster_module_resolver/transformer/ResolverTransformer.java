package settingdust.lazyyyyy.bootstrap.faster_module_resolver.transformer;

import net.lenni0451.classtransform.annotations.CInline;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CRedirect;

import java.lang.module.ResolvedModule;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

@CTransformer(name = "java.lang.module.Resolver")
public class ResolverTransformer {
    // JDK-8314986: automatic modules already read every selected and parent module.
    @CInline
    @CRedirect(
            method = "makeGraph(Ljava/lang/module/Configuration;)Ljava/util/Map;",
            slice = @CSlice(from = @CTarget(value = "INVOKE", target = "Ljava/util/ArrayList;<init>()V")),
            target = @CTarget(
                    value = "INVOKE",
                    target = "Ljava/util/Map;values()Ljava/util/Collection;",
                    optional = true))
    private Collection<Set<ResolvedModule>> lazyyyyy$readsToPropagate(Map<ResolvedModule, Set<ResolvedModule>> graph) {
        var reads = new ArrayList<Set<ResolvedModule>>();
        for (var entry : graph.entrySet()) {
            if (!entry.getKey().reference().descriptor().isAutomatic()) reads.add(entry.getValue());
        }
        return reads;
    }
}
