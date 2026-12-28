import java.lang.invoke.MethodHandles;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.world.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import com.google.common.collect.Iterables;
import settingdust.lazyyyyy.forgelike.minecraft.WariumTracers;

public class Elapsed implements Opcodes {
    private static final WariumTracers CANDIDATES =
        new WariumTracers(name -> ResourceLocation.fromNamespaceAndPath("wariumce", name));

    public interface Decision { boolean tracer(Entity e); }
    // Lift PCs 72..161 verbatim except local slot and branch destinations.
    static Decision decision() throws Exception {
        var node = new ClassNode();
        try(var in = Elapsed.class.getResourceAsStream("/com/wariumce/procedures/ProjectilesTracersProcedure.class")) {
            new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        var body = node.methods.stream().filter(m -> m.name.equals("execute") && m.desc.startsWith("(Lnet/neoforged/bus/api/Event;")).findFirst().orElseThrow();
        var w = new ClassWriter(ClassWriter.COMPUTE_FRAMES);
        w.visit(V21, ACC_PUBLIC, "OriginalDecision", null,"java/lang/Object",new String[]{"Elapsed$Decision"});
        var init=w.visitMethod(ACC_PUBLIC,"<init>","()V",null,null);init.visitCode();init.visitVarInsn(ALOAD,0);init.visitMethodInsn(INVOKESPECIAL,"java/lang/Object","<init>","()V",false);init.visitInsn(RETURN);init.visitMaxs(0,0);init.visitEnd();
        var m=w.visitMethod(ACC_PUBLIC,"tracer","(Lnet/minecraft/world/entity/Entity;)Z",null,null);m.visitCode();
        var yes=new Label();var no=new Label();boolean started=false;int checks=0;
        for(var i:body.instructions){
            if(i instanceof VarInsnNode v && v.var==21 && v.getOpcode()==ALOAD)started=true;
            if(!started || i.getOpcode()<0)continue;
            if(i instanceof VarInsnNode v && v.var==21)m.visitVarInsn(ALOAD,1);
            else if(i instanceof JumpInsnNode j){checks++;if(j.getOpcode()!=(checks==4?IFEQ:IFNE))throw new AssertionError();m.visitJumpInsn(j.getOpcode(),checks==4?no:yes);if(checks==4)break;}
            else i.accept(m);
        }
        if(checks!=4)throw new AssertionError();m.visitLabel(yes);m.visitInsn(ICONST_1);m.visitInsn(IRETURN);m.visitLabel(no);m.visitInsn(ICONST_0);m.visitInsn(IRETURN);m.visitMaxs(0,0);m.visitEnd();w.visitEnd();
        return (Decision)MethodHandles.lookup().defineClass(w.toByteArray()).getConstructor().newInstance();
    }
    static final List<Entity> entities=new ArrayList<>(); static Decision decision; static volatile int sink;
    static double sample(boolean filter){int hits=0;long start=System.nanoTime();for(int frame=0;frame<200;frame++){
        Iterable<Entity> input=filter?Iterables.filter(entities,CANDIDATES):entities;
        for(Entity e:input)if(decision.tracer(e))hits++;
    } long elapsed=System.nanoTime()-start;sink=hits;if(hits!=2000)throw new AssertionError(hits);return elapsed/200_000.;}
    public static void main(String[] args)throws Exception{decision=decision();var red=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.parse("wariumce:redtracersmall"));
        var ordinary=new EntityType<>(new HashSet<>(Set.of(TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.parse("minecraft:unrelated")))));var tracer=new EntityType<>(new HashSet<>(Set.of(red)));
        for(int i=0;i<1000;i++)entities.add(new Entity(i%100==0?tracer:ordinary));
        System.out.println("utc="+java.time.Instant.now()+" java="+System.getProperty("java.runtime.version"));System.out.println("pair,legacy_us_per_scan,filtered_us_per_scan");
        for(int i=0;i<20;i++){boolean b=i%2!=0;double x=sample(b),y=sample(!b);if(i>=6)System.out.printf(Locale.ROOT,"%d,%.3f,%.3f%n",i-5,b?y:x,b?x:y);}
    }
}
