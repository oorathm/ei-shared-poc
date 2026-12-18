package io.lassomarketing.ei2.gen2.flow.entity;

import tools.jackson.databind.JsonNode;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.lassomarketing.ei2.gen2.flow.support.EntityPayload;
import io.lassomarketing.ei2.gen2.http.Ei2HttpException;
import io.lassomarketing.ei2.gen2.ledger.LedgerStatus;
import io.lassomarketing.ei2.gen2.ledger.RequestLedger;
import io.lassomarketing.ei2.gen2.pdx.FlowContext;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import io.lassomarketing.ei2.gen2.resilience.FlowAttemptExecutor;
import io.lassomarketing.ei2.gen2.status.StatusPublisher;

import java.util.Optional;
import java.util.function.Function;

/**
 * Shared validate → get → create|update|delete → status path that replaced Camunda BPMN
 * for entity CRUD across DSP platforms.
 *
 * <p>DSP subclasses supply port + payload/id mapping. Override {@link #beforeMutate} for
 * auth, targeting upsert, or other pre-steps without copying the orchestration loop.
 */
public abstract class EntityFlow {

    private final EntityPort port;
    private final StatusPublisher statusPublisher;
    private final RequestLedger requestLedger;
    private final FlowAttemptExecutor attemptExecutor;
    private final Function<PdxCommand, JsonNode> payloadFn;
    private final String[] idFields;

    protected EntityFlow(
            EntityPort port,
            StatusPublisher statusPublisher,
            RequestLedger requestLedger,
            FlowAttemptExecutor attemptExecutor,
            Function<PdxCommand, JsonNode> payloadFn,
            String... idFields) {
        this.port = port;
        this.statusPublisher = statusPublisher;
        this.requestLedger = requestLedger;
        this.attemptExecutor = attemptExecutor;
        this.payloadFn = payloadFn;
        this.idFields = idFields;
    }

    /**
     * Optional hook before mutate (auth, targeting upsert, …).
     * Default is no-op; DSP flows override as needed.
     */
    protected void beforeMutate(PdxCommand command, JsonNode payload, long imosId) {
        // default no-op
    }

    /**
     * Optional non-CRUD actions (UPLOAD, APPROVAL_RESTART, …).
     * When true, {@link #runCustomAction} runs instead of create/update/delete.
     */
    protected boolean handlesCustomAction(String action) {
        return false;
    }

    protected String runCustomAction(
            PdxCommand command, JsonNode payload, long imosId, String action, String externalId) {
        throw new Ei2HttpException("UNSUPPORTED_ACTION", "action not supported: " + action, false, 400);
    }

    public final PdxCommand execute(FlowContext context) {
        PdxCommand command = context.command();
        Long msgId = command.msgId();

        if (msgId != null && msgId != 0L) {
            Optional<RequestLedger.LedgerEntry> existing = requestLedger.find(msgId);
            if (existing.isPresent() && existing.get().status() == LedgerStatus.PROCESSED) {
                statusPublisher.processed(command, existing.get().externalId());
                return command;
            }
            requestLedger.markInProgress(msgId, context.traceId());
        }

        try {
            String externalId = attemptExecutor.run(() -> runOnce(command));
            statusPublisher.processed(command, externalId);
            if (msgId != null && msgId != 0L) {
                requestLedger.markProcessed(msgId, externalId);
            }
            return command;
        } catch (Ei2HttpException ex) {
            statusPublisher.error(command, ex.code(), ex.getMessage());
            if (msgId != null && msgId != 0L) {
                requestLedger.markError(msgId, ex.code(), ex.getMessage());
            }
            return command;
        } catch (CallNotPermittedException ex) {
            statusPublisher.error(command, "CIRCUIT_OPEN", ex.getMessage());
            if (msgId != null && msgId != 0L) {
                requestLedger.markError(msgId, "CIRCUIT_OPEN", ex.getMessage());
            }
            return command;
        }
    }

    private String runOnce(PdxCommand command) {
        EntityPayload.requireAction(command);
        JsonNode payload = payloadFn.apply(command);
        long imosId = EntityPayload.requireImosId(payload, idFields);
        beforeMutate(command, payload, imosId);

        String externalId = port.findExternalId(imosId).orElse(null);
        String action = command.action();

        if (handlesCustomAction(action)) {
            return runCustomAction(command, payload, imosId, action, externalId);
        }
        if ("DELETE".equalsIgnoreCase(action)) {
            port.delete(imosId, externalId);
            return externalId;
        }
        // STATUS mirrors Gen1 status-change BPMN branches → update when known, else create.
        if (externalId != null
                || "UPDATE".equalsIgnoreCase(action)
                || "STATUS".equalsIgnoreCase(action)) {
            if (externalId == null) {
                return port.create(payload);
            }
            return port.update(imosId, externalId, payload);
        }
        return port.create(payload);
    }
}
