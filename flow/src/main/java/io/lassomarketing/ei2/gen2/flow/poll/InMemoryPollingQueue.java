package io.lassomarketing.ei2.gen2.flow.poll;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Demo polling adapter: in-memory pending queue. */
public class InMemoryPollingQueue implements PollingPort {

    private final ConcurrentLinkedQueue<String> pending = new ConcurrentLinkedQueue<>();

    @Override
    public void enqueue(String id) {
        pending.add(id);
    }

    @Override
    public List<String> findPending() {
        return new ArrayList<>(pending);
    }

    @Override
    public String complete(String id) {
        pending.remove(id);
        return id;
    }
}
