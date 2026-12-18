package io.lassomarketing.ei2.gen2.validation;

import tools.jackson.databind.JsonNode;
import io.lassomarketing.ei2.gen2.http.Ei2HttpException;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import org.springframework.stereotype.Component;

/** In-process replacement for ei2-validation-service. */
@Component
public class CommandValidator {

    public void validate(PdxCommand command) {
        if (command.action() == null) {
            throw new Ei2HttpException("VALIDATION_FAILED", "action is required", false, 400);
        }
        // ACCOUNT messages: advertiser uses account.id; seat API may use beeswax_account.id.
        String msgType = command.msgType();
        if (msgType != null && "ACCOUNT".equalsIgnoreCase(msgType) && !hasAccountEntityId(command)) {
            throw new Ei2HttpException("VALIDATION_FAILED", "account.id is required", false, 400);
        }
    }

    private static boolean hasAccountEntityId(PdxCommand command) {
        if (command.imosId() != null) {
            return true;
        }
        JsonNode beeswaxAccount = command.root().get("beeswax_account");
        if (beeswaxAccount == null || beeswaxAccount.isNull()) {
            return false;
        }
        JsonNode id = beeswaxAccount.get("id");
        return id != null && !id.isNull() && (id.isIntegralNumber() || id.isTextual());
    }
}
