package io.lassomarketing.ei2.gen2.flow.poll;

import java.util.List;

/** DSP-agnostic pending → complete port for former Camunda timer BPMNs. */
public interface PollingPort {
    List<String> findPending();

    String complete(String id);

    /** Queue an id for a later poll cycle (upload status, creative approval, …). */
    default void enqueue(String id) {
        throw new UnsupportedOperationException("enqueue not supported by this polling port");
    }
}
