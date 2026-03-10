package boc.runtime;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public abstract class CownBase implements Comparable<CownBase> {

    private static final AtomicLong ID_GEN = new AtomicLong(0);

    final long id = ID_GEN.incrementAndGet();

    final AtomicReference<Request> last = new AtomicReference<>(null);

    @Override
    public int compareTo(CownBase other) {
        return Long.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "#" + id;
    }
}
