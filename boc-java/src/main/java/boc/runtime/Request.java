package boc.runtime;

public class Request {

    final CownBase target;
    
    volatile Behaviour next = null;
    volatile boolean scheduled = false;

    Request(CownBase target) {
        this.target = target;
    }

    void startAppend(Behaviour behaviour) {
        Request prev = target.last.getAndSet(this);

        if (prev == null) {
            behaviour.resolveOne();
            return;
        }

        while (!prev.scheduled) {
            Thread.onSpinWait(); 
        }

        prev.next = behaviour;
    }

    void finishAppend() {
        scheduled = true;
    }

    void release() {
        if (next == null) {
            
            if (target.last.compareAndSet(this, null)) {
                return; 
            }

            while (next == null) {
                Thread.onSpinWait();
            }
        }
        next.resolveOne();
    }
}
