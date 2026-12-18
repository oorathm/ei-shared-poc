package io.lassomarketing.ei2.gen2.flow.poll;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PollingFlowTest {

    @Test
    void pollDrainsPendingQueue() {
        InMemoryPollingQueue queue = new InMemoryPollingQueue();
        queue.enqueue("a");
        queue.enqueue("b");

        PollingFlow flow = new PollingFlow(queue) {
            @Override
            protected String flowName() {
                return "demo-poll";
            }

            @Override
            protected String camundaProcess() {
                return "DemoPollProcess";
            }

            @Override
            protected String resultKey() {
                return "approved";
            }
        };

        Map<String, Object> first = flow.poll();
        assertEquals("demo-poll", first.get("flow"));
        assertEquals("DemoPollProcess", first.get("camunda_process"));
        assertEquals(2, first.get("pending_before"));
        assertEquals(List.of("a", "b"), first.get("approved"));

        Map<String, Object> second = flow.poll();
        assertEquals(0, second.get("pending_before"));
        assertEquals(List.of(), second.get("approved"));
    }
}
