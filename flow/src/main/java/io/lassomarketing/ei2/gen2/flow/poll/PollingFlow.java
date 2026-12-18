package io.lassomarketing.ei2.gen2.flow.poll;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared skeleton for Camunda timer BPMNs (creative approval, audience status, …).
 * Platforms supply pending/complete via {@link PollingPort} and name the result key.
 */
public abstract class PollingFlow {

    private final PollingPort port;

    protected PollingFlow(PollingPort port) {
        this.port = port;
    }

    protected abstract String flowName();

    protected abstract String camundaProcess();

    /** Response map key for completed ids (e.g. {@code approved}, {@code loaded}, {@code completed}). */
    protected String resultKey() {
        return "completed";
    }

    public final Map<String, Object> poll() {
        List<String> pending = port.findPending();
        List<String> done = pending.stream().map(port::complete).toList();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("flow", flowName());
        result.put("camunda_process", camundaProcess());
        result.put("pending_before", pending.size());
        result.put(resultKey(), done);
        return result;
    }
}
