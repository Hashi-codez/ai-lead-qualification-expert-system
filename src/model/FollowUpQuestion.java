package model;

public class FollowUpQuestion {
    private final String targetField;
    private final String questionText;

    public FollowUpQuestion(String targetField, String questionText) {
        this.targetField = targetField;
        this.questionText = questionText;
    }

    public String getTargetField() {
        return targetField;
    }

    public String getQuestionText() {
        return questionText;
    }
}
