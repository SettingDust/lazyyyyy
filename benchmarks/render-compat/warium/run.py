"""Offline Warium JVM benchmark. Python only prepares files and launches the JVM."""
if not __debug__:
    raise SystemExit("Verification requires Python assertions. Disable -O and PYTHONOPTIMIZE.")

from pathlib import Path
import hashlib, subprocess as sp, tempfile, os, sys
here = Path(__file__).resolve().parent
pack = Path('E:/Minecraft/在末日旅行/build')
jar = Path(sys.argv[1]) if len(sys.argv)>1 else pack/'kr1228/mods/wariumce-1.0.4.jar'
assert hashlib.sha256(jar.read_bytes()).hexdigest() == 'aa0dd2fa8b5c8c2b4fff40b4fe2189d94bc9d07240f43a5e6af95d109b39e27e'
render = pack/'kr-bench/render-test'
assert (render/'Runner.java').exists()
cpfile = Path('E:/Projects/Minecraft/KeepRollingCore/build/kr-bench-cp.txt')
paths = [p for p in cpfile.read_text('utf-8-sig').strip().split(';') if Path(p).is_file()]
shared = next((here.parents[2]/'src/forgelike').rglob('WariumTracers.java'))
prod = next((here.parents[2]/'src/neoforge').rglob('TracerCandidates.java'))
with tempfile.TemporaryDirectory(dir=here) as tmp:
    out = Path(tmp)
    import zipfile
    with zipfile.ZipFile(jar) as z: z.extract('com/wariumce/procedures/ProjectilesTracersProcedure.class',out)
    sources=[]
    def stub(package, name, body):
        path=out/'src'/Path(*package.split('.'))/(name+'.java'); path.parent.mkdir(parents=True,exist_ok=True); path.write_text('package '+package+';\n'+body); sources.append(path)
    stub('net.minecraft.world.entity','Entity','public record Entity(EntityType<?> getType) {}')
    stub('net.minecraft.world.entity','EntityType','public record EntityType<T>(java.util.Set<net.minecraft.tags.TagKey<?>> tags) { public boolean is(net.minecraft.tags.TagKey<?> key){return tags.contains(key);} }')
    # Only ENTITY_TYPE is referenced. Avoid bootstrapping the rest of the registries.
    stub('net.minecraft.core.registries','Registries','''import net.minecraft.resources.*; import net.minecraft.core.Registry; import net.minecraft.world.entity.EntityType;
public class Registries {public static final ResourceLocation ROOT_REGISTRY_NAME=ResourceLocation.parse("minecraft:root");public static final ResourceKey<Registry<EntityType<?>>> ENTITY_TYPE=ResourceKey.createRegistryKey(ResourceLocation.parse("minecraft:entity_type"));}''')
    cp=os.pathsep.join(map(str,[out,render,jar,*paths])); argfile=out/'args'
    def launch(tool,args):
        argfile.write_text('\n'.join('"'+str(a).replace('\\','/')+'"' for a in args), encoding='utf-8'); sp.run([tool,'@'+str(argfile)],cwd=out,check=True)
    launch('javac',['-proc:none','-cp',cp,'-d',out,*sources,shared,prod,here/'Elapsed.java']); launch('java',['-Xms512m','-Xmx512m','-cp',cp,'Elapsed'])
