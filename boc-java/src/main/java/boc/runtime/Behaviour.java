package boc.runtime;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public class Behaviour {

    private final Runnable thunk;
    private final AtomicInteger count;

    final Request[] requests;

    Behaviour(Runnable thunk, CownBase[] cowns) {
        this.thunk = thunk;
        this.requests = new Request[cowns.length];
        for (int i = 0; i < cowns.length; i++) {
            this.requests[i] = new Request(cowns[i]);
        }
        this.count = new AtomicInteger(cowns.length + 1);
    }

    void resolveOne() {
        if (count.decrementAndGet() != 0) {
            return;
        }

        BocRuntime.executor().execute(() -> {
            try {
                thunk.run();
            } finally {

                for (Request r : requests) {
                    r.release();
                }
            }
        });
    }

    static void schedule(Runnable thunk, CownBase... cowns) {
        if (cowns.length == 0) {
            BocRuntime.executor().execute(thunk);
            return;
        }

        CownBase[] sorted = cowns.clone();
        Arrays.sort(sorted);

        sorted = deduplicate(sorted);

        Behaviour behaviour = new Behaviour(thunk, sorted);

        for (Request r : behaviour.requests) {
            r.startAppend(behaviour);
        }

        for (Request r : behaviour.requests) {
            r.finishAppend();
        }
        behaviour.resolveOne();
    }

    private static CownBase[] deduplicate(CownBase[] sorted) {
        if (sorted.length <= 1) return sorted;
        int write = 1;
        for (int read = 1; read < sorted.length; read++) {
            if (sorted[read] != sorted[write - 1]) {
                sorted[write++] = sorted[read];
            }
        }
        if (write == sorted.length) return sorted;
        return Arrays.copyOf(sorted, write);
    }
}
