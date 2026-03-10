package boc.runtime;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BocRuntime {

    private static volatile ExecutorService executorService;

    private BocRuntime() {} 

    static ExecutorService executor() {
        ExecutorService e = executorService;
        if (e != null) return e;
        return ForkJoinPool.commonPool();
    }

    public static void setExecutor(ExecutorService executor) {
        executorService = executor;
    }

    public static void when(Runnable body) {
        Behaviour.schedule(body);
    }

    public static <T1> void when(Cown<T1> c1, Consumer<T1> body) {
        Behaviour.schedule(
            () -> body.accept(c1.value),
            c1
        );
    }

    public static <T1, T2> void when(Cown<T1> c1, Cown<T2> c2,
                                      BiConsumer<T1, T2> body) {
        Behaviour.schedule(
            () -> body.accept(c1.value, c2.value),
            c1, c2
        );
    }

    public static <T1, T2, T3> void when(Cown<T1> c1, Cown<T2> c2, Cown<T3> c3,
                                          TriConsumer<T1, T2, T3> body) {
        Behaviour.schedule(
            () -> body.accept(c1.value, c2.value, c3.value),
            c1, c2, c3
        );
    }

    public static <T1, T2, T3, T4> void when(Cown<T1> c1, Cown<T2> c2,
                                               Cown<T3> c3, Cown<T4> c4,
                                               QuadConsumer<T1, T2, T3, T4> body) {
        Behaviour.schedule(
            () -> body.accept(c1.value, c2.value, c3.value, c4.value),
            c1, c2, c3, c4
        );
    }

    public static <T1, T2, T3, T4, T5> void when(Cown<T1> c1, Cown<T2> c2,
                                                    Cown<T3> c3, Cown<T4> c4,
                                                    Cown<T5> c5,
                                                    PentaConsumer<T1, T2, T3, T4, T5> body) {
        Behaviour.schedule(
            () -> body.accept(c1.value, c2.value, c3.value, c4.value, c5.value),
            c1, c2, c3, c4, c5
        );
    }


    public static void whenRaw(Runnable body, CownBase... cowns) {
        Behaviour.schedule(body, cowns);
    }

    public static void await(CownBase... cowns) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Behaviour.schedule(latch::countDown, cowns);
        latch.await();
    }

    public static boolean await(long timeoutMs, CownBase... cowns)
            throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Behaviour.schedule(latch::countDown, cowns);
        return latch.await(timeoutMs, TimeUnit.MILLISECONDS);
    }

    public static void shutdown() {
        ExecutorService e = executorService;
        if (e != null) {
            e.shutdown();
        }
    }

    @FunctionalInterface
    public interface TriConsumer<T1, T2, T3> {
        void accept(T1 t1, T2 t2, T3 t3);
    }

    @FunctionalInterface
    public interface QuadConsumer<T1, T2, T3, T4> {
        void accept(T1 t1, T2 t2, T3 t3, T4 t4);
    }

    @FunctionalInterface
    public interface PentaConsumer<T1, T2, T3, T4, T5> {
        void accept(T1 t1, T2 t2, T3 t3, T4 t4, T5 t5);
    }
}
