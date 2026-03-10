package boc.runtime;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * A reusable multi-waiter signal built on Promise.
 *
 * Thread-safe: the internal promise field is accessed via VarHandle
 * to prevent data races between concurrent await()/signal() calls.
 */
public class Signal {

    private static final VarHandle INTERNAL;

    static {
        try {
            INTERNAL = MethodHandles.lookup()
                .findVarHandle(Signal.class, "internal", Promise.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @SuppressWarnings("unused") // accessed via VarHandle
    private volatile Promise<Void> internal;

    private Signal() {
        this.internal = Promise.create();
    }

    public static Signal create() {
        return new Signal();
    }

    /**
     * Returns a cown to wait on. Behaviours scheduled on this cown
     * will run after the next signal() call.
     */
    @SuppressWarnings("unchecked")
    public CownBase await() {
        return ((Promise<Void>) INTERNAL.getAcquire(this)).waitHandle();
    }

    /**
     * Fires the signal, releasing all waiting behaviours.
     * Atomically replaces the internal promise so subsequent
     * await() calls wait for the next signal.
     */
    @SuppressWarnings("unchecked")
    public void signal() {
        Promise<Void> old = (Promise<Void>) INTERNAL.getAndSet(this, Promise.<Void>create());
        old.fulfill(null);
    }
}
