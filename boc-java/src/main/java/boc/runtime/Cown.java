package boc.runtime;

public class Cown<T> extends CownBase {

    T value;

    private Cown(T value) {
        this.value = value;
    }

    public static <T> Cown<T> create(T value) {
        return new Cown<>(value);
    }

    public T get() {
        return value;
    }

    @Override
    public String toString() {
        return "Cown#" + id + "[" + value + "]";
    }
}
