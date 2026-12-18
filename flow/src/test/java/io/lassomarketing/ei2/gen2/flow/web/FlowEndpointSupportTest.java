package io.lassomarketing.ei2.gen2.flow.web;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.pdx.FlowContext;
import io.lassomarketing.ei2.gen2.status.InMemoryStatusPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class FlowEndpointSupportTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    @Test
    void runCrudRejectsNonObjectBody() {
        ArrayNode array = MAPPER.createArrayNode();
        array.add(1);
        ResponseEntity<Map<String, Object>> response = FlowEndpointSupport.runCrud(
                "beeswax", "campaign", "BeeswaxCampaignProcess",
                array, ctx -> {}, new InMemoryStatusPublisher());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void runCrudBuildsResponseAndInvokesExecutor() {
        InMemoryStatusPublisher status = new InMemoryStatusPublisher();
        AtomicReference<FlowContext> seen = new AtomicReference<>();
        ObjectNode body = (ObjectNode) MAPPER.readTree("""
                {
                  "msg_id": 7,
                  "action": "ADD",
                  "trace_id": "abc123",
                  "campaign": { "id": 1 }
                }
                """);

        ResponseEntity<Map<String, Object>> response = FlowEndpointSupport.runCrud(
                "beeswax",
                "campaign",
                "BeeswaxCampaignProcess",
                body,
                ctx -> {
                    seen.set(ctx);
                    status.processed(ctx.command(), "ext-1");
                },
                status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(seen.get());
        assertEquals("abc123", seen.get().traceId());
        assertEquals(7L, seen.get().command().msgId());
        assertEquals("beeswax", response.getBody().get("platform"));
        assertEquals("campaign", response.getBody().get("flow"));
        assertEquals("BeeswaxCampaignProcess", response.getBody().get("camunda_process"));
        assertEquals(7L, ((Number) response.getBody().get("msg_id")).longValue());
        assertEquals("PROCESSED", status.lastPublished().get("status").asText());
    }

    @Test
    void runPollAddsPlatform() {
        Map<String, Object> poll = new LinkedHashMap<>();
        poll.put("flow", "creative-approval");
        poll.put("pending_before", 0);
        ResponseEntity<Map<String, Object>> response = FlowEndpointSupport.runPoll("beeswax", poll);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("beeswax", response.getBody().get("platform"));
        assertEquals("creative-approval", response.getBody().get("flow"));
    }
}
