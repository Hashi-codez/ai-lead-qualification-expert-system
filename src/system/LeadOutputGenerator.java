package system;

import model.ClassificationLabel;
import model.ClassificationResult;
import model.FollowUpQuestion;
import model.IntentResult;
import model.Lead;
import model.LeadOutput;
import model.ScoreResult;
import model.ValidationResult;

import java.util.List;

public class LeadOutputGenerator {
    public LeadOutput generateOutput(
            Lead lead,
            ScoreResult sr,
            IntentResult ir,
            ClassificationResult cr,
            ValidationResult vr,
            FollowUpQuestion nextQuestion) {
        List<String> missing = vr.getClarificationRequired();
        String nextAction = recommendAction(cr.getClassification(), missing);

        return new LeadOutput(
                cr.getClassification(),
                lead,
                sr,
                ir,
                cr,
                missing,
                nextAction,
                nextQuestion
        );
    }

    private String recommendAction(ClassificationLabel label, List<String> missing) {
        switch (label) {
            case HOT:
                return missing.isEmpty()
                        ? "Assign immediately to Senior Sales Agent and schedule a property viewing within 24 hours."
                        : "Priority callback by Senior Agent to confirm remaining details (" + String.join(", ", missing) + ") and book a viewing.";
            case WARM:
                return "Send curated property listings matching known preferences and follow up within 48 hours.";
            case COLD:
            default:
                return "Add to automated email nurture campaign and request missing preferences before agent assignment.";
        }
    }
}
