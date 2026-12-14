package settingdust.lazyyyyy.bootstrap.forge.lazy_event_listener_lists;

import net.lenni0451.classtransform.annotations.CShadow;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;
import net.lenni0451.classtransform.annotations.injection.COverride;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventListener;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

@CTransformer(name = "net.minecraftforge.eventbus.ListenerList")
public final class ListenerListTransformer {
    // Compile-time shape only; ListenerListGate maps it to ListenerListInst before injection.
    private static final class Slot {
        static IEventListener[] NO_LISTENERS;
        Slot() {}
        Slot(Slot parent) {}
        native IEventListener[] getListeners();
        native void unregister(IEventListener listener);
        native void dispose();
    }

    @CShadow
    private static List<ListenerListTransformer> allLists;
    @CShadow
    private static volatile int maxSize;
    @CShadow("parent")
    private ListenerListTransformer parent;
    @CShadow
    private volatile Slot[] lists;
    private static final VarHandle lazyyyyy$slots = MethodHandles.arrayElementVarHandle(Slot[].class);
    private volatile BitSet lazyyyyy$detached;
    private ListenerListTransformer lazyyyyy$root;
    private Object lazyyyyy$lock;
    // Root-owned absence filter. IDs 64 apart share a bit: collisions only cost a walk.
    private volatile long lazyyyyy$occupied;

    @COverride("extendMasterList")
    private static synchronized void extendMasterList(Object value) {
        var list = (ListenerListTransformer) value;
        list.lazyyyyy$root = list.parent == null ? list : list.parent.lazyyyyy$root;
        list.lazyyyyy$lock = list.parent == null ? new Object() : list.parent.lazyyyyy$lock;
        allLists.add(list);
    }

    @COverride
    static synchronized void resize(int max) {
        if (max > maxSize) maxSize = max;
    }

    @COverride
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

    @COverride
    protected Slot getInstance(int id) {
        return lazyyyyy$instance(id);
    }

    @COverride
    public IEventListener[] getListeners(int id) {
        Slot slot = lazyyyyy$peek(id);
        if (slot != null) return slot.getListeners();
        if (parent == null || (lazyyyyy$root.lazyyyyy$occupied & (1L << id)) == 0)
            return Slot.NO_LISTENERS;
        return lazyyyyy$inherited(id);
    }

    private IEventListener[] lazyyyyy$inherited(int id) {
        ListenerListTransformer list = this;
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

    // Slots are never replaced or removed. Both original overloads can safely re-read lists[id].
    @CInject(method = "register(ILnet/minecraftforge/eventbus/api/EventPriority;" +
            "Lnet/minecraftforge/eventbus/api/IEventListener;)V", target = @CTarget("HEAD"))
    private void lazyyyyy$beforeRegister(int id, EventPriority priority, IEventListener listener) {
        lazyyyyy$instance(id);
    }

    @CInject(method = "register(ILnet/minecraftforge/eventbus/EventBus;Lnet/minecraftforge/eventbus/api/EventPriority;" +
            "Lnet/minecraftforge/eventbus/api/IEventListener;)V", target = @CTarget("HEAD"))
    private void lazyyyyy$beforeRegister(int id, EventBus bus, EventPriority priority, IEventListener listener) {
        lazyyyyy$instance(id);
    }

    @COverride
    public void unregister(int id, IEventListener listener) {
        Slot slot = lazyyyyy$peek(id);
        if (slot != null) slot.unregister(listener);
    }

    @COverride
    public static synchronized void clearBusID(int id) {
        for (ListenerListTransformer list : allLists) {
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
