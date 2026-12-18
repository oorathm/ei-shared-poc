package io.lassomarketing.ei2.gen2.flow.support;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.http.Ei2HttpException;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityPayloadTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private static PdxCommand cmd(String json) {
        return new PdxCommand((ObjectNode) MAPPER.readTree(json));
    }

    @Test
    void payloadPicksFirstPresentKey() {
        PdxCommand c = cmd("""
                { "segment": { "id": 1 }, "audience": { "id": 2 } }
                """);
        JsonNode payload = EntityPayload.payload(c, "audience", "segment");
        assertEquals(2L, payload.get("id").longValue());
    }

    @Test
    void payloadMissingReturnsMissingNode() {
        PdxCommand c = cmd("""
                { "msg_type": "CAMPAIGN" }
                """);
        assertTrue(EntityPayload.payload(c, "campaign").isMissingNode());
    }

    @Test
    void requireImosIdFromAudienceId() {
        JsonNode payload = MAPPER.readTree("""
                { "audience_id": 99, "name": "a" }
                """);
        assertEquals(99L, EntityPayload.requireImosId(payload, "id", "audience_id"));
    }

    @Test
    void requireImosIdThrowsWhenAbsent() {
        JsonNode payload = MAPPER.readTree("""
                { "name": "no-id" }
                """);
        Ei2HttpException ex = assertThrows(
                Ei2HttpException.class,
                () -> EntityPayload.requireImosId(payload, "id"));
        assertEquals("VALIDATION_FAILED", ex.code());
    }

    @Test
    void requireActionThrowsWhenMissing() {
        PdxCommand c = cmd("""
                { "msg_type": "CAMPAIGN" }
                """);
        Ei2HttpException ex = assertThrows(Ei2HttpException.class, () -> EntityPayload.requireAction(c));
        assertEquals("VALIDATION_FAILED", ex.code());
    }
}
