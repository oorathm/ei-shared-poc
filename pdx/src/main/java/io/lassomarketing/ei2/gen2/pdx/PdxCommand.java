package io.lassomarketing.ei2.gen2.pdx;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.MissingNode;
import tools.jackson.databind.node.ObjectNode;

/** Inbound PDX JSON boundary type. */
public final class PdxCommand {

    private final ObjectNode root;

    public PdxCommand(ObjectNode root) {
        this.root = root;
    }

    public ObjectNode root() { return root; }
    public Long msgId() { return longOrNull(root.get("msg_id")); }
    public String msgType() { return textOrNull(root.get("msg_type")); }
    public String action() { return textOrNull(root.get("action")); }
    public String destination() { return textOrNull(root.get("destination")); }

    public JsonNode account() {
        JsonNode account = root.get("account");
        return account == null ? MissingNode.getInstance() : account;
    }

    public Long imosId() { return longOrNull(account().get("id")); }

    public Integer channel() {
        JsonNode channel = root.get("channel");
        if (channel == null || channel.isNull()) channel = account().get("channel");
        if (channel == null || channel.isNull()) return null;
        if (channel.isIntegralNumber()) return channel.intValue();
        if (channel.isTextual()) {
            try { return Integer.parseInt(channel.asText()); }
            catch (NumberFormatException ignored) { return null; }
        }
        return null;
    }

    public String text(String field) { return textOrNull(root.get(field)); }

    private static Long longOrNull(JsonNode node) {
        if (node == null || node.isNull()) return null;
        if (node.isIntegralNumber()) return node.longValue();
        if (node.isTextual()) {
            try { return Long.parseLong(node.asText()); }
            catch (NumberFormatException ignored) { return null; }
        }
        return null;
    }

    private static String textOrNull(JsonNode node) {
        if (node == null || node.isNull() || !node.isValueNode()) return null;
        String text = node.asText();
        return text.isBlank() ? null : text;
    }
}
