import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventListener;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static net.minecraftforge.eventbus.api.EventPriority.*;

public final class ListenerListTest {
    private static final IEventListener FIRST = e -> {};
    private static final IEventListener SECOND = e -> {};
    private static final IEventListener THIRD = e -> {};

    private static Object[] slots(ListenerList list) throws Exception {
        Field field = ListenerList.class.getDeclaredField("lists");
        field.setAccessible(true);
        return (Object[]) field.get(list);
    }

    private static void expect(ListenerList list, int id, IEventListener... expected) {
        var actual = list.getListeners(id);
        assert Arrays.equals(expected, actual) : id + ": " + Arrays.toString(actual) + " != " + Arrays.toString(expected);
    }

    private static void invalid(Runnable call) {
        try {
            call.run();
            throw new AssertionError("invalid bus ID accepted");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Same exception as the original direct array access.
        }
    }

    private static final class Probe extends ListenerList {
        Object instance(int id) { return getInstance(id); }
    }

    private static void storage(String mode, EventBus bus) throws Exception {
        boolean enabled = mode.equals("capacity");
        for (String name : List.of("lists", "maxSize")) {
            var field = ListenerList.class.getDeclaredField(name);
            assert Modifier.isVolatile(field.getModifiers()) == enabled : name;
        }
        assert Arrays.stream(ListenerList.class.getDeclaredFields())
                .anyMatch(field -> field.getName().startsWith("lazyyyyy$")) == enabled;
        if (!enabled) {
            assert Arrays.stream(ListenerList.class.getDeclaredMethods())
                    .noneMatch(method -> method.getName().contains("lazyyyyy$"));
        }
        var early = new Probe();
        early.register(0, NORMAL, FIRST);
        int initial = slots(early).length;
        for (int i = 1; i < 17; i++) BusBuilder.builder().build();
        var late = new Probe();
        expect(early, 0, NORMAL, FIRST);
        expect(early, 16);
        expect(late, 16);
        late.unregister(16, FIRST);
        ListenerList.unregisterAll(16, FIRST);
        ListenerList.clearBusID(15);
        if (mode.equals("vanilla")) {
            assert Arrays.stream(slots(late)).filter(x -> x != null).count() == 17;
        } else {
            assert Arrays.stream(slots(early)).filter(x -> x != null).count() == 1;
            assert Arrays.stream(slots(late)).allMatch(x -> x == null);
        }
        if (mode.equals("capacity")) {
            assert slots(early).length == initial && initial < 17;
            assert slots(late).length == 0;
        } else {
            assert slots(early).length == 17 && slots(late).length == 17;
        }
        var instance = late.instance(7);
        assert instance != null;
        late.register(16, NORMAL, FIRST);
        assert late.instance(7) == instance;
        expect(late, 16, NORMAL, FIRST);

        var other = new Probe();
        other.register(16, LOW, SECOND);
        var child = new ListenerList(late);
        expect(child, 6);
        late.register(6, HIGH, FIRST);
        expect(child, 6, HIGH, FIRST);
        expect(other, 6);
        other.unregister(6, FIRST);
        expect(late, 5);
        expect(late, 6, HIGH, FIRST);
        late.unregister(6, FIRST);
        expect(child, 6);
        expect(other, 16, LOW, SECOND);
        for (int bad : new int[]{-1, 17, Integer.MAX_VALUE}) {
            invalid(() -> late.getListeners(bad));
            invalid(() -> late.instance(bad));
            invalid(() -> late.register(bad, LOW, FIRST));
            invalid(() -> late.register(bad, bus, LOW, FIRST));
            invalid(() -> late.unregister(bad, FIRST));
            invalid(() -> ListenerList.unregisterAll(bad, FIRST));
            invalid(() -> ListenerList.clearBusID(bad));
        }
    }

    private static void inheritance() {
        var root = new ListenerList();
        var middle = new ListenerList(root);
        var leaf = new ListenerList(middle);
        expect(leaf, 1);
        root.register(1, NORMAL, FIRST);
        expect(leaf, 1, NORMAL, FIRST);
        middle.register(1, NORMAL, SECOND);
        leaf.register(1, NORMAL, THIRD);
        root.register(1, HIGH, SECOND);
        leaf.register(2, LOW, FIRST);
        expect(leaf, 1, HIGH, SECOND, NORMAL, THIRD, SECOND, FIRST);
        expect(root, 1, HIGH, SECOND, NORMAL, FIRST);
        expect(leaf, 2, LOW, FIRST);
        ListenerList.unregisterAll(1, SECOND);
        expect(leaf, 1, NORMAL, THIRD, FIRST);
        root.unregister(1, FIRST);
        expect(leaf, 1, NORMAL, THIRD);
        leaf.register(1, NORMAL, THIRD);
        expect(leaf, 1, NORMAL, THIRD, THIRD);
        leaf.unregister(1, THIRD);
        expect(leaf, 1, NORMAL, THIRD);
        ListenerList.clearBusID(1);
        expect(leaf, 1);
        expect(leaf, 2, LOW, FIRST);

        var oldChild = new ListenerList(root);
        ListenerList.clearBusID(3);
        root.register(3, HIGH, FIRST);
        expect(oldChild, 3);
        oldChild.register(3, NORMAL, SECOND);
        expect(oldChild, 3, NORMAL, SECOND);
        expect(new ListenerList(root), 3, HIGH, FIRST);

        // A detached branch can have listeners even when the original root has no slot.
        var detached = new ListenerList(root);
        ListenerList.clearBusID(4);
        var fresh = new ListenerList(detached);
        expect(fresh, 4);
        detached.register(4, NORMAL, FIRST);
        expect(fresh, 4, NORMAL, FIRST);

        var sparse = new ListenerList();
        var deep = sparse;
        for (int i = 0; i < 8; i++) deep = new ListenerList(deep);
        sparse.register(16, LOW, SECOND);
        expect(deep, 0);
        sparse.register(0, HIGH, FIRST);
        expect(deep, 0, HIGH, FIRST);
        expect(deep, 16, LOW, SECOND);
        sparse.unregister(0, FIRST);
        expect(deep, 0);
    }

