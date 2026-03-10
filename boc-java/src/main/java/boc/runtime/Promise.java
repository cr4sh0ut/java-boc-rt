package boc.runtime;

public class Promise<T> {

    private final Cown<PromiseCell<T>> cown;

    private Promise() {
        this.cown = Cown.create(new PromiseCell<>());
    }

    public static <T> Promise<T> create() {
        return new Promise<>();
    }

    public Cown<PromiseCell<T>> waitHandle() {
        return cown;
    }

    public void fulfill(T value) {
        BocRuntime.when(cown, cell -> cell.value = value);
    }

    public static class PromiseCell<T> {
        public T value;

        @Override
        public String toString() {
            return "PromiseCell[" + value + "]";
        }
    }
}
