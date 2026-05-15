package io.github.closurebit.backend.intent;

import java.util.List;
import java.util.Objects;

public final class Intent {
    private final String id;
    private final String name;
    private final List<String> phrases;
    private final String action;

    public Intent(String id, String name, List<String> phrases, String action) {
        this.id = id;
        this.name = name;
        this.phrases = (phrases == null) ? List.of() : List.copyOf(phrases);
        this.action = action;
    }

    public String id() { return id; }
    public String name() { return name; }
    public List<String> phrases() { return phrases; }
    public String action() { return action; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Intent intent)) return false;
        return Objects.equals(id, intent.id) &&
               Objects.equals(name, intent.name) &&
               Objects.equals(phrases, intent.phrases) &&
               Objects.equals(action, intent.action);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, phrases, action);
    }

    @Override
    public String toString() {
        return "Intent{" +
               "id='" + id + '\'' +
               ", name='" + name+ '\'' +
               ", phrases=" + phrases +
               ", action='" + action + '\'' +
               '}';
    }
}