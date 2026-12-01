package model;

public class IntentResult {
    private final IntentType intent;
    private final String evidence;
    private final String reason;

    public IntentResult(IntentType intent, String evidence, String reason) {
        this.intent = intent;
        this.evidence = evidence;
        this.reason = reason;
    }

    public IntentType getIntent() {
        return intent;
    }

    public String getEvidence() {
        return evidence;
    }

    public String getReason() {
        return reason;
    }
}
