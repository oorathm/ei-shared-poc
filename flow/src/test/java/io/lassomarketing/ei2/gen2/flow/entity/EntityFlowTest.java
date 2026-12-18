package io.lassomarketing.ei2.gen2.flow.entity;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.flow.support.EntityPayload;
import io.lassomarketing.ei2.gen2.flow.support.InMemoryEntityStore;
import io.lassomarketing.ei2.gen2.ledger.InMemoryRequestLedger;
import io.lassomarketing.ei2.gen2.ledger.LedgerStatus;
import io.lassomarketing.ei2.gen2.pdx.FlowContext;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import io.lassomarketing.ei2.gen2.resilience.FlowAttemptExecutor;
import io.lassomarketing.ei2.gen2.status.InMemoryStatusPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityFlowTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private InMemoryEntityStore store;
    private InMemoryStatusPublisher status;
    private InMemoryRequestLedger ledger;
    private EntityFlow flow;

    @BeforeEach
    void setUp() {
        store = new InMemoryEntityStore("ut");
        status = new InMemoryStatusPublisher();
        ledger = new InMemoryRequestLedger();
        FlowAttemptExecutor executor = attempt -> attempt.get();
        flow = new EntityFlow(
                store,
                status,
                ledger,
                executor,
                cmd -> EntityPayload.payload(cmd, "campaign"),
                "id") {};
    }

    private FlowContext ctx(String json) {
        PdxCommand command = new PdxCommand((ObjectNode) MAPPER.readTree(json));
        return new FlowContext(command, "trace-1");
    }

    @Test
    void addCreatesExternalIdAndMarksLedgerProcessed() {
        flow.execute(ctx("""
                {
                  "msg_id": 1,
                  "action": "ADD",
                  "campaign": { "id": 10, "name": "c" }
                }
                """));
        assertEquals("PROCESSED", status.last().get("status").asText());
        assertTrue(status.last().get("external_id").asText().startsWith("ut-10-"));
        assertEquals(LedgerStatus.PROCESSED, ledger.find(1L).orElseThrow().status());
    }

    @Test
    void updateUsesExistingMapping() {
        String created = store.create(MAPPER.readTree("""
                { "id": 11, "name": "c" }
                """));
        flow.execute(ctx("""
                {
                  "msg_id": 2,
                  "action": "UPDATE",
                  "campaign": { "id": 11, "name": "c2" }
                }
                """));
        assertEquals(created, status.last().get("external_id").asText());
    }

    @Test
    void deleteRemovesMapping() {
        store.create(MAPPER.readTree("""
                { "id": 12, "name": "c" }
                """));
        flow.execute(ctx("""
                {
                  "msg_id": 3,
                  "action": "DELETE",
                  "campaign": { "id": 12 }
                }
                """));
        assertTrue(store.findExternalId(12L).isEmpty());
        assertEquals("PROCESSED", status.last().get("status").asText());
    }

    @Test
    void missingActionPublishesError() {
        flow.execute(ctx("""
                {
                  "msg_id": 4,
                  "campaign": { "id": 13, "name": "c" }
                }
                """));
        assertEquals("ERROR", status.last().get("status").asText());
        assertEquals("VALIDATION_FAILED", status.last().get("error").get("code").asText());
        assertEquals(LedgerStatus.ERROR, ledger.find(4L).orElseThrow().status());
    }

    @Test
    void duplicateMsgIdIsIdempotent() {
        flow.execute(ctx("""
                {
                  "msg_id": 5,
                  "action": "ADD",
                  "campaign": { "id": 14, "name": "c" }
                }
                """));
        String externalId = status.last().get("external_id").asText();
        assertNotNull(externalId);

        flow.execute(ctx("""
                {
                  "msg_id": 5,
                  "action": "ADD",
                  "campaign": { "id": 14, "name": "c" }
                }
                """));
        assertEquals(externalId, status.last().get("external_id").asText());
        assertTrue(store.findExternalId(14L).isPresent());
    }

    @Test
    void customActionBranchRunsWhenHandlesCustomAction() {
        FlowAttemptExecutor executor = attempt -> attempt.get();
        EntityFlow custom = new EntityFlow(
                store, status, ledger, executor,
                cmd -> EntityPayload.payload(cmd, "campaign"), "id") {
            @Override
            protected boolean handlesCustomAction(String action) {
                return "UPLOAD".equalsIgnoreCase(action);
            }

            @Override
            protected String runCustomAction(
                    PdxCommand command, JsonNode payload, long imosId, String action, String externalId) {
                return "upload-" + imosId;
            }
        };

        custom.execute(ctx("""
                {
                  "msg_id": 6,
                  "action": "UPLOAD",
                  "campaign": { "id": 15 }
                }
                """));
        assertEquals("upload-15", status.last().get("external_id").asText());
    }
}
