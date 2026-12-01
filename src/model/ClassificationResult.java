package model;

public class ClassificationResult {
    private final ClassificationLabel classification;
    private final int score;
    private final IntentType intent;
    private final String reason;

    public ClassificationResult(
            ClassificationLabel classification,
            int score,
            IntentType intent,
            String reason) {
        this.classification = classification;
        this.score = score;
        this.intent = intent;
        this.reason = reason;
    }

    public ClassificationLabel getClassification() {
        return classification;
    }

    public int getScore() {
        return score;
    }

    public IntentType getIntent() {
        return intent;
    }

    public String getReason() {
        return reason;
    }
}
