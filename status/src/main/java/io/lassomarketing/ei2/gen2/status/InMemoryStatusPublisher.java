package io.lassomarketing.ei2.gen2.status;

import tools.jackson.databind.node.ObjectNode;
import io.lassomarketing.ei2.gen2.pdx.PdxCommand;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class InMemoryStatusPublisher implements StatusPublisher {

    private final CopyOnWriteArrayList<ObjectNode> published = new CopyOnWriteArrayList<>();

    @Override
    public void processed(PdxCommand command, String externalId) {
        published.add(processedPayload(command, externalId));
    }

    @Override
    public void error(PdxCommand command, String code, String description) {
        published.add(errorPayload(command, code, description));
    }

    public List<ObjectNode> messages() {
        return Collections.unmodifiableList(new ArrayList<>(published));
    }

    public ObjectNode last() {
        return published.isEmpty() ? null : published.get(published.size() - 1);
    }

    @Override
    public ObjectNode lastPublished() {
        return last();
    }

    public void clear() { published.clear(); }
}
