package model;

import java.util.List;
import java.util.Map;

public class LeadOutput {
    private final ClassificationLabel classificationLabel;
    private final Lead leadInformation;
    private final ScoreResult scoreResult;
    private final IntentResult intentResult;
    private final ClassificationResult classificationResult;
    private final List<String> missingInformation;
    private final String recommendedNextAction;
    private final FollowUpQuestion followUpQuestion;

    public LeadOutput(
            ClassificationLabel classificationLabel,
            Lead leadInformation,
            ScoreResult scoreResult,
            IntentResult intentResult,
            ClassificationResult classificationResult,
            List<String> missingInformation,
            String recommendedNextAction,
            FollowUpQuestion followUpQuestion) {
        this.classificationLabel = classificationLabel;
        this.leadInformation = leadInformation;
        this.scoreResult = scoreResult;
        this.intentResult = intentResult;
        this.classificationResult = classificationResult;
        this.missingInformation = missingInformation;
        this.recommendedNextAction = recommendedNextAction;
        this.followUpQuestion = followUpQuestion;
    }

    public ClassificationLabel getClassificationLabel() {
        return classificationLabel;
    }

    public Lead getLeadInformation() {
        return leadInformation;
    }

    public ScoreResult getScoreResult() {
        return scoreResult;
    }

    public IntentResult getIntentResult() {
        return intentResult;
    }

    public ClassificationResult getClassificationResult() {
        return classificationResult;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public String getRecommendedNextAction() {
        return recommendedNextAction;
    }

    public FollowUpQuestion getFollowUpQuestion() {
        return followUpQuestion;
    }

    public String generateFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("  LEAD QUALIFICATION REPORT  |  ID: ").append(leadInformation.getLeadId()).append("\n");
        sb.append("============================================================\n");
        sb.append("Classification : ").append(classificationLabel)
          .append("  (Score: ").append(scoreResult.getTotalScore()).append("/100, Intent: ")
          .append(intentResult.getIntent()).append(")\n");
        sb.append("Rule Reason    : ").append(classificationResult.getReason()).append("\n");
        sb.append("Intent Evidence: ").append(intentResult.getEvidence()).append("\n\n");

        sb.append("--- Extracted & Normalized Lead Information ---\n");
        for (Map.Entry<String, LeadField> entry : leadInformation.getAllFields().entrySet()) {
            LeadField f = entry.getValue();
            sb.append(String.format("  %-13s: %-22s [State: %-9s | Raw: %s]%n",
                    entry.getKey(),
                    f.getNormalizedValue() == null ? "N/A" : f.getNormalizedValue(),
                    f.getState(),
                    f.getOriginalValue() == null ? "N/A" : f.getOriginalValue()));
        }

        sb.append("\n--- Score Breakdown ---\n");
        sb.append(String.format("  Budget (max 25)      : %d%n", scoreResult.getBudgetScore()));
        sb.append(String.format("  Location (max 20)    : %d%n", scoreResult.getLocationScore()));
        sb.append(String.format("  Timeline (max 25)    : %d%n", scoreResult.getTimelineScore()));
        sb.append(String.format("  Authority (max 15)   : %d%n", scoreResult.getAuthorityScore()));
        sb.append(String.format("  Req. Clarity (max 15): %d%n", scoreResult.getRequirementClarityScore()));
        sb.append(String.format("  TOTAL SCORE          : %d / 100%n", scoreResult.getTotalScore()));

        sb.append("\n--- Missing / Unclear Information ---\n");
        if (missingInformation.isEmpty()) {
            sb.append("  None (All key fields are clear)\n");
        } else {
            sb.append("  ").append(String.join(", ", missingInformation)).append("\n");
        }

        sb.append("\n--- Recommended Next Action ---\n");
        sb.append("  ").append(recommendedNextAction).append("\n");

        if (followUpQuestion != null) {
            sb.append("\n--- Next Follow-Up Question ---\n");
            sb.append("  [").append(followUpQuestion.getTargetField()).append("] ")
              .append(followUpQuestion.getQuestionText()).append("\n");
        }
        sb.append("============================================================\n");
        return sb.toString();
    }
}
