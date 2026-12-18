package io.lassomarketing.ei2.gen2.ledger;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryRequestLedger implements RequestLedger {

    private final Map<Long, LedgerEntry> entries = new ConcurrentHashMap<>();

    @Override
    public Optional<LedgerEntry> find(long msgId) {
        return Optional.ofNullable(entries.get(msgId));
    }

    @Override
    public void markInProgress(long msgId, String traceId) {
        entries.put(msgId, new LedgerEntry(msgId, LedgerStatus.IN_PROGRESS, traceId, null, null, null));
    }

    @Override
    public void markProcessed(long msgId, String externalId) {
        LedgerEntry prev = entries.get(msgId);
        String trace = prev != null ? prev.traceId() : null;
        entries.put(msgId, new LedgerEntry(msgId, LedgerStatus.PROCESSED, trace, externalId, null, null));
    }

    @Override
    public void markError(long msgId, String code, String description) {
        LedgerEntry prev = entries.get(msgId);
        String trace = prev != null ? prev.traceId() : null;
        entries.put(msgId, new LedgerEntry(msgId, LedgerStatus.ERROR, trace, null, code, description));
    }
}
