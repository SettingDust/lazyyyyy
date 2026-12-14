package settingdust.lazyyyyy.forge.lazy_event_listener_lists;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.objectweb.asm.tree.*;
import settingdust.lazyyyyy.config.LazyyyyyEarlyConfig;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Map;

public final class ListenerListPatch {
    private static final String LIST = "net/minecraftforge/eventbus/ListenerList";
    private static final String INSTANCE = LIST + "$ListenerListInst";

    public static void apply(ClassNode target) throws IOException {
        var config = LazyyyyyEarlyConfig.instance();
        config.load();
        if (!config.isFeatureEnabled(LazyyyyyEarlyConfig.LAZY_EVENT_LISTENER_LISTS)) return;
        for (var field : target.fields) {
            if (field.name.equals("lazyyyyy$slots")) return;
        }
        install(target);
    }

    static void install(ClassNode target) throws IOException {
        // Validate both native register paths before changing any fields or methods.
        var reads = new ArrayList<FieldInsnNode>(2);
        for (var method : target.methods) {
            if (!method.name.equals("register")) continue;
            int before = reads.size();
            for (var insn : method.instructions) {
                if (!(insn instanceof FieldInsnNode field) || field.getOpcode() != Opcodes.GETFIELD
                        || !field.owner.equals(LIST) || !field.name.equals("lists")) continue;
                if (!(field.getNext() instanceof VarInsnNode load) || load.getOpcode() != Opcodes.ILOAD
                        || load.var != 1 || !(load.getNext() instanceof InsnNode op)
                        || op.getOpcode() != Opcodes.AALOAD) return;
                reads.add(field);
            }
            if (reads.size() != before + 1) return;
        }
        if (reads.size() != 2) return;

        var source = template();
        for (var field : target.fields) {
            if (field.name.equals("lists") || field.name.equals("maxSize")) field.access |= Opcodes.ACC_VOLATILE;
        }
        for (var field : source.fields) {
            if (field.name.startsWith("lazyyyyy$")) target.fields.add(field);
        }
        // Replace only lists[id], retaining phase tracking and the native register calls.
        int next = 0;
        for (var method : target.methods) {
            if (!method.name.equals("register")) continue;
            var field = reads.get(next++);
            method.instructions.set(field.getNext().getNext(), new MethodInsnNode(
                    Opcodes.INVOKESPECIAL, LIST, "lazyyyyy$instance", "(I)L" + INSTANCE + ";", false));
            method.instructions.remove(field);
        }
        for (var method : source.methods) {
            if (method.name.equals("<init>")) continue;
            if (method.name.equals("<clinit>")) {
                var init = target.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElseThrow();
                method.instructions.remove(method.instructions.getLast());
                init.instructions.insert(method.instructions);
                continue;
            }
            target.methods.removeIf(m -> m.name.equals(method.name) && m.desc.equals(method.desc));
            target.methods.add(method);
        }
    }

    // Inline the compiled methods into Forge’s nest. No runtime references across module layers.
    private static ClassNode template() throws IOException {
        String name = Type.getInternalName(ListenerListPatch.class) + "$Template";
        var remapper = new SimpleRemapper(Map.of(name, LIST, name + "$Slot", INSTANCE,
                name + "$Listener", "net/minecraftforge/eventbus/api/IEventListener"));
        var node = new ClassNode();
        try (var in = ListenerListPatch.class.getResourceAsStream("ListenerListPatch$Template.class")) {
            new ClassReader(in).accept(new ClassRemapper(node, remapper), ClassReader.SKIP_DEBUG);
        }
        return node;
    }

    private static final class Template {
        private interface Listener {}
        private static final class Slot {
            static Listener[] NO_LISTENERS;
            Slot() {}
            Slot(Slot parent) {}
            native Listener[] getListeners();
            native void unregister(Listener listener);
            native void dispose();
        }

        private static List<Template> allLists;
        private static volatile int maxSize;
        private Template parent;
        private volatile Slot[] lists;
        private static final VarHandle lazyyyyy$slots = MethodHandles.arrayElementVarHandle(Slot[].class);
        private volatile BitSet lazyyyyy$detached;
        private Template lazyyyyy$root;
        private Object lazyyyyy$lock;
        // Root-owned absence filter. IDs 64 apart share a bit: collisions only cost a walk.
        private volatile long lazyyyyy$occupied;

