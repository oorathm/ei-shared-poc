package io.lassomarketing.ei2.gen2.pdx;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PdxCommandTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private static PdxCommand cmd(String json) {
        return new PdxCommand((ObjectNode) MAPPER.readTree(json));
    }

    @Test
    void readsCoreFields() {
        PdxCommand c = cmd("""
                {
                  "msg_id": 42,
                  "msg_type": "CAMPAIGN",
                  "action": "ADD",
                  "destination": "beeswax",
                  "channel": 29,
                  "account": { "id": 100 }
                }
                """);
        assertEquals(42L, c.msgId());
        assertEquals("CAMPAIGN", c.msgType());
        assertEquals("ADD", c.action());
        assertEquals("beeswax", c.destination());
        assertEquals(29, c.channel());
        assertEquals(100L, c.imosId());
    }

    @Test
    void channelFallsBackToAccount() {
        PdxCommand c = cmd("""
                { "account": { "id": 1, "channel": 17 } }
                """);
        assertEquals(17, c.channel());
    }

    @Test
    void blankTextIsNull() {
        PdxCommand c = cmd("""
                { "action": "  ", "destination": "" }
                """);
        assertNull(c.action());
        assertNull(c.destination());
    }
}
