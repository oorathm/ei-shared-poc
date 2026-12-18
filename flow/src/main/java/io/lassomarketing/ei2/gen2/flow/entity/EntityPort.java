package io.lassomarketing.ei2.gen2.flow.entity;

import tools.jackson.databind.JsonNode;

import java.util.Optional;

/** DSP-agnostic CRUD port. Platforms implement with InProcess* or real API adapters. */
public interface EntityPort {
    Optional<String> findExternalId(long imosId);

    String create(JsonNode payload);

    String update(long imosId, String externalId, JsonNode payload);

    void delete(long imosId, String externalId);
}