        private static synchronized void extendMasterList(Template list) {
            list.lazyyyyy$root = list.parent == null ? list : list.parent.lazyyyyy$root;
            list.lazyyyyy$lock = list.parent == null ? new Object() : list.parent.lazyyyyy$lock;
            allLists.add(list);
        }

        static synchronized void resize(int max) {
            if (max > maxSize) maxSize = max;
        }

        private void resizeLists(int max) {
            // Construction leaves the array empty until the first allocation.
        }

        private void lazyyyyy$grow(int min) {
            int length = lists.length;
            if (min > length) {
                int next = Math.min(maxSize, Math.max(min, length + (length >>> 1)));
                lists = Arrays.copyOf(lists, next);
            }
        }

        private Slot lazyyyyy$peek(int id) {
            var slots = lists;
            // Capacity never exceeds maxSize; VarHandle also checks negative indices.
            if (id < slots.length) return (Slot) lazyyyyy$slots.getAcquire(slots, id);
            if (id >= maxSize) throw new ArrayIndexOutOfBoundsException(id);
            return null;
        }

        private boolean lazyyyyy$inherits(int id) {
            var detached = lazyyyyy$detached;
            return parent != null && (detached == null || !detached.get(id));
        }

        private Slot lazyyyyy$instance(int id) {
            Slot slot = lazyyyyy$peek(id);
            return slot != null ? slot : lazyyyyy$allocate(id);
        }

        private Slot lazyyyyy$allocate(int id) {
            // Forge initializes children on first link. Serialize siblings, not unrelated trees.
            synchronized (lazyyyyy$lock) {
                Slot slot = lazyyyyy$peek(id);
                if (slot != null) return slot;
                lazyyyyy$grow(id + 1);
                boolean linked = lazyyyyy$inherits(id);
                slot = linked ? new Slot(parent.getInstance(id)) : new Slot();
                // Linked children already have a marked ancestor. Detached branches do not.
                // Slot identities survive clearBusID, so bits never need clearing.
                if (!linked) lazyyyyy$root.lazyyyyy$occupied |= 1L << id;
                lazyyyyy$slots.setRelease(lists, id, slot);
                return slot;
            }
        }

        protected Slot getInstance(int id) {
            return lazyyyyy$instance(id);
        }

        public Listener[] getListeners(int id) {
            Slot slot = lazyyyyy$peek(id);
            if (slot != null) return slot.getListeners();
            if (parent == null || (lazyyyyy$root.lazyyyyy$occupied & (1L << id)) == 0)
                return Slot.NO_LISTENERS;
            return lazyyyyy$inherited(id);
        }

        private Listener[] lazyyyyy$inherited(int id) {
            Template list = this;
            while (list.lazyyyyy$inherits(id)) {
                list = list.parent;
                Slot ancestor = list.lazyyyyy$peek(id);
                if (ancestor != null) {
                    // Preserve the child’s phase mask rather than returning the parent array.
                    if (ancestor.getListeners().length == 0) return Slot.NO_LISTENERS;
                    return lazyyyyy$allocate(id).getListeners();
                }
            }
            return Slot.NO_LISTENERS;
        }

        public void unregister(int id, Listener listener) {
            Slot slot = lazyyyyy$peek(id);
            if (slot != null) slot.unregister(listener);
        }

        public static synchronized void clearBusID(int id) {
            for (Template list : allLists) {
                synchronized (list.lazyyyyy$lock) {
                    Slot slot = list.lazyyyyy$peek(id);
                    if (slot != null) slot.dispose();
                    else if (list.parent != null) {
                        // A disposed child loses its parent even if this ID is used again.
                        var old = list.lazyyyyy$detached;
                        var detached = old == null ? new BitSet() : (BitSet) old.clone();
                        detached.set(id);
                        list.lazyyyyy$detached = detached;
                    }
                }
            }
        }
    }
}
