package io.lassomarketing.ei2.gen2.status;

import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;

public interface StatusPublisher {
    void processed(PdxCommand command, String externalId);
    void error(PdxCommand command, String code, String description);

    /** Most recent published payload (for HTTP responses / tests). May be null. */
    default ObjectNode lastPublished() {
        return null;
    }

    default ObjectNode processedPayload(PdxCommand command, String externalId) {
        ObjectNode payload = command.root().deepCopy();
        payload.put("status", "PROCESSED");
        if (externalId != null) payload.put("external_id", externalId);
        return payload;
    }

    default ObjectNode errorPayload(PdxCommand command, String code, String description) {
        ObjectNode payload = command.root().deepCopy();
        payload.put("status", "ERROR");
        ObjectNode error = payload.putObject("error");
        error.put("code", code != null ? code : "UNKNOWN");
        error.put("description", description != null ? description : "Unknown error");
        return payload;
    }
}
