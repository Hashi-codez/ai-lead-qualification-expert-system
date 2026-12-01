package model;

public class LeadField {
    private String originalValue;
    private String normalizedValue;
    private FieldState state;
    private int clarificationAttempts;

    public LeadField(String originalValue, String normalizedValue, FieldState state) {
        this.originalValue = originalValue;
        this.normalizedValue = normalizedValue;
        this.state = state;
        this.clarificationAttempts = 0;
    }

    public String getOriginalValue() {
        return originalValue;
    }

    public void setOriginalValue(String originalValue) {
        this.originalValue = originalValue;
    }

    public String getNormalizedValue() {
        return normalizedValue;
    }

    public void setNormalizedValue(String normalizedValue) {
        this.normalizedValue = normalizedValue;
    }

    public FieldState getState() {
        return state;
    }

    public void setState(FieldState state) {
        this.state = state;
    }

    public int getClarificationAttempts() {
        return clarificationAttempts;
    }

    public int incrementClarificationAttempts() {
        this.clarificationAttempts++;
        return this.clarificationAttempts;
    }
}
