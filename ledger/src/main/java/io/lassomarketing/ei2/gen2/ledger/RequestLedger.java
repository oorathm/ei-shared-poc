package io.lassomarketing.ei2.gen2.ledger;

import java.util.Optional;

public interface RequestLedger {
    record LedgerEntry(long msgId, LedgerStatus status, String traceId, String externalId,
                       String errorCode, String errorDescription) {}

    Optional<LedgerEntry> find(long msgId);
    void markInProgress(long msgId, String traceId);
    void markProcessed(long msgId, String externalId);
    void markError(long msgId, String code, String description);
}
