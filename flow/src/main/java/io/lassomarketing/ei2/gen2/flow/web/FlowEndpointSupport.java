package io.lassomarketing.ei2.gen2.flow.web;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.pdx.FlowContext;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import io.lassomarketing.ei2.gen2.status.StatusPublisher;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Shared HTTP response helpers for platform FlowControllers. */
public final class FlowEndpointSupport {

    private FlowEndpointSupport() {}

    public static ResponseEntity<Map<String, Object>> runCrud(
            String platform,
            String flow,
            String camundaProcess,
            JsonNode body,
            Consumer<FlowContext> executor,
            StatusPublisher statusPublisher) {
        if (!(body instanceof ObjectNode objectNode)) {
            return ResponseEntity.badRequest().build();
        }
        PdxCommand command = new PdxCommand(objectNode);
        String traceId = command.text("trace_id");
        if (traceId == null) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        executor.accept(new FlowContext(command, traceId));
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("platform", platform);
        response.put("flow", flow);
        response.put("camunda_process", camundaProcess);
        response.put("msg_id", command.msgId());
        response.put("published", statusPublisher.lastPublished());
        return ResponseEntity.ok(response);
    }

    public static ResponseEntity<Map<String, Object>> runPoll(String platform, Map<String, Object> pollResult) {
        pollResult.put("platform", platform);
        return ResponseEntity.ok(pollResult);
    }
}
