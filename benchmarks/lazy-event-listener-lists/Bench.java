import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.FutureTask;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.*;

public final class Bench {
    private static final ThreadMXBean MX = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    private static final IEventListener COUNT = event -> ((Probe) event).calls++;
    private static boolean check;

    private static final class Probe extends Event {
        private final ListenerList list;
        int calls;

        Probe(ListenerList list) { this.list = list; }
        @Override public ListenerList getListenerList() { return list; }
    }

    private static EventBus bus() {
        return (EventBus) BusBuilder.builder().setTrackPhases(false).build();
    }

    private static long bytes() {
        return MX.getThreadAllocatedBytes(Thread.currentThread().getId());
    }

    private static long now() { return check ? 0 : System.nanoTime(); }

    private static long heap() {
        System.gc();
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
    }

    private static void matrix(String mode, int events, int buses, int density, String order) throws Exception {
        var lists = new ListenerList[events];
        var owners = new EventBus[buses];
        var id = EventBus.class.getDeclaredField("busID");
        id.setAccessible(true);
        var slots = ListenerList.class.getDeclaredField("lists");
        slots.setAccessible(true);
        boolean eventsFirst = order.equals("events"), busesFirst = order.equals("buses");
        // Initialize the libraries outside the sample, without adding any lists or buses.
        Class.forName(ListenerList.class.getName());
        Class.forName(EventBus.class.getName());
        BusBuilder.builder();
        EventPriority.NORMAL.ordinal();
        long heap0 = heap();
        long alloc0 = bytes();
        long start = now();
        if (eventsFirst) Arrays.setAll(lists, i -> new ListenerList());
        if (busesFirst) Arrays.setAll(owners, i -> bus());
        for (int i = 0; i < Math.max(events, buses); i++) {
            if (!eventsFirst && i < events) lists[i] = new ListenerList();
            if (!busesFirst && i < buses) owners[i] = bus();
        }
        long built = now();
        long alloc1 = bytes();
        for (int i = 0; i < buses; i++) if (id.getInt(owners[i]) != i) throw new AssertionError("bus ID");
        long alloc2 = bytes();
        long register = now();
        int registered = 0;
        for (int e = 0; e < events; e++) {
            for (int b = 0; b < buses; b++) {
                if (!selected(e, b, density)) continue;
                lists[e].register(b, owners[b], EventPriority.NORMAL, COUNT);
                registered++;
            }
        }
        long end = now();
        long alloc3 = bytes();
        long retained = heap() - heap0;
        long capacity = 0, instances = 0;
        for (ListenerList list : lists) {
            var row = (Object[]) slots.get(list);
            capacity += row.length;
            for (Object cell : row) if (cell != null) instances++;
        }
        long expected = mode.equals("vanilla") ? (long) events * buses : registered;
        if (instances != expected) throw new AssertionError(instances + " instances, expected " + expected);
        if (mode.equals("capacity") && density == 0 && capacity != 0) throw new AssertionError("eager storage");
        if (check) {
            for (int e = 0; e < events; e++) for (int b = 0; b < buses; b++) {
                var row = lists[e].getListeners(b);
                if (selected(e, b, density) ? row.length != 1 || row[0] != COUNT : row.length != 0)
                    throw new AssertionError("listener mismatch");
            }
        }
        java.lang.ref.Reference.reachabilityFence(owners);
        System.out.printf("%d,%d,%d,%d,%d,%d,%d,%d%n", registered, instances, capacity, retained,
            alloc1 - alloc0, alloc3 - alloc2, built - start, end - register);
    }

    private static boolean selected(int event, int bus, int density) {
        return (event * 31 + bus * 17) % 100 < density;
    }

    private static void post(String kind) {
        boolean second = kind.startsWith("second-");
        if (second) bus();
        var owner = bus();
        var root = new ListenerList();
        var leaf = root;
        if (kind.startsWith("deep")) for (int i = 0; i < 8; i++) leaf = new ListenerList(leaf);
        boolean active = kind.endsWith("active");
        if (second) root.register(0, EventPriority.NORMAL, COUNT);
        // Force capacity past the measured bus without registering anything on it.
        if (kind.endsWith("hole")) root.register(1, bus(), EventPriority.NORMAL, COUNT);
        if (active) root.register(second ? 1 : 0, owner, EventPriority.NORMAL, COUNT);
        var event = new Probe(leaf);
        int calls = check ? 10 : 10_000_000;
        long[] times = new long[7];
        long allocated = 0;
        for (int batch = -5; batch < times.length; batch++) {
            long before = bytes();
            long start = now();
            for (int i = 0; i < calls; i++) owner.post(event);
            long elapsed = now() - start;
            if (batch >= 0) {
                times[batch] = elapsed;
                allocated += bytes() - before;
            }
        }
        if (event.calls != (active ? 12 * calls : 0)) throw new AssertionError(event.calls);
        Arrays.sort(times);
        System.out.printf("%.4f,%.5f%n", times[3] / (double) calls, allocated / (7.0 * calls));
    }

    private static void parallel() throws Exception {
        int count = 4, events = check ? 8 : 512, buses = check ? 8 : 128;
        var owners = new EventBus[buses];
        Arrays.setAll(owners, i -> bus());
        var rows = new ListenerList[events];
        Arrays.setAll(rows, i -> new ListenerList());
        var barrier = new CyclicBarrier(count + 1);
        var tasks = new FutureTask<?>[count];
        for (int thread = 0; thread < count; thread++) {
            int first = thread;
            tasks[thread] = new FutureTask<>(() -> {
                barrier.await();
                for (var row : rows) for (int b = first; b < buses; b += count)
                    row.register(b, owners[b], EventPriority.NORMAL, COUNT);
                return null;
            });
            new Thread(tasks[thread]).start();
        }
        long start = now();
        barrier.await();
        for (var task : tasks) task.get();
        long elapsed = now() - start;
        for (var row : rows) for (int b = 0; b < buses; b++) {
            if (row.getListeners(b).length != 1) throw new AssertionError("lost registration");
        }
        System.out.println(elapsed);
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        check = Boolean.parseBoolean(args[0]);
        if (!MX.isThreadAllocatedMemoryEnabled()) MX.setThreadAllocatedMemoryEnabled(true);
        switch (args[2]) {
            case "matrix" -> matrix(args[1], Integer.parseInt(args[3]), Integer.parseInt(args[4]),
                Integer.parseInt(args[5]), args[6]);
            case "post" -> post(args[3]);
            case "parallel" -> parallel();
            default -> throw new IllegalArgumentException(args[2]);
        }
    }
}