    private static void phases() {
        int id = 17;
        for (var mask : List.of(EnumSet.noneOf(EventPriority.class), EnumSet.of(HIGH, MONITOR),
                EnumSet.allOf(EventPriority.class))) {
            var bus = (EventBus) BusBuilder.builder().setPhasesToTrack(mask).build();
            var parent = new ListenerList();
            var child = new ListenerList(parent);
            List<IEventListener> direct = new ArrayList<>();
            List<IEventListener> inherited = new ArrayList<>();
            for (var priority : EventPriority.values()) {
                parent.register(id, bus, priority, FIRST);
                if (mask.contains(priority)) direct.add(priority);
                direct.add(FIRST);
                // A child with no direct registrations still uses ALL_PHASES on vanilla.
                inherited.add(priority);
                inherited.add(FIRST);
            }
            expect(parent, id, direct.toArray(IEventListener[]::new));
            expect(child, id, inherited.toArray(IEventListener[]::new));
            child.register(id, bus, NORMAL, SECOND);
            direct.add(direct.indexOf(NORMAL) >= 0 ? direct.indexOf(NORMAL) + 1 : 2 + (mask.contains(HIGH) ? 1 : 0), SECOND);
            expect(child, id, direct.toArray(IEventListener[]::new));
            id++;
        }
    }

    public static class Parent extends Event {}
    public static final class Child extends Parent {}

    private static void post() {
        var bus = BusBuilder.builder().setTrackPhases(true).build();
        var trace = new ArrayList<String>();
        Consumer<Parent> parent = e -> trace.add("parent:" + e.getPhase());
        bus.addListener(LOW, false, Parent.class, parent);
        bus.post(new Child());
        bus.addListener(HIGH, false, Child.class, e -> trace.add("child:" + e.getPhase()));
        bus.post(new Child());
        bus.unregister(parent);
        bus.post(new Child());
        assert trace.equals(List.of("parent:LOW", "child:HIGH", "parent:LOW", "child:HIGH")) : trace;
    }

    private static void race() throws Exception {
        int workers = 8;
        var pool = Executors.newFixedThreadPool(workers);
        try {
            for (int round = 0; round < 100; round++) {
                var probe = new Probe();
                var siblings = new ListenerList[workers];
                Arrays.setAll(siblings, i -> new ListenerList(probe));
                var start = new CyclicBarrier(workers);
                var futures = new ArrayList<Future<Object>>();
                for (int i = 0; i < workers; i++) {
                    int id = i + 1;
                    futures.add(pool.submit(() -> {
                        start.await(5, TimeUnit.SECONDS);
                        Object shared = probe.instance(0);
                        probe.register(id, NORMAL, FIRST);
                        // Reads can overlap other workers growing the same array.
                        expect(probe, id, NORMAL, FIRST);
                        expect(probe, 16);
                        siblings[id - 1].register(0, LOW, SECOND);
                        return shared;
                    }));
                }
                for (var future : futures) assert future.get(5, TimeUnit.SECONDS) == probe.instance(0);
                for (int id = 1; id <= workers; id++) expect(probe, id, NORMAL, FIRST);
                for (var sibling : siblings) expect(sibling, 0, LOW, SECOND);
                probe.register(0, HIGH, FIRST);
                for (var sibling : siblings) expect(sibling, 0, HIGH, FIRST, LOW, SECOND);
                probe.unregister(0, FIRST);
                for (var sibling : siblings) expect(sibling, 0, LOW, SECOND);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    public static void main(String[] args) throws Exception {
        if (!ListenerListTest.class.desiredAssertionStatus()) throw new IllegalStateException("requires -ea");
        var bus = (EventBus) BusBuilder.builder().build();
        storage(args[0], bus);
        inheritance();
        phases();
        post();
        race();
        for (int i = 0; i < 130; i++) BusBuilder.builder().build();
        var root = new ListenerList();
        var leaf = new ListenerList(new ListenerList(root));
        root.register(129, HIGH, FIRST);
        expect(leaf, 1);
        expect(leaf, 65);
        expect(leaf, 129, HIGH, FIRST);
        root.register(65, LOW, SECOND);
        root.register(63, HIGH, THIRD);
        expect(leaf, 63, HIGH, THIRD);
        expect(leaf, 65, LOW, SECOND);
        expect(leaf, 1);
        System.out.println(args[0] + ": PASS (storage, bounds, inheritance, phases, post, 100 x 8 concurrent access)");
    }
}
