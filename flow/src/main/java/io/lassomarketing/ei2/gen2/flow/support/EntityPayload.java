package io.lassomarketing.ei2.gen2.flow.support;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.MissingNode;
import io.lassomarketing.ei2.gen2.http.Ei2HttpException;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;

/** Resolves entity payload roots / imos ids the way Camunda BPMN outputParameters did. */
public final class EntityPayload {

    private EntityPayload() {}

    public static JsonNode payload(PdxCommand command, String... keys) {
        for (String key : keys) {
            JsonNode node = command.root().get(key);
            if (node != null && !node.isNull() && !node.isMissingNode()) {
                return node;
            }
        }
        return MissingNode.getInstance();
    }

    public static long requireImosId(JsonNode payload, String... idFields) {
        for (String field : idFields) {
            JsonNode id = payload.get(field);
            if (id != null && !id.isNull() && id.isIntegralNumber()) {
                return id.longValue();
            }
            if (id != null && id.isTextual()) {
                try {
                    return Long.parseLong(id.asText());
                } catch (NumberFormatException ignored) {
                    // continue
                }
            }
        }
        throw new Ei2HttpException("VALIDATION_FAILED", "entity id is required", false, 400);
    }

    public static void requireAction(PdxCommand command) {
        if (command.action() == null) {
            throw new Ei2HttpException("VALIDATION_FAILED", "action is required", false, 400);
        }
    }
}
