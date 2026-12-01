package model;

import java.util.List;

public class ValidationResult {
    private final List<String> knownFields;
    private final List<String> ambiguousFields;
    private final List<String> unknownFields;
    private final List<String> clarificationRequired;

    public ValidationResult(
            List<String> knownFields,
            List<String> ambiguousFields,
            List<String> unknownFields,
            List<String> clarificationRequired) {
        this.knownFields = knownFields;
        this.ambiguousFields = ambiguousFields;
        this.unknownFields = unknownFields;
        this.clarificationRequired = clarificationRequired;
    }

    public List<String> getKnownFields() {
        return knownFields;
    }

    public List<String> getAmbiguousFields() {
        return ambiguousFields;
    }

    public List<String> getUnknownFields() {
        return unknownFields;
    }

    public List<String> getClarificationRequired() {
        return clarificationRequired;
    }
}
