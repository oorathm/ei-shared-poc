package io.lassomarketing.ei2.gen2.http;

import tools.jackson.databind.JsonNode;

public record Ei2ResponseBody(boolean success, JsonNode response, Error error) {
    public record Error(String code, String message, boolean retryable, Long delay) {}
}
