package io.lassomarketing.ei2.gen2.flow.support;

import tools.jackson.databind.JsonNode;
import io.lassomarketing.ei2.gen2.flow.entity.EntityPort;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Demo adapter base: stands in for DSP API + Gen1 entity-service persistence. */
public class InMemoryEntityStore implements EntityPort {

    private final String prefix;
    private final Map<Long, String> byImosId = new ConcurrentHashMap<>();

    public InMemoryEntityStore(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Optional<String> findExternalId(long imosId) {
        return Optional.ofNullable(byImosId.get(imosId));
    }

    @Override
    public String create(JsonNode payload) {
        long imosId = payload.path("id").asLong();
        if (imosId == 0L) {
            imosId = payload.path("audience_id").asLong();
        }
        String externalId = prefix + "-" + imosId + "-" + UUID.randomUUID().toString().substring(0, 8);
        byImosId.put(imosId, externalId);
        return externalId;
    }

    @Override
    public String update(long imosId, String externalId, JsonNode payload) {
        byImosId.put(imosId, externalId);
        return externalId;
    }

    @Override
    public void delete(long imosId, String externalId) {
        byImosId.remove(imosId);
    }
}
