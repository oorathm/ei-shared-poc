package io.lassomarketing.ei2.gen2.validation;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.http.Ei2HttpException;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandValidatorTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private final CommandValidator validator = new CommandValidator();

    private PdxCommand cmd(String json) {
        return new PdxCommand((ObjectNode) MAPPER.readTree(json));
    }

    @Test
    void acceptsValidCampaign() {
        assertDoesNotThrow(() -> validator.validate(cmd("""
                { "msg_type": "CAMPAIGN", "action": "ADD", "campaign": { "id": 1 } }
                """)));
    }

    @Test
    void rejectsMissingAction() {
        Ei2HttpException ex = assertThrows(Ei2HttpException.class, () -> validator.validate(cmd("""
                { "msg_type": "CAMPAIGN", "campaign": { "id": 1 } }
                """)));
        assertEquals("VALIDATION_FAILED", ex.code());
    }

    @Test
    void rejectsAccountWithoutId() {
        Ei2HttpException ex = assertThrows(Ei2HttpException.class, () -> validator.validate(cmd("""
                { "msg_type": "ACCOUNT", "action": "ADD", "account": { "name": "x" } }
                """)));
        assertEquals("VALIDATION_FAILED", ex.code());
    }

    @Test
    void acceptsAccountWithBeeswaxAccountId() {
        assertDoesNotThrow(() -> validator.validate(cmd("""
                { "msg_type": "ACCOUNT", "action": "ADD", "beeswax_account": { "id": 9 } }
                """)));
    }
}
